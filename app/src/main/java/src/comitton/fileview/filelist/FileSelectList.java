package src.comitton.fileview.filelist;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Random;
import java.util.Set;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;
import java.util.regex.Pattern;

import jp.dip.muracoro.comittonx.R;

import src.comitton.fileview.filelist.ArchiveChecker;
import src.comitton.common.DEF;
import src.comitton.common.Logcat;
import src.comitton.config.SetEpubActivity;
import src.comitton.config.SetFileListActivity;
import src.comitton.fileaccess.FileAccess;
import src.comitton.fileview.FileSelectActivity;
import src.comitton.fileview.data.FileData;
import src.comitton.dialog.LoadingDialog;
import src.comitton.imageview.ImageActivity;
import src.comitton.imageview.ImageManager;
import src.comitton.textview.TextManager;
import src.comitton.config.SetTextActivity;
import src.comitton.config.SetSortActivity;
import src.comitton.imageview.MyImageView;
import src.comitton.dialog.CustomProgressDialog;

import android.content.res.Resources;
import android.graphics.Point;
import android.os.SystemClock;
import android.view.WindowMetrics;

import android.annotation.SuppressLint;
import android.content.DialogInterface;
import android.content.SharedPreferences;
import android.os.Build;
import android.os.Environment;
import android.os.Handler;
import android.os.Handler.Callback;
import android.os.Message;
import android.util.Log;
import android.widget.Toast;
import android.os.Looper;

import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.FragmentManager;

@SuppressLint("DefaultLocale")
public class FileSelectList implements Runnable, Callback, DialogInterface.OnDismissListener {
	private static final String TAG = "FileSelectList";

	//標準のストレージパスを保存
	private static final String mStaticRootDir = Environment.getExternalStorageDirectory().getAbsolutePath() +"/";

	private static ArrayList<FileData> mFileList = null;
	private ArrayList<FileData> m2FileList = null;
	private ArrayList<FileData> m3FileList = null;

	private String mURI;
	private String mPath;
	private String mUriPath;
	private String mUser;
	private String mPass;
	private static int mSortMode = 0;
	private int mSortModeOld = -1;
	private static int mSortModeOld2 = -1;
	private boolean mParentMove;
	private boolean mHidden;
	private boolean mFilter;
	private boolean mApplyDir;
	private boolean mFileOnly;
	private boolean mFolderOnly;
	private String mMarker;
	private boolean mEpubViewer;
	private static boolean mKeepSortShuffle;
	private static boolean mKeepShuffle = false;
	private static boolean mKeepShuffle2 = false;

	public LoadingDialog mDialog;
	private static CustomProgressDialog mProgressDialog;
	private static FragmentManager supportFragmentManager;
	private static Handler mHandler;
	private Handler mActivityHandler;
	private static AppCompatActivity mActivity;
	private static SharedPreferences mSp;
	private ImageManager mImageMgr = null;
	private TextManager mTextMgr;
	private Thread mThread;
	private MyImageView mImageView = null;

	private static float mDensity;
	private static int mHeadSizeOrg;
	private static int mBodySizeOrg;
	private static int mRubiSizeOrg;
	private static int mInfoSizeOrg;
	private static int mMarginWOrg;
	private static int mMarginHOrg;

	private static int mPaperSel;
	private static int mTextWidth;
	private static int mTextHeight;
	private static int mHeadSize;
	private static int mBodySize;
	private static int mRubiSize;
	private static int mInfoSize;
	private static int mPicSize;
	private static int mSpaceW;
	private static int mSpaceH;
	private static int mMarginW;
	private static int mMarginH;

	private static int mAscMode;	// 半角の表示方法
	private static boolean mEpubAozoraRubyOff;
	private static String mFontFile;
	private static boolean mChangeTextSize = false;
	private static boolean mCacheFile = false;
	private boolean mFileListFastReadOff = false;
	private static int old_progress;
	private static int progress;
	private static int numerator;
	private static int denominator;
	private static Thread mMultiThread = null;
	private static Handler mainHandler;
	private static boolean threadstartcheck = false;
	private static int mSoftImageFile;
	private static int mSoftDirFile;
	private static int mSoftTextFile;
	private static int mSoftCompFile;
	private static int mSoftPdfFile;
	private static int mSoftEpubFile;
	private static int mSoftOtherFile;
	private static boolean mSoftDirTop;
	private static int mSoftFileTop;
	private static int mSoftImageFileOld = -1;
	private static int mSoftDirFileOld = -1;
	private static int mSoftTextFileOld = -1;
	private static int mSoftCompFileOld = -1;
	private static int mSoftPdfFileOld = -1;
	private static int mSoftEpubFileOld = -1;
	private static int mSoftOtherFileOld = -1;
	private static int mSpecificSoftMode;
	private static Random random;
	private static int random_data1[];
	private static int random_data2[];
	private static int mRandowCount = 0;
	private boolean mEpubWebView;
	private boolean mAozoraZipFile;
	private boolean mAozoraTextFile;
	private boolean mCancelFileListDialog;
	private boolean mCheckArchiveResult;
	private static Set<String> mEncryptionList;

	private static final long SLOW_STEP_THRESHOLD_MS = 50L;
	private static final long INTERNAL_PROBE_TIMEOUT_SEC = 15L;
	private static final long SDCARD_PROBE_TIMEOUT_SEC = 30L;
	private static final long REMOTE_PROBE_TIMEOUT_SEC = 30L;
	private static final Pattern EXTERNAL_SD_VOL_PATTERN = Pattern.compile("^[0-9A-Fa-f]{4}-[0-9A-Fa-f]{4}$");
	private volatile boolean mProgressDialogDismissed = false;

	public FileSelectList(Handler handler, AppCompatActivity activity, SharedPreferences sp) {
		mActivityHandler = handler;
		mHandler = new Handler(this);
		mActivity = activity;
		mSp = sp;
		random = new Random();
		random_data1 = new int[10000];
		random_data2 = new int[10000];
		// シャッフル用の乱数を作成
		for (int i = 0; i < 10000; i++) {
			random_data1[i] = random.nextInt(10000);
			random_data2[i] = random.nextInt(10000);
		}
	}

	// パス
	public void setPath(String uri, String path, String user, String pass) {
		int logLevel = Logcat.LOG_LEVEL_WARN;
		Logcat.d(logLevel, "開始します. uri=" + uri + ", path=" + path);
		//if (debug) {DEF.StackTrace(TAG, "setPath: ");}

		mURI = uri;
		mPath = path;
		mUriPath = DEF.relativePath(mActivity, mURI, mPath);
		mUser = user;
		mPass = pass;
	}

	private static void SortOptionReset() {
		mSoftDirFileOld = -1;
		mSoftImageFileOld = -1;
		mSoftTextFileOld = -1;
		mSoftCompFileOld = -1;
		mSoftPdfFileOld = -1;
		mSoftEpubFileOld = -1;
		mSoftOtherFileOld = -1;
	}

	// ファイル別ソート
	private static void SoftFileOption(ArrayList<FileData> List) {
		// ファイル別のソートオプションを読み込む
		mSoftDirFile = SetSortActivity.getSoftDirFile(mSp);
		mSoftImageFile = SetSortActivity.getSoftImageFile(mSp);
		mSoftTextFile = SetSortActivity.getSoftTextFile(mSp);
		mSoftCompFile = SetSortActivity.getSoftCompFile(mSp);
		mSoftPdfFile = SetSortActivity.getSoftPdfFile(mSp);
		mSoftEpubFile = SetSortActivity.getSoftEpubFile(mSp);
		mSoftOtherFile = SetSortActivity.getSoftOtherFile(mSp);
		mSoftDirTop = SetSortActivity.getSoftDirTop(mSp);
		mSoftFileTop = SetSortActivity.getSoftFileTop(mSp);

		if (mSoftDirFile == 0 && mSoftImageFile == 0 && mSoftTextFile == 0 && mSoftCompFile == 0 && mSoftPdfFile == 0 && mSoftEpubFile == 0 && mSoftOtherFile == 0 && mSoftDirTop == false && mSoftFileTop == 0) {
			// 設定されていなければ戻る
			return;
		}

		try {
			// 乱数を生成する際に落ちる可能性があるのでtry～catchで囲む
			if (!mKeepSortShuffle || mKeepSortShuffle && !mKeepShuffle2) {
				mKeepShuffle2 = true;
				// シャッフルのパターンを更新する場合
				// シャッフル用の乱数を作成
				for (int i = 0; i < 10000; i++) {
					random_data1[i] = random.nextInt(10000);
					random_data2[i] = random.nextInt(10000);
				}
				// 更新をリセット
				SortOptionReset();
			}
			if (mSortMode != mSortModeOld2) {
				// ソートオプションが更新された場合
				// 更新をリセット
				SortOptionReset();
			}
			mSortModeOld2 = mSortMode;
			if (mSortMode == 0) {
				// ソート無しの場合はシャッフルを毎回実行させないため一回のみ
				if (mSoftDirFile != mSoftDirFileOld || mSoftImageFile != mSoftImageFile || mSoftTextFile != mSoftTextFileOld || mSoftCompFile != mSoftCompFileOld || mSoftPdfFile != mSoftPdfFileOld || mSoftEpubFile != mSoftEpubFileOld || mSoftOtherFile != mSoftOtherFile) {
					// ファイル別のソートオプションが更新された場合
					// ソート実行
					Collections.sort(List, new SpecificComparator());
				}
				// 更新
				mSoftDirFileOld = mSoftDirFile;
				mSoftImageFileOld = mSoftImageFile;
				mSoftTextFileOld = mSoftTextFile;
				mSoftCompFileOld = mSoftCompFile;
				mSoftPdfFileOld = mSoftPdfFile;
				mSoftEpubFileOld = mSoftEpubFile;
				mSoftOtherFileOld = mSoftOtherFile;
			}
			else {
				// ソート有りの場合はあらかじめソートされているので毎回実行
				// 毎回同じ乱数を発生させるためシャッフル位置をリセット
				mRandowCount = 0;
				// ソート実行
				Collections.sort(List, new SpecificComparator());
			}
		}
		catch (Exception e) {
		}
	}

