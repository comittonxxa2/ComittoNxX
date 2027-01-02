package src.comitton.textview;

import java.text.MessageFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;

import jp.dip.muracoro.comittonx.R;
import src.comitton.common.Logcat;
import src.comitton.config.SetCacheActivity;
import src.comitton.config.SetEpubActivity;
import src.comitton.config.SetFileListActivity;
import src.comitton.config.SetHardwareTextViewerKeyActivity;
import src.comitton.dialog.ToolbarDialog;
import src.comitton.fileaccess.FileAccess;
import src.comitton.fileaccess.BookmarkSyncClient;
import src.comitton.fileaccess.HistorySyncClient;
import src.comitton.fileaccess.ReadPositionSyncClient;
import src.comitton.fileview.filelist.NoHistoryFolders;
import src.comitton.fileview.filelist.ServerSelect;
import src.comitton.helpview.HelpActivity;
import src.comitton.common.DEF;
import src.comitton.config.SetCommonActivity;
import src.comitton.config.SetConfigActivity;
import src.comitton.config.SetImageActivity;
import src.comitton.config.SetImageText;
import src.comitton.config.SetImageTextColorActivity;
import src.comitton.config.SetImageTextDetailActivity;
import src.comitton.config.SetNoiseActivity;
import src.comitton.config.SetTextActivity;
import src.comitton.fileview.data.FileData;
import src.comitton.fileview.data.RecordItem;
import src.comitton.fileview.filelist.FileSelectList;
import src.comitton.dialog.BookmarkDialog;
import src.comitton.dialog.CloseDialog;
import src.comitton.dialog.Information;
import src.comitton.dialog.TextInputDialog;
import src.comitton.dialog.TextInputDialog.SearchListener;
import src.comitton.dialog.ListDialog;
import src.comitton.dialog.ToolbarEditDialog;
import src.comitton.dialog.PageSelectDialog;
import src.comitton.dialog.BookmarkDialog.BookmarkListenerInterface;
import src.comitton.dialog.CloseDialog.CloseListenerInterface;
import src.comitton.dialog.ListDialog.ListSelectListener;
import src.comitton.dialog.MenuDialog.MenuSelectListener;
import src.comitton.dialog.TabDialogFragment;
import src.comitton.dialog.TextConfigDialog;
import src.comitton.dialog.TextConfigDialog.TextConfigListenerInterface;
import src.comitton.fileview.filelist.RecordList;
import src.comitton.fileview.FileSelectActivity;
import src.comitton.imageview.PageSelectListener;
import src.comitton.noise.NoiseSwitch;
import src.comitton.imageview.ImageActivity;
import src.comitton.imageview.ImageManager;
import src.comitton.imageview.TouchPanelView;
import src.comitton.textview.TextManager.MidashiData;
import src.comitton.common.GuideView;

import android.annotation.SuppressLint;
import android.app.Dialog;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.SharedPreferences.Editor;
import android.content.pm.ActivityInfo;
import android.content.res.Configuration;
import android.content.res.Resources;
import android.graphics.Color;
import android.graphics.Insets;
import android.graphics.Point;
import android.graphics.PointF;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Message;
import android.os.SystemClock;
import android.os.Vibrator;
import androidx.preference.PreferenceManager;
import androidx.activity.OnBackPressedCallback;
import android.util.Log;
import android.view.Display;
import android.view.GestureDetector;
import android.view.KeyEvent;
import android.view.MotionEvent;
import android.view.View;
import android.view.View.OnTouchListener;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowInsets;
import android.view.WindowManager;
import android.view.WindowMetrics;
import android.widget.FrameLayout;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.view.GestureDetectorCompat;

/**
 * 画像のスクロールを試すための画面を表します。
 */
@SuppressLint("NewApi")
public class TextActivity extends AppCompatActivity implements GestureDetector.OnGestureListener, GestureDetector.OnDoubleTapListener, Handler.Callback, MenuSelectListener, PageSelectListener,  BookmarkListenerInterface {
	private static final String TAG = "TextActivity";

	private final int mSdkVersion = android.os.Build.VERSION.SDK_INT;
	//
	private static final int TIME_VIB_TERM = 20;
	private static final int TIME_VIB_RANGE = 30;

	private static final int[] CTL_COUNT = { 1, 1, 2, 99999 }; // 対象のページ数
	private static final int[] CTL_RANGE = { 2, 4, 3, 1 }; // 1ページ選択に必要な移動幅(単位)

	private static final int NOISE_NEXTPAGE = 1;
	private static final int NOISE_PREVPAGE = 2;
	private static final int NOISE_NEXTSCRL = 3;
	private static final int NOISE_PREVSCRL = 4;

	private final int VOLKEY_NONE = 0;
	private final int VOLKEY_DOWNTONEXT = 1;
//	private final int VOLKEY_UPTONEXT   = 2;

	// 上下の操作領域タッチ後何msでボタンを表示するか
	private static final int LONGTAP_TIMER_UI = 400;
	private static final int LONGTAP_TIMER_BTM = 400;

	private static final int CLICKGUARD = 32;

	private final int EVENT_READTIMER = 200;
//	private final int EVENT_NOISE  = 203;

	private static final int PAGE_SLIDE = 0;
	private static final int PAGE_INPUT = 1;

	private int RANGE_FLICK;

	private final int TOUCH_NONE      = 0;
	private final int TOUCH_COMMAND   = 1;
	private final int TOUCH_OPERATION = 2;

	private final int[] COMMAND_RES =
	{
		R.string.rotateMenu,		// 画面方向
		R.string.tguide02,			// 見開き設定
		R.string.tguide03,			// 画像サイズ
		R.string.selChapterMenu,	// 見出し選択
	};
	private String[] mCommandStr;

	private int mPaperSel;
	private int mTextWidth;
	private int mTextHeight;

	private int mHeadSizeOrg;
	private int mBodySizeOrg;
	private int mRubiSizeOrg;
	private int mInfoSizeOrg;
	private int mMarginWOrg;
	private int mMarginHOrg;

	private int mHeadSize;
	private int mBodySize;
	private int mRubiSize;
	private int mInfoSize;
	private int mPicSize;
	private int mSpaceW;
	private int mSpaceH;
	private int mMarginW;
	private int mMarginH;

	private int mAscMode;	// 半角の表示方法

	private int mTextColor;
	private int mBackColor;
	private int mGradColor;
	private int mGradation;
	private int mSrchColor;
	private boolean mEpubAozoraRubyOff;

	// 設定値の保持
	private int mClickArea = 16;
	private boolean mClickGuard = false;
	private int mPageRange = 16;
	private int mScroll = 5;
	private int mMoveRange = 12;
	private int mLongTapZoom = 800; // 長押し時間
	private int mCenter = 0;
	private int mShadow = 0;
	private int mViewPoint;
	private int mMargin;
	private int mMgnColor;
	private int mCenColor;
	private int mTopColor1;
	private int mTopColor2;
	private int mVolKeyMode = VOLKEY_DOWNTONEXT;
	private int mViewRota;
	private int mRotateBtn;
	private static boolean mRevtRota;
	private int mVolScrl;
	private int mScrlRngW;
	private int mScrlRngH;
	private int mLastMsg;
	private int mPageSelect;
	private int mEffectTime;
	private int mMomentMode;
	private int mBkLight;
	private boolean mOldMenu;
	private int mPageWay = DEF.PAGEWAY_RIGHT; // テキストビュワーは右開きに固定

	private boolean mIsConfSave;

	private int mNoiseScrl;
	private int mNoiseUnder;
	private int mNoiseOver;
	private int mNoiseDec;
	private boolean mNoiseLevel;

	private boolean mNotice;
	private boolean mForceNotice = false;
	private boolean mNoSleep;
	private boolean mChgPage;
	private boolean mChgPageKey;
	private boolean mChgFlick;
	private boolean mReturnListView;
	private boolean mConfirmBack;
	private boolean mCMargin;
	private boolean mCShadow;
	private boolean mPrevRev;
	private boolean mVibFlag;
	private boolean mPseLand;
	private boolean mEffect;
	private boolean mTapScrl;
	private boolean mFlickPage;
	private boolean mFlickEdge;
	private boolean mImmEnable;
	private boolean mImmForce;
	private boolean mBottomFile;
	private boolean mPinchEnable;

	private String mFontFile;

	// ファイル情報
	/** 選択したサーバのインデックス */
	private int mServer;
	/** URI(サーバのTOPディレクトリ) */
	private String mURI;
	private String mUser;
	private String mPass;
	/** ベースURIからの相対パス名 */
	private String mPath;
	/** パスとファイル(URI含まず) */
	private String mLocalFileName;
	/** URIとパス */
	private String mUriPath;
	/** URIとパスと圧縮ファイル */
	private String mUriFilePath;
	/** URIとパスと圧縮ファイル＋テキストファイル */
	private String mUriTextPath;
	private String mFileName;
	private String mTextName;
	private int mPage;
	private float mPageRate;
	private int mFileType;
	/** ファイルのタイムスタンプ */
	private long mTimestamp = 0L;


	private ImageManager mImageMgr;
	private TextManager mTextMgr;

	// ページ表示のステータス情報
	private int mRestoreMaxPage;
	private int mRestorePage;
	private int mCurrentPage;
	private float mRestorePageRate;
	private float mCurrentPageRate;
	private int mSelectPage = 0;
	private int mInitFlg = 0; // 初期表示の制御用フラグ

	// 画像の表示制御情報
	private int mScaleMode;
	private int mDispMode;

	// 画面を構成する View の保持
	private static MyTextView mTextView = null;
	private GuideView mGuideView = null;

	// 画面タッチの制御
	private float mTouchBeginX; // 開始x座標
	private float mTouchBeginY; // 開始y座標
	private int mTouchDrawLeft;
	private int mOperation; 	// 操作種別
	private boolean mTouchFirst = false; // タッチ開始後リミットを超えて移動していない
	private boolean mTouchMove = false;
	private boolean mPageMode = false; // ページ選択モード
	private boolean mPageModeIn = false; // ページ選択中の操作エリア外フラグ
	private boolean mPinchOn = false;
	private boolean mPinchDown = false;
	private int mPinchScale;
	private int mPinchScaleSel;
	private int mPinchCount;
	private long mPinchTime;
	private int mPinchRange;

	// private boolean mLongTouchMode = false;
	private Message mLongTouchMsg = null;

	private long mPrevVibTime = 0;
//	private long mPrevScrollTime = 0;

	// ビットマップ読み込みスレッドの制御用
	private Handler mHandler;

	// long touch timer
	private boolean mLongTouchMode = false;
	private int mLongTouchCount = 0;

	private TextActivity mActivity;
	SharedPreferences mSharedPreferences;
	private float mDensity;
	private int mImmCancelRange;
	private int mStatusAreaRange;
	private int mNavigationAreaRange;
	private boolean mImmCancel;

	private TextLoad mTextLoad;
	private Thread mTextThread;

	private Vibrator mVibrator;

	private boolean mTerminate;
	private boolean mReadRunning;
	private boolean mReadBreak;
	private boolean mHistorySaved;

	private Information mInformation;
	private String[] mReadingMsg;
	private Message mReadTimerMsg;

	private NoiseSwitch mNoiseSwitch = null;
	private int mNoiseScroll = 0;

	private int mTapPattern;
	private int mTapRate;

	private final int MAX_TOUCHPOINT = 6;
	private final int TERM_MOMENT = 200;
	private int mTouchPointNum;
	private PointF[] mTouchPoint;
	private long[] mTouchPointTime;
	private boolean mTouchThrough;

	private TextConfigDialog mTextConfigDialog;
	private CloseDialog mCloseDialog;
	private ListDialog mListDialog;
	private TextInputDialog mTextInputDialog;
	private TabDialogFragment mMenuDialog;

	private PageSelectDialog mPageDlg = null;

	private String mSearchText;

	private boolean mTimeDisp;
	private int mTimeFormat;
	private int mTimePos;
	private int mTimeSize;
	private int mTimeColor;

	private int mMemSize;
	private int mMemNext;
	private int mMemPrev;

	private boolean mTapEditMode = false;
	private GestureDetectorCompat mDetector;
	private boolean mDoubleTapMode = false;
	private boolean mAutoRepeatCheck = false;
	private boolean mDisablePageButton;

	private Insets insets;
	private boolean mHideNavigationBar = false;
	private boolean mReduced;
	private boolean mDisableTextInfo;
	private boolean mCornerTouchLimitEnable;
	private int mCornerTouchHLimit;
	private int mDisplayScale;

	/**
	 * ImageManager/TextManagerの構築とテキスト整形(formatTextFile経由でのファイル読み込みを含む)を
	 * 一括して行う。いずれもSMB等ネットワークアクセスを伴うため、ImageActivityのZipLoadと同様に
	 * バックグラウンドスレッドで実行してjoin()で待ち合わせる(メインスレッドで直接呼ぶと
	 * NetworkOnMainThreadExceptionが発生する。cmpFileList内のアーカイブオープンだけでなく、
	 * formatTextFile内のファイル読み込み(LoadFileToCache)でも発生し、そちらはリトライループ込みで
	 * メインスレッド上で実行されるためANR(フリーズ)になっていた)。
	 */
	private TextManager loadTextManagerSync(int openmode, String textName, int fileType) {
		final TextManager[] holder = new TextManager[1];
		Thread thread = new Thread(new Runnable() {
			@Override
			public void run() {
				ImageManager mgr = new ImageManager(mActivity, mUriPath, mFileName, mUser, mPass, 0, mHandler, true, openmode, 1);
				mgr.LoadImageList(0, 0, 0, 0, 0);
				mImageMgr = mgr;
				TextManager textMgr = new TextManager(mImageMgr, textName, mUser, mPass, mHandler, mActivity, fileType);
				FileSelectList.SetReadConfig(mSharedPreferences, textMgr);
				holder[0] = textMgr;
			}
		});
		thread.start();
		try {
			thread.join();
		}
		catch (InterruptedException e) {
			Thread.currentThread().interrupt();
		}
		return holder[0];
	}

	/**
	 * 画面が作成された時に発生します。
	 *
	 * @param savedInstanceState
	 *            保存されたインスタンスの状態。
	 */
	@Override
	public void onCreate(Bundle savedInstanceState) {
		int logLevel = Logcat.LOG_LEVEL_WARN;

		// 起動処理失敗回数をリセット
		mSharedPreferences = PreferenceManager.getDefaultSharedPreferences(this);
		SharedPreferences.Editor ed = mSharedPreferences.edit();
		ed.putInt(DEF.KEY_INITIALIZE, 0);
		ed.apply();

		// 回転
		mInitFlg = 0;
		mVibrator = (Vibrator) getSystemService(VIBRATOR_SERVICE);
		mScaleMode = DEF.SCALE_ORIGINAL;
		mTerminate = false;
		mReadRunning = false;
		mHandler = new Handler(this);
		mActivity = this;
		mDensity = getResources().getDisplayMetrics().scaledDensity;
		mImmCancelRange = (int)(getResources().getDisplayMetrics().density * 32);
		if (Build.VERSION.SDK_INT > Build.VERSION_CODES.Q) {
			// ステータスバーとナビゲーションバーの高さを求めるための準備を行う
			WindowMetrics windowMetrics = this.getWindowManager().getCurrentWindowMetrics();
			insets = windowMetrics.getWindowInsets().getInsetsIgnoringVisibility(WindowInsets.Type.systemBars());
		}

		mIsConfSave = true;
		mNoiseSwitch = new NoiseSwitch(mHandler);

		// 慣性スクロール用領域初期化
		mTouchPointNum = 0;
		mTouchPoint = new PointF[MAX_TOUCHPOINT];
		mTouchPointTime = new long[MAX_TOUCHPOINT];
		for (int i = 0 ; i < MAX_TOUCHPOINT ; i ++) {
			mTouchPoint[i] = new PointF();
		}

		RANGE_FLICK = (int)(50 * mDensity);

		super.onCreate(savedInstanceState);

		// タイトル非表示
		requestWindowFeature(Window.FEATURE_NO_TITLE);

		// 設定の読み込み
		SetCommonActivity.loadSettings(mSharedPreferences);
		ReadSetting(mSharedPreferences);
		if (mNotice || mForceNotice) {
			// 通知領域非表示
			getWindow().addFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN);
		}
		if ((mImmEnable || mImmForce) && mSdkVersion >= 19) {
			int uiOptions = getWindow().getDecorView().getSystemUiVisibility();
			uiOptions |= View.SYSTEM_UI_FLAG_HIDE_NAVIGATION;
			uiOptions |= View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY;
			getWindow().getDecorView().setSystemUiVisibility(uiOptions);
		}

		if (mNoSleep) {
	        // スリープしない
	        getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
		}

		if (FileSelectActivity.GetRecordSw()) {
			// マイク開始
			mNoiseSwitch.recordStart();
		}

		ImageActivity.SetOrientationEventListener(mActivity, mViewRota, mSharedPreferences);

		mTextView = new MyTextView(this);
		mGuideView = new GuideView(this);
		FrameLayout layout = new FrameLayout(this);
		layout.addView(mTextView);
		setContentView(layout);

		if (mGuideView != null) {
			mGuideView.setTimeFormat(mTimeDisp, mTimeFormat, mTimePos, mTimeSize, mTimeColor);
		}

		Resources res = getResources();
		mReadingMsg = new String[5];
		mReadingMsg[0] = res.getString(R.string.reading);
		mReadingMsg[1] = res.getString(R.string.epubParsing);
		mReadingMsg[2] = res.getString(R.string.htmlParsing);
		mReadingMsg[3] = res.getString(R.string.textParsing);
		mReadingMsg[4] = res.getString(R.string.formatting);

		mCommandStr = new String[COMMAND_RES.length];
		for (int i = 0 ; i < mCommandStr.length ; i ++) {
			mCommandStr[i] = res.getString(COMMAND_RES[i]);
		}

		mTextView.setDispMode(mDispMode);
		mGuideView.setGuideMode(mDispMode == DEF.DISPMODE_TX_DUAL, mBottomFile, true, mPageSelect, false, mDisablePageButton);
		setConfig();
		mTextView.setColor(mTextColor, mBackColor, mGradColor, mGradation, mSrchColor);
		mTextView.lockDraw();
		synchronized (mTextView) {
			mTextView.setTextScale(mScaleMode, mPinchScale);
			mTextView.TextScaling();
		}
		this.updateOverSize();
		mTextView.update(true);

		mTextView.setGuideView(mGuideView);
		mTextView.setMarker(null);

		// 色とサイズを指定
		mGuideView.setColor(mTopColor1, mTopColor2, mMgnColor);
		mGuideView.setGuideSize(mClickArea, mTapPattern, mTapRate, mChgPage, mOldMenu);

		// 上部メニューの文字列情報をガイドに設定
		mGuideView.setTopCommandStr(mCommandStr);

