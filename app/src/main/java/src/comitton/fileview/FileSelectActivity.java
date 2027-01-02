package src.comitton.fileview;

import static android.provider.Settings.ACTION_MANAGE_APP_ALL_FILES_ACCESS_PERMISSION;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.Charset;
import java.security.MessageDigest;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;
import java.util.Date;
import java.text.NumberFormat;
import java.text.SimpleDateFormat;
import java.util.Enumeration;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import jp.dip.muracoro.comittonx.BuildConfig;
import jp.dip.muracoro.comittonx.R;
import src.comitton.common.Logcat;
import src.comitton.common.EpubWebViewSharedData;
import src.comitton.common.CustomKeySharedData;
import src.comitton.common.DialogSharedData;
import src.comitton.common.TappatternSharedData;
import src.comitton.config.PreferenceScannerHelper;
import src.comitton.config.SetBookShelfActivity;
import src.comitton.config.SetBookmarkSyncActivity;
import src.comitton.config.SetCacheActivity;
import src.comitton.config.SetCornerEndEpubWebViewActivity;
import src.comitton.config.SetCornerEndImageViewerActivity;
import src.comitton.config.SetCornerEndTextViewerActivity;
import src.comitton.config.SetCustomUrlSchemeActivity;
import src.comitton.config.SetEverythingActivity;
import src.comitton.config.SetHardwareEpubWebViewKeyActivity;
import src.comitton.config.SetHardwareFileListKeyActivity;
import src.comitton.config.SetHardwareSelectKeyActivity;
import src.comitton.config.SetImageDetailActivity;
import src.comitton.config.SetImageTextColorActivity;
import src.comitton.config.SetMarginCutActivity;
import src.comitton.config.SetNoiseActivity;
import src.comitton.config.SetSortActivity;
import src.comitton.config.SetTextActivity;
import src.comitton.config.SetImageTextDetailActivity;
import src.comitton.config.SetCommonActivity;
import src.comitton.config.SetThemeActivity;
import src.comitton.config.SetWebServerActivity;
import src.comitton.config.SetWebViewActivity;
import src.comitton.dialog.CustomNoneProgressDialog;
import src.comitton.dialog.WebShareIconDialog;
import src.comitton.expandview.ExpandActivity;
import src.comitton.fileaccess.SmbFileAccess;
import src.comitton.fileaccess.EverythingClient;
import src.comitton.fileaccess.BookmarkSyncClient;
import src.comitton.fileaccess.HistorySyncClient;
import src.comitton.fileaccess.LibrarySyncClient;
import src.comitton.fileaccess.ReadPositionSyncClient;
import src.comitton.fileview.view.list.ToolbarArea;
import src.comitton.helpview.HelpActivity;
import src.comitton.imageview.ImageManager;
import src.comitton.imageview.TouchPanelView;
import src.comitton.textview.TextActivity;
import src.comitton.textview.TextManager;
import src.comitton.textview.EpubWebViewActivity;
import src.comitton.common.DEF;
import src.comitton.cropimageview.CropImageActivity;
import src.comitton.fileaccess.FileAccess;
import src.comitton.common.ImageAccess;
import src.comitton.config.SetConfigActivity;
import src.comitton.config.SetEpubActivity;
import src.comitton.config.SetFileColorActivity;
import src.comitton.config.SetFileListActivity;
import src.comitton.config.SetImageActivity;
import src.comitton.config.SetImageText;
import src.comitton.config.SetRecorderActivity;
import src.comitton.fileview.data.FileData;
import src.comitton.fileview.data.RecordItem;
import src.comitton.fileview.data.LibraryEntry;
import src.comitton.dialog.BookmarkDialog;
import src.comitton.dialog.CloseDialog;
import src.comitton.dialog.DownloadDialog;
import src.comitton.dialog.EditServerDialog;
import src.comitton.dialog.Information;
import src.comitton.dialog.ListDialog;
import src.comitton.dialog.MarkerInputDialog;
import src.comitton.dialog.BookmarkDialog.BookmarkListenerInterface;
import src.comitton.dialog.ListDialog.ListSelectListener;
import src.comitton.dialog.TextInputDialog;
import src.comitton.dialog.CustomProgressDialog;
import src.comitton.fileaccess.FileAccessException;
import src.comitton.fileaccess.SafFileAccess;
import src.comitton.fileview.filelist.FileSelectList;
import src.comitton.fileview.filelist.RecordList;
import src.comitton.fileview.filelist.NoHistoryFolders;
import src.comitton.fileview.filelist.ServerSelect;
import src.comitton.fileview.filelist.LibraryCache;
import src.comitton.imageview.ImageActivity;
import src.comitton.common.ThumbnailLoader;
import src.comitton.fileview.view.list.FileListArea;
import src.comitton.fileview.view.list.ListNoticeListener;
import src.comitton.fileview.view.list.ListScreenView;
import src.comitton.fileview.view.list.RecordListArea;
import src.comitton.fileview.view.list.TitleArea;
import src.comitton.webview.WebViewActivity;
import src.comitton.config.SetServerMessageBlockActivity;
import src.comitton.WebSharing.WebServerService;

import static src.comitton.common.DEF.DEFAULT_TOOLBAR_SIZE;
import static src.comitton.dialog.ToolbarEditDialog.COMMAND_ID;
import static src.comitton.dialog.ToolbarEditDialog.DEFAULT_VALUES;

import android.Manifest;
import android.annotation.SuppressLint;
import com.google.android.material.tabs.TabLayout;
import com.google.android.material.tabs.TabLayoutMediator;
import com.google.gson.Gson;

import androidx.activity.result.ActivityResult;
import androidx.activity.result.ActivityResultCallback;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import android.app.Dialog;
import android.content.ComponentName;
import android.content.ContentResolver;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.SharedPreferences.Editor;
import android.content.pm.ActivityInfo;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.content.pm.PackageManager.NameNotFoundException;
import android.content.pm.ShortcutInfo;
import android.content.pm.ShortcutManager;
import android.content.res.Configuration;
import android.content.res.Resources;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Point;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.Icon;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Environment;
import android.os.Handler;
import android.os.Message;
import android.os.Parcelable;
import android.os.storage.StorageManager;

import androidx.appcompat.app.AppCompatDelegate;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentActivity;
import androidx.preference.PreferenceManager;
import androidx.activity.OnBackPressedCallback;

import android.text.InputType;
import android.util.Log;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.KeyEvent;
import android.view.LayoutInflater;
import android.view.MenuItem;
import android.view.MotionEvent;
import android.view.View;
import android.view.View.OnTouchListener;
import android.view.ViewGroup;
import android.view.WindowManager;
import android.view.OrientationEventListener;
import android.view.ViewTreeObserver;
import android.widget.Button;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.HorizontalScrollView;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;
import android.os.Looper;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.FragmentManager;
import androidx.viewpager2.adapter.FragmentStateAdapter;
import androidx.viewpager2.widget.ViewPager2;

import org.json.JSONArray;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;

@SuppressLint("DefaultLocale")
public class FileSelectActivity extends AppCompatActivity implements OnTouchListener, ListNoticeListener, BookmarkListenerInterface, Handler.Callback, SharedPreferences.OnSharedPreferenceChangeListener {
	private static final String TAG = "FileSelectActivity";

	private static final int OPERATE_NONREAD = 0;
	private static final int OPERATE_READ = 1;
	private static final int OPERATE_OPEN = 2;
	private static final int OPERATE_DEL = 3;
	private static final int OPERATE_DOWN = 4;
	private static final int OPERATE_EXPAND = 5;
	private static final int OPERATE_RENAME = 6;
	private static final int OPERATE_DELCACHE = 7;
	private static final int OPERATE_FIRST = 8;
	private static final int OPERATE_EPUB = 9;
	private static final int OPERATE_DELFILELISTCACHE = 10;
	private static final int OPERATE_REGENERATEFILECACHE = 11;
	private static final int OPERATE_NOHISTORY = 12;
	private static final int OPERATE_ARCHIVEPASSWORDCLEAR = 13;
	private static final int OPERATE_SETTHUMBASDIR = 100;
	private static final int OPERATE_SETTHUMBCROPPED = 101;

	private static final int BACKMODE_EXIT = 0;
	private static final int BACKMODE_PARENT = 1;
	private static final int BACKMODE_HISTORY = 2;

	private ListScreenView mListScreenView;

	private static float mDensity;

	private FileSelectList mFileList = null;
	private ImageManager mImageMgr = null;
	private TextManager mTextMgr;

	private boolean mIsLoading = false;
	private String mLoadListCursor;
	private int mLoadListTopIndex;
	private int mLoadListNextOpen;
	private boolean mLoadListAuto = false;
	private String mLoadListNextPath;
	private String mLoadListNextFile;
	private String mLoadListNextInFile;
	private int mLoadListNextType;
	private float mLoadListNextPageRate;
	private int mLoadListNextPage;

	// 書庫管理(TYPE_LIBRARY)タブの状態
	// トップレベル(作品一覧)で直前に表示した、フィルタ適用後の作品一覧(タップ時のインデックス解決に使う)
	private ArrayList<LibraryCache.LibraryWork> mLibraryFilteredWorks;
	// ドリルダウン中(巻一覧表示中)の作品。nullならトップレベル(作品一覧)表示
	private LibraryCache.LibraryWork mLibraryDrilldownWork;
	// ドリルダウン中に直前に表示した、ソート済みの巻一覧(タップ時のインデックス解決に使う)
	private ArrayList<LibraryEntry> mLibraryDrilldownVolumes;
	// タイトル絞り込みキーワード(空文字は絞り込み無し)
	private String mLibraryFilterText = "";
	// 作品にドリルダウンする直前の作品一覧のスクロール位置(先頭行・行内オフセット)。
	// 作品一覧に戻ったときに復元する。
	private int mLibraryListSavedRow = 0;
	private int mLibraryListSavedPos = 0;
	// onRequestUpdate()が直前にトップレベル一覧を実際に再構築した時点の
	// (LibraryCache.buildWorkList()の参照, mLibraryFilterText)。この2つが変化していなければ
	// 一覧の再構築・再レイアウトを省略できる(buildWorkList()はキャッシュ未変更時に同一参照を返す)。
	private ArrayList<LibraryCache.LibraryWork> mLibraryBuiltWorks;
	private String mLibraryBuiltFilterText;
	// 既読集計の非同期更新(startLibraryReadSummaryUpdate())が必要かどうか。
	// onSharedPreferenceChanged()でSharedPreferencesに何か書き込みがあった時だけ立て、
	// 一覧の再構築を伴わない(=作品一覧が変化していない)onRequestUpdate()で一度だけ消費する。
	// 「何か変わった可能性がある時だけ」に絞ることで、スワイプ開始のたびに飛んでくる
	// updateRecordList()の一括発行や、単にアプリを行き来しただけの復帰では、数秒かかる
	// 既読集計の再計算を起動しない(実機で無条件再計算の無駄が多いことを確認済み)。
	private boolean mLibraryReadStatusDirty = true;
	// 書庫管理タブから開いたファイルの「次/前ファイル」をアプリ全体の書庫一覧(作品を跨ぐ)に
	// 広げるための仮想ファイルリスト。null以外の間はsearchNextFile()がこちらを優先する。
	// 書庫管理タブ以外からの通常操作ではonItemClick()の先頭で毎回nullに戻す。
	private ArrayList<FileData> mLibraryVirtualFileList;

	// ダイアログ情報
	private Information mInformation;
	private ListDialog mListDialog;
	private MarkerInputDialog mMarkerInputDialog;
	private TextInputDialog mTextInputDialog;
	EditServerDialog mEditServerDialog;
	private static CustomProgressDialog mProgressDialog;
	private static CustomNoneProgressDialog mNoneProgressDialog;
	private static CustomNoneProgressDialog mNoneViewProgressDialog;
	private static FragmentManager supportFragmentManager;
	private static int old_progress;
	private static int progress;
	private static int numerator;
	private static int denominator;
	private static Handler mainHandler = new Handler(Looper.getMainLooper());
	private static boolean threadstartcheck = false;
	private static boolean threadstartcheck2 = false;
	private static boolean threadstartcheck3 = false;
	private static boolean threadstartcheck4 = false;

	// Everythingの検索結果でホストに一致する登録済みSMBサーバーが無かったことを示すRecordItem.server値
	private static final int EVERYTHING_NO_SERVER = -2;

	// ダイアログ表示中に選択項目を記憶しておくのに使用
	private FileData mFileData = null;
	private RecordItem mSelectRecord = null;
	private int mSelectPos;
	private final int[] mOperate = {-1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1};

	private String mURI = "";
	private String mPath = "";
	private static ServerSelect mServer;
	private int mSortMode;
	private int mFontTitle;
	private int mFontMain;
	private int mFontSub;
	private int mFontTile;
	private int mItemMargin;
	private int mBackMode;
	private int mStartServer;

	private int mDirColor;
	private int mBefColor;
	private int mNowColor;
	private int mAftColor;
	private int mRrbColor;
	private int mImgColor;
	private int mTxtColor;
	private int mInfColor;
	private int mBakColor;
	private int mMrkColor;
	private int mCurColor;
	private int mTitColor;
	private int mTibColor;
	private int mTldColor;
	private int mTlbColor;
	private int mBsfColor;
	private int mBseColor;
	private int mFifColor;
	private int mFibColor;
	private int mTabColor;

	private boolean mTapExpand; // タップで展開

	private static int mListRota;
	private int mRotateBtn;
	private boolean mListRotaChg;
	private static boolean mRevtRota;

	private boolean mHidden;
	private boolean mThumbSort;
	private boolean mParentMove;
	private boolean mClearTop;
	private boolean mShowExt;
	private boolean mSplitFilename;
	private int mMaxLines;
	private int mShowDelMenu;
	private int mShowRenMenu;
	private boolean mEpubViewer;
	private boolean mEpubThumb;
	private boolean mEpubWebView;
	private boolean mKeepSortShuffle;
	private boolean mKeepFilelistCursor;
	private boolean mUpdateReadingRate;

	private int mImageDispMode;
	private int mTextDispMode;
	private int mImageViewRota;
	private boolean mImageTopSingle;

	private boolean mResumeOpen;
	private boolean mResumeOpenNoMessage;
	private boolean mThumbnail;
	private boolean mUseThumbnailTap;
	private int mDuration = 800; // 長押し時間
	// private ThumbnailLoad mThumbnailLoad;
	private FileThumbnailLoader mThumbnailLoader;
	private Handler mHandler;
	private int mThumbSizeW;
	private int mThumbSizeH;
	private int mThumbNum;
	private int mThumbCrop;
	private int mThumbMargin;
	private short mListMode;
	private int mListThumbSizeH;

	private final boolean mToolbarShow = true;
	private boolean mToolbarLabel;
	private final boolean mSelectorShow = true;

	private int mToolbarSize;
	private short[] mListType;
	private String mMarker;
	private boolean mFilter;
	private boolean mApplyDir;
	private boolean mFileOnly;
	private boolean mFolderOnly;
	private boolean mSkipGetThumbnail;
	private int mTabSize;

	private static short mSortType;
	private int mHistCount;
	private boolean mLocalSave;
	private boolean mSambaSave;

	private static SharedPreferences mSharedPreferences;
	private static FileSelectActivity mActivity;

	private PathHistory mPathHistory;

	private long mExitBackTimer;

	private long mThumbID;
	private int mFileFirstIndex;
	private int mFileLastIndex;
	private static int mNowItem = -1;

	private View mEditDlg = null;
	private int mInitialize = 0;

	private StorageManager mStorageManager;

	private String[] mReadingMsg;
	private static boolean mChangeTextSize = false;

	private static final int REQUEST_CODE = 1;
	private static boolean mThumbnail_Skip = false;
	private static boolean mUpdateListViewSkip = false;
	private static boolean mHtmlFileDownloadSkip = false;

	private static Thread mMultiThread = null;
	private static Thread mMultiThread2 = null;
	private static Thread mMultiThread3 = null;
	private static Thread mMultiThread4 = null;
	private static Thread mMultiThread5 = null;
	private static Thread mMultiThread6 = null;
	private static Thread mMultiThread7 = null;
	private static Thread mMultiThread8 = null;

	private boolean mImmForce = false;
	private boolean mForceNotice = false;
	private final int mSdkVersion = android.os.Build.VERSION.SDK_INT;

	private boolean mAutoRepeatCheck = false;
	private boolean mProgressbarMode = false;

	private Bundle mSavedInstanceState = null;

	private static OrientationEventListener orientationEventListener = null;
	private static int deviceOrientation = -1;
	private final ExecutorService executor = Executors.newSingleThreadExecutor();
	private boolean mAozoraZipFile;
	private boolean mAozoraTextFile;
	private int currentOrientation;
	private boolean mThumbnailGrid;
	private boolean mSkipUpdateFileList;
	private boolean mOpenImageHtmlFile;
	private boolean mOpenImageTextFile;
	private boolean mBackgroundDownloadImageFile;
	private FrameLayout rootLayout;
	private FrameLayout autoLoadingOverlay = null;
	// 画面ロックのタイムアウト処理(timeoutRunnable)を登録
	private final Runnable timeoutRunnable = this::unlockScreenAndHideProgress;
	private static final int UI_LOCK_TIMEOUT_MS = 3000;
	private int extkeydata = 0;
	private static boolean mChangeTheme = false;
	private static String jsonEpubWebviewString;
	private static String jsonDialogString;
	private static String jsonTappatternString;
	private static String jsonCustomkeyString;
	// バックグラウンド処理用の単一スレッドプールを作成
	private final ExecutorService executorService = Executors.newSingleThreadExecutor();
	private String mHtmlfile;
	private String mHtmlname;
	private boolean mHtmlnameType;
	private int rawPathsLength;
	private int rawPathsCount;
	private int rawPathsCountTotal;
	private boolean msetImageHtmlTextfileResult;
	private boolean mTabMode;
	private boolean mTabRestore;
	private ViewPager2 viewPager;
	private ListScreenStateAdapter adapter;
	private HorizontalScrollView tabScrollView;
	private TextView leftArrow;
	private TextView rightArrow;
	private TabLayout tabLayout;
	private static final String ARG_POSITION = "arg_position";
	private int tabCounter = 1;
	private boolean isWebStyle;
	private boolean isTabAtBottom;
	private boolean mSmbAccessSwitch;
	private static final String TabButtonBackColor = "#E0E0E0";
	private static final String TabButtonDeleteColor = "#20ffffff";
	private boolean mCustomUrlSchemeOn = false;
	private boolean mCancelFileListDialog;
	public static HybridImageLoader loader;
	public static List<File> finalFiles;
	private boolean mResumeOff;
	private Intent mBackupIntent;
	private static boolean mSkipSortFilelist;
	private static boolean mEverythingBookmarkSyncSet;
	private static boolean mBookmarkSyncSet;
	private static boolean mReadPositionSyncSet;
	// 書庫管理の既読位置の取り込み: 返事を待っているホストの数と、ここまでの合計(通知を1回にまとめるため)
	private int mLibraryReadPosPending = 0;
	private int mLibraryReadPosUpdated = 0;
	private int mLibraryReadPosFailed = 0;
	private static boolean mHistorySyncSet;
	private static boolean mLibrarySyncSet;
	private static boolean mEverythingSet;
	private static boolean mResolvePageKey;
	private static boolean mLoadWithFallback;
	private static boolean mWebServerStart;
	private static boolean mWebServerEnable = false;
	private static boolean mWebServerIcon = false;
	private boolean isSelfRestarting = false;
	private static boolean mSearchSettingIcon;
	private Runnable mShowDialogRunnable;
	private boolean mIsViewerLaunched = false;
	private boolean mmEncryption = false;

	public static final int FILESORT_NONE = 0;
	public static final int FILESORT_NAME_UP = 1;
	public static final int FILESORT_NAME_DOWN = 2;

	public static void applyAppTheme(SharedPreferences sharedPreferences) {
		int themeValue = SetCommonActivity.getSelectTheme(sharedPreferences);
		switch (themeValue) {
			case 0:
			default:
				// ライトモード固定
				AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO);
				break;
			case 1:
				// ダークモード固定
				AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_YES);
				break;
			case 2:
				// システム連動
				AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM);
				break;
		}
	}

	private void lockScreenAndShowProgress() {
		getWindow().setFlags(
			WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE,
			WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE
		);
		// ユーザーに処理中(ロック中)であることを伝えるためのUIを動的に生成
		if (autoLoadingOverlay == null && rootLayout != null) {
			// 全画面を覆う半透明のグレー背景
			autoLoadingOverlay = new FrameLayout(this);
			autoLoadingOverlay.setLayoutParams(new FrameLayout.LayoutParams(
				FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.MATCH_PARENT));
			// 薄い黒
			autoLoadingOverlay.setBackgroundColor(0x40000000);
			// タブの表示でバッティングする可能性があるため念のためtry～catchで囲む
			try {
				// 中央のぐるぐる(インジケータ)
				ProgressBar progressBar = new ProgressBar(this);
				FrameLayout.LayoutParams progressParams = new FrameLayout.LayoutParams(
					FrameLayout.LayoutParams.WRAP_CONTENT, FrameLayout.LayoutParams.WRAP_CONTENT);
				progressParams.gravity = Gravity.CENTER;
				progressBar.setLayoutParams(progressParams);
				autoLoadingOverlay.addView(progressBar);
				// 最前面に追加して表示する
				rootLayout.addView(autoLoadingOverlay);
			}
			catch (Exception e) {
			}
		}
	}

	private void unlockScreenAndHideProgress() {
		getWindow().clearFlags(WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE);
		// 表示していたローディングUIをレイアウトから完全に消去
		if (autoLoadingOverlay != null && rootLayout != null) {
			rootLayout.removeView(autoLoadingOverlay);
			// メモリ解放
			autoLoadingOverlay = null;
		}
	}

	// 非同期通信が発生しない(即座に処理が終わる)場合の安全な解除用メソッド
	private void onOperationFinishedImmediate() {
		// 画面ロックのタイムアウト処理(timeoutRunnable)を取り除く
		mainHandler.removeCallbacks(timeoutRunnable);
		// 中央のぐるぐる(インジケータ)を消す
		unlockScreenAndHideProgress();
	}

	/** Called when the activity is first created. */
	@Override
	public void onCreate(Bundle savedInstanceState) {
		SharedPreferences sharedPreferences = PreferenceManager.getDefaultSharedPreferences(this);
		applyAppTheme(sharedPreferences);
		super.onCreate(savedInstanceState);

		if (savedInstanceState != null) {
            savedInstanceState.remove("android:support:fragments");
        }

		int logLevel = Logcat.LOG_LEVEL_WARN;
		Logcat.v(logLevel, "開始します");
		// レジューム起動を保存
		mSavedInstanceState = savedInstanceState;
		if (mSavedInstanceState != null) {
			// 既にレジューム起動用のデータがあればSharedPreferencesのレジューム内容を破棄する
			mSharedPreferences = PreferenceManager.getDefaultSharedPreferences(this);
			Editor ed = mSharedPreferences.edit();
			ed.remove("ResumePath");
			ed.remove("ResumeServer");
			ed.remove("ResumeServerSelect");
			ed.remove("Resume");
			ed.apply();
		}
		// 再起動のフラグをクリア
		isSelfRestarting = false;
		// Intentに保存されたデータを取り出す
		Intent intent = getIntent();
		// Intentからメインを起動(onCreate)
		MainProcess(intent, true);
	}

	// ビューアから戻って次の巻を開き直すあいだ、一覧画面が一瞬見えないように黒い幕をかぶせる。
	// 次のビューアが開いてこの画面が止まるとき(onStop)、開けなかったとき、一定時間後に外す。
	private View mNextOpenCover;

	private void showNextOpenCover() {
		if (mNextOpenCover != null) {
			return;
		}
		try {
			View cover = new View(this);
			cover.setBackgroundColor(Color.BLACK);
			cover.setClickable(true);
			addContentView(cover, new ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
			mNextOpenCover = cover;
			cover.postDelayed(() -> hideNextOpenCover(), 5000);
		}
		catch (Exception e) {
			Logcat.e(Logcat.LOG_LEVEL_WARN, "Failed to show cover: " + e.getMessage(), e);
		}
	}

	private void hideNextOpenCover() {
		final View cover = mNextOpenCover;
		if (cover == null) {
			return;
		}
		mNextOpenCover = null;
		new Handler(Looper.getMainLooper()).post(() -> {
			try {
				if (cover.getParent() instanceof ViewGroup) {
					((ViewGroup) cover.getParent()).removeView(cover);
				}
			}
			catch (Exception e) {
			}
		});
	}

	@Override
	protected void onStop() {
		super.onStop();
		hideNextOpenCover();
	}

	@Override
	protected void onPause() {
		super.onPause();
		SetOrientationEventListenerDisable(mSharedPreferences);
		// onNewIntentが呼び出されることを想定してここで記録する
		Editor ed = mSharedPreferences.edit();
		ed.putString("ResumePath", mPath);
		ed.putString("ResumeServer", mServer.getCode());
		ed.putInt("ResumeServerSelect", mServer.getSelect());
		ed.putBoolean("Resume", true);
		ed.apply();
		if (mTabMode && mTabRestore) {
			// アプリがバックグラウンドに回る際に保存
			saveTabsToPreferences();
		}
	}

	@Override
	protected void onResume() {
		super.onResume();

		applyAppTheme(mSharedPreferences);
		SetOrientationEventListenerEnable(mSharedPreferences);
		// 書庫管理タブの既読集計(onSharedPreferenceChanged参照)用。読書は別Activity
		// (ImageActivity等)で行われ、既読位置はこちらがonPauseで裏に回っている間に書き込まれるため、
		// onPauseでは登録解除せずonDestroyまで登録し続ける(重複登録は同一リスナーなら無害)。
		mSharedPreferences.registerOnSharedPreferenceChangeListener(this);
	}

	@Override
	public void onWindowFocusChanged(boolean hasFocus) {
		super.onWindowFocusChanged(hasFocus);
		if (hasFocus) {
			if (Build.VERSION.SDK_INT >= 36) {
				if (mainHandler != null) {
					// 画面ロックのタイムアウト処理(timeoutRunnable)を取り除く
					mainHandler.removeCallbacks(timeoutRunnable);
				}
				// 中央のぐるぐる(インジケータ)を消す
				unlockScreenAndHideProgress();
			}
		}
	}

	@Override
	public void onSaveInstanceState(Bundle savedInstanceState) {
		// onCreateが呼び出される場合はこちら側の保存データが使われる
		savedInstanceState.putString("Path", mPath);
		savedInstanceState.putString("Server", mServer.getCode());
		savedInstanceState.putInt("ServerSelect", mServer.getSelect());
		super.onSaveInstanceState(savedInstanceState);
		if (mTabMode) {
			if (adapter != null && viewPager != null) {
				// adapterからデータを取得してArrayListとして保存
				savedInstanceState.putStringArrayList("tab_titles", new ArrayList<>(adapter.tabTitles));
				savedInstanceState.putStringArrayList("tab_uris", new ArrayList<>(adapter.tabUris));
				savedInstanceState.putStringArrayList("tab_paths", new ArrayList<>(adapter.tabPaths));
				// Longのリストを保存するため変換
				long[] serverSelects = new long[adapter.tabServerSelect.size()];
				for (int i = 0; i < adapter.tabServerSelect.size(); i++) {
					serverSelects[i] = adapter.tabServerSelect.get(i);
				}
				savedInstanceState.putLongArray("tab_server_selects", serverSelects);
				// 現在選択中のタブ位置とカウンターを保存
				savedInstanceState.putInt("current_tab_position", viewPager.getCurrentItem());
				savedInstanceState.putInt("tab_counter", tabCounter);
			}
		}
	}

	// アプリがバックグラウンドに入ってからホーム画面から起動したりタスクキルしてActivityが破棄されなかった場合はonNewIntentが呼び出される
	@Override
	protected void onNewIntent(Intent intent) {
		super.onNewIntent(intent);
		int logLevel = Logcat.LOG_LEVEL_WARN;
		Logcat.v(logLevel, "開始します");
		if (CheckCustomUrlScheme(intent)) {
			// カスタムURLスキームが設定されていれば
			// レジューム起動をクリア(念のためクリアしておく)
			mSavedInstanceState = null;
			// Intentからメインを起動(onNewIntent)
			MainProcess(intent, false);
		}
		else {
			// ショートカットの内容が入る
			String path = intent.getStringExtra("Path");
			String server = intent.getStringExtra("Server");
			int serverSelect = intent.getIntExtra("ServerSelect", -2);
			// レジュームから復帰かどうかを調べる
			if (mSharedPreferences.getBoolean("Resume", false)) {
				Logcat.v(logLevel, "レジュームから復帰");
				// レジュームから復帰(SharedPreferences)
				path = mSharedPreferences.getString("ResumePath", "");
				server = mSharedPreferences.getString("ResumeServer", "");
				serverSelect = mSharedPreferences.getInt("ResumeServerSelect", -2);
				// 取り出したら用済みなのでのレジューム内容を破棄する
				Editor ed = mSharedPreferences.edit();
				ed.remove("ResumePath");
				ed.remove("ResumeServer");
				ed.remove("ResumeServerSelect");
				ed.remove("Resume");
				ed.apply();
			}
			Logcat.d(logLevel, "path=" + path + ", server=" + server + ", serverSelect=" + serverSelect);

			if (path == null || !path.isEmpty()) {
				mPath = path;
			}

			// サーバーパス
			if (serverSelect != -2) {
				// サーバー選択が有効だった場合
				if (mServer.select(serverSelect)) {
					mURI = mServer.getURI();
					setServerPortPassiveMode(mServer);
				}
			}
			else if (server != null && !server.isEmpty()) {
				// サーバー名が設定されていれば
				if (mServer.select(server)) {
					// サーバー名が有効だった場合
					mURI = mServer.getURI();
					setServerPortPassiveMode(mServer);
				}
				else {
					// サーバー名が無効だった場合はファイルパスをnullにする
					mPath = null;
					Resources res = getResources();
					Toast.makeText(this, res.getString(R.string.svNotFound), Toast.LENGTH_LONG).show();
				}
			}

			if (mPath == null || mPath.isEmpty()) {
				// ファイルパスがnull又は空白だった場合はローカルパスにする
				mServer.select(DEF.INDEX_LOCAL);
				mPath = mServer.getPath();
				mURI = mServer.getURI();
				setServerPortPassiveMode(mServer);
			}
		}
	}

	// メインの起動
	// onCreateのコードを切り離してonNewIntentからも呼び出せるようにした
	// 第二パラメータでonCreateとonNewIntentの呼び出しを識別してレジュームデータを選択する
	private void MainProcess(Intent intent, boolean initmode) {
		int logLevel = Logcat.LOG_LEVEL_WARN;
		Logcat.v(logLevel, "開始します");
		// 設定の読込
		mSharedPreferences = PreferenceManager.getDefaultSharedPreferences(this);
		Editor ed = mSharedPreferences.edit();

		mActivity = this;
		mDensity = getResources().getDisplayMetrics().scaledDensity;
		mInformation = new Information(this);

		// カメラボタンで縦横切替した場合
		if (mSavedInstanceState != null) {
			mListRotaChg = mSavedInstanceState.getBoolean("Rotate");
		}

		// 設定の読込
		mSharedPreferences = PreferenceManager.getDefaultSharedPreferences(this);
		SetCommonActivity.loadSettings(mSharedPreferences);
		readConfig();

		if (mForceNotice) {
			// 通知領域非表示
			getWindow().addFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN);
		}
		if (mImmForce && mSdkVersion >= 19) {
			int uiOptions = getWindow().getDecorView().getSystemUiVisibility();
			uiOptions |= View.SYSTEM_UI_FLAG_HIDE_NAVIGATION;
			uiOptions |= View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY;
			getWindow().getDecorView().setSystemUiVisibility(uiOptions);
		}

		SetOrientationEventListener(mActivity, mSharedPreferences);

		// Android16の勝手に終了を防ぐための"おまじない"
		if (Build.VERSION.SDK_INT >= 36) {
			// Android 16以降
			getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
	
				@Override
				public void handleOnBackPressed() {
					if (extkeydata != 0 && extkeydata != DEF.TAP_FILELIST_BACK) {
						// ハードウェアキーの設定が有効で戻るキーの設定以外の場合は通常の処理を実行
						SetHardwareKey(KeyEvent.KEYCODE_BACK, extkeydata);
						// 念のためクリア
						extkeydata = 0;
						return;
					}
					if (isLibraryDrilldownShown()) {
						// 書庫管理の巻一覧では、作品一覧に戻る
						leaveLibraryDrilldown();
						return;
					}
					// ※戻るキーの処理が連続で処理されないように画面をロックする
					// 中央のぐるぐる(インジケータ)を表示(画面のロック処理)
					lockScreenAndShowProgress();
					// 直前の画面ロックのタイムアウト処理(timeoutRunnable)を取り除く
					mainHandler.removeCallbacks(timeoutRunnable);
					// メインスレッドで画面ロックのタイムアウト処理(timeoutRunnable)を実行
					mainHandler.postDelayed(timeoutRunnable, UI_LOCK_TIMEOUT_MS);
					// 画面が切り替わる/戻る前に、現在動いているサムネイルローダーを即座に中断・破棄する
					if (mThumbnailLoader != null) {
						mThumbnailLoader.breakThread();
						mThumbnailLoader = null;
					}

					// 重いディレクトリ移動や画面遷移の処理をメインスレッドから外し、描画(インジケーター表示)が1フレーム挟まるようにポストして実行する
					mainHandler.post(new Runnable() {
						@Override
						public void run() {
							try {
								int listtype = mListScreenView.getListType();
								if(listtype != RecordList.TYPE_FILELIST){
									// サムネイルを読み込ませる
									loadThumbnail(true);
									switchFileList(); // ファイルリストをアクティブ化
									return;
								}

								// ジェスチャーナビゲーションのBack操作中に長押し判定が発生していた場合にキャンセルする
								if (mTouchArea == ListScreenView.AREATYPE_FILELIST) {
									mListScreenView.mFileListArea.cancelOperation();
								} else if (mTouchArea == ListScreenView.AREATYPE_DIRLIST) {
									mListScreenView.mDirListArea.cancelOperation();
								} else if (mTouchArea == ListScreenView.AREATYPE_SERVERLIST) {
									mListScreenView.mServerListArea.cancelOperation();
								} else if (mTouchArea == ListScreenView.AREATYPE_FAVOLIST) {
									mListScreenView.mFavoListArea.cancelOperation();
								} else if (mTouchArea == ListScreenView.AREATYPE_HISTLIST) {
									mListScreenView.mHistListArea.cancelOperation();
								}

								if (mBackMode == BACKMODE_EXIT) {
									checkExitTimer();
									onOperationFinishedImmediate();
								}
								else if (mBackMode == BACKMODE_PARENT) {
									// 親ディレクトリに移動
									if (mPath.equals("/")) {
										checkExitTimer();
										onOperationFinishedImmediate();
										return;
									}
									moveParentDir();
									mExitBackTimer = 0;
									switchFileList(); // ファイルリストをアクティブ化
								}
								else if (mBackMode == BACKMODE_HISTORY) {
									HistoryData data = mPathHistory.pop();
									String uri;
									if (data == null) {
										// 最初のディレクトリ
										checkExitTimer();
										onOperationFinishedImmediate();
										return;
									}
									else if (data.mCode == null || data.mCode.length() <= 0) {
										mServer.select(DEF.INDEX_LOCAL);
										uri = "";
										setServerPortPassiveMode(mServer);
									}
									else {
										if (!mServer.select(data.mCode)) {
											mExitBackTimer = 0;
											onOperationFinishedImmediate();
											return;
										}
										uri = mServer.getURI();
										setServerPortPassiveMode(mServer);
									}
									moveFileSelect(uri, data.mPath, data.mTopIndex, false);
									mExitBackTimer = 0;
									switchFileList(); // ファイルリストをアクティブ化
								}
							} finally {
								// 必要に応じて処理完了後にプログレス解除などを呼ぶ
							}
						}
					});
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

		// 回転時など保存しておいた情報
		mServer = new ServerSelect(mSharedPreferences, this);
		mServer.select(DEF.INDEX_LOCAL);
		setServerPortPassiveMode(mServer);
		RecordList.setContext(this);

		try {
			String action = intent.getAction();
			String type = intent.getType();
			Bundle extras = intent.getExtras();
			ComponentName component = intent.getComponent();
			Uri contentUri = null;
			Logcat.d(logLevel, "Intent解析中. action=" + action + ", type=" + type + ", extras=" + extras + ", component=" + component);

			if (Intent.ACTION_SEND.equals(action) || Intent.ACTION_VIEW.equals(action)) {
				// 他のアプリから呼び出された場合

				if (Intent.ACTION_SEND.equals(action)) {
					Logcat.d(logLevel, "Intent.ACTION_SEND");
					contentUri = (Uri) intent.getExtras().get(Intent.EXTRA_STREAM);
					if (contentUri != null) {
						Logcat.d(logLevel, "contentUri=" + contentUri.getPath());
					}
				} else if (Intent.ACTION_VIEW.equals(action)) {
					Logcat.d(logLevel, "Intent.ACTION_VIEW");
					contentUri = intent.getData();
					if (contentUri != null) {
						Logcat.d(logLevel, "contentUri=" + contentUri.getPath());
					}
				}

				// 起動処理終了を保存
				if (mInitialize != 0) {
					ed.putInt(DEF.KEY_INITIALIZE, 0);
					ed.apply();
					mInitialize = 0;
				}

				if (contentUri != null) {
					String path = contentUri.getPath();
					intent.putExtra("Uri", mURI);
					intent.putExtra("Path", mPath);
					mServer = new ServerSelect(mSharedPreferences, this);
					mServer.select(DEF.INDEX_LOCAL);
					mURI = mServer.getURI();
					mPath = path.substring(0, path.lastIndexOf('/') + 1);
					setServerPortPassiveMode(mServer);
					FileData fileData = new FileData(mActivity, path.substring(path.lastIndexOf('/') + 1));
					Logcat.d(logLevel, "Intent解析中. mPath=" + mPath + ", name=" + fileData.getName());

					openFile(fileData, "");
				}
			}

		} catch (Exception e) {
			Logcat.e(logLevel, "Intent解析中にエラーが発生しました.", e);
		}

		PackageManager packageManager = this.getPackageManager();
		String verName = null;
		PackageInfo packageInfo;
		try {
			packageInfo = packageManager.getPackageInfo(this.getPackageName(), PackageManager.GET_ACTIVITIES);
			verName = packageInfo.versionName;
		} catch (NameNotFoundException e) {
			// 取得不可エラー
		}

		String hostname = null;
		String targetpath = null;
		String serverselect = null;
		String accesskey = null;
		String readkey = null;
		Logcat.d(logLevel, "カスタムURLスキームのチェック.");
		if (intent.ACTION_VIEW.equals(intent.getAction())) {
			Uri uri = intent.getData();
			if	(uri != null)	{
				hostname = uri.getHost();
				targetpath = uri.getQueryParameter("path");
				serverselect = uri.getQueryParameter("server_select");
				accesskey = uri.getQueryParameter("key");
			}
		}
		// 認証キーを読み込む(設定なしの場合はパッケージ名を入れる)
		readkey = mSharedPreferences.getString(DEF.KEY_CUSTOM_URL_SCHEME_KEY, this.getPackageName());

		String path = "";
		String server = "";
		int serverSelect = 0;
		// ローカルパス取得
		if (hostname != null && accesskey != null)	{
			// ディレクトリパスのみの場合
			if (hostname.equals("fileselect") && accesskey.equals(readkey)) {
				// キーが一致した場合
				path = targetpath;
				if (serverselect == null || serverselect.isEmpty()) {
					// サーバー選択なし
					serverSelect = -1;
				}
				else {
					// サーバー選択あり
					serverSelect = Integer.parseInt(serverselect);
				}
				// カスタムURLスキームから起動の場合はタブをクリアする
				mTabMode = false;
				ed = mSharedPreferences.edit();
				ed.putBoolean(DEF.KEY_TABMODE, false);
				ed.apply();
				Logcat.d(logLevel, "fileselect カスタムURLスキームから起動. path=" + path + ", serverSelect=" + serverSelect);
			}
			// ファイルを開く場合
			else if (hostname.equals("fileopen") && accesskey.equals(readkey))	{
				// キーが一致した場合
				path = targetpath;
				if (serverselect == null || serverselect.isEmpty()) {
					// サーバー選択なし
					serverSelect = -1;
					mServer.select(DEF.INDEX_LOCAL);
					setServerPortPassiveMode(mServer);
				}
				else {
					// サーバー選択あり
					serverSelect = Integer.parseInt(serverselect);
					mServer.select(serverSelect);
					setServerPortPassiveMode(mServer);
				}
				Logcat.d(logLevel, "fileopen カスタムURLスキームから起動. path=" + path + ", serverSelect=" + serverSelect);
				if (path == null || path.isEmpty()) {
					mServer.select(DEF.INDEX_LOCAL);
					mURI = mServer.getURI();
					mPath = mServer.getPath();
				}
				else	{
					mURI = mServer.getURI();
					mPath = path.substring(0, path.lastIndexOf('/') + 1);
					FileData fileData = new FileData(mActivity, path.substring(path.lastIndexOf('/') + 1));
					Logcat.d(logLevel, "Intent解析中. mURI=" + mURI + ", mPath=" + mPath + ", name=" + fileData.getName());
					openFile(fileData, "");
				}
				// カスタムURLスキームから起動の場合はタブをクリアする
				mTabMode = false;
				ed = mSharedPreferences.edit();
				ed.putBoolean(DEF.KEY_TABMODE, false);
				ed.apply();
				mCustomUrlSchemeOn = true;
			}
			else {
				// キーが一致しなかった場合はアクティビティを終了させる
				isSelfRestarting = false;
				finish();
				return;
			}
		}
		else if (mSavedInstanceState != null && initmode) {
			// レジュームから復帰(SavedInstanceState)
			path = mSavedInstanceState.getString("Path");
			server = mSavedInstanceState.getString("Server");
			serverSelect = mSavedInstanceState.getInt("ServerSelect", -2);
			Logcat.d(logLevel, "レジューム復帰(SavedInstanceState). path=" + path + ", server=" + server + ", serverSelect=" + serverSelect);
		}
		else if (mSharedPreferences.getBoolean("Resume", false) && !initmode) {
			// レジュームから復帰(SharedPreferences)
			path = mSharedPreferences.getString("ResumePath", "");
			server = mSharedPreferences.getString("ResumeServer", "");
			serverSelect = mSharedPreferences.getInt("ResumeServerSelect", -2);
			// 取り出したら用済みなのでのレジューム内容を破棄する
			ed = mSharedPreferences.edit();
			ed.remove("ResumePath");
			ed.remove("ResumeServer");
			ed.remove("ResumeServerSelect");
			ed.remove("Resume");
			ed.apply();
			Logcat.d(logLevel, "レジューム復帰(SharedPreferences). path=" + path + ", server=" + server + ", serverSelect=" + serverSelect);
		}
		else {
			// ショートカットから起動
			path = intent.getStringExtra("Path");
			server = intent.getStringExtra("Server");
			serverSelect = intent.getIntExtra("ServerSelect", -2);
			Logcat.d(logLevel, "ショートカットから起動. path=" + path + ", server=" + server + ", serverSelect=" + serverSelect);

			// 起動処理終了を保存
			if (mInitialize != 0) {
				ed.putInt(DEF.KEY_INITIALIZE, 0);
				ed.apply();
				mInitialize = 0;
			}
		}
		boolean isSelfRestart = getIntent().getBooleanExtra("IS_RESTART_KEY", false);
		mResumeOff = intent.getBooleanExtra("ResumeOff", false);
		// 起動時のIntentを保存する
		mBackupIntent = intent;
		// 起動パラメータをクリアする
		intent.setData(null);
		setIntent(intent);

		if (path != null && !path.isEmpty()) {
			mPath = path;
		}

		if (serverSelect == -2 && path == null && server == null) {
			// サーバーパスがすべて設定されていなかった場合
			if (mStartServer > 1) {
				// サーバー選択が有効の場合は番号とパスをセット
				serverSelect = mStartServer - 2;
				mPath = "/";
			}
		}

		// サーバーパス
		if (serverSelect != -2) {
			// サーバー選択が有効だった場合
			if (mServer.select(serverSelect)) {
				mURI = mServer.getURI();
				mPath = mServer.getPath();
				setServerPortPassiveMode(mServer);
			}
		} else if (server != null && !server.isEmpty()) {
			// サーバー名が設定されていれば
			if (mServer.select(server)) {
				// サーバー名が有効だった場合
				mURI = mServer.getURI();
				mPath = mServer.getPath();
				setServerPortPassiveMode(mServer);
			} else {
				// サーバー名が無効だった場合はファイルパスを空白にする
				mPath = "";
				Resources res = getResources();
				Toast.makeText(this, res.getString(R.string.svNotFound), Toast.LENGTH_LONG).show();
			}
		}

		if (mTabMode && mSavedInstanceState != null && mSavedInstanceState.containsKey("tab_titles")) {
			// タブが有効でonSaveInstanceStateのデータが有効の場合
			List<String> restoreUris = new ArrayList<>();
			List<String> restorePaths = new ArrayList<>();
			restoreUris = mSavedInstanceState.getStringArrayList("tab_uris");
			restorePaths = mSavedInstanceState.getStringArrayList("tab_paths");
			long[] serverSelects = mSavedInstanceState.getLongArray("tab_server_selects");
			int restoreCurrentItem = mSavedInstanceState.getInt("current_tab_position", 0);
			// サーバー選択
			mServer.select((int)serverSelects[restoreCurrentItem]);
			// URIとパスを選択
			mPath = restorePaths.get(restoreCurrentItem);
			mURI = restoreUris.get(restoreCurrentItem);
			setServerPortPassiveMode(mServer);
		}
		else if (mTabMode && mTabRestore) {
			// タブが有効で復元が有効の場合
			// SharedPreferencesからの復元を試みる
			String titlesJson = mSharedPreferences.getString(DEF.KEY_TABTITLES, null);
			if (titlesJson != null) {
				try {
					JSONArray uris = new JSONArray(mSharedPreferences.getString(DEF.KEY_TABURIS, "[]"));
					JSONArray paths = new JSONArray(mSharedPreferences.getString(DEF.KEY_TABPATHS, "[]"));
					JSONArray servers = new JSONArray(mSharedPreferences.getString(DEF.KEY_TABSERVERS, "[]"));
					// タブの位置を取得
					int CurrentItem = mSharedPreferences.getInt(DEF.KEY_TABCURRENTPOSITION, 0);
					// サーバー選択
					mServer.select((int)servers.optLong(CurrentItem, DEF.INDEX_LOCAL));
					// URIとパスを選択
					mPath = paths.optString(CurrentItem, "");
					mURI = uris.optString(CurrentItem, "");
					setServerPortPassiveMode(mServer);
				}
				catch (Exception e) {
					e.printStackTrace();
				}
			}
		}
		// 画面リフレッシュ実施時
		int topindex = 0;
		if (mSavedInstanceState != null) {
			mMarker = mSavedInstanceState.getString("Marker");
			topindex = mSavedInstanceState.getInt("TopIndex", 0);
			mSavedInstanceState.clear();
		}
		else {
			mMarker = intent.getStringExtra("Marker");
		}
		if (mMarker == null) {
			mMarker = "";
		}

		// SharedPreferencesのレジューム内容を破棄する(念のため破棄する)
		ed = mSharedPreferences.edit();
		ed.remove("ResumePath");
		ed.remove("ResumeServer");
		ed.remove("ResumeServerSelect");
		ed.remove("Resume");
		ed.apply();

		String cursor = intent.getStringExtra("Cursor");

		if (mPath == null || mPath.isEmpty()) {
			// ファイルパスがnull又は空白だった場合はローカルパスにする
			mServer.select(DEF.INDEX_LOCAL);
			mURI = mServer.getURI();
			mPath = mServer.getPath();
			setServerPortPassiveMode(mServer);
		}

		if (mServer.getSelect() == DEF.INDEX_LOCAL && "/".equals(mPath)) {
			// ローカルのルートフォルダ
			File current_dir = new File(mPath);
			if (!current_dir.canRead()) {
				// 読み取り権限がない
				mPath = Environment.getExternalStorageDirectory().getAbsolutePath() + '/';
			}
		}

		// レジューム起動チェック
		if (path == null) {
			// アイコンから起動(ショートカットや回転ではない)とき
			if (mResumeOpenNoMessage && mSavedInstanceState == null && intent.getStringExtra("Refresh") == null && !mResumeOff) {
				// 起動時の自動読み込み
				ExecLastOpen();
			}
			if (mResumeOpen && mSavedInstanceState == null && intent.getStringExtra("Refresh") == null && !mResumeOff) {
				// 初回起動のみ(回転時などは行わない)
				int lastView = mSharedPreferences.getInt("LastOpen", -1);
				if (lastView != DEF.LASTOPEN_NONE) {
					showDialog(DEF.MESSAGE_RESUME);
				}
			}
		}

		mHandler = new Handler(this);
		if (mPathHistory == null) {
			// パス遷移の記録
			mPathHistory = new PathHistory();
		}

		rootLayout = new FrameLayout(this);
		if (!mTabMode) {
			// タブを表示しない
			mListScreenView = new ListScreenView(this, mHandler, mDuration);
		}

		// リストモードの設定
		mListMode = (short) mSharedPreferences.getInt(DEF.KEY_LISTMODE, FileListArea.LISTMODE_LIST);
		mThumbnail = mSharedPreferences.getBoolean(DEF.KEY_THUMBNAIL, false);
		saveListMode(false);

		if (!mTabMode) {
			// タブを表示しない
			mListScreenView.setOnTouchListener(this);

			mListScreenView.mTitleArea.setTextSize(mFontTitle, mTitColor, mTibColor);

			mListScreenView.mToolbarArea.setDisplay(mToolbarShow, mToolbarSize, mToolbarLabel, mTldColor, mTlbColor);

			mListScreenView.setDrawColor(mDirColor, mImgColor, mBefColor, mNowColor, mAftColor, mBakColor, mCurColor, mMrkColor, mTlbColor, mTxtColor, mInfColor, mRrbColor, mBsfColor, mBseColor, mFifColor, mFibColor);
			mListScreenView.setDrawInfo(mFontTile, mFontMain, mFontSub, mItemMargin, mShowExt, mSplitFilename, mMaxLines);
			mListScreenView.setListType(mListType);
			mListScreenView.setListSortType(RecordList.TYPE_FILELIST, mSortMode); // ソート状態を設定
			mListScreenView.mFileListArea.setThumbnail(mThumbnail, mThumbSizeW, mThumbSizeH, mListThumbSizeH);
			mListScreenView.mFileListArea.setListMode(mListMode); // タイル/リストの設定
			// mListScreenView.mFileListArea.update(true);
			mListScreenView.setListNoticeListener(this);


			mListScreenView.mSelectorArea.setConfig(mSelectorShow, mToolbarSize, mToolbarLabel, mListType, mTldColor, mTlbColor);
			mListScreenView.mSelectorArea.setSelect(0);
			// タブを表示しない
			rootLayout.addView(mListScreenView);
			setContentView(rootLayout);
		}
		else {
			// タブを表示
			setTabLayout(mSavedInstanceState);
		}

		// ファイルリスト
		mFileList = new FileSelectList(mHandler, this, mSharedPreferences);
		mFileList.setMode(mSortMode, mKeepSortShuffle);

		SafFileAccess.InitRelativePath();
		mFileList.FlushFileList();
		// 回転前にリストがなければ再読込
		if (cursor != null) {
			loadListView(cursor);
		}
		else {
			loadListView(topindex);
		}


		ArrayList<String> permissions = new ArrayList<String>(0);
		if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
			Logcat.d(logLevel, "Android11(R)以降のバージョンです.");
			//==== パーミッション承認状態判定(外部ストレージ) ====//
			if (!Environment.isExternalStorageManager()){
				Logcat.d(logLevel, "外部ストレージアクセス権限がありません.");
				//==== ユーザに自分で権限リストを設定してもらう ====//
				intent = new Intent(ACTION_MANAGE_APP_ALL_FILES_ACCESS_PERMISSION, Uri.parse("package:" + BuildConfig.APPLICATION_ID));
				startActivityForResult(intent, DEF.APP_STORAGE_ACCESS_REQUEST_CODE);
			}else{
				Logcat.d(logLevel, "外部ストレージアクセス権限があります.");
			}
		} else {
			Logcat.d(logLevel, "Android10(Q)以前のバージョンです.");

			//==== パーミッション承認状態判定(読み込み) ====//
			if (ContextCompat.checkSelfPermission(mActivity, Manifest.permission.READ_EXTERNAL_STORAGE) != PackageManager.PERMISSION_GRANTED)
			{
				Logcat.d(logLevel, "READ_EXTERNAL_STORAGE 権限がありません.");
				//==== 承認要求する権限リストに追加 ====//
				permissions.add(Manifest.permission.READ_EXTERNAL_STORAGE);
			}
			else {
				Logcat.d(logLevel, "READ_EXTERNAL_STORAGE 権限があります.");
			}

			//==== パーミッション承認状態判定(書き込み) ====//
			if (ContextCompat.checkSelfPermission(mActivity, Manifest.permission.WRITE_EXTERNAL_STORAGE) != PackageManager.PERMISSION_GRANTED) {
				Logcat.d(logLevel, "WRITE_EXTERNAL_STORAGE 権限がありません.");
				//==== 承認要求する権限リストに追加 ====//
				permissions.add(Manifest.permission.WRITE_EXTERNAL_STORAGE);
			} else {
				Logcat.d(logLevel, "WRITE_EXTERNAL_STORAGE 権限があります.");
			}
		}

		//==== パーミッション承認状態判定(マイク使用) ====//
		if (ContextCompat.checkSelfPermission(this, Manifest.permission.RECORD_AUDIO) != PackageManager.PERMISSION_GRANTED)
		{
			Logcat.d(logLevel, "RECORD_AUDIO 権限がありません.");
			//==== 承認要求する権限リストに追加 ====//
			permissions.add(Manifest.permission.RECORD_AUDIO);
		} else {
			Logcat.d(logLevel, "RECORD_AUDIO 権限があります.");
		}

		//==== パーミッション承認状態判定(ローカルネットワーク) ====//
		if (Build.VERSION.SDK_INT >= 37) {
			String permLocalNetwork = "android.permission.ACCESS_LOCAL_NETWORK";			if (ContextCompat.checkSelfPermission(this, permLocalNetwork) != PackageManager.PERMISSION_GRANTED) {
				Logcat.d(logLevel, "ACCESS_LOCAL_NETWORK 権限がありません.");
				//==== 承認要求する権限リストに追加 ====//
				permissions.add(permLocalNetwork);
			}
			else {
				Logcat.d(logLevel, "ACCESS_LOCAL_NETWORK 権限があります.");
			}
		}

		if (permissions.size() > 0) {
			//==== まとめて承認要求を行う ====//
			ActivityCompat.requestPermissions(this, permissions.toArray(new String[0]), REQUEST_CODE);
		}

		// 前回起動時のバージョン取得
		String prevVerName = mSharedPreferences.getString(DEF.KEY_LAST_VERSION, null);
		if (prevVerName == null || !prevVerName.equals(verName)) {

			// バージョンが変わったときはお知らせ表示
			ed = mSharedPreferences.edit();
			ed.putString(DEF.KEY_LAST_VERSION, verName);
			ed.apply();
			// お知らせ表示
			mInformation.showNotice();
		}

		// GitHubに新しいバージョンがリリースされているか確認する
		mInformation.checkRecentRelease(mHandler, false);

		if (mWebServerStart && !isSelfRestart) startWebServerService();
	}

	// タブを表示
	private void setTabLayout(Bundle savedInstanceState) {
		rootLayout.setLayoutParams(new ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
		// TabLayoutとViewPager2を縦に並べるためのLinearLayoutを作成
		LinearLayout containerLayout = new LinearLayout(this);
		containerLayout.setOrientation(LinearLayout.VERTICAL);
		containerLayout.setLayoutParams(new ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
		// タブとボタンを横並びにするヘッダーレイアウト
		LinearLayout headerLayout = new LinearLayout(this);
		headerLayout.setOrientation(LinearLayout.HORIZONTAL);
		headerLayout.setLayoutParams(new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
		headerLayout.setGravity(Gravity.CENTER_VERTICAL);
		// タブの高さ
		int tabHeightPx = (int) TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, mTabSize, getResources().getDisplayMetrics());
		int arrowWidthPx = (int) TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, mTabSize - 2, getResources().getDisplayMetrics());
		int mTabFontSize = (mTabSize - 16 > 8) ? mTabSize - 16 : 8;

		FrameLayout tabWrapperLayout = new FrameLayout(this);
		// 横幅はweight(1.0f)で広げ、高さは WRAP_CONTENT(文字が消えない高さ)にする
		LinearLayout.LayoutParams wrapperParams = new LinearLayout.LayoutParams(0, tabHeightPx, 1.0f);
		wrapperParams.gravity = Gravity.CENTER_VERTICAL;
		tabWrapperLayout.setLayoutParams(wrapperParams);
		// TabLayoutの生成
		tabLayout = new TabLayout(this);
		tabLayout.setTabMode(TabLayout.MODE_SCROLLABLE);
		if (isWebStyle) {
			// Webスタイル時
			tabScrollView = new HorizontalScrollView(this);
			tabScrollView.setLayoutParams(new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
			tabScrollView.setHorizontalScrollBarEnabled(false);
			tabScrollView.setFillViewport(true);
			LinearLayout tabAndAddContainer = new LinearLayout(this);
			tabAndAddContainer.setOrientation(LinearLayout.HORIZONTAL);
			tabAndAddContainer.setLayoutParams(new FrameLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.MATCH_PARENT));

			tabLayout.setLayoutParams(new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.MATCH_PARENT));

			// 後で定義するupdateArrowsを使えるよう一旦nullを渡し下で更新イベントを設定
			TextView addButton = createAddButton(mTabFontSize, null, tabScrollView, tabLayout);
			tabAndAddContainer.addView(tabLayout);
			tabAndAddContainer.addView(addButton);
			tabScrollView.addView(tabAndAddContainer);
			tabWrapperLayout.addView(tabScrollView);
		}
		else {
			tabScrollView = null;
			tabLayout.setLayoutParams(new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
			tabWrapperLayout.addView(tabLayout);
		}
		// 左右矢印の生成
		leftArrow = createArrow("‹", mTabFontSize, arrowWidthPx, Gravity.START);
		rightArrow = createArrow("›", mTabFontSize, arrowWidthPx, Gravity.END);
		tabWrapperLayout.addView(leftArrow);
		tabWrapperLayout.addView(rightArrow);
		Runnable updateArrows = () -> {
			// 左右矢印を表示更新
			if (isWebStyle && tabScrollView != null) {
				updateWebStyleArrows(tabScrollView, leftArrow, rightArrow);
			}
			else {
				updateTabArrows(tabLayout, leftArrow, rightArrow);
			}
		};
		// 矢印クリック時のスクロール動作
		leftArrow.setOnClickListener(v -> {
			if (isWebStyle && tabScrollView != null) {
				// Webスタイル(HorizontalScrollViewをスクロール)
				int scrollDistance = tabScrollView.getWidth() / 2;
				tabScrollView.smoothScrollBy(-scrollDistance, 0);
			}
			else if (tabLayout != null) {
				// TabLayoutを左へスクロール
				scrollTabLayout(tabLayout, false);
			}
		});
		rightArrow.setOnClickListener(v -> {
			if (isWebStyle && tabScrollView != null) {
				// Webスタイル(HorizontalScrollViewをスクロール)
				int scrollDistance = tabScrollView.getWidth() / 2;
				tabScrollView.smoothScrollBy(scrollDistance, 0);
			}
			else if (tabLayout != null) {
				// TabLayoutを右へスクロール
				scrollTabLayout(tabLayout, true);
			}
		});
		// Webスタイル時のスクロール監視設定
		if (isWebStyle && tabScrollView != null) {
			tabScrollView.getViewTreeObserver().addOnScrollChangedListener(updateArrows::run);
			tabScrollView.getViewTreeObserver().addOnGlobalLayoutListener(new ViewTreeObserver.OnGlobalLayoutListener() {
				@Override
				public void onGlobalLayout() {
					updateArrows.run();
					tabScrollView.getViewTreeObserver().removeOnGlobalLayoutListener(this);
				}
			});
		}
		// ヘッダーレイアウトにパーツを組み込む
		headerLayout.addView(tabWrapperLayout);
		if (!isWebStyle) {
			// タブ追加ボタンの作成
			TextView addButton = createAddButton(mTabFontSize, updateArrows, null, tabLayout);
			// タブ削除ボタンの作成
			TextView removeButton = createRemoveButton(mTabFontSize, updateArrows);
			headerLayout.addView(addButton);
			headerLayout.addView(removeButton);
		}
		// タブを切り替えた時にも矢印を更新
		tabLayout.addOnTabSelectedListener(new TabLayout.OnTabSelectedListener() {
			@Override
			public void onTabSelected(TabLayout.Tab tab) {
				tabLayout.post(updateArrows);
			}
			@Override
			public void onTabUnselected(TabLayout.Tab tab) {}
			@Override
			public void onTabReselected(TabLayout.Tab tab) {}
		});
		// ViewPager2の初期化
		viewPager = new ViewPager2(this);
		viewPager.setLayoutParams(new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, 0, 1.0f));
		viewPager.setId(View.generateViewId());
		// 横スワイプを止める
		viewPager.setUserInputEnabled(false);
		// ビュー階層の組み立て
		// 再描画時などのためクリア
		containerLayout.removeAllViews();
		if (isTabAtBottom) {
			// 下部にタブを表示する場合
			// ViewPager2を上、ヘッダー(タブ)を下にする
			containerLayout.addView(viewPager);
			containerLayout.addView(headerLayout);
		}
		else {
			// 上部にタブを表示する場合
			// ヘッダー(タブ)を上、ViewPager2を下にする
			containerLayout.addView(headerLayout);
			containerLayout.addView(viewPager);
		}
		rootLayout.addView(containerLayout);
		// 画面にセット
		setContentView(rootLayout);
		// ヘッダー(タブ)の領域をシステムジェスチャーから除外する
		if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
			headerLayout.addOnLayoutChangeListener(new View.OnLayoutChangeListener() {
				@Override
				public void onLayoutChange(View v, int left, int top, int right, int bottom, int oldLeft, int oldTop, int oldRight, int oldBottom) {
					List<android.graphics.Rect> exclusionRects = new ArrayList<>();
					// 画面の端であってもこのエリア内での横スワイプがOSに戻るジェスチャーとして奪われないようにする
					exclusionRects.add(new android.graphics.Rect(0, 0, v.getWidth(), v.getHeight()));
					v.setSystemGestureExclusionRects(exclusionRects);
				}
			});
		}
		Resources res = getResources();
		List<String> restoreTitles = new ArrayList<>();
		List<String> restoreUris = new ArrayList<>();
		List<String> restorePaths = new ArrayList<>();
		List<Long> restoreServerSelects = new ArrayList<>();
		int restoreCurrentItem = 0;
		boolean isLoaded = false;
		// 以前の保存済みデータからの起動を試みる
		if (savedInstanceState != null && savedInstanceState.containsKey("tab_titles")) {
			restoreTitles = savedInstanceState.getStringArrayList("tab_titles");
			restoreUris = savedInstanceState.getStringArrayList("tab_uris");
			restorePaths = savedInstanceState.getStringArrayList("tab_paths");
			long[] serverSelects = savedInstanceState.getLongArray("tab_server_selects");
			if (serverSelects != null) {
				for (long val : serverSelects) {
					restoreServerSelects.add(val);
				}
			}
			restoreCurrentItem = savedInstanceState.getInt("current_tab_position", 0);
			tabCounter = savedInstanceState.getInt("tab_counter", tabCounter);
		}
		else if (mTabRestore) {
			// SharedPreferencesからの復元を試みる
			String titlesJson = mSharedPreferences.getString(DEF.KEY_TABTITLES, null);
			if (titlesJson != null) {
				try {
					JSONArray titles = new JSONArray(titlesJson);
					JSONArray uris = new JSONArray(mSharedPreferences.getString(DEF.KEY_TABURIS, "[]"));
					JSONArray paths = new JSONArray(mSharedPreferences.getString(DEF.KEY_TABPATHS, "[]"));
					JSONArray servers = new JSONArray(mSharedPreferences.getString(DEF.KEY_TABSERVERS, "[]"));
					for (int i = 0; i < titles.length(); i++) {
						restoreTitles.add(titles.optString(i, ""));
						restoreUris.add(uris.optString(i, ""));
						restorePaths.add(paths.optString(i, ""));
						restoreServerSelects.add(servers.optLong(i, DEF.INDEX_LOCAL));
					}
					restoreCurrentItem = mSharedPreferences.getInt(DEF.KEY_TABCURRENTPOSITION, 0);
					tabCounter = mSharedPreferences.getInt(DEF.KEY_TABCOUNTER, tabCounter);
					isLoaded = true;
				}
				catch (Exception e) {
					e.printStackTrace();
				}
			}
		}
		if (!isLoaded) {
			// 保存データがない場合(初回の起動時)のデフォルト値
			Resources mRes = getResources();
			restoreTitles.add(mRes.getString(R.string.tab) + tabCounter);
			restoreUris.add(mURI);
			restorePaths.add(mPath);
			restoreServerSelects.add((long) DEF.INDEX_LOCAL);
		}
		else {
			Resources mRes = getResources();
			String tabPrefix = res.getString(R.string.tab);
			for (int i = 0; i < restoreTitles.size(); i++) {
				// 背番号を強制的に先頭から振り直す(これを入れないとタブの背番号が繰り上がったまま戻らない)
				restoreTitles.set(i, tabPrefix + (i + 1));
			}
			// 「＋」ボタンで追加されるときの番号を復元したタブの総数に合わせる
			tabCounter = restoreTitles.size();
		}
		// 復元したデータを使ってアダプターを初期化
		adapter = new ListScreenStateAdapter(this, mHandler, mDuration, restoreTitles, restoreUris, restorePaths, restoreServerSelects);
		viewPager.setAdapter(adapter);
		// TabLayoutとViewPager2を同期
		new TabLayoutMediator(tabLayout, viewPager, (tab, position) -> {
			String title = adapter.getTabTitle(position);
			tab.setText(title);
			if (isWebStyle) {
				// Webスタイル時
				LinearLayout customTab = new LinearLayout(this);
				customTab.setOrientation(LinearLayout.HORIZONTAL);
				customTab.setGravity(Gravity.CENTER_VERTICAL);
				// タブ全体のパディング調整
				customTab.setPadding(16, 0, 8, 0);
				// タイトル部分
				TextView customTextView = new TextView(this);
				customTextView.setText(title);
				customTextView.setTextSize(TypedValue.COMPLEX_UNIT_SP, mTabFontSize);
				customTextView.setTextColor(mTabColor);
				customTextView.setGravity(Gravity.CENTER);
				customTextView.setIncludeFontPadding(false);
				// 削除(×)ボタン部分
				TextView closeBtn = new TextView(this);
				closeBtn.setText("✕");
				closeBtn.setGravity(Gravity.CENTER);
				closeBtn.setIncludeFontPadding(false);
				// タブの高さ(tabHeightPx)に連動して×ボタンのサイズを決める
				int btnSizePx = (int) (tabHeightPx * 0.6f);
				// 文字サイズもボタンの高さに合わせて可変にする
				float closeFontSizeSp = (btnSizePx / getResources().getDisplayMetrics().scaledDensity) * 0.5f;
				closeBtn.setTextSize(TypedValue.COMPLEX_UNIT_SP, closeFontSizeSp);
				closeBtn.setTextColor(mTabColor);
				// 見た目は小さい円のまま透明なタップ領域を周囲に広げる
				// タッチ判定全体のサイズ
				int touchSizePx = (int) (btnSizePx * 1.5f);
				// 周囲の透明な余白
				int paddingPx = (touchSizePx - btnSizePx) / 2;
				// ボタンの正方形領域と余白(マージンもタブ高さに合わせて調整)
				LinearLayout.LayoutParams closeParams = new LinearLayout.LayoutParams(touchSizePx, touchSizePx);
				// タブ高さの約15%のマージン
				int marginPx = (int) (tabHeightPx * 0.15f); 
				closeParams.setMargins(marginPx, 0, 0, 0);
				closeBtn.setLayoutParams(closeParams);
				// 内側にパディングを設定して文字(✕)と背景の位置を調整
				closeBtn.setPadding(paddingPx, paddingPx, paddingPx, paddingPx);
				// タップ可能フラグ
				closeBtn.setClickable(true);
				closeBtn.setFocusable(true);
				// タブの高さに合わせて綺麗な真円になる背景
				GradientDrawable circleBg = new GradientDrawable();
				circleBg.setShape(GradientDrawable.OVAL);
				// 背景色
				circleBg.setColor(Color.parseColor(TabButtonDeleteColor));
				closeBtn.setBackground(circleBg);
				// タップリスナー設定
				// ×ボタンが押されたら該当のタブ位置を取得して削除処理を実行
				closeBtn.setOnClickListener(v -> {
					int currentPos = tab.getPosition();
					if (currentPos != TabLayout.Tab.INVALID_POSITION) {
						viewPager.setCurrentItem(currentPos, false);
						removeCurrentTab();
						tabLayout.post(updateArrows);
					}
				});
				customTab.addView(customTextView);
				customTab.addView(closeBtn);
				tab.setCustomView(customTab);
			}
			else {
				TextView customTextView = new TextView(this);
				customTextView.setText(title);
				// フォントサイズを指定
				customTextView.setTextSize(TypedValue.COMPLEX_UNIT_SP, mTabFontSize);
				// テキストの色を設定
				customTextView.setTextColor(mTabColor);
				customTextView.setGravity(Gravity.CENTER);
				customTextView.setIncludeFontPadding(false);
				// カスタム View としてタブにセット
				tab.setCustomView(customTextView);
			}
		}).attach();
		// 保持していたタブの位置を選択
		viewPager.setCurrentItem(Math.min(restoreCurrentItem, adapter.getItemCount() - 1), false);
		// Fragmentの生成完了タイミングを待って安全に代入
		viewPager.post(() -> {
			if (mListScreenView != null) {
				int currentPosition = viewPager.getCurrentItem();
				mServer.select(adapter.getTabServerSelect(currentPosition));
				String path = adapter.getTabPath(currentPosition);
				String uri = adapter.getTabUri(currentPosition);
				setServerPortPassiveMode(mServer);
				// タイトルを表示
				mListScreenView.setListTitle(RecordList.TYPE_FILELIST, "[" + mServer.getName() + "]", mPath);
				// ソート状態を設定
				mListScreenView.setListSortType(RecordList.TYPE_FILELIST, mSortMode);
				adapter.setTabUri(currentPosition, uri);
				adapter.setTabPath(currentPosition, path);
			}
		});
	}
	// 左右矢印を表示更新(Webスタイル時)
	private void updateWebStyleArrows(HorizontalScrollView tabScrollView, TextView leftArrow, TextView rightArrow) {
		if (tabScrollView.getChildCount() == 0) return;
		View contentView = tabScrollView.getChildAt(0);
		// 中身全体の幅
		int contentWidth = contentView.getWidth();
		// ScrollView 自体の表示領域の幅
		int scrollViewWidth = tabScrollView.getWidth();
		// 現在のスクロール量 (左端からの距離)
		int scrollX = tabScrollView.getScrollX();
		// 中身が画面幅より大きい(はみ出している)場合のみ矢印を制御
		if (contentWidth > scrollViewWidth) {
			// 左端にいなければ左矢印を表示
			if (scrollX > 0) {
				leftArrow.setVisibility(View.VISIBLE);
			}
			else {
				leftArrow.setVisibility(View.GONE);
			}
			// 右端にいなければ右矢印を表示
			// (contentWidth - scrollViewWidth)が最大スクロール量
			// 5pxの遊びを持たせて誤差を吸収
			if (scrollX < (contentWidth - scrollViewWidth - 5)) {
				rightArrow.setVisibility(View.VISIBLE);
			}
			else {
				rightArrow.setVisibility(View.GONE);
			}
		}
		else {
			// 画面に収まっている場合は両方隠す
			leftArrow.setVisibility(View.GONE);
			rightArrow.setVisibility(View.GONE);
		}
	}
	// 左右矢印を表示更新
	private void updateTabArrows(TabLayout tabLayout, View leftArrow, View rightArrow) {
		if (tabLayout == null || tabLayout.getChildCount() == 0) return;
		View tabStrip = tabLayout.getChildAt(0);
		if (tabStrip == null) return;
		// 描画が完了して横幅が確定したタイミングで計算する
		tabStrip.post(() -> {
			int maxScrollX = tabStrip.getWidth() - tabLayout.getWidth();
			int currentScrollX = tabLayout.getScrollX();
			if (maxScrollX <= 0) {
				leftArrow.setVisibility(View.GONE);
				rightArrow.setVisibility(View.GONE);
			}
			else {
				// 左端より右にスクロールしていれば左矢印を表示
				leftArrow.setVisibility(currentScrollX > 0 ? View.VISIBLE : View.GONE);
				// 右端に到達していなければ右矢印を表示
				rightArrow.setVisibility(currentScrollX < maxScrollX ? View.VISIBLE : View.GONE);
			}
		});
	}
	// 左右矢印の生成
	private TextView createArrow(String text, int fontSize, int widthPx, int gravity) {
		TextView arrow = new TextView(this);
		arrow.setText(text);
		arrow.setTextSize(TypedValue.COMPLEX_UNIT_SP, fontSize + 4);
		arrow.setTextColor(mTabColor);
		arrow.setGravity(Gravity.CENTER);
		arrow.setIncludeFontPadding(false);
		// 重なった文字を見やすくする半透明黒背景
		arrow.setBackgroundColor(0xCC000000);
		// 初期状態は非表示
		arrow.setVisibility(View.GONE);
		FrameLayout.LayoutParams params = new FrameLayout.LayoutParams(widthPx, ViewGroup.LayoutParams.MATCH_PARENT, gravity);
		arrow.setLayoutParams(params);
		return arrow;
	}
	// タブ追加ボタンの作成
	private TextView createAddButton(int fontSize, Runnable updateArrows, HorizontalScrollView tabScrollView, TabLayout tabLayout) {
		int paddingH = (int) TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, 16, getResources().getDisplayMetrics());
		int heightInPx = (int) TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, mTabSize - 2, getResources().getDisplayMetrics());
		// 角丸の背景オブジェクトを作成する
		GradientDrawable bgDrawable = new GradientDrawable();
		// 背景色
		bgDrawable.setColor(Color.parseColor(TabButtonBackColor));
		// 角の丸み(px単位)
		bgDrawable.setCornerRadius(16);
		LinearLayout.LayoutParams btnParams = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, heightInPx);
		btnParams.setMargins(8, 0, 8, 0);
		btnParams.gravity = Gravity.CENTER_VERTICAL;
		// タブ追加ボタン(＋)
		TextView addButton = new TextView(this);
		addButton.setText("+");
		addButton.setTextSize(TypedValue.COMPLEX_UNIT_SP, fontSize + 4);
		addButton.setIncludeFontPadding(false);
		addButton.setGravity(Gravity.CENTER);
		// パディングを詰めてボタンを小さくする
		addButton.setPadding(paddingH, 0, paddingH, 0);
		addButton.setLayoutParams(btnParams);
		addButton.setMinimumWidth(0);
		addButton.setMinimumHeight(0);
		addButton.setBackground(bgDrawable);
		addButton.setTextColor(Color.BLACK);
		addButton.setOnClickListener(v -> {
			// タブ追加の処理
			tabCounter++;
			Resources res = getResources();
			adapter.addTab(res.getString(R.string.tab) + String.valueOf(tabCounter), mURI, mPath);
			int newTabPosition = adapter.getItemCount() - 1;
			// ViewPager2 の選択ページを最新にする
			viewPager.setCurrentItem(newTabPosition, true);
			// レイアウトの再計測・描画を確実に待ってから右端へスクロール
			v.post(() -> {
				if (isWebStyle && tabScrollView != null) {
					// Webスタイル(外側のHorizontalScrollViewを一番右端までスクロール)
					tabScrollView.fullScroll(View.FOCUS_RIGHT);
				}
				else if (tabLayout != null) {
					// TabLayoutの内部スクロール位置を指定
					tabLayout.setScrollPosition(newTabPosition, 0f, true);
					TabLayout.Tab tab = tabLayout.getTabAt(newTabPosition);
					if (tab != null) {
						tab.select();
					}
				}
				if (updateArrows != null) {
					updateArrows.run();
				}
			});
		});
		return addButton;
	}
	// タブ削除ボタンの作成
	private TextView createRemoveButton(int fontSize, Runnable updateArrows) {
		int paddingH = (int) TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, 16, getResources().getDisplayMetrics());
		int heightInPx = (int) TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, mTabSize - 2, getResources().getDisplayMetrics());
		// 角丸の背景オブジェクトを作成する
		GradientDrawable bgDrawable = new GradientDrawable();
		// 背景色
		bgDrawable.setColor(Color.parseColor(TabButtonBackColor));
		bgDrawable.setCornerRadius(16);
		// 角の丸み(px単位)
		LinearLayout.LayoutParams btnParams = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, heightInPx);
		btnParams.setMargins(8, 0, 8, 0);
		btnParams.gravity = Gravity.CENTER_VERTICAL;
		// タブ削除ボタン(×)
		TextView removeButton = new TextView(this);
		removeButton.setText("×");
		removeButton.setTextSize(TypedValue.COMPLEX_UNIT_SP, fontSize + 4);
		removeButton.setIncludeFontPadding(false);
		removeButton.setGravity(Gravity.CENTER);
		removeButton.setPadding(paddingH, 0, paddingH, 0);
		removeButton.setLayoutParams(btnParams);
		removeButton.setMinimumWidth(0);
		removeButton.setMinimumHeight(0);
		removeButton.setBackground(bgDrawable);
		removeButton.setTextColor(Color.BLACK);
		removeButton.setOnClickListener(v -> {
			// 現在選択されているタブを削除
			removeCurrentTab();
			if (updateArrows != null) v.post(updateArrows);
		});
		return removeButton;
	}
	// TabLayout単体での左右スクロール処理
	private void scrollTabLayout(TabLayout tabLayout, boolean scrollRight) {
		if (tabLayout == null || tabLayout.getChildCount() == 0) return;
		// TabLayout の内部でスクロールを担っている子Viewを取得
		View scrollContainer = tabLayout.getChildAt(0);
		// スクロール量(画面幅の半分程度)
		int scrollDistance = tabLayout.getWidth() / 2;
		if (!scrollRight) {
			scrollDistance = -scrollDistance;
		}
		// 選択状態を変えずにTabLayout自身を直接スムーズスクロールさせる
		tabLayout.smoothScrollBy(scrollDistance, 0);
	}

	// Fragmentから呼ばれる受け渡し用のメソッド
	public void setCurrentFragment(ListScreenFragment fragment, int position) {
		if (fragment != null) {
			// mListScreenView を取得して更新する
			mListScreenView = fragment.getListScreenView();
			// 渡された position のデータを安全に取得
			if (adapter != null && position < adapter.getItemCount()) {
				// 現在選ばれているタブのインデックスを取得
				mServer.select(adapter.getTabServerSelect(position));
				String uri = adapter.getTabUri(position);
				String path = adapter.getTabPath(position);
				setServerPortPassiveMode(mServer);
				if (path != null && !path.isEmpty()) {
					// パスの移動
					moveFileSelectProc(uri, path, false);
				}
				if (mListScreenView != null) {
					// タイトルを表示
					mListScreenView.setListTitle(RecordList.TYPE_FILELIST, "[" + mServer.getName() + "]", path);
					// ソート状態を設定
					mListScreenView.setListSortType(RecordList.TYPE_FILELIST, mSortMode);
				}
				// ロード処理
				int topindex = mListScreenView.mFileListArea.getTopIndex();
				if (topindex < 0) {
					loadListView();
				}
				else {
					loadListView(topindex);
				}
			}
		}
	}
	// 複数画面(タブ)を管理するAdapter
	private static class ListScreenStateAdapter extends FragmentStateAdapter {
		private final Handler handler;
		private final int duration;
		public List<String> tabTitles = new ArrayList<>();
		public List<String> tabPaths = new ArrayList<>();
		public List<String> tabUris = new ArrayList<>();
		public List<Long> tabServerSelect = new ArrayList<>();
		private final List<Long> tabIds = new ArrayList<>();
		private long nextId = 0;

		public ListScreenStateAdapter(@NonNull FragmentActivity fragmentActivity, Handler handler, int duration, List<String> initialTitles, List<String> initialUris, List<String> initialPaths, List<Long> initialServerSelects) {
			super(fragmentActivity);
			this.handler = handler;
			this.duration = duration;
			for (int i = 0; i < initialTitles.size(); i++) {
				tabTitles.add(initialTitles.get(i));
				tabPaths.add(i < initialPaths.size() ? initialPaths.get(i) : "");
				tabUris.add(i < initialUris.size() ? initialUris.get(i) : "");
				tabServerSelect.add(i < initialServerSelects.size() ? initialServerSelects.get(i) : (long)DEF.INDEX_LOCAL);
				tabIds.add(nextId++);
			}
		}
		// 新しいタブを追加するメソッド
		public void addTab(String title, String initialUri, String initialPath) {
			tabTitles.add(title);
			tabUris.add(initialUri);
			tabPaths.add(initialPath);
			long serverselect = mServer.getSelect();
			tabServerSelect.add(serverselect);
			tabIds.add(nextId++);
			notifyItemInserted(tabTitles.size() - 1);
		}
		// 指定したタブを削除するメソッド
		public void removeTab(int position) {
			if (position >= 0 && position < tabTitles.size() && tabTitles.size() > 1) {
				// 最低1つは残す場合
				tabTitles.remove(position);
				tabUris.remove(position);
				tabPaths.remove(position);
				tabServerSelect.remove(position);
				tabIds.remove(position);
				notifyItemRemoved(position);
				// 削除された位置以降のインデックス変更を通知する
				notifyItemRangeChanged(position, tabTitles.size() - position);
				// 削除位置以降の変更を通知
				notifyDataSetChanged();
			}
		}
		// 指定したタブのパスを更新・保存するメソッド
		public void setTabPath(int position, String newPath) {
			if (position >= 0 && position < tabPaths.size()) {
				tabPaths.set(position, newPath);
			}
		}
		public void setTabUri(int position, String newUri) {
			if (position >= 0 && position < tabUris.size()) {
				tabUris.set(position, newUri);
			}
		}
		public void setTabServerSelect(int position, int serverselect) {
			if (position >= 0 && position < tabServerSelect.size()) {
				tabServerSelect.set(position, (long)serverselect);
			}
		}
		// 指定したタブのパスを取得するメソッド
		public String getTabPath(int position) {
			if (position >= 0 && position < tabPaths.size()) {
				return tabPaths.get(position);
			}
			return "";
		}
		public String getTabUri(int position) {
			if (position >= 0 && position < tabUris.size()) {
				return tabUris.get(position);
			}
			return "";
		}
		public int getTabServerSelect(int position) {
			if (position >= 0 && position < tabServerSelect.size()) {
				int serveselect = tabServerSelect.get(position).intValue();
				return serveselect;
			}
			return DEF.INDEX_LOCAL;
		}
		public String getTabTitle(int position) {
			if (position >= 0 && position < tabTitles.size()) {
				return tabTitles.get(position);
			}
			return "";
		}

		@NonNull
		@Override
		public Fragment createFragment(int position) {
			// タブごとにListScreenViewを内包したFragmentを返す
			// その position(タブ)が保持しているパスを取得
			String initialPath = tabPaths.get(position); 
			// パスも一緒に渡して Fragment を生成
			return ListScreenFragment.newInstance(handler, duration, initialPath, position);
		}
		@Override
		public int getItemCount() {
			// 動的に変更する
			return tabTitles.size();
		}
		// FragmentStateAdapterで動的追加・削除を行うために必須のオーバーライド
		@Override
		public long getItemId(int position) {
			return tabIds.get(position);
		}

		@Override
		public boolean containsItem(long itemId) {
			return tabIds.contains(itemId);
		}
	}
	// ListScreenViewを保持するFragment
	public static class ListScreenFragment extends Fragment {
		private ListScreenView listScreenView;
		// 自身のタブ位置を保持
		private int mPosition = -1;
		private boolean mIsInitialized = false;
		public static ListScreenFragment newInstance(Handler handler, int duration, String initialPath, int position) {
			ListScreenFragment fragment = new ListScreenFragment();
			// インスタンスごとの個別保持にする
			Bundle args = new Bundle();
			// positionを保存
			args.putInt(ARG_POSITION, position);
			fragment.setArguments(args);
			return fragment;
		}

		@Override
		public void onCreate(@Nullable Bundle savedInstanceState) {
			super.onCreate(savedInstanceState);
			if (getArguments() != null) {
				mPosition = getArguments().getInt(ARG_POSITION, -1);
			}
		}
		@Override
		public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
			if (listScreenView != null) {
				return listScreenView;
			}
			// Viewの生成(requireActivity()を使用)
			FileSelectActivity activity = (FileSelectActivity) requireActivity();
			listScreenView = new ListScreenView(activity, activity.mHandler, activity.mDuration);
			// イベントリスナーの設定
			listScreenView.setOnTouchListener(activity);
			listScreenView.mTitleArea.setTextSize(activity.mFontTitle, activity.mTitColor, activity.mTibColor);
			listScreenView.mToolbarArea.setDisplay(activity.mToolbarShow, activity.mToolbarSize, activity.mToolbarLabel, activity.mTldColor, activity.mTlbColor);
			listScreenView.setDrawColor(activity.mDirColor, activity.mImgColor, activity.mBefColor, activity.mNowColor, activity.mAftColor, activity.mBakColor, activity.mCurColor, activity.mMrkColor, activity.mTlbColor, activity.mTxtColor, activity.mInfColor, activity.mRrbColor, activity.mBsfColor, activity.mBseColor, activity.mFifColor, activity.mFibColor);
			listScreenView.setDrawInfo(activity.mFontTile, activity.mFontMain, activity.mFontSub, activity.mItemMargin, activity.mShowExt, activity.mSplitFilename,	activity.mMaxLines);
			listScreenView.setListType(activity.mListType);
			listScreenView.mFileListArea.setThumbnail(activity.mThumbnail, activity.mThumbSizeW, activity.mThumbSizeH, activity.mListThumbSizeH);
			listScreenView.mFileListArea.setListMode(activity.mListMode);
			listScreenView.setListNoticeListener(activity);
			listScreenView.mSelectorArea.setConfig(activity.mSelectorShow, activity.mToolbarSize, activity.mToolbarLabel, activity.mListType, activity.mTldColor, activity.mTlbColor);
			listScreenView.mSelectorArea.setSelect(0);
			return listScreenView;
		}
		@Override
		public void onResume() {
			super.onResume();
			if (getActivity() instanceof FileSelectActivity) {
				// ロード処理
				((FileSelectActivity) getActivity()).setCurrentFragment(this, mPosition);
			}
		}
		// 外部から ListScreenView を取得するための getter
		public ListScreenView getListScreenView() {
			return listScreenView;
		}
	}
	// 現在選択されているタブを削除
	public void removeCurrentTab() {
		int currentPosition = viewPager.getCurrentItem();
		if (adapter.getItemCount() <= 1) {
			// タブが1つ以下の場合は削除しない
			return;
		}
		// Adapter から該当のタブを削除
		adapter.removeTab(currentPosition);
	}

	private void checkTabScrollPosition(TabLayout tabLayout, View leftShadow, View rightShadow) {
		// スクロール可能な全体の横幅
		int maxScrollX = tabLayout.getChildAt(0).getWidth() - tabLayout.getWidth();
		// 現在のスクロール位置
		int currentScrollX = tabLayout.getScrollX();
		// 全体の横幅が画面幅以下の場合はスクロール不要
		if (maxScrollX <= 0) {
			leftShadow.setVisibility(View.GONE);
			rightShadow.setVisibility(View.GONE);
			return;
		}
		// 左側に隠れたタブがあるか判定(スクロール位置が0より大きいか)
		if (currentScrollX > 0) {
			// 左の影または矢印を表示
			leftShadow.setVisibility(View.VISIBLE);
		}
		else {
			// 左端に到達したため非表示
			leftShadow.setVisibility(View.GONE);
		}
		// 右側に隠れたタブがあるか判定(スクロール位置が最大値未満か)
		if (currentScrollX < maxScrollX) {
			// 右の影または矢印を表示
			rightShadow.setVisibility(View.VISIBLE);
		}
		else {
			// 右端に到達したため非表示
			rightShadow.setVisibility(View.GONE);
		}
	}
	//	タブの状態をSharedPreferencesへ保存
	private void saveTabsToPreferences() {
		if (adapter == null || viewPager == null) return;
		// JSONの保管場所を初期化
		SharedPreferences.Editor editor = mSharedPreferences.edit();
		JSONArray titles = new JSONArray();
		JSONArray uris = new JSONArray();
		JSONArray paths = new JSONArray();
		JSONArray servers = new JSONArray();
		// 値を書き込む
		for (int i = 0; i < adapter.getItemCount(); i++) {
			titles.put(adapter.getTabTitle(i));
			uris.put(adapter.getTabUri(i));
			paths.put(adapter.getTabPath(i));
			servers.put(adapter.getTabServerSelect(i));
		}
		// SharedPreferencesへ保存
		editor.putString(DEF.KEY_TABTITLES, titles.toString());
		editor.putString(DEF.KEY_TABURIS, uris.toString());
		editor.putString(DEF.KEY_TABPATHS, paths.toString());
		editor.putString(DEF.KEY_TABSERVERS, servers.toString());
		editor.putInt(DEF.KEY_TABCURRENTPOSITION, viewPager.getCurrentItem());
		editor.putInt(DEF.KEY_TABCOUNTER, tabCounter);
		editor.apply();
	}

	static boolean CheckCustomUrlScheme(Intent intent) {
		int logLevel = Logcat.LOG_LEVEL_WARN;
		Logcat.v(logLevel, "カスタムURLスキームのチェック.");
		String hostname = null;
		String accesskey = null;
		if (intent.ACTION_VIEW.equals(intent.getAction())) {
			Uri uri = intent.getData();
			if	(uri != null)	{
				hostname = uri.getHost();
				accesskey = uri.getQueryParameter("key");
			}
		}
		if (hostname != null && accesskey != null)	{
			return true;
		}
		return false;
	}

	private static void RotateMain(AppCompatActivity activity, int orientation, int viewrota) {
		if (orientation == OrientationEventListener.ORIENTATION_UNKNOWN) {
			return;
		}
		if (orientation >= 45 && orientation < 135) {
			// 90度
			if (deviceOrientation != 3) {
				deviceOrientation = 3;
				if (viewrota == DEF.ROTATE_ALL_AUTO_REVERSE_PORTRAIT || viewrota == DEF.ROTATE_ALL_AUTO || viewrota == DEF.ROTATE_ALL_LANDSCAPE) {
					// 横上下反転
					activity.setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_REVERSE_LANDSCAPE);
				}
				if (viewrota == DEF.ROTATE_ALL_AUTO_REVERSE_PORTRAIT_LANDSCAPE || viewrota == DEF.ROTATE_ALL_AUTO_REVERSE_LANDSCAPE || viewrota == DEF.ROTATE_ALL_REVERSE_LANDSCAPE) {
					// 横通常表示
					activity.setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE);
				}
			}
		}
		else if (orientation >= 135 && orientation < 225) {
			// 180度
			if (deviceOrientation != 2) {
				deviceOrientation = 2;
				if (viewrota == DEF.ROTATE_ALL_AUTO_REVERSE_LANDSCAPE || viewrota == DEF.ROTATE_ALL_AUTO || viewrota == DEF.ROTATE_ALL_PORTRAIT) {
					// 縦上下反転
					activity.setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_REVERSE_PORTRAIT);
				}
				if (viewrota == DEF.ROTATE_ALL_AUTO_REVERSE_PORTRAIT_LANDSCAPE || viewrota == DEF.ROTATE_ALL_AUTO_REVERSE_PORTRAIT || viewrota == DEF.ROTATE_ALL_REVERSE_PORTRAIT) {
					// 縦通常表示
					activity.setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_PORTRAIT);
				}
			}
		}
		else if (orientation >= 225 && orientation < 315) {
			// 270度
			if (deviceOrientation != 1) {
				deviceOrientation = 1;
				if (viewrota == DEF.ROTATE_ALL_AUTO_REVERSE_LANDSCAPE || viewrota == DEF.ROTATE_ALL_AUTO_REVERSE_PORTRAIT_LANDSCAPE || viewrota == DEF.ROTATE_ALL_REVERSE_LANDSCAPE) {
					// 横上下反転
					activity.setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_REVERSE_LANDSCAPE);
				}
				if (viewrota == DEF.ROTATE_ALL_AUTO || viewrota == DEF.ROTATE_ALL_LANDSCAPE || viewrota == DEF.ROTATE_ALL_AUTO_REVERSE_PORTRAIT) {
					// 横通常表示
					activity.setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE);
				}
			}
		}
		else {
			// 0度
			if (deviceOrientation != 0) {
				deviceOrientation = 0;
				if (viewrota == DEF.ROTATE_ALL_AUTO_REVERSE_PORTRAIT || viewrota == DEF.ROTATE_ALL_AUTO_REVERSE_PORTRAIT_LANDSCAPE || viewrota == DEF.ROTATE_ALL_REVERSE_PORTRAIT) {
					// 縦上下反転
					activity.setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_REVERSE_PORTRAIT);
				}
				if (viewrota == DEF.ROTATE_ALL_AUTO || viewrota == DEF.ROTATE_ALL_PORTRAIT || viewrota == DEF.ROTATE_ALL_AUTO_REVERSE_LANDSCAPE) {
					// 縦通常表示
					activity.setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_PORTRAIT);
				}
			}
		}
	}

	// 起動時の自動読み込み
	private void ExecLastOpen() {
		try {
			int lastView = mSharedPreferences.getInt("LastOpen", -1);
			String path = mSharedPreferences.getString("LastPath", "");
			String lastFile = mSharedPreferences.getString("LastFile", "");
			String lastText = mSharedPreferences.getString("LastText", "");
			String lastImage = mSharedPreferences.getString("LastImage", "");
			int server = mSharedPreferences.getInt("LastServer", DEF.INDEX_LOCAL);
			String packageName = this.getPackageName();
			if (path.contains("/" + packageName + "/cache/")) {
				// キャッシュフォルダは除外する
				return;
			}
			// 起動処理失敗回数をリセット
			if (mInitialize != 0) {
				SharedPreferences.Editor ed = mSharedPreferences.edit();
				ed.putInt(DEF.KEY_INITIALIZE, 0);
				ed.apply();
				mInitialize = 0;
			}

			// データを利用
			if (lastView == DEF.LASTOPEN_TEXT) {
				if (!lastFile.isEmpty()) {
					// 最後に開いていた圧縮ファイル展開
					// 圧縮ファイルを設定
					mLoadListNextFile = lastFile;
					mLoadListNextPath = path;
					mLoadListNextInFile = lastText;
				} else {
					// 最後に開いたテキストオープン
					mLoadListNextFile = lastText;
					mLoadListNextPath = path;
				}
			} else if (lastView == DEF.LASTOPEN_IMAGE) {
				if (!lastImage.isEmpty()) {
					mLoadListNextFile = lastImage;
					mLoadListNextPath = path;
					mLoadListNextInFile = lastImage;
				}
				else {
					mLoadListNextFile = lastFile;
					mLoadListNextPath = path;
					mLoadListNextInFile = "";
				}
			}
			// 起動pathがnullの場合は最後に開いていたpathを設定
			if (mLoadListNextPath == null) mLoadListNextPath = path;
			// ファイルを読み込み
			mLoadListAuto = true;
			moveFileSelectFromServer(server, mLoadListNextPath);
			mLoadListNextOpen = CloseDialog.CLICK_LASTOPEN;
		} catch (Exception ex) {
		}
	}

	public static void SetOrientationEventListener(AppCompatActivity activity, SharedPreferences sharedPreferences) {
		// 起動時は回転動作にならないので固定値の場合は個別で設定する
		mListRota = SetFileListActivity.getListRota(sharedPreferences);
		if (!SetCommonActivity.getForceTradOldViewRotate(sharedPreferences)) {
			return;
		}
		deviceOrientation = -1;
		switch (mListRota) {
			case 1:
				RotateMain(activity, 0, mListRota);
				break;
			case 2:
				RotateMain(activity ,270, mListRota);
				break;
			case 6:
				RotateMain(activity, 180, mListRota);
				break;
			case 7:
				RotateMain(activity, 90, mListRota);
				break;
		}
		orientationEventListener = new OrientationEventListener(activity) {
			// 傾きセンサーの角度を得る
			public void onOrientationChanged(int orientation) {
				RotateMain(activity, orientation, mListRota);
			}
		};
	}

	public static void SetOrientationEventListenerEnable(SharedPreferences sharedPreferences) {
		if (!SetCommonActivity.getForceTradOldViewRotate(sharedPreferences) || orientationEventListener == null) {
			return;
		}
		orientationEventListener.enable();
	}

	public static void SetOrientationEventListenerDisable(SharedPreferences sharedPreferences) {
		if (!SetCommonActivity.getForceTradOldViewRotate(sharedPreferences) || orientationEventListener == null) {
			return;
		}
		orientationEventListener.disable();
	}

	/**
	 * 画面の設定が変更された時に発生します。
	 *
	 * @param newConfig
	 *            - 新しい設定。
	 */
	@Override
	public void onConfigurationChanged(@NonNull Configuration newConfig) {
		super.onConfigurationChanged(newConfig);
		if (rootLayout != null) {
			rootLayout.post(() -> {
				if (mTabMode) {
					// 矢印の表示/非表示状態を新しい画面幅に合わせて再更新
					if (isWebStyle && tabScrollView != null) {
						updateWebStyleArrows(tabScrollView, leftArrow, rightArrow);
					}
					else if (tabLayout != null) {
						updateTabArrows(tabLayout, leftArrow, rightArrow);
					}
				}
			});
		}
	}

	public ActivityResultLauncher<Intent> startForResult = registerForActivityResult(
			new ActivityResultContracts.StartActivityForResult(),
			new ActivityResultCallback<ActivityResult>() {
				@Override
				public void onActivityResult(ActivityResult result) {
					if(result.getResultCode() == RESULT_OK && result.getData() != null){
						Intent data = result.getData();
					}
				}
			});

	// 親のActivityを再生成させるため設定から呼び出される
	public static void setChangeTheme() {
		mChangeTheme = true;
	}

	// 画面遷移が戻ってきた時の通知
	protected void onActivityResult(int requestCode, int resultCode, Intent data) {
		super.onActivityResult(requestCode, resultCode, data);
		int logLevel = Logcat.LOG_LEVEL_WARN;
		Logcat.d(logLevel, "開始します. requestCode=" + requestCode + ", resultCode=" + resultCode);

		switch (requestCode) {
			case DEF.REQUEST_CODE_ACTION_OPEN_DOCUMENT:
				// PICKERのURI取得
				if (resultCode == RESULT_OK) {
					Uri uri = null;
					if (data != null) {
						uri = data.getData();
						Logcat.d(logLevel, "DEF.DOCUMENT_PROVIDER_REQUEST_CODE uri=" + uri);
						// 権限の永続化
						Intent intent = getIntent();
						final int takeFlags =
								(Intent.FLAG_GRANT_READ_URI_PERMISSION
										| Intent.FLAG_GRANT_WRITE_URI_PERMISSION);
						// Check for the freshest data.
						getContentResolver().takePersistableUriPermission(uri, takeFlags);
						if (mEditServerDialog != null) {
							Logcat.d(logLevel, "mEditServerDialog != null");
							mEditServerDialog.setProvider(uri.toString());
						}

						mURI = uri.toString();
						mPath = "";
						FileData fileData = new FileData(mActivity, mURI);

						Logcat.d(logLevel, "ファイルをオープンします. mURI=" + mURI + ", name=" + fileData.getName());
						openFile(fileData, "");

					}
				}
				return;

			case DEF.REQUEST_CODE_ACTION_OPEN_DOCUMENT_TREE:
				// SAFのURI取得
				if (resultCode == RESULT_OK) {
					Uri uri = null;
					if (data != null) {
						uri = data.getData();
						Logcat.d(logLevel, "DEF.REQUEST_CODE_ACTION_OPEN_DOCUMENT_TREE uri=" + uri);
						// 権限の永続化
						Intent intent = getIntent();
						final int takeFlags =
								(Intent.FLAG_GRANT_READ_URI_PERMISSION
										| Intent.FLAG_GRANT_WRITE_URI_PERMISSION);
						// Check for the freshest data.
						getContentResolver().takePersistableUriPermission(uri, takeFlags);
						if (mEditServerDialog != null) {
							Logcat.d(logLevel, "mEditServerDialog != null");
							mEditServerDialog.setProvider(uri.toString());
						}
					}
				}
				return;

			case DEF.APP_STORAGE_ACCESS_REQUEST_CODE:
				// MANAGE_EXTERNAL_STORAGE権限取得 Android11以上
				if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
					if (Environment.isExternalStorageManager()) {
						// Permission granted. Now resume your workflow.

					}
				}
				return;

			case DEF.REQUEST_CROP:
				// クロップ完了
				if (resultCode == RESULT_OK) {
					Uri uri = data.getData();
					if (uri != null) {
						String uriStr = uri.toString();
						// 予約語が含まれている不完全なURIのみ修正
						if (uriStr.contains("#") || uriStr.contains("%") || uriStr.contains("?")) {
						// 特定文字の強制置換
						uri = Uri.parse(uriStr.replace("%", "%25").replace("#", "%23").replace("?", "%3F"));
						}
					}
					setThumb(uri);
				}
				loadThumbnail(true);
				return;

			default:

				mIsViewerLaunched = true;
				if (mShowDialogRunnable != null) {
					// まだ500ms経っていなくて予約が走る前なら、予約自体を取り消す
					mainHandler.removeCallbacks(mShowDialogRunnable);
					mShowDialogRunnable = null;
				}
				if (mNoneViewProgressDialog != null) {
					try {
						if (mNoneViewProgressDialog.isAdded()) {
							// もし既に500ms以上経っていてダイアログが表示されてしまっている場合は、安全に消す
							mNoneViewProgressDialog.dismissAllowingStateLoss();
						}
					}
					catch (Exception e) {
						e.printStackTrace();
					}
					mNoneViewProgressDialog = null;
				}
				if (mChangeTheme) {
					mChangeTheme = false;
					// 起動パラメータに追加する
					mBackupIntent.putExtra("ResumeOff", true);
					// 再起動のフラグをセット
					isSelfRestarting = true;
					// 現在のActivityを再生成する
					Intent intent = getIntent();
					intent.putExtra("IS_RESTART_KEY", true);
					finish();
					startActivity(intent);
					if (mTabMode) {
						// 矢印の表示/非表示状態を新しい画面幅に合わせて再更新
						if (isWebStyle && tabScrollView != null) {
							updateWebStyleArrows(tabScrollView, leftArrow, rightArrow);
						}
						else if (tabLayout != null) {
							updateTabArrows(tabLayout, leftArrow, rightArrow);
						}
					}
				}
				// 履歴の内容を更新する
				if (mListScreenView != null) {
					mListScreenView.updateRecordList();
				}

				// 新しいバージョンがリリースされているか確認する
				mInformation.checkRecentRelease(mHandler, false);

				if (requestCode == DEF.REQUEST_SETTING) {
					// 設定を更新
					readConfig();
					setRequestedOrientation(currentOrientation);
				}
				if (requestCode == DEF.REQUEST_IMAGE || requestCode == DEF.REQUEST_TEXT || requestCode == DEF.REQUEST_EPUB || requestCode == DEF.REQUEST_WEB || requestCode == DEF.REQUEST_EXPAND) {
					Logcat.d(logLevel, "REQUEST_IMAGE || REQUEST_TEXT || REQUEST_EPUB || REQUEST_EXPAND");
					if (resultCode == RESULT_OK && data != null) {

						Logcat.d(logLevel, "RESULT_OK. ビュワーから復帰しました.");
						// ビュワーからの復帰
						int nextopen = data.getExtras().getInt("NextOpen", -1);
						String file = data.getExtras().getString("LastFile");
						String path = data.getExtras().getString("LastPath");
						Logcat.d(logLevel, "nextopen=" + nextopen + ", file=" + file + ", path=" + path);

						if (requestCode == DEF.REQUEST_WEB) {
							// 設定を保存(ImageConfigDialog.onCreateView()と同じ補正を行う)
							boolean mGray = data.getExtras().getBoolean("Gray");
							boolean mInvert = data.getExtras().getBoolean("Invert");
							boolean mColoring = data.getExtras().getBoolean("Coloring");
							int mSharpen = data.getExtras().getInt("Sharpen", 0);
							int mBright = data.getExtras().getInt("Bright", 0);
							int mGamma = data.getExtras().getInt("Gamma", 0);
							int mContrast = data.getExtras().getInt("Contrast", 0);
							int mHue = data.getExtras().getInt("Hue", 0);
							int mSaturation = data.getExtras().getInt("Saturation", 0);
							int mKelvin = data.getExtras().getInt("Kelvin", 0);
							boolean mCheckRgbLevel = data.getExtras().getBoolean("CheckRgbLevel");
							int mRedLevel = data.getExtras().getInt("RedLevel", 0);
							int mGreenLevel = data.getExtras().getInt("GreenLevel", 0);
							int mBlueLevel = data.getExtras().getInt("BlueLevel", 0);
							boolean mIsConfSave = data.getExtras().getBoolean("IsConfSave");
							if (mIsConfSave) {
								SharedPreferences.Editor ed = mSharedPreferences.edit();
								ed.putBoolean(DEF.KEY_WEBVIEWGRAY, mGray);
								ed.putBoolean(DEF.KEY_WEBVIEWCOLORING, mColoring);
								ed.putBoolean(DEF.KEY_WEBVIEWINVERT, mInvert);
								ed.putInt(DEF.KEY_WEBVIEWSHARPEN, mSharpen);
								ed.putInt(DEF.KEY_WEBVIEWBRIGHT, mBright + 5);
								ed.putInt(DEF.KEY_WEBVIEWGAMMA, mGamma + 5);
								ed.putInt(DEF.KEY_WEBVIEWCONTRAST, mContrast / 5);
								ed.putInt(DEF.KEY_WEBVIEWHUE, mHue / 5 + 20);
								ed.putInt(DEF.KEY_WEBVIEWSATURATION, mSaturation / 5);
								ed.putInt(DEF.KEY_WEBVIEWKELVIN, mKelvin);
								ed.putBoolean(DEF.KEY_WEBVIEWCHECKRGBLEVEL, mCheckRgbLevel);
								if (mCheckRgbLevel) {
									// RGBレベルをマニュアル設定する場合のみ保存
									ed.putInt(DEF.KEY_WEBVIEWREDLEVEL, mRedLevel);
									ed.putInt(DEF.KEY_WEBVIEWGREENLEVEL, mGreenLevel);
									ed.putInt(DEF.KEY_WEBVIEWBLUELEVEL, mBlueLevel);
								}
								ed.apply();
							}
						}
						if (requestCode == DEF.REQUEST_EPUB) {
							String mReturnValue = data.getExtras().getString("ReturnValue");
							boolean mReturnMode = data.getExtras().getBoolean("ReturnMode");
							String filepath = data.getExtras().getString("FilePath");
							String user = data.getExtras().getString("User");
							String pass = data.getExtras().getString("Pass");
							SharedPreferences.Editor ed = mSharedPreferences.edit();
							if (mReturnMode) {
								ed.putString(DEF.createUrl(filepath, user, pass) + "#aozora", mReturnValue);
							}
							else {
								ed.putString(DEF.createUrl(filepath, user, pass) + "#newepub", mReturnValue);
							}
							int mFontBody = data.getExtras().getInt("FontBody", 0);
							int mFontText = data.getExtras().getInt("FontText", 0);
							int mFontInfo = data.getExtras().getInt("FontInfo", 0);
							int mMarginW = data.getExtras().getInt("MarginW", 0);
							int mMarginH = data.getExtras().getInt("MarginH", 0);
							boolean mIsConfSave = data.getExtras().getBoolean("IsConfSave");
							if (mIsConfSave) {
								ed.putInt(DEF.KEY_EP_FONTBODY, mFontBody);
								ed.putInt(DEF.KEY_EP_FONTTEXT, mFontText);
								ed.putInt(DEF.KEY_EP_FONTINFO, mFontInfo);
								ed.putInt(DEF.KEY_EP_MARGINW, mMarginW);
								ed.putInt(DEF.KEY_EP_MARGINH, mMarginH);
							}
							int server = data.getExtras().getInt("LastServer");
							String Path = data.getExtras().getString("LastPath");
							String User = data.getExtras().getString("LastUser");
							String Pass = data.getExtras().getString("LastPass");
							String filename = data.getExtras().getString("LastFile");
							String textname = data.getExtras().getString("LastText");
							int lastopen = data.getExtras().getInt("LastOpen");
							ed.putInt("LastServer", server);
							ed.putString("LastPath", Path);
							ed.putString("LastUser", User);
							ed.putString("LastPass", Pass);
							ed.putString("LastFile", filename);
							ed.putString("LastText", textname);
							ed.putInt("LastOpen", lastopen);
							ed.apply();
							// 既読位置をサーバーへ反映する(SMBサーバー上のファイルのみ対象、ベストエフォート)
							pushEpubReadPositionToServer(server, Path, filename, mReturnValue);
							// 別プロセスなので書き戻す
							jsonDialogString = data.getStringExtra("Dialog_Data");
							jsonTappatternString = data.getStringExtra("Tappattern_Data");
							jsonCustomkeyString = data.getStringExtra("Customkey_Data");
							ReadDialogSetting(mSharedPreferences, jsonDialogString);
							ReadTappatternSetting(mSharedPreferences, jsonTappatternString);
							ReadCustomKeySetting(mSharedPreferences, jsonCustomkeyString);
						}
						if (nextopen != CloseDialog.CLICK_CLOSE) {
							// 次のファイルを開く場合
							Logcat.d(logLevel, "nextopen != CloseDialog.CLICK_CLOSE");
							showNextOpenCover();
							if (mIsLoading || mFileList.getFileList() == null) {
								Logcat.d(logLevel, "mIsLoading == true");
								// リストデータがない場合は読み込むまで待つ
								mLoadListNextOpen = nextopen;
								mLoadListNextPath = path;
								mLoadListNextFile = file;
								mLoadListNextInFile = "";
								return;
							} else if (path != null && !path.equals(mPath)) {
								Logcat.d(logLevel, "mIsLoading == false, path.equals(mPath) == false");
								// パス移動後読み込み終了まで待つ
								moveFileSelect(mURI, path, file, true);
								mLoadListNextOpen = nextopen;
								mLoadListNextPath = path;
								mLoadListNextFile = file;
								mLoadListNextInFile = "";
								return;
							} else {
								Logcat.d(logLevel, "nextFileOpen");
								if (nextFileOpen(nextopen, path, file, "", RecordItem.TYPE_NONE, DEF.PAGENUMBER_NONE)) {
									// オープンできた
									return;
								}
								// リスト表示を更新
								loadListView();
							}
						} else {
							// 次のファイルを開かない場合
							Logcat.d(logLevel, "nextopen == CloseDialog.CLICK_CLOSE");
							if (!mKeepFilelistCursor) {
								// カーソル位置を保持しない
								moveFileSelect(mURI, path, file, true);
							}
							else {
								// 移動(これを入れないとカスタムURLスキームでフォルダを見失う)
								if (mCustomUrlSchemeOn) {
									mCustomUrlSchemeOn = false;
									moveFileSelect(mURI, path, true);
								}
								if (mUpdateReadingRate) {
									// ファイル一覧の座標を取得
									mListScreenView.mFileListArea.getTopRowPos();
									// ファイル一覧を更新
									moveFileSelect(mURI, path, file, true);
									// この後のファイルリスト読み込み後のリスト設定でファイル一覧の座標を復元
								}
							}
						}
					}
				}

				// オープンしない場合とオープンできなかった場合
				if (!mIsLoading && mFileList.getFileList() != null) {
					Logcat.d(logLevel, "mIsLoading == false");
					// 他画面から戻ったときは設定＆リスト更新
					// サムネイル解放
					releaseThumbnail();

					// 画面遷移によって設定反映
					if (checkConfigChange()) {
						Logcat.d(logLevel, "checkConfigChange() == true");
						// 変更されている
						// 設定の読込
						// スクロール位置は最初に戻る
						readConfig();
						refreshFileSelect();
					} else {
						Logcat.d(logLevel, "checkConfigChange() == false");
						// 設定は変更されていない
						loadThumbnail(true);
					}
				}
				break;

		}

		Logcat.d(logLevel, "終了します");
	}

	public void setThumb(Uri uri) {
		int logLevel = Logcat.LOG_LEVEL_WARN;
		Bitmap bm = null;
		long thumbID = System.currentTimeMillis();
		int thumH = DEF.calcThumbnailSize(SetFileListActivity.getThumbSizeH(mSharedPreferences));
		int thumW = DEF.calcThumbnailSize(SetFileListActivity.getThumbSizeW(mSharedPreferences));

		try {
			ContentResolver cr = getContentResolver();
			InputStream in = cr.openInputStream(uri);
			// サイズのみ取得
			BitmapFactory.Options option = new BitmapFactory.Options();
			option.inJustDecodeBounds = true;
			BitmapFactory.decodeStream(in, null, option);
			in.close();
			if (option.outHeight != -1 && option.outWidth != -1) {
				// 縮小してファイル読込
				option.inJustDecodeBounds = false;
				option.inPreferredConfig = Bitmap.Config.RGB_565;
				option.inSampleSize = DEF.calcThumbnailScale(option.outWidth, option.outHeight, thumW, thumH);
				in = cr.openInputStream(uri);
				bm = BitmapFactory.decodeStream(in, null, option);
				in.close();
			}
			if(bm == null)
				return;
		}catch(Exception e){
			Logcat.e(logLevel, "setThumb error", e);
		}

		bm = ImageAccess.resizeTumbnailBitmap(bm, thumW, thumH, ImageAccess.BMPCROP_NONE, ImageAccess.BMPMARGIN_NONE);
		if (bm != null) {
			ThumbnailLoader loader = new ThumbnailLoader(mActivity, "", "", null, thumbID, new ArrayList<FileData>(), thumW, thumH, 0, mThumbCrop, mThumbMargin, 0);
			loader.deleteThumbnailCache(DEF.relativePath(mActivity, mURI, mPath, mFileData.getName()), thumW, thumH);
			loader.setThumbnailCache(DEF.relativePath(mActivity, mURI, mPath, mFileData.getName()), bm);
			Toast.makeText(this, R.string.ThumbConfigured, Toast.LENGTH_SHORT).show();
		}
	}

	// 次のファイルを開く
	private boolean nextFileOpen(int nextopen, String path, String file, String infile, int type, int page) {
		int logLevel = Logcat.LOG_LEVEL_WARN;
		Logcat.d(logLevel, "開始します. nextopen=" + nextopen + ", path=" + path + ", file=" + file + ", infile=" + infile + ", type=" + type + ", page=" + page);
		if (tryFastNextOpen(nextopen, path, file)) {
			return true;
		}
		// 次のファイル検索をバックグラウンドで実行
		final FileData[] nextfile =  {null};
		// 次のファイル検索。書庫管理タブから開いた場合は、作品を跨いだ「一覧全体」での
		// 次/前ファイルにするため、通常のディレクトリ一覧(mFileList)の代わりに
		// mLibraryVirtualFileListを優先する(非nullの間のみ)。
		ArrayList<FileData> nextFileBaseList = (mLibraryVirtualFileList != null) ? mLibraryVirtualFileList : mFileList.getFileList();
		if (mLibraryVirtualFileList != null) {
			Logcat.w(logLevel, "書庫管理: 作品を跨いだ仮想リスト(" + mLibraryVirtualFileList.size() + "件)から次/前ファイルを検索します. nextopen=" + nextopen + ", file=" + file);
		}
		final boolean[] result = {false};
		// ファイルの検索のダイアログの表示を準備
		Resources res = mActivity.getResources();
		// ファイルの検索中はダイアログの表示をキャンセルさせないようにする
		// mNoneProgressDialogはstaticフィールドのため、nextOpenMain()がフォルダ移動(漫画⇔
		// Aria2c_DL等)を伴い、その移動先リストの読込完了が(キャッシュヒット等で)この呼び出しの
		// dismiss実行前に終わってnextFileOpen()が再帰的に呼ばれると、dismiss側がstaticフィールド
		// を読み直した時点で既に次の呼び出しが上書きした「まだshow()されていない」新しいダイアログ
		// を指してしまい、FragmentManagerに未追加のDialogFragmentをdismissしてクラッシュする。
		// そのため、このローカル変数でこの呼び出し自身のダイアログを固定して参照する。
		final CustomNoneProgressDialog noneProgressDialog = new CustomNoneProgressDialog(res.getString(R.string.searchTitle), res.getString(R.string.searchfile), mHandler);
		mNoneProgressDialog = noneProgressDialog;
		supportFragmentManager = mActivity.getSupportFragmentManager();
		// メイン画面で表示させるためハンドラを得る
		mainHandler = new Handler(Looper.getMainLooper());
		// メイン画面で表示
		mainHandler.post(() -> {
			// ダイアログの表示
			try {
				noneProgressDialog.show(supportFragmentManager, TAG);
			}
			catch (Exception e) {
				Logcat.e(logLevel, "Failed to show progress dialog: " + e.getMessage(), e);
			}
			// ダイアログ表示後にバックグラウンドスレッドで検索を実行
			ExecutorService executor = Executors.newSingleThreadExecutor();
			executor.execute(() -> {
				try {
					// 次のファイル検索
					nextfile[0] = searchNextFile(nextFileBaseList, file, nextopen);
				}
				catch (Exception e) {
					e.printStackTrace();
				}
				finally {
					// 処理が完了したらメインスレッドに戻してダイアログを閉じる
					mainHandler.post(() -> {
						try {
							if (noneProgressDialog.isAdded() && noneProgressDialog.isVisible()) {
								noneProgressDialog.dismissAllowingStateLoss();
							}
							else {
								// 万が一isAddedがまだの場合のフォールバック
								noneProgressDialog.dismissAllowingStateLoss();
							}
						}
						catch (Exception e) {
							Logcat.e(logLevel, "Failed to dismiss progress dialog: " + e.getMessage(), e);
						}
						// nextOpenMain(ネットワークアクセスを含む可能性があるため別スレッドで実行)
						ExecutorService openExecutor = Executors.newSingleThreadExecutor();
						openExecutor.execute(() -> {
							try {
								// バックグラウンドで安全に実行
								boolean openResult = nextOpenMain(nextopen, path, file, infile, type, page, nextfile[0]);
								mainHandler.post(() -> {
									result[0] = openResult;
								});
							}
							catch (Exception e) {
								Logcat.e(logLevel, "Failed in nextOpenMain background execution: " + e.getMessage(), e);
							}
						});
					});
				}
			});
		});
		return result[0];
	}

	// 指定した巻を、一覧のフォルダを移動せずに直接開く(メインスレッドで呼ぶ)。
	// lastPage=trueなら最終ページ、fromTop=trueなら既読位置を無視して先頭ページ、どちらもfalseなら既読位置から。
	private void openNextDirect(FileData fd, String dir, boolean lastPage, boolean fromTop) {
		String savedPath = mPath;
		try {
			mPath = dir;
			if (lastPage) {
				// 最終ページから開く(CLICK_HISTORY経路と同じ既読位置の書き方)
				mSharedPreferences.edit().putInt(DEF.createUrl(DEF.relativePath(mActivity, mURI, dir, fd.getName()), mServer.getUser(), mServer.getPass()), DEF.PAGENUMBER_READ).apply();
			}
			else if (fromTop) {
				markOpenFromTop(fd.getName());
			}
			releaseThumbnail();
			openFile(fd, "");
		}
		finally {
			mPath = savedPath;
		}
	}

	// ビューアを開いている間に、次の巻と前の巻を先に探して覚えておく。ビューアから「次へ/前へ」で
	// 戻ったとき、覚えた結果で即座に(一覧を描画する前に)次のビューアを開くため。
	private ArrayList<FileData> mPrefetchBase;
	private int mPrefetchBaseSize;
	private String mPrefetchFile;
	private FileData mPrefetchNext;
	private FileData mPrefetchPrev;
	private volatile boolean mPrefetchReady = false;
	private int mPrefetchToken = 0;

	private void prefetchNextPrev(final String name) {
		final ArrayList<FileData> base = (mLibraryVirtualFileList != null) ? mLibraryVirtualFileList : mFileList.getFileList();
		mPrefetchReady = false;
		if (base == null || name == null || name.isEmpty()) {
			return;
		}
		final int token = ++mPrefetchToken;
		new Thread(() -> {
			try {
				FileData next = searchNextFile(base, name, CloseDialog.CLICK_NEXT);
				FileData prev = searchNextFile(base, name, CloseDialog.CLICK_PREV);
				if (token == mPrefetchToken) {
					mPrefetchBase = base;
					mPrefetchBaseSize = base.size();
					mPrefetchFile = name;
					mPrefetchNext = next;
					mPrefetchPrev = prev;
					mPrefetchReady = true;
				}
			}
			catch (Exception e) {
				Logcat.e(Logcat.LOG_LEVEL_WARN, "prefetchNextPrev failed: " + e.getMessage(), e);
			}
		}).start();
	}

	// 先に探しておいた結果で、ダイアログやスレッドを経由せずにその場で次/前の巻を開く。
	// 開けない条件(最終ページから開く、ページ数が未確定で書庫を読む、青空文庫の判定が要る、別サーバー、
	// 一覧が変わった、等)のときはfalseを返し、従来の経路(別スレッドで探して開く)に任せる。
	private boolean tryFastNextOpen(int nextopen, String path, String file) {
		int logLevel = Logcat.LOG_LEVEL_WARN;
		boolean next = (nextopen == CloseDialog.CLICK_NEXT || nextopen == CloseDialog.CLICK_NEXTTOP);
		boolean prev = (nextopen == CloseDialog.CLICK_PREV || nextopen == CloseDialog.CLICK_PREVTOP);
		if (!next && !prev) {
			return false;
		}
		boolean top = (nextopen == CloseDialog.CLICK_NEXTTOP || nextopen == CloseDialog.CLICK_PREVTOP);
		if (!mPrefetchReady || file == null || !file.equals(mPrefetchFile)) {
			return false;
		}
		ArrayList<FileData> base = (mLibraryVirtualFileList != null) ? mLibraryVirtualFileList : mFileList.getFileList();
		if (base == null || base != mPrefetchBase || base.size() != mPrefetchBaseSize) {
			return false;
		}
		FileData target = next ? mPrefetchNext : mPrefetchPrev;
		if (target == null || target.getName() == null || target.getName().isEmpty()) {
			return false;
		}
		int type = target.getType();
		if (!((type == FileData.FILETYPE_ARC && !mAozoraZipFile) || type == FileData.FILETYPE_PDF)) {
			return false;
		}
		String dir = mPath;
		boolean fromTop = top;
		if (mLibraryVirtualFileList != null) {
			if (!mLibrarySyncSet || target.getPath() == null) {
				return false;
			}
			int sep = target.getPath().indexOf('|');
			if (sep <= 0) {
				return false;
			}
			int nextServer = Integer.parseInt(target.getPath().substring(0, sep));
			String nextDir = target.getPath().substring(sep + 1);
			if (mServer == null || mServer.getSelect() != nextServer || type != FileData.FILETYPE_ARC) {
				return false;
			}
			if (!nextDir.equals(mPath)) {
				// 別フォルダの巻は、従来どおり先頭ページから開く
				dir = nextDir;
				fromTop = true;
			}
		}
		else if (path == null || !path.equals(mPath)) {
			return false;
		}
		Logcat.w(logLevel, "次/前の巻を先読み結果で直接開きます. dir=" + dir + ", file=" + target.getName() + ", nextopen=" + nextopen);
		openNextDirect(target, dir, false, fromTop);
		return true;
	}

	// 「先頭ページで開く」指定のファイル名と指定時刻。ImageActivityが開く際に参照し、
	// ローカル/サーバーの既読位置を無視して先頭ページから開く(既読記録自体は消さない)。
	private static String sOpenFromTopFile;
	private static long sOpenFromTopTime;

	private static void markOpenFromTop(String fileName) {
		sOpenFromTopFile = fileName;
		sOpenFromTopTime = System.currentTimeMillis();
	}

	// 指定ファイルが「先頭ページで開く」指定されていれば true を返し、指定を解除する。
	// 画像ビューア以外が開かれた場合に指定が残って後の別の操作に効かないよう、10秒で失効させる。
	public static boolean consumeOpenFromTop(String fileName, boolean type) {
		// ディレクトリのみの場合は比較しない
		boolean match = (!type) ? sOpenFromTopFile != null && sOpenFromTopFile.equals(fileName)
				&& System.currentTimeMillis() - sOpenFromTopTime < 10000 : sOpenFromTopFile != null && System.currentTimeMillis() - sOpenFromTopTime < 10000;
		sOpenFromTopFile = null;
		return match;
	}

	// 次のファイルを開く(メイン)
	private boolean nextOpenMain(int nextopen, String path, String file, String infile, int type, int page, FileData nextfile) {
		int logLevel = Logcat.LOG_LEVEL_WARN;
		if (mLibraryVirtualFileList != null) {
			Logcat.w(logLevel, "書庫管理: 次/前ファイル検索結果=" + (nextfile != null ? nextfile.getName() : "無し(リスト端に到達)"));
		}

		// 書庫管理タブの仮想リスト経由の場合、次/前ファイルが現在のフォルダと別の
		// フォルダ(漫画⇔Aria2c_DL、または漫画内の別作品フォルダ)に実在することがある。
		// FileData.pathへ埋め込んだ"<サーバー番号>|<ディレクトリパス>"を読み取り、
		// 現在位置と異なればまずフォルダを移動してから(非同期のため一旦抜けて)
		// リスト読み込み完了後に自分自身を再度呼び出させる(openLibraryVolume()と同じ手順)。
		if (mLibraryVirtualFileList != null && nextfile != null && nextfile.getPath() != null && mLibrarySyncSet) {
			int sep = nextfile.getPath().indexOf('|');
			if (sep > 0) {
				int nextServer = Integer.parseInt(nextfile.getPath().substring(0, sep));
				String nextDir = nextfile.getPath().substring(sep + 1);
				boolean folderChanged = (mServer == null || mServer.getSelect() != nextServer || !nextDir.equals(mPath));
				// 同じサーバーの画像書庫なら、フォルダ移動と一覧の読み込みをせずに直接ビューアを開く
				// (書庫管理の画面を経由して一瞬見えるのを避ける)。戻ってきたときは、ビューアが返す
				// LastPathとmPathの違いで通常どおり最後に読んだ巻のフォルダへ移動する。
				if (folderChanged && mServer != null && mServer.getSelect() == nextServer
						&& nextfile.getType() == FileData.FILETYPE_ARC) {
					final String directDir = nextDir;
					final FileData directFile = nextfile;
					final boolean directLast = (nextopen == CloseDialog.CLICK_NEXTLAST || nextopen == CloseDialog.CLICK_PREVLAST);
					new Handler(Looper.getMainLooper()).post(() -> openNextDirect(directFile, directDir, directLast, !directLast));
					Logcat.w(logLevel, "書庫管理: 別フォルダの次ファイルを直接開きます. dir=" + nextDir + ", file=" + nextfile.getName());
					return true;
				}
				if (folderChanged) {
					Logcat.w(logLevel, "書庫管理: 次ファイルが別フォルダのため移動します. server=" + nextServer + ", dir=" + nextDir + ", file=" + nextfile.getName());
					// nextOpenMain()はnextFileOpen()から別スレッドで呼ばれるが、moveFileSelectFromServer()は
					// Handlerを生成するためLooperの無いスレッドでは落ちる。フォルダ移動と後続の設定はメインスレッドで行う。
					final int moveServer = nextServer;
					final String moveDir = nextDir;
					final String moveFile = nextfile.getName();
					new Handler(Looper.getMainLooper()).post(() -> {
					moveFileSelectFromServer(moveServer, moveDir);
					// moveFileSelectFromServer()内のloadListView()がmLoadListNextOpenを
					// 一旦CLICK_NONEにリセットするため、必ずこの呼び出しの「後」に設定すること。
					// ここではnextopen(CLICK_NEXTTOP等)をそのまま引き継いではいけない
					// ―― 再呼び出し時のsearchNextFile()がnextfile.getName()を「現在地」として
					// さらに次へ進めてしまい、目的の巻を1つ飛ばしてしまうため。目的のファイルは
					// 既にnextfileとして確定しているので、直接そのファイルを指すCLICK_HISTORYで
					// 開かせる(openLibraryVolume()の初回オープンと同じ経路)。
					mLoadListNextOpen = CloseDialog.CLICK_HISTORY;
					mLoadListNextPath = moveDir;
					mLoadListNextFile = moveFile;
					mLoadListNextInFile = "";
					mLoadListNextType = type;
					// CLICK_HISTORYでの再オープンは、ここで渡すページ番号がそのまま
					// SharedPreferencesの既読位置として書き込まれる(下のCLICK_HISTORYケース参照)。
					// 呼び出し元からのpageは常にDEF.PAGENUMBER_NONEであり、これをそのまま書き込むと
					// ImageActivity側の「ページ番号が負=既読なので最終ページを開く」という
					// フォールバックに引っかかり、常に最終ページが開いてしまう(実機で確認済み)。
					// 元のnextopen(先頭ページ系/最終ページ系)の意味に応じて正しいページ番号を渡す。
					switch (nextopen) {
						case CloseDialog.CLICK_NEXTLAST:
						case CloseDialog.CLICK_PREVLAST:
							mLoadListNextPage = DEF.PAGENUMBER_READ; // 最終ページを開く
							break;
						default:
							mLoadListNextPage = DEF.PAGENUMBER_UNREAD; // 先頭ページを開く
							break;
					}
					});
					// moveFileSelectFromServer()が既にリスト読み込みを開始させているため、
					// 呼び出し元による二重のloadListView()/loadThumbnail()呼び出しを避けるためtrueを返す
					// (非同期のリスト読み込み完了後、上のmLoadListNextOpenチェック経由で
					// このメソッドが再度呼ばれ、そこで実際のファイルオープンが行われる)。
					return true;
				}
			}
		}

		Editor ed = mSharedPreferences.edit();
		String user = mServer.getUser();
		String pass = mServer.getPass();

		if (nextfile != null && !nextfile.getName().isEmpty()) {
			Logcat.d(logLevel, "nextFileOpen: nextfile != null");

			switch (nextopen) {
				case CloseDialog.CLICK_PREVTOP:
				case CloseDialog.CLICK_NEXTTOP:
					// 既読位置は消さず、開く側(ImageActivity)で無視させて先頭ページから開く
					markOpenFromTop(nextfile.getName());
					break;

				case CloseDialog.CLICK_PREVLAST:
				case CloseDialog.CLICK_NEXTLAST:
					if	(nextfile.getType() == FileData.FILETYPE_TXT)	{
						int maxpage = mSharedPreferences.getInt(DEF.createUrl(DEF.relativePath(mActivity, mURI, mPath, nextfile.getName()), user, pass) + "#maxpage", DEF.PAGENUMBER_NONE);
						if	(maxpage > 0) {
							//	未読で無かった場合
							ed = mSharedPreferences.edit();
							ed.putInt(DEF.createUrl(DEF.relativePath(mActivity, mURI, mPath, nextfile.getName()), user, pass) + "#maxpage", maxpage);
							ed.putInt(DEF.createUrl(DEF.relativePath(mActivity, mURI, mPath, nextfile.getName()), user, pass), maxpage);
							ed.apply();
						} else {
							int openmode = 0;
							// ファイルリストの読み込み
							openmode = ImageManager.OPENMODE_TEXTVIEW;
							mImageMgr = new ImageManager(mActivity, DEF.relativePath(mActivity, mURI, mPath), "", user, pass, 0, mHandler, mHidden, openmode, 1);
							mImageMgr.LoadImageList(0, 0, 0, 0, 0);
							mTextMgr = new TextManager(mImageMgr, nextfile.getName(), user, pass, mHandler, mActivity, FileData.FILETYPE_TXT);
							FileSelectList.SetReadConfig(mSharedPreferences, mTextMgr);
							ed.putInt(DEF.createUrl(DEF.relativePath(mActivity, mURI, mPath, nextfile.getName()), user, pass) + "#maxpage", mTextMgr.length());
							ed.putInt(DEF.createUrl(DEF.relativePath(mActivity, mURI, mPath, nextfile.getName()), user, pass), mTextMgr.length());
							ed.apply();
							releaseManager();
						}
					}
					if (nextfile.getType() == FileData.FILETYPE_EPUB)	{
						if	(DEF.TEXT_VIEWER == mEpubViewer) {
							int maxpage = mSharedPreferences.getInt(DEF.createUrl(DEF.relativePath(mActivity, mURI, mPath, nextfile.getName()), user, pass) + "META-INF/container.xml" + "#maxpage", DEF.PAGENUMBER_NONE);
							if	(maxpage > 0) {
								//	未読で無かった場合
								ed = mSharedPreferences.edit();
								ed.putInt(DEF.createUrl(DEF.relativePath(mActivity, mURI, mPath, nextfile.getName()), user, pass) + "META-INF/container.xml" + "#maxpage", maxpage);
								ed.putInt(DEF.createUrl(DEF.relativePath(mActivity, mURI, mPath, nextfile.getName()), user, pass) + "META-INF/container.xml", maxpage);
								ed.apply();
							} else {
								int openmode = 0;
								// ファイルリストの読み込み
								openmode = ImageManager.OPENMODE_TEXTVIEW;
								mImageMgr = new ImageManager(mActivity, DEF.relativePath(mActivity, mURI, mPath), nextfile.getName(), user, pass, 0, mHandler, mHidden, openmode, 1);
								mImageMgr.LoadImageList(0, 0, 0, 0, 0);
								mTextMgr = new TextManager(mImageMgr, "META-INF/container.xml", user, pass, mHandler, mActivity, FileData.FILETYPE_EPUB);
								FileSelectList.SetReadConfig(mSharedPreferences, mTextMgr);
								ed.putInt(DEF.createUrl(DEF.relativePath(mActivity, mURI, mPath, nextfile.getName()), user, pass) + "META-INF/container.xml" + "#maxpage", mTextMgr.length());
								ed.putInt(DEF.createUrl(DEF.relativePath(mActivity, mURI, mPath, nextfile.getName()), user, pass) + "META-INF/container.xml", mTextMgr.length());
								releaseManager();
							}
						}
						else {
							int maxpage = mSharedPreferences.getInt(DEF.createUrl(DEF.relativePath(mActivity, mURI, mPath, nextfile.getName()), user, pass) + "#maxpage", DEF.PAGENUMBER_NONE);
							if	(maxpage > 0) {
								//	未読で無かった場合
								ed = mSharedPreferences.edit();
								ed.putInt(DEF.createUrl(DEF.relativePath(mActivity, mURI, mPath, nextfile.getName()), user, pass) + "#maxpage", maxpage);
								ed.putInt(DEF.createUrl(DEF.relativePath(mActivity, mURI, mPath, nextfile.getName()), user, pass), maxpage);
								ed.apply();
							} else {
								int openmode = 0;
								// ファイルリストの読み込み
								openmode = ImageManager.OPENMODE_VIEW;
								mImageMgr = new ImageManager(mActivity, DEF.relativePath(mActivity, mURI, mPath), nextfile.getName(), user, pass, 0, mHandler, mHidden, openmode, 1);
								mImageMgr.LoadImageList(0, 0, 0, 0, 0);
								FileSelectList.SetReadConfig(mSharedPreferences, mTextMgr);
								ed.putInt(DEF.createUrl(DEF.relativePath(mActivity, mURI, mPath, nextfile.getName()), user, pass) + "#maxpage", mImageMgr.length());
								ed.putInt(DEF.createUrl(DEF.relativePath(mActivity, mURI, mPath, nextfile.getName()), user, pass), mImageMgr.length());
								releaseManager();
							}
						}
						ed.apply();
					}
					if (nextfile.getType() == FileData.FILETYPE_ARC
							|| nextfile.getType() == FileData.FILETYPE_PDF){
						int maxpage = mSharedPreferences.getInt(DEF.createUrl(DEF.relativePath(mActivity, mURI, mPath, nextfile.getName()), user, pass) + "#maxpage", DEF.PAGENUMBER_NONE);
						if	(maxpage > 0) {
							//	未読で無かった場合
							ed = mSharedPreferences.edit();
							ed.putInt(DEF.createUrl(DEF.relativePath(mActivity, mURI, mPath, nextfile.getName()), user, pass) + "#maxpage", maxpage);
							ed.putInt(DEF.createUrl(DEF.relativePath(mActivity, mURI, mPath, nextfile.getName()), user, pass), maxpage);
							ed.apply();
						} else {
							int openmode = 0;
							// ファイルリストの読み込み
							openmode = ImageManager.OPENMODE_VIEW;
							int filesort = SetImageActivity.getFileSort(mSharedPreferences);
							mImageMgr = new ImageManager(this.mActivity, DEF.relativePath(mActivity, mURI, mPath), nextfile.getName(), user, pass, filesort, mHandler, mHidden, openmode, 1);
							mImageMgr.LoadImageList(0, 0, 0, 0, 0);
							if (mImageMgr.length() > 0) {
								ed = mSharedPreferences.edit();
								//	最大ページ数を設定する
								ed.putInt(DEF.createUrl(DEF.relativePath(mActivity, mURI, mPath, nextfile.getName()), user, pass) + "#maxpage", mImageMgr.length());
								ed.putInt(DEF.createUrl(DEF.relativePath(mActivity, mURI, mPath, nextfile.getName()), user, pass), mImageMgr.length() + mImageMgr.length() * 100000);
								ed.apply();
							}
							releaseManager();
						}
					}
					// ディレクトリも対象にする
					if (nextfile.getType() == FileData.FILETYPE_DIR) {
						int maxpage = mSharedPreferences.getInt(DEF.createUrl(DEF.relativePath(mActivity, mURI, mPath, nextfile.getName()), user, pass) + "#maxpage", DEF.PAGENUMBER_NONE);
						if	(maxpage > 0) {
							//	未読で無かった場合
							ed = mSharedPreferences.edit();
							ed.putInt(DEF.createUrl(DEF.relativePath(mActivity, mURI, mPath, nextfile.getName()), user, pass) + "#maxpage", maxpage);
							ed.putInt(DEF.createUrl(DEF.relativePath(mActivity, mURI, mPath, nextfile.getName()), user, pass), maxpage);
							ed.apply();
						}
						else {
							int openmode = 0;
							// ファイルリストの読み込み
							openmode = ImageManager.OPENMODE_VIEW;
							mImageMgr = new ImageManager(this.mActivity, DEF.relativePath(mActivity, mURI, mPath), nextfile.getName(), user, pass, 0, mHandler, mHidden, openmode, 1);
							mImageMgr.LoadImageList(0, 0, 0, 0, 0);
							if (mImageMgr.length() > 0) {
								ed = mSharedPreferences.edit();
								//	最大ページ数を設定する
								ed.putInt(DEF.createUrl(DEF.relativePath(mActivity, mURI, mPath, nextfile.getName()), user, pass) + "#maxpage", mImageMgr.length());
								ed.putInt(DEF.createUrl(DEF.relativePath(mActivity, mURI, mPath, nextfile.getName()), user, pass), mImageMgr.length() + mImageMgr.length() * 100000);
								ed.apply();
							}
							releaseManager();
						}
					}
					updateListView();
					break;

				case CloseDialog.CLICK_BOOKMARK:
				case CloseDialog.CLICK_HISTORY:
					if (page == DEF.PAGENUMBER_UNREAD && !file.isEmpty() && !FileData.isText(infile) && !FileData.isEpubSub(infile)) {
						// 先頭ページから開く指定(書庫管理の巻またぎ等)。既読位置は書き換えず、開く側で無視させる
						markOpenFromTop(file);
					}
					else if (!file.isEmpty()) {
						if (FileData.isText(infile) || FileData.isEpubSub(infile)) {
							ed.putInt(DEF.createUrl(DEF.relativePath(mActivity, mURI, mPath, file), user, pass) + infile, page);
						}
						else {
							ed.putInt(DEF.createUrl(DEF.relativePath(mActivity, mURI, mPath, file), user, pass), page);
						}
					} else {
						ed.putInt(DEF.createUrl(DEF.relativePath(mActivity, mURI, mPath, file), user, pass), page);
					}
					ed.apply();
					break;
			}

			if (nextopen != CloseDialog.CLICK_CANCEL && nextopen != CloseDialog.CLICK_CLOSE) {
				Logcat.d(logLevel, "nextFileOpen: nextopen != CloseDialog.CLICK_CANCEL && nextopen != CloseDialog.CLICK_CLOSE");

				if (openFile(nextfile, infile)) {
					// サムネイル解放
					releaseThumbnail();
					return true;
				}
			}
		}
		else {
			Logcat.d(logLevel, "nextFileOpen: nextfile == null");
			if (file !=null && !file.isEmpty() && FileAccess.isDirectory(mActivity, DEF.relativePath(mActivity, path, file), user, pass)) {
				Logcat.d(logLevel, "nextFileOpen: IS DIRECTORY: " + file);
				if (nextopen != CloseDialog.CLICK_CANCEL && nextopen != CloseDialog.CLICK_CLOSE) {
					Logcat.d(logLevel, "nextFileOpen: nextopen != CloseDialog.CLICK_CANCEL && nextopen != CloseDialog.CLICK_CLOSE");

					if (openFile(nextfile, infile)) {
						// サムネイル解放
						releaseThumbnail();
						return true;
					}
				}
			}
		}
		// 次のファイルを開けなかった(リストの端など): 一覧画面を見せる
		hideNextOpenCover();
		return false;
	}

	// 設定の読み込み
	private void readConfig() {
		int logLevel = Logcat.LOG_LEVEL_WARN;
		Logcat.d(logLevel, "開始します");

		// 色の設定
		mDirColor = SetFileColorActivity.getDirColor(mSharedPreferences);
		mBefColor = SetFileColorActivity.getBefColor(mSharedPreferences);
		mNowColor = SetFileColorActivity.getNowColor(mSharedPreferences);
		mAftColor = SetFileColorActivity.getAftColor(mSharedPreferences);
		mRrbColor = SetFileColorActivity.getRrbColor(mSharedPreferences);
		mImgColor = SetFileColorActivity.getImgColor(mSharedPreferences);
		mTxtColor = SetFileColorActivity.getTxtColor(mSharedPreferences);
		mInfColor = SetFileColorActivity.getInfColor(mSharedPreferences);
		mBakColor = SetFileColorActivity.getBakColor(mSharedPreferences);
		mBsfColor = SetFileColorActivity.getBsfColor(mSharedPreferences);
		mBseColor = SetFileColorActivity.getBseColor(mSharedPreferences);
		mFifColor = SetFileColorActivity.getFifColor(mSharedPreferences);
		mFibColor = SetFileColorActivity.getFibColor(mSharedPreferences);
		mTabColor = SetFileColorActivity.getTabColor(mSharedPreferences);

		mTitColor = SetFileColorActivity.getTitColor(mSharedPreferences);
		mTibColor = SetFileColorActivity.getTibColor(mSharedPreferences);
		mTldColor = SetFileColorActivity.getTldColor(mSharedPreferences);
		mTlbColor = SetFileColorActivity.getTlbColor(mSharedPreferences);
		mMrkColor = SetFileColorActivity.getMrkColor(mSharedPreferences);
		mCurColor = SetFileColorActivity.getCurColor(mSharedPreferences);

		mSortMode = SetFileListActivity.getListSort(mSharedPreferences);
		mFontTitle = DEF.calcFontPix(SetFileListActivity.getFontTitle(mSharedPreferences), mDensity);
		mFontMain = DEF.calcFontPix(SetFileListActivity.getFontMain(mSharedPreferences), mDensity);
		mFontSub = DEF.calcFontPix(SetFileListActivity.getFontSub(mSharedPreferences), mDensity);
		mFontTile = DEF.calcFontPix(SetFileListActivity.getFontTile(mSharedPreferences), mDensity);
		mItemMargin = DEF.calcSpToPix(SetFileListActivity.getItemMargin(mSharedPreferences), mDensity);

		mTapExpand = SetFileListActivity.getTapExpand(mSharedPreferences);

		mListRota = SetFileListActivity.getListRota(mSharedPreferences);
		mRevtRota = SetCommonActivity.getReverseRotate(mSharedPreferences);

		mBackMode = SetFileListActivity.getBackMode(mSharedPreferences);
		mStartServer = SetFileListActivity.getStartServer(mSharedPreferences);
		// mThumbnail = SetFileListActivity.getThumbnail(mSharedPreferences);
		mThumbSizeW = DEF.calcThumbnailSize(SetFileListActivity.getThumbSizeW(mSharedPreferences));
		mThumbSizeH = DEF.calcThumbnailSize(SetFileListActivity.getThumbSizeH(mSharedPreferences));
		mListThumbSizeH = DEF.calcThumbnailSize(SetFileListActivity.getListThumbSizeH(mSharedPreferences));
		mThumbNum = SetFileListActivity.getThumbCacheNum(mSharedPreferences);
		mThumbCrop = SetFileListActivity.getThumbCrop(mSharedPreferences);
		mThumbMargin = SetFileListActivity.getThumbMargin(mSharedPreferences);
		mRotateBtn = DEF.RotateBtnList[SetCommonActivity.getRotateBtn(mSharedPreferences)];
		mClearTop = SetFileListActivity.getCrearTop(mSharedPreferences);
		mShowExt = SetFileListActivity.getExtension(mSharedPreferences);
		mSplitFilename = SetFileListActivity.getSplitFilename(mSharedPreferences);
		mMaxLines = SetFileListActivity.getMaxLines(mSharedPreferences);
		mThumbSort = SetFileListActivity.getThumbnailSort(mSharedPreferences);
		mParentMove = SetFileListActivity.getParentMove(mSharedPreferences);
		mShowDelMenu = SetFileListActivity.getFileDelMenu(mSharedPreferences);
		mShowRenMenu = SetFileListActivity.getFileRenMenu(mSharedPreferences);
		mKeepSortShuffle = SetFileListActivity.getKeepSortShuffle(mSharedPreferences);
		mKeepFilelistCursor = SetFileListActivity.getKeepFilelistCursor(mSharedPreferences);
		mUpdateReadingRate = SetFileListActivity.getUpdateReadingRate(mSharedPreferences);

		mHidden = SetCommonActivity.getHiddenFile(mSharedPreferences);

		mResumeOpen = SetImageText.getResumeOpen(mSharedPreferences); // 戻るキーで確認メッセージ
		mResumeOpenNoMessage = SetImageText.getResumeOpenNoMessage(mSharedPreferences);

		// mToolbarShow =
		// SetFileListActivity.getShowToolbar(mSharedPreferences); // ツールバー表示
		mToolbarSize = DEF.calcToolbarPix(SetFileListActivity.getToolbarSize(mSharedPreferences), mDensity); // ツールバーサイズ(px)
		mToolbarLabel = SetFileListActivity.getToolbarName(mSharedPreferences);

		// mSelectorShow =
		// SetRecorderActivity.getShowSelector(mSharedPreferences); // セレクタ表示
		mBookmarkSyncSet = SetBookmarkSyncActivity.getBookmarkSyncEanble(mSharedPreferences);
		mReadPositionSyncSet = SetBookmarkSyncActivity.getReadPositionSyncEnable(mSharedPreferences);
		mHistorySyncSet = SetBookmarkSyncActivity.getHistorySyncEnable(mSharedPreferences);
		if (mReadPositionSyncSet) {
			// 圏外でサーバーへ送れなかった既読位置を、通信できる状態であれば送る
			ReadPositionSyncClient.flushAllPendingAsync(this, mSharedPreferences);
		}
		mLibrarySyncSet = SetBookmarkSyncActivity.getLibrarySyncEnable(mSharedPreferences);
		mEverythingSet = SetEverythingActivity.getEverythingEanble(mSharedPreferences);
		mListType = SetRecorderActivity.getListTypes(mSharedPreferences);
		Logcat.d(logLevel, "mListType.length=" + mListType.length);

		mHistCount = DEF.calcSaveNum(SetRecorderActivity.getHistNum(mSharedPreferences));
		mLocalSave = SetRecorderActivity.getRecLocal(mSharedPreferences);
		mSambaSave = SetRecorderActivity.getRecServer(mSharedPreferences);

		mUseThumbnailTap = SetFileListActivity.getThumbnailTap(mSharedPreferences);	// サムネイルタップで長押しメニューの有効化フラグ
		mDuration = DEF.calcMSec100(SetFileListActivity.getMenuLongTap(mSharedPreferences));

		mEpubViewer = SetFileListActivity.getEpubViewer(mSharedPreferences);
		mEpubThumb = SetEpubActivity.getEpubThumb(mSharedPreferences);
		mEpubWebView = SetEpubActivity.getEpubWebView(mSharedPreferences);

		mImageDispMode = SetImageActivity.getInitView(mSharedPreferences); // 表示モード(NORMAL/DUAL/HALF/縦横で切替)
		mTextDispMode = SetTextActivity.getInitView(mSharedPreferences); // 表示モード(DUAL/HALF/SERIAL)
		mImageViewRota = SetImageActivity.getViewRota(mSharedPreferences);
		mImageTopSingle = SetImageActivity.getTopSingle(mSharedPreferences);

		// リストモードの設定
		mListMode = (short) mSharedPreferences.getInt(DEF.KEY_LISTMODE, FileListArea.LISTMODE_LIST);
		mThumbnail = mSharedPreferences.getBoolean(DEF.KEY_THUMBNAIL, false);

		mForceNotice = SetCommonActivity.getForceHideStatusBar(mSharedPreferences);
		mImmForce = SetCommonActivity.getForceHideNavigationBar(mSharedPreferences);
		mProgressbarMode = SetFileListActivity.getProgressBarMode(mSharedPreferences);
		mFilter = SetFileListActivity.getMarkerFilterOn(mSharedPreferences);
		mApplyDir = SetFileListActivity.getMarkerDirOn(mSharedPreferences);
		mFileOnly = SetFileListActivity.getMarkerFileOnlyOn(mSharedPreferences);
		mFolderOnly = SetFileListActivity.getMarkerFolderOnlyOn(mSharedPreferences);
		mSkipGetThumbnail = SetFileListActivity.getSkipGetThumbnail(mSharedPreferences);
		mAozoraZipFile = SetFileListActivity.getAozoraZipFile(mSharedPreferences);
		mAozoraTextFile = SetFileListActivity.getAozoraTextFile(mSharedPreferences);
		mThumbnailGrid = SetFileListActivity.getThumbnailGrid(mSharedPreferences);
		mSkipUpdateFileList = SetFileListActivity.getSkipUpdateFileList(mSharedPreferences);
		mOpenImageHtmlFile = SetFileListActivity.getOpenImageHtmlFile(mSharedPreferences);
		mOpenImageTextFile = SetFileListActivity.getOpenImageTextFile(mSharedPreferences);
		mBackgroundDownloadImageFile = SetFileListActivity.getBackgroundDownloadImageFile(mSharedPreferences);
		mTabMode = SetFileListActivity.getTabMode(mSharedPreferences);
		mTabSize = SetFileListActivity.getTabSize(mSharedPreferences) + DEF.MIN_TABSEEK;
		isWebStyle = (SetFileListActivity.getTabStyle(mSharedPreferences) == 0) ? true : false;
		isTabAtBottom = (SetFileListActivity.getTabLayout(mSharedPreferences) == 0) ? false : true;
		mTabRestore = SetFileListActivity.getTabRestore(mSharedPreferences);
		mSmbAccessSwitch = SetServerMessageBlockActivity.getSMBCallbackMode(mSharedPreferences);
		SmbFileAccess.setSmbAccessSwitch(mSmbAccessSwitch);
		mCancelFileListDialog = SetFileListActivity.getCancelFileListDialog(mSharedPreferences);
		mSkipSortFilelist = SetFileListActivity.getSkipSortFilelist(mSharedPreferences);
		mResolvePageKey = SetFileListActivity.getResolvePageKey(mSharedPreferences);
		mLoadWithFallback = SetFileListActivity.getLoadWithFallback(mSharedPreferences);
		mWebServerStart = SetWebServerActivity.getWebServerStart(mSharedPreferences);
		mWebServerIcon = SetWebServerActivity.getWebServerIcon(mSharedPreferences);
		mSearchSettingIcon = SetFileListActivity.getSearchSettingIcon(mSharedPreferences);
		mmEncryption = SetFileListActivity.getArchivePasswordIcon(mSharedPreferences);

		if (!mListRotaChg) {
			// 手動で切り替えていない
			DEF.setRotationAll(this, mListRota);
		}
		Logcat.d(logLevel, "終了します");
	}

	// 設定の変更チェック
	private boolean checkConfigChange() {
		// 色の設定
		if (mDirColor != SetFileColorActivity.getDirColor(mSharedPreferences)) {
			return true;
		}
		if (mBefColor != SetFileColorActivity.getBefColor(mSharedPreferences)) {
			return true;
		}
		if (mNowColor != SetFileColorActivity.getNowColor(mSharedPreferences)) {
			return true;
		}
		if (mAftColor != SetFileColorActivity.getAftColor(mSharedPreferences)) {
			return true;
		}
		if (mRrbColor != SetFileColorActivity.getRrbColor(mSharedPreferences)) {
			return true;
		}
		if (mBsfColor != SetFileColorActivity.getBsfColor(mSharedPreferences)) {
			return true;
		}
		if (mBseColor != SetFileColorActivity.getBseColor(mSharedPreferences)) {
			return true;
		}
		if (mFifColor != SetFileColorActivity.getFifColor(mSharedPreferences)) {
			return true;
		}
		if (mFibColor != SetFileColorActivity.getFibColor(mSharedPreferences)) {
			return true;
		}
		if (mImgColor != SetFileColorActivity.getImgColor(mSharedPreferences)) {
			return true;
		}
		if (mTxtColor != SetFileColorActivity.getTxtColor(mSharedPreferences)) {
			return true;
		}
		if (mInfColor != SetFileColorActivity.getInfColor(mSharedPreferences)) {
			return true;
		}
		if (mBakColor != SetFileColorActivity.getBakColor(mSharedPreferences)) {
			return true;
		}
		if (mMrkColor != SetFileColorActivity.getMrkColor(mSharedPreferences)) {
			return true;
		}
		if (mCurColor != SetFileColorActivity.getCurColor(mSharedPreferences)) {
			return true;
		}
		if (mTitColor != SetFileColorActivity.getTitColor(mSharedPreferences)) {
			return true;
		}
		if (mTibColor != SetFileColorActivity.getTibColor(mSharedPreferences)) {
			return true;
		}
		if (mTldColor != SetFileColorActivity.getTldColor(mSharedPreferences)) {
			return true;
		}
		if (mTlbColor != SetFileColorActivity.getTlbColor(mSharedPreferences)) {
			return true;
		}
		if (mTabColor != SetFileColorActivity.getTabColor(mSharedPreferences)) {
			return true;
		}
		if (mSortMode != SetFileListActivity.getListSort(mSharedPreferences)) {
			return true;
		}
		if (mFontTitle != DEF.calcFontPix(SetFileListActivity.getFontTitle(mSharedPreferences), mDensity)) {
			return true;
		}
		if (mFontMain != DEF.calcFontPix(SetFileListActivity.getFontMain(mSharedPreferences), mDensity)) {
			return true;
		}
		if (mFontSub != DEF.calcFontPix(SetFileListActivity.getFontSub(mSharedPreferences), mDensity)) {
			return true;
		}
		if (mFontTile != DEF.calcFontPix(SetFileListActivity.getFontTile(mSharedPreferences), mDensity)) {
			return true;
		}
		if (mListRota != SetFileListActivity.getListRota(mSharedPreferences)) {
			return true;
		}
		// ツールバー表示(mToolbarShow)は常に true で設定値を読んでいないため比べない.
		// 比べると、設定をオフにしているとき一覧に戻るたびに「変更あり」となり、スクロール位置が先頭に戻っていた
		if (mToolbarSize != DEF.calcToolbarPix(SetFileListActivity.getToolbarSize(mSharedPreferences), mDensity)) { // ツールバーサイズ(px)
			return true;
		}
		if (mToolbarLabel != SetFileListActivity.getToolbarName(mSharedPreferences)) {
			return true;
		}
		if (mListThumbSizeH != DEF.calcThumbnailSize(SetFileListActivity.getListThumbSizeH(mSharedPreferences))) {
			return true;
		}
		if (mThumbSizeW != DEF.calcThumbnailSize(SetFileListActivity.getThumbSizeW(mSharedPreferences))) {
			return true;
		}
		if (mThumbSizeH != DEF.calcThumbnailSize(SetFileListActivity.getThumbSizeH(mSharedPreferences))) {
			return true;
		}
		if (mThumbNum != SetFileListActivity.getThumbCacheNum(mSharedPreferences)) {
			return true;
		}
		if (mThumbCrop != SetFileListActivity.getThumbCrop(mSharedPreferences)) {
			return true;
		}
		if (mThumbMargin != SetFileListActivity.getThumbMargin(mSharedPreferences)) {
			return true;
		}
		if (mBackMode != SetFileListActivity.getBackMode(mSharedPreferences)) {
			return true;
		}
		if (mStartServer != SetFileListActivity.getStartServer(mSharedPreferences)) {
			return true;
		}
		if (mRotateBtn != DEF.RotateBtnList[SetCommonActivity.getRotateBtn(mSharedPreferences)]) {
			return true;
		}
		// ツールバー表示は比べない(上と同じ理由)
		if (mHidden != SetCommonActivity.getHiddenFile(mSharedPreferences)) {
			return true;
		}
		if (mItemMargin != DEF.calcSpToPix(SetFileListActivity.getItemMargin(mSharedPreferences), mDensity)) {
			return true;
		}
		if (mTapExpand != SetFileListActivity.getTapExpand(mSharedPreferences)) {
			return true;
		}
		if (mShowExt != SetFileListActivity.getExtension(mSharedPreferences)) {
			return true;
		}
		if (mSplitFilename != SetFileListActivity.getSplitFilename(mSharedPreferences)) {
			return true;
		}
		if (mMaxLines != SetFileListActivity.getMaxLines(mSharedPreferences)) {
			return true;
		}
		if (mThumbSort != SetFileListActivity.getThumbnailSort(mSharedPreferences)) {
			return true;
		}
		if (mParentMove != SetFileListActivity.getParentMove(mSharedPreferences)) {
			return true;
		}
		if (mShowDelMenu != SetFileListActivity.getFileDelMenu(mSharedPreferences)) {
			return true;
		}
		if (mShowRenMenu != SetFileListActivity.getFileRenMenu(mSharedPreferences)) {
			return true;
		}
		if (mDuration != DEF.calcMSec100(SetFileListActivity.getMenuLongTap(mSharedPreferences))) {
			return true;
		}
		if (mEpubViewer != SetFileListActivity.getEpubViewer(mSharedPreferences)) {
			return true;
		}
		if (mEpubThumb != SetEpubActivity.getEpubThumb(mSharedPreferences)) {
			return true;
		}
		short[] listtype = SetRecorderActivity.getListTypes(mSharedPreferences);
		if (mListType.length != listtype.length) {
			return true;
		}
		else {
			for (int i = 0; i < mListType.length; i++) {
				if (mListType[i] != listtype[i]) {
					return true;
				}
			}
		}
		if (mUseThumbnailTap != SetFileListActivity.getThumbnailTap(mSharedPreferences)) {
			return true;
		}

		// リストモードの設定
		if (mListMode != (short) mSharedPreferences.getInt(DEF.KEY_LISTMODE, FileListArea.LISTMODE_LIST)){
			return true;
		}
		if (mThumbnail != mSharedPreferences.getBoolean(DEF.KEY_THUMBNAIL, false)) {
			return true;
		}

		return false;
	}

	// リストモード切替
	private void ChangListmode() {
		int select = 0;
		select = (mListMode == FileListArea.LISTMODE_LIST ? 0 : 2) + (mThumbnail ? 0 : 1);
		select++;
		if (select > 3) {
			select = 0;
		}
		switch (select) {
			case 0: {
				// サムネイルあり
				if (!mThumbnail) {
					mThumbnail = true;
				}
				mListMode = FileListArea.LISTMODE_LIST;
				break;
			}
			case 1: {
				// サムネイルなし
				if (mThumbnail) {
					mThumbnail = false;
				}
				mListMode = FileListArea.LISTMODE_LIST;
				break;
			}
			case 2: {
				// サムネイルあり
				if (!mThumbnail) {
					mThumbnail = true;
				}
				mListMode = FileListArea.LISTMODE_TILE;
				break;
			}
			default: {
				// サムネイルなし
				if (mThumbnail) {
					mThumbnail = false;
				}
				mListMode = FileListArea.LISTMODE_TILE;
				break;
			}
		}
		// 表示を反映
		mListScreenView.setListMode(mListMode);
		mListScreenView.setThumbnail(mThumbnail, mThumbSizeW, mThumbSizeH, mListThumbSizeH);
		mListScreenView.notifyUpdate(RecordList.TYPE_FILELIST);
		saveListMode(true);
		loadThumbnail(true);
	}

	// 画面の表示方向の切り替え
	private void SetRotate() {
		if (mListRota == DEF.ROTATE_ALL_PORTRAIT || mListRota == DEF.ROTATE_ALL_LANDSCAPE || mListRota == DEF.ROTATE_ALL_REVERSE_PORTRAIT || mListRota == DEF.ROTATE_ALL_REVERSE_LANDSCAPE) {
			int rotate = ActivityInfo.SCREEN_ORIENTATION_PORTRAIT;
			switch (mListRota) {
				case DEF.ROTATE_ALL_PORTRAIT:
					// 縦固定の場合
					if (getRequestedOrientation() == ActivityInfo.SCREEN_ORIENTATION_PORTRAIT || getRequestedOrientation() == ActivityInfo.SCREEN_ORIENTATION_REVERSE_PORTRAIT) {
						// 横にする
						if (mRevtRota) {
							// 横固定(上下反転)
							rotate = ActivityInfo.SCREEN_ORIENTATION_REVERSE_LANDSCAPE;
						}
						else {
							// 横固定
							rotate = ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE;
						}
					}
					else {
						// 縦固定
						rotate = ActivityInfo.SCREEN_ORIENTATION_PORTRAIT;
					}
					break;
				case DEF.ROTATE_ALL_LANDSCAPE:
					// 横固定の場合
					if (getRequestedOrientation() == ActivityInfo.SCREEN_ORIENTATION_PORTRAIT || getRequestedOrientation() == ActivityInfo.SCREEN_ORIENTATION_REVERSE_PORTRAIT) {
						// 横固定
						rotate = ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE;
					}
					else {
						// 縦にする
						if (mRevtRota) {
							// 縦固定(上下反転)
							rotate = ActivityInfo.SCREEN_ORIENTATION_REVERSE_PORTRAIT;
						}
						else {
							// 縦固定
							rotate = ActivityInfo.SCREEN_ORIENTATION_PORTRAIT;
						}
					}
					break;
				case DEF.ROTATE_ALL_REVERSE_PORTRAIT:
					// 縦固定(上下反転)の場合
					if (getRequestedOrientation() == ActivityInfo.SCREEN_ORIENTATION_PORTRAIT || getRequestedOrientation() == ActivityInfo.SCREEN_ORIENTATION_REVERSE_PORTRAIT) {
						// 横にする
						if (mRevtRota) {
							// 横固定(上下反転)
							rotate = ActivityInfo.SCREEN_ORIENTATION_REVERSE_LANDSCAPE;
						}
						else {
							// 横固定
							rotate = ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE;
						}
					}
					else {
						// 縦固定(上下反転)
						rotate = ActivityInfo.SCREEN_ORIENTATION_REVERSE_PORTRAIT;
					}
					break;
				case DEF.ROTATE_ALL_REVERSE_LANDSCAPE:
					// 横固定(上下反転)の場合
					if (getRequestedOrientation() == ActivityInfo.SCREEN_ORIENTATION_PORTRAIT || getRequestedOrientation() == ActivityInfo.SCREEN_ORIENTATION_REVERSE_PORTRAIT) {
						// 横固定(上下反転)
						rotate = ActivityInfo.SCREEN_ORIENTATION_REVERSE_LANDSCAPE;
					}
					else {
						// 縦にする
						if (mRevtRota) {
							// 縦固定(上下反転)
							rotate = ActivityInfo.SCREEN_ORIENTATION_REVERSE_PORTRAIT;
						}
						else {
							// 縦固定
							rotate = ActivityInfo.SCREEN_ORIENTATION_PORTRAIT;
						}
					}
					break;
			}
			setRequestedOrientation(rotate);
			mListRotaChg = true;
		}
	}

	private boolean mEnterDown = false;

	// ハードウェアキーの設定
	private void SetHardwareKey(int keycode, int keydata) {

		switch (keydata) {
			case DEF.TAP_FILELIST_NOSELECT:
				break;
			case DEF.TAP_FILELIST_BACK:
				if (isLibraryDrilldownShown()) {
					// 書庫管理の巻一覧では、作品一覧に戻る
					leaveLibraryDrilldown();
					break;
				}
				int listtype = mListScreenView.getListType();
				if(listtype != RecordList.TYPE_FILELIST){
					// サムネイルを読み込ませる
					loadThumbnail(true);
					switchFileList(); // ファイルリストをアクティブ化
					break;
				}

				// ジェスチャーナビゲーションのBack操作中に長押し判定が発生していた場合にキャンセルする
				if (mTouchArea == ListScreenView.AREATYPE_FILELIST) {
					mListScreenView.mFileListArea.cancelOperation();
				} else if (mTouchArea == ListScreenView.AREATYPE_DIRLIST) {
					mListScreenView.mDirListArea.cancelOperation();
				} else if (mTouchArea == ListScreenView.AREATYPE_SERVERLIST) {
					mListScreenView.mServerListArea.cancelOperation();
				} else if (mTouchArea == ListScreenView.AREATYPE_FAVOLIST) {
					mListScreenView.mFavoListArea.cancelOperation();
				} else if (mTouchArea == ListScreenView.AREATYPE_HISTLIST) {
					mListScreenView.mHistListArea.cancelOperation();
				}

				if (mBackMode == BACKMODE_EXIT) {
					checkExitTimer();
					break;
				}
				else if (mBackMode == BACKMODE_PARENT) {
					// 親ディレクトリに移動
					if (mPath.equals("/")) {
						// アプリ終了
						checkExitTimer();
						break;
					}
					moveParentDir();
					mExitBackTimer = 0;

					switchFileList(); // ファイルリストをアクティブ化
				}
				else if (mBackMode == BACKMODE_HISTORY) {
					HistoryData data = mPathHistory.pop();
					String uri;
					if (data == null) {
						// 最初のディレクトリ
						checkExitTimer();
						break;
					}
					else if (data.mCode == null || data.mCode.length() <= 0) {
						mServer.select(DEF.INDEX_LOCAL);
						uri = "";
						setServerPortPassiveMode(mServer);
					}
					else {
						if (!mServer.select(data.mCode)) {
							mExitBackTimer = 0;
							break;
						}
						uri = mServer.getURI();
						setServerPortPassiveMode(mServer);
					}
					moveFileSelect(uri, data.mPath, data.mTopIndex, false);
					mExitBackTimer = 0;

					switchFileList(); // ファイルリストをアクティブ化
				}
				break;
			case DEF.TAP_FILELIST_ENTER:
				if (!mEnterDown) {
					mListScreenView.moveCursor(KeyEvent.KEYCODE_ENTER, true);
					mEnterDown = true;
				}
				break;
			case DEF.TAP_FILELIST_LEFT:
				mListScreenView.moveCursor(KeyEvent.KEYCODE_DPAD_LEFT, true);
				break;
			case DEF.TAP_FILELIST_RIGHT:
				mListScreenView.moveCursor(KeyEvent.KEYCODE_DPAD_RIGHT, true);
				break;
			case DEF.TAP_FILELIST_UP:
				mListScreenView.moveCursor(KeyEvent.KEYCODE_DPAD_UP, true);
				break;
			case DEF.TAP_FILELIST_DOWN:
				mListScreenView.moveCursor(KeyEvent.KEYCODE_DPAD_DOWN, true);
				break;
			case DEF.TAP_FILELIST_HOME:
				mListScreenView.moveCursor(KeyEvent.KEYCODE_MOVE_HOME, true);
				break;
			case DEF.TAP_FILELIST_END:
				mListScreenView.moveCursor(KeyEvent.KEYCODE_MOVE_END, true);
				break;
			case DEF.TAP_FILELIST_PARENT_DIR:
				// 親ディレクトリに移動
				if (!mPath.equals("/")) {
					moveParentDir();
				}
				break;
			case DEF.TAP_FILELIST_SELECT_LIST:
				// リストを選択
				mListScreenView.switchListType(false);
				break;
			case DEF.TAP_FILELIST_MOVELISTUP:
				mListScreenView.moveListUp(mMarker.length() > 0);
				break;
			case DEF.TAP_FILELIST_MOVELISTDOWN:
				mListScreenView.moveListDown(mMarker.length() > 0);
				break;
			case DEF.TAP_FILELIST_REFRESH:
				// リスト表示更新
				SafFileAccess.InitRelativePath();
				mFileList.FlushFileList();
				loadListView();
				break;
			case DEF.TAP_FILELIST_CHANGELISTMODE:
				// リストモード切替
				ChangListmode();
				break;
			case DEF.TAP_FILELIST_ENDAPP:
				// アプリ終了
				finishApplication();
				break;
			case DEF.TAP_FILELIST_ROTATE:
				// リスト表示方向の切り替え
				SetRotate();
				break;
			default:
				break;
		}
	}

	@Override
	public boolean dispatchKeyEvent(KeyEvent event) {

		int code = event.getKeyCode();

		int found_code = -1;
		int keydata;
		// 登録されているハードウェアキーを探す
		for (int i = 0; i < DEF.KEYCODE_INDEX.length; i++) {
			if (DEF.KEYCODE_INDEX[i] == code) {
				found_code = i;
				break;
			}
		}
		if (found_code == -1) {
			keydata = 0;
			// ハードウェアキーが見つからない場合はカスタムキーの中から探す
			for (int i = 0; i < DEF.KEY_CODE_CUSTOM_MAX; i++) {
				if (TouchPanelView.LoadCustomkeyCode(mSharedPreferences, i) == code) {
					// 見つかった場合はハードウェアキーの設定を取り出す
					// カスタムキーは末尾から追加されているの長さ分を加算する
					keydata = SetHardwareFileListKeyActivity.GetHardwareKeySetData(mSharedPreferences, DEF.KEYCODE_INDEX.length + i + 1);
					if (keydata != 0) {
						// 設定があれば終了
						// 無ければ他のカスタムキーを探す
						break;
					}
				}
			}
		}
		else {
			// ハードウェアキーの設定を取り出す
			keydata = SetHardwareFileListKeyActivity.GetHardwareKeySetData(mSharedPreferences, found_code + 1);
		}

		found_code = -1;
		// 戻るキー設定があるかどうかを確認する
		for (int i = 0; i < (DEF.KEYCODE_INDEX.length + DEF.KEY_CODE_CUSTOM_MAX) ; i++) {
			if (SetHardwareFileListKeyActivity.GetHardwareKeySetData(mSharedPreferences, i + 1) == DEF.TAP_BACK) {
				// 戻る設定があれば処理を委ねる
				found_code = 0;
				break;
			}
		}
		if (found_code == -1 && code == DEF.KEYCODE_BACK) {
			// 戻る設定が無くてコードが戻るキーだった場合はシステム設定にする
			// 戻るキーが無かった場合に破綻しないようにする
			keydata = 0;
		}
		extkeydata = keydata;

		int keycode = event.getKeyCode();
		if (event.getAction() == KeyEvent.ACTION_DOWN) {
			if (keydata == 0) {
				// システム設定の場合
				switch (keycode) {
					case KeyEvent.KEYCODE_ENTER:
					case KeyEvent.KEYCODE_DPAD_CENTER:
						if (!mEnterDown) {
							mListScreenView.moveCursor(keycode, true);
							mEnterDown = true;
						}
						break;
					case KeyEvent.KEYCODE_DPAD_UP:
					case KeyEvent.KEYCODE_DPAD_DOWN:
					case KeyEvent.KEYCODE_DPAD_LEFT:
					case KeyEvent.KEYCODE_DPAD_RIGHT:
					case KeyEvent.KEYCODE_MOVE_END:
					case KeyEvent.KEYCODE_MOVE_HOME:
						mListScreenView.moveCursor(keycode, true);
						break;
					case KeyEvent.KEYCODE_DEL:
						// 親ディレクトリに移動
						if (!mPath.equals("/")) {
							moveParentDir();
						}
						break;
					case KeyEvent.KEYCODE_SPACE:
						// リストを選択
						mListScreenView.switchListType(false);
						break;
					case KeyEvent.KEYCODE_ESCAPE:
					case KeyEvent.KEYCODE_BACK:
						if (Build.VERSION.SDK_INT >= 36 && keycode == KeyEvent.KEYCODE_BACK) {
							// Android16以降の戻るキーの場合は予測型戻るジェスチャーに委ねる(ランチャーからの戻るキーの呼び出しに対応)
							return true;
						}
						if (isLibraryDrilldownShown()) {
							// 書庫管理の巻一覧では、作品一覧に戻る
							leaveLibraryDrilldown();
							return true;
						}
						int listtype = mListScreenView.getListType();
						if(listtype != RecordList.TYPE_FILELIST){
							// サムネイルを読み込ませる
							loadThumbnail(true);
							switchFileList(); // ファイルリストをアクティブ化
							return true;
						}

						// ジェスチャーナビゲーションのBack操作中に長押し判定が発生していた場合にキャンセルする
						if (mTouchArea == ListScreenView.AREATYPE_FILELIST) {
							mListScreenView.mFileListArea.cancelOperation();
						} else if (mTouchArea == ListScreenView.AREATYPE_DIRLIST) {
							mListScreenView.mDirListArea.cancelOperation();
						} else if (mTouchArea == ListScreenView.AREATYPE_SERVERLIST) {
							mListScreenView.mServerListArea.cancelOperation();
						} else if (mTouchArea == ListScreenView.AREATYPE_FAVOLIST) {
							mListScreenView.mFavoListArea.cancelOperation();
						} else if (mTouchArea == ListScreenView.AREATYPE_HISTLIST) {
							mListScreenView.mHistListArea.cancelOperation();
						}

						if (mBackMode == BACKMODE_EXIT) {
							checkExitTimer();
							return true;
						}
						else if (mBackMode == BACKMODE_PARENT) {
							// 親ディレクトリに移動
							if (mPath.equals("/")) {
								// アプリ終了
								checkExitTimer();
								return true;
							}
							moveParentDir();
							mExitBackTimer = 0;

							switchFileList(); // ファイルリストをアクティブ化
							return true;
						}
						else if (mBackMode == BACKMODE_HISTORY) {
							HistoryData data = mPathHistory.pop();
							String uri;
							if (data == null) {
								// 最初のディレクトリ
								checkExitTimer();
								return true;
							}
							else if (data.mCode == null || data.mCode.length() <= 0) {
								mServer.select(DEF.INDEX_LOCAL);
								uri = "";
								setServerPortPassiveMode(mServer);
							}
							else {
								if (!mServer.select(data.mCode)) {
									mExitBackTimer = 0;
									return true;
								}
								uri = mServer.getURI();
								setServerPortPassiveMode(mServer);
							}
							moveFileSelect(uri, data.mPath, data.mTopIndex, false);
							mExitBackTimer = 0;

							switchFileList(); // ファイルリストをアクティブ化
							return true;
						}
						break;
					case KeyEvent.KEYCODE_CAMERA:
					case KeyEvent.KEYCODE_FOCUS:
						if (mRotateBtn == 0) {
							break;
						}
						else if (keycode != mRotateBtn) {
							return true;
						}
						// 画面の表示方向の切り替え
						SetRotate();
						return true;
					case KeyEvent.KEYCODE_VOLUME_UP:
					case KeyEvent.KEYCODE_PAGE_UP:
						mListScreenView.moveListUp(mMarker.length() > 0);
						return true;
					case KeyEvent.KEYCODE_VOLUME_DOWN:
					case KeyEvent.KEYCODE_PAGE_DOWN:
						mListScreenView.moveListDown(mMarker.length() > 0);
						return true;
					default:
						break;
				}
			}
			else {
				// 通常設定の場合
				if (Build.VERSION.SDK_INT >= 36 && keycode == KeyEvent.KEYCODE_BACK) {
					// Android16以降の戻るキーの場合は予測型戻るジェスチャーに委ねる(ランチャーからの戻るキーの呼び出しに対応)
					return true;
				}
				// ハードウェアキーの設定
				SetHardwareKey(keycode, keydata);
				return true;
			}
		}
		else if (event.getAction() == KeyEvent.ACTION_UP) {
			switch (keydata) {
				case DEF.HARDWARE_NONE:
					// システム設定の場合
					switch (keycode) {
						case KeyEvent.KEYCODE_BACK:
							if (mBackMode == BACKMODE_PARENT || mBackMode == BACKMODE_HISTORY) {
								// 上へ又は履歴移動のときのUPは何もしない
								return true;
							}
							break;
						case KeyEvent.KEYCODE_ENTER:
						case KeyEvent.KEYCODE_DPAD_CENTER:
							if (mEnterDown) {
								mListScreenView.moveCursor(keycode, false);
							}
							mEnterDown = false;
							return true;
						default:
							break;
					}
				default:
					// 通常設定の場合
					if (keydata == DEF.TAP_FILELIST_ENTER) {
						if (mEnterDown) {
							mListScreenView.moveCursor(KeyEvent.KEYCODE_ENTER, false);
						}
						mEnterDown = false;
					}
					return true;
			}
		}
		// 自動生成されたメソッド・スタブ
		return super.dispatchKeyEvent(event);
	}

	private void checkExitTimer() {
		// 一度目はトーストのみ
		long now = System.currentTimeMillis();
		if (mExitBackTimer == 0 || mExitBackTimer > now || mExitBackTimer + DEF.MILLIS_EXITTIME < now) {
			// 初回 || タイマーカンスト || 3秒以上経過
			Resources res = getResources();
			Toast.makeText(this, res.getString(R.string.backEnd), Toast.LENGTH_SHORT).show();
			mExitBackTimer = System.currentTimeMillis();
		}
		else {
			finishApplication();
		}
		return;
	}

	// Activityの破棄
	protected void onDestroy() {
		super.onDestroy();
		mSharedPreferences.unregisterOnSharedPreferenceChangeListener(this);
		if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
			if (mainHandler != null) {
				// 画面ロックのタイムアウト処理(timeoutRunnable)を取り除く
				mainHandler.removeCallbacks(timeoutRunnable);
			}
		}

		// サムネイルスレッド終了
		if (mThumbnailLoader != null) {
			mThumbnailLoader.breakThread();
			mThumbnailLoader = null;
		}
		// ファイルリスト読み込みダイアログの表示スレッドを停止
		FileSelectList.ExitmMultiThread();
		// 他のダイアログの表示スレッドを中断させる
		threadstartcheck = true;
		threadstartcheck2 = true;
		threadstartcheck3 = true;
		threadstartcheck4 = true;
		if (!isSelfRestarting) {
			// アプリの終了でWeb共有が有効の場合はサービスを止める
			if (mWebServerEnable) stopWebServerService();
		}
		return;
	}

	/**
	 * ダイアログのレイアウトを指定する
	 */
	// ActivityクラスのonCreateDialogをオーバーライド
	@Override
	protected Dialog onCreateDialog(int id) {
		int logLevel = Logcat.LOG_LEVEL_WARN;
		Dialog dialog = null;
		AlertDialog.Builder dialogBuilder = new AlertDialog.Builder(this, R.style.MyDialog);
		switch (id) {
			case DEF.MESSAGE_FILE_DELETE:
				dialogBuilder.setTitle("ファイル削除");
				dialogBuilder.setMessage(R.string.delMsg);
				dialogBuilder.setPositiveButton(R.string.btnOK, new DialogInterface.OnClickListener() {
					public void onClick(DialogInterface dialog, int whichButton) {
						// ファイル削除
						if (mFileData != null) {
							String user = mServer.getUser();
							String pass = mServer.getPass();
							String uri = DEF.relativePath(mActivity, mURI, mPath, mFileData.getName());
							Logcat.d(logLevel, "ファイルを削除します: " + uri);
							try {
								boolean isDeleted = FileAccess.delete(mActivity, uri, user, pass);
								if (isDeleted) {
									// 削除できていたら画面から消す
									Logcat.d(logLevel, "ファイルを削除できました。");
									int topindex = mListScreenView.mFileListArea.getTopIndex();
									// ファイルリストをフラッシュ
									SafFileAccess.InitRelativePath();
									mFileList.FlushFileList();
									loadListView(topindex);
									String file = DEF.createUrl(uri, user, pass);
									Editor ed = mSharedPreferences.edit();
									ed.remove(file + "#date");
									ed.remove(file + "#maxpage");
									ed.remove(file);
									ed.remove(file + "META-INF/container.xml" + "#maxpage");
									ed.remove(file + "META-INF/container.xml");
									ed.remove(file + "#newepub");
									ed.remove(file + "#aozora");
									ed.remove(file + "#encryption");
									ed.remove(file + "_password");
									ed.apply();
									ThumbnailLoader.deleteThumbnailCache(uri, mThumbSizeW, mThumbSizeH);
								}
								else {
									Logcat.e(logLevel, getResources().getString(R.string.delErrorMsg));
									Toast.makeText(mActivity, mActivity.getText(R.string.delErrorMsg) + "\n" + DEF.relativePath(mActivity, mURI, mPath, mFileData.getName()), Toast.LENGTH_LONG).show();
								}
							} catch (FileAccessException e) {
								Toast.makeText(mActivity, e.getLocalizedMessage(), Toast.LENGTH_LONG).show();
							}
							mFileData = null;
						}
						dialog.dismiss();
					}
				});
				dialogBuilder.setNegativeButton(R.string.btnCancel, new DialogInterface.OnClickListener() {
					public void onClick(DialogInterface dialog, int whichButton) {
						mFileData = null;
					}
				});
				dialog = dialogBuilder.create();
				break;
			case DEF.MESSAGE_RECORD_DELETE:
				dialogBuilder.setTitle("dummy");
				dialogBuilder.setMessage(R.string.delBmMsg);
				dialogBuilder.setPositiveButton(R.string.btnOK, new DialogInterface.OnClickListener() {
					@Override
					public void onClick(DialogInterface dialog, int whichButton) {
						// ブックマーク削除
						int listtype = mListScreenView.getListType();
						ArrayList<RecordItem> recordList = mListScreenView.getList(listtype);
						if (recordList != null && 0 <= mSelectPos && mSelectPos < recordList.size()) {
							RecordItem deletedItem = recordList.get(mSelectPos);
							recordList.remove(mSelectPos);
							RecordList.update(recordList, listtype);
							mListScreenView.notifyUpdate(listtype);

							// SMBサーバー上の栞/履歴であれば、削除をサーバーへも同期する
							if (listtype == RecordList.TYPE_BOOKMARK && deletedItem.getServer() != DEF.INDEX_LOCAL && mBookmarkSyncSet) {
								String host = new ServerSelect(mSharedPreferences, mActivity).getHost(deletedItem.getServer());
								BookmarkSyncClient.pushDelete(mActivity, deletedItem, host, mSharedPreferences);
							}
							else if (listtype == RecordList.TYPE_HISTORY && deletedItem.getServer() != DEF.INDEX_LOCAL && mHistorySyncSet) {
								String host = new ServerSelect(mSharedPreferences, mActivity).getHost(deletedItem.getServer());
								HistorySyncClient.pushDelete(mActivity, deletedItem, host, mSharedPreferences);
							}
						}
						dialog.dismiss();
					}
				});
				dialogBuilder.setNegativeButton(R.string.btnCancel, new DialogInterface.OnClickListener() {
					public void onClick(DialogInterface dialog, int whichButton) {
						// dialog.cancel();
					}
				});
				dialog = dialogBuilder.create();
				break;
			case DEF.MESSAGE_DOWNLOAD:
				dialogBuilder.setTitle("Download");
				dialogBuilder.setMessage("");
				dialogBuilder.setPositiveButton(R.string.btnOK, new DialogInterface.OnClickListener() {
					public void onClick(DialogInterface dialog, int whichButton) {
						if (mFileData != null) {
							// ダウンロード開始
							String user = mServer.getUser();
							String pass = mServer.getPass();
							DownloadDialog dlg = new DownloadDialog(mActivity, R.style.MyDialog, mURI, mPath, user, pass, mFileData.getName(), mServer.getPath(DEF.INDEX_LOCAL));
							dlg.show();
							mFileData = null;
						}
						dialog.dismiss();
					}
				});
				dialogBuilder.setNegativeButton(R.string.btnCancel, new DialogInterface.OnClickListener() {
					public void onClick(DialogInterface dialog, int whichButton) {
						mFileData = null;
						dialog.dismiss();
					}
				});
				dialog = dialogBuilder.create();
				break;
			case DEF.MESSAGE_SHORTCUT: {
				Resources res = getResources();
				String title = res.getString(R.string.scTitle);
				String message = res.getString(R.string.scMsg);

				mTextInputDialog = new TextInputDialog(mActivity, R.style.MyDialog, title, null, message, null, new TextInputDialog.SearchListener() {
					@Override
					public void onSearch(String title) {
						// ショートカットに持たせるインテントの内容
						// ここでは MainActというクラスをACTION_VIEWで呼び出すという内容
						Intent shortcutIntent = new Intent(Intent.ACTION_VIEW);
						shortcutIntent.setClassName(mActivity, FileSelectActivity.class.getName());
						shortcutIntent.putExtra("Path", mPath);
						// shortcutIntent.putExtra("Server", mServer.getCode());
						shortcutIntent.putExtra("ServerSelect", mServer.getSelect());
						shortcutIntent.putExtra("File", "");
						// 強制的にショートカットの設定を読みこませる
						mClearTop = SetFileListActivity.getCrearTop(mSharedPreferences);
						if (mClearTop) {
							shortcutIntent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
						}

						// ショートカットをHOMEに作成する
						if (android.os.Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
							// Android 8 O API26 以降
							Icon icon = Icon.createWithResource(mActivity, R.drawable.comittonxx);
							ShortcutInfo shortcut = new ShortcutInfo.Builder(mActivity, title)
									.setShortLabel(title)
									.setLongLabel(title)
									.setIcon(icon)
									.setIntent(shortcutIntent)
									.build();
							ShortcutManager shortcutManager = getSystemService(ShortcutManager.class);
							shortcutManager.requestPinShortcut(shortcut, null); // フツーのショートカット
							// shortcutManager.addDynamicShortcuts(Arrays.asList(shortcut)); // ダイナミックショートカット
						}
						else {
							// Android 7以前
							Intent intent = new Intent();

							intent.putExtra(Intent.EXTRA_SHORTCUT_INTENT, shortcutIntent);
							intent.putExtra(Intent.EXTRA_SHORTCUT_NAME, title);
							Parcelable iconResource = Intent.ShortcutIconResource.fromContext(mActivity, R.drawable.icon);
							intent.putExtra(Intent.EXTRA_SHORTCUT_ICON_RESOURCE, iconResource);
							intent.setAction("com.android.launcher.action.INSTALL_SHORTCUT");
							sendBroadcast(intent);
						}
					}

					@Override
					public void onCancel() {
						// キャンセル処理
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
			case DEF.MESSAGE_MARKER: {

				mMarkerInputDialog = new MarkerInputDialog(mActivity, R.style.MyDialog, mMarker, mFilter, mApplyDir, mFileOnly, mFolderOnly, new MarkerInputDialog.SearchListener() {
					@Override
					public void onSearch(String text, boolean filter, boolean applyDir, boolean fileOnly, boolean folderOnly) {
						if (text.isEmpty()) {
							Toast.makeText(mActivity, R.string.searchJumpNoText, Toast.LENGTH_SHORT).show();
						}
						updateMarker(text, filter, applyDir, fileOnly, folderOnly);
					}

					@Override
					public void onCancel() {
						// 検索文字列クリア
						updateMarker("", mFilter, mApplyDir, mFileOnly, mFolderOnly);
					}

					@Override
					public void onClose() {
						// 終了
						mMarkerInputDialog = null;
					}
				});
				mMarkerInputDialog.show();
				break;
			}
			case DEF.MESSAGE_FILE_RENAME: {
				Resources res = getResources();
				String title = res.getText(R.string.renTitle).toString();
				String notice = res.getText(R.string.renMsg).toString();
				String fromfile = mFileData.getName();
				int filetype = mFileData.getType();
				int index;
				if (filetype == FileData.FILETYPE_PARENT) {
					break;
				}
				else if (filetype == FileData.FILETYPE_DIR) {
					// ディレクトリは最後の"/"を除去
					if (!fromfile.endsWith("/")) {
						break;
					}
					index = fromfile.length() - 1;
				}
				else {
					// ファイルは拡張子を除去
					index = fromfile.lastIndexOf('.');
					if (index < 0) {
						break;
					}
				}
				fromfile = fromfile.substring(0, index);

				mTextInputDialog = new TextInputDialog(mActivity, R.style.MyDialog, title, fromfile, notice, fromfile, new TextInputDialog.SearchListener() {
					@Override
					public void onSearch(String filename) {
						// ファイルリネーム
						if (mFileData != null) {
							String user = mServer.getUser();
							String pass = mServer.getPass();
							String fromfile = mFileData.getName();
							int index;
							int filetype = mFileData.getType();
							if (filetype != FileData.FILETYPE_DIR) {
								// ファイルは拡張子を除去
								index = fromfile.lastIndexOf('.');
								if (index < 0) {
									return;
								}
								// 拡張子をつける
								filename = filename + fromfile.substring(index);
							}
							try {
								String uri = DEF.relativePath(mActivity, mURI, mPath);
								Logcat.d(logLevel, "ファイル名を変更します: uri=" + uri);
								boolean ret = FileAccess.renameTo(mActivity, uri, fromfile, filename, user, pass);
								if (filetype == FileData.FILETYPE_DIR) {
									filename = filename + "/";
								}
								if (ret) {
									// 表示するファイル名を変更する
									mFileData.setName(mActivity, filename);
									mFileData = null;
									updateListView();

									// 既読情報の名前を変更する
									String fromUri = DEF.relativePath(mActivity, mURI, mPath, fromfile);
									String toUri = DEF.relativePath(mActivity, mURI, mPath, filename);
									String from = DEF.createUrl(fromUri, user, pass);
									String to = DEF.createUrl(toUri, user, pass);

									Editor ed = mSharedPreferences.edit();
									try {
										// エラーで落ちる可能性があるためtry～catchで囲む
										int nowdate = mSharedPreferences.getInt(from + "#date", 0);
										if (nowdate != 0) {
											ed.putInt(to + "#date", nowdate);
										}
										int maxpage = mSharedPreferences.getInt(from + "#maxpage", DEF.PAGENUMBER_NONE);
										if (maxpage != DEF.PAGENUMBER_NONE) {
											ed.putInt(to + "#maxpage", maxpage);
										}
										int state = mSharedPreferences.getInt(from, DEF.PAGENUMBER_UNREAD);
										if (state != DEF.PAGENUMBER_UNREAD) {
											ed.putInt(to, state);
										}
										int maxpage_epub = mSharedPreferences.getInt(from + "META-INF/container.xml" + "#maxpage", DEF.PAGENUMBER_NONE);
										if (maxpage_epub != DEF.PAGENUMBER_NONE) {
											ed.putInt(to + "META-INF/container.xml" + "#maxpage", maxpage_epub);
										}
										int state_epub = mSharedPreferences.getInt(from + "META-INF/container.xml", DEF.PAGENUMBER_UNREAD);
										if (state_epub != DEF.PAGENUMBER_UNREAD) {
											ed.putInt(to + "META-INF/container.xml", state_epub);
										}
									}
									catch (Exception e) {
									}
									try {
										// エラーで落ちる可能性があるためtry～catchで囲む
										String result = mSharedPreferences.getString(from + "#newepub", null);
										if (result != null) {
											ed.putString(to + "#newepub", result);
										}
										result = mSharedPreferences.getString(from + "#aozora", null);
										if (result != null) {
											ed.putString(to + "#aozora", result);
										}
										result = mSharedPreferences.getString(from + "#encryption", null);
										if (result != null) {
											ed.putString(to + "#encryption", result);
										}
										result = mSharedPreferences.getString(from + "_password", null);
										if (result != null) {
											ed.putString(to + "_password", result);
										}
									}
									catch (Exception e) {
									}
									ed.remove(from + "#date");
									ed.remove(from + "#maxpage");
									ed.remove(from);
									ed.remove(from + "META-INF/container.xml" + "#maxpage");
									ed.remove(from + "META-INF/container.xml");
									ed.remove(from + "#newepub");
									ed.remove(from + "#aozora");
									ed.remove(from + "#encryption");
									ed.remove(from + "_password");
									ed.apply();
									ThumbnailLoader.renameThumbnailCache(fromUri, toUri, mThumbSizeW, mThumbSizeH);
								}
								else {
									Logcat.e(logLevel, mActivity.getText(R.string.renameErrorMsg) + ": " + DEF.relativePath(mActivity, mURI, mPath, fromfile));
									Toast.makeText(mActivity, mActivity.getText(R.string.renameErrorMsg) + "\n" + DEF.relativePath(mActivity, mURI, mPath, fromfile), Toast.LENGTH_LONG).show();
								}
							} catch (FileAccessException e) {
								Toast.makeText(mActivity, e.getClass().getSimpleName() + ": " + e.getLocalizedMessage(), Toast.LENGTH_LONG).show();
							}
						}
					}

					@Override
					public void onCancel() {
						// 検索文字列クリア
						mFileData = null;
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
			case DEF.MESSAGE_RESUME: {
				int svrindex = DEF.INDEX_LOCAL;
				try {
					svrindex = mSharedPreferences.getInt("LastServer", DEF.INDEX_LOCAL);
				} catch (Exception ex) {
					break;
				}
				int lastView = mSharedPreferences.getInt("LastOpen", -1);
				String path = mSharedPreferences.getString("LastPath", "");
				String lastFile = mSharedPreferences.getString("LastFile", "");
				String lastText = mSharedPreferences.getString("LastText", "");
				String lastImage = mSharedPreferences.getString("LastImage", "");
				String uri = "";
				String packageName = this.getPackageName();
				if (path.contains("/" + packageName + "/cache/")) {
					// キャッシュフォルダは除外する
					// ダイアログ終了
					break;
				}
				if (svrindex != DEF.INDEX_LOCAL) {
					ServerSelect server = new ServerSelect(mSharedPreferences, this);
					server.select(svrindex);
					uri = server.getURI();
				}
				Logcat.d(logLevel, "DEF.MESSAGE_RESUME: uri=" + uri + ", lastView=" + lastView + ", path=" + path + ", lastFile=" + lastFile + ", lastText=" + lastText + ", lastImage=" + lastImage);

				Resources res = getResources();
				String msg = res.getString(R.string.rsMsg) + "\n\n" + uri + path;
				if (lastView == DEF.LASTOPEN_TEXT && !lastText.isEmpty()) {
					if (!lastText.equals("META-INF/container.xml")) {
						msg += "\n" + lastText;
					}
					else {
						msg += "\n" + lastFile;
					}
				}
				else if (lastView == DEF.LASTOPEN_IMAGE && !lastImage.isEmpty()) {
					msg += "\n" + lastImage;
				}
				else {
					msg += "\n" + lastFile;
				}
				if (mTabMode && (!mURI.equals(uri) || !mPath.equals(path) || svrindex != mServer.getSelect())) {
					msg += "\n\n" + res.getString(R.string.tabMsg);
					dialogBuilder.setIcon(android.R.drawable.ic_dialog_alert);
				}
				dialogBuilder.setTitle(R.string.rsTitle);
				dialogBuilder.setMessage(msg);

				dialogBuilder.setPositiveButton(R.string.rsBtnYes, new DialogInterface.OnClickListener() {
					public void onClick(DialogInterface dialog, int whichButton) {
						int lastView = mSharedPreferences.getInt("LastOpen", -1);
						int server = mSharedPreferences.getInt("LastServer", DEF.INDEX_LOCAL);
						String path = mSharedPreferences.getString("LastPath", "");
						String lastFile = mSharedPreferences.getString("LastFile", "");
						String lastText = mSharedPreferences.getString("LastText", "");
						String lastImage = mSharedPreferences.getString("LastImage", "");

						// 起動処理失敗回数をリセット
						if (mInitialize != 0) {
							SharedPreferences.Editor ed = mSharedPreferences.edit();
							ed.putInt(DEF.KEY_INITIALIZE, 0);
							ed.apply();
							mInitialize = 0;
						}

						// ダイアログ終了
						dialog.dismiss();

						// データを利用
						if (lastView == DEF.LASTOPEN_TEXT) {
							if (!lastFile.isEmpty()) {
								// 最後に開いていた圧縮ファイル展開
								// 圧縮ファイルを設定
								mLoadListNextFile = lastFile;
								mLoadListNextPath = path;
								mLoadListNextInFile = lastText;
							} else {
								// 最後に開いたテキストオープン
								mLoadListNextFile = lastText;
								mLoadListNextPath = path;
							}
						} else if (lastView == DEF.LASTOPEN_IMAGE) {
							if (!lastImage.isEmpty()) {
								mLoadListNextFile = lastImage;
								mLoadListNextPath = path;
								mLoadListNextInFile = lastImage;
							}
							else {
								mLoadListNextFile = lastFile;
								mLoadListNextPath = path;
								mLoadListNextInFile = "";
							}
						}

						moveFileSelectFromServer(server, mLoadListNextPath);
						mLoadListNextOpen = CloseDialog.CLICK_LASTOPEN;
					}

				});
				dialogBuilder.setNegativeButton(R.string.rsBtnNo, new DialogInterface.OnClickListener() {
					public void onClick(DialogInterface dialog, int whichButton) {
						mFileData = null;
					}
				});
				dialog = dialogBuilder.create();
				break;
			}
			case DEF.MESSAGE_RESETLOCAL:{
				Logcat.d(logLevel, "ローカルのパスリセットのダイアログを表示します.");
				int serverindex = mSelectRecord.getServer(); // サーバーのキーインデックス
				ServerSelect server = new ServerSelect(mSharedPreferences, this);

				dialogBuilder.setMessage(R.string.resetLocal);
				dialogBuilder.setPositiveButton(R.string.btnOK, new DialogInterface.OnClickListener() {
					public void onClick(DialogInterface dialog, int whichButton) {
						// ローカルの場合はストレージルートにリセット
						String path = Environment.getExternalStorageDirectory().getAbsolutePath() + '/';
						//path = DEF.getBaseDirectory();
						server.select(serverindex);
						server.setPath(path);
						mSelectRecord.setPath(path);
						mListScreenView.notifyUpdate(RecordList.TYPE_SERVER);

						ArrayList<RecordItem> recordList = mListScreenView.getList(RecordList.TYPE_SERVER);
						RecordList.update(recordList, RecordList.TYPE_SERVER);
					}
				});
				dialogBuilder.setNegativeButton(R.string.btnCancel, new DialogInterface.OnClickListener() {
					public void onClick(DialogInterface dialog, int whichButton) {
						/* キャンセル処理 */
					}
				});
				dialog = dialogBuilder.create();
				break;
			}
			case DEF.MESSAGE_EDITSERVER:{
				Logcat.d(logLevel, "サーバー情報の編集ダイアログを表示します.");
				int serverindex = mSelectRecord.getServer(); // サーバーのキーインデックス
				mEditServerDialog = new EditServerDialog(mActivity, R.style.MyDialog, serverindex, new EditServerDialog.SearchListener() {
					@Override
					public void onSearch(int accessType, String name, String host, String user, String pass, String path, String provider, String dispName, boolean pasv, String port) {
						int listtype = RecordList.TYPE_SERVER;
						// リストのデータを更新
						mSelectRecord.setAccessType(accessType);
						mSelectRecord.setServerName(name);
						mSelectRecord.setHost(host);
						mSelectRecord.setUser(user);
						mSelectRecord.setPass(pass);
						mSelectRecord.setPath(path);
						mSelectRecord.setProvider(provider);
						mSelectRecord.setDispName(dispName);
						mSelectRecord.setPasv(pasv);
						mSelectRecord.setPort(port);

						ArrayList<RecordItem> recordList = mListScreenView.getList(listtype);
						RecordList.update(recordList, listtype);
						mListScreenView.notifyUpdate(listtype);
					}

					@Override
					public void onCancel() {
						// キャンセル処理
					}

					@Override
					public void onClose() {
						// 終了
						mEditServerDialog = null;
					}
				});
				mEditServerDialog.show();
				break;
			}
			case DEF.MESSAGE_WEBSHAREICON: {
				// Web共有の開始・停止
				Resources res = getResources();
				String title = res.getString(R.string.WebShareDialogTitle);
				String message = SetWebServerActivity.getStatusinfo(this, mSharedPreferences);
				String okmassage = (!getWebServerEnable()) ? res.getString(R.string.StartService) : res.getString(R.string.StopService);
				// ダイアログのインスタンスを生成
				WebShareIconDialog webshaicondialog = new WebShareIconDialog(this, R.style.MyDialog, title, message, okmassage, new WebShareIconDialog.MessageListener() {
						@Override
						public void onOk() {
							// OKボタンが押されたときの処理
							if (!getWebServerEnable()) {
								// Web共有の開始
								startWebServerService();
							}
							else {
								// Web共有の停止
								stopWebServerService();
							}
						}
						@Override
						public void onCancel() {
						}
						@Override
						public void onClose() {
						}
					}
				);
				// ダイアログを表示
				webshaicondialog.show();
				break;
			}
		}
		return dialog;
	}

	/**
	 * ダイアログに初期値を設定する
	 */
	// ActivityクラスのonCreateDialogをオーバーライド
	@Override
	protected void onPrepareDialog(final int id, final Dialog dialog) {
		int logLevel = Logcat.LOG_LEVEL_WARN;
		// 一度ダイアログを表示すると二回目に表示するときは中身だけ書き換える
		switch (id) {
			case DEF.MESSAGE_FILE_DELETE: // ファイル削除
			case DEF.MESSAGE_DOWNLOAD: // ファイルダウンロード
			case DEF.MESSAGE_FILE_RENAME: // リネーム
				ArrayList<FileData> files = mFileList.getFileList();
				if (files != null) {
					String title = mFileData.getName();
					dialog.setTitle(title);
				}
				break;
			case DEF.MESSAGE_RECORD_DELETE: // ファイル削除
				if (mSelectRecord != null) {
					String title;
					int listtype = mListScreenView.getListType();
					if (listtype == RecordList.TYPE_BOOKMARK) {
						title = mSelectRecord.getDispName();
					}
					else {
						title = mSelectRecord.getPath();
					}
					dialog.setTitle(title);
				}
				break;
			case DEF.MESSAGE_RESETLOCAL: {
				break;
			}
			case DEF.MESSAGE_EDITSERVER:
				if (mEditDlg == null) {
					break;
				}
				// 一度ダイアログを表示すると二回目に表示するときは中身だけ書き換える
				EditText name = (EditText) mEditDlg.findViewById(R.id.edit_name);
				EditText host = (EditText) mEditDlg.findViewById(R.id.edit_host);
				EditText user = (EditText) mEditDlg.findViewById(R.id.edit_user);
				EditText pass = (EditText) mEditDlg.findViewById(R.id.edit_pass);
				// 属性
				name.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_NORMAL);
				host.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_URI);
				user.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_URI);
				pass.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD);
				// 文字列
				name.setText(mSelectRecord.getServerName());
				host.setText(mSelectRecord.getHost());
				user.setText(mSelectRecord.getUser());
				pass.setText(mSelectRecord.getPass());
				break;
		}
		if (id == DEF.MESSAGE_DOWNLOAD) {
			String localPath = mServer.getPath(DEF.INDEX_LOCAL);
			Resources res = getResources();
			String str1 = res.getString(R.string.downMsg1);
			String str2 = res.getString(R.string.downMsg2);
			AlertDialog ad = (AlertDialog) dialog;
			if (!str1.isEmpty()) {
				ad.setMessage(str1 + " " + localPath);
			}
			else {
				ad.setMessage(localPath + " " + str2);
			}
		}
		return;
	}

	/**
	 * オプションメニューを表示
	 */
	/*
	public boolean onCreateOptionsMenu(Menu menu) {
		boolean ret = super.onCreateOptionsMenu(menu);
		Resources res = getResources();

		// 操作確認 menu.add(0, DEF.MENU_HELP, Menu.NONE,
		// res.getString(R.string.helpMenu
		// )).setIcon(android.R.drawable.ic_menu_help);

		// // サーバーを選択
		// menu.add(0, DEF.MENU_SERVER, Menu.NONE,
		// res.getString(R.string.selectSv)).setIcon(R.drawable.ic_menu_archive);
		// // 更新
		// menu.add(0, DEF.MENU_REFRESH, Menu.NONE,
		// res.getString(R.string.refresh)).setIcon(R.drawable.ic_menu_refresh);
		// ショートカットを作成
		menu.add(0, DEF.MENU_SHORTCUT, Menu.NONE, res.getString(R.string.shortCut)).setIcon(android.R.drawable.ic_menu_myplaces);
		// // 検索
		// menu.add(0, DEF.MENU_MARKER, Menu.NONE,
		// res.getString(R.string.marker)).setIcon(android.R.drawable.ic_menu_search);
		// ディレクトリ登録
		//menu.add(0, DEF.MENU_ADDDIR, Menu.NONE, res.getString(R.string.addDirMenu)).setIcon(android.R.drawable.ic_menu_add);
		// // 表示モード
		// menu.add(0, DEF.MENU_LISTMODE, Menu.NONE,
		// res.getString(R.string.listModeMenu)).setIcon(android.R.drawable.ic_menu_add);
		// しおり削除
		menu.add(0, DEF.MENU_SIORI, Menu.NONE, res.getString(R.string.delMenu)).setIcon(android.R.drawable.ic_menu_delete);
		// サムネイルキャッシュ削除
		menu.add(0, DEF.MENU_THUMBDEL, Menu.NONE, res.getString(R.string.thumbMenu)).setIcon(android.R.drawable.ic_menu_delete);
		// 設定
		menu.add(0, DEF.MENU_SETTING, Menu.NONE, res.getString(R.string.setMenu)).setIcon(android.R.drawable.ic_menu_preferences);
		// 画面回転
		if (mListRota == DEF.ROTATE_PORTRAIT || mListRota == DEF.ROTATE_LANDSCAPE) {
			menu.add(0, DEF.MENU_ROTATE, Menu.NONE, res.getString(R.string.rotateMenu)).setIcon(android.R.drawable.ic_menu_rotate);
		}
		// ヘルプ
		menu.add(0, DEF.MENU_ONLINE, Menu.NONE, res.getString(R.string.onlineMenu)).setIcon(android.R.drawable.ic_menu_set_as);
		// 動作・使用上の注意
		menu.add(0, DEF.MENU_NOTICE, Menu.NONE, R.string.noticeMenu).setIcon(android.R.drawable.ic_menu_info_details);
		// バージョン情報
		menu.add(0, DEF.MENU_ABOUT, Menu.NONE, res.getString(R.string.aboutMenu)).setIcon(android.R.drawable.ic_menu_info_details);
		// ダウンロード数
		menu.add(0, DEF.MENU_DOWLOAD_COUNT, Menu.NONE, res.getString(R.string.downloadCountMenu)).setIcon(android.R.drawable.ic_menu_info_details);
		// ライセンス情報
		//menu.add(0, DEF.MENU_LICENSE, Menu.NONE, res.getString(R.string.licenseMenu)).setIcon(android.R.drawable.ic_menu_info_details);
		// 終了
		//menu.add(0, DEF.MENU_QUIT, Menu.NONE, res.getString(R.string.exitMenu)).setIcon(android.R.drawable.ic_menu_close_clear_cancel);
		return ret;
	}
	 */

	/**
	 * オプションメニューの項目が選択された
	 */
	@SuppressLint("DefaultLocale")
	public boolean onOptionsItemSelected(MenuItem item) {
		int id = item.getItemId();
		onOptionsItemSelected(id);
		return super.onOptionsItemSelected(item);
	}

	public void onOptionsItemSelected(int id) {
		if (id == DEF.MENU_SETTING) {
			// 設定
			// Intentをつかって画面遷移する
			Intent intent = new Intent(FileSelectActivity.this, SetConfigActivity.class);
			intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
			currentOrientation = getRequestedOrientation();
			startActivityForResult(intent, DEF.REQUEST_SETTING);
		}
		else if (id == DEF.MENU_SHORTCUT) {
			// ショートカット名入力ダイアログ表示
			showDialog(DEF.MESSAGE_SHORTCUT);
			switchFileList();
		}
		else if (id == DEF.MENU_REFRESH) {
			// リストを更新
			SafFileAccess.InitRelativePath();
			mFileList.FlushFileList();
			loadListView();
		}
		else if (id == DEF.MENU_MARKER) {
			// マーカー設定ダイアログ表示
			showDialog(DEF.MESSAGE_MARKER);
		}
		else if (id == DEF.MENU_ROTATE) {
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
			mListRotaChg = true;
		}
		else if (id == DEF.MENU_SIORI) {
			// しおり削除
			// しおり削除のスレッド開始
			if (mMultiThread3 == null) {
				mMultiThread3 = new MultiThread3();
				mMultiThread3.start();
			}
			// しおり削除の完了のフラグをクリア
			threadstartcheck2 = false;
			// しおり削除ダイアログの表示スレッド開始
			if (mMultiThread4 == null) {
				mMultiThread4 = new MultiThread4();
				mMultiThread4.start();
			}
			showShioriDialog();
			switchFileList();
		}
		else if (id == DEF.MENU_THUMBDEL) {
			// サムネイルキャッシュ削除
			// 別スレッドで動作させる
			if (mMultiThread5 == null) {
				mMultiThread5 = new MultiThread5();
				mMultiThread5.start();
			}
			// サムネイルキャッシュ削除の完了のフラグをクリア
			threadstartcheck3 = false;
			// サムネイルキャッシュ削除ダイアログの表示スレッド開始
			if (mMultiThread6 == null) {
				mMultiThread6 = new MultiThread6();
				mMultiThread6.start();
			}
		}
		else if (id == DEF.MENU_ONLINE) {
			// 操作方法画面に遷移
			Resources res = getResources();
			String url = res.getString(R.string.url_filer);	// 設定画面
			Intent intent;
			intent = new Intent(FileSelectActivity.this, HelpActivity.class);
			intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
			intent.putExtra("Url", url);
			startActivity(intent);
		}
		else if (id == DEF.MENU_QUIT) {
			// アプリ終了
			finishApplication();
		}
		else if (id == DEF.MENU_NOTICE) {
			// お知らせ表示
			mInformation.showNotice();
			// NoticeDialog dlg = new NoticeDialog(this);
			// dlg.show();
		}
		else if (id == DEF.MENU_ADDDIR) {
			// ディレクトリ登録
			RecordList.add(RecordList.TYPE_DIRECTORY, RecordItem.TYPE_FOLDER, mServer.getSelect(), mPath, null
					, new Date().getTime(), null, -1, null);
		}
		else if (id == DEF.MENU_LISTMODE) {
			// リストモードの選択
			showListModeDialog();
		}
		else if (id == DEF.MENU_ABOUT) {
			// バージョン情報
			mInformation.showAbout();
			// GitHubに新しいバージョンがリリースされているか確認する
			mInformation.checkRecentRelease(mHandler, true);
			// AboutDialog dlg = new AboutDialog(this);
			// dlg.show();
		}
		else if (id == DEF.MENU_DOWLOAD_COUNT) {
			// ダウンロード数
			mInformation.showDownloads(mHandler);
		}
		else if (id == DEF.MENU_LICENSE) {
			// ライセンス情報
		}
	}

	public static void ChangeTextSize() {
		mChangeTextSize = true;
	}

	/**
	 * ファイルリストの再読み込み
	 */
	private void loadListView(String cursor) {
		loadListView();

		mLoadListCursor = cursor;
		mLoadListTopIndex = 0;
		mLoadListNextOpen = CloseDialog.CLICK_NONE;
	}

	/**
	 * ファイルリストの再読み込み
	 */
	private void loadListView(int topindex) {
		loadListView();

		mLoadListCursor = null;
		mLoadListTopIndex = topindex;
		mLoadListNextOpen = CloseDialog.CLICK_NONE;
	}

	/**
	 * ファイルリストの再読み込み
	 */
	private void loadListView() {
		int logLevel = Logcat.LOG_LEVEL_WARN;
		Logcat.d(logLevel, "開始します.");

		if (mFileList.mDialog != null) {
			// 読み込み中であれば二重実行しない
			return;
		}
		mLoadListCursor = null;
		mLoadListTopIndex = 0;
		mLoadListNextOpen = CloseDialog.CLICK_NONE;

		// パス情報の保存
		mServer.setPath(mPath);

		// パスの設定
		String user = mServer.getUser();
		String pass = mServer.getPass();

		// ファイルリスト取得条件セット
		mFileList.setPath(mURI, mPath, user, pass);
		mFileList.setParams(mHidden, mMarker, mFilter, mApplyDir, mFileOnly, mFolderOnly, mParentMove, mEpubViewer, mEpubWebView, mAozoraZipFile, mAozoraTextFile);

		if (mListScreenView != null) {
			mListScreenView.mFileListArea.setThumbnailId(0);
		}

		// ファイルリスト取得(非同期)
		mFileList.loadFileList();

		if (mListScreenView != null) {
			mListScreenView.clearFileList();
		}

		// タイトル設定
		if (mListScreenView != null) {
			mListScreenView.setListTitle(RecordList.TYPE_FILELIST, "[" + mServer.getName() + "]", mPath);
		}

		mIsLoading = true;
	}

	/**
	 * ファイルリスト読み込み後のリスト設定
	 */
	private void loadListViewAfter() {
		int logLevel = Logcat.LOG_LEVEL_WARN;
		Logcat.d(logLevel, "開始します.");

		// 読み込み中フラグOFF
		mIsLoading = false;

		// リストの内容設定
		if (mFileList.getFileList() != null) {
			if (mKeepFilelistCursor) {
				// ファイル一覧の座標を復元
				mListScreenView.mFileListArea.resumeTopRowPos();
				// 再表示させる
				mListScreenView.setFileList(mFileList.getFileList(), true);
			}
			else {
				mListScreenView.setFileList(mFileList.getFileList(), false);
			}
		}

		// カーソル位置設定
		if (mLoadListCursor != null && !mLoadListCursor.isEmpty() && !mKeepFilelistCursor) {
			int i;
			ArrayList<FileData> list = mFileList.getFileList();

			if (list != null) {
				FileData fd = new FileData(mActivity, mLoadListCursor);
				i = list.indexOf(fd);
				if (0 <= i && i < list.size()) {
					// タイル表示
					mListScreenView.mFileListArea.setTopIndex(i, (int) (20 * mDensity));
				}
			}
		}
		else if (mLoadListTopIndex != -1 && !mKeepFilelistCursor) {
			// 指定のインデックスを選択
			mListScreenView.mFileListArea.setTopIndex(mLoadListTopIndex, (int) (20 * mDensity));
		}
		else {
			// 先頭を選択
			mListScreenView.mFileListArea.setScrollPos(0, false);
		}
		mListScreenView.mFileListArea.update(false);

		if (mLoadListNextOpen != CloseDialog.CLICK_NONE || mLoadListAuto) {
			mLoadListAuto = false;
			if (nextFileOpen(mLoadListNextOpen, mLoadListNextPath, mLoadListNextFile, mLoadListNextInFile, mLoadListNextType, mLoadListNextPage)) {
				// オープンできた
				return;
			}
		}

		// オープンしない場合とオープンできなかった場合
		// サムネイルの読込
		loadThumbnail(true);
	}

	/**
	 * ファイルリストの更新
	 */
	private void updateListView() {
		int logLevel = Logcat.LOG_LEVEL_WARN;
		Logcat.d(logLevel, "updateListView: 開始します.");
		SharedPreferences sharedPreferences = PreferenceManager.getDefaultSharedPreferences(this);
		String path = DEF.relativePath(mActivity, mURI, mPath);
		String user = mServer.getUser();
		String pass = mServer.getPass();
		ArrayList<FileData> files = mFileList.getFileList();
		String mUriFilePath;
		int mMargin = ImageActivity.isDualMode();

		if (files != null) {
			// nullのときは読み込み中なので処理しない
			String marker = mMarker.toUpperCase();
			if (marker.isEmpty()) {
				marker = null;
			}
			for (int i = 0; i < files.size(); i++) {
				if (mUpdateListViewSkip) {
					mUpdateListViewSkip = false;
					// 中断
					break;
				}
				// ファイルリストの更新ダイアログのプログレスバー表示を更新
				numerator = i;
				denominator = files.size();
				progress = (int)(((float)(i) / (float)files.size()) * 100);
				FileData data = files.get(i);
				String name = data.getName();
				int maxpage;
				int state;
				int type = data.getType();
				if (type == FileData.FILETYPE_TXT) {
					if (FileAccess.accessType(mURI) == DEF.ACCESS_TYPE_SAF) {
						// SAFの場合は特例でパスのURLを解決する(これを入れないと値を操作できない)
						mUriFilePath = path + name;
					}
					else {
						mUriFilePath = DEF.relativePath(mActivity, path, name);
					}
					boolean chkAozora = false;
					state = -1;
					if (mAozoraTextFile) {
						// 青空文庫のテキストが有効の場合
						String rawValue = sharedPreferences.getString(DEF.createUrl(mUriFilePath, user, pass) + "#aozora", "-1,-1,0,0,0.0,0.0,0,0,0,0,0");
						state = DEF.PAGENUMBER_UNREAD;
						if (rawValue != null) {
							String[] parts = rawValue.split(",");
							if (parts.length >= 6) {
								try {
									state = Integer.parseInt(parts[0]);
									maxpage = Integer.parseInt(parts[1]);
									if (state == -1 && maxpage == -1) {
										// 読書情報が無かった場合は何もしない
									}
									else {
										if (state == 0 && maxpage == 0) {
											state = -1;
										}
										else if (state == maxpage) {
											state = -2;
										}
										else {
											state--;
										}
										data.setMaxpage(maxpage - 1);
										chkAozora = true;
									}
								}
		    				    catch (Exception e) {
								}
							}
						}
					}
					if (!chkAozora) {
						maxpage = sharedPreferences.getInt(DEF.createUrl(mUriFilePath, user, pass) + "#maxpage", DEF.PAGENUMBER_NONE);
						state = sharedPreferences.getInt(DEF.createUrl(mUriFilePath, user, pass), DEF.PAGENUMBER_UNREAD);
						if (state >= 0)	{ // 先頭ページでも動作するようにした
							if (maxpage == DEF.PAGENUMBER_NONE) {
								//	未読状態からファイルを開いて閉じた場合は最大ページ数0になるので補完する
								int openmode = 0;
								// ファイルリストの読み込み
								openmode = ImageManager.OPENMODE_TEXTVIEW;
								mImageMgr = new ImageManager(this.mActivity, path, "", user, pass, 0, mHandler, mHidden, openmode, 1);
								mImageMgr.LoadImageList(0, 0, 0, 0, 0);
								mTextMgr = new TextManager(mImageMgr, name, user, pass, mHandler, mActivity, FileData.FILETYPE_TXT);
								FileSelectList.SetReadConfig(mSharedPreferences,mTextMgr);
								maxpage = mTextMgr.length();
								Editor ed;
								ed = mSharedPreferences.edit();
								ed.putInt(DEF.createUrl(mUriFilePath, user, pass) + "#maxpage", maxpage);
								ed.putInt(DEF.createUrl(mUriFilePath, user, pass), state);
								ed.apply();
								releaseManager();
								if (state >= (maxpage - mMargin)) {
									//	最大ページ数に達した場合は既読にする
									state = DEF.PAGENUMBER_READ;
								}
							} else if (state >= (maxpage - mMargin))	{
								//	最大ページ数に達した場合は既読にする
								state = DEF.PAGENUMBER_READ;
							}
							data.setMaxpage(maxpage - 1);
						}
					}
					data.setState(state);
				}
				if (type == FileData.FILETYPE_ARC
						|| type == FileData.FILETYPE_PDF) {
					boolean chkAozora = false;
					state = -1;
					if (mAozoraZipFile) {
						// 青空文庫のテキストが有効の場合
						String rawValue = sharedPreferences.getString(DEF.createUrl(DEF.relativePath(mActivity, path, name), user, pass) + "#aozora", "-1,-1,0,0,0.0,0.0,0,0,0,0,0");
						state = DEF.PAGENUMBER_UNREAD;
						if (rawValue != null) {
							String[] parts = rawValue.split(",");
							if (parts.length >= 6) {
								try {
									state = Integer.parseInt(parts[0]);
									maxpage = Integer.parseInt(parts[1]);
									if (state == -1 && maxpage == -1) {
										// 読書情報が無かった場合は何もしない
									}
									else {
										if (state == 0 && maxpage == 0) {
											state = -1;
										}
										else if (state == maxpage) {
											state = -2;
										}
										else {
											state--;
										}
										data.setMaxpage(maxpage - 1);
										chkAozora = true;
									}
								}
		    				    catch (Exception e) {
								}
							}
						}
					}
					if (!chkAozora) {
						maxpage = sharedPreferences.getInt(DEF.createUrl(DEF.relativePath(mActivity, path, name), user, pass) + "#maxpage", DEF.PAGENUMBER_NONE);
						state = sharedPreferences.getInt(DEF.createUrl(DEF.relativePath(mActivity, path, name), user, pass), DEF.PAGENUMBER_UNREAD);
						if (state >= 0)	{ // 先頭ページでも動作するようにした
							if	(maxpage == DEF.PAGENUMBER_NONE)	{
								//	未読状態からファイルを開いて閉じた場合は最大ページ数0になるので補完する
								int openmode = 0;
								// ファイルリストの読み込み
								openmode = ImageManager.OPENMODE_VIEW;
								// 設定の読み込み
								mImageMgr = new ImageManager(this.mActivity,path, name, user, pass, 0, mHandler, mHidden, openmode, 1);
								mImageMgr.LoadImageList(0, 0, 0, 0, 0);
								maxpage = mImageMgr.length();
								Editor ed;
								ed = mSharedPreferences.edit();
								ed.putInt(DEF.createUrl(DEF.relativePath(mActivity, path, name), user, pass) + "#maxpage", maxpage);
								ed.putInt(DEF.createUrl(DEF.relativePath(mActivity, path, name), user, pass), state);
								ed.apply();
								releaseManager();
								if (state >= (maxpage - mMargin)) {
									//	最大ページ数に達した場合は既読にする
									state = DEF.PAGENUMBER_READ;
								}
							} else if (state >= (maxpage - mMargin))	{
								//	最大ページ数に達した場合は既読にする
								state = DEF.PAGENUMBER_READ;
							}
							data.setMaxpage(maxpage - 1);
						}
					}
					data.setState(state);
				}
				if (type == FileData.FILETYPE_EPUB) {
					if (FileAccess.accessType(mURI) == DEF.ACCESS_TYPE_SAF) {
						// SAFの場合は特例でパスのURLを解決する(これを入れないと値を操作できない)
						mUriFilePath = path + name;
					}
					else {
						mUriFilePath = DEF.relativePath(mActivity, path, name);
					}
					if (DEF.TEXT_VIEWER == mEpubViewer && !mEpubWebView) {
						maxpage = sharedPreferences.getInt(DEF.createUrl(mUriFilePath, user, pass) + "META-INF/container.xml" + "#maxpage", DEF.PAGENUMBER_NONE);
						state = sharedPreferences.getInt(DEF.createUrl(mUriFilePath, user, pass) + "META-INF/container.xml", DEF.PAGENUMBER_UNREAD);
						if (state >= 0) { // 先頭ページでも動作するようにした
							if (maxpage == DEF.PAGENUMBER_NONE) {
								//	未読状態からファイルを開いて閉じた場合は最大ページ数0になるので補完する
								int openmode = 0;
								// ファイルリストの読み込み
								openmode = ImageManager.OPENMODE_TEXTVIEW;
								mImageMgr = new ImageManager(this.mActivity, path, name, user, pass, 0, mHandler, mHidden, openmode, 1);
								mImageMgr.LoadImageList(0, 0, 0, 0, 0);
								mTextMgr = new TextManager(mImageMgr, "META-INF/container.xml", user, pass, mHandler, mActivity, FileData.FILETYPE_EPUB);

								FileSelectList.SetReadConfig(mSharedPreferences, mTextMgr);
								maxpage = mTextMgr.length();
								Editor ed;
								ed = mSharedPreferences.edit();
								ed.putInt(DEF.createUrl(mUriFilePath, user, pass) + "META-INF/container.xml" + "#maxpage", maxpage);
								ed.putInt(DEF.createUrl(mUriFilePath, user, pass) + "META-INF/container.xml", state);
								ed.apply();
								releaseManager();
								if (state >= (maxpage - mMargin)) {
									//	最大ページ数に達した場合は既読にする
									state = DEF.PAGENUMBER_READ;
								}
							} else if (state >= (maxpage - mMargin)) {
								//	最大ページ数に達した場合は既読にする
								state = DEF.PAGENUMBER_READ;
							}
							data.setMaxpage(maxpage - 1);
						}
						data.setState(state);
					}
					else if (DEF.TEXT_VIEWER == mEpubViewer && mEpubWebView) {
						String rawValue = sharedPreferences.getString(DEF.createUrl(mUriFilePath, user, pass) + "#newepub", "0,0,0,0,0.0,0.0,0,0,0,0");
						if (rawValue != null) {
							String[] parts = rawValue.split(",");
							if (parts.length >= 6) {
								try {
									state = Integer.parseInt(parts[0]);
									maxpage = Integer.parseInt(parts[1]);
									data.setMaxpage(maxpage - 1);
									data.setState(state - 1);
								}
								catch (Exception e) {
								}
							}
						}
					}
					else {
						maxpage = sharedPreferences.getInt(DEF.createUrl(mUriFilePath, user, pass) + "#maxpage", DEF.PAGENUMBER_NONE);
						state = sharedPreferences.getInt(DEF.createUrl(mUriFilePath, user, pass), DEF.PAGENUMBER_UNREAD);
						Logcat.d(logLevel, "updateListView: name=" + name + ", maxpage=" + maxpage + ", state=" + state );
						if (state >= 0)	{ // 先頭ページでも動作するようにした
							if	(maxpage == DEF.PAGENUMBER_NONE)	{
								//	未読状態からファイルを開いて閉じた場合は最大ページ数0になるので補完する
								int openmode = 0;
								// ファイルリストの読み込み
								openmode = ImageManager.OPENMODE_TEXTVIEW;
								mImageMgr = new ImageManager(this.mActivity, path, "", user, pass, 0, mHandler, mHidden, openmode, 1);
								mImageMgr.LoadImageList(0, 0, 0, 0, 0);
								maxpage = mImageMgr.length();
								Editor ed;
								ed = mSharedPreferences.edit();
								ed.putInt(DEF.createUrl(mUriFilePath, user, pass) + "#maxpage", maxpage);
								ed.putInt(DEF.createUrl(mUriFilePath, user, pass), state);
								ed.apply();
								releaseManager();
								if (state >= (maxpage - mMargin)) {
									//	最大ページ数に達した場合は既読にする
									state = DEF.PAGENUMBER_READ;
								}
							} else if (state >= (maxpage - mMargin))	{
								//	最大ページ数に達した場合は既読にする
								state = DEF.PAGENUMBER_READ;
							}
							data.setMaxpage(maxpage - 1);
						}
						data.setState(state);
					}
				}
				if (type == FileData.FILETYPE_DIR) { // 処理を追加した
					maxpage = sharedPreferences.getInt(DEF.createUrl(DEF.relativePath(mActivity, path, name), user, pass) + "#maxpage", DEF.PAGENUMBER_NONE);
					state = sharedPreferences.getInt(DEF.createUrl(DEF.relativePath(mActivity, path, name), user, pass), DEF.PAGENUMBER_UNREAD);
					if (state >= 0)	{
						if	(maxpage == DEF.PAGENUMBER_NONE)	{
							//	未読状態からファイルを開いて閉じた場合は最大ページ数0になるので補完する
							int openmode = 0;
							// ファイルリストの読み込み
							openmode = ImageManager.OPENMODE_VIEW;
							// 設定の読み込み
							mImageMgr = new ImageManager(this.mActivity,path, name, user, pass, 0, mHandler, mHidden, openmode, 1);
							mImageMgr.LoadImageList(0, 0, 0, 0, 0);
							maxpage = mImageMgr.length();
							Editor ed;
							ed = mSharedPreferences.edit();
							ed.putInt(DEF.createUrl(DEF.relativePath(mActivity, path, name), user, pass) + "#maxpage", maxpage);
							ed.putInt(DEF.createUrl(DEF.relativePath(mActivity, path, name), user, pass), state);
							ed.apply();
							releaseManager();
							if (state >= (maxpage - mMargin)) {
								//	最大ページ数に達した場合は既読にする
								state = DEF.PAGENUMBER_READ;
							}
						} else if (state >= (maxpage - mMargin))	{
							//	最大ページ数に達した場合は既読にする
							state = DEF.PAGENUMBER_READ;
						}
						data.setMaxpage(maxpage - 1);
					}
					data.setState(state);
				}
				boolean hit = false;
				if (marker != null) {
					if (name.toUpperCase().contains(marker)) {
						// 検索文字列が含まれる
						hit = true;
					}
				}
				data.setMarker(hit);
			}
			mListScreenView.setFileList(files, true);
		}
		mListScreenView.update(ListScreenView.AREATYPE_FILELIST);
	}

	/**
	 * マーカーの更新
	 */
	private void updateMarker(String text, boolean filter, boolean applyDir, boolean fileOnly, boolean folderOnly) {
		int logLevel = Logcat.LOG_LEVEL_WARN;
		Logcat.d(logLevel, "開始します.");
		Logcat.v(logLevel, "mMarker=" + mMarker +", mFilter=" + mFilter + ", mApplyDir=" + mApplyDir + ", mFileOnly=" + mFileOnly + ", mFolderOnly=" + mFolderOnly);
		Logcat.v(logLevel, "text=" + text +", filter=" + filter + ", applyDir=" + applyDir + ", fileOnly=" + fileOnly + ", folderOnly=" + folderOnly);


		String prev_marker = mMarker;
		boolean prev_filter = mFilter;
		boolean prev_applyDir = mApplyDir;
		boolean prev_fileOnly = mFileOnly;
		boolean prev_folderOnly = mFolderOnly;

		mMarker = text;
		mFilter = filter;
		mApplyDir = applyDir;
		mFileOnly = fileOnly;
		mFolderOnly = folderOnly;

		if (mMarker.equals(prev_marker) && mFilter == prev_filter && mApplyDir == prev_applyDir
				&& mFileOnly == prev_fileOnly && mFolderOnly == prev_folderOnly) {
			// すべて一致する場合は更新しない
			Logcat.v(logLevel, "マーカーがすべて一致.");

		}
		else if (mMarker.isEmpty() && prev_marker.isEmpty() && mFileOnly == prev_fileOnly && mFolderOnly == prev_folderOnly) {
			// 空文字から空文字の場合は更新しない
			Logcat.v(logLevel, "空文字から空文字.");
		}
		else if (!mFilter && !prev_filter && mFileOnly == prev_fileOnly && mFolderOnly == prev_folderOnly) {
			//　フィルタなしからフィルタなしの場合はサムネイルを更新しない
			Logcat.v(logLevel, "フィルタなしからフィルタなし.");
			updateListView();
		}
		//else if (mMarker.equals(prev_marker) && mFilter == prev_filter) {
		//	//　文字列とフィルタが一致する場合はサムネイルを更新しない
		//	Logcat.v(logLevel, "文字列とフィルタが一致.");
		//	updateListView();
		//}
		else {
			// 通常はマーカーの更新とサムネイルの更新を行う
			Logcat.v(logLevel, "全部更新.");
			// ファイルリストの全更新
			mFileList.FlushFileList();
			loadListView();
		}
	}

	/**
	 * サーバー上の既読位置を取得し、現在表示中の一覧に反映する(手動同期ボタン用)。
	 * SMB上のサーバーかつ栞同期の設定が済んでいる場合のみ有効。結果はHMSG_READPOSITION_PULL_RESULTで返る。
	 */
	private void updateReadPositionFromServer() {
		if (mServer.getSelect() == DEF.INDEX_LOCAL || !ReadPositionSyncClient.isConfigured(mSharedPreferences) || !mReadPositionSyncSet) {
			Toast.makeText(mActivity, R.string.readPositionSyncUnavailable, Toast.LENGTH_SHORT).show();
			return;
		}
		ReadPositionSyncClient.pullAllForHost(mSharedPreferences, mServer.getHost(), mHandler, DEF.HMSG_READPOSITION_PULL_RESULT);
	}

	/**
	 * ファイルリストを選択
	 */
	private void switchFileList() {
		// ファイルリストを選択
		int listindex = mListScreenView.getListIndex(RecordList.TYPE_FILELIST);
		mListScreenView.setListIndex(listindex, 0);
	}

	private boolean mTouchState;
	private short mTouchArea;

	/**
	 * タッチイベント
	 */
	public boolean onTouch(View v, MotionEvent event) {
		v.performClick();
		int action = event.getAction();
		float x = event.getX();
		float y = event.getY();

		// 起動処理失敗回数をリセット
		if (mInitialize != 0) {
			SharedPreferences.Editor ed = mSharedPreferences.edit();
			ed.putInt(DEF.KEY_INITIALIZE, 0);
			ed.apply();
			mInitialize = 0;
		}

		// 押した時はどのエリアか求める
		if (action == MotionEvent.ACTION_DOWN) {
			mTouchArea = mListScreenView.findAreaType((int) x, (int) y);
		}
		if (mTouchArea == ListScreenView.AREATYPE_NONE) {
			// 無ければ終了
			return true;
		}
		x = mListScreenView.areaPosX(mTouchArea, x);
		y = mListScreenView.areaPosY(mTouchArea, y);

		if (mTouchArea == ListScreenView.AREATYPE_TITLE) {
			int select = mListScreenView.mTitleArea.sendTouchEvent(action, x, y);
			if (select == TitleArea.SELECT_MENU) {
				// メニューを表示
				openOptionsMenu();
			}
			else if (select == TitleArea.SELECT_SORT) {
				int listtype = mListScreenView.getListType();
				if (listtype != RecordList.TYPE_SERVER && listtype != RecordList.TYPE_MENU && listtype != RecordList.TYPE_SEARCH && listtype != RecordList.TYPE_LIBRARY) {
					// ダイアログ表示
					showSortDialog();
				}
			}
			return true;
		}
		else if (mTouchArea == ListScreenView.AREATYPE_TOOLBAR) {
			if (mToolbarShow) {
				// ボタン押下
				int result = mListScreenView.mToolbarArea.sendTouchEvent(action, (int) x, (int) y);
				int[] toolbartypes = ToolbarArea.getToolbarTypes();
				int select = (result < 0) ? result : toolbartypes[result];
				switch (select) {
					case DEF.TOOLBAR_ADDDIR:
						// ディレクトリ登録
						try {
							// ひとまずtry～catchで囲む
							RecordList.add(RecordList.TYPE_DIRECTORY, RecordItem.TYPE_FOLDER, mServer.getSelect(), mPath, null
								, new Date().getTime(), null, -1, null);

							mListScreenView.notifyUpdate(RecordList.TYPE_DIRECTORY);
							// ディレクトリリストに切り替える
							mListScreenView.updateRecordList(RecordList.TYPE_DIRECTORY);
							int listindex = mListScreenView.getListIndex(RecordList.TYPE_DIRECTORY);
							mListScreenView.setListIndex(listindex, 0);
							mListScreenView.onUpdateArea(ListScreenView.AREATYPE_ALL, false);
						}
						catch (Exception e) {
							Toast.makeText(mActivity, e.getLocalizedMessage(), Toast.LENGTH_LONG).show();
						}
						break;
					case DEF.TOOLBAR_PARENT:
						// 親ディレクトリに移動
						if (!mPath.equals("/")) {
							moveParentDir();
						}
						break;
					case DEF.TOOLBAR_MARKER:
						// マーカー設定ダイアログ表示
						showDialog(DEF.MESSAGE_MARKER);
						break;
					case DEF.TOOLBAR_THUMBNAIL:
						// リスト表示切り替え
						showListModeDialog();
						break;
					case DEF.TOOLBAR_REFRESH:
						// リストを更新
						SafFileAccess.InitRelativePath();
						mFileList.FlushFileList();
						loadListView();
						break;
					case DEF.TOOLBAR_UPDATE_READPOSITION:
						// サーバー上の既読位置を取得し、現在の一覧に反映する
						updateReadPositionFromServer();
						break;
					case DEF.TOOLBAR_WEB_SHARING:
						showDialog(DEF.MESSAGE_WEBSHAREICON);
						break;
					case DEF.TOOLBAR_SEARCHSETTING:
						// 設定を検索した結果でタップした項目へジャンプする
						setPreferenceScannerHelper();
						break;
					case DEF.TOOLBAR_EXIT:
						// アプリ終了
						finishApplication();
						break;
				}
			}
		}
		else if (mTouchArea == ListScreenView.AREATYPE_SELECTOR) {
			// 下部の表示セレクタボタン
			if (mSelectorShow) {
				// ボタン押下
				int listindex = mListScreenView.mSelectorArea.sendTouchEvent(action, (int) x, (int) y);
				if (listindex != -1) {
					// サムネイル読み直し
					loadThumbnail(true);
					// リスト切り替え
					int listtype = mListScreenView.getListType(listindex);
					mListScreenView.updateRecordList(listtype);
					mListScreenView.setListIndex(listindex, 0);
					mListScreenView.onUpdateArea(ListScreenView.AREATYPE_ALL, false);
				}
			}
		}
		else if (mTouchArea == ListScreenView.AREATYPE_FILELIST) {
			if (mListScreenView.sendTouchEvent(action, x, y)) {
				mListScreenView.mFileListArea.sendTouchEvent(action, x, y);
			}
			else {
				mListScreenView.mFileListArea.cancelOperation();
			}
			return true;
		}
		else if (mTouchArea == ListScreenView.AREATYPE_DIRLIST) {
			if (mListScreenView.sendTouchEvent(action, x, y)) {
				mListScreenView.mDirListArea.sendTouchEvent(action, x, y);
			}
			else {
				mListScreenView.mDirListArea.cancelOperation();
			}
			return true;
		}
		else if (mTouchArea == ListScreenView.AREATYPE_SERVERLIST) {
			if (mListScreenView.sendTouchEvent(action, x, y)) {
				mListScreenView.mServerListArea.sendTouchEvent(action, x, y);
			}
			else {
				mListScreenView.mServerListArea.cancelOperation();
			}
			return true;
		}
		else if (mTouchArea == ListScreenView.AREATYPE_FAVOLIST) {
			if (mListScreenView.sendTouchEvent(action, x, y)) {
				mListScreenView.mFavoListArea.sendTouchEvent(action, x, y);
			}
			else {
				mListScreenView.mFavoListArea.cancelOperation();
			}
			return true;
		}
		else if (mTouchArea == ListScreenView.AREATYPE_HISTLIST) {
			if (mListScreenView.sendTouchEvent(action, x, y)) {
				mListScreenView.mHistListArea.sendTouchEvent(action, x, y);
			}
			else {
				mListScreenView.mHistListArea.cancelOperation();
			}
			return true;
		}
		else if (mTouchArea == ListScreenView.AREATYPE_MENULIST) {
			if (mListScreenView.sendTouchEvent(action, x, y)) {
				mListScreenView.mMenuListArea.sendTouchEvent(action, x, y);
			}
			else {
				mListScreenView.mMenuListArea.cancelOperation();
			}
			return true;
		}
		else if (mTouchArea == ListScreenView.AREATYPE_SEARCHLIST) {
			if (mListScreenView.sendTouchEvent(action, x, y)) {
				mListScreenView.mSearchListArea.sendTouchEvent(action, x, y);
			}
			else {
				mListScreenView.mSearchListArea.cancelOperation();
			}
			return true;
		}
		else if (mTouchArea == ListScreenView.AREATYPE_LIBRARYLIST) {
			if (mListScreenView.sendTouchEvent(action, x, y)) {
				mListScreenView.mLibraryListArea.sendTouchEvent(action, x, y);
			}
			else {
				mListScreenView.mLibraryListArea.cancelOperation();
			}
			return true;
		}
		return true;
	}

	/**
	 * ソートメニュー表示
	 */
	private void showSortDialog() {
		String[] items;
		Resources res = getResources();

		String title = res.getString(R.string.sortTitle);
		int listtype = mListScreenView.getListType();
		if (listtype == RecordList.TYPE_FILELIST) {
			if (mListDialog != null) {
				return;
			}
			items = new String[8];
			items[0] = res.getString(R.string.lsort01);
			items[1] = res.getString(R.string.lsort02);
			items[2] = res.getString(R.string.lsort03);
			items[3] = res.getString(R.string.lsort04);
			items[4] = res.getString(R.string.lsort05);
			items[5] = res.getString(R.string.lsort06);
			items[6] = res.getString(R.string.lsort07);
			items[7] = res.getString(R.string.lsort08);
			ListDialog.setDisplayScale(100);
			mListDialog = new ListDialog(this, R.style.MyDialog, title, items, mSortMode - 1, new ListSelectListener() {
				@Override
				public void onSelectItem(int item) {
					if (item >= 0 && item < 8) {
						// ソートに反映
						mSortMode = item + 1;
						sortList(RecordList.TYPE_FILELIST);
					}
				}

				@Override
				public void onClose() {
					// 終了
					mListDialog = null;
				}
			});
			mListDialog.show();
		}
		else {
			if (mListDialog != null) {
				return;
			}
			if (listtype == RecordList.TYPE_BOOKMARK) {
				items = new String[6];
				items[0] = res.getString(R.string.rsort00);
				items[1] = res.getString(R.string.rsort01);
				items[2] = res.getString(R.string.rsort02);
				items[3] = res.getString(R.string.rsort03);
				items[4] = res.getString(R.string.rsort04);
				items[5] = res.getString(R.string.rsort05);
			}
			else {
				items = new String[4];
				items[0] = res.getString(R.string.rsort00);
				items[1] = res.getString(R.string.rsort01);
				items[2] = res.getString(R.string.rsort04);
				items[3] = res.getString(R.string.rsort05);
			}
			int select;
			if (listtype == RecordList.TYPE_BOOKMARK) {
				select = mSortType;
			}
			else {
				select = mSortType - (mSortType >= 2 ? 2 : 0);
			}
			ListDialog.setDisplayScale(100);
			mListDialog = new ListDialog(this, R.style.MyDialog, title, items, select, new ListSelectListener() {
				@Override
				public void onSelectItem(int item) {
					int listtype = mListScreenView.getListType();
					if (listtype == RecordList.TYPE_BOOKMARK) {
						mSortType = (short) item;
					}
					else {
						mSortType = (short) (item + (item >= 2 ? 2 : 0));
					}
					sortList(listtype);
				}

				@Override
				public void onClose() {
					// 終了
					mListDialog = null;
				}
			});
			mListDialog.show();
		}
	}

	/**
	 * ファイルリストの長押し選択表示
	 */
	private void showFileLongClickDialog() {
		int logLevel = Logcat.LOG_LEVEL_WARN;
		Logcat.d(logLevel, "開始します.");

		if (mListDialog != null) {
			return;
		}
		String[] items;
		Resources res = getResources();

		String title = res.getString(R.string.opeTitle);
		String ope0 = res.getString(R.string.ope00);
		String ope1 = res.getString(R.string.ope01);
		String ope2 = res.getString(R.string.ope02);
		String ope3 = res.getString(R.string.ope03); // 削除
		String ope4 = res.getString(R.string.ope04);
		String ope5 = res.getString(R.string.ope05); // zip/rar/pdfの内容表示
		String ope7 = res.getString(R.string.ope07); // zip/rar/pdfを開く
		String ope8 = res.getString(R.string.ope08); // ファイル名変更
		String ope9 = res.getString(R.string.ope09); // サムネイルキャッシュ削除
		String ope11 = res.getString(R.string.ope11); // Epubビュワーで開く
		String ope100 = res.getString(R.string.ope100);;// 親ディレクトリのサムネイルに設定
		String ope101 = res.getString(R.string.ope101);;// 1枚目を切り抜いてサムネイルに設定
		String ope10 = res.getString(R.string.ope10); // 先頭から読む
		String ope12 = res.getString(R.string.ope12); // ファイルキャッシュ削除
		String ope13 = res.getString(R.string.ope13); // ファイルリストを再生成して開く
		String ope14 = res.getString(R.string.ope14); // 圧縮ファイルのパスワードの消去
		String mUriFilePath;

		boolean delmenu = false;
		boolean renmenu = false;
		if (mShowDelMenu == DEF.SHOWMENU_ALWAYS
				|| (mServer.getSelect() == DEF.INDEX_LOCAL && mShowDelMenu == DEF.SHOWMENU_LOCAL)
						|| (mServer.getSelect() != DEF.INDEX_LOCAL && mShowDelMenu == DEF.SHOWMENU_SERVER)) {
			delmenu = true;
		}
		if (mShowRenMenu == DEF.SHOWMENU_ALWAYS
				|| (mServer.getSelect() == DEF.INDEX_LOCAL && mShowRenMenu == DEF.SHOWMENU_LOCAL)
						|| (mServer.getSelect() != DEF.INDEX_LOCAL && mShowRenMenu == DEF.SHOWMENU_SERVER)) {
			renmenu = true;
		}

		int i = 0;
		if (mFileData.getType() == FileData.FILETYPE_IMG) {
            mUriFilePath = "";
            if (mServer.getSelect() == DEF.INDEX_LOCAL) {
				items = new String[2 + (delmenu ? 1 : 0) + (renmenu ? 1 : 0)];
			}
			else {
				items = new String[3 + (delmenu ? 1 : 0) + (renmenu ? 1 : 0)];
				// SMBのイメージファイルの時はダウンロード
				items[i] = ope4;
				mOperate[i] = OPERATE_DOWN;
				i++;
			}
			if (delmenu) {
				// ファイル削除
				items[i] = ope3;
				mOperate[i] = OPERATE_DEL;
				i++;
			}
			if (renmenu) {
				// リネーム
				items[i] = ope8;
				mOperate[i] = OPERATE_RENAME;
				i++;
			}
			// キャッシュ削除
			items[i] = ope9;
			mOperate[i] = OPERATE_DELCACHE;
			i++;
			// 親ディレクトリのサムネイルとして設定
			items[i] = ope100;
			mOperate[i] = OPERATE_SETTHUMBASDIR;
			i++;
		}
		else {
			int state = mFileData.getState();
			int itemnum = 0;
			if (mFileData.getType() != FileData.FILETYPE_DIR && mFileData.getType() != FileData.FILETYPE_TXT && mFileData.getType() != FileData.FILETYPE_EPUB && mFileData.getType() != FileData.FILETYPE_WEB) {
				// zip/rar/pdfファイルを展開
				itemnum++;
			}
			if (mFileData.getType() == FileData.FILETYPE_ARC) {
				// ファイルリストのキャッシュ削除
				itemnum++;
				// ファイルリストを再生成して開く
				itemnum++;
			}
			if (mFileData.getType() == FileData.FILETYPE_EPUB) {
				// zip/rar/pdfファイルを展開
				itemnum++;
				// Epubビュワーで開く
				itemnum++;
			}
			if (state != -1) {
				// 未読にする
				itemnum++;
				// 先頭から読む
				itemnum++;
			}
			if (state != -2) {
				// 既読にする
				itemnum++;
			}
			if (mFileData.getType() == FileData.FILETYPE_DIR) {
				// フォルダを開く
				itemnum++;
				// 閲覧履歴を残さないフォルダの登録/解除
				itemnum++;
				if (mServer.getSelect() != DEF.INDEX_LOCAL) {
					// SMBならダウンロード
					itemnum++;
				}
			}
			else {
				if (mServer.getSelect() != DEF.INDEX_LOCAL) {
					// SMBならダウンロード
					itemnum++;
				}
			}
			if (renmenu) {
				// ファイル名変更
				itemnum++;
			}
			if (delmenu) {
				 // ディレクトリ削除あり
				itemnum++;
			}
			if (mFileData.getType() != FileData.FILETYPE_TXT && mFileData.getType() != FileData.FILETYPE_WEB) {
				// サムネイルキャッシュ削除
				itemnum++;
				// 親ディレクトリのサムネイルとして設定
				itemnum++;
			}
			if (mFileData.getType() != FileData.FILETYPE_DIR && mFileData.getType() != FileData.FILETYPE_TXT && mFileData.getType() != FileData.FILETYPE_WEB) {
				// 先頭ページを範囲選択してサムネイルに設定
				itemnum++;
			}
			boolean clearmenu = false;
			if (mmEncryption) {
				mImageMgr = new ImageManager(mActivity, DEF.relativePath(mActivity, mURI, mPath), mFileData.getName(), mServer.getUser(), mServer.getPass(), 0, mHandler, mHidden, 0, 1);
				if (mImageMgr.loadPasswordFromPreferences(DEF.relativePath(mActivity, mURI, mPath, mFileData.getName())) != "") {
					itemnum++;
					clearmenu = true;
				}
			}
			else {
                mUriFilePath = "";
            }

			// ここから設定
			items = new String[itemnum];

			if (mFileData.getType() != FileData.FILETYPE_DIR && mFileData.getType() != FileData.FILETYPE_TXT && mFileData.getType() != FileData.FILETYPE_EPUB && mFileData.getType() != FileData.FILETYPE_WEB) {
				if (mTapExpand) {
					// zip/rar/pdfファイルを開く
					items[i] = ope7;
				}
				else {
					// zip/rar/pdfファイルを展開
					items[i] = ope5;
				}
				mOperate[i] = OPERATE_EXPAND;
				i++;
			}

			if (mFileData.getType() == FileData.FILETYPE_EPUB) {
				// zip/rar/pdfファイルを展開
				items[i] = ope5;
				mOperate[i] = OPERATE_EXPAND;
				i++;
				if (DEF.TEXT_VIEWER == mEpubViewer) {
					// zip/rar/pdfファイルを開く
					items[i] = ope7;
				} else {
					// Epubビュワーで開く
					items[i] = ope11;
				}
				mOperate[i] = OPERATE_EPUB;
				i++;
			}

			if (state != -1) {
				// 未読にする
				items[i] = ope0;
				mOperate[i] = OPERATE_NONREAD;
				i++;
			}

			if (state != -2) {
				// 既読にする
				items[i] = ope1;
				mOperate[i] = OPERATE_READ;
				i++;
			}

			if (state != -1) {
				// 先頭から読む
				items[i] = ope10;
				mOperate[i] = OPERATE_FIRST;
				i++;
			}

			if (mFileData.getType() == FileData.FILETYPE_DIR) {
				// フォルダを開く
				items[i] = ope2;
				mOperate[i] = OPERATE_OPEN;
				i++;
				// 閲覧履歴を残さないフォルダの登録/解除
				items[i] = res.getString(NoHistoryFolders.isRegistered(mSharedPreferences, mServer.getHost(), mPath + mFileData.getName())
						? R.string.ope14off : R.string.ope14on);
				mOperate[i] = OPERATE_NOHISTORY;
				i++;
				if (mServer.getSelect() != DEF.INDEX_LOCAL) {
					// SMBならダウンロード
					items[i] = ope4;
					mOperate[i] = OPERATE_DOWN;
					i++;
				}
			}
			else {
				if (mServer.getSelect() != DEF.INDEX_LOCAL) {
					// SMBならダウンロード
					items[i] = ope4;
					mOperate[i] = OPERATE_DOWN;
					i++;
				}
			}
			if (renmenu) {
				// ファイル名変更
				items[i] = ope8;
				mOperate[i] = OPERATE_RENAME;
				i++;
			}
			if (delmenu) {
				// ディレクトリ削除あり
				items[i] = ope3;
				mOperate[i] = OPERATE_DEL;
				i++;
			}
			if (mFileData.getType() != FileData.FILETYPE_DIR && mFileData.getType() != FileData.FILETYPE_TXT && mFileData.getType() != FileData.FILETYPE_WEB) {
				// 先頭ページを範囲選択してサムネイルに設定
				items[i] = ope101;
				mOperate[i] = OPERATE_SETTHUMBCROPPED;
				i++;
			}
			if (mFileData.getType() != FileData.FILETYPE_TXT && mFileData.getType() != FileData.FILETYPE_WEB) {
				// 親ディレクトリのサムネイルに設定
				items[i] = ope100;
				mOperate[i] = OPERATE_SETTHUMBASDIR;
				i++;
			}
			if (mFileData.getType() != FileData.FILETYPE_TXT && mFileData.getType() != FileData.FILETYPE_WEB) {
				// サムネイルキャッシュ削除
				items[i] = ope9;
				mOperate[i] = OPERATE_DELCACHE;
				i++;
			}
			if (mFileData.getType() == FileData.FILETYPE_ARC) {
				// ファイルリストのキャッシュ削除
				items[i] = ope12;
				mOperate[i] = OPERATE_DELFILELISTCACHE;
				i++;
			}
			if (mFileData.getType() == FileData.FILETYPE_ARC) {
				// ファイルリストを再生成して開く
				items[i] = ope13;
				mOperate[i] = OPERATE_REGENERATEFILECACHE;
				i++;
			}
			if (mFileData.getType() == FileData.FILETYPE_ARC && clearmenu) {
				// 圧縮ファイルのパスワードの消去
				items[i] = ope14;
				mOperate[i] = OPERATE_ARCHIVEPASSWORDCLEAR;
				i++;
			}
		}
		ListDialog.setDisplayScale(100);
		mListDialog = new ListDialog(this, R.style.MyDialog, title, items, -1, new ListSelectListener() {
			@SuppressWarnings("deprecation")
			@Override
			public void onSelectItem(int item) {
				if (mFileData == null) {
					// ファイル情報がない
					return;
				}
				if (item < 0 || mOperate.length <= item) {
					// 選択インデックスが範囲外
					return;
				}

				switch (mOperate[item]) {
					case OPERATE_EXPAND:	// ファイルの展開
						// サムネイル解放
						releaseThumbnail();

						if (mTapExpand) {
							// zip/rar/pdfファイルを開く
							openFile(mFileData, "");
						}
						else {
							// zip/rar/pdfファイルを展開
							expandCompFile(mFileData.getName(), null, mFileData.getType());
						}
						break;

					case OPERATE_EPUB: // ビュワーで開く
						if (DEF.TEXT_VIEWER == mEpubViewer) {
							// zip/rar/pdfファイルを開く
							openCompFile(mFileData.getName(), false);
						} else {
							// Epubビュワーで開く
							openEpubFile(mFileData.getName());
						}
						break;

					case OPERATE_NONREAD:	// 未読にする
					case OPERATE_FIRST:		// 先頭から読む
						// 別スレッドで実行させる
						mNowItem = item;
						break;

					case OPERATE_READ: // 既読にする
						// 別スレッドで実行させる
						mNowItem = item;
						break;

					case OPERATE_OPEN:		// ディレクトリ内のイメージ表示
						// サムネイル解放
						releaseThumbnail();

						openImageDir(mFileData.getName());
						break;

					case OPERATE_DEL: // ファイル削除
						showDialog(DEF.MESSAGE_FILE_DELETE);
						break;

					case OPERATE_NOHISTORY: // 閲覧履歴を残さないフォルダの登録/解除
						toggleNoHistoryFolder(mPath + mFileData.getName());
						break;

					case OPERATE_DOWN: // ダウンロード
						showDialog(DEF.MESSAGE_DOWNLOAD);
						break;

					case OPERATE_RENAME: // ファイル名変更
						removeDialog(DEF.MESSAGE_FILE_RENAME);
						showDialog(DEF.MESSAGE_FILE_RENAME);
						break;

					case OPERATE_DELCACHE: // サムネイルキャッシュ削除
						new Thread(new Runnable() {
							@Override
							public void run() {
								try {
									// キャッシュの削除
									ThumbnailLoader.deleteThumbnailCache(DEF.relativePath(mActivity, mURI, mPath, mFileData.getName()), mThumbSizeW, mThumbSizeH);
									// イメージ取得をスキップさせるためのマーキング情報の解除
									String path = DEF.createUrl(DEF.relativePath(mActivity, mURI, mPath, mFileData.getName()), mServer.getUser(), mServer.getPass());
									Editor ed = mSharedPreferences.edit();
									ed.remove(path + "#noimage");
									ed.apply();
									// サムネイル解放と再読み込みはUIスレッド(またはスレッドセーフなハンドラー)経由で実行する
									mActivity.runOnUiThread(new Runnable() {
										@Override
										public void run() {
											// サムネイル解放
											releaseThumbnail();
											// サムネイルを読み直す
											loadThumbnail(true);
										}
									});
								}
								catch (Exception e) {
									Logcat.e(logLevel, "Delete cache error: " + e.getMessage());
								}
							}
						}).start();
						break;

					case OPERATE_SETTHUMBASDIR:		// 親ディレクトリのサムネイルとして設定
						mThumbnailLoader.setThumbnailCache(DEF.relativePath(mActivity, mURI, mPath, mFileData.getName()), DEF.relativePath(mActivity, mURI, mPath));
						break;

					case OPERATE_SETTHUMBCROPPED:		// クロップしてサムネイルに設定
						Intent intent = new Intent(mActivity, CropImageActivity.class);
						intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
						intent.putExtra("Path", DEF.relativePath(mActivity, mURI, mPath));
						intent.putExtra("File", mFileData.getName());
						intent.putExtra("User", mServer.getUser());
						intent.putExtra("Pass", mServer.getPass());
						intent.putExtra("aspectRatio", (float) mThumbSizeW / (float) mThumbSizeH);
						// サムネイル解放
						releaseThumbnail();
						startActivityForResult(intent, DEF.REQUEST_CROP);
						break;
					case OPERATE_DELFILELISTCACHE: // ファイルリストのキャッシュ削除
						// ファイルリストのキャッシュ削除
						DeleteFileListCache(DEF.relativePath(mActivity, mURI, mPath), mFileData.getName());
						break;
					case OPERATE_REGENERATEFILECACHE: // ファイルリストを再生成して開く
						// ファイルリストのキャッシュ削除
						DeleteFileListCache(DEF.relativePath(mActivity, mURI, mPath), mFileData.getName());
						// サムネイル解放
						releaseThumbnail();
						// ファイルオープン
						openFile(mFileData, "");
						break;
					case OPERATE_ARCHIVEPASSWORDCLEAR:
						// 圧縮ファイルのパスワードの消去
						mImageMgr.clearPasswordFromPreferences(DEF.relativePath(mActivity, mURI, mPath, mFileData.getName()));
						Toast.makeText(mActivity, getResources().getString(R.string.passwordclear), Toast.LENGTH_SHORT).show();
						break;

				}
			}

			@Override
			public void onClose() {
				// 終了
				mListDialog = null;
				mListScreenView.update(ListScreenView.AREATYPE_FILELIST);
			}
		});
		mListDialog.show();

		Logcat.d(logLevel, "終了します.");
	}

	/**
	 * 履歴系リストの長押し選択表示
	 */
	private void showRecordLongClickDialog() {
		int logLevel = Logcat.LOG_LEVEL_WARN;
		if (mListDialog != null) {
			return;
		}

		Resources res = getResources();

		String title = res.getString(R.string.opeTitle);

		// RecordList.TYPE_xxx が入る
		int listtype = mListScreenView.getListType();

		if (listtype == RecordList.TYPE_DIRECTORY) {
			String[] items = new String[1];
			items[0] = res.getString(R.string.bm02);
			ListDialog.setDisplayScale(100);
			mListDialog = new ListDialog(this, R.style.MyDialog, title, items, -1, new ListSelectListener() {
				@Override
				public void onSelectItem(int item) {
					switch (item) {
						case 0: { // ブックマーク削除
							showDialog(DEF.MESSAGE_RECORD_DELETE);
							break;
						}
					}
				}

				@Override
				public void onClose() {
					// 終了
					mListDialog = null;
				}
			});
			mListDialog.show();
		}
		else if (listtype == RecordList.TYPE_SERVER) {
			Logcat.d(logLevel, "サーバーリストのアイテムが長押しされました.");
			// サーバーリストのアイテムが長押しされた
			int serverindex = mSelectRecord.getServer(); // サーバーのキーインデックス
			if (serverindex == DEF.INDEX_LOCAL) {
				Logcat.d(logLevel, "ローカルを選択しました.");
				showDialog(DEF.MESSAGE_RESETLOCAL);
			}
			else {
				Logcat.d(logLevel, "ローカル以外のサーバーを選択しました.");
				showDialog(DEF.MESSAGE_EDITSERVER);
			}
		}
		else if (listtype == RecordList.TYPE_MENU) {
			;
		}
		else if (listtype == RecordList.TYPE_SEARCH) {
			// 検索結果の長押しメニューは無し
			;
		}
		else if (listtype == RecordList.TYPE_LIBRARY) {
			showLibraryLongClickDialog(mSelectPos);
		}
		else if (listtype == RecordList.TYPE_BOOKMARK || listtype == RecordList.TYPE_HISTORY) {
			String[] items = new String[3];
			items[0] = res.getString(R.string.bm00);
			items[1] = res.getString(R.string.bm01);
			items[2] = res.getString(listtype == RecordList.TYPE_HISTORY ? R.string.bm02History : R.string.bm02);
			ListDialog.setDisplayScale(100);
			mListDialog = new ListDialog(this, R.style.MyDialog, title, items, -1, new ListSelectListener() {
				@Override
				public void onSelectItem(int item) {
					switch (item) {
						case 0: { // フォルダを開く
							int server = mSelectRecord.getServer();
							String path = mSelectRecord.getPath();
							if (mSelectRecord.getType() == RecordItem.TYPE_COMPTEXT) {
								if (path != null && path.length() > 0) {
									int idx = path.lastIndexOf('/'); // 最後に/がついているので飛ばす
									if (idx > 2) {
										path = path.substring(0, idx + 1);
									}
								}
							}
							moveFileSelectFromServer(server, path);
							switchFileList(); // ファイルリストをアクティブ化
							break;
						}
						case 1: { // 編集
							// showDialog(DEF.MESSAGE_RENAME);
							BookmarkDialog renameDlg = new BookmarkDialog(mActivity, R.style.MyDialog);
							renameDlg.setBookmarkListear(mActivity);
							renameDlg.setName(mSelectRecord.getDispName());
							renameDlg.show();
							break;
						}
						case 2: { // ブックマーク削除
							showDialog(DEF.MESSAGE_RECORD_DELETE);
							break;
						}
					}
				}

				@Override
				public void onClose() {
					// 終了
					mListDialog = null;
				}
			});
			mListDialog.show();
		}
	}

	/**
	 * しおり削除のメニューを表示
	 */
	private void showShioriDialog() {
		Resources res = getResources();
		String siori0 = res.getString(R.string.siori00); // すべてのしおり
		String siori1 = res.getString(R.string.siori01); // ファイルがないしおり
		String siori2 = res.getString(R.string.siori02); // このディレクトリのしおり
		String siori3;
		if (mServer.getSelect() == DEF.INDEX_LOCAL) {
			siori3 = res.getString(R.string.siori03_1); // ローカル上のしおり
		}
		else {
			siori3 = res.getString(R.string.siori03_2); // このサーバー上のしおり
		}
		final String[] items = { siori0, siori1, siori2, siori3 };

		String title = res.getString(R.string.sioriTitle);
		ListDialog.setDisplayScale(100);
		mListDialog = new ListDialog(this, R.style.MyDialog, title, items, -1, new ListSelectListener() {
			@Override
			public void onSelectItem(int item) {
				// 別スレッドで実行させる
				mNowItem = item + 1;
			}

			@Override
			public void onClose() {
				// 終了
				mListDialog = null;
			}
		});
		mListDialog.show();
	}

	// しおり削除のメニューのスレッド
	private class MultiThread3 extends Thread {
		int logLevel = Logcat.LOG_LEVEL_WARN;
		public void run() {
			boolean stop = true;
			try {
				while (stop) {
					// しおり削除のメニューからの処理が始まるまで待機
					if (mNowItem != -1) {
						stop = false;
					}
					mMultiThread3.sleep(500);
				}
			} catch  (Exception e) {
				Logcat.e(logLevel, "", e);
			}
			try {
				Editor ed = mSharedPreferences.edit();
				switch (mNowItem) {
					case 1:
					case 2:
					case 4:
						Map<String, ?> keys = mSharedPreferences.getAll();
						if (keys != null) {
							for (String key : keys.keySet()) {
								if (mNowItem == 4) {
									String user = mServer.getUser();
									String pass = mServer.getPass();
									String uri = DEF.createUrl(mURI, user, pass).toLowerCase() + "/";
									int urilen = uri.length();
									if (key.length() < urilen) {
										continue;
									}
									else if (!key.substring(0, urilen + 1).toLowerCase().equals(uri)) {
										// URI部分が一致する場合のみ削除する
										continue;
									}
								}
								else {
									int len = key.length();
									if ((len >= 1 && key.substring(0, 1).equals("/"))) {
										// ローカルのしおり削除
										if (mNowItem == 2 && new File(key).exists()) {
											// 存在するので削除しない
											continue;
										}
									}
									else if (mServer.getSelect() != DEF.INDEX_LOCAL) {
										// サーバーのしおり削除
										if (mNowItem == 2) {
											try {
												if (FileAccess.exists(mActivity, key, "", "")) {
													// 存在するので削除しない
													continue;
												}
											}
											catch (Exception e) {
												// 参照不可の場合は削除しない
												continue;
											}
										}
									}
									else {
										continue;
									}
								}
								ed.remove(key);
							}
						}
						break;
					case 3:
						String user = mServer.getUser();
						String pass = mServer.getPass();
						ArrayList<FileData> files = mFileList.getFileList();
						for (int i = 0; i < files.size(); i++) {
							// しおり削除のダイアログのプログレスバー表示を更新
							numerator = i;
							denominator = files.size();
							progress = (int)(((float)(i) / (float)files.size()) * 100);
							FileData data = files.get(i);
							if (data.getType() == FileData.FILETYPE_ARC || data.getType() == FileData.FILETYPE_TXT || data.getType() == FileData.FILETYPE_DIR) {
								// .zip又はディレクトリのしおり削除
								String uri = DEF.createUrl(DEF.relativePath(mActivity, mURI, mPath, data.getName()), user, pass);
								ed.remove(uri);
								uri = DEF.createUrl(DEF.relativePath(mActivity, mURI, mPath, data.getName()) + "#date", user, pass);
								ed.remove(uri);
							}
						}
						break;
				}
				ed.apply();
				threadstartcheck2 = true;
				// しおり削除の完了のフラグをクリア
				threadstartcheck = false;
				// ファイルリストの更新ダイアログの表示スレッドを起動
				if (mMultiThread2 == null) {
					mMultiThread2 = new MultiThread2();
					mMultiThread2.start();
				}
				// ファイルリストの更新
				updateListView();
				threadstartcheck = true;
				mNowItem = -1;
			} catch  (Exception e) {
				Logcat.e(logLevel, "", e);
			}
			// スレッドを終了させて最初から始める
			msendResult3();
		}
	}
	private static void msendResult3() {
		// スレッドを終了させて最初から始める
		mMultiThread3 = null;
	}

	// しおり削除ダイアログの表示スレッド
	private class MultiThread4 extends Thread {
		int logLevel = Logcat.LOG_LEVEL_WARN;
		public void run() {
			boolean stop = true;
			try {
				while (stop) {
					// しおり削除のメニューからの処理が始まるまで待機
					if (mNowItem != -1) {
						stop = false;
					}
					mMultiThread4.sleep(10);
				}
			} catch  (Exception e) {
				Logcat.e(logLevel, "", e);
			}
			try {
				try {
					// 頻繁に表示が行われるのを防ぐため500ミリ秒間待機
					for (int i = 0 ; i < 50 ; i++) {
						if (threadstartcheck2) {
							// 500ミリ秒の間に読み込み完了すれば戻る
							// スレッドを終了させて最初から始める
							msendResult4();
							return;
						}
						mMultiThread4.sleep(10);
					}
				} catch (Exception e) {
					Logcat.e(logLevel, "", e);
				}
				// しおり削除のダイアログの表示を準備
				Resources res = mActivity.getResources();
				// しおり削除中はダイアログの表示をキャンセルさせないようにする
				mProgressDialog = new CustomProgressDialog(res.getString(R.string.deletesiori), res.getString(R.string.deletingsiori),false, mHandler, mProgressbarMode);
				supportFragmentManager = mActivity.getSupportFragmentManager();
				// メイン画面で表示させるためハンドラを得る
				mainHandler = new Handler(Looper.getMainLooper());
				// メイン画面で表示
				mainHandler.post(() -> {
					// ダイアログの表示
					mProgressDialog.show(supportFragmentManager, TAG);
					// プログレスバーをリセット
					mProgressDialog.setProgress(0, 0, 0);
				});

				// しおり削除の位置の変化量をクリア
				old_progress = progress;
				stop = true;
				while (stop) {
					if (threadstartcheck2) {
						// しおり削除が完了していれば終了させる
						// メイン画面で表示
						mainHandler.post(() -> {
							mProgressDialog.dismissAllowingStateLoss();
						});
						// ループ終了
						stop = false;
					}
					else if (old_progress != progress) {
						// しおり削除の位置が変化したらプログレスバーを更新
						int finalProgress = progress;
						// メイン画面で表示
						mainHandler.post(() -> {
							mProgressDialog.setProgress(finalProgress, numerator, denominator);
						});
						// 次の位置と比較するため値を保存
						old_progress = progress;
					}
				}
			} catch (Exception e) {
				Logcat.e(logLevel, "", e);
			}
			// スレッドを終了させて最初から始める
			msendResult4();
		}
	}
	private static void msendResult4() {
		// スレッドを終了させて最初から始める
		mMultiThread4 = null;
	}

	// サムネイルキャッシュ削除のスレッド
	private class MultiThread5 extends Thread {
		int logLevel = Logcat.LOG_LEVEL_WARN;
		public void run() {
			try {
				// サムネイルキャッシュ削除
				ThumbnailLoader.deleteThumbnailCache(0); // 0個を残す
				switchFileList();
				loadThumbnail(true);
				threadstartcheck3 = true;
			} catch (Exception e) {
				Logcat.e(logLevel, "", e);
			}
			// スレッドを終了させて最初から始める
			msendResult5();
		}
	}
	private static void msendResult5() {
		// スレッドを終了させて最初から始める
		mMultiThread5 = null;
	}

	// サムネイルキャッシュ削除ダイアログの表示スレッド
	private class MultiThread6 extends Thread {
		int logLevel = Logcat.LOG_LEVEL_WARN;
		public void run() {
			try {
				try {
					// 頻繁に表示が行われるのを防ぐため500ミリ秒間待機
					for (int i = 0 ; i < 50 ; i++) {
						if (threadstartcheck3) {
							// 500ミリ秒の間に読み込み完了すれば戻る
							// スレッドを終了させて最初から始める
							msendResult6();
							return;
						}
						mMultiThread6.sleep(10);
					}
				} catch (Exception e) {
					Logcat.e(logLevel, "", e);
				}
				// サムネイルキャッシュ削除のダイアログの表示を準備
				Resources res = mActivity.getResources();
				// サムネイルキャッシュ削除中はダイアログの表示をキャンセルさせないようにする
				mProgressDialog = new CustomProgressDialog(res.getString(R.string.thumbMenu), res.getString(R.string.deletingsiori),false, mHandler, mProgressbarMode);
				supportFragmentManager = mActivity.getSupportFragmentManager();
				// メイン画面で表示させるためハンドラを得る
				mainHandler = new Handler(Looper.getMainLooper());
				// メイン画面で表示
				mainHandler.post(() -> {
					// ダイアログの表示
					mProgressDialog.show(supportFragmentManager, TAG);
					// プログレスバーをリセット
					mProgressDialog.setProgress(0, 0, 0);
				});

				// サムネイルキャッシュ削除の位置の変化量をクリア
				old_progress = progress;
				boolean stop = true;
				while (stop) {
					progress = ThumbnailLoader.GetThumbnailPosition();
					numerator = ThumbnailLoader.GetThumbnailNumerator();
					denominator = ThumbnailLoader.GetThumbnailDenominator();
					if (threadstartcheck3) {
						// サムネイルキャッシュ削除が完了していれば終了させる
						// メイン画面で表示
						mainHandler.post(() -> {
							mProgressDialog.dismissAllowingStateLoss();
						});
						// ループ終了
						stop = false;
					}
					else if (old_progress != progress) {
						// サムネイルキャッシュ削除の位置が変化したらプログレスバーを更新
						int finalProgress = progress;
						// メイン画面で表示
						mainHandler.post(() -> {
							mProgressDialog.setProgress(finalProgress, numerator, denominator);
						});
						// 次の位置と比較するため値を保存
						old_progress = progress;
					}
				}
			} catch (Exception e) {
				Logcat.e(logLevel, "", e);
			}
			// スレッドを終了させて最初から始める
			msendResult6();
		}
	}
	private static void msendResult6() {
		// スレッドを終了させて最初から始める
		mMultiThread6 = null;
	}

	/**
	 * タイル・リスト切替ダイアログ
	 */
	private void showListModeDialog() {
		if (mListDialog != null) {
			return;
		}
		String[] items = new String[4];
		Resources res = getResources();

		String title = res.getString(R.string.lmTitle);
		items[0] = res.getString(R.string.listmode00);
		items[1] = res.getString(R.string.listmode01);
		items[2] = res.getString(R.string.listmode02);
		items[3] = res.getString(R.string.listmode03);
		int select = 0;
		select = (mListMode == FileListArea.LISTMODE_LIST ? 0 : 2) + (mThumbnail ? 0 : 1);
		ListDialog.setDisplayScale(100);
		mListDialog = new ListDialog(this, R.style.MyDialog, title, items, select, new ListSelectListener() {
			public void onSelectItem(int pos) {
				boolean isChange = false;
				switch (pos) {
					case 0: {
						// サムネイルあり
						if (!mThumbnail) {
							mThumbnail = true;
							isChange = true;
						}
						mListMode = FileListArea.LISTMODE_LIST;
						break;
					}
					case 1: {
						// サムネイルなし
						if (mThumbnail) {
							;
							mThumbnail = false;
							isChange = true;
						}
						mListMode = FileListArea.LISTMODE_LIST;
						break;
					}
					case 2: {
						// サムネイルあり
						if (!mThumbnail) {
							mThumbnail = true;
							isChange = true;
						}
						mListMode = FileListArea.LISTMODE_TILE;
						break;
					}
					default: {
						// サムネイルなし
						if (mThumbnail) {
							;
							mThumbnail = false;
							isChange = true;
						}
						mListMode = FileListArea.LISTMODE_TILE;
						break;
					}
				}
				// 表示を反映
				mListScreenView.setListMode(mListMode);
				if (isChange) {
					if (mThumbnailGrid) {
						// サムネイルグリッドを列数で指定する場合は読み直す
						loadListView();
					}
					mListScreenView.setThumbnail(mThumbnail, mThumbSizeW, mThumbSizeH, mListThumbSizeH);
				}
				mListScreenView.notifyUpdate(RecordList.TYPE_FILELIST);
				saveListMode(true);
				if (isChange) {
					loadThumbnail(true);
				}
			}

			@Override
			public void onClose() {
				// 終了
				mListDialog = null;
			}
		});
		mListDialog.show();
	}

	/**
	 * リストをソート
	 */
	private void sortList(int listtype) {
		// リストのソートをバックグラウンドで実行
		final FileData[] nextfile = {null};
		final boolean[] result = {false};
		// リストのソートのダイアログの表示を準備
		Resources res = mActivity.getResources();
		// リストのソート中はダイアログの表示をキャンセルさせないようにする
		mNoneProgressDialog = new CustomNoneProgressDialog(res.getString(R.string.sortListTitle), res.getString(R.string.sortlist), mHandler);
		supportFragmentManager = mActivity.getSupportFragmentManager();
		// メイン画面で表示させるためハンドラを得る
		mainHandler = new Handler(Looper.getMainLooper());
		// メイン画面で表示
		mainHandler.post(() -> {
			// ダイアログの表示
			mNoneProgressDialog.show(supportFragmentManager, TAG);
		});
		ExecutorService executor = Executors.newSingleThreadExecutor();
		Handler handler = new Handler(Looper.getMainLooper());
		executor.execute(new Runnable() {
			@Override
			public void run() {
				try {
					sortListMain(listtype);
				}
				catch (Exception e) {
					e.printStackTrace();
				}
				finally {
					// 処理が完了したらメインスレッドに戻してダイアログを閉じる
					handler.post(new Runnable() {
						@Override
						public void run() {
							mainHandler.post(() -> {
								mNoneProgressDialog.dismissAllowingStateLoss();
							});
						}
					});
				}
			}
		});
	}

	private void sortListMain(int listtype) {
		if (listtype == RecordList.TYPE_FILELIST) {
			if (mFileList == null || mFileList.getFileList() == null) {
				return;
			}

			// リストにソートを反映
			mFileList.setMode(mSortMode, mKeepSortShuffle);
			mListScreenView.setListSortType(listtype, mSortMode); // タイトル更新
			// リストの内容設定
			if (mFileList.getFileList() != null) {
				mListScreenView.setFileList(mFileList.getFileList(), false);
			}
			mListScreenView.notifyUpdate(listtype);

			Editor ed = mSharedPreferences.edit();
			ed.putString(DEF.KEY_LISTSORT, Integer.toString(mSortMode));
			ed.apply();

			// サムネイル読み直し
			loadThumbnail(true);

		}
		else if (listtype == RecordList.TYPE_SERVER || listtype == RecordList.TYPE_MENU || listtype == RecordList.TYPE_SEARCH || listtype == RecordList.TYPE_LIBRARY) {
			mListScreenView.notifyUpdate(listtype);
			return;
		}
		else {
			// ソート切り替え
			ArrayList<RecordItem> recordList = mListScreenView.getList(listtype);
			if (recordList != null) {
				Collections.sort(recordList, new BookmarkComparator(mSortType));
			}

			mListScreenView.setListSortType(listtype, mSortType);
			mListScreenView.notifyUpdate(listtype);

			Editor ed = mSharedPreferences.edit();
			if (listtype == RecordList.TYPE_BOOKMARK) {
				ed.putInt("RBSort", mSortType);
			}
			else if (listtype == RecordList.TYPE_DIRECTORY) {
				ed.putInt("RDSort", mSortType);
			}
			else {
				ed.putInt("RHSort", mSortType);
			}
			ed.apply();
		}
	}

	/**
	 * 親フォルダに移動
	 */
	private void moveParentDir() {
		int pos = 0;
		String cursor = FileAccess.filename(mActivity, mPath);
		String path = FileAccess.parent(mActivity, mPath);
		moveFileSelect(mURI, path, cursor, true);
	}

	/**
	 * パスの移動
	 */
	private void moveFileSelect(String uri, String path, int topindex, boolean history) {
		// 移動
		moveFileSelectProc(uri, path, history);

		// リスト再ロード
		loadListView(topindex);
	}

	/**
	 * パスの移動
	 */
	private void moveFileSelect(String uri, String path, String cursor, boolean history) {
		// 移動
		moveFileSelectProc(uri, path, history);

		// リスト再ロード
		loadListView(cursor);
	}

	/**
	 * パスの移動
	 */
	private void moveFileSelect(String uri, String path, boolean history) {
		// 移動
		moveFileSelectProc(uri, path, history);

		// リスト再ロード
		loadListView();
	}

	/**
	 * パスの移動
	 */
	private void moveFileSelect(int serverindex, boolean history) {
		ServerSelect server = new ServerSelect(mSharedPreferences, this);

		String uri = server.getURI(serverindex);
		String path = server.getPath(serverindex);

		// 移動
		moveFileSelectProc(uri, path, history);

		mServer = server;
		mServer.select(serverindex);
		setServerPortPassiveMode(mServer);

		if (mTabMode) {
			int currentPosition = viewPager.getCurrentItem();
			adapter.setTabServerSelect(currentPosition, serverindex);
		}
		// リスト再ロード
		loadListView();
	}

	/**
	 * パスの移動
	 */
	private boolean moveFileSelectFromServer(int svrindex, String path) {
		int logLevel = Logcat.LOG_LEVEL_WARN;
		Logcat.d(logLevel, "svrindex=" + svrindex  + ", path=" + path);
		ServerSelect server = new ServerSelect(mSharedPreferences, this);
		if (svrindex != DEF.INDEX_LOCAL) {
			server.select(svrindex);
		}
		if (mTabMode) {
			int currentPosition = viewPager.getCurrentItem();
			adapter.setTabServerSelect(currentPosition, svrindex);
		}
		String uri = server.getURI();
		Logcat.v(logLevel, "uri=" + uri);
		if (server.getAccesType() == DEF.ACCESS_TYPE_SMB && uri.equalsIgnoreCase("smb://")) {
			Logcat.v(logLevel, "return false");
			return false;
		}
		if (server.getAccesType() == DEF.ACCESS_TYPE_SAF && uri.isEmpty()) {
			Logcat.v(logLevel, "return false");
			return false;
		}
		if (server.getAccesType() == DEF.ACCESS_TYPE_WEBDAV && (!uri.startsWith("http://") && !uri.startsWith("https://") && !uri.startsWith("webdav://"))) {
			Logcat.v(logLevel, "return false");
			return false;
		}
		if (server.getAccesType() == DEF.ACCESS_TYPE_FTP && uri.equalsIgnoreCase("ftp://")) {
			Logcat.v(logLevel, "return false");
			return false;
		}
		if (server.getAccesType() == DEF.ACCESS_TYPE_FTPS && uri.equalsIgnoreCase("ftps://")) {
			Logcat.v(logLevel, "return false");
			return false;
		}
		if (server.getAccesType() == DEF.ACCESS_TYPE_SFTP && uri.equalsIgnoreCase("sftp://")) {
			Logcat.v(logLevel, "return false");
			return false;
		}
		// 移動
		moveFileSelectProc(uri, path, true);

		mServer = server;
		setServerPortPassiveMode(mServer);

		// リスト再ロード
		loadListView();
		return true;
	}

	/**
	 * パスの移動
	 *
	 * @param history
	 *            true:履歴に保存する
	 */
	private void moveFileSelectProc(String uri, String path, boolean history) {
		if (history) {
			if (!uri.equals(mURI) || !path.equals(mPath)) {
				// タイルの場合
				if (mPathHistory != null) {
					int topindex = mListScreenView.mFileListArea.getTopIndex();
					mPathHistory.push(mServer.getCode(), mPath, topindex);
				}
			}
		}
		if	(!uri.equals(mURI) || !path.equals(mPath))	{
			// パスが更新された場合はファイルリストをフラッシュ
			mFileList.FlushFileList();
		}

		if (mTabMode) {
			int currentPosition = viewPager.getCurrentItem();
			adapter.setTabUri(currentPosition, uri);
			adapter.setTabPath(currentPosition, path);
		}
		// 新しいパスを設定
		mURI = uri;
		mPath = path;
	}

	/**
	 * Everything検索キーワード入力ダイアログを表示
	 */
	private void showEverythingSearchDialog() {
		Resources res = getResources();
		String title = res.getString(R.string.everythingSearchTitle);
		String hint = res.getString(R.string.everythingSearchHint);
		mTextInputDialog = new TextInputDialog(mActivity, R.style.MyDialog, title, hint, "", "", new TextInputDialog.SearchListener() {
			@Override
			public void onSearch(String text) {
				if (text != null && !text.isEmpty()) {
					EverythingClient.search(mActivity, text, mHandler, mSharedPreferences);
				}
			}

			@Override
			public void onCancel() {
			}

			@Override
			public void onClose() {
				mTextInputDialog = null;
			}
		});
		mTextInputDialog.show();
	}

	/**
	 * Everything検索結果を「検索」タブの専用エリアへ反映し、そのタブに切り替える。
	 * タブの先頭には再検索用のダミー項目を常に置く(listpos==0はonItemClickで横取りする)。
	 */
	private void showEverythingResults(ArrayList<FileData> results) {
		ArrayList<RecordItem> recordList = buildSearchRecordList(results);
		mListScreenView.setSearchList(recordList);

		int searchIndex = mListScreenView.getListIndex(RecordList.TYPE_SEARCH);
		if (searchIndex >= 0) {
			mListScreenView.setListIndex(searchIndex, 0);
		}
		mListScreenView.notifyUpdate(RecordList.TYPE_SEARCH);

		if (results == null || results.isEmpty()) {
			Toast.makeText(mActivity, getResources().getString(R.string.everythingSearchNoResult), Toast.LENGTH_SHORT).show();
		}
	}

	/**
	 * Everythingの検索結果(FileDataのURIはsmb://ホスト/共有/パス/ファイル名)を、
	 * 先頭の再検索用ダミー項目 + 実際の結果(RecordItem)のリストへ変換する。
	 * 各結果はホスト名から登録済みSMBサーバーを検索し、一致すればそのサーバーの
	 * user/passでそのまま開けるようにserver/path/fileを設定する(一致しなければ
	 * EVERYTHING_NO_SERVERを設定し、タップ時にToastで通知する)。
	 */
	private ArrayList<RecordItem> buildSearchRecordList(ArrayList<FileData> results) {
		Resources res = getResources();
		ArrayList<RecordItem> list = new ArrayList<RecordItem>();

		// 先頭: タップで再検索できるダミー項目(listpos==0)
		RecordItem prompt = new RecordItem();
		prompt.setType(RecordItem.TYPE_NONE);
		prompt.setServer(DEF.INDEX_LOCAL);
		prompt.setPath("");
		prompt.setFile("");
		prompt.setDispName(res.getString(R.string.everythingSearchPrompt));
		list.add(prompt);

		if (results == null) {
			return list;
		}

		ServerSelect servers = new ServerSelect(mSharedPreferences, this);
		for (int i = 0; i < results.size(); i++) {
			FileData fd = results.get(i);
			String uri = fd.getPath();
			if (uri == null || !uri.startsWith("smb://")) {
				continue;
			}

			// 登録済みサーバーの「host」欄はIPのみの場合と、"IP/共有名"のように共有名まで
			// 含む場合があるため、"smb://"+host を丸ごとURIの接頭辞として比較する。
			// 複数一致した場合はより長く(具体的に)一致したサーバーを優先する。
			int matchedIndex = EVERYTHING_NO_SERVER;
			String matchedRoot = null;
			for (int s = 0; s < DEF.MAX_SERVER; s++) {
				if (servers.getAccessType(s) != DEF.ACCESS_TYPE_SMB) {
					continue;
				}
				String host = servers.getHost(s);
				if (host == null || host.isEmpty()) {
					continue;
				}
				String root = "smb://" + host;
				if (uri.regionMatches(true, 0, root, 0, root.length())
						&& (uri.length() == root.length() || (uri.charAt(root.length()) == '/' || uri.charAt(root.length()) == ':'))
						&& (matchedRoot == null || root.length() > matchedRoot.length())) {
					matchedIndex = s;
					matchedRoot = root;
				}
			}

			// 一致したサーバーのルートより後ろの部分からディレクトリ(とファイル名)を取り出す
			String afterRoot = matchedRoot != null ? uri.substring(matchedRoot.length()) : uri.substring("smb://".length());
			if (!afterRoot.startsWith("/")) {
				afterRoot = "/" + afterRoot;
			}

			RecordItem rd = new RecordItem();
			rd.setServer(matchedIndex);
			rd.setImage("");
			rd.setDate(fd.getDate());
			rd.setDispName(fd.getName());

			if (fd.getIsdir()) {
				// フォルダの検索結果: そのフォルダ自体を開く(ディレクトリ一覧のタップと同じ扱い)
				String dirPath = afterRoot.endsWith("/") ? afterRoot : afterRoot + "/";
				rd.setType(RecordItem.TYPE_FOLDER);
				rd.setPath(dirPath);
				rd.setFile("");
			}
			else {
				int lastSlash = afterRoot.lastIndexOf('/');
				String dirPath = lastSlash >= 0 ? afterRoot.substring(0, lastSlash + 1) : "/";
				String fileName = lastSlash >= 0 ? afterRoot.substring(lastSlash + 1) : afterRoot;
				if (fileName.isEmpty()) {
					continue;
				}
				rd.setType(RecordItem.TYPE_IMAGE);
				rd.setPath(dirPath);
				rd.setFile(fileName);
			}
			list.add(rd);
		}
		return list;
	}

	/**
	 * 書庫管理タブの表示内容を組み立てる。ドリルダウン中(mLibraryDrilldownWork != null)なら
	 * その作品の巻一覧、そうでなければタイトル絞り込み適用後の作品一覧(newest-first)を返す。
	 * 先頭には必ずダミー項目(トップレベル=検索/更新メニュー、ドリルダウン中=作品一覧に戻る)を置く。
	 * このメソッドが構築した mLibraryFilteredWorks / mLibraryDrilldownVolumes を
	 * handleLibraryItemClick() がそのままインデックス解決に使うため、表示直前に必ず呼ぶこと。
	 */
	private ArrayList<RecordItem> buildLibraryRecordList() {
		Resources res = getResources();
		ArrayList<RecordItem> list = new ArrayList<RecordItem>();
		ArrayList<LibraryEntry> flat = LibraryCache.getEntries();
		ArrayList<LibraryCache.LibraryWork> works = LibraryCache.buildWorkList(flat);
		// onRequestUpdate()の再構築省略判定に使う、絞り込み前のキャッシュ参照(下でworksを絞り込み後の
		// 一覧に差し替えるため、差し替わる前にここで控えておく)
		ArrayList<LibraryCache.LibraryWork> unfilteredWorks = works;

		if (mLibraryDrilldownWork != null) {
			LibraryCache.LibraryWork work = null;
			for (LibraryCache.LibraryWork w : works) {
				if (w.title != null && w.title.equals(mLibraryDrilldownWork.title)) {
					work = w;
					break;
				}
			}
			if (work == null) {
				// リフレッシュ等で作品がキャッシュから無くなった場合は作品一覧に戻る
				mLibraryDrilldownWork = null;
				mLibraryDrilldownVolumes = null;
			}
			else {
				mLibraryDrilldownWork = work;
				mLibraryDrilldownVolumes = new ArrayList<LibraryEntry>(work.volumes);
				Collections.sort(mLibraryDrilldownVolumes, new Comparator<LibraryEntry>() {
					@Override
					public int compare(LibraryEntry a, LibraryEntry b) {
						return LibraryCache.compareVolumeEntry(a, b);
					}
				});

				RecordItem back = new RecordItem();
				back.setType(RecordItem.TYPE_NONE);
				back.setServer(DEF.INDEX_LOCAL);
				back.setServerName("");
				back.setPath("");
				back.setFile("");
				back.setImage("");
				back.setDispName("« " + work.title);
				list.add(back);

				ArrayList<LibraryServerRoot> displayRoots = buildLibraryServerRoots();
				// 既読状態(ページ/最大ページ)の照会に使う。verifyLibraryWork()と同様、
				// ループ内で毎回ServerSelectを作り直すとSharedPreferences全読み込みの繰り返しで
				// 重くなるため、この一覧の構築中は1つだけ作って使い回す。
				ServerSelect servers = new ServerSelect(mSharedPreferences, this);
				// 通常のファイル一覧/ビューアと同じ拡張子違いフォールバック(ZIP⇔RAR等)を
				// 書庫管理タブでも適用するための事前インデックス(resolvePageKeyIndexed用)。
				Map<String, String> pageKeyIndex = DEF.buildPageKeyIndex(mSharedPreferences);
				for (LibraryEntry e : mLibraryDrilldownVolumes) {
					RecordItem rd = new RecordItem();
					rd.setType(RecordItem.TYPE_IMAGE);
					rd.setServer(DEF.INDEX_LOCAL);
					// e.getPath()はEverythingXのサーバー側実パス(/srv/samba/...)のため、
					// そのまま表示すると利用者には意味不明かつ実際のアクセス経路と食い違う。
					// resolveLibraryFileLocation()と同じ変換を経たディレクトリパスを表示する。
					LibraryResolvedFile displayResolved = resolveLibraryFileLocation(e, displayRoots, false);
					String resolvedDirPath = displayResolved != null ? displayResolved.dirPath : e.getPath();
					rd.setPath(resolvedDirPath);
					rd.setFile(e.getName());
					rd.setDispName(e.getName());
					// 同じ作品の巻でも漫画⇔Aria2c_DL等、別フォルダに実在することがあるため、
					// どのフォルダの巻かが分かるよう親フォルダ名を表示する。
					rd.setLibraryFolderLabel(extractLibraryFolderLabel(resolvedDirPath));
					rd.setLibraryVolumeLabel(LibraryCache.volumeOf(e).label());
					rd.setImage(formatLibraryDateLine(e.getDateModified()));
					rd.setServerName(formatLibrarySizeLine(e.getSize()));
					rd.setDate(e.getDateModified());

					// 通常のファイル一覧と同じ既読状態の色分け/文言を再現する。アーカイブを開いての
					// 再スキャンは行わず、既にSharedPreferencesにキャッシュされている値だけを使う
					// (巻数が多い作品で毎回SMBアクセスが発生するとANRの原因になるため)。
					int state = DEF.PAGENUMBER_UNREAD;
					int maxpage = DEF.PAGENUMBER_NONE;
					if (displayResolved != null) {
						String rootUri = servers.getURI(displayResolved.server);
						String ruser = servers.getUser(displayResolved.server);
						String rpass = servers.getPass(displayResolved.server);
						String fileUri = DEF.relativePath(mActivity, rootUri, displayResolved.dirPath, displayResolved.fileName);
						String key = (FileSelectActivity.getResolvePageKey())
								? DEF.resolvePageKeyIndexed(mSharedPreferences, fileUri, ruser, rpass, pageKeyIndex)
								: DEF.createUrl(fileUri, ruser, rpass);
						maxpage = mSharedPreferences.getInt(key + "#maxpage", DEF.PAGENUMBER_NONE);
						state = mSharedPreferences.getInt(key, DEF.PAGENUMBER_UNREAD);
					}
					rd.setReadStatus(formatLibraryReadStatus(state, maxpage));
					rd.setTitleColorOverride(resolveLibraryTitleColor(state, maxpage));
					list.add(rd);
				}
				return list;
			}
		}

		// トップレベル(作品一覧)
		RecordItem prompt = new RecordItem();
		prompt.setType(RecordItem.TYPE_NONE);
		prompt.setServer(DEF.INDEX_LOCAL);
		prompt.setServerName("");
		prompt.setPath("");
		prompt.setFile("");
		prompt.setImage("");
		prompt.setDispName(res.getString(R.string.libraryTapToSearch));
		list.add(prompt);

		if (mLibraryFilterText != null && !mLibraryFilterText.isEmpty()) {
			String needle = mLibraryFilterText.toLowerCase(Locale.getDefault());
			ArrayList<LibraryCache.LibraryWork> filtered = new ArrayList<LibraryCache.LibraryWork>();
			for (LibraryCache.LibraryWork w : works) {
				if (w.title != null && w.title.toLowerCase(Locale.getDefault()).contains(needle)) {
					filtered.add(w);
				}
			}
			works = filtered;
		}
		mLibraryFilteredWorks = works;
		mLibraryBuiltWorks = unfilteredWorks;
		mLibraryBuiltFilterText = mLibraryFilterText;

		ArrayList<RecordItem> workItems = new ArrayList<RecordItem>();
		for (LibraryCache.LibraryWork w : works) {
			RecordItem rd = new RecordItem();
			rd.setType(RecordItem.TYPE_FOLDER);
			rd.setServer(DEF.INDEX_LOCAL);
			rd.setServerName(String.format(res.getString(R.string.libraryVolumeCount), w.volumes.size()));
			rd.setPath(w.title);
			rd.setFile("");
			rd.setDispName(w.title);
			rd.setDate(w.latestDate);
			list.add(rd);
			workItems.add(rd);
		}
		// タイトル毎の既読集計("既読: X/Y (Z%)")はバックグラウンドで計算する。実環境では
		// 1700作品/1万巻超の規模になり、画面遷移の度に同期計算すると数秒かかりUIが固まるため
		// (計測で確認済み)、計算が終わった分から非同期に反映する。
		startLibraryReadSummaryUpdate(works, workItems);
		return list;
	}

	// buildLibraryRecordList()が直近に発行したトークン。フィルタ変更やタブ切替で一覧が
	// 作り直された後に古い非同期集計結果が反映されてしまわないようにするためのガード。
	private volatile int mLibraryReadSummaryToken = 0;

	// 書庫管理タブの各タイトルの既読集計をバックグラウンドで計算し、終わり次第メインスレッドで
	// 該当RecordItem(works/workItemsは同じ並び)へ反映して再描画を要求する。
	private void startLibraryReadSummaryUpdate(final ArrayList<LibraryCache.LibraryWork> works, final ArrayList<RecordItem> workItems) {
		final int logLevel = Logcat.LOG_LEVEL_WARN;
		final int token = ++mLibraryReadSummaryToken;
		final ArrayList<LibraryServerRoot> roots = buildLibraryServerRoots();
		final ServerSelect servers = new ServerSelect(mSharedPreferences, this);
		final Map<String, String> pageKeyIndex = DEF.buildPageKeyIndex(mSharedPreferences);
		final boolean resolveKey = FileSelectActivity.getResolvePageKey();
		final Handler mainHandler = new Handler(Looper.getMainLooper());

		new Thread(new Runnable() {
			@Override
			public void run() {
				long perfStart = System.currentTimeMillis();
				int perfVolumeCount = 0;
				for (int i = 0; i < works.size(); i++) {
					if (token != mLibraryReadSummaryToken) {
						// 計算中に一覧が作り直された(フィルタ変更/タブ切替等)ので中断する
						return;
					}
					LibraryCache.LibraryWork w = works.get(i);
					RecordItem rd = workItems.get(i);
					LibraryWorkReadSummary summary = computeLibraryWorkReadSummary(w, roots, servers, pageKeyIndex, resolveKey);
					rd.setReadStatus(summary.status);
					rd.setTitleColorOverride(summary.color);
					perfVolumeCount += w.volumes.size();
				}

				long perfElapsed = System.currentTimeMillis() - perfStart;
				// 通常は数十~数百ms程度のため、300msを超えた場合のみ記録してログを圧迫しない
				if (perfElapsed > 300) {
					Logcat.w(logLevel, "書庫管理: タイトル毎の既読集計(非同期)に時間がかかりました. elapsed=" + perfElapsed + "ms, works=" + works.size() + ", volumes=" + perfVolumeCount);
				}

				mainHandler.post(new Runnable() {
					@Override
					public void run() {
						if (token != mLibraryReadSummaryToken) {
							return;
						}
						mListScreenView.notifyUpdate(RecordList.TYPE_LIBRARY);
					}
				});
			}
		}).start();
	}

	// 書庫管理タブの表示を再構築して画面に反映する
	private void refreshLibraryList() {
		ArrayList<RecordItem> recordList = buildLibraryRecordList();
		mListScreenView.setRecordList(mListScreenView.mLibraryListArea, recordList);
		mListScreenView.notifyUpdate(RecordList.TYPE_LIBRARY);
	}

	// 書庫管理の巻一覧(ドリルダウン中)かどうか
	// 閲覧履歴を残さないフォルダの登録/解除(パスだけで判定)。登録時、端末の履歴に該当の本があれば消すか尋ねる(サーバー側は触らない)
	private void toggleNoHistoryFolder(final String folder) {
		final String host = mServer.getHost();
		if (NoHistoryFolders.isRegistered(mSharedPreferences, host, folder)) {
			NoHistoryFolders.remove(mSharedPreferences, host, folder);
			Toast.makeText(mActivity, R.string.noHistoryRemoved, Toast.LENGTH_SHORT).show();
			return;
		}
		NoHistoryFolders.add(mSharedPreferences, host, folder);
		final ServerSelect serverSel = new ServerSelect(mSharedPreferences, mActivity);
		final ArrayList<RecordItem> all = RecordList.load(null, RecordList.TYPE_HISTORY);
		int count = 0;
		if (all != null) {
			for (RecordItem item : all) {
				if (NoHistoryFolders.isExcluded(mSharedPreferences, serverSel.getHost(item.getServer()), item)) {
					count++;
				}
			}
		}
		if (count == 0) {
			Toast.makeText(mActivity, R.string.noHistoryAdded, Toast.LENGTH_SHORT).show();
			return;
		}
		new AlertDialog.Builder(mActivity)
				.setTitle(R.string.noHistoryAdded)
				.setMessage(String.format(getResources().getString(R.string.noHistoryDeleteConfirm), count))
				.setPositiveButton(R.string.noHistoryDelete, new DialogInterface.OnClickListener() {
					@Override
					public void onClick(DialogInterface dialog, int which) {
						ArrayList<RecordItem> keep = new ArrayList<RecordItem>();
						for (RecordItem item : all) {
							if (!NoHistoryFolders.isExcluded(mSharedPreferences, serverSel.getHost(item.getServer()), item)) {
								keep.add(item);
							}
						}
						RecordList.update(keep, RecordList.TYPE_HISTORY);
						if (mListScreenView != null) {
							mListScreenView.setRecordList(mListScreenView.mHistListArea, keep);
							mListScreenView.notifyUpdate(RecordList.TYPE_HISTORY);
						}
					}
				})
				.setNegativeButton(R.string.noHistoryKeep, null)
				.show();
	}

	private boolean isLibraryDrilldownShown() {
		return mListScreenView != null
				&& mListScreenView.getListType() == RecordList.TYPE_LIBRARY
				&& mLibraryDrilldownWork != null;
	}

	// 巻一覧から作品一覧へ戻る。ドリルダウン前のスクロール位置を復元する
	private void leaveLibraryDrilldown() {
		mLibraryDrilldownWork = null;
		mLibraryDrilldownVolumes = null;
		refreshLibraryList();
		// ドリルダウン中にカタログが更新されるなどして一覧が短くなっていた場合は、範囲外にならないよう先頭に戻す
		ArrayList<RecordItem> restoredList = mListScreenView.mLibraryListArea.getList();
		if (restoredList != null && mLibraryListSavedRow < restoredList.size()) {
			mListScreenView.mLibraryListArea.scrollMove(mLibraryListSavedRow, mLibraryListSavedPos);
		}
	}

	// 書庫管理タブのタップ処理(作品⇔巻のドリルダウン、ファイルオープン、先頭ダミー項目)
	private void handleLibraryItemClick(int listpos) {
		int logLevel = Logcat.LOG_LEVEL_WARN;
		Logcat.w(logLevel, "書庫管理タップ: listpos=" + listpos + ", ドリルダウン中=" + (mLibraryDrilldownWork != null ? mLibraryDrilldownWork.title : "無し"));
		if (mLibraryDrilldownWork != null) {
			if (listpos == 0) {
				// 作品一覧に戻る
				Logcat.w(logLevel, "書庫管理: 作品一覧に戻ります");
				leaveLibraryDrilldown();
				return;
			}
			if (mLibraryDrilldownVolumes == null) {
				Logcat.w(logLevel, "書庫管理: mLibraryDrilldownVolumesがnullのためタップを無視します");
				return;
			}
			int volIndex = listpos - 1;
			if (volIndex < 0 || volIndex >= mLibraryDrilldownVolumes.size()) {
				Logcat.w(logLevel, "書庫管理: 巻インデックスが範囲外です. volIndex=" + volIndex + ", size=" + mLibraryDrilldownVolumes.size());
				return;
			}
			LibraryEntry entry = mLibraryDrilldownVolumes.get(volIndex);
			Logcat.w(logLevel, "書庫管理: 巻を開きます. " + entry.getFullPath());
			openLibraryVolume(entry);
			return;
		}

		if (listpos == 0) {
			showLibraryOptionsDialog();
			return;
		}
		if (mLibraryFilteredWorks == null) {
			Logcat.w(logLevel, "書庫管理: mLibraryFilteredWorksがnullのためタップを無視します");
			return;
		}
		int workIndex = listpos - 1;
		if (workIndex < 0 || workIndex >= mLibraryFilteredWorks.size()) {
			Logcat.w(logLevel, "書庫管理: 作品インデックスが範囲外です. workIndex=" + workIndex + ", size=" + mLibraryFilteredWorks.size());
			return;
		}
		// 作品一覧のスクロール位置を控えてから、巻一覧は先頭から表示する
		mLibraryListSavedRow = mListScreenView.mLibraryListArea.getTopRow();
		mLibraryListSavedPos = mListScreenView.mLibraryListArea.getTopPos();
		mLibraryDrilldownWork = mLibraryFilteredWorks.get(workIndex);
		Logcat.w(logLevel, "書庫管理: 作品にドリルダウンします. title=" + mLibraryDrilldownWork.title + ", 巻数=" + mLibraryDrilldownWork.volumes.size());
		refreshLibraryList();
		mListScreenView.mLibraryListArea.scrollMove(0, 0);
	}

	// 書庫管理タブ先頭のダミー項目タップ時のメニュー
	// (端末側取得/既読位置更新/タイトル検索/絞り込み解除)
	private void showLibraryOptionsDialog() {
		Resources res = getResources();
		final ArrayList<String> itemList = new ArrayList<String>();
		// 書庫の一覧と既読位置は続けて取り直す(一覧を取り直した後に既読位置を取る。HMSG_LIBRARYSYNC_RESULT 参照)
		itemList.add(res.getString(R.string.libraryMenuPull));
		itemList.add(res.getString(R.string.libraryMenuSearch));
		if (mLibraryFilterText != null && !mLibraryFilterText.isEmpty()) {
			itemList.add(res.getString(R.string.libraryMenuClearFilter));
		}
		final String[] items = itemList.toArray(new String[0]);

		ListDialog.setDisplayScale(100);
		mListDialog = new ListDialog(this, R.style.MyDialog, res.getString(R.string.listname07), items, -1, new ListSelectListener() {
			@Override
			public void onSelectItem(int item) {
				String selected = items[item];
				Logcat.w(Logcat.LOG_LEVEL_WARN, "書庫管理: オプション選択=" + selected);
				if (selected.equals(res.getString(R.string.libraryMenuPull))) {
					pullLibraryFromServer();
				}
				else if (selected.equals(res.getString(R.string.libraryMenuSearch))) {
					showLibrarySearchDialog();
				}
				else if (selected.equals(res.getString(R.string.libraryMenuClearFilter))) {
					mLibraryFilterText = "";
					refreshLibraryList();
				}
			}

			@Override
			public void onClose() {
				mListDialog = null;
			}
		});
		mListDialog.show();
	}

	// タイトル絞り込みキーワード入力ダイアログ
	private void showLibrarySearchDialog() {
		Resources res = getResources();
		String title = res.getString(R.string.libraryFilterTitle);
		String hint = res.getString(R.string.libraryFilterHint);
		mTextInputDialog = new TextInputDialog(mActivity, R.style.MyDialog, title, hint, "", mLibraryFilterText, new TextInputDialog.SearchListener() {
			@Override
			public void onSearch(String text) {
				mLibraryFilterText = (text != null) ? text : "";
				Logcat.w(Logcat.LOG_LEVEL_WARN, "書庫管理: タイトル絞り込みを適用. filter=" + mLibraryFilterText);
				refreshLibraryList();
			}

			@Override
			public void onCancel() {
			}

			@Override
			public void onClose() {
				mTextInputDialog = null;
			}
		});
		mTextInputDialog.show();
	}

	// bookmark-sync-serverの/libraryへ問い合わせてローカルキャッシュを丸ごと更新する
	// (結果はHMSG_LIBRARYSYNC_RESULTで受信)。
	// サーバー側のスキャンは別のツールが行うため、その時点でサーバーが持っているカタログを取得するだけ。
	private void pullLibraryFromServer() {
		Logcat.w(Logcat.LOG_LEVEL_WARN, "書庫管理: 端末側取得を開始します(LibrarySyncClient.pullAll)");
		LibrarySyncClient.pullAll(mActivity, mHandler, mSharedPreferences);
	}

	// bookmark-sync-serverのread_positionエンドポイントから既読位置を取得し、
	// 書庫管理タブの巻一覧(既読状況表示・色分け)に反映する。登録済みSMBサーバーのホスト単位で
	// 問い合わせる(通常のファイル一覧の「同期」ボタンと同じAPI、既存のReadPositionSyncClientを再利用)。
	// 結果はHMSG_LIBRARY_READPOSITION_PULL_RESULTで受信する。
	// quiet: 既読位置の同期が使えないとき、知らせずに何もしない(書庫の一覧の更新に続けて呼ぶとき)
	private void updateLibraryReadPositionFromServer(boolean quiet) {
		if (quiet && !mReadPositionSyncSet) {
			// 書庫の一覧の更新に続けて呼ぶときは、既読位置の同期をオフにしている端末では取り込まない
			return;
		}
		if (!ReadPositionSyncClient.isConfigured(mSharedPreferences)) {
			if (!quiet) {
				Toast.makeText(mActivity, R.string.readPositionSyncUnavailable, Toast.LENGTH_SHORT).show();
			}
			return;
		}
		ServerSelect servers = new ServerSelect(mSharedPreferences, this);
		java.util.LinkedHashSet<String> hosts = new java.util.LinkedHashSet<String>();
		for (int s = 0; s < DEF.MAX_SERVER; s++) {
			if (servers.getAccessType(s) != DEF.ACCESS_TYPE_SMB) {
				continue;
			}
			String host = servers.getHost(s);
			if (host != null && !host.isEmpty()) {
				hosts.add(host);
			}
		}
		if (hosts.isEmpty()) {
			if (!quiet) {
				Toast.makeText(mActivity, R.string.readPositionSyncUnavailable, Toast.LENGTH_SHORT).show();
			}
			return;
		}
		Logcat.w(Logcat.LOG_LEVEL_WARN, "書庫管理: 既読位置の更新を開始します. ホスト数=" + hosts.size());
		mLibraryReadPosPending = hosts.size();
		mLibraryReadPosUpdated = 0;
		mLibraryReadPosFailed = 0;
		for (String host : hosts) {
			ReadPositionSyncClient.pullAllForHost(mSharedPreferences, host, mHandler, DEF.HMSG_LIBRARY_READPOSITION_PULL_RESULT);
		}
	}

	// 書庫管理タブの作品(またはドリルダウン中の巻)長押しメニュー。対象作品の存在確認を行う
	private void showLibraryLongClickDialog(int listpos) {
		final LibraryCache.LibraryWork target;
		// ドリルダウン中に長押しされた巻(作品一覧からの長押しではnull)
		final LibraryEntry volume;
		if (mLibraryDrilldownWork != null) {
			if (listpos <= 0) {
				return;
			}
			target = mLibraryDrilldownWork;
			int volIndex = listpos - 1;
			volume = (mLibraryDrilldownVolumes != null && volIndex < mLibraryDrilldownVolumes.size())
					? mLibraryDrilldownVolumes.get(volIndex) : null;
		}
		else {
			int workIndex = listpos - 1;
			if (mLibraryFilteredWorks == null || workIndex < 0 || workIndex >= mLibraryFilteredWorks.size()) {
				return;
			}
			target = mLibraryFilteredWorks.get(workIndex);
			volume = null;
		}
		Resources res = getResources();
		final ArrayList<String> itemList = new ArrayList<String>();
		itemList.add(res.getString(R.string.libraryMenuVerify));
		if (volume != null) {
			itemList.add(res.getString(R.string.ope00)); // 未読にする
			itemList.add(res.getString(R.string.ope01)); // 既読にする
			itemList.add(res.getString(R.string.ope10)); // 先頭ページを開く
			itemList.add(res.getString(R.string.libraryMenuDeleteSmb)); // SMBから削除
		}
		final String[] items = itemList.toArray(new String[0]);
		ListDialog.setDisplayScale(100);
		mListDialog = new ListDialog(this, R.style.MyDialog, target.title, items, -1, new ListSelectListener() {
			@Override
			public void onSelectItem(int item) {
				switch (item) {
					case 1:
						setLibraryVolumeReadState(volume, false);
						break;
					case 2:
						setLibraryVolumeReadState(volume, true);
						break;
					case 3:
						LibraryResolvedFile first = resolveLibraryFileLocation(volume);
						if (first != null) {
							markOpenFromTop(first.fileName);
						}
						openLibraryVolume(volume);
						break;
					case 4:
						confirmDeleteLibraryVolume(volume);
						break;
					default:
						verifyLibraryWork(target);
						break;
				}
			}

			@Override
			public void onClose() {
				mListDialog = null;
			}
		});
		mListDialog.show();
	}

	// 書庫管理タブの巻1つを既読/未読にする(通常のファイル長押しメニューの「既読にする/未読にする」と
	// 同じ保存形式)。SMBサーバー上のファイルは、開く際にサーバー側の既読位置が優先されて元に
	// 戻ってしまうため、サーバーへも反映する(負のページは開く際に採用されないので未読は-1を送る)。
	private void setLibraryVolumeReadState(LibraryEntry volume, boolean read) {
		if (volume == null) {
			return;
		}
		LibraryResolvedFile resolved = resolveLibraryFileLocation(volume);
		if (resolved == null) {
			Toast.makeText(mActivity, getResources().getString(R.string.everythingSearchNoServer), Toast.LENGTH_LONG).show();
			return;
		}
		ServerSelect servers = new ServerSelect(mSharedPreferences, this);
		String user = servers.getUser(resolved.server);
		String pass = servers.getPass(resolved.server);
		String fileUri = DEF.relativePath(mActivity, servers.getURI(resolved.server), resolved.dirPath, resolved.fileName);
		String exactKey = DEF.createUrl(fileUri, user, pass);
		// 表示側(拡張子違いフォールバック)が拾っている既存キー
		String shownKey = DEF.resolvePageKey(mSharedPreferences, fileUri, user, pass);
		int maxpage = mSharedPreferences.getInt(shownKey + "#maxpage", DEF.PAGENUMBER_NONE);

		Editor ed = mSharedPreferences.edit();
		int pushPage;
		int pushMaxpage;
		if (read) {
			// 最大ページ数が分かっていれば最終ページ、不明なら既読フラグ(アーカイブを開く重い処理は避ける)
			int value = (maxpage > 0) ? maxpage : DEF.PAGENUMBER_READ;
			ed.putInt(exactKey, value);
			ed.putInt(exactKey + "#maxpage", value);
			ed.putInt(exactKey + "#date", (int) volume.getDateModified());
			pushPage = value;
			pushMaxpage = (maxpage > 0) ? maxpage : DEF.PAGENUMBER_NONE;
		}
		else {
			for (String key : new String[] { exactKey, shownKey }) {
				ed.remove(key);
				ed.remove(key + "#maxpage");
				ed.remove(key + "#date");
			}
			pushPage = DEF.PAGENUMBER_UNREAD;
			pushMaxpage = DEF.PAGENUMBER_NONE;
		}
		ed.apply();

		if (resolved.server != DEF.INDEX_LOCAL && mReadPositionSyncSet) {
			ReadPositionSyncClient.pushPosition(mSharedPreferences, servers.getHost(resolved.server),
					resolved.dirPath, resolved.fileName, pushPage, pushMaxpage, -1, -1f);
		}
		refreshLibraryList();
	}

	// 書庫管理タブの巻1つを、SMB上のファイルごと削除する(確認ダイアログを出す)
	private void confirmDeleteLibraryVolume(final LibraryEntry volume) {
		if (volume == null) {
			return;
		}
		final LibraryResolvedFile resolved = resolveLibraryFileLocation(volume);
		if (resolved == null || resolved.server == DEF.INDEX_LOCAL
				|| resolved.fileName == null || resolved.fileName.isEmpty() || resolved.fileName.endsWith("/")) {
			Toast.makeText(mActivity, getResources().getString(R.string.everythingSearchNoServer), Toast.LENGTH_LONG).show();
			return;
		}
		AlertDialog.Builder builder = new AlertDialog.Builder(this, R.style.MyDialog);
		builder.setTitle(R.string.libraryMenuDeleteSmb);
		builder.setMessage(String.format(getResources().getString(R.string.libraryDeleteSmbMsg), resolved.dirPath + resolved.fileName));
		builder.setPositiveButton(R.string.btnOK, new DialogInterface.OnClickListener() {
			public void onClick(DialogInterface dialog, int whichButton) {
				deleteLibraryVolumeFromSmb(volume, resolved);
			}
		});
		builder.setNegativeButton(R.string.btnCancel, null);
		builder.create().show();
	}

	// SMB上のファイルを削除し、成功したら書庫管理のキャッシュ・既読情報・サムネイルも消して、
	// サーバーに再スキャンを依頼する(サーバーのカタログに残ると「端末側を更新」で戻ってくるため)
	private void deleteLibraryVolumeFromSmb(final LibraryEntry volume, final LibraryResolvedFile resolved) {
		final int logLevel = Logcat.LOG_LEVEL_WARN;
		ServerSelect servers = new ServerSelect(mSharedPreferences, this);
		final String user = servers.getUser(resolved.server);
		final String pass = servers.getPass(resolved.server);
		final String host = servers.getHost(resolved.server);
		final String fileUri = DEF.relativePath(mActivity, servers.getURI(resolved.server), resolved.dirPath, resolved.fileName);
		final Handler mainHandler = new Handler(Looper.getMainLooper());
		Logcat.w(logLevel, "書庫管理: SMBから削除します. " + volume.getFullPath());

		new Thread(new Runnable() {
			@Override
			public void run() {
				boolean ok = false;
				String error = null;
				try {
					ok = FileAccess.delete(mActivity, fileUri, user, pass);
				}
				catch (Exception e) {
					Logcat.e(logLevel, "書庫管理: SMBからの削除に失敗", e);
					error = e.getLocalizedMessage();
				}
				final boolean deleted = ok;
				final String errMsg = error;
				mainHandler.post(new Runnable() {
					@Override
					public void run() {
						Resources r = getResources();
						if (!deleted) {
							String msg = r.getString(R.string.delErrorMsg) + "\n" + resolved.dirPath + resolved.fileName;
							if (errMsg != null) {
								msg += "\n" + errMsg;
							}
							Toast.makeText(mActivity, msg, Toast.LENGTH_LONG).show();
							return;
						}
						Logcat.w(logLevel, "書庫管理: SMBから削除しました. " + volume.getFullPath());
						ArrayList<LibraryEntry> targets = new ArrayList<LibraryEntry>();
						targets.add(volume);
						LibraryCache.removeEntries(targets);

						String key = DEF.createUrl(fileUri, user, pass);
						Editor ed = mSharedPreferences.edit();
						ed.remove(key);
						ed.remove(key + "#date");
						ed.remove(key + "#maxpage");
						ed.apply();
						ThumbnailLoader.deleteThumbnailCache(fileUri, mThumbSizeW, mThumbSizeH);

						LibrarySyncClient.requestRescan(mSharedPreferences);
						Toast.makeText(mActivity, String.format(r.getString(R.string.libraryDeleteSmbDone), resolved.fileName), Toast.LENGTH_LONG).show();
						mLibraryVirtualFileList = null;
						refreshLibraryList();
					}
				});
			}
		}).start();
	}

	// 作品の各巻が実際にSMB上に存在するか確認し、存在しない巻をキャッシュから削除する。
	// 接続できない場合に全件「無い」と誤判定して消してしまわないよう、共有ルートの
	// 到達確認に失敗したサーバーの巻と、確認中に例外が出た場合は何も削除しない。
	private void verifyLibraryWork(final LibraryCache.LibraryWork work) {
		final int logLevel = Logcat.LOG_LEVEL_WARN;
		final ArrayList<LibraryEntry> volumes = new ArrayList<LibraryEntry>(work.volumes);
		final ArrayList<LibraryServerRoot> roots = buildLibraryServerRoots();
		final ServerSelect servers = new ServerSelect(mSharedPreferences, this);
		final Handler mainHandler = new Handler(Looper.getMainLooper());
		Toast.makeText(mActivity, getResources().getString(R.string.libraryVerifyStart), Toast.LENGTH_SHORT).show();
		Logcat.w(logLevel, "書庫管理: 存在確認を開始. title=" + work.title + ", 巻数=" + volumes.size());

		new Thread(new Runnable() {
			@Override
			public void run() {
				ArrayList<LibraryEntry> missing = new ArrayList<LibraryEntry>();
				int checked = 0;
				boolean failed = false;
				java.util.HashSet<Integer> reachable = new java.util.HashSet<Integer>();
				try {
					for (LibraryEntry e : volumes) {
						LibraryResolvedFile resolved = resolveLibraryFileLocation(e, roots, false);
						if (resolved == null) {
							continue;
						}
						String rootUri = servers.getURI(resolved.server);
						String user = servers.getUser(resolved.server);
						String pass = servers.getPass(resolved.server);
						if (!reachable.contains(resolved.server)) {
							if (!FileAccess.exists(mActivity, rootUri, user, pass)) {
								Logcat.w(logLevel, "書庫管理: 共有ルートに到達できないため中止. server=" + resolved.server);
								failed = true;
								break;
							}
							reachable.add(resolved.server);
						}
						String fileUri = DEF.relativePath(mActivity, rootUri, resolved.dirPath, resolved.fileName);
						checked++;
						if (!FileAccess.exists(mActivity, fileUri, user, pass)) {
							Logcat.w(logLevel, "書庫管理: 実在しない巻を検出. " + e.getFullPath());
							missing.add(e);
						}
					}
				}
				catch (Exception ex) {
					Logcat.e(logLevel, "書庫管理: 存在確認中にエラーが発生したため削除せず中止", ex);
					failed = true;
				}
				final boolean hasError = failed;
				final ArrayList<LibraryEntry> toRemove = hasError ? new ArrayList<LibraryEntry>() : missing;
				final int checkedCount = checked;
				mainHandler.post(new Runnable() {
					@Override
					public void run() {
						Resources r = getResources();
						if (hasError) {
							Toast.makeText(mActivity, r.getString(R.string.libraryVerifyError), Toast.LENGTH_LONG).show();
							return;
						}
						int removed = LibraryCache.removeEntries(toRemove);
						Logcat.w(logLevel, "書庫管理: 存在確認完了. 確認=" + checkedCount + "件, 削除=" + removed + "件");
						Toast.makeText(mActivity, String.format(r.getString(R.string.libraryVerifyDone), checkedCount, removed), Toast.LENGTH_LONG).show();
						if (removed > 0) {
							mLibraryVirtualFileList = null;
							refreshLibraryList();
						}
					}
				});
			}
		}).start();
	}

	// 書庫管理タブの1エントリを開くために必要な情報(登録済みSMBサーバー番号 + フォルダ + ファイル名)
	private static class LibraryResolvedFile {
		int server;
		String dirPath;
		String fileName;
	}

	// LibraryEntryのUnixパスを、Everything検索と同じ変換(置換設定 + 登録済みSMBサーバーのhost照合)で
	// smb://パスへ変換し、対応する登録済みサーバー番号とディレクトリ/ファイル名に分解する。
	// 一致するサーバーが無ければnullを返す。
	// SMB登録サーバーのhostルート一覧。resolveLibraryFileLocation()を大量件数(仮想リスト構築時は
	// 全10,769件)呼び出す際、毎回ServerSelect(=SharedPreferences全読み込み)を再構築すると
	// メインスレッドが長時間ブロックされ、ANRの原因になる(実機で確認済み)。呼び出し元で一度だけ
	// 構築し、使い回すこと。
	private static class LibraryServerRoot {
		int server;
		String root;
	}

	private ArrayList<LibraryServerRoot> buildLibraryServerRoots() {
		ArrayList<LibraryServerRoot> roots = new ArrayList<LibraryServerRoot>();
		ServerSelect servers = new ServerSelect(mSharedPreferences, this);
		for (int s = 0; s < DEF.MAX_SERVER; s++) {
			if (servers.getAccessType(s) != DEF.ACCESS_TYPE_SMB) {
				continue;
			}
			String host = servers.getHost(s);
			if (host == null || host.isEmpty()) {
				continue;
			}
			LibraryServerRoot r = new LibraryServerRoot();
			r.server = s;
			r.root = "smb://" + host;
			roots.add(r);
		}
		return roots;
	}

	private LibraryResolvedFile resolveLibraryFileLocation(LibraryEntry entry) {
		return resolveLibraryFileLocation(entry, buildLibraryServerRoots(), true);
	}

	private LibraryResolvedFile resolveLibraryFileLocation(LibraryEntry entry, ArrayList<LibraryServerRoot> roots, boolean verboseLog) {
		int logLevel = Logcat.LOG_LEVEL_WARN;
		String replaceFrom = mSharedPreferences.getString(DEF.KEY_EVERYTHING_REPLACE_FROM, DEF.DEFAULT_EVERYTHING_REPLACE_FROM);
		String replaceTo = mSharedPreferences.getString(DEF.KEY_EVERYTHING_REPLACE_TO, DEF.DEFAULT_EVERYTHING_REPLACE_TO);
		String fullPath = entry.getFullPath();
		String smbPath = fullPath;
		if (!replaceFrom.isEmpty() && fullPath.startsWith(replaceFrom)) {
			smbPath = replaceTo + fullPath.substring(replaceFrom.length());
		}
		if (!smbPath.startsWith("smb://")) {
			if (smbPath.startsWith("//")) {
				smbPath = "smb:" + smbPath;
			}
			else if (smbPath.startsWith("/")) {
				smbPath = "smb:/" + smbPath;
			}
			else {
				smbPath = "smb://" + smbPath;
			}
		}

		int matchedIndex = EVERYTHING_NO_SERVER;
		String matchedRoot = null;
		for (LibraryServerRoot r : roots) {
			// ホスト名の前方一致(nas と nas-server など)で別のサーバーに誤って一致しないよう、ルートの直後は区切りか末尾に限る
			if (smbPath.regionMatches(true, 0, r.root, 0, r.root.length())
					&& (smbPath.length() == r.root.length() || (smbPath.charAt(r.root.length()) == '/' || smbPath.charAt(r.root.length()) == ':'))
					&& (matchedRoot == null || r.root.length() > matchedRoot.length())) {
				matchedIndex = r.server;
				matchedRoot = r.root;
			}
		}
		if (matchedIndex == EVERYTHING_NO_SERVER) {
			if (verboseLog) {
				Logcat.w(logLevel, "書庫管理: smbPath=" + smbPath + " に一致する登録済みSMBサーバーが無い(EverythingReplaceFrom/To設定を確認してください)");
			}
			return null;
		}

		String afterRoot = smbPath.substring(matchedRoot.length());
		if (!afterRoot.startsWith("/")) {
			afterRoot = "/" + afterRoot;
		}
		int lastSlash = afterRoot.lastIndexOf('/');
		String dirPath = lastSlash >= 0 ? afterRoot.substring(0, lastSlash + 1) : "/";
		String fileName = lastSlash >= 0 ? afterRoot.substring(lastSlash + 1) : afterRoot;
		if (fileName.isEmpty()) {
			if (verboseLog) {
				Logcat.w(logLevel, "書庫管理: afterRoot=" + afterRoot + " からファイル名を抽出できません");
			}
			return null;
		}

		LibraryResolvedFile result = new LibraryResolvedFile();
		result.server = matchedIndex;
		result.dirPath = dirPath;
		result.fileName = fileName;
		if (verboseLog) {
			Logcat.w(logLevel, "書庫管理: パス解決成功. server=" + matchedIndex + ", dirPath=" + dirPath + ", fileName=" + fileName);
		}
		return result;
	}

	// 書庫管理タブの巻(アーカイブ)を開く。既存の栞/履歴/検索タブと同じ「CLICK_HISTORY」経路で開き、
	// 「次/前ファイル」だけは作品を跨いだ書庫一覧全体(mLibraryVirtualFileList)を対象にする。
	private void openLibraryVolume(LibraryEntry entry) {
		int logLevel = Logcat.LOG_LEVEL_WARN;
		Logcat.w(logLevel, "書庫管理: 巻オープン開始. " + entry.getFullPath());
		LibraryResolvedFile resolved = resolveLibraryFileLocation(entry);
		if (resolved == null) {
			// ホストに一致する登録済みSMBサーバーが無い(Everything検索結果と同じ状況)
			Toast.makeText(mActivity, getResources().getString(R.string.everythingSearchNoServer), Toast.LENGTH_LONG).show();
			return;
		}

		mLoadListNextType = RecordItem.TYPE_IMAGE;
		mLoadListNextPage = 0;
		mLoadListNextPath = resolved.dirPath;
		mLoadListNextFile = resolved.fileName;
		mLoadListNextInFile = "";

		// 書庫管理タブ発の「次/前ファイル」をこの作品の巻全体(フォルダをまたぐ場合を含む)に
		// 広げるための仮想リストを構築する。他作品へは進ませない(作品の最後の巻で終了させる)ため
		// mLibraryDrilldownWork(この巻が属する作品)の範囲だけに限定する。
		mLibraryVirtualFileList = buildLibraryVirtualFileList(mLibraryDrilldownWork);
		Logcat.w(logLevel, "書庫管理: 仮想ファイルリストを構築しました. " + mLibraryVirtualFileList.size() + "件");

		// サムネイル解放
		releaseThumbnail();
		// サムネイル読み込みをスキップさせる
		mThumbnail_Skip = true;

		// 既存の栞/履歴/検索タブと同じ順序が重要: moveFileSelectFromServer()内のloadListView()が
		// mLoadListNextOpenを一旦CLICK_NONEにリセットするため、mLoadListNextOpenは必ずこの
		// 呼び出しの「後」に設定すること(先に設定すると直後のリセットで消えてしまう)。
		boolean skipReload = mSkipUpdateFileList && mLoadListNextPath.equals(mPath);
		Logcat.w(logLevel, "書庫管理: moveFileSelectFromServer呼び出し. server=" + resolved.server + ", path=" + mLoadListNextPath + ", skipReload=" + skipReload);
		if (!skipReload) {
			moveFileSelectFromServer(resolved.server, mLoadListNextPath);
		}

		mLoadListNextOpen = CloseDialog.CLICK_HISTORY;

		if (skipReload) {
			// 既に同じフォルダを開いている場合は直接オープンする
			nextFileOpen(mLoadListNextOpen, mLoadListNextPath, mLoadListNextFile, mLoadListNextInFile, mLoadListNextType, mLoadListNextPage);
		}
	}

	// 指定した1作品分の巻(ファイル名順、フォルダをまたぐ場合を含む)をフラット化し、
	// nextFileOpen()の「次/前ファイル」探索対象として使えるArrayList<FileData>を組み立てる。
	// 他作品の巻は含めない(作品の最後の巻まで来たら次/前ファイルが見つからず終了する)。
	private ArrayList<FileData> buildLibraryVirtualFileList(LibraryCache.LibraryWork work) {
		int logLevel = Logcat.LOG_LEVEL_WARN;
		ArrayList<FileData> list = new ArrayList<FileData>();
		if (work == null) {
			return list;
		}
		ArrayList<LibraryEntry> volumes = new ArrayList<LibraryEntry>(work.volumes);
		Collections.sort(volumes, new Comparator<LibraryEntry>() {
			@Override
			public int compare(LibraryEntry a, LibraryEntry b) {
				return LibraryCache.compareVolumeEntry(a, b);
			}
		});
		// ServerSelect(=SharedPreferences全読み込み)の構築は1回だけにする。
		ArrayList<LibraryServerRoot> roots = buildLibraryServerRoots();
		int unresolved = 0;
		for (LibraryEntry e : volumes) {
			// 各巻がどのサーバー/ディレクトリに実在するかをFileData.pathへ
			// "<サーバー番号>|<ディレクトリパス>" の形で埋め込んでおく。
			// 次/前ファイルが別フォルダ(漫画⇔Aria2c_DL等)をまたぐ場合、
			// nextFileOpen()側でこれを読み取ってフォルダを切り替える。
			LibraryResolvedFile resolved = resolveLibraryFileLocation(e, roots, false);
			if (resolved == null) {
				// 登録済みSMBサーバーに一致しないエントリは次/前ファイル探索から除外する
				unresolved++;
				continue;
			}
			String encodedDir = resolved.server + "|" + resolved.dirPath;
			list.add(new FileData(mActivity, e.getName(), encodedDir, null, e.getDateModified(), e.getSize(), false, null, null));
		}
		Logcat.w(logLevel, "書庫管理: 仮想ファイルリスト構築完了(作品=" + work.title + "). " + list.size() + "件解決, " + unresolved + "件は登録済みサーバー無しで除外");
		return list;
	}

	// EverythingXのdate_modifiedはUNIX秒(ミリ秒ではない)で返るため変換する。
	private static String formatLibraryDateLine(long epochSeconds) {
		if (epochSeconds <= 0) {
			return "[----/--/-- --:--:--]";
		}
		SimpleDateFormat sdf = new SimpleDateFormat("[yyyy/MM/dd HH:mm:ss]", Locale.getDefault());
		return sdf.format(new Date(epochSeconds * 1000L));
	}

	private static String formatLibrarySizeLine(long size) {
		return NumberFormat.getNumberInstance().format(size) + "Bytes";
	}

	// resolveLibraryFileLocation()で解決したディレクトリパス(例: "/Aria2c_DL/"、
	// "/漫画/[XX]作品名/")から、末尾の親フォルダ名だけを取り出す(どのフォルダの巻かの表示用)。
	private static String extractLibraryFolderLabel(String dirPath) {
		if (dirPath == null || dirPath.isEmpty()) {
			return "";
		}
		String trimmed = dirPath;
		while (trimmed.endsWith("/")) {
			trimmed = trimmed.substring(0, trimmed.length() - 1);
		}
		int lastSlash = trimmed.lastIndexOf('/');
		return lastSlash >= 0 ? trimmed.substring(lastSlash + 1) : trimmed;
	}

	// 書庫管理タブの各タイトルカードに表示する既読集計("既読: X/Y (Z%)"と色分け)の結果
	private static class LibraryWorkReadSummary {
		String status;
		int color;
	}

	// 1作品分の巻一覧から既読集計を組み立てる。巻ごとの状態解決はドリルダウン時の
	// ループ(buildLibraryRecordList())と同じロジック。ServerSelect/pageKeyIndex/roots は
	// 作品ごとに作り直すと重くなるため呼び出し元(タイトル一覧構築時)で1回だけ構築して渡す。
	private LibraryWorkReadSummary computeLibraryWorkReadSummary(LibraryCache.LibraryWork w,
			ArrayList<LibraryServerRoot> roots, ServerSelect servers, Map<String, String> pageKeyIndex, boolean resolveKey) {
		int total = 0;
		int read = 0;
		int unread = 0;
		for (LibraryEntry e : w.volumes) {
			total++;
			LibraryResolvedFile resolved = resolveLibraryFileLocation(e, roots, false);
			if (resolved == null) {
				continue;
			}
			String rootUri = servers.getURI(resolved.server);
			String ruser = servers.getUser(resolved.server);
			String rpass = servers.getPass(resolved.server);
			String fileUri = DEF.relativePath(mActivity, rootUri, resolved.dirPath, resolved.fileName);
			String key = resolveKey
					? DEF.resolvePageKeyIndexed(mSharedPreferences, fileUri, ruser, rpass, pageKeyIndex)
					: DEF.createUrl(fileUri, ruser, rpass);
			int maxpage = mSharedPreferences.getInt(key + "#maxpage", DEF.PAGENUMBER_NONE);
			int state = mSharedPreferences.getInt(key, DEF.PAGENUMBER_UNREAD);
			String status = formatLibraryReadStatus(state, maxpage);
			if (status.equals("100% Read.")) {
				read++;
			}
			else if (status.equals("Unread.")) {
				unread++;
			}
		}

		LibraryWorkReadSummary summary = new LibraryWorkReadSummary();
		int percent = (total > 0) ? (int) ((read * 100L) / total) : 0;
		summary.status = String.format(getResources().getString(R.string.libraryReadSummary), read, total, percent);
		if (total == 0) {
			summary.color = 0;
		}
		else if (read == total) {
			summary.color = mAftColor;
		}
		else if (unread == total) {
			summary.color = mBefColor;
		}
		else {
			summary.color = mNowColor;
		}
		return summary;
	}

	// FileListArea.calcRowHeight()の既読文言判定と同じロジック(state/maxpageから
	// "Unread."/"NN% Read."/"100% Read."を再現する)。
	private static String formatLibraryReadStatus(int state, int maxpage) {
		int margin = ImageActivity.isDualMode();
		if (state == DEF.PAGENUMBER_READ || ((state >= maxpage - margin) && (state > 0) && (maxpage > 0))) {
			return "100% Read.";
		}
		else if ((state >= 0) && (maxpage > 0)) {
			float rate = (float) (state + 1) / (float) maxpage;
			return (int) (rate * 100) + "% Read.";
		}
		else if (state == DEF.PAGENUMBER_UNREAD) {
			return "Unread.";
		}
		else if (state != DEF.PAGENUMBER_UNREAD && maxpage == DEF.PAGENUMBER_NONE) {
			return "??% Read.";
		}
		return "";
	}

	// FileListArea(通常のファイル一覧)のタイトル色分けロジックと同じ対応関係
	// (未読=mBefColor、既読=mAftColor、不明=mNowColor、読書中=mNowColor/mAftColor)。
	// 書庫管理タブの巻は常にアーカイブ系ファイルのため、ディレクトリ用の色分岐は不要。
	private int resolveLibraryTitleColor(int state, int maxpage) {
		int margin = ImageActivity.isDualMode();
		switch (state) {
			case DEF.PAGENUMBER_UNREAD:
				return mBefColor;
			case DEF.PAGENUMBER_READ:
				return mAftColor;
			case DEF.PAGENUMBER_NONE:
				return mNowColor;
			default:
				if ((state >= maxpage - margin) && (state > 0) && (maxpage > 0)) {
					return mAftColor;
				}
				return mNowColor;
		}
	}

	/**
	 * ファイルリスト画面を作り直す
	 */
	private void refreshFileSelect() {
		int logLevel = Logcat.LOG_LEVEL_WARN;
		Logcat.d(logLevel, "開始します.");

		Intent intent = new Intent(FileSelectActivity.this, FileSelectActivity.class);
		intent.putExtra("Path", mPath);
		// intent.putExtra("Server", mServer.getCode());
		intent.putExtra("ServerSelect", mServer.getSelect());
		intent.putExtra("Marker", mMarker);
		intent.putExtra("Refresh", "1");

		// // 画面の向き
		// if (mListRotaChg) {
		// intent.putExtra("Rotate", "1");
		// }

		// startActivityの後にfinishを実行するとアプリが終了してしまうので先にfinishを実行する
		// 再起動のフラグをセット
		isSelfRestarting = true;
		finish();
		// Activityを作り直す
		startActivity(intent);
		return;
	}

	/**
	 * アプリの終了
	 */
	private void finishApplication() {
		this.moveTaskToBack(true);
		// 再起動のフラグをクリア
		isSelfRestarting = false;
		finish();
		return;
	}

	/**
	 * ファイルオープン
	 */
	private boolean openFile(FileData fd, String infile) {
		int logLevel = Logcat.LOG_LEVEL_WARN;
		if (fd == null) {
			Logcat.d(logLevel, "開始します. mPath=" + mPath + ", fd=null" + ", infile=" + infile);
		}
		else {
			Logcat.d(logLevel, "開始します. mPath=" + mPath + ", name=" + fd.getName() + ", infile=" + infile);
		}

		// ファイルを表示
		if (fd == null) {
			//if (page != DEF.PAGENUMBER_READ) {
			//	return false;
			//}
			if (infile == null || infile.isEmpty()) {
				Logcat.d(logLevel, "openImageDir: mPath=" + mPath + ", infile=" + infile);
				// 前回の続きでディレクトリオープン
				openImageDir("");
			}
			else {
				Logcat.d(logLevel, "openImageDir: mPath=" + mPath + ", infile=" + infile);
				openImageFile(infile);
			}
		}
		else {
			switch (fd.getType()) {
				case FileData.FILETYPE_DIR:
					Logcat.d(logLevel, "FILETYPE_DIR: mPath=" + mPath + ", name=" + fd.getName());
					openImageDir(fd.getName());
					break;
				case FileData.FILETYPE_IMG:
					Logcat.d(logLevel, "FILETYPE_IMG: mPath=" + mPath + ", name=" + fd.getName());
					openImageFile(fd.getName());
					break;
				case FileData.FILETYPE_ARC:
					Logcat.d(logLevel, "FILETYPE_ARC: mPath=" + mPath + ", name=" + fd.getName() + ", infile=" + infile);
					if (FileData.isEpubSub(infile)) {
						openEpubFile(fd.getName());
					}
					else if (FileData.isText(infile)) {
						// zip内テキストファイルオープン
						expandCompFile(fd.getName(), infile, fd.getType());
					}
					else {
						// zipのイメージ表示
						openCompFile(fd.getName(), true);
					}
					break;
				case FileData.FILETYPE_TXT:
					Logcat.d(logLevel, "FILETYPE_TXT: mPath=" + mPath + ", name=" + fd.getName());
					openTextFile("", fd.getName());
					break;
				case FileData.FILETYPE_PDF:
					Logcat.d(logLevel, "FILETYPE_PDF: mPath=" + mPath + ", name=" + fd.getName());
					openCompFile(fd.getName(), false);
					break;
				case FileData.FILETYPE_EPUB:
					Logcat.d(logLevel, "FILETYPE_EPUB: mPath=" + mPath + ", name=" + fd.getName());
					if (FileData.isEpubSub(infile)) {
						openEpubFile(fd.getName());
					}
					else if (FileData.isText(infile)) {
						// zip内テキストファイルオープン
						expandCompFile(fd.getName(), infile, fd.getType());
					}
					else if (FileData.isImage(mActivity, infile)) {
						openCompFile(fd.getName(), false);
					}
					else {
						if (DEF.TEXT_VIEWER == mEpubViewer) {
							Logcat.d(logLevel, "DEF.EPUB_VIEWER");
							// Epubビューワーで開く
							openEpubFile(fd.getName());
						} else {
							Logcat.d(logLevel, "DEF.IMAGE_VIEWER");
							// zipのイメージ表示
							openCompFile(fd.getName(), false);
						}
					}
					break;
				case FileData.FILETYPE_WEB:
					Logcat.d(logLevel, "FILETYPE_WEB: mPath=" + mPath + ", name=" + fd.getName());
					openWebFile("", fd.getName());
					break;
			}
		}
		return true;
	}

	/**
	 * EPUB/青空文庫の既読位置をサーバーから取得し、ローカルのValue文字列(現在ページ,総ページ数,...)に
	 * 反映する(SMBサーバー上のファイルのみ対象、開く前に同期してから開く仕様)。
	 * サーバー未設定・未登録・通信失敗時はローカルの値をそのまま返す。
	 */
	private String applyRemoteEpubValue(String localValue, String path, String fileName) {
		if (mServer.getSelect() == DEF.INDEX_LOCAL || fileName == null || fileName.isEmpty() || !mReadPositionSyncSet) {
			return localValue;
		}
		ReadPositionSyncClient.Position remotePosition =
				ReadPositionSyncClient.getRemotePosition(mSharedPreferences, mServer.getHost(), path, fileName);
		if (remotePosition == null || remotePosition.page < 0 || remotePosition.maxpage <= 0) {
			return localValue;
		}
		String[] parts = localValue.split(",");
		if (parts.length < 6) {
			return localValue;
		}
		parts[0] = String.valueOf(remotePosition.page);
		parts[1] = String.valueOf(remotePosition.maxpage);
		return String.join(",", parts);
	}

	/**
	 * EPUB/青空文庫の既読位置をサーバーへ反映する(SMBサーバー上のファイルのみ対象、
	 * 閉じる時点の位置をベストエフォートで送信)。valueは「現在ページ,総ページ数,...」形式。
	 */
	private void pushEpubReadPositionToServer(int server, String path, String fileName, String value) {
		if (server == DEF.INDEX_LOCAL || fileName == null || fileName.isEmpty() || value == null || !mReadPositionSyncSet) {
			return;
		}
		String[] parts = value.split(",");
		if (parts.length < 2) {
			return;
		}
		try {
			int nowpage = Integer.parseInt(parts[0]);
			int maxpage = Integer.parseInt(parts[1]);
			if (maxpage <= 0) {
				return;
			}
			String syncHost = new ServerSelect(mSharedPreferences, mActivity).getHost(server);
			ReadPositionSyncClient.pushPosition(mSharedPreferences, syncHost, path, fileName, nowpage, maxpage, -1, -1f);
		}
		catch (NumberFormatException e) {
		}
	}

	/**
	 * Epubファイルオープン
	 */
	private void openEpubFile(String name) {
		int logLevel = Logcat.LOG_LEVEL_WARN;
		Logcat.d(logLevel, "開始します. name=" + name);

		// メイン画面で表示させるためハンドラを得る
		mainHandler = new Handler(Looper.getMainLooper());
		// メイン画面で表示
		mainHandler.post(() -> {
			Toast.makeText(this, FileAccess.filename(mActivity, name), Toast.LENGTH_SHORT).show();
		});

		// 描画停止
		setDrawEnable();
		setCustomDialog();

		if (mEpubWebView) {
			// WebベースのEPUBビューアの場合
			Intent intent = new Intent(FileSelectActivity.this, EpubWebViewActivity.class);
			intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
			// Uriとしてではなく、Extraとして生のパスを渡す
			intent.putExtra("Server", mServer.getSelect());	// サーバー選択番号
			intent.putExtra("Uri", mURI);						// ベースディレクトリのuri
			intent.putExtra("Path", mPath);					// ベースURIからの相対パス名
			intent.putExtra("User", mServer.getUser());		// SMB認証用
			intent.putExtra("Pass", mServer.getPass());		// SMB認証用
			intent.putExtra("File", name);					// EPUBファイル名
			intent.putExtra("Text", "META-INF/container.xml"); // 中身のファイル名
			// Webviewは別プロセスで起動するのでSharedPreferencesのValueをintentで受け渡す
			String mUriPath = DEF.relativePath(mActivity, mURI, mPath);
			final String mFilePath = (name != null) ? DEF.relativePath(mActivity, mUriPath, name) : mUriPath;
			String mValue = mSharedPreferences.getString(DEF.createUrl(mFilePath, mServer.getUser(), mServer.getPass()) + "#newepub", "-1,-1,0,0,0.0,0.0,0,0,0,0,0");
			mValue = applyRemoteEpubValue(mValue, mPath, name);
			intent.putExtra("Value", mValue);
			setEpubWebViewData(mSharedPreferences);
			setDialogSharedData(mSharedPreferences);
			setTappatternSharedData(mSharedPreferences);
			setCustomKeySharedData(mSharedPreferences);
			intent.putExtra("EpubWebview_Data", jsonEpubWebviewString);
			intent.putExtra("Dialog_Data", jsonDialogString);
			intent.putExtra("Tappattern_Data", jsonTappatternString);
			intent.putExtra("Customkey_Data", jsonCustomkeyString);
			startActivityForResult(intent, DEF.REQUEST_EPUB);
			return;
		}

		Intent intent;
		intent = new Intent(FileSelectActivity.this, TextActivity.class);
		intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
		intent.putExtra("Server", mServer.getSelect());	// サーバー選択番号
		intent.putExtra("Uri", mURI);						// ベースディレクトリのuri
		intent.putExtra("Path", mPath);					// ベースURIからの相対パス名
		intent.putExtra("User", mServer.getUser());		// SMB認証用
		intent.putExtra("Pass", mServer.getPass());		// SMB認証用
		intent.putExtra("File", name);					// EPUBファイル名
		intent.putExtra("Text", "META-INF/container.xml"); // 中身のファイル名
		startActivityForResult(intent, DEF.REQUEST_TEXT);
	}

	/**
	 * テキストファイルオープン
	 */
	private void openTextFile(String file, String name) {
		int logLevel = Logcat.LOG_LEVEL_WARN;
		Logcat.d(logLevel, "開始します. file=" + file + ", name=" + name);

		// メイン画面で表示させるためハンドラを得る
		mainHandler = new Handler(Looper.getMainLooper());
		// メイン画面で表示
		mainHandler.post(() -> {
			if (name.equals("META-INF/container.xml")) {
				Toast.makeText(this, FileAccess.filename(mActivity, file), Toast.LENGTH_SHORT).show();
			}
			else {
				Toast.makeText(this, FileAccess.filename(mActivity, file) + "\n" + FileAccess.filename(mActivity, name), Toast.LENGTH_SHORT).show();
			}
		});

		// 描画停止
		setDrawEnable();
		setCustomDialog();

		String filename = "";
		if (FileAccess.accessType(mURI) == DEF.ACCESS_TYPE_SAF) {
			// SAFのみファイル名称を追加(暫定措置)
			filename = FileAccess.filename(mActivity, name);
		}

		String mUriPath = DEF.relativePath(mActivity, mURI, mPath);
		final String mFilePath = (name != null) ? DEF.relativePath(mActivity, mUriPath, name) : mUriPath;
		final File path = new File(mFilePath);

		boolean mode = true;
		// ここでZip解析を実行
		final boolean checkAozora = (mAozoraTextFile && mode) ? analyzeTextFile(path) : false;

		Intent intent;
		finalFiles = null;
		if (checkAozora) {
			// WebベースのEPUBビューアの場合
			intent = new Intent(FileSelectActivity.this, EpubWebViewActivity.class);
			intent.putExtra("Text", "");
			// Webviewは別プロセスで起動するのでSharedPreferencesのValueをintentで受け渡す
			String mValue = mSharedPreferences.getString(DEF.createUrl(mFilePath, mServer.getUser(), mServer.getPass()) + "#aozora", "-1,-1,0,0,0.0,0.0,0,0,0,0,0");
			mValue = applyRemoteEpubValue(mValue, mPath, name);
			intent.putExtra("Value", mValue);
			// ... 他の共通Extra ...
			setupCommonExtras(intent, name);
			setEpubWebViewData(mSharedPreferences);
			setDialogSharedData(mSharedPreferences);
			setTappatternSharedData(mSharedPreferences);
			setCustomKeySharedData(mSharedPreferences);
			intent.putExtra("EpubWebview_Data", jsonEpubWebviewString);
			intent.putExtra("Dialog_Data", jsonDialogString);
			intent.putExtra("Tappattern_Data", jsonTappatternString);
			intent.putExtra("Customkey_Data", jsonCustomkeyString);
			startActivityForResult(intent, DEF.REQUEST_EPUB);
		}
		else if (mOpenImageTextFile) {
			// 平文テキストのリンク先の画像をイメージビューアで開く場合
			setImageHtmlTextfile(file, name, false);
		}
		else {
			// テキストビューアの場合
			intent = new Intent(FileSelectActivity.this, TextActivity.class);
			intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
			intent.putExtra("Server", mServer.getSelect());	// サーバー選択番号
			intent.putExtra("Uri", mURI);						// ベースディレクトリのuri
			intent.putExtra("Path", mPath);					// ベースURIからの相対パス名
			intent.putExtra("User", mServer.getUser());		// SMB認証用
			intent.putExtra("Pass", mServer.getPass());		// SMB認証用
			intent.putExtra("File", filename);					// ZIPファイル名
			intent.putExtra("Text", name); 					// 中身のテキストファイル名
			startActivityForResult(intent, DEF.REQUEST_TEXT);
		}
	}

	/**
	 * 画像ファイルオープン
	 */
	private void openImageFile(String name) {
		int logLevel = Logcat.LOG_LEVEL_WARN;
		Logcat.d(logLevel, "開始します. name=" + name);

		// メイン画面で表示させるためハンドラを得る
		mainHandler = new Handler(Looper.getMainLooper());
		// メイン画面で表示
		mainHandler.post(() -> {
			Toast.makeText(this, mPath + FileAccess.filename(mActivity, name), Toast.LENGTH_SHORT).show();
		});

		// 描画停止
		setDrawEnable();
		setCustomDialog();

		String filename = "";
		if (FileAccess.accessType(mURI) == DEF.ACCESS_TYPE_SAF) {
			// SAFのみファイル名称を追加(暫定措置)
			filename = FileAccess.filename(mActivity, name);
		}

		Intent intent = new Intent(FileSelectActivity.this, ImageActivity.class);
		intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
		intent.putExtra("Server", mServer.getSelect());	// サーバー選択番号
		intent.putExtra("Uri", mURI);						// ベースディレクトリのuri
		intent.putExtra("Path", mPath);					// ベースURIからの相対パス名
		intent.putExtra("User", mServer.getUser());		// SMB認証用
		intent.putExtra("Pass", mServer.getPass());		// SMB認証用
		intent.putExtra("File", filename);					// ファイル名称を追加(これが無いとSAFでエラーが出る)
		intent.putExtra("Image", name); 					// 中身の画像ファイル名
		intent.putExtra("Lastpath", "");
		startActivityForResult(intent, DEF.REQUEST_IMAGE);
	}

	/**
	 * ローカルWebファイルオープン
	 */
	private void openWebFile(String file, String name) {
		int logLevel = Logcat.LOG_LEVEL_WARN;
		Logcat.d(logLevel, "開始します. file=" + file + ", name=" + name);

		// メイン画面で表示させるためハンドラを得る
		mainHandler = new Handler(Looper.getMainLooper());
		// メイン画面で表示
		mainHandler.post(() -> {
			Toast.makeText(this, FileAccess.filename(mActivity, name), Toast.LENGTH_SHORT).show();
		});

		// 描画停止
		setDrawEnable();
		setCustomDialog();

		finalFiles = null;
		if (mOpenImageHtmlFile) {
			// HTMLのリンク先の画像をイメージビューアで開く場合
			setImageHtmlTextfile(file, name, true);
			return;
		}

		Intent intent;
		intent = new Intent(FileSelectActivity.this, WebViewActivity.class);
		intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
		intent.putExtra("Server", mServer.getSelect());	// サーバー選択番号
		intent.putExtra("Uri", mURI);						// ベースディレクトリのuri
		intent.putExtra("Path", mPath);					// ベースURIからの相対パス名
		intent.putExtra("User", mServer.getUser());		// SMB認証用
		intent.putExtra("Pass", mServer.getPass());		// SMB認証用
		intent.putExtra("File", file);					// ZIPファイル名
		intent.putExtra("Text", name); 					// 中身のテキストファイル名
		// Webviewは別プロセスで起動するのでSharedPreferencesのValueをintentで受け渡す
		boolean mWebviewFilter = SetWebViewActivity.getWebviewFilter(mSharedPreferences);
		boolean mWebviewUserAgent = SetWebViewActivity.getWebviewUserAgent(mSharedPreferences);
		boolean mWebviewPulldownMenu = SetWebViewActivity.getWebviewPulldownMenu(mSharedPreferences);
		int mWebviewPulldownTapPosition = SetWebViewActivity.getPulldownTap(mSharedPreferences);
		intent.putExtra("WebviewFilter", mWebviewFilter);
		intent.putExtra("WebviewUserAgent", mWebviewUserAgent);
		intent.putExtra("WebviewPulldownMenu", mWebviewPulldownMenu);
		intent.putExtra("WebviewPulldownTapPosition", mWebviewPulldownTapPosition);
		boolean mGray = SetWebViewActivity.getWebviewGray(mSharedPreferences);
		boolean mInvert = SetWebViewActivity.getWebviewInvert(mSharedPreferences);
		boolean mColoring = SetWebViewActivity.getWebviewColoring(mSharedPreferences);
		int mSharpen = SetWebViewActivity.getWebviewSharpen(mSharedPreferences);
		int mBright = SetWebViewActivity.getWebviewBright(mSharedPreferences) - 5;
		int mGamma = SetWebViewActivity.getWebviewGamma(mSharedPreferences) - 5;
		int mContrast = SetWebViewActivity.getWebviewContrast(mSharedPreferences) * 5;
		int mHue = (SetWebViewActivity.getWebviewHue(mSharedPreferences) - 20) * 5;
		int mSaturation = SetWebViewActivity.getWebviewSaturation(mSharedPreferences) * 5;
		int mKelvin = SetWebViewActivity.getKelvin(mSharedPreferences);
		boolean mCheckRgbLevel = SetWebViewActivity.getCheckRgbLevel(mSharedPreferences);
		int mRedLevel = SetWebViewActivity.getRedLevel(mSharedPreferences);
		int mGreenLevel = SetWebViewActivity.getGreenLevel(mSharedPreferences);
		int mBlueLevel = SetWebViewActivity.getBlueLevel(mSharedPreferences);
		intent.putExtra("Gray", mGray);
		intent.putExtra("Invert", mInvert);
		intent.putExtra("Coloring", mColoring);
		intent.putExtra("Sharpen", mSharpen);
		intent.putExtra("Bright", mBright);
		intent.putExtra("Gamma", mGamma);
		intent.putExtra("Contrast", mContrast);
		intent.putExtra("Hue", mHue);
		intent.putExtra("Saturation", mSaturation);
		intent.putExtra("Kelvin", mKelvin);
		intent.putExtra("CheckRgbLevel", mCheckRgbLevel);
		intent.putExtra("RedLevel", mRedLevel);
		intent.putExtra("GreenLevel", mGreenLevel);
		intent.putExtra("BlueLevel", mBlueLevel);
		startActivityForResult(intent, DEF.REQUEST_WEB);
	}

	/**
	 * ディレクトリ内のイメージ表示
	 */
	private void openImageDir(String name) {
		int logLevel = Logcat.LOG_LEVEL_WARN;
		Logcat.d(logLevel, "開始します. name=" + name);

		// メイン画面で表示させるためハンドラを得る
		mainHandler = new Handler(Looper.getMainLooper());
		// メイン画面で表示
		mainHandler.post(() -> {
			Toast.makeText(this, mPath + FileAccess.filename(mActivity, name), Toast.LENGTH_SHORT).show();
		});

		// 描画停止
		setDrawEnable();
		setCustomDialog();

		// Intentをつかって画面遷移する
		Intent intent = new Intent(FileSelectActivity.this, ImageActivity.class);
		intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
		intent.putExtra("Server", mServer.getSelect());	// サーバー選択番号
		intent.putExtra("Uri", mURI);						// ベースディレクトリのuri
		intent.putExtra("Path", DEF.relativePath(mActivity, mPath, name));					// ベースURIからの相対パス名
		intent.putExtra("User", mServer.getUser());		// SMB認証用
		intent.putExtra("Pass", mServer.getPass());		// SMB認証用
		intent.putExtra("File", "");					// ZIPファイル名
		intent.putExtra("Image", ""); 				// 中身の画像ファイル名
		startActivityForResult(intent, DEF.REQUEST_IMAGE);
	}

	/**
	 * 圧縮ファイルオープン
	 */
	private void openCompFile(final String name, boolean mode) {
		int logLevel = Logcat.LOG_LEVEL_WARN;
		Logcat.d(logLevel, "開始します. name=" + name);

		// メイン画面で表示させるためハンドラを得る
		mainHandler = new Handler(Looper.getMainLooper());
		// メイン画面で表示
		mainHandler.post(() -> {
			Toast.makeText(this, FileAccess.filename(mActivity, name), Toast.LENGTH_SHORT).show();
		});

		// 描画停止
		setDrawEnable();
		setCustomDialog();

		String mUriPath = DEF.relativePath(mActivity, mURI, mPath);
		final String mFilePath = (name != null) ? DEF.relativePath(mActivity, mUriPath, name) : mUriPath;
		final File path = new File(mFilePath);

		// ここでZip解析を実行
		final boolean checkAozora = (mAozoraZipFile && mode) ? analyzeZip(path) : false;

		Intent intent;
		if (checkAozora) {
			// WebベースのEPUBビューアの場合
			intent = new Intent(FileSelectActivity.this, EpubWebViewActivity.class);
			intent.putExtra("Text", "");
			// Webviewは別プロセスで起動するのでSharedPreferencesのValueをintentで受け渡す
			String mValue = mSharedPreferences.getString(DEF.createUrl(mFilePath, mServer.getUser(), mServer.getPass()) + "#aozora", "-1,-1,0,0,0.0,0.0,0,0,0,0,0");
			mValue = applyRemoteEpubValue(mValue, mPath, name);
			intent.putExtra("Value", mValue);
			// ... 他の共通Extra ...
			setupCommonExtras(intent, name);
			setEpubWebViewData(mSharedPreferences);
			setDialogSharedData(mSharedPreferences);
			setTappatternSharedData(mSharedPreferences);
			setCustomKeySharedData(mSharedPreferences);
			intent.putExtra("EpubWebview_Data", jsonEpubWebviewString);
			intent.putExtra("Dialog_Data", jsonDialogString);
			intent.putExtra("Tappattern_Data", jsonTappatternString);
			intent.putExtra("Customkey_Data", jsonCustomkeyString);
			startActivityForResult(intent, DEF.REQUEST_EPUB);
		} else {
			// 画像ビューアの場合
			intent = new Intent(FileSelectActivity.this, ImageActivity.class);
			intent.putExtra("Image", ""); 					// 中身の画像ファイル名
			// ... 他の共通Extra ...
			setupCommonExtras(intent, name);
			startActivityForResult(intent, DEF.REQUEST_IMAGE);
			// ビューアで読んでいる間に、次の巻と前の巻を探しておく
			prefetchNextPrev(name);
		}
	}

	// コード重複を避けるためのヘルパーメソッド
	private void setupCommonExtras(Intent intent, String name) {
		intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
		intent.putExtra("Server", mServer.getSelect());	// サーバー選択番号
		intent.putExtra("Uri", mURI);						// ベースディレクトリのuri
		intent.putExtra("Path", mPath);					// ベースURIからの相対パス名
		intent.putExtra("User", mServer.getUser());		// SMB認証用
		intent.putExtra("Pass", mServer.getPass());		// SMB認証用
		intent.putExtra("File", name);					// ZIPファイル名
	}

	/**
	 * 圧縮ファイル展開
	 */
	private void expandCompFile(String comp) {
		expandCompFile(comp, null, 0);
		return;
	}

	/**
	 * 圧縮ファイル展開
	 */
	private void expandCompFile(String comp, String text,int type) {
		// Intentをつかって画面遷移する
		Intent intent = new Intent(FileSelectActivity.this, ExpandActivity.class);
		intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
		intent.putExtra("Server", mServer.getSelect());
		intent.putExtra("Uri", mURI);
		intent.putExtra("Path", mPath);
		intent.putExtra("User", mServer.getUser());
		intent.putExtra("Pass", mServer.getPass());
		intent.putExtra("File", comp); // 圧縮ファイル
		intent.putExtra("Text", text); // 圧縮ファイル内のファイル
		intent.putExtra("Type", type); // ファイルの種類
		startActivityForResult(intent, DEF.REQUEST_EXPAND);
		return;
	}

	// MS932 (Shift_JIS拡張) を共通で使用
	private static final Charset MS932 = Charset.forName("MS932");

	// 通常のテキストファイルを判定するメソッド
	public static boolean analyzeTextFile(File textFile) {
		if (textFile == null || !textFile.exists() || !textFile.getName().toLowerCase().endsWith(".txt")) {
			return false;
		}
		try {
			// まずは冒頭部分をチェック
			if (checkHeader(() -> new FileInputStream(textFile))) return true;
			// 冒頭でわからなければ、末尾をチェック
			if (checkFooter(() -> new FileInputStream(textFile), textFile.length())) return true;
		} catch (IOException e) {
			Logcat.e(Logcat.LOG_LEVEL_ERROR, "テキストファイル分析エラー: " + e.getMessage());
		}
		return false;
	}

	// Zipファイルを判定するメソッド
	private static boolean analyzeZip(File zipFile) {
		try (ZipFile zf = new ZipFile(zipFile, ZipFile.OPEN_READ, MS932)) {
			Enumeration<? extends ZipEntry> entries = zf.entries();
			while (entries.hasMoreElements()) {
				ZipEntry entry = entries.nextElement();
				if (entry.isDirectory() || !entry.getName().toLowerCase().endsWith(".txt")) continue;

				// ラムダ式を使ってZip内のInputStreamを都度生成できるようにする
				InputStreamProvider streamProvider = () -> zf.getInputStream(entry);

				// まずは冒頭部分をチェック
				if (checkHeader(streamProvider)) return true;
				// 冒頭でわからなければ、末尾をチェック
				if (checkFooter(streamProvider, entry.getSize())) return true;
			}
		}
		catch (IOException e) {
			Logcat.e(Logcat.LOG_LEVEL_ERROR, "Zip分析エラー: " + e.getMessage());
		}
		return false;
	}

	// 冒頭をチェックするメソッド
	private static boolean checkHeader(InputStreamProvider provider) throws IOException {
		try (InputStream is = provider.get();
			 BufferedReader reader = new BufferedReader(new InputStreamReader(is, MS932))) {
			String line;
			int count = 0;
			while ((line = reader.readLine()) != null && count < 100) {
				if (line.contains("［＃") || line.startsWith("底本：")) return true;
				if (line.matches(".*[\\p{IsHan}]《[^》]+》.*")) return true;
				count++;
			}
		}
		return false;
	}

	// 末尾(フッター)をチェックするメソッド
	private static boolean checkFooter(InputStreamProvider provider, long totalSize) throws IOException {
		if (totalSize <= 0) return false;
		// 末尾から何バイト戻るか(2000バイトもあれば十分クレジットが入る)
		long seekPosition = Math.max(0, totalSize - 2000);
		try (InputStream is = provider.get()) {
			// 先頭からseekPosition分だけ読み飛ばす
			long skipped = 0;
			while (skipped < seekPosition) {
				long s = is.skip(seekPosition - skipped);
				if (s <= 0) break;
				skipped += s;
			}
			// 残りの部分(末尾2000バイト分)を読み取って判定
	    	try (BufferedReader reader = new BufferedReader(new InputStreamReader(is, MS932))) {
				String line;
				while ((line = reader.readLine()) != null) {
					if (line.contains("www.aozora.gr.jp")) return true;
				}
			}
		}
		return false;
	}

	// InputStreamを関数型インターフェースで渡すための補助インターフェース
	@FunctionalInterface
	private interface InputStreamProvider {
		InputStream get() throws IOException;
	}

	// HTML又は平文テキストのリンク先の画像をイメージビューアで開く
	private void setImageHtmlTextfile(String file, String name, boolean type) {
		mHtmlfile = file;
		mHtmlname = name;
		mHtmlnameType = type;
		msetImageHtmlTextfileResult = false;
		// 別スレッドで動作させる
		if (mMultiThread7 == null) {
			mMultiThread7 = new MultiThread7();
			mMultiThread7.start();
		}
		// ダウンロードの完了のフラグをクリア
		threadstartcheck4 = false;
		// ダウンロードの表示スレッド開始
		if (mMultiThread8 == null) {
			mMultiThread8 = new MultiThread8();
			mMultiThread8.start();
		}
	}

	private class MultiThread7 extends Thread {
		int logLevel = Logcat.LOG_LEVEL_WARN;
		public void run() {
			try {
				if (mHtmlnameType) {
					// HTMLのリンク先の画像をイメージビューアで開く
					msetImageHtmlTextfileResult = setImageHtmlfileMain(mHtmlfile, mHtmlname);
				}
				else {
					// 平文テキストのリンク先画像をイメージビューアで開く
					msetImageHtmlTextfileResult = setImageTextfileMain(mHtmlfile, mHtmlname);
				}
				threadstartcheck4 = true;
			}
			catch (Exception e) {
				Logcat.e(logLevel, "", e);
			}
			if (!msetImageHtmlTextfileResult) {
				Logcat.v(logLevel, "失敗");
				// メイン画面で表示させるためハンドラを得る
				mainHandler = new Handler(Looper.getMainLooper());
				// メイン画面で表示
				mainHandler.post(() -> {
					Toast.makeText(mActivity, R.string.canceldownload, Toast.LENGTH_SHORT).show();
				});
				// イメージビューアの起動に失敗した場合はダミーのonActivityResultを呼び出す
				runOnUiThread(new Runnable() {
					@Override
					public void run() {
						// ダミーのIntentを作成
						Intent dummyIntent = new Intent();
						dummyIntent.putExtra("NextOpen", CloseDialog.CLICK_CLOSE);
						dummyIntent.putExtra("LastFile", "");
						dummyIntent.putExtra("LastPath", mPath);
						// 現在のActivityを再生成させる
						mChangeTheme = true;
						// 起動パラメータに追加する
						mBackupIntent.putExtra("ResumeOff", true);
						// 直接onActivityResultを呼び出す
						onActivityResult(DEF.REQUEST_IMAGE, mActivity.RESULT_OK, dummyIntent);
					}
				});
			}
			mMultiThread7 = null;
		}
	}

	private class MultiThread8 extends Thread {
		int logLevel = Logcat.LOG_LEVEL_WARN;
		public void run() {
			try {
				try {
					// 頻繁に表示が行われるのを防ぐため500ミリ秒間待機
					for (int i = 0 ; i < 50 ; i++) {
						if (threadstartcheck4) {
							// 500ミリ秒の間に読み込み完了すれば戻る
							// スレッドを終了させて最初から始める
							mMultiThread8 = null;
							return;
						}
						mMultiThread8.sleep(10);
					}
				}
				catch (Exception e) {
					Logcat.e(logLevel, "", e);
				}
				// ダウンロードのダイアログの表示を準備
				Resources res = mActivity.getResources();
				// ダウンロード中はダイアログの表示をキャンセルさせないようにする
				mProgressDialog = new CustomProgressDialog(res.getString(R.string.dlTitle), res.getString(R.string.download),false, mHandler, mProgressbarMode);
				supportFragmentManager = mActivity.getSupportFragmentManager();
				// メイン画面で表示させるためハンドラを得る
				mainHandler = new Handler(Looper.getMainLooper());
				// メイン画面で表示
				mainHandler.post(() -> {
					// ダイアログの表示
					mProgressDialog.show(supportFragmentManager, TAG);
					// プログレスバーをリセット
					mProgressDialog.setProgress(0, 0, 0);
				});
				// ダウンロードの位置の変化量をクリア
				old_progress = progress;
				boolean stop = true;
				while (stop) {
					progress = rawPathsCountTotal;
					numerator = rawPathsCount;
					denominator = rawPathsLength;
					if (threadstartcheck4) {
						// ダウンロードが完了していれば終了させる
						// メイン画面で表示
						mainHandler.post(() -> {
							mProgressDialog.dismissAllowingStateLoss();
						});
						// ループ終了
						stop = false;
					}
					else if (old_progress != progress) {
						// ダウンロードの位置が変化したらプログレスバーを更新
						int finalProgress = progress;
						// メイン画面で表示
						mainHandler.post(() -> {
							mProgressDialog.setProgress(finalProgress, numerator, denominator);
						});
						// 次の位置と比較するため値を保存
						old_progress = progress;
					}
				}
			}
			catch (Exception e) {
				Logcat.e(logLevel, "", e);
			}
			mMultiThread8 = null;
		}
	}

	// HTMLのリンク先の画像をイメージビューアで開く
	private boolean setImageHtmlfileMain(String file, String name) {
		int logLevel = Logcat.LOG_LEVEL_WARN;
		String mUriPath = DEF.relativePath(mActivity, mURI, mPath);
		String mFilePath = DEF.relativePath(mActivity, mUriPath, name);

		Logcat.v(logLevel, "mURI=" + mURI + ", mPath=" + mPath + ", mFilePath=" + mFilePath);
		File htmlFile = new File(mFilePath);
		// HTMLから画像パスリストを抽出
		List<String> rawPaths = extractImagePathsFromHtml(htmlFile, mFilePath);
		if (rawPaths == null || rawPaths.isEmpty()) {
			Logcat.w(Logcat.LOG_LEVEL_WARN, "HTMLから画像パスが抽出できませんでした: " + htmlFile.getAbsolutePath());
			// エラーを返す
			return false;
		}
		// ローカルストレージに実際に存在する有効な画像ファイルを優先して抽出
		List<File> localFiles = new ArrayList<>();
		File parentDir = htmlFile.getParentFile();
		rawPathsLength = rawPaths.size();
		int count = 0;
		// 重複防止用のパス管理セット(CanonicalPathで統一)
		java.util.Set<String> existingPaths = new java.util.HashSet<>();
		for (String rawPath : rawPaths) {
			// プログレスバーを更新
			rawPathsCount = count;
			rawPathsCountTotal = (int)((float)(rawPathsCount * 100) / (float)rawPathsLength);
			count++;
			if (rawPath == null || rawPath.trim().isEmpty()) continue;
			String cleanPath = rawPath.trim();
			// http://, https://, // で始まるWeb用URLはローカル実ファイルチェックからはスキップ
			if (cleanPath.startsWith("http://") || cleanPath.startsWith("https://") || cleanPath.startsWith("//")) {
				continue;
			}
			try {
				cleanPath = java.net.URLDecoder.decode(cleanPath, "UTF-8");
			}
			catch (Exception e) {
			}
			if (cleanPath.startsWith("file://")) {
				cleanPath = cleanPath.substring(7);
			}
			// 拡張子チェック(画像ファイル以外を除外する)
			if (!checklowerExtPathendsWith(cleanPath)) {
				continue;
			}
			File rawFile = cleanPath.startsWith("/") ? new File(cleanPath) : new File(parentDir, cleanPath);
			// 画像サイズチェック処理
			if (rawFile.exists() && rawFile.isFile()) {
				// 画像の縦と横のサイズを得る
				// 念のためtry～catchで囲む
				try {
					// クリーンなパスに変換
					File canonicalFile = rawFile.getCanonicalFile();
					String canonicalPath = canonicalFile.getCanonicalPath();
					if (existingPaths.contains(canonicalPath)) {
						// 重複スキップ
						continue;
					}
					// 画像サイズの有効性をチェック
					BitmapFactory.Options option = new BitmapFactory.Options();
					option.inJustDecodeBounds = true;
					// ヘッダー情報のみ取得
					BitmapFactory.decodeFile(canonicalPath, option);
					// 横幅および縦幅が1ピクセルより大きい画像のみを有効な画像としてカウント
					if (option.outWidth > 1 && option.outHeight > 1) {
						localFiles.add(canonicalFile);
						existingPaths.add(canonicalPath);

						Logcat.v(logLevel, "count=" + count + ", path=" + canonicalPath);
					}
					else {
						Logcat.v(logLevel, "画像サイズ無効のためスキップ (幅/高さ <= 1px): " + canonicalPath);
					}
				}
				catch (Exception e) {
				}
			}
		}
		// プログレスバーを更新
		rawPathsCount = count;
		rawPathsCountTotal = (int)((float)(rawPathsCount * 100) / (float)rawPathsLength);
		if (parentDir != null && parentDir.exists()) {
			// HTMLファイルに関連付けられた保存フォルダ内のみを探索し画像を補填する(これを入れないと読みかけのページが不一致になる場合がある)
			scanAssociatedFilesDir(htmlFile, localFiles);
		}
		// ローカル画像が1つでも存在する場合
		if (!localFiles.isEmpty()) {
			Logcat.v(logLevel, "ローカル画像を検出したため、ローカル優先で処理します(通信なし / 有効画像数: " + localFiles.size() + ")");
			// ファイルをソート
			sort(localFiles);
			// メインの保存フォルダ(dirPath)を抽出
			String dirPath = extractMainDirPath(htmlFile, localFiles);
			// 読みかけのページを取得
			int state = mSharedPreferences.getInt(DEF.createUrl(DEF.relativePath(mActivity, dirPath), mServer.getUser(), mServer.getPass()) + "/", DEF.PAGENUMBER_UNREAD);
			if (state < 0 || state >= localFiles.size()) state = 0;
			// 読みかけのページからファイル名を取得
			String topname = localFiles.get(state).getName();
			// 読みかけのページからディレクトリパスを取得
			String path = localFiles.get(state).getAbsolutePath();
			// 画像サイズチェック処理を有効にする
			ImageManager.setBlank();
			// イメージビューアを起動
			Intent intent = new Intent(FileSelectActivity.this, ImageActivity.class);
			setupCommonPutExtras(intent, dirPath, path, topname);
			startActivityForResult(intent, DEF.REQUEST_IMAGE);
			// 正常終了にする
			return true;
		}
		// ローカル画像が0件でWeb(https://)画像のみの場合(非同期取得)
		Logcat.v(logLevel, "ローカル画像がないため、Web画像のバックグラウンド取得を行います");
		AtomicBoolean result = new AtomicBoolean(false);
		loader = new HybridImageLoader(mActivity);
		// 混在するパス/URLリストをローカルのFileリストに統一して返す
		finalFiles = loader.processMixedPaths(rawPaths, htmlFile, mFilePath);
		if (finalFiles != null && !finalFiles.isEmpty()) {
			// ファイルをソート
			sort(finalFiles);
			// メインの保存フォルダ(dirPath)を抽出
			String dirPath = extractMainDirPath(htmlFile, finalFiles);
			// 読みかけのページを取得
			int state = mSharedPreferences.getInt(DEF.createUrl(DEF.relativePath(mActivity, dirPath), mServer.getUser(), mServer.getPass()) + "/", DEF.PAGENUMBER_UNREAD);
			if (state < 0 || state >= finalFiles.size()) state = 0;
			// 読みかけのページからファイル名を取得
			String topname = finalFiles.get(state).getName();
			// 読みかけのページからディレクトリパスを取得
			String path = finalFiles.get(state).getAbsolutePath();
			// 画像サイズチェック処理を有効にする
			ImageManager.setBlank();
			// イメージビューアを起動
			Intent intent = new Intent(FileSelectActivity.this, ImageActivity.class);
			setupCommonPutExtras(intent, dirPath, path, topname);
			startActivityForResult(intent, DEF.REQUEST_IMAGE);
			// 正常終了にする
			result.set(true);
		}
		else {
			Logcat.e(Logcat.LOG_LEVEL_ERROR, "Web画像の取得・ダウンロードに失敗しました");
		}
		// エラーを返す
		Logcat.v(logLevel, "エラーを返す: " + result.get());
		return result.get();
	}

	// 画像の実パス群から、メインとなる保存フォルダのパスを正確に算出する
	private String extractMainDirPath(File htmlFile, List<File> localFiles) {
		if (localFiles == null || localFiles.isEmpty()) {
			return (htmlFile != null && htmlFile.getParent() != null) ? htmlFile.getParent() : "";
		}
		File htmlParent = (htmlFile != null) ? htmlFile.getParentFile() : null;
		// 各画像がhtmlParentの直下のどのフォルダに所属しているかをカウント
		java.util.Map<String, Integer> dirCountMap = new java.util.HashMap<>();

		for (File file : localFiles) {
			File current = file.getParentFile();
			if (current == null) continue;
			if (htmlParent != null) {
				// htmlParent の直下にあるフォルダに到達するまで親ディレクトリを遡る
				while (current != null && current.getParentFile() != null) {
					if (current.getParentFile().equals(htmlParent)) {
						String targetPath = current.getAbsolutePath();
						dirCountMap.put(targetPath, dirCountMap.getOrDefault(targetPath, 0) + 1);
						break;
					}
					current = current.getParentFile();
				}
			}
			else {
				// htmlParent が無い場合は単純な親フォルダをカウント
				String targetPath = current.getAbsolutePath();
				dirCountMap.put(targetPath, dirCountMap.getOrDefault(targetPath, 0) + 1);
			}
		}
		// 最も多くの画像が含まれているフォルダをメインディレクトリとして採択
		String bestDirPath = null;
		int maxCount = -1;
		for (java.util.Map.Entry<String, Integer> entry : dirCountMap.entrySet()) {
			if (entry.getValue() > maxCount) {
				maxCount = entry.getValue();
				bestDirPath = entry.getKey();
			}
		}
		// 見つかった場合はそれを返し、万が一見つからなければ最初の画像の親フォルダを返す
		if (bestDirPath != null) {
			return bestDirPath;
		}
		return localFiles.get(0).getParent();
	}
	// HTMLから画像パスリストを抽出
	public List<String> extractImagePathsFromHtml(File htmlFile, String baseUrl) {
		int logLevel = Logcat.LOG_LEVEL_WARN;
		List<String> rawPaths = new ArrayList<>();
		if (htmlFile == null || !htmlFile.exists()) {
			Logcat.e(Logcat.LOG_LEVEL_ERROR, "HTMLファイルが存在しません");
			return rawPaths;
		}
		try {
			Document doc;
			if (baseUrl != null && !baseUrl.isEmpty()) {
				doc = Jsoup.parse(htmlFile, "UTF-8", baseUrl);
			}
			else {
				doc = Jsoup.parse(htmlFile, "UTF-8");
			}
			String htmlText = doc.html();
			Logcat.v(logLevel, "HTML文字数: " + htmlText.length());
			// <img>タグ
			for (Element img : doc.select("img")) {
				addPathIfValid(rawPaths, img.attr("src"));
				addPathIfValid(rawPaths, img.attr("data-src"));
				addPathIfValid(rawPaths, img.attr("data-original"));
				addPathIfValid(rawPaths, img.attr("data-lazy-src"));
				if (baseUrl != null && !baseUrl.isEmpty()) {
					addPathIfValid(rawPaths, img.absUrl("src"));
				}
			}
			// <a>タグのhref(画像へ直リンクしているケースに対応)
			for (Element a : doc.select("a[href]")) {
				String href = a.attr("href");
				addPathIfValid(rawPaths, href);
				if (baseUrl != null && !baseUrl.isEmpty()) {
					addPathIfValid(rawPaths, a.absUrl("href"));
				}
			}
			// background属性
			for (Element el : doc.select("[background], [BACKGROUND]")) {
				String bg = el.attr("background");
				if (bg.isEmpty()) bg = el.attr("BACKGROUND");
				addPathIfValid(rawPaths, bg);
			}
			// style属性(background-image等)
			Pattern urlPattern = Pattern.compile("url\\s*\\(\\s*['\"]?(.*?)['\"]?\\s*\\)", Pattern.CASE_INSENSITIVE);
			for (Element el : doc.select("[style]")) {
				String style = el.attr("style");
				Matcher matcher = urlPattern.matcher(style);
				while (matcher.find()) {
					String url = matcher.group(1);
					if (url != null) {
						url = org.jsoup.parser.Parser.unescapeEntities(url, true).trim();
						addPathIfValid(rawPaths, url);
					}
				}
			}
			// 生テキストからhttp(s)://で始まり画像拡張子を含むURLを強制抽出
			if (rawPaths.isEmpty()) {
				Logcat.v(logLevel, "セレクタで取得できなかったため、生HTMLからの正規表現抽出を試みます");
				Pattern globalImgPattern = Pattern.compile("(?:https?:)?//[^\"'\\s<>]+\\.(?:jpg|jpeg|png|webp|gif|avif|bmp)(?:\\?[^\"'\\s<>]*)?", Pattern.CASE_INSENSITIVE);
				Matcher matcher = globalImgPattern.matcher(htmlText);
				while (matcher.find()) {
					addPathIfValid(rawPaths, matcher.group(0));
				}
			}
		}
		catch (Exception e) {
			Logcat.e(Logcat.LOG_LEVEL_ERROR, "HTMLのパース中に例外が発生しました", e);
		}
		Logcat.v(logLevel, "抽出された rawPaths: " + rawPaths);
		return rawPaths;
	}
	// ファイルパスを追加
	private void addPathIfValid(List<String> list, String path) {
		if (path != null) {
			String trimmed = path.trim();
			if (!trimmed.isEmpty() && !trimmed.startsWith("javascript:") && !list.contains(trimmed)) {
				list.add(trimmed);
			}
		}
	}
	// HTMLファイルに関連付けられた保存フォルダ内のみを探索し画像を補填する
	private void scanAssociatedFilesDir(File htmlFile, List<File> localFiles) {
		if (htmlFile == null || !htmlFile.exists()) return;
		File parentDir = htmlFile.getParentFile();
		if (parentDir == null || !parentDir.exists()) return;
		// HTMLの拡張子を除いたベースファイル名を取得
		String htmlName = htmlFile.getName();
		int extIdx = htmlName.lastIndexOf('.');
		String baseName = (extIdx > 0) ? htmlName.substring(0, extIdx) : htmlName;
		// 親フォルダ内からHTML名で始まるサブフォルダを抽出
		File[] subDirs = parentDir.listFiles(file -> file.isDirectory() && file.getName().startsWith(baseName));
		if (subDirs == null || subDirs.length == 0) return;
		// 重複チェック用に既存のlocalFilesの正規化絶対パスのセットを作成
		java.util.Set<String> existingPaths = new java.util.HashSet<>();
		for (File f : localFiles) {
			try {
				existingPaths.add(f.getCanonicalPath());
			}
			catch (Exception e) {
				existingPaths.add(f.getAbsolutePath());
			}
		}
		// 該当する保存用フォルダの中だけをスキャン
		for (File subDir : subDirs) {
			scanDirectoryImagesOnly(subDir, localFiles, existingPaths);
		}
	}
	// 指定されたフォルダ配下の画像を全探索してリストへ補填する
	private void scanDirectoryImagesOnly(File dir, List<File> localFiles, java.util.Set<String> existingPaths) {
		int logLevel = Logcat.LOG_LEVEL_WARN;
		if (dir == null || !dir.exists() || !dir.isDirectory()) return;
		File[] files = dir.listFiles();
		if (files == null) return;
		for (File file : files) {
			if (file.isDirectory()) {
				// 保存フォルダ内のサブフォルダは検索しない
			}
			else if (file.isFile()) {
				try {
					File canonicalFile = file.getCanonicalFile();
					String canonicalPath = canonicalFile.getCanonicalPath();
					// すでにリスト内に存在するパス(相対パスの表記表記揺れ含む)ならスキップ
					if (existingPaths.contains(canonicalPath)) {
						continue;
					}
					// 画像サイズの有効性をチェック
					BitmapFactory.Options option = new BitmapFactory.Options();
					option.inJustDecodeBounds = true;
					// ヘッダー情報のみ取得
					BitmapFactory.decodeFile(canonicalPath, option);
					if (option.outWidth > 1 && option.outHeight > 1) {
						Logcat.v(logLevel, "保存フォルダからHTML未記載画像を自動補填: " + canonicalPath);
						localFiles.add(file);
						// 追加したパスも記録
						existingPaths.add(canonicalPath);
					}
				}
				catch (Exception e) {
					// 読み込みエラーは無視
				}
			}
		}
	}

	// 平文テキストのリンク先画像をイメージビューアで開く
	private boolean setImageTextfileMain(String file, String name) {
		int logLevel = Logcat.LOG_LEVEL_WARN;
		String mUriPath = DEF.relativePath(mActivity, mURI, mPath);
		String mFilePath = DEF.relativePath(mActivity, mUriPath, name);
		Logcat.v(logLevel, "mURI=" + mURI + ", mPath=" + mPath + ", mFilePath=" + mFilePath);
		File textFile = new File(mFilePath);
		// 平文テキストファイルから画像パスリストを抽出
		List<String> rawPaths = extractImagePathsFromTextFile(textFile);
		if (rawPaths == null || rawPaths.isEmpty()) {
			Logcat.w(Logcat.LOG_LEVEL_WARN, "テキストファイルから画像パスが抽出できませんでした: " + textFile.getAbsolutePath());
			return false;
		}
		// ローカルストレージに実際に存在する有効な画像ファイルを優先して抽出
		List<File> localFiles = new ArrayList<>();
		File parentDir = textFile.getParentFile();
		for (String rawPath : rawPaths) {
			if (rawPath == null || rawPath.trim().isEmpty()) continue;
			String cleanPath = rawPath.trim();
			// Web用URLはローカル実ファイルチェックからはスキップ
			if (cleanPath.startsWith("http://") || cleanPath.startsWith("https://") || cleanPath.startsWith("//")) {
				continue;
			}
			try {
				cleanPath = java.net.URLDecoder.decode(cleanPath, "UTF-8");
			}
			catch (Exception e) {
			}
			if (cleanPath.startsWith("file://")) {
				cleanPath = cleanPath.substring(7);
			}
			// 拡張子チェック(画像ファイル以外を除外する)
			if (!checklowerExtPathendsWith(cleanPath)) {
				continue;
			}
			File localFile = cleanPath.startsWith("/") ? new File(cleanPath) : new File(parentDir, cleanPath);
			// 画像サイズチェック処理
			if (localFile.exists() && localFile.isFile()) {
				try {
					BitmapFactory.Options option = new BitmapFactory.Options();
					option.inJustDecodeBounds = true;
					BitmapFactory.decodeFile(localFile.getAbsolutePath(), option);
					if (option.outWidth > 1 && option.outHeight > 1) {
						if (!localFiles.contains(localFile)) {
							localFiles.add(localFile);
						}
					}
					else {
						Logcat.v(logLevel, "画像サイズ無効のためスキップ (幅/高さ <= 1px): " + localFile.getAbsolutePath());
					}
				}
				catch (Exception e) {
				}
			}
		}
		// ローカル画像が1つでも存在する場合
		if (!localFiles.isEmpty()) {
			Logcat.v(logLevel, "ローカル画像を検出したため、ローカル優先で処理します(通信なし / 有効画像数: " + localFiles.size() + ")");
			// ファイルをソート
			sort(localFiles);
			// ファイルパスからディレクトリパスを取得
			String path = localFiles.get(0).getAbsolutePath();
			File dirfiles = new File(path);
			String dirPath = dirfiles.getParent();
			// 読みかけのページを取得
			int state = mSharedPreferences.getInt(
				DEF.createUrl(DEF.relativePath(mActivity, dirPath), mServer.getUser(), mServer.getPass()) + "/", 
				DEF.PAGENUMBER_UNREAD
			);
			if (state < 0 || state >= localFiles.size()) state = 0;
			// 読みかけのページからファイル名を取得
			String topname = localFiles.get(state).getName();
			// 読みかけのページからディレクトリパスを取得
			path = localFiles.get(state).getAbsolutePath();
			// 画像サイズチェック処理を有効にする
			ImageManager.setBlank();
			// イメージビューアを起動
			Intent intent = new Intent(FileSelectActivity.this, ImageActivity.class);
			setupCommonPutExtras(intent, dirPath, path, topname);
			startActivityForResult(intent, DEF.REQUEST_IMAGE);
			return true;
		}
		// ローカル画像が0件でWeb(https://)画像のみの場合(バックグラウンド取得)
		Logcat.v(logLevel, "ローカル画像がないため、Web画像のバックグラウンド取得を行います");
		AtomicBoolean result = new AtomicBoolean(false);
		loader = new HybridImageLoader(mActivity);
		// 混在するパス/URLリストをローカルのFileリストに統一して返す
		finalFiles = loader.processMixedPaths(rawPaths, textFile, mFilePath);
		if (finalFiles != null && !finalFiles.isEmpty()) {
			// ファイルをソート
			sort(finalFiles);
			// ファイルパスからディレクトリパスを取得
			String path = finalFiles.get(0).getAbsolutePath();
			File dirfiles = new File(path);
			String dirPath = dirfiles.getParent();
			// 読みかけのページを取得
			int state = mSharedPreferences.getInt(DEF.createUrl(DEF.relativePath(mActivity, dirPath), mServer.getUser(), mServer.getPass()) + "/", DEF.PAGENUMBER_UNREAD);
			if (state < 0 || state >= finalFiles.size()) state = 0;
			// 読みかけのページからファイル名を取得
			String topname = finalFiles.get(state).getName();
			// 読みかけのページからディレクトリパスを取得
			path = finalFiles.get(state).getAbsolutePath();
			// 画像サイズチェック処理を有効にする
			ImageManager.setBlank();
			// イメージビューアを起動
			Intent intent = new Intent(FileSelectActivity.this, ImageActivity.class);
			setupCommonPutExtras(intent, dirPath, path, topname);
			startActivityForResult(intent, DEF.REQUEST_IMAGE);
			result.set(true);
		}
		else {
			Logcat.e(Logcat.LOG_LEVEL_ERROR, "Web画像の取得・ダウンロードに失敗しました");
		}
		Logcat.v(logLevel, "処理結果: " + result.get());
		return result.get();
	}
	// 平文テキストファイルから画像URLおよびローカルファイルパスを抽出するメソッド
	public List<String> extractImagePathsFromTextFile(File textFile) {
		int logLevel = Logcat.LOG_LEVEL_WARN;
		List<String> rawPaths = new ArrayList<>();
		if (textFile == null || !textFile.exists()) {
			Logcat.e(Logcat.LOG_LEVEL_ERROR, "テキストファイルが存在しません");
			return rawPaths;
		}
		try {
			// テキストファイルを文字列として読み込み
			String textContent = readTextFileToString(textFile);
			Logcat.v(logLevel, "テキスト文字数: " + textContent.length());
			// Web上の絶対・相対URLパターン
			Pattern webImgPattern = Pattern.compile(
				"(?:https?:)?//[^\"'\\s<>]+",
				Pattern.CASE_INSENSITIVE
			);
			Matcher webMatcher = webImgPattern.matcher(textContent);
			while (webMatcher.find()) {
				addPathIfValid(rawPaths, webMatcher.group(0));
			}
			// ローカル絶対パス・相対パスパターン
			Pattern localImgPattern = Pattern.compile(
				"(?:file://|[a-zA-Z]:[\\\\/]|/|[\\w\\.-]+[\\\\/])?[^\"'\\s<>]+\\.(?:jpg|jpeg|png|webp|gif|avif|bmp)(?:\\?[^\"'\\s<>]*)?", 
				Pattern.CASE_INSENSITIVE
			);
			Matcher localMatcher = localImgPattern.matcher(textContent);
			while (localMatcher.find()) {
				addPathIfValid(rawPaths, localMatcher.group(0));
			}
		}
		catch (Exception e) {
			Logcat.e(Logcat.LOG_LEVEL_ERROR, "テキストファイルの読み込み・パース中に例外が発生しました", e);
		}
		Logcat.v(logLevel, "抽出された rawPaths: " + rawPaths);
		return rawPaths;
	}
	// ヘルパー: テキストファイルをUTF-8で読込む
	private String readTextFileToString(File file) throws IOException {
		StringBuilder sb = new StringBuilder();
		try (BufferedReader br = new BufferedReader(new InputStreamReader(new FileInputStream(file), "UTF-8"))) {
			String line;
			while ((line = br.readLine()) != null) {
				sb.append(line).append("\n");
			}
		}
		return sb.toString();
	}
	public static List<File> getfinalFiles() {
		return finalFiles;
	}

	// 拡張子チェック(画像ファイル以外を除外する)
	private boolean checklowerExtPathendsWith(String cleanPath) {
		String checkPathForExt = cleanPath;
		int queryIndex = checkPathForExt.indexOf('?');
		if (queryIndex != -1) checkPathForExt = checkPathForExt.substring(0, queryIndex);
		int fragmentIndex = checkPathForExt.indexOf('#');
		if (fragmentIndex != -1) checkPathForExt = checkPathForExt.substring(0, fragmentIndex);
		String lowerExtPath = checkPathForExt.toLowerCase();
		boolean isImageExtension = lowerExtPath.endsWith(".jpg") || lowerExtPath.endsWith(".jpeg") || lowerExtPath.endsWith(".png") || lowerExtPath.endsWith(".webp") || lowerExtPath.endsWith(".gif") || lowerExtPath.endsWith(".avif") || lowerExtPath.endsWith(".bmp");
		return isImageExtension;
	}
	// コード重複を避けるためのヘルパーメソッド
	private void setupCommonPutExtras(Intent intent, String dirPath, String path, String topname) {
		intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
		intent.putExtra("Server", mServer.getSelect());
		intent.putExtra("Uri", dirPath);
		intent.putExtra("Path", path);
		intent.putExtra("User", mServer.getUser());
		intent.putExtra("Pass", mServer.getPass());
		intent.putExtra("File", "");
		intent.putExtra("Image", topname);
		intent.putExtra("Lastpath", mPath);
	}
	// 画像ファイルをダウンロード
	public class HybridImageLoader {
		int logLevel = Logcat.LOG_LEVEL_WARN;
		private final Context context;
		// キャッシュファイルから元のWeb URLを逆引きするためのマップ
		private final Map<File, String> cacheToUrlMap = new HashMap<>();
		public HybridImageLoader(Context context) {
			this.context = context;
		}
		// 混在するパス/URLリストをローカルのFileリストに統一して返す
		public List<File> processMixedPaths(List<String> rawPaths, File htmlFile, String baseUrl) {
			Logcat.v(logLevel, "processMixedPaths start.");
			List<File> finalFileList = new ArrayList<>();
			// 新しい処理の開始時にマップをクリア
			cacheToUrlMap.clear();
			if (rawPaths == null || rawPaths.isEmpty()) {
				return finalFileList;
			}
			// ファイル名をMD5のハッシュ値へ変換
			String mCacheDirName = DEF.makeCode(baseUrl, 0, 0);
			File cacheDir = new File(context.getCacheDir(), mCacheDirName);
			if (!cacheDir.exists()) {
				cacheDir.mkdirs();
			}
			File parentDir = (htmlFile != null) ? htmlFile.getParentFile() : null;
			Logcat.v(logLevel, "rawPaths=" + rawPaths);
			// リスト全体のハッシュ(Prefix)を算出
			String currentListHash = generateListHash(rawPaths);
			// 古いリストハッシュのファイルを自動削除
			cleanOldCacheFiles(cacheDir, currentListHash);
			rawPathsLength = rawPaths.size();
			int count = 0;
			for (String rawPath : rawPaths) {
				if (mHtmlFileDownloadSkip) {
					mHtmlFileDownloadSkip = false;
					// 中断
					finalFileList = null;
					break;
				}
				// プログレスバーを更新
				rawPathsCount = count;
				rawPathsCountTotal = (int)((float)(rawPathsCount * 100) / (float)rawPathsLength);
				// 現在のダウンロード順インデックス
				int orderIndex = count;
				count++;
				if (rawPath == null || rawPath.trim().isEmpty()) continue;
				String decodedPath = rawPath;
				try {
					decodedPath = java.net.URLDecoder.decode(rawPath, "UTF-8");
				}
				catch (Exception e) {
					// デコード失敗時はそのまま利用
				}
				// file:// スキーム除去
				if (decodedPath.startsWith("file://")) {
					decodedPath = decodedPath.substring(7);
				}
				// 先頭の "./" または "." の表記表記ゆれを正規化(除去)
				String path = decodedPath;
				if (path.startsWith("./")) {
					path = path.substring(2);
				}
				else if (path.startsWith(".")) {
					path = path.substring(1);
				}
				// ローカルストレージ上のファイルを最優先で確認
				File localFile = null;
				if (path.startsWith("/")) {
					// 絶対パス
					localFile = new File(path);
				}
				else if (parentDir != null && !path.startsWith("http://") && !path.startsWith("https://") && !path.startsWith("//")) {
					// 相対パス
					localFile = new File(parentDir, path);
					// もし見つからず、元の rawPath に ./ が含まれていた場合のセーフティチェック
					if (!localFile.exists()) {
						File altFile = new File(parentDir, decodedPath);
						if (altFile.exists()) {
							localFile = altFile;
						}
					}
				}
				// ローカルにファイルが存在する場合はハッシュ化せず元のファイルをそのまま採用
				if (localFile != null && localFile.exists()) {
					// 画像の縦と横のサイズを得る
					// 念のためtry～catchで囲む
					try {
						BitmapFactory.Options option = new BitmapFactory.Options();
						option.inJustDecodeBounds = true;
						BitmapFactory.decodeFile(localFile.getAbsolutePath(), option);
						if (option.outWidth > 1 && option.outHeight > 1) {
							if (!finalFileList.contains(localFile)) {
								Logcat.v(logLevel, "ローカルストレージのファイルをそのまま使用: " + localFile.getAbsolutePath());
								finalFileList.add(localFile);
							}
						}
					}
					catch (Exception e) {
					}
					// ローカルで処理完了したため次のパスへ
					continue;
				}
				// Web上の絶対URLの場合
				if (path.startsWith("http://") || path.startsWith("https://") || path.startsWith("//")) {
					if (path.startsWith("//")) {
						path = "https:" + path;
					}
					// URLを正規化してインデックスを割り当て
					String normalizedUrl = normalizeUrl(path);
					String cacheFileName = generateCacheFileName(currentListHash, orderIndex, normalizedUrl);
					File cachedFile = new File(cacheDir, cacheFileName);
					if (mBackgroundDownloadImageFile || cachedFile.exists() && cachedFile.length() > 0) {
						Logcat.v(logLevel, "キャッシュから読み込み: " + path);
						// マップにキャッシュファイルと元のURLを紐付けて保存
						cacheToUrlMap.put(cachedFile, path);
						if (!finalFileList.contains(cachedFile)) {
							finalFileList.add(cachedFile);
						}
					}
					else {
						Logcat.v(logLevel, "Webから新規ダウンロード: " + path);
						File downloadedFile = downloadWebImageToDestination(path, cachedFile);
						if (downloadedFile != null && downloadedFile.exists()) {
							if (!finalFileList.contains(downloadedFile)) {
								finalFileList.add(downloadedFile);
							}
						}
					}
				} 
				// ローカルに存在せずbaseUrlが指定されている場合のフォールバック
				else if (baseUrl != null && !baseUrl.isEmpty()) {
					try {
						// baseUrl がローカルの絶対パスの場合、file:// を補う
						String formattedBaseUrl = baseUrl;
						if (formattedBaseUrl.startsWith("/")) {
							formattedBaseUrl = "file://" + formattedBaseUrl;
						}

						URL base = new URL(formattedBaseUrl);
						URL absoluteWebUrl = new URL(base, path);
						String absolutePathStr = absoluteWebUrl.toString();
						// file://スキームで合成された(ローカルファイル)場合の処理
						if (absolutePathStr.startsWith("file://")) {
							String localFilePath = absolutePathStr.substring(7);
							// URLエンコードされている場合のデコード処理
							try {
								localFilePath = java.net.URLDecoder.decode(localFilePath, "UTF-8");
							}
							catch (Exception e) {
							}
							File fallbackLocalFile = new File(localFilePath);
							if (fallbackLocalFile.exists() && fallbackLocalFile.length() > 0) {
								if (!finalFileList.contains(fallbackLocalFile)) {
									Logcat.v(logLevel, "相対パスからローカルファイルを発見: " + fallbackLocalFile.getAbsolutePath());
									finalFileList.add(fallbackLocalFile);
								}
							}
							else {
								Logcat.w(logLevel, "ローカルファイルが見つかりません: " + localFilePath);
							}
							// Webダウンロード処理へ行かずに次へ
							continue;
						}
						// http:// や https:// のWeb URLの場合のみダウンロード処理へ
						String normalizedUrl = normalizeUrl(absolutePathStr);
						String cacheFileName = generateCacheFileName(currentListHash, orderIndex, normalizedUrl);
						File cachedFile = new File(cacheDir, cacheFileName);

						if (mBackgroundDownloadImageFile || cachedFile.exists() && cachedFile.length() > 0) {
							cacheToUrlMap.put(cachedFile, absolutePathStr);
							if (!finalFileList.contains(cachedFile)) {
								finalFileList.add(cachedFile);
							}
						}
						else {
							File downloadedFile = downloadWebImageToDestination(absolutePathStr, cachedFile);
							if (downloadedFile != null && downloadedFile.exists()) {
								if (!finalFileList.contains(downloadedFile)) {
									finalFileList.add(downloadedFile);
								}
							}
						}
					}
					catch (Exception e) {
						Logcat.e(Logcat.LOG_LEVEL_ERROR, "Web URLの合成に失敗: " + path, e);
					}
				}
			}
			// プログレスバーを更新
			rawPathsCount = count;
			rawPathsCountTotal = (int)((float)(rawPathsCount * 100) / (float)rawPathsLength);
			return finalFileList;
		}
		// ビューア側から呼び出し：ファイルが存在しなければ、マップから元URLを逆引きして自動ダウンロードする
		public File getOrDownloadImage(File targetFile) {
			if (targetFile != null && targetFile.exists() && targetFile.length() > 0) {
				// 既に存在する場合はそのまま返す
				return targetFile;
			}
			// マップから元のURLを逆引き
			String originalUrl = cacheToUrlMap.get(targetFile);
			if (originalUrl != null && !originalUrl.isEmpty()) {
				Logcat.v(logLevel, "オンデマンドダウンロード実行: " + originalUrl);
				return downloadWebImageToDestination(originalUrl, targetFile);
			}
			return targetFile;
		}
		// 指定された保存先ファイルへWeb画像をダウンロードする
		public File downloadWebImageToDestination(String urlStr, File destFile) {
			HttpURLConnection conn = null;
			try {
				String currentUrl = urlStr;
				for (int redirectCount = 0; redirectCount < 5; redirectCount++) {
					URL url = new URL(currentUrl);
					conn = (HttpURLConnection) url.openConnection();
					conn.setConnectTimeout(8000);
					conn.setReadTimeout(8000);
					conn.setInstanceFollowRedirects(true);
					// WebView側のPC版のUser-Agentを設定する
					conn.setRequestProperty("User-Agent", "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/120.0.0.0 Safari/537.36");
					int responseCode = conn.getResponseCode();
					// リダイレクト追跡
					if (responseCode == HttpURLConnection.HTTP_MOVED_TEMP || responseCode == HttpURLConnection.HTTP_MOVED_PERM || responseCode == 307) {
						String location = conn.getHeaderField("Location");
						if (location != null && !location.isEmpty()) {
							currentUrl = location;
							conn.disconnect();
							continue;
						}
					}
					if (responseCode == HttpURLConnection.HTTP_OK) {
						try (InputStream in = conn.getInputStream();
							 FileOutputStream out = new FileOutputStream(destFile)) {
							byte[] buffer = new byte[8192];
							int bytesRead;
							while ((bytesRead = in.read(buffer)) != -1) {
								out.write(buffer, 0, bytesRead);
							}
						}
						return destFile;
					}
					else {
						// 該当なしの場合はレスポンス表示用のプレースホルダーBitmapを生成してアプリのキャッシュ領域にPNGファイルとして保存
						return saveErrorImageFile(mActivity, 400, 300, responseCode, conn.getResponseMessage());
					}
				}
			}
			catch (Exception e) {
				Logcat.e(Logcat.LOG_LEVEL_ERROR, "ダウンロード例外: " + urlStr, e);
			}
			finally {
				if (conn != null) {
					conn.disconnect();
				}
			}
			return null;
		}
		// Bitmapを生成してアプリのキャッシュ領域にPNGファイルとして保存
		public static File saveErrorImageFile(Context context, int width, int height, int responseCode, String responseMessage) {
			// Bitmapを生成
			Bitmap bitmap = createErrorBitmap(width, height, responseCode, responseMessage);
			// 保存先のファイルパスを設定
			File file = new File(context.getCacheDir(), "error_" + responseCode + ".png");
			try (FileOutputStream out = new FileOutputStream(file)) {
				// PNG形式で圧縮して書き出し(品質100%)
				bitmap.compress(Bitmap.CompressFormat.PNG, 100, out);
				out.flush();
				// 保存されたファイルオブジェクトを返す
				return file;
			}
			catch (IOException e) {
				e.printStackTrace();
				return null;
			}
		}
		// レスポンス表示用のプレースホルダーBitmapを生成
		private static Bitmap createErrorBitmap(int width, int height, int responseCode, String responseMessage) {
			// 空のBitmapオブジェクトを作成
			Bitmap bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888);
			Canvas canvas = new Canvas(bitmap);
			// テキスト描画用のPaintを設定
			Paint paint = new Paint();
			// アンチエイリアスを有効化
			paint.setAntiAlias(true);
			// 中央揃え
			paint.setTextAlign(Paint.Align.CENTER);
			// 背景の描画
			canvas.drawColor(Color.LTGRAY);
			// 文字色: 濃いグレー
			paint.setColor(Color.DKGRAY);
			// 自動取得したメッセージを合成
			String text = responseCode + (responseMessage != null && !responseMessage.isEmpty() ? " " + responseMessage : "");
			// 文字サイズの自動調整処理
			float textSize = Math.min(width, height) * 0.2f;
			// 横幅の85%以内に収める制限
			float maxTextWidth = width * 0.85f;
			paint.setTextSize(textSize);
			// 文字幅が制限値を超えている間少しずつサイズを小さくする
			while (paint.measureText(text) > maxTextWidth && textSize > 10f) {
				textSize -= 2f;
				paint.setTextSize(textSize);
			}
			// 中央描画用の計算
			float x = width / 2f;
			float y = (height / 2f) - ((paint.descent() + paint.ascent()) / 2f);
			canvas.drawText(text, x, y, paint);
			return bitmap;
		}
		// URLの表記ゆれを解消・統一する関数
		private String normalizeUrl(String url) {
			if (url == null) return "";
			String normalized = url.trim();
			try {
				normalized = java.net.URLDecoder.decode(normalized, "UTF-8");
			}
			catch (Exception e) {
			}
			if (normalized.startsWith("http://")) {
				normalized = "https://" + normalized.substring(7);
			}
			else if (normalized.startsWith("//")) {
				normalized = "https:" + normalized;
			}
			return normalized;
		}
		// 現在のリストハッシュ(Prefix)以外の古いファイルをクリーンアップする処理
		private void cleanOldCacheFiles(File cacheDir, String currentListHash) {
			try {
				File[] files = cacheDir.listFiles();
				if (files == null) return;
				for (File file : files) {
					if (file.isFile()) {
						String name = file.getName();
						// 先頭のPrefixが現在のリストハッシュと異なる場合は削除
						if (!name.startsWith(currentListHash + "_")) {
							boolean deleted = file.delete();
							if (deleted) {
								Logcat.v(logLevel, "古いキャッシュを削除しました: " + name);
							}
						}
					}
				}
			}
			catch (Exception e) {
				Logcat.e(Logcat.LOG_LEVEL_ERROR, "キャッシュクリーンアップ中にエラーが発生しました", e);
			}
		}
		// 全体のURLリストから一意な短縮Hashを生成する関数
		private String generateListHash(List<String> rawPaths) {
			if (rawPaths == null || rawPaths.isEmpty()) return "00000000";
			StringBuilder sb = new StringBuilder();
			for (String p : rawPaths) {
				sb.append(p).append(";");
			}
			return getMd5Short(sb.toString());
		}
		// URLからキャッシュファイル名を生成する(MD5ハッシュを利用)
		private String generateCacheFileName(String listHash, int orderIndex, String normalizedUrl) {
			String urlHash = getMd5Short(normalizedUrl);
			return String.format(Locale.US, "%s_%05d_%s.jpg", listHash, orderIndex, urlHash);
		}
		// MD5の先頭8桁を取得する共通ヘルパー
		private String getMd5Short(String input) {
			try {
				MessageDigest digest = MessageDigest.getInstance("MD5");
				digest.update(input.getBytes("UTF-8"));
				byte[] messageDigest = digest.digest();
				StringBuilder hexString = new StringBuilder();
				for (byte b : messageDigest) {
					String hex = Integer.toHexString(0xFF & b);
					if (hex.length() == 1) hexString.append('0');
					hexString.append(hex);
				}
				return hexString.toString().substring(0, 8);
			}
			catch (Exception e) {
				return String.valueOf(Math.abs(input.hashCode()));
			}
		}
	}
	// ソート実行
	public void sort(List<File> list) {
		int filesort = SetImageActivity.getFileSort(mSharedPreferences);
		if (filesort != FILESORT_NONE) {
			Collections.sort(list, new ZipComparator());
		}
	}

	// ソート用比較関数
	public class ZipComparator implements Comparator<File> {
		public int compare(File file1, File file2) {
			int result;
			int filesort = SetImageActivity.getFileSort(mSharedPreferences);
			result = DEF.compareFileName(file1.getName(), file2.getName(), DEF.SORT_BY_FILE_TYPE);
			if (filesort == FILESORT_NAME_DOWN) {
				result *= -1;
			}
			return result;
		}
	}

	private void setDrawEnable() {
		if (mListScreenView != null) {
			mListScreenView.setDrawEnable(false);
		}
		if (mThumbnailLoader != null) {
			mThumbnailLoader.breakThread();
			mThumbnailLoader = null;
		}
		// Message msg = mHandler.obtainMessage(DEF.HMSG_DRAWENABLE);
		// mHandler.sendMessage(msg);
	}

	private void setCustomDialog() {
		mIsViewerLaunched = false;
		Resources res = mActivity.getResources();
		mNoneViewProgressDialog = new CustomNoneProgressDialog(res.getString(R.string.launchviewer), res.getString(R.string.startingviewer), mHandler);
		// ダイアログを表示するためのRunnableを定義
		mShowDialogRunnable = () -> {
			// まだビューアが起動していなくて、かつアクティビティが破棄されていない場合のみ表示
			if (!mIsViewerLaunched && !mActivity.isFinishing() && !mActivity.isDestroyed()) {
				try {
					mNoneViewProgressDialog.show(supportFragmentManager, TAG);
				}
				catch (Exception e) {
					// 万が一のFragmentTransaction関連のエラー対策
					e.printStackTrace();
				}
			}
		};
		// 500ミリ秒遅延させて予約を入れる
		mainHandler.postDelayed(mShowDialogRunnable, 500);
	}

	// Bitmap読込のスレッドからの通知取得
	public boolean handleMessage(Message msg) {
		int logLevel = Logcat.LOG_LEVEL_WARN;
		Logcat.d(logLevel, "what=" + msg.what);

		if (DEF.ToastMessage(mActivity, msg)) {
			// HMSG_TOASTならトーストを表示して終了
			return true;
		}

		switch (msg.what) {
			//case DEF.HMSG_DRAWENABLE: {
			//	// 描画再開
			//	mListScreenView.setDrawEnable(true);
			//	break;
			//}
			case DEF.HMSG_RECENT_RELEASE: {
				// GitHubに新しいバージョンがリリースされていればダイアログを表示する
				mInformation.showRecentRelease();
				return true;
			}
			case DEF.HMSG_APP_DOWNLOADS: {
				// アプリのダウンロード数が取得されていればダイアログを表示する
				mInformation.setDownloadsMessage();
				return true;
			}
			case DEF.HMSG_ERROR: {
				// 読込中の表示
				// Toast.makeText(this, (String) msg.obj,
				// Toast.LENGTH_SHORT).show();
				return true;
			}
			case DEF.HMSG_WORKSTREAM:
				// ファイルアクセスの表示
				return true;
			case DEF.HMSG_EVERYTHING_RESULT: {
				// Everything検索結果を受信
				@SuppressWarnings("unchecked")
				ArrayList<FileData> everythingResults = (ArrayList<FileData>) msg.obj;
				showEverythingResults(everythingResults);
				return true;
			}
			case DEF.HMSG_BOOKMARKSYNC_RESULT: {
				// 栞同期結果を受信(arg1=サーバー番号、objはそのサーバーの最新栞一覧)。
				// サーバーを正として、当該サーバー分のローカル栞を置き換える。
				int syncServer = msg.arg1;
				@SuppressWarnings("unchecked")
				ArrayList<RecordItem> pulled = (ArrayList<RecordItem>) msg.obj;
				ArrayList<RecordItem> current = mListScreenView.getList(RecordList.TYPE_BOOKMARK);
				if (current != null && pulled != null) {
					for (int i = current.size() - 1; i >= 0; i--) {
						if (current.get(i).getServer() == syncServer) {
							current.remove(i);
						}
					}
					for (RecordItem data : pulled) {
						data.setServerName(mServer.getName(data.getServer()));
					}
					current.addAll(pulled);
					RecordList.update(current, RecordList.TYPE_BOOKMARK);
					mListScreenView.setRecordList(mListScreenView.mFavoListArea, current);
					mListScreenView.notifyUpdate(RecordList.TYPE_BOOKMARK);
				}
				return true;
			}
			case DEF.HMSG_HISTORYSYNC_RESULT: {
				// 履歴同期結果を受信(arg1=サーバー番号、objはそのサーバーの最新履歴一覧)。
				// 栞タブと違い「全消し→置き換え」ではなくマージする。履歴同期はこの変更で新規に
				// 追加した機能で、サーバー側にまだ何も無い状態から始まるため、栞と同じ全置き換え
				// 方式だと初回同期時にローカルの既存履歴を丸ごと消してしまう。サーバー上の項目は
				// 上書きし、サーバーに無いローカル項目はそのまま残しつつサーバーへ補完pushする。
				int syncServer = msg.arg1;
				@SuppressWarnings("unchecked")
				ArrayList<RecordItem> pulled = (ArrayList<RecordItem>) msg.obj;
				ArrayList<RecordItem> current = mListScreenView.getList(RecordList.TYPE_HISTORY);
				if (current != null && pulled != null) {
					String syncHost = new ServerSelect(mSharedPreferences, mActivity).getHost(syncServer);
					for (RecordItem data : pulled) {
						// 閲覧履歴を残さないフォルダの本は、他の端末の履歴でも取り込まない
						if (NoHistoryFolders.isExcluded(mSharedPreferences, syncHost, data)) {
							continue;
						}
						data.setServerName(mServer.getName(data.getServer()));
						int idx = current.indexOf(data);
						if (idx >= 0) {
							current.set(idx, data);
						}
						else {
							current.add(data);
						}
					}
					for (RecordItem localItem : current) {
						if (localItem.getServer() != syncServer) {
							continue;
						}
						if (!pulled.contains(localItem) && !NoHistoryFolders.isExcluded(mSharedPreferences, syncHost, localItem)) {
							// サーバーにまだ無いローカル項目を補完push
							HistorySyncClient.pushUpsert(mActivity, localItem, syncHost, mSharedPreferences);
						}
					}
					RecordList.update(current, RecordList.TYPE_HISTORY);
					mListScreenView.setRecordList(mListScreenView.mHistListArea, current);
					mListScreenView.notifyUpdate(RecordList.TYPE_HISTORY);
				}
				return true;
			}
			case DEF.HMSG_LIBRARY_RESULT: {
				// 書庫管理: EverythingX /list の取得結果を受信し、ローカルキャッシュへマージする。
				// 既存キャッシュの内容は消さない(LibraryCache.merge()参照)。
				@SuppressWarnings("unchecked")
				ArrayList<LibraryEntry> fetched = (ArrayList<LibraryEntry>) msg.obj;
				Logcat.w(Logcat.LOG_LEVEL_WARN, "書庫管理: HMSG_LIBRARY_RESULT受信. fetched=" + (fetched != null ? fetched.size() : 0) + "件");
				int added = LibraryCache.merge(fetched);
				Toast.makeText(mActivity, String.format(getResources().getString(R.string.librarySyncDone), added), Toast.LENGTH_SHORT).show();
				if (mListScreenView.getListType() == RecordList.TYPE_LIBRARY) {
					refreshLibraryList();
				}
				return true;
			}
			case DEF.HMSG_LIBRARYSYNC_RESULT: {
				// 書庫管理: bookmark-sync-server /library の全件取得結果を受信し、
				// ローカルキャッシュを丸ごと置き換える(サーバー側が既に最新の完全なカタログのため、
				// マージではなく置き換えでリネーム/削除も反映する)。
				@SuppressWarnings("unchecked")
				ArrayList<LibraryEntry> fetched = (ArrayList<LibraryEntry>) msg.obj;
				Logcat.w(Logcat.LOG_LEVEL_WARN, "書庫管理: HMSG_LIBRARYSYNC_RESULT受信. fetched=" + (fetched != null ? fetched.size() : 0) + "件");
				if (fetched == null || fetched.isEmpty()) {
					Toast.makeText(mActivity, getResources().getString(R.string.libraryMenuImportError), Toast.LENGTH_LONG).show();
					return true;
				}
				LibraryCache.clearAll();
				int added = LibraryCache.merge(fetched);
				mLibraryVirtualFileList = null;
				// カタログが置き換わるため、ドリルダウン前の作品一覧のスクロール位置は無効にする
				mLibraryListSavedRow = 0;
				mLibraryListSavedPos = 0;
				Toast.makeText(mActivity, String.format(getResources().getString(R.string.librarySyncDone), added), Toast.LENGTH_SHORT).show();
				if (mListScreenView.getListType() == RecordList.TYPE_LIBRARY) {
					refreshLibraryList();
					// 更新後は最新順の先頭が見えるよう、スクロール位置を明示的に先頭へ戻す
					mListScreenView.mLibraryListArea.setTopIndex(0, 0);
				}
				// 続けて既読位置も取り直す(既読位置は置き換えた後の一覧の巻に当てはめるため、この後で取る)
				updateLibraryReadPositionFromServer(true);
				return true;
			}
			case DEF.HMSG_LIBRARY_READPOSITION_PULL_RESULT: {
				// 書庫管理タブ向け: サーバー上の既読位置一覧を、現在キャッシュされている全巻の
				// 解決済みパス(サーバー/フォルダ/ファイル名)にマッチさせてローカルへ反映する。
				// 通常のファイル一覧と違い「現在のフォルダ」が無いため、キャッシュ全件が対象。
				@SuppressWarnings("unchecked")
				ArrayList<ReadPositionSyncClient.Position> libPositions = (ArrayList<ReadPositionSyncClient.Position>) msg.obj;
				int libUpdated = 0;
				if (libPositions != null && !libPositions.isEmpty()) {
					HashMap<String, ReadPositionSyncClient.Position> byPathFile = new HashMap<String, ReadPositionSyncClient.Position>();
					for (ReadPositionSyncClient.Position p : libPositions) {
						if (p.path != null && p.file != null) {
							byPathFile.put(p.path + "\u0000" + p.file, p);
						}
					}
					ArrayList<LibraryServerRoot> libRoots = buildLibraryServerRoots();
					ServerSelect libServers = new ServerSelect(mSharedPreferences, this);
					Editor libEd = mSharedPreferences.edit();
					for (LibraryEntry e : LibraryCache.getEntries()) {
						LibraryResolvedFile resolved = resolveLibraryFileLocation(e, libRoots, false);
						if (resolved == null) {
							continue;
						}
						ReadPositionSyncClient.Position match = byPathFile.get(resolved.dirPath + "\u0000" + DEF.stripArchiveExt(resolved.fileName));
						if (match == null) {
							continue;
						}
						String rootUri = libServers.getURI(resolved.server);
						String libUser = libServers.getUser(resolved.server);
						String libPass = libServers.getPass(resolved.server);
						String fileUri = DEF.relativePath(mActivity, rootUri, resolved.dirPath, resolved.fileName);
						String key = DEF.createUrl(fileUri, libUser, libPass);
						libEd.putInt(key, match.page);
						libEd.putInt(key + "#maxpage", match.maxpage);
						// #dateは「ページ数を数えたときのファイルの更新日時」。サーバーの同期日時を書くと、
						// 一覧の読み込みで本が変わったとみなされ、SMBで開き直してページ数を数え直してしまう。
						libEd.putInt(key + "#date", (int) e.getDateModified());
						libUpdated++;
					}
					libEd.apply();
				}
				// 返事はホストごとに届くので、すべてそろってから一覧の更新と通知を1回だけ行う
				if (libPositions == null) {
					mLibraryReadPosFailed++;
				}
				mLibraryReadPosUpdated += libUpdated;
				if (mLibraryReadPosPending > 0) {
					mLibraryReadPosPending--;
				}
				if (mLibraryReadPosPending > 0) {
					return true;
				}
				Logcat.w(Logcat.LOG_LEVEL_WARN, "書庫管理: 既読位置の更新が終わりました. 更新=" + mLibraryReadPosUpdated + ", 取得できなかったホスト=" + mLibraryReadPosFailed);
				if (mLibraryReadPosUpdated > 0 && mListScreenView.getListType() == RecordList.TYPE_LIBRARY) {
					refreshLibraryList();
				}
				Toast.makeText(mActivity, getResources().getString(R.string.readPositionSyncDone, mLibraryReadPosUpdated), Toast.LENGTH_SHORT).show();
				return true;
			}
			case DEF.HMSG_READPOSITION_PULL_RESULT: {
				// サーバー上の既読位置一覧を受信し、現在の一覧に表示されているファイルにマッチする分だけ
				// ローカルキャッシュ(既読/未読表示に使われるSharedPreferences)を上書きする。
				@SuppressWarnings("unchecked")
				ArrayList<ReadPositionSyncClient.Position> positions = (ArrayList<ReadPositionSyncClient.Position>) msg.obj;
				if (positions == null) {
					// サーバーから取得できなかった(これまでどおり何も知らせない)
					return true;
				}
				int updated = 0;
				if (positions != null && !positions.isEmpty()) {
					ArrayList<FileData> files = mFileList.getFileList();
					String user = mServer.getUser();
					String pass = mServer.getPass();
					Editor ed = mSharedPreferences.edit();
					if (files != null) {
						for (FileData file : files) {
							if (file.getType() == FileData.FILETYPE_DIR || file.getType() == FileData.FILETYPE_PARENT) {
								continue;
							}
							String fileNoExt = DEF.stripArchiveExt(file.getName());
							for (ReadPositionSyncClient.Position position : positions) {
								if (position.path != null && position.path.equals(mPath) && position.file != null && position.file.equals(fileNoExt)) {
									String key = DEF.createUrl(DEF.relativePath(mActivity, mURI, mPath, file.getName()), user, pass);
									ed.putInt(key, position.page);
									ed.putInt(key + "#maxpage", position.maxpage);
									// #dateにはサーバーの同期日時ではなく、ファイルの更新日時を書く
									// (違う値だと、一覧の読み込みでこの本をSMBで開き直してしまう)
									ed.putInt(key + "#date", (int) (file.getDate() / 1000));
									if (file.getType() == FileData.FILETYPE_EPUB) {
										// TextActivity(旧EPUBビューア)はcontainer.xmlを連結したキーを使う。
										// EPUBの総ページ数は端末ごとのフォント・余白設定で変わるため、
										// サーバーの絶対ページ番号(position.page/maxpage)をそのまま書くと
										// この端末の実際の総ページ数と食い違う。この端末で既にその本を
										// 開いたことがあり総ページ数が分かっている場合のみ、進捗率(pagerate)を
										// この端末のmaxpageに掛け直して反映する。分からない場合は書き込まず、
										// 次回開いた時のTextActivity側の復元処理に任せる。
										String textKey = key + "META-INF/container.xml";
										int localMaxpage = mSharedPreferences.getInt(textKey + "#maxpage", DEF.PAGENUMBER_NONE);
										if (localMaxpage > 0 && position.pagerate >= 0) {
											int convertedPage = (int) Math.round(position.pagerate * localMaxpage);
											if (convertedPage < 0) convertedPage = 0;
											if (convertedPage > localMaxpage) convertedPage = localMaxpage;
											ed.putInt(textKey, convertedPage);
											ed.putInt(textKey + "#date", (int) (file.getDate() / 1000));
										}
									}
									updated++;
									break;
								}
							}
						}
					}
					ed.apply();
				}
				if (updated > 0) {
					mFileList.FlushFileList();
					loadListView();
				}
				Toast.makeText(mActivity, getResources().getString(R.string.readPositionSyncDone, updated), Toast.LENGTH_SHORT).show();
				return true;
			}
			case DEF.HMSG_LOADFILELIST: {
				loadListViewAfter();
				return true;
			}
			case DEF.HMSG_SET_LISTVIEW_INDEX: {
				loadThumbnail(false);
				return true;
			}
			case DEF.HMSG_THUMBNAIL:
				// Bitmapの通知
				String name = (String) msg.obj;
				int bmIndex = msg.arg1;
				if (bmIndex < 0 && mSkipGetThumbnail) {
					// サムネイルの読み込みに失敗
					// イメージ取得をスキップさせるためにマーキングする
					String path = DEF.createUrl(DEF.relativePath(mActivity, mURI, mPath, name), mServer.getUser(), mServer.getPass());
					Editor ed = mSharedPreferences.edit();
					ed.putInt(path + "#noimage", 1);
					ed.apply();
				}
				//Logcat.i(logLevel, "HMSG_THUMBNAIL: bmIndex=" + bmIndex + ", name=" + name);
				if (name != null) {
					ArrayList<FileData> files = mFileList.getFileList();
					if (files != null) {
						for (int i = 0; i < files.size(); i++) {
							if (name.equals(files.get(i).getName())) {
								// リストの更新
								mListScreenView.mFileListArea.update(false);
								return true;
							}
						}
					}
				}
				return true;
			case DEF.HMSG_PROGRESS_CANCEL:
				// 周りをタッチしてダイアログをキャンセルさせた場合
				// 処理中断
				if (mMultiThread2 != null) {
					mMultiThread2.interrupt();
					// ファイルリストの更新を中断させる
					mUpdateListViewSkip = true;
					// ファイルリストの更新の完了のフラグをクリア
					threadstartcheck = false;
					// スレッド実行の項目の値をクリアして処理を中断させる
					mNowItem = -1;
					// メイン画面で表示させるためハンドラを得る
					mainHandler = new Handler(Looper.getMainLooper());
					// メイン画面で表示
					mainHandler.post(() -> {
						// 中断をトースト表示させる
						Toast.makeText(this, R.string.cancelupdatefilelist, Toast.LENGTH_SHORT).show();
					});
				}
				
				if (mMultiThread8 != null) {
					mMultiThread8.interrupt();
					mHtmlFileDownloadSkip = true;
					threadstartcheck4 = false;
					// メイン画面で表示させるためハンドラを得る
					mainHandler = new Handler(Looper.getMainLooper());
					// メイン画面で表示
					mainHandler.post(() -> {
						// 中断をトースト表示させる
						Toast.makeText(this, R.string.Cancel, Toast.LENGTH_SHORT).show();
					});
				}
				
				return true;
		}
		return false;
	}

	public void loadThumbnail(boolean reload) {
		int logLevel = Logcat.LOG_LEVEL_WARN;
		Logcat.d(logLevel, "開始します. reload=" + reload, true);
		if (!mThumbnail) {
			releaseThumbnail();
			return;
		}
		// releaseThumbnail();
		if (mThumbnailLoader != null) {
			// 既存のスレッドを停止
			mThumbnailLoader.breakThread();
			mThumbnailLoader = null;
		}

		mThumbID = System.currentTimeMillis();
		String user = mServer.getUser();
		String pass = mServer.getPass();
		int filesort = SetImageActivity.getFileSort(mSharedPreferences);
		mThumbnailLoader = new FileThumbnailLoader(this, mServer, mURI, mPath, user, pass, mHandler, mThumbID, mFileList.getFileList(), mThumbSizeW, mThumbSizeH, mThumbNum, filesort, mHidden, mThumbSort, mThumbCrop, mThumbMargin, mEpubThumb, mSkipGetThumbnail);
		mThumbnailLoader.setDispRange(mFileFirstIndex, mFileLastIndex);

		// 現在時をIDに設定
		mListScreenView.mFileListArea.setThumbnailId(mThumbID);
		return;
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

	// サムネイル画像をメモリから解放
	private void releaseThumbnail() {
		// サムネイル読み込みスレッドを停止
		if (mThumbnailLoader != null) {
			mThumbnailLoader.breakThread();
			mThumbnailLoader.releaseThumbnail();
			mThumbnailLoader = null;
		}
		// ファイルリスト読み込みダイアログの表示スレッドを停止
		FileSelectList.ExitmMultiThread();
		return;
	}

	public FileData searchNextFile(ArrayList<FileData> files, String file, int nextopen) {
		int logLevel = Logcat.LOG_LEVEL_WARN;
		Logcat.d(logLevel, "開始します. file=" + file + ", nextopen=" + nextopen);
		if (files == null || file == null || file.isEmpty()) {
			return null;
		}
		// 検索対象
		FileData searchfd = new FileData(mActivity, file);

		FileData nextfile = null;
		if (nextopen == CloseDialog.CLICK_BOOKMARK || nextopen == CloseDialog.CLICK_HISTORY || nextopen == CloseDialog.CLICK_LASTOPEN) {
			int index = files.indexOf(searchfd);
			if (index >= 0) {
				nextfile = files.get(index);
			}
			return nextfile;
		}

		ArrayList<FileData> sortfiles = new ArrayList<FileData>(files.size());
		if (files == mLibraryVirtualFileList && mLibrarySyncSet) {
			// 書庫管理タブの仮想リストは「作品(最新更新順)→巻(ファイル名順)」で
			// 既に意図した順序に並んでいるため、通常のフォルダ内ファイル名ソートや
			// 「リスト表示に従う」設定を適用せずそのままの順序を使う。
			for (FileData fd : files) {
				int type = fd.getType();
				switch (type) {
					case FileData.FILETYPE_DIR: // ディレクトリ
					case FileData.FILETYPE_TXT: // テキスト
					case FileData.FILETYPE_ARC: // ZIP
					case FileData.FILETYPE_EPUB: // Epub
					case FileData.FILETYPE_PDF: // PDF
					case FileData.FILETYPE_IMG: // イメージ
						sortfiles.add(fd);
						break;
				}
			}
		}
		else if (SetImageText.getSoftChgPage(mSharedPreferences)) {
			// ページ移動時にリスト表示に従う場合
			ArrayList<FileData> mfiles = mFileList.getFileList();
			// ArrayListの中身が参照できない可能性があるためtry～catchで囲む
			try {
				for (int i = 0; i < mfiles.size(); i++) {
					int type = mfiles.get(i).getType();
					switch (type) {
						case FileData.FILETYPE_DIR: // ディレクトリ
						case FileData.FILETYPE_TXT: // テキスト
						case FileData.FILETYPE_ARC: // ZIP
						case FileData.FILETYPE_EPUB: // Epub
						case FileData.FILETYPE_PDF: // PDF
						case FileData.FILETYPE_IMG: // イメージ
							sortfiles.add(mfiles.get(i));
							break;
					}
				}
			}
			catch (Exception e) {
				Logcat.e(logLevel, "", e);
				// ArrayListの中身が参照できない場合は通常のソートにする
				for (FileData fd : files) {
					int type = fd.getType();
					switch (type) {
						case FileData.FILETYPE_DIR: // ディレクトリ
						case FileData.FILETYPE_TXT: // テキスト
						case FileData.FILETYPE_ARC: // ZIP
						case FileData.FILETYPE_EPUB: // Epub
						case FileData.FILETYPE_PDF: // PDF
						case FileData.FILETYPE_IMG: // イメージ
							sortfiles.add(fd);
							break;
					}
				}
				if (!mSkipSortFilelist) {
					Collections.sort(sortfiles, new FilenameComparator());
				}
			}
		}
		else {
			for (FileData fd : files) {
				int type = fd.getType();
				switch (type) {
					case FileData.FILETYPE_DIR: // ディレクトリ
					case FileData.FILETYPE_TXT: // テキスト
					case FileData.FILETYPE_ARC: // ZIP
					case FileData.FILETYPE_EPUB: // Epub
					case FileData.FILETYPE_PDF: // PDF
					case FileData.FILETYPE_IMG: // イメージ
						sortfiles.add(fd);
						break;
				}
			}
			if (!mSkipSortFilelist) {
				Collections.sort(sortfiles, new FilenameComparator());
			}
		}

		// ソート後に現在ファイルを探す
		int index = sortfiles.indexOf(searchfd);
		if (index >= 0) {
			// 見つかった場合
			switch (nextopen) {
				case CloseDialog.CLICK_NEXT:
				case CloseDialog.CLICK_NEXTTOP:
				case CloseDialog.CLICK_NEXTLAST:
					// 次のファイル
					index++;
					break;
				case CloseDialog.CLICK_PREV:
				case CloseDialog.CLICK_PREVTOP:
				case CloseDialog.CLICK_PREVLAST:
					// 前のファイル
					index--;
					break;
			}
		}
		if (0 <= index && index < sortfiles.size()) {
			nextfile = sortfiles.get(index);
		}
		return nextfile;
	}

	// ファイル名でソート
	public static class FilenameComparator implements Comparator<FileData> {
		public int compare(FileData file1, FileData file2) {

			// ディレクトリ/ファイルタイプ
			int type1 = file1.getType();
			int type2 = file2.getType();

			// IMAGEとZIPのソート優先度は同じにする
			if (type1 == FileData.FILETYPE_IMG || type1 == FileData.FILETYPE_TXT) {
				type1 = FileData.FILETYPE_ARC;
			}
			if (type2 == FileData.FILETYPE_IMG || type2 == FileData.FILETYPE_TXT) {
				type2 = FileData.FILETYPE_ARC;
			}

			if (type1 != type2) {
				return type1 - type2;
			}
			return DEF.compareFileName(file1.getName(), file2.getName());
		}
	}

	private void saveListMode(boolean isSave) {
		if (isSave) {
			Editor ed = mSharedPreferences.edit();
			ed.putInt(DEF.KEY_LISTMODE, mListMode);
			ed.putBoolean(DEF.KEY_THUMBNAIL, mThumbnail);
			ed.apply();
		}
	}

	private static class HistoryData {
		public String mCode;
		public String mPath;
		public int mTopIndex;

		public HistoryData(String code, String path, int topindex) {
			mCode = code;
			mPath = path;
			mTopIndex = topindex;
			return;
		}
	}

	private static class PathHistory {
		private final ArrayList<HistoryData> mHistory;

		public PathHistory() {
			mHistory = new ArrayList<HistoryData>();
		}

		public void push(String code, String path, int topindex) {
			HistoryData data = peek();

			if (data != null) {
				if (code.equals(data.mCode) && path.equals(data.mPath)) {
					// 同じパスなら登録しない
					return;
				}
			}

			// データを設定
			mHistory.add(new HistoryData(code, path, topindex));
			return;
		}

		public HistoryData pop() {
			// データを取得
			int size = mHistory.size();

			if (size <= 0) {
				return null;
			}
			HistoryData data = mHistory.get(size - 1);
			mHistory.remove(size - 1);
			return data;
		}

		public HistoryData peek() {
			// データを取得
			int size = mHistory.size();

			if (size <= 0) {
				return null;
			}
			return mHistory.get(size - 1);
		}
	}

	@Override
	public void onScrollChanged(int listtype, int firstindex, int lastindex) {
		int logLevel = Logcat.LOG_LEVEL_WARN;
		Logcat.d(logLevel,"開始します. listtype=" + listtype + ", firstindex=" + firstindex + ", lastindex=" + lastindex);

		// スクロール位置変更
		if (listtype == RecordList.TYPE_FILELIST) {
			// ファイルリスト
			if (mFileFirstIndex != firstindex || mFileLastIndex != lastindex) {
				mFileFirstIndex = firstindex;
				mFileLastIndex = lastindex;
				if (mThumbnailLoader != null) {
					// リストボックスの位置が変わったときに通知
					mThumbnailLoader.setDispRange(mFileFirstIndex, mFileLastIndex);
				}
			}
		}
	}

	// 未読/既読のスレッド
	private class MultiThread extends Thread {
		int logLevel = Logcat.LOG_LEVEL_WARN;
		public void run() {
			boolean stop = true;
			try {
				while (stop) {
					// ファイル長押しメニューからの処理が始まるまで待機
					if (mNowItem != -1) {
						stop = false;
					}
					mMultiThread.sleep(10);
				}
			} catch (Exception e) {
				Logcat.e(logLevel, "", e);
			}
			try {
				// 未読/既読の処理
				OparateReadFirstNonread();
			} catch (Exception e) {
				Logcat.e(logLevel, "", e);
			}
			// スレッドを終了させて最初から始める
			msendResult();
		}
	}
	private static void msendResult() {
		// スレッドを終了させて最初から始める
		mMultiThread = null;
	}

	// 未読/既読の更新ダイアログの表示スレッド
	private class MultiThread2 extends Thread {
		int logLevel = Logcat.LOG_LEVEL_WARN;
		public void run() {
			boolean stop = true;
			try {
				while (stop) {
					// ファイル長押しメニューからの処理が始まるまで待機
					if (mNowItem != -1) {
						stop = false;
					}
					mMultiThread2.sleep(10);
				}
			} catch (Exception e) {
				Logcat.e(logLevel, "", e);
			}
			try {
				try {
					// 頻繁に表示が行われるのを防ぐため500ミリ秒間待機
					for (int i = 0 ; i < 50 ; i++) {
						if (threadstartcheck) {
							// 500ミリ秒の間に読み込み完了すれば戻る
							// スレッドを終了させて最初から始める
							msendResult2();
							return;
						}
						mMultiThread2.sleep(10);
					}
				} catch (Exception e) {
					Logcat.e(logLevel, "", e);
				}
				// ファイルリストの更新ダイアログの表示を準備
				Resources res = mActivity.getResources();
				// 周りをタッチしてダイアログをキャンセルさせる設定を選択式へ変更
				// ダイアログをキャンセルさせない場合は自動的に戻るキーによるキャンセル動作になる
				mProgressDialog = new CustomProgressDialog(res.getString(R.string.updatefilelist), res.getString(R.string.updatingfilelist),!mCancelFileListDialog, mHandler, mProgressbarMode);
				supportFragmentManager = mActivity.getSupportFragmentManager();
				// メイン画面で表示させるためハンドラを得る
				mainHandler = new Handler(Looper.getMainLooper());
				// メイン画面で表示
				mainHandler.post(() -> {
					// ダイアログの表示
					mProgressDialog.show(supportFragmentManager, TAG);
					// プログレスバーをリセット
					mProgressDialog.setProgress(0, 0, 0);
				});

				// 更新中の位置の変化量をクリア
				old_progress = progress;
				stop = true;
				while (stop) {
					if (threadstartcheck) {
						// ファイルリストの更新が完了していれば終了させる
						// メイン画面で表示
						mainHandler.post(() -> {
							mProgressDialog.dismissAllowingStateLoss();
						});
						// ループ終了
						stop = false;
					}
					else if (old_progress != progress) {
						// 更新中の位置が変化したらプログレスバーを更新
						int finalProgress = progress;
						// メイン画面で表示
						mainHandler.post(() -> {
							mProgressDialog.setProgress(finalProgress, numerator, denominator);
						});
						// 次の位置と比較するため値を保存
						old_progress = progress;
					}
					if (mMultiThread2.isInterrupted()) {
						// 処理中断
						// メイン画面で表示
						mainHandler.post(() -> {
							mProgressDialog.dismissAllowingStateLoss();
						});
						// ループ終了
						stop = false;
					}
				}
			} catch (Exception e) {
				Logcat.e(logLevel, "", e);
			}
			// スレッドを終了させて最初から始める
			msendResult2();
		}
	}
	private static void msendResult2() {
		// スレッドを終了させて最初から始める
		mMultiThread2 = null;
	}

	// 未読/既読の処理
	private void OparateReadFirstNonread() {
		Editor ed = mSharedPreferences.edit();
		String name = mFileData.getName();
		int type = mFileData.getType();
		String user = mServer.getUser();
		String pass = mServer.getPass();
		String mUriFilePath;

		if (mNowItem != -1 && mOperate[mNowItem] == OPERATE_READ) {
			// 既読
			if (mFileData.getType() == FileData.FILETYPE_EPUB)	{
				if (FileAccess.accessType(mURI) == DEF.ACCESS_TYPE_SAF) {
					// SAFの場合は特例でパスのURLを解決する(これを入れないと値が取り出せない)
					mUriFilePath = mURI + mFileData.getName();
				}
				else {
					mUriFilePath = DEF.relativePath(mActivity, mURI, mPath, mFileData.getName());
				}
				if	(DEF.TEXT_VIEWER == mEpubViewer && !mEpubWebView) {
					int openmode = 0;
					// ファイルリストの読み込み
					openmode = ImageManager.OPENMODE_TEXTVIEW;
					mImageMgr = new ImageManager(mActivity, DEF.relativePath(mActivity, mURI, mPath), mFileData.getName(), user, pass, 0, mHandler, mHidden, openmode, 1);
					mImageMgr.LoadImageList(0, 0, 0, 0, 0);
					mTextMgr = new TextManager(mImageMgr, "META-INF/container.xml", user, pass, mHandler, mActivity, FileData.FILETYPE_EPUB);
					FileSelectList.SetReadConfig(mSharedPreferences,mTextMgr);
					ed.putInt(DEF.createUrl(mUriFilePath, user, pass) + "META-INF/container.xml" + "#maxpage", mTextMgr.length());
					ed.putInt(DEF.createUrl(mUriFilePath, user, pass) + "META-INF/container.xml", mTextMgr.length());
					ed.putInt(DEF.createUrl(mUriFilePath, user, pass) + "META-INF/container.xml" + "#date", (int)((mFileData.getDate() / 1000)));
					ed.apply();
					releaseManager();
				}
				else if (DEF.TEXT_VIEWER == mEpubViewer && mEpubWebView) {
					String mRestoreValue = mSharedPreferences.getString(DEF.createUrl(mUriFilePath, user, pass) + "#newepub", "999999,999999,0,999999,1.0,1.0,0,0,0,0,0");
					if (mRestoreValue != null) {
						String[] parts = mRestoreValue.split(",");
						if (parts.length >= 6) {
							int[] option =  {0, 0, 0, 0, 0};;
							if (parts.length >= 7) {
								for (int i = 0 ; i < (parts.length - 6) ; i++) {
									option[i] = Integer.parseInt(parts[6 + i]);
								}
							}
							try {
								// 既読にしてしまう
								String value = "999999,999999,0,999999,1.0,1.0," + option[0] + "," + option[1] + "," + option[2] + "," + option[3] + "," + option[4];
								ed.putString(DEF.createUrl(mUriFilePath, user, pass) + "#newepub", value);
								ed.apply();
							}
							catch (Exception e) {
							}
						}
					}
				}
				else {
					int openmode = 0;
					// ファイルリストの読み込み
					openmode = ImageManager.OPENMODE_TEXTVIEW;
					mImageMgr = new ImageManager(mActivity, DEF.relativePath(mActivity, mURI, mPath), mFileData.getName(), user, pass, 0, mHandler, mHidden, openmode, 1);
					mImageMgr.LoadImageList(0, 0, 0, 0, 0);
					ed.putInt(DEF.createUrl(mUriFilePath, user, pass) + "#maxpage", mImageMgr.length());
					ed.putInt(DEF.createUrl(mUriFilePath, user, pass), mImageMgr.length());
					ed.putInt(DEF.createUrl(mUriFilePath, user, pass) + "#date", (int)((mFileData.getDate() / 1000)));
					ed.apply();
					releaseManager();
				}
			}
			if (mFileData.getType() == FileData.FILETYPE_TXT)	{
				if (FileAccess.accessType(mURI) == DEF.ACCESS_TYPE_SAF) {
					// SAFの場合は特例でパスのURLを解決する(これを入れないと値が取り出せない)
					mUriFilePath = mURI + mFileData.getName();
				}
				else {
					mUriFilePath = DEF.relativePath(mActivity, mURI, mPath, mFileData.getName());
				}
				int openmode = 0;
				// ファイルリストの読み込み
				openmode = ImageManager.OPENMODE_TEXTVIEW;
				mImageMgr = new ImageManager(mActivity, DEF.relativePath(mActivity, mURI, mPath), mFileData.getName()/*""*/, user, pass, 0, mHandler, mHidden, openmode, 1);
				mImageMgr.LoadImageList(0, 0, 0, 0, 0);
				mTextMgr = new TextManager(mImageMgr, mFileData.getName(), user, pass, mHandler, mActivity, FileData.FILETYPE_TXT);
				FileSelectList.SetReadConfig(mSharedPreferences,mTextMgr);
				ed.putInt(DEF.createUrl(mUriFilePath, user, pass) + "#maxpage", mTextMgr.length());
				ed.putInt(DEF.createUrl(mUriFilePath, user, pass), mTextMgr.length());
				ed.putInt(DEF.createUrl(mUriFilePath, user, pass) + "#date", (int)((mFileData.getDate() / 1000)));
				ed.apply();
				releaseManager();
				if (mAozoraTextFile) {
					if (FileAccess.accessType(mURI) == DEF.ACCESS_TYPE_SAF) {
					// SAFの場合は特例でパスのURLを解決する(これを入れないと値が取り出せない)
						mUriFilePath = mURI + mFileData.getName();
					}
					else {
						mUriFilePath = DEF.relativePath(mActivity, mURI, mPath, mFileData.getName());
					}
					String mRestoreValue = mSharedPreferences.getString(DEF.createUrl(mUriFilePath, user, pass) + "#aozora", "-2,-2,0,0,0.0,0.0,0,0,0,0,0");
					if (mRestoreValue != null) {
						String[] parts = mRestoreValue.split(",");
						if (parts.length >= 6) {
							int[] option =  {0, 0, 0, 0, 0};;
							if (parts.length >= 7) {
								for (int i = 0 ; i < (parts.length - 6) ; i++) {
									option[i] = Integer.parseInt(parts[6 + i]);
								}
							}
							try {
								if (Integer.parseInt(parts[0]) == -2 && Integer.parseInt(parts[1]) == -2)	{
									// 読書情報が無かった場合は何もしない
								}
								else {

									// 末尾の2つを1.0にして既読にしてしまう
									String value = Integer.parseInt(parts[0]) + "," + Integer.parseInt(parts[1]) + "," + 0 + "," + Integer.parseInt(parts[3]) + ",1.0,1.0," + option[0] + "," + option[1] + "," + option[2] + "," + option[3] + "," + option[4];
									ed.putString(DEF.createUrl(mUriFilePath, user, pass) + "#aozora", value);
									ed.apply();
								}
							}
							catch (Exception e) {
							}
						}
					}
				}
			}
			if (mFileData.getType() == FileData.FILETYPE_ARC
				|| mFileData.getType() == FileData.FILETYPE_PDF){
				int	maxpage;
				maxpage = mSharedPreferences.getInt(DEF.createUrl(DEF.relativePath(mActivity, mURI, mPath, mFileData.getName()), user, pass) + "#maxpage", DEF.PAGENUMBER_NONE);
				//	未読の場合と未読で無かった場合で場合分けする
				if	(maxpage > 0)	{
					//	未読で無かった場合は最大ページ数を最終ページにする
					ed = mSharedPreferences.edit();
					ed.putInt(DEF.createUrl(DEF.relativePath(mActivity, mURI, mPath, mFileData.getName()), user, pass) + "#maxpage", maxpage);
					ed.putInt(DEF.createUrl(DEF.relativePath(mActivity, mURI, mPath, mFileData.getName()), user, pass), maxpage);
					ed.putInt(DEF.createUrl(DEF.relativePath(mActivity, mURI, mPath, mFileData.getName()), user, pass) + "#date", (int)((mFileData.getDate() / 1000)));
					ed.apply();
				} else {
					//	未読の場合は最大ページ数を新しく取得する
					int openmode = 0;
					// ファイルリストの読み込み
					openmode = ImageManager.OPENMODE_VIEW;
					int filesort = SetImageActivity.getFileSort(mSharedPreferences);
					mImageMgr = new ImageManager(mActivity,DEF.relativePath(mActivity, mURI, mPath), mFileData.getName(), user, pass, filesort, mHandler, mHidden, openmode, 1);
					mImageMgr.LoadImageList(0, 0, 0, 0, 0);
					maxpage = mImageMgr.length();
					if (maxpage > 0) {
						ed = mSharedPreferences.edit();
						//	最大ページ数を最終ページにする
						ed.putInt(DEF.createUrl(DEF.relativePath(mActivity, mURI, mPath, mFileData.getName()), user, pass) + "#maxpage", mImageMgr.length());
						ed.putInt(DEF.createUrl(DEF.relativePath(mActivity, mURI, mPath, mFileData.getName()), user, pass), mImageMgr.length());
						ed.putInt(DEF.createUrl(DEF.relativePath(mActivity, mURI, mPath, mFileData.getName()), user, pass) + "#date", (int)((mFileData.getDate() / 1000)));
						ed.apply();
					}
					releaseManager();
				}
				if (mAozoraZipFile) {
					if (FileAccess.accessType(mURI) == DEF.ACCESS_TYPE_SAF) {
					// SAFの場合は特例でパスのURLを解決する(これを入れないと値が取り出せない)
						mUriFilePath = mURI + mFileData.getName();
					}
					else {
						mUriFilePath = DEF.relativePath(mActivity, mURI, mPath, mFileData.getName());
					}
					String mRestoreValue = mSharedPreferences.getString(DEF.createUrl(mUriFilePath, user, pass) + "#aozora", "-2,-2,0,0,0.0,0.0,0,0,0,0,0");
					if (mRestoreValue != null) {
						String[] parts = mRestoreValue.split(",");
						if (parts.length >= 6) {
							int[] option =  {0, 0, 0, 0, 0};;
							if (parts.length >= 7) {
								for (int i = 0 ; i < (parts.length - 6) ; i++) {
									option[i] = Integer.parseInt(parts[6 + i]);
								}
							}
							try {
								if (Integer.parseInt(parts[0]) == -2 && Integer.parseInt(parts[1]) == -2)	{
									// 読書情報が無かった場合は何もしない
								}
								else {

									// 末尾の2つを1.0にして既読にしてしまう
									String value = Integer.parseInt(parts[0]) + "," + Integer.parseInt(parts[1]) + "," + 0 + "," + Integer.parseInt(parts[3]) + ",1.0,1.0," + option[0] + "," + option[1] + "," + option[2] + "," + option[3] + "," + option[4];
									ed.putString(DEF.createUrl(mUriFilePath, user, pass) + "#aozora", value);
									ed.apply();
								}
							}
							catch (Exception e) {
							}
						}
					}
				}
			}
			if (mFileData.getType() == FileData.FILETYPE_DIR) { // 処理を追加した
				int	maxpage;
				maxpage = mSharedPreferences.getInt(DEF.createUrl(DEF.relativePath(mActivity, mURI, mPath, mFileData.getName()), user, pass) + "#maxpage", DEF.PAGENUMBER_NONE);
				//	未読の場合と未読で無かった場合で場合分けする
				if	(maxpage > 0)	{
					//	未読で無かった場合は最大ページ数を最終ページにする
					ed = mSharedPreferences.edit();
					ed.putInt(DEF.createUrl(DEF.relativePath(mActivity, mURI, mPath, mFileData.getName()), user, pass) + "#maxpage", maxpage);
					ed.putInt(DEF.createUrl(DEF.relativePath(mActivity, mURI, mPath, mFileData.getName()), user, pass), maxpage);
					ed.putInt(DEF.createUrl(DEF.relativePath(mActivity, mURI, mPath, mFileData.getName()), user, pass) + "#date", (int)((mFileData.getDate() / 1000)));
					ed.apply();
				} else {
					//	未読の場合は最大ページ数を新しく取得する
					int openmode = 0;
					// ファイルリストの読み込み
					openmode = ImageManager.OPENMODE_VIEW;
					int filesort = SetImageActivity.getFileSort(mSharedPreferences);
					mImageMgr = new ImageManager(mActivity,DEF.relativePath(mActivity, mURI, mPath), mFileData.getName(), user, pass, filesort, mHandler, mHidden, openmode, 1);
					mImageMgr.LoadImageList(0, 0, 0, 0, 0);
					maxpage = mImageMgr.length();
					if (maxpage > 0) {
						ed = mSharedPreferences.edit();
						//	最大ページ数を最終ページにする
						ed.putInt(DEF.createUrl(DEF.relativePath(mActivity, mURI, mPath, mFileData.getName()), user, pass) + "#maxpage", mImageMgr.length());
						ed.putInt(DEF.createUrl(DEF.relativePath(mActivity, mURI, mPath, mFileData.getName()), user, pass), mImageMgr.length());
						ed.putInt(DEF.createUrl(DEF.relativePath(mActivity, mURI, mPath, mFileData.getName()), user, pass) + "#date", (int)((mFileData.getDate() / 1000)));
						ed.apply();
					}
					else {
						// ページが取得できなかった場合は既読フラグにする
						ed = mSharedPreferences.edit();
						//	最大ページ数を最終ページにする
						ed.putInt(DEF.createUrl(DEF.relativePath(mActivity, mURI, mPath, mFileData.getName()), user, pass) + "#maxpage", DEF.PAGENUMBER_READ);
						ed.putInt(DEF.createUrl(DEF.relativePath(mActivity, mURI, mPath, mFileData.getName()), user, pass), DEF.PAGENUMBER_READ);
						ed.putInt(DEF.createUrl(DEF.relativePath(mActivity, mURI, mPath, mFileData.getName()), user, pass) + "#date", (int)((mFileData.getDate() / 1000)));
						ed.apply();
					}
					releaseManager();
				}
			}

			updateListView();
			threadstartcheck = true;
			mNowItem = -1;
		}
		if (mNowItem != -1 && mOperate[mNowItem] == OPERATE_FIRST
				&& (mFileData.getType() == FileData.FILETYPE_ARC || mFileData.getType() == FileData.FILETYPE_PDF)) {
			// 先頭から読む(画像ビューアで開くファイル): 既読位置は消さず、開く側で無視させる
			markOpenFromTop(mFileData.getName());
			threadstartcheck = true;
			releaseThumbnail();
			openFile(mFileData, "");
			mNowItem = -1;
			return;
		}
		if (mNowItem != -1 && (mOperate[mNowItem] == OPERATE_NONREAD || mOperate[mNowItem] == OPERATE_FIRST)) {
			// 未読/先頭ページを開く
			if (mFileData.getType() == FileData.FILETYPE_EPUB && DEF.TEXT_VIEWER == mEpubViewer && !mEpubWebView) {
				if (FileAccess.accessType(mURI) == DEF.ACCESS_TYPE_SAF) {
					// SAFの場合は特例でパスのURLを解決する(これを入れないと値を操作できない)
					mUriFilePath = mURI + mFileData.getName();
				}
				else {
					mUriFilePath = DEF.relativePath(mActivity, mURI, mPath, mFileData.getName());
				}
				ed.remove(DEF.createUrl(mUriFilePath, user, pass) + "META-INF/container.xml" + "#maxpage");
				ed.remove(DEF.createUrl(mUriFilePath, user, pass) + "META-INF/container.xml");
				ed.remove(DEF.createUrl(mUriFilePath, user, pass) + "META-INF/container.xml" + "#date");
			}
			else if (mFileData.getType() == FileData.FILETYPE_EPUB && DEF.TEXT_VIEWER == mEpubViewer && mEpubWebView) {
				if (FileAccess.accessType(mURI) == DEF.ACCESS_TYPE_SAF) {
					// SAFの場合は特例でパスのURLを解決する(これを入れないと値を操作できない)
					mUriFilePath = mURI + mFileData.getName();
				}
				else {
					mUriFilePath = DEF.relativePath(mActivity, mURI, mPath, mFileData.getName());
				}
				String mRestoreValue = mSharedPreferences.getString(DEF.createUrl(mUriFilePath, user, pass) + "#newepub", "0,0,0,0,0.0,0.0,0,0,0,0,0");
				if (mRestoreValue != null) {
					String[] parts = mRestoreValue.split(",");
					if (parts.length >= 6) {
						int[] option =  {0, 0, 0, 0, 0};;
						if (parts.length >= 7) {
							for (int i = 0 ; i < (parts.length - 6) ; i++) {
								option[i] = Integer.parseInt(parts[6 + i]);
							}
						}
						try {
							// 未續にしてしまう
							String value = "0,0,0,0,0.0,0.0," + option[0] + "," + option[1] + "," + option[2] + "," + option[3] + "," + option[4];
							ed.putString(DEF.createUrl(mUriFilePath, user, pass) + "#newepub", value);
							ed.apply();
						}
						catch (Exception e) {
						}
					}
				}
			}
			else if (mFileData.getType() == FileData.FILETYPE_TXT) {
				if (FileAccess.accessType(mURI) == DEF.ACCESS_TYPE_SAF) {
					// SAFの場合は特例でパスのURLを解決する(これを入れないと値を操作できない)
					mUriFilePath = mURI + mFileData.getName();
				}
				else {
					mUriFilePath = DEF.relativePath(mActivity, mURI, mPath, mFileData.getName());
				}
				ed.remove(DEF.createUrl(mUriFilePath, user, pass) + "#maxpage");
				ed.remove(DEF.createUrl(mUriFilePath, user, pass));
				ed.remove(DEF.createUrl(mUriFilePath, user, pass) + "#date");

				if (mAozoraTextFile) {
					if (FileAccess.accessType(mURI) == DEF.ACCESS_TYPE_SAF) {
					// SAFの場合は特例でパスのURLを解決する(これを入れないと値が取り出せない)
						mUriFilePath = mURI + mFileData.getName();
					}
					else {
						mUriFilePath = DEF.relativePath(mActivity, mURI, mPath, mFileData.getName());
					}
					String mRestoreValue = mSharedPreferences.getString(DEF.createUrl(mUriFilePath, user, pass) + "#aozora", "-2,-2,0,0,0.0,0.0,0,0,0,0,0");
					if (mRestoreValue != null) {
						String[] parts = mRestoreValue.split(",");
						if (parts.length >= 6) {
							int[] option =  {0, 0, 0, 0, 0};;
							if (parts.length >= 7) {
								for (int i = 0 ; i < (parts.length - 6) ; i++) {
									option[i] = Integer.parseInt(parts[6 + i]);
								}
							}
							try {
								if (Integer.parseInt(parts[0]) == -2 && Integer.parseInt(parts[1]) == -2)	{
									// 読書情報が無かった場合は何もしない
								}
								else {
									// 先頭の値を-1にして未読にしてしまう
									String value = "-1,-1,0," + Integer.parseInt(parts[3]) + ",0.0,0.0," + option[0] + "," + option[1] + "," + option[2] + "," + option[3] + "," + option[4];
									ed.putString(DEF.createUrl(mUriFilePath, user, pass) + "#aozora", value);
								}
							}
							catch (Exception e) {
							}
						}
					}
				}
			}
			else {
				ed.remove(DEF.createUrl(DEF.relativePath(mActivity, mURI, mPath, mFileData.getName()) + "#maxpage", user, pass));
				ed.remove(DEF.createUrl(DEF.relativePath(mActivity, mURI, mPath, mFileData.getName()), user, pass));
				ed.remove(DEF.createUrl(DEF.relativePath(mActivity, mURI, mPath, mFileData.getName()), user, pass) + "#date");

				if (mAozoraZipFile) {
					if (FileAccess.accessType(mURI) == DEF.ACCESS_TYPE_SAF) {
					// SAFの場合は特例でパスのURLを解決する(これを入れないと値が取り出せない)
						mUriFilePath = mURI + mFileData.getName();
					}
					else {
						mUriFilePath = DEF.relativePath(mActivity, mURI, mPath, mFileData.getName());
					}
					String mRestoreValue = mSharedPreferences.getString(DEF.createUrl(mUriFilePath, user, pass) + "#aozora", "-2,-2,0,0,0.0,0.0,0,0,0,0,0");
					if (mRestoreValue != null) {
						String[] parts = mRestoreValue.split(",");
						if (parts.length >= 6) {
							int[] option =  {0, 0, 0, 0, 0};;
							if (parts.length >= 7) {
								for (int i = 0 ; i < (parts.length - 6) ; i++) {
									option[i] = Integer.parseInt(parts[6 + i]);
								}
							}
							try {
								if (Integer.parseInt(parts[0]) == -2 && Integer.parseInt(parts[1]) == -2)	{
									// 読書情報が無かった場合は何もしない
								}
								else {
									// 先頭の値を-1にして未読にしてしまう
									String value = "-1,-1,0," + Integer.parseInt(parts[3]) + ",0.0,0.0," + option[0] + "," + option[1] + "," + option[2] + "," + option[3] + "," + option[4];
									ed.putString(DEF.createUrl(mUriFilePath, user, pass) + "#aozora", value);
								}
							}
							catch (Exception e) {
							}
						}
					}
				}
			}
			ed.apply();

			updateListView();
			threadstartcheck = true;
			if (mOperate[mNowItem] == OPERATE_FIRST) {
				// 先頭ページを開く場合
				// サムネイル解放
				releaseThumbnail();
				// ファイルオープン
				openFile(mFileData, "");
			}
			mNowItem = -1;
		}
	}

	@Override
	public void onItemLongClick(int listtype, int position) {
		if (listtype == RecordList.TYPE_FILELIST) {
			if (mTouchState) {
				// フリックされてたら反応しない
				return;
			}

			ArrayList<FileData> files = mFileList.getFileList();
			mFileData = files.get(position);

			if (mFileData != null && mFileData.getType() != FileData.FILETYPE_PARENT) {
				// ファイル長押し
				showFileLongClickDialog();
				// 未読/既読のスレッド開始
				if (mMultiThread == null) {
					mMultiThread = new MultiThread();
					mMultiThread.start();
				}
				// ファイルリストの更新の完了のフラグをクリア
				threadstartcheck = false;
				// ファイルリストの更新ダイアログのスレッド開始
				if (mMultiThread2 == null) {
					mMultiThread2 = new MultiThread2();
					mMultiThread2.start();
				}
			}
		}
		else {
			mSelectRecord = mListScreenView.getRecordItem(listtype, position);
			mSelectPos = position;
			if (mSelectRecord == null) {
				return;
			}
			// 履歴長押し
			showRecordLongClickDialog();
		}
		return;
	}

	@Override
	public void onItemClick(int listtype, int listpos, Point point) {
		int logLevel = Logcat.LOG_LEVEL_WARN;
		Logcat.d(logLevel, "開始します. listtype=" + listtype);

		if (listtype != RecordList.TYPE_LIBRARY) {
			// 書庫管理タブ以外からの通常操作では、作品跨ぎ次/前ファイル用の仮想リストを無効化する
			mLibraryVirtualFileList = null;
		}

		if (listtype == RecordList.TYPE_FILELIST) {
			ArrayList<FileData> files = mFileList.getFileList();
			// サムネイル有りでタイル表示の時はファイル情報部分
			// リスト表示の時はサムネ部分タップで長押しメニュー表示
			// サムネイルタップで長押しメニューの有効化フラグ対応
			if(mThumbnail && mUseThumbnailTap &&
					((mListMode == FileListArea.LISTMODE_TILE &&  point != null && point.y > mThumbSizeH + mItemMargin)
					|| (mListMode == FileListArea.LISTMODE_LIST &&  point != null && point.x < mThumbSizeW * mListThumbSizeH / mThumbSizeH + mItemMargin)) )
			{
				mFileData = files.get(listpos);
				if (mFileData != null)  {
					if (mFileData.getType() == FileData.FILETYPE_PARENT) {
						// 親ディレクトリに移動
						moveParentDir();
					} else {
						// ファイル長押しメニュー
						showFileLongClickDialog();
						// 未読/既読のスレッド開始
						if (mMultiThread == null) {
							mMultiThread = new MultiThread();
							mMultiThread.start();
						}
						// ファイルリストの更新の完了のフラグをクリア
						threadstartcheck = false;
						// ファイルリストの更新ダイアログのスレッド開始
						if (mMultiThread2 == null) {
							mMultiThread2 = new MultiThread2();
							mMultiThread2.start();
						}
					}
				}
			}else {
				// リストのクリック
				if (files != null && 0 <= listpos && listpos < files.size()) {
					FileData file = (FileData) files.get(listpos);
					String name = file.getName();
					int type = file.getType();
					if (type == FileData.FILETYPE_PARENT) {
						// 親ディレクトリに移動
						moveParentDir();
					}
					else if (type == FileData.FILETYPE_DIR) {
						// ディレクトリ移動
						moveFileSelect(mURI, DEF.relativePath(mActivity, mPath, name), true);
					} else if (type == FileData.FILETYPE_IMG) {
						// サムネイル解放
						releaseThumbnail();
						// イメージファイル表示
						openImageFile(name);
					} else if (type == FileData.FILETYPE_TXT) {
						// サムネイル解放
						releaseThumbnail();
						openTextFile("", name);
					} else if (type == FileData.FILETYPE_PDF) {
						// サムネイル解放
						releaseThumbnail();
						// zip/rar/pdfファイルを開く
						openCompFile(name, false);
					} else if (type == FileData.FILETYPE_EPUB) {
						// サムネイル解放
						releaseThumbnail();
						if (DEF.TEXT_VIEWER == mEpubViewer) {
							Log.d(TAG, "onItemClick: DEF.EPUB_VIEWER");
							// EpubViewerで開く
							openEpubFile(name);
						}
						else {
							Log.d(TAG, "onItemClick: DEF.IMAGE_VIEWER");
							// zip/rar/pdfファイルを開く
							openCompFile(name, false);
						}
					}
					else if (type == FileData.FILETYPE_ARC) {
						// サムネイル解放
						releaseThumbnail();
						if (mTapExpand) {
							// zip/rar/pdfファイルを展開
							expandCompFile(name);
						} else {
							// zip/rar/pdfファイルを開く
							openCompFile(name, true);
						}
					}
					else {
						// サムネイル解放
						releaseThumbnail();
						// ファイル表示
						openFile(file, "");
					}
				}
			}
		}
		else if (listtype == RecordList.TYPE_MENU) {
			RecordItem rd = mListScreenView.getRecordItem(listtype, listpos);
			int item = rd.getItem();
//			switchFileList(); // ファイルリストをアクティブ化
			onOptionsItemSelected(item);
		}
		else if (listtype == RecordList.TYPE_SEARCH && listpos == 0) {
			// 検索タブ先頭のダミー項目 = キーワード入力を促す
			showEverythingSearchDialog();
		}
		else if (listtype == RecordList.TYPE_LIBRARY) {
			// 書庫管理タブ: 作品一覧⇔巻一覧のドリルダウンとファイルオープンを専用に処理する
			// (サーバー/パスの解決方法が他タブと異なるため、共通処理には乗せない)
			handleLibraryItemClick(listpos);
		}
		else {
			// ディレクトリ一覧 or サーバー一覧 or ブックマーク一覧 or 履歴 or 検索結果
			Logcat.d(logLevel, "listtype=" + listtype);
			RecordItem rd = mListScreenView.getRecordItem(listtype, listpos);

			if (rd != null) {
				// データを利用
				int server = rd.getServer();
				if (listtype == RecordList.TYPE_SEARCH && server == EVERYTHING_NO_SERVER) {
					// ホストに一致する登録済みSMBサーバーが無い検索結果
					Toast.makeText(mActivity, getResources().getString(R.string.everythingSearchNoServer), Toast.LENGTH_LONG).show();
					return;
				}
				String file = rd.getFile();
				String path = rd.getPath();
				String infile = rd.getImage();
				int type = rd.getType();
				int page = rd.getPage();
				Logcat.d(logLevel, "server=" + server + ", file=" + file + ", path=" + path + ", infile=" + infile + ", type=" + type + ", page=" + page);

				mLoadListNextType = type;
				mLoadListNextPage = page;

				if (type == RecordItem.TYPE_COMPTEXT) {
					Logcat.d(logLevel, "圧縮ファイル内のテキストファイル閲覧.");
					if (!FileAccess.isDirectory(mActivity, path, mServer.getUser(server), mServer.getPass(server))) {
						// path がディレクトリ以外の場合、親ディレクトリとファイル名に分割
						Logcat.d(logLevel, "圧縮ファイルのパスがファイルです.");
						mLoadListNextFile = FileAccess.filename(mActivity, path);
						mLoadListNextPath = FileAccess.parent(mActivity, path);
						mLoadListNextInFile = file;
					}
					else {
						Logcat.d(logLevel, "圧縮ファイルのパスがディレクトリです.");
						mLoadListNextPath = path;
						mLoadListNextFile = file;
						mLoadListNextInFile = infile;
					}
					// サムネイル解放
					releaseThumbnail();
					// サムネイル読み込みをスキップさせる
					mThumbnail_Skip = true;
				}
				else if (type == RecordItem.TYPE_IMAGE) {
					Logcat.d(logLevel, "ディレクトリ内のイメージファイル閲覧.");
					// ディレクトリか圧縮ファイルの画像オープン
					mLoadListNextPath = path;
					mLoadListNextFile = file;
					mLoadListNextInFile = "";
					// サムネイル解放
					releaseThumbnail();
					// サムネイル読み込みをスキップさせる
					mThumbnail_Skip = true;
				}
				else if (type == RecordItem.TYPE_TEXT || type == RecordItem.TYPE_IMAGEDIRECT) {
					Logcat.d(logLevel, "テキストまたはイメージ直接指定.");
					// 画像直接かテキストファイルファイルオープン
					mLoadListNextPath = path;
					if (file.equals("") && !infile.equals("")) {
						// 途中のファイル名が空白で直接設定するファイル名が存在する場合は補完する
						mLoadListNextFile = infile;
						mLoadListNextInFile = "";
					}
					else {
						mLoadListNextFile = file;
						mLoadListNextInFile = infile;
					}
					// サムネイル解放
					releaseThumbnail();
					// サムネイル読み込みをスキップさせる
					mThumbnail_Skip = true;
				}
				else {
					// サーバー選択の場合はここへやって来る
					// ファイル名だった場合はディレクトリパスのみ取得
					// カスタムURLスキーム起動の場合はファイル名が入ってくる可能性があるのでファイル名を削除しておく
					// これを入れないとファイル名がサーバー選択に記録されてしまう
					mLoadListNextPath = path.substring(0, path.lastIndexOf('/') + 1);
				}

				// サーバー選択とパス選択をファイル一覧に反映
				if (mSkipUpdateFileList && (listtype == RecordList.TYPE_BOOKMARK || listtype == RecordList.TYPE_HISTORY || listtype == RecordList.TYPE_SEARCH) && mLoadListNextPath.equals(mPath)) {
					// ファイル一覧の更新をスキップする場合はサーバー選択とパス選択をファイル一覧に反映しない
				}
				else {
					moveFileSelectFromServer(server, mLoadListNextPath);
				}

				if (listtype == RecordList.TYPE_BOOKMARK) {
					mLoadListNextOpen = CloseDialog.CLICK_BOOKMARK;
				}
				else if (listtype == RecordList.TYPE_HISTORY) {
					mLoadListNextOpen = CloseDialog.CLICK_HISTORY;
				}
				else if (listtype == RecordList.TYPE_SEARCH && type != RecordItem.TYPE_FOLDER) {
					// 検索結果(ファイル)からのオープンも履歴と同じ扱いにする。フォルダの場合は
					// 下のTYPE_NONE/TYPE_FOLDER分岐でCLICK_NONEになり、ディレクトリ一覧と同じ動作にする
					mLoadListNextOpen = CloseDialog.CLICK_HISTORY;
				}
				else if (type == RecordItem.TYPE_NONE || type == RecordItem.TYPE_FOLDER) {
					mLoadListNextOpen = CloseDialog.CLICK_NONE;
				}
				boolean searchFolderOpen = (listtype == RecordList.TYPE_SEARCH && type == RecordItem.TYPE_FOLDER);
				if (!searchFolderOpen && mSkipUpdateFileList && (listtype == RecordList.TYPE_BOOKMARK || listtype == RecordList.TYPE_HISTORY || listtype == RecordList.TYPE_SEARCH) && mLoadListNextPath.equals(mPath)) {
					// ファイル一覧の更新をスキップする場合は直接ファイルを開く
					if (nextFileOpen(mLoadListNextOpen, mLoadListNextPath, mLoadListNextFile, mLoadListNextInFile, mLoadListNextType, mLoadListNextPage)) {
						// オープンできた
						return;
					}
				}

				if (listtype == RecordList.TYPE_DIRECTORY){
					Logcat.d(logLevel, "ディレクトリ一覧.");
					switchFileList(); // ファイルリストをアクティブ化
				}
				else if (searchFolderOpen) {
					Logcat.d(logLevel, "検索結果のフォルダ.");
					switchFileList(); // ファイルリストをアクティブ化
				}
				else if (listtype == RecordList.TYPE_SERVER) {
					Logcat.d(logLevel, "サーバー一覧.");
					if (!rd.getServerName().isEmpty() || !rd.getDispName().isEmpty()) {
						if (rd.getAccessType() == DEF.ACCESS_TYPE_PICKER) {
							Logcat.d(logLevel, "ファイルピッカー.");
							mLoadListNextOpen = CloseDialog.CLICK_NONE;
							mSelectRecord = rd;
							showDialog(DEF.MESSAGE_EDITSERVER);
						}
						else {
							Logcat.d(logLevel, "ファイルピッカー以外.");
							mLoadListNextOpen = CloseDialog.CLICK_CLOSE;
							switchFileList(); // ファイルリストをアクティブ化
						}
					}
				}
				Logcat.d(logLevel, "onItemClick: " +
						", mLoadListNextOpen=" + mLoadListNextOpen +
						", mLoadListNextPath=" + mLoadListNextPath +
						", mLoadListNextFile=" + mLoadListNextFile +
						", mLoadListNextInFile=" + mLoadListNextInFile +
						", mLoadListNextType=" + mLoadListNextType +
						", mLoadListNextPage=" + mLoadListNextPage
				);

			}
		}
	}

	/**
	 * 履歴系リストをファイル名でソート
	 */
	public static class BookmarkComparator implements Comparator<RecordItem> {
		// BookmarkComparatorを外部から参照できるようにするため引数を用意した
		short mBookmarkSortType;
		public BookmarkComparator(short sortType) {
			mBookmarkSortType = sortType;
		}
		public int compare(RecordItem data1, RecordItem data2) {
			int result = 0;
			switch (mBookmarkSortType) {
				case 0: // パス
				case 1: //
					result = data1.getServer() - data2.getServer();
					if (result == 0) {
						String str1 = data1.getPath() + data1.getFile();
						String str2 = data2.getPath() + data2.getFile();
						result = DEF.compareFileName(str1, str2);
					}
					if (result == 0) {
						String str1 = data1.getDispName() + data1.getDispName();
						String str2 = data2.getDispName() + data2.getDispName();
						result = DEF.compareFileName(str1, str2);
					}
					break;
				case 2: // 名前(昇順)
				case 3: // 名前(降順)
					String str1 = data1.getDispName();
					String str2 = data2.getDispName();
					result = DEF.compareFileName(str1, str2);
					break;
				case 4: // 登録日時(昇順)
				case 5: // 登録日時(降順)
					if (data1.getDate() == data2.getDate()) {
						result = 0;
					}
					else {
						result = data1.getDate() < data2.getDate() ? -1 : 1;
					}
					break;
			}
			// ディレクトリ/ファイルタイプ
			return result * (mBookmarkSortType % 2 == 0 ? 1 : -1);
		}
	}

	// SharedPreferencesへの書き込みを検知する(onResume()から登録、onDestroy()まで解除しない)。
	// 既読位置/栞/設定のどれが変わったかまでは区別せず、書庫管理タブの既読集計を「要再計算」に
	// するだけの粗い合図として使う(キー単位で絞り込むより、無関係な書き込みを稀に拾う方が安全)。
	@Override
	public void onSharedPreferenceChanged(SharedPreferences sharedPreferences, String key) {
		mLibraryReadStatusDirty = true;
	}

	/**
	 * 履歴系リストを最新状態にする
	 */
	@Override
	public void onRequestUpdate(RecordListArea list, int listtype) {
		if (listtype == RecordList.TYPE_LIBRARY) {
			// 書庫管理タブ: RecordList汎用の.dat機構は使わない(LibraryCacheが別途永続化する)ため、
			// 他タブのcheckModified/load/BookmarkComparatorソートには乗せず専用に組み立てる。
			//
			// この呼び出しは「書庫管理タブを開いた時」だけでなく、updateRecordList()が
			// タブ切替/スワイプ開始/onActivityResult復帰のたびに全タブへ一括で発行するため、
			// 書庫管理タブを見ていない/操作していない時にも毎回飛んでくる。実環境(1700作品超)では
			// 一覧の再構築・再レイアウト自体に130~230ms前後かかる(計測で確認済み)ため、
			// 内容が前回から変化していない場合はこれを省略する。
			// ドリルダウン中(1作品の巻一覧)は件数が少なく無視できるコストのため対象外。
			if (mLibraryDrilldownWork != null) {
				Logcat.w(Logcat.LOG_LEVEL_WARN, "書庫管理タブを開きました(ドリルダウン中). title=" + mLibraryDrilldownWork.title);
				ArrayList<RecordItem> recordList = buildLibraryRecordList();
				mListScreenView.setRecordList(list, recordList);
				mLibraryReadStatusDirty = false;
				return;
			}

			ArrayList<LibraryCache.LibraryWork> currentWorks = LibraryCache.buildWorkList(LibraryCache.getEntries());
			boolean catalogChanged = (currentWorks != mLibraryBuiltWorks);
			boolean filterChanged = (mLibraryFilterText == null) ? (mLibraryBuiltFilterText != null) : !mLibraryFilterText.equals(mLibraryBuiltFilterText);
			if (catalogChanged || filterChanged || list.getList() == null) {
				Logcat.w(Logcat.LOG_LEVEL_WARN, "書庫管理タブを開きました. キャッシュ件数=" + LibraryCache.getEntries().size() + ", フィルタ=" + mLibraryFilterText);
				ArrayList<RecordItem> recordList = buildLibraryRecordList();
				mListScreenView.setRecordList(list, recordList);
				mLibraryReadStatusDirty = false;
				return;
			}

			// 作品一覧自体は前回から変化していないため、重い再構築・再レイアウトは省略する。
			// ただし既読状況は読書中に裏で変わりうるので、onResume()で立てたフラグがある時だけ
			// 既読集計を再計算する(読了後に書庫管理タブへ戻ってきた際に反映させるため)。
			// updateRecordList()はスワイプ開始のたびにも飛んでくるが、このフラグはonResume()でしか
			// 立たないため、スクロール/スワイプ中に数秒かかる裏スレッドを連打することはない。
			if (mLibraryReadStatusDirty) {
				mLibraryReadStatusDirty = false;
				ArrayList<RecordItem> current = list.getList();
				if (mLibraryFilteredWorks != null && current != null && current.size() == mLibraryFilteredWorks.size() + 1) {
					ArrayList<RecordItem> items = new ArrayList<RecordItem>(current.subList(1, current.size()));
					startLibraryReadSummaryUpdate(mLibraryFilteredWorks, items);
				}
			}
			return;
		}
		// 履歴系リストを最新状態にする
		long modified = list.getLastModefied();
		list.setLastModefied(new Date().getTime());

		// 現在保持しているリスト
		ArrayList<RecordItem> recordList = list.getList();

		if (RecordList.checkModified(listtype, modified)) {
			// リストの読み込み
			recordList = RecordList.load(recordList, listtype);
			for (int i = 0; i < recordList.size(); i++) {
				RecordItem data = recordList.get(i);
				if (listtype != RecordList.TYPE_SERVER) {
					int server = data.getServer();
					if (server >= DEF.INDEX_LOCAL && server < DEF.MAX_SERVER) {
						// EVERYTHING_NO_SERVER(-2)等、有効範囲外のサーバー番号は名前解決をスキップする
						data.setServerName(mServer.getName(server));
					}
				}
			}

			int listsize = recordList.size();
			if (listtype == RecordList.TYPE_HISTORY) {
				if (mHistCount >= 0 && listsize > mHistCount) {
					// 古いものを削除
					mSortType = 4;
					Collections.sort(recordList, new BookmarkComparator(mSortType));
					// 日付昇順にして先頭を削除
					if (listsize - mHistCount > 0) {
						recordList.subList(0, listsize - mHistCount).clear();
					}
				}
				if (!mLocalSave || !mSambaSave) {
					// 履歴の場合
					for (int i = recordList.size() - 1; i >= 0; i--) {
						RecordItem data = recordList.get(i);
						if ((!mLocalSave && data.getServer() == -1) || (!mSambaSave && data.getServer() != -1)) {
							recordList.remove(i);
						}
					}
				}
			}
			if (listsize > recordList.size()) {
				// 削除があった場合は更新する
				RecordList.update(recordList, listtype);
			}

			// ソート情報の読み込み
			if (listtype == RecordList.TYPE_BOOKMARK) {
				mSortType = (short) mSharedPreferences.getInt("RBSort", 0);
			} else if (listtype == RecordList.TYPE_DIRECTORY) {
				mSortType = (short) mSharedPreferences.getInt("RDSort", 0);
			} else {
				mSortType = (short) mSharedPreferences.getInt("RHSort", 5);
			}
			if (listtype != RecordList.TYPE_SERVER && listtype != RecordList.TYPE_MENU && listtype != RecordList.TYPE_SEARCH) {
				// 検索結果はEverythingの関連度順を維持したいのでソートしない
				Collections.sort(recordList, new BookmarkComparator(mSortType));
			}
			mListScreenView.setRecordList(list, recordList);
			mListScreenView.setListSortType(listtype, mSortType);
			// list.update(false);
		}

		// 栞タブを表示するたびに、設定済みの各SMBサーバーへ最新の栞一覧を問い合わせる。
		// 結果は非同期でHMSG_BOOKMARKSYNC_RESULTとして返り、handleMessage側でマージ・再描画する。
		if (listtype == RecordList.TYPE_BOOKMARK && mBookmarkSyncSet) {
			for (int s = 0; s < DEF.MAX_SERVER; s++) {
				if (mServer.getAccessType(s) == DEF.ACCESS_TYPE_SMB) {
					String host = mServer.getHost(s);
					if (!host.isEmpty()) {
						BookmarkSyncClient.pullAll(mActivity, host, s, mHandler, mSharedPreferences);
					}
				}
			}
		}

		// 履歴タブを表示するたびに、設定済みの各SMBサーバーへ最新の履歴一覧を問い合わせる。
		// 結果は非同期でHMSG_HISTORYSYNC_RESULTとして返り、handleMessage側でマージ・再描画する。
		if (listtype == RecordList.TYPE_HISTORY && mHistorySyncSet) {
			for (int s = 0; s < DEF.MAX_SERVER; s++) {
				if (mServer.getAccessType(s) == DEF.ACCESS_TYPE_SMB) {
					String host = mServer.getHost(s);
					if (!host.isEmpty()) {
						HistorySyncClient.pullAll(mActivity, host, s, mHandler, mSharedPreferences);
					}
				}
			}
		}
	}

	/**
	 * 履歴系リストに項目を追加？
	 */
	@Override
	public void onAddBookmark(String name) {
		// 名前の更新
		if (mSelectRecord != null) {
			int listtype = mListScreenView.getListType();
			mSelectRecord.setDispName(name);
			ArrayList<RecordItem> recordList = mListScreenView.getList(listtype);
			if (recordList != null) {
				RecordList.update(recordList, listtype);
			}
			mListScreenView.notifyUpdate(listtype);
		}
	}

	// ファイルリストのキャッシュ削除
	private void DeleteFileListCache(String path, String filename) {
		int logLevel = Logcat.LOG_LEVEL_WARN;
		String name = DEF.relativePath(mActivity, path, filename);
		// 区切りをアンダーバーへ変換
		name = name.replace("\\", "_");
		name = name.replace("/", "_");
		// ファイル名をMD5のハッシュ値へ変換
		String pathcode = DEF.makeCode(name, 0, 0);
		String file = DEF.getBaseDirectory() + "filelist/" + pathcode + ".cache";
		try {
			// ファイルを削除
			new File(file).delete();
		} catch (Exception e) {
			Logcat.e(logLevel, "Delete error.", e);
		}
		String wname;
		wname = name + "_contents";
		pathcode = DEF.makeCode(wname, 0, 0);
		file = DEF.getBaseDirectory() + "filelist/" + pathcode + ".cache";
		try {
			// 目次のファイルを削除
			new File(file).delete();
		} catch (Exception e) {
			Logcat.e(logLevel, "Delete error.", e);
		}
		// 青空文庫のテキストの情報を削除(画像圧縮ファイルの場合に誤動作するのを防ぐため入れた)
		String user = mServer.getUser();
		String pass = mServer.getPass();
		String mUriFilePath;
		if (FileAccess.accessType(mURI) == DEF.ACCESS_TYPE_SAF) {
			// SAFの場合は特例でパスのURLを解決する(これを入れないと値が取り出せない)
			mUriFilePath = mURI + mFileData.getName();
		}
		else {
			mUriFilePath = DEF.relativePath(mActivity, mURI, mPath, mFileData.getName());
		}
		if (mSharedPreferences.getInt(DEF.createUrl(DEF.relativePath(mActivity, mURI, mPath, mFileData.getName()), user, pass) + "#maxpage", DEF.PAGENUMBER_NONE) > 0)	{
			//	未読で無かった場合は青空文庫のテキストの情報を削除
			Editor ed = mSharedPreferences.edit();
			ed.remove(DEF.createUrl(mUriFilePath, user, pass) + "#aozora");
			ed.apply();
		}
		// 圧縮ファイルのパスワード付きの情報を削除(#encryptionを削除する手段がないので一先ずここで削除する)
		Editor ed = mSharedPreferences.edit();
		ed.remove(DEF.createUrl(mUriFilePath, user, pass) + "#encryption");
		ed.apply();
	}

	private static boolean mRecordSwitch = false;
	// 音操作のスイッチを設定(設定保存しないのでFileSelectActivityに間借りする)
	public static void SetRecordSw(boolean sw) {
		mRecordSwitch = sw;
	}
	public static boolean GetRecordSw() {
		return mRecordSwitch;
	}
	public static boolean getSmbMode() {
		boolean sw = SetServerMessageBlockActivity.getSmbMode(mSharedPreferences);
		return sw;
	}

	public static void setDialogSharedData(SharedPreferences sharedPreferences) {
		DialogSharedData bigData = new DialogSharedData();
		// 設定値取得
		for (int i = 0; i < COMMAND_ID.length; i++) {
			bigData.mPageSelectToolbar[i] = DEF.getBoolean(sharedPreferences, DEF.KEY_PAGE_SELECT_TOOLBAR + COMMAND_ID[i], DEFAULT_VALUES[i]);
			bigData.mPageSelectToolbarIndex[i] = DEF.getInt(sharedPreferences, DEF.KEY_PAGE_SELECT_TOOLBAR_INDEX + COMMAND_ID[i], i);
		}
		bigData.mToolbarSize = DEF.getInt(sharedPreferences, DEF.KEY_TOOLBAR_SIZE, DEFAULT_TOOLBAR_SIZE);
		// JSON(文字列)に変換
		jsonDialogString = new Gson().toJson(bigData);
	}
	public static void setTappatternSharedData(SharedPreferences sharedPreferences) {
		TappatternSharedData bigData = new TappatternSharedData();
		// 設定値取得
		bigData.mTapPatENum = DEF.getInt(sharedPreferences, DEF.KEY_TAP_E_PATTERN_NUMBER, 0);
		// パターン1
		bigData.mTapPate0101 = DEF.getInt(sharedPreferences, DEF.KEY_TAP_PATTERN_E_01_01, DEF.TAP_PATTERN_E01_DEFAULT_01);
		bigData.mTapPate0102 = DEF.getInt(sharedPreferences, DEF.KEY_TAP_PATTERN_E_01_02, DEF.TAP_PATTERN_E01_DEFAULT_02);
		bigData.mTapPate0103 = DEF.getInt(sharedPreferences, DEF.KEY_TAP_PATTERN_E_01_03, DEF.TAP_PATTERN_E01_DEFAULT_03);
		bigData.mTapPate0104 = DEF.getInt(sharedPreferences, DEF.KEY_TAP_PATTERN_E_01_04, DEF.TAP_PATTERN_E01_DEFAULT_04);
		// パターン2
		bigData.mTapPate0201 = DEF.getInt(sharedPreferences, DEF.KEY_TAP_PATTERN_E_02_01, DEF.TAP_PATTERN_E02_DEFAULT_01);
		bigData.mTapPate0202 = DEF.getInt(sharedPreferences, DEF.KEY_TAP_PATTERN_E_02_02, DEF.TAP_PATTERN_E02_DEFAULT_02);
		bigData.mTapPate0203 = DEF.getInt(sharedPreferences, DEF.KEY_TAP_PATTERN_E_02_03, DEF.TAP_PATTERN_E02_DEFAULT_03);
		bigData.mTapPate0204 = DEF.getInt(sharedPreferences, DEF.KEY_TAP_PATTERN_E_02_04, DEF.TAP_PATTERN_E02_DEFAULT_04);
		bigData.mTapPate0205 = DEF.getInt(sharedPreferences, DEF.KEY_TAP_PATTERN_E_02_05, DEF.TAP_PATTERN_E02_DEFAULT_05);
		bigData.mTapPate0206 = DEF.getInt(sharedPreferences, DEF.KEY_TAP_PATTERN_E_02_06, DEF.TAP_PATTERN_E02_DEFAULT_06);
		// パターン3
		bigData.mTapPate0301 = DEF.getInt(sharedPreferences, DEF.KEY_TAP_PATTERN_E_03_01, DEF.TAP_PATTERN_E03_DEFAULT_01);
		bigData.mTapPate0302 = DEF.getInt(sharedPreferences, DEF.KEY_TAP_PATTERN_E_03_02, DEF.TAP_PATTERN_E03_DEFAULT_02);
		bigData.mTapPate0303 = DEF.getInt(sharedPreferences, DEF.KEY_TAP_PATTERN_E_03_03, DEF.TAP_PATTERN_E03_DEFAULT_03);
		bigData.mTapPate0304 = DEF.getInt(sharedPreferences, DEF.KEY_TAP_PATTERN_E_03_04, DEF.TAP_PATTERN_E03_DEFAULT_04);
		bigData.mTapPate0305 = DEF.getInt(sharedPreferences, DEF.KEY_TAP_PATTERN_E_03_05, DEF.TAP_PATTERN_E03_DEFAULT_05);
		bigData.mTapPate0306 = DEF.getInt(sharedPreferences, DEF.KEY_TAP_PATTERN_E_03_06, DEF.TAP_PATTERN_E03_DEFAULT_06);
		// パターン4
		bigData.mTapPate0401 = DEF.getInt(sharedPreferences, DEF.KEY_TAP_PATTERN_E_04_01, DEF.TAP_PATTERN_E04_DEFAULT_01);
		bigData.mTapPate0402 = DEF.getInt(sharedPreferences, DEF.KEY_TAP_PATTERN_E_04_02, DEF.TAP_PATTERN_E04_DEFAULT_02);
		bigData.mTapPate0403 = DEF.getInt(sharedPreferences, DEF.KEY_TAP_PATTERN_E_04_03, DEF.TAP_PATTERN_E04_DEFAULT_03);
		bigData.mTapPate0404 = DEF.getInt(sharedPreferences, DEF.KEY_TAP_PATTERN_E_04_04, DEF.TAP_PATTERN_E04_DEFAULT_04);
		bigData.mTapPate0405 = DEF.getInt(sharedPreferences, DEF.KEY_TAP_PATTERN_E_04_05, DEF.TAP_PATTERN_E04_DEFAULT_05);
		bigData.mTapPate0406 = DEF.getInt(sharedPreferences, DEF.KEY_TAP_PATTERN_E_04_06, DEF.TAP_PATTERN_E04_DEFAULT_06);
		bigData.mTapPate0407 = DEF.getInt(sharedPreferences, DEF.KEY_TAP_PATTERN_E_04_07, DEF.TAP_PATTERN_E04_DEFAULT_07);
		bigData.mTapPate0408 = DEF.getInt(sharedPreferences, DEF.KEY_TAP_PATTERN_E_04_08, DEF.TAP_PATTERN_E04_DEFAULT_08);
		bigData.mTapPate0409 = DEF.getInt(sharedPreferences, DEF.KEY_TAP_PATTERN_E_04_09, DEF.TAP_PATTERN_E04_DEFAULT_09);
		// パターン5
		bigData.mTapPate0501 = DEF.getInt(sharedPreferences, DEF.KEY_TAP_PATTERN_E_05_01, DEF.TAP_PATTERN_E05_DEFAULT_01);
		bigData.mTapPate0502 = DEF.getInt(sharedPreferences, DEF.KEY_TAP_PATTERN_E_05_02, DEF.TAP_PATTERN_E05_DEFAULT_02);
		bigData.mTapPate0503 = DEF.getInt(sharedPreferences, DEF.KEY_TAP_PATTERN_E_05_03, DEF.TAP_PATTERN_E05_DEFAULT_03);
		bigData.mTapPate0504 = DEF.getInt(sharedPreferences, DEF.KEY_TAP_PATTERN_E_05_04, DEF.TAP_PATTERN_E05_DEFAULT_04);
		bigData.mTapPate0505 = DEF.getInt(sharedPreferences, DEF.KEY_TAP_PATTERN_E_05_05, DEF.TAP_PATTERN_E05_DEFAULT_05);
		bigData.mTapPate0506 = DEF.getInt(sharedPreferences, DEF.KEY_TAP_PATTERN_E_05_06, DEF.TAP_PATTERN_E05_DEFAULT_06);
		bigData.mTapPate0507 = DEF.getInt(sharedPreferences, DEF.KEY_TAP_PATTERN_E_05_07, DEF.TAP_PATTERN_E05_DEFAULT_07);
		bigData.mTapPate0508 = DEF.getInt(sharedPreferences, DEF.KEY_TAP_PATTERN_E_05_08, DEF.TAP_PATTERN_E05_DEFAULT_08);
		bigData.mTapPate0509 = DEF.getInt(sharedPreferences, DEF.KEY_TAP_PATTERN_E_05_09, DEF.TAP_PATTERN_E05_DEFAULT_09);
		bigData.mTapPate0510 = DEF.getInt(sharedPreferences, DEF.KEY_TAP_PATTERN_E_05_10, DEF.TAP_PATTERN_E05_DEFAULT_10);
		bigData.mTapPate0511 = DEF.getInt(sharedPreferences, DEF.KEY_TAP_PATTERN_E_05_11, DEF.TAP_PATTERN_E05_DEFAULT_11);
		// パターン6
		bigData.mTapPate0601 = DEF.getInt(sharedPreferences, DEF.KEY_TAP_PATTERN_E_06_01, DEF.TAP_PATTERN_E06_DEFAULT_01);
		bigData.mTapPate0602 = DEF.getInt(sharedPreferences, DEF.KEY_TAP_PATTERN_E_06_02, DEF.TAP_PATTERN_E06_DEFAULT_02);
		bigData.mTapPate0603 = DEF.getInt(sharedPreferences, DEF.KEY_TAP_PATTERN_E_06_03, DEF.TAP_PATTERN_E06_DEFAULT_03);
		bigData.mTapPate0604 = DEF.getInt(sharedPreferences, DEF.KEY_TAP_PATTERN_E_06_04, DEF.TAP_PATTERN_E06_DEFAULT_04);
		bigData.mTapPate0605 = DEF.getInt(sharedPreferences, DEF.KEY_TAP_PATTERN_E_06_05, DEF.TAP_PATTERN_E06_DEFAULT_05);
		// パターン7
		bigData.mTapPate0701 = DEF.getInt(sharedPreferences, DEF.KEY_TAP_PATTERN_E_07_01, DEF.TAP_PATTERN_E07_DEFAULT_01);
		bigData.mTapPate0702 = DEF.getInt(sharedPreferences, DEF.KEY_TAP_PATTERN_E_07_02, DEF.TAP_PATTERN_E07_DEFAULT_02);
		bigData.mTapPate0703 = DEF.getInt(sharedPreferences, DEF.KEY_TAP_PATTERN_E_07_03, DEF.TAP_PATTERN_E07_DEFAULT_03);
		bigData.mTapPate0704 = DEF.getInt(sharedPreferences, DEF.KEY_TAP_PATTERN_E_07_04, DEF.TAP_PATTERN_E07_DEFAULT_04);
		bigData.mTapPate0705 = DEF.getInt(sharedPreferences, DEF.KEY_TAP_PATTERN_E_07_05, DEF.TAP_PATTERN_E07_DEFAULT_05);
		bigData.mTapPate0706 = DEF.getInt(sharedPreferences, DEF.KEY_TAP_PATTERN_E_07_06, DEF.TAP_PATTERN_E07_DEFAULT_06);
		bigData.mTapPate0707 = DEF.getInt(sharedPreferences, DEF.KEY_TAP_PATTERN_E_07_07, DEF.TAP_PATTERN_E07_DEFAULT_07);
		// パターン8
		bigData.mTapPate0801 = DEF.getInt(sharedPreferences, DEF.KEY_TAP_PATTERN_E_08_01, DEF.TAP_PATTERN_E08_DEFAULT_01);
		bigData.mTapPate0802 = DEF.getInt(sharedPreferences, DEF.KEY_TAP_PATTERN_E_08_02, DEF.TAP_PATTERN_E08_DEFAULT_02);
		bigData.mTapPate0803 = DEF.getInt(sharedPreferences, DEF.KEY_TAP_PATTERN_E_08_03, DEF.TAP_PATTERN_E08_DEFAULT_03);
		bigData.mTapPate0804 = DEF.getInt(sharedPreferences, DEF.KEY_TAP_PATTERN_E_08_04, DEF.TAP_PATTERN_E08_DEFAULT_04);
		bigData.mTapPate0805 = DEF.getInt(sharedPreferences, DEF.KEY_TAP_PATTERN_E_08_05, DEF.TAP_PATTERN_E08_DEFAULT_05);
		// パターン9
		bigData.mTapPate0901 = DEF.getInt(sharedPreferences, DEF.KEY_TAP_PATTERN_E_09_01, DEF.TAP_PATTERN_E09_DEFAULT_01);
		bigData.mTapPate0902 = DEF.getInt(sharedPreferences, DEF.KEY_TAP_PATTERN_E_09_02, DEF.TAP_PATTERN_E09_DEFAULT_02);
		bigData.mTapPate0903 = DEF.getInt(sharedPreferences, DEF.KEY_TAP_PATTERN_E_09_03, DEF.TAP_PATTERN_E09_DEFAULT_03);
		bigData.mTapPate0904 = DEF.getInt(sharedPreferences, DEF.KEY_TAP_PATTERN_E_09_04, DEF.TAP_PATTERN_E09_DEFAULT_04);
		bigData.mTapPate0905 = DEF.getInt(sharedPreferences, DEF.KEY_TAP_PATTERN_E_09_05, DEF.TAP_PATTERN_E09_DEFAULT_05);
		bigData.mTapPate0906 = DEF.getInt(sharedPreferences, DEF.KEY_TAP_PATTERN_E_09_06, DEF.TAP_PATTERN_E09_DEFAULT_06);
		bigData.mTapPate0907 = DEF.getInt(sharedPreferences, DEF.KEY_TAP_PATTERN_E_09_07, DEF.TAP_PATTERN_E09_DEFAULT_07);
		// JSON(文字列)に変換
		jsonTappatternString = new Gson().toJson(bigData);
	}
	public static void setCustomKeySharedData(SharedPreferences sharedPreferences) {
		CustomKeySharedData bigData = new CustomKeySharedData();
		// 設定値取得
		bigData.mCustomkeytitle01 = sharedPreferences.getString(DEF.KEY_CUSTOMKEY_TITLE_01, "");
		bigData.mCustomkeytitle02 = sharedPreferences.getString(DEF.KEY_CUSTOMKEY_TITLE_02, "");
		bigData.mCustomkeytitle03 = sharedPreferences.getString(DEF.KEY_CUSTOMKEY_TITLE_03, "");
		bigData.mCustomkeytitle04 = sharedPreferences.getString(DEF.KEY_CUSTOMKEY_TITLE_04, "");
		bigData.mCustomkeytitle05 = sharedPreferences.getString(DEF.KEY_CUSTOMKEY_TITLE_05, "");
		bigData.mCustomkeytitle06 = sharedPreferences.getString(DEF.KEY_CUSTOMKEY_TITLE_06, "");
		bigData.mCustomkeytitle07 = sharedPreferences.getString(DEF.KEY_CUSTOMKEY_TITLE_07, "");
		bigData.mCustomkeytitle08 = sharedPreferences.getString(DEF.KEY_CUSTOMKEY_TITLE_08, "");
		bigData.mCustomkeytitle09 = sharedPreferences.getString(DEF.KEY_CUSTOMKEY_TITLE_09, "");
		bigData.mCustomkeytitle10 = sharedPreferences.getString(DEF.KEY_CUSTOMKEY_TITLE_10, "");
		bigData.mCustomkeycode01 = DEF.getInt(sharedPreferences, DEF.KEY_CUSTOMKEY_CODE_01, 0);
		bigData.mCustomkeycode02 = DEF.getInt(sharedPreferences, DEF.KEY_CUSTOMKEY_CODE_02, 0);
		bigData.mCustomkeycode03 = DEF.getInt(sharedPreferences, DEF.KEY_CUSTOMKEY_CODE_03, 0);
		bigData.mCustomkeycode04 = DEF.getInt(sharedPreferences, DEF.KEY_CUSTOMKEY_CODE_04, 0);
		bigData.mCustomkeycode05 = DEF.getInt(sharedPreferences, DEF.KEY_CUSTOMKEY_CODE_05, 0);
		bigData.mCustomkeycode06 = DEF.getInt(sharedPreferences, DEF.KEY_CUSTOMKEY_CODE_06, 0);
		bigData.mCustomkeycode07 = DEF.getInt(sharedPreferences, DEF.KEY_CUSTOMKEY_CODE_07, 0);
		bigData.mCustomkeycode08 = DEF.getInt(sharedPreferences, DEF.KEY_CUSTOMKEY_CODE_08, 0);
		bigData.mCustomkeycode09 = DEF.getInt(sharedPreferences, DEF.KEY_CUSTOMKEY_CODE_09, 0);
		bigData.mCustomkeycode10 = DEF.getInt(sharedPreferences, DEF.KEY_CUSTOMKEY_CODE_10, 0);
		// JSON(文字列)に変換
		jsonCustomkeyString = new Gson().toJson(bigData);
	}
	public static void setEpubWebViewData(SharedPreferences sharedPreferences) {
		// 設定の読み込み
		SetCommonActivity.loadSettings(sharedPreferences);
		// パラメータの数が膨大なのでJSON(文字列)へ変換する
		EpubWebViewSharedData bigData = new EpubWebViewSharedData();
		// 設定値取得
		bigData.mDispMode = SetEpubActivity.getInitView(sharedPreferences); // 表示モード(DUAL/HALF/SERIAL)
		bigData.mNotice = SetEpubActivity.getNotice(sharedPreferences);
		bigData.mForceNotice = SetCommonActivity.getForceHideStatusBar(sharedPreferences);
		bigData.mNoSleep = SetEpubActivity.getNoSleep(sharedPreferences);
		bigData.mImmEnable = SetImageTextDetailActivity.getImmEnable(sharedPreferences);
		bigData.mImmForce = SetCommonActivity.getForceHideNavigationBar(sharedPreferences);
		bigData.mTextColor = SetImageTextColorActivity.getTvtColor(sharedPreferences);
		bigData.mBackColor = SetImageTextColorActivity.getTvbColor(sharedPreferences);
		bigData.mGradColor = SetImageTextColorActivity.getTvgColor(sharedPreferences);
		bigData.mGradation = SetImageTextColorActivity.getGradation(sharedPreferences);
		bigData.mSrchColor = SetImageTextColorActivity.getHitColor(sharedPreferences);
		bigData.mMgnColor = SetImageTextColorActivity.getTxtMgnColor(sharedPreferences);
		bigData.mTopColor1 = SetImageTextColorActivity.getTxtGuiColor(sharedPreferences);
		// 時刻と充電表示有無
		bigData.mTimeDisp = SetImageActivity.getTimeDisp(sharedPreferences);
		// 時刻と充電表示書式
		bigData.mTimeFormat = SetImageActivity.getTimeFormat(sharedPreferences);
		// 時刻と充電表示位置
		bigData.mTimePos = SetImageActivity.getTimePos(sharedPreferences);
		// 時刻と充電表示サイズ
		bigData.mTimeSize = DEF.calcPnumSizePix(SetImageActivity.getTimeSize(sharedPreferences), mDensity); 
		// 時刻と充電表示色
		bigData.mTimeColor = SetImageActivity.getTimeColor(sharedPreferences);
		// 戻るキーで確認メッセージ
		bigData.mConfirmBack = SetImageText.getConfirmBack(sharedPreferences);	
		bigData.mClickArea = DEF.calcClickAreaPix(SetImageTextDetailActivity.getClickArea(sharedPreferences), mDensity);
		bigData.mPageSelect = SetImageText.getTxPageSelect(sharedPreferences);
		bigData.mPageRange = DEF.calcPageRangePix(SetImageTextDetailActivity.getPageRange(sharedPreferences), mDensity);
		bigData.mOldMenu = SetImageTextDetailActivity.getOldMenu(sharedPreferences);
		bigData.mBottomFile = SetImageTextDetailActivity.getBottomFile(sharedPreferences);
		bigData.mChgPage = SetImageText.getChgPage(sharedPreferences);
		bigData.mChgPageKey = SetImageText.getChgPageKey(sharedPreferences);
		// タップパターン
		bigData.mTapPattern = SetImageText.getTapPattern(sharedPreferences);
		// タップの比率
		bigData.mTapRate = SetImageText.getTapRate(sharedPreferences);
		bigData.mTapScrl = SetImageText.getTapScrl(sharedPreferences);
		// 音量キー操作
		bigData.mVolKeyMode = SetImageText.getVolKey(sharedPreferences);
		bigData.mNoiseScrl = DEF.calcScrlSpeedPix(SetNoiseActivity.getNoiseScrl(sharedPreferences), mDensity);
		bigData.mNoiseUnder = DEF.calcNoiseLevel(SetNoiseActivity.getNoiseUnder(sharedPreferences));
		bigData.mNoiseOver = DEF.calcNoiseLevel(SetNoiseActivity.getNoiseOver(sharedPreferences));
		bigData.mNoiseLevel = SetNoiseActivity.getNoiseLevel(sharedPreferences);
		bigData.mNoiseDec = SetNoiseActivity.getNoiseDec(sharedPreferences);
		bigData.mLastMsg = SetImageText.getLastPage(sharedPreferences);
		bigData.mVibFlag = SetImageText.getVibFlag(sharedPreferences);
		bigData.mFlickPage = SetImageText.getFlickPage(sharedPreferences);
		bigData.mFlickEdge = SetImageText.getFlickEdge(sharedPreferences);
		bigData.mFontText = SetEpubActivity.getFontText(sharedPreferences);
		bigData.mFontBody = SetEpubActivity.getFontBody(sharedPreferences);
		bigData.mFontInfo = SetEpubActivity.getFontInfo(sharedPreferences);
		bigData.mMarginW = SetEpubActivity.getMarginW(sharedPreferences);
		bigData.mMarginH = SetEpubActivity.getMarginH(sharedPreferences);
		bigData.mDisableTextInfo = SetEpubActivity.getDisableTextInfo(sharedPreferences);
		bigData.mTextFrame = SetEpubActivity.getTextFrame(sharedPreferences);
		bigData.mDisablePageButton = SetTextActivity.getDisablePageButton(sharedPreferences);
		bigData.mScaleValiable = SetEpubActivity.getTextSizeVariable(sharedPreferences);
		bigData.mTxtColor = SetFileColorActivity.getEvtColor(sharedPreferences);
		bigData.mBakColor = SetFileColorActivity.getEvbColor(sharedPreferences);
		bigData.mFixBodyColor = SetEpubActivity.getTextColorFix(sharedPreferences);
		bigData.mFixBackgroundColor = SetEpubActivity.getTextBakColorFix(sharedPreferences);
		// 画面が裏に入った場合にリスト一覧へ戻る
		bigData.mReturnListView = SetImageText.getReturnListView(mSharedPreferences);
		bigData.mViewRota = SetEpubActivity.getViewRota(sharedPreferences);
		bigData.mRevtRota = SetCommonActivity.getReverseRotate(sharedPreferences);
		bigData.mGetRotateBtn = DEF.RotateBtnList[SetCommonActivity.getRotateBtn(sharedPreferences)];
		bigData.mNoCache = SetEpubActivity.getNoCache(sharedPreferences);
		bigData.mHorizontalWriting = SetEpubActivity.getHorizontalWriting(sharedPreferences);
		bigData.fontname = SetEpubActivity.getFontName(sharedPreferences);
		for (int i = 0; i < DEF.KEY_CODE_CUSTOM_MAX; i++) {
			bigData.mLoadCustomkeyCode[i] = TouchPanelView.LoadCustomkeyCode(sharedPreferences, i);
		}
		for (int i = 0; i < (DEF.KEYCODE_INDEX.length + DEF.KEY_CODE_CUSTOM_MAX); i++) {
			bigData.mGetHardwareKeySetData[i] = SetHardwareEpubWebViewKeyActivity.GetHardwareKeySetData(sharedPreferences, i + 1);
		}
		bigData.mRBSort = sharedPreferences.getInt("RBSort", 0);
		bigData.mStatusAreaRange = (int)(mActivity.getResources().getDisplayMetrics().density * SetImageTextDetailActivity.getStatusArea(sharedPreferences));
		bigData.mNavigationAreaRange = (int)(mActivity.getResources().getDisplayMetrics().density * SetImageTextDetailActivity.getNavigationArea(sharedPreferences));
		bigData.mCornerTouchLimitEnable = SetEpubActivity.getCornerTouchLimitEnable(sharedPreferences);
		bigData.mCornerTouchHLimit = SetEpubActivity.getCornerTouchHLimit(sharedPreferences);
		bigData.mDisplayScale = (SetEpubActivity.getImageDialogDisplayScaleEnable(sharedPreferences)) ? SetEpubActivity.getImageDialogDisplayScale(sharedPreferences) + 50 : 100;
		bigData.mDisplayScaleEnable = SetEpubActivity.getImageDialogDisplayScaleEnable(sharedPreferences);
		// JSON(文字列)に変換
		jsonEpubWebviewString = new Gson().toJson(bigData);
	}
	public static String getJsonEpubWebviewData() {
		return jsonEpubWebviewString;
	}
	public static String getJsonDialogData() {
		return jsonDialogString;
	}
	public static String getJsonTappatternData() {
		return jsonTappatternString;
	}
	public static String getJsonCustomkeyData() {
		return jsonCustomkeyString;
	}
	public static void ReadDialogSetting(SharedPreferences sharedPreferences, String jsonString) {
		// 設定値取得
		DialogSharedData bigData = new Gson().fromJson(jsonString, DialogSharedData.class);
		if (bigData != null) {
			// 設定値を共有リファレンスへ書き込む
			SharedPreferences.Editor ed = sharedPreferences.edit();
			ed.putInt(DEF.KEY_TOOLBAR_SIZE, bigData.mToolbarSize);
			for (int i = 0; i < COMMAND_ID.length; i++) {
				ed.putBoolean(DEF.KEY_PAGE_SELECT_TOOLBAR + COMMAND_ID[i], bigData.mPageSelectToolbar[i]);
				ed.putInt(DEF.KEY_PAGE_SELECT_TOOLBAR_INDEX + COMMAND_ID[i], bigData.mPageSelectToolbarIndex[i]);
			}
			ed.apply();
		}
	}
	public static void ReadTappatternSetting(SharedPreferences sharedPreferences, String jsonString) {
		// 設定値取得
		TappatternSharedData bigData = new Gson().fromJson(jsonString, TappatternSharedData.class);
		if (bigData != null) {
			// 設定値を共有リファレンスへ書き込む
			SharedPreferences.Editor ed = sharedPreferences.edit();
			ed.putInt(DEF.KEY_TAP_E_PATTERN_NUMBER, bigData.mTapPatENum);
			// パターン2
			ed.putInt(DEF.KEY_TAP_PATTERN_E_01_01, bigData.mTapPate0101);
			ed.putInt(DEF.KEY_TAP_PATTERN_E_01_02, bigData.mTapPate0102);
			ed.putInt(DEF.KEY_TAP_PATTERN_E_01_03, bigData.mTapPate0103);
			ed.putInt(DEF.KEY_TAP_PATTERN_E_01_04, bigData.mTapPate0104);
			// パターン3
			ed.putInt(DEF.KEY_TAP_PATTERN_E_02_01, bigData.mTapPate0201);
			ed.putInt(DEF.KEY_TAP_PATTERN_E_02_02, bigData.mTapPate0202);
			ed.putInt(DEF.KEY_TAP_PATTERN_E_02_03, bigData.mTapPate0203);
			ed.putInt(DEF.KEY_TAP_PATTERN_E_02_04, bigData.mTapPate0204);
			ed.putInt(DEF.KEY_TAP_PATTERN_E_02_05, bigData.mTapPate0205);
			ed.putInt(DEF.KEY_TAP_PATTERN_E_02_06, bigData.mTapPate0206);
			// パターン1
			ed.putInt(DEF.KEY_TAP_PATTERN_E_03_01, bigData.mTapPate0301);
			ed.putInt(DEF.KEY_TAP_PATTERN_E_03_02, bigData.mTapPate0302);
			ed.putInt(DEF.KEY_TAP_PATTERN_E_03_03, bigData.mTapPate0303);
			ed.putInt(DEF.KEY_TAP_PATTERN_E_03_04, bigData.mTapPate0304);
			ed.putInt(DEF.KEY_TAP_PATTERN_E_03_05, bigData.mTapPate0305);
			ed.putInt(DEF.KEY_TAP_PATTERN_E_03_06, bigData.mTapPate0306);
			// パターン4
			ed.putInt(DEF.KEY_TAP_PATTERN_E_04_01, bigData.mTapPate0401);
			ed.putInt(DEF.KEY_TAP_PATTERN_E_04_02, bigData.mTapPate0402);
			ed.putInt(DEF.KEY_TAP_PATTERN_E_04_03, bigData.mTapPate0403);
			ed.putInt(DEF.KEY_TAP_PATTERN_E_04_04, bigData.mTapPate0404);
			ed.putInt(DEF.KEY_TAP_PATTERN_E_04_05, bigData.mTapPate0405);
			ed.putInt(DEF.KEY_TAP_PATTERN_E_04_06, bigData.mTapPate0406);
			ed.putInt(DEF.KEY_TAP_PATTERN_E_04_07, bigData.mTapPate0407);
			ed.putInt(DEF.KEY_TAP_PATTERN_E_04_08, bigData.mTapPate0408);
			ed.putInt(DEF.KEY_TAP_PATTERN_E_04_09, bigData.mTapPate0409);
			// パターン5
			ed.putInt(DEF.KEY_TAP_PATTERN_E_05_01, bigData.mTapPate0501);
			ed.putInt(DEF.KEY_TAP_PATTERN_E_05_02, bigData.mTapPate0502);
			ed.putInt(DEF.KEY_TAP_PATTERN_E_05_03, bigData.mTapPate0503);
			ed.putInt(DEF.KEY_TAP_PATTERN_E_05_04, bigData.mTapPate0504);
			ed.putInt(DEF.KEY_TAP_PATTERN_E_05_05, bigData.mTapPate0505);
			ed.putInt(DEF.KEY_TAP_PATTERN_E_05_06, bigData.mTapPate0506);
			ed.putInt(DEF.KEY_TAP_PATTERN_E_05_07, bigData.mTapPate0507);
			ed.putInt(DEF.KEY_TAP_PATTERN_E_05_08, bigData.mTapPate0508);
			ed.putInt(DEF.KEY_TAP_PATTERN_E_05_09, bigData.mTapPate0509);
			ed.putInt(DEF.KEY_TAP_PATTERN_E_05_10, bigData.mTapPate0510);
			ed.putInt(DEF.KEY_TAP_PATTERN_E_05_11, bigData.mTapPate0511);
			// パターン6
			ed.putInt(DEF.KEY_TAP_PATTERN_E_06_01, bigData.mTapPate0601);
			ed.putInt(DEF.KEY_TAP_PATTERN_E_06_02, bigData.mTapPate0602);
			ed.putInt(DEF.KEY_TAP_PATTERN_E_06_03, bigData.mTapPate0603);
			ed.putInt(DEF.KEY_TAP_PATTERN_E_06_04, bigData.mTapPate0604);
			ed.putInt(DEF.KEY_TAP_PATTERN_E_06_05, bigData.mTapPate0605);
			// パターン7
			ed.putInt(DEF.KEY_TAP_PATTERN_E_07_01, bigData.mTapPate0701);
			ed.putInt(DEF.KEY_TAP_PATTERN_E_07_02, bigData.mTapPate0702);
			ed.putInt(DEF.KEY_TAP_PATTERN_E_07_03, bigData.mTapPate0703);
			ed.putInt(DEF.KEY_TAP_PATTERN_E_07_04, bigData.mTapPate0704);
			ed.putInt(DEF.KEY_TAP_PATTERN_E_07_05, bigData.mTapPate0705);
			ed.putInt(DEF.KEY_TAP_PATTERN_E_07_06, bigData.mTapPate0706);
			ed.putInt(DEF.KEY_TAP_PATTERN_E_07_07, bigData.mTapPate0707);
			// パターン8
			ed.putInt(DEF.KEY_TAP_PATTERN_E_08_01, bigData.mTapPate0801);
			ed.putInt(DEF.KEY_TAP_PATTERN_E_08_02, bigData.mTapPate0802);
			ed.putInt(DEF.KEY_TAP_PATTERN_E_08_03, bigData.mTapPate0803);
			ed.putInt(DEF.KEY_TAP_PATTERN_E_08_04, bigData.mTapPate0804);
			ed.putInt(DEF.KEY_TAP_PATTERN_E_08_05, bigData.mTapPate0805);
			// パターン9
			ed.putInt(DEF.KEY_TAP_PATTERN_E_09_01, bigData.mTapPate0901);
			ed.putInt(DEF.KEY_TAP_PATTERN_E_09_02, bigData.mTapPate0902);
			ed.putInt(DEF.KEY_TAP_PATTERN_E_09_03, bigData.mTapPate0903);
			ed.putInt(DEF.KEY_TAP_PATTERN_E_09_04, bigData.mTapPate0904);
			ed.putInt(DEF.KEY_TAP_PATTERN_E_09_05, bigData.mTapPate0905);
			ed.putInt(DEF.KEY_TAP_PATTERN_E_09_06, bigData.mTapPate0906);
			ed.putInt(DEF.KEY_TAP_PATTERN_E_09_07, bigData.mTapPate0907);
			ed.apply();
		}
	}
	public static void ReadCustomKeySetting(SharedPreferences sharedPreferences, String jsonString) {
		// 設定値取得
		CustomKeySharedData bigData = new Gson().fromJson(jsonString, CustomKeySharedData.class);
		if (bigData != null) {
			// 設定値を共有リファレンスへ書き込む
			SharedPreferences.Editor ed = sharedPreferences.edit();
			ed.putString(DEF.KEY_CUSTOMKEY_TITLE_01, bigData.mCustomkeytitle01);
			ed.putString(DEF.KEY_CUSTOMKEY_TITLE_02, bigData.mCustomkeytitle02);
			ed.putString(DEF.KEY_CUSTOMKEY_TITLE_03, bigData.mCustomkeytitle03);
			ed.putString(DEF.KEY_CUSTOMKEY_TITLE_04, bigData.mCustomkeytitle04);
			ed.putString(DEF.KEY_CUSTOMKEY_TITLE_05, bigData.mCustomkeytitle05);
			ed.putString(DEF.KEY_CUSTOMKEY_TITLE_06, bigData.mCustomkeytitle06);
			ed.putString(DEF.KEY_CUSTOMKEY_TITLE_07, bigData.mCustomkeytitle07);
			ed.putString(DEF.KEY_CUSTOMKEY_TITLE_08, bigData.mCustomkeytitle08);
			ed.putString(DEF.KEY_CUSTOMKEY_TITLE_09, bigData.mCustomkeytitle09);
			ed.putString(DEF.KEY_CUSTOMKEY_TITLE_10, bigData.mCustomkeytitle10);
			ed.putInt(DEF.KEY_CUSTOMKEY_CODE_01, bigData.mCustomkeycode01);
			ed.putInt(DEF.KEY_CUSTOMKEY_CODE_02, bigData.mCustomkeycode02);
			ed.putInt(DEF.KEY_CUSTOMKEY_CODE_03, bigData.mCustomkeycode03);
			ed.putInt(DEF.KEY_CUSTOMKEY_CODE_04, bigData.mCustomkeycode04);
			ed.putInt(DEF.KEY_CUSTOMKEY_CODE_05, bigData.mCustomkeycode05);
			ed.putInt(DEF.KEY_CUSTOMKEY_CODE_06, bigData.mCustomkeycode06);
			ed.putInt(DEF.KEY_CUSTOMKEY_CODE_07, bigData.mCustomkeycode07);
			ed.putInt(DEF.KEY_CUSTOMKEY_CODE_08, bigData.mCustomkeycode08);
			ed.putInt(DEF.KEY_CUSTOMKEY_CODE_09, bigData.mCustomkeycode09);
			ed.putInt(DEF.KEY_CUSTOMKEY_CODE_10, bigData.mCustomkeycode10);
			ed.apply();
		}
	}

	public static boolean getSkipSortFilelist() {
		return mSkipSortFilelist;
	}

	public static boolean getBookmarkSyncSet() {
		return mBookmarkSyncSet;
	}
	public static boolean getReadPositionSyncSet() {
		return mReadPositionSyncSet;
	}
	public static boolean getHistorySyncSet() {
		return mHistorySyncSet;
	}
	public static boolean getLibrarySyncSet() {
		return mLibrarySyncSet;
	}
	public static boolean getEverythingSet() {
		return mEverythingSet;
	}
	public static boolean getResolvePageKey() {
		return mResolvePageKey;
	}
	public static boolean getLoadWithFallback() {
		return mLoadWithFallback;
	}

	// バックグラウンドでサーバーサービスを起動するメソッド
	private void startWebServerService() {
		Intent intent = new Intent(this, WebServerService.class);
		intent.putExtra("PORT", SetWebServerActivity.getWebserverPort(mSharedPreferences));
		intent.putExtra("PATH", SetWebServerActivity.getWebserverPath(mSharedPreferences));
		intent.putExtra("BULKDOWNLOAD", SetWebServerActivity.getBulkDownload(mSharedPreferences));
		intent.putExtra("POPUPIMAGE", SetWebServerActivity.getPopupImage(mSharedPreferences));
		if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
			// Android 8.0以降はフォアグラウンドサービス専用の起動メソッドを使用
			startForegroundService(intent);
		}
		else {
			startService(intent);
		}
		mWebServerEnable = true;
		android.widget.Toast.makeText(this, R.string.StartWebServer, android.widget.Toast.LENGTH_SHORT).show();
	}

	// バックグラウンドサーバーを停止するメソッド
	private void stopWebServerService() {
		Intent intent = new Intent(this, WebServerService.class);
		stopService(intent);
		android.widget.Toast.makeText(this, R.string.StopWebServer, android.widget.Toast.LENGTH_SHORT).show();
		mWebServerEnable = false;
	}

	public static String getPath() {
		int mNowSelect = mServer.getSelect();
		mServer.select(DEF.INDEX_LOCAL);
		String mNewPath = mServer.getPath();
		mServer.select(mNowSelect);
		return mNewPath;
	}

	public static boolean getWebServerEnable() {
		return mWebServerEnable;
	}
	public static void setWebServerEnable(boolean value) {
		mWebServerEnable = value;
	}
	public static boolean getWebServerIcon() {
		return mWebServerIcon;
	}
	public static boolean getSearchSettingIcon() {
		return mSearchSettingIcon;
	}
	private void setServerPortPassiveMode(ServerSelect server) {
		FileAccess.setServerPort(server.getPort());
		FileAccess.setPassiveMode(server.getPasv());
	}
	// 設定を検索した結果でタップした項目へスクロール移動させる
	private void setPreferenceScannerHelper() {
		PreferenceScannerHelper.showPreferenceScanDialog(this, (selectedKey, activityClass) -> {
			Intent intent = new Intent(this, activityClass);
			// どの項目にスクロール移動するかを渡す
			if (intent != null) {
				intent.putExtra("target_key", selectedKey);
				startActivity(intent);
			}
		});
	}

}
