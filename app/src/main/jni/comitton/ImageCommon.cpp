#include <time.h>
#include <malloc.h>
#include <string.h>
#include <arpa/inet.h>
#ifdef _WIN32
#include <stdio.h>
#else
#include <android/log.h>
#include <mutex>
#endif

#include "Image.h"
#include <functional>
#include <thread>
#include <unistd.h>

#if defined(__ARM_NEON) || defined(__ARM_NEON__)
#include <arm_neon.h>
#endif

#define synchronized(monitor) \
  if (auto __lock = std::make_unique<std::lock_guard<std::mutex>>(monitor))
std::mutex monitor_;

extern bool		 gIsInit[];
extern std::unique_ptr<IMAGEDATA[]> gImageData[];
extern std::unique_ptr<char[]> gLoadBuffer[];
extern std::unique_ptr<LONG*[]> gLinesPtr[];
/** 行のポインタ保持 */
extern std::unique_ptr<LONG*[]> gDsLinesPtr[];
extern std::unique_ptr<LONG*[]>   gSclLinesPtr[];

extern long			gTotalPages[];
extern long			gLoadBuffSize[];

extern std::unique_ptr<BUFFMNG[]> gBuffMng[];
extern long			gBuffNum[];

extern std::unique_ptr<BUFFMNG[]> gSclBuffMng[];
extern long			gSclBuffNum[];

extern int			gCancel[];

extern char gDitherX_3bit[8][8];
extern char gDitherX_2bit[4][4];
extern char gDitherY_3bit[8];
extern char gDitherY_2bit[4];

extern int	gMaxThreadNum;

// 読みやすいスレッド識別子（Linux/Android の TID、取得できなければ std::hash）
static unsigned long GetThreadIdForLog() {
#if defined(__ANDROID__)
	return static_cast<unsigned long>(gettid());
#else
	return static_cast<unsigned long>(
		std::hash<std::thread::id>{}(std::this_thread::get_id()));
#endif
}

/** サイズ変更時の画像補間計算に利用する領域 */
std::unique_ptr<long long[]> gSclLLongParam[MAX_BUFFER_INDEX];
/** サイズ変更時の画像補間計算に利用する領域 */
std::unique_ptr<int[]> gSclIntParam1[MAX_BUFFER_INDEX];
/** サイズ変更時の画像補間計算に利用する領域 */
std::unique_ptr<int[]> gSclIntParam2[MAX_BUFFER_INDEX];
/** サイズ変更時の画像補間計算に利用する領域 */
std::unique_ptr<int[]> gSclIntParam3[MAX_BUFFER_INDEX];
int			gMaxColumn[MAX_BUFFER_INDEX] = {0};
int			gMaxLine[MAX_BUFFER_INDEX] = {0};

int gbuffsize = 0;

#include <algorithm>
#include <thread>

void SetBlockSize(int buffsize)
{
	// 画像のバッファサイズを設定
	gbuffsize = buffsize;
}

int GetBlockSize(void)
{
	// 画像のバッファサイズを計算して設定
	return 128 * 1024 * (1 << gbuffsize);
}

// 最大8スレッド及びNEON命令に対応させるため、全面的に書き換えを実施

std::atomic<bool> gUseDither565{true};

struct RowDitherContext {
	int yd3;
	int yd2;
};

class ScaleRowWorkerPool {
private:
	// 1バッチあたりの最大分割チャンク数
	static constexpr size_t kMaxBatchSlots = 8;
	// 同時実行可能なバッチスロット上限
	static constexpr size_t kMaxRowChunks  = 16;

	struct RowChunk {
		int y_start = 0;
		int y_end = 0;
	};

	struct BatchSlot {
		std::atomic<bool> in_use{false};
		std::atomic<bool> completed{false};
		std::atomic<int> next_idx{0};
		std::atomic<int> remaining{0};
		uint64_t generation = 0;
		size_t chunk_count  = 0;
		int g_max_thread_num = 0;
		int effective_workers = 0;
		RowChunk chunks[kMaxRowChunks]{};
		std::function<void(int, int)> runner;
		std::mutex done_mtx;
		std::condition_variable done_cv;
	};

	struct ActiveRef {
		size_t slot_idx = 0;
		uint64_t generation = 0;
	};

// 固定スロット再利用型の行並列ワーカープール
public:
	explicit ScaleRowWorkerPool(int num_workers)
		: stop_(false), next_generation_(1) {
		const int count = std::max(0, num_workers);
		workers_.reserve(static_cast<size_t>(count));
		for (int i = 0; i < count; i++) {
			workers_.emplace_back(&ScaleRowWorkerPool::WorkerLoop, this);
		}
	}

	~ScaleRowWorkerPool() {
		Shutdown();
	}

	ScaleRowWorkerPool(const ScaleRowWorkerPool &) = delete;
	ScaleRowWorkerPool &operator=(const ScaleRowWorkerPool &) = delete;

	void Shutdown() {
		{
			std::lock_guard<std::mutex> lock(queue_mtx_);
			if (stop_) {
				return;
			}
			stop_ = true;
			active_refs_.clear();
		}
		queue_cv_.notify_all();
		for (size_t i = 0; i < kMaxBatchSlots; i++) {
			BatchSlot &slot = batches_[i];
			std::lock_guard<std::mutex> lk(slot.done_mtx);
			slot.completed.store(true, std::memory_order_release);
			slot.done_cv.notify_all();
		}
		for (auto &th : workers_) {
			if (th.joinable()) {
				th.join();
			}
		}
		workers_.clear();
	}

	template <typename Params, typename RowFunc>
	void RunRangeParallel(
		const Params &params,
		int y_start,
		int y_end,
		RowFunc &&row_func) {
		const int total_rows = y_end - y_start;
		if (total_rows <= 0) {
			return;
		}

		const int worker_count = static_cast<int>(workers_.size());
		// 行数が少ない場合やワーカー不在時は呼び出し元スレッドで直接実行
		if (total_rows < 64 || worker_count <= 0) {
			row_func(params, y_start, y_end);
			return;
		}
		// 空き BatchSlot を取得(ヒープ再確保を避けて再利用)
		size_t slot_idx = kMaxBatchSlots;
		for (size_t i = 0; i < kMaxBatchSlots; i++) {
			if (!batches_[i].in_use.exchange(true, std::memory_order_acq_rel)) {
				slot_idx = i;
				break;
			}
		}
		// スロット満杯時は待たずに呼び出し元で直接処理へフォールバック
		if (slot_idx >= kMaxBatchSlots) {
			row_func(params, y_start, y_end);
			return;
		}

		BatchSlot &slot = batches_[slot_idx];
		const int g_max_snapshot = gMaxThreadNum;
		// 外部の gMaxThreadNum(全体スレッド数想定)から有効ワーカー数を算出
		// 呼び出し元(1) + effective_workers が最大並列チャンク数になる
		const int max_allowed_threads = std::clamp(gMaxThreadNum, 1, worker_count + 1);
		const int effective_workers = std::clamp(max_allowed_threads - 1, 0, worker_count);

		const size_t max_chunks = std::min<size_t>(
			kMaxRowChunks,
			static_cast<size_t>(std::min(effective_workers + 1, total_rows)));
		const int total_chunks = static_cast<int>(max_chunks);
		const int base = total_rows / total_chunks;
		const int rem  = total_rows % total_chunks;

		uint64_t gen = 0;
		{
			std::lock_guard<std::mutex> lock(queue_mtx_);
			if (stop_) {
				slot.in_use.store(false, std::memory_order_release);
				return;
			}
			gen = ++next_generation_;
			slot.generation = gen;
			slot.chunk_count = max_chunks;
			slot.g_max_thread_num = g_max_snapshot;
			slot.effective_workers = effective_workers;

			int cur = y_start;
			for (int c = 0; c < total_chunks; c++) {
				const int chunk = base + (c < rem ? 1 : 0);
				const int next = cur + chunk;
				slot.chunks[static_cast<size_t>(c)] = RowChunk{cur, next};
				cur = next;
			}

			slot.runner = [&params, fn = std::forward<RowFunc>(row_func)](int ys, int ye) {
				fn(params, ys, ye);
			};
			slot.next_idx.store(0, std::memory_order_release);
			slot.remaining.store(total_chunks, std::memory_order_release);
			slot.completed.store(false, std::memory_order_release);

			active_refs_.push_back(ActiveRef{slot_idx, gen});
		}

		queue_cv_.notify_all();

		// 呼び出し元スレッド自身もチャンク消費に参加
		ConsumeSlotChunks(slot_idx, gen);

		// 全チャンク完了まで待機
		{
			std::unique_lock<std::mutex> done_lock(slot.done_mtx);
			slot.done_cv.wait(done_lock, [&slot, gen]() {
				return slot.generation != gen ||
					   slot.completed.load(std::memory_order_acquire);
			});
		}

		slot.runner = nullptr;
		slot.in_use.store(false, std::memory_order_release);
	}

private:
	void ConsumeSlotChunks(size_t slot_idx, uint64_t expected_gen) {
		BatchSlot &slot = batches_[slot_idx];
		if (!slot.in_use.load(std::memory_order_acquire) ||
			slot.generation != expected_gen ||
			!slot.runner) {
			return;
		}

		while (true) {
			const size_t idx = slot.next_idx.fetch_add(1, std::memory_order_acq_rel);
			if (idx >= slot.chunk_count) {
				break;
			}
			if (slot.generation != expected_gen || !slot.runner) {
				break;
			}

			if (slot.runner) {
				const RowChunk &ch = slot.chunks[idx];
#ifdef DEBUG
				LOGD("[MT_VIS] gen=%llu gMax=%d effW=%d chunk=%zu/%zu rows=[%d..%d) tid=%lu",
					 static_cast<unsigned long long>(expected_gen),
					 slot.g_max_thread_num,
					 slot.effective_workers,
					 idx,
					 slot.chunk_count,
					 ch.y_start,
					 ch.y_end,
					 GetThreadIdForLog());
#endif
				slot.runner(ch.y_start, ch.y_end);
			}

			if (slot.remaining.fetch_sub(1, std::memory_order_acq_rel) == 1) {
				{
					std::lock_guard<std::mutex> lk(slot.done_mtx);
					if (slot.generation == expected_gen) {
						slot.completed.store(true, std::memory_order_release);
					}
				}
				slot.done_cv.notify_one();
				RemoveActiveRef(slot_idx, expected_gen);
				break;
			}
		}
	}