		// Intentを取得する
		Intent intent = getIntent();
		// Intentに保存されたデータを取り出す
		mServer = intent.getIntExtra("Server", -1);		// サーバ選択番号
		mURI = intent.getStringExtra("Uri");						// ベースディレクトリのuri
		mPath = intent.getStringExtra("Path");					// ベースURIからの相対パス名
		mUser = intent.getStringExtra("User");					// SMB認証用
		mPass = intent.getStringExtra("Pass");					// SMB認証用
		mFileName = intent.getStringExtra("File");				// ZIP指定時
		mTextName = intent.getStringExtra("Text");				// テキストファイル名
		mPage = intent.getIntExtra("Page", DEF.PAGENUMBER_UNREAD);					// 既読ページ
		mPageRate = intent.getFloatExtra("PageRate", (float)DEF.PAGENUMBER_UNREAD);	// 既読ページ％

		// intentからページ番号を取り出すとバグが発生するので保存しない
		// バックグラウンドでの実行を許可すると復帰時にonCreate()が呼ばれる
		// ビュワーを開いた後でintentに上書きしても効果がない

		Logcat.d(logLevel, "mServer=" + mServer + ", mURI=" + mURI + ", mPath=" + mPath + ", mUser=" + mUser + ", mPass=" + mPass
				+ ", mFileName=" + mFileName + ", mTextName=" + mTextName);

		if (mTextName.equals("META-INF/container.xml")) {
			mFileType = FileData.FILETYPE_EPUB;
		} else {
			mFileType = FileData.FILETYPE_TXT;
		}

		if (mPath == null) {
			// パスの設定がなければ終了
			return;
		}

		// 最後に開いたファイル情報を保存
		mUriPath = DEF.relativePath(mActivity, mURI, mPath);
		mLocalFileName = DEF.relativePath(mActivity, mPath, mFileName);
		if (FileAccess.accessType(mURI) == DEF.ACCESS_TYPE_SAF) {
			// SAFの場合は特例でパスのURLを解決する(これを入れないと値を操作できない)
			mUriFilePath = DEF.relativePath(mActivity, mUriPath, mTextName);
			if (mFileType == FileData.FILETYPE_EPUB) {
				mUriTextPath = mURI + mFileName + mTextName;
			}
			else {
				mUriTextPath = mURI + mFileName;
			}
		}
		else if (mFileName.isEmpty()) {
			// 圧縮ファイルじゃなければパスのURLを解決する
			mUriFilePath = DEF.relativePath(mActivity, mUriPath, mTextName);
			mUriTextPath = DEF.relativePath(mActivity, mUriPath, mTextName);
		}
		else {
			// 圧縮ファイルなら中身のファイル名を連結する
			mUriFilePath = DEF.relativePath(mActivity, mUriPath, mFileName);
			mUriTextPath = DEF.relativePath(mActivity, mUriPath, mFileName) + mTextName;
		}
		mTimestamp = FileAccess.date(mActivity, mUriFilePath, mUser, mPass);
		// 続きから開く設定を記録
		saveLastFile();

		Logcat.d(logLevel, "既読位置を取得します.");
		mRestoreMaxPage = mSharedPreferences.getInt(DEF.createUrl(mUriTextPath, mUser, mPass) + "#maxpage", DEF.PAGENUMBER_NONE);
		mRestorePage = mSharedPreferences.getInt(DEF.createUrl(mUriTextPath, mUser, mPass), DEF.PAGENUMBER_UNREAD);
		boolean mReadPositionSyncSet = FileSelectActivity.getReadPositionSyncSet();

		// EPUB/青空文庫(圧縮ファイル内のテキスト)かつSMBサーバー上のファイルであれば、
		// 開く前にサーバー側の既読位置を問い合わせる。総ページ数は端末ごとのフォント・余白・
		// 画面サイズ設定によって変わるため、絶対ページ番号ではなく進捗率(pagerate)で受け取り、
		// この端末のmaxpageに掛け直して使う(絶対ページ番号をそのまま使うと、総ページ数が違う
		// 端末間で読書位置がずれてしまう)。mFileNameが空(圧縮ファイルでない単体テキスト)の
		// 場合は対象外(ImageActivityの単体画像直接オープンと同じ扱い)。
		ReadPositionSyncClient.Position remoteTextPosition = null;
		if ((mFileType == FileData.FILETYPE_EPUB || mFileType == FileData.FILETYPE_TXT) && mServer != DEF.INDEX_LOCAL && mFileName != null && !mFileName.isEmpty() && mReadPositionSyncSet) {
			String syncHost = new ServerSelect(mSharedPreferences, mActivity).getHost(mServer);
			remoteTextPosition = ReadPositionSyncClient.getRemotePosition(mSharedPreferences, syncHost, mPath, mFileName);
			if (remoteTextPosition != null && remoteTextPosition.pagerate < 0) {
				// 進捗率を持たない(旧形式の)データは使わない
				remoteTextPosition = null;
			}
		}
		Logcat.d(logLevel, "mRestorePage=" + mRestorePage + ", Url=" + DEF.createUrl(mUriTextPath, mUser, mPass));
		int maxpage = mRestoreMaxPage;
		int	state = mRestorePage;
		if (maxpage == DEF.PAGENUMBER_NONE)	{
			//	最大数が0の場合は補完する
			if (mTextName.equals("META-INF/container.xml"))	{
				// ファイルリストの読み込み・整形
				mTextMgr = loadTextManagerSync(ImageManager.OPENMODE_TEXTVIEW, "META-INF/container.xml", FileData.FILETYPE_EPUB);
				maxpage = mTextMgr.length();
			}
			else {
				// ファイルリストの読み込み・整形
				mTextMgr = loadTextManagerSync(ImageManager.OPENMODE_TEXTVIEW, mTextName, FileData.FILETYPE_TXT);
				maxpage = mTextMgr.length();
			}
			if (mRestorePage == DEF.PAGENUMBER_READ)	state = maxpage;
			if (mRestorePage == DEF.PAGENUMBER_UNREAD)	state = 0;
			//	再計算する
			mRestorePageRate = (float)state / (float)maxpage;
		} else if (state >= (maxpage - 1))	{
			//	最大ページ数に達した場合は既読にする
			mRestorePageRate = 1f;
		} else {
			//	再計算する
			mRestorePageRate = (float)state / (float)maxpage;
		}
		if (remoteTextPosition != null && maxpage > 0) {
			// サーバー側の進捗率を、この端末で計算した総ページ数に換算して優先する
			state = (int) Math.round(remoteTextPosition.pagerate * maxpage);
			if (state < 0) state = 0;
			if (state > maxpage) state = maxpage;
			mRestorePageRate = (float) remoteTextPosition.pagerate;
			Logcat.d(logLevel, "サーバー側の既読位置を採用します. pagerate=" + remoteTextPosition.pagerate + ", maxpage=" + maxpage + " -> state=" + state);
		}
		mRestorePage = state;
		mCurrentPage = (mPage != DEF.PAGENUMBER_UNREAD) ? mPage : state;
		mCurrentPageRate = (float)mCurrentPage / (float)maxpage;
		Logcat.d(logLevel, "onCreate: mCurrentPageRate=" + mCurrentPageRate);
		// ジェスチャー検出を有効にする
		mDetector = new GestureDetectorCompat(this,this);
		// ダブルタップ検出のリスナーを有効にする
        mDetector.setOnDoubleTapListener(this);

