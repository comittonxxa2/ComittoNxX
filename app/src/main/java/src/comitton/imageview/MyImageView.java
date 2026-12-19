package src.comitton.imageview;

import src.comitton.common.DEF;
import src.comitton.common.Logcat;
import src.comitton.fileview.view.DrawNoticeListener;
import src.comitton.jni.CallImgLibrary;
import src.comitton.common.GuideView;
import src.comitton.common.GuideView.UpdateListener;

import android.annotation.SuppressLint;
import android.app.Activity;
import android.graphics.Bitmap;
import android.graphics.Bitmap.Config;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Matrix;
import android.graphics.Paint;
import android.graphics.Point;
import android.graphics.Rect;
import android.graphics.RectF;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.GradientDrawable.Orientation;
import android.graphics.drawable.PaintDrawable;
import android.graphics.PixelFormat;
import android.os.Handler;
import android.os.Handler.Callback;
import android.os.Message;
import android.os.SystemClock;
import android.util.Log;
import android.view.Choreographer;
import android.view.Surface;
import android.view.SurfaceHolder;
import android.view.SurfaceView;

public class MyImageView extends SurfaceView implements SurfaceHolder.Callback, UpdateListener, DrawNoticeListener, Callback, Runnable {
	private static final String TAG = "MyImageView";
	// 描画領域の種別
	public final static short AREATYPE_THUMBNAIL = 0x01;

	public final int ZOOM_NONE   = 0;
	public final int ZOOM_LEFT   = 0x01;
	public final int ZOOM_RIGHT  = 0x02;
	public final int ZOOM_TOP    = 0x10;
	public final int ZOOM_BOTTOM = 0x20;

	public final int ZOOM_GAP = 0;
	public final int ZOOM_FRAME = 2;
	public final int ZOOM_TOUCH = 40;

	private final int HMSG_ATTENUATE = 4002;
	private final int HMSG_MOMENTIUM = 4003;
	private final int HMSG_PREVNEXTPAGE = 4004;

	private final int PREVPAGE = 0;
	private final int NEXTPAGE = 1;

	private final int ATTENUATE_TERM = 10;
	private final int MOMENTIUM_TERM = 10;

	private final int POS_TOP = 1;
	private final int POS_BOTTOM = 2;
	private final int POS_LEFT = 3;
	private final int POS_RIGHT = 4;
	private final int POS_TOP_LEFT = 5;
	private final int POS_TOP_RIGHT = 6;
	private final int POS_BOTTOM_LEFT = 7;
	private final int POS_BOTTOM_RIGHT = 8;

	private int mMgnColor;
	private int mCenColor;
	private int mGuiColor;
	private int mMargin       = 0;
	private int mCenter       = 0;		// 中央のすき間幅
	private int mShadow       = 0;
	private int mViewPoint    = DEF.VIEWPT_RIGHTTOP;
	private int mZoomType     = 0;
	private int mRotate       = 0;
	private int mPageWay      = DEF.PAGEWAY_RIGHT;
	private int mScrlWay      = DEF.SCRLWAY_H;
	private int mScrlRangeW;
	private int mScrlRangeH;
	private int mEffect;
	private int mDisplayPosition;
	private int mScrollMode;
	private boolean mPrevRev  = false;
	private boolean mIsMargin = false;	// 中央のすき間あり
	private boolean mIsShadow = false;
	private boolean mPseLand  = false;
	private boolean mScrlNext  = false;
	private boolean mScrlNextStop = false;
	private boolean mViewNext  = false;
	private boolean mNextFilter = true;
	private boolean mTateyomi = false;
	private boolean mReduced = false;

	private int mDispWidth  = 0;
	private int mDispHeight = 0;

	private int mAttenuateCount = 0;
	private int mOverScrollX = 0;
	private int mOverScrollY = 0;
	private int mLastOverScrollX = 0;
	private int mLastOverScrollY = 0;
	private int mOverScrollMax = 0;
	private float mMomentiumX;
	private float mMomentiumY;
	private long mMomentiumTime;
	private int mMomentiumNum;
	private Message mMomentiumMsg;
	private int mMomentDrain;

	// 画像が画面からはみ出るサイズ(0～)
	private int mMgnLeft = 0;	// 左
	private int mMgnRight = 0;	// 右
	private int mMgnTop = 0; 	// 上
	private int mMgnBottom = 0;	// 下

	private ImageManager mImageManager;
	private final ImageData[] mImage = new ImageData[2];
	private Bitmap mBackBitmap;
	private Bitmap mCanvasBitmap;

	private Point[] mScrollPos;
	private int[] mScrollMove;
	private int mScrollWait;
	private int mScrollWaitOld;
	private boolean mScrollWaitReset = false;
	private Point mScrollPoint;
	private Point mScrollStartPos = new Point();
	private long mScrollStart;

	// ルーペ機能
	private int mZoomView = 300;

	private ImageActivity mParentAct = null;
	private GuideView mGuideView;
	private final Paint mDrawPaint;
	private final Paint mAlphaPaint;
	private final Rect mDrawRect;
	private final Rect mWorkRect;

	private final Activity mActivity;
	private final Handler mHandler;
	private int mCacheIndex;
	private final SurfaceHolder mHolder;
	private Thread mUpdateThread;
	private boolean mIsRunning;
	private boolean mIsScrolling = false;
	private int mScrollCount = 0;

	// 静止画表示中の無駄な毎フレーム再描画を抑制するための時刻管理。
	// updateNotify()の直後しばらくは毎フレーム(60fps相当)再描画し、それ以降は
	// 何も変化が無い間は低頻度(IDLE_REDRAW_INTERVAL_MS間隔)に落とす。
	// (何も変わっていないのに毎フレーム描画し続けると、一部端末で可変リフレッシュレート制御と
	// 干渉して画面がちらつく不具合が確認されたため)
	private static final long ACTIVE_REDRAW_WINDOW_MS = 500;
	private static final long IDLE_REDRAW_INTERVAL_MS = 100;
	private volatile long mLastNotifyTime = 0;
	private long mLastRedrawTime = 0;

	// イメージ更新処理
	private boolean mIsPageBack = false;

	private float mDrawLeft    = 0;
	private float mDrawTop     = 0;
	private final int[] mDrawWidth = {0, 0};
	private final int[] mDrawHeight = {0, 0};
	private int mDrawWidthSum  = 0;
	private int mDrawHeightMax = 0;
	private int mCurrentPage = 0;
	private int mOldPage = -1;
	private boolean mMove = false;
	private boolean mPageLock = false;
	private boolean mInertiaScroll = false;

	private int mThreadWaitLoop = 0;

	// ルーペ表示
	private int mZoomMode = ZOOM_NONE;
	private int mLoupeSize = 0;

	// クリック位置
	private int mTouchX = 0;
	private int mTouchY = 0;

	// ピンチインアウト
	private int mPinchSel;

	// エフェクト処理
	private float mEffectRate = 0;

	// 一時保存画像で描画すべき状態
	private boolean mIsBackDraw = false;

	private boolean mViewTapSw = false;
	private boolean mViewSw = false;
	private boolean mViewFloatingIconSw = false;
	private boolean mInitalizeHeight = false;
	private boolean mInitalizeWidth = false;
	private float mHDrawLeft;
	private float mHDrawTop;
	private float mVDrawLeft;
	private float mVDrawTop;

	private final Object mThreadLock = new Object();
	private volatile boolean mHasDrawRequest = false;
	private final Object mBitmapLock = new Object();

	private Canvas mWorkCanvas;
	private Bitmap mWorkCanvasBitmap;

	private final Paint mLoupeFramePaint = new Paint();
	private final PaintDrawable mPrevMaskDrawable = new PaintDrawable();
	private final PaintDrawable mNextMaskDrawable = new PaintDrawable();

	private GradientDrawable mPrevGradDrawable;
	private GradientDrawable.Orientation mPrevGradOrientation;
	private GradientDrawable mNextGradDrawable;
	private GradientDrawable.Orientation mNextGradOrientation;
	private int mCachedGradBaseColor = 0;
	private int[] mCachedPageGradColors;

	private final GradientDrawable[] mCenterShadowGrads = new GradientDrawable[2];
	private final GradientDrawable[] mOverScrollGrads = new GradientDrawable[4];
	private int mCachedOverScrollBaseColor = 0;
	private int[] mCachedOverScrollColors;

	private final RectF mZoomSrcRect = new RectF();
	private int mMomentiumGeneration = 0;

	public MyImageView(Activity activity) {
		super(activity);
		mActivity = activity;
		mDrawPaint = new Paint();
		mAlphaPaint = new Paint();
		mDrawRect = new Rect();
		mWorkRect = new Rect();
		mHandler = new Handler(this);
		new TouchPanelView(activity, 1, mHandler);
		mInitalizeHeight = false;
		mInitalizeWidth = false;

		requestFocus();
		mHolder = getHolder();
		// デフォルト設定が有効になってしまう(RGB565になる)可能性があるためRGBA_8888を設定する
		mHolder.setFormat(PixelFormat.RGBA_8888);
		mHolder.addCallback(this);
	}

	/*
	 * private String mResizingStr; private TextView mTextView;
	 */
	@Override
	public void surfaceCreated(SurfaceHolder holder) {
		mIsRunning = true;
		mLastNotifyTime = System.currentTimeMillis();
		mLastRedrawTime = 0L;

		// 可変リフレッシュレートのパネルで、静止画表示中に120Hz<->低Hzの切り替えが起きて
		// 点滅するのを避けるため、描画面に60Hz固定の希望を伝える(Android 11以降)。
		if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.R) {
			try {
				holder.getSurface().setFrameRate(60.0f, android.view.Surface.FRAME_RATE_COMPATIBILITY_FIXED_SOURCE);
			}
			catch (Exception e) {
				Logcat.w(Logcat.LOG_LEVEL_WARN, "フレームレートの指定に失敗しました.", e);
			}
		}