	void RemoveActiveRef(size_t slot_idx, uint64_t expected_gen) {
		std::lock_guard<std::mutex> lock(queue_mtx_);
		for (auto it = active_refs_.begin(); it != active_refs_.end(); ++it) {
			if (it->slot_idx == slot_idx && it->generation == expected_gen) {
				active_refs_.erase(it);
				break;
			}
		}
	}

	bool PopNextWorkRef(ActiveRef &out_ref) {
		std::unique_lock<std::mutex> lock(queue_mtx_);
		queue_cv_.wait(lock, [this]() {
			if (stop_) {
				return true;
			}
			for (const auto &ref : active_refs_) {
				const BatchSlot &s = batches_[ref.slot_idx];
				if (s.in_use.load(std::memory_order_acquire) &&
					s.generation == ref.generation &&
					!s.completed.load(std::memory_order_acquire) &&
					s.next_idx.load(std::memory_order_acquire) < s.chunk_count) {
					return true;
				}
			}
			return false;
		});

		if (stop_) {
			return false;
		}

		for (auto it = active_refs_.begin(); it != active_refs_.end(); ) {
			const BatchSlot &s = batches_[it->slot_idx];
			if (!s.in_use.load(std::memory_order_acquire) ||
				s.generation != it->generation ||
				s.completed.load(std::memory_order_acquire)) {
				it = active_refs_.erase(it);
				continue;
			}
			if (s.next_idx.load(std::memory_order_acquire) < s.chunk_count) {
				out_ref = *it;
				return true;
			}
			++it;
		}

		return false;
	}

	void WorkerLoop() {
		while (true) {
			ActiveRef ref;
			if (!PopNextWorkRef(ref)) {
				std::lock_guard<std::mutex> lock(queue_mtx_);
				if (stop_) {
					return;
				}
				continue;
			}
			ConsumeSlotChunks(ref.slot_idx, ref.generation);
		}
	}

	std::mutex queue_mtx_;
	std::condition_variable queue_cv_;
	bool stop_;
	uint64_t next_generation_;
	BatchSlot batches_[kMaxBatchSlots]{};
	std::vector<ActiveRef> active_refs_;
	std::vector<std::thread> workers_;
};

// プール取得(他フィルタ処理の最大8分割に合わせて、上限7ワーカー + 呼び出し元1 = 最大8並列)
static ScaleRowWorkerPool &GetScaleWorkerPool() {
	const int hw = static_cast<int>(std::thread::hardware_concurrency());
	const int base_threads = (hw > 0) ? hw : 8;
	const int worker_cnt = std::clamp(base_threads - 1, 1, 7);
	static ScaleRowWorkerPool pool(worker_cnt);
	return pool;
}

struct Write8888Policy {
	static inline void WritePixel(
		uint8_t *row_ptr, int dx, const RowDitherContext & /*row_ctx*/, uint32_t raw) {
		uint32_t *dst_px = reinterpret_cast<uint32_t *>(row_ptr) + dx;
		*dst_px = raw;
	}
};

struct Write565Policy {
	static inline void WritePixel(
		uint8_t *row_ptr, int dx, const RowDitherContext & /*row_ctx*/, uint32_t raw) {
		uint16_t *dst_px = reinterpret_cast<uint16_t *>(row_ptr) + dx;
		const int r = static_cast<int>(RGB888_RED(raw));
		const int g = static_cast<int>(RGB888_GREEN(raw));
		const int b = static_cast<int>(RGB888_BLUE(raw));
		*dst_px = static_cast<uint16_t>(MAKE565(r, g, b));
	}
};

struct Write565DitherPolicy {
	static inline void WritePixel(
		uint8_t *row_ptr, int dx, const RowDitherContext &row_ctx, uint32_t raw) {
		uint16_t *dst_px = reinterpret_cast<uint16_t *>(row_ptr) + dx;

		int r = static_cast<int>(RGB888_RED(raw));
		int g = static_cast<int>(RGB888_GREEN(raw));
		int b = static_cast<int>(RGB888_BLUE(raw));

		const int x3 = (dx + row_ctx.yd3) & 0x07;
		const int x2 = (dx + row_ctx.yd2) & 0x03;

		if (r < 0xF8) {
			r += static_cast<int>(gDitherX_3bit[r & 0x07][x3]);
		}
		if (g < 0xFC) {
			g += static_cast<int>(gDitherX_2bit[g & 0x03][x2]);
		}
		if (b < 0xF8) {
			b += static_cast<int>(gDitherX_3bit[b & 0x07][x3]);
		}

		r = std::clamp(r, 0, 255);
		g = std::clamp(g, 0, 255);
		b = std::clamp(b, 0, 255);

		*dst_px = static_cast<uint16_t>(MAKE565(r, g, b));
	}
};

static inline WORD PackRgbTo565Dithered(
	int r, int g, int b,
	uint32_t xx, int yd3, int yd2,
	bool use_dither) {
	if (use_dither) {
		const int x3 = (static_cast<int>(xx) + yd3) & 0x07;
		const int x2 = (static_cast<int>(xx) + yd2) & 0x03;

		if (r < 0xF8) {
			r += static_cast<int>(gDitherX_3bit[r & 0x07][x3]);
		}
		if (g < 0xFC) {
			g += static_cast<int>(gDitherX_2bit[g & 0x03][x2]);
		}
		if (b < 0xF8) {
			b += static_cast<int>(gDitherX_3bit[b & 0x07][x3]);
		}
	}

	r = std::clamp(r, 0, 255);
	g = std::clamp(g, 0, 255);
	b = std::clamp(b, 0, 255);

	return static_cast<WORD>(MAKE565(r, g, b));
}

#if defined(__ARM_NEON) || defined(__ARM_NEON__)
static inline uint16x8_t PackRgb8To565Neon(
	uint8x8_t r_raw,
	uint8x8_t g_raw,
	uint8x8_t b_raw,
	uint8x8_t mask_r,
	uint8x8_t mask_g,
	uint8x8_t mask_b) {
	const uint8x8_t r8 = vand_u8(r_raw, mask_r);
	const uint8x8_t g8 = vand_u8(g_raw, mask_g);
	const uint8x8_t b8 = vand_u8(b_raw, mask_b);

	const uint16x8_t r16 = vshrq_n_u16(vmovl_u8(r8), 8);
	const uint16x8_t g16 = vshrq_n_u16(vmovl_u8(g8), 3);
	const uint16x8_t b16 = vshrq_n_u16(vmovl_u8(b8), 3);

	return vorrq_u16(vorrq_u16(r16, g16), b16);
}