		// 自分のIDからViewのIDを取得する
		View contentView = findViewById(android.R.id.content);
		ViewGroup rootView = (ViewGroup)contentView.getRootView();
		if (Build.VERSION.SDK_INT > Build.VERSION_CODES.Q) {
			// ナビゲーションバーの表示更新を検出するためリスナーをセット
			rootView.setOnApplyWindowInsetsListener((view, insets) -> {
				// ナビゲーションバーの情報を取得
				boolean isVisible = insets.isVisible(WindowInsets.Type.navigationBars());
				if (isVisible) {
					// ナビゲーションバーが表示されている場合の処理
					mHideNavigationBar = false;
				} else {
					// ナビゲーションバーが非表示の場合の処理
					mHideNavigationBar = true;
				}
				return insets;
			});
		}
		// Android16の勝手に終了を防ぐための"おまじない"
		if (Build.VERSION.SDK_INT >= 36) {
			// Android 16以降
			getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
				@Override
				public void handleOnBackPressed() {
					// 既存の operationBack() を呼び出す
					operationBack();
				}
			});
		}
		// 全画面(Edge-to-Edge)を可能な限り抑制する
		androidx.core.view.WindowCompat.setDecorFitsSystemWindows(getWindow(), true);
		View root = findViewById(android.R.id.content);
		androidx.core.view.ViewCompat.setOnApplyWindowInsetsListener(root, (v, insets) -> {
			// 直接数値を取り出す
			int l = insets.getInsets(androidx.core.view.WindowInsetsCompat.Type.systemBars()).left;
			int t = insets.getInsets(androidx.core.view.WindowInsetsCompat.Type.systemBars()).top;
			int r = insets.getInsets(androidx.core.view.WindowInsetsCompat.Type.systemBars()).right;
			int b = insets.getInsets(androidx.core.view.WindowInsetsCompat.Type.systemBars()).bottom;
			// この箱自体に余白を持たせることで中のView(onTouchEventを持つViewを押し戻す
			v.setPadding(l, t, r, b);
			return androidx.core.view.WindowInsetsCompat.CONSUMED;
		});

		mReadBreak = false;
		return;
	}

	@Override
	public boolean onDown(MotionEvent event) {
		return true;
	}

	@Override
	public boolean onFling(MotionEvent event1, MotionEvent event2,
		float velocityX, float velocityY) {
		return true;
	}

	@Override
	public void onLongPress(MotionEvent event) {
	}

	@Override
	public boolean onScroll(MotionEvent event1, MotionEvent event2, float distanceX,
		float distanceY) {
		return true;
	}

	@Override
	public void onShowPress(MotionEvent event) {
	}

	@Override
	public boolean onSingleTapUp(MotionEvent event) {
		return true;
	}

	@Override
	public boolean onDoubleTap(MotionEvent event) {
		// タッチイベントで捕捉できないダブルタップを実行する
		int logLevel = Logcat.LOG_LEVEL_WARN;
		Logcat.v(logLevel, "onDoubleTap: " + event.toString());
		if (mDoubleTapMode) {
			// 先にタップ操作があった場合のみダブルタップを実行する
			mDoubleTapMode = false;
			if (TouchPanelView.GetTouchPositionData(2) > 0) {
				SetTouchPanelCommand(2);
			}
		}
		return true;
	}

	@Override
	public boolean onDoubleTapEvent(MotionEvent event) {
		return true;
	}

	@Override
	public boolean onSingleTapConfirmed(MotionEvent event) {
		// タッチイベントで捕捉できないシングルタップを実行する
		int logLevel = Logcat.LOG_LEVEL_WARN;
		Logcat.v(logLevel, "onSingleTapConfirmed: " + event.toString());
		if (mDoubleTapMode) {
			// 先にタップ操作があった場合のみシングルタップを実行する
			mDoubleTapMode = false;
			if (TouchPanelView.GetTouchPositionData(1) > 0) {
				SetTouchPanelCommand(1);
			}
		}
		return true;
	}

	/**
	 * @Override アクティビティ一時停止時に呼び出される
	 */
	protected void onPause() {
		super.onPause();
		if (mTextView != null) {
			mTextView.breakMessage(true);
		}
		if (mNoiseSwitch != null) {
			mNoiseSwitch.recordPause(true);
		}
		ImageActivity.SetOrientationEventListenerDisable(mSharedPreferences);
	}

	/**
	 * @Override アクティビティ再開時に呼び出される
	 */
	public void onResume() {
		super.onResume();
		if (mNoiseSwitch != null) {
			mNoiseSwitch.recordPause(false);
		}
		if (mTextView != null) {
			mTextView.breakMessage(false);
			mTextView.update(true);
		}
		ImageActivity.SetOrientationEventListenerEnable(mSharedPreferences);
	}

	/**
	 * @Override アクティビティ停止時に呼び出される
	 */
	protected void onStop() {
		super.onStop();

		// 履歴保存
		if (mHistorySaved == false) {
			saveHistory(true);
		}

		// マイク停止
		if (mNoiseSwitch != null) {
			mNoiseSwitch.recordPause(true);
		}
	}

	/**
	 * @Override アクティビティ再開時に呼び出される
	 */
	public void onRestart(){
		super.onRestart();
		// IMM
		if ((mImmEnable || mImmForce) && mSdkVersion >= 19) {
			int uiOptions = getWindow().getDecorView().getSystemUiVisibility();
			uiOptions |= View.SYSTEM_UI_FLAG_HIDE_NAVIGATION;
			uiOptions |= View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY;
			getWindow().getDecorView().setSystemUiVisibility(uiOptions);
		}
	}

	@Override
	protected void onUserLeaveHint(){
		super.onUserLeaveHint();
		if (mReturnListView) {
			// 画面が裏に入った場合にリスト一覧へ戻す(Android13の一部の機種でフリーズしてしまうための対策)
			finish();
		}
	}

	public class TextLoad implements Runnable {
		private Handler handler;
		private TextActivity mActivity;

		public TextLoad(Handler handler, TextActivity activity) {
			super();
			int logLevel = Logcat.LOG_LEVEL_WARN;
			Logcat.d(logLevel, "開始します.");

			this.handler = handler;
			this.mActivity = activity;

		}

		public void run() {
			int logLevel = Logcat.LOG_LEVEL_WARN;
			Logcat.d(logLevel, "開始します.");
			// ファイルリストの読み込み
			Logcat.d(logLevel, "mUriPath=" + mUriPath + ", mFileName=" + mFileName + ", mTextName=" + mTextName);
			mImageMgr = new ImageManager(this.mActivity, mUriPath, mFileName, mUser, mPass, ImageManager.FILESORT_NAME_UP, handler, true, ImageManager.OPENMODE_TEXTVIEW, 1);
			//mImageMgr.LoadImageList(mMemSize, mMemNext, mMemPrev);
			mImageMgr.LoadImageList(0, 0, 0, 0, 0);
			mTextMgr = new TextManager(mImageMgr, mTextName, mUser, mPass, handler, mActivity, mFileType);
			//mTextMgr.LoadTextFile();
			mTextMgr.formatTextFile(mTextWidth, mTextHeight, mHeadSize, mBodySize, mRubiSize, mSpaceW, mSpaceH, mMarginW, mMarginH, mPicSize, mFontFile, mAscMode, mEpubAozoraRubyOff);

			if (mTextMgr.length() == 0) {
				DEF.sendMessage(mActivity, R.string.ErrorNoPages, DEF.HMSG_TOAST, mHandler);
			}

			mRestoreMaxPage = mTextMgr.length();
			if (mRestorePage == DEF.PAGENUMBER_READ)	mRestorePage = mRestoreMaxPage - 1;
			if (mRestorePage == DEF.PAGENUMBER_UNREAD)	mRestorePage = 0;

			mCurrentPage = mRestorePage;
			if (mCurrentPage == DEF.PAGENUMBER_READ)	mCurrentPage = mRestoreMaxPage - 1;
			if (mCurrentPage == DEF.PAGENUMBER_UNREAD)	mCurrentPage = 0;
			mCurrentPageRate = (float)mCurrentPage / (float)mRestoreMaxPage;
			Logcat.d(logLevel, "mCurrentPage=" + mCurrentPage + ", mRestoreMaxPage=" + mRestoreMaxPage + ", mCurrentPageRate=" + mCurrentPageRate);

			/*
			String imagePath;
			if (mImageMgr == null) {TERM
				// ディスクから読み込み
				imagePath = mUriPath;
			}
			else {
				// 圧縮ファイルから読み込み
				imagePath = DEF.getDir(mTextName);
			}
			 */

			mTextView.setPath(DEF.relativePath(mActivity, mUriFilePath, mTextName), mImageMgr, mUser, mPass);

			// 終了通知
			Message message = new Message();
			message.what = DEF.HMSG_READ_END;
			handler.sendMessage(message);
		}
	}

	// 終了処理
	protected void onDestroy() {
		super.onDestroy();

		if (mTextView != null) {
			mTextView.setTextBuffer(null, null, null);
			if (mTextMgr != null) {
				mTextMgr.release();
			}
			mTextView.setPictures(null);
		}
	}

	@Override
	public void onWindowFocusChanged(boolean hasFocus) {
		super.onWindowFocusChanged(hasFocus);

		// 画面外からスワイプした場合にフォーカスが外れた場合はガードを外す
		mImmCancel = false;
		if (mClickGuard) {
			mClickGuard = false;
		}
		/*
		 * if (hasFocus) { if (mInitFlg == 0) { // 起動直後のみ呼び出し mInitFlg = 1;
		 *
		 * // ビットマップの設定 mPageBack = false; setTextPageData(); } }
		 */

		// サイズ取得
		if (mPaperSel == DEF.PAPERSEL_SCREEN) {
			int cx, cy;
//			if (mSdkVersion >= 19 && mImmEnable) {
//				// ウィンドウマネージャのインスタンス取得
//				WindowManager wm = (WindowManager)getSystemService(WINDOW_SERVICE);
//				// ディスプレイのインスタンス生成
//				Display disp = wm.getDefaultDisplay();
//				// ナビゲーション以外
//				Point dispSize = new Point();
//				disp.getSize(dispSize);
//				// ハードウェアサイズ
//				Point hardSize = new Point();
//				disp.getRealSize(hardSize);
//				//
//				cx = mTextView.getWidth();
//				cy = hardSize.y - dispSize.y + mTextView.getHeight();
//				Logcat.d(logLevel, "hard=(" + hardSize.x + "," + hardSize.y + ") disp(" + dispSize.x + "," + dispSize.y + ") view(" + mTextView.getWidth() + "," + mTextView.getHeight() + ")");
//			}
//			else {
				cx = mTextView.getWidth();
				cy = mTextView.getHeight();
//			}
			if (cx < cy) {
				mTextWidth = cx;
				mTextHeight = cy;
			}
			else {
				mTextWidth = cy;
				mTextHeight = cx;
			}
		}

		// プログレスダイアログの設定
		if (mInitFlg == 0) {
			mInitFlg = 1;
			startDialogTimer(100);

			mReadRunning = true;
			mTextLoad = new TextLoad(mHandler, this);
			mTextThread = new Thread(mTextLoad);
			mTextThread.start();
		}

		if (hasFocus) {
			if ((mImmEnable || mImmForce) && mSdkVersion >= 19) {
				int uiOptions = getWindow().getDecorView().getSystemUiVisibility();
				uiOptions |= View.SYSTEM_UI_FLAG_HIDE_NAVIGATION;
				uiOptions |= View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY;
				getWindow().getDecorView().setSystemUiVisibility(uiOptions);
			}
		}
	}

	/**
	 * 画面の設定が変更された時に発生します。
	 *
	 * @param newConfig
	 *            新しい設定。
	 */
	@Override
	public void onConfigurationChanged(Configuration newConfig) {
		super.onConfigurationChanged(newConfig);
	}

	private void SetHardwareKey(int data) {
		SetTouchPanelCommandMain(data);
	}

	@Override
	public boolean dispatchKeyEvent(KeyEvent event) {
		int logLevel = Logcat.LOG_LEVEL_WARN;
		Logcat.d(logLevel, "開始します.");

		int code = event.getKeyCode();

		int found_code = -1;
		int data;
		// 登録されているハードウェアキーを探す
		for (int i = 0; i < DEF.KEYCODE_INDEX.length; i++) {
			if (DEF.KEYCODE_INDEX[i] == code) {
				found_code = i;
				break;
			}
		}
		if (found_code == -1) {
			data = 0;
			// ハードウェアキーが見つからない場合はカスタムキーの中から探す
			for (int i = 0; i < DEF.KEY_CODE_CUSTOM_MAX; i++) {
				if (TouchPanelView.LoadCustomkeyCode(mSharedPreferences, i) == code) {
					// 見つかった場合はハードウェアキーの設定を取り出す
					// カスタムキーは末尾から追加されているの長さ分を加算する
					data = SetHardwareTextViewerKeyActivity.GetHardwareKeySetData(mSharedPreferences, DEF.KEYCODE_INDEX.length + i + 1);
					if (data != 0) {
						// 設定があれば終了
						// 無ければ他のカスタムキーを探す
						break;
					}
				}
			}
		}
		else {
			// ハードウェアキーの設定を取り出す
			data = SetHardwareTextViewerKeyActivity.GetHardwareKeySetData(mSharedPreferences, found_code + 1);
		}

		found_code = -1;
		// 戻るキー設定があるかどうかを確認する
		for (int i = 0; i < (DEF.KEYCODE_INDEX.length + DEF.KEY_CODE_CUSTOM_MAX) ; i++) {
			if (SetHardwareTextViewerKeyActivity.GetHardwareKeySetData(mSharedPreferences, i + 1) == DEF.TAP_BACK) {
				// 戻る設定があれば処理を委ねる
				found_code = 0;
				break;
			}
		}
		if (found_code == -1 && code == DEF.KEYCODE_BACK) {
			// 戻る設定が無くてコードが戻るキーだった場合はシステム設定にする
			// 戻るキーが無かった場合に破綻しないようにする
			data = 0;
		}

		if (event.getAction() == KeyEvent.ACTION_DOWN) {
			if (data == 0) {
				// システム設定の場合
				switch (code) {
					case KeyEvent.KEYCODE_DPAD_RIGHT:
					{
						if (mChgPageKey) {
							// 前ページへ
							prevPage();
						} else {
							// 次ページへ
							nextPage();
						}
						break;
					}
					case KeyEvent.KEYCODE_DPAD_LEFT:
					{
						if (mChgPageKey) {
							// 次ページへ
							nextPage();
						} else {
							// 前ページへ
							prevPage();
						}
						break;
					}
					case KeyEvent.KEYCODE_MENU:
						// 独自メニュー表示
						openMenu();
						return true;
					case KeyEvent.KEYCODE_DEL:
					case KeyEvent.KEYCODE_BACK:
						if (Build.VERSION.SDK_INT >= 36 && code == KeyEvent.KEYCODE_BACK) {
							// Android16以降の戻るキーの場合は予測型戻るジェスチャーに委ねる(ランチャーからの戻るキーの呼び出しに対応)
							return true;
						}
						operationBack();
						return true;
					case KeyEvent.KEYCODE_VOLUME_DOWN:
					case KeyEvent.KEYCODE_VOLUME_UP:
						{
						// ボリュームモード
						if (mVolKeyMode == VOLKEY_NONE) {
							// Volキーを使用しない
							break;
						}

						int move = mVolKeyMode == VOLKEY_DOWNTONEXT ? 1 : -1;
						if (event.getKeyCode() == KeyEvent.KEYCODE_VOLUME_UP) {
							move *= -1;
						}
						// 読込中の表示
						startScroll(move);
						return true;
					}
					case KeyEvent.KEYCODE_SPACE:
					{
						int meta = event.getMetaState();
						int move = (meta & KeyEvent.META_SHIFT_ON) == 0 ? 1 : -1;
						// 読込中の表示
						startScroll(move);
						return true;
					}
					case KeyEvent.KEYCODE_CAMERA:
					case KeyEvent.KEYCODE_FOCUS:
						if (mRotateBtn == 0) {
							break;
						}
						else if (event.getKeyCode() != mRotateBtn) {
							return true;
						}
						ImageActivity.SetRotate(mViewRota, mRevtRota);
						break;
					default:
						break;
				}
			}
			else {
				// 通常設定の場合
				if (Build.VERSION.SDK_INT >= 36 && code == KeyEvent.KEYCODE_BACK) {
					// Android16以降の戻るキーの場合は予測型戻るジェスチャーに委ねる(ランチャーからの戻るキーの呼び出しに対応)
					return true;
				}
				if (!mAutoRepeatCheck) {
					// オートリピート対策
					mAutoRepeatCheck = true;
					SetHardwareKey(data);
				}
				return true;
			}
		}
		else if (event.getAction() == KeyEvent.ACTION_UP) {
			switch (data) {
				case DEF.HARDWARE_NONE:
					// システム設定の場合
					switch (event.getKeyCode()) {
						case KeyEvent.KEYCODE_BACK:
							break;
						case KeyEvent.KEYCODE_VOLUME_DOWN:
						case KeyEvent.KEYCODE_VOLUME_UP:
							// ボリュームモード
							if (mVolKeyMode == VOLKEY_NONE) {
								// Volキーを使用しない
								break;
							}
							return true;
						default:
							break;
					}
				default:
					// 通常設定の場合
					mAutoRepeatCheck = false;
					return true;
			}
		}
		// 自動生成されたメソッド・スタブ
		return super.dispatchKeyEvent(event);
	}

	// 長押しタイマー開始
	public boolean startLongTouchTimer(int longtouch_event) {
		int longtaptime;
		if (longtouch_event == DEF.HMSG_EVENT_LONG_TAP) {
			longtaptime = mLongTapZoom;
		}
		else {
			// 下部押下時のみIMMERSIVEがOFFでも長押しにする(先頭・末尾の誤爆対策)
			if (longtouch_event == DEF.HMSG_EVENT_TOUCH_BOTTOM) {
				longtaptime = LONGTAP_TIMER_BTM;
			}
			else {
				if (!mImmEnable && !mImmForce) {
					return false;
				}
				longtaptime = LONGTAP_TIMER_UI;
			}
		}

		Message msg = mHandler.obtainMessage(longtouch_event);
		msg.arg1 = ++ mLongTouchCount;
		long NextTime = SystemClock.uptimeMillis() + longtaptime;

		mHandler.sendMessageAtTime(msg, NextTime);
		return (true);
	}

	// 起動時のプログレスダイアログ表示
	public boolean startDialogTimer(int time) {
		mReadTimerMsg = mHandler.obtainMessage(EVENT_READTIMER);
		long NextTime = SystemClock.uptimeMillis() + time;

		mHandler.sendMessageAtTime(mReadTimerMsg, NextTime);
		return (true);
	}

	String mMessage = "";
	String mMessage2 = "";
	String mWorkMessage = "";
	// スレッドからの通知取得
	@SuppressLint("SuspiciousIndentation")
    public boolean handleMessage(Message msg) {
		int logLevel = Logcat.LOG_LEVEL_WARN;

		if (DEF.ToastMessage(mActivity, msg)) {
			// HMSG_TOASTならトーストを表示して終了
			return true;
		}

		switch (msg.what) {
			case DEF.HMSG_RECENT_RELEASE:
				// 最新バージョンを表示
				mInformation.showRecentRelease();
				return true;

			case DEF.HMSG_PROGRESS_TEXT:
				// 読込中の表示
				return true;

			case DEF.HMSG_EPUB_PARSE:
			case DEF.HMSG_HTML_PARSE:
			case DEF.HMSG_TX_PARSE:
			case DEF.HMSG_TX_LAYOUT:
				// 読込中の表示
				return true;

			case DEF.HMSG_SUB_MESSAGE:
				// 読込中の表示
				return true;

			case DEF.HMSG_WORKSTREAM:
				// 読込中の表示
				return true;

			case DEF.HMSG_EVENT_LONG_TAP:
				if (mLongTouchCount == msg.arg1) {
					if (mTouchFirst) {
						// タッチ位置が範囲内の時だけ処理
						Logcat.v(logLevel, "HMSG_EVENT_LONG_TAP");
						SetTouchPanelCommand(3);
					}
				}
				return true;

			case DEF.HMSG_EVENT_TOUCH_TOP:
			case DEF.HMSG_EVENT_TOUCH_BOTTOM:
				if (mLongTouchMsg == msg) {
					// 最新のタイマーの時だけ処理
					if (mTouchFirst) {
						// 上部の操作エリア
						mGuideView.eventTouchTimer();
					}
				}
				return true;

			case DEF.HMSG_ERROR:
				// 読込中の表示
				Toast.makeText(this, (String) msg.obj, Toast.LENGTH_SHORT).show();
				return true;

			case DEF.HMSG_NOISESTATE:
				// 状態表示
				if (FileSelectActivity.GetRecordSw()) {
					mGuideView.setNoiseState(msg.arg1, mNoiseLevel ? msg.arg2 : -1);
				}
				return true;

			case DEF.HMSG_NOISE:
				// 読込中の表示
				if (msg.arg1 == NOISE_NEXTPAGE) {
					if (mNoiseScroll != 0) {
						// スクロール停止
						mNoiseScroll = 0;
					}
//					else
					if (!mTextView.setViewPosScroll(1)) {
						// スクロールする余地がなければ次ページ
						nextPage();
					}
					else {
						// スクロール開始
						mTextView.startScroll();
					}
				}
				else if (msg.arg1 == NOISE_PREVPAGE) {
					if (mNoiseScroll != 0) {
						// スクロール停止
						mNoiseScroll = 0;
					}
//					else
					if (!mTextView.setViewPosScroll(-1)) {
						// スクロールする余地がなければ前ページ
						prevPage();
					}
					else {
						// スクロール開始
						mTextView.startScroll();
					}
				}
				else if (msg.arg1 == NOISE_NEXTSCRL || msg.arg1 == NOISE_PREVSCRL) {
					int way = 1;
					if (msg.arg1 == NOISE_PREVSCRL) {
						way = -1;
					}

					// 読込中の表示
					if (mTextView.checkScrollPoint() && (mNoiseScroll != 0 && way == mNoiseScroll)) {
						mTextView.moveToNextPoint(mNoiseScrl);
					}
					else {
						mNoiseScroll = way;
						// 次のポイントへスクロール開始
						if (mTextView.setViewPosScroll(mNoiseScroll)) {
						}
					}
				}
				return true;

			case DEF.HMSG_READ_END:
				// 読込中の表示
				mReadRunning = false;
				if (mTerminate) {
					finish();
				}

				Logcat.d(logLevel, "MSG_READ_END: mCurrentPage=" + mCurrentPage + ", mRestoreMaxPage=" + mRestoreMaxPage + ", mCurrentPageRate=" + mCurrentPageRate);
				// 既読の場合は最終ページ
				if (mTextMgr.length() == 0) {
					mCurrentPage = 0;
				}
				else if (mCurrentPageRate < 0f) {
					mCurrentPage = mTextMgr.length() - 1;
				}
				else if (mCurrentPageRate >= 1f) {
					mCurrentPage = mTextMgr.length() - 1;
				}
				else {
					mCurrentPage = (int)(mCurrentPageRate * mTextMgr.length());
				}
				Logcat.d(logLevel, "MSG_READ_END: mCurrentPage=" + mCurrentPage + ", mRestoreMaxPage=" + mRestoreMaxPage + ", mCurrentPageRate=" + mCurrentPageRate);

				// テキストの設定
				char[] textbuff = mTextMgr.getTextBuffer();
				String title = mTextMgr.getTitle();
				// テキストデータ
				TextDrawData[][] page = mTextMgr.getTextData();

				mTextView.setTextBuffer(textbuff, title, page);

				// 挿絵配列取得
				PictureData[] pictures = mTextMgr.getPictures();
				mTextView.setPictures(pictures);

				// 画面サイズが必要なのでここでセット
				mTextView.lockDraw();
				mTextView.setTextConfig(mTextWidth, mTextHeight, mInfoSize, mMarginH);
				setTextPageData();
				mTextView.setPage(mCurrentPage, false, true);
				mTextView.update(true);
				break;
			case DEF.HMSG_EVENT_TOOLBAR:
				// ツールバーのタッチイベントを実行
				ToolbarDialog.SetListner(msg.arg1);
				break;
		}
		return true;
	}

	public void setTextPageData() {
		if (mTextMgr == null || mTextMgr.length() - 1 < mCurrentPage) {
			return;
		}

		mTextView.TextScaling();
		this.updateOverSize();
		return;
	}

	/**
	 * View がクリックされた時に発生します。
	 */
	public void ChangeScale(int mode) {
		mScaleMode = mode;

		mTextView.lockDraw();
		synchronized (mTextView) {
			mTextView.setTextScale(mScaleMode, mPinchScale);
			mTextView.TextScaling();
		}
		this.updateOverSize();
		mTextView.update(true);

		// 第3引数は、表示期間（LENGTH_SHORT、または、LENGTH_LONG）
		// Toast.makeText(this, strScaleMode, Toast.LENGTH_SHORT).show();

		SharedPreferences sp = PreferenceManager.getDefaultSharedPreferences(this); // ←このthisは普通Activityとかね
		Editor ed = sp.edit();
		ed.putInt("scalemode", mScaleMode);
		ed.apply();
	}

	public static int isGestureNavigationEnabled(Context context) {
		// APIレベル29以降でジェスチャーナビゲーションの有効状態を取得
		if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
			return context.getResources().getInteger(Resources.getSystem()
	        .getIdentifier("config_navBarInteractionMode", "integer", "android"));
		}
		else {
			return 0;
		}
	}

	/**
	 * View がタッチされた時に発生します。
	 *
	 * @param v
	 *            タッチされた View。
	 * @param event
	 *            イベント データ。
	 *
	 * @return タッチ操作を他の View へ伝搬しないなら true。する場合は false。
	 */
	public boolean onTouchEvent(MotionEvent event){
		int logLevel = Logcat.LOG_LEVEL_WARN;
		Logcat.d(logLevel, "開始します.");

		if (mReadRunning) {
			// ファイル一覧の読み込み中はページ操作しない
			return true;
		}
		if (mTextMgr == null || mTextMgr.length() == 0) {
			setResult(RESULT_OK);
			finish();
			return true;
		}

		float x;
		float y;
		int cx;
		int cy;
		if (!mPseLand) {
			x = event.getX();
			y = event.getY();
			cx = mTextView.getWidth();
			cy = mTextView.getHeight();
		}
		else {
			// 疑似横モード
			cx = mTextView.getHeight();
			cy = mTextView.getWidth();
			y = cy - event.getX();
			x = event.getY();
		}

		int action = event.getAction();

		// ピンチイン・アウト対応
		if (mPinchEnable) {
    		int action2 = action & MotionEvent.ACTION_MASK;
    		// ズーム中ではない && ページ表示ではない && ガイド表示ではない
    		if (action2 == MotionEvent.ACTION_POINTER_1_DOWN) {
    			mPinchDown = true;
    			if (mPinchOn) {
    				// 記録
    				if (mPinchCount == 0) {
    					mPinchTime = SystemClock.uptimeMillis();
    				}
    				mPinchCount ++;
    			}
    		}
    		else if (action2 == MotionEvent.ACTION_POINTER_1_UP) {
    			mPinchDown = false;
    			if (mPinchOn) {
    				// 押されてからの時間を判定
    				long nowtime = SystemClock.uptimeMillis();
    				if (nowtime - mPinchTime <= 1000) {
    					// 1000ミリ秒以内
    					if (mPinchCount == 2) {
    						// 100%にする
    						// 任意スケーリング変更中
    						mPinchOn = true;
							mPinchScaleSel = mPinchScale;
    					}
    				}
    				else {
    					mPinchCount = 0;
    				}

    				if (mPinchCount == 2) {
    					mPinchCount = 0;
    				}
    			}
    		}
   			if (!mPinchOn && !mPageMode && mOperation != TOUCH_COMMAND && mPinchDown) {
   				if (action2 == MotionEvent.ACTION_MOVE) {
   					int count = event.getPointerCount();
   					if (count >= 2) {
   						float x1 = (int)event.getX(0);
   						float y1 = (int)event.getY(0);
   						float x2 = (int)event.getX(1);
   						float y2 = (int)event.getY(1);
   						if (Math.abs(x1 - x2) > mDensity * 20 || Math.abs(y1 - y2) > mDensity * 20) {
   							// 2点間が10sp以上であれば拡大縮小開始
   							mPinchOn = true;
   							mPinchScaleSel = mPinchScale;
   							mTouchFirst = false;
   						}
   					}
   				}
   			}
   			if (mPinchOn) {
   				// サイズ変更中
   				if (action2 == MotionEvent.ACTION_POINTER_1_DOWN || action2 == MotionEvent.ACTION_MOVE) {
   					// サイズ変更
   					int count = event.getPointerCount();
   					float x1 = 0;
   					float y1 = 0;
   					for (int i = 0; i < count; i++) {
   						x = (int) event.getX(i);
   						y = (int) event.getY(i);

   						if (i == 0) {
   							x1 = x;
   							y1 = y;

   						}
   						else if (i == 1) { // if (mPinchId == (int) event.getPointerId(i)) {
   							// 距離を求める
   							int range;
   							range = (int) Math.sqrt(Math.pow(Math.abs(x1 - x), 2) + Math.pow(Math.abs(y1 - y), 2));
   							if (mPinchDown) {
   								mPinchRange = range;
   								mPinchDown = false;
   							}
   							else {
   								// 初回は記録のみ
   								int range2 = (int)((range - mPinchRange) / (8 * mDensity));
   								int zoom = range2;
   								if (Math.abs(zoom) >= 6) {
   									zoom *= 8;
   								}
   								else if (Math.abs(zoom) >= 4) {
   									zoom *= 4;
   								}
   								else if (Math.abs(zoom) >= 2) {
   									zoom *= 2;
   								}
   								mPinchScaleSel += zoom;
   								if (mPinchScaleSel < 10) {
   									mPinchScaleSel = 10;
   								}
   								else if (mPinchScaleSel > 250) {
   									mPinchScaleSel = 250;
   								}
   								mPinchRange += range2 * (8 * mDensity);
   							}
   							mGuideView.setGuideText(mPinchScaleSel + "%");
   						}
   					}
   				}
   				else if (action2 == MotionEvent.ACTION_UP) {
   					// サイズ変更終了
   					mGuideView.setGuideText(null);
   					mPinchOn = false;
   					if (mPinchScale != mPinchScaleSel) {
   						mPinchScale = mPinchScaleSel;
   						// テキストモード
						mTextView.lockDraw();
						synchronized (mTextView) {
							mTextView.setTextScale(DEF.SCALE_PINCH, mPinchScale);
							mTextView.TextScaling();
						}
						this.updateOverSize();
						mTextView.update(true);

						Editor ed = mSharedPreferences.edit();
						ed.putString(DEF.KEY_PinchScaleText, Integer.toString(mPinchScale));
						ed.apply();
					}
   				}
   				return true;
   			}
		}

		if (mImmEnable || mImmForce) {
			if (action == MotionEvent.ACTION_DOWN) {
				// IMMERSIVEモードの発動時にタッチ処理を無視する(スワイプでバーを表示させるときに重なるのを防ぐ)
				int navibar_height = 0;
				int statusbar_height = 0;
				if (Build.VERSION.SDK_INT > Build.VERSION_CODES.Q) {
					// ナビゲーションバーの高さを得る
					if (mTextView.getHeight() < mTextView.getWidth()) {
						// 横向きの場合
						navibar_height = insets.right;
						statusbar_height = insets.left;
					}
					else {
						// 縦向きの場合
						navibar_height = insets.bottom;
						statusbar_height = insets.top;
					}
				}
				else {
					statusbar_height = mStatusAreaRange;
					navibar_height = mNavigationAreaRange;
				}
				if (statusbar_height <= 0) statusbar_height = mStatusAreaRange;
				if (navibar_height <= 0) navibar_height = mNavigationAreaRange;
				if (mHideNavigationBar) {
					// ナビゲーションバーが非表示の場合は誤検出防止のガードを入れる
					navibar_height = CLICKGUARD;
				}
				if (y <= statusbar_height || y >= cy - navibar_height) {
					mImmCancel = true;
				}
			}
			if (mImmCancel) {
				// ImmerModeの場合は上下端のタッチを無視する
				if (action == MotionEvent.ACTION_UP) {
					// UPイベントで解除
					mImmCancel = false;
				}
				return true;
			}
		}
		boolean mTouchGuard = false;
		if (mCornerTouchLimitEnable) {
			float limitmax = ((float)cx * (float)(100 - mCornerTouchHLimit)) / 100;
			float limitmin = ((float)cx * (float)mCornerTouchHLimit) / 100;
			if ((x >= limitmax) || (x <= limitmin)) mTouchGuard = true;
		}
		// タッチパネルの座標を設定する
		TouchPanelView.SetTouchPosition((int)x, (int)y, cx, cy);

		if (this.mDetector.onTouchEvent(event)) {
			// タッチイベントで捕捉できる場合
			switch (action) {
				case MotionEvent.ACTION_DOWN:
				{
					Logcat.v(logLevel, "ACTION_DOWN");
					int navibar_height = 0;
					int statusbar_height = 0;
					// 押下状態を設定
					if (!mClickGuard) {
						// ジェスチャーナビゲーションモードで画面下からのスワイプだった場合は無視する
						if (Build.VERSION.SDK_INT > Build.VERSION_CODES.Q) {
							// ナビゲーションバーの高さを得る
							if (mTextView.getHeight() < mTextView.getWidth()) {
								// 横向きの場合
								navibar_height = insets.right;
								statusbar_height = insets.left;
							}
							else {
								// 縦向きの場合
								navibar_height = insets.bottom;
								statusbar_height = insets.top;
							}
						}
						else {
							navibar_height = mNavigationAreaRange;
							statusbar_height = mStatusAreaRange;
						}
						if (statusbar_height <= 0) {
							statusbar_height = mStatusAreaRange;
						}
						if (navibar_height <= 0) {
							// ナビゲーションバーが非表示だった場合は固定値を入れる
							navibar_height = mNavigationAreaRange;
						}
						if (mHideNavigationBar) {
							// ナビゲーションバーが非表示の場合は誤検出防止のガードを入れる
							navibar_height = CLICKGUARD;
						}
						if ((y >= cy + statusbar_height - navibar_height) && isGestureNavigationEnabled(mActivity) == 2 && (!mImmForce && !mImmEnable)) {
							mClickGuard = true;
						}
					}
					if (mClickGuard) {
					}
					else if (mTapEditMode || mTouchGuard) {
					}
					else {
						mGuideView.eventTouchDown((int)x, (int)y, cx, cy, true);
					}

					mPageMode = false;
					mTouchPointNum = 0;

					// 慣性スクロールの停止
					mTouchThrough = mTextView.scrollStop();

					if (y >= cy - mClickArea && !mTapEditMode || mTapEditMode && y >= cy + statusbar_height - navibar_height) {
						if (mClickGuard) {
						}
						else if (mTapEditMode || mTouchGuard) {
						}
						else if (mPageSelect == PAGE_SLIDE) {
							if (mClickArea <= x && x <= cx - mClickArea) {
								// ページ選択開始
								int sel = GuideView.GUIDE_BCENTER;
								mSelectPage = mCurrentPage;
								mGuideView.setGuideIndex(sel);

								mPageMode = true;
								mPageModeIn = true;
							}
						}
						else {
							mSelectPage = mCurrentPage;
						}
						// 下部押下
						if (mClickGuard) {
						}
						else if (mTapEditMode || mTouchGuard) {
						}
						else {
							if (!mClickGuard) {
								startLongTouchTimer(DEF.HMSG_EVENT_TOUCH_BOTTOM); // ロングタッチのタイマー開始
								mOperation = TOUCH_COMMAND;

								mGuideView.eventTouchDown((int)x, (int)y, cx, cy, true);
								// 文書情報を表示
								mGuideView.setPageText(mTextMgr.createPageStr(mSelectPage, mUriFilePath));
								mGuideView.setPageColor(mTopColor1);
							}
						}
					}
					else if (y <= mClickArea && !mTapEditMode || mTapEditMode && (y <= ((cx > cy) ? cy / 20 : cy / 40) + statusbar_height)) {
						// 上部押下
						if (mTapEditMode) {
							// 初期化の判定
							int btnWidth = 120;
							int btnMarginRight = 10;
							int btnX1 = cx - btnMarginRight - btnWidth;
							int btnX2 = cx - btnMarginRight;
							int btnHeight = (cx > cy) ? cy / 20 : cy / 40;
							if (y < (btnHeight + statusbar_height) && x > btnX1 && x < btnX2) {
								// タッチパネル設定を初期化
								TouchPanelView.InitTapPattern();
							}
						}
						else if (mTouchGuard) {
						}
						else {
							startLongTouchTimer(DEF.HMSG_EVENT_TOUCH_TOP); // ロングタッチのタイマー開始
							mOperation = TOUCH_COMMAND;
						}
					}
					else {
						// 操作モード
						mOperation = TOUCH_OPERATION;
						if (mTapEditMode || mTouchGuard) {
						}
						else {

							mTouchPoint[0].x = x;
							mTouchPoint[0].y = y;
							mTouchPointTime[0] = SystemClock.uptimeMillis();
							mTouchPointNum = 1;
//							mTouchTime = SystemClock.uptimeMillis();	// フリックの判定に
							mTouchDrawLeft = (int)x;
//							mTouchFirstX = x;
							if (TouchPanelView.GetTouchPositionData(3) > 0) {
								// 長押しタップの場合
								// タッチパネル設定が有効な場合
								startLongTouchTimer(DEF.HMSG_EVENT_LONG_TAP); // ロングタッチのタイマー開始
							}
						}
					}

					this.mTouchMove = false;
					this.mTouchFirst = true;
					this.mTouchBeginX = x;
					this.mTouchBeginY = y;

					break;
				}
				case MotionEvent.ACTION_MOVE:
				{
					Logcat.v(logLevel, "ACTION_MOVE");
					// 移動位置設定
					if (mClickGuard) {
					}
					else if (mTapEditMode || mTouchGuard) {
					}
					else {
						// タップのスクロール
						Action_Move_Sub(event);
					}
					break;
				}
				case MotionEvent.ACTION_CANCEL:
				{
					// 押してる間のフラグクリア
					mTouchFirst = false;
					mOperation = TOUCH_NONE;
					mPinchOn = false;
					mPinchDown = false;

					// 上部/下部選択中の状態解除
					mGuideView.eventTouchCancel();
					// ページ選択中解除
					mGuideView.setGuideIndex(GuideView.GUIDE_NONE);
					break;
				}
				case MotionEvent.ACTION_UP:
				{
					Logcat.v(logLevel, "ACTION_UP");
					// タップの解除
					if (mClickGuard) {
						mClickGuard = false;
					}
					Action_Up_Sub(event);
					if (mOperation == TOUCH_OPERATION) {
						Logcat.v(logLevel, "通常タップ");
						if (mTapEditMode) {
							Logcat.v(logLevel, "タップ操作の設定ダイアログを表示させる");
							// タップ操作の設定ダイアログを表示させる
							TouchPanelView.SetAlertDialog(mActivity);
						}
						else if (mTouchGuard) {
						}
						else if (!this.mTouchMove && (TouchPanelView.GetTouchPositionData(1) > 0 || TouchPanelView.GetTouchPositionData(2) > 0)) {
							// シングルタップまたはダブルタップが有効の場合
							if (TouchPanelView.GetTouchPositionData(2) > 0) {
								// ダブルタップが有効の場合は外部設定を有効にする
								mDoubleTapMode = true;
							}
							else {
								// シングルタップのみの場合
								// タッチパネル設定が有効な場合
								mDoubleTapMode = false;
								SetTouchPanelCommand(1);
							}
						}
						else if (this.mTouchFirst) {
							// スクロール停止の時は呼ばない
							if (mTouchThrough == false) {
								this.mTouchFirst = false;

								boolean next = checkTapDirectionNext(x, y, cx, cy);
								if (mTapScrl) {
									// タップでスクロール
									int move = next ? 1 : -1;
									// 読込中の表示
									if (!mTextView.setViewPosScroll(move)) {
										// スクロールする余地がなければ次ページ
										changePage(move);
									}
									else {
										// スクロール開始
										mTextView.startScroll();
									}
								}
								else {
									// タップでスクロールしない
									if (next) {
										// 次ページへ
										nextPage();
									}
									else {
										// 前ページへ
										prevPage();
									}
								}
								// スクロールを停止した場合は処理しない
								break;
							}
						}
						else {
							// スワイプ
							int flickPage = mTextView.checkFlick();

							if (mFlickPage && mDispMode != DEF.DISPMODE_TX_SERIAL && flickPage != 0) {
								// 連続表示ではなし
								// フリックでページ遷移
								if (mFlickEdge && mTouchDrawLeft > mImmCancelRange) {
									// 端からフリックしないときはページめくりしない
									;
								}
								else if (flickPage > 0 ? !mChgFlick : mChgFlick) {
									// 次ページへ
									nextPage();
								}
								else {
									// 前ページへ
									prevPage();
								}
							}
							else if (mMomentMode > 0){
								int i;
								long now = SystemClock.uptimeMillis();
								for (i = 1 ; i < mTouchPointNum && i < MAX_TOUCHPOINT ; i ++) {
									if (now - mTouchPointTime[i]> TERM_MOMENT) {
										// 過去0.2秒の範囲
										break;
									}
								}
								if (i >= 3) {
									float sx = mTouchPoint[2].x - mTouchPoint[i - 1].x;
									float sy = mTouchPoint[2].y - mTouchPoint[i - 1].y;
									long term = mTouchPointTime[2] - mTouchPointTime[i - 1];
//									Logcat.d(logLevel, "i=" + i + ", sx=" + sx + ", sy=" + sy + ", term=" + term);
									mTextView.momentiumStart(x, y, mScroll, sx, sy, (int)term, mMomentMode);
								}
							}
						}
					}
					// 押してる間のフラグクリア
					mTouchFirst = false;
					mOperation = TOUCH_NONE;
					this.mTouchMove = false;
					break;
				}
			}
			return true;
		}
		// タッチイベントで捕捉できない場合はここで処理を行う
		action = event.getAction();
		if (action == MotionEvent.ACTION_MOVE) {
			// タップのスクロール
			if (mClickGuard || mTouchGuard) {
			}
			else {
				Action_Move_Sub(event);
			}
		}
		if (action == MotionEvent.ACTION_UP) {
			// タップの解除
			if (mClickGuard) {
				mClickGuard = false;
			}
			Action_Up_Sub(event);
		}
		return super.onTouchEvent(event);
	}

	// タップの解除の部分をイベント処理から分離
	private void Action_Up_Sub(MotionEvent event) {
		int logLevel = Logcat.LOG_LEVEL_WARN;
		Logcat.v(logLevel, "ACTION_UP");
		float x;
		float y;
		int cx;
		int cy;
		if (!mPseLand) {
			x = event.getX();
			y = event.getY();
			cx = mTextView.getWidth();
			cy = mTextView.getHeight();
		}
		else {
			// 疑似横モード
			cx = mTextView.getHeight();
			cy = mTextView.getWidth();
			y = cy - event.getX();
			x = event.getY();
		}
		// 選択されたコマンド
		int result = mGuideView.eventTouchUp((int)x, (int)y);

		// 情報表示クリア
		mGuideView.setPageText(null);
		mGuideView.setPageColor(Color.argb(0, 0, 0, 0));
		mGuideView.setGuideIndex(GuideView.GUIDE_NONE);

		if (mPageMode) {
			// ページ選択モード終了
			if (mPageSelect == PAGE_SLIDE) {
				if (y > cy - mClickArea) {
					if (mPageSelect == 0 || x < mClickArea || x > cx - mClickArea) {
						// ページ選択確定
						if (mSelectPage != mCurrentPage) {
							// ページ変更時に振動
							startVibrate();
							mCurrentPage = mSelectPage;
							setPage(false);
						}
					}
				}
			}
		}
		if (result != -1) {
			int index = (result & 0x7FFF);
			if (mTapEditMode) {
			}
			else if ((result & 0x8000) != 0) {
				// 上部選択の場合は選択リストを表示
				showSelectList(index);
			}
			else if (result == 0x4000) {
				// 戻るボタン
				operationBack();
			}
			else if (result == 0x4001) {
				// メニューボタン
				// 独自メニュー表示
				openMenu();
			}
			else if (result == 0x4002 || result == 0x4003) {
				int mPageWay = DEF. PAGEWAY_RIGHT;

				if (mDisablePageButton) {
					// 先頭/末尾ボタンを無効にする場合は何もしない
				}
				else if (mPageSelect == PAGE_SLIDE) {
					// ページ選択方法が画面下をスワイプのとき
					// 末尾ボタン
					if (result == 0x4003) {
						if (mSelectPage != mTextMgr.length() - 1) {
							mSelectPage = mTextMgr.length() - 1;
						}
					}
					else {
						// 右側ボタン
						if (mSelectPage != 0) {
							mSelectPage = 0;
						}
					}
					// ページ選択確定
					if (mSelectPage != mCurrentPage) {
						// ページ変更時に振動
						startVibrate();
						mCurrentPage = mSelectPage;
						setPage(false);
					}
				}
				else {
					// ページ選択方法がスライダー表示かサムネイルのとき

					if (result == 0x4003) {
						// 左側ボタン
						int leftpage = mPageWay == DEF.PAGEWAY_RIGHT ? mTextMgr.length() - 1 : 0;
						if (mSelectPage != leftpage) {
							mSelectPage = leftpage;
						}
					} else {
						// 右側ボタン
						int rightpage = mPageWay == DEF.PAGEWAY_RIGHT ? 0 : mTextMgr.length() - 1;
						if (mSelectPage != rightpage) {
							mSelectPage = rightpage;
						}
					}
					// ページ選択確定
					if (mSelectPage != mCurrentPage) {
						// ページ変更時に振動
						startVibrate();
						mCurrentPage = mSelectPage;
						setPage(false);
					}
				}
			}
			else {
				switch (index) {
					case 0:
						// 1ページ次へずらす
						if (mDispMode == DEF.DISPMODE_TX_DUAL && mCurrentPage > 0) {
							startVibrate();
							mCurrentPage--;
							setPage(true);
						}
						break;
					case 1:
						// 1ページ前へずらす
						if (mDispMode == DEF.DISPMODE_TX_DUAL && mCurrentPage < mTextMgr.length() - 1) {
							startVibrate();
							mCurrentPage++;
							setPage(false);
						}
						break;
					case 2:
						// 次巻(しおり位置)
						// 次のファイルを開き、続きから記録せず、現在頁保存
						finishActivity(CloseDialog.CLICK_NEXT, false, true);
						break;
					case 3:
						// 次巻(先頭ページ)
						// 次のファイルを開き、続きから記録せず、現在頁保存
						finishActivity(CloseDialog.CLICK_NEXTTOP, false, true);
						break;
					case 4:
						// 次巻(最終ページ)
						// 次のファイルを開き、続きから記録せず、現在頁保存
						finishActivity(CloseDialog.CLICK_NEXTLAST, false, true);
						break;
					case 5:
						// 前巻(しおり位置)
						// 前のファイルを開き、続きから記録せず、現在頁保存
						finishActivity(CloseDialog.CLICK_PREV, false, true);
						break;
					case 6:
						// 前巻(先頭ページ)
						// 前のファイルを開き、続きから記録せず、現在頁保存
						finishActivity(CloseDialog.CLICK_PREVTOP, false, true);
						break;
					case 7:
						// 前巻(最終ページ)
						// 前のファイルを開き、続きから記録せず、現在頁保存
						finishActivity(CloseDialog.CLICK_PREVLAST, false, true);
						break;
					case 8:
						if (mPageSelect == PAGE_INPUT) {
							// 下部選択の場合は対応する操作を実行
							mCurrentPage = mTextView.getPage(); // 現在ページ取得

							if (PageSelectDialog.mIsOpened == false) {
								PageSelectDialog pageDlg = new PageSelectDialog(this, R.style.MyDialog);
								pageDlg.setParams(DEF.TEXT_VIEWER, mCurrentPage, mTextMgr.length(), true, false, mHandler);
								pageDlg.setPageSelectListear(this);
								pageDlg.show();
								mPageDlg = pageDlg;
							}
						}
						break;
				}
			}
		}
	}

	// タップのスクロールの部分をイベント処理から分離
	private void Action_Move_Sub(MotionEvent event) {
		int logLevel = Logcat.LOG_LEVEL_WARN;
		Logcat.v(logLevel, "ACTION_MOVE");
		float x;
		float y;
		int cx;
		int cy;
		if (!mPseLand) {
			x = event.getX();
			y = event.getY();
			cx = mTextView.getWidth();
			cy = mTextView.getHeight();
		}
		else {
			// 疑似横モード
			cx = mTextView.getHeight();
			cy = mTextView.getWidth();
			y = cy - event.getX();
			x = event.getY();
		}
		if (mOperation == TOUCH_COMMAND) {
			// 移動位置設定
			mGuideView.eventTouchMove((int)x, (int)y);
			if (this.mPageMode && mPageSelect == PAGE_SLIDE) {
				// スライドページ選択中
				int sel = GuideView.GUIDE_NOSEL;
				if (y >= cy - mClickArea) {
					// 操作エリアから出て戻ったらそこを基準にする
					if (!mPageModeIn) {
						// 指定のページを基準とした位置を設定
						mTouchBeginX = x - calcPageSelectRange(mSelectPage);
					}

					// タッチの位置でページを選択
					if (x < mClickArea) {
						if (mSelectPage != mTextMgr.length() - 1) {
							mSelectPage = mTextMgr.length() - 1;
							startVibrate();
						}
						sel = GuideView.GUIDE_BLEFT;
					}
					else if (x > cx - mClickArea) {
						if (mSelectPage != 0) {
							mSelectPage = 0;
							startVibrate();
						}
						sel = GuideView.GUIDE_BRIGHT;
					}
					else {
						// mSelectPage = mCurrentPage
						// + (int) (x - this.mTouchBeginX) / mPageRange;
						mSelectPage = calcSelectPage(x);

						if (mSelectPage < 0) {
							// 最小値は先頭ページ
							mSelectPage = 0;
							// タッチ位置を先頭ページとしたときのCurrentPageの位置を求める
							mTouchBeginX = x - calcPageSelectRange(mSelectPage);
						}
						else if (mSelectPage > mTextMgr.length() - 1) {
							// 最大値は最終ページ
							mSelectPage = mTextMgr.length() - 1;
							// タッチ位置を最終ページとしたときのCurrentPageの位置を求める
							mTouchBeginX = x - calcPageSelectRange(mSelectPage);
						}
						sel = GuideView.GUIDE_BCENTER;
					}
					mPageModeIn = true;
				}
				else {
					mPageModeIn = false;
				}

				String strPage = mTextMgr.createPageStr(mSelectPage, mUriFilePath);
				String strOld = mGuideView.getPageText();
				if (!strPage.equals(strOld)) {
					if (mCurrentPage - 1 <= mSelectPage && mSelectPage <= mCurrentPage + 1) {
						// ページ変更時に振動
						startVibrate();
					}
					mGuideView.setPageText(strPage);
				}
				mGuideView.setPageColor(mTopColor1);
				// 選択に反映
				mGuideView.setGuideIndex(sel);
			}
		}
		else if (mOperation == TOUCH_OPERATION) {
			// 移動位置設定
			mGuideView.eventTouchMove((int)x, (int)y);
			if (mLongTouchMode) {
			}
			else {
				// ページ戻or進、スクロール処理
				if (this.mTouchFirst && ((Math.abs(this.mTouchBeginX - x) > mMoveRange || Math.abs(this.mTouchBeginY - y) > mMoveRange))) {
					// タッチ後に範囲を超えて移動した場合はスクロールモードへ
					this.mTouchFirst = false;
					mLongTouchCount ++;
					mTextView.scrollStart(mTouchBeginX, mTouchBeginY, RANGE_FLICK, mScroll);
				}

				if (!this.mTouchFirst) {
					// スクロールモード
					// スクロール中のフラグをセット
					this.mTouchMove = true;
					long now = SystemClock.uptimeMillis();
					mTextView.scrollMoveAmount(x - mTouchPoint[0].x, y - mTouchPoint[0].y, mScroll, true);

					for (int i = MAX_TOUCHPOINT - 1 ; i >= 1 ; i --) {
						mTouchPoint[i].x = mTouchPoint[i - 1].x;
						mTouchPoint[i].y = mTouchPoint[i - 1].y;
						mTouchPointTime[i] = mTouchPointTime[i - 1];
					}
					mTouchPoint[0].x = x;
					mTouchPoint[0].y = y;
					mTouchPointTime[0] = now;
					if (mTouchPointNum < MAX_TOUCHPOINT) {
						mTouchPointNum ++;
					}
				}
			}
		}
	}

	// タップが前/次どちらか判定
	private boolean checkTapDirectionNext(float x, float y, int cx, int cy){
		boolean next = false;

		float rate = mTapRate + 1;
		float rcx = cx / 10.0f;
		float rcy = (cy - mClickArea * 2) / 10.0f;
		switch (mTapPattern) {
			case 0:
				next = (x >= cx - rcx * rate) ? !mChgPage : mChgPage;
				break;
			case 1:
				next = (x <= rcx * rate / 2 || x >= cx - rcx * rate / 2) ? !mChgPage : mChgPage;
				break;
			case 2:
				next = (y > cy - mClickArea - rcy * rate) ? !mChgPage : mChgPage;
				break;
			case 3:
				next = (y > cy - mClickArea - rcy * rate / 2 || y < mClickArea + rcy * rate / 2) ? !mChgPage : mChgPage;
				break;
		}
		return next;
	}

	private void SetTouchPanelCommand(int mode) {

		int index = TouchPanelView.GetTouchPositionData(mode);
		SetTouchPanelCommandMain(index);
	}

	private void SetTouchPanelCommandMain(int index) {

		switch (index) {
			case DEF.TAP_NOSELECT:
				break;
			case DEF.TAP_BACK:
				operationBack();
				break;
			case DEF.TAP_TOOLBARNEXTSCROLL:
				// 次のページへスクロール
				if (mTapScrl) {
					// タップでスクロール
					int move = true ? 1 : -1;
					// 読込中の表示
					if (!mTextView.setViewPosScroll(move)) {
						// スクロールする余地がなければ次ページ
						changePage(move);
					}
					else {
						// スクロール開始
						mTextView.startScroll();
					}
				} else {
					// タップでスクロールしない
					// 普通のタッチでページ遷移
					// 次ページへ
					nextPage();
				}
				break;
			case DEF.TAP_TOOLBARPREVSCROLL:
				// 前のページへスクロール
				if (mTapScrl) {
					// タップでスクロール
					int move = false ? 1 : -1;
					// 読込中の表示
					if (!mTextView.setViewPosScroll(move)) {
						// スクロールする余地がなければ次ページ
						changePage(move);
					}
					else {
						// スクロール開始
						mTextView.startScroll();
					}
				} else {
					// タップでスクロールしない
					// 普通のタッチでページ遷移
					// 前ページへ
					prevPage();
				}
				break;
			case DEF.TAP_TOOLBARLEFTMOST:
				if (mCurrentPage == (mTextMgr.length() - 1)) {
					nextPage();
				}
				else {
					mCurrentPage = mTextMgr.length() - 1;
					setPage(false);
				}
				break;
			case DEF.TAP_TOOLBARLEFT100:
				if (mCurrentPage == (mTextMgr.length() - 1)) {
					nextPage();
				}
				else {
					mCurrentPage += 100;
					if (mCurrentPage > (mTextMgr.length() - 1)) {
						mCurrentPage = mTextMgr.length() - 1;
					}
					setPage(false);
				}
				break;
			case DEF.TAP_TOOLBARLEFT10:
				if (mCurrentPage == (mTextMgr.length() - 1)) {
					nextPage();
				}
				else {
					mCurrentPage += 10;
					if (mCurrentPage > (mTextMgr.length() - 1)) {
						mCurrentPage = mTextMgr.length() - 1;
					}
					setPage(false);
				}
				break;
			case DEF.TAP_TOOLBARLEFT1:
				if (mCurrentPage == (mTextMgr.length() - 1)) {
					nextPage();
				}
				else {
					if (mCurrentPage < (mTextMgr.length() - 1)) {
						mCurrentPage++;
						setPage(false);
					}
				}
				break;
			case DEF.TAP_TOOLBARRIGHT1:
				if (mCurrentPage == 0) {
					prevPage();
				}
				else {
					if (mCurrentPage > 0) {
						mCurrentPage--;
						setPage(false);
					}
				}
				break;
			case DEF.TAP_TOOLBARRIGHT10:
				if (mCurrentPage == 0) {
					prevPage();
				}
				else {
					mCurrentPage -= 10;
					if (mCurrentPage < 0) {
						mCurrentPage = 0;
					}
					setPage(false);
				}
				break;
			case DEF.TAP_TOOLBARRIGHT100:
				if (mCurrentPage == 0) {
					prevPage();
				}
				else {
					mCurrentPage -= 100;
					if (mCurrentPage < 0) {
						mCurrentPage = 0;
					}
					setPage(false);
				}
				break;
			case DEF.TAP_TOOLBARRIGHTMOST:
				if (mCurrentPage == 0) {
					prevPage();
				}
				else {
					mCurrentPage = 0;
					setPage(false);
				}
				break;
			case DEF.TAP_PINCHSCALEUP:
				// ズーム変更
				mPinchScaleSel /= 5;
				mPinchScaleSel *= 5;
				mPinchScaleSel += 5;
				if (mPinchScaleSel > 250) {
					mPinchScaleSel = 250;
				}
				mGuideView.setGuideText(mPinchScaleSel + "%");
				if (mPinchScale != mPinchScaleSel) {
					mPinchScale = mPinchScaleSel;
					// 慣性スクロールの停止
					mTouchThrough = mTextView.scrollStop();
					// ズームイン処理
					mTextView.lockDraw();
					synchronized (mTextView) {
						mTextView.setTextScale(DEF.SCALE_PINCH, mPinchScale);
						mTextView.TextScaling();
					}
					this.updateOverSize();
					mTextView.update(true);
				}
				mGuideView.setGuideText(null);
				break;
			case DEF.TAP_PINCHSCALEDOWN:
				// ズーム変更
				mPinchScaleSel /= 5;
				mPinchScaleSel *= 5;
				mPinchScaleSel -= 5;
				if (mPinchScaleSel < 10) {
					mPinchScaleSel = 10;
				}
				mGuideView.setGuideText(mPinchScaleSel + "%");
				if (mPinchScale != mPinchScaleSel) {
					mPinchScale = mPinchScaleSel;
					// 慣性スクロールの停止
					mTouchThrough = mTextView.scrollStop();
					// ズームアウト処理
					mTextView.lockDraw();
					synchronized (mTextView) {
						mTextView.setTextScale(DEF.SCALE_PINCH, mPinchScale);
						mTextView.TextScaling();
					}
					this.updateOverSize();
					mTextView.update(true);
				}
				mGuideView.setGuideText(null);
				break;
			case DEF.TAP_TOOLBARMENU:
				// ツールバー編集ダイアログ表示
				onSelectMenuDialog(DEF.MENU_EDIT_TOOLBAR);
				break;
			case DEF.TAP_TOOLBARCONFIG:
				// 設定画面に遷移
				onSelectMenuDialog(DEF.MENU_SETTING);
				break;
			case DEF.TAP_PULLDOWNMENU:
				// プルダウンメニューに遷移
				// 独自メニュー表示
				openMenu();
				break;
			case DEF.TAP_TXTCONFMENU:
				// テキスト設定
				onSelectMenuDialog(DEF.MENU_TXTCONF);
				break;
			case DEF.TAP_TGUIDE02:
				// 見開き設定
				onSelectMenuDialog(DEF.MENU_IMGVIEW);
				break;
			case DEF.TAP_TGUIDE03:
				// 画像サイズ
				onSelectMenuDialog(DEF.MENU_IMGSIZE);
				break;
			case DEF.TAP_NOISEMENU:
				// マイク開始
				onSelectMenuDialog(DEF.MENU_NOISE);
				break;
			case DEF.TAP_CHGOPEMENU:
				// 操作方向の入れ替え
				onSelectMenuDialog(DEF.MENU_CHG_OPE);
				break;
			case DEF.TAP_ADDBOOKMARKMENU:
				// ブックマーク追加ダイアログ表示
				onSelectMenuDialog(DEF.MENU_ADDBOOKMARK);
				break;
			case DEF.TAP_SELBOOKMARKMENU:
				// ブックマーク選択ダイアログ表示
				onSelectMenuDialog(DEF.MENU_SELBOOKMARK);
				break;
			case DEF.TAP_TOOLBARTOC:
				// 見出し選択ダイアログ表示
				openChapterMenu();
				break;
			case DEF.TAP_TOOLBARSEARCH:
				// 検索文字列設定
				onSelectMenuDialog(DEF.MENU_SEARCHTEXT);
				break;
			case DEF.TAP_PICSIZE00:
			case DEF.TAP_PICSIZE01:
			case DEF.TAP_PICSIZE02:
			case DEF.TAP_PICSIZE03:
			case DEF.TAP_PICSIZE04:
			case DEF.TAP_PICSIZE05:
			case DEF.TAP_PICSIZE06:
			case DEF.TAP_PICSIZE07:
				// 画像拡大率の変更
				// 通し番号なのでオフセットを演算する
				mPicSize = index - DEF.TAP_PICSIZE00;
				// 表示を更新
				reloadText();
				break;
			case DEF.TAP_ASCMODE00:
			case DEF.TAP_ASCMODE01:
			case DEF.TAP_ASCMODE02:
				// 通し番号なのでオフセットを演算する
				mAscMode = index - DEF.TAP_ASCMODE00;
				// 表示を更新
				reloadText();
				break;
			case DEF.TAP_SELVIEW00:
			case DEF.TAP_SELVIEW01:
			case DEF.TAP_SELVIEW02:
			case DEF.TAP_SELVIEW03:
			case DEF.TAP_SELVIEW04:
				// 見開き設定変更
				// 通し番号なのでオフセットを演算する
				mDispMode = index - DEF.TAP_SELVIEW00;
				mTextView.lockDraw();
				mTextView.setDispMode(mDispMode);
				mGuideView.setGuideMode(mDispMode == DEF.DISPMODE_TX_DUAL, mBottomFile, true, mPageSelect, false, mDisablePageButton);
				setTextPageData();
				mTextView.update(true);
				break;
			case DEF.TAP_EXIT_VIEWER:
				finishActivity(true);
				break;
		}
	}

	private int mSelectMode;

	private void showSelectList(int index) {
		if (mListDialog != null) {
			return;
		}
		if (index < 0 || index > mCommandStr.length) {
			// インデックスが範囲外
			return;
		}
		if (index == 3) {
			// 見出し選択
			openChapterMenu();
			return;

		}
		// 再読み込みになるのでページ戻は解除
		Resources res = getResources();

		// 選択対象
		mSelectMode = index;

		// 選択肢を設定
		String[] items = null;
		int nItem;

		String title;
		int selIndex;
		switch (index) {
			case 0:
				// 画面方向
				title = res.getString(R.string.rotateMenu);
				selIndex = mViewRota - 1;
				nItem = SetTextActivity.RotateName.length - 1;
				items = new String[nItem];
				for (int i = 0; i < nItem; i++) {
					items[i] = res.getString(SetImageActivity.RotateName[i + 1]);
				}
				break;
			case 1:
				// 見開きモードの選択肢設定
				title = res.getString(R.string.tguide02);
				selIndex = mDispMode;
				nItem = SetTextActivity.ViewName.length;
				items = new String[nItem];
				for (int i = 0; i < nItem; i++) {
					items[i] = res.getString(SetTextActivity.ViewName[i]);
				}
				break;
			case 2:
				// サイズ設定の選択肢設定
				title = res.getString(R.string.tguide03);
				selIndex = mScaleMode;
				nItem = SetTextActivity.ScaleName.length;
				items = new String[nItem];
				for (int i = 0; i < nItem; i++) {
					items[i] = res.getString(SetTextActivity.ScaleName[i]);
				}
				break;
			default:
				return;
		}
		ListDialog.setDisplayScale(mDisplayScale);
		mListDialog = new ListDialog(this, R.style.MyDialog, title, items, selIndex, new ListSelectListener() {
			@Override
			public void onSelectItem(int index) {
				switch (mSelectMode) {
					case 0:
						// 画面方向
						if (mViewRota != index + 1) {
							int prevRota = mViewRota;
							mViewRota = index + 1;
							DEF.setRotation(mActivity, mViewRota);
							if (mViewRota == DEF.ROTATE_PSELAND) {
								// 疑似横画面
								mPseLand = true;
							}
							else {
								mPseLand = false;
							}
							// 90度回転反映
							setConfig();

							boolean isPrePort = true;
							boolean isAftPort = true;

							if (prevRota == DEF.ROTATE_LANDSCAPE || prevRota == DEF.ROTATE_REVERSE_LANDSCAPE) {
								isPrePort = false;
							}
							else if (prevRota == DEF.ROTATE_AUTO) {
								int width = mTextView.getWidth();
								int height = mTextView.getHeight();
								if (DEF.checkPortrait(width, height) == false) {
									isPrePort = false;
								}
							}

							if (mViewRota == DEF.ROTATE_LANDSCAPE || mViewRota == DEF.ROTATE_REVERSE_LANDSCAPE) {
								isAftPort = false;
							}

							if (isPrePort == isAftPort) {
								// 変化がないときは強制的に発生させる
								mTextView.lockDraw();
								synchronized (mTextView) {
									mTextView.updateScreenSize();
									mTextView.TextScaling();
								}
								mTextView.updateOverSize();
								mTextView.update(true);
							}
						}
						break;
					case 1:
						// 見開き設定変更
						if (mDispMode != index) {
							mDispMode = index;
							mTextView.lockDraw();
							mTextView.setDispMode(mDispMode);
							mGuideView.setGuideMode(mDispMode == DEF.DISPMODE_TX_DUAL, mBottomFile, true, mPageSelect, false, mDisablePageButton);
							setTextPageData();
							mTextView.update(true);
						}
						break;
					case 2:
						// 画像拡大率の変更
						mTextView.lockDraw();
						ChangeScale(index);
						mTextView.update(true);
						break;
				}
			}

			@Override
			public void onClose() {
				// 終了
				mListDialog = null;
			}
		});
		mListDialog.show();
		return;
	}

	// 座標から選択するページを求める
	private int calcSelectPage(float x) {
		int page = mCurrentPage;
		int pagecnt = 0;
		int range = (int) Math.abs((x - mTouchBeginX)); // 絶対値
		int sign = x < mTouchBeginX ? 1 : -1; // ページ方向

		for (int i = 0; i < CTL_COUNT.length; i++) {
			if (range <= mPageRange * (CTL_COUNT[i] * CTL_RANGE[i])) {
				// 左右3単位分までページ変化なし
				page = mCurrentPage + (pagecnt + range / (mPageRange * CTL_RANGE[i])) * sign;
				break;
			}
			// 移動範囲から減らす
			range -= mPageRange * CTL_COUNT[i] * CTL_RANGE[i];
			// その分のページ数を加算
			pagecnt += CTL_COUNT[i];
		}
		return page;
	}

	// ページ選択時に表示する文字列を作成
	private float calcPageSelectRange(int page) {
		int pagecnt = Math.abs(mCurrentPage - page); // ページの差の絶対値
		int range = 0;

		for (int i = 0; i < CTL_COUNT.length; i++) {
			if (pagecnt <= CTL_COUNT[i]) {
				// 半端分を計算
				range += pagecnt * (mPageRange * CTL_RANGE[i]);
				break;
			}
			// 移動範囲から減らす
			range += CTL_COUNT[i] * (mPageRange * CTL_RANGE[i]);

			// その分のページ数を加算
			pagecnt -= CTL_COUNT[i];
		}
		// 方向を設定
		return range * (mCurrentPage <= page ? -1 : 1);
	}

	/**
	 * 画像と表示領域を比較し、はみ出る量を算出します。
	 */
	private void updateOverSize() {
		// 用紙位置を調整
		mTextView.updateOverSize(false);
	}

	// オプションメニューが表示される度に呼び出されます