	// ソートモード
	public void setMode(int mode, boolean keep) {
		mSortMode = mode;
		if (mSortMode != mSortModeOld) {
			// モードが変化したらシャッフルの保持を解除
			mKeepShuffle = false;
			mKeepShuffle2 = false;
		}
		mSortModeOld = mSortMode;
		mKeepSortShuffle = keep;
		if (mFileList != null) {
			// ソートあり設定の場合
			if (mSortMode == DEF.ZIPSORT_SHUFFLESEP || mSortMode == DEF.ZIPSORT_SHUFFLEMGR) {
				if (!mKeepSortShuffle || mKeepSortShuffle && !mKeepShuffle) {
					mKeepShuffle = true;
					// シャッフル
					ArrayList<FileData> par_list = new ArrayList<FileData>();
					ArrayList<FileData> all_list = new ArrayList<FileData>();
					ArrayList<FileData> dir_list = new ArrayList<FileData>();
					ArrayList<FileData> file_list = new ArrayList<FileData>();
					// ディレクトリとファイルを分離
					for (int i = 0; i < mFileList.size(); i++) {
						if (mFileList.get(i).getType() == FileData.FILETYPE_PARENT) {
							par_list.add(mFileList.get(i));
						}
						else if (mFileList.get(i).getType() == FileData.FILETYPE_DIR) {
							dir_list.add(mFileList.get(i));
							all_list.add(mFileList.get(i));
						}
						else {
							file_list.add(mFileList.get(i));
							all_list.add(mFileList.get(i));
						}
					}
					// 別々にシャッフル
					Collections.shuffle(dir_list);
					Collections.shuffle(file_list);
					Collections.shuffle(all_list);
					// マージ
					mFileList = new ArrayList<FileData>(par_list);
					if (mSortMode == DEF.ZIPSORT_SHUFFLESEP) {
						mFileList.addAll(dir_list);
						mFileList.addAll(file_list);
					}
					else {
						mFileList.addAll(all_list);
					}
					// シャッフルの値を保存
					m3FileList = mFileList;
				}
				else {
					// シャッフルの値を取り出す
					mFileList = m3FileList;
				}
			}
			else {
				Collections.sort(mFileList, new MyComparator());
			}
			// ファイル別ソート
			SoftFileOption(mFileList);
		}
	}

	// リストモード
	public void setParams(boolean hidden, String marker, boolean filter, boolean applydir, boolean fileOnly, boolean folderOnly, boolean parentmove, boolean epubViewer, boolean epubWebViewer, boolean aozorazipfile, boolean aozoratextfile) {
		mHidden = hidden;
		mMarker = marker;
		mFilter = filter;
		mApplyDir = applydir;
		mFileOnly = fileOnly;
		mFolderOnly = folderOnly;
		mParentMove = parentmove;
		mEpubViewer = epubViewer;
		mEpubWebView = epubWebViewer;
		mAozoraZipFile = aozorazipfile;
		mAozoraTextFile = aozoratextfile;
	}

	public static ArrayList<FileData> getFileList() {
		return mFileList;
	}

	public void setFileList(ArrayList<FileData> filelist) {
		mFileList = filelist; 
	}

	public void loadFileList() {
		mDialog = new LoadingDialog(mActivity);
		mDialog.setOnDismissListener(this);
		mDialog.show();

		// サムネイルスレッド開始
		if (mThread == null) {
			mThread = new Thread(this);
			mThread.start();
		}

		// ファイルリスト読み込みのフラグをクリアしておく
		threadstartcheck = false;

		// ファイルリスト読み込みダイアログの表示スレッド開始
		if (mMultiThread == null) {
			mMultiThread = new MultiThread();
			mMultiThread.start();
		}

		return;
	}

	public static void SetReadConfig(SharedPreferences msp, TextManager manager)	{
		mSpaceW = SetTextActivity.getSpaceW(msp);
		mSpaceH = SetTextActivity.getSpaceH(msp);
		mHeadSizeOrg = SetTextActivity.getFontTop(msp);	// 見出し
		mBodySizeOrg = SetTextActivity.getFontBody(msp);	// 本文
		mRubiSizeOrg = SetTextActivity.getFontRubi(msp);	// ルビ
		mInfoSizeOrg = SetTextActivity.getFontInfo(msp);	// ページ情報など
		mMarginWOrg = SetTextActivity.getMarginW(msp);	// 左右余白(設定値)
		mMarginHOrg = SetTextActivity.getMarginH(msp);	// 上下余白(設定値)
		mDensity = mActivity.getResources().getDisplayMetrics().scaledDensity;
		mHeadSize = DEF.calcFontPix(mHeadSizeOrg, mDensity);	// 見出し
		mBodySize = DEF.calcFontPix(mBodySizeOrg, mDensity);	// 本文
		mRubiSize = DEF.calcFontPix(mRubiSizeOrg, mDensity);	// ルビ
		mInfoSize = DEF.calcFontPix(mInfoSizeOrg, mDensity);	// ページ情報など
		mPicSize = SetTextActivity.getPicSize(msp);	// 挿絵サイズ

		mMarginW = DEF.calcDispMargin(mMarginWOrg);				// 左右余白
		mMarginH = mInfoSize + DEF.calcDispMargin(mMarginHOrg);	// 上下余白
		mAscMode = SetTextActivity.getAscMode(msp);
		mEpubAozoraRubyOff = SetEpubActivity.getEpubAozoraRubyOff(msp);

		String fontname = SetTextActivity.getFontName(msp);
		if (fontname != null && fontname.length() > 0) {
			String path = DEF.getFontDirectory();
			mFontFile = path + fontname;
		}
		else {
			mFontFile = null;
		}
		mPaperSel = SetTextActivity.getPaper(msp); // 用紙サイズ
		if (mPaperSel == DEF.PAPERSEL_SCREEN) {
			int cx;
			int cy;
			if(Build.VERSION.SDK_INT <= Build.VERSION_CODES.Q){
				Point point = new Point();
				mActivity.getWindowManager().getDefaultDisplay().getRealSize(point);
				cx = point.x;
				cy = point.y;
			}else{
				WindowMetrics wm = mActivity.getWindowManager().getCurrentWindowMetrics();
				cx = wm.getBounds().width();
				cy = wm.getBounds().height();
			}

			if (cx < cy) {
				mTextWidth = cx;
				mTextHeight = cy;
			}
			else {
				mTextWidth = cy;
				mTextHeight = cx;
			}
		}
		else {
			mTextWidth = DEF.PAPERSIZE[mPaperSel][0];
			mTextHeight = DEF.PAPERSIZE[mPaperSel][1];
		}
		manager.formatTextFile(mTextWidth, mTextHeight, mHeadSize, mBodySize, mRubiSize, mSpaceW, mSpaceH, mMarginW, mMarginH, mPicSize, mFontFile, mAscMode, mEpubAozoraRubyOff);
	}

	public static void ChangeTextSize()
	{
		mChangeTextSize = true;
	}

	public static void FlushFileList()
	{
		mCacheFile = false;
		// リストの内容を更新したらシャッフルの保持を解除
		mKeepShuffle = false;
		mKeepShuffle2 = false;
	}

	private void SetBreakProgressDialogThread() {
		threadstartcheck = true;
	}

	// ファイルリスト読み込みダイアログの表示スレッド
	static class MultiThread extends Thread {
		public void run() {
			try {
				try {
					// 頻繁に表示が行われるのを防ぐため500ミリ秒間待機
					for (int i = 0 ; i < 50 ; i++) {
						if (threadstartcheck) {
							// 500ミリ秒の間に読み込み完了すれば戻る
							// スレッドを終了させて最初から始める
							msendResult();
							return;
						}
						mMultiThread.sleep(10);
					}
				}
				catch (Exception e) {
				}
				// アクティビティがすでに終了している場合はここで処理を中断
				if (mActivity == null || mActivity.isFinishing() || mActivity.isDestroyed()) {
					return;
				}
				// ファイルリスト読み込みダイアログの表示を準備
				Resources res = mActivity.getResources();
				boolean mProgressbarMode = SetFileListActivity.getProgressBarMode(mSp);
				boolean mCancelFileListDialog = SetFileListActivity.getCancelFileListDialog(mSp);
				// 周りをタッチしてダイアログをキャンセルさせる設定を選択式へ変更
				// ダイアログをキャンセルさせない場合は自動的に戻るキーによるキャンセル動作になる
				mProgressDialog = new CustomProgressDialog(res.getString(R.string.loadfilelist), res.getString(R.string.loadingfilelist),!mCancelFileListDialog, mHandler, mProgressbarMode);
				supportFragmentManager = mActivity.getSupportFragmentManager();
				// メイン画面で表示させるためハンドラを得る
				mainHandler = new Handler(Looper.getMainLooper());
				// メイン画面で表示
				mainHandler.post(() -> {
					// 表示直前にもう一度アクティビティの生存確認を行う
					if (mActivity == null || mActivity.isFinishing() || mActivity.isDestroyed()) {
						return;
					}
					try {
						// ダイアログの表示
						mProgressDialog.show(supportFragmentManager, TAG);
						// プログレスバーをリセット
						mProgressDialog.setProgress(0, 0, 0);
					}
					catch (Exception e) {
						e.printStackTrace();
					}
				});
				// 読み込み中の位置の変化量をクリア
				old_progress = progress;
				boolean stop = true;
				while (stop) {
					if (threadstartcheck) {
						// ファイルリスト読み込みが完了していれば終了させる
						mainHandler.post(() -> {
							// メイン画面で表示(クラッシュ防止)
							mProgressDialog.dismissAllowingStateLoss();
						});
						// ループ終了
						stop = false;
					}
					else if (old_progress != progress) {
						// 読み込み中の位置が変化したらプログレスバーを更新
						int finalProgress = progress;
						mainHandler.post(() -> {
							if (mActivity != null && !mActivity.isFinishing() && !mActivity.isDestroyed()) {
								// メイン画面で表示
								mProgressDialog.setProgress(finalProgress, numerator, denominator);
							}
						});
						// 次の位置と比較するため値を保存
						old_progress = progress;
					}
		        }
			} catch  (Exception e) {
				// 処理中断
				mainHandler.post(() -> {
					try {
						if (mActivity != null && !mActivity.isFinishing() && !mActivity.isDestroyed()) {
							// メイン画面で表示(クラッシュ防止)
							mProgressDialog.dismissAllowingStateLoss();
						}
					}
					catch (Exception ex) {
						ex.printStackTrace();
					}
				});
			}
			// スレッドを終了させて最初から始める
			msendResult();
 	 	}
	}