template <int RLane, int GLane, int BLane>
static uint32_t ConvertRgba4RowNoDitherNeonImpl(
	const uint8_t *src_row,
	WORD *dst_row,
	uint32_t width) {
	uint32_t xx = 0;

	if (sizeof(WORD) == sizeof(uint16_t)) {
		const uint8x8_t mask_r = vdup_n_u8(0xF8);
		const uint8x8_t mask_g = vdup_n_u8(0xFC);
		const uint8x8_t mask_b = vdup_n_u8(0xF8);

		for (; xx + 8 <= width; xx += 8) {
			const uint8x8x4_t lanes = vld4_u8(src_row + static_cast<size_t>(xx) * 4);
			const uint16x8_t out565 = PackRgb8To565Neon(
				lanes.val[RLane],
				lanes.val[GLane],
				lanes.val[BLane],
				mask_r,
				mask_g,
				mask_b);
			vst1q_u16(reinterpret_cast<uint16_t *>(dst_row + xx), out565);
		}
	}

	return xx;
}

template <int RLane, int GLane, int BLane>
static uint32_t ConvertRgb3RowNoDitherNeonImpl(
	const uint8_t *src_row,
	WORD *dst_row,
	uint32_t width) {
	uint32_t xx = 0;

	if (sizeof(WORD) == sizeof(uint16_t)) {
		const uint8x8_t mask_r = vdup_n_u8(0xF8);
		const uint8x8_t mask_g = vdup_n_u8(0xFC);
		const uint8x8_t mask_b = vdup_n_u8(0xF8);

		for (; xx + 8 <= width; xx += 8) {
			const uint8x8x3_t lanes = vld3_u8(src_row + static_cast<size_t>(xx) * 3);
			const uint16x8_t out565 = PackRgb8To565Neon(
				lanes.val[RLane],
				lanes.val[GLane],
				lanes.val[BLane],
				mask_r,
				mask_g,
				mask_b);
			vst1q_u16(reinterpret_cast<uint16_t *>(dst_row + xx), out565);
		}
	}

	return xx;
}
#endif

static uint32_t ConvertRgbaRowNoDitherNeon(
	const uint8_t *src_row, WORD *dst_row, uint32_t width) {
#if defined(__ARM_NEON) || defined(__ARM_NEON__)
	return ConvertRgba4RowNoDitherNeonImpl<0, 1, 2>(src_row, dst_row, width);
#else
	(void)src_row; (void)dst_row; (void)width;
	return 0;
#endif
}

static uint32_t ConvertArgbRowNoDitherNeon(
	const uint8_t *src_row, WORD *dst_row, uint32_t width) {
#if defined(__ARM_NEON) || defined(__ARM_NEON__)
	return ConvertRgba4RowNoDitherNeonImpl<1, 2, 3>(src_row, dst_row, width);
#else
	(void)src_row; (void)dst_row; (void)width;
	return 0;
#endif
}

static uint32_t ConvertBgraRowNoDitherNeon(
	const uint8_t *src_row, WORD *dst_row, uint32_t width) {
#if defined(__ARM_NEON) || defined(__ARM_NEON__)
	return ConvertRgba4RowNoDitherNeonImpl<2, 1, 0>(src_row, dst_row, width);
#else
	(void)src_row; (void)dst_row; (void)width;
	return 0;
#endif
}

static uint32_t ConvertAbgrRowNoDitherNeon(
	const uint8_t *src_row, WORD *dst_row, uint32_t width) {
#if defined(__ARM_NEON) || defined(__ARM_NEON__)
	return ConvertRgba4RowNoDitherNeonImpl<3, 2, 1>(src_row, dst_row, width);
#else
	(void)src_row; (void)dst_row; (void)width;
	return 0;
#endif
}

static uint32_t ConvertRgbRowNoDitherNeon(
	const uint8_t *src_row, WORD *dst_row, uint32_t width) {
#if defined(__ARM_NEON) || defined(__ARM_NEON__)
	return ConvertRgb3RowNoDitherNeonImpl<0, 1, 2>(src_row, dst_row, width);
#else
	(void)src_row; (void)dst_row; (void)width;
	return 0;
#endif
}

static uint32_t ConvertBgrRowNoDitherNeon(
	const uint8_t *src_row, WORD *dst_row, uint32_t width) {
#if defined(__ARM_NEON) || defined(__ARM_NEON__)
	return ConvertRgb3RowNoDitherNeonImpl<2, 1, 0>(src_row, dst_row, width);
#else
	(void)src_row; (void)dst_row; (void)width;
	return 0;
#endif
}

static uint32_t ConvertGrayscaleRowNoDitherNeon(
	const uint8_t *src_row, WORD *dst_row, uint32_t width) {
	uint32_t xx = 0;

#if defined(__ARM_NEON) || defined(__ARM_NEON__)
	if (sizeof(WORD) == sizeof(uint16_t)) {
		const uint8x8_t mask_r = vdup_n_u8(0xF8);
		const uint8x8_t mask_g = vdup_n_u8(0xFC);
		const uint8x8_t mask_b = vdup_n_u8(0xF8);

		for (; xx + 8 <= width; xx += 8) {
			const uint8x8_t gray = vld1_u8(src_row + static_cast<size_t>(xx));
			const uint16x8_t out565 = PackRgb8To565Neon(
				gray, gray, gray, mask_r, mask_g, mask_b);
			vst1q_u16(reinterpret_cast<uint16_t *>(dst_row + xx), out565);
		}
	}
#else
	(void)src_row; (void)dst_row; (void)width;
#endif

	return xx;
}

static inline uint32_t Pack8888FromChannels(int r, int g, int b) {
	return static_cast<uint32_t>(MAKE8888(r, g, b));
}

static inline uint32_t Pack8888From565(uint16_t px565) {
	const int r = static_cast<int>(RGB565_RED_256(px565));
	const int g = static_cast<int>(RGB565_GREEN_256(px565));
	const int b = static_cast<int>(RGB565_BLUE_256(px565));
	return Pack8888FromChannels(r, g, b);
}

static void ConvertRowRgbaTo8888(
	const uint8_t *src_row, LONG *dst_row, uint32_t width) {
	uint32_t xx = 0;
#if defined(__ARM_NEON) || defined(__ARM_NEON__)
	if (sizeof(LONG) == sizeof(uint32_t)) {
		const uint8x8_t alpha_ff = vdup_n_u8(0xFF);
		for (; xx + 8 <= width; xx += 8) {
			uint8x8x4_t px = vld4_u8(src_row + static_cast<size_t>(xx) * 4);
			px.val[3] = alpha_ff;
			vst4_u8(reinterpret_cast<uint8_t *>(dst_row + xx), px);
		}
	}
#endif
	for (; xx < width; xx++) {
		const uint8_t *p = src_row + static_cast<size_t>(xx) * 4;
		dst_row[xx] = static_cast<LONG>(Pack8888FromChannels(p[0], p[1], p[2]));
	}
}

static void ConvertRowRgbTo8888(
	const uint8_t *src_row, LONG *dst_row, uint32_t width) {
	uint32_t xx = 0;
#if defined(__ARM_NEON) || defined(__ARM_NEON__)
	if (sizeof(LONG) == sizeof(uint32_t)) {
		const uint8x8_t alpha_ff = vdup_n_u8(0xFF);
		for (; xx + 8 <= width; xx += 8) {
			uint8x8x3_t rgb = vld3_u8(src_row + static_cast<size_t>(xx) * 3);
			uint8x8x4_t out4;
			out4.val[0] = rgb.val[0];
			out4.val[1] = rgb.val[1];
			out4.val[2] = rgb.val[2];
			out4.val[3] = alpha_ff;
			vst4_u8(reinterpret_cast<uint8_t *>(dst_row + xx), out4);
		}
	}
#endif
	for (; xx < width; xx++) {
		const uint8_t *p = src_row + static_cast<size_t>(xx) * 3;
		dst_row[xx] = static_cast<LONG>(Pack8888FromChannels(p[0], p[1], p[2]));
	}
}

