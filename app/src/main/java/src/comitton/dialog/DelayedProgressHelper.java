package src.comitton.dialog;

import android.os.Handler;
import android.os.Looper;
import androidx.fragment.app.FragmentManager;

public class DelayedProgressHelper {

	private static final class ProgressState {
		final int progress;
		final long numerator;
		final long denominator;

		ProgressState(int progress, long numerator, long denominator) {
			this.progress = progress;
			this.numerator = numerator;
			this.denominator = denominator;
		}
	}

	private final Handler delayHandler = new Handler(Looper.getMainLooper());
	private final CustomProgressDialog dialog;
	private final long delayMs;

	private Runnable showRunnable;
	private ProgressState pendingProgress;
	private boolean isShown = false;
	private boolean isFinished = false;

	public DelayedProgressHelper(CustomProgressDialog dialog, long delayMs) {
		this.dialog = dialog;
		this.delayMs = delayMs;
	}
	// 読み込み開始時に呼ぶ(この時点では show() しない)
	public void start(FragmentManager fm, String tag) {
		cancelDelay();
		isFinished = false;
		isShown = false;

		showRunnable = () -> {
			if (isFinished || isShown || fm.isDestroyed() || fm.isStateSaved()) {
				return;
			}
			if (fm.findFragmentByTag(tag) == null && !dialog.isAdded()) {
				isShown = true;
				dialog.show(fm, tag);
				// 表示直後に、遅延中に届いた最新進捗を反映
				if (pendingProgress != null) {
					delayHandler.post(() -> {
						if (!isFinished && pendingProgress != null) {
							dialog.setProgress(
									pendingProgress.progress,
									pendingProgress.numerator,
									pendingProgress.denominator
							);
						}
					});
				}
			}
		};
		delayHandler.postDelayed(showRunnable, delayMs);
	}
	// 進捗通知(表示前でも最新値を保持)
	public void setProgress(int progress, long numerator, long denominator) {
		pendingProgress = new ProgressState(progress, numerator, denominator);
		if (!isFinished && isShown) {
			dialog.setProgress(progress, numerator, denominator);
		}
	}
	// 終了通知(遅延中なら非表示のままキャンセル、表示済みなら閉じる)
	public void finish() {
		isFinished = true;
		cancelDelay();

		if (isShown) {
			isShown = false;
			dialog.dismissAllowingStateLoss();
		}
	}

	private void cancelDelay() {
		if (showRunnable != null) {
			delayHandler.removeCallbacks(showRunnable);
			showRunnable = null;
		}
	}
}