	private static void msendResult() {
		// スレッドを終了させて最初から始める
		mMultiThread = null;
	}

	public static boolean getEncryptionList(String string) {
		return mEncryptionList.contains(string);
	}

	private boolean shouldRunArchiveCheck(String itemUri, long date, int extType, Map<String, String> pageKeyIndex) {
		if (!isEncryptionTarget(FileData.FILETYPE_ARC, extType)) {
			return false;
		}
		String encKey = DEF.resolvePageKeyIndexed(mSp, itemUri, mUser, mPass, pageKeyIndex) + "#encryption";
		int cachedEnc = mSp.getInt(encKey, -1);
		boolean dateChanged = isDateChanged(itemUri, date, pageKeyIndex);
		// 未キャッシュ、または更新日時が変わったときだけ実行
		return (cachedEnc == -1) || dateChanged;
	}

	private static final class PendingProbe {
		final int index;
		final String name;
		final String uri;
		final long date;
		final int type;
		final int extType;
		final boolean checkEnc;

		PendingProbe(int index, String name, String uri, long date, int type, int extType, boolean checkEnc) {
			this.index = index;
			this.name = name;
			this.uri = uri;
			this.date = date;
			this.type = type;
			this.extType = extType;
			this.checkEnc = checkEnc;
		}
	}

	private static final class ProbeResult {
		final int index;
		final boolean success;
		final Integer updatedMaxpage;
		final Boolean encrypted;
		final String prefUrl;
		final Integer prefMaxpage;
		final Integer prefDateSec;
		final String encPrefKey;
		final Integer encPrefValue;

		private ProbeResult(int index, boolean success, Integer updatedMaxpage, Boolean encrypted, String prefUrl, Integer prefMaxpage, Integer prefDateSec, String encPrefKey, Integer encPrefValue) {
			this.index = index;
			this.success = success;
			this.updatedMaxpage = updatedMaxpage;
			this.encrypted = encrypted;
			this.prefUrl = prefUrl;
			this.prefMaxpage = prefMaxpage;
			this.prefDateSec = prefDateSec;
			this.encPrefKey = encPrefKey;
			this.encPrefValue = encPrefValue;
		}

		static ProbeResult failed(int index) {
			return new ProbeResult(index, false, null, null, null, null, null, null, null);
		}

		static ProbeResult ok(int index, Integer updatedMaxpage, Boolean encrypted, String prefUrl, Integer prefMaxpage, Integer prefDateSec, String encPrefKey, Integer encPrefValue) {
			return new ProbeResult(index, true, updatedMaxpage, encrypted, prefUrl, prefMaxpage, prefDateSec, encPrefKey, encPrefValue);
		}
	}

	private boolean isSafPath(String currentPath, int accessType) {
		if (accessType == DEF.ACCESS_TYPE_SAF) {
			return true;
		}
		return currentPath != null && currentPath.startsWith("content://");
	}

	private boolean isExternalStorageTarget(String currentPath) {
		if (currentPath == null || currentPath.isEmpty()) {
			return false;
		}
		int accessType = FileAccess.accessType(currentPath);
		// SAF URI の場合: externalstorage.documents の authority を確認
		if (isSafPath(currentPath, accessType)) {
			String lower = currentPath.toLowerCase(Locale.US);
			// 内蔵(primary)は外部SDではない。それ以外のボリュームID(XXXX-XXXX等)は外部SDの可能性が高い
			if (lower.contains("com.android.externalstorage.documents")) {
				if (lower.contains("%3aprimary") || lower.contains(":primary") || lower.contains("/primary")) {
					return false;
				}
				return true;
			}
			return false;
		}
		// ローカルストレージ以外(SMB/WebDAV/FTP/SFTP等)はここでは外部SD扱いしない
		if (accessType != DEF.ACCESS_TYPE_LOCAL) {
			return false;
		}
		String lower = currentPath.toLowerCase(Locale.US);
		// 内蔵ストレージ系は除外
		if (lower.equals("/sdcard") || lower.startsWith("/sdcard/")
			|| lower.equals("/storage/emulated") || lower.startsWith("/storage/emulated/")) {
			return false;
		}
		// /mnt/media_rw/ 配下はリムーバブルメディア系
		if (lower.startsWith("/mnt/media_rw/")) {
			return true;
		}
		// /storage/<volumeId>/... の <volumeId> が SDカードUUID形式(XXXX-XXXX等)か確認
		if (lower.startsWith("/storage/")) {
			String rest = currentPath.substring("/storage/".length());
			int slashIdx = rest.indexOf('/');
			String volId = (slashIdx >= 0) ? rest.substring(0, slashIdx) : rest;
			if (!volId.isEmpty() && !"emulated".equalsIgnoreCase(volId) && !"self".equalsIgnoreCase(volId)) {
				if (EXTERNAL_SD_VOL_PATTERN.matcher(volId).matches()) {
					return true;
				}
			}
		}
		return false;
	}

	private boolean isInterrupted(Thread targetThread) {
		return Thread.currentThread().isInterrupted() || (targetThread != null && targetThread.isInterrupted());
	}

	private void dismissProgressDialogOnce() {
		if (!mProgressDialogDismissed) {
			mProgressDialogDismissed = true;
			SetBreakProgressDialogThread();
		}
	}

	private void cancelAllFutures(Collection<Future<ProbeResult>> futures, ExecutorService executor) {
		if (futures != null) {
			for (Future<ProbeResult> f : futures) {
				if (f != null && !f.isDone()) {
					f.cancel(true);
				}
			}
		}
		if (executor != null) {
			executor.shutdownNow();
		}
	}

	private String resolveItemUri(String currentPath, String name, int type) {
		if ((type == FileData.FILETYPE_TXT || type == FileData.FILETYPE_EPUB) && FileAccess.accessType(currentPath) == DEF.ACCESS_TYPE_SAF) {
			return currentPath + name;
		}
		return DEF.relativePath(mActivity, currentPath, name);
	}

	// マルチスレッドが実行可能かを調べる
	private int resolveWorkerThreads(String currentPath, boolean hasArchiveCheck) {
		int accessType = FileAccess.accessType(currentPath);
		// 現在の JVM が利用できるプロセッサ(論理コア)数を返す
		int cores = Math.max(1, Runtime.getRuntime().availableProcessors());
		boolean isLocalOrSaf = (accessType == DEF.ACCESS_TYPE_LOCAL || accessType == DEF.ACCESS_TYPE_SAF);

		if (!isLocalOrSaf) {
			// ローカルストレージとストレージアクセスフレームワーク以外はスレッドを1にする
			return hasArchiveCheck ? 1 : Math.min(2, cores);
		}
		int cap = hasArchiveCheck ? 2 : 4;
		return Math.min(cap, cores);
	}

	// 項目ごとに並列ワーカーで重い判定(暗号化チェック等)を行うか判定する
	private boolean needsHeavyProbe(FileData item, String itemName, String itemUri, boolean hidden, String marker, Map<String, String> pageKeyIndex) {

		if (item == null) {
			return false;
		}
		int type = item.getType();
		if (type == FileData.FILETYPE_NONE || type == FileData.FILETYPE_EPUB_SUB || type == FileData.FILETYPE_IMG) {
			return false;
		}
		if (shouldRemoveItem(item, itemName, hidden, marker)) {
			return false;
		}
		// 未読ファイルは対象外
		int state = readPageState(itemUri, pageKeyIndex);
		if (state == DEF.PAGENUMBER_UNREAD) {
			return false;
		}

		long date = item.getDate();
		boolean dateChanged = isDateChanged(itemUri, date, pageKeyIndex);
		int maxpage = readMaxpage(itemUri, pageKeyIndex);
		boolean missingMaxpage = (maxpage == DEF.PAGENUMBER_NONE);

		boolean needPageReload = false;
		if (type == FileData.FILETYPE_ARC || type == FileData.FILETYPE_PDF) {
			if (!(mAozoraZipFile && hasValidAozoraEntry(itemUri, "#aozora"))) {
				needPageReload = dateChanged || missingMaxpage;
			}
		}
		// キャッシュ済みの暗号化判定と更新日時を比較し、必要なものだけプローブ対象にする
		boolean needEncCheck = false;
		if (type == FileData.FILETYPE_ARC && isEncryptionTarget(type, item.getExtType()) && mCheckArchiveResult) {
			String encKey = DEF.resolvePageKeyIndexed(mSp, itemUri, mUser, mPass, pageKeyIndex) + "#encryption";
			int cachedEnc = mSp.getInt(encKey, -1);
			needEncCheck = (cachedEnc == -1) || dateChanged;
		}
	
		return needPageReload || needEncCheck;
	}