static void ConvertRowTo8888(
	const uint8_t *src_row, LONG *dst_row, uint32_t width, colorFormat fmt) {
	switch (fmt) {
		case COLOR_FORMAT_RGBA:
			ConvertRowRgbaTo8888(src_row, dst_row, width);
			break;
		case COLOR_FORMAT_RGB:
			ConvertRowRgbTo8888(src_row, dst_row, width);
			break;
		case COLOR_FORMAT_ARGB:
			for (uint32_t xx = 0; xx < width; xx++) {
				const uint8_t *p = src_row + static_cast<size_t>(xx) * 4;
				dst_row[xx] = static_cast<LONG>(Pack8888FromChannels(p[1], p[2], p[3]));
			}
			break;
		case COLOR_FORMAT_BGRA:
			for (uint32_t xx = 0; xx < width; xx++) {
				const uint8_t *p = src_row + static_cast<size_t>(xx) * 4;
				dst_row[xx] = static_cast<LONG>(Pack8888FromChannels(p[2], p[1], p[0]));
			}
			break;
		case COLOR_FORMAT_BGR:
			for (uint32_t xx = 0; xx < width; xx++) {
				const uint8_t *p = src_row + static_cast<size_t>(xx) * 3;
				dst_row[xx] = static_cast<LONG>(Pack8888FromChannels(p[2], p[1], p[0]));
			}
			break;
		case COLOR_FORMAT_ABGR:
			for (uint32_t xx = 0; xx < width; xx++) {
				const uint8_t *p = src_row + static_cast<size_t>(xx) * 4;
				dst_row[xx] = static_cast<LONG>(Pack8888FromChannels(p[3], p[2], p[1]));
			}
			break;
		case COLOR_FORMAT_RGB565: {
			const uint16_t *src16 = reinterpret_cast<const uint16_t *>(src_row);
			for (uint32_t xx = 0; xx < width; xx++) {
				dst_row[xx] = static_cast<LONG>(Pack8888From565(src16[xx]));
			}
			break;
		}
		case COLOR_FORMAT_GRAYSCALE:
			for (uint32_t xx = 0; xx < width; xx++) {
				const uint8_t v = src_row[xx];
				dst_row[xx] = static_cast<LONG>(Pack8888FromChannels(v, v, v));
			}
			break;
		default:
			break;
	}
}

static size_t GetSetBuffSrcStride(uint32_t width, colorFormat fmt) {
	switch (fmt) {
		case COLOR_FORMAT_RGB:
		case COLOR_FORMAT_BGR:
			return static_cast<size_t>(width) * 3;
		case COLOR_FORMAT_RGBA:
		case COLOR_FORMAT_ARGB:
		case COLOR_FORMAT_BGRA:
		case COLOR_FORMAT_ABGR:
			return static_cast<size_t>(width) * 4;
		case COLOR_FORMAT_RGB565:
			return static_cast<size_t>(width) * 2;
		case COLOR_FORMAT_GRAYSCALE:
			return static_cast<size_t>(width);
		default:
			return 0;
	}
}

static int AcquireBuffLineSlot(
	int index, int page, int linesize, int block_size,
	int &buffindex, int &buffpos, LONG *&out_line_ptr) {
	if (buffindex < 0 || block_size - buffpos < linesize) {
		for (buffindex++; buffindex < gBuffNum[index]; buffindex++) {
			if (gBuffMng[index][buffindex].Page == page &&
				gBuffMng[index][buffindex].Type == TYPE_ORIGINAL &&
				gBuffMng[index][buffindex].Half == 0 &&
				gBuffMng[index][buffindex].Buff != nullptr) {
				break;
			}
		}
		if (buffindex >= gBuffNum[index]) {
			LOGE("SetBuff: cache full page=%d", page);
			return ERROR_CODE_CACHE_IS_FULL;
		}
		buffpos = 0;
	}

	out_line_ptr =
		gBuffMng[index][buffindex].Buff.get() + buffpos + (HOKAN_DOTS / 2);
	buffpos += linesize;
	return 0;
}

struct SetBitmapRowContext {
	int index;
	uint32_t width;
	const uint8_t *data;
	size_t src_stride;
	colorFormat fmt;
	WORD *canvas;
	bool use_dither;
};

static size_t GetSetBitmapSrcStride(uint32_t width, colorFormat fmt) {
	switch (fmt) {
		case COLOR_FORMAT_RGB:
		case COLOR_FORMAT_BGR:
			return static_cast<size_t>(width) * 3;
		case COLOR_FORMAT_RGBA:
		case COLOR_FORMAT_ARGB:
		case COLOR_FORMAT_BGRA:
		case COLOR_FORMAT_ABGR:
			return static_cast<size_t>(width) * 4;
		case COLOR_FORMAT_GRAYSCALE:
			return static_cast<size_t>(width);
		default:
			return 0;
	}
}

// SetBitmap の行分割マルチスレッド
static void SetBitmapRowRange(
	const SetBitmapRowContext &ctx, int y_start, int y_end) {
	for (int yy = y_start; yy < y_end; yy++) {
		if (gCancel[ctx.index]) {
			return;
		}

		const uint8_t *row_src = ctx.data + static_cast<size_t>(yy) * ctx.src_stride;
		WORD *row_dst = ctx.canvas + static_cast<size_t>(yy) * static_cast<size_t>(ctx.width);

		const int yd3 = static_cast<int>(gDitherY_3bit[yy & 0x07]);
		const int yd2 = static_cast<int>(gDitherY_2bit[yy & 0x03]);

		switch (ctx.fmt) {
			case COLOR_FORMAT_RGBA: {
				uint32_t xx = 0;
				if (!ctx.use_dither) {
					xx = ConvertRgbaRowNoDitherNeon(row_src, row_dst, ctx.width);
				}
				for (; xx < ctx.width; xx++) {
					const uint8_t *p = row_src + static_cast<size_t>(xx) * 4;
					row_dst[xx] = PackRgbTo565Dithered(
						p[0], p[1], p[2], xx, yd3, yd2, ctx.use_dither);
				}
				break;
			}
			case COLOR_FORMAT_ARGB: {
				uint32_t xx = 0;
				if (!ctx.use_dither) {
					xx = ConvertArgbRowNoDitherNeon(row_src, row_dst, ctx.width);
				}
				for (; xx < ctx.width; xx++) {
					const uint8_t *p = row_src + static_cast<size_t>(xx) * 4;
					row_dst[xx] = PackRgbTo565Dithered(
						p[1], p[2], p[3], xx, yd3, yd2, ctx.use_dither);
				}
				break;
			}
			case COLOR_FORMAT_BGRA: {
				uint32_t xx = 0;
				if (!ctx.use_dither) {
					xx = ConvertBgraRowNoDitherNeon(row_src, row_dst, ctx.width);
				}
				for (; xx < ctx.width; xx++) {
					const uint8_t *p = row_src + static_cast<size_t>(xx) * 4;
					row_dst[xx] = PackRgbTo565Dithered(
						p[2], p[1], p[0], xx, yd3, yd2, ctx.use_dither);
				}
				break;
			}
			case COLOR_FORMAT_ABGR: {
				uint32_t xx = 0;
				if (!ctx.use_dither) {
					xx = ConvertAbgrRowNoDitherNeon(row_src, row_dst, ctx.width);
				}
				for (; xx < ctx.width; xx++) {
					const uint8_t *p = row_src + static_cast<size_t>(xx) * 4;
					row_dst[xx] = PackRgbTo565Dithered(
						p[3], p[2], p[1], xx, yd3, yd2, ctx.use_dither);
				}
				break;
			}
			case COLOR_FORMAT_RGB: {
				uint32_t xx = 0;
				if (!ctx.use_dither) {
					xx = ConvertRgbRowNoDitherNeon(row_src, row_dst, ctx.width);
				}
				for (; xx < ctx.width; xx++) {
					const uint8_t *p = row_src + static_cast<size_t>(xx) * 3;
					row_dst[xx] = PackRgbTo565Dithered(
						p[0], p[1], p[2], xx, yd3, yd2, ctx.use_dither);
				}
				break;
			}
			case COLOR_FORMAT_BGR: {
				uint32_t xx = 0;
				if (!ctx.use_dither) {
					xx = ConvertBgrRowNoDitherNeon(row_src, row_dst, ctx.width);
				}
				for (; xx < ctx.width; xx++) {
					const uint8_t *p = row_src + static_cast<size_t>(xx) * 3;
					row_dst[xx] = PackRgbTo565Dithered(
						p[2], p[1], p[0], xx, yd3, yd2, ctx.use_dither);
				}
				break;
			}
			case COLOR_FORMAT_GRAYSCALE: {
				uint32_t xx = 0;
				if (!ctx.use_dither) {
					xx = ConvertGrayscaleRowNoDitherNeon(row_src, row_dst, ctx.width);
				}
				for (; xx < ctx.width; xx++) {
					const int v = static_cast<int>(row_src[xx]);
					row_dst[xx] = PackRgbTo565Dithered(
						v, v, v, xx, yd3, yd2, ctx.use_dither);
				}
				break;
			}
			default:
				break;
		}
	}
}