//	@Override
//	public boolean onPrepareOptionsMenu(Menu menu) {
//		boolean ret = super.onPrepareOptionsMenu(menu);
//		return ret;
//	}

	// 戻る操作
	private void operationBack() {
		if (mTapEditMode) {
			// タップ操作の設定の編集中だった場合は解除して戻る
			mTapEditMode = false;
			mTextView.ViewTapSw(false);
			return;
		}
		if (mGuideView.getOperationMode()) {
			mGuideView.setOperationMode(false);
			return;
		}
		else if (mReadRunning) {
			if (mTextMgr != null) {
				mTextMgr.setBreakTrigger();
			}
			mTerminate = true;
			return;
		}
		else {
			if (mConfirmBack) {
				// 終了
				showCloseDialog(CloseDialog.LAYOUT_BACK);
			}
			else {
				finishActivity(true);
			}
		}
		return;
	}

	// メニューを開く
	private void openMenu() {
		if (mMenuDialog != null || mTextMgr == null || mTextView == null) {
			return;
		}

		TabDialogFragment.setDisplayScale(mDisplayScale);
		Resources res = getResources();
//		setOptionMenu(menu);
		mMenuDialog = new TabDialogFragment(this, R.style.MyDialog, true, this);

		mMenuDialog.addSection(res.getString(R.string.operateSec));
		if (mTextMgr.getMidashiSize() > 0) {
			// 見出し選択
			mMenuDialog.addItem(DEF.MENU_SELCHAPTER, res.getString(R.string.selChapterMenu));
		}
		// ブックマーク選択
		mMenuDialog.addItem(DEF.MENU_SELBOOKMARK, res.getString(R.string.selBookmarkMenu));
		// ブックマーク追加
		mMenuDialog.addItem(DEF.MENU_ADDBOOKMARK, res.getString(R.string.addBookmarkMenu));
		// 検索
		mMenuDialog.addItem(DEF.MENU_SEARCHTEXT, res.getString(R.string.searchTextMenu));
		if (mTextMgr.getMarker() != null) {
			// 検索
			mMenuDialog.addItem(DEF.MENU_SEARCHJUMP, res.getString(R.string.searchJumpMenu));
		}
//		// ページ選択
//		mMenuDialog.addItem(DEF.MENU_PAGESEL, res.getString(R.string.pageselMenu));
		// 音操作
		mMenuDialog.addItem(DEF.MENU_NOISE, res.getString(R.string.noiseMenu), FileSelectActivity.GetRecordSw());
		// 画面回転
		// if (mViewRota == DEF.ROTATE_PORTRAIT || mViewRota == DEF.ROTATE_LANDSCAPE) {
		mMenuDialog.addItem(DEF.MENU_ROTATE, res.getString(R.string.rotateMenu));
		// }

		mMenuDialog.addSection(res.getString(R.string.settingSec));
		// テキスト表示設定
		mMenuDialog.addItem(DEF.MENU_TXTCONF, res.getString(R.string.txtConfMenu));
		// 見開き設定
		mMenuDialog.addItem(DEF.MENU_IMGVIEW, res.getString(R.string.tguide02));
		// 画像サイズ
		mMenuDialog.addItem(DEF.MENU_IMGSIZE, res.getString(R.string.tguide03));
		// ページめくりタップの入れ替え
		mMenuDialog.addItem(DEF.MENU_CHG_OPE, res.getString(R.string.chgOpeMenu), mChgPage);

		mMenuDialog.addSection(res.getString(R.string.otherSec));
		// ヘルプ
		mMenuDialog.addItem(DEF.MENU_ONLINE, res.getString(R.string.onlineMenu));
		// 操作確認
		mMenuDialog.addItem(DEF.MENU_HELP, res.getString(R.string.helpMenu), mGuideView.getOperationMode());
		// ツールバー設定
		mMenuDialog.addItem(DEF.MENU_EDIT_TOOLBAR, res.getString(R.string.ToolbarEditToolbar));
		// 設定
		mMenuDialog.addItem(DEF.MENU_SETTING, res.getString(R.string.setMenu));
		mMenuDialog.addItem(DEF.MENU_TAP_PATTERN, res.getString(R.string.tapPatternMenu));
		mMenuDialog.addItem(DEF.MENU_TAP_CLICK, res.getString(R.string.tapClickMenu));
		mMenuDialog.addItem(DEF.MENU_TAP_SETTING, res.getString(R.string.tapSettingMenu));
		mMenuDialog.addItem(DEF.MENU_CUSTOMKEY_SETTING, res.getString(R.string.CustonkeySettingMenu));
		// バージョン情報
		mMenuDialog.addItem(DEF.MENU_ABOUT, res.getString(R.string.aboutMenu));

		mMenuDialog.show(getSupportFragmentManager(), TabDialogFragment.class.getSimpleName());
	}

	// メニューを開く
	private void openBookmarkMenu() {
		if (mTextMgr == null || mTextView == null || mMenuDialog != null) {
			return;
		}

		ArrayList<RecordItem>list = RecordList.load(null, RecordList.TYPE_BOOKMARK, mServer, mLocalFileName, mTextName);
		if (list == null || list.size() == 0) {
			Toast.makeText(this, R.string.bmNotFound, Toast.LENGTH_SHORT).show();
			return;
		}
		TabDialogFragment.setDisplayScale(mDisplayScale);
		Resources res = getResources();
		mMenuDialog = new TabDialogFragment(this, R.style.MyDialog, false, this);

		// ブックマーク選択
		mMenuDialog.addSection(res.getString(R.string.selBookmarkMenu));

		// ブックマークのコピーを作る
		ArrayList<RecordItem> list_copy = new ArrayList<RecordItem>(list);

		// ArrayListをソート
		if (list_copy != null) {
			Collections.sort(list_copy, new FileSelectActivity.BookmarkComparator((short) mSharedPreferences.getInt("RBSort", 0)));
		}
		ArrayList<ImageActivity.BookMark> bookmark = new ArrayList<ImageActivity.BookMark>();

		int count = 0;
		for (int i = 0; i < list_copy.size(); i++) {
			// ソートした結果でブックマークをArrayListへ追加
			RecordItem data = list_copy.get(i);
			int page = data.getPage();
			bookmark.add(new ImageActivity.BookMark(data.getDispName(),"P." + page + 1, page));
			count++;
		}
		for (int i = 0 ; i < list.size(); i ++) {
			// ブックマーク追加
			mMenuDialog.addItem(DEF.MENU_BOOKMARK + bookmark.get(i).getPage(),bookmark.get(i).getTitle(),bookmark.get(i).getValue());
		}

		mMenuDialog.show(getSupportFragmentManager(), TabDialogFragment.class.getSimpleName());
	}

	// メニューを開く
	private void openChapterMenu() {
		int logLevel = Logcat.LOG_LEVEL_WARN;
		if (mTextMgr == null || mTextView == null || mMenuDialog != null) {
			return;
		}

		TabDialogFragment.setDisplayScale(mDisplayScale);
		Resources res = getResources();
		mMenuDialog = new TabDialogFragment(this, R.style.MyDialog, true, false, false, true, this);

		int size = mTextMgr.getMidashiSize();
		Logcat.d(logLevel, "size=" + size);

		if (mFileType == FileData.FILETYPE_EPUB) {
			// 見出しの追加
			mMenuDialog.addSection(res.getString(R.string.ChapMenuFile));
			for (int i = 0; i < size; i++) {
				// ブックマーク追加
				MidashiData md = mTextMgr.getMidashi(i);
				if (md != null) {
					int page = md.getPage();
					int type = md.getType();
					if ((type == MidashiData.FILE_TITLE) && page >= 0) {
						Logcat.d(logLevel, "page=" + page + ", text=" + md.getText());
						mMenuDialog.addItem(DEF.MENU_CHAPTER + page, md.getText(), "P." + (page + 1));
					}
				}
			}

			// 見出しの追加
			mMenuDialog.addSection(res.getString(R.string.ChapMenuTOC));
			for (int i = 0; i < size; i++) {
				// ブックマーク追加
				MidashiData md = mTextMgr.getMidashi(i);
				if (md != null) {
					int page = md.getPage();
					int type = md.getType();
					if ((type == MidashiData.EPUB_TOC) && page >= 0) {
						Logcat.d(logLevel, "page=" + page + ", text=" + md.getText());
						mMenuDialog.addItem(DEF.MENU_CHAPTER + page, md.getText(), "P." + (page + 1));
					}
				}
			}
		}

		// 見出しの追加
		mMenuDialog.addSection(res.getString(R.string.ChapMenuChapter));
		for (int i = 0 ; i < size; i ++) {
			// ブックマーク追加
			MidashiData md = mTextMgr.getMidashi(i);
			if (md != null) {
				int page = md.getPage();
				int type = md.getType();
				if ((type == MidashiData.HEADING_LARGE || type == MidashiData.HEADING_MIDDLE || type == MidashiData.HEADING_SMALL) && page >= 0) {
					Logcat.d(logLevel, "page=" + page + ", text=" + md.getText());
					mMenuDialog.addItem(DEF.MENU_CHAPTER + page, md.getText(), "P." + (page + 1));
				}
			}
		}

		// 見出しの追加
		mMenuDialog.addSection(res.getString(R.string.ChapMenuOther));
		for (int i = 0; i < size; i++) {
			// ブックマーク追加
			MidashiData md = mTextMgr.getMidashi(i);
			if (md != null) {
				int page = md.getPage();
				int type = md.getType();
				if (type == MidashiData.CAPTION && page >= 0) {
					Logcat.d(logLevel, "page=" + page + ", text=" + md.getText());
					mMenuDialog.addItem(DEF.MENU_CHAPTER + page, md.getText(), "P." + (page + 1));
				}
			}
		}

		mMenuDialog.show(getSupportFragmentManager(), TabDialogFragment.class.getSimpleName());
	}

	// メニューを開く
	private void openSearchMenu() {
		if (mTextMgr == null || mTextView == null || mMenuDialog != null) {
			return;
		}

		MidashiData[] mdlist = mTextMgr.getSearchList();
		if (mdlist == null || mdlist.length == 0) {
			Toast.makeText(this, R.string.searchJumpNotFound, Toast.LENGTH_SHORT).show();
			return;
		}

		TabDialogFragment.setDisplayScale(mDisplayScale);
		Resources res = getResources();
		mMenuDialog = new TabDialogFragment(this, R.style.MyDialog, false, true, this);

		// ブックマーク選択
		mMenuDialog.addSection(res.getString(R.string.searchJumpTitle));

		for (int i = 0; i < mdlist.length; i ++) {
			// 検索結果表示
			int page = mdlist[i].getPage();
			if (page >= 0) {
				mMenuDialog.addItem(DEF.MENU_CHAPTER + page, "P." + (page + 1));
			}
		}
		mMenuDialog.show(getSupportFragmentManager(), TabDialogFragment.class.getSimpleName());
	}

	@Override
	public void onSelectMenuDialog(int id) {
		// メニュークローズ
		mMenuDialog = null;

		// ページ番号入力が開いていたら閉じる
		if (PageSelectDialog.mIsOpened == true) {
			mPageDlg.dismiss();
		}

		switch (id) {
			case DEF.MENU_TXTCONF: {
				// テキスト設定
				showTextConfigDialog();
				break;
			}
			case DEF.MENU_IMGVIEW: {
				// 見開き設定
				showSelectList(1);
				break;
			}
			case DEF.MENU_IMGSIZE: {
				// 画像サイズ
				showSelectList(2);
				break;
			}
			case DEF.MENU_HELP: {
				boolean flag = !mGuideView.getOperationMode();
				mGuideView.setOperationMode(flag);
				break;
			}
			case DEF.MENU_ONLINE: {
				// 操作方法画面に遷移
				Resources res = getResources();
				String url = res.getString(R.string.url_operatetext);	// 設定画面
				Intent intent;
				intent = new Intent(TextActivity.this, HelpActivity.class);
				intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
				intent.putExtra("Url", url);
				startActivity(intent);
				break;
			}
			case DEF.MENU_ROTATE: {
				// 画面の縦横切替
				int rotate;
				if (getRequestedOrientation() == ActivityInfo.SCREEN_ORIENTATION_PORTRAIT) {
					// 横にする
					rotate = ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE;
				}
				else {
					// 縦にする
					rotate = ActivityInfo.SCREEN_ORIENTATION_PORTRAIT;
				}
				setRequestedOrientation(rotate);
				break;
			}
			case DEF.MENU_SETTING: {
				// 設定画面に遷移
				if (mImmForce) {
				}
				else if (mImmEnable && mSdkVersion >= 19) {
					int uiOptions = getWindow().getDecorView().getSystemUiVisibility();
					uiOptions &= ~(View.SYSTEM_UI_FLAG_HIDE_NAVIGATION | View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY);
					getWindow().getDecorView().setSystemUiVisibility(uiOptions);
				}
				mCurrentPageRate = (float)(mCurrentPage + 1) / mTextMgr.length();
				Intent intent = new Intent(TextActivity.this, SetConfigActivity.class);
				intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
				startActivityForResult(intent, DEF.REQUEST_SETTING);
				break;
			}
			case DEF.MENU_NOISE: {
				// マイク開始
				if (!FileSelectActivity.GetRecordSw()) {
					mNoiseSwitch.setConfig(mNoiseUnder, mNoiseOver, mNoiseDec);
					mNoiseSwitch.recordStart();
					FileSelectActivity.SetRecordSw(true);
					// 画面をスリープ無効
					getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
				}
				else {
					mNoiseSwitch.recordStop();
					FileSelectActivity.SetRecordSw(false);
					mGuideView.setNoiseState(0, 0);
					// 画面をスリープ有効
					getWindow().clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
				}
				break;
			}
			case DEF.MENU_CHG_OPE: {
				// 操作方向の入れ替え
				mChgPage = !mChgPage;
				mGuideView.setGuideSize(mClickArea, mTapPattern, mTapRate, mChgPage, mOldMenu);
//				mGuideView.invalidate();
				break;
			}
			case DEF.MENU_ADDBOOKMARK: {
				// ブックマーク追加ダイアログ表示
				mCurrentPage = mTextView.getPage(); // 現在ページ取得
				mCurrentPageRate = (float)(mCurrentPage + 1) / mTextMgr.length();

				BookmarkDialog bookmarkDlg = new BookmarkDialog(this, R.style.MyDialog);
				bookmarkDlg.setBookmarkListear(this);
				bookmarkDlg.setName(String.format("Page : %d / %d (%.2f%%)", mCurrentPage + 1 , mTextMgr.length(), (mCurrentPageRate * 100)));
				bookmarkDlg.show();
				break;
			}
			case DEF.MENU_SELBOOKMARK: {
				// ブックマーク選択ダイアログ表示
				openBookmarkMenu();
				break;
			}
			case DEF.MENU_SELCHAPTER: {
				// 見出し選択ダイアログ表示
				openChapterMenu();
				break;
			}
			case DEF.MENU_SEARCHTEXT: {
				// レイアウトの呼び出し
				if (mTextInputDialog != null) {
					return;
				}
				Resources res = getResources();
				String title = res.getString(R.string.searchTextMenu);
				String message = res.getString(R.string.searchTextMessage);
				mTextInputDialog = new TextInputDialog(this, R.style.MyDialog, title, message, null, mSearchText, new SearchListener() {
        			@Override
        			public void onSearch(String text) {
        				if (text != null && text.length() > 0) {
            				// 検索文字列セット
            				mSearchText = text;
            				mTextMgr.searchText(text);
            				mTextView.setMarker(mTextMgr.getMarker());

            				// メニュー表示
            				openSearchMenu();
        				}
        				else {
            				// 検索文字列クリア
            				mSearchText = "";
            				// 検索該当箇所クリア
            				mTextMgr.searchClear();
            				mTextView.setMarker(null);
							Toast.makeText(mActivity, R.string.searchJumpNoText, Toast.LENGTH_SHORT).show();
        				}
        			}

        			@Override
        			public void onCancel() {
        				// 検索文字列クリア
        				mSearchText = "";
        				// 検索該当箇所クリア
        				mTextMgr.searchClear();
        				mTextView.setMarker(null);
        			}

        			@Override
        			public void onClose() {
        				// 終了
						mTextInputDialog = null;
        			}
        		});
				mTextInputDialog.show();
        		break;
			}
			case DEF.MENU_SEARCHJUMP: {
				// メニュー表示
				openSearchMenu();
        		break;
			}
			case DEF.MENU_EDIT_TOOLBAR: {
				// ツールバー編集ダイアログ表示
				ToolbarEditDialog dialog = new ToolbarEditDialog(this, R.style.MyDialog, mTextView.getWidth(), mTextView.getHeight());
				dialog.show();
				break;
			}
			case DEF.MENU_TAP_PATTERN: {
				// タップ操作のパターンのダイアログを表示させる
				TouchPanelView.SetAlertDialogTag(mActivity);
				break;
			}
			case DEF.MENU_TAP_CLICK: {
				// タップ操作のクリックのダイアログを表示させる
				TouchPanelView.SetAlertDialogClick(mActivity);
				break;
			}
			case DEF.MENU_TAP_SETTING: {
				if (TouchPanelView.GetEditMode()) {
					// タップ操作の設定の編集中にする
					mTapEditMode = true;
					mTextView.ViewTapSw(true);
				}
				break;
			}
			case DEF.MENU_CUSTOMKEY_SETTING:
				TouchPanelView.SetAlertDialogCustom(mActivity);
				break;

			default: {
				if (id >= DEF.MENU_CHAPTER) {
					onSelectPage(id - DEF.MENU_CHAPTER);
				}
				else if (id >= DEF.MENU_BOOKMARK) {
					onSelectPage(id - DEF.MENU_BOOKMARK);
				}
				else {
					// バージョン情報
			        mInformation = new Information(this);
					mInformation.showAbout();
					mInformation.checkRecentRelease(mHandler, true);
				}
				break;
			}
		}
	}

	// テキスト設定用ダイアログ表示
	private void showTextConfigDialog() {
		mCurrentPageRate = (float)(mCurrentPage + 1) / mTextMgr.length();
		if (mTextConfigDialog != null) {
			return;
		}
		mTextConfigDialog = new TextConfigDialog(this, R.style.MyDialog, false, this);

		mTextConfigDialog.setConfig(mPicSize, mBkLight, mHeadSizeOrg, mBodySizeOrg, mRubiSizeOrg, mInfoSizeOrg, mSpaceW, mSpaceH, mMarginWOrg, mMarginHOrg, mAscMode, mIsConfSave);
		mTextConfigDialog.setTextConfigListner(new TextConfigListenerInterface() {
			@Override
			public void onButtonSelect(int select, int picsize, int bklight, int top, int body, int rubi, int info, int spacew, int spaceh, int marginw, int marginh, int ascmode, boolean issave) {
				// 選択状態を通知
				boolean ischange = false;
				// 変更があるかを確認(適用後のキャンセルの場合も含む)
				if (mPicSize != picsize || mHeadSizeOrg != top || mBodySizeOrg != body || mRubiSizeOrg != rubi || mInfoSizeOrg != info || mSpaceW != spacew || mSpaceH != spaceh || mMarginWOrg != marginw || mMarginHOrg != marginh || mAscMode != ascmode) {
					ischange = true;
				}
				mPicSize = picsize;
				mHeadSizeOrg = top;
				mBodySizeOrg = body;
				mRubiSizeOrg = rubi;
				mInfoSizeOrg = info;
				mSpaceW = spacew;
				mSpaceH = spaceh;
				mMarginWOrg = marginw;
				mMarginHOrg = marginh;
				mAscMode = ascmode;
				mIsConfSave = issave;

				mHeadSize = DEF.calcFontPix(top, mDensity);
				mBodySize = DEF.calcFontPix(body, mDensity);
				mRubiSize = DEF.calcFontPix(rubi, mDensity);
				mInfoSize = DEF.calcFontPix(info, mDensity);
				if (mDisableTextInfo) {
					// ヘッダ/フッタを表示しない場合はフォントサイズを0に設定
					mInfoSize = 0;
				}
				mMarginW = DEF.calcDispMargin(marginw);
				mMarginH = mInfoSize + DEF.calcDispMargin(marginh);

				if (mBkLight != bklight) {
					// バックライト変更
					mBkLight = bklight;

					float l = -1;
					if (mBkLight <= 10) {
						l = (float)mBkLight / 10;
					}
					WindowManager.LayoutParams lp = getWindow().getAttributes();
					lp.screenBrightness = l;
					getWindow().setAttributes(lp);
				}

				if (ischange) {
					// 表示を更新
					reloadText();
				}

				if (issave) {
					// 設定を指定
					Editor ed = mSharedPreferences.edit();
					ed.putString(DEF.KEY_TX_BKLIGHT, Integer.toString(mBkLight));
					ed.putString(DEF.KEY_TX_PICSIZE, Integer.toString(mPicSize));
					ed.putInt(DEF.KEY_TX_FONTTOP, mHeadSizeOrg);
					ed.putInt(DEF.KEY_TX_FONTBODY, mBodySizeOrg);
					ed.putInt(DEF.KEY_TX_FONTRUBI, mRubiSizeOrg);
					ed.putInt(DEF.KEY_TX_FONTINFO, mInfoSizeOrg);
					ed.putInt(DEF.KEY_TX_SPACEW, mSpaceW);
					ed.putInt(DEF.KEY_TX_SPACEH, mSpaceH);
					ed.putInt(DEF.KEY_TX_MARGINW, mMarginWOrg);
					ed.putInt(DEF.KEY_TX_MARGINH, mMarginHOrg);
					ed.putInt(DEF.KEY_TX_ASCMODE, mAscMode);
					ed.apply();
				}
				if	((ischange) && (issave))	{
					// テキスト表示設定が変更されたら通知
					FileSelectList.ChangeTextSize();
					FileSelectActivity.ChangeTextSize();
				}
			}

			@Override
			public void onClose() {
				// 終了
				mTextConfigDialog = null;
			}
		});
		mTextConfigDialog.show(getSupportFragmentManager(), TabDialogFragment.class.getSimpleName());
	}

	@Override
	public void onCloseMenuDialog() {
		// メニュー終了
		mMenuDialog = null;
	}

	@Override
	public void onSelectPage(int page) {
		// 現在ページ
		mCurrentPage = mTextView.getPage();
		// ページ選択確定
		if (mCurrentPage != page) {
			// ページ変更時に振動
			startVibrate();
			mCurrentPage = page;
			setPage(false);
		}
	}

	@Override
	public void onSelectPageSelectDialog(int menuId) {
		switch (menuId) {
			case DEF.TOOLBAR_BOOK_LEFT: {
				if (mPageWay == DEF.PAGEWAY_RIGHT) {
					// 次巻(先頭ページ)
					// 次のファイルを開き、続きから記録せず、現在頁保存
					finishActivity(CloseDialog.CLICK_NEXTTOP, false, true);
				}
				else {
					// 前巻(最終ページ)
					// 前のファイルを開き、続きから記録せず、現在頁保存
					finishActivity(CloseDialog.CLICK_PREVLAST, false, true);
				}
				break;
			}
			case DEF.TOOLBAR_BOOK_RIGHT: {
				if (mPageWay == DEF.PAGEWAY_RIGHT) {
					// 前巻(最終ページ)
					// 前のファイルを開き、続きから記録せず、現在頁保存
					finishActivity(CloseDialog.CLICK_PREVLAST, false, true);
				}
				else {
					// 次巻(先頭ページ)
					// 次のファイルを開き、続きから記録せず、現在頁保存
					finishActivity(CloseDialog.CLICK_NEXTTOP, false, true);
				}
				break;
			}
			case DEF.TOOLBAR_BOOKMARK_LEFT: {
				if (mPageWay == DEF.PAGEWAY_RIGHT) {
					// 次巻(しおり位置)
					// 次のファイルを開き、続きから記録せず、現在頁保存
					finishActivity(CloseDialog.CLICK_NEXT, false, true);
				}
				else {
					// 前巻(しおり位置)
					// 前のファイルを開き、続きから記録せず、現在頁保存
					finishActivity(CloseDialog.CLICK_PREV, false, true);
				}
				break;
			}
			case DEF.TOOLBAR_BOOKMARK_RIGHT: {
				if (mPageWay == DEF.PAGEWAY_RIGHT) {
					// 前巻(しおり位置)
					// 前のファイルを開き、続きから記録せず、現在頁保存
					finishActivity(CloseDialog.CLICK_PREV, false, true);
				}
				else {
					// 次巻(しおり位置)
					// 次のファイルを開き、続きから記録せず、現在頁保存
					finishActivity(CloseDialog.CLICK_NEXT, false, true);
				}
				break;
			}
			case DEF.TOOLBAR_THUMB_SLIDER: {
				// イメージビュワー専用
				break;
			}
			case DEF.TOOLBAR_DIR_TREE: {
				// イメージビュワー専用
				break;
			}
			case DEF.TOOLBAR_TOC: {
				// テキストビュワー専用
				onSelectMenuDialog(DEF.MENU_SELCHAPTER);
				break;
			}
			case DEF.TOOLBAR_FAVORITE: {
				onSelectMenuDialog(DEF.MENU_SELBOOKMARK);
				break;
			}
			case DEF.TOOLBAR_ADD_FAVORITE: {
				onSelectMenuDialog(DEF.MENU_ADDBOOKMARK);
				break;
			}
			case DEF.TOOLBAR_SEARCH: {
				// テキストビュワー専用
				onSelectMenuDialog(DEF.MENU_SEARCHTEXT);
				break;
			}
			case DEF.TOOLBAR_SHARE: {
				// イメージビュワー専用
				break;
			}
			case DEF.TOOLBAR_SHARE_LEFT_PAGE: {
				// イメージビュワー専用
				break;
			}
			case DEF.TOOLBAR_SHARE_RIGHT_PAGE: {
				// イメージビュワー専用
				break;
			}
			case DEF.TOOLBAR_ROTATE: {
				onSelectMenuDialog(DEF.MENU_ROTATE);
				break;
			}
			case DEF.TOOLBAR_ROTATE_IMAGE: {
				// イメージビュワー専用
				break;
			}
			case DEF.TOOLBAR_SELECT_THUMB: {
				// イメージビュワー専用
				break;
			}
			case DEF.TOOLBAR_TRIM_THUMB: {
				// イメージビュワー専用
				break;
			}
			case DEF.TOOLBAR_CONTROL: {
				onSelectMenuDialog(DEF.MENU_TXTCONF);
				break;
			}
			case DEF.TOOLBAR_MENU: {
				// ページ番号入力が開いていたら閉じる
				if (PageSelectDialog.mIsOpened == true) {
					mPageDlg.dismiss();
				}
				// サムネイルページ選択が開いていたら閉じる
				//if (PageThumbnail.mIsOpened == true) {
				//	mThumbDlg.dismiss();
				//}

				openMenu();
				break;
			}
			case DEF.TOOLBAR_CONFIG: {
				// ページ番号入力が開いていたら閉じる
				if (PageSelectDialog.mIsOpened == true) {
					mPageDlg.dismiss();
				}
				// サムネイルページ選択が開いていたら閉じる
				//if (PageThumbnail.mIsOpened == true) {
				//	mThumbDlg.dismiss();
				//}

				onSelectMenuDialog(DEF.MENU_SETTING);
				break;
			}
			case DEF.TOOLBAR_EDIT_TOOLBAR: {
				onSelectMenuDialog(DEF.MENU_EDIT_TOOLBAR);
				break;
			}
			case DEF.TOOLBAR_PROFILE1:
			case DEF.TOOLBAR_PROFILE2:
			case DEF.TOOLBAR_PROFILE3:
			case DEF.TOOLBAR_PROFILE4:
			case DEF.TOOLBAR_PROFILE5:
			case DEF.TOOLBAR_PROFILE6:
			case DEF.TOOLBAR_PROFILE7:
			case DEF.TOOLBAR_PROFILE8:
			case DEF.TOOLBAR_PROFILE9:
			case DEF.TOOLBAR_PROFILE10:
				// 何もしない
				break;
		}
	}

	// 他アクティビティからの復帰通知
	protected void onActivityResult(int requestCode, int resultCode, Intent data) {
		if (requestCode == DEF.REQUEST_SETTING) {
			// ダブルタップ検出のリスナーを有効にする(これを入れないとタップ操作ができなくなる)
			mDetector.setOnDoubleTapListener(this);

			// 設定の読込
			SharedPreferences sharedPreferences = PreferenceManager.getDefaultSharedPreferences(this);

			ReadSetting(sharedPreferences);

			// 慣性スクロールの停止
			mTouchThrough = mTextView.scrollStop();

			mTextView.lockDraw();
			synchronized (mTextView) {
				mTextView.setTextScale(mScaleMode, mPinchScale);
				mTextView.TextScaling();
			}
			this.updateOverSize();
			mTextView.update(true);

			reloadText();
		}
		else if (requestCode == DEF.REQUEST_FILE) {
			setTextPageData();
		}
	}

	// テキストを再読み込み
	private void reloadText() {
		if ((mImmEnable || mImmForce) && mSdkVersion >= 19) {
			int uiOptions = getWindow().getDecorView().getSystemUiVisibility();
			uiOptions |= View.SYSTEM_UI_FLAG_HIDE_NAVIGATION;
			uiOptions |= View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY;
			getWindow().getDecorView().setSystemUiVisibility(uiOptions);
		}

		// 現在ページ
		//mCurrentPage = mTextView.getPage();
		mCurrentPage = (int)(mCurrentPageRate * mTextMgr.length());

		mTextView.setTextBuffer(null, null, null);
		mTextView.setDispMode(mDispMode);
		mGuideView.setGuideMode(mDispMode == DEF.DISPMODE_TX_DUAL, mBottomFile, true, mPageSelect, false, mDisablePageButton);
		setConfig();
		mTextView.setColor(mTextColor, mBackColor, mGradColor, mGradation, mSrchColor);
		mTextView.updateScreenSize();
		mTextView.setMarker(null);

		// 色とサイズを指定
		mGuideView.setColor(mTopColor1, mTopColor2, mMgnColor);
		mGuideView.setGuideSize(mClickArea, mTapPattern, mTapRate, mChgPage, mOldMenu);

		mReadRunning = true;
		mTextLoad = new TextLoad(mHandler, this);
		mTextThread = new Thread(mTextLoad);
		mTextThread.start();
	}

	// 設定の読み込み
	private void ReadSetting(SharedPreferences sharedPreferences) {
		// 設定値取得
		mViewPoint = SetImageText.getViewPt(sharedPreferences);

		mScroll = DEF.calcScroll(SetImageTextDetailActivity.getScroll(sharedPreferences));
		mClickArea = DEF.calcClickAreaPix(SetImageTextDetailActivity.getClickArea(sharedPreferences), mDensity);
		mPageRange = DEF.calcPageRangePix(SetImageTextDetailActivity.getPageRange(sharedPreferences), mDensity);
		mMoveRange = DEF.calcTapRangePix(SetImageTextDetailActivity.getTapRange(sharedPreferences), mDensity);

		mEffectTime = DEF.calcEffectTime(SetImageTextDetailActivity.getEffectTime(sharedPreferences));
		mPageSelect = SetImageText.getTxPageSelect(sharedPreferences);

		mCenter = SetImageTextDetailActivity.getCenter(sharedPreferences);
		mShadow = SetImageTextDetailActivity.getGradation(sharedPreferences);
		mMargin = SetImageTextDetailActivity.getMargin(sharedPreferences);
		if (mSdkVersion >= 19) {
			// KitKat以降のみ設定読み込み
			mImmEnable = SetImageTextDetailActivity.getImmEnable(sharedPreferences);
			mImmForce = SetCommonActivity.getForceHideNavigationBar(sharedPreferences);
		}
		else {
			mImmEnable = false;
			mImmForce = false;
		}
		mOldMenu = SetImageTextDetailActivity.getOldMenu(sharedPreferences);
		mBottomFile = SetImageTextDetailActivity.getBottomFile(sharedPreferences);
		mPinchEnable = SetImageTextDetailActivity.getPinchEnable(sharedPreferences);

		mVolScrl = DEF.calcScrlSpeedPix(SetImageTextDetailActivity.getVolScrl(sharedPreferences), mDensity);
		mTapScrl = SetImageText.getTapScrl(sharedPreferences);
		mScrlRngW = DEF.calcScrlRange(SetTextActivity.getScrlRngW(sharedPreferences));
		mScrlRngH = DEF.calcScrlRange(SetTextActivity.getScrlRngH(sharedPreferences));

		mNoiseScrl = DEF.calcScrlSpeedPix(SetNoiseActivity.getNoiseScrl(sharedPreferences), mDensity);
		mNoiseUnder = DEF.calcNoiseLevel(SetNoiseActivity.getNoiseUnder(sharedPreferences));
		mNoiseOver = DEF.calcNoiseLevel(SetNoiseActivity.getNoiseOver(sharedPreferences));
		mNoiseLevel = SetNoiseActivity.getNoiseLevel(sharedPreferences);
		mNoiseDec = SetNoiseActivity.getNoiseDec(sharedPreferences);
		mNoiseSwitch.setConfig(mNoiseUnder, mNoiseOver, mNoiseDec);

		mMgnColor = SetImageTextColorActivity.getTxtMgnColor(sharedPreferences);
		mCenColor = SetImageTextColorActivity.getTxtCntColor(sharedPreferences);
		// mTopColor = 0x60000000 |
		// ((mMgnColor & 0x00010000) != 0 ? 0x00700000 : 0) |
		// ((mMgnColor & 0x00000100) != 0 ? 0x00007000 : 0) |
		// ((mMgnColor & 0x00000001) != 0 ? 0x00000070 : 0);
		mTopColor1 = SetImageTextColorActivity.getTxtGuiColor(sharedPreferences);
		mTopColor2 = 0x40000000 | (mTopColor1 & 0x00FFFFFF);

		mChgPage = SetImageText.getChgPage(sharedPreferences);
		mChgPageKey = SetImageText.getChgPageKey(sharedPreferences);
		mChgFlick = SetImageText.getChgFlick(sharedPreferences);
		mLastMsg = SetImageText.getLastPage(sharedPreferences);
		// mSavePage = false;// SetImageText.getSavePage(sharedPreferences);
		mVibFlag = SetImageText.getVibFlag(sharedPreferences);
		mFlickPage = SetImageText.getFlickPage(sharedPreferences);
		mFlickEdge = SetImageText.getFlickEdge(sharedPreferences);
		mMomentMode = SetImageTextDetailActivity.getMomentMode(sharedPreferences);

		mPrevRev = SetImageText.getPrevRev(sharedPreferences); // ページ戻り時の左右位置反転
		mTapPattern = SetImageText.getTapPattern(sharedPreferences);	// タップパターン
		mTapRate = SetImageText.getTapRate(sharedPreferences); 			// タップの比率

		mVolKeyMode = SetImageText.getVolKey(sharedPreferences); // 音量キー操作
		mRotateBtn = DEF.RotateBtnList[SetCommonActivity.getRotateBtn(sharedPreferences)];

		mConfirmBack = SetImageText.getConfirmBack(sharedPreferences);	// 戻るキーで確認メッセージ
		mReturnListView = SetImageText.getReturnListView(sharedPreferences); // 画面が裏に入った場合にリスト一覧へ戻る

		mPaperSel = SetTextActivity.getPaper(sharedPreferences); // 用紙サイズ
		if (mPaperSel == DEF.PAPERSEL_SCREEN) {
			if (mTextView != null) {
				int cx;
				int cy;
				if (mSdkVersion >= 19 && (mImmEnable || mImmForce)) {
					// ウィンドウマネージャのインスタンス取得
					WindowManager wm = (WindowManager)getSystemService(WINDOW_SERVICE);
					// ディスプレイのインスタンス生成
					Display disp = wm.getDefaultDisplay();
					// ナビゲーション以外
					Point dispSize = new Point();
					disp.getSize(dispSize);
					// ハードウェアサイズ
					Point hardSize = new Point();
					disp.getRealSize(hardSize);
					//
					cx = mTextView.getWidth();
					cy = hardSize.y - dispSize.y + mTextView.getHeight();
				}
				else {
					cx = mTextView.getWidth();
					cy = mTextView.getHeight();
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
		}
		else {
			mTextWidth = DEF.PAPERSIZE[mPaperSel][0];
			mTextHeight = DEF.PAPERSIZE[mPaperSel][1];
		}
		mHeadSizeOrg = SetTextActivity.getFontTop(sharedPreferences);	// 見出し
		mBodySizeOrg = SetTextActivity.getFontBody(sharedPreferences);	// 本文
		mRubiSizeOrg = SetTextActivity.getFontRubi(sharedPreferences);	// ルビ
		mInfoSizeOrg = SetTextActivity.getFontInfo(sharedPreferences);	// ページ情報など

		mHeadSize = DEF.calcFontPix(mHeadSizeOrg, mDensity);	// 見出し
		mBodySize = DEF.calcFontPix(mBodySizeOrg, mDensity);	// 本文
		mRubiSize = DEF.calcFontPix(mRubiSizeOrg, mDensity);	// ルビ
		mInfoSize = DEF.calcFontPix(mInfoSizeOrg, mDensity);	// ページ情報など
		mDisableTextInfo = SetTextActivity.getDisableTextInfo(sharedPreferences);
		if (mDisableTextInfo) {
			// ヘッダ/フッタを表示しない場合はフォントサイズを0に設定
			mInfoSize = 0;
		}

		mPicSize = SetTextActivity.getPicSize(sharedPreferences);	// 挿絵サイズ

		mSpaceW = SetTextActivity.getSpaceW(sharedPreferences);	// 行間
		mSpaceH = SetTextActivity.getSpaceH(sharedPreferences);	// 字間

		mMarginWOrg = SetTextActivity.getMarginW(sharedPreferences);	// 左右余白(設定値)
		mMarginHOrg = SetTextActivity.getMarginH(sharedPreferences);	// 上下余白(設定値)

		mMarginW = DEF.calcDispMargin(mMarginWOrg);				// 左右余白
		mMarginH = mInfoSize + DEF.calcDispMargin(mMarginHOrg);	// 上下余白

		mDispMode = SetTextActivity.getInitView(sharedPreferences); // 表示モード(DUAL/HALF/SERIAL)
		mViewRota = SetTextActivity.getViewRota(sharedPreferences);
		mRevtRota = SetCommonActivity.getReverseRotate(sharedPreferences);
		mScaleMode = SetTextActivity.getIniScale(sharedPreferences);
		mAscMode = SetTextActivity.getAscMode(sharedPreferences);
		mEpubAozoraRubyOff = SetEpubActivity.getEpubAozoraRubyOff(sharedPreferences);

		mNotice = SetTextActivity.getNotice(sharedPreferences);
		mForceNotice = SetCommonActivity.getForceHideStatusBar(sharedPreferences);
		mNoSleep = SetTextActivity.getNoSleep(sharedPreferences);
		mCMargin = SetTextActivity.getCenterMargin(sharedPreferences);
		mCShadow = SetTextActivity.getCenterShadow(sharedPreferences);
		mEffect = SetTextActivity.getEffect(sharedPreferences);

		mTextColor = SetImageTextColorActivity.getTvtColor(sharedPreferences);
		mBackColor = SetImageTextColorActivity.getTvbColor(sharedPreferences);
		mGradColor = SetImageTextColorActivity.getTvgColor(sharedPreferences);
		mGradation = SetImageTextColorActivity.getGradation(sharedPreferences);

		mSrchColor = SetImageTextColorActivity.getHitColor(sharedPreferences);

		mBkLight = SetTextActivity.getBkLight(sharedPreferences);

		mTimeDisp = SetImageActivity.getTimeDisp(sharedPreferences); // 時刻と充電表示有無
		mTimeFormat = SetImageActivity.getTimeFormat(sharedPreferences); // 時刻と充電表示書式
		mTimePos = SetImageActivity.getTimePos(sharedPreferences); // 時刻と充電表示位置
		mTimeSize = DEF.calcPnumSizePix(SetImageActivity.getTimeSize(sharedPreferences), mDensity); // 時刻と充電表示サイズ
		mTimeColor = SetImageActivity.getTimeColor(sharedPreferences); // 時刻と充電表示色
		mPinchScale = SetTextActivity.getPinScale(sharedPreferences);
		mPinchScaleSel = mPinchScale;

		if (mGuideView != null) {
			mGuideView.setTimeFormat(mTimeDisp, mTimeFormat, mTimePos, mTimeSize, mTimeColor);
		}

		DEF.setRotation(this, mViewRota);
		if (mViewRota == DEF.ROTATE_PSELAND) {
			// 疑似横画面
			mPseLand = true;
		}
		else {
			mPseLand = false;
		}

		String fontname = SetTextActivity.getFontName(sharedPreferences);
		if (fontname.length() > 0) {
			String path = DEF.getFontDirectory();
			mFontFile = path + fontname;
		}
		else {
			mFontFile = null;
		}

		// バックライト設定
		if (mBkLight <= 10) {
			// バックライト変更
			WindowManager.LayoutParams lp = getWindow().getAttributes();
			lp.screenBrightness = (float)mBkLight / 10;
			getWindow().setAttributes(lp);
		}

		mMemSize = DEF.calcMemSize(SetCacheActivity.getMemSize(sharedPreferences));
		mMemNext = DEF.calcMemPage(SetCacheActivity.getMemNext(sharedPreferences));
		mMemPrev = DEF.calcMemPage(SetCacheActivity.getMemPrev(sharedPreferences));
		mDisablePageButton = SetTextActivity.getDisablePageButton(sharedPreferences);
		mReduced = SetTextActivity.getReduced(sharedPreferences);
		mStatusAreaRange = (int)(getResources().getDisplayMetrics().density * SetImageTextDetailActivity.getStatusArea(sharedPreferences));
		mNavigationAreaRange = (int)(getResources().getDisplayMetrics().density * SetImageTextDetailActivity.getNavigationArea(sharedPreferences));
		mCornerTouchLimitEnable = SetTextActivity.getCornerTouchLimitEnable(sharedPreferences);
		mCornerTouchHLimit = SetTextActivity.getCornerTouchHLimit(sharedPreferences);
		mDisplayScale = (SetTextActivity.getImageDialogDisplayScaleEnable(sharedPreferences)) ? SetTextActivity.getImageDialogDisplayScale(sharedPreferences) + 50 : 100;
	}

	private void setConfig() {
		if (mTextView != null) {
			boolean result;
			result = mTextView.setConfig(mMgnColor, mCenColor, mTopColor1, mViewPoint, mMargin, mCenter, mShadow, mScrlRngW, mScrlRngH, mVolScrl, mPrevRev, mCMargin, mCShadow, mPseLand, mEffect, mEffectTime, mFontFile, mAscMode != TextManager.ASC_NORMAL, mPicSize, mReduced, mDisableTextInfo);
			if (!result) {
				Toast.makeText(this, "open font error:\"" + mFontFile + "\"", Toast.LENGTH_LONG).show();

			}
		}
	}

	private void startVibrate() {
		long nowTime = System.currentTimeMillis();

		if (mVibFlag) {
			if (nowTime > mPrevVibTime + TIME_VIB_TERM) {
				// 前回と間が空いているときだけ振動
				mVibrator.vibrate(TIME_VIB_RANGE);
				mPrevVibTime = nowTime;
			}
		}
	}

	private void changePage(int move) {
		if (move >= 0) {
			// 次ページ
			nextPage();
		}
		else {
			// 前ページ
			prevPage();
		}
		return;
	}

	private void setPage(boolean isBack) {
		mTextView.setPage(mCurrentPage, isBack, false);
	}

	private void nextPage() {
		if (mTextView.nextPage()) {
			startVibrate();
		}
		else {
			// 最終ページ
			if (mLastMsg == DEF.LASTMSG_DIALOG) {
				showCloseDialog(CloseDialog.LAYOUT_LAST);
			}
			else if (mLastMsg == DEF.LASTMSG_NEXT) {
				finishActivity(CloseDialog.CLICK_NEXTTOP, false, true);
			}
			else {
				finishActivity(false);
			}
		}
	}

	private void prevPage() {
		int logLevel = Logcat.LOG_LEVEL_WARN;
		Logcat.d(logLevel, "開始します.");
		// 前ページへ
		if (mTextView.prevPage()) {
			Logcat.d(logLevel, "前ページへ移動できました.");
			startVibrate();
		}
		else {
			Logcat.d(logLevel, "前ページへ移動できませんでした.");
			// 先頭ページ
			if (mLastMsg == DEF.LASTMSG_DIALOG) {
				showCloseDialog(CloseDialog.LAYOUT_TOP);
			}
			else if (mLastMsg == DEF.LASTMSG_NEXT) {
				finishActivity(CloseDialog.CLICK_PREVLAST, false, true);
			}
		}
	}

	private void startScroll(int move) {
		if (!mReadRunning && !mTextView.getScrolling()) {
			if (!mTextView.setViewPosScroll(move)) {
				// スクロールする余地がなければ次ページ
				changePage(move);
			}
			else {
				// スクロール開始
				mTextView.startScroll();
			}
		}
	}

	private void finishActivity(boolean resume) {
		finishActivity(CloseDialog.CLICK_CLOSE, resume, true);
	}

	private void finishActivity(int select, boolean resume, boolean mark) {
		// 続きから読み込みの設定
		if (!resume) {
			removeLastFile();
		}

		if (mark) {
			// しおりを保存する
			saveCurrentPage();
		}
		else {
			// しおりを起動時の状態に戻す
			restoreCurrentPage();
		}

		// 履歴保存
		saveHistory(false);
		mHistorySaved = true;

		// ZIPをオープンしていたら閉じる
		mImageMgr.closeFiles();

		// 解放
		mTextView.close();
		mTextMgr.release();
		Intent intent = new Intent();
		intent.putExtra("NextOpen", select);
		if (mFileType == FileData.FILETYPE_EPUB) {
			intent.putExtra("LastFile", mFileName);
		}
		else {
			intent.putExtra("LastFile", mTextName);
		}
		intent.putExtra("LastPath", mPath);
		setResult(RESULT_OK, intent);
		finish();
	}


	private void saveCurrentPage() {
		int logLevel = Logcat.LOG_LEVEL_WARN;
		Logcat.d(logLevel, "開始します.");
		mCurrentPage = mTextView.getPage();

		// 現在ページ情報を保存
		SharedPreferences sp = PreferenceManager.getDefaultSharedPreferences(this);
		Editor ed = sp.edit();
		int savePage = mCurrentPage;
		float savePageRate = (float)mCurrentPage / mTextMgr.length();
		if (mTextMgr.length() <= mCurrentPage + 1) {
			// 既読
		}
		else if (mDispMode == DEF.DISPMODE_TX_DUAL && mTextMgr.length() <= mCurrentPage + 2) {
			// 見開きの場合は1ページ前でも既読
			savePage = DEF.PAGENUMBER_READ;
			savePageRate = (float)DEF.PAGENUMBER_READ;
		}
		else if (savePage < 0) {
			// 範囲外は読み込みしない
			savePage = 0;
		}

		Intent intent = getIntent();
		intent.putExtra("Page", savePage);

		long maxpage = mTextMgr.length();
		Logcat.d(logLevel,"mUriTextPath=" + mUriTextPath + ", savePage=" + savePage);
		ed.putInt(DEF.createUrl(mUriTextPath, mUser, mPass) + "#maxpage", (int)maxpage);
		ed.putInt(DEF.createUrl(mUriTextPath, mUser, mPass), savePage);

		if (mTimestamp != 0L) {
			ed.putInt(DEF.createUrl(mUriTextPath, mUser, mPass) + "#date", (int) (mTimestamp / 1000));
		}
		ed.apply();

		// EPUB/青空文庫(圧縮ファイル内のテキスト)かつSMBサーバー上のファイルであれば、
		// 既読位置をサーバーへ反映する(ベストエフォート)。総ページ数は端末ごとのフォント・余白・
		// 画面サイズ設定で変わるため、絶対ページ番号(page/maxpage)はこの端末内でのみ意味を持つ
		// 参考値として送りつつ、実際に他端末での復元に使うのはpagerate(進捗率)。savePageは既読時に
		// DEF.PAGENUMBER_READ(-2)等のセンチネル値になり得るため、pagerateは(既読時は1.0とみなして)
		// 別途savePageRateから求める。
		boolean mReadPositionSyncSet = FileSelectActivity.getReadPositionSyncSet();
		if ((mFileType == FileData.FILETYPE_EPUB || mFileType == FileData.FILETYPE_TXT) && mServer != DEF.INDEX_LOCAL && mFileName != null && !mFileName.isEmpty() && maxpage > 0 && mReadPositionSyncSet) {
			float pushRate = (savePage == DEF.PAGENUMBER_READ) ? 1f : savePageRate;
			String syncHost = new ServerSelect(mSharedPreferences, mActivity).getHost(mServer);
			ReadPositionSyncClient.pushPosition(mSharedPreferences, syncHost, mPath, mFileName, mCurrentPage, (int) maxpage, -1, pushRate);
		}
	}

	// 起動時のページ情報に戻す
	private void restoreCurrentPage() {
		if (mImageMgr != null) {
			SharedPreferences sp = PreferenceManager.getDefaultSharedPreferences(this);
			Editor ed = sp.edit();
			if (mRestorePage == DEF.PAGENUMBER_UNREAD) {
				ed.remove(DEF.createUrl(mUriTextPath, mUser, mPass) + "#maxpage");
				ed.remove(DEF.createUrl(mUriTextPath, mUser, mPass));
				ed.remove(DEF.createUrl(mUriTextPath, mUser, mPass) + "#date");
			}
			else {
				ed.putInt(DEF.createUrl(mUriTextPath, mUser, mPass) + "#maxpage", mRestoreMaxPage);
				ed.putInt(DEF.createUrl(mUriTextPath, mUser, mPass), mRestorePage);

				if (mTimestamp != 0L) {
					ed.putInt(DEF.createUrl(mUriTextPath, mUser, mPass) + "#date", (int) (mTimestamp / 1000));
				}
			}
			ed.apply();
		}
	}

	// 起動時のページ情報に戻す
	private void saveHistory(boolean isSavePage) {
		if (!mReadBreak && mTextMgr != null && mTextView != null) {
			int type = (mFileName == null || mFileName.isEmpty()) ? RecordItem.TYPE_TEXT : RecordItem.TYPE_COMPTEXT;
			mCurrentPage = mTextView.getPage();
			mCurrentPageRate = (float)mCurrentPage / mTextMgr.length();
			long historyDate = new Date().getTime();
			boolean mHistorySyncSet = FileSelectActivity.getHistorySyncSet();
			// 閲覧履歴を残さないフォルダの本は、端末にもサーバーにも履歴を残さない(既読位置・栞は別処理)
			boolean noHistory = NoHistoryFolders.isExcluded(mSharedPreferences, new ServerSelect(mSharedPreferences, this).getHost(mServer), mLocalFileName, mTextName);
			if (!noHistory) {
			RecordList.add(RecordList.TYPE_HISTORY, type, mServer, mLocalFileName
					, mTextName, historyDate, null, 0, mCurrentPageRate, mCurrentPage, null);
			}

			// SMBサーバー上のファイルであれば、複数端末で共有できるよう履歴もサーバーへ同期する
			// (onAddBookmarkと同じ判定・同じpath/fileを使う)
			if (!noHistory && mServer != DEF.INDEX_LOCAL && mHistorySyncSet) {
				String host = new ServerSelect(mSharedPreferences, this).getHost(mServer);
				RecordItem syncItem = new RecordItem();
				syncItem.setType(type);
				syncItem.setServer(mServer);
				syncItem.setPath(mLocalFileName);
				syncItem.setFile(mTextName);
				syncItem.setDate(historyDate);
				syncItem.setImage("");
				syncItem.setChapter(0);
				syncItem.setPageRate(mCurrentPageRate);
				syncItem.setPage(mCurrentPage);
				syncItem.setDispName(null);
				HistorySyncClient.pushUpsert(mActivity, syncItem, host, mSharedPreferences);
			}

			// タスク切り替え時しおりを保存
			if (isSavePage) {
				saveCurrentPage();
			}
		}
	}

	private void saveLastFile() {
		Editor ed = mSharedPreferences.edit();
		ed.putInt("LastServer", mServer);
		ed.putString("LastPath", mPath);
		ed.putString("LastUser", mUser);
		ed.putString("LastPass", mPass);
		ed.putString("LastFile", mFileName);
		ed.putString("LastText", mTextName);
		ed.putInt("LastOpen", DEF.LASTOPEN_TEXT);
		ed.apply();
	}

	private void removeLastFile() {
		Editor ed = mSharedPreferences.edit();
		ed.putInt("LastOpen", DEF.LASTOPEN_NONE);
		ed.apply();
	}

	@Override
	public void onAddBookmark(String name) {
		// ブックマーク追加
		int type = (mFileName == null || mFileName.isEmpty()) ? RecordItem.TYPE_TEXT : RecordItem.TYPE_COMPTEXT;
		mCurrentPageRate = (float)mCurrentPage / mTextMgr.length();
		long bookmarkDate = new Date().getTime();
		boolean mBookmarkSyncSet = FileSelectActivity.getBookmarkSyncSet();
		RecordList.add(RecordList.TYPE_BOOKMARK, type, mServer, mLocalFileName
				, mTextName, bookmarkDate, null, 0, mCurrentPageRate, mCurrentPage, name);

		// SMBサーバー上のファイルであれば、複数端末で共有できるよう栞をサーバーへも同期する
		if (mServer != DEF.INDEX_LOCAL && mBookmarkSyncSet) {
			String host = new ServerSelect(mSharedPreferences, this).getHost(mServer);
			RecordItem syncItem = new RecordItem();
			syncItem.setType(type);
			syncItem.setServer(mServer);
			syncItem.setPath(mLocalFileName);
			syncItem.setFile(mTextName);
			syncItem.setDate(bookmarkDate);
			syncItem.setImage("");
			syncItem.setChapter(0);
			syncItem.setPageRate(mCurrentPageRate);
			syncItem.setPage(mCurrentPage);
			syncItem.setDispName(name);
			BookmarkSyncClient.pushUpsert(mActivity, syncItem, host, mSharedPreferences);
		}
	}

	private void showCloseDialog(int layout) {
		if (mCloseDialog != null) {
			return;
		}
		mCloseDialog = new CloseDialog(this, R.style.MyDialog);
		mCloseDialog.setTitleText(layout);
		mCloseDialog.setCloseListear(new CloseListenerInterface() {
			@Override
			public void onCloseSelect(int select, boolean resume, boolean mark) {
				if (select != CloseDialog.CLICK_CANCEL) {
					finishActivity(select, resume, mark);
				}
			}

			@Override
			public void onClose() {
				// 終了
				mCloseDialog = null;
			}
		});
		mCloseDialog.show();
	}

	public static void UpdateTouchPanelData() {
		if (mTextView != null) {
			mTextView.ViewTapSw(true);
		}
	}
}