	private boolean isDateChanged(String uri, long date, Map<String, String> pageKeyIndex) {
		int nowdate = FileSelectActivity.getResolvePageKey() ? mSp.getInt(DEF.resolvePageKeyIndexed(mSp, uri, mUser, mPass, pageKeyIndex) + "#date", DEF.PAGENUMBER_UNREAD) : mSp.getInt(DEF.createUrl(uri, mUser, mPass) + "#date", DEF.PAGENUMBER_UNREAD);
		return nowdate != (date / 1000);
	}

	private boolean isEncryptionTarget(int type, int extType) {
		if (type == FileData.FILETYPE_PDF) {
			return false;
		}
		if (type == FileData.FILETYPE_ARC) {
			return extType == FileData.EXTTYPE_ZIP || extType == FileData.EXTTYPE_RAR || extType == FileData.EXTTYPE_7Z;
		}
		return false;
	}

	private boolean hasValidAozoraEntry(String uri, String suffix) {
		String rawValue = mSp.getString(DEF.createUrl(uri, mUser, mPass) + suffix, null);
		if (rawValue == null) {
			return false;
		}
		String[] parts = rawValue.split(",");
		if (parts.length < 6) {
			return false;
		}
		try {
			int rawState = Integer.parseInt(parts[0]);
			int mp = Integer.parseInt(parts[1]);
			if ("#aozora".equals(suffix) && rawState == -1 && mp == -1) {
				return false;
			}
			return true;
		}
		catch (Exception ignored) {
			return false;
		}
	}

	// ワーカープール上で 1 件分のアーカイブ暗号化チェックを安全に実行する
	private ProbeResult executeSafeProbe(
		int idx, String currentPath, String itemName, String itemUri, long date,
		int type, int extType, boolean checkEnc,
		Map<String, String> pageKeyIndex, int logLevel) {

		long tProbeStart = System.nanoTime();
		long loadImgMs = -1L;
		long txtLenMs = -1L;
		long arcCheckMs = -1L;

		Integer maxpageObj = null;
		String prefUrl = null;
		Integer prefMaxpage = null;
		Integer prefDateSec = null;
		Boolean encryptedObj = null;
		String encPrefKey = null;
		Integer encPrefVal = null;

		try {
			if (Thread.currentThread().isInterrupted()) {
				return ProbeResult.failed(idx);
			}

			boolean dateChanged = isDateChanged(itemUri, date, pageKeyIndex);

			if (type == FileData.FILETYPE_TXT) {
				ImageManager localImgMgr = null;
				TextManager localTxtMgr = null;
				try {
					long t0 = System.nanoTime();
					localImgMgr = new ImageManager(mActivity, currentPath, "", mUser, mPass, 0, mHandler, mHidden, ImageManager.OPENMODE_TEXTVIEW, 1);
					localImgMgr.LoadImageList(0, 0, 0, 0, 0);
					loadImgMs = elapsedMs(t0);
					logSlowStep(logLevel, "txt_load_img", itemName, loadImgMs, "type=TXT");
					if (Thread.currentThread().isInterrupted()) {
						return ProbeResult.failed(idx);
					}
					long t1 = System.nanoTime();
					localTxtMgr = new TextManager(localImgMgr, itemName, mUser, mPass, mHandler, mActivity, FileData.FILETYPE_TXT);
					SetReadConfig(mSp, localTxtMgr);
					int mp = localTxtMgr.length();
					txtLenMs = elapsedMs(t1);
					logSlowStep(logLevel, "txt_length", itemName, txtLenMs, "pages=" + mp);
					maxpageObj = mp;
					prefUrl = DEF.createUrl(itemUri, mUser, mPass);
					prefMaxpage = mp;
					prefDateSec = (int) (date / 1000);
				}
				finally {
					closeLocalManagers(localTxtMgr, localImgMgr);
				}
			}
			else if (type == FileData.FILETYPE_ARC || type == FileData.FILETYPE_PDF) {
				if (dateChanged && !(mAozoraZipFile && hasValidAozoraEntry(itemUri, "#aozora"))) {
					ImageManager localImgMgr = null;
					try {
						long t0 = System.nanoTime();
						localImgMgr = new ImageManager(mActivity, currentPath, itemName, mUser, mPass, 0, mHandler, mHidden, ImageManager.OPENMODE_VIEW, 1);
						localImgMgr.LoadImageList(0, 0, 0, 0, 0);
						int mp = localImgMgr.length();
						loadImgMs = elapsedMs(t0);
						logSlowStep(logLevel, "arc_load_img", itemName, loadImgMs, "ext=" + extType + ", pages=" + mp);
						maxpageObj = mp;
						prefUrl = DEF.createUrl(itemUri, mUser, mPass);
						prefMaxpage = mp;
						prefDateSec = (int) (date / 1000);
					}
					finally {
						closeLocalManagers(null, localImgMgr);
					}
				}

				if (!Thread.currentThread().isInterrupted() && checkEnc
						&& shouldRunArchiveCheck(itemUri, date, extType, pageKeyIndex)) {
					String key = DEF.resolvePageKeyIndexed(mSp, itemUri, mUser, mPass, pageKeyIndex) + "#encryption";
					long t2 = System.nanoTime();
					ArchiveChecker.CheckResult chk = ArchiveChecker.checkSingleArchive(mActivity, itemUri, mUser, mPass);
					arcCheckMs = elapsedMs(t2);
					boolean isEnc = (chk != null) && Boolean.TRUE.equals(chk.encrypted);
					logSlowStep(logLevel, "arc_check", itemName, arcCheckMs, "ext=" + extType + ", enc=" + isEnc);
					if (chk != null) {
						encryptedObj = isEnc;
						encPrefKey = key;
						encPrefVal = isEnc ? 1 : 0;
					}
				}
			}
			else if (type == FileData.FILETYPE_EPUB) {
				if (DEF.TEXT_VIEWER == mEpubViewer && !mEpubWebView) {
					String epubUri = itemUri + "META-INF/container.xml";
					int nowdate = FileSelectActivity.getResolvePageKey()
						? mSp.getInt(DEF.resolvePageKeyIndexed(mSp, itemUri, mUser, mPass, pageKeyIndex) + "#date", DEF.PAGENUMBER_UNREAD)
						: mSp.getInt(DEF.createUrl(itemUri, mUser, mPass) + "#date", DEF.PAGENUMBER_UNREAD);
					if (nowdate != (date / 1000) || mChangeTextSize) {
						ImageManager localImgMgr = null;
						TextManager localTxtMgr = null;
						try {
							long t0 = System.nanoTime();
							localImgMgr = new ImageManager(mActivity, mURI + mPath, itemName, mUser, mPass, 0, mHandler, mHidden, ImageManager.OPENMODE_TEXTVIEW, 1);
							localImgMgr.LoadImageList(0, 0, 0, 0, 0);
							loadImgMs = elapsedMs(t0);
							logSlowStep(logLevel, "epub_load_img", itemName, loadImgMs, "type=EPUB");
							long t1 = System.nanoTime();
							localTxtMgr = new TextManager(localImgMgr, "META-INF/container.xml", mUser, mPass, mHandler, mActivity, FileData.FILETYPE_EPUB);
							SetReadConfig(mSp, localTxtMgr);
							int mp = localTxtMgr.length();
							txtLenMs = elapsedMs(t1);
							logSlowStep(logLevel, "epub_length", itemName, txtLenMs, "pages=" + mp);
							maxpageObj = mp;
							prefUrl = DEF.createUrl(epubUri, mUser, mPass);
							prefMaxpage = mp;
							prefDateSec = (int) (date / 1000);
						}
						finally {
							closeLocalManagers(localTxtMgr, localImgMgr);
						}
					}
				}
				else if (!(DEF.TEXT_VIEWER == mEpubViewer && mEpubWebView) && (dateChanged || mChangeTextSize)) {
					ImageManager localImgMgr = null;
					try {
						long t0 = System.nanoTime();
						localImgMgr = new ImageManager(mActivity, currentPath, "", mUser, mPass, 0, mHandler, mHidden, ImageManager.OPENMODE_VIEW, 1);
						localImgMgr.LoadImageList(0, 0, 0, 0, 0);
						int mp = localImgMgr.length();
						loadImgMs = elapsedMs(t0);
						logSlowStep(logLevel, "epub_img_load", itemName, loadImgMs, "pages=" + mp);
						maxpageObj = mp;
						prefUrl = DEF.createUrl(itemUri, mUser, mPass);
						prefMaxpage = mp;
						prefDateSec = (int) (date / 1000);
					}
					finally {
						closeLocalManagers(null, localImgMgr);
					}
				}
			}
			else if (type == FileData.FILETYPE_DIR && dateChanged) {
				ImageManager localImgMgr = null;
				try {
					long t0 = System.nanoTime();
					localImgMgr = new ImageManager(mActivity, currentPath, itemName, mUser, mPass, 0, mHandler, mHidden, ImageManager.OPENMODE_VIEW, 1);
					localImgMgr.LoadImageList(0, 0, 0, 0, 0);
					int mp = localImgMgr.length();
					loadImgMs = elapsedMs(t0);
					logSlowStep(logLevel, "dir_load_img", itemName, loadImgMs, "pages=" + mp);
					maxpageObj = mp;
					prefUrl = DEF.createUrl(itemUri, mUser, mPass);
					prefMaxpage = mp;
					prefDateSec = (int) (date / 1000);
				}
				finally {
					closeLocalManagers(null, localImgMgr);
				}
			}

			long totalProbeMs = elapsedMs(tProbeStart);
			if (totalProbeMs >= SLOW_STEP_THRESHOLD_MS) {
				Logcat.i(logLevel, String.format(Locale.US, "ProbeDetail[name=%s, total=%dms, loadImg=%dms, txtLen=%dms, arcCheck=%dms]", sanitizeLogValue(itemName), totalProbeMs, loadImgMs, txtLenMs, arcCheckMs));
			}
			return ProbeResult.ok(idx, maxpageObj, encryptedObj, prefUrl, prefMaxpage, prefDateSec, encPrefKey, encPrefVal);
		}
		catch (Exception e) {
			Logcat.e(logLevel, String.format(Locale.US, "ProbeError[name=%s, elapsed=%dms, loadImg=%dms, txtLen=%dms, arcCheck=%dms]", sanitizeLogValue(itemName), elapsedMs(tProbeStart), loadImgMs, txtLenMs, arcCheckMs), e);
			return ProbeResult.failed(idx);
		}
	}