struct ScaleCommonParams {
	int index;
	int rotate;
	int d_x;
	int d_y;
	int draw_x0;
	int draw_x1;
	int src_w;
	int src_h;
	const int *x_map;
	const int *y_map;
	const LONG *const *lines;
	uint8_t *canvas_bytes;
	int stride;
	bool is_psel0;
};

static inline void MapRotateCoords(
	int rotate, int sx, int sy, int src_w, int src_h, int &xi, int &yi) {
	switch (rotate) {
		case 1:
			xi = sy;
			yi = src_w - (sx + 1);
			break;
		case 2:
			xi = src_w - (sx + 1);
			yi = src_h - (sy + 1);
			break;
		case 3:
			xi = src_h - (sy + 1);
			yi = sx;
			break;
		case 0:
		default:
			xi = sx;
			yi = sy;
			break;
	}
}

// テンプレート化
template <typename WriterPolicy>
static void DrawScaleRowRangeTemplated(
	const ScaleCommonParams &p, int y_start, int y_end) {
	for (int dy = y_start; dy < y_end; dy++) {
		if (gCancel[p.index]) {
			return;
		}

		const int sy = p.y_map[dy - p.d_y];
		if (p.is_psel0 && sy < 0) {
			continue;
		}

		const RowDitherContext row_ctx{
			static_cast<int>(gDitherY_3bit[dy & 0x07]),
			static_cast<int>(gDitherY_2bit[dy & 0x03])
		};

		uint8_t *row_ptr =
			p.canvas_bytes + static_cast<size_t>(dy) * static_cast<size_t>(p.stride);

		for (int dx = p.draw_x0; dx < p.draw_x1; dx++) {
			const int sx = p.x_map[dx - p.d_x];
			if (sx < 0 || (!p.is_psel0 && sy < 0)) {
				continue;
			}

			int xi = 0;
			int yi = 0;
			MapRotateCoords(p.rotate, sx, sy, p.src_w, p.src_h, xi, yi);

			const uint32_t raw = static_cast<uint32_t>(p.lines[yi][xi]);
			WriterPolicy::WritePixel(row_ptr, dx, row_ctx, raw);
		}
	}
}

// テンプレート化
template <typename WriterPolicy>
static int DrawScaleBitmapTemplated(
	int index, int page, int rotate,
	int s_x, int s_y, int s_cx, int s_cy,
	int d_x, int d_y, int d_cx, int d_cy,
	void *canvas, int width, int height, int stride,
	int psel, IMAGEDATA *pData,
	int cut_left, int cut_right, int cut_top, int cut_bottom) {
	(void)cut_left;
	(void)cut_right;
	(void)cut_top;
	(void)cut_bottom;

	if (canvas == nullptr || pData == nullptr || pData->UseFlag == 0) {
		return -5;
	}
	if (d_cx <= 0 || d_cy <= 0 || width <= 0 || height <= 0 || stride <= 0) {
		return 0;
	}

	const int image_width  = pData->SclWidth[0];
	const int image_height = pData->SclHeight[0];
	if (image_width <= 0 || image_height <= 0) {
		return -5;
	}

	const int linesize = image_width + HOKAN_DOTS;
	const int block_size = GetBlockSize();

	int ret = ScaleMemLine(index, image_height);
	if (ret < 0) {
		return ret;
	}

	int buffindex = -1;
	int buffpos = 0;
	for (int lineindex = 0; lineindex < image_height; lineindex++) {
		if (gCancel[index]) {
			return ERROR_CODE_USER_CANCELED;
		}
		if (buffindex < 0 || block_size - buffpos < linesize) {
			for (buffindex++; buffindex < gBuffNum[index]; buffindex++) {
				if (gBuffMng[index][buffindex].Page == page &&
					gBuffMng[index][buffindex].Type == 1 &&
					gBuffMng[index][buffindex].Half == 0) {
					break;
				}
			}
			if (buffindex >= gBuffNum[index]) {
				LOGE("DrawScaleBitmap: Data Error page=%d, lineindex=%d/%d",
					 page, lineindex, image_height);
				return ERROR_CODE_CACHE_IS_FULL;
			}
			buffpos = 0;
		}
		gDsLinesPtr[index][lineindex] =
			gBuffMng[index][buffindex].Buff.get() + buffpos + (HOKAN_DOTS / 2);
		buffpos += linesize;
	}

	const int draw_x0 = std::max(0, d_x);
	const int draw_y0 = std::max(0, d_y);
	const int draw_x1 = std::min(width, d_x + d_cx);
	const int draw_y1 = std::min(height, d_y + d_cy);
	if (draw_x0 >= draw_x1 || draw_y0 >= draw_y1) {
		return 0;
	}

	const int src_w = (rotate == 0 || rotate == 2) ? image_width : image_height;
	const int src_h = (rotate == 0 || rotate == 2) ? image_height : image_width;

	static thread_local std::vector<int> x_map;
	static thread_local std::vector<int> y_map;
	if (static_cast<int>(x_map.size()) < d_cx) {
		x_map.resize(static_cast<size_t>(d_cx));
	}
	if (static_cast<int>(y_map.size()) < d_cy) {
		y_map.resize(static_cast<size_t>(d_cy));
	}

	const bool is_psel0 = (psel == 0);

	if (is_psel0) {
		for (int xx = 0; xx < d_cx; xx++) {
			const long long num = static_cast<long long>(s_x) +
								(static_cast<long long>(xx) * s_cx) / d_cx;
			const int sx = static_cast<int>((num * image_width) / image_width);
			x_map[static_cast<size_t>(xx)] = (0 <= sx && sx < src_w) ? sx : -1;
		}
		for (int yy = 0; yy < d_cy; yy++) {
			const long long num = static_cast<long long>(s_y) +
								(static_cast<long long>(yy) * s_cy) / d_cy;
			const int sy = static_cast<int>((num * image_height) / image_height);
			y_map[static_cast<size_t>(yy)] = (0 <= sy && sy < src_h) ? sy : -1;
		}
	}
	else {
		for (int yy = 0; yy < d_cy; yy++) {
			const long long num = static_cast<long long>(s_y) +
								(static_cast<long long>(d_cy - yy - 1) * s_cy) / d_cy;
			const int sy = static_cast<int>((num * image_height) / image_height);
			y_map[static_cast<size_t>(yy)] = (0 <= sy && sy < image_height) ? sy : -1;
		}
		for (int xx = 0; xx < d_cx; xx++) {
			const long long num = static_cast<long long>(s_x) +
								(static_cast<long long>(xx) * s_cx) / d_cx;
			const int sx = static_cast<int>((num * image_width) / image_width);
			x_map[static_cast<size_t>(xx)] = (0 <= sx && sx < image_width) ? sx : -1;
		}
	}

	ScaleCommonParams params{
		index,
		rotate,
		d_x,
		d_y,
		draw_x0,
		draw_x1,
		src_w,
		src_h,
		x_map.data(),
		y_map.data(),
		gDsLinesPtr[index].get(),
		static_cast<uint8_t *>(canvas),
		stride,
		is_psel0
	};

	GetScaleWorkerPool().RunRangeParallel(
		params,
		draw_y0,
		draw_y1,
		DrawScaleRowRangeTemplated<WriterPolicy>);

	if (gCancel[index]) {
		return ERROR_CODE_USER_CANCELED;
	}

	return 0;
}

struct DirectBitmapParams {
	int index;
	int dst_x0;
	int dst_y0;
	int src_x0;
	int copy_w;
	uint8_t *canvas_bytes;
	int stride;
	const LONG *const *row_ptrs;
};

static int StepDirectBitmapSourceLine(
	int index, int page, int half, int linesize,
	int &buffindex, int &buffpos, const LONG *&out_line_ptr) {
	const int block_size = GetBlockSize();

	if (buffindex < 0 || block_size - buffpos < linesize) {
		for (buffindex++; buffindex < gBuffNum[index]; buffindex++) {
			if (gBuffMng[index][buffindex].Page == page &&
				gBuffMng[index][buffindex].Type == 1 &&
				gBuffMng[index][buffindex].Half == half) {
				break;
			}
		}
		if (buffindex >= gBuffNum[index]) {
			return ERROR_CODE_CACHE_IS_FULL;
		}
		buffpos = 0;
	}

	out_line_ptr =
		gBuffMng[index][buffindex].Buff.get() + buffpos + (HOKAN_DOTS / 2);
	buffpos += linesize;
	return 0;
}