		// 描画スレッド起動
		startDrawThread();
		Choreographer.getInstance().postFrameCallback(mFrameCallback);
	}

	// 座標の保存
	private void BackupPosition(boolean update, float x, float y) {
		if (mDispWidth > mDispHeight) {
			// 横画面の場合
			// 画面更新
			if (!mInitalizeWidth) {
				mInitalizeWidth = true;
				// 初回起動の場合は表示座標を入れる
				mHDrawLeft = x;
				mHDrawTop = y;
			}
			else if (update) {
				// 通常更新の場合は縦と横が反転しているので更新手前の縦画面の座標を保存
				mVDrawLeft = mDrawLeft;
				mVDrawTop = mDrawTop;
			}
			else {
				// スクロール移動の場合は更新後の座標を保存
				mHDrawLeft = mDrawLeft;
				mHDrawTop = mDrawTop;
			}
		}
		else {
			// 縦画面の場合
			// 画面更新
			if (!mInitalizeHeight) {
				mInitalizeHeight = true;
				// 初回起動の場合は表示座標を入れる
				mVDrawLeft = x;
				mVDrawTop = y;
			}
			else if (update) {
				// 通常更新の場合は縦と横が反転しているので更新手前の横画面の座標を保存
				mHDrawLeft = mDrawLeft;
				mHDrawTop = mDrawTop;
			}
			else {
				// スクロール移動の場合は更新後の座標を保存
				mVDrawLeft = mDrawLeft;
				mVDrawTop = mDrawTop;
			}
		}
	}

	@Override
	public void surfaceChanged(SurfaceHolder holder, int format, int width, int height) {
		// 表示位置を補正する
		if (width > height) {
			// 横画面の場合
			mDrawTop = mHDrawTop;
			mDrawLeft = mHDrawLeft;
		}
		else if (height > width) {
			// 縦画面の場合
			mDrawLeft = mVDrawLeft;
			mDrawTop = mVDrawTop;
		}
		// Surface の属性が変更された際にコールされる
		updateNotify();
	}

	@Override
	public void surfaceDestroyed(SurfaceHolder holder) {
		// Surface が破棄された際にコールされる
		breakThread();
	}

	private void startDrawThread() {
		synchronized (mThreadLock) {
			if (mUpdateThread != null && mUpdateThread.isAlive()) {
				return;
			}
			mIsRunning = true;
			mHasDrawRequest = true;
			mUpdateThread = new Thread(this, "MyImageDrawThread");
			mUpdateThread.setPriority(Thread.MAX_PRIORITY);
			mUpdateThread.start();
		}
	}

	public void breakThread() {
		Choreographer.getInstance().removeFrameCallback(mFrameCallback);

		Thread targetThread;
		synchronized (mThreadLock) {
			mIsRunning = false;
			mHasDrawRequest = false;
			targetThread = mUpdateThread;
			mThreadLock.notifyAll();
		}

		if (targetThread != null && targetThread.isAlive() && Thread.currentThread() != targetThread) {
			try {
				targetThread.join(500L);
			}
			catch (InterruptedException e) {
				Thread.currentThread().interrupt();
			}
		}

		synchronized (mThreadLock) {
			if (mUpdateThread == targetThread) {
				mUpdateThread = null;
			}
		}
	}

	public void updateNotify() {
		// 外部からの描画更新用の割り込みを実行→サーフェスビューの割り込みへ変更
		synchronized (mThreadLock) {
			mIsScrolling = true;
			mHasDrawRequest = true;
			mLastNotifyTime = SystemClock.uptimeMillis();
			mThreadLock.notifyAll();
		}
	}

	// コールバックの実装
	private final Choreographer.FrameCallback mFrameCallback = new Choreographer.FrameCallback() {
		@Override
		public void doFrame(long frameTimeNanos) {
			// 動作フラグが true の場合のみ処理を継続
			if (!mIsRunning) {
				return;
			}
			long now = System.currentTimeMillis();
			// updateNotify()から間もない(=何か変化があった)間は毎フレーム再描画する。
			// それ以外(静止画表示中)は低頻度に落とし、無駄な毎フレーム再描画による
			// 一部端末での可変リフレッシュレート制御との干渉(画面のちらつき)を避ける。
			// updateNotify()を呼ばない経路からの変化も取りこぼさないよう、
			// 低頻度時でもIDLE_REDRAW_INTERVAL_MSごとには必ず再描画する。
			boolean active = (now - mLastNotifyTime) < ACTIVE_REDRAW_WINDOW_MS;
			if (active || (now - mLastRedrawTime) >= IDLE_REDRAW_INTERVAL_MS) {
				mLastRedrawTime = now;
				// スレッドへ割り込みをかける(update(false)を実行させる)
				synchronized (mThreadLock) {
					mHasDrawRequest = true;
					mThreadLock.notifyAll();
				}
			}
			// 次のフレームの実行を予約する
			Choreographer.getInstance().postFrameCallback(this);
		}
	};

	@Override
	public void run() {
		// 描画スレッド起動時にカンストして動作しない場合があるためスレッドのループ待ちカウンタのリセットを入れる
		mThreadWaitLoop = 0;
		// リスト描画処理監視
		while (true) {
			// リストの描画が必要な時にtrue復帰
			synchronized (mThreadLock) {
				while (mIsRunning && !mHasDrawRequest && !(mReduced && mIsScrolling)) {
					try {
						mThreadLock.wait();
					}
					catch (InterruptedException e) {
						// 描画発生による割り込み
						if (!mIsRunning) {
							return;
						}
					}
				}
				if (!mIsRunning) {
					mThreadWaitLoop = 0;
					return;
				}
				mHasDrawRequest = false;
			}

			if (mReduced) {
				// 動きが必要な間だけループする
				int loopGuard = 0;
				while (mIsRunning && mIsScrolling && loopGuard < 30) {
					long frameStartTime = SystemClock.uptimeMillis();
					update(false);
					// 省電力のためのウェイト
					long frameTime = SystemClock.uptimeMillis() - frameStartTime;
					// 30fps(33ms)を目標にする
					long waitTime = 33L - frameTime;
					if (waitTime > 0) {
						try {
							Thread.sleep(waitTime);
						}
						catch (InterruptedException ie) {
							// 次の描画要求が来てもそのまま続行
							if (!mIsRunning) {
								return;
							}
						}
					}
					loopGuard++;
				}
				mIsScrolling = false;
			}
			else {
				update(false);
			}
		}
	}

	@Override
	public void onUpdate() {
		// ガイドの更新
		updateNotify();
	}

	private boolean mDrawLock;
	public void lockDraw() {
		synchronized (mThreadLock) {
			mThreadWaitLoop = 0;
			mDrawLock = true;
		}
	}

	public void unlockDraw() {
		synchronized (mThreadLock) {
			mDrawLock = false;
			mHasDrawRequest = true;
			mThreadLock.notifyAll();
		}
	}

	public boolean update(boolean unlock) {
		int logLevel = Logcat.LOG_LEVEL_WARN;
		Logcat.d(logLevel, "開始します.");

		if (!mIsRunning) {
			return false;
		}

		synchronized (mThreadLock) {
			if (mDrawLock && !unlock) {
				return false;
			}
			if (unlock) {
				// 描画ロック解除
				mDrawLock = false;
			}
		}

		Surface surface = mHolder.getSurface();
		if (surface == null || !surface.isValid()) {
			return false;
		}

		Canvas canvas = null;
		try {
			canvas = mHolder.lockCanvas(); // ロックして、書き込み用のcanvasを受け取る
			if (canvas == null) {
				Logcat.w(Logcat.LOG_LEVEL_WARN, "canvasが受け取れませんでした. thread=" + Thread.currentThread().getName());
				return false; // canvasが受け取れてなかったら抜ける
			}

			draw(canvas, false);
			logDrawState();
			return true;
		}
		catch (Exception e) {
			Logcat.w(Logcat.LOG_LEVEL_WARN, "描画でエラー. thread=" + Thread.currentThread().getName(), e);
			return false;
		}
		finally {
			if (canvas != null) {
				try {
					mHolder.unlockCanvasAndPost(canvas); // 例外が出て、canvas受け取ってたらロックはずす
				}
				catch (IllegalStateException | IllegalArgumentException e) {
					// Surface がすでに破棄済みまたは無効化されたケース
				}
			}
		}
	}

	// 指定サイズの ARGB_8888 Bitmap を確保または再利用する
	// サイズが変わらない場合は既存インスタンスを再利用し、変更時のみ差し替える
	private Bitmap ensureBitmapSize(Bitmap current, int width, int height) {
		if (width <= 0 || height <= 0) {
			return current;
		}
		if (current != null && !current.isRecycled()
				&& current.getWidth() == width && current.getHeight() == height) {
			return current;
		}

		Bitmap created = null;
		try {
			created = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888);
		}
		catch (OutOfMemoryError e) {
			Logcat.w(Logcat.LOG_LEVEL_WARN, "Bitmap確保でOutOfMemoryError. size=" + width + "x" + height, e);
			return current;
		}
		// 差し替え完了後に旧 Bitmap を破棄(描画スレッド側が掴んでいない前提で安全に解放)
		if (current != null && current != created && !current.isRecycled()) {
			try {
				current.recycle();
			}
			catch (Exception ignored) {
			}
		}
		return created;
	}

	// 描画処理から安全に参照するためのスナップショットを取得する
	private Bitmap getCanvasBitmapSnapshot() {
		synchronized (mBitmapLock) {
			if (mCanvasBitmap == null || mCanvasBitmap.isRecycled()) {
				return null;
			}
			return mCanvasBitmap;
		}
	}

	private Bitmap getBackBitmapSnapshot() {
		synchronized (mBitmapLock) {
			if (mBackBitmap == null || mBackBitmap.isRecycled()) {
				return null;
			}
			return mBackBitmap;
		}
	}

	// 診断用: 点滅などの不具合調査のため、描画の状態を1秒ごとに(異常があるときだけ)記録する
	private int mDbgFrames;
	private int mDbgBlank;
	private long mDbgLastLog;

	// 診断用(PC側で DBG タグの行だけ別ファイルに分け、3時間で上書きする)。
	// 効果中・ルーペ・ピンチ・旧ページ表示中は毎回、それ以外は1秒に1回だけ出す。
	private long mDbgLastDrawLog;
	private void dbgDraw(float effectRate, boolean isBackDraw, int zoomMode, int pinchsel, int drawLeft, int drawTop) {
		long now = SystemClock.uptimeMillis();
		boolean busy = effectRate != 0.0f || isBackDraw || zoomMode != ZOOM_NONE || pinchsel != 0 || mViewSw;
		if (!busy && now - mDbgLastDrawLog < 1000) {
			return;
		}
		mDbgLastDrawLog = now;
		ImageData i0 = mImage[0];
		ImageData i1 = mImage[1];
		Logcat.w(Logcat.LOG_LEVEL_WARN, "[DBG] draw p0=" + (i0 != null ? i0.Page + ":" + i0.SclWidth + "x" + i0.SclHeight : "-")
				+ " p1=" + (i1 != null ? i1.Page + ":" + i1.SclWidth + "x" + i1.SclHeight : "-")
				+ " eff=" + effectRate + " back=" + isBackDraw + "/" + (mBackBitmap != null)
				+ " zoom=" + zoomMode + " pinch=" + pinchsel + " viewSw=" + mViewSw
				+ " pos=" + drawLeft + "," + drawTop + " touch=" + mTouchX + "," + mTouchY
				+ " old=" + mOldPage + " view=" + getWidth() + "x" + getHeight());
	}

	private void logDrawState() {
		mDbgFrames++;
		boolean blank = (mImage[0] == null && mImage[1] == null) || mCanvasBitmap == null;
		if (blank) {
			mDbgBlank++;
		}
		long now = SystemClock.uptimeMillis();
		if (now - mDbgLastLog < 1000) {
			return;
		}
		boolean abnormal = mDbgBlank > 0 || mEffectRate != 0.0f || mIsBackDraw;
		if (abnormal) {
			Logcat.w(Logcat.LOG_LEVEL_WARN, "描画状態. frames=" + mDbgFrames + " blank=" + mDbgBlank
					+ " effectRate=" + mEffectRate + " isBackDraw=" + mIsBackDraw
					+ " img0=" + (mImage[0] != null) + " img1=" + (mImage[1] != null)
					+ " canvasBmp=" + (mCanvasBitmap != null) + " backBmp=" + (mBackBitmap != null)
					+ " drawLeft=" + mDrawLeft + " drawTop=" + mDrawTop + " drawLock=" + mDrawLock
					+ " size=" + getWidth() + "x" + getHeight());
		}
		mDbgFrames = 0;
		mDbgBlank = 0;
		mDbgLastLog = now;
	}

	public void attenuate() {
		// フリックを減衰させる
		long NextTime = SystemClock.uptimeMillis() + ATTENUATE_TERM * 5;

		Message msg = mHandler.obtainMessage(HMSG_ATTENUATE);
		msg.arg1 = ++ mAttenuateCount;
		mHandler.sendMessageAtTime(msg, NextTime);
	}

	@SuppressLint("SuspiciousIndentation")
	public void draw(Canvas canvas, boolean isCreateBack) {
		if (canvas == null) {
			return;
		}

		if (mImage[0] == null && mImage[1] == null) {
			return;
		}

		Bitmap canvasBmp = getCanvasBitmapSnapshot();
		Bitmap backBmp = getBackBitmapSnapshot();
		if (canvasBmp == null) {
			return;
		}

		int drawLeft;
		int drawTop;
		int drawWidthSum;
		int drawWidth0;
		int drawWidth1;
		int drawHeightMax;
		int drawHeight0;
		int drawHeight1;
		int touchX;
		int touchY;
		boolean isBackDraw;
		float effectRate;
		int effect;
		int zoomMode;
		boolean pseLand;
		int pinchsel;

		synchronized (this) {
			drawLeft = (int) mDrawLeft;
			drawTop = (int) mDrawTop;
			drawWidthSum = mDrawWidthSum;
			drawWidth0 = mDrawWidth[0];
			drawWidth1 = mDrawWidth[1];
			drawHeightMax = mDrawHeightMax;
			drawHeight0 = mDrawHeight[0];
			drawHeight1 = mDrawHeight[1];
			touchX = mTouchX;
			touchY = mTouchY;
			isBackDraw = mIsBackDraw;
			effectRate = mEffectRate;

			if (!isCreateBack && effectRate != 0.0f && (!isBackDraw || backBmp == null)) {
				// 診断用: 効果の最中なのに、旧ページの背景を出さずに描こうとしている
				Logcat.w(Logcat.LOG_LEVEL_WARN, "効果中に背景なしで描画. drawRate=" + effectRate + " isBackDraw=" + isBackDraw + " backBmp=" + (backBmp != null) + " thread=" + Thread.currentThread().getName());
			}
			if (!isCreateBack && effectRate != 0.0f && mDbgEffectZeroAt != 0) {
				// 診断用: 効果の割合が0になったあとに、途中の割合で描こうとしている
				Logcat.w(Logcat.LOG_LEVEL_WARN, "効果終了後に途中の描画. drawRate=" + effectRate + " 終了から" + (SystemClock.uptimeMillis() - mDbgEffectZeroAt) + "ms thread=" + Thread.currentThread().getName());
			}
			zoomMode = mZoomMode;
			pseLand = mPseLand;
			pinchsel = mPinchSel;
			effect = mEffect;
			if (!isCreateBack) {
				dbgDraw(effectRate, isBackDraw, zoomMode, pinchsel, drawLeft, drawTop);
			}
		}

		int cx = !pseLand ? getWidth() : getHeight();
		int cy = !pseLand ? getHeight() : getWidth();

		if (!isCreateBack && isBackDraw && backBmp != null) {
			// 次ページ読み込み中の表示
			// ビットマップ作成ではない
			canvas.drawBitmap(backBmp, 0, 0, mDrawPaint);
			if (effectRate == 0.0f) {
				if (pseLand) {
					int pos = Math.min(cx, cy) / 2;
					canvas.save();
					canvas.rotate(90.0f, pos, pos);
				}
				if (mGuideView != null) {
					mGuideView.drawLoading(canvas, cx, cy);
				}
				if (pseLand) {
					canvas.restore();
				}
				return;
			}
		}

		Paint paint = mDrawPaint;
		boolean didSaveFlip = false;

		if (effectRate != 0.0f) {
			// オーバースクロールが画面幅を超えるときには、1画面先のページを表示する
			if (mOverScrollX != 0) {
				mLastOverScrollX = mOverScrollX;
				mOverScrollX = 0;
			}
			if (mOverScrollY != 0) {
				mLastOverScrollY = mOverScrollY;
				mOverScrollY = 0;
			}

			float tx = 0;
			float ty = 0;
			if (!pseLand) {
				if (effectRate > 0) {
					tx = Math.min(cx * effectRate * -1 + mLastOverScrollX, 0);
					ty = Math.min(drawHeightMax * effectRate * -1 + mLastOverScrollY, 0);
				}
				else {
					tx = Math.max(cx * effectRate * -1 + mLastOverScrollX, 0);
					ty = Math.max(drawHeightMax * effectRate * -1 + mLastOverScrollY, 0);
				}
			}
			else {
				if (effectRate > 0) {
					ty = Math.min(cy * effectRate * -1 + mLastOverScrollX, 0);
				}
				else {
					ty = Math.max(cy * effectRate * -1 + mLastOverScrollX, 0);
				}
			}
				// めくる向き(mMove)は setImageBitmap() で画像を差し替えた時点で決めている.
				// ここで「最後に効果なしで描いたページ(mOldPage)」と比べると、連続めくりや
				// 同じページ番号の分割表示で古い向きが残り、スライドが逆向きになっていた
			if (effect == 1) {
				canvas.save();
				didSaveFlip = true;
				float mDir = 1f;
				if (!pseLand) {
					// 縦と横ではスキャン方向が異なるため個別で処理
					// 縦=ページ移動と座標の方向が一致
					// 横=ページ移動と座標の方向が反対
					if (mTateyomi) {
						// エフェクト方向が正方向の場合は反転
						mDir = (effectRate > 0) ? -1 : 1;
						if (!mMove) {
							// ページ番号が戻った場合は反転
							mDir = -mDir;
						}
						if (mPageWay != DEF.PAGEWAY_RIGHT) {
							mDir = -mDir;
						}
						canvas.translate(0, ty * mDir);
					}
					else {
						// エフェクト方向が負の方向の場合は反転
						mDir = (effectRate > 0) ? 1 : -1;
						if (!mMove) {
							// ページ番号が戻った場合は反転
							mDir = -mDir;
						}
						if (mPageWay != DEF.PAGEWAY_RIGHT) {
							mDir = -mDir;
						}
						canvas.translate(tx * mDir, 0);
					}
				}
				else {
					canvas.translate(0, ty);
				}
			}

			if (effect == 3) {	// ページめくりスクロール
				float mDir = 1f;
				if (!pseLand) {
					// 縦と横ではスキャン方向が異なるため個別で処理
					// 縦=ページ移動と座標の方向が一致
					// 横=ページ移動と座標の方向が反対
					if (mTateyomi) {
						// エフェクト方向が正方向の場合は反転
						mDir = (effectRate > 0) ? -1 : 1;
						if (!mMove) {
							// ページ番号が戻った場合は反転
							mDir = -mDir;
						}
						if (mPageWay != DEF.PAGEWAY_RIGHT) {
							mDir = -mDir;
						}
						drawTop += ty * mDir;
					}
					else {
						// エフェクト方向が負の方向の場合は反転
						mDir = (effectRate > 0) ? 1 : -1;
						if (!mMove) {
							// ページ番号が戻った場合
							mDir = -mDir;
						}
						if (mPageWay != DEF.PAGEWAY_RIGHT) {
							mDir = -mDir;
						}
						drawLeft += tx * mDir;
					}
				}
				else {
					drawTop += ty;
				}
			}
		}
		else {
			mLastOverScrollX = 0;
			mLastOverScrollY = 0;
			if (mImage[0] != null) {
				// 現在のページ番号を保存
				mOldPage = mImage[0].Page;
			}
		}
		// ピンチイン/アウト中
		if (pinchsel > 0) {
			// 画面の描画位置
			mDrawRect.set(0, 0, cx, cy);
			// ズームの描画
			drawScaling(canvas, mDrawRect, cx / 2, cy / 2, pinchsel, pseLand);
		}
		else {
			// ピンチイン/アウトしていない
			// ■■■ 通常時の画面描画
			Canvas bmpCanvas = obtainWorkCanvas(canvasBmp);
			if (bmpCanvas == null) {
				return;
			}
			bmpCanvas.drawColor(mMgnColor);

			int prevPage = -1;
			int nextPage = -1;
			// 前のページと次のページのページ番号を求める
			if (mImage[0] != null && mImage[1] == null) {
				prevPage = mImage[0].Page - 1;
				nextPage = mImage[0].Page + 1;
			}
			if (mImage[0] == null && mImage[1] != null) {
				prevPage = mImage[1].Page - 1;
				nextPage = mImage[1].Page + 1;
			}
			if (mImage[0] != null && mImage[1] != null) {
				prevPage = Math.min(mImage[0].Page, mImage[1].Page) - 1;
				nextPage = Math.max(mImage[0].Page, mImage[1].Page) + 1;
			}
			int prev2Page = prevPage - 1;
			int next2Page = nextPage + 1;

			// 「スクロールで前後のページへ移動」の設定が有効のとき
			if (mScrlNext && effect == 3) {
				mScrlNextStop = false;

				if ((mOverScrollX > 0 && !mTateyomi) || (mOverScrollY > 0 && mTateyomi)) {
					if (mPageWay == DEF.PAGEWAY_RIGHT && !mTateyomi) {
						if (nextPage >= mImageManager.length()) {
							mScrlNextStop = true;
						}
					}
					else if (prevPage < 0) {
						mScrlNextStop = true;
					}
				}
				if ((mOverScrollX < 0 && !mTateyomi) || (mOverScrollY < 0 && mTateyomi)) {
					if (mPageWay == DEF.PAGEWAY_RIGHT && !mTateyomi) {
						if (prevPage < 0) {
							mScrlNextStop = true;
						}
					}
					else if (nextPage >= mImageManager.length()) {
						mScrlNextStop = true;
					}
				}

				if (!mPageLock) {	// ページロック中じゃなければ
					// 現在のページ幅合計以上移動したら前後のページに移動する
					if (((mOverScrollX > drawWidthSum || mOverScrollX > mDispWidth) && !mTateyomi)
						|| (mOverScrollY > drawHeightMax && mTateyomi)) {
						mPageLock = true;
						if (mPageWay == DEF.PAGEWAY_RIGHT && !mTateyomi) {
							if (nextPage <= mImageManager.length()) {
								sendPrevNextPageMessage(NEXTPAGE);
							}
						}
						else if (prevPage >= 0) {
							sendPrevNextPageMessage(PREVPAGE);
						}
					}
					if (((mOverScrollX < -drawWidthSum || mOverScrollX < -mDispWidth) && !mTateyomi)
						|| (mOverScrollY < -drawHeightMax && mTateyomi)) {
						mPageLock = true;
						if (mPageWay == DEF.PAGEWAY_RIGHT && !mTateyomi) {
							if (prevPage >= 0) {
								// ページめくりを中から呼び出すとサーフェスビューが例外を出すので外部からの呼び出しへ変更した
								sendPrevNextPageMessage(PREVPAGE);
							}
						}
						else if (nextPage <= mImageManager.length()) {
							// ページめくりを中から呼び出すとサーフェスビューが例外を出すので外部からの呼び出しへ変更した
							sendPrevNextPageMessage(NEXTPAGE);
						}
					}
				}

				// ページ番号が変わったときにスクロールが超過したままなら超過分を再計算する
				if (mImage[0] != null && mImage[0].Page != mCurrentPage) {
					if (mOverScrollX > 0) {
						mOverScrollX = mOverScrollX - Math.min(drawWidthSum, cx);
					}
					else if (mOverScrollX < 0) {
						mOverScrollX = mOverScrollX + Math.min(drawWidthSum, cx);
					}
					if (mOverScrollY > 0) {
						mOverScrollY = mOverScrollY - Math.min(drawHeightMax, cy);
					}
					else if (mOverScrollY < 0) {
						mOverScrollY = mOverScrollY + Math.min(drawHeightMax, cy);
					}
					mCurrentPage = mImage[0].Page;
					mPageLock = false;
				}

				// スクロール量が超過している分だけ描画する位置をずらす
				if (!pseLand) {
					drawLeft += mOverScrollX;
					drawTop += mOverScrollY;
				}
				else {
					drawTop = mOverScrollX;
				}
			}

			int dl;
			int dt;
			int[] gradColors = getPageTransitionGradColors(mMgnColor);
			GradientDrawable prevGrad = null;
			GradientDrawable nextGrad = null;
			boolean useMask = !mViewNext && (mOverScrollX == 0 || mOverScrollY == 0);
			boolean useGrad = (mScrlNext && !mScrlNextStop) && effect == 3 && (mOverScrollX == 0 || mOverScrollY == 0) && mViewNext && mNextFilter;

			if ((mScrlNext && !mScrlNextStop) && effect == 3) {
				// 前のページを表示用Bitmapに書き込む
				if (prevPage >= 0 && prevPage < mImageManager.length()) {
					ImageData prevImage = mImageManager.getImageData(prevPage);
					if (prevImage != null) {
						if (mPageWay == DEF.PAGEWAY_RIGHT) {
							// 右開き
							if (!pseLand) {
								// 横持ち
								if (mTateyomi) {
									dl = drawLeft;
									dt = drawTop - prevImage.SclHeight;
								}
								else {
									dl = drawLeft + drawWidthSum;
									dt = drawTop + ((drawHeightMax - prevImage.SclHeight) / 2);
								}
							}
							else {
								// 縦持ち
								dl = cy - drawTop - prevImage.SclHeight + ((drawHeightMax - prevImage.SclHeight) / 2);
								dt = drawLeft + drawWidthSum;
							}
						}
						else {
							// 左開き
							if (!pseLand) {
								// 横持ち
								if (mTateyomi) {
									dl = drawLeft;
									dt = drawTop + drawHeightMax;
								}
								else {
									dl = drawLeft - prevImage.SclWidth;
									dt = drawTop;
								}
							}
							else {
								// 縦持ち
								dl = cy - drawTop - prevImage.SclHeight;
								dt = drawLeft - prevImage.SclWidth;
							}
						}
						CallImgLibrary.ImageDraw(mActivity, mHandler, mCacheIndex, prevImage.Page, prevImage.HalfMode, dl, dt, canvasBmp);
					}
				}

				// ２つ前のページを表示用Bitmapに書き込む
				if (prev2Page >= 0 && prev2Page < mImageManager.length()) {
					ImageData prevImage = mImageManager.getImageData(prevPage);
					ImageData prev2Image = mImageManager.getImageData(prev2Page);
					if (prevImage != null && prev2Image != null) {
						if (mPageWay == DEF.PAGEWAY_RIGHT) {
							// 右開き
							if (!pseLand) {
								// 横持ち
								if (mTateyomi) {
									dl = drawLeft;
									dt = drawTop - prevImage.SclHeight - prev2Image.SclHeight;
								}
								else {
									dl = drawLeft + drawWidthSum + prevImage.SclWidth;
									dt = drawTop + ((drawHeightMax - prev2Image.SclHeight) / 2);
								}
							}
							else {
								// 縦持ち
								dl = cy - drawTop - prev2Image.SclHeight + ((drawHeightMax - prev2Image.SclHeight) / 2);
								dt = drawLeft + drawWidthSum + prevImage.SclWidth;
							}
						}
						else {
							// 左開き
							if (!pseLand) {
								// 横持ち
								if (mTateyomi) {
									dl = drawLeft;
									dt = drawTop + drawHeightMax + prevImage.SclHeight;
								}
								else {
									dl = drawLeft - prevImage.SclWidth - prev2Image.SclWidth;
									dt = drawTop;
								}
							}
							else {
								// 縦持ち
								dl = cy - drawTop - prev2Image.SclHeight;
								dt = drawLeft - prevImage.SclWidth - prev2Image.SclWidth;
							}
						}
						CallImgLibrary.ImageDraw(mActivity, mHandler, mCacheIndex, prev2Image.Page, prev2Image.HalfMode, dl, dt, canvasBmp);
					}
				}

				// 次のページを表示用Bitmapに書き込む
				if (nextPage >= 0 && nextPage < mImageManager.length()) {
					ImageData nextImage = mImageManager.getImageData(nextPage);
					if (nextImage != null) {
						if (mPageWay == DEF.PAGEWAY_RIGHT) {
							// 右開き
							if (!pseLand) {
								// 横持ち
								if (mTateyomi) {
									dl = drawLeft;
									dt = drawTop + drawHeightMax;
								}
								else {
									dl = drawLeft - nextImage.SclWidth;
									dt = drawTop + ((drawHeightMax - nextImage.SclHeight) / 2);
								}
							}
							else {
								// 縦持ち
								dl = cy - drawTop - nextImage.SclHeight;
								dt = drawLeft - nextImage.SclWidth + ((drawHeightMax - nextImage.SclHeight) / 2);
							}
						}
						else {
							// 左開き
							if (!pseLand) {
								// 横持ち
								if (mTateyomi) {
									dl = drawLeft;
									dt = drawTop - nextImage.SclHeight;
								}
								else {
									dl = drawLeft + drawWidthSum;
									dt = drawTop;
								}
							}
							else {
								// 縦持ち
								dl = cy - drawTop - nextImage.SclHeight;
								dt = drawLeft + drawWidthSum;
							}
						}
						CallImgLibrary.ImageDraw(mActivity, mHandler, mCacheIndex, nextImage.Page, nextImage.HalfMode, dl, dt, canvasBmp);
					}
				}

				// 2つ次のページを表示用Bitmapに書き込む
				if (next2Page >= 0 && next2Page < mImageManager.length()) {
					ImageData nextImage = mImageManager.getImageData(nextPage);
					ImageData next2Image = mImageManager.getImageData(next2Page);
					if (nextImage != null && next2Image != null) {
						if (mPageWay == DEF.PAGEWAY_RIGHT) {
							// 右開き
							if (!pseLand) {
								// 横持ち
								if (mTateyomi) {
									dl = drawLeft;
									dt = drawTop + drawHeightMax + nextImage.SclHeight;
								}
								else {
									dl = drawLeft - nextImage.SclWidth - next2Image.SclWidth;
									dt = drawTop + ((drawHeightMax - next2Image.SclHeight) / 2);
								}
							}
							else {
								// 縦持ち
								dl = cy - drawTop - next2Image.SclHeight + ((drawHeightMax - next2Image.SclHeight) / 2);
								dt = drawLeft - nextImage.SclWidth - next2Image.SclWidth;
							}
						}
						else {
							// 左開き
							if (!pseLand) {
								// 横持ち
								if (mTateyomi) {
									dl = drawLeft;
									dt = drawTop - nextImage.SclHeight - next2Image.SclHeight;
								}
								else {
									dl = drawLeft + drawWidthSum + nextImage.SclWidth;
									dt = drawTop;
								}
							}
							else {
								// 縦持ち
								dl = cy - drawTop - next2Image.SclHeight;
								dt = drawLeft + drawWidthSum + nextImage.SclWidth;
							}
						}
						CallImgLibrary.ImageDraw(mActivity, mHandler, mCacheIndex, next2Image.Page,
							next2Image.HalfMode, dl, dt, canvasBmp);
					}
				}
			}
			// 左ページを表示用Bitmapに書き込む
			if (mImage[1] != null && !mTateyomi) {
				if (!pseLand) {
					// 横持ち
					dl = drawLeft;
					dt = drawTop;
				}
				else {
					// 縦持ち
					dl = cy - drawTop - drawHeight1;
					dt = drawLeft;
				}
				CallImgLibrary.ImageDraw(mActivity, mHandler, mCacheIndex, mImage[1].Page, mImage[1].HalfMode, dl, dt, canvasBmp);
			}

			// 右ページを表示用Bitmapに書き込む
			if (mImage[0] != null) {
				if (!pseLand) {
					// 横持ち
					if (mTateyomi) {
						dl = drawLeft;
						dt = drawTop;
					}
					else {
						dl = drawLeft + drawWidthSum - drawWidth0;
						dt = drawTop;
					}
				}
				else {
					// 縦持ち
					dl = cy - drawTop - drawHeight0;
					dt = drawLeft + drawWidthSum - drawWidth0;
				}
				CallImgLibrary.ImageDraw(mActivity, mHandler, mCacheIndex, mImage[0].Page, mImage[0].HalfMode, dl, dt, canvasBmp);
			}

			if (useMask) {
				mPrevMaskDrawable.getPaint().setColor(mMgnColor);
				mNextMaskDrawable.getPaint().setColor(mMgnColor);
				if (!pseLand) {
					// 横持ち
					dl = drawLeft;
					dt = drawTop;
					if (mTateyomi) {
						mWorkRect.set(0, 0, cx, dt);
					}
					else {
						mWorkRect.set(0, 0, dl, cy);
					}
					mPrevMaskDrawable.setBounds(mWorkRect);

					if (mTateyomi) {
						mWorkRect.set(0, drawTop + drawHeightMax, cx, cy);
					}
					else {
						mWorkRect.set(drawLeft + drawWidthSum, 0, cx, cy);
					}
					mNextMaskDrawable.setBounds(mWorkRect);
				}
				else {
					// 縦持ち
					dl = cy - drawTop - drawHeight1;
					dt = drawLeft;
					mWorkRect.set(0, 0, dt, cy);
					mPrevMaskDrawable.setBounds(mWorkRect);

					mWorkRect.set(0, drawLeft + drawWidthSum, cx, cy);
					mNextMaskDrawable.setBounds(mWorkRect);
				}
			}
			// 「スクロールで前後のページへ移動」の設定が有効かつ、スクロール量超過していないなら前後のページにグラデーションを重ねる
			// グラデーションOFFの時は表示しない
			else if (useGrad) {
				if (!pseLand) {
					// 横持ち
					dl = drawLeft;
					dt = drawTop;
					if (mTateyomi) {
						prevGrad = obtainPageGrad(true, GradientDrawable.Orientation.BOTTOM_TOP, gradColors);
						mWorkRect.set(0, 0, cx, dt);
					}
					else {
						prevGrad = obtainPageGrad(true, GradientDrawable.Orientation.RIGHT_LEFT, gradColors);
						mWorkRect.set(0, 0, dl, cy);
					}
					prevGrad.setBounds(mWorkRect);

					if (mTateyomi) {
						nextGrad = obtainPageGrad(false, GradientDrawable.Orientation.TOP_BOTTOM, gradColors);
						mWorkRect.set(0, drawTop + drawHeightMax, cx, cy);
					}
					else {
						nextGrad = obtainPageGrad(false, GradientDrawable.Orientation.LEFT_RIGHT, gradColors);
						mWorkRect.set(drawLeft + drawWidthSum, 0, cx, cy);
					}
					nextGrad.setBounds(mWorkRect);
				}
				else {
					// 縦持ち
					dl = cy - drawTop - drawHeight1;
					dt = drawLeft;
					prevGrad = obtainPageGrad(true, GradientDrawable.Orientation.BOTTOM_TOP, gradColors);
					mWorkRect.set(0, 0, dt, cy);
					prevGrad.setBounds(mWorkRect);

					nextGrad = obtainPageGrad(false, GradientDrawable.Orientation.TOP_BOTTOM, gradColors);
					mWorkRect.set(0, drawLeft + drawWidthSum, cx, cy);
					nextGrad.setBounds(mWorkRect);
				}
			}

			if (mViewSw) {
				// アニメーションを表示中は塗りつぶす
				paint.setColor(mMgnColor);
				// 塗りつぶし
				bmpCanvas.drawRect(0, 0, canvasBmp.getWidth(), canvasBmp.getHeight(), paint);
				canvas.drawBitmap(canvasBmp, 0, 0, null);
			}
			else if (effectRate == 0.0f) {
				// 作成した画像を表示
				canvas.drawBitmap(canvasBmp, 0, 0, null);
				if (useMask) {
					mPrevMaskDrawable.draw(canvas);
					mNextMaskDrawable.draw(canvas);
				}
				// 「スクロールで前後のページへ移動」の設定が有効かつ、スクロール量超過していないなら前後のページにグラデーションを重ねる
				if ((mScrlNext && !mScrlNextStop) && effect == 3
					&& (mOverScrollX == 0 || mOverScrollY == 0) && mViewNext) {
					if (prevGrad != null) {
						prevGrad.draw(canvas);
					}
					if (nextGrad != null) {
						nextGrad.draw(canvas);
					}
				}
			}
			else {
				Paint bmpPaint = null;
				if (effect == 2) {	// ページめくりフェードイン
					scrollReset();
					bmpPaint = mAlphaPaint;
					// 戻る方向は effectRate が負(-1→0)になるので絶対値で透明度を決める
					bmpPaint.setAlpha((int) (255 * (1.0f - Math.abs(effectRate))));
				}
				canvas.drawBitmap(canvasBmp, 0, 0, bmpPaint);
			}
		}

		if (pseLand) {
			int pos = Math.min(cx, cy) / 2;
			canvas.rotate(90.0f, pos, pos);
		}

		if (pinchsel == 0) {
			// 任意サイズ変更中ではない
			// 中央のすき間 / 中央影
			drawCenterGapAndShadow(canvas, paint, drawLeft, drawTop, drawWidth0, drawWidth1, drawHeight1, drawWidthSum, drawHeightMax);
   			// オーバースクロール
			//「スクロールで前後のページへ移動」の設定が無効のときスクロール量が超過していれば、引っ張りエフェクトを表示
			drawOverScrollEdge(canvas, cx, cy);
			// ルーペ機能/ズームの描画
			drawLoupeFrameAndContent(canvas, zoomMode, cx, cy, touchX, touchY);
		}
		// ガイド表示
		if (mGuideView != null) {
			mGuideView.draw(canvas, cx, cy);
		}

		if (didSaveFlip && effectRate != 0.0f) {
			if ((!mScrlNext || mScrlNextStop) || mOverScrollX == 0 || mOverScrollY == 0) {
				canvas.restore();
			}
		}

		if (mViewTapSw) {
			// タップ操作の設定を表示
			TouchPanelView.SetViewArea(mDispWidth, mDispHeight);
			TouchPanelView.Drawmain(canvas);
		}
		if (mViewFloatingIconSw) {
			TouchPanelView.FloatingIconDrawmain(canvas, mDispWidth, mDispHeight);
		}
	}

	// 余白色を設定
	public void setConfig(ImageActivity parent, int mclr, int cclr, int gclr, int vp, int mgn, int cen, int sdw, int zom, int way, int sway, int srngw, int srngh, boolean pr, boolean ne, boolean fit, boolean cmgn, boolean csdw, boolean psel, int effect, boolean scrlNext, boolean viewNext, boolean nextFilter, int displayposition, int scrollmode, boolean inertiacroll, boolean reduced){
		mParentAct = parent;
		mMgnColor  = mclr;
		mCenColor  = cclr;
		mGuiColor  = gclr;
		mViewPoint = vp;
		mMargin    = mgn;
		if (cmgn) {
			mCenter    = cen;
		}
		else {
			mCenter    = 0;
		}
		mShadow    = sdw;
		mZoomType  = zom;
		mPrevRev   = pr;
		mIsMargin  = cmgn;
		mIsShadow  = csdw;
		mPseLand   = psel;
		mPageWay   = way;
		mScrlWay   = sway;
		mScrlRangeW = srngw;
		mScrlRangeH = srngh;
		mEffect = effect;
		mScrlNext = scrlNext;
		mViewNext = viewNext;
		mNextFilter = nextFilter;
		mDisplayPosition = displayposition;
		mScrollMode = scrollmode;
		// スクロールページ移動方向切り替え
		mTateyomi = (mScrollMode == 1) ? true : false;
		// スクロール位置をリセット
		mOverScrollX = 0;
		mOverScrollY = 0;
		// 慣性スクロールの設定
		mInertiaScroll = inertiacroll;
		mReduced = reduced;
		// すでにサイズが確定している場合は、必要に応じて背面/作業用Bitmapを同期
		int w = getWidth();
		int h = getHeight();
		if (w > 0 && h > 0) {
			synchronized (mBitmapLock) {
				mBackBitmap = ensureBitmapSize(mBackBitmap, w, h);
				mCanvasBitmap = ensureBitmapSize(mCanvasBitmap, w, h);
			}
		}
	}

	public void setLoupeConfig(int size) {
		mLoupeSize = size;
		return;
	}

	// 回転モード反映
	public void setRotate(int rot) {
		mRotate = rot;
		return;
	}

	// ガイド表示用クラス
	public void setGuideView(GuideView view) {
		mGuideView = view;
		view.setParentView(this);
		view.setUpdateListear(this);
	}

	// ガイド表示用クラス
	public void setImageManager(ImageManager imgMgr) {
		mImageManager = imgMgr;
		mCacheIndex = mImageManager.getCacheIndex();
	}

	public void createBackground(boolean flag) {
		// 一時保存モード
		if (flag) {
			// ローディング前の待避
			if (mBackBitmap != null) {
				Canvas canvas = new Canvas(mBackBitmap);
				draw(canvas, true);
			}
		}
		else {
			// ページ移動終了
		}
		mIsBackDraw = flag;
	}

	// エフェクト処理
	private volatile long mDbgEffectZeroAt = 0;	// 診断用: 効果の割合を0にした時刻(効果中は0)

	public void setEffectRate(float rate) {
		mDbgEffectZeroAt = (rate == 0.0f) ? SystemClock.uptimeMillis() : 0;
		mEffectRate = rate;
		updateNotify();
	}

	private int mSetPage = -1;			// 最後に setImageBitmap() で設定したページ番号
	private boolean mPageBackHint = false;	// 直近のページ送りが「戻る」操作だったか

	/**
	 * 直近のページ送りが「戻る」操作かを通知する(setImageBitmap() の直前に呼ぶ)。
	 * ページ番号が変わらないめくり(分割表示の前半/後半)の向きの判定に使う。
	 */
	public void setPageBack(boolean back) {
		mPageBackHint = back;
	}

	public void setImageBitmap(ImageData[] bm) {
		if (bm != null && bm[0] != null) {
			// めくる向きを、直前に設定したページとの比較で決める
			int page = bm[0].Page;
			boolean move;
			if (page != mSetPage) {
				move = page > mSetPage;
			}
			else {
				// 同じページ番号(分割表示の前半/後半など)は操作の向きに従う
				move = !mPageBackHint;
			}
			if (move != mMove) {
				Logcat.w(Logcat.LOG_LEVEL_WARN, "[DBG] めくり方向の切替. 進む=" + move + " page=" + page + " 前回=" + mSetPage + " 戻る操作=" + mPageBackHint);
			}
			mMove = move;
			mSetPage = page;
		}
		if (bm != null) {
			mImage[0] = bm[0];
			mImage[1] = bm[1];
		}
		else {
			mImage[0] = null;
			mImage[1] = null;
		}
	}

	/**
	 * 画面サイズ変更時の通知
	 * @param w, h, oldw, oldh
	 */
	protected void onSizeChanged(int w, int h, int oldw, int oldh){
		int logLevel = Logcat.LOG_LEVEL_WARN;
		super.onSizeChanged(w, h, oldw, oldh);
		if (w <= 0 || h <= 0) {
			return;
		}

		// 描画スレッドを一時停止してからビットマップ差し替えを行うと競合を防ぎやすい
		lockDraw();
		try {
			synchronized (mBitmapLock) {
				mBackBitmap = ensureBitmapSize(mBackBitmap, w, h);
				if (mBackBitmap != null && !mBackBitmap.isRecycled()) {
					Canvas backCanvas = new Canvas(mBackBitmap);
					backCanvas.drawColor(mMgnColor);
				}

				mCanvasBitmap = ensureBitmapSize(mCanvasBitmap, w, h);
				if (mCanvasBitmap != null && !mCanvasBitmap.isRecycled()) {
					Canvas workCanvas = new Canvas(mCanvasBitmap);
					workCanvas.drawColor(mMgnColor);
				}
			}

			if (!mPseLand) {
				mDispWidth = w;
				mDispHeight = h;
			}
			else {
				mDispWidth = h;
				mDispHeight = w;
			}

			// リサイズ処理
			if (mParentAct != null) {
				mParentAct.setImageViewSize(mDispWidth, mDispHeight);
			}
			updateOverSize(true);
		}
		finally {
			unlockDraw();
		}
	
		updateNotify();
	}

	// 画面サイズの更新
	public void updateScreenSize() {
		int w = getWidth();
		int h = getHeight();
		if (w == 0 || h == 0) {
			return;
		}
		onSizeChanged(w, h, 0, 0);
	}

	public void updateOverSize(boolean isPageBack, boolean isResize) {
		mIsPageBack = isPageBack;
		// 座標の保存を初回起動時に戻す(ページめくりとピンチズーム時はここへ飛んでくる)
		mInitalizeWidth = false;
		mInitalizeHeight = false;
		updateOverSize(isResize);
	}

	public void updateOverSize(boolean isResize) {
		int disp_x = mDispWidth;
		int disp_y = mDispHeight;

		if (mImage[0] == null && mImage[1] == null) {
			return;
		}

		float resRateX = 0.0f;
		float resRateY = 0.0f;
		if (isResize && mDrawWidthSum > 0 && mDrawHeightMax > 0) {
			// 現在の表示位置を原寸位置で記憶
			resRateX = ((float) disp_x / 2.0f - mDrawLeft) / (float) mDrawWidthSum;
			resRateY = ((float) disp_y / 2.0f - mDrawTop) / (float) mDrawHeightMax;
		}

		// 拡大縮小後のサイズ
		// ImageManagerクラスで算出済み
		int drawWidth0 = mImage[0].SclWidth;
		int drawHeight0 = mImage[0].SclHeight;
		int drawWidth1 = (mImage[1] != null) ? mImage[1].SclWidth : 0;
		int drawHeight1 = (mImage[1] != null) ? mImage[1].SclHeight : 0;

		int drawWidthSum = drawWidth0 + drawWidth1 + (drawWidth1 > 0 ? mCenter : 0);
		int drawHeightMax = Math.max(drawHeight0, drawHeight1);

		int view_x = drawWidthSum;
		int view_y = drawHeightMax;

		mMgnLeft = 0;
		mMgnRight = 0;
		if (disp_x < view_x) {
			mMgnLeft = mMargin;
			mMgnRight = mMargin;
		}
		else if (disp_x > view_x) {
			mMgnLeft = (disp_x - view_x) / 2;
			mMgnRight = (disp_x - view_x) - mMgnLeft;
		}

		mMgnTop = 0;
		mMgnBottom = 0;
		if (disp_y < view_y) {
			mMgnTop = mMargin;
			mMgnBottom = mMargin;
		}
		else if (disp_y > view_y) {
			mMgnTop = (disp_y - view_y) / 2;
			mMgnBottom = (disp_y - view_y) - mMgnTop;
		}

		// イメージ表示位置
		mDrawWidth[0] = drawWidth0;
		mDrawWidth[1] = drawWidth1;
		mDrawWidthSum = drawWidthSum;
		mDrawHeight[0] = drawHeight0;
		mDrawHeight[1] = drawHeight1;
		mDrawHeightMax = drawHeightMax;

		float rawLeft;
		float rawTop;
		if (isResize) {
			rawLeft = ((float) disp_x / 2.0f) - (drawWidthSum * resRateX);
			rawTop = ((float) disp_y / 2.0f) - (drawHeightMax * resRateY);
		}
		else {
			if (mViewPoint == DEF.VIEWPT_CENTER) {
				rawLeft = (disp_x - view_x) / 2.0f;
				rawTop = (disp_y - view_y) / 2.0f;
			}
			else {
				boolean isLeft = (mViewPoint == DEF.VIEWPT_LEFTTOP || mViewPoint == DEF.VIEWPT_LEFTBTM);
				boolean isTop = (mViewPoint == DEF.VIEWPT_LEFTTOP || mViewPoint == DEF.VIEWPT_RIGHTTOP);

				if (mPageWay != 0) {
					// ページ方向が左表紙の場合は左へ移動
					isLeft = true;
				}

				if (mIsPageBack) {
					// ページ戻り時は画面下に移動
					isTop = false;
					if (mPrevRev) {
						// ページ戻り時の左右位置反転は左右逆
						isLeft = !isLeft;
					}
				}

				if (mTateyomi && mOverScrollY != 0) {
					// 縦スクロール移動では中心に表示する
					rawLeft = (disp_x - view_x) / 2.0f;
				}
				else if (isLeft) {
					rawLeft = mMgnLeft;
				}
				else {
					rawLeft = disp_x - view_x - mMgnRight;
				}

				if (isTop) {
					rawTop = mMgnTop;
				}
				else {
					rawTop = disp_y - view_y - mMgnBottom;
				}
			}
		}

		// 画面の表示位置が設定されていればマージンを無視して画面端に設定する
		int drawLeft = Math.round(clampDrawLeft(rawLeft, disp_x, drawWidthSum, mMgnLeft, mMgnRight));
		int drawTop = Math.round(clampDrawTop(rawTop, disp_y, drawHeightMax, mMgnTop, mMgnBottom));

		// 更新手前の座標を保存
		BackupPosition(true, drawLeft, drawTop);
		mDrawLeft = drawLeft;
		mDrawTop = drawTop;

		Logcat.w(Logcat.LOG_LEVEL_WARN, "表示位置の決定. resize=" + isResize + " disp=" + disp_x + "x" + disp_y
			+ " view=" + view_x + "x" + view_y + " drawLeft=" + drawLeft + " drawTop=" + drawTop
			+ " mgnTop=" + mMgnTop + " mgnBottom=" + mMgnBottom + " viewPoint=" + mViewPoint
			+ " pos=" + mDisplayPosition + " pageBack=" + mIsPageBack);

 		// ページ送り位置の設定
		setScrollPos();
	}

	public int checkFlick() {
		int overX = mOverScrollX;
		int overY = mOverScrollY;
		// 「スクロールで前後のページへ移動」の設定が無効なら、指をあげたらスクロール超過をリセットする
		if (!mScrlNext || mScrlNextStop) {
			mOverScrollX = 0;
			mOverScrollY = 0;
		}
		if (checkFlick(overX, mOverScrollMax)) {
			// 100% 以上引っ張っているとき
			// mLastAttenuate = null;
			return overX;
		}
		if (checkFlick(overY, mOverScrollMax)) {
			// 100% 以上引っ張っているとき
			// mLastAttenuate = null;
			return overY;
		}
		return 0;
	}

	private boolean checkFlick(int x, int max) {
		if (max == 0) {
			return false;
		}
		return (Math.abs(x) * 100 / max >= 90);
	}

	public void scrollReset() {
		mOverScrollX = 0;
		mOverScrollY = 0;
		mMomentiumMsg = null;
	}

	public boolean getPageLock() {
		return mPageLock;
	}

	/**
	 * スクロールの停止
	 */
	public void scrollStop() {
		mMomentiumGeneration++;
		mMomentiumMsg = null;
	}

	public void scrollStart(float x, float y, int flickWidth, int scroll) {
		// スクロールで前後のページへ移動が有効なら、スクロール超過をリセットしない
		if (!mScrlNext  || mScrlNextStop) {
			mOverScrollX = 0;
			mOverScrollY = 0;
		}
		mOverScrollMax = flickWidth * scroll;
		mMomentiumMsg = null;
	}

	/**
	 * 慣性スクロールの開始
	 * @param x      開始X位置
	 * @param y      開始Y位置
	 * @param scroll スクロール倍率
	 * @param sx     x方向速度
	 * @param sy     y方向速度
	 * @param time   開始時間
	 */
	public void momentiumStart(float x, float y, int scroll, float sx, float sy, int term, int mode) {
		if (Math.abs(sx) < 2 && Math.abs(sy) < 2) {
			return;
		}
		mMomentiumX = sx * MOMENTIUM_TERM / term;
		mMomentiumY = sy * MOMENTIUM_TERM / term;
		mMomentiumTime = SystemClock.uptimeMillis();
		mMomentiumNum = 0;
		if (mode == DEF.MAX_MOMENTMODE) {
			// 減速しない
			mMomentDrain = 0;
		}
		else {
			// 減速なし
			mMomentDrain = mode;
		}

		int gen = ++mMomentiumGeneration;
		mHandler.removeMessages(HMSG_MOMENTIUM);
		Message msg = mHandler.obtainMessage(HMSG_MOMENTIUM, scroll, gen);
		mMomentiumMsg = msg;
		mHandler.sendMessageAtTime(msg, mMomentiumTime + MOMENTIUM_TERM);
	}

	/**
	 * 画像をスクロールさせます。
	 *
	 * @param	x	X軸の移動量
	 * @param	y	Y軸の移動量
	 * @param	scroll	スクロール倍率
	 * @param	flag	オーバースクロールを計算する
	 */
	public void scrollMoveAmount(float x, float y, int scroll, boolean flag) {
		int logLevel = Logcat.LOG_LEVEL_WARN;
		scrollMove(x, y, scroll, flag);
	}

	/**
	 * 画像をスクロールさせます。
	 *
	 * @param	x	x方向の移動量
	 * @param	y	y方向の移動量
	 * @param	scroll	スクロール倍率
	 */
	public void scrollMove(float x, float y, int scroll, boolean flag) {
		boolean fUpdate = false;

		if (x == 0 && y == 0) {
			return;
		}

		float orgLeft = mDrawLeft;
		float orgTop = mDrawTop;
		float moveX = (x * scroll) + mOverScrollX;
		float moveY = (y * scroll) + mOverScrollY;

		// 画面の表示位置が設定されていればマージンを無視して画面端に設定する
		float left = clampDrawLeft(mDrawLeft + moveX, mDispWidth, mDrawWidthSum, mMgnLeft, mMgnRight);
		float top = clampDrawTop(mDrawTop + moveY, mDispHeight, mDrawHeightMax, mMgnTop, mMgnBottom);

		if (left != mDrawLeft || top != mDrawTop) {
			mDrawLeft = left;
			mDrawTop = top;
			fUpdate = true;
		}

		if (flag) {
			// スクロール超過量を設定
			if (mTateyomi) {
				mOverScrollY = (int) (moveY - (mDrawTop - orgTop));
				mOverScrollX = 0;
			}
			else {
				mOverScrollX = (int) (moveX - (mDrawLeft - orgLeft));
				mOverScrollY = 0;
			}

			if (!mScrlNext || mScrlNextStop) {
				// スクロールで前後のページへ移動が無効ならスクロール量を減衰キャンセルさせる
				if (Math.abs(mOverScrollX) > mOverScrollMax) {
					mOverScrollX = mOverScrollMax * (mOverScrollX > 0 ? 1 : -1);
				}
				if (Math.abs(mOverScrollY) > mOverScrollMax) {
					mOverScrollY = mOverScrollMax * (mOverScrollY > 0 ? 1 : -1);
				}
				if (mOverScrollX != 0 || mOverScrollY != 0) {
					// 減衰開始
					attenuate();
					// 描画
					fUpdate = true;
				}
			}
		}

		if (fUpdate) {
			// 更新後の座標を保存
			BackupPosition(false, 0, 0);
		}
		updateNotify();
	}

	// スクロールの中間位置を計算
	public void setScrollPos()
	{
		int x_cnt;
		int y_cnt;
		int x_gap = mDispWidth / 64;
		int y_gap = mDispHeight / 64;
		int gap = x_gap <= y_gap ? x_gap : y_gap;
		int x_pos[][];
		int y_pos[];

		// スクロール量は最大でも画面の2/3
		int max_scroll_x = mDispWidth * mScrlRangeW / 100;
		int max_scroll_y = mDispHeight * mScrlRangeH / 100;

		boolean y_top_stop = false;
		boolean y_bottom_stop = false;
		boolean x_left_stop = false;
		boolean x_right_stop = false;

		// 画面の表示位置が設定されていればマージンを無視して画面端に設定する
		if ((mDisplayPosition == POS_TOP || mDisplayPosition == POS_TOP_LEFT || mDisplayPosition == POS_TOP_RIGHT) && (mMgnTop > 0)) {
			y_top_stop = true;
		}
		if ((mDisplayPosition == POS_BOTTOM || mDisplayPosition == POS_BOTTOM_LEFT || mDisplayPosition == POS_BOTTOM_RIGHT) && (mMgnBottom > 0)) {
			y_bottom_stop = true;
		}
		if ((mDisplayPosition == POS_LEFT || mDisplayPosition == POS_TOP_LEFT || mDisplayPosition == POS_BOTTOM_LEFT) && (mMgnLeft > 0)) {
			x_left_stop = true;
		}
		if ((mDisplayPosition == POS_RIGHT || mDisplayPosition == POS_TOP_RIGHT || mDisplayPosition == POS_BOTTOM_RIGHT) && (mMgnRight > 0)) {
			x_right_stop = true;
		}

		if (mDrawWidthSum <= mDispWidth) {
			// 画面幅より大
			x_cnt = 1;
			x_pos = new int [1][];
			x_pos[0] = new int[1];
			if (x_left_stop) {
				// 画面左端で停止
				x_pos[0][0] = 0;
			}
			else if (x_right_stop) {
				// 画面右端で停止
				x_pos[0][0] = - (mMgnLeft + mMgnRight);
			}
			else {
				x_pos[0][0] = (mDispWidth - mDrawWidthSum) / 2 * -1;
			}
		}
		else if (mDrawWidthSum > mDrawHeightMax) {
			// 見開き表示のとき
			int halfWidth = (mDrawWidthSum + 1) / 2 + mMgnRight;
			if (halfWidth > mDispWidth) {
				// 画面幅よりも余分を含めた1ページの幅が大きいときは1ページ内でスクロール
				int x_wk = (mDrawWidthSum + 1) / 2 + gap + mMgnRight - mDispWidth;
				// 最大でも2/3ページ単位でスクロール
				x_cnt = (x_wk + max_scroll_x - 1) / max_scroll_x;
				x_pos = new int [2][];
				x_pos[0] = new int[x_cnt + 1];
				x_pos[1] = new int[x_cnt + 1];

				int x_st;
				x_st = mDrawWidthSum / 2 - gap;
				for (int i = 0 ; i <= x_cnt ; i ++) {
					int idx =  x_cnt - i;
					x_pos[0][i] = x_st + x_wk * idx / x_cnt;
				}
				x_st = - mMgnLeft;
				for (int i = 0 ; i <= x_cnt ; i ++) {
					int idx =  x_cnt - i;
					x_pos[1][i] = x_st + x_wk * idx / x_cnt;
				}
			}
			else {
				// 画面幅より大
				x_cnt = 1;
				x_pos = new int [2][];
				x_pos[0] = new int[1];
				x_pos[0][0] = mDrawWidthSum + mMgnRight - mDispWidth;
				x_pos[1] = new int[1];
				x_pos[1][0] = - mMgnLeft;
			}
		}
		else {
			// 画像幅全体を均等スクロール
			int x_wk = mDrawWidthSum + mMgnLeft + mMgnRight - mDispWidth;
			// 最大でも2/3ページ単位でスクロール
			x_cnt = (x_wk + max_scroll_x - 1) / max_scroll_x;
			x_pos = new int [1][];
			x_pos[0] = new int[x_cnt + 1];

			int x_st = - mMgnLeft;
			for (int i = 0 ; i <= x_cnt ; i ++) {
				int idx =  x_cnt - i;
				x_pos[0][i] = x_st + x_wk * idx / x_cnt;
			}
		}

		if (mDrawHeightMax <= mDispHeight) {
			// 画面幅より大
			y_cnt = 1;
			y_pos = new int[y_cnt];
			if (y_top_stop) {
				// 画面上で停止
				y_pos[0] = 0;
			}
			else if (y_bottom_stop) {
				// 画面下で停止
				y_pos[0] = - (mMgnTop + mMgnBottom);
			}
			else {
				y_pos[0] = (mDispHeight - mDrawHeightMax) / 2 * -1;
			}
		}
		else {
			// 画像幅全体を均等スクロール
			int y_wk = mDrawHeightMax + mMgnTop + mMgnBottom - mDispHeight;
			// 最大でも半ページ単位でスクロール
			y_cnt = (y_wk + max_scroll_y - 1) / max_scroll_y;
			y_pos = new int[y_cnt + 1];

			int y_st = - mMgnTop;
			for (int i = 0 ; i <= y_cnt ; i ++) {
				y_pos[i] = y_st + y_wk * i / y_cnt;
			}
		}

		// 配列に記録
		int p_cnt = x_pos.length;
		x_cnt = x_pos[0].length;
		y_cnt = y_pos.length;
		mScrollPos = new Point[x_cnt * y_cnt * p_cnt];
		mScrollMove = new int[x_cnt * y_cnt * p_cnt];
		mScrollWaitReset = true;
		// 左右ページごとの設定
		for (int p = 0 ; p < p_cnt ; p ++) {
			if (mScrlWay == DEF.SCRLWAY_H) {	// 横→縦の順番
				// 縦位置の設定の設定
				for (int y = 0 ; y < y_cnt ; y ++) {
					// ページ内横位置の設定の設定
					for (int x = 0 ; x < x_cnt ; x ++) {
						if (mPageWay == DEF.PAGEWAY_RIGHT) {
							mScrollPos[p * (x_cnt * y_cnt) + (y * x_cnt) + x] = new Point(x_pos[p][x] * -1, y_pos[y] * -1);
						}
						else {
							int xx = x_cnt - x - 1;
							int pp = p_cnt - p - 1;
							mScrollPos[p * (x_cnt * y_cnt) + (y * x_cnt) + x] = new Point(x_pos[pp][xx] * -1, y_pos[y] * -1);
						}
						mScrollMove[p * (x_cnt * y_cnt) + (y * x_cnt) + x] = y;
					}
				}
			}
			else {	// 縦→横の順番
				// 横位置の設定の設定
				for (int x = 0 ; x < x_cnt ; x ++) {
					// ページ内縦位置の設定の設定
					for (int y = 0 ; y < y_cnt ; y ++) {
						if (mPageWay == DEF.PAGEWAY_RIGHT) {
							mScrollPos[p * (x_cnt * y_cnt) + (x * y_cnt) + y] = new Point(x_pos[p][x] * -1, y_pos[y] * -1);
						}
						else {
							int xx = x_cnt - x - 1;
							int pp = p_cnt - p - 1;
							mScrollPos[p * (x_cnt * y_cnt) + (x * y_cnt) + y] = new Point(x_pos[pp][xx] * -1, y_pos[y] * -1);
						}
						mScrollMove[p * (x_cnt * y_cnt) + (x * y_cnt) + y] = x;
					}
				}
			}
		}
		return;
	}

	// 次の位置へスクロールする
	public boolean setViewPosScroll(int move) {
		int logLevel = Logcat.LOG_LEVEL_WARN;
		Logcat.d(logLevel, "開始します. move=" + move);

		if (mImage[0] != null && mImage[0].Page == mOldPage) {
			mMove = (move > 0) ? true : false;
		}
		mScrollStart = SystemClock.uptimeMillis();

		//オーバースクロールとめくり方向が同じなら次のページ
		if (mOverScrollX > 0) {
			if (mPageWay == DEF.PAGEWAY_RIGHT && move > 0 ||
					mPageWay == DEF.PAGEWAY_LEFT && move < 0) {
				return false;
			}
		}

		//オーバースクロールとめくり方向が同じなら次のページ
		if (mOverScrollX < 0) {
			if (mPageWay == DEF.PAGEWAY_RIGHT && move < 0 ||
					mPageWay == DEF.PAGEWAY_LEFT && move > 0) {
				return false;
			}
		}

		if (mScrollPos == null) {
			return true;
		}

		if (mScrollPoint != null) {
			// スクロール中はキャンセル
			mDrawLeft = mScrollPoint.x;
			mDrawTop = mScrollPoint.y;
			mScrollPoint = null;
		}

		// 現在の論理位置
		int curX = (int)mDrawLeft;
		int curY = (int)mDrawTop;
		int nextIndex = -1;
		// 現在の位置に最も近い基準インデックスを特定する
		int currentIndex = -1;
		long minDistanceSq = Long.MAX_VALUE;
		for (int i = 0; i < mScrollPos.length; i++) {
			long dx = mScrollPos[i].x - curX;
			long dy = mScrollPos[i].y - curY;
			long distSq = dx * dx + dy * dy;
			if (distSq < minDistanceSq) {
				minDistanceSq = distSq;
				currentIndex = i;
			}
		}
		// moveの方向に基づいて次のインデックスを決定する
		if (currentIndex != -1) {
			nextIndex = currentIndex + (move >= 0 ? 1 : -1);
		}
		// 境界チェック
		if (nextIndex < 0 || nextIndex >= mScrollPos.length) {
			// 現在地がすでに端の座標とほぼ一致している場合のみページめくり
			// 少しでもズレている(スクロール中)なら端の座標へ吸着させる
			if (minDistanceSq < 100) {
				// 距離が近い場合
				mScrollWaitReset = true;
				return false;
			}
			else {
				// 端へ吸着
				nextIndex = (nextIndex < 0) ? 0 : mScrollPos.length - 1;
			}
		}
		// 移動先をセット
		mScrollPoint = new Point(mScrollPos[nextIndex].x, mScrollPos[nextIndex].y);
		mScrollWaitOld = mScrollWait;
		mScrollWait = mScrollMove[nextIndex];

		return true;
	}

	public boolean checkScrollWait() {
		if (mScrollWaitReset) {
			mScrollWaitReset = false;
			mScrollWaitOld = mScrollWait;
		}
		if (mScrollWait != mScrollWaitOld) {
			return true;
		}
		else {
			return false;
		}
	}

	/**
	 * 	スクロール所要時間が過ぎていればfalse
	 */
	public boolean checkScrollTime(int scrlRange) {
		boolean result = true;
		long now = SystemClock.uptimeMillis();

		if (mScrollPoint == null || mScrollStartPos == null) {
			return true;
		}

		int x_range, x_cnt;
		int y_range, y_cnt;
		int move_cnt;

		x_range = mScrollPoint.x - mScrollStartPos.x;
		y_range = mScrollPoint.y - mScrollStartPos.y;

		x_cnt = (Math.abs(x_range) + scrlRange - 1) / scrlRange;
		y_cnt = (Math.abs(y_range) + scrlRange - 1) / scrlRange;

		move_cnt = x_cnt > y_cnt ? x_cnt : y_cnt;

		if (now - mScrollStart > (long)move_cnt * DEF.INTERVAL_SCROLL_NEXT) {
			result = false;
		}
		return result;
	}

	public boolean checkScrollPoint() {
		return mScrollPoint != null;
	}

	// 小単位でスクロールしながら目的のポイントへ
	public boolean moveToNextPoint(int scrlRange){
		int logLevel = Logcat.LOG_LEVEL_WARN;
		Logcat.v(logLevel, " 開始します. scrlRange=" + scrlRange);

		int x_range, x_cnt, x_move;
		int y_range, y_cnt, y_move;
		int move_cnt;

		boolean result = true;
		if (mScrollPoint == null) {
			// 設定なし
			Logcat.v(logLevel, " 終了します. mScrollPoint == null");
			return false;
		}

		x_range = mScrollPoint.x - (int)(mDrawLeft + mOverScrollX);
		y_range = mScrollPoint.y - (int)mDrawTop;

		x_cnt = (Math.abs(x_range) + scrlRange - 1) / scrlRange;
		y_cnt = (Math.abs(y_range) + scrlRange - 1) / scrlRange;

		move_cnt = x_cnt > y_cnt ? x_cnt : y_cnt;

		if (move_cnt > 0) {
			x_move = x_range / move_cnt;
			y_move = y_range / move_cnt;


			if (mOverScrollX == 0) {
				mDrawLeft += x_move;
			}
			// オーバースクロールしている場合は、先にそちらを消費する
			else if (mOverScrollX > 0) {
				mOverScrollX += x_move;
				if (mOverScrollX < 0) {
					mDrawLeft += mOverScrollX;
					mOverScrollX = 0;
				}
			}
			else if (mOverScrollX < 0) {
				mOverScrollX += x_move;
				if (mOverScrollX > 0) {
					mDrawLeft += mOverScrollX;
					mOverScrollX = 0;
				}
			}

			if (mOverScrollY == 0) {
				mDrawTop += y_move;
			}
			// オーバースクロールしている場合は、先にそちらを消費する
			else if (mOverScrollY > 0) {
				mOverScrollY += y_move;
				if (mOverScrollY < 0) {
					mDrawTop += mOverScrollY;
					mOverScrollY = 0;
				}
			}
			else if (mOverScrollY < 0) {
				mOverScrollY += y_move;
				if (mOverScrollY > 0) {
					mDrawTop += mOverScrollY;
					mOverScrollY = 0;
				}
			}
			updateNotify();
		}
		if (move_cnt <= 1) {
			mScrollPoint = null;
			result = false;
			// 更新後の座標を保存
			BackupPosition(false, 0, 0);
		}
		Logcat.v(logLevel, " 終了します. result=" + result);
		return result;
	}

	public boolean isScrolling() {
		return mScrollPoint != null ? true : false;
	}

	public float getDrawLeft() {
		return mDrawLeft;
	}

	// ズーム用のビットマップを作成
	public void drawScaling(Canvas canvas, Rect rcDraw, int tch_x, int tch_y, int pinchsel2, boolean pseLand){
		int logLevel = Logcat.LOG_LEVEL_WARN;

		// 拡大対象位置
		int src1_cx = 0;	// 元画像でのサイズ
		int src1_cy = 0;
		int src2_cx = 0;	// 元画像でのサイズ
		int src2_cy = 0;

		int org_cy_max;
		float scale_x;
		float scale_x1;
		float scale_x2;
		float scale_y;

		float pinch_scale = pinchsel2 / 100.0f;

		float orgWidth[]  = {0, 0};
		float orgHeight[] = {0, 0};
		int offsetX = 0;

		// 半分表示の幅補正と回転対応
		if (mImage[0] != null) {
			// 回転対応
			if (mRotate == 0 || mRotate == 2) {
				orgWidth[0] = mImage[0].SclWidth;
				orgHeight[0] = mImage[0].SclHeight;
			}
			else {
				orgWidth[0] = mImage[0].SclHeight;
				orgHeight[0] = mImage[0].SclWidth;
			}
			// 幅補正
			if (mImage[0].HalfMode != 0) {
				orgWidth[0] = (orgWidth[0] + 1) / 2;
				// 開始位置
				if (mImage[0].HalfMode == 2) {
					offsetX = (int)orgWidth[0];
				}
			}
		}
		if (mImage[1] != null) {
			// 回転対応
			if (mRotate == 0 || mRotate == 2) {
				orgWidth[1] = mImage[1].SclWidth;
				orgHeight[1] = mImage[1].SclHeight;
			}
			else {
				orgWidth[1] = mImage[1].SclHeight;
				orgHeight[1] = mImage[1].SclWidth;
			}
			if (mImage[1].HalfMode != 0) {
				orgWidth[1] = (orgWidth[1] + 1) / 2;
			}
		}

		if (mImage[1] == null) {
			scale_x = (float)mImage[0].SclWidth / (float)orgWidth[0];
			scale_x1 = scale_x;
			scale_x2 = scale_x;
			org_cy_max = (int)orgHeight[0];
		}
		else {
			scale_x1 = (float)mImage[0].SclWidth / (float)orgWidth[0];
			scale_x2 = (float)mImage[1].SclWidth / (float)orgWidth[1];
			scale_x = (scale_x1 < scale_x2 ? scale_x1 : scale_x2);
			org_cy_max = (int)(orgHeight[0] > orgHeight[1] ? orgHeight[0] : orgHeight[1]);
		}
		scale_y = (float)mDrawHeightMax / (float)org_cy_max;

		// 元サイズ算出
		int view_cx = (rcDraw.right - rcDraw.left);
		int view_cy = (rcDraw.bottom - rcDraw.top);
		if (mImage[0] != null) {
			src1_cx = (int)(orgWidth[0] * view_cx / pinch_scale / mImage[0].FitWidth / 2);
			src1_cy = (int)(orgHeight[0] * view_cy / pinch_scale / mImage[0].FitHeight / 2);
		}
		if (mImage[1] != null) {
			src2_cx = (int)(orgWidth[1] * view_cx / pinch_scale / mImage[1].FitWidth / 2);
			src2_cy = (int)(orgHeight[1] * view_cy / pinch_scale / mImage[1].FitHeight / 2);
		}

		float fitScale1 = 1.0f;
		float fitScale2 = 1.0f;
		if (mImage[0] != null && mImage[1] != null && mImage[1].SclHeight == mImage[0].SclHeight) {
			// 高さを拡大していた場合は拡大率を上げる
			if (orgHeight[0] < orgHeight[1]) {
				fitScale1 = (float)orgHeight[1] / (float)orgHeight[0];
			}
			else if (orgHeight[0] > orgHeight[1]) {
				fitScale2 = (float)orgHeight[0] / (float)orgHeight[1];
			}
		}

		int cmgn = (mDrawWidth[1] == 0 ? 0 : mCenter);
		int lmgn = mDrawWidthSum > mDispWidth ? mMargin : 0;
		int rmgn = lmgn;
		int tmgn = mDrawHeightMax > mDispHeight ? mMargin : 0;
		int bmgn = tmgn;
		// タッチ位置は元画像のどこになるのか
		float pos_x[] = new float[2];
		float pos_y[] = new float[2];

		if ((mScrlNext && !mScrlNextStop) && mEffect == 3) {
			// 「スクロールで前後のページへ移動」の設定が有効ならスクロール分を補正する
			pos_x[0] = (tch_x - (mDrawLeft + mDrawWidth[1] + cmgn) - mOverScrollX) / scale_x / fitScale1;
			pos_y[0] = (tch_y - (mDrawTop) - mOverScrollY) / scale_y / fitScale1;
		}
		else {
			pos_x[0] = (tch_x - (mDrawLeft + mDrawWidth[1] + cmgn)) / scale_x / fitScale1;
			pos_y[0] = (tch_y - (mDrawTop)) / scale_y / fitScale1;
		}


		RectF rcSrc[] = new RectF[2];
		rcSrc[0] = new RectF(pos_x[0] - src1_cx + offsetX, pos_y[0] - src1_cy, pos_x[0] + src1_cx + offsetX, pos_y[0] + src1_cy);
		if (cmgn != 0) {
			int cmtn_s = (int)(cmgn / scale_x / fitScale1);
			int cmtn_d = (int)(cmtn_s * mImage[0].SclWidth / mImage[0].FitWidth / pinch_scale);
			rcSrc[0].offset((cmtn_s - cmtn_d) / 2, 0);
		}

		if (mDrawWidth[1] > 0) {
			if ((mScrlNext && !mScrlNextStop) && mEffect == 3) {
				// 「スクロールで前後のページへ移動」の設定が有効ならスクロール分を補正する
				pos_x[1] = (int)((tch_x - (mDrawLeft) - mOverScrollX) / scale_x / fitScale2);
				pos_y[1] = (int)((tch_y - (mDrawTop) - mOverScrollY) / scale_y / fitScale2);
			}
			else {
				pos_x[1] = (int)((tch_x - (mDrawLeft)) / scale_x / fitScale2);
				pos_y[1] = (int)((tch_y - (mDrawTop)) / scale_y / fitScale2);
			}
			
			rcSrc[1] = new RectF(pos_x[1] - src2_cx, pos_y[1] - src2_cy, pos_x[1] + src2_cx, pos_y[1] + src2_cy);
			if (cmgn != 0) {
				int cmtn_s = (int)(cmgn / scale_x / fitScale2);
				int cmtn_d = (int)(cmtn_s * mImage[1].SclWidth / mImage[1].FitWidth / pinch_scale);
				rcSrc[1].offset((cmtn_s - cmtn_d) / 2 * -1, 0);
			}
		}

		// はみ出したらセンタリング
		float dwidth = rcDraw.right - rcDraw.left;
		float dheight = rcDraw.bottom - rcDraw.top;
		float fwidth = mImage[0].FitWidth + (mImage[1] != null ? mImage[1].FitWidth : 0);
		float fheight = mImage[0].FitHeight;
		if (mImage[1] != null && fheight < mImage[1].FitHeight) {
			fheight = mImage[1].FitHeight;
		}
		float pwidth = fwidth * pinch_scale + cmgn;
		float pheight = fheight * pinch_scale;
		float swidth = mDrawWidthSum;
		float sheight = mDrawHeightMax;
		float pleft = tch_x - (tch_x - mDrawLeft) * pwidth / swidth;
		float ptop = tch_y - (tch_y - mDrawTop) * pheight / sheight;

		float smx = dwidth - pwidth;
		float smy = dheight - pheight;
		float pleftaft = pleft;
		float ptopaft = ptop;
		if (smx < 0) {
			if (pleft < smx - rmgn) {
				pleftaft = smx - rmgn;
			}
			else if (pleft > lmgn) {
				pleftaft = lmgn;
			}
		}
		else {
			// 画面の方が広い
			pleftaft = smx / 2;
		}
		if (smy < 0) {
			if (ptop < smy - bmgn) {
				ptopaft = smy - bmgn;
			}
			else if (ptop > tmgn) {
				ptopaft = tmgn;
			}
		}
		else {
			ptopaft = smy / 2;
		}
		float shiftx = pleft - pleftaft;
		float shifty = ptop - ptopaft;

		// 任意倍率は元画像の何倍なのか
		float pscale_x1 = orgWidth[0] / mImage[0].FitWidth / pinch_scale;
		float pscale_y1 = orgHeight[0] / mImage[0].FitHeight / pinch_scale;
		rcSrc[0].offset(shiftx * pscale_x1, shifty * pscale_y1);
		if (mDrawWidth[1] > 0) {
			float pscale_x2 = orgWidth[1] / mImage[1].FitWidth / pinch_scale;
			float pscale_y2 = orgHeight[1] / mImage[1].FitHeight / pinch_scale;

			rcSrc[1].offset(shiftx * pscale_x2, shifty * pscale_y2);
		}

		Paint paint = mDrawPaint;
		paint.setColor(mMgnColor);

		// 塗りつぶし
		Canvas bmpCanvas = new Canvas(mCanvasBitmap);
		bmpCanvas.drawRect(0, 0, mCanvasBitmap.getWidth(), mCanvasBitmap.getHeight(), paint);

		for (int i = 0 ; i < 2 ; i ++) {
			if (mImage[i] == null || rcSrc[i] == null) {
				// 無ければスキップ
				continue;
			}

			// 拡大描画処理
			if (0 <= rcSrc[i].right && rcSrc[i].left < orgWidth[i] + offsetX && 0 <= rcSrc[i].bottom &&  rcSrc[i].top < orgHeight[i]) {
				CallImgLibrary.ImageScaleDraw(mActivity, mHandler, mCacheIndex, mImage[i].Page, mRotate
						, Math.round(rcSrc[i].left), Math.round(rcSrc[i].top), Math.round(rcSrc[i].right - rcSrc[i].left), Math.round(rcSrc[i].bottom - rcSrc[i].top)
						, rcDraw.left, rcDraw.top, rcDraw.right, rcDraw.bottom
						, pseLand ? 1 : 0, mCanvasBitmap
						, mImage[i].CutLeft, mImage[i].CutRight, mImage[i].CutTop, mImage[i].CutBottom);

			}
		}

		// 「スクロールで前後のページへ移動」の設定が有効のとき
		if ((mScrlNext && !mScrlNextStop) && mEffect == 3) {

			int prev2Page = -1;
			int prevPage = -1;
			int nextPage = -1;
			int next2Page = -1;

			ImageData prev2Image = null;
			ImageData prevImage = null;
			ImageData next2Image = null;
			ImageData nextImage = null;

			GradientDrawable prevGrad = null;
			GradientDrawable nextGrad = null;

			// 前のページと次のページのページ番号を求める
			if (mImage[0] != null && mImage[1] == null) {
				prevPage = mImage[0].Page - 1;
				nextPage = mImage[0].Page + 1;
			}
			if (mImage[0] == null && mImage[1] != null) {
				prevPage = mImage[1].Page - 1;
				nextPage = mImage[1].Page + 1;
			}
			if (mImage[0] != null && mImage[1] != null) {
				prevPage = Math.min(mImage[0].Page, mImage[1].Page) - 1;
				nextPage = Math.max(mImage[0].Page, mImage[1].Page) + 1;
			}
			prev2Page = prevPage - 1;
			next2Page = nextPage + 1;

			int origWidth = 0;
			int origHeight = 0;

			// 前のページを表示用Bitmapに書き込む
			if (prevPage >= 0 && prevPage < mImageManager.length()) {
				prevImage = mImageManager.getImageData(prevPage);

				if (prevImage != null) {
					// 回転対応
					if (mRotate == 0 || mRotate == 2) {
						origWidth = prevImage.SclWidth;
						origHeight = prevImage.SclHeight;
					} else {
						origWidth = prevImage.SclHeight;
						origHeight = prevImage.SclWidth;
					}
					if (prevImage.HalfMode != 0) {
						origWidth = (origWidth + 1) / 2;
					}

					scale_x = (float) prevImage.SclWidth / (float) origWidth;
					scale_y = (float) prevImage.SclHeight / (float) origHeight;

					// 元サイズ算出
					int src_cx = (int) (origWidth * view_cx / pinch_scale / prevImage.FitWidth / 2);
					int src_cy = (int) (origHeight * view_cy / pinch_scale / prevImage.FitHeight / 2);

					// 表示開始位置
					int tmpPos_x;
					int tmpPos_y;
					if (mTateyomi) {
						tmpPos_x = (int) ((tch_x - (mDrawLeft)) / scale_x);
						tmpPos_y = (int) ((tch_y - (mDrawTop) + prevImage.SclHeight - mOverScrollY) / scale_y);
					}
					else {
						tmpPos_x = (int) ((tch_x - (mDrawLeft + mDrawWidth[1] + cmgn) - prevImage.SclWidth - mOverScrollX) / scale_x);
						tmpPos_y = (int) ((tch_y - (mDrawTop)) / scale_y);
					}

					RectF rectSrc = new RectF(tmpPos_x - src_cx + offsetX, tmpPos_y - src_cy, tmpPos_x + src_cx + offsetX, tmpPos_y + src_cy);
					if (cmgn != 0) {
						int cmtn_s = (int) (cmgn / scale_x);
						int cmtn_d = (int) (cmtn_s * prevImage.SclWidth / prevImage.FitWidth / pinch_scale);
						rectSrc.offset((cmtn_s - cmtn_d) / 2 * -1, 0);
					}

					Logcat.d(logLevel,"pinch_scale=" + pinch_scale + ", origWidth=" + origWidth + ", origHeight=" + origHeight + ", prevImage.FitWidth=" + prevImage.FitWidth + ", prevImage.FitWidth=" + prevImage.FitHeight);
					if (pinch_scale != 0 && prevImage.FitWidth != 0 && prevImage.FitHeight != 0) {
						// 任意倍率は元画像の何倍なのか
						float pscale_x = origWidth / prevImage.FitWidth / pinch_scale;
						float pscale_y = origHeight / prevImage.FitHeight / pinch_scale;
						rectSrc.offset(shiftx * pscale_x, shifty * pscale_y);
					}
					// 拡大描画処理
					if (0 <= rectSrc.right && rectSrc.left < origWidth + offsetX && 0 <= rectSrc.bottom && rectSrc.top < origHeight) {
						CallImgLibrary.ImageScaleDraw(mActivity, mHandler, mCacheIndex, prevImage.Page, mRotate
								, Math.round(rectSrc.left), Math.round(rectSrc.top), Math.round(rectSrc.right - rectSrc.left), Math.round(rectSrc.bottom - rectSrc.top)
								, rcDraw.left, rcDraw.top, rcDraw.right, rcDraw.bottom
								, pseLand ? 1 : 0, mCanvasBitmap
								, prevImage.CutLeft, prevImage.CutRight, prevImage.CutTop, prevImage.CutBottom);
					}
				}
			}

			// 前の前のページを表示用Bitmapに書き込む
			if (prev2Page >= 0 && prev2Page < mImageManager.length()) {
				prev2Image = mImageManager.getImageData(prev2Page);

				if (prevImage != null && prev2Image != null) {
					// 回転対応
					if (mRotate == 0 || mRotate == 2) {
						origWidth = prev2Image.SclWidth;
						origHeight = prev2Image.SclHeight;
					} else {
						origWidth = prev2Image.SclHeight;
						origHeight = prev2Image.SclWidth;
					}
					if (prev2Image.HalfMode != 0) {
						origWidth = (origWidth + 1) / 2;
					}

					scale_x = (float) prev2Image.SclWidth / (float) origWidth;
					scale_y = (float) prev2Image.SclHeight / (float) origHeight;
					// 元サイズ算出
					int src_cx = (int) (origWidth * view_cx / pinch_scale / prev2Image.FitWidth / 2);
					int src_cy = (int) (origHeight * view_cy / pinch_scale / prev2Image.FitHeight / 2);

					// 表示開始位置
					int tmpPos_x;
					int tmpPos_y;
					if (mTateyomi) {
						tmpPos_x = (int) ((tch_x - (mDrawLeft)) / scale_x);
						tmpPos_y = (int) ((tch_y - (mDrawTop) + prevImage.SclHeight + prev2Image.SclHeight - mOverScrollY) / scale_y);
					}
					else {
						tmpPos_x = (int) ((tch_x - (mDrawLeft + mDrawWidth[1] + cmgn) - prevImage.SclWidth - prev2Image.SclWidth - mOverScrollX) / scale_x);
						tmpPos_y = (int) ((tch_y - (mDrawTop)) / scale_y);
					}

					RectF rectSrc = new RectF(tmpPos_x - src_cx + offsetX, tmpPos_y - src_cy, tmpPos_x + src_cx + offsetX, tmpPos_y + src_cy);
					if (cmgn != 0) {
						int cmtn_s = (int) (cmgn / scale_x);
						int cmtn_d = (int) (cmtn_s * prev2Image.SclWidth / prev2Image.FitWidth / pinch_scale);
						rectSrc.offset((cmtn_s - cmtn_d) / 2 * -1, 0);
					}

					Logcat.d(logLevel,"pinch_scale=" + pinch_scale + ", origWidth=" + origWidth + ", origHeight=" + origHeight + ", prev2Image.FitWidth=" + prev2Image.FitWidth + ", prev2Image.FitWidth=" + prev2Image.FitHeight);
					if (pinch_scale != 0 && prev2Image.FitWidth != 0 && prev2Image.FitHeight != 0) {
						// 任意倍率は元画像の何倍なのか
						float pscale_x = origWidth / prev2Image.FitWidth / pinch_scale;
						float pscale_y = origHeight / prev2Image.FitHeight / pinch_scale;
						rectSrc.offset(shiftx * pscale_x, shifty * pscale_y);
					}
					// 拡大描画処理
					if (0 <= rectSrc.right && rectSrc.left < origWidth + offsetX && 0 <= rectSrc.bottom && rectSrc.top < origHeight) {
						CallImgLibrary.ImageScaleDraw(mActivity, mHandler, mCacheIndex, prev2Image.Page, mRotate
								, Math.round(rectSrc.left), Math.round(rectSrc.top), Math.round(rectSrc.right - rectSrc.left), Math.round(rectSrc.bottom - rectSrc.top)
								, rcDraw.left, rcDraw.top, rcDraw.right, rcDraw.bottom
								, pseLand ? 1 : 0, mCanvasBitmap
								, prev2Image.CutLeft, prev2Image.CutRight, prev2Image.CutTop, prev2Image.CutBottom);
					}
				}
			}

			// 次のページを表示用Bitmapに書き込む
			if (nextPage >= 0 && nextPage < mImageManager.length()) {
				nextImage = mImageManager.getImageData(nextPage);

				if (nextImage != null) {
					// 回転対応
					if (mRotate == 0 || mRotate == 2) {
						origWidth = nextImage.SclWidth;
						origHeight = nextImage.SclHeight;
					} else {
						origWidth = nextImage.SclHeight;
						origHeight = nextImage.SclWidth;
					}
					if (nextImage.HalfMode != 0) {
						origWidth = (origWidth + 1) / 2;
					}

					scale_x = (float) nextImage.SclWidth / (float) origWidth;
					scale_y = (float) nextImage.SclHeight / (float) origHeight;

					// 元サイズ算出
					int src_cx = (int) (origWidth * view_cx / pinch_scale / nextImage.FitWidth / 2);
					int src_cy = (int) (origHeight * view_cy / pinch_scale / nextImage.FitHeight / 2);

					// 表示開始位置
					int tmpPos_x;
					int tmpPos_y;
					if (mTateyomi) {
						tmpPos_x = (int) ((tch_x - (mDrawLeft + mDrawWidth[1] + cmgn)) / scale_x);
						tmpPos_y = (int) ((tch_y - (mDrawTop) - mDrawHeightMax - mOverScrollY) / scale_y);
					}
					else {
						tmpPos_x = (int) ((tch_x - (mDrawLeft) + nextImage.SclWidth - mOverScrollX) / scale_x);
						tmpPos_y = (int) ((tch_y - (mDrawTop)) / scale_y);
					}

					RectF rectSrc = new RectF(tmpPos_x - src_cx, tmpPos_y - src_cy, tmpPos_x + src_cx, tmpPos_y + src_cy);
					if (cmgn != 0) {
						int cmtn_s = (int) (cmgn / scale_x);
						int cmtn_d = (int) (cmtn_s * nextImage.SclWidth / nextImage.FitWidth / pinch_scale);
						rectSrc.offset((cmtn_s - cmtn_d) / 2 * -1, 0);
					}

					Logcat.d(logLevel,"pinch_scale=" + pinch_scale + ", origWidth=" + origWidth + ", origHeight=" + origHeight + ", nextImage.FitWidth=" + nextImage.FitWidth + ", nextImage.FitWidth=" + nextImage.FitHeight);
					if (pinch_scale != 0 && nextImage.FitWidth != 0 && nextImage.FitHeight != 0) {
						// 任意倍率は元画像の何倍なのか
						float pscale_x = origWidth / nextImage.FitWidth / pinch_scale;
						float pscale_y = origHeight / nextImage.FitHeight / pinch_scale;
						rectSrc.offset(shiftx * pscale_x, shifty * pscale_y);
					}
					// 拡大描画処理
					if (0 <= rectSrc.right && rectSrc.left < origWidth + offsetX && 0 <= rectSrc.bottom && rectSrc.top < origHeight) {
						CallImgLibrary.ImageScaleDraw(mActivity, mHandler, mCacheIndex, nextImage.Page, mRotate
								, Math.round(rectSrc.left), Math.round(rectSrc.top), Math.round(rectSrc.right - rectSrc.left), Math.round(rectSrc.bottom - rectSrc.top)
								, rcDraw.left, rcDraw.top, rcDraw.right, rcDraw.bottom
								, pseLand ? 1 : 0, mCanvasBitmap
								, nextImage.CutLeft, nextImage.CutRight, nextImage.CutTop, nextImage.CutBottom);
					}
				}
			}

			// 次の次のページを表示用Bitmapに書き込む
			if (next2Page >= 0 && next2Page < mImageManager.length()) {
				next2Image = mImageManager.getImageData(next2Page);

				if (nextImage != null && next2Image != null) {
					// 回転対応
					if (mRotate == 0 || mRotate == 2) {
						origWidth = next2Image.SclWidth;
						origHeight = next2Image.SclHeight;
					} else {
						origWidth = next2Image.SclHeight;
						origHeight = next2Image.SclWidth;
					}
					if (next2Image.HalfMode != 0) {
						origWidth = (origWidth + 1) / 2;
					}

					scale_x = (float) next2Image.SclWidth / (float) origWidth;
					scale_y = (float) next2Image.SclHeight / (float) origHeight;

					// 元サイズ算出
					int src_cx = (int) (origWidth * view_cx / pinch_scale / next2Image.FitWidth / 2);
					int src_cy = (int) (origHeight * view_cy / pinch_scale / next2Image.FitHeight / 2);

					// 表示開始位置
					int tmpPos_x;
					int tmpPos_y;
					if (mTateyomi) {
						tmpPos_x = (int) ((tch_x - (mDrawLeft + mDrawWidth[1] + cmgn)) / scale_x);
						tmpPos_y = (int) ((tch_y - (mDrawTop) - mDrawHeightMax  - nextImage.SclHeight - mOverScrollY) / scale_y);
					}
					else {
						tmpPos_x = (int) ((tch_x - (mDrawLeft) + nextImage.SclWidth + next2Image.SclWidth - mOverScrollX) / scale_x);
						tmpPos_y = (int) ((tch_y - (mDrawTop)) / scale_y);
					}

					RectF rectSrc = new RectF(tmpPos_x - src_cx, tmpPos_y - src_cy, tmpPos_x + src_cx, tmpPos_y + src_cy);
					if (cmgn != 0) {
						int cmtn_s = (int) (cmgn / scale_x);
						int cmtn_d = (int) (cmtn_s * next2Image.SclWidth / next2Image.FitWidth / pinch_scale);
						rectSrc.offset((cmtn_s - cmtn_d) / 2 * -1, 0);
					}

					Logcat.d(logLevel,"pinch_scale=" + pinch_scale + ", origWidth=" + origWidth + ", origHeight=" + origHeight + ", next2Image.FitWidth=" + next2Image.FitWidth + ", next2Image.FitWidth=" + next2Image.FitHeight);
					if (pinch_scale != 0 && next2Image.FitWidth != 0 && next2Image.FitHeight != 0) {
						// 任意倍率は元画像の何倍なのか
						float pscale_x = origWidth / next2Image.FitWidth / pinch_scale;
						float pscale_y = origHeight / next2Image.FitHeight / pinch_scale;
						rectSrc.offset(shiftx * pscale_x, shifty * pscale_y);
					}
					// 拡大描画処理
					if (0 <= rectSrc.right && rectSrc.left < origWidth + offsetX && 0 <= rectSrc.bottom && rectSrc.top < origHeight) {
						CallImgLibrary.ImageScaleDraw(mActivity, mHandler, mCacheIndex, next2Image.Page, mRotate
								, Math.round(rectSrc.left), Math.round(rectSrc.top), Math.round(rectSrc.right - rectSrc.left), Math.round(rectSrc.bottom - rectSrc.top)
								, rcDraw.left, rcDraw.top, rcDraw.right, rcDraw.bottom
								, pseLand ? 1 : 0, mCanvasBitmap
								, next2Image.CutLeft, next2Image.CutRight, next2Image.CutTop, next2Image.CutBottom);
					}
				}
			}
		}

		canvas.drawBitmap(mCanvasBitmap, 0, 0, null);
	}

	// 表示するルーペのサイズ
	public void updateZoomView() {
		int cx = getWidth();
		int cy = getHeight();
		mZoomView = (cx > cy ? cx : cy) / 16 * (7 + mLoupeSize);
	}

	// x, y : 拡大描画対象位置
	public void setZoomPos(int x, int y) {
		int cx;
		int cy;
		if (mPseLand == false) {
			cx = getWidth();
			cy = getHeight();
		}
		else {
			// 疑似横画面
			cx = getHeight();
			cy = getWidth();
		}

		mTouchX = x;
		mTouchY = y;
		if (mZoomMode != ZOOM_NONE) {
			// 表示位置の再判定
			Rect rc = getZoomAreaRect(mZoomMode, 0, mZoomView + ZOOM_GAP + ZOOM_TOUCH, cx,	cy, mWorkRect);
			if ((rc.left <= x && x <= rc.right)
					&& (rc.top <= y && y <= rc.bottom)) {
				if (y < cy / 2) {
					mZoomMode = (mZoomMode & 0x0F) | ZOOM_BOTTOM;
				}
				else {
					mZoomMode = (mZoomMode & 0x0F) | ZOOM_TOP;
				}

				if (x < cx / 2) {
					mZoomMode = (mZoomMode & 0xF0) | ZOOM_RIGHT;
				}
				else {
					mZoomMode = (mZoomMode & 0xF0) | ZOOM_LEFT;
				}
			}
		}
		this.updateNotify();
		return;
	}

	public void setZoomMode(boolean mode) {
		int cx;
		int cy;
		if (mPseLand == false) {
			cx = getWidth();
			cy = getHeight();
		}
		else {
			// 疑似横画面
			cx = getHeight();
			cy = getWidth();
		}

		// 診断用: ルーペ(拡大表示)の表示/解除の記録
		if (mode != (mZoomMode != ZOOM_NONE))
		Logcat.w(Logcat.LOG_LEVEL_WARN, "[DBG] ルーペ切替. mode=" + mode + " 旧zoomMode=" + mZoomMode + " touch=" + mTouchX + "," + mTouchY
				+ " page0=" + (mImage[0] != null ? mImage[0].Page : -1) + " page1=" + (mImage[1] != null ? mImage[1].Page : -1)
				+ " effectRate=" + mEffectRate + " viewSw=" + mViewSw);
		if (mode) {
			mZoomMode = ZOOM_NONE;
			// 拡大表示の位置を決める
			if (mTouchX < cx / 2) {
				mZoomMode |= ZOOM_RIGHT;
			}
			else{
				mZoomMode |= ZOOM_LEFT;
			}
			if (mTouchY < cy / 2) {
				mZoomMode |= ZOOM_BOTTOM;
			}
			else{
				mZoomMode |= ZOOM_TOP;
			}
		}
		else {
			mZoomMode = ZOOM_NONE;
		}
		updateNotify();
	}

	public void setPinchChanging(int pinchsel) {
		mPinchSel = pinchsel;
	}

	public ImageData[] getImageBitmap() {
		return mImage;
	}

	private Rect getZoomAreaRect(int zoomMode, int gap, int area, int cx, int cy, Rect rc) {
		// 横位置の設定
		if ((zoomMode & 0xF0) == ZOOM_TOP) {
			rc.top = gap;
			rc.bottom = gap + area;
		}
		else {
			rc.top = cy - gap - area;
			rc.bottom = cy - gap;
		}

		// 縦位置の設定
		if ((zoomMode & 0x0F) == ZOOM_LEFT) {
			rc.left = gap;
			rc.right = gap + area;
		}
		else {
			rc.left = cx - gap - area;
			rc.right = cx - gap;
		}
		return (rc);
	}

	// ビットマップの拡大/縮小
	public Bitmap createScaledBitmap(Bitmap bm, int src_cx, int src_cy, int dst_cx, int dst_cy, boolean isGC) {
		if (bm == null || bm.isRecycled()) {
			return null;
		}

		int cnt_loop = 1;
		float scale_x = (float)dst_cx / (float)src_cx;
		float scale_y = (float)dst_cy / (float)src_cy;

		if (src_cx == dst_cx && src_cy == dst_cy) {
			// そのままのサイズの場合
			return bm;
		}
		else if (src_cx <= dst_cx && src_cy <= dst_cy) {
			// 拡大の場合
			cnt_loop = 1; //拡大は１回でOK
		}
		else {
			float scale;

			if (scale_x < scale_y) {
				scale = scale_x;
			}
			else {
				scale = scale_y;
			}

			//縮小回数
			if (scale >= 0.5) {
				cnt_loop = 1;
			}
			else if (scale >= 0.2) {
				cnt_loop = 2;
			}
			else if (scale >= 0.05) {
				cnt_loop = 3;
			}
			else {
				cnt_loop = 4;
			}
		}
		Matrix matrix = new Matrix();
		float sc_x = (float)Math.exp(Math.log(scale_x)/(float)cnt_loop);
		float sc_y = (float)Math.exp(Math.log(scale_y)/(float)cnt_loop);
		matrix.postScale( sc_x, sc_y );
		Bitmap sbm = Bitmap.createBitmap(bm, 0, 0, src_cx, src_cy, matrix, true);
		for (int i = 0 ; i < cnt_loop - 1 ; i ++) {
			sbm = Bitmap.createBitmap(sbm, 0, 0, sbm.getWidth(), sbm.getHeight(), matrix, true);
			if (isGC) {
				System.gc();
			}
		}
		return sbm;
	}

	@Override
	public boolean handleMessage(Message msg) {
		if (msg == null) {
			return false;
		}

		// 再描画通知
		switch (msg.what) {
			case HMSG_ATTENUATE:
			{
				if (msg.arg1 == mAttenuateCount) {
					// 最後に登録したメッセージ
					if (mOverScrollX > 0) {
						mOverScrollX -= mOverScrollMax / 8;
						if (mOverScrollX < 0) {
							mOverScrollX = 0;
						}
					}
					else if (mOverScrollX < 0) {
						// 8段階で減衰
						mOverScrollX += mOverScrollMax / 8;
						if (mOverScrollX > 0) {
							mOverScrollX = 0;
						}
					}

					if (mOverScrollY > 0) {
						// 8段階で減衰
						mOverScrollY -= mOverScrollMax / 8;
						if (mOverScrollY < 0) {
							mOverScrollY = 0;
						}
					}
					else if (mOverScrollY < 0) {
						mOverScrollY += mOverScrollMax / 8;
						if (mOverScrollY > 0) {
							mOverScrollY = 0;
						}
					}
					updateNotify();
					if (mOverScrollX != 0 || mOverScrollY != 0) {
						long nextTime = SystemClock.uptimeMillis() + ATTENUATE_TERM;
						Message nextMsg = mHandler.obtainMessage(HMSG_ATTENUATE);
						nextMsg.arg1 = ++mAttenuateCount;
						mHandler.sendMessageAtTime(nextMsg, nextTime);
					}
				}
				break;
			}
			case HMSG_MOMENTIUM:
			{
				// 慣性スクロール
				handleMomentumMessage(msg);
				break;
			}
			case DEF.HMSG_WORKSTREAM:
			{
				// ファイルアクセスの表示
				return true;
			}
			case HMSG_PREVNEXTPAGE:
			{
				if (mParentAct != null) {
					if (msg.arg1 == PREVPAGE) {
						mParentAct.prevPage();
					}
					else {
						mParentAct.nextPage();
					}
				}
				break;
			}
			default:
			{
				break;
			}
		}
		return false;
	}

	@Override
	public void onUpdateArea(short areatype, boolean isRealtime) {
		// サムネイルページ選択の描画更新通知
		update(false);
	}

	public void ViewTapSw(boolean sw) {
		mViewTapSw = sw;
		updateNotify();
	}

	public void ViewFloatingIconCursorSw(boolean sw) {
		mViewFloatingIconSw = sw;
		updateNotify();
	}

	public void ViewOff(boolean sw) {
		mViewSw = sw;
		updateNotify();
	}

	private Canvas obtainWorkCanvas(Bitmap targetBitmap) {
		if (targetBitmap == null || targetBitmap.isRecycled()) {
			return null;
		}
		if (mWorkCanvas == null || mWorkCanvasBitmap != targetBitmap) {
			mWorkCanvas = new Canvas(targetBitmap);
			mWorkCanvasBitmap = targetBitmap;
		}
		return mWorkCanvas;
	}

	private int[] getPageTransitionGradColors(int baseColor) {
		int rgb = baseColor & 0x00FFFFFF;
		if (mCachedPageGradColors == null || mCachedGradBaseColor != baseColor) {
			mCachedGradBaseColor = baseColor;
			mCachedPageGradColors = new int[] {
				0x88000000 | rgb,
				0xCC000000 | rgb,
				0xEE000000 | rgb,
				0xFF000000 | rgb
			};
		}
		return mCachedPageGradColors;
	}

	private GradientDrawable obtainPageGrad(boolean isPrev, GradientDrawable.Orientation orientation, int[] colors) {
		GradientDrawable current = isPrev ? mPrevGradDrawable : mNextGradDrawable;
		GradientDrawable.Orientation curOri = isPrev ? mPrevGradOrientation : mNextGradOrientation;
		if (current == null || curOri != orientation) {
			current = new GradientDrawable(orientation, colors);
			if (isPrev) {
				mPrevGradDrawable = current;
				mPrevGradOrientation = orientation;
			}
			else {
				mNextGradDrawable = current;
				mNextGradOrientation = orientation;
			}
		}
		else {
			current.setColors(colors);
		}
		return current;
	}

	private void sendPrevNextPageMessage(int pageDir) {
		Message msg = mHandler.obtainMessage(HMSG_PREVNEXTPAGE, pageDir, 0);
		mHandler.sendMessage(msg);
	}

	private static final int[] CENTER_SHADOW_COLORS = {
		0x00000000, 0x06000000, 0x10000000, 0x30000000, 0x80000000
	};

	private void drawCenterGapAndShadow(Canvas canvas, Paint paint,
		int drawLeft, int drawTop, int drawWidth0, int drawWidth1,
		int drawHeight1, int drawWidthSum, int drawHeightMax) {
		if (mImage[1] == null) {
			return;
		}

		int center = 0;
		if (mIsMargin && mCenter > 0) {
			paint.setColor(mCenColor);
			canvas.drawRect(drawLeft + drawWidth1, drawTop, drawLeft + drawWidth1 + mCenter, drawTop + drawHeightMax, paint);
			center = mCenter;
		}

		if (mIsShadow && mShadow > 0) {
			int gradCx = ((drawWidth0 + drawWidth1) / 2 * mShadow) / 100;
			int gradCy = (drawHeightMax * mShadow) / 100;
			int x1, x2, y1, y2;

			if (mTateyomi) {
				x1 = drawLeft;
				x2 = x1 + drawWidth0;
				y1 = drawTop + drawHeightMax - gradCy;
				y2 = y1 + gradCx;
			}
			else {
				x1 = drawLeft + drawWidth1 + center;
				x2 = x1 + gradCx;
				y1 = drawTop;
				y2 = y1 + drawHeightMax;
			}
			GradientDrawable gradRightLeft = new GradientDrawable(GradientDrawable.Orientation.RIGHT_LEFT, CENTER_SHADOW_COLORS);
			mDrawRect.set(x1, y1, x2, y2);
			gradRightLeft.setBounds(mDrawRect);
			gradRightLeft.draw(canvas);

			if (mTateyomi) {
				x1 = drawLeft;
				x2 = x1 + drawWidth0;
				y1 = drawTop + drawHeight1 - gradCy;
				y2 = y1 + gradCx;
			}
			else {
				x1 = drawLeft + drawWidth1 - gradCx;
				x2 = x1 + gradCx;
				y1 = drawTop;
				y2 = y1 + drawHeightMax;
			}
			GradientDrawable gradLeftRight = new GradientDrawable(GradientDrawable.Orientation.LEFT_RIGHT, CENTER_SHADOW_COLORS);
			mDrawRect.set(x1, y1, x2, y2);
			gradLeftRight.setBounds(mDrawRect);
			gradLeftRight.draw(canvas);
		}
	}

	private void drawOverScrollEdge(Canvas canvas, int cx, int cy) {
		if (mOverScrollMax == 0) {
			return;
		}
		if ((!mScrlNext || mScrlNextStop) && (mOverScrollX != 0 || mOverScrollY != 0)) {
			int gradCx = Math.min(cx, cy) / 20;
			int x1, x2, y1, y2;
			int baseRgb = mGuiColor & 0x00FFFFFF;
			int[] colors = {
				0,
				0x06000000 | baseRgb,
				0x10000000 | baseRgb,
				0x30000000 | baseRgb,
				0x80000000 | baseRgb
			};

			if (mOverScrollX < 0) {
				x1 = cx + gradCx * mOverScrollX / mOverScrollMax;
				x2 = cx;
				GradientDrawable grad = new GradientDrawable(GradientDrawable.Orientation.LEFT_RIGHT, colors);
				mDrawRect.set(x1, 0, x2, cy);
				grad.setBounds(mDrawRect);
				grad.draw(canvas);
			}
			else if (mOverScrollX > 0) {
				x1 = 0;
				x2 = gradCx * mOverScrollX / mOverScrollMax;
				GradientDrawable grad = new GradientDrawable(GradientDrawable.Orientation.RIGHT_LEFT, colors);
				mDrawRect.set(x1, 0, x2, cy);
				grad.setBounds(mDrawRect);
				grad.draw(canvas);
			}

			if (mOverScrollY < 0) {
				y1 = cy + gradCx * mOverScrollY / mOverScrollMax;
				y2 = cy;
				GradientDrawable grad = new GradientDrawable(GradientDrawable.Orientation.LEFT_RIGHT, colors);
				mDrawRect.set(0, y1, cx, y2);
				grad.setBounds(mDrawRect);
				grad.draw(canvas);
			}
			else if (mOverScrollY > 0) {
				y1 = 0;
				y2 = gradCx * mOverScrollY / mOverScrollMax;
				GradientDrawable grad = new GradientDrawable(GradientDrawable.Orientation.RIGHT_LEFT, colors);
				mDrawRect.set(0, y1, cx, y2);
				grad.setBounds(mDrawRect);
				grad.draw(canvas);
			}
		}
	}

	// ルーペ機能/ズームの描画
	private void drawLoupeFrameAndContent(Canvas canvas, int zoomMode, int cx, int cy, int touchX, int touchY) {
		if (zoomMode == ZOOM_NONE || mParentAct == null || !mParentAct.isZoomCheck() || mViewSw) {
			return;
		}
		Rect rcDst = getZoomAreaRect(zoomMode, ZOOM_GAP, mZoomView, cx, cy, mDrawRect);
		mLoupeFramePaint.setStyle(Paint.Style.FILL);
		mLoupeFramePaint.setColor(Color.BLACK);
		canvas.drawRect(rcDst.left - ZOOM_FRAME, rcDst.top - ZOOM_FRAME, rcDst.right + ZOOM_FRAME, rcDst.bottom + ZOOM_FRAME, mLoupeFramePaint);
		// ルーペ用のビットマップを作成
		drawZoomArea(canvas, rcDst, touchX, touchY);
	}

	private int getRotatedWidth(ImageData img, int rotate) {
		return (rotate == 0 || rotate == 2) ? img.SclWidth : img.SclHeight;
	}

	private int getRotatedHeight(ImageData img, int rotate) {
		return (rotate == 0 || rotate == 2) ? img.SclHeight : img.SclWidth;
	}

	// 単体のズーム画像を描画
	private void drawSingleZoomPage(Canvas workCanvas, Bitmap targetBitmap, ImageData targetImg,
		int origWidth, int origHeight, int offsetX, double centerX, double centerY,
		double halfSrcW, double halfSrcH, Rect rcDraw, int maxDstHeight) {
		if (workCanvas == null || targetImg == null || origWidth <= 0 || origHeight <= 0) {
			return;
		}

		float left = (float) (centerX - halfSrcW + offsetX);
		float top = (float) (centerY - halfSrcH);
		float right = (float) (centerX + halfSrcW + offsetX);
		float bottom = (float) (centerY + halfSrcH);

		if (0.0f <= right && left < (origWidth + offsetX) && 0.0f <= bottom && top < origHeight) {
			mZoomSrcRect.set(left, top, right, bottom);
			int dstHeight = Math.min(rcDraw.bottom - rcDraw.top, maxDstHeight);
			// 拡大描画処理
			CallImgLibrary.ImageScaleDraw(mActivity, mHandler, mCacheIndex, targetImg.Page, mRotate
					, Math.round(mZoomSrcRect.left), Math.round(mZoomSrcRect.top), Math.round(mZoomSrcRect.right - mZoomSrcRect.left), Math.round(mZoomSrcRect.bottom - mZoomSrcRect.top)
					, 0, 0, rcDraw.right - rcDraw.left, dstHeight, 0
					, targetBitmap
					, targetImg.CutLeft, targetImg.CutRight, targetImg.CutTop, targetImg.CutBottom);
		}
	}

	// ルーペ用のビットマップを書き込む
	private void drawAdjacentZoomPage(Canvas workCanvas, Bitmap targetBitmap, int pageIndex, boolean isPrev, int slotOffset,
		int tchX, int tchY, int cmgn, Rect rcDraw, int maxDstHeight) {
		if (pageIndex < 0 || pageIndex >= mImageManager.length()) {
			return;
		}

		ImageData pageImg = mImageManager.getImageData(pageIndex);
		if (pageImg == null) {
			return;
		}

		int origWidth = getRotatedWidth(pageImg, mRotate);
		int origHeight = getRotatedHeight(pageImg, mRotate);
		int offsetX = 0;
		if (pageImg.HalfMode != 0) {
			origWidth = (origWidth + 1) / 2;
			if (pageImg.HalfMode == 2) {
				offsetX = origWidth;
			}
		}
		if (origWidth <= 0 || origHeight <= 0 || pageImg.SclWidth <= 0 || pageImg.SclHeight <= 0) {
			return;
		}

		float scaleX = (float) pageImg.SclWidth / (float) origWidth;
		float scaleY = (float) pageImg.SclHeight / (float) origHeight;
		if (scaleX == 0.0f || scaleY == 0.0f) {
			return;
		}

		double halfSrcW;
		double halfSrcH;
		int dstW = rcDraw.right - rcDraw.left;
		int dstH = rcDraw.bottom - rcDraw.top;
		if (DEF.ZOOMTYPE_ORIG10 <= mZoomType && mZoomType <= DEF.ZOOMTYPE_ORIG20) {
			double factor = 1.0 + ((mZoomType - DEF.ZOOMTYPE_ORIG10) * 1.0);
			halfSrcW = dstW / factor / 2.0;
			halfSrcH = dstH / factor / 2.0;
		}
		else {
			double factor = 1.5 + ((mZoomType - DEF.ZOOMTYPE_DISP15) * 0.5);
			halfSrcW = (dstW / factor / 2.0) * origWidth / pageImg.SclWidth;
			halfSrcH = (dstH / factor / 2.0) * origHeight / pageImg.SclHeight;
		}

		// 隣接ページ分のオフセットを安全に算出(参照対象が null の場合は 0 扱い)
		int adjacentSpanX = 0;
		int adjacentSpanY = 0;
		if (isPrev) {
			if (slotOffset == 1) {
				ImageData p1 = mImageManager.getImageData(pageIndex);
				ImageData n1 = mImageManager.getImageData(pageIndex + 1);
				if (mTateyomi && n1 != null) {
					adjacentSpanY = n1.SclHeight;
				}
				else if (!mTateyomi && p1 != null) {
					adjacentSpanX = -p1.SclWidth;
				}
			}
			else if (slotOffset == 2) {
				ImageData p1 = mImageManager.getImageData(pageIndex + 1);
				ImageData p2 = pageImg;
				ImageData n1 = mImageManager.getImageData(pageIndex + 2);
				ImageData n2 = mImageManager.getImageData(pageIndex + 3);
				if (mTateyomi && n1 != null && n2 != null) {
					adjacentSpanY = n1.SclHeight + n2.SclHeight;
				}
				else if (!mTateyomi && p1 != null && p2 != null) {
					adjacentSpanX = -(p1.SclWidth + p2.SclWidth);
				}
			}
		}
		else {
			if (slotOffset == 1) {
				if (mTateyomi) {
					adjacentSpanY = -mDrawHeightMax;
				}
				else {
					adjacentSpanX = pageImg.SclWidth;
				}
			}
			else if (slotOffset == 2) {
				ImageData n1 = mImageManager.getImageData(pageIndex - 1);
				ImageData p1 = mImageManager.getImageData(pageIndex - 2);
				if (mTateyomi && p1 != null) {
					adjacentSpanY = -mDrawHeightMax - p1.SclHeight;
				}
				else if (!mTateyomi && n1 != null) {
					adjacentSpanX = n1.SclWidth + pageImg.SclWidth;
				}
			}
		}

		double posX;
		double posY;
		if (mTateyomi) {
			float baseLeft = isPrev ? mDrawLeft : (mDrawLeft + mDrawWidth[1] + cmgn);
			posX = (tchX - baseLeft) / scaleX;
			posY = (tchY - mDrawTop + adjacentSpanY - mOverScrollY) / scaleY;
		}
		else {
			float baseLeft = isPrev ? (mDrawLeft + mDrawWidth[1] + cmgn) : mDrawLeft;
			posX = (tchX - baseLeft + adjacentSpanX - mOverScrollX) / scaleX;
			posY = (tchY - mDrawTop) / scaleY;
		}
		// 単体のズーム画像を描画
		drawSingleZoomPage(workCanvas, targetBitmap, pageImg, origWidth, origHeight, offsetX, posX, posY, halfSrcW, halfSrcH, rcDraw, maxDstHeight);
	}

	// ルーペ用のビットマップを作成
	public void drawZoomArea(Canvas canvas, Rect rcDraw, int tch_x, int tch_y) {
		if (canvas == null || rcDraw == null) {
			return;
		}

		Bitmap targetBmp = getCanvasBitmapSnapshot();
		Canvas workCanvas = obtainWorkCanvas(targetBmp);
		if (workCanvas == null || targetBmp == null) {
			return;
		}

		int[] orgWidth = {0, 0};
		int[] orgHeight = {0, 0};
		int offsetX = 0;

		// 半分表示の幅補正と回転対応
		if (mImage[0] != null) {
			// 回転対応
			orgWidth[0] = getRotatedWidth(mImage[0], mRotate);
			orgHeight[0] = getRotatedHeight(mImage[0], mRotate);
			// 幅補正
			if (mImage[0].HalfMode != 0) {
				orgWidth[0] = (orgWidth[0] + 1) / 2;
				// 開始位置
				if (mImage[0].HalfMode == 2) {
					offsetX = orgWidth[0];
				}
			}
		}
		if (mImage[1] != null) {
			// 回転対応
			orgWidth[1] = getRotatedWidth(mImage[1], mRotate);
			orgHeight[1] = getRotatedHeight(mImage[1], mRotate);
			if (mImage[1].HalfMode != 0) {
				orgWidth[1] = (orgWidth[1] + 1) / 2;
			}
		}

		float scaleX;
		int orgCyMax;
		if (mImage[1] == null) {
			if (mImage[0] == null || orgWidth[0] <= 0 || orgHeight[0] <= 0) {
				return;
			}
			scaleX = (float) mImage[0].SclWidth / (float) orgWidth[0];
			orgCyMax = orgHeight[0];
		}
		else {
			if (orgWidth[0] <= 0 || orgWidth[1] <= 0) {
				return;
			}
			float scaleX1 = (float) mImage[0].SclWidth / (float) orgWidth[0];
			float scaleX2 = (float) mImage[1].SclWidth / (float) orgWidth[1];
			scaleX = Math.min(scaleX1, scaleX2);
			orgCyMax = Math.max(orgHeight[0], orgHeight[1]);
		}
		float scaleY = (orgCyMax > 0) ? ((float) mDrawHeightMax / (float) orgCyMax) : 1.0f;

		int dstW = rcDraw.right - rcDraw.left;
		int dstH = rcDraw.bottom - rcDraw.top;
		if (dstW <= 0 || dstH <= 0) {
			return;
		}

		double srcCx;
		double srcCy;
		// 元サイズ算出
		if (DEF.ZOOMTYPE_ORIG10 <= mZoomType && mZoomType <= DEF.ZOOMTYPE_ORIG20) {
			double factor = 1.0 + ((mZoomType - DEF.ZOOMTYPE_ORIG10) * 1.0);
			srcCx = dstW / factor / 2.0;
			srcCy = dstH / factor / 2.0;
		}
		else {
			double factor = 1.5 + ((mZoomType - DEF.ZOOMTYPE_DISP15) * 0.5);
			srcCx = dstW / factor / 2.0;
			srcCy = dstH / factor / 2.0;
		}

		mDrawPaint.setColor(mMgnColor);
		workCanvas.drawRect(0, 0, dstW, dstH, mDrawPaint);

		int cmgn = (mDrawWidth[1] == 0 ? 0 : mCenter);
		// 「スクロールで前後のページへ移動」の設定が有効ならスクロール分を補正する
		float scrlOffX = ((mScrlNext && !mScrlNextStop) && mEffect == 3) ? mOverScrollX : 0.0f;
		float scrlOffY = ((mScrlNext && !mScrlNextStop) && mEffect == 3) ? mOverScrollY : 0.0f;

		if (mImage[0] != null && mImage[0].SclWidth > 0 && mImage[0].SclHeight > 0) {
			// 高さを拡大していた場合は拡大率を上げる
			float fitScale1 = 1.0f;
			if (mImage[1] != null && mImage[1].SclHeight == mImage[0].SclHeight
				&& orgHeight[0] > 0 && orgHeight[0] < orgHeight[1]) {
				fitScale1 = (float) orgHeight[1] / (float) orgHeight[0];
			}
			double posX0 = (tch_x - (mDrawLeft + mDrawWidth[1] + cmgn) - scrlOffX) / scaleX / fitScale1;
			double posY0 = (tch_y - mDrawTop - scrlOffY) / scaleY / fitScale1;
			double halfW0 = srcCx * orgWidth[0] / mImage[0].SclWidth;
			double halfH0 = srcCy * orgHeight[0] / mImage[0].SclHeight;
			// 単体のズーム画像を描画
			drawSingleZoomPage(workCanvas, targetBmp, mImage[0], orgWidth[0], orgHeight[0], offsetX, posX0, posY0, halfW0, halfH0, rcDraw, mDispHeight);
		}

		if (mImage[1] != null && mDrawWidth[1] > 0 && mImage[1].SclWidth > 0 && mImage[1].SclHeight > 0) {
			// 高さを拡大していた場合は拡大率を上げる
			float fitScale2 = 1.0f;
			if (mImage[0] != null && mImage[1].SclHeight == mImage[0].SclHeight
				&& orgHeight[1] > 0 && orgHeight[0] > orgHeight[1]) {
				fitScale2 = (float) orgHeight[0] / (float) orgHeight[1];
			}
			double posX1 = (tch_x - mDrawLeft - scrlOffX) / scaleX / fitScale2;
			double posY1 = (tch_y - mDrawTop - scrlOffY) / scaleY / fitScale2;
			double halfW1 = srcCx * orgWidth[1] / mImage[1].SclWidth;
			double halfH1 = srcCy * orgHeight[1] / mImage[1].SclHeight;
			// 単体のズーム画像を描画
			drawSingleZoomPage(workCanvas, targetBmp, mImage[1], orgWidth[1], orgHeight[1], 0, posX1, posY1, halfW1, halfH1, rcDraw, mDispHeight);
		}

		// 「スクロールで前後のページへ移動」の設定が有効のとき
		if ((mScrlNext && !mScrlNextStop) && mEffect == 3 && mImageManager != null) {
			int prevPage = -1;
			int nextPage = -1;
			// 前のページと次のページのページ番号を求める
			if (mImage[0] != null && mImage[1] == null) {
				prevPage = mImage[0].Page - 1;
				nextPage = mImage[0].Page + 1;
			}
			else if (mImage[0] == null && mImage[1] != null) {
				prevPage = mImage[1].Page - 1;
				nextPage = mImage[1].Page + 1;
			}
			else if (mImage[0] != null && mImage[1] != null) {
				prevPage = Math.min(mImage[0].Page, mImage[1].Page) - 1;
				nextPage = Math.max(mImage[0].Page, mImage[1].Page) + 1;
			}

			// 前のページを表示用Bitmapに書き込む
			drawAdjacentZoomPage(workCanvas, targetBmp, prevPage, true, 1, tch_x, tch_y, cmgn, rcDraw, mDispHeight);
			// 前の前のページを表示用Bitmapに書き込む
			drawAdjacentZoomPage(workCanvas, targetBmp, prevPage - 1, true, 2, tch_x, tch_y, cmgn, rcDraw, mDispHeight);
			// 次のページを表示用Bitmapに書き込む
			drawAdjacentZoomPage(workCanvas, targetBmp, nextPage, false, 1, tch_x, tch_y, cmgn, rcDraw, mDispHeight);
			// 次の次のページを表示用Bitmapに書き込む
			drawAdjacentZoomPage(workCanvas, targetBmp, nextPage + 1, false, 2, tch_x, tch_y, cmgn, rcDraw, mDispHeight);
		}

		mWorkRect.set(0, 0, dstW, dstH);
		canvas.drawBitmap(targetBmp, mWorkRect, rcDraw, null);
	}

	// 表示幅・高さ・マージン・画面端固定指定(mDisplayPosition)を反映して X 座標を補正する
	private float clampDrawLeft(float left, int dispW, int viewW, int mgnLeft, int mgnRight) {
		float minLeft = dispW - viewW - mgnRight;
		float maxLeft = mgnLeft;
		float result = left;
		if (result < minLeft) {
			result = minLeft;
		}
		if (result > maxLeft) {
			result = maxLeft;
		}
		if ((mDisplayPosition == POS_LEFT || mDisplayPosition == POS_TOP_LEFT || mDisplayPosition == POS_BOTTOM_LEFT)
			&& mgnLeft > 0) {
			result = 0.0f;
		}
		if ((mDisplayPosition == POS_RIGHT || mDisplayPosition == POS_TOP_RIGHT || mDisplayPosition == POS_BOTTOM_RIGHT)
			&& mgnRight > 0) {
			result = dispW - viewW;
		}
		return result;
	}

	// 表示幅・高さ・マージン・画面端固定指定(mDisplayPosition)を反映して Y 座標を補正する
	private float clampDrawTop(float top, int dispH, int viewH, int mgnTop, int mgnBottom) {
		float minTop = dispH - viewH - mgnBottom;
		float maxTop = mgnTop;
		float result = top;
		if (result < minTop) {
			result = minTop;
		}
		if (result > maxTop) {
			result = maxTop;
		}
		if ((mDisplayPosition == POS_TOP || mDisplayPosition == POS_TOP_LEFT || mDisplayPosition == POS_TOP_RIGHT)
			&& mgnTop > 0) {
			result = 0.0f;
		}
		if ((mDisplayPosition == POS_BOTTOM || mDisplayPosition == POS_BOTTOM_LEFT || mDisplayPosition == POS_BOTTOM_RIGHT)
			&& mgnBottom > 0) {
			result = dispH - viewH;
		}
		return result;
	}

	private void handleMomentumMessage(Message msg) {
		// 慣性スクロール
		int gen = msg.arg2;
		if (gen != mMomentiumGeneration) {
			return;
		}

		mMomentiumNum++;
		// 時間が経つほど減速率を上げる
		int drain = 0;
		if (mMomentDrain > 0 && mMomentDrain <= 4) {
			 // 毎ターン4～1ずつ減らす
			drain = 5 - mMomentDrain;
		}
		else if (mMomentDrain > 4 && (mMomentiumNum % (mMomentDrain - 3) == 0)) {
			 // 周期的に1減らす
			drain = 1;
		}
		// 横方向のスクロール位置
		if (Math.abs(mMomentiumX) > drain) {
			mMomentiumX = (Math.abs(mMomentiumX) - drain) * (mMomentiumX >= 0 ? 1.0f : -1.0f);
		}
		else {
			mMomentiumX = 0.0f;
		}
		// 縦方向のスクロール位置
		if (Math.abs(mMomentiumY) > drain) {
			mMomentiumY = (Math.abs(mMomentiumY) - drain) * (mMomentiumY >= 0 ? 1.0f : -1.0f);
		}
		else {
			mMomentiumY = 0.0f;
		}

		// スクロール位置とスクロール結果の判定
		scrollMove(mMomentiumX, mMomentiumY, msg.arg1, mInertiaScroll);
		// 次のメッセージ
		if (Math.abs(mMomentiumX) >= 2.0f || Math.abs(mMomentiumY) >= 2.0f) {
			long nextTime = SystemClock.uptimeMillis() + MOMENTIUM_TERM;
			Message nextMsg = mHandler.obtainMessage(HMSG_MOMENTIUM, msg.arg1, gen);
			mMomentiumMsg = nextMsg;
			mHandler.sendMessageAtTime(nextMsg, nextTime);
		}
		else {
			mMomentiumMsg = null;
		}
	}

	// ページ表示レイアウトとスクロールステップ計算をまとめる補助クラス
	public final class ScrollLayoutCalculator {
		public float clampX(float left, int dispW, int viewW, int mgnLeft, int mgnRight, int displayPos) {
			float minLeft = dispW - viewW - mgnRight;
			float maxLeft = mgnLeft;
			float res = Math.max(minLeft, Math.min(maxLeft, left));
			if ((displayPos == 3 || displayPos == 5 || displayPos == 7) && mgnLeft > 0) {
				res = 0.0f;
			}
			if ((displayPos == 4 || displayPos == 6 || displayPos == 8) && mgnRight > 0) {
				res = dispW - viewW;
			}
			return res;
		}
	}

	// ルーペ・ピンチズームの元画像切り出し領域計算と描画をまとめる補助クラス
	public final class ZoomRenderer {
		public int getRotatedDimension(int width, int height, int rotate, boolean wantHeight) {
			boolean swap = (rotate == 1 || rotate == 3);
			if (!wantHeight) {
				return swap ? height : width;
			}
			return swap ? width : height;
		}
	}
}