	private long resolveProbeTimeoutSeconds(String currentPath, boolean hasArchiveCheck) {
		int accessType = FileAccess.accessType(currentPath);
		if (accessType == DEF.ACCESS_TYPE_LOCAL || accessType == DEF.ACCESS_TYPE_SAF) {
			if (isExternalStorageTarget(currentPath)) {
				// 外部SDカード(またはSD由来SAF)はI/O遅延を見越して余裕を持たせる
				return hasArchiveCheck ? SDCARD_PROBE_TIMEOUT_SEC : 20L;
			}
			return hasArchiveCheck ? INTERNAL_PROBE_TIMEOUT_SEC : 10L;
		}
		// SMB / WebDAV / FTP / SFTP 等のリモート系
		return REMOTE_PROBE_TIMEOUT_SEC;
	}

	// Future の完了をタイムアウト付きで待ち、失敗・タイムアウト・例外・中断の理由を返す
	private ProbeResult awaitProbeResultWithCancel(
		Future<ProbeResult> future,
		int index,
		long timeoutSec,
		Thread ownerThread,
		Map<Integer, Future<ProbeResult>> futures,
		ExecutorService exec,
		int logLevel) {
		long tWaitStart = System.nanoTime();
		try {
			ProbeResult res = future.get(timeoutSec, TimeUnit.SECONDS);
			return (res != null) ? res : ProbeResult.failed(index);
		}
		catch (TimeoutException e) {
			Logcat.w(logLevel, String.format(Locale.US, "ProbeFallback[reason=timeout, idx=%d, timeoutSec=%d, elapsed=%dms]", index, timeoutSec, elapsedMs(tWaitStart)));
			future.cancel(true);
			return ProbeResult.failed(index);
		}
		catch (InterruptedException e) {
			Thread.currentThread().interrupt();
			cancelAllFutures(futures != null ? futures.values() : null, exec);
			return ProbeResult.failed(index);
		}
		catch (ExecutionException e) {
			Logcat.e(logLevel, String.format(Locale.US, "ProbeFallback[reason=exception, idx=%d, elapsed=%dms]", index, elapsedMs(tWaitStart)), e.getCause());
			return ProbeResult.failed(index);
		}
	}

	// プローブが成功した結果を SharedPreferences と FileData に反映する
	private void applySuccessfulProbeResult(FileData item, String name, String currentPath, ProbeResult res, int mMargin) {
		if (item == null || res == null || !res.success) {
			return;
		}
		// ページ数・更新日時・暗号化キャッシュを SharedPreferences へまとめて保存
		SharedPreferences.Editor ed = null;
		if (res.prefUrl != null && res.prefMaxpage != null && res.prefDateSec != null) {
			ed = mSp.edit();
			ed.putInt(res.prefUrl + "#maxpage", res.prefMaxpage);
			ed.putInt(res.prefUrl + "#date", res.prefDateSec);
		}
		if (res.encPrefKey != null && res.encPrefValue != null) {
			if (ed == null) {
				ed = mSp.edit();
			}
			ed.putInt(res.encPrefKey, res.encPrefValue);
		}
		if (ed != null) {
			ed.apply();
		}
		// 暗号化対象リストへ反映(既存仕様に合わせて name を登録)
		if (Boolean.TRUE.equals(res.encrypted)) {
			if (!mEncryptionList.contains(name)) {
				mEncryptionList.add(name);
			}
		}
		// 現在の閲覧状態を読み取り、ページ数更新に伴う未読・読了状態を反映
		String itemUri = resolveItemUri(currentPath, name, item.getType());
		int state = readPageState(itemUri, DEF.buildPageKeyIndex(mSp));
		if (res.updatedMaxpage != null) {
			int mp = res.updatedMaxpage;
			if (state >= 0) {
				if (mp == DEF.PAGENUMBER_NONE) {
					state = DEF.PAGENUMBER_UNREAD;
				}
				else if (state >= mp - mMargin) {
					state = DEF.PAGENUMBER_READ;
				}
			}
			item.setMaxpage(mp);
		}
		item.setState(state);
	}

	// プローブ失敗・タイムアウト・例外時のフォールバック処理
	private void applyFallbackState(FileData item, String name, String itemUri, Map<String, String> pageKeyIndex, int mMargin) {
		applyStateFromPreferences(item, name, itemUri, pageKeyIndex, mMargin);
	}

	// 通常スキップ時(プローブ不要時)に、保存済み状態から表示値を復元する
	private void applyCachedState(FileData item, String name, String itemUri, Map<String, String> pageKeyIndex, int mMargin) {
		applyStateFromPreferences(item, name, itemUri, pageKeyIndex, mMargin);
	}

	private void applyStateFromPreferences(FileData item, String name, String itemUri, Map<String, String> pageKeyIndex, int mMargin) {
		int type = item.getType();
		int state = DEF.PAGENUMBER_UNREAD;
		int maxpage = DEF.PAGENUMBER_NONE;

		if (type == FileData.FILETYPE_TXT) {
			if (mAozoraTextFile && tryApplyAozoraState(item, itemUri, "#aozora")) {
				return;
			}
			maxpage = readMaxpage(itemUri, pageKeyIndex);
			state = readPageState(itemUri, pageKeyIndex);
			item.setMaxpage(resolveDisplaySize(state, maxpage));
			item.setState(state);
		}
		else if (type == FileData.FILETYPE_ARC || type == FileData.FILETYPE_PDF) {
			if (mAozoraZipFile && tryApplyAozoraState(item, itemUri, "#aozora")) {
				return;
			}
			maxpage = readMaxpage(itemUri, pageKeyIndex);
			state = readPageState(itemUri, pageKeyIndex);
			item.setMaxpage(resolveDisplaySize(state, maxpage));
			item.setState(state);
		}
		else if (type == FileData.FILETYPE_EPUB) {
			if (DEF.TEXT_VIEWER == mEpubViewer && !mEpubWebView) {
				String epubUri = itemUri + "META-INF/container.xml";
				maxpage = mSp.getInt(DEF.createUrl(epubUri, mUser, mPass) + "#maxpage", DEF.PAGENUMBER_NONE);
				state = mSp.getInt(DEF.createUrl(epubUri, mUser, mPass), DEF.PAGENUMBER_UNREAD);
				item.setMaxpage(resolveDisplaySize(state, maxpage));
				item.setState(state);
			}
			else if (DEF.TEXT_VIEWER == mEpubViewer && mEpubWebView) {
				if (!tryApplyAozoraState(item, itemUri, "#newepub")) {
					item.setState(DEF.PAGENUMBER_UNREAD);
				}
			}
			else {
				maxpage = readMaxpage(itemUri, pageKeyIndex);
				state = readPageState(itemUri, pageKeyIndex);
				item.setMaxpage(resolveDisplaySize(state, maxpage));
				item.setState(state);
			}
		}
		else if (type == FileData.FILETYPE_DIR) {
			maxpage = readMaxpage(itemUri, pageKeyIndex);
			state = readPageState(itemUri, pageKeyIndex);
			if (state >= 0) {
				item.setMaxpage(resolveDisplaySize(state, maxpage));
			}
			item.setState(state);
		}
		else if (type == FileData.FILETYPE_IMG) {
			item.setState(DEF.PAGENUMBER_NONE);
		}
	}

	private int readMaxpage(String uri, Map<String, String> pageKeyIndex) {
		return FileSelectActivity.getResolvePageKey() ? mSp.getInt(DEF.resolvePageKeyIndexed(mSp, uri, mUser, mPass, pageKeyIndex) + "#maxpage", DEF.PAGENUMBER_NONE) : mSp.getInt(DEF.createUrl(uri, mUser, mPass) + "#maxpage", DEF.PAGENUMBER_NONE);
	}

	private int readPageState(String uri, Map<String, String> pageKeyIndex) {
		return FileSelectActivity.getResolvePageKey() ? mSp.getInt(DEF.resolvePageKeyIndexed(mSp, uri, mUser, mPass, pageKeyIndex), DEF.PAGENUMBER_UNREAD) : mSp.getInt(DEF.createUrl(uri, mUser, mPass), DEF.PAGENUMBER_UNREAD);
	}

	private int resolveDisplaySize(int state, int maxpage) {
		if (state < 0 || maxpage == DEF.PAGENUMBER_NONE) {
			return maxpage;
		}
		return maxpage;
	}