template <typename WriterPolicy>
static void DrawDirectBitmapRowRange(
	const DirectBitmapParams &p, int dy_start, int dy_end) {
	for (int dy = dy_start; dy < dy_end; dy++) {
		if (gCancel[p.index]) {
			return;
		}

		const int rel_y = dy - p.dst_y0;
		const LONG *src_px = p.row_ptrs[rel_y] + p.src_x0;
		uint8_t *dst_row =
			p.canvas_bytes + static_cast<size_t>(dy) * static_cast<size_t>(p.stride);

		const RowDitherContext row_ctx{
			static_cast<int>(gDitherY_3bit[dy & 0x07]),
			static_cast<int>(gDitherY_2bit[dy & 0x03])
		};

		for (int xx = 0; xx < p.copy_w; xx++) {
			WriterPolicy::WritePixel(
				dst_row,
				p.dst_x0 + xx,
				row_ctx,
				static_cast<uint32_t>(src_px[xx]));
		}
	}
}

// テンプレート化
template <typename WriterPolicy>
static int DrawBitmapTemplated(
	int index, int page, int half, int x, int y,
	void *canvas, int width, int height, int stride,
	IMAGEDATA *pData) {
	if (canvas == nullptr || pData == nullptr) {
		return -5;
	}
	if (half < 0 || half >= 3 || pData->SclFlag[half] == 0) {
		return -5;
	}
	if (width <= 0 || height <= 0 || stride <= 0) {
		return 1;
	}

	const int image_width  = pData->SclWidth[half];
	const int image_height = pData->SclHeight[half];
	if (image_width <= 0 || image_height <= 0) {
		return 1;
	}

	const int dst_x0 = std::max(0, x);
	const int dst_y0 = std::max(0, y);
	const int dst_x1 = std::min(width, x + image_width);
	const int dst_y1 = std::min(height, y + image_height);

	if (dst_x0 >= dst_x1 || dst_y0 >= dst_y1) {
		return 1;
	}

	const int src_x0 = dst_x0 - x;
	const int src_y0 = dst_y0 - y;
	const int copy_w = dst_x1 - dst_x0;
	const int copy_h = dst_y1 - dst_y0;

	const int linesize = image_width + HOKAN_DOTS;
	int buffindex = -1;
	int buffpos = 0;
	const LONG *line_ptr = nullptr;

	for (int sy = 0; sy < src_y0; sy++) {
		if (gCancel[index]) {
			return ERROR_CODE_USER_CANCELED;
		}
		const int step_ret = StepDirectBitmapSourceLine(
			index, page, half, linesize, buffindex, buffpos, line_ptr);
		if (step_ret < 0) {
			return step_ret;
		}
	}

	static thread_local std::vector<const LONG *> visible_rows;
	if (static_cast<int>(visible_rows.size()) < copy_h) {
		visible_rows.resize(static_cast<size_t>(copy_h), nullptr);
	}

	for (int ry = 0; ry < copy_h; ry++) {
		if (gCancel[index]) {
			return ERROR_CODE_USER_CANCELED;
		}
		const int step_ret = StepDirectBitmapSourceLine(
			index, page, half, linesize, buffindex, buffpos, line_ptr);
		if (step_ret < 0) {
			return step_ret;
		}
		visible_rows[static_cast<size_t>(ry)] = line_ptr;
	}

	DirectBitmapParams params{
		index,
		dst_x0,
		dst_y0,
		src_x0,
		copy_w,
		static_cast<uint8_t *>(canvas),
		stride,
		visible_rows.data()
	};

	GetScaleWorkerPool().RunRangeParallel(
		params,
		dst_y0,
		dst_y1,
		DrawDirectBitmapRowRange<WriterPolicy>);

	if (gCancel[index]) {
		return ERROR_CODE_USER_CANCELED;
	}

	return 0;
}

void SetUseDither565(bool enable) {
	gUseDither565.store(enable, std::memory_order_release);
}

bool IsUseDither565() {
	return gUseDither565.load(std::memory_order_acquire);
}

void ShutdownScaleWorkerPool() {
	GetScaleWorkerPool().Shutdown();
}

int DrawBitmap(
	int index, int page, int half, int x, int y,
	void *canvas, int width, int height, int stride, IMAGEDATA *pData) {
	// テンプレートを呼び出し
	return DrawBitmapTemplated<Write8888Policy>(
		index, page, half, x, y, canvas, width, height, stride, pData);
}

int DrawBitmap565(
	int index, int page, int half, int x, int y,
	void *canvas, int width, int height, int stride, IMAGEDATA *pData) {
	// テンプレートを呼び出し
	if (IsUseDither565()) {
		return DrawBitmapTemplated<Write565DitherPolicy>(
			index, page, half, x, y, canvas, width, height, stride, pData);
	}
	return DrawBitmapTemplated<Write565Policy>(
		index, page, half, x, y, canvas, width, height, stride, pData);
}

int DrawScaleBitmap(
	int index, int page, int rotate,
	int s_x, int s_y, int s_cx, int s_cy,
	int d_x, int d_y, int d_cx, int d_cy,
	void *canvas, int width, int height, int stride,
	int psel, IMAGEDATA *pData,
	int cut_left, int cut_right, int cut_top, int cut_bottom) {
	// テンプレートを呼び出し
	return DrawScaleBitmapTemplated<Write8888Policy>(
		index, page, rotate, s_x, s_y, s_cx, s_cy,
		d_x, d_y, d_cx, d_cy, canvas, width, height, stride,
		psel, pData, cut_left, cut_right, cut_top, cut_bottom);
}

int DrawScaleBitmap565(
	int index, int page, int rotate,
	int s_x, int s_y, int s_cx, int s_cy,
	int d_x, int d_y, int d_cx, int d_cy,
	void *canvas, int width, int height, int stride,
	int psel, IMAGEDATA *pData,
	int cut_left, int cut_right, int cut_top, int cut_bottom) {
	// テンプレートを呼び出し
	if (IsUseDither565()) {
		return DrawScaleBitmapTemplated<Write565DitherPolicy>(
			index, page, rotate, s_x, s_y, s_cx, s_cy,
			d_x, d_y, d_cx, d_cy, canvas, width, height, stride,
			psel, pData, cut_left, cut_right, cut_top, cut_bottom);
	}
	return DrawScaleBitmapTemplated<Write565Policy>(
		index, page, rotate, s_x, s_y, s_cx, s_cy,
		d_x, d_y, d_cx, d_cy, canvas, width, height, stride,
		psel, pData, cut_left, cut_right, cut_top, cut_bottom);
}

// メモリ確保
int MemAlloc(int index, int buffsize)
{

	int buffnum = buffsize * 8 / sizeof(LONG);
	int ret = index;

	gIsInit[index] = true;

	synchronized (monitor_) {
		gLoadBuffer[index] = std::unique_ptr<char[]>(new (std::nothrow) char[gLoadBuffSize[index]]);
		if (gLoadBuffer[index] == nullptr) {
			LOGE("MemAlloc: malloc error.(LoadBuff)");
			ret = ERROR_CODE_MALLOC_FAILURE;
			goto ERROREND;
		}

		try {
			gImageData[index] = std::make_unique<IMAGEDATA[]>(gTotalPages[index]);
		}
		catch (const std::bad_alloc& e) {
			LOGE("MemAlloc: malloc error.(ImageData)");
			ret = ERROR_CODE_MALLOC_FAILURE;
			goto ERROREND;
		}

		gBuffMng[index] = std::unique_ptr<BUFFMNG[]>(new (std::nothrow) BUFFMNG[buffnum]);
		if (gBuffMng[index] == nullptr) {
			LOGE("MemAlloc: malloc error.(BuffMng)");
			ret = ERROR_CODE_MALLOC_FAILURE;
			goto ERROREND;
		}

		int i;
		for (i = 0; i < buffnum; i++) {
			gBuffMng[index][i].Page = -1;	// 未使用状態に初期化
			gBuffMng[index][i].Buff = std::unique_ptr<LONG[]>(new (std::nothrow) LONG[GetBlockSize()]);
			if (gBuffMng[index][i].Buff == nullptr) {
				LOGE("MemAlloc: malloc error.(Buff / index=%d)", i);
				// 確保に失敗した場合は戻らずに途中でループ終了させる
				break;
			}
		}
		// 確保した数だけ保存
		gBuffNum[index] = i;

		// 拡大縮小画像領域確保
		gSclBuffMng[index] = std::unique_ptr<BUFFMNG[]>(new (std::nothrow) BUFFMNG[SCLBUFFNUM]);
		if (gSclBuffMng[index] == nullptr) {
			LOGE("MemAlloc: malloc error.(SclBuffMng)");
			ret = ERROR_CODE_MALLOC_FAILURE;
			goto ERROREND;
		}
		gSclBuffNum[index] = 0;

		// 保存先ラインポインタ確保
		gSclLinesPtr[index] = std::unique_ptr<LONG*[]>(new (std::nothrow) LONG*[MAX_LINES]);
		if (gSclLinesPtr[index] == nullptr) {
			LOGE("MemAlloc: malloc error.(SclLineBuffPtr)");
			ret = ERROR_CODE_MALLOC_FAILURE;
			goto ERROREND;
		}

		return ret;
	}

ERROREND:
	MemFree(index);
	return ret;
}