	private boolean tryApplyAozoraState(FileData item, String uri, String suffix) {
		String rawValue = mSp.getString(DEF.createUrl(uri, mUser, mPass) + suffix, null);
		if (rawValue == null) {
			return false;
		}
		String[] parts = rawValue.split(",");
		if (parts.length < 6) {
			return false;
		}
		try {
			int rawState = Integer.parseInt(parts[0]);
			int mp = Integer.parseInt(parts[1]);
			if ("#aozora".equals(suffix) && rawState == -1 && mp == -1) {
				item.setState(DEF.PAGENUMBER_UNREAD);
				return true;
			}
			int st = (rawState == 0 && mp == 0) ? -1 : (rawState == mp ? -2 : rawState - 1);
			item.setMaxpage(mp);
			item.setState(st);
			return true;
		}
		catch (Exception ignored) {
			return false;
		}
	}

	private boolean shouldRemoveItem(FileData item, String name, boolean hidden, String marker) {
		int type = item.getType();
		if (type == FileData.FILETYPE_NONE || type == FileData.FILETYPE_EPUB_SUB) {
			return true;
		}
		boolean isDirEntry = (type == FileData.FILETYPE_DIR || type == FileData.FILETYPE_PARENT);
		if (!isDirEntry && hidden && DEF.checkHiddenFile(name)) {
			return true;
		}
		if (mFileOnly && isDirEntry) {
			return true;
		}
		if (mFolderOnly && !isDirEntry) {
			return true;
		}

		boolean hit = false;
		if (marker != null) {
			if (name.toUpperCase(Locale.ROOT).contains(marker)) {
				hit = true;
			}
			if (mFilter) {
				if (!hit) {
					return true;
				}
				if (!mApplyDir && type == FileData.FILETYPE_DIR) {
					return true;
				}
			}
		}
		item.setMarker(hit);
		return false;
	}

	private void applySortAndFileOption(ArrayList<FileData> fileList) {
		if (mSortMode != 0) {
			// ソートあり設定の場合
			if (mSortMode == DEF.ZIPSORT_SHUFFLESEP || mSortMode == DEF.ZIPSORT_SHUFFLEMGR) {
				if (!mKeepSortShuffle || !mKeepShuffle) {
					mKeepShuffle = true;
					// シャッフル
					ArrayList<FileData> parList = new ArrayList<>();
					ArrayList<FileData> allList = new ArrayList<>();
					ArrayList<FileData> dirList = new ArrayList<>();
					ArrayList<FileData> fList = new ArrayList<>();
					// ディレクトリとファイルを分離
					for (int i = 0; i < fileList.size(); i++) {
						FileData entry = fileList.get(i);
						if (entry.getType() == FileData.FILETYPE_PARENT) {
							parList.add(entry);
						}
						else if (entry.getType() == FileData.FILETYPE_DIR) {
							dirList.add(entry);
							allList.add(entry);
						}
						else {
							fList.add(entry);
							allList.add(entry);
						}
					}
					// 別々にシャッフル
					Collections.shuffle(dirList);
					Collections.shuffle(fList);
					Collections.shuffle(allList);
					// マージ
					ArrayList<FileData> merged = new ArrayList<>(parList);
					if (mSortMode == DEF.ZIPSORT_SHUFFLESEP) {
						merged.addAll(dirList);
						merged.addAll(fList);
					}
					else {
						merged.addAll(allList);
					}
					fileList.clear();
					fileList.addAll(merged);
					// シャッフルの値を保存
					m3FileList = new ArrayList<>(fileList);
				}
				else {
					// シャッフルの値を取り出す
					fileList.clear();
					fileList.addAll(m3FileList);
				}
			}
			else {
				Collections.sort(fileList, new MyComparator());
			}
		}
		// ファイル別ソート
		SoftFileOption(fileList);
	}

	private void closeLocalManagers(TextManager localTxtMgr, ImageManager localImgMgr) {
		if (localTxtMgr != null) {
			try {
				localTxtMgr.release();
			}
			catch (Exception ignored) {
			}
		}
		if (localImgMgr != null) {
			try {
				localImgMgr.close();
			}
			catch (Exception ignored) {
			}
		}
	}

	private static long elapsedMs(long startNs) {
		return (System.nanoTime() - startNs) / 1_000_000L;
	}

	private static void logSlowStep(int logLevel, String step, String name, long ms, String extra) {
		if (ms >= SLOW_STEP_THRESHOLD_MS) {
			Logcat.w(logLevel, String.format(
				Locale.US,
				"ProbeSlow[step=%s, ms=%d, name=%s%s]",
				step,
				ms,
				sanitizeLogValue(name),
				(extra != null && !extra.isEmpty()) ? (", " + extra) : ""
			));
		}
	}

	private static String formatAccessTypeTag(String currentPath) {
		int accessType = FileAccess.accessType(currentPath);
		if (accessType == DEF.ACCESS_TYPE_LOCAL) {
			return "local";
		}
		if (accessType == DEF.ACCESS_TYPE_SAF) {
			return "saf";
		}
		return "type_" + accessType;
	}

	private static String formatCacheStateTag(boolean cacheFile, boolean fastReadOff) {
		if (fastReadOff) {
			return "bypass";
		}
		return cacheFile ? "hit" : "miss";
	}

	private static String sanitizeTag(String raw, String fallback) {
		if (raw == null || raw.isEmpty()) {
			return fallback;
		}
		String cleaned = raw.replaceAll("[^A-Za-z0-9_-]", "_");
		return cleaned.isEmpty() ? fallback : cleaned;
	}

	private static String sanitizeLogValue(String value) {
		if (value == null) {
			return "null";
		}
		return value.replaceAll("[\\r\\n\\t]", " ");
	}

	// マルチスレッド対応のため全面的に書き直した
	@Override
	public void run() {
		int logLevel = Logcat.LOG_LEVEL_WARN;
		mProgressDialogDismissed = false;
		long tStart = SystemClock.elapsedRealtime();

		Thread thread = mThread;
		boolean hidden = mHidden;
		String marker = (mMarker != null) ? mMarker.toUpperCase(Locale.ROOT) : "";
		if (marker.isEmpty()) {
			// 空文字列ならnullにする
			marker = null;
		}

		ArrayList<FileData> fileList;
		mFileList = null;

		String currentPath = DEF.relativePath(mActivity, mURI, mPath);
		// ファイルリストのキャッシュを参照しない場合はtrue
		mFileListFastReadOff = SetFileListActivity.GetFileListFastReadOff(mSp);

		Map<Integer, Future<ProbeResult>> futures = null;
		ExecutorService executor = null;

		try {
			if (isInterrupted(thread)) {
				return;
			}
			// ファイル一覧取得またはキャッシュ参照
			if (!mCacheFile || mFileListFastReadOff) {
				fileList = FileAccess.listFiles(mActivity, currentPath, mUser, mPass, mHandler);

				if (isInterrupted(thread)) {
					// 処理中断
					return;
				}

				if (fileList == null || fileList.isEmpty()) {
					Logcat.d(logLevel, "ファイルがありません.");
					fileList = new ArrayList<FileData>();
					String parentUri = FileAccess.parent(mActivity, mPath);
					FileData fileData;

					if (!parentUri.isEmpty()  && mParentMove) {
						// 親フォルダを表示
						fileData = new FileData(mActivity, "..", DEF.PAGENUMBER_NONE);
						fileList.add(fileData);
					}

					// SDカードフォルダより上のフォルダの場合
					String[] sdCardPaths = FileAccess.getExtSdCardPaths(mActivity);
					for (int i = 0; i < sdCardPaths.length; ++i) {
						Logcat.i(logLevel, "SD Card Path=" + sdCardPaths[i] + ", mURI=" + mURI + ", mPath=" + mPath + ", currentPath=" + currentPath);
						if (sdCardPaths[i].startsWith(currentPath) && !sdCardPaths[i].equals(currentPath)) {
							int pos = sdCardPaths[i].indexOf("/", mPath.length());
							if (pos >= 0) {
								String dir = sdCardPaths[i].substring(mPath.length(), pos + 1);
								//途中のフォルダを表示対象に追加
								fileData = new FileData(mActivity, dir, DEF.PAGENUMBER_UNREAD);
								if (!fileList.contains(fileData)) {
									Logcat.i(logLevel, "追加 dir=" + dir);
									fileList.add(fileData);
								}
							}
						}
					}

					// 処理中断
					sendResult(true, thread);
					mFileList = fileList;
					return;
				}

				String parentUri = FileAccess.parent(mActivity, mPath);
				if (!parentUri.isEmpty() && mParentMove) {
					FileData fileData = new FileData(mActivity, "..", DEF.PAGENUMBER_NONE);
					fileList.add(0, fileData);
				}
				m2FileList = fileList;
				mCacheFile = true;
			}
			else {
				fileList = m2FileList;
			}

			long tAfterList = SystemClock.elapsedRealtime();

			if (isInterrupted(thread)) {
				return;
			}

			// ページキーインデックスの事前構築
			Map<String, String> pageKeyIndex = DEF.buildPageKeyIndex(mSp);
			long tAfterIndex = SystemClock.elapsedRealtime();

			int mMargin = ImageActivity.isDualMode();
			mEncryptionList = new HashSet<>();
			mCheckArchiveResult = SetFileListActivity.getArchivePasswordIcon(mSp);

			int count = fileList.size();
			List<PendingProbe> pendingList = new ArrayList<>();
			Map<Integer, PendingProbe> pendingByIndex = new HashMap<>();

			// 重いプローブ対象だけを抽出(0件ならスレッドプールを作らない)
			for (int i = count - 1; i >= 0; i--) {
				if (isInterrupted(thread)) {
					return;
				}
				FileData item = fileList.get(i);
				String itemName = item.getName();
				String itemUri = resolveItemUri(currentPath, itemName, item.getType());

				if (needsHeavyProbe(item, itemName, itemUri, hidden, marker, pageKeyIndex)) {
					boolean checkEnc = (mCheckArchiveResult || isDateChanged(itemUri, item.getDate(), pageKeyIndex));
					PendingProbe p = new PendingProbe(i, itemName, itemUri, item.getDate(), item.getType(), item.getExtType(), checkEnc);
					pendingList.add(p);
					pendingByIndex.put(i, p);
				}
			}

			int taskCount = pendingList.size();
			int workerCount = 0;

			if (taskCount >= 2) {
				// マルチスレッドが実行可能かを調べる
				int desired = resolveWorkerThreads(currentPath, mCheckArchiveResult);
				workerCount = Math.min(desired, taskCount);
				if (workerCount > 1) {
					// マルチスレッド実行
					executor = Executors.newFixedThreadPool(workerCount);
					futures = new HashMap<>(taskCount * 2);

					for (PendingProbe p : pendingList) {
						if (isInterrupted(thread)) {
							cancelAllFutures(futures.values(), executor);
							return;
						}
						Callable<ProbeResult> task = () -> {
							if (Thread.currentThread().isInterrupted()) {
								return ProbeResult.failed(p.index);
							}
							// ワーカープール上で 1 件分のアーカイブ暗号化チェックを安全に実行する
							return executeSafeProbe(p.index, currentPath, p.name, p.uri, p.date, p.type, p.extType, p.checkEnc, pageKeyIndex, logLevel);
						};
						futures.put(p.index, executor.submit(task));
					}
				}
				else {
					workerCount = 1;
				}
			}
			else if (taskCount == 1) {
				workerCount = 1;
			}

			int okCount = 0;
			int failCount = 0;

			// 結果反映・フォールバック・不要要素削除(走査スレッド側で順次実施)
			for (int i = count - 1; i >= 0; i--) {
				if (isInterrupted(thread)) {
					cancelAllFutures(futures != null ? futures.values() : null, executor);
					return;
				}

				numerator = count - 1 - i;
				denominator = count;
				progress = 100 - (int) (((float) i / (float) count) * 100);

				FileData item = fileList.get(i);
				String name = item.getName();
				String itemUri = resolveItemUri(currentPath, name, item.getType());

				Future<ProbeResult> future = (futures != null) ? futures.get(i) : null;
				if (future != null) {
					long timeoutSec = resolveProbeTimeoutSeconds(currentPath, mCheckArchiveResult);
					ProbeResult res = awaitProbeResultWithCancel(future, i, timeoutSec, thread, futures, executor, logLevel);
					if (isInterrupted(thread)) {
						return;
					}
					if (res.success) {
						okCount++;
						applySuccessfulProbeResult(item, name ,currentPath, res, mMargin);
					}
					else {
						failCount++;
						applyFallbackState(item, name, itemUri, pageKeyIndex, mMargin);
					}
				}
				else {
					PendingProbe directTarget = pendingByIndex.get(i);
					if (directTarget != null) {
						// ワーカープール上で 1 件分のアーカイブ暗号化チェックを安全に実行する
						ProbeResult res = executeSafeProbe(directTarget.index, currentPath, directTarget.name, directTarget.uri, directTarget.date, directTarget.type, directTarget.extType, directTarget.checkEnc, pageKeyIndex, logLevel);
						if (isInterrupted(thread)) {
							return;
						}
						if (res.success) {
							okCount++;
							applySuccessfulProbeResult(item, name, currentPath, res, mMargin);
						}
						else {
							failCount++;
							applyFallbackState(item, name, itemUri, pageKeyIndex, mMargin);
						}
					}
					else {
						applyCachedState(item, name, itemUri, pageKeyIndex, mMargin);
					}
				}

				if (shouldRemoveItem(item, name, hidden, marker)) {
					fileList.remove(i);
				}
			}

			if (executor != null) {
				executor.shutdownNow();
				executor = null;
			}

			long tAfterProbe = SystemClock.elapsedRealtime();
			mChangeTextSize = false;

			if (isInterrupted(thread)) {
				return;
			}

			// ソート・ファイル別オプション適用
			applySortAndFileOption(fileList);

			if (isInterrupted(thread)) {
				return;
			}

			long tEnd = SystemClock.elapsedRealtime();

			String srcTag = sanitizeTag(formatAccessTypeTag(currentPath), "unknown");
			String cacheTag = sanitizeTag(formatCacheStateTag(mCacheFile, mFileListFastReadOff), "unknown");
			Logcat.i(logLevel, String.format(
				Locale.US,
				"ProbeBench[src=%s, cache=%s, threads=%d, items=%d, ok=%d, fail=%d]: list=%dms, index=%dms, probe=%dms, post=%dms, total=%dms",
				srcTag,
				cacheTag,
				workerCount,
				count,
				okCount,
				failCount,
				(tAfterList - tStart),
				(tAfterIndex - tAfterList),
				(tAfterProbe - tAfterIndex),
				(tEnd - tAfterProbe),
				(tEnd - tStart)
			));

			mFileList = fileList;
			sendResult(true, thread);

		}
		catch (Exception e) {
			if (!isInterrupted(thread)) {
				Logcat.e(logLevel, "", e);
				sendResult(false, e.toString(), thread);
			}
		}
		finally {
			// どの出口から抜けても実行中タスクを止め、プログレスダイアログを必ず1回閉じる
			cancelAllFutures(futures != null ? futures.values() : null, executor);
			dismissProgressDialogOnce();
		}
	}

	public class MyComparator implements Comparator<FileData> {
		public int compare(FileData file1, FileData file2) {

			int result;
			// ディレクトリ/ファイルタイプ
			int type1 = file1.getType();
			int type2 = file2.getType();
			if (type1 == FileData.FILETYPE_PARENT || type2 == FileData.FILETYPE_PARENT) {
				return type1 - type2;
			}
			else if (mSortMode == DEF.ZIPSORT_FILESEP || mSortMode == DEF.ZIPSORT_NEWSEP || mSortMode == DEF.ZIPSORT_OLDSEP) {
				// IMAGEとZIPのソート優先度は同じにする
				if (type1 == FileData.FILETYPE_IMG || type1 == FileData.FILETYPE_TXT || type1 == FileData.FILETYPE_PDF || type1 == FileData.FILETYPE_EPUB || type1 == FileData.FILETYPE_WEB) {
					type1 = FileData.FILETYPE_ARC;
				}
				if (type2 == FileData.FILETYPE_IMG || type2 == FileData.FILETYPE_TXT || type2 == FileData.FILETYPE_PDF || type2 == FileData.FILETYPE_EPUB || type2 == FileData.FILETYPE_WEB) {
					type2 = FileData.FILETYPE_ARC;
				}

				result = type1 - type2;
				if (result != 0) {
					return result;
				}
			}
			switch (mSortMode) {
				case DEF.ZIPSORT_FILEMGR:
				case DEF.ZIPSORT_FILESEP:
//					return file1.getName().toUpperCase().compareTo(file2.getName().toUpperCase());
					return DEF.compareFileName(file1.getName(), file2.getName());
				case DEF.ZIPSORT_NEWMGR:
				case DEF.ZIPSORT_NEWSEP:
				{
					long val = file2.getDate() - file1.getDate();
					return val == 0 ? 0 : (val > 0 ? 1 : -1);
				}
				case DEF.ZIPSORT_OLDMGR:
				case DEF.ZIPSORT_OLDSEP:
				{
					long val = file1.getDate() - file2.getDate();
					return val == 0 ? 0 : (val > 0 ? 1 : -1);
				}
			}
			return 0;
		}
	}