// メモリ解放
void MemFree(int index)
{

	synchronized (monitor_) {
		// 読み込みバッファの解放
		if (gLoadBuffer[index] != nullptr) {
			gLoadBuffer[index].reset();
			gLoadBuffer[index] = nullptr;
		}

		// イメージ管理バッファの解放
		if (gBuffMng[index] != nullptr) {
			for (int i = 0; i < gBuffNum[index]; i++) {
				if (gBuffMng[index][i].Buff != nullptr) {
					gBuffMng[index][i].Buff.reset();
					gBuffMng[index][i].Buff = nullptr;
				}
			}
			gBuffMng[index].reset();
			gBuffMng[index] = nullptr;
		}
		gBuffNum[index] = 0;

		// 拡大縮小画像領域解放
		if (gSclBuffMng[index] != nullptr) {
			for (int i = 0; i < gSclBuffNum[index]; i++) {
				if (gSclBuffMng[index][i].Buff != nullptr) {
					gSclBuffMng[index][i].Buff.reset();
					gSclBuffMng[index][i].Buff = nullptr;
				}
			}
			gSclBuffMng[index].reset();
			gSclBuffMng[index] = nullptr;
		}
		gSclBuffNum[index] = 0;

		// 保存先ラインポインタ
		if (gSclLinesPtr[index] != nullptr) {
			gSclLinesPtr[index].reset();
			gSclLinesPtr[index] = nullptr;
		}

		ScaleMemLineFree(index);
		ScaleMemColumnFree(index);
	}

	gIsInit[index] = false;

#ifdef __ANDROID_UNAVAILABLE_SYMBOLS_ARE_WEAK__
	if (__builtin_available(android 28, *)) {
#else
	if (__ANDROID_API__ >= 28) {
#endif
		//LOGD("MemFree: 解放します.");
		mallopt(M_PURGE, 0);
	}
}

// 拡大縮小用メモリ初期化
int ScaleMemInit(int index)
{
	// 拡大縮小画像領域チェック
	if (gSclBuffMng[index] == nullptr) {
		return -1;
	}

	int		i;
	for (i = 0 ; i < gSclBuffNum[index] ; i ++) {
		gSclBuffMng[index][i].Page = -1;	// 未使用状態に初期化
		gSclBuffMng[index][i].Count = -1;
	}
	return 0;
}

//*
/**
 * サイズ変更画像待避用領域確保
 * @param index	 作業領域のチャンネルを指定する番号
 * @param linesize  1行の幅(+HOKAN_DOTS)
 * @param linenum   行数(=高さ)
 * @return		  エラー発生時はマイナスの値
 */
int ScaleMemAlloc(int index, int linesize, int linenum)
{
	/** 1ブロックに何行分確保できるか */
	int NumOfLines = (GetBlockSize() / linesize);
	/** 全部で何ブロック必要か */
	int buffnum  = (linenum + NumOfLines - 1) / NumOfLines;
	int ret = 0;

#ifdef DEBUG
	LOGD("ScaleMemAlloc : 開始します. linesize=%d, linenum=%d / nol=%d, bn=%d", linesize, linenum, NumOfLines, buffnum);
#endif

	// 拡大縮小画像領域チェック
	if (gSclBuffMng[index] == nullptr) {
		return -1;
	}

	int	i;
	/** 未試用領域の数 */
	int	count = 0;
	for (i = 0 ; i < gSclBuffNum[index] ; i ++) {
		if (gSclBuffMng[index][i].Count == -1) {	// 未使用領域をカウント
			count ++;
		}
	}

#ifdef DEBUG
	LOGD("ScaleMemAlloc : sbn=%d, count=%d" , (int)gSclBuffNum[index], count);
#endif

	if (SCLBUFFNUM < gSclBuffNum[index] + (buffnum - count)) {
		// 確保できなかった
		return ERROR_CODE_CACHE_IS_FULL;
	}

	// 不足分を確保
	for (i = gSclBuffNum[index] ; i < SCLBUFFNUM && i < gSclBuffNum[index] + (buffnum - count) ; i ++) {
		try {
			gSclBuffMng[index][i].Buff = std::make_unique<LONG[]>(GetBlockSize());
		}
		catch (const std::bad_alloc& e) {
			LOGE("Initialize: malloc error.(SclBuffMng / index=%d)", i);
			gSclBuffNum[index] = i;
			return ERROR_CODE_MALLOC_FAILURE;
		}
		gSclBuffMng[index][i].Page = -1;	// 未使用状態に初期化
		gSclBuffMng[index][i].Count = -1;
	}
	gSclBuffNum[index] = i;
	if (i < (buffnum - count)) {
		// 確保できなかった
		return ERROR_CODE_CACHE_IS_FULL;
	}

#ifdef DEBUG
	LOGD("ScaleMemAlloc : end");
#endif
	return ret;
}

/**
 * サイズ変更時の画像補間計算に利用する領域を確保する
 * @param index
 * @param SclWidth
 * @return
 */
int ScaleMemColumn(int index, int SclWidth)
{
	if (gMaxColumn[index] < SclWidth) {
		// 幅が今まで使っていた物よりも大きければ再確保
		ScaleMemColumnFree(index);

		gSclLLongParam[index] = std::unique_ptr<long long[]>(new (std::nothrow) long long[SclWidth]);
		gSclIntParam1[index]  = std::unique_ptr<int[]>(new (std::nothrow) int[SclWidth]);
		gSclIntParam2[index]  = std::unique_ptr<int[]>(new (std::nothrow) int[SclWidth]);
		gSclIntParam3[index]  = std::unique_ptr<int[]>(new (std::nothrow) int[SclWidth]);

		if (!gSclLLongParam[index] || !gSclIntParam1[index] || !gSclIntParam2[index] || !gSclIntParam3[index]) {
			LOGE("ScaleMemColumn: MAlloc Error.");
			gMaxColumn[index] = 0;
			gSclLLongParam[index].reset();
			gSclIntParam1[index].reset();
			gSclIntParam2[index].reset();
			gSclIntParam3[index].reset();
			ScaleMemColumnFree(index);
			return ERROR_CODE_MALLOC_FAILURE;
		}
		gMaxColumn[index] = SclWidth;
	}
	return 0;
}

int ScaleMemLine(int index, int SclHeight)
{
//	LOGD("ScaleMemLine : SclHeight=%d", SclHeight);
	if (gMaxLine[index] < SclHeight) {
		// 高さが今まで使っていた物よりも大きければ再確保
		ScaleMemLineFree(index);

		gLinesPtr[index]   = std::unique_ptr<LONG*[]>(new (std::nothrow) LONG*[SclHeight + HOKAN_DOTS]);
		gDsLinesPtr[index] = std::unique_ptr<LONG*[]>(new (std::nothrow) LONG*[SclHeight]);

		if (!gLinesPtr[index] || !gDsLinesPtr[index]) {
			LOGE("ScaleMemLine: MAlloc Error.");
			gMaxLine[index] = 0;
			gLinesPtr[index].reset();
			gDsLinesPtr[index].reset();
			ScaleMemLineFree(index);
			return ERROR_CODE_MALLOC_FAILURE;
		}
		gMaxLine[index] = SclHeight;
	}
	return 0;
}

void ScaleMemColumnFree(int index)
{
	gMaxColumn[index] = 0;
	if (gSclLLongParam[index] != nullptr) {
		gSclLLongParam[index].reset();
		gSclLLongParam[index] = nullptr;
	}
	if (gSclIntParam1[index] != nullptr) {
		gSclIntParam1[index].reset();
		gSclIntParam1[index] = nullptr;
	}
	if (gSclIntParam2[index] != nullptr) {
		gSclIntParam2[index].reset();
		gSclIntParam2[index] = nullptr;
	}
	if (gSclIntParam3[index] != nullptr) {
		gSclIntParam3[index].reset();
		gSclIntParam3[index] = nullptr;
	}
}

void ScaleMemLineFree(int index)
{
	gMaxLine[index] = 0;
	if (gLinesPtr[index] != nullptr) {
		gLinesPtr[index].reset();
		gLinesPtr[index] = nullptr;
	}

	if (gDsLinesPtr[index] != nullptr) {
		gDsLinesPtr[index].reset();
		gDsLinesPtr[index] = nullptr;
	}
}

void CheckImageType(int index, int *type)
{
	if (strncmp(gLoadBuffer[index].get()+6, "JFIF", 4)==0) {
		*type = IMAGETYPE_JPEG;
	}
	else if (strncmp(gLoadBuffer[index].get()+1,"PNG",3)==0) {
		*type = IMAGETYPE_PNG;
	}
	else if (strncmp(gLoadBuffer[index].get(),"GIF87a",6)==0 || strncmp(gLoadBuffer[index].get(),"GIF89a",6)==0) {
		*type = IMAGETYPE_GIF;
	}
	else if (strncmp(gLoadBuffer[index].get(),"RIFF",4)==0 && strncmp(gLoadBuffer[index].get()+8,"WEBP",4)==0) {
		*type = IMAGETYPE_WEBP;
	}
	else if (strncmp(gLoadBuffer[index].get()+4,"ftypavif",8)==0) {
		*type = IMAGETYPE_AVIF;
	}
	else if (
		strncmp(gLoadBuffer[index].get()+4,"ftypheic",8)==0 ||
		strncmp(gLoadBuffer[index].get()+4,"ftypheix",8)==0 ||
		strncmp(gLoadBuffer[index].get()+4,"ftyphevc",8)==0 ||
		strncmp(gLoadBuffer[index].get()+4,"ftypheim",8)==0 ||
		strncmp(gLoadBuffer[index].get()+4,"ftypheis",8)==0 ||
		strncmp(gLoadBuffer[index].get()+4,"ftyphevm",8)==0 ||
		strncmp(gLoadBuffer[index].get()+4,"ftypmif1",8)==0 ||
		strncmp(gLoadBuffer[index].get()+4,"ftypmsf1",8)==0
	) {
		*type = IMAGETYPE_HEIF;
	}
	else if (
		((uint8_t)*gLoadBuffer[index].get() == 0xFF && (uint8_t)*gLoadBuffer[index].get() == 0x0A) ||
		strncmp(gLoadBuffer[index].get()+4,"JXL",3)==0
	) {
		*type = IMAGETYPE_JXL;
	}
	else {
//		LOGD("ImageConvert : Judge - ELSE(%d)", type);
	}
}

int SetBuff(
	int index,
	int page,
	uint32_t width,
	uint32_t height,
	uint8_t *data,
	colorFormat fmt) {
	if (index < 0 || MAX_BUFFER_INDEX <= index) {
		return ERROR_CODE_CACHE_INDEX_OUT_OF_RANGE;
	}
	if (data == nullptr || width == 0 || height == 0) {
		return -101;
	}

	const size_t src_stride = GetSetBuffSrcStride(width, fmt);
	if (src_stride == 0) {
		LOGE("SetBuff: unsupported colorFormat=%d", static_cast<int>(fmt));
		return -102;
	}

	const int linesize = static_cast<int>(width) + HOKAN_DOTS;
	const int block_size = GetBlockSize();
	if (linesize <= 0 || block_size < linesize) {
		LOGE("SetBuff: invalid linesize=%d block_size=%d", linesize, block_size);
		return -103;
	}

	int buffindex = -1;
	int buffpos = 0;
	int returnCode = 0;

	for (uint32_t yy = 0; yy < height; yy++) {
		if (gCancel[index]) {
#ifdef DEBUG
			LOGD("SetBuff: cancel.");
#endif
			ReleaseBuff(index, page, -1, -1);
			return ERROR_CODE_USER_CANCELED;
		}

		// 残容量不足または初回時に、未使用スロット(Page == -1)を確保してメタデータを初期化
		if (buffindex < 0 || block_size - buffpos < linesize) {
			for (buffindex++; buffindex < gBuffNum[index]; buffindex++) {
				if (gBuffMng[index][buffindex].Page == -1 &&
					gBuffMng[index][buffindex].Buff != nullptr) {
					break;
				}
			}
			if (buffindex >= gBuffNum[index]) {
				LOGE("SetBuff: Out of memory.");
				returnCode = ERROR_CODE_CACHE_IS_FULL;
				break;
			}
			buffpos = 0;
			gBuffMng[index][buffindex].Page = page;
			gBuffMng[index][buffindex].Type = 0;
			gBuffMng[index][buffindex].Half = 0;
			gBuffMng[index][buffindex].Size = 0;
			gBuffMng[index][buffindex].Count = 0;
		}

		LONG *dst_line =
			gBuffMng[index][buffindex].Buff.get() + buffpos + (HOKAN_DOTS / 2);

		const uint8_t *src_row = data + static_cast<size_t>(yy) * src_stride;
		ConvertRowTo8888(src_row, dst_line, width, fmt);

		// 補間用に左右の境界画素を複製)ゼロ埋めにするとエッジが暗転しやすいため注意)
		if (HOKAN_DOTS >= 4 && width >= 1) {
			dst_line[-2] = dst_line[0];
			dst_line[-1] = dst_line[0];
			dst_line[width + 0] = dst_line[width - 1];
			dst_line[width + 1] = dst_line[width - 1];
		}

		buffpos += linesize;
		gBuffMng[index][buffindex].Size += linesize;
	}

	if (returnCode != 0) {
		ReleaseBuff(index, page, -1, -1);
		return returnCode;
	}

	if (gCancel[index]) {
#ifdef DEBUG
		LOGD("SetBuff: cancel after loop.");
#endif
		ReleaseBuff(index, page, -1, -1);
		return ERROR_CODE_USER_CANCELED;
	}

	return 0;
}

int SetBitmap(
	int index,
	int page,
	uint32_t width,
	uint32_t height,
	uint8_t *data,
	colorFormat fmt,
	WORD *canvas,
	bool use_dither = true) {
	if (index < 0 || MAX_BUFFER_INDEX <= index) {
		return ERROR_CODE_CACHE_INDEX_OUT_OF_RANGE;
	}
	if (canvas == nullptr) {
		LOGE("SetBitmap: canvas is null.");
		return -100;
	}
	if (data == nullptr || width == 0 || height == 0) {
		return -101;
	}

	const size_t src_stride = GetSetBitmapSrcStride(width, fmt);
	if (src_stride == 0) {
		LOGE("SetBitmap: unsupported colorFormat=%d", static_cast<int>(fmt));
		return -102;
	}

	SetBitmapRowContext ctx{
		index,
		width,
		data,
		src_stride,
		fmt,
		canvas,
		use_dither
	};

	GetScaleWorkerPool().RunRangeParallel(
		ctx,
		0,
		static_cast<int>(height),
		SetBitmapRowRange);

	if (gCancel[index]) {
#ifdef DEBUG
		LOGD("SetBitmap: cancel.");
#endif
		ReleaseBuff(index, page, -1, -1);
		return ERROR_CODE_USER_CANCELED;
	}

	return 0;
}

int SetBitmap(
	int index,
	int page,
	uint32_t width,
	uint32_t height,
	uint8_t *data,
	colorFormat fmt,
	WORD *canvas) {
	return SetBitmap(index, page, width, height, data, fmt, canvas, IsUseDither565());
}

int ReleaseBuff(int index, int page, int type, int half)
{
	// ページデータ解放
	int	i;
	for (i = 0 ; i < gBuffNum[index] ; i ++) {
		if (gBuffMng[index][i].Page == page || page == -1) {
			if (gBuffMng[index][i].Type == type || type == -1) {
				if (gBuffMng[index][i].Half == half || half == -1) {
					// 使用状況設定
//					LOGD("ReleaseBuff : index=%d, page=%d, type=%d, half=%d, size=%d",
//							i, gBuffMng[index][i].Page, gBuffMng[index][i].Type, gBuffMng[index][i].Half, gBuffMng[index][i].Size );
					gBuffMng[index][i].Page = -1;
					gBuffMng[index][i].Type = 0;
					gBuffMng[index][i].Half = 0;
					gBuffMng[index][i].Size = 0;
				}
			}
		}
	}
	return 0;
}