	// ファイル別ソートの比較
	public static class SpecificComparator implements Comparator<FileData> {
		public int compare(FileData file1, FileData file2) {

			int result;
			// ディレクトリ/ファイルタイプ
			int type1 = file1.getType();
			int type2 = file2.getType();
			// 親ディレクトリは一番にする
			if (type1 == FileData.FILETYPE_PARENT || type2 == FileData.FILETYPE_PARENT) {
				return type1 - type2;
			}
			else if (mSortMode == DEF.ZIPSORT_FILESEP || mSortMode == DEF.ZIPSORT_NEWSEP || mSortMode == DEF.ZIPSORT_OLDSEP) {
				// IMAGEとZIPのソート優先度は同じにする
				if (type1 == FileData.FILETYPE_IMG || type1 == FileData.FILETYPE_TXT || type1 == FileData.FILETYPE_PDF || type1 == FileData.FILETYPE_EPUB || type1 == FileData.FILETYPE_WEB) {
					type1 = FileData.FILETYPE_ARC;
				}
				if (type2 == FileData.FILETYPE_IMG || type2 == FileData.FILETYPE_TXT || type2 == FileData.FILETYPE_PDF || type2 == FileData.FILETYPE_EPUB || type2 == FileData.FILETYPE_WEB) {
					type2 = FileData.FILETYPE_ARC;
				}

				result = type1 - type2;
				if (result != 0) {
					return result;
				}
			}
			// ここまで同じ処理にする

			type1 = file1.getType();
			type2 = file2.getType();
			// ディレクトリを先頭に集める場合
			if (mSoftDirTop && (type1 == FileData.FILETYPE_DIR || type2 == FileData.FILETYPE_DIR)) {
				return type1 - type2;
			}
			else {
				// 該当ファイルを先頭に集める場合
				if (mSoftFileTop == 1 && type1 == FileData.FILETYPE_DIR || mSoftFileTop == 2 && type1 == FileData.FILETYPE_ARC || mSoftFileTop == 3 && type1 == FileData.FILETYPE_IMG || mSoftFileTop == 4 && type1 == FileData.FILETYPE_PDF || mSoftFileTop == 5 && type1 == FileData.FILETYPE_EPUB || mSoftFileTop == 6 && type1 == FileData.FILETYPE_TXT || mSoftFileTop == 7 && type1 != FileData.FILETYPE_DIR && type1 != FileData.FILETYPE_ARC && type1 != FileData.FILETYPE_IMG && type1 != FileData.FILETYPE_PDF && type1 != FileData.FILETYPE_TXT && type1 != FileData.FILETYPE_EPUB) {
					// 該当すれば親ディレクトリの次にする
					type1 = FileData.FILETYPE_SORT;
				}
				if (mSoftFileTop == 1 && type2 == FileData.FILETYPE_DIR || mSoftFileTop == 2 && type2 == FileData.FILETYPE_ARC || mSoftFileTop == 3 && type2 == FileData.FILETYPE_IMG || mSoftFileTop == 4 && type2 == FileData.FILETYPE_PDF || mSoftFileTop == 5 && type2 == FileData.FILETYPE_EPUB || mSoftFileTop == 6 && type2 == FileData.FILETYPE_TXT || mSoftFileTop == 7 && type2 != FileData.FILETYPE_DIR && type2 != FileData.FILETYPE_ARC && type2 != FileData.FILETYPE_IMG && type2 != FileData.FILETYPE_PDF && type2 != FileData.FILETYPE_TXT && type2 != FileData.FILETYPE_EPUB) {
					// 該当すれば親ディレクトリの次にする
					type2 = FileData.FILETYPE_SORT;
				}
				result = type1 - type2;
				if (result != 0) {
					// 比較対象があれば戻る
					return result;
				}
			}

			type1 = file1.getType();
			type2 = file2.getType();

			mSpecificSoftMode = -1;

			if (mSoftDirFile != 0 && (type1 == FileData.FILETYPE_DIR || type2 == FileData.FILETYPE_DIR)) {
				// ディレクトリだった場合
				mSpecificSoftMode = mSoftDirFile;
			}
			else if (mSoftCompFile != 0 && (type1 == FileData.FILETYPE_ARC || type2 == FileData.FILETYPE_ARC)) {
				// 圧縮ファイルだった場合
				mSpecificSoftMode = mSoftCompFile;
			}
			else if (mSoftImageFile != 0 && (type1 == FileData.FILETYPE_IMG || type2 == FileData.FILETYPE_IMG)) {
				// 画像ファイルだった場合
				mSpecificSoftMode = mSoftImageFile;
			}
			else if (mSoftPdfFile != 0 && (type1 == FileData.FILETYPE_PDF || type2 == FileData.FILETYPE_PDF)) {
				// PDFファイルだった場合
				mSpecificSoftMode = mSoftPdfFile;
			}
			else if (mSoftEpubFile != 0 && (type1 == FileData.FILETYPE_EPUB || type2 == FileData.FILETYPE_EPUB)) {
				// EPUBだった場合
				mSpecificSoftMode = mSoftEpubFile;
			}
			else if (mSoftTextFile != 0 && (type1 == FileData.FILETYPE_TXT || type2 == FileData.FILETYPE_TXT)) {
				// テキストファイルだった場合
				mSpecificSoftMode = mSoftTextFile;
			}
			else if (mSoftOtherFile != 0 && (type1 != FileData.FILETYPE_DIR && type2 != FileData.FILETYPE_DIR && type1 != FileData.FILETYPE_ARC && type2 != FileData.FILETYPE_ARC && type1 != FileData.FILETYPE_IMG && type2 != FileData.FILETYPE_IMG && type1 != FileData.FILETYPE_PDF && type2 != FileData.FILETYPE_PDF && type1 != FileData.FILETYPE_TXT && type2 != FileData.FILETYPE_TXT && type1 != FileData.FILETYPE_EPUB && type2 != FileData.FILETYPE_EPUB)) {
				// その他のファイルだった場合
				mSpecificSoftMode = mSoftOtherFile;
			}
			float val1 = 0;
			float val2 = 0;

			switch (mSpecificSoftMode) {
				case DEF.SPECIFICSORT_FILEACSEND:
					// ファイル名(昇順)
					return DEF.compareFileName(file1.getName(), file2.getName());
				case DEF.SPECIFICSORT_FILEDESSEND:
					// ファイル名(降順)
					return DEF.compareFileName(file2.getName(), file1.getName());
				case DEF.SPECIFICSORT_NEWDATE:
				{
					// 新しい順
					long val = file2.getDate() - file1.getDate();
					return val == 0 ? 0 : (val > 0 ? 1 : -1);
				}
				case DEF.SPECIFICSORT_OLDDATE:
				{
					// 古い順
					long val = file1.getDate() - file2.getDate();
					return val == 0 ? 0 : (val > 0 ? 1 : -1);
				}
				case DEF.SPECIFICSORT_SHUFFLE:
				{
					// 乱数をシャッフルの要素に割り当てる
					int random1 = random_data1[mRandowCount % 10000];
					int random2 = random_data2[mRandowCount % 10000];
					mRandowCount++;
					int val = random2 - random1;
					return val == 0 ? 0 : (val > 0 ? 1 : -1);
				}
				case DEF.SPECIFICSORT_READINGHIGH:
				{
					// 読書中の割合が多い順
					val1 = 0;
					if (file1.getState() >= 0 && file1.getMaxpage() > 0) {
						if (file1.getState() >= file1.getMaxpage() - ImageActivity.isDualMode()) {
							val1 = 100;
						}
						else {
							val1 = (float)(file1.getState() + 1) / (float)file1.getMaxpage();
						}
					}
					val2 = 0;
					if (file2.getState() >= 0 && file2.getMaxpage() > 0) {
						if (file2.getState() >= file2.getMaxpage() - ImageActivity.isDualMode()) {
							val2 = 100;
						}
						else {
							val2 = (float)(file2.getState() + 1) / (float)file2.getMaxpage();
						}
					}
					float val = val2 - val1;
					return val == 0 ? 0 : (val > 0 ? 1 : -1);
				}
				case DEF.SPECIFICSORT_READINGLOW:
				{
					// 読書中の割合が少ない順
					val1 = 100;
					if (file1.getState() >= 0 && file1.getMaxpage() > 0) {
						if (file1.getState() >= file1.getMaxpage() - ImageActivity.isDualMode()) {
						}
						else {
							val1 = (float)(file1.getState() + 1) / (float)file1.getMaxpage();
						}
					}
					val2 = 100;
					if (file2.getState() >= 0 && file2.getMaxpage() > 0) {
						if (file2.getState() >= file2.getMaxpage() - ImageActivity.isDualMode()) {
						}
						else {
							val2 = (float)(file2.getState() + 1) / (float)file2.getMaxpage();
						}
					}
					float val = val1 - val2;
					return val == 0 ? 0 : (val > 0 ? 1 : -1);
				}
			}
			return 0;
		}
	}

	
	private void sendResult(boolean result, Thread thread) {
		Resources res = mActivity.getResources();
		sendResult(result, result ? null : res.getString(R.string.cancelloadfilelist), thread);
	}

	private void sendResult(boolean result, String str, Thread thread) {
		if (mThread != null) {
			if (mThread == thread) {
				if (!result) {
					mFileList = new ArrayList<FileData>();
					if (mParentMove) {
						String uri = FileAccess.parent(mActivity, mPath);
    					FileData fileData = new FileData(mActivity, "..", DEF.PAGENUMBER_NONE);
    					mFileList.add(fileData);
					}
				}

				Message message;
				message = new Message();
				message.what = DEF.HMSG_LOADFILELIST;
				message.arg1 = result ? 1 : 0;
				mActivityHandler.sendMessage(message);

				message = new Message();
				message.what = DEF.HMSG_LOADFILELIST;
				message.arg1 = result ? 1 : 0;
				message.obj = str;
				mHandler.sendMessage(message);
			}
			mThread = null;
		}
	}

	public void closeDialog() {
		if (mDialog != null) {
			try {
				mDialog.dismiss();
			}
			catch (IllegalArgumentException e) {
				;
			}
			mDialog = null;
		}
	}

	@Override
	public void onDismiss(DialogInterface di) {
		// 閉じる
		if (mDialog != null) {
			mDialog = null;
			// 割り込み
			if (mThread != null) {
				mThread.interrupt();

				// キャンセル時のみ
				sendResult(false, mThread);
			}
			if (mMultiThread != null) {
				mMultiThread.interrupt();
				msendResult();
			}
		}
	}

	@Override
	public boolean handleMessage(Message msg) {

		if (msg.what == DEF.HMSG_WORKSTREAM) {
			// ファイルアクセスの表示
			return true;
		}
		if (msg.what == DEF.HMSG_PROGRESS_CANCEL) {
			// 割り込み
			if (mThread != null) {
				mThread.interrupt();
				// キャンセル時のみ
				sendResult(false, mThread);
			}
			return true;
		}

		// ファイルアクセス以外なら終了
		closeDialog();

		if (msg.obj != null) {
			Toast.makeText(mActivity, (String)msg.obj, Toast.LENGTH_LONG).show();
		}
		return true;
	}

	public static void ExitmMultiThread() {
		if (mMultiThread != null) {
			mMultiThread.interrupt();
			msendResult();
		}
	}

	// ImageManager と TextManager を解放する
	private void releaseManager() {
		// 読み込み終了
		if (mImageMgr != null) {
			try {
				mImageMgr.close();
			} catch (IOException e) {
				;
			}
			mImageMgr = null;
		}
		if (mTextMgr != null) {
			mTextMgr.release();
			mTextMgr = null;
		}
	}
}
