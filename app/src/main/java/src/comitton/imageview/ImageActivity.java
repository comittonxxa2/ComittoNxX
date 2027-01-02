package src.comitton.imageview;

import java.io.File;
import java.io.FileOutputStream;
import java.io.OutputStream;
import java.text.SimpleDateFormat;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;

import jp.dip.muracoro.comittonx.R;
import src.comitton.common.ExternalFilterData;
import src.comitton.common.Logcat;
import src.comitton.config.SetFileColorActivity;
import src.comitton.cropimageview.CropImageActivity;
import src.comitton.dialog.CustomNoneProgressDialog;
import src.comitton.dialog.DelayedProgressHelper;
import src.comitton.dialog.FloatingIconDialog;
import src.comitton.dialog.FloatingIconDialog.FloatingIconListenerInterface;
import src.comitton.dialog.ToolbarDialog;
import src.comitton.helpview.HelpActivity;
import src.comitton.common.DEF;
import src.comitton.config.SetCacheActivity;
import src.comitton.config.SetCommonActivity;
import src.comitton.config.SetConfigActivity;
import src.comitton.config.SetEpubActivity;
import src.comitton.config.SetImageActivity;
import src.comitton.config.SetMarginCutActivity;
import src.comitton.config.SetImageDetailActivity;
import src.comitton.config.SetImageText;
import src.comitton.config.SetImageTextColorActivity;
import src.comitton.config.SetImageTextDetailActivity;
import src.comitton.config.SetNoiseActivity;
import src.comitton.config.SetHardwareImageViewerKeyActivity;
import src.comitton.fileaccess.FileAccess;
import src.comitton.fileaccess.BookmarkSyncClient;
import src.comitton.fileaccess.HistorySyncClient;
import src.comitton.fileaccess.LocalBookOrigin;
import src.comitton.fileaccess.ReadPositionSyncClient;
import src.comitton.fileview.filelist.NoHistoryFolders;
import src.comitton.fileview.filelist.ServerSelect;
import src.comitton.fileview.data.RecordItem;
import src.comitton.dialog.BookmarkDialog;
import src.comitton.dialog.CheckDialog;
import src.comitton.dialog.CloseDialog;
import src.comitton.dialog.DirTreeDialog;
import src.comitton.dialog.ImageConfigDialog;
import src.comitton.dialog.Information;
import src.comitton.dialog.ListDialog;
import src.comitton.dialog.ToolbarEditDialog;
import src.comitton.dialog.PageSelectDialog;
import src.comitton.dialog.PageThumbnail;
import src.comitton.dialog.BookmarkDialog.BookmarkListenerInterface;
import src.comitton.dialog.CheckDialog.CheckListener;
import src.comitton.dialog.CloseDialog.CloseListenerInterface;
import src.comitton.dialog.ListDialog.ListSelectListener;
import src.comitton.dialog.MenuDialog.MenuSelectListener;
import src.comitton.dialog.ImageConfigDialog.ImageConfigListenerInterface;
import src.comitton.dialog.TabDialogFragment;
import src.comitton.dialog.TextInputDialog;
import src.comitton.dialog.FloatingIconEditDialog;
import src.comitton.dialog.CustomProgressDialog;
import src.comitton.fileview.filelist.RecordList;
import src.comitton.fileview.FileSelectActivity;
import src.comitton.noise.NoiseSwitch;
import src.comitton.common.GuideView;
import src.comitton.jni.CallImgLibrary;
import src.comitton.jni.CallJniLibrary;

import android.annotation.SuppressLint;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.core.content.FileProvider;
import androidx.core.view.GestureDetectorCompat;
import androidx.core.view.OnApplyWindowInsetsListener;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.documentfile.provider.DocumentFile;
import androidx.fragment.app.FragmentManager;

import android.app.Dialog;
import android.content.ContentValues;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.SharedPreferences.Editor;
import android.content.pm.ActivityInfo;
import android.content.res.Configuration;
import android.content.res.Resources;
import android.graphics.Color;
import android.graphics.ImageDecoder;
import android.graphics.Insets;
import android.graphics.PointF;
import android.graphics.drawable.AnimatedImageDrawable;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Environment;
import android.os.Handler;
import android.os.Looper;
import android.os.Message;
import android.os.SystemClock;
import android.os.Vibrator;
import androidx.preference.PreferenceManager;
import androidx.activity.OnBackPressedCallback;

import android.provider.MediaStore;
import android.util.TypedValue;
import android.view.GestureDetector;
import android.view.Gravity;
import android.view.KeyEvent;
import android.view.MotionEvent;
import android.view.OrientationEventListener;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewParent;
import android.view.Window;
import android.view.WindowInsets;
import android.view.WindowManager;
import android.view.WindowMetrics;
import android.widget.Button;
import android.widget.FrameLayout;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.PopupWindow;
import android.widget.TextView;
import android.widget.Toast;

import src.comitton.common.ImageAccess;
import src.comitton.config.SetFileListActivity;
import src.comitton.fileview.data.FileData;
import android.content.ContentResolver;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;

import com.google.gson.Gson;

import java.io.IOException;
import java.io.InputStream;
import java.util.Locale;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import src.comitton.common.ThumbnailLoader;

/**
 * 画像のスクロールを試すための画面を表します。
 */
@SuppressLint("NewApi")
public class ImageActivity extends AppCompatActivity implements  GestureDetector.OnGestureListener, GestureDetector.OnDoubleTapListener, Handler.Callback, MenuSelectListener, PageSelectListener, BookmarkListenerInterface {
	private static final String TAG = "ImageActivity";

	public static final int FILESORT_NONE = 0;
	public static final int FILESORT_NAME_UP = 1;
	public static final int FILESORT_NAME_DOWN = 2;

	private static final int HALFPOS_1ST = 1;
	private static final int HALFPOS_2ND = 2;

	private static final int TIME_VIB_TERM = 20;
	private static final int TIME_VIB_RANGE = 30;

	private static final int[] CTL_COUNT = { 1, 1, 2, 99999 }; // 対象のページ数
	private static final int[] CTL_RANGE = { 2, 4, 3, 1 }; // 1ページ選択に必要な移動幅(単位)

	private static final int NOISE_NEXTPAGE = 1;
	private static final int NOISE_PREVPAGE = 2;
	private static final int NOISE_NEXTSCRL = 3;
	private static final int NOISE_PREVSCRL = 4;

	private static final int PAGE_SLIDE = 0;
	private static final int PAGE_INPUT = 1;
	private static final int PAGE_THUMB = 2;

	// 上下の操作領域タッチ後何msでボタンを表示するか
	private static final int LONGTAP_TIMER_UI = 400;
	private static final int LONGTAP_TIMER_BTM = 400;
	private static final int LONGTAP_TIMER_OFF = 100;

	private static final int LIST_PROFILE1 = 26;
	private static final int LIST_PROFILE2 = 27;
	private static final int LIST_PROFILE3 = 28;
	private static final int LIST_PROFILE4 = 29;
	private static final int LIST_PROFILE5 = 30;
	private static final int LIST_PROFILE6 = 36;
	private static final int LIST_PROFILE7 = 37;
	private static final int LIST_PROFILE8 = 38;
	private static final int LIST_PROFILE9 = 39;
	private static final int LIST_PROFILE10 = 40;

	private static final int CLICKGUARD = 32;

	private final int mSdkVersion = android.os.Build.VERSION.SDK_INT;

	// 拡張フィルターのバージョン(今後classの変更があった場合はバージョンを増やしてマイグレーションのチェックに用いる)
	private final int mFilterVersion = 1;

	// 古い設定ファイルとの互換性維持のための番号
	// ここに追加や削除する場合は番号を変更しないこと
	private final int[] COMMAND_INDEX =
	{
			0,	// 画面方向
			1,	// 余白削除
			21,	// 余白削除の色
			22,	// 画像表示設定
			2,	// 見開き設定
			3,	// 画像サイズ
			4,	// 音操作
			5,	// オートプレイ開始
			6,	// ブックマーク追加
			7,	// ブックマーク選択
			42,	// 目次の選択
			8,	// シャープ化
			23,	// 明るさ補正
			24,	// ガンマ補正
			32,	// コントラスト
			33,	// 色相
			34,	// 彩度
			43,	// 色温度
			44,	// 拡張フィルター
			25,	// バックライト
			9,	// 白黒反転
			10,	// グレースケール
			35,	// 自動着色
			11,	// 画像回転
			12,	// 画像補間方式
			13, // ページ逆順
			14,	// 操作入れ替え
			15,	// 表紙方向
			16,	// スクロール方向入れ替え
			17,	// 上部メニュー設定
			18,	// 設定
			19,	// 中央余白表示
			20,	// 中央影表示,
			31,	// 画面の表示位置
			41,	// アニメーション再生の一時停止
			45,	// 画像の再読み込み
			46,	// 画像を保存
			LIST_PROFILE1,	// プロファイル1
			LIST_PROFILE2,	// プロファイル2
			LIST_PROFILE3,	// プロファイル3
			LIST_PROFILE4,	// プロファイル4
			LIST_PROFILE5,	// プロファイル5
			LIST_PROFILE6,	// プロファイル6
			LIST_PROFILE7,	// プロファイル7
			LIST_PROFILE8,	// プロファイル8
			LIST_PROFILE9,	// プロファイル9
			LIST_PROFILE10	// プロファイル10
	};

	private final int[] COMMAND_ID =
	{
		DEF.MENU_ROTATE,	// 画面方向
		DEF.MENU_MGNCUT,	// 余白削除
		DEF.MENU_MGNCUTCOLOR,	// 余白削除の色
		DEF.MENU_IMGCONF,	// 画像表示設定
		DEF.MENU_IMGVIEW,	// 見開き設定
		DEF.MENU_IMGSIZE,	// 画像サイズ
		DEF.MENU_NOISE,		// 音操作
		DEF.MENU_AUTOPLAY,	// オートプレイ開始
		DEF.MENU_ADDBOOKMARK,// ブックマーク追加
		DEF.MENU_SELBOOKMARK,// ブックマーク選択
		DEF.MENU_CONTENTS,	// 目次の選択
		DEF.MENU_SHARPEN,	// シャープ化
		DEF.MENU_BRIGHT,	// 明るさ補正
		DEF.MENU_GAMMA,		// ガンマ補正
		DEF.MENU_CONTRAST,	// コントラスト
		DEF.MENU_HUE,		// 色相
		DEF.MENU_SATURATION,	// 彩度
		DEF.MENU_KELVIN,	// 色温度
		DEF.MENU_EXT_FILTER,	// 拡張フィルター
		DEF.MENU_BKLIGHT,	// バックライト
		DEF.MENU_INVERT,	// 白黒反転
		DEF.MENU_GRAY,		// グレースケール
		DEF.MENU_COLORING,	// 自動着色
		DEF.MENU_IMGROTA,	// 画像回転
		DEF.MENU_IMGALGO,	// 画像補間方式
		DEF.MENU_REVERSE, 	// ページ逆順
		DEF.MENU_CHG_OPE,	// 操作入れ替え
		DEF.MENU_PAGEWAY,	// 表紙方向
		DEF.MENU_SCRLWAY,	// スクロール方向入れ替え
		DEF.MENU_TOP_SETTING,// 上部メニュー設定
		DEF.MENU_SETTING,	// 設定
		DEF.MENU_CMARGIN,	// 中央余白表示
		DEF.MENU_CSHADOW,	// 中央影表示
		DEF.MENU_DISPLAY_POSITION,	// 画面の表示位置
		DEF.MENU_DISPLAY_ANIMEPAUSE,	// アニメーション再生の一時停止
		DEF.MENU_RELOAD,	// 画像の再読み込み
		DEF.MENU_DOWNLOADIMAGE,	// 画像を保存
		DEF.MENU_PROFILE1,	// プロファイル1
		DEF.MENU_PROFILE2,	// プロファイル2
		DEF.MENU_PROFILE3,	// プロファイル3
		DEF.MENU_PROFILE4,	// プロファイル4
		DEF.MENU_PROFILE5,	// プロファイル5
		DEF.MENU_PROFILE6,	// プロファイル6
		DEF.MENU_PROFILE7,	// プロファイル7
		DEF.MENU_PROFILE8,	// プロファイル8
		DEF.MENU_PROFILE9,	// プロファイル9
		DEF.MENU_PROFILE10	// プロファイル10
	};
	private final int[] COMMAND_RES =
	{
		R.string.rotateMenu,	// 画面方向
		R.string.mgnCutMenu,	// 余白削除
		R.string.mgnCutColorMenu,	// 余白削除の色
		R.string.imgConfMenu,	// 画像表示設定
		R.string.tguide02,		// 見開き設定
		R.string.tguide03,		// 画像サイズ
		R.string.noiseMenu,		// 音操作
		R.string.playMenu,		// オートプレイ開始
		R.string.addBookmarkMenu,// ブックマーク追加
		R.string.selBookmarkMenu,// ブックマーク選択
		R.string.selContentsMenu,	// 目次の選択
		R.string.sharpenMenu,	// シャープ化
		R.string.brightMenu,	// 明るさ補正
		R.string.gammaMenu,		// ガンマ補正
		R.string.contrastMenu,	// コントラスト
		R.string.hueMenu,		// 色相
		R.string.saturationMenu,	// 彩度
		R.string.kelvinMenu,	// 色温度
		R.string.extfiltergMenu,	// 拡張フィルター
		R.string.bklightMenu,	// バックライト
		R.string.invertMenu,	// 白黒反転
		R.string.grayMenu,		// グレースケール
		R.string.coloringMenu,	// 自動着色
		R.string.imgRotaMenu,	// 画像回転
		R.string.algoriMenu,	// 画像補間方式
		R.string.reverseMenu,	// ページ逆順
		R.string.chgOpeMenu,	// 操作入れ替え
		R.string.pageWayMenu,	// 表紙方向
		R.string.scrlWay2Menu,	// スクロール方向入れ替え
		R.string.setTopMenu,	// 上部メニュー設定
		R.string.setMenu,		// 設定
		R.string.cMargin,		// 中央余白表示
		R.string.cShadow,		// 中央影表示
		R.string.DisplayPositionMenu,		// 画面の表示位置
		R.string.AnimationPause,	// アニメーション再生の一時停止
		R.string.ToolbarReload,	// 画像の再読込み
		R.string.DownloadImage,	// 画像を保存
		R.string.Profile1,		// プロファイル1
		R.string.Profile2,		// プロファイル2
		R.string.Profile3,		// プロファイル3
		R.string.Profile4,		// プロファイル4
		R.string.Profile5,		// プロファイル5
		R.string.Profile6,		// プロファイル6
		R.string.Profile7,		// プロファイル7
		R.string.Profile8,		// プロファイル8
		R.string.Profile9,		// プロファイル9
		R.string.Profile10,		// プロファイル10
	};
	private int[] mCommandId;
	private String[] mCommandStr;
	private String[] mProfileWord;

	private int RANGE_FLICK;

	// public static final int FLICK_NONE = 0;
	// public static final int FLICK_RIGHTNEXT = 1;
	// public static final int FLICK_LEFTNEXT = 2;

	private final int SELLIST_ALGORITHM = 0;
	private final int SELLIST_IMG_ROTATE = 1;
	private final int SELLIST_VIEW_MODE = 2;
	private final int SELLIST_SCALE_MODE = 3;
	private final int SELLIST_MARGIN_CUT = 4;
	private final int SELLIST_MARGIN_CUTCOLOR = 5;
	private final int SELLIST_SCR_ROTATE = 6;
	private final int SELLIST_SETPROFILE = 7;
	private final int SELLIST_DELPROFILE = 8;
	private final int SELLIST_DISPLAY_POSITION = 9;

	private final int TOUCH_NONE      = 0;
	private final int TOUCH_COMMAND   = 1;
	private final int TOUCH_OPERATION = 2;

	private final int[] SCALENAME_ORDER = { 0, 1, 6, 2, 3, 7, 4, 5 };

	// 設定値の保持
	private int mClickArea = 16;
	private boolean mClickGuard = false;
	private int mPageRange = 16;
	private int mScroll = 5;
	private int mMoveRange = 12;
	private int mLongTapZoom = 800; // 長押し時間
	private int mDoubleTap = 300; // ダブルタップ時間
	private int mCenter = 0;
	private int mShadow = 0;
	private int mFileSort = FILESORT_NAME_UP;
	// private int mOrgWidth = DEF.DEFAULT_ORGWIDTH;
	// private int mOrgHeight = DEF.DEFAULT_ORGHEIGHT;
	private int mViewPoint;
	private int mMargin;
	private int mMgnColor;
	private int mCenColor;
	private int mTopColor1;
	private int mTopColor2;
	private int mZoomType = 0; // 拡大方法
	private int mPageWay = DEF.PAGEWAY_RIGHT;
	private int mMemSize;
	private int mMemNext;
	private int mMemPrev;
	private int mMemCache;
	private int mVolKeyMode;
	private int mViewRota;
	private int mRotateBtn;
	private static boolean mRevtRota;
	private int mVolScrl;
	private int mScrlDiag;
	private int mScrlWay;
	private int mScrlRngW;
	private int mScrlRngH;
	private int mMgnCut;
	private int mMgnCutColor;
	private boolean mMgnBlkMsk = false;
	private int mMarginLevel;
	private int mMarginSpace;
	private int mMarginRange;
	private int mMarginStart;
	private int mMarginLimit;
	private boolean mMarginAspectMask = false;
	private boolean mMarginForceIgnoreAspect = false;
	private int mDisplayPosition;
	private int mEffect;
	private int mLastMsg;
	private int mPageSelect;
	private int mMomentMode;
	private int mSharpen;
	private int mBright;
	private int mGamma;
	private int mBkLight;
	private int mContrast;
	private int mHue;
	private int mSaturation;
	private int mKelvin;
	private boolean mCheckRgbLevel;
	private int mRedLevel;
	private int mGreenLevel;
	private int mBlueLevel;
	private int mMaxThread;
	private boolean mOldMenu;
	private int mLoupeSize;

	private boolean mGrayBackup;
	private boolean mColoringBackup;
	private boolean mInvertBackup;
	private boolean mMoireBackup;
	private int mSharpenBackup;
	private int mBrightBackup;
	private int mGammaBackup;
	private int mContrastBackup;
	private int mHueBackup;
	private int mSaturationBackup;
	private int mKelvinBackup;
	private boolean mCheckRgbLevelBackup;
	private int mRedLevelBackup;
	private int mGreenLevelBackup;
	private int mBlueLevelBackup;
	private int mRotateBackup;
	private boolean mReverseOrderBackup;
	private boolean mChgPageBackup;
	private int mPageWayBackup;
	private int mScrlWayBackup;
	private boolean mTopSingleBackup;
	private int mBkLightBackup;
	private int mAlgoModeBackup;
	private int mDispModeBackup;
	private int mScaleModeBackup;
	private int mMgnCutBackup;
	private int mMgnCutColorBackup;
	private int mPinchScaleBackup;
	private int mDisplayPositionBackup;
	private int mScrollModeBackup;
	private ExternalFilterData mExternalFilterData;

	private boolean mHidden;
	private boolean mDelShare;
	private boolean mFlickPage;
	private boolean mReverseOrder;
	private boolean mReverseOrderProfile;

	private int mNoiseScrl;
	private int mNoiseUnder;
	private int mNoiseOver;
	private int mNoiseDec;
	private boolean mNoiseLevel;

	private int mViewWidth;
	private int mViewHeight;

	private boolean mNotice = false;
	private boolean mForceNotice = false;
	private boolean mNoSleep = false;
	private boolean mChgPage = false;
	private boolean mChgPageProfile = false;
	private boolean mChgFlick = false;
	// private boolean mTwice = false;
	// private boolean mResumeOpen;
	private boolean mReturnListView;
	private boolean mConfirmBack;
	private boolean mFitDual = true;
	private boolean mZoomOff = false;
	private boolean mCMargin = false;
	private boolean mCShadow = false;
	private boolean mPrevRev = false;
	private boolean mNoExpand = true;
	private boolean mVibFlag = false;
	private boolean mPseLand = false;
	// private boolean mHalfHeight = false;
	// private boolean mScaleBmp = false;
	// private boolean mBackMode = false;
	private boolean mAccessLamp = true;
	private boolean mTapScrl = false;
	private boolean mInvert;
	private boolean mGray;
	private boolean mColoring;
	private boolean mMoire;
	private boolean mTopSingle;
	private boolean mSavePage;
	private boolean mFlickEdge;
	private boolean mIsConfSave;
	private boolean mScrlNext = false; // スクロールで前後のページへ移動
	private boolean mViewNext = false; // 次のページを表示
	private boolean mNextFilter = true;
	private boolean mChgPageKey = false;
	private boolean mEpubOrder = false;
	private boolean mEpubThumb = false;
	private boolean mChgPageNext = false;

	// ファイル情報
	/** 選択したサーバのインデックス */
	private int mServer;
	/** URI(サーバのTOPディレクトリ) */
	private String mURI = "";
	private String mUser = "";
	private String mPass = "";
	/** ベースURIからの相対パス名 */
	private String mPath = "";
	/** ZIP指定時 */
	private String mFileName = "";
	// 既読位置の同期に使う本の場所(ローカルにコピーした本はサーバー上の本の場所)。同期しないときはmSyncHostがnull
	private String mSyncHost = null;
	private String mSyncPath = "";
	private String mSyncFile = "";
	/** 画像直接指定時はファイル/ExpandActivityから開いた時はZIP内部のファイル */
	private String mImageName = "";
	/** URIとパス */
	private String mUriPath = "";
	/** URIとパスと圧縮ファイル */
	private String mFilePath = "";
	/** ファイルのタイムスタンプ */
	private long mTimestamp = 0L;
	private String mLastpath = "";
	private static boolean mPrevNextMask = false;

	private ImageManager mImageMgr = null;

	// ページ表示のステータス情報
	private int mRestoreMaxPage;
	private int mRestorePage;
	private int mCurrentPage;
	private int mNextPage;
	private boolean mPageSelecting = true;
	private int mSelectPage = 0;
	private boolean mCurrentPageHalf = false;
	private boolean mCurrentPageDual = false;
	private int mHalfPos = HALFPOS_1ST;
	private boolean mPageBack = false;
	private int mRotate = 0; // 回転角度(0～359)
	private int mInitFlg = 0; // 初期表示の制御用フラグ

	// 画像の表示制御情報
	private int mScaleMode;
	private static int mDispMode;
	private int mAlgoMode;

	// 表示文言
	private String mLoadErrStr;

	// 画面を構成する View の保持
	public static MyImageView mImageView = null;
	// この画面が作った View. mImageView は static で、次の巻を開くと新しい画面の View に置き換わるため、
	// 終了処理ではこちらを使う(古い画面の onDestroy が新しい画面の画像を消さないように)
	private MyImageView mOwnImageView = null;
	private GuideView mGuideView = null;
	private boolean mKeepGuide = false;
	// フリック判定用
	// private long mInTime1;
	// private long mInTime2;
	// private long mTouchTime;
	// private Point mInPoint1 = new Point();
	// private Point mInPoint2 = new Point();

	// 画面タッチの制御
	private float mTouchBeginX; // 開始x座標
	private float mTouchBeginY; // 開始y座標
	// private float mTouchFirstX; // 開始x座標
	private int mTouchDrawLeft;
	private int mOperation; 	// 操作種別
	private boolean mTouchFirst = false; // タッチ開始後リミットを超えて移動していない
	private boolean mTouchMove = false;
	private boolean mPageMode = false; // ページ選択中の操作エリア外フラグ
	private boolean mPageModeIn = false; // ページ選択中の操作エリア外フラグ
	private boolean mTopMode = false; // トップ操作モード
	private boolean mPinchOn = false;
	private boolean mPinchDown = false;
	private boolean mTapOnOff = false;
	private int mPinchScale;
	private int mPinchScaleSel;
	private int mPinchCount;
	private long mPinchTime;
	private int mPinchRange;
	private int mTapPattern;
	private int mTapRate;

	private final int MAX_TOUCHPOINT = 4;
	private final int TERM_MOMENT = 200;
	private int mTouchPointNum;
	private PointF[] mTouchPoint;
	private long[] mTouchPointTime;

	private boolean mPnumDisp;
	private int mPnumFormat;
	private int mPnumPos;
	private int mPnumSize;
	private int mPnumColor;

	private boolean mTimeDisp;
	private int mTimeFormat;
	private int mTimePos;
	private int mTimeSize;
	private int mTimeColor;

	// サムネイルページ選択用
	private long mThumID;

	// ビットマップの保持
	private final ImageData[] mSourceImage = { null, null };
	// private boolean mIsLandscape = false;

	private long mPrevVibTime = 0;
	// private long mPrevScrollTime = 0;

	// ビットマップ読み込みスレッドの制御用
	private static Handler mHandler;
	private BmpLoad mBmpLoad;
	private Thread mBmpThread;
	private boolean mBitmapLoading = false;
	private boolean mLoadingNext = false;

	private ZipLoad mZipLoad;
	private Thread mZipThread;

	// long touch timer
	private boolean mLongTouchMode = false;
	private int mLongTouchCount = 0;

	private int mWAdjust = 100;
	private int mWidthScale = 100;
	private int mImgScale = 100;

	private Vibrator mVibrator;

	private boolean mTerminate = false;
	private boolean mListLoading = false; //
	private boolean mReadBreak;
	private boolean mFinishActivity;

	private Information mInformation;
	private String[] mReadingMsg;
	private Message mReadTimerMsg;
	private static CustomProgressDialog mProgressDialog;
	private static FragmentManager supportFragmentManager;

	private NoiseSwitch mNoiseSwitch = null;
	private int mNoiseScroll = 0;
	private boolean mScrolling = false;

	private boolean mAutoPlay;
	private int mAutoPlayTerm = 1000;

	private float mEffectRate = 0;
	private long mEffectStart = 0;
	private int mEffectTime;
	private boolean mImmEnable;
	private boolean mImmForce;
	private boolean mBottomFile;
	private boolean mPinchEnable;
	private long mActionMoveSkipStartTime;

	private static ImageActivity mActivity;
	private static SharedPreferences mSharedPreferences;
	private float mSDensity;
	private int mImmCancelRange;
	private int mStatusAreaRange;
	private int mNavigationAreaRange;
	private boolean mImmCancel;

	private boolean mTapEditMode = false;

	private ImageConfigDialog mImageConfigDialog;
	private CloseDialog mCloseDialog;
	private ListDialog mListDialog;
	private CheckDialog mCheckDialog;
	private TabDialogFragment mMenuDialog;
	private TextInputDialog mTextInputDialog;

	private PageSelectDialog mPageDlg = null;
	private PageThumbnail mThumbDlg = null;

	private FloatingIconDialog mFloatingIconDialog;

	private GestureDetectorCompat mDetector;
	private boolean mDoubleTapMode = false;
	private boolean mDoubleTapGuardOn = false;
	private boolean mAutoRepeatCheck = false;
	private boolean mPinchScaleSetting = false;
	private boolean mBackgroundPause = false;

	private static int mFloatingIconSize;
	private static int mFloatingIconHorizontal;
	private static int mFloatingIconVertical;
	private static int mFloatingIconHorizontalBackup;
	private static int mFloatingIconVerticalBackup;
	private static int mFloatingIconTransparency;
	private static int mFloatingIconDirectionMode;
	private static boolean mFloatingIconEnable;
	private static boolean mFloatingIconBarGrip;
	private static boolean mFloatingIconWrap;
	private static int mFloatingIconWrapDirection;
	private static boolean mFloatingIconToolChip;

	private static ImageButton[] imageButtons = null;

	private int mResult = 0;
	private Context context;
	private Insets insets;
	private boolean mHideNavigationBar = false;
	private static FrameLayout layout;
	private boolean mFloatingIconInit = false;
	private static boolean mFloatingIconSetting = false;
	private static boolean mFloatingIconCursorSw = false;
	private static boolean mFloatingIconCursorRestore = false;
	private int cursorx;
	private int cursory;
	private boolean mAnimationEnable;
	private boolean mAnimationScan;
	private boolean mArchiveAnimationEnable;
	private boolean mAnimationForce;
	private int mScrollMode;
	private boolean mInertiaScroll;
	private boolean mDisablePageButton;
	private boolean mReduced;
	private long mBuffSize;
	private boolean mEnableContentsFile;
	private boolean mProgressbarMode;
	private boolean mSkipZiplib;
	private boolean mSetUnRarlib;
	private boolean mMakeZoomSameAsPinch;
	private boolean mAdjustZoomSameAsPinch;
	private Gson gson;
	private String jsonString;
	private Handler mWaitHandler;
	private Runnable mWaitRunnable;
	private int mReloadPage;
	private CustomNoneProgressDialog mNoneProgressDialog;
	private boolean mCornerTouchLimitEnable;
	private int mCornerTouchHLimit;
	private static int animationGeneration = 0;

	private static OrientationEventListener orientationEventListener = null;
	private static int deviceOrientation = -1;
	private String[] mCurrentTooltipLabels;
	private DelayedProgressHelper mProgressHelper;
	private int mImageDialogStartTime;
	private int mDisplayScale;

	private static void RotateMain(AppCompatActivity activity, int orientation, int viewrota) {
		if (orientation == OrientationEventListener.ORIENTATION_UNKNOWN) {
			return;
		}
		if (orientation >= 45 && orientation < 135) {
			// 90度
			if (deviceOrientation != 3) {
				deviceOrientation = 3;
				if (viewrota == DEF.ROTATE_AUTO_REVERSE_PORTRAIT || viewrota == DEF.ROTATE_AUTO || viewrota == DEF.ROTATE_LANDSCAPE) {
					// 横上下反転
					activity.setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_REVERSE_LANDSCAPE);
				}
				if (viewrota == DEF.ROTATE_AUTO_REVERSE_PORTRAIT_LANDSCAPE || viewrota == DEF.ROTATE_AUTO_REVERSE_LANDSCAPE || viewrota == DEF.ROTATE_REVERSE_LANDSCAPE) {
					// 横通常表示
					activity.setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE);
				}
			}
		}
		else if (orientation >= 135 && orientation < 225) {
			// 180度
			if (deviceOrientation != 2) {
				deviceOrientation = 2;
				if (viewrota == DEF.ROTATE_AUTO_REVERSE_LANDSCAPE || viewrota == DEF.ROTATE_AUTO || viewrota == DEF.ROTATE_PORTRAIT) {
					// 縦上下反転
					activity.setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_REVERSE_PORTRAIT);
				}
				if (viewrota == DEF.ROTATE_AUTO_REVERSE_PORTRAIT_LANDSCAPE || viewrota == DEF.ROTATE_AUTO_REVERSE_PORTRAIT || viewrota == DEF.ROTATE_REVERSE_PORTRAIT) {
					// 縦通常表示
					activity.setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_PORTRAIT);
				}
			}
		}
		else if (orientation >= 225 && orientation < 315) {
			// 270度
			if (deviceOrientation != 1) {
				deviceOrientation = 1;
				if (viewrota == DEF.ROTATE_AUTO_REVERSE_LANDSCAPE || viewrota == DEF.ROTATE_AUTO_REVERSE_PORTRAIT_LANDSCAPE || viewrota == DEF.ROTATE_REVERSE_LANDSCAPE) {
					// 横上下反転
					activity.setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_REVERSE_LANDSCAPE);
				}
				if (viewrota == DEF.ROTATE_AUTO || viewrota == DEF.ROTATE_LANDSCAPE || viewrota == DEF.ROTATE_AUTO_REVERSE_PORTRAIT) {
					// 横通常表示
					activity.setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE);
				}
			}
		}
		else {
			// 0度
			if (deviceOrientation != 0) {
				deviceOrientation = 0;
				if (viewrota == DEF.ROTATE_AUTO_REVERSE_PORTRAIT || viewrota == DEF.ROTATE_AUTO_REVERSE_PORTRAIT_LANDSCAPE || viewrota == DEF.ROTATE_REVERSE_PORTRAIT) {
					// 縦上下反転
					activity.setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_REVERSE_PORTRAIT);
				}
				if (viewrota == DEF.ROTATE_AUTO || viewrota == DEF.ROTATE_PORTRAIT || viewrota == DEF.ROTATE_AUTO_REVERSE_LANDSCAPE) {
					// 縦通常表示
					activity.setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_PORTRAIT);
				}
			}
		}
	}

	public static void SetOrientationEventListener(AppCompatActivity activity, int viewrota, SharedPreferences sharedPreferences) {

		// 起動時は回転動作にならないので固定値の場合は個別で設定する
		if (!SetCommonActivity.getForceTradOldViewRotate(sharedPreferences)) {
			return;
		}
		deviceOrientation = -1;
		switch (viewrota) {
			case 1:
				RotateMain(activity, 0, viewrota);
				break;
			case 2:
				RotateMain(activity ,270, viewrota);
				break;
			case 7:
				RotateMain(activity, 180, viewrota);
				break;
			case 8:
				RotateMain(activity, 90, viewrota);
				break;
		}
		orientationEventListener = new OrientationEventListener(activity) {
			// 傾きセンサーの角度を得る
			public void onOrientationChanged(int orientation) {
				RotateMain(activity, orientation, viewrota);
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
	 * 画面が作成された時に発生します。
	 *
	 * @param savedInstanceState
	 *            保存されたインスタンスの状態。
	 */
	@Override
	public void onCreate(Bundle savedInstanceState) {
		int logLevel = Logcat.LOG_LEVEL_WARN;
		Logcat.i(logLevel, "開始します.");

		// 起動処理失敗回数をリセット
		mSharedPreferences = PreferenceManager.getDefaultSharedPreferences(this);
		SharedPreferences.Editor ed = mSharedPreferences.edit();
		ed.putInt(DEF.KEY_INITIALIZE, 0);
		ed.apply();
		gson = new Gson();

		// 回転
		mInitFlg = 0;
		mDispMode = DEF.DISPMODE_IM_NORMAL;
		mBitmapLoading = false;
		mLoadingNext = false;
		mVibrator = (Vibrator) getSystemService(VIBRATOR_SERVICE);
		mScaleMode = DEF.SCALE_ORIGINAL;
		mReverseOrder = false;
		mTerminate = false;
		mListLoading = false;
		mHandler = new Handler(this);
		mActivity = this;
		mNextPage = -1;
		mIsConfSave = true;
		mNoiseSwitch = new NoiseSwitch(mHandler);
		mReloadPage = -1;

		// ダイアログは初期化
		PageThumbnail.mIsOpened = false;
		PageSelectDialog.mIsOpened = false;

		// 慣性スクロール用領域初期化
		mTouchPointNum = 0;
		mTouchPoint = new PointF[MAX_TOUCHPOINT];
		mTouchPointTime = new long[MAX_TOUCHPOINT];
		for (int i = 0; i < MAX_TOUCHPOINT; i++) {
			mTouchPoint[i] = new PointF();
		}
		mImmCancelRange = (int)(getResources().getDisplayMetrics().density * 32);
		if (Build.VERSION.SDK_INT > Build.VERSION_CODES.Q) {
			// ステータスバーとナビゲーションバーの高さを求めるための準備を行う
			WindowMetrics windowMetrics = this.getWindowManager().getCurrentWindowMetrics();
			insets = windowMetrics.getWindowInsets().getInsetsIgnoringVisibility(WindowInsets.Type.systemBars());
		}
		mSDensity = getResources().getDisplayMetrics().scaledDensity;
		RANGE_FLICK = (int) (50 * mSDensity);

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

		SetOrientationEventListener(mActivity, mViewRota, mSharedPreferences);

		Resources res = getResources();
		mLoadErrStr = res.getString(R.string.loaderr);
		mReadingMsg = new String[3];
		mReadingMsg[0] = res.getString(R.string.reading);
		mReadingMsg[1] = res.getString(R.string.epubParsing);
		mReadingMsg[2] = res.getString(R.string.htmlParsing);

		mImageView = new MyImageView(this);
		mOwnImageView = mImageView;
		mGuideView = new GuideView(this);
		layout = new FrameLayout(this);
		layout.addView(mImageView);
		setContentView(layout);

		mImageView.setFocusable(true);
		mImageView.setGuideView(mGuideView);

		// 色とサイズを指定
		mGuideView.setColor(mTopColor1, mTopColor2, mMgnColor);
		mGuideView.setGuideSize(mClickArea, mTapPattern, mTapRate, mChgPage, mOldMenu);

		mProfileWord = new String[10];

		// 初期値を読み出す
		mProfileWord[0] = mSharedPreferences.getString(DEF.KEY_PROFILE_WORD_01, "");
		mProfileWord[1] = mSharedPreferences.getString(DEF.KEY_PROFILE_WORD_02, "");
		mProfileWord[2] = mSharedPreferences.getString(DEF.KEY_PROFILE_WORD_03, "");
		mProfileWord[3] = mSharedPreferences.getString(DEF.KEY_PROFILE_WORD_04, "");
		mProfileWord[4] = mSharedPreferences.getString(DEF.KEY_PROFILE_WORD_05, "");
		mProfileWord[5] = mSharedPreferences.getString(DEF.KEY_PROFILE_WORD_06, "");
		mProfileWord[6] = mSharedPreferences.getString(DEF.KEY_PROFILE_WORD_07, "");
		mProfileWord[7] = mSharedPreferences.getString(DEF.KEY_PROFILE_WORD_08, "");
		mProfileWord[8] = mSharedPreferences.getString(DEF.KEY_PROFILE_WORD_09, "");
		mProfileWord[9] = mSharedPreferences.getString(DEF.KEY_PROFILE_WORD_10, "");

		// 上部メニューの設定を読み込み
		loadTopMenuState();
		if (mGuideView != null) {
			// 上部メニューの文字列情報をガイドに設定
			mGuideView.setTopCommandStr(mCommandStr);
			// 時刻＆バッテリー表示の情報をガイドに設定
			mGuideView.setTimeFormat(mTimeDisp, mTimeFormat, mTimePos, mTimeSize, mTimeColor);
		}

		setViewConfig();

		// Intentを取得する
		Intent intent = getIntent();
		// Intentに保存されたデータを取り出す
		mServer = intent.getIntExtra("Server", -1);	// サーバ選択番号
		//mHost = intent.getStringExtra("Uri");
		mURI = intent.getStringExtra("Uri");					// ベースディレクトリのuri
		mPath = intent.getStringExtra("Path");				// ベースURIからの相対パス名
		mUser = intent.getStringExtra("User");				// SMB認証用
		mPass = intent.getStringExtra("Pass");				// SMB認証用
		mFileName = intent.getStringExtra("File");			// ZIP指定時
		mImageName = intent.getStringExtra("Image"); 			// 画像直接指定時はファイル/ExpandActivityから開いた時はZIP内部のファイル
		mLastpath = intent.getStringExtra("Lastpath");
		// HTML/テキストの展開中は前後のしおり及びファイル移動を行わせない
		mPrevNextMask = (mLastpath != null && !mLastpath.equals("")) ? true : false;

		// intentからページ番号を取り出すとバグが発生するため保存しない
		// 画像ファイル名からページ番号を決めることもしない
		// バックグラウンドでの実行を許可すると復帰時にonCreate()が呼ばれる
		// ビュワーを開いた後でintentにページ位置を上書きしても効果がない
		// mImageNameはファイルから開いたかディレクトリを開いたかの判定に使用する

		Logcat.d(logLevel, "mServer=" + mServer + ", mURI=" + mURI + ", mPath=" + mPath
				+ ", mUser=" + mUser
				+ ", mFileName=" + mFileName + ", mImageName=" + mImageName);

		if (mPath == null) {
			return;
		}

		// 最後に保存したファイル用
		mUriPath = DEF.relativePath(mActivity, mURI, mPath);
		if (mFileName != null) {
			mFilePath = DEF.relativePath(mActivity, mUriPath, mFileName);
		}
		else {
			mFilePath = mUriPath;
		}
		mTimestamp = FileAccess.date(mActivity, mFilePath, mUser, mPass);
		Logcat.d(logLevel, "mUriPath=" + mUriPath + ", mFilePath=" + mFilePath);

		saveLastFile();

		boolean mReadPositionSyncSet = FileSelectActivity.getReadPositionSyncSet();
		Logcat.d(logLevel, "既読位置を取得します.");
		mRestorePage = (!mReadPositionSyncSet) ? mSharedPreferences.getInt(DEF.createUrl(mFilePath, mUser, mPass), DEF.PAGENUMBER_UNREAD) : DEF.getPageWithFallback(mSharedPreferences, mFilePath, mUser, mPass);
		// 「先頭ページで開く」指定(次/前のファイルを先頭で開く等)では、ローカル/サーバーの既読位置を無視する
		// ディレクトリのみの場合を追加
		boolean openFromTop = FileSelectActivity.consumeOpenFromTop(mFileName, (mFileName.equals("")));
		if (openFromTop) {
			Logcat.d(logLevel, "先頭ページ指定のため既読位置を無視します.");
			mRestorePage = DEF.PAGENUMBER_UNREAD;
		}

		// サーバー同期が有効なSMBサーバー上のファイルであれば、開く前にサーバー側の既読位置を問い合わせて
		// ローカルより優先する(「サーバー側と同期してから開く」仕様)
		// 同期に使う本の場所(接続先・フォルダ・ファイル名)を決める。
		// ローカルにコピーした本は、書庫管理のキャッシュからファイル名とサイズが一致するサーバー上の本を探し、
		// その本として既読位置を共有する(見つからなければ共有しない)
		mSyncHost = null;
		if (mReadPositionSyncSet && mFileName != null && !mFileName.isEmpty()) {
			if (mServer != DEF.INDEX_LOCAL) {
				mSyncHost = new ServerSelect(mSharedPreferences, mActivity).getHost(mServer);
				mSyncPath = mPath;
				mSyncFile = mFileName;
			}
			else {
				LocalBookOrigin.Origin origin = LocalBookOrigin.resolve(mActivity, mSharedPreferences, mFilePath);
				if (origin != null) {
					Logcat.d(logLevel, "ローカルの本をサーバー上の本に対応付けました. host=" + origin.host + ", path=" + origin.path + ", file=" + origin.file);
					mSyncHost = origin.host;
					mSyncPath = origin.path;
					mSyncFile = origin.file;
				}
			}
		}
		// ローカルの本は圏外のことが多いので、通信できるネットワークが無いときは問い合わせを待たない
		if (!openFromTop && mSyncHost != null && (mServer != DEF.INDEX_LOCAL || ReadPositionSyncClient.isNetworkAvailable(mActivity))) {
			ReadPositionSyncClient.Position remotePosition =
					ReadPositionSyncClient.getRemotePosition(mSharedPreferences, mSyncHost, mSyncPath, mSyncFile);
			if (remotePosition != null && remotePosition.page >= 0) {
				Logcat.d(logLevel, "サーバー側の既読位置を採用します. page=" + remotePosition.page);
				mRestorePage = remotePosition.page;
			}
		}

		// ジェスチャー検出を有効にする
		mDetector = new GestureDetectorCompat(this,this);
		// ダブルタップ検出のリスナーを有効にする
        mDetector.setOnDoubleTapListener(this);

		// プログレスダイアログ準備
		mReadBreak = false;

		// ページ読み込みダイアログの表示を準備
		res = mActivity.getResources();
		CustomProgressDialog dialog = new CustomProgressDialog(res.getString(R.string.loadpage), res.getString(R.string.loadingfilelist), true, mHandler, mProgressbarMode);
		mProgressHelper = new DelayedProgressHelper(dialog, mImageDialogStartTime * 100);
		mProgressHelper.setProgress(0, 0, 0);

		supportFragmentManager = mActivity.getSupportFragmentManager();
		// ダイアログの表示
		mProgressHelper.start(supportFragmentManager, TAG);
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
					// 戻るジェスチャーに横取りされたタッチの押下状態を解除する
					cancelTouchState();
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
		// 画像のバッファサイズを設定
		CallImgLibrary.initializeMemoryManagement(mBuffSize);
		// フローティングアイコンの表示を遅延実行させる
		startViewTimer(DEF.HMSG_EVENT_FLOATINGICON_RESET);
		// 念のため画像読み込み終了時にも実行させる
		mFloatingIconInit = false;

		mListLoading = true;
		mZipLoad = new ZipLoad(mHandler, this);
		mZipThread = new Thread(mZipLoad);
		mZipThread.start();
		Logcat.d(logLevel, "終了します.");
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
	public boolean onScroll(MotionEvent event1, MotionEvent event2, float distanceX, float distanceY) {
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
	@Override
	protected void onPause() {
		super.onPause();
		int logLevel = Logcat.LOG_LEVEL_WARN;
		Logcat.v(logLevel, "開始します.");
		if (mAutoPlay) {
			setAutoPlay(false);
		}
		dismissFloatingTooltipLegacy();

		if (!mFinishActivity && mSavePage && !mReadBreak) {
			saveCurrentPage();
			pushReadPositionToServer();
		}
		if (mNoiseSwitch != null) {
			mNoiseSwitch.recordPause(true);
		}
		// アクティビティ一時停止時に保存
		SaveCurrentSetting();
		SetOrientationEventListenerDisable(mSharedPreferences);
		Logcat.v(logLevel, "終了します.");
	}

	/**
	 * @Override アクティビティ停止時に呼び出される
	 */
	@Override
	protected void onStop() {
		super.onStop();
		int logLevel = Logcat.LOG_LEVEL_WARN;
		Logcat.v(logLevel, "開始します.");

		if (!mFinishActivity) {
			saveHistory();
		}

		if (mNoiseSwitch != null) {
			mNoiseSwitch.recordPause(true);
		}
		Logcat.v(logLevel, "終了します.");
	}

	/**
	 * @Override アクティビティ終了時に呼び出される
	 */
	@Override
	protected void onDestroy() {
		super.onDestroy();
		int logLevel = Logcat.LOG_LEVEL_WARN;
		Logcat.i(logLevel, "開始します.");
		if (mProgressHelper != null) {
			mProgressHelper.finish();
			mProgressHelper = null;
		}
		cleanupHandler();
		if (mHandler != null) {
			mHandler.removeCallbacksAndMessages(null);
		}
		dismissFloatingTooltipLegacy();
		dismissDialogSafely(mCloseDialog);
		mCloseDialog = null;
		mFloatingIconDialog = null;
		mPageDlg = null;
		mThumbDlg = null;
		mNoneProgressDialog = null;

		if (mWaitHandler != null) {
			mWaitHandler.removeCallbacksAndMessages(null);
		}
		if (mSourceImage[0] != null) {
			mSourceImage[0] = null;
		}
		if (mSourceImage[1] != null) {
			mSourceImage[1] = null;
		}
		if (mOwnImageView != null) {
			mOwnImageView.setImageBitmap(mSourceImage);
		}
		System.gc();
		Logcat.i(logLevel, "終了します.");
	}

	private void dismissFloatingTooltipLegacy() {
		if (mIconTooltipPopup != null) {
			try {
				if (mIconTooltipPopup.isShowing()) {
					mIconTooltipPopup.dismiss();
				}
			}
			catch (Exception ignored) {
			}
			mIconTooltipPopup = null;
			mIconTooltipText = null;
		}
	}

	private void dismissDialogSafely(Dialog dialog) {
		if (dialog != null) {
			try {
				if (dialog.isShowing()) {
					dialog.dismiss();
				}
			}
			catch (Exception ignored) {
			}
		}
	}

	/**
	 * @Override アクティビティ再開時に呼び出される
	 */
	@Override
	public void onRestart(){
		super.onRestart();
		int logLevel = Logcat.LOG_LEVEL_WARN;
		Logcat.v(logLevel, "開始します.");

		if ((mImmEnable || mImmForce) && mSdkVersion >= 19) {
			int uiOptions = getWindow().getDecorView().getSystemUiVisibility();
			uiOptions |= View.SYSTEM_UI_FLAG_HIDE_NAVIGATION;
			uiOptions |= View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY;
			getWindow().getDecorView().setSystemUiVisibility(uiOptions);
		}
		Logcat.v(logLevel, "終了します.");
	}

	/**
	 * @Override アクティビティ初回起動時や再開時に呼び出される
	 */
	@Override
	public void onStart(){
		super.onStart();
		int logLevel = Logcat.LOG_LEVEL_WARN;
		Logcat.v(logLevel, "開始します.");
		Logcat.v(logLevel, "終了します.");
	}

	/**
	 * @Override アクティビティ初回起動時や再開時に画面が表示される時に呼び出される
	 */
	@Override
	public void onResume() {
		super.onResume();
		int logLevel = Logcat.LOG_LEVEL_WARN;
		Logcat.v(logLevel, "開始します.");

		if (mNoiseSwitch != null) {
			mNoiseSwitch.recordPause(false);
		}
		if (mImageView != null) {
			// スレッドのループ待ちカウンタのリセットを入れる
			mImageView.lockDraw();
			mImageView.update(true);
		}

		if (mBitmapLoading) {
			// なぜか固まることがあるので暫定で実施
			long now = SystemClock.uptimeMillis();
			int t = (int) (now - mEffectStart);
			if (mEffect != 0 && t >= mEffectTime) {
				// エフェクト中でない場合は mBitmapLoading を終了させる
				Logcat.w(Logcat.LOG_LEVEL_WARN, "読み込み中の固まりを解除します(応急処置). t=" + t + ", mEffectTime=" + mEffectTime + ", mEffectRate=" + mEffectRate);
				startViewTimer(DEF.HMSG_EVENT_EFFECT_NEXT);
			}
		}
		SetOrientationEventListenerEnable(mSharedPreferences);
		Logcat.v(logLevel, "終了します.");
	}

	@Override
	protected void onUserLeaveHint(){
		super.onUserLeaveHint();
		if (mReturnListView) {
			// 画面が裏に入った場合にリスト一覧へ戻す(Android13の一部の機種でフリーズしてしまうための対策)
			finish();
		}
	}

	private void AbortToast() {
		Resources res = mActivity.getResources();
		Toast.makeText(this, res.getString(R.string.abortimageviewer), Toast.LENGTH_SHORT).show();
	}

	public class ZipLoad implements Runnable {
		private Handler handler;
		private AppCompatActivity mActivity;

		public ZipLoad(Handler handler, ImageActivity activity) {
			super();
			this.handler = handler;
			this.mActivity = activity;
		}

		public void run() {
			int logLevel = Logcat.LOG_LEVEL_WARN;
			Logcat.d(logLevel, "開始します.");

			// ファイルリストの読み込み
			mImageMgr = new ImageManager(this.mActivity, mUriPath, mFileName, mUser, mPass, mFileSort, handler, mHidden, ImageManager.OPENMODE_VIEW, mMaxThread);
			Logcat.v(logLevel, "メモリ利用状況.\n" + DEF.getMemoryString(mActivity));
			setMgrConfig(true);
			mImageMgr.LoadImageList(mMemSize, mMemNext, mMemPrev, mMemCache, DEF.MESSAGE_IMAGE);
			Logcat.v(logLevel, "メモリ利用状況.(2回目)\n" + DEF.getMemoryString(mActivity));
			mImageMgr.setViewSize(mViewWidth, mViewHeight);
			mImageView.setImageManager(mImageMgr);

			if (mImageMgr.length() == 0) {
				DEF.sendMessage(mActivity, R.string.ErrorNoPages, DEF.HMSG_TOAST, mHandler);
			}

			mRestoreMaxPage = mImageMgr.length();
			if (mRestorePage == DEF.PAGENUMBER_READ)	mRestorePage = mRestoreMaxPage - 1;
			if (mRestorePage == DEF.PAGENUMBER_UNREAD)	mRestorePage = 0;

			mCurrentPage = mRestorePage;
			if (mCurrentPage == DEF.PAGENUMBER_READ)	mCurrentPage = mRestoreMaxPage - 1;
			if (mCurrentPage == DEF.PAGENUMBER_UNREAD)	mCurrentPage = 0;
			Logcat.v(logLevel, "mCurrentPage=" + mCurrentPage + ", mRestoreMaxPage=" + mRestoreMaxPage);

			// 終了通知
			Message message = new Message();
			message.what = DEF.HMSG_READ_END;
			handler.sendMessage(message);
		}
	}

	@Override
	public void onWindowFocusChanged(boolean hasFocus) {
		super.onWindowFocusChanged(hasFocus);
		int logLevel = Logcat.LOG_LEVEL_WARN;
		Logcat.d(logLevel, "開始します.");

		// 画面外からスワイプした場合にフォーカスが外れた場合はガードを外す
		mImmCancel = false;
		if (mClickGuard) {
			mClickGuard = false;
		}
		if (!hasFocus && mTapOnOff) {
			// フォーカスを失ったら指を離す通知が届かないことがあるので、押下状態を解除する
			cancelTouchState();
		}
		/*
		 * if (hasFocus) { if (mInitFlg == 0) { // 起動直後のみ呼び出し mInitFlg = 1;
		 *
		 * // ビットマップの設定 mPageBack = false; setBitmapImage(); } }
		 */
		// プログレスダイアログの設定
		if (mInitFlg == 0) {
			mInitFlg = 1;
			startDialogTimer(100);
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

	// 画面の表示方向の切り替え
	public static void SetRotate(int viewrota, boolean revrota) {
		if (viewrota == DEF.ROTATE_PORTRAIT || viewrota == DEF.ROTATE_LANDSCAPE || viewrota == DEF.ROTATE_REVERSE_PORTRAIT || viewrota == DEF.ROTATE_REVERSE_LANDSCAPE) {
			int rotate = ActivityInfo.SCREEN_ORIENTATION_PORTRAIT;
			switch (viewrota) {
				case DEF.ROTATE_PORTRAIT:
					// 縦固定の場合
					if (mActivity.getRequestedOrientation() == ActivityInfo.SCREEN_ORIENTATION_PORTRAIT || mActivity.getRequestedOrientation() == ActivityInfo.SCREEN_ORIENTATION_REVERSE_PORTRAIT) {
						// 横にする
						if (revrota) {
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
				case DEF.ROTATE_LANDSCAPE:
					// 横固定の場合
					if (mActivity.getRequestedOrientation() == ActivityInfo.SCREEN_ORIENTATION_PORTRAIT || mActivity.getRequestedOrientation() == ActivityInfo.SCREEN_ORIENTATION_REVERSE_PORTRAIT) {
						// 横固定
						rotate = ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE;
					}
					else {
						// 縦にする
						if (revrota) {
							// 縦固定(上下反転)
							rotate = ActivityInfo.SCREEN_ORIENTATION_REVERSE_PORTRAIT;
						}
						else {
							// 縦固定
							rotate = ActivityInfo.SCREEN_ORIENTATION_PORTRAIT;
						}
					}
					break;
				case DEF.ROTATE_REVERSE_PORTRAIT:
					// 縦固定(上下反転)の場合
					if (mActivity.getRequestedOrientation() == ActivityInfo.SCREEN_ORIENTATION_PORTRAIT || mActivity.getRequestedOrientation() == ActivityInfo.SCREEN_ORIENTATION_REVERSE_PORTRAIT) {
						// 横にする
						if (revrota) {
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
				case DEF.ROTATE_REVERSE_LANDSCAPE:
					// 横固定(上下反転)の場合
					if (mActivity.getRequestedOrientation() == ActivityInfo.SCREEN_ORIENTATION_PORTRAIT || mActivity.getRequestedOrientation() == ActivityInfo.SCREEN_ORIENTATION_REVERSE_PORTRAIT) {
						// 横固定(上下反転)
						rotate = ActivityInfo.SCREEN_ORIENTATION_REVERSE_LANDSCAPE;
					}
					else {
						// 縦にする
						if (revrota) {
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
			mActivity.setRequestedOrientation(rotate);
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
		int logLevel = Logcat.LOG_LEVEL_WARN;
		if (mWAdjust != 100) {
			mImageView.setImageBitmap(null);
		}
		super.onConfigurationChanged(newConfig);

		// 画面方向を保持
		// Configuration config = getResources().getConfiguration();
		// mIsLandscape = (config.orientation ==
		// Configuration.ORIENTATION_LANDSCAPE);

		// フローティングアイコンの表示を遅延実行させる
		startViewTimer(DEF.HMSG_EVENT_FLOATINGICON_RESET);
		// 念のため画像読み込み終了時にも実行させる
		mFloatingIconInit = false;

		if (mBitmapLoading) {
			return;
		}
		if (mInitFlg == 0) {
			// // 起動直後のみ呼び出し
			// mInitFlg = false;
			//
			// // ビットマップの設定
			// setBitmapImage();
		}
		else {
			// // 縦横で単ページと見開き切替える場合
			// if (mDispMode == DISPMODE_EXCHANGE) {
			// mImageView.updateScreenSize();

			// // イメージ拡大縮小
			// ImageScaling();
			// updateOverSize();
			// setBitmapImage();
			// return;
			// }

			// 幅調整なら回転時に再読み込み
			if (mWAdjust != 100) {
				setBitmapImage();
			}

			// 2011/11/26 Viewのサイズ変更で処理する
			// this.updateOverSize();
		}
	}

	private void SetHardwareKey(int data) {
		SetTouchPanelCommandMain(data);
	}

	@Override
	public boolean dispatchKeyEvent(KeyEvent event) {
		int logLevel = Logcat.LOG_LEVEL_WARN;
		Logcat.d(logLevel, "開始します.");
		if (event.getRepeatCount() == 0) {
			Logcat.w(Logcat.LOG_LEVEL_WARN, "[DBG] key code=" + KeyEvent.keyCodeToString(event.getKeyCode()) + " action=" + event.getAction() + " page=" + mCurrentPage);
		}

		int code = event.getKeyCode();

		if (code == KeyEvent.KEYCODE_BACK && event.getAction() == KeyEvent.ACTION_DOWN && mTapOnOff) {
			// 画面端からの戻るジェスチャーは、指を離した通知もタッチの取り消しも届かないまま
			// 戻るキーだけが届く。押下状態が残ると長押しルーペが出たままになるので、ここで解除する
			Logcat.w(Logcat.LOG_LEVEL_WARN, "[DBG] 戻るキーで押下状態を解除");
			cancelTouchState();
		}

		int found_code = -1;
		int data;
		// 登録されているハードウェアキーを探す
		for (int i = 0; i < DEF.KEYCODE_INDEX.length; i++) {
			if (DEF.KEYCODE_INDEX[i] == code) {
				// 見つかった場合はハードウェアキーの設定を取り出す
				data = SetHardwareImageViewerKeyActivity.GetHardwareKeySetData(mSharedPreferences, i + 1);
				if (data != 0) {
					// 設定があればハードウェアキーが見つかったことにする
					found_code = i;
				}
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
					data = SetHardwareImageViewerKeyActivity.GetHardwareKeySetData(mSharedPreferences, DEF.KEYCODE_INDEX.length + i + 1);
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
			data = SetHardwareImageViewerKeyActivity.GetHardwareKeySetData(mSharedPreferences, found_code + 1);
		}

		found_code = -1;
		// 戻るキー設定があるかどうかを確認する
		for (int i = 0; i < (DEF.KEYCODE_INDEX.length + DEF.KEY_CODE_CUSTOM_MAX) ; i++) {
			if (SetHardwareImageViewerKeyActivity.GetHardwareKeySetData(mSharedPreferences, i + 1) == DEF.TAP_BACK) {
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
			if (mAutoPlay) {
				// オートプレイ中は解除
				setAutoPlay(false);
			}
			if (data == 0) {
				// システム設定の場合
				switch (code) {
					case KeyEvent.KEYCODE_DPAD_RIGHT:
					case KeyEvent.KEYCODE_DPAD_LEFT: {
						// カーソル左右でページ遷移
						if ((code == (!mChgPageKey ? KeyEvent.KEYCODE_DPAD_RIGHT : KeyEvent.KEYCODE_DPAD_LEFT) && mPageWay == DEF.PAGEWAY_RIGHT) ||
							(code == (!mChgPageKey ? KeyEvent.KEYCODE_DPAD_LEFT : KeyEvent.KEYCODE_DPAD_RIGHT) && mPageWay != DEF.PAGEWAY_RIGHT)) {
							// 次ページへ
							if (mChgPageNext && mPageWay != DEF.PAGEWAY_RIGHT) {
								prevPage();
							}
							else {
								nextPage();
							}
						}
						else {
							// 前ページへ
							if (mChgPageNext && mPageWay != DEF.PAGEWAY_RIGHT) {
								nextPage();
							}
							else {
								prevPage();
							}
						}
						break;
					}
					case KeyEvent.KEYCODE_DPAD_UP: {
						// 前ページへずらす
						shiftPage(-1);
						break;
					}
					case KeyEvent.KEYCODE_DPAD_DOWN: {
						// 次ページへずらす
						shiftPage(1);
						break;
					}
					case KeyEvent.KEYCODE_MENU: {
						// 独自メニュー表示
						openMenu();
						return true;
					}
					case KeyEvent.KEYCODE_DEL:
					case KeyEvent.KEYCODE_BACK: {
						if (Build.VERSION.SDK_INT >= 36 && code == KeyEvent.KEYCODE_BACK) {
							// Android16以降の戻るキーの場合は予測型戻るジェスチャーに委ねる(ランチャーからの戻るキーの呼び出しに対応)
							return true;
						}
						operationBack();
						return true;
					}
					case KeyEvent.KEYCODE_VOLUME_DOWN:
					case KeyEvent.KEYCODE_VOLUME_UP: {
						// ボリュームモード
						if (mVolKeyMode == DEF.VOLKEY_NONE) {
							// Volキーを使用しない
							break;
						}
						int move = mVolKeyMode == DEF.VOLKEY_DOWNTONEXT ? 1 : -1;
						if (event.getKeyCode() == KeyEvent.KEYCODE_VOLUME_UP) {
							move *= -1;
						}
						// 読込中の表示
						startScroll(move);
						return true;
					}
					case KeyEvent.KEYCODE_SPACE: {
						int meta = event.getMetaState();
						int move = (meta & KeyEvent.META_SHIFT_ON) == 0 ? 1 : -1;
						// 読込中の表示
						startScroll(move);
						return true;
					}
					case KeyEvent.KEYCODE_CAMERA:
					case KeyEvent.KEYCODE_FOCUS: {
						if (mRotateBtn == 0) {
							break;
						}
						else if (event.getKeyCode() != mRotateBtn) {
							return true;
						}
						mActivity.SetRotate(mViewRota, mRevtRota);
						break;
					}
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
							if (mVolKeyMode == DEF.VOLKEY_NONE) {
								// Volキーを使用しない
								break;
							}
							return true;
						default:
							break;
					}
					break;
				default:
					// 通常設定の場合
					mAutoRepeatCheck = false;
					return true;
			}
		}
		// 自動生成されたメソッド・スタブ
		return super.dispatchKeyEvent(event);
	}

	String mMessage = "";
	String mMessage2 = "";
	String mWorkMessage = "";
	// スレッドからの通知取得
	public boolean handleMessage(Message msg) {
		if (msg == null || isFinishing() || isDestroyed()) {
			return false;
		}
		int logLevel = Logcat.LOG_LEVEL_WARN;
		Logcat.d(logLevel, "開始します. msg.what=" + msg.what);

		// 次のイベント時間
		long now = SystemClock.uptimeMillis();
		int t = (int) (now - mEffectStart);

		if (DEF.ToastMessage(mActivity, msg)) {
			// HMSG_TOASTならトーストを表示して終了
			return true;
		}

		switch (msg.what) {
			case DEF.HMSG_RECENT_RELEASE:
				// 最新バージョンを表示
				mInformation.showRecentRelease();
				return true;

			case DEF.HMSG_PROGRESS_IMAGE_START:
			case DEF.HMSG_PROGRESS_IMAGE:
				// 読込中の表示
				synchronized (this) {
					if (!isFinishing() && mProgressHelper != null) {
						// ページ読み込み中
						Bundle bundle = msg.getData();
						long arg3 = bundle.getLong("arg3");
						long arg4 = bundle.getLong("arg4");
						mProgressHelper.setProgress(msg.arg1, arg3, arg4);
					}
				}
				return true;
			case DEF.HMSG_EPUB_PARSE:
			case DEF.HMSG_HTML_PARSE:
				// 読込中の表示
				return true;

			case DEF.HMSG_SUB_MESSAGE:
				// 読込中の表示
				return true;

			case DEF.HMSG_WORKSTREAM:
				// 読込中の表示
				return true;

			case DEF.HMSG_EVENT_TOUCH_ZOOM:
//				Logcat.d(logLevel, "msg=" + msg.what + ", arg1=" + msg.arg1 + ", count" + mLongTouchCount);

				if (mLongTouchCount == msg.arg1 && !mDoubleTapGuardOn && !mZoomOff) {
					// 最新のタイマーの時だけ処理
					// ダブルタップの処理があった場合は長押しと判断されてしまうので無視する
					if (mTouchFirst && mTapOnOff && !mBitmapLoading) {
						// 指が触れている間だけルーペを出す(離した後や読み込み中には出さない)
						if (mVibFlag) {
							// 振動
							mVibrator.vibrate(TIME_VIB_RANGE);
						}

						// バックグラウンドでのキャッシュ読み込み停止
						if (mBackgroundPause) {
							mImageMgr.setCacheSleep(true);
						}
						// タッチ位置が範囲内の時だけ処理
						mLongTouchMode = true;
						mImageView.setZoomMode(true);
						// ズーム解除用のイベントを登録
						startLongTouchTimer(DEF.HMSG_EVENT_TOUCH_ZOOM_OFF);
					}
				}
				return true;
			case DEF.HMSG_EVENT_TOUCH_ZOOM_OFF:
				// ズーム解除用のイベント
				if (mLongTouchCount == msg.arg1) {
					// 最新のタイマーの時だけ処理
					if (!mTapOnOff) {
						// タッチオフの場合
						if (mLongTouchMode) {
							// ズーム表示解除
							mImageView.setZoomMode(false);
							mLongTouchMode = false;
						}
					}
				}
				return true;
			case DEF.HMSG_EVENT_LONG_TAP:
				// 誤動作防止のためmsg.arg1 + 1も対象とした
				if (mLongTouchCount == msg.arg1 || mLongTouchCount == msg.arg1 + 1) {
					if (mTouchFirst) {
						// タッチ位置が範囲内の時だけ処理
						Logcat.v(logLevel, "HMSG_EVENT_LONG_TAP");
						SetTouchPanelCommand(3);
					}
				}
				return true;
			case DEF.HMSG_EVENT_TOUCH_TOP:
			case DEF.HMSG_EVENT_TOUCH_BOTTOM:
//				Logcat.d(logLevel, "msg=" + msg.what + ", arg1=" + msg.arg1 + ", count" + mLongTouchCount);

				if (mLongTouchCount == msg.arg1) {
					// 最新のタイマーの時だけ処理
					if (mTouchFirst) {
						// 上部の操作エリア
						mGuideView.eventTouchTimer();
					}
				}
				return true;

			case DEF.HMSG_EVENT_EFFECT:
			case DEF.HMSG_EVENT_EFFECT_NEXT:
				if (msg.arg1 != mEffectGen) {
					// 新しいめくりが始まっているので、古い効果のタイマーは捨てる
					Logcat.w(Logcat.LOG_LEVEL_WARN, "古い効果のタイマーを破棄. what=" + msg.what + " gen=" + msg.arg1 + " 現在=" + mEffectGen);
					break;
				}
				// 稼働中のみ次のイベント登録
				if (logLevel <= Logcat.LOG_LEVEL_DEBUG) {
					String now_ms = (new SimpleDateFormat("HH:mm:ss.SSS", Locale.getDefault())).format(now);
					String effect_ms = (new SimpleDateFormat("HH:mm:ss.SSS", Locale.getDefault())).format(mEffectStart);
					Logcat.v(logLevel, "EVENT_EFFECT: now=" + now_ms + ", mEffectStart=" + effect_ms + ", mEffectTime=" + mEffectTime + ", t=" + t);
				}
				if (t >= mEffectTime) {
					// mEffectTimeミリ秒を超えている
					mEffectRate = 0.0f;
				}
				else {
					// mEffectTimeミリ秒未満
					mEffectRate = ((float) (mEffectTime - t)) / (float) mEffectTime * (mEffectRate > 0 ? 1.0f : -1.0f);
				}
				if (mEffectRate == 0.0f) {
					// エフェクトの終わりには以前のページ表示をしない
					Logcat.w(Logcat.LOG_LEVEL_WARN, "エフェクト終了. what=" + msg.what + ", t=" + t + ", mEffectTime=" + mEffectTime + ", mBitmapLoading=" + mBitmapLoading);
					if (!mBitmapLoading) {
						// 次のページを読み込み中(連続めくり)なら、旧ページの背景はそのまま残す
						mImageView.createBackground(false);
					}
				}
				// エフェクト位置
				mImageView.setEffectRate(mEffectRate);

				Logcat.v(logLevel, "EVENT_EFFECT: mEffectRate=" + mEffectRate);
				if (mEffectRate != 0.0f) {
					// エフェクト中は次のイベントを登録
					startViewTimer(DEF.HMSG_EVENT_EFFECT_NEXT);
				}
				else {
					// エフェクト無しのときはそのまま修了
					mLoadingNext = true;
					Logcat.v(logLevel, "EVENT_EFFECT: SET mBitmapLoading = false");
					// スクロール移動で描画が停止するのでコメントアウトにする
//					mBitmapLoading = false;
					if (mAutoPlay) {
						startViewTimer(DEF.HMSG_EVENT_AUTOPLAY);
					}
				}
				break;

			case DEF.HMSG_EVENT_SCROLL:
			case DEF.HMSG_EVENT_SCROLL_NEXT:
				Logcat.v(logLevel, "HMSG_EVENT_SCROLL:");
				// スクロールで移動
				boolean effectcheck;
				if (mImageView.checkScrollWait()) {
					// 斜め方向の場合
					effectcheck = mImageView.moveToNextPoint(mScrlDiag);
				}
				else {
					effectcheck = mImageView.moveToNextPoint(mVolScrl);
				}
				if (effectcheck) {
					// エフェクト中は次のイベントを登録
					startViewTimer(DEF.HMSG_EVENT_SCROLL_NEXT);
				}
				else {
					// エフェクト無しのときはそのまま修了
					mLoadingNext = true;
					// スクロール移動で描画が停止するのでコメントアウトにする
//					mBitmapLoading = false;
					mScrolling = false;
					if (mAutoPlay) {
						startViewTimer(DEF.HMSG_EVENT_AUTOPLAY);
					}
				}
				break;

			case DEF.HMSG_EVENT_LOADING:
			case DEF.HMSG_EVENT_LOADING_NEXT:
				// イメージをローディング中
				if (mEffect != 0 && mBitmapLoading && t > mEffectTime) {
					mGuideView.countLoading(true);
					startViewTimer(DEF.HMSG_EVENT_LOADING_NEXT);
				}
				break;

			case DEF.HMSG_EVENT_AUTOPLAY:
				// スクロールで移動
				if (mAutoPlay) {
					startScroll(1);
				}
				break;

			case DEF.HMSG_LOAD_END: // 画像読み込み終了
				Logcat.v(logLevel, "HMSG_LOAD_END: mEffectRate=" + mEffectRate);
				Logcat.w(Logcat.LOG_LEVEL_WARN, "[DBG] loadEnd page=" + mCurrentPage + " effRate=" + mEffectRate);
				Logcat.w(Logcat.LOG_LEVEL_WARN, "画像読み込み完了. mBitmapLoading=" + mBitmapLoading + ", mEffect=" + mEffect + ", mPageSelecting=" + mPageSelecting + ", mEffectRate=" + mEffectRate);
				if (mBitmapLoading) {
					// ここでフラグをクリア
					mBitmapLoading = false;
					// Loading中を消去
					if (mSourceImage[0] != null) {
						mGuideView.setLodingState();
					}
					else {
						mGuideView.setLodingState(mLoadErrStr);
					}

					// 表示中の画像が1枚か2枚かを判定
					int shareType;
					if (mSourceImage[0] != null && mSourceImage[1] != null) {
						shareType = DEF.SHARE_LR;
					}
					else {
						shareType = DEF.SHARE_SINGLE;
					}

					// ページ番号入力が開いていたら共有タイプを設定
					if (PageSelectDialog.mIsOpened) {
						mPageDlg.setShareType(shareType);
					}
					// サムネイルページ選択が開いていたら共有タイプを設定
					if (PageThumbnail.mIsOpened) {
						mThumbDlg.setShareType(shareType);
					}

					// ビットマップを設定
					synchronized (mImageView) {
						mImageView.setPageBack(mPageBack);
						mImageView.setImageBitmap(mSourceImage);
						// 2011/11/18 ルーペ機能
						this.updateOverSize(false);
					}
					if (mTerminate) {
						AbortToast();
						finish();
					}

					if (mEffect != 0 && !mPageSelecting && mEffectRate == 0.0f) {
						// エフェクト開始
						// 次のページ遷移が予約されている場合はエフェクトしない
						startViewTimer(DEF.HMSG_EVENT_EFFECT);
					}
					else {
						if (mEffectRate == 0.0f) {
							// 以前のページ表示を終了
							mImageView.createBackground(false);
						}
						// 前のめくり効果がまだ続いている(連続めくりで、効果の途中に次のページの読み込みが終わった)ときは、
						// ここで背景を消すと効果の残りのコマが旧ページなしで描かれる.
						// 背景はその効果の終了時(HMSG_EVENT_EFFECT_NEXTで割合が0になったとき)に消える

						// エフェクト無しのときはそのまま終了
						mLoadingNext = true;
						// スクロール移動で描画が停止するのでコメントアウトにする
//						mBitmapLoading = false;
						mPageSelecting = false;
						if (mAutoPlay) {
							startViewTimer(DEF.HMSG_EVENT_AUTOPLAY);
						}
					}
					mGuideView.countLoading(false);

					String pagenum = null;
					if (mPnumDisp) {
						if (mPnumFormat == 0 || mSourceImage[1] == null) {
							pagenum = (mCurrentPage + 1) + " / " + mImageMgr.length();
						}
						else {
							pagenum = (mCurrentPage + 1) + " - " + (mCurrentPage + 2) + " / " + mImageMgr.length();
						}
					}
					mGuideView.setPageNumberFormat(mPnumDisp, mPnumFormat, mPnumPos, mPnumSize, mPnumColor);
					mGuideView.setPageNumberString(pagenum);

					// 現在ページを保存
					if (mSavePage) {
						saveCurrentPage();
					}
					if (mNextPage != -1 && !mBitmapLoading) {
						// ページ選択
						if (mCurrentPage != mNextPage) {
							Logcat.d(logLevel, "current:" + mCurrentPage + ", next:" + mNextPage + " (LoadEnd)");
							mCurrentPage = mNextPage;

							// ページ変更時に振動
							startVibrate();
							mPageBack = false;
							setBitmapImage();
							mPageSelecting = true;
						}
						mNextPage = -1;
					}
					// バックグラウンドでのキャッシュ読み込み再開
					if (mBackgroundPause) {
						startViewTimer(DEF.HMSG_EVENT_BACKGROUND_CACHE);
//						mImageMgr.setCacheSleep(false);
					}
				}
				if (!mFloatingIconInit) {
					// 念のため画像読み込み終了時にも実行させる
					mFloatingIconInit = true;
					// フローティングアイコンをセット
					AddButton(layout, mActivity);
				}
				return true;

			case DEF.HMSG_ERROR:
				Resources abortres = mActivity.getResources();
				// 警告のダイアログを出してビューアを終了させる
				new AlertDialog.Builder(this, R.style.MyDialog)
					.setTitle(abortres.getString(R.string.readerror))
					.setMessage(abortres.getString(R.string.readerrormessage))
					.setPositiveButton(abortres.getString(R.string.aboutOK), (dialog, which) -> {
					dialog.dismiss();
					finish();
				})
				.setIcon(android.R.drawable.ic_dialog_alert)
				.show();
				return true;

			case DEF.HMSG_PROGRESS_FILE_ERROR:
				Resources abortres2 = mActivity.getResources();
				// 警告のダイアログを出してビューアを終了させる
				new AlertDialog.Builder(this, R.style.MyDialog)
					.setTitle(abortres2.getString(R.string.readerror))
					.setMessage(abortres2.getString(R.string.fileerrormessage))
					.setPositiveButton(abortres2.getString(R.string.aboutOK), (dialog, which) -> {
					dialog.dismiss();
					finish();
				})
				.setIcon(android.R.drawable.ic_dialog_alert)
				.show();
				return true;

			case DEF.HMSG_CACHE:
				// アクセス状態表示フラグ
				if (mAccessLamp) {
					// 読込中の表示
					int mark;
					if (msg.arg1 < 0) {
						mark = 0;
					}
					else {
						mark = msg.arg2;
					}
					mGuideView.setCacheMark(mark);
				}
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
					// else
					startScroll(1);
				}
				else if (msg.arg1 == NOISE_PREVPAGE) {
					if (mNoiseScroll != 0) {
						// スクロール停止
						mNoiseScroll = 0;
					}
					// else
					startScroll(-1);
				}
				else if (msg.arg1 == NOISE_NEXTSCRL || msg.arg1 == NOISE_PREVSCRL) {
					int way = 1;
					if (msg.arg1 == NOISE_PREVSCRL) {
						way = -1;
					}

					// 読込中の表示
					if (mImageView.checkScrollPoint() && (mNoiseScroll != 0 && way == mNoiseScroll)) {
						mImageView.moveToNextPoint(mNoiseScrl);
					}
					else {
						mNoiseScroll = way;
						// 次のポイントへスクロール開始
						if (mImageView.setViewPosScroll(mNoiseScroll)) {
						}
					}
				}
				return true;

			case DEF.HMSG_LOADING:
				// アクセス状態表示フラグ
				if (mAccessLamp) {
					// 読み込み済みデータサイズの表示
					mGuideView.setLodingState((msg.arg1 >> 8) & 0xFF, msg.arg1 & 0xFF, msg.arg1 >> 24, msg.arg2);
				}
				return true;

			case DEF.HMSG_PROGRESS_IMAGE_END:
				synchronized (this) {
					if (mProgressHelper != null) {
						mProgressHelper.finish();
						mProgressHelper = null;
					}
				}
				return true;

			case DEF.HMSG_READ_END:
				// 読込中の表示
				synchronized (this) {
					if (mProgressHelper != null) {
						mProgressHelper.finish();
						mProgressHelper = null;
					}
				}
				mListLoading = false;
				if (mTerminate) {
					AbortToast();
					finish();
				}

				// intentから取り出した画像ファイル名からページ番号を決定するとバグが発生するため反映しない
				// バックグラウンドでの実行を許可すると復帰時にonCreate()が呼ばれる
				// ビュワーを開いた後でintentにページ位置を上書きしても効果がない
				if (mImageName != null && !mImageName.isEmpty()) {
					int page = mImageMgr.search(mImageName);
					if (page != -1) {
						mCurrentPage = page;
					}
				}

				// 既読の場合は最終ページ
				if (mImageMgr.length() == 0) {
					mCurrentPage = 0;
				}
				else if (mCurrentPage < 0) {
					mCurrentPage = mImageMgr.length() - 1;
				}
				else if (mCurrentPage >= mImageMgr.length()) {
					mCurrentPage = mImageMgr.length() - 1;
				}
				if (mReloadPage != -1) {
					// リロード時はページを戻す
					mCurrentPage = mReloadPage;
					mReloadPage = -1;
				}

				mThumID = System.currentTimeMillis();
				mPageBack = false;
				setBitmapImage();
				break;
			case DEF.HMSG_PROGRESS_CANCEL:
				// Thread を停止
				if (mImageMgr != null) {
					mImageMgr.setBreakTrigger();
				}
				if (mNoneProgressDialog != null) {
					mNoneProgressDialog.dismissAllowingStateLoss();
					mNoneProgressDialog = null;
				}
				mTerminate = true;
				mReadBreak = true;
				// トースト表示させる
				Resources res = mActivity.getResources();
				Toast.makeText(this, res.getString(R.string.cancelloadpage), Toast.LENGTH_SHORT).show();
				break;
			case DEF.HMSG_EVENT_FLOATINGICON:
				ExecFloatingIconCommand(FloatingIconEditDialog.COMMAND_ID[msg.arg1]);
				break;
			case DEF.HMSG_EVENT_FLOATINGICON_RESET:
				// フローティングアイコンをセット
				AddButton(layout, mActivity);
				break;
			case DEF.HMSG_EVENT_FLOATINGICON_CURSOR:
				// 十字アイコンの設定の通知があった場合
				// 十字アイコン移動前に縦と横の座標をバックアップ
				mFloatingIconHorizontalBackup = mFloatingIconHorizontal;
				mFloatingIconVerticalBackup = mFloatingIconVertical;
				// 十字アイコン移動のモードにする
				mFloatingIconCursorRestore = true;
				// 画面の輝度を下げる描画を行う
				mFloatingIconCursorSw = true;
				mImageView.ViewFloatingIconCursorSw(true);
				// 縦と横の割合から十字アイコンの座標を求めて表示
				PutViewFloatingIconCursor();
				break;
			case DEF.HMSG_EVENT_FLOATINGICON_BACKUPRESTORE:
				// 十字アイコン移動前のバックアップの書き戻しの通知があった場合
				if (mFloatingIconCursorRestore) {
					// 十字アイコン移動のモードだった場合はバックアップから書き戻す
					mFloatingIconCursorRestore = false;
					FloatingIconDialog.SetFloatingIconCursor(mFloatingIconHorizontalBackup, mFloatingIconVerticalBackup);
					mFloatingIconHorizontal = mFloatingIconHorizontalBackup;
					mFloatingIconVertical = mFloatingIconVerticalBackup;
				}
				break;
			case DEF.HMSG_EVENT_TOOLBAR:
				// ツールバーのタッチイベントを実行
				ToolbarDialog.SetListner(msg.arg1);
				break;
			case DEF.HMSG_EVENT_BACKGROUND_CACHE:
				mImageMgr.setCacheSleep(false);
				break;
			case DEF.HMSG_EVENT_ZOOMLEVELUPDATE:
				// ズームレベルの表示更新
				if (mAdjustZoomSameAsPinch) {
					// ズーム処理をピンチインアウトに合わせる
					mPinchScaleSel = msg.arg1;
					setAdjustZoomSameAsPinch();
				}
				else {
					// 描画スレッド停止
					mImageView.lockDraw();
					synchronized (mImageView) {
						// スケーリング変更
						mPinchScale = msg.arg1;
						mImageMgr.setImageScale(mPinchScale);
						// イメージ拡大縮小
						ImageScaling();
					}
					// ビットマップを調整
					this.updateOverSize(true);
					// 描画スレッド開始
					mImageView.update(true);
				}
				break;
			case DEF.HMSG_EVENT_ZOOMLEVELDECISION:
				// ズームレベルの設定保存
				// 値を保存
				mPinchScaleSel = mPinchScale;
				Editor ed = mSharedPreferences.edit();
				// ※既存の値が読み込めないので戻した
//				savePinchScale(ed, mPinchScale);
				ed.putString(DEF.KEY_PinchScale, Integer.toString(mPinchScale));
				ed.apply();
				break;
			case DEF.HMSG_EVENT_ZOOMLEVELUNDO:
				// ズームレベルを元に戻す
				// 描画スレッド停止
				mImageView.lockDraw();
				synchronized (mImageView) {
					// スケーリング変更
					mPinchScale = mPinchScaleSel;
					mImageMgr.setImageScale(mPinchScaleSel);
					// イメージ拡大縮小
					ImageScaling();
				}
				// ビットマップを調整
				this.updateOverSize(true);
				// 描画スレッド開始
				mImageView.update(true);
				break;
			case DEF.HMSG_EVENT_ZOOMVIEWOFF:
				// 画面更新中の文字を消す
				mGuideView.setGuideText(null);
				break;
			case DEF.HMSG_EVENT_RELOAD:
				// リロード用に現在のページを保存
				mReloadPage = mCurrentPage;
				// リロード時は再描画のスレッド開始
				mZipLoad = new ZipLoad(mHandler, this);
				mZipThread = new Thread(mZipLoad);
				mZipThread.start();
				break;
		}
		return false;
	}

	// ピンチズームの更新
	private void SetPinchScaleSetting() {
		if (mPinchScaleSetting) {
			// スケーリング中だった場合は解除
			mPinchScaleSetting = false;
			// サイズ変更終了
			mImageView.setPinchChanging(0);
			// 画面更新中の文字を表示
			Resources res = mActivity.getResources();
			mGuideView.setGuideText(res.getString(R.string.MesUpscaling));
			// ピンチズームが変更されていれば画面更新
			if (mPinchScale != mPinchScaleSel) {
    			mImageView.lockDraw();
				synchronized (mImageView) {
					mPinchScale = mPinchScaleSel;
					// スケーリング変更
					mImageMgr.setImageScale(mPinchScale);
					// イメージ拡大縮小
					ImageScaling();
				}
				// ビットマップを調整
				this.updateOverSize(true);
				// 描画スレッド開始
				mImageView.update(true);
			}
			// 画面更新中の文字を消す
			mGuideView.setGuideText(null);
		}

	}

	public void setBitmapImage() {
		int logLevel = Logcat.LOG_LEVEL_WARN;
		Logcat.d(logLevel, "開始します.");

		if (mImageMgr == null || mImageMgr.length() - 1 < mCurrentPage) {
			return;
		}

		// イメージの場合
		if (mBitmapLoading) {
			return;
		}
		mBitmapLoading = true;

		if (mEffectRate != 0.0f) {
			// めくり効果の途中で次のめくりが来たら、今の効果を最後まで飛ばす.
			// 途中のコマのまま背景を撮ると、その途中の画面で止まって見えるため.
			Logcat.w(Logcat.LOG_LEVEL_WARN, "効果中のめくり: 効果を終わらせて次へ. mEffectRate=" + mEffectRate + " page=" + mCurrentPage);
			mEffectGen++;	// 残っている効果のタイマーを無効にする
			mEffectRate = 0.0f;
			mImageView.setEffectRate(0.0f);
		}

		// ピンチズームの更新
		SetPinchScaleSetting();

		mImageView.lockDraw();
		mImageView.createBackground(true);
		mImageView.update(true);

		// mImageView.lockDraw();
		// スクロール移動でサーフェスビューが点滅するのでコメントアウトにする
		/*
		// 旧ビットマップを解放
		mSourceImage[0] = null;
		mSourceImage[1] = null;
		// 解放
		mImageView.setImageBitmap(mSourceImage);
		*/

		mCurrentPageHalf = false;
		mCurrentPageDual = false;
		if (!isDualView() && mCurrentPage < 0) {
			// 範囲外は読み込みしない
			mCurrentPage = 0;
		}

		// Loadingのダイアログを表示
		if (mTerminate) {
			AbortToast();
			finish();
		}

		mBmpLoad = new BmpLoad(mHandler, DEF.HMSG_LOAD_END);
		mBmpThread = new Thread(mBmpLoad);
		mBmpThread.start();

		startViewTimer(DEF.HMSG_EVENT_LOADING);
	}

	public class BmpLoad implements Runnable {
		private Handler handler;
		private int mLoadEndMsg;

		public BmpLoad(Handler handler, int msg) {
			super();
			this.handler = handler;
			mLoadEndMsg = msg;
		}

		public void run() {
			int logLevel = Logcat.LOG_LEVEL_WARN;
			Logcat.d(logLevel, "開始します.");

			// 0: 現在のページ, 1: 2ページ目, 2: 前のページ, 3: 前の2ページ目, 4: 次のページ, 5: 次の2ページ目
			//ImageData bm[] = { null, null, null, null, null, null };

			ImageData[] bm = { null, null };

			// 仮に現在ページを設定
			mImageMgr.setCurrentPage(mCurrentPage, false);

			// 並べて表示以外は1回ループ
			for (int i = 0; i < 2; i++) {
				// 並べて表示以外は1回のみ読込
				if (!isDualView() && i == 1) {
					break;
				}

				int idx;

				// 並べて表示かつページ戻りのときは2ページ目から読込み
				if (isDualView() && mPageBack) {
					idx = (i == 0) ? 1 : 0;
				}
				else {
					idx = i;
				}

				int page = mCurrentPage + idx;

				if (page >= mImageMgr.length() || page < 0) {
					// 範囲外は読み込みしない
					continue;
				}

				// ビットマップのロード
				bm[idx] = loadBitmap(page, true);
				if (bm[idx] != null && isDualView()) {
					if (i == 0) {
						if (!DEF.checkPortrait(bm[idx].Width, bm[idx].Height, mRotate)) {
							// 横長だったので次は読み込まない
							break;
						}
					}
					else if (i == 1) {
						// 2ループ目
						// 2枚目の横長チェック
						// 2つ目のBitmapが横長の場合は読み込まない
						if (!DEF.checkPortrait(bm[idx].Width, bm[idx].Height, mRotate)) {
							// 横長だったので使用しない
							bm[idx] = null;
						}
					}
				}
			}

			// bm[0]に入っているのが2ページ目(mCurrentPage+1)か
			boolean secondPageOnly = false;
			if (bm[1] != null && bm[0] == null) {
				// 片側しか読み込んでいない場合はbm[0]に移す
				bm[0] = bm[1];
				bm[1] = null;
				secondPageOnly = true;
			}

			boolean isSingle = false; // 現在ページが単ページか
			if (isHalfView() && bm[0] != null) {
				if ((checkAnimeOn() || checkSingleAnimeImage()) && checkAnimeExtType(mCurrentPage)) {
					// アニメーションを表示する場合は横長画面でも単ページ扱いにする
					mHalfPos = HALFPOS_1ST;
					mSourceImage[0] = bm[0];
				}
				else if (!DEF.checkPortrait(bm[0].Width, bm[0].Height, mRotate)) {
					// 横長画像であれば分割
					mSourceImage[0] = bm[0];
					// ズーム時に転送サイズが0になるが一先ず有効にする
					if ((mHalfPos == HALFPOS_2ND && mPageWay == DEF.PAGEWAY_RIGHT) || (mHalfPos != HALFPOS_2ND && mPageWay == DEF.PAGEWAY_LEFT)) {
						// 左側用にする
						mSourceImage[0].HalfMode = ImageData.HALF_LEFT;
					}
					else {
						// 右側用にする
						mSourceImage[0].HalfMode = ImageData.HALF_RIGHT;
					}
					// スクロール移動でページめくりに失敗する場合があるが一先ず有効にする
					mCurrentPageHalf = true;
				}
				else {
					mHalfPos = HALFPOS_1ST;
					mSourceImage[0] = bm[0];
				}
				// 単ページ扱いにする
				mSourceImage[1] = null;
			}
			else if (isDualView()) {
				if (bm[0] != null && bm[1] != null) {
					if (mCurrentPage == 0 && mTopSingle) {
						// 1ページのみ出力
						mHalfPos = HALFPOS_1ST;
						if (mPageBack) {
							// 戻りの場合は2ページ目にする
							mSourceImage[0] = (mPageWay != DEF.PAGEWAY_LEFT) ? bm[1] : bm[0];
							mSourceImage[1] = null;
							mCurrentPage = 1;
						}
						else {
							// 戻りじゃない場合は1ページ目にする
							mSourceImage[0] = (mPageWay != DEF.PAGEWAY_LEFT) ? bm[0] : bm[1];
							mSourceImage[1] = null;
							mCurrentPage = 0;
						}
						isSingle = true;
					}
					else {
						// 並べて表示
						// ページ方向が逆なら左右の並びを入れ替える
						if (mPageWay != DEF.PAGEWAY_LEFT) {
							mSourceImage[0] = bm[0]; // 右描画用
							mSourceImage[1] = bm[1]; // 左描画用
						}
						else {
							mSourceImage[0] = bm[1]; // 右描画用
							mSourceImage[1] = bm[0]; // 左描画用
						}

						mCurrentPageDual = true;
						mHalfPos = HALFPOS_1ST;
					}
				}
				else {
					// 1ページをそのまま出力
					mHalfPos = HALFPOS_1ST;
					mSourceImage[0] = bm[0];
					mSourceImage[1] = null;
					if (mPageBack && secondPageOnly) {
						// 戻りで2ページ目だけを表示する場合は2ページ目にする
						// (2ページ目が範囲外で1ページ目だけを読んだときに加算すると、ページ数と同じ番号になって範囲外になる)
						mCurrentPage++;
					}
					isSingle = true;
				}
			}
			else if (bm[0] != null) {
				// 1ページをそのまま出力
				mHalfPos = HALFPOS_1ST;
				mSourceImage[0] = bm[0];
				mSourceImage[1] = null;
			}
			bm[0] = null;
			bm[1] = null;

			// 正しい現在頁
			mImageMgr.setCurrentPage(mCurrentPage, isSingle);

			// 拡大/縮小
			ImageScaling();

			if (mImageMgr.mAnimeList != null && mAnimationEnable && (!mScrlNext || mAnimationForce) && checkAnimeExtType(mCurrentPage)) {
				// 以前の表示を取り消す前に背景を塗りつぶす
				mImageView.ViewOff(true);
				// 以前の表示を取り消す
				stopGifAnimation();
				if (!mImageMgr.mAnimeList[mCurrentPage].getAnimeFile()) {
					// アニメーションを表示しない場合は元のスケールに戻す
					mImageMgr.setImageScale(mPinchScale);
					ImageScaling();
					// 塗りつぶしをオフにする
					mImageView.ViewOff(false);
				}
				else if (!mAnimationScan) {
					// アニメーション可能かどうかをチェック
					if (mImageMgr.checkAnimeEnable(mCurrentPage)) {
						// アニメーション可能だった場合
						// アニメーションを表示中は画面内に収めるため最小にする
						mImageMgr.setImageScale(1);
						ImageScaling();
						// アニメーションを表示
						mImageMgr.loadAnime(mCurrentPage);
					}
					else {
						// アニメーションを表示しない場合は元のスケールに戻す
						mImageMgr.setImageScale(mPinchScale);
						ImageScaling();
						// 塗りつぶしをオフにする
						mImageView.ViewOff(false);
					}
				}
				else if (mImageMgr.mAnimeList[mCurrentPage].getAnimeOn()) {
					// アニメーションを表示中は背景を塗りつぶす
					mImageView.ViewOff(true);
					// アニメーションを表示中は画面内に収めるため最小にする
					mImageMgr.setImageScale(1);
					ImageScaling();
					// アニメーションを表示
					mImageMgr.loadAnime(mCurrentPage);
				}
				else {
					// アニメーションを表示しない場合は元のスケールに戻す
					mImageMgr.setImageScale(mPinchScale);
					ImageScaling();
					// 塗りつぶしをオフにする
					mImageView.ViewOff(false);
				}
			}

			if (mImageMgr.mAnimeFile && mAnimationEnable && mArchiveAnimationEnable && (!mScrlNext || mAnimationForce) && checkAnimeExtType(mCurrentPage)) {
				// 以前の表示を取り消す前に背景を塗りつぶす
				mImageView.ViewOff(true);
				// 以前の表示を取り消す
				stopGifAnimation();
				// アニメーション可能かどうかをチェック
				if (mImageMgr.checkAnimeEnable(mCurrentPage)) {
					// アニメーション可能だった場合
					// アニメーションを表示中は画面内に収めるため最小にする
					mImageMgr.setImageScale(1);
					ImageScaling();
					// アニメーションを表示
					mImageMgr.loadAnime(mCurrentPage);
				}
				else {
					// アニメーションを表示しない場合は元のスケールに戻す
					mImageMgr.setImageScale(mPinchScale);
					ImageScaling();
					// 塗りつぶしをオフにする
					mImageView.ViewOff(false);
				}
			}

			if (checkSingleAnimeImage() && checkAnimeExtType(mCurrentPage)) {
				// 単独の画像ファイルの場合
				if (FileAccess.accessType(mUriPath) == DEF.ACCESS_TYPE_SAF) {
					// SAFの場合は特別に処理
					Uri fileUri = Uri.parse(mFilePath);
					File safeCacheDir = mActivity.getCacheDir();
					File tempFile = new File(safeCacheDir, "saf_temp_anime" + mTimestamp + mImageMgr.mFileList[mCurrentPage].name);
					if (tempFile.exists()) {
						// ファイルが存在すれば読み込み動作はスキップ
					}
					else {
						// 読み込み動作を行いローカルファイルへ書き出す
						DocumentFile documentFile = DocumentFile.fromSingleUri(mActivity, fileUri);
						if (documentFile != null && documentFile.exists()) {
							long fileSize = documentFile.length();
							long readsize = 0;
							mImageMgr.mMessageMode = DEF.MESSAGE_IMAGE_START;
							mImageMgr.sendProgress(0, 0, 0, 0);
							try (InputStream bis = mActivity.getContentResolver().openInputStream(fileUri);
								OutputStream out = new FileOutputStream(tempFile)) {
								// 16KBのバッファ
								byte[] buffer = new byte[16384];
								int bytesRead;
								// データを読み込みながらローカルファイルへ書き出す
								while ((bytesRead = bis.read(buffer)) != -1) {
									out.write(buffer, 0, bytesRead);
									readsize += bytesRead;
									int nowpercent = (int)((float)readsize * 100 / (float)fileSize);
									mImageMgr.sendProgress(0, nowpercent, readsize, fileSize);
								}
								// 残りのデータを確実に書き出す
								out.flush();
							}
							catch (Exception e) {
							}
							mImageMgr.mMessageMode = DEF.MESSAGE_IMAGE_END;
							mImageMgr.sendProgress(0, 0, 0, 0);
						}
					}
					try {
						// デコーダーへファイルを送る
						ImageDecoder.Source source = ImageDecoder.createSource(tempFile);
						// デコード結果を得る
						Drawable drawable = ImageDecoder.decodeDrawable(source);
						if (drawable instanceof AnimatedImageDrawable) {
							// 可能だった場合
							// アニメーションを表示中は画面内に収めるため最小にする
							mImageMgr.setImageScale(1);
							ImageScaling();
							// アニメーションを表示
							PutAnimation(tempFile);
						}
					}
					catch (Exception e) {
					}
				}
			}

			// 終了通知
			Message message = new Message();
			message.what = mLoadEndMsg;
			handler.sendMessage(message);
		}
	}

	// 単独のアニメーション画像ファイルかどうかをチェック
	private boolean checkSingleAnimeImage() {
		return mImageMgr.mAnimeList == null && !mImageMgr.mAnimeFile && mAnimationEnable && (!mScrlNext || mAnimationForce);
	}
	private boolean checkAnimeExtType(int page) {
		return mImageMgr.getExttype(page) == FileData.EXTTYPE_WEBP || mImageMgr.getExttype(page) == FileData.EXTTYPE_GIF;
	}

	// Bitmapを読み込む
	private ImageData loadBitmap(int page, boolean notice) {
		int logLevel = Logcat.LOG_LEVEL_WARN;
		Logcat.d(logLevel, "開始します.");

		ImageData bm = null;

		try {
			bm = mImageMgr.loadBitmap(page, notice);
		} catch (Exception ex) {
			Message message = new Message();
			message.what = DEF.HMSG_ERROR;
			message.obj = ex.getMessage();
			mHandler.sendMessage(message);
			return null;
		}
		return bm;
	}

	/**
	 * View がクリックされた時に発生します。
	 */
	public void ChangeScale(int mode) {
		int logLevel = Logcat.LOG_LEVEL_WARN;
		Logcat.d(logLevel, "開始します.");

		mScaleMode = mode;

		setMgrConfig(true);
		// イメージ拡大縮小
		ImageScaling();

		this.updateOverSize(true);

		// 第3引数は、表示期間（LENGTH_SHORT、または、LENGTH_LONG）
		// Toast.makeText(this, strScaleMode, Toast.LENGTH_SHORT).show();

		SharedPreferences sp = PreferenceManager.getDefaultSharedPreferences(this);
		Editor ed = sp.edit();
		ed.putInt("scalemode", mScaleMode);
		ed.apply();
	}

	/**
	 * ページ並びを逆順にする
	 */
	public void reverseOrder() {
		int logLevel = Logcat.LOG_LEVEL_WARN;
		Logcat.d(logLevel, "開始します.");

		mReverseOrder = !mReverseOrder;
		mImageMgr.reverseOrder();
		setMgrConfig(false);

		// イメージ拡大縮小
		ImageScaling();
		this.updateOverSize(false);
		setBitmapImage();
	}

	//指定したページをクロップして書庫／フォルダのサムネイルに設定
	public void setThumbCropped(int page) {
		int logLevel = Logcat.LOG_LEVEL_WARN;
		Logcat.d(logLevel, "開始します.");

		int thumbH = DEF.calcThumbnailSize(SetFileListActivity.getThumbSizeH(mSharedPreferences));
		int thumbW = DEF.calcThumbnailSize(SetFileListActivity.getThumbSizeW(mSharedPreferences));
		Intent intent = new Intent(mActivity, CropImageActivity.class);
		intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
		intent.putExtra("Path", mUriPath);
		intent.putExtra("File", mFileName);
		intent.putExtra("User", mUser);
		intent.putExtra("Pass", mPass);
		intent.putExtra("Page", page);
		intent.putExtra("aspectRatio", (float)thumbW / (float)thumbH);
		startActivityForResult(intent, DEF.REQUEST_CROP);
	}

	public void setThumb(Uri uri) {
		int logLevel = Logcat.LOG_LEVEL_WARN;
		Logcat.d(logLevel, "開始します.");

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
			option.inPreferredConfig = Bitmap.Config.RGB_565;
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
		}catch(IOException e){
			Logcat.e(logLevel, "error");
			Toast.makeText(mActivity, e.getLocalizedMessage(), Toast.LENGTH_SHORT).show();
			return;
		}

		bm = ImageAccess.resizeTumbnailBitmap(bm, thumW, thumH, ImageAccess.BMPCROP_NONE, ImageAccess.BMPMARGIN_NONE);
		if (bm != null) {
			ThumbnailLoader loader = new ThumbnailLoader(mActivity, "", "", null, thumbID, new ArrayList<FileData>(), thumW, thumH, 0, ImageAccess.BMPCROP_NONE, ImageAccess.BMPMARGIN_NONE, 0);
			loader.deleteThumbnailCache(mFilePath, thumW, thumH);
			loader.setThumbnailCache(mFilePath, bm);
			Toast.makeText(this, R.string.ThumbConfigured, Toast.LENGTH_SHORT).show();
		}
	}

	//指定したページを書庫／フォルダのサムネイルに設定
	public void setThumb(int page) {
		int logLevel = Logcat.LOG_LEVEL_WARN;
		Logcat.d(logLevel, "開始します.");

		long thumbID = System.currentTimeMillis();
		int thumH = DEF.calcThumbnailSize(SetFileListActivity.getThumbSizeH(mSharedPreferences));
		int thumW = DEF.calcThumbnailSize(SetFileListActivity.getThumbSizeW(mSharedPreferences));
		Bitmap bm = null;
		try {
			Object lock = mImageMgr.getLockObject();
			synchronized (lock) {
				Logcat.d(logLevel, "Call LoadThumbnail(" + page + ", " + thumW + ", " + thumH + ") start.");
				// 読み込み処理とは排他する
				mImageMgr.setAccessMode(true);
				bm = mImageMgr.LoadThumbnail(page, thumW, thumH);
			}
		} catch (Exception e) {
			Logcat.e(logLevel, "error");
		}
		if (bm != null) {
			bm = ImageAccess.resizeTumbnailBitmap(bm, thumW, thumH, ImageAccess.BMPCROP_NONE, ImageAccess.BMPMARGIN_NONE);
		}
		if (bm != null) {
			ThumbnailLoader loader = new ThumbnailLoader(mActivity, "", "", null, thumbID, new ArrayList<FileData>(), thumW, thumH, 0, ImageAccess.BMPCROP_NONE, ImageAccess.BMPMARGIN_NONE, 0);
			loader.deleteThumbnailCache(mFilePath, thumW, thumH);
			loader.setThumbnailCache(mFilePath, bm);
			Toast.makeText(this, R.string.ThumbConfigured, Toast.LENGTH_SHORT).show();
		}
	}
	public void toggleCenterMargin() {
		int logLevel = Logcat.LOG_LEVEL_WARN;
		Logcat.d(logLevel, "開始します.");

		mCMargin = !mCMargin;
		setViewConfig();
		setBitmapImage();
	}

	public void toggleCenterShadow() {
		int logLevel = Logcat.LOG_LEVEL_WARN;
		Logcat.d(logLevel, "開始します.");

		mCShadow = !mCShadow;
		setViewConfig();
		setBitmapImage();
	}

	// ズーム倍率(ピンチ操作の結果)は書庫ごとに保存する。保存がなければ100%。
	private String pinchScaleKey() {
		return DEF.createUrl(mFilePath, mUser, mPass) + "#pinchscale";
	}

	private int loadPinchScale(SharedPreferences sp) {
		int val = sp.getInt(pinchScaleKey(), 100);
		if (val < 0 || val > 250) {
			val = 100;
		}
		return val;
	}

	private void savePinchScale(Editor ed, int val) {
		if (val == 100) {
			// 既定値は保存しない(設定の肥大化を避ける)
			ed.remove(pinchScaleKey());
		}
		else {
			ed.putInt(pinchScaleKey(), val);
		}
	}

	private void setMgrConfig(boolean scaleinit) {
		int logLevel = Logcat.LOG_LEVEL_WARN;
		Logcat.d(logLevel, "開始します. scaleinit=" + scaleinit);

		if (mImageMgr != null) {
			mImageMgr.setConfig(mScaleMode, mCenter, mFitDual, mDispMode, mNoExpand, mAlgoMode, mRotate, mWAdjust
					, mWidthScale, mImgScale, mPageWay, mMgnCut, mMgnCutColor, 0, mBright, mGamma, mSharpen, mInvert, mGray, mPseLand, mMoire, mTopSingle, scaleinit, mEpubOrder, mZoomType, mContrast, mHue, mSaturation, mColoring, mMgnBlkMsk, mMarginLevel, mMarginLimit, mMarginSpace, mMarginRange, mMarginStart, mMarginAspectMask, mMarginForceIgnoreAspect, mEnableContentsFile, mKelvin, mCheckRgbLevel, mRedLevel, mGreenLevel, mBlueLevel, mExternalFilterData);
		}
		// モードが変わればスケールは初期化
		if (scaleinit) {
			SharedPreferences sharedPreferences = PreferenceManager.getDefaultSharedPreferences(this);
			synchronized (mImageView) {
				// ※既存の値が読み込めないので戻した
//				mPinchScale = loadPinchScale(sharedPreferences);
				mPinchScale = SetImageActivity.getPinScale(sharedPreferences);
				mImageMgr.setImageScale(mPinchScale);
				ImageScaling();
			}
		}
		Logcat.d(logLevel, "setMgrConfig: 終了します.");
	}

	private void setViewConfig() {
		int logLevel = Logcat.LOG_LEVEL_WARN;
		Logcat.d(logLevel, "開始します.");

		if (mImageView != null) {
			mImageView.setConfig(this, mMgnColor, mCenColor, mTopColor1, mViewPoint, mMargin, mCenter, mShadow, mZoomType, mPageWay, mScrlWay, mScrlRngW, mScrlRngH, mPrevRev, mNoExpand, mFitDual,
					mCMargin, mCShadow, mPseLand, mEffect, mScrlNext, mViewNext, mNextFilter, mDisplayPosition, mScrollMode, mInertiaScroll, mReduced);
			mImageView.setLoupeConfig(mLoupeSize);	// ルーペサイズの設定
		}
		if (mGuideView != null) {
			// 操作ガイドの設定
			mGuideView.setGuideMode(isDualView(), mBottomFile, mPageWay == DEF.PAGEWAY_RIGHT, mPageSelect, mImmEnable | mImmForce, mDisablePageButton);
		}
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

	private boolean checkAnimeOn() {
		boolean check = false;
		if ((mImageMgr.mAnimeList != null && mImageMgr.mAnimeList[mCurrentPage].getAnimeOn() || mImageMgr.checkAnimeFile(mCurrentPage)) && mAnimationEnable) {
			check = true;
		}
		return check;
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
	// 診断用: 操作の記録(PC側で [DBG] 行を3時間分だけ残す)
	private long mDbgLastMoveLog;
	private void dbgTouch(MotionEvent event) {
		int act = event.getActionMasked();
		long now = SystemClock.uptimeMillis();
		if (act == MotionEvent.ACTION_MOVE && now - mDbgLastMoveLog < 100) {
			return;
		}
		mDbgLastMoveLog = now;
		StringBuilder sb = new StringBuilder("[DBG] touch act=").append(MotionEvent.actionToString(act))
				.append(" n=").append(event.getPointerCount());
		for (int i = 0; i < event.getPointerCount() && i < 3; i++) {
			sb.append(" (").append((int) event.getX(i)).append(",").append((int) event.getY(i)).append(")");
		}
		sb.append(" page=").append(mCurrentPage).append(" effRate=").append(mEffectRate)
				.append(" longTouch=").append(mLongTouchMode).append(" loading=").append(mBitmapLoading);
		Logcat.w(Logcat.LOG_LEVEL_WARN, sb.toString());
	}

	public boolean dispatchTouchEvent(MotionEvent ev) {
		int act = ev.getActionMasked();
		if (act == MotionEvent.ACTION_CANCEL) {
			// システムにタッチを横取りされた(画面端の戻るジェスチャーなど)。
			// この通知は途中の View に消費されて onTouchEvent まで届かないことがあるので、入口で押下状態を解除する
			Logcat.w(Logcat.LOG_LEVEL_WARN, "[DBG] dispatch CANCEL flags=0x" + Integer.toHexString(ev.getFlags()));
			cancelTouchState();
		}
		return super.dispatchTouchEvent(ev);
	}

	@Override
	public boolean onTouchEvent(MotionEvent event){
		int logLevel = Logcat.LOG_LEVEL_WARN;
		dbgTouch(event);
		Logcat.d(logLevel, "開始します.");

		if (mAutoPlay) {
			Logcat.v(logLevel, "mAutoPlay");
			// オートプレイ中は解除
			setAutoPlay(false);
		}

		if (mListLoading) {
			Logcat.v(logLevel, "mListLoading");
			// ファイル一覧の読み込み中はページ操作しない
			return true;
		}
		if (mImageMgr == null || mImageMgr.length() == 0) {
			Logcat.v(logLevel, "mImageMgr == null || mImageMgr.length() == 0");
			if (mImageMgr != null) {
				// 読み込み停止
				mImageMgr.setBreakTrigger();
				// キャッシュ読込スレッド停止
				mImageMgr.closeFiles();
			}
			setResult(RESULT_OK);
			AbortToast();
			finish();
			return true;
		}
		if (mBitmapLoading) {
			// ビットマップ読込中は操作不可
			Logcat.v(logLevel, "mBitmapLoading == true");

			long now = SystemClock.uptimeMillis();
			int t = (int) (now - mEffectStart);
			if (mEffect != 0 && t >= mEffectTime) {
				// なぜか固まることがあるので暫定で実施
				// エフェクト中でない場合は mBitmapLoading を終了させる
				Logcat.w(Logcat.LOG_LEVEL_WARN, "読み込み中の固まりを解除します(応急処置). t=" + t + ", mEffectTime=" + mEffectTime + ", mEffectRate=" + mEffectRate);
				startViewTimer(DEF.HMSG_EVENT_EFFECT_NEXT);
			}
			// エフェクト中であればタッチを無視する
			int droppedAction = event.getActionMasked();
			if (droppedAction == MotionEvent.ACTION_UP || droppedAction == MotionEvent.ACTION_CANCEL) {
				// 指が離れたことまで捨てると「押したまま」の状態が残り、
				// 長押しルーペが指を離した後に出て消えなくなるので、ここで押下状態を解除する
				cancelTouchState();
			}
			return true;
		}

		float x;
		float y;
		int cx;
		int cy;
		if (!mPseLand) {
			x = event.getX();
			y = event.getY();
			cx = mImageView.getWidth();
			cy = mImageView.getHeight();
		}
		else {
			// 疑似横モード
			cx = mImageView.getHeight();
			cy = mImageView.getWidth();
			y = cy - event.getX();
			x = event.getY();
		}

		int action = event.getAction();

		// ピンチイン・アウト対応
		if (checkAnimeOn()) {
			// アニメーションを表示中はピンチイン・アウトを行わせない
		}
		else if (mPinchEnable) {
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
							mPinchScaleSel = mPinchScale;
    						mImageView.setPinchChanging(mPinchScaleSel);
    						mGuideView.setGuideText(mPinchScaleSel + "%");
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
    					if (Math.abs(x1 - x2) > mSDensity * 20 || Math.abs(y1 - y2) > mSDensity * 20) {
							// バックグラウンドでのキャッシュ読み込み停止
							if (mBackgroundPause) {
								mImageMgr.setCacheSleep(true);
							}
							// ピンチズームの更新
    						SetPinchScaleSetting();
    						// 2点間が10sp以上であれば拡大縮小開始
    						mPinchOn = true;
    						mPinchScaleSel = mPinchScale;
    						mTouchFirst = false;
    						mImageView.setZoomMode(false);
    						mLongTouchMode = false;
    					}
    				}
    			}
    		}
    		if (mPinchOn) {
    			// サイズ変更中
    			if (action == MotionEvent.ACTION_CANCEL) {
    				// サイズ変更キャンセル(画面回転など)
    				mImageView.setPinchChanging(0);
    				mGuideView.setGuideText(null);
    				mPinchOn = false;
    			}
    			else if (action2 == MotionEvent.ACTION_POINTER_1_DOWN || action2 == MotionEvent.ACTION_MOVE) {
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
    					else if (i == 1) { // if (mPinchId == (int)
    									   // event.getPointerId(i)) {
    						// 距離を求める
    						int range;
    						range = (int) Math.sqrt(Math.pow(Math.abs(x1 - x), 2) + Math.pow(Math.abs(y1 - y), 2));
    						if (mPinchDown) {
    							mPinchRange = range;
    							mPinchDown = false;
    						}
    						else {
    							// 初回は記録のみ
    							int range2 = (int)((range - mPinchRange) / (8 * mSDensity));
    							if (range2 != 0) {
    								mPinchCount = 0;
    							}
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
    							mPinchRange += range2 * (8 * mSDensity);
    						}
    						// 任意スケーリング変更中
    						mImageView.setPinchChanging(mPinchScaleSel);
    						mGuideView.setGuideText(mPinchScaleSel + "%");
    					}
    				}
    			}
    			else if (action2 == MotionEvent.ACTION_UP) {
    				// サイズ変更終了
    				if (mPinchScale != mPinchScaleSel) {
    					mImageView.lockDraw();
    				}
    				mImageView.setPinchChanging(0);
    				mGuideView.setGuideText(null);
    				mPinchOn = false;
    				mPinchDown = false;
    				if (mPinchScale != mPinchScaleSel) {
    					synchronized (mImageView) {
    						mPinchScale = mPinchScaleSel;
    						mImageMgr.setImageScale(mPinchScale);
    						ImageScaling();
    					}
    					this.updateOverSize(true);
    					mImageView.update(true);

						Editor ed = mSharedPreferences.edit();
						// ※既存の値が読み込めないので戻した
//						savePinchScale(ed, mPinchScale);
						ed.putString(DEF.KEY_PinchScale, Integer.toString(mPinchScale));
						ed.apply();
    				}
					// バックグラウンドでのキャッシュ読み込み再開
					if (mBackgroundPause) {
						startViewTimer(DEF.HMSG_EVENT_BACKGROUND_CACHE);
//						mImageMgr.setCacheSleep(false);
					}
    			}
    			return true;
    		}
		}

		if (mLoadingNext) {
			// ローディング中のタッチは次の移動イベントでONにする
			if (action == MotionEvent.ACTION_MOVE) {
				if (!mScrlNext) {
					action = MotionEvent.ACTION_DOWN;
				}
			}
			mLoadingNext = false;
		}

		if (mImmEnable || mImmForce) {
			if (action == MotionEvent.ACTION_DOWN) {
				// IMMERSIVEモードの発動時にタッチ処理を無視する(スワイプでバーを表示させるときに重なるのを防ぐ)
				int navibar_height = 0;
				int statusbar_height = 0;
				if (Build.VERSION.SDK_INT > Build.VERSION_CODES.Q) {
					// ナビゲーションバーの高さを得る
					if (mImageView.getHeight() < mImageView.getWidth()) {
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
					navibar_height = mNavigationAreaRange;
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

		if (mFloatingIconEnable && !mFloatingIconCursorSw && mCurrentTooltipLabels != null) {
			// ツールチップの表示座標を更新
			updateTooltipByRawTouch(event.getRawX(), event.getRawY(), event.getActionMasked(), mCurrentTooltipLabels);
		}

		if (this.mDetector.onTouchEvent(event)) {
			// タッチイベントで捕捉できる場合
			switch (action) {
				case MotionEvent.ACTION_DOWN:
					Logcat.v(logLevel, "ACTION_DOWN");
					int statusbar_height = 0;
					int navibar_height = 0;
					// 押下状態を設定
					if (!mClickGuard) {
						// ジェスチャーナビゲーションモードで画面下からのスワイプだった場合は無視する
						if (Build.VERSION.SDK_INT > Build.VERSION_CODES.Q) {
							// ナビゲーションバーの高さを得る
							if (mImageView.getHeight() < mImageView.getWidth()) {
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
							navibar_height = mNavigationAreaRange;
						}
						if ((y >= cy + statusbar_height - navibar_height) && isGestureNavigationEnabled(mActivity) == 2 && (!mImmForce && !mImmEnable)) {
							mClickGuard = true;
						}
					}
					if (mClickGuard) {
					}
					else if (mTapEditMode || mFloatingIconCursorSw || mTouchGuard) {
					}
					else {
						mGuideView.eventTouchDown((int)x, (int)y, cx, cy, true);
					}

					mPageMode = false;
					mTapOnOff = true;
					mTouchPointNum = 0;

					// 慣性スクロールの停止
					mImageView.scrollStop();

					if (y >= cy - mClickArea && !mTapEditMode || mTapEditMode && y >= cy + statusbar_height - navibar_height) {
						if (mClickGuard) {
						}
						else if (mTapEditMode || mFloatingIconCursorSw || mTouchGuard) {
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
						else if (mTapEditMode || mFloatingIconCursorSw || mTouchGuard) {
						}
						else {
							if (!mClickGuard) {
								startLongTouchTimer(DEF.HMSG_EVENT_TOUCH_BOTTOM); // ロングタッチのタイマー開始
								mOperation = TOUCH_COMMAND;
								// 長押し対応のため、再設定する(IMMERSIVEがOFFでも長押し対応するため)
								mGuideView.eventTouchDown((int)x, (int)y, cx, cy, true);
								// 文書情報を表示
								mGuideView.setPageText(mImageMgr.createPageStr(mSelectPage));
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
						else if (mFloatingIconCursorSw || mTouchGuard) {
						}
						else {
							startLongTouchTimer(DEF.HMSG_EVENT_TOUCH_TOP); // ロングタッチのタイマー開始
							mOperation = TOUCH_COMMAND;
						}
					}
					else {
						// 操作モード
						mOperation = TOUCH_OPERATION;
						if (mTapEditMode || mFloatingIconCursorSw || mTouchGuard) {
						}
						else {
							if (TouchPanelView.GetTouchPositionData(3) > 0) {
								// 長押しタップの場合
								// タッチパネル設定が有効な場合
								startLongTouchTimer(DEF.HMSG_EVENT_LONG_TAP); // ロングタッチのタイマー開始
							}
							// バックグラウンドでのキャッシュ読み込み停止
							if (mBackgroundPause) {
								mImageMgr.setCacheSleep(true);
							}
							// 現在のイメージ表示位置をフリックの判定のため記憶
							mTouchDrawLeft = (int)x;
							callZoomAreaDraw(x, y);
							startLongTouchTimer(DEF.HMSG_EVENT_TOUCH_ZOOM); // ロングタッチのタイマー開始

							mTouchPoint[0].x = x;
							mTouchPoint[0].y = y;
							mTouchPointTime[0] = SystemClock.uptimeMillis();
							mTouchPointNum = 1;
						}
					}

					this.mTouchMove = false;
					this.mTouchFirst = true;	// 押してから移動してないフラグ
					this.mTouchBeginX = x;	// 最初の位置
					this.mTouchBeginY = y;
					// タップによるアクション操作の様子見時間の開始ミリ秒を取得
					mActionMoveSkipStartTime = SystemClock.uptimeMillis();
					break;

				case MotionEvent.ACTION_MOVE:
					Logcat.v(logLevel, "ACTION_MOVE");
					// Logcat.d(logLevel, "x=" + x + ", y=" + y);
					// タップによるアクション操作の様子見時間の経過ミリ秒を取得
					long nowactiontime = SystemClock.uptimeMillis();
					int t = (int) (nowactiontime - mActionMoveSkipStartTime);
					if (mClickGuard) {
					}
					else if (mFloatingIconCursorSw) {
						// 十字アイコンを表示
						SetViewFloatingIconCursor(x, y);
					}
					else if (mTapEditMode || mTouchGuard) {
					}
					else if (t < 100) {
						// タップによるページめくりとスクロールを優先させるため100ミリ秒未満はアクション操作をスキップさせる
						// ここでダブルタップのガードフラグをクリア
						mDoubleTapGuardOn = false;
					}
					else {
						// タップのスクロール
						Action_Move_Sub(event);
					}
					break;

				case MotionEvent.ACTION_CANCEL:
					Logcat.v(logLevel, "ACTION_CANCEL");
					if (mLongTouchMode) {
						// ズーム表示解除
						mImageView.setZoomMode(false);
						mLongTouchMode = false;
						// バックグラウンドでのキャッシュ読み込み再開
						if (mBackgroundPause) {
							startViewTimer(DEF.HMSG_EVENT_BACKGROUND_CACHE);
//							mImageMgr.setCacheSleep(false);
						}
					}
					// 押してる間のフラグクリア
					mTouchFirst = false;
					mOperation = TOUCH_NONE;
					mPinchOn = false;
					mPinchDown = false;
					mDoubleTapGuardOn = false;
					mTapOnOff = false;
					// 上部/下部選択中の状態解除
					mGuideView.eventTouchCancel();
					// ページ選択中解除
					mGuideView.setGuideIndex(GuideView.GUIDE_NONE);
					break;
				case MotionEvent.ACTION_UP:
					Logcat.v(logLevel, "ACTION_UP");
					// タップの解除
					if (mClickGuard) {
						mClickGuard = false;
					}
					Action_Up_Sub(event);
					if (mOperation == TOUCH_OPERATION) {
						Logcat.v(logLevel, "通常タップ");
						// ■■■ タップ終了なら
						if (mFloatingIconCursorSw) {
							// 十字アイコンを表示
							SetViewFloatingIconCursor(x, y);
						}
						else if (mTapEditMode) {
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
								// ダブルタップのガードフラグをセット
								mDoubleTapGuardOn = true;
							}
							else {
								// シングルタップのみの場合
								// タッチパネル設定が有効な場合
								mDoubleTapMode = false;
								mDoubleTapGuardOn = false;
								SetTouchPanelCommand(1);
							}
						}
						else if (this.mTouchFirst) {
							Logcat.v(logLevel, "mTouchFirst");
							this.mTouchFirst = false;
							mPageBack = false;
							boolean next = checkTapDirectionNext(x, y, cx, cy);
							if (mTapScrl && !checkAnimeOn()) {
								Logcat.v(logLevel, "タップでスクロール");
								// タップでスクロール
								int move = next ? 1 : -1;
								move = (mChgPageNext && mPageWay != DEF.PAGEWAY_RIGHT) ? -move : move;
								// 読込中の表示
								startScroll(move);
							} else {
								Logcat.v(logLevel, "タップでスクロールしない");
								// タップでスクロールしない
								// 普通のタッチでページ遷移
								if (next) {
									// 次ページへ
									if (mScrlNext) {
										mImageView.scrollReset();
									}
									if (mChgPageNext && mPageWay != DEF.PAGEWAY_RIGHT) {
										prevPage();
									}
									else {
										nextPage();
									}
								} else {
									// 前ページへ
									if (mScrlNext) {
										mImageView.scrollReset();
									}
									if (mChgPageNext && mPageWay != DEF.PAGEWAY_RIGHT) {
										nextPage();
									}
									else {
										prevPage();
									}
								}
							}
						}
						else {
							Logcat.v(logLevel, "スクロール終了");
							// ■■■ スクロール終了なら
							int flickPage = mImageView.checkFlick();
							if (mFlickPage && flickPage != 0) {
								// 「スクロールで前後のページへ移動する」が無効なら
								// フリックでページ遷移
								if (mFlickEdge && mTouchDrawLeft > mImmCancelRange) {
									// 端からフリックしないときはページめくりしない
									;
								} else if ((flickPage > 0 && (mPageWay == DEF.PAGEWAY_RIGHT && mScrollMode == 0 || mPageWay != DEF.PAGEWAY_RIGHT && mScrollMode != 0)) || (flickPage < 0 && (mPageWay != DEF.PAGEWAY_RIGHT && mScrollMode == 0 || mPageWay == DEF.PAGEWAY_RIGHT && mScrollMode != 0))) {
									// 次ページへ
									if (mScrlNext) {
										mImageView.scrollReset();
									}
									if (mChgFlick) {
										prevPage();
									}
									else {
										nextPage();
									}
								} else {
									// 前ページへ
									if (mScrlNext) {
										mImageView.scrollReset();
									}
									if (mChgFlick) {
										nextPage();
									}
									else {
										prevPage();
									}
								}
							} else if (mMomentMode > 0) {
								long now = SystemClock.uptimeMillis();

								int i;
								for (i = 1; i < mTouchPointNum && i < MAX_TOUCHPOINT; i++) {
									if (now - mTouchPointTime[i] > TERM_MOMENT) {
										// 過去0.2秒の範囲
										break;
									}
								}
								if (i >= 3) {
									float sx = mTouchPoint[2].x - mTouchPoint[i - 1].x;
									float sy = mTouchPoint[2].y - mTouchPoint[i - 1].y;
									long term = mTouchPointTime[2] - mTouchPointTime[i - 1];
									// Logcat.d(logLevel, "i=" + i + ", sx=" + sx +
									// ", sy=" + sy + ", term=" + term);
									mImageView.momentiumStart(x, y, mScroll, sx, sy, (int) term, mMomentMode);
								}
							}
						}
					}
					// 押してる間のフラグクリア
					mTouchFirst = false;
					mOperation = TOUCH_NONE;
					this.mTouchMove = false;
					mTapOnOff = false;
					break;
			}
			return	true;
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
			// 押してる間のフラグクリア(ここを通ると長押しタイマーが指を離した後に発動していた)
			mLongTouchCount ++;
			mTouchFirst = false;
			mOperation = TOUCH_NONE;
			this.mTouchMove = false;
			mTapOnOff = false;
		}
		if (action == MotionEvent.ACTION_CANCEL) {
			// GestureDetector は ACTION_CANCEL で false を返すので、上の switch の ACTION_CANCEL には来ない。
			// システムにタッチを横取りされた場合(画面端からの戻るジェスチャーなど)はここで押下状態を解除する
			cancelTouchState();
		}
		return super.onTouchEvent(event);
	}

	/**
	 * 押下中の状態をすべて解除する(指を離す操作を受け取れなかったとき用)。
	 * 待機中の長押しタイマーを無効にし、ルーペが出ていれば消す。
	 */
	private void cancelTouchState() {
		mLongTouchCount ++;
		if (mLongTouchMode) {
			// ズーム表示解除
			if (mImageView != null) {
				mImageView.setZoomMode(false);
			}
			mLongTouchMode = false;
			// バックグラウンドでのキャッシュ読み込み再開
			if (mBackgroundPause) {
				startViewTimer(DEF.HMSG_EVENT_BACKGROUND_CACHE);
			}
		}
		mTouchFirst = false;
		mOperation = TOUCH_NONE;
		this.mTouchMove = false;
		mPinchOn = false;
		mPinchDown = false;
		mDoubleTapGuardOn = false;
		mTapOnOff = false;
		mClickGuard = false;
		mImmCancel = false;
		if (mGuideView != null) {
			// 上部/下部選択中の状態解除
			mGuideView.eventTouchCancel();
			// ページ選択中解除
			mGuideView.setGuideIndex(GuideView.GUIDE_NONE);
		}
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
			cx = mImageView.getWidth();
			cy = mImageView.getHeight();
		}
		else {
			// 疑似横モード
			cx = mImageView.getHeight();
			cy = mImageView.getWidth();
			y = cy - event.getX();
			x = event.getY();
		}
		int result = mGuideView.eventTouchUp((int)x, (int)y);
		mResult = result;
		// 情報表示クリア
		mGuideView.setPageText(null);
		mGuideView.setPageColor(Color.argb(0, 0, 0, 0));
		mGuideView.setGuideIndex(GuideView.GUIDE_NONE);

		if (mFloatingIconCursorSw) {
			// 十字アイコンを表示
			SetViewFloatingIconCursor(x, y);
			return;
		}

		if (mPageMode) {
			// ページ選択モード終了
			if (mPageSelect == PAGE_SLIDE) {
				if (y > cy - mClickArea) {
					if (mPageSelect == PAGE_SLIDE || (x < mClickArea || x > cx - mClickArea)) {
						// ページ選択確定
						if (mSelectPage != mCurrentPage) {
							// ページ変更時に振動
							startVibrate();
							mCurrentPage = mSelectPage;
							mPageBack = false;
							if (mScrlNext) {
								mImageView.scrollReset();
							}
							setBitmapImage();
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
				execCommand(mCommandId[index]);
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
				// 先頭/末尾ボタン
				mResult = result;

				if (mDisablePageButton) {
					// 先頭/末尾ボタンを無効にする場合は何もしない
				}
				else if (mPageSelect == PAGE_SLIDE) {
					// ページ選択方法が画面下をスワイプのとき
					if (mResult == 0x4003) {
						// 左側ボタン
						int leftpage = mPageWay == DEF.PAGEWAY_RIGHT ? mImageMgr.length() - 1 : 0;
						if (mSelectPage != leftpage) {
							mSelectPage = leftpage;
						}
					}
					else {
						// 右側ボタン
						int rightpage = mPageWay == DEF.PAGEWAY_RIGHT ? 0 : mImageMgr.length() - 1;
						if (mSelectPage != rightpage) {
							mSelectPage = rightpage;
						}
					}
					// ページ選択確定
					if (mSelectPage != mCurrentPage) {
						// ページ変更時に振動
						mCurrentPage = mSelectPage;
						mPageBack = false;
						if (mScrlNext) {
							mImageView.scrollReset();
						}
						setBitmapImage();
					}
				}
				else {
					// ページ選択方法がスライダー表示かサムネイルのとき
					if (mResult == 0x4003) {
						// 左側ボタン
						int leftpage = mPageWay == DEF.PAGEWAY_RIGHT ? mImageMgr.length() - 1 : 0;
						if (mSelectPage != leftpage) {
							mSelectPage = leftpage;
						}
					}
					else {
						// 右側ボタン
						int rightpage = mPageWay == DEF.PAGEWAY_RIGHT ? 0 : mImageMgr.length() - 1;
						if (mSelectPage != rightpage) {
							mSelectPage = rightpage;
						}
					}
					// ページ選択確定
					if (mSelectPage != mCurrentPage) {
						// ページ変更時に振動
						mCurrentPage = mSelectPage;
						mPageBack = false;
						if (mScrlNext) {
							mImageView.scrollReset();
						}
						setBitmapImage();
					}
				}
			}
			else {
				// 下部選択の場合は対応する操作を実行
				switch (index) {
					case 0:
						if (isDualView()) {
							// 1ページ次へずらす
							shiftPage(1);
						}
						break;
					case 1:
						if (isDualView()) {
							// 1ページ前へずらす
							shiftPage(-1);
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
						// 次巻(最終位置)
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
						// 表示中の画像が1枚か2枚かを判定
						ImageData[] bm = mImageView.getImageBitmap();
						int shareType;
						if (bm[0] != null && bm[1] != null) {
							shareType = DEF.SHARE_LR;
						}
						else {
							shareType = DEF.SHARE_SINGLE;
						}
						if (mPageSelect == PAGE_INPUT) {
							// 文書情報を表示
							mGuideView.setPageText(mImageMgr.createPageStr(mSelectPage));
							mGuideView.setPageColor(0x80000000);
							// ページ番号入力
							if (!PageSelectDialog.mIsOpened) {
								PageSelectDialog pageDlg = new PageSelectDialog(this, R.style.MyDialog);
								pageDlg.setParams(DEF.IMAGE_VIEWER, mCurrentPage, mImageMgr.length(), mPageWay == DEF.PAGEWAY_RIGHT, (mImageMgr.getFileType() == mImageMgr.FILETYPE_ZIP || mImageMgr.getFileType() == mImageMgr.FILETYPE_RAR),mHandler);
								pageDlg.setPageSelectListear(this);
								pageDlg.show();
								pageDlg.setShareType(shareType);
								mPageDlg = pageDlg;
							}
						}
						else if (mPageSelect == PAGE_THUMB) {
							// 文書情報を表示
							mGuideView.setPageText(mImageMgr.createPageStr(mSelectPage));
							mGuideView.setPageColor(0x80000000);
							// サムネイルページ選択
							if (!PageThumbnail.mIsOpened) {
								PageThumbnail thumbDlg = new PageThumbnail(this, R.style.MyDialog);
								thumbDlg.setParams(DEF.IMAGE_VIEWER, mCurrentPage, mPageWay == DEF.PAGEWAY_RIGHT, mImageMgr, mThumID, (mImageMgr.getFileType() == mImageMgr.FILETYPE_ZIP || mImageMgr.getFileType() == mImageMgr.FILETYPE_RAR), mHandler);								thumbDlg.setPageSelectListear(this);
								thumbDlg.show();
								thumbDlg.setShareType(shareType);
								mThumbDlg = thumbDlg;
							}
						}
						break;
					case 9:
						// 閉じる
						finishActivity( true );
						break;
					case 10:
						// 設定画面に遷移
						if (mImmForce) {
						}
						else if (mImmEnable && mSdkVersion >= 19) {
							int uiOptions = getWindow().getDecorView().getSystemUiVisibility();
							uiOptions &= ~(View.SYSTEM_UI_FLAG_HIDE_NAVIGATION | View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY);
							getWindow().getDecorView().setSystemUiVisibility(uiOptions);
						}
						// バックグラウンドでのキャッシュ読み込み停止
						mImageMgr.setCacheSleep(true);
						Intent intent = new Intent(ImageActivity.this, SetConfigActivity.class);
						intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
						startActivityForResult(intent, DEF.REQUEST_SETTING);
						break;
				}
			}
		}
		else if (mLongTouchMode) {
			// ズーム表示解除
			// startVibrate();
			mImageView.setZoomMode(false);
			mLongTouchMode = false;
			// バックグラウンドでのキャッシュ読み込み再開
			if (mBackgroundPause) {
				startViewTimer(DEF.HMSG_EVENT_BACKGROUND_CACHE);
//				mImageMgr.setCacheSleep(false);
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
			cx = mImageView.getWidth();
			cy = mImageView.getHeight();
		}
		else {
			// 疑似横モード
			cx = mImageView.getHeight();
			cy = mImageView.getWidth();
			y = cy - event.getX();
			x = event.getY();
		}
		if (mFloatingIconCursorSw) {
			// 十字アイコンを表示
			SetViewFloatingIconCursor(x, y);
		}
		else if (mTapEditMode) {
		}
		else if (mOperation == TOUCH_COMMAND) {
			// 移動位置設定
			mGuideView.eventTouchMove((int)x, (int)y);
			if (mPageMode && mPageSelect == PAGE_SLIDE) {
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
						int leftpage = mPageWay == DEF.PAGEWAY_RIGHT ? mImageMgr.length() - 1 : 0;
						if (mSelectPage != leftpage) {
							mSelectPage = leftpage;
							startVibrate();
						}
						sel = GuideView.GUIDE_BLEFT;
					}
					else if (x > cx - mClickArea) {
						int rightpage = mPageWay == DEF.PAGEWAY_RIGHT ? 0 : mImageMgr.length() - 1;
						if (mSelectPage != rightpage) {
							mSelectPage = rightpage;
							startVibrate();
						}
						sel = GuideView.GUIDE_BRIGHT;
					}
					else {
						// 選択中のページ
						mSelectPage = calcSelectPage(x);

						if (mSelectPage < 0) {
							// 最小値は先頭ページ
							mSelectPage = 0;
							// タッチ位置を先頭ページとしたときのCurrentPageの位置を求める
							mTouchBeginX = x - calcPageSelectRange(mSelectPage);
						}
						else if (mSelectPage > mImageMgr.length() - 1) {
							// 最大値は最終ページ
							mSelectPage = mImageMgr.length() - 1;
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

				// ファイル名＋ページ表示
				String strPage = mImageMgr.createPageStr(mSelectPage);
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
				// ズーム表示
				callZoomAreaDraw(x, y);
			}
			else {
				if (mBackgroundPause) {
					// スクロール移動でバックグラウンドでのキャッシュ読み込みを停止させない
					mImageMgr.setCacheSleep(false);
				}
				// ページ戻or進、スクロール処理
				if ((mScrlNext || mFlickPage) && this.mTouchFirst && ((Math.abs(this.mTouchBeginX - x) > mMoveRange || Math.abs(this.mTouchBeginY - y) > mMoveRange))) {
					// タッチ後に範囲を超えて移動した場合はスクロールモードへ
					this.mTouchFirst = false;
					mLongTouchCount ++;
					// mGuideView.setGuideIndex(mGuideView.GUIDE_NONE,
					// mGuideView.GUIDE_NONE);
					mImageView.scrollStart(mTouchBeginX, mTouchBeginY, RANGE_FLICK, mScroll);
				}

				if (!this.mTouchFirst) {
//				if (this.mTouchFirst == false) {
//					Logcat.v(1, "■■■ スクロール中ならスクロール中のフラグをセット");
					// ■■■ スクロール中なら
					// スクロール中のフラグをセット
					this.mTouchMove = true;
					long now = SystemClock.uptimeMillis();
					mImageView.scrollMoveAmount(x - mTouchPoint[0].x, y - mTouchPoint[0].y, mScroll, true);

					for (int i = MAX_TOUCHPOINT - 1; i >= 1; i--) {
						mTouchPoint[i].x = mTouchPoint[i - 1].x;
						mTouchPoint[i].y = mTouchPoint[i - 1].y;
						mTouchPointTime[i] = mTouchPointTime[i - 1];
					}
					mTouchPoint[0].x = x;
					mTouchPoint[0].y = y;
					mTouchPointTime[0] = now;
					if (mTouchPointNum < MAX_TOUCHPOINT) {
						mTouchPointNum++;
					}
				}
			}
		}
	}

	// タップが前/次どちらか判定
	private boolean checkTapDirectionNext(float x, float y, int cx, int cy) {
		int logLevel = Logcat.LOG_LEVEL_WARN;
		Logcat.d(logLevel, "開始します.");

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

	private void setAdjustZoomSameAsPinch() {
		// バックグラウンドでのキャッシュ読み込み停止
		if (mBackgroundPause) {
			mImageMgr.setCacheSleep(true);
		}
		// ピンチズームの更新
		SetPinchScaleSetting();
		mPinchOn = true;
		mTouchFirst = false;
		mImageView.setZoomMode(false);
		mLongTouchMode = false;
		// 任意スケーリング変更中
		mImageView.setPinchChanging(mPinchScaleSel);
		mGuideView.setGuideText(mPinchScaleSel + "%");
		// サイズ変更終了
		mImageView.lockDraw();
		mImageView.setPinchChanging(0);
		mPinchOn = false;
		mPinchDown = false;
		if (mPinchScale != mPinchScaleSel) {
			synchronized (mImageView) {
				mPinchScale = mPinchScaleSel;
				mImageMgr.setImageScale(mPinchScale);
				ImageScaling();
			}
			this.updateOverSize(true);
			mImageView.update(true);
			if (mMakeZoomSameAsPinch) {
				// ズームとピンチインアウトを共通にする場合はスケーリングを保存
				Editor ed = mSharedPreferences.edit();
				// ※既存の値が読み込めないので戻した
//				savePinchScale(ed, mPinchScale);
				ed.putString(DEF.KEY_PinchScale, Integer.toString(mPinchScale));
				ed.apply();
			}
		}
		// バックグラウンドでのキャッシュ読み込み再開
		if (mBackgroundPause) {
			startViewTimer(DEF.HMSG_EVENT_BACKGROUND_CACHE);
		}
		// 直前のメッセージを取り消す
		mHandler.removeMessages(DEF.HMSG_EVENT_ZOOMVIEWOFF);
		// 画面更新中の文字を消すメッセージを送る
		startViewTimer(DEF.HMSG_EVENT_ZOOMVIEWOFF);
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
				if (mTapScrl && !checkAnimeOn()) {
					// タップでスクロール
					int move = true ? 1 : -1;
					move = (mChgPageNext && mPageWay != DEF.PAGEWAY_RIGHT) ? -move : move;
					// 読込中の表示
					startScroll(move);
				} else {
					// タップでスクロールしない
					// 普通のタッチでページ遷移
					// 次ページへ
					if (mScrlNext) {
						mImageView.scrollReset();
					}
					if (mChgPageNext && mPageWay != DEF.PAGEWAY_RIGHT) {
						prevPage();
					}
					else {
						nextPage();
					}
				}
				break;
			case DEF.TAP_TOOLBARPREVSCROLL:
				// 前のページへスクロール
				if (mTapScrl && !checkAnimeOn()) {
					// タップでスクロール
					int move = false ? 1 : -1;
					move = (mChgPageNext && mPageWay != DEF.PAGEWAY_RIGHT) ? -move : move;
					// 読込中の表示
					startScroll(move);
				} else {
					// タップでスクロールしない
					// 普通のタッチでページ遷移
					// 前ページへ
					if (mScrlNext) {
						mImageView.scrollReset();
					}
					if (mChgPageNext && mPageWay != DEF.PAGEWAY_RIGHT) {
						nextPage();
					}
					else {
						prevPage();
					}
				}
				break;
			case DEF.TAP_TOOLBARLEFTMOST:
				if (mChgPageNext && mPageWay != DEF.PAGEWAY_RIGHT) {
					mCurrentPage = 0;
					mPageBack = false;
					if (mScrlNext) {
						mImageView.scrollReset();
					}
					setBitmapImage();
					prevPage();
				}
				else {
					mCurrentPage = mImageMgr.length() - 1;
					mPageBack = false;
					if (mScrlNext) {
						mImageView.scrollReset();
					}
					setBitmapImage();
					nextPage();
				}
				break;
			case DEF.TAP_TOOLBARLEFT100:
				if (mChgPageNext && mPageWay != DEF.PAGEWAY_RIGHT) {
					if (mCurrentPage == 0) {
						prevPage();
					}
					else {
						mCurrentPage -= 100;
						if (mCurrentPage < 0) {
							mCurrentPage = 0;
						}
						mPageBack = false;
						if (mScrlNext) {
							mImageView.scrollReset();
						}
						setBitmapImage();
					}
				}
				else {
					if (mCurrentPage == (mImageMgr.length() - 1)) {
						nextPage();
					}
					else {
						mCurrentPage += 100;
						if (mCurrentPage > (mImageMgr.length() - 1)) {
							mCurrentPage = mImageMgr.length() - 1;
						}
						mPageBack = false;
						if (mScrlNext) {
							mImageView.scrollReset();
						}
						setBitmapImage();
					}
				}
				break;
			case DEF.TAP_TOOLBARLEFT10:
				if (mChgPageNext && mPageWay != DEF.PAGEWAY_RIGHT) {
					if (mCurrentPage == 0) {
						prevPage();
					}
					else {
						mCurrentPage -= 10;
						if (mCurrentPage < 0) {
							mCurrentPage = 0;
						}
						mPageBack = false;
						if (mScrlNext) {
							mImageView.scrollReset();
						}
						setBitmapImage();
					}
				}
				else {
					if (mCurrentPage == (mImageMgr.length() - 1)) {
						nextPage();
					}
					else {
						mCurrentPage += 10;
						if (mCurrentPage > (mImageMgr.length() - 1)) {
							mCurrentPage = mImageMgr.length() - 1;
						}
						mPageBack = false;
						if (mScrlNext) {
							mImageView.scrollReset();
						}
						setBitmapImage();
					}
				}
				break;
			case DEF.TAP_TOOLBARLEFT1:
				if (mChgPageNext && mPageWay != DEF.PAGEWAY_RIGHT) {
					prevPage();
				}
				else {
					nextPage();
				}
				break;
			case DEF.TAP_TOOLBARRIGHT1:
				if (mChgPageNext && mPageWay != DEF.PAGEWAY_RIGHT) {
					nextPage();
				}
				else {
					prevPage();
				}
				break;
			case DEF.TAP_TOOLBARRIGHT10:
				if (mChgPageNext && mPageWay != DEF.PAGEWAY_RIGHT) {
					if (mCurrentPage == (mImageMgr.length() - 1)) {
						nextPage();
					}
					else {
						mCurrentPage += 10;
						if (mCurrentPage > (mImageMgr.length() - 1)) {
							mCurrentPage = mImageMgr.length() - 1;
						}
						mPageBack = false;
						if (mScrlNext) {
							mImageView.scrollReset();
						}
						setBitmapImage();
					}
				}
				else {
					if (mCurrentPage == 0) {
						prevPage();
					}
					else {
						mCurrentPage -= 10;
						if (mCurrentPage < 0) {
							mCurrentPage = 0;
						}
						mPageBack = false;
						if (mScrlNext) {
							mImageView.scrollReset();
						}
						setBitmapImage();
					}
				}
				break;
			case DEF.TAP_TOOLBARRIGHT100:
				if (mChgPageNext && mPageWay != DEF.PAGEWAY_RIGHT) {
					if (mCurrentPage == (mImageMgr.length() - 1)) {
						nextPage();
					}
					else {
						mCurrentPage += 100;
						if (mCurrentPage > (mImageMgr.length() - 1)) {
							mCurrentPage = mImageMgr.length() - 1;
						}
						mPageBack = false;
						if (mScrlNext) {
							mImageView.scrollReset();
						}
						setBitmapImage();
					}
				}
				else {
					if (mCurrentPage == 0) {
						prevPage();
					}
					else {
						mCurrentPage -= 100;
						if (mCurrentPage < 0) {
							mCurrentPage = 0;
						}
						mPageBack = false;
						if (mScrlNext) {
							mImageView.scrollReset();
						}
						setBitmapImage();
					}
				}
				break;
			case DEF.TAP_TOOLBARRIGHTMOST:
				if (mChgPageNext && mPageWay != DEF.PAGEWAY_RIGHT) {
					mCurrentPage = mImageMgr.length() - 1;
					mPageBack = false;
					if (mScrlNext) {
						mImageView.scrollReset();
					}
					setBitmapImage();
					nextPage();
				}
				else {
					mCurrentPage = 0;
					mPageBack = false;
					if (mScrlNext) {
						mImageView.scrollReset();
					}
					setBitmapImage();
					prevPage();
				}
				break;
			case DEF.TAP_PINCHSCALEUP:
				// ピンチズーム変更
				if (checkAnimeOn()) {
					break;
				}
				mPinchScaleSel /= 5;
				mPinchScaleSel *= 5;
				mPinchScaleSel += 5;
				if (mPinchScaleSel > 250) {
					mPinchScaleSel = 250;
				}
				if (mAdjustZoomSameAsPinch) {
					// ズーム処理をピンチインアウトに合わせる
					setAdjustZoomSameAsPinch();
				}
				else {
					// スケーリングのリアルタイム変更は処理が重いので画面更新時にスケーリングを行う
					mImageView.setPinchChanging(mPinchScaleSel);
					mGuideView.setGuideText(mPinchScaleSel + "%");
					mPinchScaleSetting = true;
					if (mMakeZoomSameAsPinch) {
						// ズームとピンチインアウトを共通にする場合はスケーリングを保存
						Editor ed = mSharedPreferences.edit();
						// ※既存の値が読み込めないので戻した
//						savePinchScale(ed, mPinchScaleSel);
						ed.putString(DEF.KEY_PinchScale, Integer.toString(mPinchScaleSel));
						ed.apply();
					}
					// 直前のメッセージを取り消す
					mHandler.removeMessages(DEF.HMSG_EVENT_ZOOMVIEWOFF);
					// 画面更新中の文字を消すメッセージを送る
					startViewTimer(DEF.HMSG_EVENT_ZOOMVIEWOFF);
				}
				break;
			case DEF.TAP_PINCHSCALEDOWN:
				// ピンチズーム変更
				if (checkAnimeOn()) {
					break;
				}
				mPinchScaleSel /= 5;
				mPinchScaleSel *= 5;
				mPinchScaleSel -= 5;
				if (mPinchScaleSel < 10) {
					mPinchScaleSel = 10;
				}
				if (mAdjustZoomSameAsPinch) {
					// ズーム処理をピンチインアウトに合わせる
					setAdjustZoomSameAsPinch();
				}
				else {
					// スケーリングのリアルタイム変更は処理が重いので画面更新時にスケーリングを行う
					mImageView.setPinchChanging(mPinchScaleSel);
					mGuideView.setGuideText(mPinchScaleSel + "%");
					mPinchScaleSetting = true;
					if (mMakeZoomSameAsPinch) {
						// ズームとピンチインアウトを共通にする場合はスケーリングを保存
						Editor ed = mSharedPreferences.edit();
						// ※既存の値が読み込めないので戻した
//						savePinchScale(ed, mPinchScaleSel);
						ed.putString(DEF.KEY_PinchScale, Integer.toString(mPinchScaleSel));
						ed.apply();
					}
					// 直前のメッセージを取り消す
					mHandler.removeMessages(DEF.HMSG_EVENT_ZOOMVIEWOFF);
					// 画面更新中の文字を消すメッセージを送る
					startViewTimer(DEF.HMSG_EVENT_ZOOMVIEWOFF);
				}
				break;
			case DEF.TAP_TOOLBARBOOKLEFT:
				// 前のファイル(最終ページ)/次のファイル(先頭ページ)
				onSelectPageSelectDialog(DEF.TOOLBAR_BOOK_LEFT);
				break;
			case DEF.TAP_TOOLBARBOOKRIGHT:
				// 次のファイル(先頭ページ)/前のファイル(最終ページ)
				onSelectPageSelectDialog(DEF.TOOLBAR_BOOK_RIGHT);
				break;
			case DEF.TAP_TOOLBARBOOKMARKLEFT:
				// 前(次)のファイル(しおり位置)
				onSelectPageSelectDialog(DEF.TOOLBAR_BOOKMARK_LEFT);
				break;
			case DEF.TAP_TOOLBARBOOKMARKRIGHT:
				// 次(前)のファイル(しおり位置)
				onSelectPageSelectDialog(DEF.TOOLBAR_BOOKMARK_RIGHT);
				break;
			case DEF.TAP_TOOLBARTHUMBSLIDER:
				// サムネイル/スライダー切り替え(イメージビュワーのみ)
				onSelectPageSelectDialog(DEF.TOOLBAR_THUMB_SLIDER);
				break;
			case DEF.TAP_TOOLBARDIRTREE:
				// ディレクトリ選択ダイアログ表示
				execCommand(DEF.MENU_SEL_DIR_TREE);
				break;
			case DEF.TAP_TOOLBARSHARE:
				// 共有
				execCommand(DEF.MENU_SHARE);
				break;
			case DEF.TAP_TOOLBARROTATE:
				// 画面方向切り替え(イメージビュワーのみ)
				showSelectList(SELLIST_SCR_ROTATE);
				break;
			case DEF.TAP_TOOLBARROTATEIMAGE:
				// 画像の回転(イメージビュワーのみ)
				showSelectList(SELLIST_IMG_ROTATE);
				break;
			case DEF.TAP_TOOLBARSELECTTHUM:
				// サムネイルに設定
				execCommand(DEF.MENU_SETTHUMB);
				break;
			case DEF.TAP_TOOLBARTRIMTHUMB:
				//切り出してサムネイルに設定
				execCommand(DEF.MENU_SETTHUMBCROPPED);
				break;
			case DEF.TAP_TOOLBARMENU:
				// ツールバー編集ダイアログ表示
				execCommand(DEF.MENU_EDIT_TOOLBAR);
				break;
			case DEF.TAP_TOOLBARCONFIG:
				// 設定画面に遷移
				execCommand(DEF.MENU_SETTING);
				break;
			case DEF.TAP_PULLDOWNMENU:
				// プルダウンメニューに遷移
				// 独自メニュー表示
				openMenu();
				break;
			case DEF.TAP_SCRLWAY00:
				mScrlWay = DEF.SCRLWAY_V;
				break;
			case DEF.TAP_SCRLWAY01:
				mScrlWay = DEF.SCRLWAY_H;
				break;
			case DEF.TAP_TOOLBARDISPLAYPOSITION00:
			case DEF.TAP_TOOLBARDISPLAYPOSITION01:
			case DEF.TAP_TOOLBARDISPLAYPOSITION02:
			case DEF.TAP_TOOLBARDISPLAYPOSITION03:
			case DEF.TAP_TOOLBARDISPLAYPOSITION04:
			case DEF.TAP_TOOLBARDISPLAYPOSITION05:
			case DEF.TAP_TOOLBARDISPLAYPOSITION06:
			case DEF.TAP_TOOLBARDISPLAYPOSITION07:
			case DEF.TAP_TOOLBARDISPLAYPOSITION08:
				// 画面の表示位置
				// 通し番号なのでオフセットを演算する
				mDisplayPosition = index - DEF.TAP_TOOLBARDISPLAYPOSITION00;
				// 表示のコンフィグレーション
				setViewConfig();
				// 表示を更新
				setImageConfig();
				setBitmapImage();
				break;
			case DEF.TAP_SELROTA00:
			case DEF.TAP_SELROTA01:
			case DEF.TAP_SELROTA02:
			case DEF.TAP_SELROTA03:
				// 画像の回転
				// 通し番号なのでオフセットを演算する
				mRotate = index - DEF.TAP_SELROTA00;
				mImageView.setRotate(mRotate);
				setMgrConfig(false);
				setBitmapImage();
				break;
			case DEF.TAP_SELSIZE00:
			case DEF.TAP_SELSIZE01:
			case DEF.TAP_SELSIZE02:
			case DEF.TAP_SELSIZE03:
			case DEF.TAP_SELSIZE04:
			case DEF.TAP_SELSIZE05:
			case DEF.TAP_SELSIZE06:
			case DEF.TAP_SELSIZE07:
				// 画像拡大率の変更
				mImageView.lockDraw();
				// 通し番号なのでオフセットを演算する
				ChangeScale(SCALENAME_ORDER[index - DEF.TAP_SELSIZE00]);
				mImageView.update(true);
				break;
			case DEF.TAP_SELVIEW00:
			case DEF.TAP_SELVIEW01:
			case DEF.TAP_SELVIEW02:
			case DEF.TAP_SELVIEW03:
			case DEF.TAP_SELVIEW04:
				// 見開き設定変更
				// 通し番号なのでオフセットを演算する
				mDispMode = index - DEF.TAP_SELVIEW00;
				setImageConfig();
				setBitmapImage();
				break;
			case DEF.TAP_MGNCUTMENU:
				// 余白削除
				execCommand(DEF.MENU_MGNCUT);
				break;
			case DEF.TAP_MGNCUTCOLORMENU:
				// 余白削除の色
				execCommand(DEF.MENU_MGNCUTCOLOR);
				break;
			case DEF.TAP_IMGCONFMENU:
				// 画像表示設定
				execCommand(DEF.MENU_IMGCONF);
				break;
			case DEF.TAP_TGUIDE02:
				// 見開き設定
				execCommand(DEF.MENU_IMGVIEW);
				break;
			case DEF.TAP_TGUIDE03:
				// 画像サイズ
				execCommand(DEF.MENU_IMGSIZE);
				break;
			case DEF.TAP_NOISEMENU:
				// マイク開始
				execCommand(DEF.MENU_NOISE);
				break;
			case DEF.TAP_PLAYMENU:
				// オートプレイ中の設定
				execCommand(DEF.MENU_AUTOPLAY);
				break;
			case DEF.TAP_ADDBOOKMARKMENU:
				// ブックマーク追加ダイアログ表示
				execCommand(DEF.MENU_ADDBOOKMARK);
				break;
			case DEF.TAP_SELBOOKMARKMENU:
				// ブックマーク選択ダイアログ表示
				execCommand(DEF.MENU_SELBOOKMARK);
				break;
			case DEF.TAP_SHARPENMENU:
				// シャープ化
				execCommand(DEF.MENU_SHARPEN);
				break;
			case DEF.TAP_MOIREMENU:
				// モアレ軽減
				mGray = mGray ? false : true;
				setImageConfig();
				setBitmapImage();
				break;
			case DEF.TAP_BRIGHTMENU:
				// 明るさ補正
				execCommand(DEF.MENU_BRIGHT);
				break;
			case DEF.TAP_GAMMAMENU:
				// ガンマ補正
				execCommand(DEF.MENU_GAMMA);
				break;
			case DEF.TAP_CONTRASTMENU:
				// コントラスト
				execCommand(DEF.MENU_CONTRAST);
				break;
			case DEF.TAP_HUEMENU:
				// 色相
				execCommand(DEF.MENU_HUE);
				break;
			case DEF.TAP_SATURATIONMENU:
				// 彩度
				execCommand(DEF.MENU_SATURATION);
				break;
			case DEF.TAP_KELVINMENU:
				// 彩度
				execCommand(DEF.MENU_KELVIN);
				break;
			case DEF.TAP_EXT_FILTER:
				// 拡張フィルター
				execCommand(DEF.MENU_EXT_FILTER);
				break;
			case DEF.TAP_BKLIGHTMENU:
				// バックライト
				execCommand(DEF.MENU_BKLIGHT);
				break;
			case DEF.TAP_INVERTMENU:
				// 白黒反転
				execCommand(DEF.MENU_INVERT);
				break;
			case DEF.TAP_GRAYMENU:
				// グレースケール
				execCommand(DEF.MENU_GRAY);
				break;
			case DEF.TAP_COLORINGMENU:
				// 自動着色
				execCommand(DEF.MENU_COLORING);
				break;
			case DEF.TAP_ALGORIMENU:
				// 画像補間方式
				execCommand(DEF.MENU_IMGALGO);
				break;
			case DEF.TAP_REVERSEMENU:
				// ページを逆順にする
				execCommand(DEF.MENU_REVERSE);
				break;
			case DEF.TAP_CHGOPEMENU:
				// 操作方向の入れ替え
				execCommand(DEF.MENU_CHG_OPE);
				break;
			case DEF.TAP_PAGEWAYMENU:
				// ページめくり方向の入れ替え
				execCommand(DEF.MENU_PAGEWAY);
				break;
			case DEF.TAP_SCRLWAY2MENU:
				// スクロール方向の入れ替え
				execCommand(DEF.MENU_SCRLWAY);
				break;
			case DEF.TAP_SETTOPMENU:
				// 上部の設定
				execCommand(DEF.MENU_TOP_SETTING);
				break;
			case DEF.TAP_CMARGIN:
				// 中央に余白を表示
				execCommand(DEF.MENU_CMARGIN);
				break;
			case DEF.TAP_CSHADOW:
				// 中央に影を表示
				execCommand(DEF.MENU_CSHADOW);
				break;
			case DEF.TAP_DISPLAYPOSITIONMENU:
				// 画面の表示位置
				showSelectList(SELLIST_DISPLAY_POSITION);
				break;
			case DEF.TAP_SETPROFILE:
				// プロファイルの登録
				execCommand(DEF.MENU_SETPROFILE);
				break;
			case DEF.TAP_DELPROFILE:
				// プロファイルの削除
				execCommand(DEF.MENU_DELPROFILE);
				break;
			case DEF.TAP_PROFILE1:
				// プロファイル1
				execCommand(DEF.MENU_PROFILE1);
				break;
			case DEF.TAP_PROFILE2:
				// プロファイル2
				execCommand(DEF.MENU_PROFILE2);
				break;
			case DEF.TAP_PROFILE3:
				// プロファイル3
				execCommand(DEF.MENU_PROFILE3);
				break;
			case DEF.TAP_PROFILE4:
				// プロファイル4
				execCommand(DEF.MENU_PROFILE4);
				break;
			case DEF.TAP_PROFILE5:
				// プロファイル5
				execCommand(DEF.MENU_PROFILE5);
				break;
			case DEF.TAP_PROFILE6:
				// プロファイル6
				execCommand(DEF.MENU_PROFILE6);
				break;
			case DEF.TAP_PROFILE7:
				// プロファイル7
				execCommand(DEF.MENU_PROFILE7);
				break;
			case DEF.TAP_PROFILE8:
				// プロファイル8
				execCommand(DEF.MENU_PROFILE8);
				break;
			case DEF.TAP_PROFILE9:
				// プロファイル9
				execCommand(DEF.MENU_PROFILE9);
				break;
			case DEF.TAP_PROFILE10:
				// プロファイル10
				execCommand(DEF.MENU_PROFILE10);
				break;
			case DEF.TAP_SWSCREENORIENT:
				// 表示方向の切り替え
				mActivity.SetRotate(mViewRota, mRevtRota);
				break;
			case DEF.TAP_ANIMEPAUSE:
				// アニメーションの一時停止
				execCommand(DEF.MENU_DISPLAY_ANIMEPAUSE);
				break;
			case DEF.TAP_SELECTCONTENTSMENU:
				// 目次の選択
				execCommand(DEF.MENU_CONTENTS);
				break;
			case DEF.TAP_ZOOMRESET:
				// ズームレベルのリセット
				// 描画スレッド停止
				if (mPinchScaleSel != 100) {
					if (mAdjustZoomSameAsPinch) {
						// ズーム処理をピンチインアウトに合わせる
						mPinchScaleSel = 100;
						setAdjustZoomSameAsPinch();
					}
					else {
						mImageView.setPinchChanging(100);
						mGuideView.setGuideText(100 + "%");
						mImageView.lockDraw();
						synchronized (mImageView) {
							// スケーリング変更
							mPinchScale = 100;
							mPinchScaleSel = mPinchScale;
							mImageMgr.setImageScale(mPinchScale);
							// イメージ拡大縮小
							ImageScaling();
						}
						// ビットマップを調整
						this.updateOverSize(true);
						// 描画スレッド開始
						mImageView.update(true);
						if (mMakeZoomSameAsPinch) {
							// ズームとピンチインアウトを共通にする場合はスケーリングを保存
							Editor ed = mSharedPreferences.edit();
							// ※既存の値が読み込めないので戻した
//							savePinchScale(ed, mPinchScale);
							ed.putString(DEF.KEY_PinchScale, Integer.toString(mPinchScale));
							ed.apply();
						}
						// 直前のメッセージを取り消す
						mHandler.removeMessages(DEF.HMSG_EVENT_ZOOMVIEWOFF);
						// 画面更新中の文字を消すメッセージを送る
						startViewTimer(DEF.HMSG_EVENT_ZOOMVIEWOFF);
					}
				}
				break;
			case DEF.TAP_EXIT_VIEWER:
				finishActivity(true);
				break;
			case DEF.TAP_RELOAD:
				execReloadFile(mCurrentPage);
				break;
			case DEF.TAP_SHIFT_LEFT:
				shiftPage(1);
				break;
			case DEF.TAP_SHIFT_RIGHT:
				shiftPage(-1);
				break;
			case DEF.TAP_DOWNLOADIMAGE:
				execDownloadImage(mCurrentPage);
				break;
		}
	}

	private int mSelectMode;

	private void showSelectList(int index) {
		int logLevel = Logcat.LOG_LEVEL_WARN;
		Logcat.d(logLevel, "開始します.");

		if (mListDialog != null) {
			return;
		}
		// if (index < 0 || index > DEF.GUIDE_TOP_NUM) {
		// // インデックスが範囲外
		// return;
		// }
		// 再読み込みになるのでページ戻は解除
		mPageBack = false;

		Resources res = getResources();

		// 選択対象
		mSelectMode = index;

		// 選択肢を設定
		String[] items = null;
		int nItem;

		String title;
		int selIndex;
		switch (index) {
			case SELLIST_ALGORITHM:
				// 画像補間法の選択肢設定
				title = res.getString(R.string.algoriMenu);
				selIndex = mAlgoMode;
				nItem = SetImageActivity.AlgoModeName.length;
				items = new String[nItem];
				for (int i = 0; i < nItem; i++) {
					items[i] = res.getString(SetImageActivity.AlgoModeName[i]);
				}
				break;
			case SELLIST_IMG_ROTATE:
				// 回転の選択肢設定
				title = res.getString(R.string.imgRotaMenu);
				selIndex = mRotate;
				nItem = SetImageActivity.ImgRotaName.length;
				items = new String[nItem];
				for (int i = 0; i < nItem; i++) {
					items[i] = res.getString(SetImageActivity.ImgRotaName[i]);
				}
				break;
			case SELLIST_VIEW_MODE:
				// 見開きモードの選択肢設定
				title = res.getString(R.string.tguide02);
				selIndex = mDispMode;
				nItem = SetImageActivity.ViewName.length;
				items = new String[nItem];
				for (int i = 0; i < nItem; i++) {
					items[i] = res.getString(SetImageActivity.ViewName[i]);
				}
				break;
			case SELLIST_SCALE_MODE:
				// サイズ設定の選択肢設定
				title = res.getString(R.string.tguide03);
				selIndex = 0;
				for (int i = 0; i < SCALENAME_ORDER.length; i++) {
					if (SCALENAME_ORDER[i] == mScaleMode) {
						selIndex = i;
						break;
					}
				}
				nItem = SetImageActivity.ScaleName.length;
				items = new String[nItem];
				for (int i = 0; i < nItem; i++) {
					items[i] = res.getString(SetImageActivity.ScaleName[SCALENAME_ORDER[i]]);
				}
				break;
			case SELLIST_MARGIN_CUT:
				// 余白削除
				title = res.getString(R.string.mgnCutMenu);
				selIndex = mMgnCut;
				nItem = SetImageActivity.MgnCutName.length;
				items = new String[nItem];
				for (int i = 0; i < nItem; i++) {
					items[i] = res.getString(SetImageActivity.MgnCutName[i]);
				}
				break;
			case SELLIST_MARGIN_CUTCOLOR:
				// 余白削除
				title = res.getString(R.string.mgnCutColorMenu);
				selIndex = mMgnCutColor;
				nItem = SetImageActivity.MgnCutColorName.length;
				items = new String[nItem];
				for (int i = 0; i < nItem; i++) {
					items[i] = res.getString(SetImageActivity.MgnCutColorName[i]);
				}
				break;
			case SELLIST_DISPLAY_POSITION:
				// 画面の表示位置
				title = res.getString(R.string.DisplayPositionMenu);
				selIndex = mDisplayPosition;
				nItem = SetImageActivity.DisplayPositionName.length;
				items = new String[nItem];
				for (int i = 0; i < nItem; i++) {
					items[i] = res.getString(SetImageActivity.DisplayPositionName[i]);
				}
				break;
			case SELLIST_SCR_ROTATE:
				// 画面方向
				title = res.getString(R.string.rotateMenu);
				selIndex = mViewRota;
				nItem = SetImageActivity.RotateName.length;
				items = new String[nItem];
				for (int i = 0; i < nItem; i++) {
					items[i] = res.getString(SetImageActivity.RotateName[i]);
				}
				break;
			case SELLIST_SETPROFILE:
				// プロファイル登録
				title = res.getString(R.string.SetProfileMenu);
				// カーソルに色を付けない
				selIndex = 10;
				nItem = SetImageActivity.SetProfileName.length;
				items = new String[nItem];
				for (int i = 0; i < nItem; i++) {
					if (mProfileWord[i].equals("")) {
						// 中身が未定義ならデフォルト設定のみ
						items[i] = res.getString(SetImageActivity.SetProfileName[i]);
					}
					else {
						// 後半に中身を追加
						items[i] = res.getString(SetImageActivity.SetProfileName[i]) + " : " + mProfileWord[i];
					}
				}
				break;
			case SELLIST_DELPROFILE:
				// プロファイル削除
				title = res.getString(R.string.DelProfileMenu);
				// カーソルに色を付けない
				selIndex = 10;
				nItem = SetImageActivity.SetProfileName.length;
				items = new String[nItem];
				for (int i = 0; i < nItem; i++) {
					if (mProfileWord[i].equals("")) {
						// 中身が未定義なら登録しない
					}
					else {
						// 後半に中身を追加
						items[i] = res.getString(SetImageActivity.SetProfileName[i]) + " : " + mProfileWord[i];
					}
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
					case SELLIST_SETPROFILE:
						String title = res.getString(SetImageActivity.SetProfileName[index]);
						String message = res.getString(R.string.pfMsg);
						String profilename = mProfileWord[index];
						mTextInputDialog = new TextInputDialog(mActivity, R.style.MyDialog, title, null, message, profilename, new TextInputDialog.SearchListener() {
							@Override
							public void onSearch(String text) {
								if (text != null && text.length() > 0) {
									// テキストが有効だった場合は値を更新
									mProfileWord[index] = text;
									// プロファイルを保存
									SaveProfile(index);
									boolean[] states = loadTopMenuState();
									// 上部メニューの設定を保存
									saveTopMenuState(states);
									// 読み込みなおし
									loadTopMenuState();
									if (mGuideView != null) {
										// 上部メニューの文字列情報をガイドに設定
										mGuideView.setTopCommandStr(mCommandStr);
									}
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
					case SELLIST_DELPROFILE:
						if (mProfileWord[index].equals("")) {
							// 登録されていなければ戻る
							return;
						}
						Dialog dialog = null;
						AlertDialog.Builder dialogBuilder = new AlertDialog.Builder(mActivity, R.style.MyDialog);
						dialogBuilder.setTitle(getString(R.string.DelProfileName, mProfileWord[index]));
						dialogBuilder.setMessage(R.string.delPfMsg);
						dialogBuilder.setPositiveButton(R.string.btnOK, new DialogInterface.OnClickListener() {
							public void onClick(DialogInterface dialog, int whichButton) {
								// プロファイルの削除
								DeleteProfile(index);
								boolean[] states = loadTopMenuState();
								// 上部メニューの設定を保存
								saveTopMenuState(states);
								// 読み込みなおし
								loadTopMenuState();
								if (mGuideView != null) {
									// 上部メニューの文字列情報をガイドに設定
									mGuideView.setTopCommandStr(mCommandStr);
								}
								dialog.dismiss();
							}
						});
						dialogBuilder.setNegativeButton(R.string.btnCancel, new DialogInterface.OnClickListener() {
							public void onClick(DialogInterface dialog, int whichButton) {
								// キャンセル時は何もしない
								dialog.dismiss();
							}
						});
						// ダイアログの表示
						dialog = dialogBuilder.create();
						dialog.show();
						break;
					case SELLIST_ALGORITHM:
						// 画像補間法
						if (mAlgoMode != index) {
							mAlgoMode = index;
							setImageConfig();
							setBitmapImage();
						}
						break;
					case SELLIST_IMG_ROTATE:
						// 回転
						if (mRotate != index && index >= 0 && index < 4) {
							// 角度を変更した
							mRotate = index;
							mImageView.setRotate(mRotate);
							setMgrConfig(false);
							setBitmapImage();
						}
						break;
					case SELLIST_VIEW_MODE:
						// 見開き設定変更
						if (mDispMode != index) {
							mDispMode = index;
							setImageConfig();
							setBitmapImage();
						}
						break;
					case SELLIST_SCALE_MODE: {
						// 画像拡大率の変更
						mImageView.lockDraw();
						ChangeScale(SCALENAME_ORDER[index]);
						mImageView.update(true);
						break;
					}
					case SELLIST_MARGIN_CUT:
						// 余白削除
						if (mMgnCut != index) {
							mMgnCut = index;
							setImageConfig();
							setBitmapImage();
						}
						break;
					case SELLIST_MARGIN_CUTCOLOR:
						// 余白削除の色
						if (mMgnCutColor != index) {
							mMgnCutColor = index;
							setImageConfig();
							setBitmapImage();
						}
						break;
					case SELLIST_DISPLAY_POSITION:
						// 画面の表示位置
						if (mDisplayPosition != index) {
							mDisplayPosition = index;
							// 表示のコンフィグレーション
							setViewConfig();
							// 表示を更新
							setImageConfig();
							setBitmapImage();
						}
						break;
					case SELLIST_SCR_ROTATE:
						// 画面方向
						if (mViewRota != index) {
							int prevRota = mViewRota;
							mViewRota = index;
							DEF.setRotation(mActivity, mViewRota);
							if (mViewRota == DEF.ROTATE_PSELAND) {
								// 疑似横画面
								mPseLand = true;
							}
							else {
								mPseLand = false;
							}

							setMgrConfig(true);
							setViewConfig();

							boolean isPrePort = true;
							boolean isAftPort = true;

							if (prevRota == DEF.ROTATE_LANDSCAPE || prevRota == DEF.ROTATE_REVERSE_LANDSCAPE) {
								isPrePort = false;
							}
							else if (prevRota == DEF.ROTATE_AUTO) {
								if (DEF.checkPortrait(mViewWidth, mViewHeight) == false) {
									isPrePort = false;
								}
							}

							if (mViewRota == DEF.ROTATE_LANDSCAPE || mViewRota == DEF.ROTATE_REVERSE_LANDSCAPE) {
								isAftPort = false;
							}

							if (isPrePort == isAftPort) {
								// 変化がないとき
								mImageView.updateScreenSize();
							}
						}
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

	private void showImageConfigDialog(int command_id) {
		int logLevel = Logcat.LOG_LEVEL_WARN;
		Logcat.d(logLevel, "開始します.");

		if (mImageConfigDialog != null) {
			return;
		}
		mImageConfigDialog = new ImageConfigDialog(this, R.style.MyDialog, command_id, false, this);

		// 画像サイズの選択項目を求める
		int selIndex = 0;
		for (int i = 0; i < SCALENAME_ORDER.length; i++) {
			if (SCALENAME_ORDER[i] == mScaleMode) {
				selIndex = i;
				break;
			}
		}
		mImageConfigDialog.setConfig(mGray, mInvert, mMoire, mTopSingle, mSharpen, mBright, mGamma, mBkLight, mAlgoMode, mDispMode, selIndex, mMgnCut, mMgnCutColor, mIsConfSave, mDisplayPosition, mContrast, mHue, mSaturation, mColoring, mScrollMode, mKelvin, mCheckRgbLevel, mRedLevel, mGreenLevel, mBlueLevel, mExternalFilterData);
		mImageConfigDialog.setImageConfigListner(new ImageConfigListenerInterface() {
			@Override
			public void onButtonSelect(int select, boolean gray, boolean invert, boolean moire, boolean topsingle, int sharpen, int bright, int gamma, int bklight, int algomode, int dispmode, int scalemode, int mgncut, int mgncutcolor, boolean issave, int displayposition, int contrast, int hue, int saturation, boolean coloring, int scrollmode, int kelvin, boolean chkrgblevel, int redrevel, int greenlevel, int bluerevel, ExternalFilterData externalfilterdata) {
				// 選択状態を通知
				boolean ischange = false;
				boolean isextchange = false;
				try {
					if (!externalfilterdata.equals(mExternalFilterData)) {
						isextchange = true;
					}
				}
				catch (Exception e) {
					// 上部メニューの拡張フィルター以外の場合はここへ飛んでくる
					// エラーになるので拡張フィルターの設定を読み込ませる
					LoadExtFilter(mSharedPreferences, DEF.KEY_EXTERNALFILTERDATA);
					// 複製を作成
					externalfilterdata = mExternalFilterData.clone();
				}
				// 変更があるかを確認(適用後のキャンセルの場合も含む)
				if (mGray != gray || mInvert != invert || mMoire != moire || mTopSingle != topsingle || mSharpen != sharpen || mBright != bright || mGamma != gamma || mAlgoMode != algomode || mDispMode != dispmode || mMgnCut != mgncut || mMgnCutColor != mgncutcolor || mDisplayPosition != displayposition || mContrast != contrast || mHue != hue || mSaturation != saturation || mColoring != coloring || mScrollMode != scrollmode || mKelvin != kelvin || mCheckRgbLevel != chkrgblevel || mRedLevel != redrevel || mGreenLevel != greenlevel || mBlueLevel != bluerevel || !externalfilterdata.equals(mExternalFilterData)) {
					ischange = true;
				}
				mGray = gray;
				mColoring = coloring;
				mInvert = invert;
				mMoire = moire;
				mTopSingle = topsingle;
				mSharpen = sharpen;
				mBright = bright;
				mGamma = gamma;
				mContrast = contrast;
				mHue = hue;
				mSaturation = saturation;
				mKelvin = kelvin;
				mCheckRgbLevel = chkrgblevel;
				mRedLevel = redrevel;
				mGreenLevel = greenlevel;
				mBlueLevel = bluerevel;
				mAlgoMode = algomode;
				mMgnCut = mgncut;
				mMgnCutColor = mgncutcolor;
				mIsConfSave = issave;
				mExternalFilterData = externalfilterdata.clone();
				if (mDisplayPosition != displayposition) {
					mDisplayPosition = displayposition;
					// 画面の表示位置
					// 表示のコンフィグレーション
					setViewConfig();
					// 表示を更新
					setImageConfig();
					setBitmapImage();
					// イメージ拡大縮小
					ImageScaling();
					updateOverSize(false);
				}
				if (mScrollMode != scrollmode) {
					mScrollMode = scrollmode;
					// 表示のコンフィグレーション
					setViewConfig();
				}
				if (mScaleMode != SCALENAME_ORDER[scalemode]) {
					// 画像拡大率の変更
					mImageView.lockDraw();
					ChangeScale(SCALENAME_ORDER[scalemode]);
					ischange = true;
				}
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
				if (mDispMode != dispmode) {
					mDispMode = dispmode;
					// 表示を更新
					setImageConfig();
					setBitmapImage();

					// 操作ガイドの設定
					mGuideView.setGuideMode(isDualView() == true, mBottomFile, mPageWay == DEF.PAGEWAY_RIGHT, mPageSelect, mImmEnable | mImmForce, mDisablePageButton);
				}
				else if (ischange || isextchange) {
					// 表示を更新
					mImageView.lockDraw();
					setImageConfig();
					mImageView.update(true);
				}

				if (issave) {
					// 設定を指定
					Editor ed = mSharedPreferences.edit();
					ed.putBoolean(DEF.KEY_GRAY, mGray);
					ed.putBoolean(DEF.KEY_COLORING, mColoring);
					ed.putBoolean(DEF.KEY_INVERT, mInvert);
					ed.putBoolean(DEF.KEY_MOIRE, mMoire);
					ed.putBoolean(DEF.KEY_TOPSINGLE, mTopSingle);
					ed.putString(DEF.KEY_SHARPEN, Integer.toString(mSharpen));
					ed.putString(DEF.KEY_BRIGHT, Integer.toString(mBright));
					ed.putString(DEF.KEY_GAMMA, Integer.toString(mGamma));
					ed.putString(DEF.KEY_BKLIGHT, Integer.toString(mBkLight));
					ed.putString(DEF.KEY_CONTRAST, Integer.toString(mContrast));
					ed.putString(DEF.KEY_HUE, Integer.toString(mHue));
					ed.putString(DEF.KEY_SATURATION, Integer.toString(mSaturation));
					ed.putString(DEF.KEY_KELVIN, Integer.toString(mKelvin));
					ed.putBoolean(DEF.KEY_CHECKRGBLEVEL, mCheckRgbLevel);
					if (mCheckRgbLevel) {
						// RGBレベルをマニュアル設定する場合のみ保存
						ed.putString(DEF.KEY_REDLEVEL, Integer.toString(mRedLevel));
						ed.putString(DEF.KEY_GREENLEVEL, Integer.toString(mGreenLevel));
						ed.putString(DEF.KEY_BLUELEVEL, Integer.toString(mBlueLevel));
					}
					ed.putString(DEF.KEY_ALGOMODE, Integer.toString(mAlgoMode));
					ed.putString(DEF.KEY_INITVIEW, Integer.toString(mDispMode));
					ed.putString(DEF.KEY_MARGINCUT, Integer.toString(mMgnCut));
					ed.putString(DEF.KEY_MARGINCUTCOLOR, Integer.toString(mMgnCutColor));
					ed.putString(DEF.KEY_INISCALE, Integer.toString(mScaleMode));
					ed.putString(DEF.KEY_DISPLAYPOSITION, Integer.toString(mDisplayPosition));
					ed.putString(DEF.KEY_SCROLLMODE, Integer.toString(mScrollMode));
					if (isextchange) {
						// バージョンを書き込む(今後classの変更があった場合はバージョンを増やしてマイグレーションのチェックに用いる)
						externalfilterdata.mVersion = mFilterVersion;
						// JSON文字列に変換して保存
						jsonString = gson.toJson(mExternalFilterData);
						ed.putString(DEF.KEY_EXTERNALFILTERDATA, jsonString);
					}

					ed.apply();
				}
			}

			@Override
			public void onClose() {
				// 終了
				mImageConfigDialog = null;
			}
		});
		mImageConfigDialog.show(getSupportFragmentManager(), TabDialogFragment.class.getSimpleName());
	}

	private void showCheckList() {
		int logLevel = Logcat.LOG_LEVEL_WARN;
		Logcat.d(logLevel, "開始します.");

		if (mCheckDialog != null) {
			return;
		}

		Resources res = getResources();

		// 選択肢を設定
		String[] items = null;
		int nItem;

		String title;

		// 画像補間法の選択肢設定
		title = res.getString(R.string.setTopMenu);
		nItem = COMMAND_ID.length;
		items = new String[nItem];
		for (int i = 0; i < nItem; i++) {
			if (COMMAND_INDEX[i] >= LIST_PROFILE1 && COMMAND_INDEX[i] <= LIST_PROFILE5)
			{
				// プロファイルの場合は個別対応
				if (mProfileWord[COMMAND_INDEX[i] - LIST_PROFILE1].equals("")) {
					// 中身が未定義ならデフォルト設定
					Logcat.d(logLevel, "中身が未定義ならデフォルト設定");
					items[i] = res.getString(COMMAND_RES[i]).replaceAll("\\(%\\)", "");
				}
				else {
					items[i] = mProfileWord[COMMAND_INDEX[i] - LIST_PROFILE1];
				}
			}
			else  if (COMMAND_INDEX[i] >= LIST_PROFILE6 && COMMAND_INDEX[i] <= LIST_PROFILE10) {
				// プロファイルの場合は個別対応
				if (mProfileWord[COMMAND_INDEX[i] - LIST_PROFILE6 + 5].equals("")) {
					// 中身が未定義ならデフォルト設定
					Logcat.d(logLevel, "中身が未定義ならデフォルト設定");
					items[i] = res.getString(COMMAND_RES[i]).replaceAll("\\(%\\)", "");
				}
				else {
					items[i] = mProfileWord[COMMAND_INDEX[i] - LIST_PROFILE6 + 5];
				}
			}
			else {
				items[i] = res.getString(COMMAND_RES[i]).replaceAll("\\(%\\)", "");
			}
		}

		boolean[] states = loadTopMenuState();

		mCheckDialog = new CheckDialog(this, R.style.MyDialog, title, states, items, new CheckListener() {
			@Override
			public void onSelected(boolean[] states) {
				// 選択完了
				saveTopMenuState(states);
				// 読み込みなおし
				loadTopMenuState();
				if (mGuideView != null) {
					// 上部メニューの文字列情報をガイドに設定
					mGuideView.setTopCommandStr(mCommandStr);
				}
			}

			@Override
			public void onClose() {
				// 終了
				mCheckDialog = null;
			}
		});
		mCheckDialog.show();
		return;
	}

	// 上部メニューの設定を読み込み
	private boolean[] loadTopMenuState() {
		int logLevel = Logcat.LOG_LEVEL_WARN;
		Logcat.d(logLevel, "開始します.");

		boolean[] states = null;
		try {
			Resources res = getResources();

			Logcat.d(logLevel, "保存された設定を取得します.");
			states = new boolean[COMMAND_INDEX.length];
			int count = 0;
			for (int i = 0; i < states.length; i++) {
				try {
					states[i] = mSharedPreferences.getBoolean(DEF.KEY_TOPMENU + COMMAND_INDEX[i], COMMAND_INDEX[i] < 4 ? true : false);
					if (states[i]) {
						// 表示する個数
						count++;
					}
				}
				catch (Exception e) {
					Logcat.e(logLevel, "ループ1でエラーが発生しました.", e);
					Logcat.e(logLevel, "COMMAND_INDEX[" + i + "]=" + COMMAND_INDEX[i]);
				}
			}

			Logcat.d(logLevel, "表示するコマンドを設定します.");
			mCommandId = new int[count];
			mCommandStr = new String[count];
			count = 0;
			for (int i = 0; i < states.length; i++) {
				try {
					if (states[i]) {
						// 表示するコマンドを設定
						mCommandId[count] = COMMAND_ID[i];
						if (COMMAND_INDEX[i] >= LIST_PROFILE1 && COMMAND_INDEX[i] <= LIST_PROFILE5) {
							// プロファイルの場合は個別対応
							if (mProfileWord[COMMAND_INDEX[i] - LIST_PROFILE1].equals("")) {
								// 中身が未定義ならデフォルト設定
								Logcat.d(logLevel, "中身が未定義ならデフォルト設定");
								mCommandStr[count] = res.getString(COMMAND_RES[i]).replaceAll("\\(%\\)", "");
							}
							else {
								mCommandStr[count] = mProfileWord[COMMAND_INDEX[i] - LIST_PROFILE1];
							}
						}
						else if (COMMAND_INDEX[i] >= LIST_PROFILE6 && COMMAND_INDEX[i] <= LIST_PROFILE10) {
							// プロファイルの場合は個別対応
							if (mProfileWord[COMMAND_INDEX[i] - LIST_PROFILE6 + 5].equals("")) {
								// 中身が未定義ならデフォルト設定
								Logcat.d(logLevel, "中身が未定義ならデフォルト設定");
								mCommandStr[count] = res.getString(COMMAND_RES[i]).replaceAll("\\(%\\)", "");
							}
							else {
								mCommandStr[count] = mProfileWord[COMMAND_INDEX[i] - LIST_PROFILE6 + 5];
							}
						}
						else {
							mCommandStr[count] = res.getString(COMMAND_RES[i]).replaceAll("\\(%\\)", "");
						}
						count++;
					}
				}
				catch (Exception e) {
					// 毎回必ずエラーが出るのでコメントアウトにした
					/*
					Logcat.e(logLevel, "ループ2でエラーが発生しました.", e);
					Logcat.e(logLevel, "COMMAND_INDEX[" + i + "]=" + COMMAND_INDEX[i]);
					*/
				}
			}
			Logcat.d(logLevel, "終了します.");
		}
		catch (Exception e) {
			Logcat.e(logLevel, "エラーが発生しました.", e);
		}
		Logcat.d(logLevel, " 終了します.");
		return states;
	}

	// 上部メニューの設定を保存
	private void saveTopMenuState(boolean[] states) {
		int logLevel = Logcat.LOG_LEVEL_WARN;
		Logcat.d(logLevel, "開始します. states.length=" + states.length);

		Editor ed = mSharedPreferences.edit();
		for (int i = 0 ; i < states.length ; i ++) {
			try {
				ed.putBoolean(DEF.KEY_TOPMENU + COMMAND_INDEX[i], states[i]);
			}
			catch (Exception e) {
				Logcat.e(logLevel, "エラーが発生しました.", e);
			}
		}
		ed.apply();
		Logcat.d(logLevel, "終了します.");
	}

	// 座標から選択するページを求める
	private int calcSelectPage(float x) {
		int logLevel = Logcat.LOG_LEVEL_WARN;
		Logcat.d(logLevel, "開始します.");

		int page = mCurrentPage;
		int pagecnt = 0;
		int range = (int) Math.abs((x - mTouchBeginX)); // 絶対値
		int sign = x < mTouchBeginX ? -1 : 1; // ページ方向
		// 右表紙なら逆転させる
		sign *= mPageWay == DEF.PAGEWAY_RIGHT ? -1 : 1;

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
		int logLevel = Logcat.LOG_LEVEL_WARN;
		Logcat.d(logLevel, "開始します.");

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
		return range * (mCurrentPage <= page ? 1 : -1) * (mPageWay == DEF.PAGEWAY_RIGHT ? -1 : 1);
	}

	/**
	 * 画像と表示領域を比較し、はみ出る量を算出します。
	 */
	public void setImageConfig() {
		int logLevel = Logcat.LOG_LEVEL_WARN;
		Logcat.d(logLevel, "開始します.");

		if (mImageMgr != null) {
			mImageMgr.setViewSize(mViewWidth, mViewHeight);
			setMgrConfig(false);
			ImageScaling();
			// setBitmapImage();
		}
		return;
	}

	/**
	 * 画像と表示領域を比較し、はみ出る量を算出します。
	 */
	public void setImageViewSize(int width, int height) {
		int logLevel = Logcat.LOG_LEVEL_WARN;
		Logcat.d(logLevel, "開始します.");

		Logcat.w(logLevel, "表示領域のサイズ変更. " + mViewWidth + "x" + mViewHeight + " -> " + width + "x" + height);
		mViewWidth = width;
		mViewHeight = height;
		if (mImageMgr != null) {
			mImageMgr.setViewSize(mViewWidth, mViewHeight);
			ImageScaling();

			// 初回のリスト読み込み中は表示不要
			if (!mListLoading) {
				// 縦横で単ページと見開き切替える場合
				if (mDispMode == DEF.DISPMODE_IM_EXCHANGE) {
					// イメージ拡大縮小
					updateOverSize(false);
					setBitmapImage();
				}
			}
		}
	}

	private void ImageScaling() {
		int logLevel = Logcat.LOG_LEVEL_WARN;
		Logcat.d(logLevel, "開始します.");

		int page1 = -1;
		int page2 = -1;
		int half1 = ImageData.HALF_NONE;
		int half2 = ImageData.HALF_NONE;
		if (mSourceImage[0] != null) {
			page1 = mSourceImage[0].Page;
			half1 = mSourceImage[0].HalfMode;
			if (mSourceImage[1] != null) {
				page2 = mSourceImage[1].Page;
				half2 = mSourceImage[1].HalfMode;
			}
			mImageMgr.ImageScalingSync(page1, page2, half1, half2, mSourceImage[0], mSourceImage[1]);
		}
	}

	/**
	 * 画像と表示領域を比較し、はみ出る量を算出します。
	 */
	private void updateOverSize(boolean isResize) {
		int logLevel = Logcat.LOG_LEVEL_WARN;
		Logcat.d(logLevel, "開始します.");

		// ルーペの大きさを再設定
		mImageView.updateZoomView();

		// ビットマップを調整
		mImageView.updateOverSize(mPageBack, isResize);
	}

	// // オプションメニューが表示される度に呼び出されます
	// @Override
	// public boolean onPrepareOptionsMenu(Menu menu2) {
	// boolean ret = super.onPrepareOptionsMenu(menu2);
	// setOptionMenu(menu);
	// }

	// 戻る操作
	private void operationBack() {
		int logLevel = Logcat.LOG_LEVEL_WARN;
		Logcat.d(logLevel, "開始します.");

		if (mTapEditMode) {
			// タップ操作の設定の編集中だった場合は解除して戻る
			mTapEditMode = false;
			mImageView.ViewTapSw(false);
			// 再描画
			setBitmapImage();
			return;
		}
		if (mFloatingIconCursorSw) {
			// 十字アイコンの表示中だった場合は解除して戻る
			// 画面の表示を戻す
			mFloatingIconCursorSw = false;
			mImageView.ViewFloatingIconCursorSw(false);
			// 十字アイコンの座標から縦と横の割合を求める
			GetViewFloatingIconCursor();
			// フローティングアイコンをセット
			AddButton(layout, mActivity);
			// ダイアログを再表示する
			showFloatingIconDialog(DEF.MENU_IMGCONF);
			return;
		}
		if (mGuideView.getOperationMode()) {
			mGuideView.setOperationMode(false);
			return;
		}
		else if (mListLoading || (mBitmapLoading && !mConfirmBack)) {
			if (mImageMgr != null) {
				mImageMgr.setBreakTrigger();
			}
			mTerminate = true;

			long now = SystemClock.uptimeMillis();
			int t = (int) (now - mEffectStart);
			if (mEffect != 0 && t >= mEffectTime) {
				// なぜか固まることがあるので暫定で実施
				// エフェクト中でない場合は mBitmapLoading を終了させる
				Logcat.w(Logcat.LOG_LEVEL_WARN, "読み込み中の固まりを解除します(応急処置). t=" + t + ", mEffectTime=" + mEffectTime + ", mEffectRate=" + mEffectRate);
				startViewTimer(DEF.HMSG_EVENT_EFFECT_NEXT);
			}

			return;
		}
		else if (mConfirmBack) {
			// 戻るで確認表示
			showCloseDialog(CloseDialog.LAYOUT_BACK);
		}
		else {
			finishActivity(true);
		}
		return;
	}

	// メニューを開く
	private void openMenu() {
		int logLevel = Logcat.LOG_LEVEL_WARN;
		Logcat.d(logLevel, "開始します.");

		if (mImageMgr == null || mImageView == null || mMenuDialog != null) {
			return;
		}

		if (mAutoPlay) {
			// オートプレイ中は解除
			setAutoPlay(false);
		}

		TabDialogFragment.setDisplayScale(mDisplayScale);
		Resources res = getResources();
		mMenuDialog = new TabDialogFragment(this, R.style.MyDialog, true, this);

		// 操作カテゴリ
		mMenuDialog.addSection(res.getString(R.string.operateSec));
		if (mImageMgr.getFileType() == mImageMgr.FILETYPE_ZIP || mImageMgr.getFileType() == mImageMgr.FILETYPE_RAR) {
			// ディレクトリ選択
			mMenuDialog.addItem(DEF.MENU_SEL_DIR_TREE, res.getString(R.string.selDirTreeMenu));
		}
		if (!mPrevNextMask) {
			// ブックマーク選択
			mMenuDialog.addItem(DEF.MENU_SELBOOKMARK, res.getString(R.string.selBookmarkMenu));
			// ブックマーク追加
			mMenuDialog.addItem(DEF.MENU_ADDBOOKMARK, res.getString(R.string.addBookmarkMenu));
		}
		if (mEnableContentsFile) {
			// 目次の選択
			mMenuDialog.addItem(DEF.MENU_CONTENTS, res.getString(R.string.SelectContentsMenu));
		}
		// // ブックマーク選択
		// mMenuDialog.addItem(DEF.MENU_SELBOOKMARK,
		// res.getString(R.string.selBookmarkMenu));
		// // ページ選択
		// mMenuDialog.addItem(DEF.MENU_PAGESEL,
		// res.getString(R.string.pageselMenu));
		// 音操作
		mMenuDialog.addItem(DEF.MENU_NOISE, res.getString(R.string.noiseMenu), FileSelectActivity.GetRecordSw());
		// 自動再生
		mMenuDialog.addItem(DEF.MENU_AUTOPLAY, res.getString(R.string.playMenu));
		// 画面回転
		// if (mViewRota == DEF.ROTATE_PORTRAIT || mViewRota ==
		// DEF.ROTATE_LANDSCAPE) {
		mMenuDialog.addItem(DEF.MENU_ROTATE, res.getString(R.string.rotateMenu));
		// }
		ImageData[] bm = mImageView.getImageBitmap();
		if (bm[0] != null && bm[1] != null) {
			// 共有 (右画像)
			mMenuDialog.addItem(DEF.MENU_SHARER, res.getString(R.string.shareRMenu));
			// 共有 (左画像)
			mMenuDialog.addItem(DEF.MENU_SHAREL, res.getString(R.string.shareLMenu));
		}
		else {
			// 共有
			mMenuDialog.addItem(DEF.MENU_SHARE, res.getString(R.string.shareMenu));
		}
		// 共有一時ファイル削除
		mMenuDialog.addItem(DEF.MENU_DELSHARE, res.getString(R.string.delshareMenu));
		if (!mPrevNextMask) {
			mMenuDialog.addItem(DEF.MENU_SETTHUMB, res.getString(R.string.setThumb));
			mMenuDialog.addItem(DEF.MENU_SETTHUMBCROPPED, res.getString(R.string.setThumbCropped));
		}
		if (mAnimationEnable) {
			// アニメーション再生の一時停止
			mMenuDialog.addItem(DEF.MENU_DISPLAY_ANIMEPAUSE, res.getString(R.string.AnimationPause));
		}
		mMenuDialog.addItem(DEF.MENU_ZOOMLEVEL_SETTING, res.getString(R.string.ZoomLevelSettingMenu));

		// 一時設定
		mMenuDialog.addSection(res.getString(R.string.settingSec));
		// イメージ表示設定
		mMenuDialog.addItem(DEF.MENU_IMGCONF, res.getString(R.string.imgConfMenu));
//		// 画像補間方式
//		mMenuDialog.addItem(DEF.MENU_IMGALGO, res.getString(R.string.algoriMenu));
		// 画像回転
		mMenuDialog.addItem(DEF.MENU_IMGROTA, res.getString(R.string.imgRotaMenu));
//		// 見開き設定
//		mMenuDialog.addItem(DEF.MENU_IMGVIEW, res.getString(R.string.tguide02));
//		// 画像サイズ
//		mMenuDialog.addItem(DEF.MENU_IMGSIZE, res.getString(R.string.tguide03));
//		// 余白削除
//		mMenuDialog.addItem(DEF.MENU_MGNCUT, res.getString(R.string.mgnCutMenu), mMgnCut > 0);
//		// シャープ化
//		mMenuDialog.addItem(DEF.MENU_SHARPEN, res.getString(R.string.sharpenMenu), mSharpen);
//		// 色反転
//		mMenuDialog.addItem(DEF.MENU_INVERT, res.getString(R.string.invertMenu), mInvert);
//		// グレースケール
//		mMenuDialog.addItem(DEF.MENU_GRAY, res.getString(R.string.grayMenu), mGray);
		// ページ逆順
		mMenuDialog.addItem(DEF.MENU_REVERSE, res.getString(R.string.reverseMenu), mReverseOrder);
		// 開き方向入れ替え
		mMenuDialog.addItem(DEF.MENU_CHG_OPE, res.getString(R.string.chgOpeMenu), mChgPage);
		// 表紙方向
		mMenuDialog.addItem(DEF.MENU_PAGEWAY, res.getString(R.string.pageWayMenu), res.getString(R.string.pageWayMenuSub1), res.getString(R.string.pageWayMenuSub2), mPageWay == DEF.PAGEWAY_RIGHT ? 0 : 1);
		// スクロール方向入れ替え
		mMenuDialog.addItem(DEF.MENU_SCRLWAY, res.getString(R.string.scrlWayMenu), res.getString(R.string.scrlWayMenuSub1), res.getString(R.string.scrlWayMenuSub2), mScrlWay == DEF.SCRLWAY_H ? 0 : 1);

		mMenuDialog.addItem(DEF.MENU_SETPROFILE, res.getString(R.string.SetProfileMenu));
		mMenuDialog.addItem(DEF.MENU_DELPROFILE, res.getString(R.string.DelProfileMenu));
		if (mProfileWord[0].equals("")) {
			// 中身が未定義ならデフォルト設定
			mMenuDialog.addItem(DEF.MENU_PROFILE1, res.getString(R.string.Profile1) + res.getString(R.string.undefineprofile));
		}
		else {
			mMenuDialog.addItem(DEF.MENU_PROFILE1, mProfileWord[0]);
		}
		if (mProfileWord[1].equals("")) {
			// 中身が未定義ならデフォルト設定
			mMenuDialog.addItem(DEF.MENU_PROFILE2, res.getString(R.string.Profile2) + res.getString(R.string.undefineprofile));
		}
		else {
			mMenuDialog.addItem(DEF.MENU_PROFILE2, mProfileWord[1]);
		}
		if (mProfileWord[2].equals("")) {
			// 中身が未定義ならデフォルト設定
			mMenuDialog.addItem(DEF.MENU_PROFILE3, res.getString(R.string.Profile3) + res.getString(R.string.undefineprofile));
		}
		else {
			mMenuDialog.addItem(DEF.MENU_PROFILE3, mProfileWord[2]);
		}
		if (mProfileWord[3].equals("")) {
			// 中身が未定義ならデフォルト設定
			mMenuDialog.addItem(DEF.MENU_PROFILE4, res.getString(R.string.Profile4) + res.getString(R.string.undefineprofile));
		}
		else {
			mMenuDialog.addItem(DEF.MENU_PROFILE4, mProfileWord[3]);
		}
		if (mProfileWord[4].equals("")) {
			// 中身が未定義ならデフォルト設定
			mMenuDialog.addItem(DEF.MENU_PROFILE5, res.getString(R.string.Profile5) + res.getString(R.string.undefineprofile));
		}
		else {
			mMenuDialog.addItem(DEF.MENU_PROFILE5, mProfileWord[4]);
		}

		if (mProfileWord[5].equals("")) {
			// 中身が未定義ならデフォルト設定
			mMenuDialog.addItem(DEF.MENU_PROFILE6, res.getString(R.string.Profile6) + res.getString(R.string.undefineprofile));
		}
		else {
			mMenuDialog.addItem(DEF.MENU_PROFILE6, mProfileWord[5]);
		}
		if (mProfileWord[6].equals("")) {
			// 中身が未定義ならデフォルト設定
			mMenuDialog.addItem(DEF.MENU_PROFILE7, res.getString(R.string.Profile7) + res.getString(R.string.undefineprofile));
		}
		else {
			mMenuDialog.addItem(DEF.MENU_PROFILE7, mProfileWord[6]);
		}
		if (mProfileWord[7].equals("")) {
			// 中身が未定義ならデフォルト設定
			mMenuDialog.addItem(DEF.MENU_PROFILE8, res.getString(R.string.Profile8) + res.getString(R.string.undefineprofile));
		}
		else {
			mMenuDialog.addItem(DEF.MENU_PROFILE8, mProfileWord[7]);
		}
		if (mProfileWord[8].equals("")) {
			// 中身が未定義ならデフォルト設定
			mMenuDialog.addItem(DEF.MENU_PROFILE9, res.getString(R.string.Profile9) + res.getString(R.string.undefineprofile));
		}
		else {
			mMenuDialog.addItem(DEF.MENU_PROFILE9, mProfileWord[8]);
		}
		if (mProfileWord[9].equals("")) {
			// 中身が未定義ならデフォルト設定
			mMenuDialog.addItem(DEF.MENU_PROFILE10, res.getString(R.string.Profile10) + res.getString(R.string.undefineprofile));
		}
		else {
			mMenuDialog.addItem(DEF.MENU_PROFILE10, mProfileWord[9]);
		}

		// 一時設定
		mMenuDialog.addSection(res.getString(R.string.otherSec));
		// ヘルプ
		mMenuDialog.addItem(DEF.MENU_ONLINE, res.getString(R.string.onlineMenu));
		// 操作確認
		mMenuDialog.addItem(DEF.MENU_HELP, res.getString(R.string.helpMenu), mGuideView.getOperationMode());
		// 上部選択メニュー設定
		mMenuDialog.addItem(DEF.MENU_TOP_SETTING, res.getString(R.string.setTopMenu));
		// ツールバー設定
		mMenuDialog.addItem(DEF.MENU_EDIT_TOOLBAR, res.getString(R.string.ToolbarEditToolbar));
		// 設定
		mMenuDialog.addItem(DEF.MENU_SETTING, res.getString(R.string.setMenu));
		mMenuDialog.addItem(DEF.MENU_TAP_PATTERN, res.getString(R.string.tapPatternMenu));
		mMenuDialog.addItem(DEF.MENU_TAP_CLICK, res.getString(R.string.tapClickMenu));
		mMenuDialog.addItem(DEF.MENU_TAP_SETTING, res.getString(R.string.tapSettingMenu));
		mMenuDialog.addItem(DEF.MENU_CUSTOMKEY_SETTING, res.getString(R.string.CustonkeySettingMenu));
		mMenuDialog.addItem(DEF.MENU_FLOATINGICON_SETTING, res.getString(R.string.FloatingIconSettingMenu));
		// バージョン情報
		mMenuDialog.addItem(DEF.MENU_ABOUT, res.getString(R.string.aboutMenu));

		mMenuDialog.show(getSupportFragmentManager(), TabDialogFragment.class.getSimpleName());
	}

	// メニューを開く
	private void openDirTreeMenu() {
		int logLevel = Logcat.LOG_LEVEL_WARN;
		Logcat.d(logLevel, "開始します.");

		if (mImageMgr == null || mImageView == null || mMenuDialog != null) {
			return;
		}

		// 文書情報を表示
		mGuideView.setPageText(mImageMgr.createPageStr(mSelectPage));
		mGuideView.setPageColor(0x80000000);

		Resources res = getResources();
		DirTreeDialog mMenuDialog = new DirTreeDialog(this, R.style.MyDialog, true, false, false, true, this);

		// タイトル
		mMenuDialog.addSection(res.getString(R.string.selDirTreeMenu));
		// ファイルリスト
		mMenuDialog.addFileList(mImageMgr.getList());

		mMenuDialog.show();

	}

	// ブックマークのクラスを定義
	public static class BookMark{
		private String title;
		private String value;
		private int page;
		public BookMark(String title, String value, int page) {
			this.title = title;
			this.value = value;
			this.page = page;
		}
		public String getTitle() {
			return title;
		}
		public String getValue() {
			return value;
		}
		public int getPage() {
			return page;
		}
	}

	// メニューを開く
	private void openBookmarkMenu() {
		int logLevel = Logcat.LOG_LEVEL_WARN;
		Logcat.d(logLevel, "開始します.");

		if (mImageMgr == null || mImageView == null || mMenuDialog != null) {
			return;
		}

		TabDialogFragment.setDisplayScale(mDisplayScale);
		Resources res = getResources();
		mMenuDialog = new TabDialogFragment(this, R.style.MyDialog, true, this);

		// ブックマーク選択
		mMenuDialog.addSection(res.getString(R.string.selBookmarkMenu));

		ArrayList<RecordItem> list = (FileSelectActivity.getLoadWithFallback())? RecordList.loadWithFallback(null, RecordList.TYPE_BOOKMARK, mServer, mPath, mFileName) : RecordList.load(null, RecordList.TYPE_BOOKMARK, mServer, mPath, mFileName);
		// ブックマークのコピーを作る
		ArrayList<RecordItem> list_copy = new ArrayList<RecordItem>(list);

		// ArrayListをソート
		if (list_copy != null) {
			Collections.sort(list_copy, new FileSelectActivity.BookmarkComparator((short) mSharedPreferences.getInt("RBSort", 0)));
		}
		ArrayList<BookMark> bookmark = new ArrayList<BookMark>();

		boolean isAdd = false;
		int count = 0;
		for (int i = 0; i < list_copy.size(); i++) {
			// ソートした結果でブックマークをArrayListへ追加
			RecordItem data = list_copy.get(i);
			String image = data.getImage();
			for (int j = 0; j < mImageMgr.mFileList.length; j++) {
				if (mImageMgr.mFileList[j].name.equals(image)) {
					bookmark.add(new BookMark(data.getDispName(),"P." + (j + 1), j));
					isAdd = true;
					count++;
					break;
				}
			}
		}

		for (int i = 0; i < count; i++) {
			// ブックマーク追加
			mMenuDialog.addItem(DEF.MENU_BOOKMARK + bookmark.get(i).getPage(),bookmark.get(i).getTitle(),bookmark.get(i).getValue());
		}
		if (isAdd) {
			mMenuDialog.show(getSupportFragmentManager(), TabDialogFragment.class.getSimpleName());
		}
		else {
			Toast.makeText(this, R.string.bmNotFound, Toast.LENGTH_SHORT).show();
			mMenuDialog = null;
		}
	}

	// 目次の選択のメニューを開く
	private void openContentsMenu() {
		int logLevel = Logcat.LOG_LEVEL_WARN;
		Logcat.d(logLevel, "開始します.");

		if (mImageMgr == null || mImageView == null || mMenuDialog != null || !mEnableContentsFile) {
			return;
		}
		if (mImageMgr.GetContentsLegnth() == 0) {
			// 目次が無かった場合
			Toast.makeText(this, R.string.contentsNotFound, Toast.LENGTH_SHORT).show();
			return;
		}
		TabDialogFragment.setDisplayScale(mDisplayScale);
		Resources res = getResources();
		mMenuDialog = new TabDialogFragment(this, R.style.MyDialog, true, this);
		// 目次の選択のタイトルを追加
		mMenuDialog.addSection(res.getString(R.string.SelectContentsMenu));

		ArrayList<BookMark> bookmark = new ArrayList<BookMark>();
		boolean isAdd = false;
		int count = 0;
		// 目次を検索
		for (int i = 0; i < mImageMgr.GetContentsLegnth(); i++) {
			boolean found = false;
			int found_count = 0;
			if (!mImageMgr.GetContentsFile(i).equals("")) {
				// ファイル名があれば一致するファイルを探す
				for (int j = 0; j < mImageMgr.GetmFileListLength(); j++) {
					if (mImageMgr.GetmFileListFilename(j).equals(mImageMgr.GetContentsFile(i))) {
						// 一致するファイルが見つかった
						found = true;
						found_count = j;
						break;
					}
				}
			}
			if (found) {
				// 一致するファイルが見つかった場合は登録
				bookmark.add(new BookMark(mImageMgr.GetContentsTitle(i),"P." + (found_count + 1), found_count));
				isAdd = true;
				count++;
			}
			// 一致するファイルが見つからない場合はページ番号で探す
			else if (mImageMgr.GetContentsPage(i) > 0 && mImageMgr.GetContentsPage(i) <= mImageMgr.GetmFileListLength()) {
				// ページ番号があれば登録
				bookmark.add(new BookMark(mImageMgr.GetContentsTitle(i),"P." + (mImageMgr.GetContentsPage(i)), mImageMgr.GetContentsPage(i) - 1));
				isAdd = true;
				count++;
			}
			else {
			}
		}
		for (int i = 0; i < count; i++) {
			// 目次のページ移動先を追加
			mMenuDialog.addItem(DEF.MENU_BOOKMARK + bookmark.get(i).getPage(),bookmark.get(i).getTitle(),bookmark.get(i).getValue());
		}
		if (isAdd) {
			mMenuDialog.show(getSupportFragmentManager(), TabDialogFragment.class.getSimpleName());
		}
		else {
			Toast.makeText(this, R.string.contentsNotFound, Toast.LENGTH_SHORT).show();
			mMenuDialog = null;
		}
	}

	@Override
	public void onSelectMenuDialog(int id) {
		int logLevel = Logcat.LOG_LEVEL_WARN;
		Logcat.d(logLevel, "開始します.");

		mMenuDialog = null;

		execCommand(id);
	}

	@Override
	public void onCloseMenuDialog() {
		int logLevel = Logcat.LOG_LEVEL_WARN;
		Logcat.d(logLevel, "開始します.");

		// メニュー終了
		mMenuDialog = null;
		// 情報表示クリア
		mGuideView.setPageText(null);
		mGuideView.setPageColor(Color.argb(0, 0, 0, 0));
		mGuideView.setGuideIndex(GuideView.GUIDE_NONE);
	}

	private void execCommand(int id) {
		int logLevel = Logcat.LOG_LEVEL_WARN;
		Logcat.d(logLevel, "開始します.");

		// メニュー選択
		// ページ戻りにはしない

		// ページ番号入力が開いていたら閉じる
		if (PageSelectDialog.mIsOpened) {
			mPageDlg.dismiss();
		}
		// サムネイルページ選択が開いていたら閉じる
		if (PageThumbnail.mIsOpened) {
			mThumbDlg.dismiss();
		}

		mPageBack = false;
		switch (id) {
			case DEF.MENU_IMGCONF: {
				// 画像表示設定
				showImageConfigDialog(DEF.MENU_IMGCONF);
				break;
			}
			case DEF.MENU_IMGALGO: {
				// 画像補間方式
				showSelectList(SELLIST_ALGORITHM);
				break;
			}
			case DEF.MENU_IMGROTA: {
				// 画像回転
				showSelectList(SELLIST_IMG_ROTATE);
				break;
			}
			case DEF.MENU_IMGVIEW: {
				// 見開き設定
				showSelectList(SELLIST_VIEW_MODE);
				break;
			}
			case DEF.MENU_IMGSIZE: {
				// 画像サイズ
				showSelectList(SELLIST_SCALE_MODE);
				break;
			}
			case DEF.MENU_MGNCUT: {
				// 余白削除
				showSelectList(SELLIST_MARGIN_CUT);
				break;
			}
			case DEF.MENU_MGNCUTCOLOR: {
				// 余白削除
				showSelectList(SELLIST_MARGIN_CUTCOLOR);
				break;
			}
			case DEF.MENU_DISPLAY_POSITION: {
				// 画面の表示位置
				showSelectList(SELLIST_DISPLAY_POSITION);
				break;
			}
			case DEF.MENU_ROTATE: {
				// 画面方向
				showSelectList(SELLIST_SCR_ROTATE);
				break;
			}
			case DEF.MENU_SHARPEN: {
				// シャープ化
				showImageConfigDialog(DEF.MENU_SHARPEN);
				break;
			}
			case DEF.MENU_BRIGHT: {
				// 明るさ補正
				showImageConfigDialog(DEF.MENU_BRIGHT);
				break;
			}
			case DEF.MENU_GAMMA: {
				// ガンマ補正
				showImageConfigDialog(DEF.MENU_GAMMA);
				break;
			}
			case DEF.MENU_CONTRAST: {
				// コントラスト
				showImageConfigDialog(DEF.MENU_CONTRAST);
				break;
			}
			case DEF.MENU_HUE: {
				// 色相
				showImageConfigDialog(DEF.MENU_HUE);
				break;
			}
			case DEF.MENU_SATURATION: {
				// 彩度
				showImageConfigDialog(DEF.MENU_SATURATION);
				break;
			}
			case DEF.MENU_KELVIN: {
				// 色温度
				showImageConfigDialog(DEF.MENU_KELVIN);
				break;
			}
			case DEF.MENU_EXT_FILTER: {
				// 拡張フィルター
				showImageConfigDialog(DEF.MENU_EXT_FILTER);
				break;
			}
			case DEF.MENU_BKLIGHT: {
				// バックライト
				showImageConfigDialog(DEF.MENU_BKLIGHT);
				break;
			}
			case DEF.MENU_INVERT: {
				// 白黒反転
				mInvert = mInvert ? false : true;
				setImageConfig();
				setBitmapImage();
				break;
			}
			case DEF.MENU_GRAY: {
				// グレースケール
				mGray = mGray ? false : true;
				setImageConfig();
				setBitmapImage();
				break;
			}
			case DEF.MENU_COLORING: {
				// 自動着色
				mColoring = mColoring ? false : true;
				setImageConfig();
				setBitmapImage();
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
				String url = res.getString(R.string.url_operate);	// 設定画面
				Intent intent;
				intent = new Intent(ImageActivity.this, HelpActivity.class);
				intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
				intent.putExtra("Url", url);
				startActivity(intent);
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

				// バックグラウンドでのキャッシュ読み込み停止
				mImageMgr.setCacheSleep(true);

				Intent intent = new Intent(ImageActivity.this, SetConfigActivity.class);
				intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
				startActivityForResult(intent, DEF.REQUEST_SETTING);
				break;
			}
			case DEF.MENU_TOP_SETTING: {
				// 上部の設定
				showCheckList();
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
			case DEF.MENU_AUTOPLAY: {
				// オートプレイ中の設定
				setAutoPlay(true);
				startViewTimer(DEF.HMSG_EVENT_AUTOPLAY);
				break;
			}
			case DEF.MENU_SHARE:
			case DEF.MENU_SHARER:
			case DEF.MENU_SHAREL: {
				// 共有
				int page = mCurrentPage;
				if ((id == DEF.MENU_SHAREL && mPageWay == DEF.PAGEWAY_RIGHT) || (id == DEF.MENU_SHARER && mPageWay == DEF.PAGEWAY_LEFT)) {
					page++;
				}
				String path = mImageMgr.decompFile(page);
				if (path != null && path.length() >= 5) {
					String ext = DEF.getFileExt(path);
					String mime = FileData.getMimeType(mActivity, path);

					// インテント起動
					if (id == DEF.MENU_SHARE || id == DEF.MENU_SHARER || id == DEF.MENU_SHAREL) {
						Intent intent = new Intent(Intent.ACTION_SEND);
						intent.setType(mime);
						// 保存した画像のURIを第二引数に。
						//intent.putExtra(Intent.EXTRA_STREAM, Uri.parse("file://" + path));
						Uri uri = FileProvider.getUriForFile(this,getApplicationContext().getPackageName() + ".provider", new File(path));
						intent.putExtra(Intent.EXTRA_STREAM, uri);
						startActivity(intent);
					}
				}
				break;
			}
			case DEF.MENU_DELSHARE: {
				// 共有用一時ファイルを削除する
				mImageMgr.deleteShareCache();
				break;
			}
			case DEF.MENU_REVERSE: {
				// ページを逆順にする
				reverseOrder();
				break;
			}

			case DEF.MENU_SETTHUMB: {
				// サムネイルに設定
				setThumb(mCurrentPage);
				break;
			}
			case DEF.MENU_SETTHUMBCROPPED: {
				//切り出してサムネイルに設定
				setThumbCropped(mCurrentPage);
				break;
			}
			case DEF.MENU_CMARGIN: {
				// 中央に余白を表示
				toggleCenterMargin();
				break;
			}
			case DEF.MENU_CSHADOW: {
				// 中央に影を表示
				toggleCenterShadow();
				break;
			}

			case DEF.MENU_CHG_OPE: {
				// 操作方向の入れ替え
				mChgPage = !mChgPage;
				mGuideView.setGuideSize(mClickArea, mTapPattern, mTapRate, mChgPage, mOldMenu);
				// mGuideView.invalidate();
				break;
			}
			case DEF.MENU_PAGEWAY: {
				// ページめくり方向の入れ替え
				if (mPageWay == DEF.PAGEWAY_RIGHT) {
					mPageWay = DEF.PAGEWAY_LEFT;
				}
				else {
					mPageWay = DEF.PAGEWAY_RIGHT;
				}

				// ページ基準点
				if (mViewPoint == DEF.VIEWPT_LEFTTOP) {
					mViewPoint = DEF.VIEWPT_RIGHTTOP;
				}
				else if (mViewPoint == DEF.VIEWPT_RIGHTTOP) {
					mViewPoint = DEF.VIEWPT_LEFTTOP;
				}
				else if (mViewPoint == DEF.VIEWPT_LEFTBTM) {
					mViewPoint = DEF.VIEWPT_RIGHTBTM;
				}
				else if (mViewPoint == DEF.VIEWPT_RIGHTBTM) {
					mViewPoint = DEF.VIEWPT_LEFTBTM;
				}
				setMgrConfig(false);
				setViewConfig();

				// イメージ拡大縮小
				ImageScaling();
				this.updateOverSize(false);
				setBitmapImage();
				break;
			}
			case DEF.MENU_SCRLWAY: {
				// スクロール方向の入れ替え
				if (mScrlWay == DEF.SCRLWAY_H) {
					mScrlWay = DEF.SCRLWAY_V;
				}
				else {
					mScrlWay = DEF.SCRLWAY_H;
				}
				setViewConfig();

				// スクロール位置の反映
				this.updateOverSize(false);
				break;
			}
			case DEF.MENU_SEL_DIR_TREE: {
				// ディレクトリ選択ダイアログ表示
				openDirTreeMenu();
				break;
			}
			case DEF.MENU_ADDBOOKMARK: {
				// ブックマーク追加ダイアログ表示
				BookmarkDialog bookmarkDlg = new BookmarkDialog(this, R.style.MyDialog);
				bookmarkDlg.setBookmarkListear(this);
				bookmarkDlg.setName((mCurrentPage + 1) + " / " + mImageMgr.mFileList.length);
				bookmarkDlg.show();
				break;
			}
			case DEF.MENU_SELBOOKMARK: {
				// ブックマーク選択ダイアログ表示
				openBookmarkMenu();
				break;
			}
			case DEF.MENU_EDIT_TOOLBAR: {
				// ツールバー編集ダイアログ表示
				ToolbarEditDialog dialog = new ToolbarEditDialog(this, R.style.MyDialog, mImageView.getWidth(), mImageView.getHeight());
				dialog.show();
				break;
			}
			
			case DEF.MENU_SETPROFILE: {
				// プロファイルの登録
				showSelectList(SELLIST_SETPROFILE);
				break;
			}
			case DEF.MENU_DELPROFILE: {
				// プロファイルの削除
				showSelectList(SELLIST_DELPROFILE);
				break;
			}

			case DEF.MENU_PROFILE1: {
				LoadProfile(0);
				break;
			}
			case DEF.MENU_PROFILE2: {
				LoadProfile(1);
				break;
			}
			case DEF.MENU_PROFILE3: {
				LoadProfile(2);
				break;
			}
			case DEF.MENU_PROFILE4: {
				LoadProfile(3);
				break;
			}
			case DEF.MENU_PROFILE5: {
				LoadProfile(4);
				break;
			}
			case DEF.MENU_PROFILE6: {
				LoadProfile(5);
				break;
			}
			case DEF.MENU_PROFILE7: {
				LoadProfile(6);
				break;
			}
			case DEF.MENU_PROFILE8: {
				LoadProfile(7);
				break;
			}
			case DEF.MENU_PROFILE9: {
				LoadProfile(8);
				break;
			}
			case DEF.MENU_PROFILE10: {
				LoadProfile(9);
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
					// アニメーションを表示しない
					stopGifAnimation();
					// タップ操作の設定の編集中にする
					mTapEditMode = true;
					mImageView.ViewTapSw(true);
				}
				break;
			}
			case DEF.MENU_CUSTOMKEY_SETTING:
				TouchPanelView.SetAlertDialogCustom(mActivity);
				break;
			case DEF.MENU_FLOATINGICON_SETTING:
				showFloatingIconDialog(DEF.MENU_IMGCONF);
				break;
			case DEF.MENU_DISPLAY_ANIMEPAUSE:
				pauseGifAnimation();
				break;
			case DEF.MENU_CONTENTS:
				// 目次の選択ダイアログ表示
				openContentsMenu();
				break;
			case DEF.MENU_ZOOMLEVEL_SETTING:
				TouchPanelView.setHandler(mHandler, mPinchScaleSel);
				TouchPanelView.SetAlertDialogZoomLevel(mActivity);
				break;
			case DEF.MENU_RELOAD: {
				// 画像の再読み込み
				execReloadFile(mCurrentPage);
				break;
			}
			case DEF.MENU_DOWNLOADIMAGE: {
				// 画像の保存
				execDownloadImage(mCurrentPage);
				break;
			}

			default: {
				if (id >= DEF.MENU_DIR_TREE) {
					onSelectPage(id - DEF.MENU_DIR_TREE);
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

	@Override
	public void onSelectPage(int page) {
		int logLevel = Logcat.LOG_LEVEL_WARN;
		Logcat.d(logLevel, "開始します.");

		if (!mListLoading && !mBitmapLoading && !mScrolling) {
			if (mCurrentPage != page) {
				// ページ選択
				mCurrentPage = page;

				// ページ変更時に振動
				startVibrate();
				mPageBack = false;
				if (mScrlNext) {
					mImageView.scrollReset();
				}
				setBitmapImage();
				mPageSelecting = true;
			}
		}
		else {
			mNextPage = page;
		}

		// 文書情報を更新
		mGuideView.setPageText(mImageMgr.createPageStr(mCurrentPage));

		Logcat.d(logLevel, "onSelectPage: currentPage=" + mCurrentPage + ", nextPage=" + mNextPage);
	}

	@Override
	public void onSelectPageSelectDialog(int menuId) {
		int logLevel = Logcat.LOG_LEVEL_WARN;
		Logcat.d(logLevel, "開始します.");

		switch (menuId) {
			case DEF.TOOLBAR_DISMISS: {
				if (!mKeepGuide) {
					// 情報表示クリア
					mGuideView.setPageText(null);
					mGuideView.setPageColor(Color.argb(0, 0, 0, 0));
					mGuideView.setGuideIndex(GuideView.GUIDE_NONE);
				}
				mKeepGuide = false;
				break;
			}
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

				// ダイアログを閉じるときにガイド表示を消さない
				mKeepGuide = true;

				// 表示中の画像が1枚か2枚かを判定
				ImageData[] bm = mImageView.getImageBitmap();
				int shareType;
				if (bm[0] != null && bm[1] != null) {
					shareType = DEF.SHARE_LR;
				}
				else {
					shareType = DEF.SHARE_SINGLE;
				}

				// ページ番号入力が開いていたら閉じる
				if (PageSelectDialog.mIsOpened) {
					mPageDlg.dismiss();
				}
				// サムネイルページ選択が開いていたら閉じる
				if (PageThumbnail.mIsOpened) {
					mThumbDlg.dismiss();
				}

				if (mPageSelect == PAGE_INPUT) {

					mPageSelect = PAGE_THUMB;
					Editor ed = mSharedPreferences.edit();
					ed.putString(DEF.KEY_PAGESELECT, String.valueOf(mPageSelect));
					ed.apply();

					// サムネイルページ選択
					if (PageThumbnail.mIsOpened) {
						PageThumbnail thumbDlg = new PageThumbnail(this, R.style.MyDialog);
						thumbDlg.setParams(DEF.IMAGE_VIEWER, mCurrentPage, mPageWay == DEF.PAGEWAY_RIGHT, mImageMgr, mThumID, (mImageMgr.getFileType() == mImageMgr.FILETYPE_ZIP || mImageMgr.getFileType() == mImageMgr.FILETYPE_RAR), mHandler);
						thumbDlg.setPageSelectListear(this);
						thumbDlg.show();
						thumbDlg.setShareType(shareType);
						mThumbDlg = thumbDlg;
					}
				}
				else if (mPageSelect == PAGE_THUMB) {

					mPageSelect = PAGE_INPUT;
					Editor ed = mSharedPreferences.edit();
					ed.putString(DEF.KEY_PAGESELECT, String.valueOf(mPageSelect));
					ed.apply();

					// ページ番号入力
					if (PageSelectDialog.mIsOpened) {
						PageSelectDialog pageDlg = new PageSelectDialog(this, R.style.MyDialog);
						pageDlg.setParams(DEF.IMAGE_VIEWER, mCurrentPage, mImageMgr.length(), mPageWay == DEF.PAGEWAY_RIGHT, (mImageMgr.getFileType() == mImageMgr.FILETYPE_ZIP || mImageMgr.getFileType() == mImageMgr.FILETYPE_RAR), mHandler);
						pageDlg.setPageSelectListear(this);
						pageDlg.show();
						pageDlg.setShareType(shareType);
						mPageDlg = pageDlg;
					}
				}

				break;
			}
			case DEF.TOOLBAR_DIR_TREE: {
				// イメージビュワー専用

				// ダイアログを閉じるときにガイド表示を消さない
				mKeepGuide = true;

				// ページ番号入力が開いていたら閉じる
				if (PageSelectDialog.mIsOpened) {
					mPageDlg.dismiss();
				}
				// サムネイルページ選択が開いていたら閉じる
				if (PageThumbnail.mIsOpened) {
					mThumbDlg.dismiss();
				}

				openDirTreeMenu();
				break;
			}
			case DEF.TOOLBAR_TOC: {
				// テキストビュワー専用
				break;
			}
			case DEF.TOOLBAR_FAVORITE: {
				execCommand(DEF.MENU_SELBOOKMARK);
				break;
			}
			case DEF.TOOLBAR_ADD_FAVORITE: {
				execCommand(DEF.MENU_ADDBOOKMARK);
				break;
			}
			case DEF.TOOLBAR_SEARCH: {
				// テキストビュワー専用
				break;
			}
			case DEF.TOOLBAR_SHARE: {
				// イメージビュワー専用
				execCommand(DEF.MENU_SHARE);
				break;
			}
			case DEF.TOOLBAR_SHARE_LEFT_PAGE: {
				// イメージビュワー専用
				execCommand(DEF.MENU_SHAREL);
				break;
			}
			case DEF.TOOLBAR_SHARE_RIGHT_PAGE: {
				// イメージビュワー専用
				execCommand(DEF.MENU_SHARER);
				break;
			}
			case DEF.TOOLBAR_ROTATE: {
				// イメージビュワー専用
				execCommand(DEF.MENU_ROTATE);
				break;
			}
			case DEF.TOOLBAR_ROTATE_IMAGE: {
				// イメージビュワー専用
				execCommand(DEF.MENU_IMGROTA);
				break;
			}
			case DEF.TOOLBAR_SELECT_THUMB: {
				// イメージビュワー専用
				execCommand(DEF.MENU_SETTHUMB);
				break;
			}
			case DEF.TOOLBAR_TRIM_THUMB: {
				// イメージビュワー専用
				execCommand(DEF.MENU_SETTHUMBCROPPED);
				break;
			}
			case DEF.TOOLBAR_CONTROL: {
				execCommand(DEF.MENU_IMGCONF);
				break;
			}
			case DEF.TOOLBAR_MENU: {
				// ページ番号入力が開いていたら閉じる
				if (PageSelectDialog.mIsOpened) {
					mPageDlg.dismiss();
				}
				// サムネイルページ選択が開いていたら閉じる
				if (PageThumbnail.mIsOpened) {
					mThumbDlg.dismiss();
				}

				openMenu();
				break;
			}
			case DEF.TOOLBAR_CONFIG: {
				// ページ番号入力が開いていたら閉じる
				if (PageSelectDialog.mIsOpened) {
					mPageDlg.dismiss();
				}
				// サムネイルページ選択が開いていたら閉じる
				if (PageThumbnail.mIsOpened) {
					mThumbDlg.dismiss();
				}

				execCommand(DEF.MENU_SETTING);
				break;
			}
			case DEF.TOOLBAR_EDIT_TOOLBAR: {
				execCommand(DEF.MENU_EDIT_TOOLBAR);
				break;
			}
			case DEF.TOOLBAR_PROFILE1: {
				LoadProfile(0);
				break;
			}
			case DEF.TOOLBAR_PROFILE2: {
				LoadProfile(1);
				break;
			}
			case DEF.TOOLBAR_PROFILE3: {
				LoadProfile(2);
				break;
			}
			case DEF.TOOLBAR_PROFILE4: {
				LoadProfile(3);
				break;
			}
			case DEF.TOOLBAR_PROFILE5: {
				LoadProfile(4);
				break;
			}
			case DEF.TOOLBAR_PROFILE6: {
				LoadProfile(5);
				break;
			}
			case DEF.TOOLBAR_PROFILE7: {
				LoadProfile(6);
				break;
			}
			case DEF.TOOLBAR_PROFILE8: {
				LoadProfile(7);
				break;
			}
			case DEF.TOOLBAR_PROFILE9: {
				LoadProfile(8);
				break;
			}
			case DEF.TOOLBAR_PROFILE10: {
				LoadProfile(9);
				break;
			}
			case DEF.TOOLBAR_LEFTSCROLL: {
				SetTouchPanelCommandMain(DEF.TAP_TOOLBARNEXTSCROLL);
				break;
			}
			case DEF.TOOLBAR_RIGHTSCROLL: {
				SetTouchPanelCommandMain(DEF.TAP_TOOLBARPREVSCROLL);
				break;
			}
			case DEF.TOOLBAR_GLASSPLUS: {
				SetTouchPanelCommandMain(DEF.TAP_PINCHSCALEUP);
				break;
			}
			case DEF.TOOLBAR_GLASSMINUS: {
				SetTouchPanelCommandMain(DEF.TAP_PINCHSCALEDOWN);
				break;
			}
			case DEF.TOOLBAR_ZOOMRESET: {
				SetTouchPanelCommandMain(DEF.TAP_ZOOMRESET);
				break;
			}
			case DEF.TOOLBAR_PLAYPAUSE: {
				SetTouchPanelCommandMain(DEF.TAP_ANIMEPAUSE);
				break;
			}
			case DEF.TOOLBAR_NAVIBACK: {
				SetTouchPanelCommandMain(DEF.TAP_EXIT_VIEWER);
				break;
			}
			case DEF.TOOLBAR_RELOAD: {
				execReloadFile(mCurrentPage);
				break;
			}
			case DEF.TOOLBAR_SHIFT_LEFT: {
				shiftPage(1);
				break;
			}
			case DEF.TOOLBAR_SHIFT_RIGHT: {
				shiftPage(-1);
				break;
			}
			case DEF.TOOLBAR_DOWNLOADIMAGE: {
				execDownloadImage(mCurrentPage);
				break;
			}

		}
	}

	// 他アクティビティからの復帰通知
	protected void onActivityResult(int requestCode, int resultCode, Intent data) {
		int logLevel = Logcat.LOG_LEVEL_WARN;
		Logcat.d(logLevel, "開始します.");

		mPageBack = false;

		// バックグラウンドでのキャッシュ読み込み再開
		mImageMgr.setCacheSleep(false);

		if (requestCode == DEF.REQUEST_SETTING) {
			// 設定の読込
			SharedPreferences sharedPreferences = PreferenceManager.getDefaultSharedPreferences(this);

			ReadSetting(sharedPreferences);
			// 他アクティビティからの復帰通知時に元に戻す
			LoadCurrentSetting();

			if ((mImmEnable || mImmForce)  && mSdkVersion >= 19) {
				int uiOptions = getWindow().getDecorView().getSystemUiVisibility();
				uiOptions |= View.SYSTEM_UI_FLAG_HIDE_NAVIGATION;
				uiOptions |= View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY;
				getWindow().getDecorView().setSystemUiVisibility(uiOptions);
			}
			deviceOrientation = -1;
			if (orientationEventListener != null) {
				// 例外が発生する可能性があるため有効の場合のみ選択する
				orientationEventListener.enable();
			}

			mImageView.setImageBitmap(null);

			// 表示のコンフィグレーション
			setViewConfig();
			// 画面サイズの更新
			mImageView.updateScreenSize();

			// 色とサイズを指定
			mGuideView.setColor(mTopColor1, mTopColor2, mMgnColor);
			mGuideView.setGuideSize(mClickArea, mTapPattern, mTapRate, mChgPage, mOldMenu);
			// mGuideView.setRotateMode(mPseLand);
			mGuideView.setPageNumberFormat(mPnumDisp, mPnumFormat, mPnumPos, mPnumSize, mPnumColor);
			mGuideView.setPageNumberString(null);

			setMgrConfig(true);

			// ファイルリストを再作成
			// if (mFileList != null) {
			// mFileList.close();
			// }
			// mFileList = new ImageFileList(mUriPath, mFileName, mFileSort);
			setBitmapImage();

			// スケーリングを元に戻す
			// 描画スレッド停止
			mImageView.lockDraw();
			synchronized (mImageView) {
				// スケーリング変更
				mPinchScale = mPinchScaleSel;
				mImageMgr.setImageScale(mPinchScale);
				// イメージ拡大縮小
				ImageScaling();
			}
			// ビットマップを調整
			this.updateOverSize(true);
			// 描画スレッド開始
			mImageView.update(true);
		}
		else if (requestCode == DEF.REQUEST_FILE) {
			setBitmapImage();
		}
		else if (requestCode == DEF.REQUEST_CROP) {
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
		}
	}

	// 設定の読み込み
	private void ReadSetting(SharedPreferences sharedPreferences) {
		int logLevel = Logcat.LOG_LEVEL_WARN;
		Logcat.d(logLevel, "開始します.");

		// 設定値取得
		try {
			mFileSort = SetImageActivity.getFileSort(sharedPreferences);
			mZoomType = SetImageActivity.getZoomType(sharedPreferences);
			mViewPoint = SetImageText.getViewPt(sharedPreferences);
			mScaleMode = SetImageActivity.getIniScale(sharedPreferences);
			mEffect = SetImageActivity.getEffect(sharedPreferences);

			mScroll = DEF.calcScroll(SetImageTextDetailActivity.getScroll(sharedPreferences));
			mClickArea = DEF.calcClickAreaPix(SetImageTextDetailActivity.getClickArea(sharedPreferences), mSDensity);
			mPageRange = DEF.calcPageRangePix(SetImageTextDetailActivity.getPageRange(sharedPreferences), mSDensity);
			mMoveRange = DEF.calcTapRangePix(SetImageTextDetailActivity.getTapRange(sharedPreferences), mSDensity);
			mLongTapZoom = DEF.calcMSec200(SetImageDetailActivity.getLongTap(sharedPreferences));
			mWAdjust = DEF.calcWAdjust(SetImageDetailActivity.getWAdjust(sharedPreferences));
			mWidthScale = DEF.calcWScaling(SetImageDetailActivity.getWScaling(sharedPreferences));
			mImgScale = DEF.calcScaling(SetImageDetailActivity.getScaling(sharedPreferences));
			Logcat.d(logLevel, "mWidthScale=" + mWidthScale + ", mImgScale=" + mImgScale);

			mEffectTime = DEF.calcEffectTime(SetImageTextDetailActivity.getEffectTime(sharedPreferences));
			mAutoPlayTerm = DEF.calcAutoPlay(SetImageDetailActivity.getAutoPlay(sharedPreferences));
			mPageSelect = SetImageText.getPageSelect(sharedPreferences);

			if (SetImageActivity.getCenterMargin(sharedPreferences)) {
				mCenter = SetImageTextDetailActivity.getCenter(sharedPreferences);
			}
			else {
				mCenter = 0;
			}
			if (SetImageActivity.getCenterShadow(sharedPreferences)) {
				mShadow = SetImageTextDetailActivity.getGradation(sharedPreferences);
			}
			else {
				mShadow = 0;
			}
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

			mVolScrl = DEF.calcScrlSpeedPix(SetImageTextDetailActivity.getVolScrl(sharedPreferences), mSDensity);
			mScrlDiag = DEF.calcScrlSpeedPix(SetImageDetailActivity.getScrollDiag(sharedPreferences), mSDensity);
			mScrlWay = SetImageActivity.getScrlWay(sharedPreferences);
			mTapScrl = SetImageText.getTapScrl(sharedPreferences);
			mFlickPage = SetImageText.getFlickPage(sharedPreferences);

			mMgnCut = SetImageActivity.getMgnCut(sharedPreferences);
			mMgnCutColor = SetImageActivity.getMgnCutColor(sharedPreferences);

			mMgnBlkMsk = SetMarginCutActivity.getMargingBlackMask(sharedPreferences);
			mMarginLevel = SetMarginCutActivity.getMarginLevel(sharedPreferences);
			mMarginSpace = SetMarginCutActivity.getMarginSpace(sharedPreferences);
			mMarginRange = SetMarginCutActivity.getMarginRange(sharedPreferences);
			mMarginStart = SetMarginCutActivity.getMarginStart(sharedPreferences);
			mMarginLimit = SetMarginCutActivity.getMarginLimit(sharedPreferences);
			mMarginAspectMask = SetMarginCutActivity.getMarginAspectMask(sharedPreferences);
			mMarginForceIgnoreAspect = SetMarginCutActivity.getMarginForceIgnoreAspect(sharedPreferences);

			mDisplayPosition = SetImageActivity.getDisplayPosition(sharedPreferences);
			mBright = SetImageActivity.getBright(sharedPreferences);
			mGamma = SetImageActivity.getGamma(sharedPreferences);
			mBkLight = SetImageActivity.getBkLight(sharedPreferences);
			mContrast = SetImageActivity.getContrast(sharedPreferences);
			mHue = SetImageActivity.getHue(sharedPreferences);
			mSaturation = SetImageActivity.getSaturation(sharedPreferences);
			mKelvin = SetImageActivity.getKelvin(sharedPreferences);
			mCheckRgbLevel = SetImageActivity.getCheckRgbLevel(sharedPreferences);
			mRedLevel = SetImageActivity.getRedLevel(sharedPreferences);
			mGreenLevel = SetImageActivity.getGreenLevel(sharedPreferences);
			mBlueLevel = SetImageActivity.getBlueLevel(sharedPreferences);
			mSharpen = SetImageActivity.getSharpen(sharedPreferences);
			mInvert = SetImageActivity.getInvert(sharedPreferences);
			mGray = SetImageActivity.getGray(sharedPreferences);
			mColoring = SetImageActivity.getColoring(sharedPreferences);
			mMoire = SetImageActivity.getMoire(sharedPreferences);
			mTopSingle = SetImageActivity.getTopSingle(sharedPreferences);
			// ※既存の値が読み込めないので戻した
//			mPinchScale = loadPinchScale(sharedPreferences);
			mPinchScale = SetImageActivity.getPinScale(sharedPreferences);
			mPinchScaleSel = mPinchScale;

			mScrlRngW = DEF.calcScrlRange(SetImageDetailActivity.getScrlRngW(sharedPreferences));
			mScrlRngH = DEF.calcScrlRange(SetImageDetailActivity.getScrlRngH(sharedPreferences));

			// バックライト設定
			if (mBkLight <= 10) {
				// バックライト変更
				WindowManager.LayoutParams lp = getWindow().getAttributes();
				lp.screenBrightness = (float)mBkLight / 10;
				getWindow().setAttributes(lp);
			}

			// 処理スレッド数
			mMaxThread = SetImageDetailActivity.getMaxThread(sharedPreferences);
			if (mMaxThread == 0) {
				mMaxThread = Runtime.getRuntime().availableProcessors();
				if (mMaxThread > 7) {
					// ひとつ落とす
					mMaxThread = 7;
				}
				else if (mMaxThread <= 0) {
					mMaxThread = 1;
				}
			}

			mLoupeSize = SetImageDetailActivity.getLoupeSize(sharedPreferences);

			mNoiseScrl = DEF.calcScrlSpeedPix(SetNoiseActivity.getNoiseScrl(sharedPreferences), mSDensity);
			mNoiseUnder = DEF.calcNoiseLevel(SetNoiseActivity.getNoiseUnder(sharedPreferences));
			mNoiseOver = DEF.calcNoiseLevel(SetNoiseActivity.getNoiseOver(sharedPreferences));
			mNoiseLevel = SetNoiseActivity.getNoiseLevel(sharedPreferences);
			mNoiseDec = SetNoiseActivity.getNoiseDec(sharedPreferences);
			mNoiseSwitch.setConfig(mNoiseUnder, mNoiseOver, mNoiseDec);

			mMgnColor = SetImageTextColorActivity.getMgnColor(sharedPreferences);
			mCenColor = SetImageTextColorActivity.getCntColor(sharedPreferences);
			// mTopColor = 0x60000000 |
			// ((mMgnColor & 0x00010000) != 0 ? 0x00700000 : 0) |
			// ((mMgnColor & 0x00000100) != 0 ? 0x00007000 : 0) |
			// ((mMgnColor & 0x00000001) != 0 ? 0x00000070 : 0);
			mTopColor1 = SetImageTextColorActivity.getGuiColor(sharedPreferences);
			mTopColor2 = 0x40000000 | (mTopColor1 & 0x00FFFFFF);

			mNotice = SetImageActivity.getNotice(sharedPreferences);
			mForceNotice = SetCommonActivity.getForceHideStatusBar(sharedPreferences);
			mNoSleep = SetImageActivity.getNoSleep(sharedPreferences);
			mChgPage = SetImageText.getChgPage(sharedPreferences);
			mChgFlick = SetImageText.getChgFlick(sharedPreferences);
			mLastMsg = SetImageText.getLastPage(sharedPreferences);
			mSavePage = SetImageText.getSavePage(sharedPreferences);
			mFitDual = SetImageActivity.getFitDual(sharedPreferences);
			mZoomOff = SetImageActivity.getZoomOff(sharedPreferences);
			mCMargin = SetImageActivity.getCenterMargin(sharedPreferences);
			mCShadow = SetImageActivity.getCenterShadow(sharedPreferences);
			mNoExpand = SetImageActivity.getNoExpand(sharedPreferences);
			mVibFlag = SetImageText.getVibFlag(sharedPreferences);
			mMomentMode = SetImageTextDetailActivity.getMomentMode(sharedPreferences);
			mFlickEdge = SetImageText.getFlickEdge(sharedPreferences);

			mPrevRev = SetImageText.getPrevRev(sharedPreferences); // ページ戻り時の左右位置反転
			mPageWay = SetImageActivity.getPageWay(sharedPreferences); // ページ方向(右表紙/左表紙)
			mDispMode = SetImageActivity.getInitView(sharedPreferences); // 表示モード(NORMAL/DUAL/HALF/縦横で切替)
			mAlgoMode = SetImageActivity.getAlgoMode(sharedPreferences); // 補間モード
			mDelShare = SetImageActivity.getDelShare(sharedPreferences); // 共有ファイルの削除
			mViewRota = SetImageActivity.getViewRota(sharedPreferences);
			DEF.setRotation(this, mViewRota);
			if (mViewRota == DEF.ROTATE_PSELAND) {
				// 疑似横画面
				mPseLand = true;
			}
			else {
				mPseLand = false;
			}

			mRevtRota = SetCommonActivity.getReverseRotate(sharedPreferences);
			mVolKeyMode = SetImageText.getVolKey(sharedPreferences); // 音量キー操作
			mTapPattern = SetImageText.getTapPattern(sharedPreferences); // タップパターン
			mTapRate = SetImageText.getTapRate(sharedPreferences); // タップの比率
			mChgPageKey = SetImageText.getChgPageKey(sharedPreferences); // 左右キー操作入れ替え

			mPnumDisp = SetImageActivity.getPnumDisp(sharedPreferences); // ページ表示有無
			mPnumFormat = SetImageActivity.getPnumFormat(sharedPreferences); // ページ表示書式
			mPnumPos = SetImageActivity.getPnumPos(sharedPreferences); // ページ表示位置
			mPnumSize = DEF.calcPnumSizePix(SetImageActivity.getPnumSize(sharedPreferences), mSDensity); // ページ表示サイズ
			mPnumColor = SetImageActivity.getPnumColor(sharedPreferences); // ページ表示色

			mTimeDisp = SetImageActivity.getTimeDisp(sharedPreferences); // 時刻と充電表示有無
			mTimeFormat = SetImageActivity.getTimeFormat(sharedPreferences); // 時刻と充電表示書式
			mTimePos = SetImageActivity.getTimePos(sharedPreferences); // 時刻と充電表示位置
			mTimeSize = DEF.calcPnumSizePix(SetImageActivity.getTimeSize(sharedPreferences), mSDensity); // 時刻と充電表示サイズ
			mTimeColor = SetImageActivity.getTimeColor(sharedPreferences); // 時刻と充電表示色

			if (mGuideView != null) {
				// 時刻＆バッテリー表示の情報をガイドに設定
				mGuideView.setTimeFormat(mTimeDisp, mTimeFormat, mTimePos, mTimeSize, mTimeColor);
			}
			mConfirmBack = SetImageText.getConfirmBack(sharedPreferences); // 戻るキーで確認メッセージ
			// mResumeOpen = false;
			mReturnListView = SetImageText.getReturnListView(sharedPreferences); // 画面が裏に入った場合にリスト一覧へ戻る

			mHidden = SetCommonActivity.getHiddenFile(sharedPreferences);

			mMemSize = DEF.calcMemSize(SetCacheActivity.getMemSize(sharedPreferences));
			mMemNext = DEF.calcMemPage(SetCacheActivity.getMemNext(sharedPreferences));
			mMemPrev = DEF.calcMemPage(SetCacheActivity.getMemPrev(sharedPreferences));
			mMemCache = SetCacheActivity.getMemCache(sharedPreferences);

			mScrlNext = SetImageActivity.getScrlNext(sharedPreferences); // スクロールで次のページへ移動
			mViewNext = SetImageActivity.getViewNext(sharedPreferences); // 次のページを表示
			mNextFilter = SetImageActivity.getNextFilter(sharedPreferences); // 次のページのエフェクト表示

			mRotateBtn = DEF.RotateBtnList[SetCommonActivity.getRotateBtn(sharedPreferences)];

			// アクセス状態表示
			mAccessLamp = SetImageDetailActivity.getAccessLamp(sharedPreferences);
			mFloatingIconSize = FloatingIconDialog.getSize(sharedPreferences);
			mFloatingIconHorizontal = FloatingIconDialog.getHorizontal(sharedPreferences);
			mFloatingIconVertical = FloatingIconDialog.getVertical(sharedPreferences);
			mFloatingIconTransparency = FloatingIconDialog.getTransparency(sharedPreferences);
			mFloatingIconDirectionMode = FloatingIconDialog.getDirectionMode(sharedPreferences);
			mFloatingIconEnable = FloatingIconDialog.getEnable(sharedPreferences);
			mFloatingIconBarGrip = FloatingIconDialog.getBarGrip(sharedPreferences);
			mFloatingIconWrap = FloatingIconDialog.getWrap(sharedPreferences);
			mFloatingIconWrapDirection = FloatingIconDialog.getWrapDirection(sharedPreferences);
			mFloatingIconToolChip = FloatingIconDialog.getToolChip(sharedPreferences);
			mBackgroundPause = SetImageActivity.getBackgroundPause(sharedPreferences);
			mAnimationEnable = SetImageActivity.getAnimationEnable(sharedPreferences);
			mAnimationScan = SetImageActivity.getAnimationScan(sharedPreferences);
			mArchiveAnimationEnable = SetImageActivity.getArchiveAnimationEnable(sharedPreferences);
			mAnimationForce = SetImageActivity.getAnimationForce(sharedPreferences);
			mScrollMode = SetImageActivity.getScrollMode(sharedPreferences);
			mInertiaScroll = SetImageActivity.getInertiaScroll(sharedPreferences);
			mDisablePageButton = SetImageActivity.getDisablePageButton(sharedPreferences);
			mReduced = SetImageActivity.getReduced(sharedPreferences);
			mBuffSize = SetImageDetailActivity.getBuffSize(sharedPreferences);
			mEnableContentsFile = SetImageActivity.getEnableContentsFile(sharedPreferences);
			mProgressbarMode = SetFileListActivity.getProgressBarMode(sharedPreferences);
			mSkipZiplib = SetFileListActivity.getSkipZiplib(sharedPreferences);

			ImageManager.setSkipZiplib(mSkipZiplib);
			mSetUnRarlib = SetFileListActivity.getSetUnRarlib(sharedPreferences);
			ImageManager.setSetUnRarlib(mSetUnRarlib);
			mMakeZoomSameAsPinch = SetImageActivity.getMakeZoomSameAsPinch(sharedPreferences);
			mAdjustZoomSameAsPinch = SetImageActivity.getAdjustZoomSameAsPinch(sharedPreferences);

			// 上部メニューの設定を読み込み
			loadTopMenuState();
			if (mGuideView != null) {
				// 上部メニューの文字列情報をガイドに設定
				mGuideView.setTopCommandStr(mCommandStr);
			}
			if (mScrlNext && mViewNext && mEffect == 3) {
				// スクロール関係の設定が揃ったらそのままの表示に変更する
				mDispMode = 0;
			}

			mEpubOrder = SetEpubActivity.getEpubOrder(sharedPreferences);
			mChgPageNext = SetImageActivity.getChgPageNext(sharedPreferences);
			LoadExtFilter(sharedPreferences, DEF.KEY_EXTERNALFILTERDATA);
			mStatusAreaRange = (int)(getResources().getDisplayMetrics().density * SetImageTextDetailActivity.getStatusArea(sharedPreferences));
			mNavigationAreaRange = (int)(getResources().getDisplayMetrics().density * SetImageTextDetailActivity.getNavigationArea(sharedPreferences));
			mCornerTouchLimitEnable = SetImageActivity.getCornerTouchLimitEnable(sharedPreferences);
			mCornerTouchHLimit = SetImageActivity.getCornerTouchHLimit(sharedPreferences);
			mImageDialogStartTime = SetImageActivity.getImageDialogStart(sharedPreferences);
			mDisplayScale = (SetImageActivity.getImageDialogDisplayScaleEnable(sharedPreferences)) ? SetImageActivity.getImageDialogDisplayScale(sharedPreferences) + 50 : 100;
		}
		catch (Exception e) {
			Logcat.e(logLevel, "error.");
		}
		return;
	}

	private void LoadExtFilter(SharedPreferences sharedPreferences, String keyfile) {
		jsonString = sharedPreferences.getString(keyfile, null);
		if (jsonString != null) {
			try {
				// JSONからクラスへの変換
				mExternalFilterData = gson.fromJson(jsonString, ExternalFilterData.class);
			}
			catch (Exception e) {
				e.printStackTrace();
				// 失敗したら初期化する
				initExternalFilterData();
			}
		}
		else {
			// 初期化する
			initExternalFilterData();
		}
	}

	private void initExternalFilterData() {
		// 初期値をセット
		mExternalFilterData = new ExternalFilterData();
		mExternalFilterData.mCheckExtFilter = false;
		mExternalFilterData.mRadioFilter = 0;
		mExternalFilterData.mFilterStage1 = 0;
		mExternalFilterData.mFilterStage2 = 0;
		mExternalFilterData.mFilterStage3 = 0;
		mExternalFilterData.mFilterStage4 = 0;
		mExternalFilterData.mRadius = DEF.RADIUS;
		mExternalFilterData.mSigma_spatial = DEF.SIGMA_SPARTIAL;
		mExternalFilterData.mSigma_range = DEF.SIGMA_RANGE;
		mExternalFilterData.mGuided_r = DEF.GUIDED_R;
		mExternalFilterData.mGuided_eps = DEF.GUIDED_EQS;
		mExternalFilterData.mAd_iterations = DEF.AD_ITERATIONS;
		mExternalFilterData.mAd_k = DEF.AD_K;
		mExternalFilterData.mAd_lambda = DEF.AD_LAMBDA;
		mExternalFilterData.mNlm_search_window = DEF.NLM_SEARCH_WINDOW;
		mExternalFilterData.mNlm_patch_size = DEF.NLM_PATCH_SIZE;
		mExternalFilterData.mNlm_h = DEF.NLM_H;
		mExternalFilterData.mWavelet_threshold = DEF.WAVELET_THRESHOLD;
		mExternalFilterData.mScurve_gain = DEF.SCURVE_GAIN;
		mExternalFilterData.mScurve_cutoff = DEF.SCURVE_CUTOFF;
		mExternalFilterData.mAdaptive_window_size = DEF.ADAPTIVE_WINDOW_SIZE;
		mExternalFilterData.mAdaptive_c = DEF.ADAPTIVE_C;
		// 初期バージョン(今後classの変更があった場合はバージョンを増やす)
		mExternalFilterData.mVersion = mFilterVersion;
	}

	// 拡大位置の座標補正 & 設定
	private void callZoomAreaDraw(float x, float y) {
		int logLevel = Logcat.LOG_LEVEL_WARN;
		Logcat.d(logLevel, "開始します.");

		// 2011/11/18 ルーペ機能
		mImageView.setZoomPos((int) x, (int) y);
		return;
	}

	private void startVibrate() {
		int logLevel = Logcat.LOG_LEVEL_WARN;
		Logcat.d(logLevel, "開始します.");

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
		int logLevel = Logcat.LOG_LEVEL_WARN;
		Logcat.d(logLevel, "開始します.");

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

	public void nextPage() {
		int logLevel = Logcat.LOG_LEVEL_WARN;
		Logcat.w(Logcat.LOG_LEVEL_WARN, "[DBG] op nextPage page=" + mCurrentPage + " effRate=" + mEffectRate + " loading=" + mBitmapLoading);
		Logcat.d(logLevel, "開始します.");

		// 次ページへ
		if ((mCurrentPage >= mImageMgr.length() - 1 && (!mCurrentPageHalf || (mCurrentPageHalf && mHalfPos == HALFPOS_2ND))) || (mCurrentPage >= mImageMgr.length() - 2 && mCurrentPageDual)) {
			// 分割表示中は最終ページの2ページ目なら次ページに遷移しない
			// 並べて表示中以外は最終ページなら次ページに遷移しない
			// 並べて表示中は最終ページ-1なら次ページに遷移しない

			// 最終ページ
			if (mAutoPlay) {
				// 自動再生中は停止
				setAutoPlay(false);
			}
			else if (mLastMsg == DEF.LASTMSG_DIALOG) {
				showCloseDialog(CloseDialog.LAYOUT_LAST);
			}
			else if (mLastMsg == DEF.LASTMSG_NEXT) {
				// 前のファイルを開き、続きから記録せず、現在頁保存
				finishActivity(CloseDialog.CLICK_NEXTTOP, false, true);
			}
			else {
				// 閉じる
				finishActivity(false);
			}
			return;
		}

		if (mCurrentPageHalf && mHalfPos != HALFPOS_2ND) {
			// 分割表示の2ページ目表示中
			mHalfPos = HALFPOS_2ND;
		}
		else {
			if (mCurrentPageDual) {
				// 2ページ表示のときは2ページ進む
				mCurrentPage += 2;
			}
			else {
				// 1ページ進む
				mCurrentPage++;
			}
			mHalfPos = HALFPOS_1ST;
		}
		mPageBack = false;
		startVibrate();
		if (mImageView.getPageLock()) {
			mPageSelecting = true;
		}
		setBitmapImage();

	}

	public void prevPage() {
		int logLevel = Logcat.LOG_LEVEL_WARN;
		Logcat.w(Logcat.LOG_LEVEL_WARN, "[DBG] op prevPage page=" + mCurrentPage + " effRate=" + mEffectRate + " loading=" + mBitmapLoading);
		Logcat.d(logLevel, "開始します.");

		// 前ページへ
		if (mCurrentPage <= 0 && (!mCurrentPageHalf || (mCurrentPageHalf && mHalfPos != HALFPOS_2ND))) {
			// 先頭ページかつ分割表示中かつ2ページ目でないなら前ページはない
			// 先頭ページかつ分割表示でないなら前ページはない

			// 先頭ページ
			if (mLastMsg == DEF.LASTMSG_DIALOG) {
				showCloseDialog(CloseDialog.LAYOUT_TOP);
			}
			else if (mLastMsg == DEF.LASTMSG_NEXT) {
				// 前のファイルを開き、続きから記録せず、現在頁保存
				finishActivity(CloseDialog.CLICK_PREVLAST, false, true);
			}
			else {
				// 閉じる
				finishActivity(false);
			}
			return;
		}
		if (mCurrentPageHalf && mHalfPos == HALFPOS_2ND) {
			// 分割表示の2ページ目表示中
			mHalfPos = HALFPOS_1ST;
		}
		else {
			// 1ページ戻る
			if (isDualView()) {
				mCurrentPage -= 2;
			}
			else {
				mCurrentPage--;
			}
			mHalfPos = HALFPOS_2ND;
		}
		mPageBack = true;
		startVibrate();
		if (mImageView.getPageLock()) {
			mPageSelecting = true;
		}
		setBitmapImage();
	}

	// 1ページずらし
	private void shiftPage(int way) {
		int logLevel = Logcat.LOG_LEVEL_WARN;
		Logcat.d(logLevel, "開始します.");

		if (isDualView()) {
			// 見開きモードの時だけ
			way = (mChgPageNext && mPageWay != DEF.PAGEWAY_RIGHT) ? -way : way;
			if (way < 0) {
				// 1ページ前へ
				if (mCurrentPage > 0) {
					startVibrate();
					mCurrentPage--;
					mPageBack = true;
					setBitmapImage();
				}
			}
			else if (way > 0) {
				// 1ページ次へ
				if (mCurrentPage < mImageMgr.length() - 1) {
					startVibrate();
					mCurrentPage++;
					mPageBack = false;
					setBitmapImage();
				}
			}
		}
	}

	// 現在見開き表示中かを返す
	private boolean isDualView() {
		int logLevel = Logcat.LOG_LEVEL_WARN;
		Logcat.d(logLevel, "開始します.");

		if (mDispMode == DEF.DISPMODE_IM_DUAL) {
			return true;
		}
		else if (mDispMode == DEF.DISPMODE_IM_EXCHANGE) {
			if (mViewRota == DEF.ROTATE_PSELAND) {
				return true;
			}
			else {
				if (!DEF.checkPortrait(mViewWidth, mViewHeight)) {
					// /* getRequestedOrientation() != ActivityInfo.SCREEN_ORIENTATION_PORTRAIT */
					return true;
				}
			}
		}
		return false;
	}

	// 現在単ページ表示中かを返す
	private boolean isHalfView() {
		int logLevel = Logcat.LOG_LEVEL_WARN;
		Logcat.d(logLevel, "開始します.");

		if (mDispMode == DEF.DISPMODE_IM_HALF) {
			return true;
		}
		else if (mDispMode == DEF.DISPMODE_IM_EXCHANGE) {
			if (mViewRota != DEF.ROTATE_PSELAND) {
				if (DEF.checkPortrait(mViewWidth, mViewHeight)) {
					/* getRequestedOrientation() == ActivityInfo.SCREEN_ORIENTATION_PORTRAIT */
					return true;
				}
			}
		}
		return false;
	}

	// ズーム可能かどうかを返す
	boolean isZoomCheck() {
		if (DEF.checkPortrait(mViewWidth, mViewHeight)) {
			// 縦画面ならズーム可能
			return true;
		}
		// 横画面がズームで落ちる原因が原因が判明したので可能にする
		return true;
	}

	// 既読判定の最大ページ数から引き算する値を返す
	public static int isDualMode() {
		// nextPage()の終端判定は見開き表示中、最終ページの1つ手前(maxpage-2)で止まる仕様のため、
		// 表示モードによらず常に2を返す。単ページ表示では実際にはmaxpage-1まで進むため、
		// 2を引いても既読判定には影響しない。
		// (このメソッドは呼び出し時点の現在の表示モード(mDispMode、プロセス内で共有のstatic変数)を
		// 見て判定していたが、これはその書庫を実際に読んだ時のモードとは限らず、
		// 見開きで最後まで読んだ書庫が既読率99%のまま表示され続ける不具合があった)
		return 2;
	}

	private void startScroll(int move) {
		int logLevel = Logcat.LOG_LEVEL_WARN;
		Logcat.d(logLevel, "開始します. mListLoading=" + mListLoading + ", mBitmapLoading=" + mBitmapLoading + ", mScrolling=" + mScrolling);

		// ピンチズームの更新
		SetPinchScaleSetting();

		if (!mListLoading && !mBitmapLoading && !mScrolling) {
			if (!mImageView.setViewPosScroll(move)) {
				// スクロールする余地がなければ次ページ
				if (mScrlNext) {
					mImageView.scrollReset();
				}
				changePage(move);
			}
			else {
				// スクロール開始
				startViewTimer(DEF.HMSG_EVENT_SCROLL);
			}
		}
		else {
			// なぜかスクロールが完了していない場合にスクロールを再開させる
			if (!mImageView.checkScrollTime(mVolScrl)) {
				startViewTimer(DEF.HMSG_EVENT_SCROLL_NEXT);
			}
		}
	}

	// 長押しタイマー開始
	public boolean startLongTouchTimer(int longtouch_event) {
		int logLevel = Logcat.LOG_LEVEL_WARN;
		Logcat.d(logLevel, "開始します.");

		int longtaptime;
		if (longtouch_event == DEF.HMSG_EVENT_TOUCH_ZOOM || longtouch_event == DEF.HMSG_EVENT_LONG_TAP) {
			longtaptime = mLongTapZoom;
		}
		else {
			// 下部押下時のみIMMERSIVEがOFFでも長押しにする(先頭・末尾の誤爆対策)
			if (longtouch_event == DEF.HMSG_EVENT_TOUCH_BOTTOM) {
				longtaptime = LONGTAP_TIMER_BTM;
			}
			else if (longtouch_event == DEF.HMSG_EVENT_TOUCH_ZOOM_OFF) {
				longtaptime = LONGTAP_TIMER_OFF;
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
//		Logcat.d(logLevel, "msg=" + longtouch_event + ", count=" + mLongTouchCount);
		return true;
	}

	// 起動時のプログレスダイアログ表示
	public boolean startDialogTimer(int time) {
		int logLevel = Logcat.LOG_LEVEL_WARN;
		Logcat.d(logLevel, "開始します.");

		mReadTimerMsg = mHandler.obtainMessage(DEF.HMSG_EVENT_READTIMER);
		long NextTime = SystemClock.uptimeMillis() + time;

		mHandler.sendMessageAtTime(mReadTimerMsg, NextTime);
		return (true);
	}

	// ページめくり効果のタイマーの世代。めくりのたびに増やし、古いタイマーのメッセージは無視する
	// (連続めくりで効果のタイマーが重なって動き、古い方の終了で背景が消えるのを防ぐ)
	private int mEffectGen = 0;

	// タイマー開始
	public void startViewTimer(int event) {
		int logLevel = Logcat.LOG_LEVEL_WARN;
		Logcat.v(logLevel, "開始します. event=" + event);

		Message msg = mHandler.obtainMessage(event);
		long NextTime = SystemClock.uptimeMillis();

		if (event == DEF.HMSG_EVENT_EFFECT) {
			msg.arg1 = ++mEffectGen;
		}
		else if (event == DEF.HMSG_EVENT_EFFECT_NEXT) {
			msg.arg1 = mEffectGen;
		}

		if (event == DEF.HMSG_EVENT_EFFECT) {
			// エフェクト開始
			if (mEffectTime > 0) {
				Logcat.w(Logcat.LOG_LEVEL_WARN, "エフェクト開始. mEffectTime=" + mEffectTime + ", mBitmapLoading=" + mBitmapLoading);
				mEffectRate = 0.99f * (mPageBack ? -1 : 1) * (mPageWay != DEF.PAGEWAY_LEFT ? 1 : -1);
				mEffectStart = NextTime;
				// mImageView.setEffectRate(mEffectRate);
				NextTime += DEF.INTERVAL_EFFECT;
			}
			else {
				mImageView.setEffectRate(0.0f);
				return;
			}
		}
		else if (event == DEF.HMSG_EVENT_EFFECT_NEXT) {
			// エフェクト進行
			NextTime += DEF.INTERVAL_EFFECT_NEXT;
		}
		else if (event == DEF.HMSG_EVENT_SCROLL) {
			Logcat.v(logLevel, "HMSG_EVENT_SCROLL.");
			// スクロール開始
			if (mImageView.checkScrollWait()) {
				// 斜め方向の場合
				if (!mImageView.moveToNextPoint(mScrlDiag)) {
					return;
				}
			}
			else {
				if (!mImageView.moveToNextPoint(mVolScrl)) {
					return;
				}
			}
			NextTime += DEF.INTERVAL_SCROLL;
			mScrolling = true;
		}
		else if (event == DEF.HMSG_EVENT_SCROLL_NEXT) {
			Logcat.v(logLevel, "HMSG_EVENT_SCROLL_NEXT.");
			// スクロール進行
			NextTime += DEF.INTERVAL_SCROLL_NEXT;
		}
		else if (event == DEF.HMSG_EVENT_AUTOPLAY) {
			// 自動再生
			if (!mAutoPlay) {
				return;
			}
			NextTime += mAutoPlayTerm;
		}
		else if (event == DEF.HMSG_EVENT_LOADING) {
			// ローディング表示開始
			NextTime += DEF.INTERVAL_LOADING;
		}
		else if (event == DEF.HMSG_EVENT_LOADING_NEXT) {
			// ローディング表示進行
			NextTime += DEF.INTERVAL_LOADING_NEXT;
		}
		else if (event == DEF.HMSG_EVENT_FLOATINGICON_RESET) {
			NextTime += DEF.INTERVAL_FLOATINGICON;
		}
		else if (event == DEF.HMSG_EVENT_BACKGROUND_CACHE) {
			NextTime += DEF.INTERVAL_BACKGROUND_CACHE;
		}
		else if (event == DEF.HMSG_EVENT_ZOOMVIEWOFF) {
			NextTime += DEF.INTERVAL_ZOOMVIEWOFF;
		}
		else {
			NextTime += DEF.INTERVAL_DEFAULT;
		}

		if (logLevel <= Logcat.LOG_LEVEL_VERBOSE) {
			String next_ms = (new SimpleDateFormat("HH:mm:ss.SSS", Locale.getDefault())).format(NextTime);
			Logcat.v(logLevel, "NextTime=" + next_ms);
		}

		if(!mHandler.sendMessageAtTime(msg, NextTime)) {
			Logcat.w(logLevel, "失敗しました. sendMessageAtTime(msg=" + msg + ", NextTime=" + NextTime +")");
		}
	}

	private void setAutoPlay(boolean mode) {
		int logLevel = Logcat.LOG_LEVEL_WARN;
		Logcat.d(logLevel, "開始します.");

		Window window = getWindow();
		if (mode) {
			// 画面をスリープしないように設定
			window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
		}
		else {
			// 画面をスリープするように戻す
			window.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
		}

		mAutoPlay = mode;
	}

	private void showCloseDialog(int layout) {
		int logLevel = Logcat.LOG_LEVEL_WARN;
		Logcat.d(logLevel, "開始します.");

		if (mCloseDialog != null) {
			return;
		}
		mCloseDialog = new CloseDialog(this, R.style.MyDialog);
		mCloseDialog.setTitleText(layout);
		mCloseDialog.setPrevNextMask(mPrevNextMask);
		mCloseDialog.setCloseListear(new CloseListenerInterface() {
			@Override
			public void onCloseSelect(int select, boolean resume, boolean mark) {
				//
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

	@Override
	public void onAddBookmark(String name) {
		int logLevel = Logcat.LOG_LEVEL_WARN;
		Logcat.d(logLevel, "開始します.");

		Logcat.d(logLevel, "mServer=" + mServer + ", mURI=" + mURI + ", mPath=" + mPath
				+ ", mFileName=" + mFileName + ", mImageName=" + mImageName + ", mCurrentPage=" + mCurrentPage);
		// ブックマーク追加
		long bookmarkDate = new Date().getTime();
		String bookmarkImage = mImageMgr.mFileList[mCurrentPage].name;
		boolean mBookmarkSyncSet = FileSelectActivity.getBookmarkSyncSet();
		int bookmarkType;
		if ((mFileName == null || mFileName.isEmpty()) && (mImageName != null && !mImageName.isEmpty())) {
			Logcat.d(logLevel, "画像ファイル指定.");
				// 画像ファイル直接指定
			bookmarkType = RecordItem.TYPE_IMAGEDIRECT;
		}
		else {
			Logcat.d(logLevel, "ディレクトリまたは圧縮ファイル.");
			// ディレクトリまたは圧縮ファイル
			bookmarkType = RecordItem.TYPE_IMAGE;
		}
		RecordList.add(RecordList.TYPE_BOOKMARK, bookmarkType, mServer, mPath, mFileName
				, bookmarkDate, bookmarkImage, mCurrentPage, name);

		// SMBサーバー上のファイルであれば、複数端末で共有できるよう栞をサーバーへも同期する
		if (mServer != DEF.INDEX_LOCAL && mBookmarkSyncSet) {
			String host = new ServerSelect(mSharedPreferences, this).getHost(mServer);
			RecordItem syncItem = new RecordItem();
			syncItem.setType(bookmarkType);
			syncItem.setServer(mServer);
			syncItem.setPath(mPath);
			syncItem.setFile(mFileName);
			syncItem.setDate(bookmarkDate);
			syncItem.setImage(bookmarkImage);
			syncItem.setPage(mCurrentPage);
			syncItem.setDispName(name);
			BookmarkSyncClient.pushUpsert(mActivity, syncItem, host, mSharedPreferences);
		}
	}

	private void finishActivity(boolean resume) {
		finishActivity(CloseDialog.CLICK_CLOSE, resume, true);
	}

	public void finishActivity(int select, boolean resume, boolean mark) {
		// イメージビューア終了のダイアログの表示を準備
		Handler mainHandler = new Handler(Looper.getMainLooper());
		Resources res = mActivity.getResources();
		mNoneProgressDialog = new CustomNoneProgressDialog(res.getString(R.string.ExitImageViewer), res.getString(R.string.ExitImageViewerEnding), mHandler);
		supportFragmentManager = mActivity.getSupportFragmentManager();
		mWaitHandler = new Handler(Looper.getMainLooper());
		final boolean[] isDialogShown = {false};
		// 30秒のタイムアウト管理用(開始時間を記録)
		final long startTime = System.currentTimeMillis();
		final long TIMEOUT_MS = 30000;
		// 500ms後にダイアログ表示を試みる処理
		Runnable showDialogRunnable = () -> {
			// すでに終了条件を満たしている場合やActivity破棄時は表示しない
			if (mActivity.isFinishing() || mActivity.isDestroyed() || mImageMgr.checkTerminate()) {
				return;
			}
			// 500ms経過しても終了していなければ表示
			if (!supportFragmentManager.isStateSaved()) {
				mNoneProgressDialog.show(supportFragmentManager, TAG);
				isDialogShown[0] = true;
			}
		};
		// 500ms後にダイアログ表示を予約
		mWaitHandler.postDelayed(showDialogRunnable, 500);
		mWaitRunnable = new Runnable() {
			@Override
			public void run() {
				// すでに実行済み又はActivityが終了している場合は処理しない
				if (isFinishing() || isDestroyed()) {
					return;
				}
				boolean isTimeout = (System.currentTimeMillis() - startTime) >= TIMEOUT_MS;
				// バックグラウンドでのキャッシュ読み込み停止
				// キャッシュ登録ループを即座に止める要求を出す
				mImageMgr.stopCacheRegistrationNow();
				// 短い上限時間だけ終了を待つ
				mImageMgr.awaitCacheThreadStop(300L);
        		if (mImageMgr.checkTerminate() || isTimeout || !mImageMgr.getRunningFlag()) {
					if (isTimeout) {
						Toast.makeText(mActivity, R.string.timeout, Toast.LENGTH_SHORT).show();
					}
					mWaitHandler.removeCallbacksAndMessages(null);
					// ダイアログが実際に表示されていた場合のみ閉じる処理を行う
					if (isDialogShown[0] && mNoneProgressDialog != null) {
						try {
							if (mNoneProgressDialog.isAdded()) {
								mNoneProgressDialog.dismissAllowingStateLoss();
							}
						}
						catch (Exception e) {
							e.printStackTrace();
						}
						mNoneProgressDialog = null;
					}
					// 条件を満たしたらfinishActivityMainを実行
					finishActivityMain(select, resume, mark);
				}
				else {
					// まだ終わっていなければ50ms後に再チェック
					mWaitHandler.postDelayed(this, 50);
				}
			}
		};
		mWaitHandler.post(mWaitRunnable);
	}
	public void finishActivityMain(int select, boolean resume, boolean mark) {
		int logLevel = Logcat.LOG_LEVEL_WARN;
		Logcat.d(logLevel, "開始します.");
		// 待機ループを完全に停止
		cleanupHandler();

		if (mPrevNextMask) {
			select = CloseDialog.CLICK_CLOSE;
			resume = false;
		}

		// 続きから読み込みの設定
		if (!resume) {
			removeLastFile();
		}

		if (mark && !mSavePage) {
			// しおりを保存する
			saveCurrentPage();
		} else if (!mark && mSavePage) {
			// しおりを起動時の状態に戻す
			restoreCurrentPage();
		}
		if (mark) {
			// 既読位置をサーバーへ反映する(mSavePage設定に関わらず、ファイルを閉じる時点の位置を同期する)
			pushReadPositionToServer();
		}

		// 履歴保存
		saveHistory();
		mFinishActivity = true;

		// 開いているファイルorディレクトリ
		String lastfile = null;
		String lastpath = null;
		if (mFileName == null || mFileName.isEmpty()) {
			// 圧縮ファイルオープン以外の時
			if (select == CloseDialog.CLICK_CLOSE && mImageName != null && !mImageName.isEmpty()) {
				// クローズかつイメージファイル直接オープンのとき
				if (mImageMgr.mFileList[mCurrentPage].name != null) {
					lastfile = mImageMgr.mFileList[mCurrentPage].name;
				}
				else {
					lastfile = mFileName;
				}
				lastpath = mPath;
				// 元のフォルダが指定されていれば特別に処理
				if (!mLastpath.equals("")) lastpath = mLastpath;
			}
			else {
				// ディレクトリオープンのとき
				if (mPath != null) {
					int plen = mPath.length();
					if (plen > 2) {
						int index = mPath.lastIndexOf('/', plen - 2);
						if (index >= 0) {
							// 先頭以外で/があれば切り出し
							lastfile = mPath.substring(index + 1);
							lastpath = mPath.substring(0, index + 1);
						}
					}
				}
			}
		}
		else {
			lastfile = mFileName;
			lastpath = mPath;
		}
		if (resume) {
			// ページが変わるとファイル名が更新されるので記録する
			Editor ed = mSharedPreferences.edit();
			ed.putString("LastFile", lastfile);
			ed.putString("LastImage", lastfile);
			ed.apply();
		}

		// 呼び出し元に通知
		Intent intent = new Intent();
		intent.putExtra("NextOpen", select);
		intent.putExtra("LastFile", lastfile);
		intent.putExtra("LastPath", lastpath);
		intent.putExtra("LastUri", lastpath);
		setResult(RESULT_OK, intent);

		mSourceImage[0] = null;
		mSourceImage[1] = null;
		if (mImageView != null) {
			mImageView.setImageBitmap(mSourceImage);
			mImageView.breakThread();
		}
		if (isFinishing() || isDestroyed()) {
			cleanupHandler();
			return;
		}
		try {
			// ZIPをオープンしていたら閉じる
			if (mImageMgr != null) {
				// 読み込み停止
				mImageMgr.setBreakTrigger();
				mImageMgr.setCacheSleep(true);
				// キャッシュ読込スレッド停止
				mImageMgr.closeFiles();
				if (mDelShare) {
					// 共有一時ファイルの削除
					mImageMgr.deleteShareCache();
				}
				// キャッシュをクリア
				mImageMgr.clearMemCache();
			}
		}
		catch (Exception e) {
			Logcat.w(Logcat.LOG_LEVEL_WARN, "終了時の ImageManager 解放中に例外が発生しました.", e);
		}
		finally {
			if (mBitmapLoading) {
				mTerminate = true;
				return;
			}
			else {
				// 即終了
				System.gc();
				cleanupHandler();
				finish();
			}
		}
	}

	private void cleanupHandler() {
		if (mWaitHandler != null && mWaitRunnable != null) {
			mWaitHandler.removeCallbacks(mWaitRunnable);
			mWaitHandler = null;
			mWaitRunnable = null;
		}
	}
	// 現在ページ情報を保存
	private void saveCurrentPage() {
		int logLevel = Logcat.LOG_LEVEL_WARN;
		Logcat.d(logLevel, "開始します.");

		if (mImageMgr != null) {
			SharedPreferences sp = PreferenceManager.getDefaultSharedPreferences(this);
			Editor ed = sp.edit();
			int savePage = mCurrentPage;
			int	maxpage = mImageMgr.length();
			Logcat.d(logLevel, "Url=" + mFilePath);

			if (maxpage > 0) {
				// ページ数が0でないときは保存する
				Logcat.d(logLevel, "page=" + savePage + ", maxpage=" + maxpage);
				Intent intent = getIntent();
				intent.putExtra("Page", savePage);

				ed.putInt(DEF.createUrl(mFilePath, mUser, mPass) + "#maxpage", maxpage);
				ed.putInt(DEF.createUrl(mFilePath, mUser, mPass), savePage);

				if (mTimestamp != 0L) {
					ed.putInt(DEF.createUrl(mFilePath, mUser, mPass) + "#date", (int) (mTimestamp / 1000));
				}
				ed.apply();
			} else {
				// ページ数が0の時は保存しない
			}
		}


	}

	// 既読位置をサーバーへ反映する(SMBサーバー上のアーカイブのみ対象、ベストエフォート)
	private void pushReadPositionToServer() {
		if (mImageMgr == null || mSyncHost == null) {
			return;
		}
		int maxpage = mImageMgr.length();
		if (maxpage <= 0) {
			return;
		}
		// 圏外で送れなかった分は、ReadPositionSyncClient側で保留され、次に通信できたときに送られる
		ReadPositionSyncClient.pushPosition(mSharedPreferences, mSyncHost, mSyncPath, mSyncFile, mCurrentPage, maxpage, -1, -1f);
	}

	// アクティビティ一時停止時に保存される
	private void SaveCurrentSetting() {
		mGrayBackup = mGray;
		mColoringBackup = mColoring;
		mInvertBackup = mInvert;
		mMoireBackup = mMoire;
		mSharpenBackup = mSharpen;
		mBrightBackup = mBright;
		mGammaBackup = mGamma;
		mContrastBackup = mContrast;
		mHueBackup = mHue;
		mSaturationBackup = mSaturation;
		mKelvinBackup = mKelvin;
		mCheckRgbLevelBackup = mCheckRgbLevel;
		mRedLevelBackup = mRedLevel;
		mGreenLevelBackup = mGreenLevel;
		mBlueLevelBackup = mBlueLevel;
		mRotateBackup = mRotate;
		mReverseOrderBackup = mReverseOrder;
		mChgPageBackup = mChgPage;
		mPageWayBackup = mPageWay;
		mScrlWayBackup = mScrlWay;
		mTopSingleBackup = mTopSingle;
		mBkLightBackup = mBkLight;
		mAlgoModeBackup = mAlgoMode;
		mDispModeBackup = mDispMode;
		mScaleModeBackup = mScaleMode;
		mMgnCutBackup = mMgnCut;
		mMgnCutColorBackup = mMgnCutColor;
		mPinchScaleBackup = mPinchScaleSel;
		mDisplayPositionBackup = mDisplayPosition;
		mScrollModeBackup = mScrollMode;
	}

	// 他アクティビティからの復帰通知時に元に戻す
	private void LoadCurrentSetting() {
		mGray = mGrayBackup;
		mColoring = mColoringBackup;
		mInvert = mInvertBackup;
		mMoire = mMoireBackup;
		mSharpen = mSharpenBackup;
		mBright = mBrightBackup;
		mGamma = mGammaBackup;
		mContrast = mContrastBackup;
		mHue = mHueBackup;
		mSaturation = mSaturationBackup;
		mKelvin = mKelvinBackup;
		mCheckRgbLevel = mCheckRgbLevelBackup;
		mRedLevel = mRedLevelBackup;
		mGreenLevel = mGreenLevelBackup;
		mBlueLevel = mBlueLevelBackup;
		mRotate = mRotateBackup;
		mReverseOrder = mReverseOrderBackup;
		mChgPage = mChgPageBackup;
		mPageWay = mPageWayBackup;
		mScrlWay = mScrlWayBackup;
		mTopSingle = mTopSingleBackup;
		mBkLight = mBkLightBackup;
		mAlgoMode = mAlgoModeBackup;
		mDispMode = mDispModeBackup;
		mScaleMode = mScaleModeBackup;
		mMgnCut = mMgnCutBackup;
		mMgnCutColor = mMgnCutColorBackup;
		mPinchScaleSel = mPinchScaleBackup;
		mDisplayPosition = mDisplayPositionBackup;
		mScrollMode = mScrollModeBackup;
	}

	// 起動時のページ情報に戻す
	private void restoreCurrentPage() {
		int logLevel = Logcat.LOG_LEVEL_WARN;
		Logcat.d(logLevel, "開始します.");

		if (mImageMgr != null && mImageMgr.length() > 0) {
			SharedPreferences sp = PreferenceManager.getDefaultSharedPreferences(this);
			Editor ed = sp.edit();
			if (mRestorePage == DEF.PAGENUMBER_UNREAD) {
				ed.remove(DEF.createUrl(mFilePath, mUser, mPass) + "#maxpage");
				ed.remove(DEF.createUrl(mFilePath, mUser, mPass));
				ed.remove(DEF.createUrl(mFilePath, mUser, mPass) + "#date");
			}
			else {
				ed.putInt(DEF.createUrl(mFilePath, mUser, mPass) + "#maxpage", mRestoreMaxPage);
				ed.putInt(DEF.createUrl(mFilePath, mUser, mPass), mRestorePage);

				if (mTimestamp != 0L) {
					ed.putInt(DEF.createUrl(mFilePath, mUser, mPass) + "#date", (int) (mTimestamp / 1000));
				}
			}

			if (mImageName != null && !mImageName.isEmpty()) {
				ed.putString("LastImage", mImageName);
			}
			ed.apply();
		}
	}

	private void saveLastFile() {
		int logLevel = Logcat.LOG_LEVEL_WARN;
		Logcat.d(logLevel, "開始します.");

		Editor ed = mSharedPreferences.edit();
		ed.putInt("LastServer", mServer);
		ed.putString("LastUri", mURI);
		ed.putString("LastPath", mPath);
		ed.putString("LastUser", mUser);
		ed.putString("LastPass", mPass);
		ed.putString("LastFile", mFileName);
		ed.putString("LastImage", mImageName);
		ed.putInt("LastOpen", DEF.LASTOPEN_IMAGE);
		ed.apply();
	}

	private void removeLastFile() {
		int logLevel = Logcat.LOG_LEVEL_WARN;
		Logcat.d(logLevel, "開始します.");

		Editor ed = mSharedPreferences.edit();
		ed.putInt("LastOpen", DEF.LASTOPEN_NONE);
		ed.apply();
	}

	private void saveHistory() {
		int logLevel = Logcat.LOG_LEVEL_WARN;
		Logcat.d(logLevel, "開始します.");

		Logcat.d(logLevel, "mServer=" + mServer + ", mURI=" + mURI + ", mPath=" + mPath
				+ ", mFileName=" + mFileName + ", mImageName=" + mImageName + ", mCurrentPage=" + mCurrentPage);
		// 履歴追加
		if (!mReadBreak && mImageMgr != null && mImageMgr.length() > 0 && !mPrevNextMask
				&& !NoHistoryFolders.isExcluded(mSharedPreferences, new ServerSelect(mSharedPreferences, mActivity).getHost(mServer), mPath, mFileName)) {
			if ((mFileName == null || mFileName.isEmpty()) && (mImageName != null && !mImageName.isEmpty())) {
				Logcat.d(logLevel, "画像ファイル指定.");
				// 画像ファイル直接指定
				RecordList.add(RecordList.TYPE_HISTORY, RecordItem.TYPE_IMAGEDIRECT
						, mServer, mPath, mFileName, new Date().getTime()
						, mImageMgr.mFileList[mCurrentPage].name, mCurrentPage, null);
			}
			else {
				Logcat.d(logLevel, "ディレクトリまたは圧縮ファイル.");
				// ディレクトリまたは圧縮ファイル
				long historyDate = new Date().getTime();
				RecordList.add(RecordList.TYPE_HISTORY, RecordItem.TYPE_IMAGE
						, mServer, mPath, mFileName, historyDate
						, mImageMgr.mFileList[mCurrentPage].name, mCurrentPage, null);

				// SMBサーバー上のファイルであれば、複数端末で共有できるよう履歴もサーバーへ同期する
				boolean mHistorySyncSet = FileSelectActivity.getHistorySyncSet();
				if (mServer != DEF.INDEX_LOCAL && mHistorySyncSet) {
					String host = new ServerSelect(mSharedPreferences, mActivity).getHost(mServer);
					RecordItem syncItem = new RecordItem();
					syncItem.setType(RecordItem.TYPE_IMAGE);
					syncItem.setServer(mServer);
					syncItem.setPath(mPath);
					syncItem.setFile(mFileName);
					syncItem.setDate(historyDate);
					syncItem.setImage(mImageMgr.mFileList[mCurrentPage].name);
					syncItem.setChapter(-1);
					syncItem.setPageRate(-1f);
					syncItem.setPage(mCurrentPage);
					syncItem.setDispName(null);
					HistorySyncClient.pushUpsert(mActivity, syncItem, host, mSharedPreferences);
				}
			}
		}
	}

	// プロファイルの保存
	private void SaveProfile(int index) {
		Editor ed = mSharedPreferences.edit();
		switch (index) {
			case 0:
				ed.putString(DEF.KEY_PROFILE_WORD_01, mProfileWord[0]);
				ed.putBoolean(DEF.KEY_PROFILE_GRAY_01, mGray);
				ed.putBoolean(DEF.KEY_PROFILE_COLORING_01, mColoring);
				ed.putBoolean(DEF.KEY_PROFILE_INVERT_01, mInvert);
				ed.putBoolean(DEF.KEY_PROFILE_MOIRE_01, mMoire);
				ed.putInt(DEF.KEY_PROFILE_SHARPEN_01, mSharpen);
				ed.putInt(DEF.KEY_PROFILE_BRIGHT_01, mBright);
				ed.putInt(DEF.KEY_PROFILE_GAMMA_01, mGamma);
				ed.putInt(DEF.KEY_PROFILE_CONTRAST_01, mContrast);
				ed.putInt(DEF.KEY_PROFILE_HUE_01, mHue);
				ed.putInt(DEF.KEY_PROFILE_SATURATION_01, mSaturation);
				ed.putInt(DEF.KEY_PROFILE_ROTATE_01, mRotate);
				ed.putBoolean(DEF.KEY_PROFILE_REVERSE_01, mReverseOrder);
				ed.putBoolean(DEF.KEY_PROFILE_CHGPAGE_01, mChgPage);
				ed.putInt(DEF.KEY_PROFILE_PAGEWAY_01, mPageWay);
				ed.putInt(DEF.KEY_PROFILE_SCRLWAY_01, mScrlWay);
				ed.putBoolean(DEF.KEY_PROFILE_TOPSINGLE_01, mTopSingle);
				ed.putInt(DEF.KEY_PROFILE_BKLIGHT_01, mBkLight);
				ed.putInt(DEF.KEY_PROFILE_ALGOMODE_01, mAlgoMode);
				ed.putInt(DEF.KEY_PROFILE_DISPMODE_01, mDispMode);
				ed.putInt(DEF.KEY_PROFILE_SCALEMODE_01, mScaleMode);
				ed.putInt(DEF.KEY_PROFILE_MGNCUT_01, mMgnCut);
				ed.putInt(DEF.KEY_PROFILE_MGNCUTCOLOR_01, mMgnCutColor);
				ed.putInt(DEF.KEY_PROFILE_PINCHSCALE_01, mPinchScale);
				ed.putInt(DEF.KEY_PROFILE_DISPLAYPOSITION_01, mDisplayPosition);
				ed.putInt(DEF.KEY_PROFILE_SCROLLMODE_01, mScrollMode);
				ed.putInt(DEF.KEY_PROFILE_KELVIN_01, mKelvin);
				ed.putBoolean(DEF.KEY_PROFILE_CHKRGBLEVEL_01, mCheckRgbLevel);
				ed.putInt(DEF.KEY_PROFILE_REDLEVEL_01, mRedLevel);
				ed.putInt(DEF.KEY_PROFILE_GREENLEVEL_01, mGreenLevel);
				ed.putInt(DEF.KEY_PROFILE_BLUELEVEL_01, mBlueLevel);
				jsonString = gson.toJson(mExternalFilterData);
				ed.putString(DEF.KEY_PROFILE_EXTFILTER_01, jsonString);
				break;
			case 1:
				ed.putString(DEF.KEY_PROFILE_WORD_02, mProfileWord[1]);
				ed.putBoolean(DEF.KEY_PROFILE_GRAY_02, mGray);
				ed.putBoolean(DEF.KEY_PROFILE_COLORING_02, mColoring);
				ed.putBoolean(DEF.KEY_PROFILE_INVERT_02, mInvert);
				ed.putBoolean(DEF.KEY_PROFILE_MOIRE_02, mMoire);
				ed.putInt(DEF.KEY_PROFILE_SHARPEN_02, mSharpen);
				ed.putInt(DEF.KEY_PROFILE_BRIGHT_02, mBright);
				ed.putInt(DEF.KEY_PROFILE_GAMMA_02, mGamma);
				ed.putInt(DEF.KEY_PROFILE_CONTRAST_02, mContrast);
				ed.putInt(DEF.KEY_PROFILE_HUE_02, mHue);
				ed.putInt(DEF.KEY_PROFILE_SATURATION_02, mSaturation);
				ed.putInt(DEF.KEY_PROFILE_ROTATE_02, mRotate);
				ed.putBoolean(DEF.KEY_PROFILE_REVERSE_02, mReverseOrder);
				ed.putBoolean(DEF.KEY_PROFILE_CHGPAGE_02, mChgPage);
				ed.putInt(DEF.KEY_PROFILE_PAGEWAY_02, mPageWay);
				ed.putInt(DEF.KEY_PROFILE_SCRLWAY_02, mScrlWay);
				ed.putBoolean(DEF.KEY_PROFILE_TOPSINGLE_02, mTopSingle);
				ed.putInt(DEF.KEY_PROFILE_BKLIGHT_02, mBkLight);
				ed.putInt(DEF.KEY_PROFILE_ALGOMODE_02, mAlgoMode);
				ed.putInt(DEF.KEY_PROFILE_DISPMODE_02, mDispMode);
				ed.putInt(DEF.KEY_PROFILE_SCALEMODE_02, mScaleMode);
				ed.putInt(DEF.KEY_PROFILE_MGNCUT_02, mMgnCut);
				ed.putInt(DEF.KEY_PROFILE_MGNCUTCOLOR_02, mMgnCutColor);
				ed.putInt(DEF.KEY_PROFILE_PINCHSCALE_02, mPinchScale);
				ed.putInt(DEF.KEY_PROFILE_DISPLAYPOSITION_02, mDisplayPosition);
				ed.putInt(DEF.KEY_PROFILE_SCROLLMODE_02, mScrollMode);
				ed.putInt(DEF.KEY_PROFILE_KELVIN_02, mKelvin);
				ed.putBoolean(DEF.KEY_PROFILE_CHKRGBLEVEL_02, mCheckRgbLevel);
				ed.putInt(DEF.KEY_PROFILE_REDLEVEL_02, mRedLevel);
				ed.putInt(DEF.KEY_PROFILE_GREENLEVEL_02, mGreenLevel);
				ed.putInt(DEF.KEY_PROFILE_BLUELEVEL_02, mBlueLevel);
				jsonString = gson.toJson(mExternalFilterData);
				ed.putString(DEF.KEY_PROFILE_EXTFILTER_02, jsonString);
				break;
			case 2:
				ed.putString(DEF.KEY_PROFILE_WORD_03, mProfileWord[2]);
				ed.putBoolean(DEF.KEY_PROFILE_GRAY_03, mGray);
				ed.putBoolean(DEF.KEY_PROFILE_COLORING_03, mColoring);
				ed.putBoolean(DEF.KEY_PROFILE_INVERT_03, mInvert);
				ed.putBoolean(DEF.KEY_PROFILE_MOIRE_03, mMoire);
				ed.putInt(DEF.KEY_PROFILE_SHARPEN_03, mSharpen);
				ed.putInt(DEF.KEY_PROFILE_BRIGHT_03, mBright);
				ed.putInt(DEF.KEY_PROFILE_GAMMA_03, mGamma);
				ed.putInt(DEF.KEY_PROFILE_CONTRAST_03, mContrast);
				ed.putInt(DEF.KEY_PROFILE_HUE_03, mHue);
				ed.putInt(DEF.KEY_PROFILE_SATURATION_03, mSaturation);
				ed.putInt(DEF.KEY_PROFILE_ROTATE_03, mRotate);
				ed.putBoolean(DEF.KEY_PROFILE_REVERSE_03, mReverseOrder);
				ed.putBoolean(DEF.KEY_PROFILE_CHGPAGE_03, mChgPage);
				ed.putInt(DEF.KEY_PROFILE_PAGEWAY_03, mPageWay);
				ed.putInt(DEF.KEY_PROFILE_SCRLWAY_03, mScrlWay);
				ed.putBoolean(DEF.KEY_PROFILE_TOPSINGLE_03, mTopSingle);
				ed.putInt(DEF.KEY_PROFILE_BKLIGHT_03, mBkLight);
				ed.putInt(DEF.KEY_PROFILE_ALGOMODE_03, mAlgoMode);
				ed.putInt(DEF.KEY_PROFILE_DISPMODE_03, mDispMode);
				ed.putInt(DEF.KEY_PROFILE_SCALEMODE_03, mScaleMode);
				ed.putInt(DEF.KEY_PROFILE_MGNCUT_03, mMgnCut);
				ed.putInt(DEF.KEY_PROFILE_MGNCUTCOLOR_03, mMgnCutColor);
				ed.putInt(DEF.KEY_PROFILE_PINCHSCALE_03, mPinchScale);
				ed.putInt(DEF.KEY_PROFILE_DISPLAYPOSITION_03, mDisplayPosition);
				ed.putInt(DEF.KEY_PROFILE_SCROLLMODE_03, mScrollMode);
				ed.putInt(DEF.KEY_PROFILE_KELVIN_03, mKelvin);
				ed.putBoolean(DEF.KEY_PROFILE_CHKRGBLEVEL_03, mCheckRgbLevel);
				ed.putInt(DEF.KEY_PROFILE_REDLEVEL_03, mRedLevel);
				ed.putInt(DEF.KEY_PROFILE_GREENLEVEL_03, mGreenLevel);
				ed.putInt(DEF.KEY_PROFILE_BLUELEVEL_03, mBlueLevel);
				jsonString = gson.toJson(mExternalFilterData);
				ed.putString(DEF.KEY_PROFILE_EXTFILTER_03, jsonString);
				break;
			case 3:
				ed.putString(DEF.KEY_PROFILE_WORD_04, mProfileWord[3]);
				ed.putBoolean(DEF.KEY_PROFILE_GRAY_04, mGray);
				ed.putBoolean(DEF.KEY_PROFILE_COLORING_04, mColoring);
				ed.putBoolean(DEF.KEY_PROFILE_INVERT_04, mInvert);
				ed.putBoolean(DEF.KEY_PROFILE_MOIRE_04, mMoire);
				ed.putInt(DEF.KEY_PROFILE_SHARPEN_04, mSharpen);
				ed.putInt(DEF.KEY_PROFILE_BRIGHT_04, mBright);
				ed.putInt(DEF.KEY_PROFILE_GAMMA_04, mGamma);
				ed.putInt(DEF.KEY_PROFILE_CONTRAST_04, mContrast);
				ed.putInt(DEF.KEY_PROFILE_HUE_04, mHue);
				ed.putInt(DEF.KEY_PROFILE_SATURATION_04, mSaturation);
				ed.putInt(DEF.KEY_PROFILE_ROTATE_04, mRotate);
				ed.putBoolean(DEF.KEY_PROFILE_REVERSE_04, mReverseOrder);
				ed.putBoolean(DEF.KEY_PROFILE_CHGPAGE_04, mChgPage);
				ed.putInt(DEF.KEY_PROFILE_PAGEWAY_04, mPageWay);
				ed.putInt(DEF.KEY_PROFILE_SCRLWAY_04, mScrlWay);
				ed.putBoolean(DEF.KEY_PROFILE_TOPSINGLE_04, mTopSingle);
				ed.putInt(DEF.KEY_PROFILE_BKLIGHT_04, mBkLight);
				ed.putInt(DEF.KEY_PROFILE_ALGOMODE_04, mAlgoMode);
				ed.putInt(DEF.KEY_PROFILE_DISPMODE_04, mDispMode);
				ed.putInt(DEF.KEY_PROFILE_SCALEMODE_04, mScaleMode);
				ed.putInt(DEF.KEY_PROFILE_MGNCUT_04, mMgnCut);
				ed.putInt(DEF.KEY_PROFILE_MGNCUTCOLOR_04, mMgnCutColor);
				ed.putInt(DEF.KEY_PROFILE_PINCHSCALE_04, mPinchScale);
				ed.putInt(DEF.KEY_PROFILE_DISPLAYPOSITION_04, mDisplayPosition);
				ed.putInt(DEF.KEY_PROFILE_SCROLLMODE_04, mScrollMode);
				ed.putInt(DEF.KEY_PROFILE_KELVIN_04, mKelvin);
				ed.putBoolean(DEF.KEY_PROFILE_CHKRGBLEVEL_04, mCheckRgbLevel);
				ed.putInt(DEF.KEY_PROFILE_REDLEVEL_04, mRedLevel);
				ed.putInt(DEF.KEY_PROFILE_GREENLEVEL_04, mGreenLevel);
				ed.putInt(DEF.KEY_PROFILE_BLUELEVEL_04, mBlueLevel);
				jsonString = gson.toJson(mExternalFilterData);
				ed.putString(DEF.KEY_PROFILE_EXTFILTER_04, jsonString);
				break;
			case 4:
				ed.putString(DEF.KEY_PROFILE_WORD_05, mProfileWord[4]);
				ed.putBoolean(DEF.KEY_PROFILE_GRAY_05, mGray);
				ed.putBoolean(DEF.KEY_PROFILE_COLORING_05, mColoring);
				ed.putBoolean(DEF.KEY_PROFILE_INVERT_05, mInvert);
				ed.putBoolean(DEF.KEY_PROFILE_MOIRE_05, mMoire);
				ed.putInt(DEF.KEY_PROFILE_SHARPEN_05, mSharpen);
				ed.putInt(DEF.KEY_PROFILE_BRIGHT_05, mBright);
				ed.putInt(DEF.KEY_PROFILE_GAMMA_05, mGamma);
				ed.putInt(DEF.KEY_PROFILE_CONTRAST_05, mContrast);
				ed.putInt(DEF.KEY_PROFILE_HUE_05, mHue);
				ed.putInt(DEF.KEY_PROFILE_SATURATION_05, mSaturation);
				ed.putInt(DEF.KEY_PROFILE_ROTATE_05, mRotate);
				ed.putBoolean(DEF.KEY_PROFILE_REVERSE_05, mReverseOrder);
				ed.putBoolean(DEF.KEY_PROFILE_CHGPAGE_05, mChgPage);
				ed.putInt(DEF.KEY_PROFILE_PAGEWAY_05, mPageWay);
				ed.putInt(DEF.KEY_PROFILE_SCRLWAY_05, mScrlWay);
				ed.putBoolean(DEF.KEY_PROFILE_TOPSINGLE_05, mTopSingle);
				ed.putInt(DEF.KEY_PROFILE_BKLIGHT_05, mBkLight);
				ed.putInt(DEF.KEY_PROFILE_ALGOMODE_05, mAlgoMode);
				ed.putInt(DEF.KEY_PROFILE_DISPMODE_05, mDispMode);
				ed.putInt(DEF.KEY_PROFILE_SCALEMODE_05, mScaleMode);
				ed.putInt(DEF.KEY_PROFILE_MGNCUT_05, mMgnCut);
				ed.putInt(DEF.KEY_PROFILE_MGNCUTCOLOR_05, mMgnCutColor);
				ed.putInt(DEF.KEY_PROFILE_PINCHSCALE_05, mPinchScale);
				ed.putInt(DEF.KEY_PROFILE_DISPLAYPOSITION_05, mDisplayPosition);
				ed.putInt(DEF.KEY_PROFILE_SCROLLMODE_05, mScrollMode);
				ed.putInt(DEF.KEY_PROFILE_KELVIN_05, mKelvin);
				ed.putBoolean(DEF.KEY_PROFILE_CHKRGBLEVEL_05, mCheckRgbLevel);
				ed.putInt(DEF.KEY_PROFILE_REDLEVEL_05, mRedLevel);
				ed.putInt(DEF.KEY_PROFILE_GREENLEVEL_05, mGreenLevel);
				ed.putInt(DEF.KEY_PROFILE_BLUELEVEL_05, mBlueLevel);
				jsonString = gson.toJson(mExternalFilterData);
				ed.putString(DEF.KEY_PROFILE_EXTFILTER_05, jsonString);
				break;
			case 5:
				ed.putString(DEF.KEY_PROFILE_WORD_06, mProfileWord[5]);
				ed.putBoolean(DEF.KEY_PROFILE_GRAY_06, mGray);
				ed.putBoolean(DEF.KEY_PROFILE_COLORING_06, mColoring);
				ed.putBoolean(DEF.KEY_PROFILE_INVERT_06, mInvert);
				ed.putBoolean(DEF.KEY_PROFILE_MOIRE_06, mMoire);
				ed.putInt(DEF.KEY_PROFILE_SHARPEN_06, mSharpen);
				ed.putInt(DEF.KEY_PROFILE_BRIGHT_06, mBright);
				ed.putInt(DEF.KEY_PROFILE_GAMMA_06, mGamma);
				ed.putInt(DEF.KEY_PROFILE_CONTRAST_06, mContrast);
				ed.putInt(DEF.KEY_PROFILE_HUE_06, mHue);
				ed.putInt(DEF.KEY_PROFILE_SATURATION_06, mSaturation);
				ed.putInt(DEF.KEY_PROFILE_ROTATE_06, mRotate);
				ed.putBoolean(DEF.KEY_PROFILE_REVERSE_06, mReverseOrder);
				ed.putBoolean(DEF.KEY_PROFILE_CHGPAGE_06, mChgPage);
				ed.putInt(DEF.KEY_PROFILE_PAGEWAY_06, mPageWay);
				ed.putInt(DEF.KEY_PROFILE_SCRLWAY_06, mScrlWay);
				ed.putBoolean(DEF.KEY_PROFILE_TOPSINGLE_06, mTopSingle);
				ed.putInt(DEF.KEY_PROFILE_BKLIGHT_06, mBkLight);
				ed.putInt(DEF.KEY_PROFILE_ALGOMODE_06, mAlgoMode);
				ed.putInt(DEF.KEY_PROFILE_DISPMODE_06, mDispMode);
				ed.putInt(DEF.KEY_PROFILE_SCALEMODE_06, mScaleMode);
				ed.putInt(DEF.KEY_PROFILE_MGNCUT_06, mMgnCut);
				ed.putInt(DEF.KEY_PROFILE_MGNCUTCOLOR_06, mMgnCutColor);
				ed.putInt(DEF.KEY_PROFILE_PINCHSCALE_06, mPinchScale);
				ed.putInt(DEF.KEY_PROFILE_DISPLAYPOSITION_06, mDisplayPosition);
				ed.putInt(DEF.KEY_PROFILE_SCROLLMODE_06, mScrollMode);
				ed.putInt(DEF.KEY_PROFILE_KELVIN_06, mKelvin);
				ed.putBoolean(DEF.KEY_PROFILE_CHKRGBLEVEL_06, mCheckRgbLevel);
				ed.putInt(DEF.KEY_PROFILE_REDLEVEL_06, mRedLevel);
				ed.putInt(DEF.KEY_PROFILE_GREENLEVEL_06, mGreenLevel);
				ed.putInt(DEF.KEY_PROFILE_BLUELEVEL_06, mBlueLevel);
				jsonString = gson.toJson(mExternalFilterData);
				ed.putString(DEF.KEY_PROFILE_EXTFILTER_06, jsonString);
				break;
			case 6:
				ed.putString(DEF.KEY_PROFILE_WORD_07, mProfileWord[6]);
				ed.putBoolean(DEF.KEY_PROFILE_GRAY_07, mGray);
				ed.putBoolean(DEF.KEY_PROFILE_COLORING_07, mColoring);
				ed.putBoolean(DEF.KEY_PROFILE_INVERT_07, mInvert);
				ed.putBoolean(DEF.KEY_PROFILE_MOIRE_07, mMoire);
				ed.putInt(DEF.KEY_PROFILE_SHARPEN_07, mSharpen);
				ed.putInt(DEF.KEY_PROFILE_BRIGHT_07, mBright);
				ed.putInt(DEF.KEY_PROFILE_GAMMA_07, mGamma);
				ed.putInt(DEF.KEY_PROFILE_CONTRAST_07, mContrast);
				ed.putInt(DEF.KEY_PROFILE_HUE_07, mHue);
				ed.putInt(DEF.KEY_PROFILE_SATURATION_07, mSaturation);
				ed.putInt(DEF.KEY_PROFILE_ROTATE_07, mRotate);
				ed.putBoolean(DEF.KEY_PROFILE_REVERSE_07, mReverseOrder);
				ed.putBoolean(DEF.KEY_PROFILE_CHGPAGE_07, mChgPage);
				ed.putInt(DEF.KEY_PROFILE_PAGEWAY_07, mPageWay);
				ed.putInt(DEF.KEY_PROFILE_SCRLWAY_07, mScrlWay);
				ed.putBoolean(DEF.KEY_PROFILE_TOPSINGLE_07, mTopSingle);
				ed.putInt(DEF.KEY_PROFILE_BKLIGHT_07, mBkLight);
				ed.putInt(DEF.KEY_PROFILE_ALGOMODE_07, mAlgoMode);
				ed.putInt(DEF.KEY_PROFILE_DISPMODE_07, mDispMode);
				ed.putInt(DEF.KEY_PROFILE_SCALEMODE_07, mScaleMode);
				ed.putInt(DEF.KEY_PROFILE_MGNCUT_07, mMgnCut);
				ed.putInt(DEF.KEY_PROFILE_MGNCUTCOLOR_07, mMgnCutColor);
				ed.putInt(DEF.KEY_PROFILE_PINCHSCALE_07, mPinchScale);
				ed.putInt(DEF.KEY_PROFILE_DISPLAYPOSITION_07, mDisplayPosition);
				ed.putInt(DEF.KEY_PROFILE_SCROLLMODE_07, mScrollMode);
				ed.putInt(DEF.KEY_PROFILE_KELVIN_07, mKelvin);
				ed.putBoolean(DEF.KEY_PROFILE_CHKRGBLEVEL_07, mCheckRgbLevel);
				ed.putInt(DEF.KEY_PROFILE_REDLEVEL_07, mRedLevel);
				ed.putInt(DEF.KEY_PROFILE_GREENLEVEL_07, mGreenLevel);
				ed.putInt(DEF.KEY_PROFILE_BLUELEVEL_07, mBlueLevel);
				jsonString = gson.toJson(mExternalFilterData);
				ed.putString(DEF.KEY_PROFILE_EXTFILTER_07, jsonString);
				break;
			case 7:
				ed.putString(DEF.KEY_PROFILE_WORD_08, mProfileWord[7]);
				ed.putBoolean(DEF.KEY_PROFILE_GRAY_08, mGray);
				ed.putBoolean(DEF.KEY_PROFILE_COLORING_08, mColoring);
				ed.putBoolean(DEF.KEY_PROFILE_INVERT_08, mInvert);
				ed.putBoolean(DEF.KEY_PROFILE_MOIRE_08, mMoire);
				ed.putInt(DEF.KEY_PROFILE_SHARPEN_08, mSharpen);
				ed.putInt(DEF.KEY_PROFILE_BRIGHT_08, mBright);
				ed.putInt(DEF.KEY_PROFILE_GAMMA_08, mGamma);
				ed.putInt(DEF.KEY_PROFILE_CONTRAST_08, mContrast);
				ed.putInt(DEF.KEY_PROFILE_HUE_08, mHue);
				ed.putInt(DEF.KEY_PROFILE_SATURATION_08, mSaturation);
				ed.putInt(DEF.KEY_PROFILE_ROTATE_08, mRotate);
				ed.putBoolean(DEF.KEY_PROFILE_REVERSE_08, mReverseOrder);
				ed.putBoolean(DEF.KEY_PROFILE_CHGPAGE_08, mChgPage);
				ed.putInt(DEF.KEY_PROFILE_PAGEWAY_08, mPageWay);
				ed.putInt(DEF.KEY_PROFILE_SCRLWAY_08, mScrlWay);
				ed.putBoolean(DEF.KEY_PROFILE_TOPSINGLE_08, mTopSingle);
				ed.putInt(DEF.KEY_PROFILE_BKLIGHT_08, mBkLight);
				ed.putInt(DEF.KEY_PROFILE_ALGOMODE_08, mAlgoMode);
				ed.putInt(DEF.KEY_PROFILE_DISPMODE_08, mDispMode);
				ed.putInt(DEF.KEY_PROFILE_SCALEMODE_08, mScaleMode);
				ed.putInt(DEF.KEY_PROFILE_MGNCUT_08, mMgnCut);
				ed.putInt(DEF.KEY_PROFILE_MGNCUTCOLOR_08, mMgnCutColor);
				ed.putInt(DEF.KEY_PROFILE_PINCHSCALE_08, mPinchScale);
				ed.putInt(DEF.KEY_PROFILE_DISPLAYPOSITION_08, mDisplayPosition);
				ed.putInt(DEF.KEY_PROFILE_SCROLLMODE_08, mScrollMode);
				ed.putInt(DEF.KEY_PROFILE_KELVIN_08, mKelvin);
				ed.putBoolean(DEF.KEY_PROFILE_CHKRGBLEVEL_08, mCheckRgbLevel);
				ed.putInt(DEF.KEY_PROFILE_REDLEVEL_08, mRedLevel);
				ed.putInt(DEF.KEY_PROFILE_GREENLEVEL_08, mGreenLevel);
				ed.putInt(DEF.KEY_PROFILE_BLUELEVEL_08, mBlueLevel);
				jsonString = gson.toJson(mExternalFilterData);
				ed.putString(DEF.KEY_PROFILE_EXTFILTER_08, jsonString);
				break;
			case 8:
				ed.putString(DEF.KEY_PROFILE_WORD_09, mProfileWord[8]);
				ed.putBoolean(DEF.KEY_PROFILE_GRAY_09, mGray);
				ed.putBoolean(DEF.KEY_PROFILE_COLORING_09, mColoring);
				ed.putBoolean(DEF.KEY_PROFILE_INVERT_09, mInvert);
				ed.putBoolean(DEF.KEY_PROFILE_MOIRE_09, mMoire);
				ed.putInt(DEF.KEY_PROFILE_SHARPEN_09, mSharpen);
				ed.putInt(DEF.KEY_PROFILE_BRIGHT_09, mBright);
				ed.putInt(DEF.KEY_PROFILE_GAMMA_09, mGamma);
				ed.putInt(DEF.KEY_PROFILE_CONTRAST_09, mContrast);
				ed.putInt(DEF.KEY_PROFILE_HUE_09, mHue);
				ed.putInt(DEF.KEY_PROFILE_SATURATION_09, mSaturation);
				ed.putInt(DEF.KEY_PROFILE_ROTATE_09, mRotate);
				ed.putBoolean(DEF.KEY_PROFILE_REVERSE_09, mReverseOrder);
				ed.putBoolean(DEF.KEY_PROFILE_CHGPAGE_09, mChgPage);
				ed.putInt(DEF.KEY_PROFILE_PAGEWAY_09, mPageWay);
				ed.putInt(DEF.KEY_PROFILE_SCRLWAY_09, mScrlWay);
				ed.putBoolean(DEF.KEY_PROFILE_TOPSINGLE_09, mTopSingle);
				ed.putInt(DEF.KEY_PROFILE_BKLIGHT_09, mBkLight);
				ed.putInt(DEF.KEY_PROFILE_ALGOMODE_09, mAlgoMode);
				ed.putInt(DEF.KEY_PROFILE_DISPMODE_09, mDispMode);
				ed.putInt(DEF.KEY_PROFILE_SCALEMODE_09, mScaleMode);
				ed.putInt(DEF.KEY_PROFILE_MGNCUT_09, mMgnCut);
				ed.putInt(DEF.KEY_PROFILE_MGNCUTCOLOR_09, mMgnCutColor);
				ed.putInt(DEF.KEY_PROFILE_PINCHSCALE_09, mPinchScale);
				ed.putInt(DEF.KEY_PROFILE_DISPLAYPOSITION_09, mDisplayPosition);
				ed.putInt(DEF.KEY_PROFILE_SCROLLMODE_09, mScrollMode);
				ed.putInt(DEF.KEY_PROFILE_KELVIN_09, mKelvin);
				ed.putBoolean(DEF.KEY_PROFILE_CHKRGBLEVEL_09, mCheckRgbLevel);
				ed.putInt(DEF.KEY_PROFILE_REDLEVEL_09, mRedLevel);
				ed.putInt(DEF.KEY_PROFILE_GREENLEVEL_09, mGreenLevel);
				ed.putInt(DEF.KEY_PROFILE_BLUELEVEL_09, mBlueLevel);
				jsonString = gson.toJson(mExternalFilterData);
				ed.putString(DEF.KEY_PROFILE_EXTFILTER_09, jsonString);
				break;
			case 9:
				ed.putString(DEF.KEY_PROFILE_WORD_10, mProfileWord[9]);
				ed.putBoolean(DEF.KEY_PROFILE_GRAY_10, mGray);
				ed.putBoolean(DEF.KEY_PROFILE_COLORING_10, mColoring);
				ed.putBoolean(DEF.KEY_PROFILE_INVERT_10, mInvert);
				ed.putBoolean(DEF.KEY_PROFILE_MOIRE_10, mMoire);
				ed.putInt(DEF.KEY_PROFILE_SHARPEN_10, mSharpen);
				ed.putInt(DEF.KEY_PROFILE_BRIGHT_10, mBright);
				ed.putInt(DEF.KEY_PROFILE_GAMMA_10, mGamma);
				ed.putInt(DEF.KEY_PROFILE_CONTRAST_10, mContrast);
				ed.putInt(DEF.KEY_PROFILE_HUE_10, mHue);
				ed.putInt(DEF.KEY_PROFILE_SATURATION_10, mSaturation);
				ed.putInt(DEF.KEY_PROFILE_ROTATE_10, mRotate);
				ed.putBoolean(DEF.KEY_PROFILE_REVERSE_10, mReverseOrder);
				ed.putBoolean(DEF.KEY_PROFILE_CHGPAGE_10, mChgPage);
				ed.putInt(DEF.KEY_PROFILE_PAGEWAY_10, mPageWay);
				ed.putInt(DEF.KEY_PROFILE_SCRLWAY_10, mScrlWay);
				ed.putBoolean(DEF.KEY_PROFILE_TOPSINGLE_10, mTopSingle);
				ed.putInt(DEF.KEY_PROFILE_BKLIGHT_10, mBkLight);
				ed.putInt(DEF.KEY_PROFILE_ALGOMODE_10, mAlgoMode);
				ed.putInt(DEF.KEY_PROFILE_DISPMODE_10, mDispMode);
				ed.putInt(DEF.KEY_PROFILE_SCALEMODE_10, mScaleMode);
				ed.putInt(DEF.KEY_PROFILE_MGNCUT_10, mMgnCut);
				ed.putInt(DEF.KEY_PROFILE_MGNCUTCOLOR_10, mMgnCutColor);
				ed.putInt(DEF.KEY_PROFILE_PINCHSCALE_10, mPinchScale);
				ed.putInt(DEF.KEY_PROFILE_DISPLAYPOSITION_10, mDisplayPosition);
				ed.putInt(DEF.KEY_PROFILE_SCROLLMODE_10, mScrollMode);
				ed.putInt(DEF.KEY_PROFILE_KELVIN_10, mKelvin);
				ed.putBoolean(DEF.KEY_PROFILE_CHKRGBLEVEL_10, mCheckRgbLevel);
				ed.putInt(DEF.KEY_PROFILE_REDLEVEL_10, mRedLevel);
				ed.putInt(DEF.KEY_PROFILE_GREENLEVEL_10, mGreenLevel);
				ed.putInt(DEF.KEY_PROFILE_BLUELEVEL_10, mBlueLevel);
				jsonString = gson.toJson(mExternalFilterData);
				ed.putString(DEF.KEY_PROFILE_EXTFILTER_10, jsonString);
				break;
		}
		ed.apply();
	}

	// プロファイルのロード
	private void LoadProfile(int index) {
		switch (index) {
			case 0:
				if (mProfileWord[0].equals("")) {
					// 登録されていなければ戻る
					return;
				}
				// ロードに失敗した場合は元の値を入れる
				mGray = DEF.getBoolean(mSharedPreferences, DEF.KEY_PROFILE_GRAY_01, SetImageActivity.getGray(mSharedPreferences));
				mColoring = DEF.getBoolean(mSharedPreferences, DEF.KEY_PROFILE_COLORING_01, SetImageActivity.getColoring(mSharedPreferences));
				mInvert = DEF.getBoolean(mSharedPreferences, DEF.KEY_PROFILE_INVERT_01, SetImageActivity.getInvert(mSharedPreferences));
				mMoire = DEF.getBoolean(mSharedPreferences, DEF.KEY_PROFILE_MOIRE_01, SetImageActivity.getMoire(mSharedPreferences));
				mSharpen = DEF.getInt(mSharedPreferences, DEF.KEY_PROFILE_SHARPEN_01, SetImageActivity.getSharpen(mSharedPreferences));
				mBright = DEF.getInt(mSharedPreferences, DEF.KEY_PROFILE_BRIGHT_01, SetImageActivity.getBright(mSharedPreferences));
				mGamma = DEF.getInt(mSharedPreferences, DEF.KEY_PROFILE_GAMMA_01, SetImageActivity.getGamma(mSharedPreferences));
				mContrast = DEF.getInt(mSharedPreferences, DEF.KEY_PROFILE_CONTRAST_01, SetImageActivity.getContrast(mSharedPreferences));
				mHue = DEF.getInt(mSharedPreferences, DEF.KEY_PROFILE_HUE_01, SetImageActivity.getHue(mSharedPreferences));
				mSaturation = DEF.getInt(mSharedPreferences, DEF.KEY_PROFILE_SATURATION_01, SetImageActivity.getSaturation(mSharedPreferences));
				mRotate = DEF.getInt(mSharedPreferences, DEF.KEY_PROFILE_ROTATE_01, mRotate);
				mReverseOrderProfile = DEF.getBoolean(mSharedPreferences, DEF.KEY_PROFILE_REVERSE_01, mReverseOrder);
				mChgPageProfile = DEF.getBoolean(mSharedPreferences, DEF.KEY_PROFILE_CHGPAGE_01, SetImageText.getChgPage(mSharedPreferences));
				mPageWay = DEF.getInt(mSharedPreferences, DEF.KEY_PROFILE_PAGEWAY_01, SetImageActivity.getPageWay(mSharedPreferences));
				mScrlWay = DEF.getInt(mSharedPreferences, DEF.KEY_PROFILE_SCRLWAY_01, SetImageActivity.getScrlWay(mSharedPreferences));
				mTopSingle = DEF.getBoolean(mSharedPreferences, DEF.KEY_PROFILE_TOPSINGLE_01, SetImageActivity.getTopSingle(mSharedPreferences));
				mBkLight = DEF.getInt(mSharedPreferences, DEF.KEY_PROFILE_BKLIGHT_01, SetImageActivity.getBkLight(mSharedPreferences));
				mAlgoMode = DEF.getInt(mSharedPreferences, DEF.KEY_PROFILE_ALGOMODE_01, SetImageActivity.getAlgoMode(mSharedPreferences));
				mDispMode = DEF.getInt(mSharedPreferences, DEF.KEY_PROFILE_DISPMODE_01, SetImageActivity.getInitView(mSharedPreferences));
				mScaleMode = DEF.getInt(mSharedPreferences, DEF.KEY_PROFILE_SCALEMODE_01, SetImageActivity.getIniScale(mSharedPreferences));
				mMgnCut = DEF.getInt(mSharedPreferences, DEF.KEY_PROFILE_MGNCUT_01, SetImageActivity.getMgnCut(mSharedPreferences));
				mMgnCutColor = DEF.getInt(mSharedPreferences, DEF.KEY_PROFILE_MGNCUTCOLOR_01, SetImageActivity.getMgnCutColor(mSharedPreferences));
				mPinchScale = DEF.getInt(mSharedPreferences, DEF.KEY_PROFILE_PINCHSCALE_01, SetImageActivity.getPinScale(mSharedPreferences));
				mDisplayPosition = DEF.getInt(mSharedPreferences, DEF.KEY_PROFILE_DISPLAYPOSITION_01, SetImageActivity.getDisplayPosition(mSharedPreferences));
				mScrollMode = DEF.getInt(mSharedPreferences, DEF.KEY_PROFILE_SCROLLMODE_01, SetImageActivity.getScrollMode(mSharedPreferences));
				mKelvin = DEF.getInt(mSharedPreferences, DEF.KEY_PROFILE_KELVIN_01, SetImageActivity.getKelvin(mSharedPreferences));
				mCheckRgbLevel = DEF.getBoolean(mSharedPreferences, DEF.KEY_PROFILE_CHKRGBLEVEL_01, SetImageActivity.getCheckRgbLevel(mSharedPreferences));
				mRedLevel = DEF.getInt(mSharedPreferences, DEF.KEY_PROFILE_REDLEVEL_01, SetImageActivity.getRedLevel(mSharedPreferences));
				mGreenLevel = DEF.getInt(mSharedPreferences, DEF.KEY_PROFILE_GREENLEVEL_01, SetImageActivity.getGreenLevel(mSharedPreferences));
				mBlueLevel = DEF.getInt(mSharedPreferences, DEF.KEY_PROFILE_BLUELEVEL_01, SetImageActivity.getBlueLevel(mSharedPreferences));
				LoadExtFilter(mSharedPreferences, DEF.KEY_PROFILE_EXTFILTER_01);
				break;
			case 1:
				if (mProfileWord[1].equals("")) {
					// 登録されていなければ戻る
					return;
				}
				// ロードに失敗した場合は元の値を入れる
				mGray = DEF.getBoolean(mSharedPreferences, DEF.KEY_PROFILE_GRAY_02, SetImageActivity.getGray(mSharedPreferences));
				mColoring = DEF.getBoolean(mSharedPreferences, DEF.KEY_PROFILE_COLORING_02, SetImageActivity.getColoring(mSharedPreferences));
				mInvert = DEF.getBoolean(mSharedPreferences, DEF.KEY_PROFILE_INVERT_02, SetImageActivity.getInvert(mSharedPreferences));
				mMoire = DEF.getBoolean(mSharedPreferences, DEF.KEY_PROFILE_MOIRE_02, SetImageActivity.getMoire(mSharedPreferences));
				mSharpen = DEF.getInt(mSharedPreferences, DEF.KEY_PROFILE_SHARPEN_02, SetImageActivity.getSharpen(mSharedPreferences));
				mBright = DEF.getInt(mSharedPreferences, DEF.KEY_PROFILE_BRIGHT_02, SetImageActivity.getBright(mSharedPreferences));
				mGamma = DEF.getInt(mSharedPreferences, DEF.KEY_PROFILE_GAMMA_02, SetImageActivity.getGamma(mSharedPreferences));
				mContrast = DEF.getInt(mSharedPreferences, DEF.KEY_PROFILE_CONTRAST_02, SetImageActivity.getContrast(mSharedPreferences));
				mHue = DEF.getInt(mSharedPreferences, DEF.KEY_PROFILE_HUE_02, SetImageActivity.getHue(mSharedPreferences));
				mSaturation = DEF.getInt(mSharedPreferences, DEF.KEY_PROFILE_SATURATION_02, SetImageActivity.getSaturation(mSharedPreferences));
				mRotate = DEF.getInt(mSharedPreferences, DEF.KEY_PROFILE_ROTATE_02, mRotate);
				mReverseOrderProfile = DEF.getBoolean(mSharedPreferences, DEF.KEY_PROFILE_REVERSE_02, mReverseOrder);
				mChgPageProfile = DEF.getBoolean(mSharedPreferences, DEF.KEY_PROFILE_CHGPAGE_02, SetImageText.getChgPage(mSharedPreferences));
				mPageWay = DEF.getInt(mSharedPreferences, DEF.KEY_PROFILE_PAGEWAY_02, SetImageActivity.getPageWay(mSharedPreferences));
				mScrlWay = DEF.getInt(mSharedPreferences, DEF.KEY_PROFILE_SCRLWAY_02, SetImageActivity.getScrlWay(mSharedPreferences));
				mTopSingle = DEF.getBoolean(mSharedPreferences, DEF.KEY_PROFILE_TOPSINGLE_02, SetImageActivity.getTopSingle(mSharedPreferences));
				mBkLight = DEF.getInt(mSharedPreferences, DEF.KEY_PROFILE_BKLIGHT_02, SetImageActivity.getBkLight(mSharedPreferences));
				mAlgoMode = DEF.getInt(mSharedPreferences, DEF.KEY_PROFILE_ALGOMODE_02, SetImageActivity.getAlgoMode(mSharedPreferences));
				mDispMode = DEF.getInt(mSharedPreferences, DEF.KEY_PROFILE_DISPMODE_02, SetImageActivity.getInitView(mSharedPreferences));
				mScaleMode = DEF.getInt(mSharedPreferences, DEF.KEY_PROFILE_SCALEMODE_02, SetImageActivity.getIniScale(mSharedPreferences));
				mMgnCut = DEF.getInt(mSharedPreferences, DEF.KEY_PROFILE_MGNCUT_02, SetImageActivity.getMgnCut(mSharedPreferences));
				mMgnCutColor = DEF.getInt(mSharedPreferences, DEF.KEY_PROFILE_MGNCUTCOLOR_02, SetImageActivity.getMgnCutColor(mSharedPreferences));
				mPinchScale = DEF.getInt(mSharedPreferences, DEF.KEY_PROFILE_PINCHSCALE_02, SetImageActivity.getPinScale(mSharedPreferences));
				mDisplayPosition = DEF.getInt(mSharedPreferences, DEF.KEY_PROFILE_DISPLAYPOSITION_02, SetImageActivity.getDisplayPosition(mSharedPreferences));
				mScrollMode = DEF.getInt(mSharedPreferences, DEF.KEY_PROFILE_SCROLLMODE_02, SetImageActivity.getScrollMode(mSharedPreferences));
				mKelvin = DEF.getInt(mSharedPreferences, DEF.KEY_PROFILE_KELVIN_02, SetImageActivity.getKelvin(mSharedPreferences));
				mCheckRgbLevel = DEF.getBoolean(mSharedPreferences, DEF.KEY_PROFILE_CHKRGBLEVEL_02, SetImageActivity.getCheckRgbLevel(mSharedPreferences));
				mRedLevel = DEF.getInt(mSharedPreferences, DEF.KEY_PROFILE_REDLEVEL_02, SetImageActivity.getRedLevel(mSharedPreferences));
				mGreenLevel = DEF.getInt(mSharedPreferences, DEF.KEY_PROFILE_GREENLEVEL_02, SetImageActivity.getGreenLevel(mSharedPreferences));
				mBlueLevel = DEF.getInt(mSharedPreferences, DEF.KEY_PROFILE_BLUELEVEL_02, SetImageActivity.getBlueLevel(mSharedPreferences));
				LoadExtFilter(mSharedPreferences, DEF.KEY_PROFILE_EXTFILTER_02);
				break;
			case 2:
				if (mProfileWord[2].equals("")) {
					// 登録されていなければ戻る
					return;
				}
				// ロードに失敗した場合は元の値を入れる
				mGray = DEF.getBoolean(mSharedPreferences, DEF.KEY_PROFILE_GRAY_03, SetImageActivity.getGray(mSharedPreferences));
				mColoring = DEF.getBoolean(mSharedPreferences, DEF.KEY_PROFILE_COLORING_03, SetImageActivity.getColoring(mSharedPreferences));
				mInvert = DEF.getBoolean(mSharedPreferences, DEF.KEY_PROFILE_INVERT_03, SetImageActivity.getInvert(mSharedPreferences));
				mMoire = DEF.getBoolean(mSharedPreferences, DEF.KEY_PROFILE_MOIRE_03, SetImageActivity.getMoire(mSharedPreferences));
				mSharpen = DEF.getInt(mSharedPreferences, DEF.KEY_PROFILE_SHARPEN_03, SetImageActivity.getSharpen(mSharedPreferences));
				mBright = DEF.getInt(mSharedPreferences, DEF.KEY_PROFILE_BRIGHT_03, SetImageActivity.getBright(mSharedPreferences));
				mGamma = DEF.getInt(mSharedPreferences, DEF.KEY_PROFILE_GAMMA_03, SetImageActivity.getGamma(mSharedPreferences));
				mContrast = DEF.getInt(mSharedPreferences, DEF.KEY_PROFILE_CONTRAST_03, SetImageActivity.getContrast(mSharedPreferences));
				mHue = DEF.getInt(mSharedPreferences, DEF.KEY_PROFILE_HUE_03, SetImageActivity.getHue(mSharedPreferences));
				mSaturation = DEF.getInt(mSharedPreferences, DEF.KEY_PROFILE_SATURATION_03, SetImageActivity.getSaturation(mSharedPreferences));
				mRotate = DEF.getInt(mSharedPreferences, DEF.KEY_PROFILE_ROTATE_03, mRotate);
				mReverseOrderProfile = DEF.getBoolean(mSharedPreferences, DEF.KEY_PROFILE_REVERSE_03, mReverseOrder);
				mChgPageProfile = DEF.getBoolean(mSharedPreferences, DEF.KEY_PROFILE_CHGPAGE_03, SetImageText.getChgPage(mSharedPreferences));
				mPageWay = DEF.getInt(mSharedPreferences, DEF.KEY_PROFILE_PAGEWAY_03, SetImageActivity.getPageWay(mSharedPreferences));
				mScrlWay = DEF.getInt(mSharedPreferences, DEF.KEY_PROFILE_SCRLWAY_03, SetImageActivity.getScrlWay(mSharedPreferences));
				mTopSingle = DEF.getBoolean(mSharedPreferences, DEF.KEY_PROFILE_TOPSINGLE_03, SetImageActivity.getTopSingle(mSharedPreferences));
				mBkLight = DEF.getInt(mSharedPreferences, DEF.KEY_PROFILE_BKLIGHT_03, SetImageActivity.getBkLight(mSharedPreferences));
				mAlgoMode = DEF.getInt(mSharedPreferences, DEF.KEY_PROFILE_ALGOMODE_03, SetImageActivity.getAlgoMode(mSharedPreferences));
				mDispMode = DEF.getInt(mSharedPreferences, DEF.KEY_PROFILE_DISPMODE_03, SetImageActivity.getInitView(mSharedPreferences));
				mScaleMode = DEF.getInt(mSharedPreferences, DEF.KEY_PROFILE_SCALEMODE_03, SetImageActivity.getIniScale(mSharedPreferences));
				mMgnCut = DEF.getInt(mSharedPreferences, DEF.KEY_PROFILE_MGNCUT_03, SetImageActivity.getMgnCut(mSharedPreferences));
				mMgnCutColor = DEF.getInt(mSharedPreferences, DEF.KEY_PROFILE_MGNCUTCOLOR_03, SetImageActivity.getMgnCutColor(mSharedPreferences));
				mPinchScale = DEF.getInt(mSharedPreferences, DEF.KEY_PROFILE_PINCHSCALE_03, SetImageActivity.getPinScale(mSharedPreferences));
				mDisplayPosition = DEF.getInt(mSharedPreferences, DEF.KEY_PROFILE_DISPLAYPOSITION_03, SetImageActivity.getDisplayPosition(mSharedPreferences));
				mScrollMode = DEF.getInt(mSharedPreferences, DEF.KEY_PROFILE_SCROLLMODE_03, SetImageActivity.getScrollMode(mSharedPreferences));
				mKelvin = DEF.getInt(mSharedPreferences, DEF.KEY_PROFILE_KELVIN_03, SetImageActivity.getKelvin(mSharedPreferences));
				mCheckRgbLevel = DEF.getBoolean(mSharedPreferences, DEF.KEY_PROFILE_CHKRGBLEVEL_03, SetImageActivity.getCheckRgbLevel(mSharedPreferences));
				mRedLevel = DEF.getInt(mSharedPreferences, DEF.KEY_PROFILE_REDLEVEL_03, SetImageActivity.getRedLevel(mSharedPreferences));
				mGreenLevel = DEF.getInt(mSharedPreferences, DEF.KEY_PROFILE_GREENLEVEL_03, SetImageActivity.getGreenLevel(mSharedPreferences));
				mBlueLevel = DEF.getInt(mSharedPreferences, DEF.KEY_PROFILE_BLUELEVEL_03, SetImageActivity.getBlueLevel(mSharedPreferences));
				LoadExtFilter(mSharedPreferences, DEF.KEY_PROFILE_EXTFILTER_03);
				break;
			case 3:
				if (mProfileWord[3].equals("")) {
					// 登録されていなければ戻る
					return;
				}
				// ロードに失敗した場合は元の値を入れる
				mGray = DEF.getBoolean(mSharedPreferences, DEF.KEY_PROFILE_GRAY_04, SetImageActivity.getGray(mSharedPreferences));
				mColoring = DEF.getBoolean(mSharedPreferences, DEF.KEY_PROFILE_COLORING_04, SetImageActivity.getColoring(mSharedPreferences));
				mInvert = DEF.getBoolean(mSharedPreferences, DEF.KEY_PROFILE_INVERT_04, SetImageActivity.getInvert(mSharedPreferences));
				mMoire = DEF.getBoolean(mSharedPreferences, DEF.KEY_PROFILE_MOIRE_04, SetImageActivity.getMoire(mSharedPreferences));
				mSharpen = DEF.getInt(mSharedPreferences, DEF.KEY_PROFILE_SHARPEN_04, SetImageActivity.getSharpen(mSharedPreferences));
				mBright = DEF.getInt(mSharedPreferences, DEF.KEY_PROFILE_BRIGHT_04, SetImageActivity.getBright(mSharedPreferences));
				mGamma = DEF.getInt(mSharedPreferences, DEF.KEY_PROFILE_GAMMA_04, SetImageActivity.getGamma(mSharedPreferences));
				mContrast = DEF.getInt(mSharedPreferences, DEF.KEY_PROFILE_CONTRAST_04, SetImageActivity.getContrast(mSharedPreferences));
				mHue = DEF.getInt(mSharedPreferences, DEF.KEY_PROFILE_HUE_04, SetImageActivity.getHue(mSharedPreferences));
				mSaturation = DEF.getInt(mSharedPreferences, DEF.KEY_PROFILE_SATURATION_04, SetImageActivity.getSaturation(mSharedPreferences));
				mRotate = DEF.getInt(mSharedPreferences, DEF.KEY_PROFILE_ROTATE_04, mRotate);
				mReverseOrderProfile = DEF.getBoolean(mSharedPreferences, DEF.KEY_PROFILE_REVERSE_04, mReverseOrder);
				mChgPageProfile = DEF.getBoolean(mSharedPreferences, DEF.KEY_PROFILE_CHGPAGE_04, SetImageText.getChgPage(mSharedPreferences));
				mPageWay = DEF.getInt(mSharedPreferences, DEF.KEY_PROFILE_PAGEWAY_04, SetImageActivity.getPageWay(mSharedPreferences));
				mScrlWay = DEF.getInt(mSharedPreferences, DEF.KEY_PROFILE_SCRLWAY_04, SetImageActivity.getScrlWay(mSharedPreferences));
				mTopSingle = DEF.getBoolean(mSharedPreferences, DEF.KEY_PROFILE_TOPSINGLE_04, SetImageActivity.getTopSingle(mSharedPreferences));
				mBkLight = DEF.getInt(mSharedPreferences, DEF.KEY_PROFILE_BKLIGHT_04, SetImageActivity.getBkLight(mSharedPreferences));
				mAlgoMode = DEF.getInt(mSharedPreferences, DEF.KEY_PROFILE_ALGOMODE_04, SetImageActivity.getAlgoMode(mSharedPreferences));
				mDispMode = DEF.getInt(mSharedPreferences, DEF.KEY_PROFILE_DISPMODE_04, SetImageActivity.getInitView(mSharedPreferences));
				mScaleMode = DEF.getInt(mSharedPreferences, DEF.KEY_PROFILE_SCALEMODE_04, SetImageActivity.getIniScale(mSharedPreferences));
				mMgnCut = DEF.getInt(mSharedPreferences, DEF.KEY_PROFILE_MGNCUT_04, SetImageActivity.getMgnCut(mSharedPreferences));
				mMgnCutColor = DEF.getInt(mSharedPreferences, DEF.KEY_PROFILE_MGNCUTCOLOR_04, SetImageActivity.getMgnCutColor(mSharedPreferences));
				mPinchScale = DEF.getInt(mSharedPreferences, DEF.KEY_PROFILE_PINCHSCALE_04, SetImageActivity.getPinScale(mSharedPreferences));
				mDisplayPosition = DEF.getInt(mSharedPreferences, DEF.KEY_PROFILE_DISPLAYPOSITION_04, SetImageActivity.getDisplayPosition(mSharedPreferences));
				mScrollMode = DEF.getInt(mSharedPreferences, DEF.KEY_PROFILE_SCROLLMODE_04, SetImageActivity.getScrollMode(mSharedPreferences));
				mKelvin = DEF.getInt(mSharedPreferences, DEF.KEY_PROFILE_KELVIN_04, SetImageActivity.getKelvin(mSharedPreferences));
				mCheckRgbLevel = DEF.getBoolean(mSharedPreferences, DEF.KEY_PROFILE_CHKRGBLEVEL_04, SetImageActivity.getCheckRgbLevel(mSharedPreferences));
				mRedLevel = DEF.getInt(mSharedPreferences, DEF.KEY_PROFILE_REDLEVEL_04, SetImageActivity.getRedLevel(mSharedPreferences));
				mGreenLevel = DEF.getInt(mSharedPreferences, DEF.KEY_PROFILE_GREENLEVEL_04, SetImageActivity.getGreenLevel(mSharedPreferences));
				mBlueLevel = DEF.getInt(mSharedPreferences, DEF.KEY_PROFILE_BLUELEVEL_04, SetImageActivity.getBlueLevel(mSharedPreferences));
				LoadExtFilter(mSharedPreferences, DEF.KEY_PROFILE_EXTFILTER_04);
				break;
			case 4:
				if (mProfileWord[4].equals("")) {
					// 登録されていなければ戻る
					return;
				}
				// ロードに失敗した場合は元の値を入れる
				mGray = DEF.getBoolean(mSharedPreferences, DEF.KEY_PROFILE_GRAY_05, SetImageActivity.getGray(mSharedPreferences));
				mColoring = DEF.getBoolean(mSharedPreferences, DEF.KEY_PROFILE_COLORING_05, SetImageActivity.getColoring(mSharedPreferences));
				mInvert = DEF.getBoolean(mSharedPreferences, DEF.KEY_PROFILE_INVERT_05, SetImageActivity.getInvert(mSharedPreferences));
				mMoire = DEF.getBoolean(mSharedPreferences, DEF.KEY_PROFILE_MOIRE_05, SetImageActivity.getMoire(mSharedPreferences));
				mSharpen = DEF.getInt(mSharedPreferences, DEF.KEY_PROFILE_SHARPEN_05, SetImageActivity.getSharpen(mSharedPreferences));
				mBright = DEF.getInt(mSharedPreferences, DEF.KEY_PROFILE_BRIGHT_05, SetImageActivity.getBright(mSharedPreferences));
				mGamma = DEF.getInt(mSharedPreferences, DEF.KEY_PROFILE_GAMMA_05, SetImageActivity.getGamma(mSharedPreferences));
				mContrast = DEF.getInt(mSharedPreferences, DEF.KEY_PROFILE_CONTRAST_05, SetImageActivity.getContrast(mSharedPreferences));
				mHue = DEF.getInt(mSharedPreferences, DEF.KEY_PROFILE_HUE_05, SetImageActivity.getHue(mSharedPreferences));
				mSaturation = DEF.getInt(mSharedPreferences, DEF.KEY_PROFILE_SATURATION_05, SetImageActivity.getSaturation(mSharedPreferences));
				mRotate = DEF.getInt(mSharedPreferences, DEF.KEY_PROFILE_ROTATE_05, mRotate);
				mReverseOrderProfile = DEF.getBoolean(mSharedPreferences, DEF.KEY_PROFILE_REVERSE_05, mReverseOrder);
				mChgPageProfile = DEF.getBoolean(mSharedPreferences, DEF.KEY_PROFILE_CHGPAGE_05, SetImageText.getChgPage(mSharedPreferences));
				mPageWay = DEF.getInt(mSharedPreferences, DEF.KEY_PROFILE_PAGEWAY_05, SetImageActivity.getPageWay(mSharedPreferences));
				mScrlWay = DEF.getInt(mSharedPreferences, DEF.KEY_PROFILE_SCRLWAY_05, SetImageActivity.getScrlWay(mSharedPreferences));
				mTopSingle = DEF.getBoolean(mSharedPreferences, DEF.KEY_PROFILE_TOPSINGLE_05, SetImageActivity.getTopSingle(mSharedPreferences));
				mBkLight = DEF.getInt(mSharedPreferences, DEF.KEY_PROFILE_BKLIGHT_05, SetImageActivity.getBkLight(mSharedPreferences));
				mAlgoMode = DEF.getInt(mSharedPreferences, DEF.KEY_PROFILE_ALGOMODE_05, SetImageActivity.getAlgoMode(mSharedPreferences));
				mDispMode = DEF.getInt(mSharedPreferences, DEF.KEY_PROFILE_DISPMODE_05, SetImageActivity.getInitView(mSharedPreferences));
				mScaleMode = DEF.getInt(mSharedPreferences, DEF.KEY_PROFILE_SCALEMODE_05, SetImageActivity.getIniScale(mSharedPreferences));
				mMgnCut = DEF.getInt(mSharedPreferences, DEF.KEY_PROFILE_MGNCUT_05, SetImageActivity.getMgnCut(mSharedPreferences));
				mMgnCutColor = DEF.getInt(mSharedPreferences, DEF.KEY_PROFILE_MGNCUTCOLOR_05, SetImageActivity.getMgnCutColor(mSharedPreferences));
				mPinchScale = DEF.getInt(mSharedPreferences, DEF.KEY_PROFILE_PINCHSCALE_05, SetImageActivity.getPinScale(mSharedPreferences));
				mDisplayPosition = DEF.getInt(mSharedPreferences, DEF.KEY_PROFILE_DISPLAYPOSITION_05, SetImageActivity.getDisplayPosition(mSharedPreferences));
				mScrollMode = DEF.getInt(mSharedPreferences, DEF.KEY_PROFILE_SCROLLMODE_05, SetImageActivity.getScrollMode(mSharedPreferences));
				mKelvin = DEF.getInt(mSharedPreferences, DEF.KEY_PROFILE_KELVIN_05, SetImageActivity.getKelvin(mSharedPreferences));
				mCheckRgbLevel = DEF.getBoolean(mSharedPreferences, DEF.KEY_PROFILE_CHKRGBLEVEL_05, SetImageActivity.getCheckRgbLevel(mSharedPreferences));
				mRedLevel = DEF.getInt(mSharedPreferences, DEF.KEY_PROFILE_REDLEVEL_05, SetImageActivity.getRedLevel(mSharedPreferences));
				mGreenLevel = DEF.getInt(mSharedPreferences, DEF.KEY_PROFILE_GREENLEVEL_05, SetImageActivity.getGreenLevel(mSharedPreferences));
				mBlueLevel = DEF.getInt(mSharedPreferences, DEF.KEY_PROFILE_BLUELEVEL_05, SetImageActivity.getBlueLevel(mSharedPreferences));
				LoadExtFilter(mSharedPreferences, DEF.KEY_PROFILE_EXTFILTER_05);
				break;
			case 5:
				if (mProfileWord[5].equals("")) {
					// 登録されていなければ戻る
					return;
				}
				// ロードに失敗した場合は元の値を入れる
				mGray = DEF.getBoolean(mSharedPreferences, DEF.KEY_PROFILE_GRAY_06, SetImageActivity.getGray(mSharedPreferences));
				mColoring = DEF.getBoolean(mSharedPreferences, DEF.KEY_PROFILE_COLORING_06, SetImageActivity.getColoring(mSharedPreferences));
				mInvert = DEF.getBoolean(mSharedPreferences, DEF.KEY_PROFILE_INVERT_06, SetImageActivity.getInvert(mSharedPreferences));
				mMoire = DEF.getBoolean(mSharedPreferences, DEF.KEY_PROFILE_MOIRE_06, SetImageActivity.getMoire(mSharedPreferences));
				mSharpen = DEF.getInt(mSharedPreferences, DEF.KEY_PROFILE_SHARPEN_06, SetImageActivity.getSharpen(mSharedPreferences));
				mBright = DEF.getInt(mSharedPreferences, DEF.KEY_PROFILE_BRIGHT_06, SetImageActivity.getBright(mSharedPreferences));
				mGamma = DEF.getInt(mSharedPreferences, DEF.KEY_PROFILE_GAMMA_06, SetImageActivity.getGamma(mSharedPreferences));
				mContrast = DEF.getInt(mSharedPreferences, DEF.KEY_PROFILE_CONTRAST_06, SetImageActivity.getContrast(mSharedPreferences));
				mHue = DEF.getInt(mSharedPreferences, DEF.KEY_PROFILE_HUE_06, SetImageActivity.getHue(mSharedPreferences));
				mSaturation = DEF.getInt(mSharedPreferences, DEF.KEY_PROFILE_SATURATION_06, SetImageActivity.getSaturation(mSharedPreferences));
				mRotate = DEF.getInt(mSharedPreferences, DEF.KEY_PROFILE_ROTATE_06, mRotate);
				mReverseOrderProfile = DEF.getBoolean(mSharedPreferences, DEF.KEY_PROFILE_REVERSE_06, mReverseOrder);
				mChgPageProfile = DEF.getBoolean(mSharedPreferences, DEF.KEY_PROFILE_CHGPAGE_06, SetImageText.getChgPage(mSharedPreferences));
				mPageWay = DEF.getInt(mSharedPreferences, DEF.KEY_PROFILE_PAGEWAY_06, SetImageActivity.getPageWay(mSharedPreferences));
				mScrlWay = DEF.getInt(mSharedPreferences, DEF.KEY_PROFILE_SCRLWAY_06, SetImageActivity.getScrlWay(mSharedPreferences));
				mTopSingle = DEF.getBoolean(mSharedPreferences, DEF.KEY_PROFILE_TOPSINGLE_06, SetImageActivity.getTopSingle(mSharedPreferences));
				mBkLight = DEF.getInt(mSharedPreferences, DEF.KEY_PROFILE_BKLIGHT_06, SetImageActivity.getBkLight(mSharedPreferences));
				mAlgoMode = DEF.getInt(mSharedPreferences, DEF.KEY_PROFILE_ALGOMODE_06, SetImageActivity.getAlgoMode(mSharedPreferences));
				mDispMode = DEF.getInt(mSharedPreferences, DEF.KEY_PROFILE_DISPMODE_06, SetImageActivity.getInitView(mSharedPreferences));
				mScaleMode = DEF.getInt(mSharedPreferences, DEF.KEY_PROFILE_SCALEMODE_06, SetImageActivity.getIniScale(mSharedPreferences));
				mMgnCut = DEF.getInt(mSharedPreferences, DEF.KEY_PROFILE_MGNCUT_06, SetImageActivity.getMgnCut(mSharedPreferences));
				mMgnCutColor = DEF.getInt(mSharedPreferences, DEF.KEY_PROFILE_MGNCUTCOLOR_06, SetImageActivity.getMgnCutColor(mSharedPreferences));
				mPinchScale = DEF.getInt(mSharedPreferences, DEF.KEY_PROFILE_PINCHSCALE_06, SetImageActivity.getPinScale(mSharedPreferences));
				mDisplayPosition = DEF.getInt(mSharedPreferences, DEF.KEY_PROFILE_DISPLAYPOSITION_06, SetImageActivity.getDisplayPosition(mSharedPreferences));
				mScrollMode = DEF.getInt(mSharedPreferences, DEF.KEY_PROFILE_SCROLLMODE_06, SetImageActivity.getScrollMode(mSharedPreferences));
				mKelvin = DEF.getInt(mSharedPreferences, DEF.KEY_PROFILE_KELVIN_06, SetImageActivity.getKelvin(mSharedPreferences));
				mCheckRgbLevel = DEF.getBoolean(mSharedPreferences, DEF.KEY_PROFILE_CHKRGBLEVEL_06, SetImageActivity.getCheckRgbLevel(mSharedPreferences));
				mRedLevel = DEF.getInt(mSharedPreferences, DEF.KEY_PROFILE_REDLEVEL_06, SetImageActivity.getRedLevel(mSharedPreferences));
				mGreenLevel = DEF.getInt(mSharedPreferences, DEF.KEY_PROFILE_GREENLEVEL_06, SetImageActivity.getGreenLevel(mSharedPreferences));
				mBlueLevel = DEF.getInt(mSharedPreferences, DEF.KEY_PROFILE_BLUELEVEL_06, SetImageActivity.getBlueLevel(mSharedPreferences));
				LoadExtFilter(mSharedPreferences, DEF.KEY_PROFILE_EXTFILTER_06);
				break;
			case 6:
				if (mProfileWord[6].equals("")) {
					// 登録されていなければ戻る
					return;
				}
				// ロードに失敗した場合は元の値を入れる
				mGray = DEF.getBoolean(mSharedPreferences, DEF.KEY_PROFILE_GRAY_07, SetImageActivity.getGray(mSharedPreferences));
				mColoring = DEF.getBoolean(mSharedPreferences, DEF.KEY_PROFILE_COLORING_07, SetImageActivity.getColoring(mSharedPreferences));
				mInvert = DEF.getBoolean(mSharedPreferences, DEF.KEY_PROFILE_INVERT_07, SetImageActivity.getInvert(mSharedPreferences));
				mMoire = DEF.getBoolean(mSharedPreferences, DEF.KEY_PROFILE_MOIRE_07, SetImageActivity.getMoire(mSharedPreferences));
				mSharpen = DEF.getInt(mSharedPreferences, DEF.KEY_PROFILE_SHARPEN_07, SetImageActivity.getSharpen(mSharedPreferences));
				mBright = DEF.getInt(mSharedPreferences, DEF.KEY_PROFILE_BRIGHT_07, SetImageActivity.getBright(mSharedPreferences));
				mGamma = DEF.getInt(mSharedPreferences, DEF.KEY_PROFILE_GAMMA_07, SetImageActivity.getGamma(mSharedPreferences));
				mContrast = DEF.getInt(mSharedPreferences, DEF.KEY_PROFILE_CONTRAST_07, SetImageActivity.getContrast(mSharedPreferences));
				mHue = DEF.getInt(mSharedPreferences, DEF.KEY_PROFILE_HUE_07, SetImageActivity.getHue(mSharedPreferences));
				mSaturation = DEF.getInt(mSharedPreferences, DEF.KEY_PROFILE_SATURATION_07, SetImageActivity.getSaturation(mSharedPreferences));
				mRotate = DEF.getInt(mSharedPreferences, DEF.KEY_PROFILE_ROTATE_07, mRotate);
				mReverseOrderProfile = DEF.getBoolean(mSharedPreferences, DEF.KEY_PROFILE_REVERSE_07, mReverseOrder);
				mChgPageProfile = DEF.getBoolean(mSharedPreferences, DEF.KEY_PROFILE_CHGPAGE_07, SetImageText.getChgPage(mSharedPreferences));
				mPageWay = DEF.getInt(mSharedPreferences, DEF.KEY_PROFILE_PAGEWAY_07, SetImageActivity.getPageWay(mSharedPreferences));
				mScrlWay = DEF.getInt(mSharedPreferences, DEF.KEY_PROFILE_SCRLWAY_07, SetImageActivity.getScrlWay(mSharedPreferences));
				mTopSingle = DEF.getBoolean(mSharedPreferences, DEF.KEY_PROFILE_TOPSINGLE_07, SetImageActivity.getTopSingle(mSharedPreferences));
				mBkLight = DEF.getInt(mSharedPreferences, DEF.KEY_PROFILE_BKLIGHT_07, SetImageActivity.getBkLight(mSharedPreferences));
				mAlgoMode = DEF.getInt(mSharedPreferences, DEF.KEY_PROFILE_ALGOMODE_07, SetImageActivity.getAlgoMode(mSharedPreferences));
				mDispMode = DEF.getInt(mSharedPreferences, DEF.KEY_PROFILE_DISPMODE_07, SetImageActivity.getInitView(mSharedPreferences));
				mScaleMode = DEF.getInt(mSharedPreferences, DEF.KEY_PROFILE_SCALEMODE_07, SetImageActivity.getIniScale(mSharedPreferences));
				mMgnCut = DEF.getInt(mSharedPreferences, DEF.KEY_PROFILE_MGNCUT_07, SetImageActivity.getMgnCut(mSharedPreferences));
				mMgnCutColor = DEF.getInt(mSharedPreferences, DEF.KEY_PROFILE_MGNCUTCOLOR_07, SetImageActivity.getMgnCutColor(mSharedPreferences));
				mPinchScale = DEF.getInt(mSharedPreferences, DEF.KEY_PROFILE_PINCHSCALE_07, SetImageActivity.getPinScale(mSharedPreferences));
				mDisplayPosition = DEF.getInt(mSharedPreferences, DEF.KEY_PROFILE_DISPLAYPOSITION_07, SetImageActivity.getDisplayPosition(mSharedPreferences));
				mScrollMode = DEF.getInt(mSharedPreferences, DEF.KEY_PROFILE_SCROLLMODE_07, SetImageActivity.getScrollMode(mSharedPreferences));
				mKelvin = DEF.getInt(mSharedPreferences, DEF.KEY_PROFILE_KELVIN_07, SetImageActivity.getKelvin(mSharedPreferences));
				mCheckRgbLevel = DEF.getBoolean(mSharedPreferences, DEF.KEY_PROFILE_CHKRGBLEVEL_07, SetImageActivity.getCheckRgbLevel(mSharedPreferences));
				mRedLevel = DEF.getInt(mSharedPreferences, DEF.KEY_PROFILE_REDLEVEL_07, SetImageActivity.getRedLevel(mSharedPreferences));
				mGreenLevel = DEF.getInt(mSharedPreferences, DEF.KEY_PROFILE_GREENLEVEL_07, SetImageActivity.getGreenLevel(mSharedPreferences));
				mBlueLevel = DEF.getInt(mSharedPreferences, DEF.KEY_PROFILE_BLUELEVEL_07, SetImageActivity.getBlueLevel(mSharedPreferences));
				LoadExtFilter(mSharedPreferences, DEF.KEY_PROFILE_EXTFILTER_07);
				break;
			case 7:
				if (mProfileWord[7].equals("")) {
					// 登録されていなければ戻る
					return;
				}
				// ロードに失敗した場合は元の値を入れる
				mGray = DEF.getBoolean(mSharedPreferences, DEF.KEY_PROFILE_GRAY_08, SetImageActivity.getGray(mSharedPreferences));
				mColoring = DEF.getBoolean(mSharedPreferences, DEF.KEY_PROFILE_COLORING_08, SetImageActivity.getColoring(mSharedPreferences));
				mInvert = DEF.getBoolean(mSharedPreferences, DEF.KEY_PROFILE_INVERT_08, SetImageActivity.getInvert(mSharedPreferences));
				mMoire = DEF.getBoolean(mSharedPreferences, DEF.KEY_PROFILE_MOIRE_08, SetImageActivity.getMoire(mSharedPreferences));
				mSharpen = DEF.getInt(mSharedPreferences, DEF.KEY_PROFILE_SHARPEN_08, SetImageActivity.getSharpen(mSharedPreferences));
				mBright = DEF.getInt(mSharedPreferences, DEF.KEY_PROFILE_BRIGHT_08, SetImageActivity.getBright(mSharedPreferences));
				mGamma = DEF.getInt(mSharedPreferences, DEF.KEY_PROFILE_GAMMA_08, SetImageActivity.getGamma(mSharedPreferences));
				mContrast = DEF.getInt(mSharedPreferences, DEF.KEY_PROFILE_CONTRAST_08, SetImageActivity.getContrast(mSharedPreferences));
				mHue = DEF.getInt(mSharedPreferences, DEF.KEY_PROFILE_HUE_08, SetImageActivity.getHue(mSharedPreferences));
				mSaturation = DEF.getInt(mSharedPreferences, DEF.KEY_PROFILE_SATURATION_08, SetImageActivity.getSaturation(mSharedPreferences));
				mRotate = DEF.getInt(mSharedPreferences, DEF.KEY_PROFILE_ROTATE_08, mRotate);
				mReverseOrderProfile = DEF.getBoolean(mSharedPreferences, DEF.KEY_PROFILE_REVERSE_08, mReverseOrder);
				mChgPageProfile = DEF.getBoolean(mSharedPreferences, DEF.KEY_PROFILE_CHGPAGE_08, SetImageText.getChgPage(mSharedPreferences));
				mPageWay = DEF.getInt(mSharedPreferences, DEF.KEY_PROFILE_PAGEWAY_08, SetImageActivity.getPageWay(mSharedPreferences));
				mScrlWay = DEF.getInt(mSharedPreferences, DEF.KEY_PROFILE_SCRLWAY_08, SetImageActivity.getScrlWay(mSharedPreferences));
				mTopSingle = DEF.getBoolean(mSharedPreferences, DEF.KEY_PROFILE_TOPSINGLE_08, SetImageActivity.getTopSingle(mSharedPreferences));
				mBkLight = DEF.getInt(mSharedPreferences, DEF.KEY_PROFILE_BKLIGHT_08, SetImageActivity.getBkLight(mSharedPreferences));
				mAlgoMode = DEF.getInt(mSharedPreferences, DEF.KEY_PROFILE_ALGOMODE_08, SetImageActivity.getAlgoMode(mSharedPreferences));
				mDispMode = DEF.getInt(mSharedPreferences, DEF.KEY_PROFILE_DISPMODE_08, SetImageActivity.getInitView(mSharedPreferences));
				mScaleMode = DEF.getInt(mSharedPreferences, DEF.KEY_PROFILE_SCALEMODE_08, SetImageActivity.getIniScale(mSharedPreferences));
				mMgnCut = DEF.getInt(mSharedPreferences, DEF.KEY_PROFILE_MGNCUT_08, SetImageActivity.getMgnCut(mSharedPreferences));
				mMgnCutColor = DEF.getInt(mSharedPreferences, DEF.KEY_PROFILE_MGNCUTCOLOR_08, SetImageActivity.getMgnCutColor(mSharedPreferences));
				mPinchScale = DEF.getInt(mSharedPreferences, DEF.KEY_PROFILE_PINCHSCALE_08, SetImageActivity.getPinScale(mSharedPreferences));
				mDisplayPosition = DEF.getInt(mSharedPreferences, DEF.KEY_PROFILE_DISPLAYPOSITION_08, SetImageActivity.getDisplayPosition(mSharedPreferences));
				mScrollMode = DEF.getInt(mSharedPreferences, DEF.KEY_PROFILE_SCROLLMODE_08, SetImageActivity.getScrollMode(mSharedPreferences));
				mKelvin = DEF.getInt(mSharedPreferences, DEF.KEY_PROFILE_KELVIN_08, SetImageActivity.getKelvin(mSharedPreferences));
				mCheckRgbLevel = DEF.getBoolean(mSharedPreferences, DEF.KEY_PROFILE_CHKRGBLEVEL_08, SetImageActivity.getCheckRgbLevel(mSharedPreferences));
				mRedLevel = DEF.getInt(mSharedPreferences, DEF.KEY_PROFILE_REDLEVEL_08, SetImageActivity.getRedLevel(mSharedPreferences));
				mGreenLevel = DEF.getInt(mSharedPreferences, DEF.KEY_PROFILE_GREENLEVEL_08, SetImageActivity.getGreenLevel(mSharedPreferences));
				mBlueLevel = DEF.getInt(mSharedPreferences, DEF.KEY_PROFILE_BLUELEVEL_08, SetImageActivity.getBlueLevel(mSharedPreferences));
				LoadExtFilter(mSharedPreferences, DEF.KEY_PROFILE_EXTFILTER_08);
				break;
			case 8:
				if (mProfileWord[8].equals("")) {
					// 登録されていなければ戻る
					return;
				}
				// ロードに失敗した場合は元の値を入れる
				mGray = DEF.getBoolean(mSharedPreferences, DEF.KEY_PROFILE_GRAY_09, SetImageActivity.getGray(mSharedPreferences));
				mColoring = DEF.getBoolean(mSharedPreferences, DEF.KEY_PROFILE_COLORING_09, SetImageActivity.getColoring(mSharedPreferences));
				mInvert = DEF.getBoolean(mSharedPreferences, DEF.KEY_PROFILE_INVERT_09, SetImageActivity.getInvert(mSharedPreferences));
				mMoire = DEF.getBoolean(mSharedPreferences, DEF.KEY_PROFILE_MOIRE_09, SetImageActivity.getMoire(mSharedPreferences));
				mSharpen = DEF.getInt(mSharedPreferences, DEF.KEY_PROFILE_SHARPEN_09, SetImageActivity.getSharpen(mSharedPreferences));
				mBright = DEF.getInt(mSharedPreferences, DEF.KEY_PROFILE_BRIGHT_09, SetImageActivity.getBright(mSharedPreferences));
				mGamma = DEF.getInt(mSharedPreferences, DEF.KEY_PROFILE_GAMMA_09, SetImageActivity.getGamma(mSharedPreferences));
				mContrast = DEF.getInt(mSharedPreferences, DEF.KEY_PROFILE_CONTRAST_09, SetImageActivity.getContrast(mSharedPreferences));
				mHue = DEF.getInt(mSharedPreferences, DEF.KEY_PROFILE_HUE_09, SetImageActivity.getHue(mSharedPreferences));
				mSaturation = DEF.getInt(mSharedPreferences, DEF.KEY_PROFILE_SATURATION_09, SetImageActivity.getSaturation(mSharedPreferences));
				mRotate = DEF.getInt(mSharedPreferences, DEF.KEY_PROFILE_ROTATE_09, mRotate);
				mReverseOrderProfile = DEF.getBoolean(mSharedPreferences, DEF.KEY_PROFILE_REVERSE_09, mReverseOrder);
				mChgPageProfile = DEF.getBoolean(mSharedPreferences, DEF.KEY_PROFILE_CHGPAGE_09, SetImageText.getChgPage(mSharedPreferences));
				mPageWay = DEF.getInt(mSharedPreferences, DEF.KEY_PROFILE_PAGEWAY_09, SetImageActivity.getPageWay(mSharedPreferences));
				mScrlWay = DEF.getInt(mSharedPreferences, DEF.KEY_PROFILE_SCRLWAY_09, SetImageActivity.getScrlWay(mSharedPreferences));
				mTopSingle = DEF.getBoolean(mSharedPreferences, DEF.KEY_PROFILE_TOPSINGLE_09, SetImageActivity.getTopSingle(mSharedPreferences));
				mBkLight = DEF.getInt(mSharedPreferences, DEF.KEY_PROFILE_BKLIGHT_09, SetImageActivity.getBkLight(mSharedPreferences));
				mAlgoMode = DEF.getInt(mSharedPreferences, DEF.KEY_PROFILE_ALGOMODE_09, SetImageActivity.getAlgoMode(mSharedPreferences));
				mDispMode = DEF.getInt(mSharedPreferences, DEF.KEY_PROFILE_DISPMODE_09, SetImageActivity.getInitView(mSharedPreferences));
				mScaleMode = DEF.getInt(mSharedPreferences, DEF.KEY_PROFILE_SCALEMODE_09, SetImageActivity.getIniScale(mSharedPreferences));
				mMgnCut = DEF.getInt(mSharedPreferences, DEF.KEY_PROFILE_MGNCUT_09, SetImageActivity.getMgnCut(mSharedPreferences));
				mMgnCutColor = DEF.getInt(mSharedPreferences, DEF.KEY_PROFILE_MGNCUTCOLOR_09, SetImageActivity.getMgnCutColor(mSharedPreferences));
				mPinchScale = DEF.getInt(mSharedPreferences, DEF.KEY_PROFILE_PINCHSCALE_09, SetImageActivity.getPinScale(mSharedPreferences));
				mDisplayPosition = DEF.getInt(mSharedPreferences, DEF.KEY_PROFILE_DISPLAYPOSITION_09, SetImageActivity.getDisplayPosition(mSharedPreferences));
				mScrollMode = DEF.getInt(mSharedPreferences, DEF.KEY_PROFILE_SCROLLMODE_09, SetImageActivity.getScrollMode(mSharedPreferences));
				mKelvin = DEF.getInt(mSharedPreferences, DEF.KEY_PROFILE_KELVIN_09, SetImageActivity.getKelvin(mSharedPreferences));
				mCheckRgbLevel = DEF.getBoolean(mSharedPreferences, DEF.KEY_PROFILE_CHKRGBLEVEL_09, SetImageActivity.getCheckRgbLevel(mSharedPreferences));
				mRedLevel = DEF.getInt(mSharedPreferences, DEF.KEY_PROFILE_REDLEVEL_09, SetImageActivity.getRedLevel(mSharedPreferences));
				mGreenLevel = DEF.getInt(mSharedPreferences, DEF.KEY_PROFILE_GREENLEVEL_09, SetImageActivity.getGreenLevel(mSharedPreferences));
				mBlueLevel = DEF.getInt(mSharedPreferences, DEF.KEY_PROFILE_BLUELEVEL_09, SetImageActivity.getBlueLevel(mSharedPreferences));
				LoadExtFilter(mSharedPreferences, DEF.KEY_PROFILE_EXTFILTER_09);
				break;
			case 9:
				if (mProfileWord[9].equals("")) {
					// 登録されていなければ戻る
					return;
				}
				// ロードに失敗した場合は元の値を入れる
				mGray = DEF.getBoolean(mSharedPreferences, DEF.KEY_PROFILE_GRAY_10, SetImageActivity.getGray(mSharedPreferences));
				mColoring = DEF.getBoolean(mSharedPreferences, DEF.KEY_PROFILE_COLORING_10, SetImageActivity.getColoring(mSharedPreferences));
				mInvert = DEF.getBoolean(mSharedPreferences, DEF.KEY_PROFILE_INVERT_10, SetImageActivity.getInvert(mSharedPreferences));
				mMoire = DEF.getBoolean(mSharedPreferences, DEF.KEY_PROFILE_MOIRE_10, SetImageActivity.getMoire(mSharedPreferences));
				mSharpen = DEF.getInt(mSharedPreferences, DEF.KEY_PROFILE_SHARPEN_10, SetImageActivity.getSharpen(mSharedPreferences));
				mBright = DEF.getInt(mSharedPreferences, DEF.KEY_PROFILE_BRIGHT_10, SetImageActivity.getBright(mSharedPreferences));
				mGamma = DEF.getInt(mSharedPreferences, DEF.KEY_PROFILE_GAMMA_10, SetImageActivity.getGamma(mSharedPreferences));
				mContrast = DEF.getInt(mSharedPreferences, DEF.KEY_PROFILE_CONTRAST_10, SetImageActivity.getContrast(mSharedPreferences));
				mHue = DEF.getInt(mSharedPreferences, DEF.KEY_PROFILE_HUE_10, SetImageActivity.getHue(mSharedPreferences));
				mSaturation = DEF.getInt(mSharedPreferences, DEF.KEY_PROFILE_SATURATION_10, SetImageActivity.getSaturation(mSharedPreferences));
				mRotate = DEF.getInt(mSharedPreferences, DEF.KEY_PROFILE_ROTATE_10, mRotate);
				mReverseOrderProfile = DEF.getBoolean(mSharedPreferences, DEF.KEY_PROFILE_REVERSE_10, mReverseOrder);
				mChgPageProfile = DEF.getBoolean(mSharedPreferences, DEF.KEY_PROFILE_CHGPAGE_10, SetImageText.getChgPage(mSharedPreferences));
				mPageWay = DEF.getInt(mSharedPreferences, DEF.KEY_PROFILE_PAGEWAY_10, SetImageActivity.getPageWay(mSharedPreferences));
				mScrlWay = DEF.getInt(mSharedPreferences, DEF.KEY_PROFILE_SCRLWAY_10, SetImageActivity.getScrlWay(mSharedPreferences));
				mTopSingle = DEF.getBoolean(mSharedPreferences, DEF.KEY_PROFILE_TOPSINGLE_10, SetImageActivity.getTopSingle(mSharedPreferences));
				mBkLight = DEF.getInt(mSharedPreferences, DEF.KEY_PROFILE_BKLIGHT_10, SetImageActivity.getBkLight(mSharedPreferences));
				mAlgoMode = DEF.getInt(mSharedPreferences, DEF.KEY_PROFILE_ALGOMODE_10, SetImageActivity.getAlgoMode(mSharedPreferences));
				mDispMode = DEF.getInt(mSharedPreferences, DEF.KEY_PROFILE_DISPMODE_10, SetImageActivity.getInitView(mSharedPreferences));
				mScaleMode = DEF.getInt(mSharedPreferences, DEF.KEY_PROFILE_SCALEMODE_10, SetImageActivity.getIniScale(mSharedPreferences));
				mMgnCut = DEF.getInt(mSharedPreferences, DEF.KEY_PROFILE_MGNCUT_10, SetImageActivity.getMgnCut(mSharedPreferences));
				mMgnCutColor = DEF.getInt(mSharedPreferences, DEF.KEY_PROFILE_MGNCUTCOLOR_10, SetImageActivity.getMgnCutColor(mSharedPreferences));
				mPinchScale = DEF.getInt(mSharedPreferences, DEF.KEY_PROFILE_PINCHSCALE_10, SetImageActivity.getPinScale(mSharedPreferences));
				mDisplayPosition = DEF.getInt(mSharedPreferences, DEF.KEY_PROFILE_DISPLAYPOSITION_10, SetImageActivity.getDisplayPosition(mSharedPreferences));
				mScrollMode = DEF.getInt(mSharedPreferences, DEF.KEY_PROFILE_SCROLLMODE_10, SetImageActivity.getScrollMode(mSharedPreferences));
				mKelvin = DEF.getInt(mSharedPreferences, DEF.KEY_PROFILE_KELVIN_10, SetImageActivity.getKelvin(mSharedPreferences));
				mCheckRgbLevel = DEF.getBoolean(mSharedPreferences, DEF.KEY_PROFILE_CHKRGBLEVEL_10, SetImageActivity.getCheckRgbLevel(mSharedPreferences));
				mRedLevel = DEF.getInt(mSharedPreferences, DEF.KEY_PROFILE_REDLEVEL_10, SetImageActivity.getRedLevel(mSharedPreferences));
				mGreenLevel = DEF.getInt(mSharedPreferences, DEF.KEY_PROFILE_GREENLEVEL_10, SetImageActivity.getGreenLevel(mSharedPreferences));
				mBlueLevel = DEF.getInt(mSharedPreferences, DEF.KEY_PROFILE_BLUELEVEL_10, SetImageActivity.getBlueLevel(mSharedPreferences));
				LoadExtFilter(mSharedPreferences, DEF.KEY_PROFILE_EXTFILTER_10);
				break;
		}
		if (mReverseOrder != mReverseOrderProfile) {
			// ページ逆順
			mReverseOrder = !mReverseOrder;
			mImageMgr.reverseOrder();
		}
		if (mChgPage != mChgPageProfile) {
			// 操作方向の入れ替え
			mChgPage = !mChgPage;
			mGuideView.setGuideSize(mClickArea, mTapPattern, mTapRate, mChgPage, mOldMenu);
		}
		mPinchScaleSel = mPinchScale;
		// 画面回転
		mImageView.setRotate(mRotate);
		// 画像と表示領域を比較してはみ出る量を算出
		setImageConfig();
		// ビットマップの読み込み
		setBitmapImage();
		// 表示のコンフィグレーション
		setViewConfig();
		// 画面サイズの更新
		mImageView.updateScreenSize();

		// 描画スレッド停止
		mImageView.lockDraw();
		synchronized (mImageView) {
			// スケーリング変更
			mImageMgr.setImageScale(mPinchScale);
			// イメージ拡大縮小
			ImageScaling();
		}
		// ビットマップを調整
		this.updateOverSize(true);
		// 描画スレッド開始
		mImageView.update(true);

		// バックライト設定
		float l = -1;
		if (mBkLight <= 10) {
			l = (float)mBkLight / 10;
		}
		WindowManager.LayoutParams lp = getWindow().getAttributes();
		lp.screenBrightness = l;
		getWindow().setAttributes(lp);
	}

	// プロファイルの削除
	private void DeleteProfile(int index) {
		Editor ed = mSharedPreferences.edit();
		switch (index) {
			case 0:
				if (mProfileWord[0].equals("")) {
					// 登録されていなければ戻る
					return;
				}
				mProfileWord[0] = "";
				ed.remove(DEF.KEY_PROFILE_WORD_01);
				ed.remove(DEF.KEY_PROFILE_GRAY_01);
				ed.remove(DEF.KEY_PROFILE_COLORING_01);
				ed.remove(DEF.KEY_PROFILE_INVERT_01);
				ed.remove(DEF.KEY_PROFILE_MOIRE_01);
				ed.remove(DEF.KEY_PROFILE_SHARPEN_01);
				ed.remove(DEF.KEY_PROFILE_BRIGHT_01);
				ed.remove(DEF.KEY_PROFILE_GAMMA_01);
				ed.remove(DEF.KEY_PROFILE_CONTRAST_01);
				ed.remove(DEF.KEY_PROFILE_HUE_01);
				ed.remove(DEF.KEY_PROFILE_SATURATION_01);
				ed.remove(DEF.KEY_PROFILE_ROTATE_01);
				ed.remove(DEF.KEY_PROFILE_REVERSE_01);
				ed.remove(DEF.KEY_PROFILE_CHGPAGE_01);
				ed.remove(DEF.KEY_PROFILE_PAGEWAY_01);
				ed.remove(DEF.KEY_PROFILE_SCRLWAY_01);
				ed.remove(DEF.KEY_PROFILE_TOPSINGLE_01);
				ed.remove(DEF.KEY_PROFILE_BKLIGHT_01);
				ed.remove(DEF.KEY_PROFILE_ALGOMODE_01);
				ed.remove(DEF.KEY_PROFILE_DISPMODE_01);
				ed.remove(DEF.KEY_PROFILE_SCALEMODE_01);
				ed.remove(DEF.KEY_PROFILE_MGNCUT_01);
				ed.remove(DEF.KEY_PROFILE_MGNCUTCOLOR_01);
				ed.remove(DEF.KEY_PROFILE_PINCHSCALE_01);
				ed.remove(DEF.KEY_PROFILE_DISPLAYPOSITION_01);
				ed.remove(DEF.KEY_PROFILE_SCROLLMODE_01);
				ed.remove(DEF.KEY_PROFILE_KELVIN_01);
				ed.remove(DEF.KEY_PROFILE_CHKRGBLEVEL_01);
				ed.remove(DEF.KEY_PROFILE_REDLEVEL_01);
				ed.remove(DEF.KEY_PROFILE_GREENLEVEL_01);
				ed.remove(DEF.KEY_PROFILE_BLUELEVEL_01);
				ed.remove(DEF.KEY_PROFILE_EXTFILTER_01);
				break;
			case 1:
				if (mProfileWord[1].equals("")) {
					// 登録されていなければ戻る
					return;
				}
				mProfileWord[1] = "";
				ed.remove(DEF.KEY_PROFILE_WORD_02);
				ed.remove(DEF.KEY_PROFILE_GRAY_02);
				ed.remove(DEF.KEY_PROFILE_COLORING_02);
				ed.remove(DEF.KEY_PROFILE_INVERT_02);
				ed.remove(DEF.KEY_PROFILE_MOIRE_02);
				ed.remove(DEF.KEY_PROFILE_SHARPEN_02);
				ed.remove(DEF.KEY_PROFILE_BRIGHT_02);
				ed.remove(DEF.KEY_PROFILE_GAMMA_02);
				ed.remove(DEF.KEY_PROFILE_CONTRAST_02);
				ed.remove(DEF.KEY_PROFILE_HUE_02);
				ed.remove(DEF.KEY_PROFILE_SATURATION_02);
				ed.remove(DEF.KEY_PROFILE_ROTATE_02);
				ed.remove(DEF.KEY_PROFILE_REVERSE_02);
				ed.remove(DEF.KEY_PROFILE_CHGPAGE_02);
				ed.remove(DEF.KEY_PROFILE_PAGEWAY_02);
				ed.remove(DEF.KEY_PROFILE_SCRLWAY_02);
				ed.remove(DEF.KEY_PROFILE_TOPSINGLE_02);
				ed.remove(DEF.KEY_PROFILE_BKLIGHT_02);
				ed.remove(DEF.KEY_PROFILE_ALGOMODE_02);
				ed.remove(DEF.KEY_PROFILE_DISPMODE_02);
				ed.remove(DEF.KEY_PROFILE_SCALEMODE_02);
				ed.remove(DEF.KEY_PROFILE_MGNCUT_02);
				ed.remove(DEF.KEY_PROFILE_MGNCUTCOLOR_02);
				ed.remove(DEF.KEY_PROFILE_PINCHSCALE_02);
				ed.remove(DEF.KEY_PROFILE_DISPLAYPOSITION_02);
				ed.remove(DEF.KEY_PROFILE_SCROLLMODE_02);
				ed.remove(DEF.KEY_PROFILE_KELVIN_02);
				ed.remove(DEF.KEY_PROFILE_CHKRGBLEVEL_02);
				ed.remove(DEF.KEY_PROFILE_REDLEVEL_02);
				ed.remove(DEF.KEY_PROFILE_GREENLEVEL_02);
				ed.remove(DEF.KEY_PROFILE_BLUELEVEL_02);
				ed.remove(DEF.KEY_PROFILE_EXTFILTER_02);
				break;
			case 2:
				if (mProfileWord[2].equals("")) {
					// 登録されていなければ戻る
					return;
				}
				mProfileWord[2] = "";
				ed.remove(DEF.KEY_PROFILE_WORD_03);
				ed.remove(DEF.KEY_PROFILE_GRAY_03);
				ed.remove(DEF.KEY_PROFILE_COLORING_03);
				ed.remove(DEF.KEY_PROFILE_INVERT_03);
				ed.remove(DEF.KEY_PROFILE_MOIRE_03);
				ed.remove(DEF.KEY_PROFILE_SHARPEN_03);
				ed.remove(DEF.KEY_PROFILE_BRIGHT_03);
				ed.remove(DEF.KEY_PROFILE_GAMMA_03);
				ed.remove(DEF.KEY_PROFILE_CONTRAST_03);
				ed.remove(DEF.KEY_PROFILE_HUE_03);
				ed.remove(DEF.KEY_PROFILE_SATURATION_03);
				ed.remove(DEF.KEY_PROFILE_ROTATE_03);
				ed.remove(DEF.KEY_PROFILE_REVERSE_03);
				ed.remove(DEF.KEY_PROFILE_CHGPAGE_03);
				ed.remove(DEF.KEY_PROFILE_PAGEWAY_03);
				ed.remove(DEF.KEY_PROFILE_SCRLWAY_03);
				ed.remove(DEF.KEY_PROFILE_TOPSINGLE_03);
				ed.remove(DEF.KEY_PROFILE_BKLIGHT_03);
				ed.remove(DEF.KEY_PROFILE_ALGOMODE_03);
				ed.remove(DEF.KEY_PROFILE_DISPMODE_03);
				ed.remove(DEF.KEY_PROFILE_SCALEMODE_03);
				ed.remove(DEF.KEY_PROFILE_MGNCUT_03);
				ed.remove(DEF.KEY_PROFILE_MGNCUTCOLOR_03);
				ed.remove(DEF.KEY_PROFILE_PINCHSCALE_03);
				ed.remove(DEF.KEY_PROFILE_DISPLAYPOSITION_03);
				ed.remove(DEF.KEY_PROFILE_SCROLLMODE_03);
				ed.remove(DEF.KEY_PROFILE_KELVIN_03);
				ed.remove(DEF.KEY_PROFILE_CHKRGBLEVEL_03);
				ed.remove(DEF.KEY_PROFILE_REDLEVEL_03);
				ed.remove(DEF.KEY_PROFILE_GREENLEVEL_03);
				ed.remove(DEF.KEY_PROFILE_BLUELEVEL_03);
				ed.remove(DEF.KEY_PROFILE_EXTFILTER_03);
				break;
			case 3:
				if (mProfileWord[3].equals("")) {
					// 登録されていなければ戻る
					return;
				}
				mProfileWord[3] = "";
				ed.remove(DEF.KEY_PROFILE_WORD_04);
				ed.remove(DEF.KEY_PROFILE_GRAY_04);
				ed.remove(DEF.KEY_PROFILE_COLORING_04);
				ed.remove(DEF.KEY_PROFILE_INVERT_04);
				ed.remove(DEF.KEY_PROFILE_MOIRE_04);
				ed.remove(DEF.KEY_PROFILE_SHARPEN_04);
				ed.remove(DEF.KEY_PROFILE_BRIGHT_04);
				ed.remove(DEF.KEY_PROFILE_GAMMA_04);
				ed.remove(DEF.KEY_PROFILE_CONTRAST_04);
				ed.remove(DEF.KEY_PROFILE_HUE_04);
				ed.remove(DEF.KEY_PROFILE_SATURATION_04);
				ed.remove(DEF.KEY_PROFILE_ROTATE_04);
				ed.remove(DEF.KEY_PROFILE_REVERSE_04);
				ed.remove(DEF.KEY_PROFILE_CHGPAGE_04);
				ed.remove(DEF.KEY_PROFILE_PAGEWAY_04);
				ed.remove(DEF.KEY_PROFILE_SCRLWAY_04);
				ed.remove(DEF.KEY_PROFILE_TOPSINGLE_04);
				ed.remove(DEF.KEY_PROFILE_BKLIGHT_04);
				ed.remove(DEF.KEY_PROFILE_ALGOMODE_04);
				ed.remove(DEF.KEY_PROFILE_DISPMODE_04);
				ed.remove(DEF.KEY_PROFILE_SCALEMODE_04);
				ed.remove(DEF.KEY_PROFILE_MGNCUT_04);
				ed.remove(DEF.KEY_PROFILE_MGNCUTCOLOR_04);
				ed.remove(DEF.KEY_PROFILE_PINCHSCALE_04);
				ed.remove(DEF.KEY_PROFILE_DISPLAYPOSITION_04);
				ed.remove(DEF.KEY_PROFILE_SCROLLMODE_04);
				ed.remove(DEF.KEY_PROFILE_KELVIN_04);
				ed.remove(DEF.KEY_PROFILE_CHKRGBLEVEL_04);
				ed.remove(DEF.KEY_PROFILE_REDLEVEL_04);
				ed.remove(DEF.KEY_PROFILE_GREENLEVEL_04);
				ed.remove(DEF.KEY_PROFILE_BLUELEVEL_04);
				ed.remove(DEF.KEY_PROFILE_EXTFILTER_04);
				break;
			case 4:
				if (mProfileWord[4].equals("")) {
					// 登録されていなければ戻る
					return;
				}
				mProfileWord[4] = "";
				ed.remove(DEF.KEY_PROFILE_WORD_05);
				ed.remove(DEF.KEY_PROFILE_GRAY_05);
				ed.remove(DEF.KEY_PROFILE_COLORING_05);
				ed.remove(DEF.KEY_PROFILE_INVERT_05);
				ed.remove(DEF.KEY_PROFILE_MOIRE_05);
				ed.remove(DEF.KEY_PROFILE_SHARPEN_05);
				ed.remove(DEF.KEY_PROFILE_BRIGHT_05);
				ed.remove(DEF.KEY_PROFILE_GAMMA_05);
				ed.remove(DEF.KEY_PROFILE_CONTRAST_05);
				ed.remove(DEF.KEY_PROFILE_HUE_05);
				ed.remove(DEF.KEY_PROFILE_SATURATION_05);
				ed.remove(DEF.KEY_PROFILE_ROTATE_05);
				ed.remove(DEF.KEY_PROFILE_REVERSE_05);
				ed.remove(DEF.KEY_PROFILE_CHGPAGE_05);
				ed.remove(DEF.KEY_PROFILE_PAGEWAY_05);
				ed.remove(DEF.KEY_PROFILE_SCRLWAY_05);
				ed.remove(DEF.KEY_PROFILE_TOPSINGLE_05);
				ed.remove(DEF.KEY_PROFILE_BKLIGHT_05);
				ed.remove(DEF.KEY_PROFILE_ALGOMODE_05);
				ed.remove(DEF.KEY_PROFILE_DISPMODE_05);
				ed.remove(DEF.KEY_PROFILE_SCALEMODE_05);
				ed.remove(DEF.KEY_PROFILE_MGNCUT_05);
				ed.remove(DEF.KEY_PROFILE_MGNCUTCOLOR_05);
				ed.remove(DEF.KEY_PROFILE_PINCHSCALE_05);
				ed.remove(DEF.KEY_PROFILE_DISPLAYPOSITION_05);
				ed.remove(DEF.KEY_PROFILE_SCROLLMODE_05);
				ed.remove(DEF.KEY_PROFILE_KELVIN_05);
				ed.remove(DEF.KEY_PROFILE_CHKRGBLEVEL_05);
				ed.remove(DEF.KEY_PROFILE_REDLEVEL_05);
				ed.remove(DEF.KEY_PROFILE_GREENLEVEL_05);
				ed.remove(DEF.KEY_PROFILE_BLUELEVEL_05);
				ed.remove(DEF.KEY_PROFILE_EXTFILTER_05);
				break;
			case 5:
				if (mProfileWord[5].equals("")) {
					// 登録されていなければ戻る
					return;
				}
				mProfileWord[5] = "";
				ed.remove(DEF.KEY_PROFILE_WORD_06);
				ed.remove(DEF.KEY_PROFILE_GRAY_06);
				ed.remove(DEF.KEY_PROFILE_COLORING_06);
				ed.remove(DEF.KEY_PROFILE_INVERT_06);
				ed.remove(DEF.KEY_PROFILE_MOIRE_06);
				ed.remove(DEF.KEY_PROFILE_SHARPEN_06);
				ed.remove(DEF.KEY_PROFILE_BRIGHT_06);
				ed.remove(DEF.KEY_PROFILE_GAMMA_06);
				ed.remove(DEF.KEY_PROFILE_CONTRAST_06);
				ed.remove(DEF.KEY_PROFILE_HUE_06);
				ed.remove(DEF.KEY_PROFILE_SATURATION_06);
				ed.remove(DEF.KEY_PROFILE_ROTATE_06);
				ed.remove(DEF.KEY_PROFILE_REVERSE_06);
				ed.remove(DEF.KEY_PROFILE_CHGPAGE_06);
				ed.remove(DEF.KEY_PROFILE_PAGEWAY_06);
				ed.remove(DEF.KEY_PROFILE_SCRLWAY_06);
				ed.remove(DEF.KEY_PROFILE_TOPSINGLE_06);
				ed.remove(DEF.KEY_PROFILE_BKLIGHT_06);
				ed.remove(DEF.KEY_PROFILE_ALGOMODE_06);
				ed.remove(DEF.KEY_PROFILE_DISPMODE_06);
				ed.remove(DEF.KEY_PROFILE_SCALEMODE_06);
				ed.remove(DEF.KEY_PROFILE_MGNCUT_06);
				ed.remove(DEF.KEY_PROFILE_MGNCUTCOLOR_06);
				ed.remove(DEF.KEY_PROFILE_PINCHSCALE_06);
				ed.remove(DEF.KEY_PROFILE_DISPLAYPOSITION_06);
				ed.remove(DEF.KEY_PROFILE_SCROLLMODE_06);
				ed.remove(DEF.KEY_PROFILE_KELVIN_06);
				ed.remove(DEF.KEY_PROFILE_CHKRGBLEVEL_06);
				ed.remove(DEF.KEY_PROFILE_REDLEVEL_06);
				ed.remove(DEF.KEY_PROFILE_GREENLEVEL_06);
				ed.remove(DEF.KEY_PROFILE_BLUELEVEL_06);
				ed.remove(DEF.KEY_PROFILE_EXTFILTER_06);
				break;
			case 6:
				if (mProfileWord[6].equals("")) {
					// 登録されていなければ戻る
					return;
				}
				mProfileWord[6] = "";
				ed.remove(DEF.KEY_PROFILE_WORD_07);
				ed.remove(DEF.KEY_PROFILE_GRAY_07);
				ed.remove(DEF.KEY_PROFILE_COLORING_07);
				ed.remove(DEF.KEY_PROFILE_INVERT_07);
				ed.remove(DEF.KEY_PROFILE_MOIRE_07);
				ed.remove(DEF.KEY_PROFILE_SHARPEN_07);
				ed.remove(DEF.KEY_PROFILE_BRIGHT_07);
				ed.remove(DEF.KEY_PROFILE_GAMMA_07);
				ed.remove(DEF.KEY_PROFILE_CONTRAST_07);
				ed.remove(DEF.KEY_PROFILE_HUE_07);
				ed.remove(DEF.KEY_PROFILE_SATURATION_07);
				ed.remove(DEF.KEY_PROFILE_ROTATE_07);
				ed.remove(DEF.KEY_PROFILE_REVERSE_07);
				ed.remove(DEF.KEY_PROFILE_CHGPAGE_07);
				ed.remove(DEF.KEY_PROFILE_PAGEWAY_07);
				ed.remove(DEF.KEY_PROFILE_SCRLWAY_07);
				ed.remove(DEF.KEY_PROFILE_TOPSINGLE_07);
				ed.remove(DEF.KEY_PROFILE_BKLIGHT_07);
				ed.remove(DEF.KEY_PROFILE_ALGOMODE_07);
				ed.remove(DEF.KEY_PROFILE_DISPMODE_07);
				ed.remove(DEF.KEY_PROFILE_SCALEMODE_07);
				ed.remove(DEF.KEY_PROFILE_MGNCUT_07);
				ed.remove(DEF.KEY_PROFILE_MGNCUTCOLOR_07);
				ed.remove(DEF.KEY_PROFILE_PINCHSCALE_07);
				ed.remove(DEF.KEY_PROFILE_DISPLAYPOSITION_07);
				ed.remove(DEF.KEY_PROFILE_SCROLLMODE_07);
				ed.remove(DEF.KEY_PROFILE_KELVIN_07);
				ed.remove(DEF.KEY_PROFILE_CHKRGBLEVEL_07);
				ed.remove(DEF.KEY_PROFILE_REDLEVEL_07);
				ed.remove(DEF.KEY_PROFILE_GREENLEVEL_07);
				ed.remove(DEF.KEY_PROFILE_BLUELEVEL_07);
				ed.remove(DEF.KEY_PROFILE_EXTFILTER_07);
				break;
			case 7:
				if (mProfileWord[7].equals("")) {
					// 登録されていなければ戻る
					return;
				}
				mProfileWord[7] = "";
				ed.remove(DEF.KEY_PROFILE_WORD_08);
				ed.remove(DEF.KEY_PROFILE_GRAY_08);
				ed.remove(DEF.KEY_PROFILE_COLORING_08);
				ed.remove(DEF.KEY_PROFILE_INVERT_08);
				ed.remove(DEF.KEY_PROFILE_MOIRE_08);
				ed.remove(DEF.KEY_PROFILE_SHARPEN_08);
				ed.remove(DEF.KEY_PROFILE_BRIGHT_08);
				ed.remove(DEF.KEY_PROFILE_GAMMA_08);
				ed.remove(DEF.KEY_PROFILE_CONTRAST_08);
				ed.remove(DEF.KEY_PROFILE_HUE_08);
				ed.remove(DEF.KEY_PROFILE_SATURATION_08);
				ed.remove(DEF.KEY_PROFILE_ROTATE_08);
				ed.remove(DEF.KEY_PROFILE_REVERSE_08);
				ed.remove(DEF.KEY_PROFILE_CHGPAGE_08);
				ed.remove(DEF.KEY_PROFILE_PAGEWAY_08);
				ed.remove(DEF.KEY_PROFILE_SCRLWAY_08);
				ed.remove(DEF.KEY_PROFILE_TOPSINGLE_08);
				ed.remove(DEF.KEY_PROFILE_BKLIGHT_08);
				ed.remove(DEF.KEY_PROFILE_ALGOMODE_08);
				ed.remove(DEF.KEY_PROFILE_DISPMODE_08);
				ed.remove(DEF.KEY_PROFILE_SCALEMODE_08);
				ed.remove(DEF.KEY_PROFILE_MGNCUT_08);
				ed.remove(DEF.KEY_PROFILE_MGNCUTCOLOR_08);
				ed.remove(DEF.KEY_PROFILE_PINCHSCALE_08);
				ed.remove(DEF.KEY_PROFILE_DISPLAYPOSITION_08);
				ed.remove(DEF.KEY_PROFILE_SCROLLMODE_08);
				ed.remove(DEF.KEY_PROFILE_KELVIN_08);
				ed.remove(DEF.KEY_PROFILE_CHKRGBLEVEL_08);
				ed.remove(DEF.KEY_PROFILE_REDLEVEL_08);
				ed.remove(DEF.KEY_PROFILE_GREENLEVEL_08);
				ed.remove(DEF.KEY_PROFILE_BLUELEVEL_08);
				ed.remove(DEF.KEY_PROFILE_EXTFILTER_08);
				break;
			case 8:
				if (mProfileWord[8].equals("")) {
					// 登録されていなければ戻る
					return;
				}
				mProfileWord[8] = "";
				ed.remove(DEF.KEY_PROFILE_WORD_09);
				ed.remove(DEF.KEY_PROFILE_GRAY_09);
				ed.remove(DEF.KEY_PROFILE_COLORING_09);
				ed.remove(DEF.KEY_PROFILE_INVERT_09);
				ed.remove(DEF.KEY_PROFILE_MOIRE_09);
				ed.remove(DEF.KEY_PROFILE_SHARPEN_09);
				ed.remove(DEF.KEY_PROFILE_BRIGHT_09);
				ed.remove(DEF.KEY_PROFILE_GAMMA_09);
				ed.remove(DEF.KEY_PROFILE_CONTRAST_09);
				ed.remove(DEF.KEY_PROFILE_HUE_09);
				ed.remove(DEF.KEY_PROFILE_SATURATION_09);
				ed.remove(DEF.KEY_PROFILE_ROTATE_09);
				ed.remove(DEF.KEY_PROFILE_REVERSE_09);
				ed.remove(DEF.KEY_PROFILE_CHGPAGE_09);
				ed.remove(DEF.KEY_PROFILE_PAGEWAY_09);
				ed.remove(DEF.KEY_PROFILE_SCRLWAY_09);
				ed.remove(DEF.KEY_PROFILE_TOPSINGLE_09);
				ed.remove(DEF.KEY_PROFILE_BKLIGHT_09);
				ed.remove(DEF.KEY_PROFILE_ALGOMODE_09);
				ed.remove(DEF.KEY_PROFILE_DISPMODE_09);
				ed.remove(DEF.KEY_PROFILE_SCALEMODE_09);
				ed.remove(DEF.KEY_PROFILE_MGNCUT_09);
				ed.remove(DEF.KEY_PROFILE_MGNCUTCOLOR_09);
				ed.remove(DEF.KEY_PROFILE_PINCHSCALE_09);
				ed.remove(DEF.KEY_PROFILE_DISPLAYPOSITION_09);
				ed.remove(DEF.KEY_PROFILE_SCROLLMODE_09);
				ed.remove(DEF.KEY_PROFILE_KELVIN_09);
				ed.remove(DEF.KEY_PROFILE_CHKRGBLEVEL_09);
				ed.remove(DEF.KEY_PROFILE_REDLEVEL_09);
				ed.remove(DEF.KEY_PROFILE_GREENLEVEL_09);
				ed.remove(DEF.KEY_PROFILE_BLUELEVEL_09);
				ed.remove(DEF.KEY_PROFILE_EXTFILTER_09);
				break;
			case 9:
				if (mProfileWord[9].equals("")) {
					// 登録されていなければ戻る
					return;
				}
				mProfileWord[9] = "";
				ed.remove(DEF.KEY_PROFILE_WORD_10);
				ed.remove(DEF.KEY_PROFILE_GRAY_10);
				ed.remove(DEF.KEY_PROFILE_COLORING_10);
				ed.remove(DEF.KEY_PROFILE_INVERT_10);
				ed.remove(DEF.KEY_PROFILE_MOIRE_10);
				ed.remove(DEF.KEY_PROFILE_SHARPEN_10);
				ed.remove(DEF.KEY_PROFILE_BRIGHT_10);
				ed.remove(DEF.KEY_PROFILE_GAMMA_10);
				ed.remove(DEF.KEY_PROFILE_CONTRAST_10);
				ed.remove(DEF.KEY_PROFILE_HUE_10);
				ed.remove(DEF.KEY_PROFILE_SATURATION_10);
				ed.remove(DEF.KEY_PROFILE_ROTATE_10);
				ed.remove(DEF.KEY_PROFILE_REVERSE_10);
				ed.remove(DEF.KEY_PROFILE_CHGPAGE_10);
				ed.remove(DEF.KEY_PROFILE_PAGEWAY_10);
				ed.remove(DEF.KEY_PROFILE_SCRLWAY_10);
				ed.remove(DEF.KEY_PROFILE_TOPSINGLE_10);
				ed.remove(DEF.KEY_PROFILE_BKLIGHT_10);
				ed.remove(DEF.KEY_PROFILE_ALGOMODE_10);
				ed.remove(DEF.KEY_PROFILE_DISPMODE_10);
				ed.remove(DEF.KEY_PROFILE_SCALEMODE_10);
				ed.remove(DEF.KEY_PROFILE_MGNCUT_10);
				ed.remove(DEF.KEY_PROFILE_MGNCUTCOLOR_10);
				ed.remove(DEF.KEY_PROFILE_PINCHSCALE_10);
				ed.remove(DEF.KEY_PROFILE_DISPLAYPOSITION_10);
				ed.remove(DEF.KEY_PROFILE_SCROLLMODE_10);
				ed.remove(DEF.KEY_PROFILE_KELVIN_10);
				ed.remove(DEF.KEY_PROFILE_CHKRGBLEVEL_10);
				ed.remove(DEF.KEY_PROFILE_REDLEVEL_10);
				ed.remove(DEF.KEY_PROFILE_GREENLEVEL_10);
				ed.remove(DEF.KEY_PROFILE_BLUELEVEL_10);
				ed.remove(DEF.KEY_PROFILE_EXTFILTER_10);
				break;
		}
		ed.apply();
	}

	public static void UpdateTouchPanelData() {
		if (mImageView != null) {
			mImageView.ViewTapSw(true);
		}
	}

	private void showFloatingIconDialog(int command_id) {
		int logLevel = Logcat.LOG_LEVEL_WARN;
		Logcat.d(logLevel, "開始します.");

		if (mFloatingIconDialog != null) {
			return;
		}
		mFloatingIconSetting = true;
		mFloatingIconDialog = new FloatingIconDialog(this, R.style.MyDialog, command_id, false, this, mHandler);

		mFloatingIconDialog.setConfig(mFloatingIconDirectionMode, mFloatingIconSize, mFloatingIconHorizontal, mFloatingIconVertical, mFloatingIconTransparency, mFloatingIconEnable, mFloatingIconBarGrip, mFloatingIconWrap, mFloatingIconWrapDirection, mFloatingIconToolChip);
		mFloatingIconDialog.setFloatingIconListner(new FloatingIconListenerInterface() {
			@Override
			public void onButtonSelect(int select, int size, int horizontal, int vertical, int transparency, int directionmode, boolean enable, boolean bargrip, boolean wrap, int wrapdirection, boolean toolchip) {
				// 選択状態を通知
				boolean ischange = false;
				// 変更があるかを確認(適用後のキャンセルの場合も含む)
				if (mFloatingIconSize != size || mFloatingIconHorizontal != horizontal || mFloatingIconVertical != vertical || mFloatingIconTransparency != transparency || mFloatingIconDirectionMode != directionmode || mFloatingIconEnable != enable || mFloatingIconBarGrip != bargrip || mFloatingIconWrap != wrap || mFloatingIconWrapDirection != wrapdirection || mFloatingIconToolChip != toolchip) {
					ischange = true;
				}
				mFloatingIconSize = size;
				mFloatingIconHorizontal = horizontal;
				mFloatingIconVertical = vertical;
				mFloatingIconTransparency = transparency;
				mFloatingIconDirectionMode = directionmode;
				mFloatingIconEnable = enable;
				mFloatingIconBarGrip = bargrip;
				mFloatingIconWrap = wrap;
				mFloatingIconWrapDirection = wrapdirection;
				mFloatingIconToolChip = toolchip;
				// 戻す場合にも表示更新を適用
				AddButton(layout, mActivity);
				if (ischange) {
					// 変更があった場合
					// 設定を保存
					Editor ed = mSharedPreferences.edit();
					ed.putInt(DEF.KEY_FLOATINGICONSIZE, mFloatingIconSize);
					ed.putInt(DEF.KEY_FLOATINGICONHORIZENTIAL, mFloatingIconHorizontal);
					ed.putInt(DEF.KEY_FLOATINGICONVIRTICAL, mFloatingIconVertical);
					ed.putInt(DEF.KEY_FLOATINGICONTRANSPARENCY, mFloatingIconTransparency);
					ed.putInt(DEF.KEY_FLOATINGICONDIRECTIONMODE, mFloatingIconDirectionMode);
					ed.putBoolean(DEF.KEY_FLOATINGICONENABLE, mFloatingIconEnable);
					ed.putBoolean(DEF.KEY_FLOATINGICONBARGRIP, mFloatingIconBarGrip);
					ed.putBoolean(DEF.KEY_FLOATINGICONWRAP, mFloatingIconWrap);
					ed.putInt(DEF.KEY_FLOATINGICONWRAPDIRECTION, mFloatingIconWrapDirection);
					ed.putBoolean(DEF.KEY_FLOATINGICONTOOLCHIP, mFloatingIconToolChip);
					ed.apply();
				}
			}

			@Override
			public void onClose() {
				// 終了
				mFloatingIconSetting = false;
				mFloatingIconDialog = null;
				// 終了の場合にも表示更新を適用
				AddButton(layout, mActivity);
			}
		});
		mFloatingIconDialog.show(getSupportFragmentManager(), TabDialogFragment.class.getSimpleName());
	}

	// dpをピクセルへ変換
	private int dpToPx(int dpValue) {
		float density = getResources().getDisplayMetrics().density;
		return (int) (dpValue * density + 0.5f);
	}

	// 折り返しと位置を計算する共通ヘルパーメソッド
	private int[] calculateIconPosition(int i, int baseLeft, int baseTop, int sizeInPx, int handleThickness, int cx, int cy) {
		int targetLeft = baseLeft;
		int targetTop = baseTop;
		// ナビゲーションバー等の安全マージン
		int safeMarginBottom = dpToPx(48);
		int effectiveCy = Math.max(cy - safeMarginBottom, sizeInPx);

		if (mFloatingIconDirectionMode == 0) {
			// 縦方向モード
			if (mFloatingIconWrap) {
				// 折り返しが有効な場合
				int availableHeightForCols = effectiveCy - baseTop;
				int maxPerCol = Math.max(1, availableHeightForCols / sizeInPx);
				if (mFloatingIconBarGrip) {
					// グリップがある場合
					if (i == 0) {
						targetLeft = baseLeft;
						targetTop = baseTop;
					}
					else {
						// 画面下端を超える場合の折り返し計算
						int itemIndex = i - 1;
						int colIndex = itemIndex / maxPerCol;
						int rowIndex = itemIndex % maxPerCol;
						targetTop = baseTop + handleThickness + (rowIndex * sizeInPx);
						// 列の折り返し方向(0: 右側へ新しい列, 1: 左側へ新しい列)
						if (mFloatingIconWrapDirection == 0) {
							targetLeft = baseLeft + (colIndex * sizeInPx);
						}
						else {
							targetLeft = baseLeft - (colIndex * sizeInPx);
						}
					}
				}
				else {
					// 画面下端を超える場合の折り返し計算
					int colIndex = i / maxPerCol;
					int rowIndex = i % maxPerCol;
					targetTop = baseTop + (rowIndex * sizeInPx);
					// 列の折り返し方向(0: 右側へ新しい列, 1: 左側へ新しい列)
					if (mFloatingIconWrapDirection == 0) {
						targetLeft = baseLeft + (colIndex * sizeInPx);
					}
					else {
						targetLeft = baseLeft - (colIndex * sizeInPx);
					}
				}
			}
			else {
				// 折り返しが無効な場合(一直線に縦に並べる)
				if (mFloatingIconBarGrip) {
					if (i == 0) {
						targetTop = baseTop;
						targetLeft = baseLeft;
					}
					else {
						targetTop = baseTop + handleThickness + (i - 1) * sizeInPx;
						targetLeft = baseLeft;
					}
				}
				else {
					targetTop = baseTop + i * sizeInPx;
					targetLeft = baseLeft;
				}
			}
		}
		else {
			// 横方向モード
			if (mFloatingIconWrap) {
				// 折り返しが有効な場合
				int availableWidthForRows = cx - baseLeft;
				int maxPerRow = Math.max(1, availableWidthForRows / sizeInPx);
				if (mFloatingIconBarGrip) {
					// グリップがある場合
					if (i == 0) {
						targetLeft = baseLeft;
						targetTop = baseTop;
					}
					else {
						// 画面右端を超える場合の折り返し計算
						int itemIndex = i - 1;
						int rowIndex = itemIndex / maxPerRow;
						int colIndex = itemIndex % maxPerRow;
						targetLeft = baseLeft + handleThickness + (colIndex * sizeInPx);
						// 行の折り返し方向(0: 下側へ新しい行, 1: 上側へ新しい行)
						if (mFloatingIconWrapDirection == 0) {
							targetTop = baseTop + (rowIndex * sizeInPx);
						}
						else {
							targetTop = baseTop - (rowIndex * sizeInPx);
						}
					}
				}
				else {
					// 画面右端を超える場合の折り返し計算
					int rowIndex = i / maxPerRow;
					int colIndex = i % maxPerRow;
					targetLeft = baseLeft + (colIndex * sizeInPx);
					// 行の折り返し方向(0: 下側へ新しい行, 1: 上側へ新しい行)
					if (mFloatingIconWrapDirection == 0) {
						targetTop = baseTop + (rowIndex * sizeInPx);
					}
					else {
						targetTop = baseTop - (rowIndex * sizeInPx);
					}
				}
			}
			else {
				// 折り返しが無効な場合(一直線に横に並べる)
				if (mFloatingIconBarGrip) {
					if (i == 0) {
						targetLeft = baseLeft;
						targetTop = baseTop;
					}
					else {
						targetLeft = baseLeft + handleThickness + (i - 1) * sizeInPx;
						targetTop = baseTop;
					}
				}
				else {
					targetLeft = baseLeft + i * sizeInPx;
					targetTop = baseTop;
				}
			}
		}
		return new int[] { targetLeft, targetTop };
	}
	// フローティングアイコンをセット
	public void AddButton(FrameLayout layout, AppCompatActivity activity) {
		if (mFloatingIconCursorSw) {
			// 十字アイコンの設定中はフローティングアイコンをセットしない
			PutViewFloatingIconCursorNow();
			return;
		}
		// レイアウトの領域を準備
		FrameLayout.LayoutParams[] iconParamsAll;
		// アイコンの数を取得
		int length = FloatingIconEditDialog.GetStatusLength(this);
		// グリップが有効の場合はアイコンの数を1増やす
		length = (mFloatingIconBarGrip) ? length + 1 : length;
		iconParamsAll = new FrameLayout.LayoutParams[length];
		// アイコンのサイズをdpで指定
		// 16ドットと空白×2だけ確保する
		int sizeInPx = dpToPx(mFloatingIconSize + 10 + 16);
		// アイコンの間に空白を入れる
		int paddingInPx = dpToPx(5);
		// アイコンの色を取得
		int forecolor = SetFileColorActivity.getFifColor(mSharedPreferences);
		// アイコンの背景色を取得
		int backcolor = (int)((100 - (float)mFloatingIconTransparency) / 100 * 255) << 24 | SetFileColorActivity.getFibColor(mSharedPreferences) & 0xFFFFFF;
		// アイコンの表示開始位置を設定
		int cx = mImageView.getWidth();
		int cy = mImageView.getHeight();
		// 画面外の表示開始位置になるのを防止するためアイコン1つ分の領域を確保する
		int heightmargin;
		int widthmargin;
		if (mFloatingIconSetting) {
			// フローティングアイコンの設定中はダイアログの値を参照する
			heightmargin = (int)((float)((cy - sizeInPx) * FloatingIconDialog.GetVertical()) / 100);
			widthmargin = (int)((float)((cx - sizeInPx) * FloatingIconDialog.GetHorizontal()) / 100);
		}
		else {
			heightmargin = (int)((float)((cy - sizeInPx) * mFloatingIconVertical) / 100);
			widthmargin = (int)((float)((cx - sizeInPx) * mFloatingIconHorizontal) / 100);
		}
		// 設定を取得
		boolean[] mStates = FloatingIconEditDialog.loadToolbarState(this);
		// 以前に表示していたフローティングアイコンを消す
		// 範囲外をアクセスする可能性があるためtry～catchで囲む
		try {
			for (int i = 0; i < FloatingIconEditDialog.COMMAND_DRAWABLE.length; i++) {
				if (imageButtons[i] != null) {
					imageButtons[i].setVisibility(View.GONE);
				}
			}
		}
		catch (Exception e) {
		}
		// アイコンの数だけ領域を確保
		imageButtons = new ImageButton[length];

		if (mFloatingIconEnable) {
			// フローティングアイコンが有効の場合
			ViewGroup.LayoutParams layoutParams;
			 // つまみの太さ(通常サイズの1/2)
			int handleThickness = sizeInPx / 2;
			// フローティングアイコンを描画
			for (int i = 0; i < length; i++) {
				iconParamsAll[i] = new FrameLayout.LayoutParams(
					FrameLayout.LayoutParams.WRAP_CONTENT,
					FrameLayout.LayoutParams.WRAP_CONTENT
				);
				iconParamsAll[i].gravity = Gravity.TOP | Gravity.LEFT;
				// 共通の折り返し位置計算メソッドを利用
				int[] coords = calculateIconPosition(i, widthmargin, heightmargin, sizeInPx, handleThickness, cx, cy);
				iconParamsAll[i].leftMargin = coords[0];
				iconParamsAll[i].topMargin = coords[1];
				imageButtons[i] = new ImageButton(activity);
				// 色と座標を設定
				imageButtons[i].setColorFilter(forecolor);
				imageButtons[i].setBackgroundColor(backcolor);
				imageButtons[i].setLayoutParams(iconParamsAll[i]);
				layout.addView(imageButtons[i]);
				// レイアウトを取得
				layoutParams = imageButtons[i].getLayoutParams();
				// リサイズのピクセル数を設定
				if (mFloatingIconBarGrip) {
					// グリップが有効の場合
					if (i == 0) {
						// 移動ボタン(つまみ)のサイズ個別設定
						if (mFloatingIconDirectionMode == 0) {
							// 縦表示モード：幅は通常、高さのみ細く
							layoutParams.width = sizeInPx;
							layoutParams.height = handleThickness;
						}
						else {
							// 横表示モード：幅のみ細く、高さは通常
							layoutParams.width = handleThickness;
							layoutParams.height = sizeInPx;
						}
					}
					else {
						// 通常の機能アイコンサイズ
						layoutParams.width = sizeInPx;
						layoutParams.height = sizeInPx;
					}
				}
				else {
					layoutParams.width = sizeInPx;
					layoutParams.height = sizeInPx;
				}
				// 余白を設定
				imageButtons[i].setPadding(paddingInPx, paddingInPx, paddingInPx, paddingInPx);
				imageButtons[i].setLayoutParams(layoutParams);
				// アイコンをリサイズする
				imageButtons[i].setScaleType(ImageButton.ScaleType.FIT_XY);
			}
			String[] tooltipLabels = new String[length];
			mCurrentTooltipLabels = new String[length];
			if (mFloatingIconBarGrip) {
				tooltipLabels[0] = "";
			}
			// グリップが有効の場合は1から始める
			int count = (mFloatingIconBarGrip) ? 1 : 0;
			// 設定を取得
			int[] mIndex = FloatingIconEditDialog.loadToolbarIndex(this);
			for (int i = 0; i < FloatingIconEditDialog.COMMAND_DRAWABLE.length; i++) {
				int finali = mIndex[i];
				if (mStates[mIndex[i]] && mFloatingIconEnable) {
					tooltipLabels[count] = getFloatingIconTooltipText(finali);
					// フローティングアイコンの画像を登録
					imageButtons[count].setImageResource(FloatingIconEditDialog.COMMAND_DRAWABLE[mIndex[i]]);
					mCurrentTooltipLabels[count] = tooltipLabels[count];
					// フローティングアイコンのクリックイベントを実行
		            imageButtons[count].setOnClickListener(v -> {
						Message message = new Message();
						message.what = DEF.HMSG_EVENT_FLOATINGICON;
						message.arg1 = finali;
						mHandler.sendMessage(message);
					});
					imageButtons[count].setOnTouchListener((v, event) -> {
						// ツールチップの表示座標を更新
						updateTooltipByRawTouch(event.getRawX(), event.getRawY(), event.getAction(), tooltipLabels);
						// クリックイベントを阻害しない
						return false;
					});
					count++;
				}
			}
			// グリップが有効の場合
			if (mFloatingIconEnable && mFloatingIconBarGrip) {
				ImageButton moveHandle = imageButtons[0];
				// フローティングアイコンの画像を登録
				if (mFloatingIconDirectionMode == 0) {
					// 縦方向
					moveHandle.setImageResource(R.drawable.vbar);
				}
				else {
					moveHandle.setImageResource(R.drawable.hbar);
				}
				moveHandle.setOnTouchListener(new View.OnTouchListener() {
					// 指のタッチ開始位置
					private float initialTouchX, initialTouchY;
					// タッチ開始時点のつまみの実際のMargin
					private int startMarginLeft, startMarginTop;
					private int maxLeft;
					private int maxTop;

					@Override
					public boolean onTouch(View v, MotionEvent event) {
					// ツールチップの表示座標を更新
					updateTooltipByRawTouch(event.getRawX(), event.getRawY(), event.getAction(), tooltipLabels);
						switch (event.getAction()) {
							case MotionEvent.ACTION_DOWN:
								// タッチした瞬間の画面上の指の位置(絶対座標)を取得
								initialTouchX = event.getRawX();
								initialTouchY = event.getRawY();
								// タッチした時点でのつまみアイコンの実際のMarginをLayoutParamsから直接取得
								FrameLayout.LayoutParams lp = (FrameLayout.LayoutParams) v.getLayoutParams();
								startMarginLeft = lp.leftMargin;
								startMarginTop = lp.topMargin;
								return true;
							case MotionEvent.ACTION_MOVE:
								// 指の純粋な移動量(差分)を計算
								float dx = event.getRawX() - initialTouchX;
								float dy = event.getRawY() - initialTouchY;
								// 開始時のMarginに移動量(差分)をそのまま加算する
								int newMarginLeft = (int) (startMarginLeft + dx);
								int newMarginTop = (int) (startMarginTop + dy);

								// 画面外へ飛び出さないように画面サイズ内でクランプ
								maxLeft = mImageView.getWidth() - sizeInPx;
								maxTop = mImageView.getHeight() - sizeInPx;

								newMarginLeft = Math.max(0, Math.min(newMarginLeft, maxLeft));
								newMarginTop = Math.max(0, Math.min(newMarginTop, maxTop));
								// 新しい座標をもとに全アイコンの位置を一括更新
								updateAllIconPositions(newMarginLeft, newMarginTop);
								return true;
							case MotionEvent.ACTION_UP:
								// 指が離れたら現在の座標からパーセンテージを逆算して保存
								// 移動完了時の最新のMargin座標を計算
								float finalDx = event.getRawX() - initialTouchX;
								float finalDy = event.getRawY() - initialTouchY;
								int finalLeft = (int) (startMarginLeft + finalDx);
								int finalTop = (int) (startMarginTop + finalDy);
								// 画面外クランプ処理
								maxLeft = mImageView.getWidth() - sizeInPx;
								maxTop = mImageView.getHeight() - sizeInPx;
								finalLeft = Math.max(0, Math.min(finalLeft, maxLeft));
								finalTop = Math.max(0, Math.min(finalTop, maxTop));
								// 最新の最終座標を使ってパーセンテージを保存・更新
								updatePositionPercentage(finalLeft, finalTop);
								return true;
						}
						return false;
					}
				});
			}

		}
	}

	private void updateAllIconPositions(int newLeft, int newTop) {
		// 基準座標を更新
		int cx = mImageView.getWidth();
		int cy = mImageView.getHeight();
		int sizeInPx = dpToPx(mFloatingIconSize + 10 + 16);
		 // つまみの太さ(通常サイズの1/2)
		int handleThickness = sizeInPx / 2;

		for (int i = 0; i < imageButtons.length; i++) {
			if (imageButtons[i] == null) continue;
			FrameLayout.LayoutParams params = (FrameLayout.LayoutParams) imageButtons[i].getLayoutParams();
			// 共通の折り返し位置計算メソッドを利用して座標を再計算
			int[] coords = calculateIconPosition(i, newLeft, newTop, sizeInPx, handleThickness, cx, cy);
			params.leftMargin = coords[0];
			params.topMargin = coords[1];
			imageButtons[i].setLayoutParams(params);
		}
	}

	private void updatePositionPercentage(int currentLeft, int currentTop) {
		int cx = mImageView.getWidth();
		int cy = mImageView.getHeight();
		int sizeInPx = dpToPx(mFloatingIconSize + 10 + 16);
		int areaW = cx - sizeInPx;
		int areaH = cy - sizeInPx;
		if (areaW > 0 && areaH > 0) {
			// パーセンテージを計算(0〜100)
			int newHorizontal = (int) (((float) currentLeft / areaW) * 100);
			int newVertical = (int) (((float) currentTop / areaH) * 100);
			// クランプ(0%〜100%の範囲に収める)
			newHorizontal = Math.max(0, Math.min(100, newHorizontal));
			newVertical = Math.max(0, Math.min(100, newVertical));
			// フィールド変数を最新値で上書きする
			mFloatingIconHorizontal = newHorizontal;
			mFloatingIconVertical = newVertical;
			// SharedPreferencesへの保存処理
			Editor ed = mSharedPreferences.edit();
			ed.putInt(DEF.KEY_FLOATINGICONHORIZENTIAL, newHorizontal);
			ed.putInt(DEF.KEY_FLOATINGICONVIRTICAL, newVertical);
			ed.apply();
		}
	}

	// フローティングアイコンのクリックイベント
	private void ExecFloatingIconCommand(int index) {
		switch (index) {
			case DEF.FLOATING_LEFTMOST:
				SetTouchPanelCommandMain(DEF.TAP_TOOLBARLEFTMOST);
				break;
			case DEF.FLOATING_LEFT100:
				SetTouchPanelCommandMain(DEF.TAP_TOOLBARLEFT100);
				break;
			case DEF.FLOATING_LEFT10:
				SetTouchPanelCommandMain(DEF.TAP_TOOLBARLEFT10);
				break;
			case DEF.FLOATING_LEFT1:
				SetTouchPanelCommandMain(DEF.TAP_TOOLBARLEFT1);
				break;
			case DEF.FLOATING_RIGHT1:
				SetTouchPanelCommandMain(DEF.TAP_TOOLBARRIGHT1);
				break;
			case DEF.FLOATING_RIGHT10:
				SetTouchPanelCommandMain(DEF.TAP_TOOLBARRIGHT10);
				break;
			case DEF.FLOATING_RIGHT100:
				SetTouchPanelCommandMain(DEF.TAP_TOOLBARRIGHT100);
				break;
			case DEF.FLOATING_RIGHTMOST:
				SetTouchPanelCommandMain(DEF.TAP_TOOLBARRIGHTMOST);
				break;
			case DEF.FLOATING_BOOK_LEFT:
				SetTouchPanelCommandMain(DEF.TAP_TOOLBARBOOKLEFT);
				break;
			case DEF.FLOATING_BOOK_RIGHT:
				SetTouchPanelCommandMain(DEF.TAP_TOOLBARBOOKRIGHT);
				break;
			case DEF.FLOATING_BOOKMARK_LEFT:
				SetTouchPanelCommandMain(DEF.TAP_TOOLBARBOOKMARKLEFT);
				break;
			case DEF.FLOATING_BOOKMARK_RIGHT:
				SetTouchPanelCommandMain(DEF.TAP_TOOLBARBOOKMARKRIGHT);
				break;
			case DEF.FLOATING_THUMB_SLIDER:
				SetTouchPanelCommandMain(DEF.TAP_TOOLBARTHUMBSLIDER);
				break;
			case DEF.FLOATING_DIR_TREE:
				SetTouchPanelCommandMain(DEF.TAP_TOOLBARDIRTREE);
				break;
			case DEF.FLOATING_FAVORITE:
				execCommand(DEF.MENU_SELBOOKMARK);
				break;
			case DEF.FLOATING_ADD_FAVORITE:
				execCommand(DEF.MENU_ADDBOOKMARK);
				break;
			case DEF.FLOATING_SHARE:
				SetTouchPanelCommandMain(DEF.TAP_TOOLBARSHARE);
				break;
			case DEF.FLOATING_ROTATE:
				SetTouchPanelCommandMain(DEF.TAP_TOOLBARROTATE);
				break;
			case DEF.FLOATING_ROTATE_IMAGE:
				SetTouchPanelCommandMain(DEF.TAP_TOOLBARROTATEIMAGE);
				break;
			case DEF.FLOATING_SELECT_THUMB:
				SetTouchPanelCommandMain(DEF.TAP_TOOLBARSELECTTHUM);
				break;
			case DEF.FLOATING_TRIM_THUMB:
				SetTouchPanelCommandMain(DEF.TAP_TOOLBARTRIMTHUMB);
				break;
			case DEF.FLOATING_CONTROL:
				execCommand(DEF.MENU_IMGCONF);
				break;
			case DEF.FLOATING_MENU:
				// ページ番号入力が開いていたら閉じる
				if (PageSelectDialog.mIsOpened) {
					mPageDlg.dismiss();
				}
				// サムネイルページ選択が開いていたら閉じる
				if (PageThumbnail.mIsOpened) {
					mThumbDlg.dismiss();
				}
				openMenu();
				break;
			case DEF.FLOATING_CONFIG:
				// ページ番号入力が開いていたら閉じる
				if (PageSelectDialog.mIsOpened) {
					mPageDlg.dismiss();
				}
				// サムネイルページ選択が開いていたら閉じる
				if (PageThumbnail.mIsOpened) {
					mThumbDlg.dismiss();
				}
				execCommand(DEF.MENU_SETTING);
				break;
			case DEF.FLOATING_EDIT_FLOATING:
				// 編集ダイアログ表示
	            FloatingIconEditDialog dialog = new FloatingIconEditDialog(mActivity, R.style.MyDialog, mImageView.getWidth(), mImageView.getHeight(), mHandler);
				dialog.show();
				break;
			case DEF.FLOATING_PROFILE1:
				LoadProfile(0);
				break;
			case DEF.FLOATING_PROFILE2:
				LoadProfile(1);
				break;
			case DEF.FLOATING_PROFILE3:
				LoadProfile(2);
				break;
			case DEF.FLOATING_PROFILE4:
				LoadProfile(3);
				break;
			case DEF.FLOATING_PROFILE5:
				LoadProfile(4);
				break;
			case DEF.FLOATING_PROFILE6:
				LoadProfile(5);
				break;
			case DEF.FLOATING_PROFILE7:
				LoadProfile(6);
				break;
			case DEF.FLOATING_PROFILE8:
				LoadProfile(7);
				break;
			case DEF.FLOATING_PROFILE9:
				LoadProfile(8);
				break;
			case DEF.FLOATING_PROFILE10:
				LoadProfile(9);
				break;
			case DEF.FLOATING_SLIDER:
				// 表示中の画像が1枚か2枚かを判定
				ImageData[] bm = mImageView.getImageBitmap();
				int shareType;
				if (bm[0] != null && bm[1] != null) {
					shareType = DEF.SHARE_LR;
				}
				else {
					shareType = DEF.SHARE_SINGLE;
				}
				if (mPageSelect == PAGE_INPUT) {
					// 文書情報を表示
					mGuideView.setPageText(mImageMgr.createPageStr(mCurrentPage));
					mGuideView.setPageColor(0x80000000);
					// ページ番号入力
					if (!PageSelectDialog.mIsOpened) {
						PageSelectDialog pageDlg = new PageSelectDialog(this, R.style.MyDialog);
						pageDlg.setParams(DEF.IMAGE_VIEWER, mCurrentPage, mImageMgr.length(), mPageWay == DEF.PAGEWAY_RIGHT, (mImageMgr.getFileType() == mImageMgr.FILETYPE_ZIP || mImageMgr.getFileType() == mImageMgr.FILETYPE_RAR),mHandler);
						pageDlg.setPageSelectListear(this);
						pageDlg.show();
						pageDlg.setShareType(shareType);
						mPageDlg = pageDlg;
					}
				}
				else if (mPageSelect == PAGE_THUMB) {
					// 文書情報を表示
					mGuideView.setPageText(mImageMgr.createPageStr(mCurrentPage));
					mGuideView.setPageColor(0x80000000);
					// サムネイルページ選択
					if (!PageThumbnail.mIsOpened) {
						PageThumbnail thumbDlg = new PageThumbnail(this, R.style.MyDialog);
						thumbDlg.setParams(DEF.IMAGE_VIEWER, mCurrentPage, mPageWay == DEF.PAGEWAY_RIGHT, mImageMgr, mThumID, (mImageMgr.getFileType() == mImageMgr.FILETYPE_ZIP || mImageMgr.getFileType() == mImageMgr.FILETYPE_RAR), mHandler);						thumbDlg.setPageSelectListear(this);
						thumbDlg.show();
						thumbDlg.setShareType(shareType);
						mThumbDlg = thumbDlg;
					}
				}
				break;
			case DEF.FLOATING_LEFTSCROLL:
				SetTouchPanelCommandMain(DEF.TAP_TOOLBARNEXTSCROLL);
				break;
			case DEF.FLOATING_RIGHTSCROLL:
				SetTouchPanelCommandMain(DEF.TAP_TOOLBARPREVSCROLL);
				break;
			case DEF.FLOATING_GLASSPLUS:
				SetTouchPanelCommandMain(DEF.TAP_PINCHSCALEUP);
				break;
			case DEF.FLOATING_GLASSMINUS:
				SetTouchPanelCommandMain(DEF.TAP_PINCHSCALEDOWN);
				break;
			case DEF.FLOATING_ZOOMRESET:
				SetTouchPanelCommandMain(DEF.TAP_ZOOMRESET);
				break;
			case DEF.FLOATING_PLAYPAUSE:
				SetTouchPanelCommandMain(DEF.TAP_ANIMEPAUSE);
				break;
			case DEF.FLOATING_NAVIBACK:
				SetTouchPanelCommandMain(DEF.TAP_EXIT_VIEWER);
				break;
			case DEF.FLOATING_RELOAD:
				execReloadFile(mCurrentPage);
				break;
			case DEF.FLOATING_SHIFT_LEFT:
				shiftPage(1);
				break;
			case DEF.FLOATING_SHIFT_RIGHT:
				shiftPage(-1);
				break;
			case DEF.FLOATING_DOWNLOADIMAGE:
				execDownloadImage(mCurrentPage);
				break;
		}
	}

	// 十字アイコンの座標から縦と横の割合を求める
	private void GetViewFloatingIconCursor() {
		int cx = mImageView.getWidth();
		int cy = mImageView.getHeight();
		int sizeInPx = dpToPx(mFloatingIconSize + 10 + 16);
		// 縦の十字アイコンの中心分だけ上側へシフトした値と画面端からアイコン1つ分の領域を引いた値の割合を求める
		mFloatingIconVertical = (int)(((float)(cursory - sizeInPx / 2) / (float)(cy - sizeInPx)) * 100);
		// 十字アイコンの中心以下の座標の場合は端にする
		if (cursory < sizeInPx / 2) mFloatingIconVertical = 0;
		// 割合が100%を超えたらリミッタを掛ける
		if (mFloatingIconVertical > 100) mFloatingIconVertical = 100;
		// 横の十字アイコンの中心分だけ左側へシフトした値と画面端からアイコン1つ分の領域を引いた値の割合を求める
		mFloatingIconHorizontal = (int)(((float)(cursorx - sizeInPx / 2) / (float)(cx - sizeInPx)) * 100);
		// 十字アイコンの中心以下の座標の場合は端にする
		if (cursorx < sizeInPx / 2) mFloatingIconHorizontal = 0;
		// 割合が100%を超えたらリミッタを掛ける
		if (mFloatingIconHorizontal > 100) mFloatingIconHorizontal = 100;
	}

	// 縦と横の割合から十字アイコンの座標を求めて表示
	private void PutViewFloatingIconCursor() {
		int cx = mImageView.getWidth();
		int cy = mImageView.getHeight();
		int sizeInPx = dpToPx(mFloatingIconSize + 10 + 16);
		// 縦の十字アイコンの中心分だけ下側へシフトした値と画面端からアイコン1つ分の領域を引いた値の割合から十字アイコンの縦座標を求める
		float y = (float)((cy - sizeInPx) * FloatingIconDialog.GetVertical()) / 100 + sizeInPx / 2;
		// 横の十字アイコンの中心分だけ右側へシフトした値と画面端からアイコン1つ分の領域を引いた値の割合から十字アイコンの横座標を求める
		float x = (float)((cx - sizeInPx) * FloatingIconDialog.GetHorizontal()) / 100 + sizeInPx / 2;
		// 十字アイコンを表示
		SetViewFloatingIconCursor(x, y);
	}

	// 再表示の場合は設定途中の縦と横の割合から十字アイコンの座標を求めて表示
	private void PutViewFloatingIconCursorNow() {
		int cx = mImageView.getWidth();
		int cy = mImageView.getHeight();
		int sizeInPx = dpToPx(mFloatingIconSize + 10 + 16);
		// 縦の十字アイコンの中心分だけ下側へシフトした値と画面端からアイコン1つ分の領域を引いた値の割合から十字アイコンの縦座標を求める
		float y = (float)((cy - sizeInPx) * mFloatingIconVertical) / 100 + sizeInPx / 2;
		// 横の十字アイコンの中心分だけ右側へシフトした値と画面端からアイコン1つ分の領域を引いた値の割合から十字アイコンの横座標を求める
		float x = (float)((cx - sizeInPx) * mFloatingIconHorizontal) / 100 + sizeInPx / 2;
		// 十字アイコンを表示
		SetViewFloatingIconCursor(x, y);
	}

	// 十字アイコンを表示
	public void SetViewFloatingIconCursor(float x, float y) {
		cursorx = (int)x;
		cursory = (int)y;
		// 再表示の場合に備えて割合を計算する
		GetViewFloatingIconCursor();
		// レイアウトの領域を準備
		FrameLayout.LayoutParams[] iconParamsAll;
		// アイコンの数を取得
		iconParamsAll = new FrameLayout.LayoutParams[1];
		// アイコンのサイズをdpで指定
		// 16ドットと空白×2だけ確保する
		int sizeInPx = dpToPx(mFloatingIconSize + 10 + 16);
		// アイコンの間に空白を入れる
		int paddingInPx = dpToPx(5);
		// アイコンの色を設定
		int forecolor = 0xffffffff;
		// アイコンの背景色を設定
		int backcolor = 0x00000000;
		// アイコンの表示開始位置を設定
		int cx = mImageView.getWidth();
		int cy = mImageView.getHeight();
		// 縦の座標は十字アイコンの中心なのでアイコンのサイズ半分だけ上側へシフトする
		int heightmargin = (int)y - sizeInPx / 2;
		// 上側の範囲外の場合は端にする
		if (heightmargin < 0) heightmargin = 0;
		// 下側の画面外の表示開始位置になるのを防止するためアイコン1つ分の領域を確保する
		if (heightmargin > cy - sizeInPx) heightmargin = cy - sizeInPx;
		// 横の座標は十字アイコンの中心なのでアイコンのサイズ半分だけ左側へシフトする
		int widthmargin = (int)x - sizeInPx / 2;
		// 左側の範囲外の場合は端にする
		if (widthmargin < 0) widthmargin = 0;
		// 右端の画面外の表示開始位置になるのを防止するためアイコン1つ分の領域を確保する
		if (widthmargin > cx - sizeInPx) widthmargin = cx - sizeInPx;
		// 設定を取得
		boolean[] mStates = FloatingIconEditDialog.loadToolbarState(this);
		// 以前に表示していたフローティングアイコンを消す
		// 範囲外をアクセスする可能性があるためtry～catchで囲む
		try {
			for (int i = 0; i < FloatingIconEditDialog.COMMAND_DRAWABLE.length; i++) {
				if (imageButtons[i] != null) {
					imageButtons[i].setVisibility(View.GONE);
				}
			}
		}
		catch (Exception e) {
		}
		// アイコンの数だけ領域を確保
		imageButtons = new ImageButton[1];
		// フローティングアイコンが有効の場合
		ViewGroup.LayoutParams layoutParams;
		// フローティングアイコンを描画
		iconParamsAll[0] = new FrameLayout.LayoutParams(
		FrameLayout.LayoutParams.WRAP_CONTENT,
			FrameLayout.LayoutParams.WRAP_CONTENT
		);
		// 左上に配置
		iconParamsAll[0].gravity = Gravity.TOP | Gravity.LEFT;
		// アイコンのサイズだけ座標をずらす
		iconParamsAll[0].topMargin = heightmargin;
		iconParamsAll[0].leftMargin = widthmargin;
		imageButtons[0] = new ImageButton(mActivity);
		// 色と座標を設定
		imageButtons[0].setColorFilter(forecolor);
		imageButtons[0].setBackgroundColor(backcolor);
		imageButtons[0].setLayoutParams(iconParamsAll[0]);
		layout.addView(imageButtons[0]);
		// レイアウトを取得
		layoutParams = imageButtons[0].getLayoutParams();
		// リサイズのピクセル数を設定
		layoutParams.width = sizeInPx;
		layoutParams.height = sizeInPx;
		// 余白を設定
		imageButtons[0].setPadding(paddingInPx, paddingInPx, paddingInPx, paddingInPx);
		imageButtons[0].setLayoutParams(layoutParams);
		// アイコンをリサイズする
		imageButtons[0].setScaleType(ImageButton.ScaleType.FIT_XY);
		// 十字アイコンの画像を登録
		imageButtons[0].setImageResource(R.drawable.cursor);
	}

	private PopupWindow mIconTooltipPopup;
	private TextView mIconTooltipText;
	private int mCurrentTooltipIndex = -1;
	// 先頭からのプロファイル1へのオフセット
	private static final int FLOATING_OFFSET_PROFILE1 = 25;
	// 先頭からのプロファイル10へのオフセット
	private static final int FLOATING_OFFSET_PROFILE10 = 34;

	// アイコン毎のツールチップ文言を返す
	private String getFloatingIconTooltipText(int commandIndex) {
		// 設定を取得
		int[] mIndex = FloatingIconEditDialog.loadToolbarIndex(this);
 		for (int i = 0; i < FloatingIconEditDialog.COMMAND_DRAWABLE.length; i++) {
	 		if (commandIndex == mIndex[i]) {

				if (mIndex[i] >= FLOATING_OFFSET_PROFILE1 && mIndex[i] <= FLOATING_OFFSET_PROFILE10) {
					if (mProfileWord[mIndex[i] - FLOATING_OFFSET_PROFILE1].equals("")) {
						// 中身が未定義なら
						return mActivity.getResources().getString(FloatingIconEditDialog.COMMAND_RES[mIndex[i]]);
					}
					else {
						// 後半に中身を追加
						return mActivity.getResources().getString(FloatingIconEditDialog.COMMAND_RES[mIndex[i]]) + " : " + mProfileWord[mIndex[i] - FLOATING_OFFSET_PROFILE1];
					}
				}
				else {
					return mActivity.getResources().getString(FloatingIconEditDialog.COMMAND_RES[mIndex[i]]);
				}
			}
		}
		return "";
	}
	// ツールチップを表示
	private void showFloatingTooltip(View anchorIcon, String text) {
		if (text == null || text.isEmpty() || anchorIcon == null || !anchorIcon.isShown()) {
			hideFloatingTooltip();
			return;
		}
		if (mIconTooltipPopup == null) {
			Context context = anchorIcon.getContext();
			TypedValue textColorValue = new TypedValue();
			context.getTheme().resolveAttribute(android.R.attr.textColorPrimary, textColorValue, true);
			int textColor = (textColorValue.resourceId != 0) ? ContextCompat.getColor(context, textColorValue.resourceId) : textColorValue.data;
			TypedValue bgColorValue = new TypedValue();
			context.getTheme().resolveAttribute(android.R.attr.colorBackground, bgColorValue, true);
			int bgColor = (bgColorValue.resourceId != 0) ? ContextCompat.getColor(context, bgColorValue.resourceId) : bgColorValue.data;
			mIconTooltipText = new TextView(context);
			mIconTooltipText.setTextColor(textColor);
			mIconTooltipText.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
			mIconTooltipText.setBackgroundColor(bgColor);
			int padH = dpToPx(8);
			int padV = dpToPx(4);
			mIconTooltipText.setPadding(padH, padV, padH, padV);
			mIconTooltipPopup = new PopupWindow(mIconTooltipText, ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT, false);
			// ツールチップ自体がタッチを奪わないようにする
			mIconTooltipPopup.setTouchable(false);
		}
		mIconTooltipText.setText(text);
		int[] iconLoc = new int[2];
		anchorIcon.getLocationOnScreen(iconLoc);
		// ツールチップの計測サイズを取得してアイコンの上部中央に表示
		mIconTooltipText.measure(View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED), View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED));
		int popupW = mIconTooltipText.getMeasuredWidth();
		int popupH = mIconTooltipText.getMeasuredHeight();
		int x = iconLoc[0] + (anchorIcon.getWidth() - popupW) / 2;
		int y = iconLoc[1] - popupH - dpToPx(6);
		// 画面上端にはみ出す場合はアイコンの下側に表示
		if (y < dpToPx(8)) {
			y = iconLoc[1] + anchorIcon.getHeight() + dpToPx(6);
		}
		if (mIconTooltipPopup.isShowing()) {
			mIconTooltipPopup.update(x, y, -1, -1);
		}
		else {
			mIconTooltipPopup.showAtLocation(anchorIcon, Gravity.NO_GRAVITY, x, y);
		}
	}
	// ツールチップを隠す
	private void hideFloatingTooltip() {
		mCurrentTooltipIndex = -1;
		if (mIconTooltipPopup != null && mIconTooltipPopup.isShowing()) {
			mIconTooltipPopup.dismiss();
		}
	}
	// 指定した画面座標に重なっている imageButtons のインデックスを返す
	private int findOverlappedIconIndex(float rawX, float rawY) {
		if (imageButtons == null) {
			return -1;
		}
		int[] loc = new int[2];
		for (int i = 0; i < imageButtons.length; i++) {
			ImageButton btn = imageButtons[i];
			if (btn == null || btn.getVisibility() != View.VISIBLE || !btn.isShown()) {
				// 該当なしの場合はスキップ
				continue;
			}
			btn.getLocationOnScreen(loc);
			int left = loc[0];
			int top = loc[1];
			int right = left + btn.getWidth();
			int bottom = top + btn.getHeight();
			if (rawX >= left && rawX <= right && rawY >= top && rawY <= bottom) {
				// imageButtonsのインデックスを返す
				return i;
			}
		}
		return -1;
	}
	// ツールチップの表示座標を更新
	private void updateTooltipByRawTouch(float rawX, float rawY, int action, String[] tooltipLabels) {
		if (!mFloatingIconToolChip) return;
		if (action == MotionEvent.ACTION_UP || action == MotionEvent.ACTION_CANCEL) {
			hideFloatingTooltip();
			return;
		}
		// 指定した画面座標に重なっている imageButtons のインデックスを返す
		int hitIndex = findOverlappedIconIndex(rawX, rawY);
		if (hitIndex < 0) {
			// ツールチップを隠す
			hideFloatingTooltip();
			return;
		}
		if (hitIndex != mCurrentTooltipIndex) {
			// 重なっている imageButtons のインデックスが変化した場合
			mCurrentTooltipIndex = hitIndex;
			// アイコン毎のツールチップ文言を返す
			String label = (tooltipLabels != null && hitIndex < tooltipLabels.length) ? tooltipLabels[hitIndex] : "";
			// ツールチップを表示
			showFloatingTooltip(imageButtons[hitIndex], label);
		}
	}

	private static AnimatedImageDrawable animatedGifDrawable;
	private static boolean isCanceled = false;
	private static ImageView myImageView;

	// アニメーションを表示
	public static void PutAnimation(File file) {
		isCanceled = false;
		final int currentGeneration = ++animationGeneration;
		// 古いImageViewの削除処理
		Runnable clearCurrentView = () -> {
			try {
				if (animatedGifDrawable != null) {
					if (animatedGifDrawable.isRunning()) {
						animatedGifDrawable.stop();
					}
					animatedGifDrawable = null;
				}
				if (myImageView != null) {
					if (myImageView.getDrawable() instanceof AnimatedImageDrawable) {
						((AnimatedImageDrawable) myImageView.getDrawable()).stop();
					}
					if (myImageView.getParent() instanceof ViewGroup) {
						((ViewGroup) myImageView.getParent()).removeView(myImageView);
					}
					myImageView = null;
				}
			}
			catch (Exception e) {
				e.printStackTrace();
			}
		};
		if (Looper.myLooper() == Looper.getMainLooper()) {
			clearCurrentView.run();
		}
		else {
			new Handler(Looper.getMainLooper()).post(clearCurrentView);
		}
		// 重いデコード処理をバックグラウンドスレッドで実行
		ExecutorService executor = Executors.newSingleThreadExecutor();
		executor.execute(() -> {
			try {
				if (isCanceled || currentGeneration != animationGeneration) return;
				// デコーダーへファイルを送る
				ImageDecoder.Source source = ImageDecoder.createSource(file);
				// デコード結果を得る
				Drawable drawable = ImageDecoder.decodeDrawable(source);
				if (isCanceled || currentGeneration != animationGeneration) return;
				// 処理が終わったら、メインスレッドでViewの生成・追加を行い、その直後にフローティングアイコンを再表示させる
				new Handler(Looper.getMainLooper()).post(() -> {
					try {
						if (isCanceled || currentGeneration != animationGeneration) return;
						if (mActivity == null || layout == null) return;

						ImageView targetView = new ImageView(mActivity);
						myImageView = targetView;

						FrameLayout.LayoutParams gifParams = new FrameLayout.LayoutParams(
							ViewGroup.LayoutParams.MATCH_PARENT,
							ViewGroup.LayoutParams.MATCH_PARENT
						);
						targetView.setLayoutParams(gifParams);
						// アニメーションのビューを親レイアウトに加える
						layout.addView(targetView);

						if (drawable instanceof AnimatedImageDrawable) {
							// アニメーションが有効だった場合
							AnimatedImageDrawable animDrawable = (AnimatedImageDrawable) drawable;
							// クラスフィールドに代入
							animatedGifDrawable = animDrawable;
							targetView.setImageDrawable(animDrawable);
							// レイアウト・描画キューが落ち着いたあとにアニメーションを開始する
							targetView.post(() -> {
								try {
									if (isCanceled || currentGeneration != animationGeneration) {
										animDrawable.stop();
										if (targetView.getParent() instanceof ViewGroup) {
											((ViewGroup) targetView.getParent()).removeView(targetView);
										}
										return;
									}
									if (mActivity == null || layout == null) return;
									if (myImageView != targetView) return;
									if (targetView.getDrawable() != animDrawable) return;
									if (!animDrawable.isRunning()) {
										animDrawable.start();
									}
								}
								catch (Exception e) {
									e.printStackTrace();
								}
							});
						}
						else {
							animatedGifDrawable = null;
							targetView.setImageDrawable(drawable);
						}
						// フローティングアイコンを再表示させる
						if (mHandler != null) {
							Message message = new Message();
							message.what = DEF.HMSG_EVENT_FLOATINGICON_RESET;
							mHandler.sendMessage(message);
						}
					}
					catch (Exception e) {
						e.printStackTrace();
					}
				});
			}
			catch (Exception e) {
				e.printStackTrace();
			}
			finally {
				executor.shutdown();
			}
		});
	}

	public static void stopGifAnimation() {
		isCanceled = true;
		animationGeneration++;

		new Handler(Looper.getMainLooper()).post(() -> {
			try {
				if (animatedGifDrawable != null) {
					if (animatedGifDrawable.isRunning()) {
						// アニメーションの実行を中断
						animatedGifDrawable.stop();
					}
					animatedGifDrawable = null;
				}
				if (myImageView != null) {
					if (myImageView.getDrawable() instanceof AnimatedImageDrawable) {
						((AnimatedImageDrawable) myImageView.getDrawable()).stop();
					}
					ViewParent parent = myImageView.getParent();
					if (parent instanceof ViewGroup) {
						 // 親レイアウトからビューを削除
						((ViewGroup) parent).removeView(myImageView);
					}
					// 参照もクリアする
					myImageView = null;
				}
			}
			catch (Exception e) {
				e.printStackTrace();
			}
		});
	}

	public void pauseGifAnimation() {
		isCanceled = true;
		new Handler(Looper.getMainLooper()).post(new Runnable() {
			@Override
			public void run() {
				// メインスレッドで実行
				if (animatedGifDrawable != null) {
					if (animatedGifDrawable.isRunning()) {
						// アニメーションの実行を中断
						animatedGifDrawable.stop();
					}
					else {
						// アニメーションを実行
						animatedGifDrawable.start();
					}
				}
			}
		});
	}

	public static boolean getPrevNextMask() {
		return mPrevNextMask;
	}
	// 画像の再読み込み
	private void execReloadFile(int page) {
		// バックグラウンド処理でページの再読み込みを実行
		mImageMgr.ReloadPage(page);
	}
	// 画像の保存
	private void execDownloadImage(int page) {
		int logLevel = Logcat.LOG_LEVEL_WARN;
		if (mImageMgr == null || mSharedPreferences == null) {
			return;
		}
		String mDecompPath = mImageMgr.decompFile(page, null);
		if (mDecompPath == null) {
			return;
		}
		try {
			Logcat.d(logLevel, "イメージファイルを開きます. mURI=" + mURI);
			Logcat.d(logLevel, "mDecompPath=" + mDecompPath);
			Bitmap bitmap = mImageMgr.GetBitmapFromPath(this, mDecompPath, null);
			if (bitmap == null) {
				Logcat.e(logLevel, "ビットマップ取得に失敗しました.");
				Toast.makeText(this, getString(R.string.SaveImageError), Toast.LENGTH_SHORT).show();
				return;
			}
			Logcat.d(logLevel, "ビットマップ取得に成功しました.");
			String filename = SetImageActivity.getImageDownloadFilename(mSharedPreferences);
			int format = SetImageActivity.getImageDownloadFormat(mSharedPreferences);
			if (SetImageActivity.getImageDownloadDateTime(mSharedPreferences)) {
				LocalDateTime now = LocalDateTime.now();
				DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyyMMddHHmmss");
				filename = filename + now.format(formatter);
			}
			final String finalFilename = filename;
			// 非同期保存を処理
			ImageSaver.saveBitmapAsync(this, bitmap, finalFilename, format, isSuccess -> {
				// ここから下はメインスレッドで実行される
				// 画面がすでに閉じられている場合はUI操作をスキップして安全に終了
				if (isFinishing() || isDestroyed()) {
					return;
				}
				if (isSuccess) {
					Toast.makeText(this, getString(R.string.SaveImageSuccess), Toast.LENGTH_SHORT).show();
				}
				else {
					Toast.makeText(this, getString(R.string.SaveImageError), Toast.LENGTH_SHORT).show();
				}
			});
		}
		catch (Exception e) {
			Logcat.e(logLevel, "エラーが発生しました.", e);
			Toast.makeText(this, getString(R.string.SaveImageError), Toast.LENGTH_SHORT).show();
		}
	}
	// 非同期保存を処理
	private class ImageSaver {
		// 完了通知用のコールバックインターフェース
		public interface SaveCallback {
			void onComplete(boolean isSuccess);
		}
		// シングルスレッドのExecutor(順番に安全に保存処理を行う)
		private static final ExecutorService executor = Executors.newSingleThreadExecutor();
		// メインスレッド(UIスレッド)への通知用Handler
		private static final Handler mainHandler = new Handler(Looper.getMainLooper());
		// Bitmapを非同期でダウンロードフォルダに保存する
		public static void saveBitmapAsync(Context context, Bitmap bitmap, String fileName, int format, SaveCallback callback) {
			int logLevel = Logcat.LOG_LEVEL_WARN;
			// Activityのメモリリークを防ぐためApplicationContextを取得
			Context appContext = context.getApplicationContext();
			// バックグラウンドスレッドで保存処理を実行
			executor.execute(() -> {
				boolean isSuccess = false;
				String savedPath = SetImageActivity.getImageDownloadDirectory(mSharedPreferences);
				if (savedPath != null) {
					try {
						isSuccess = saveToSavedPreferencePath(appContext, savedPath, bitmap, fileName, format);
					}
					catch (Exception e) {
						Logcat.e(logLevel, "エラーが発生しました." , e);
					}
				}
				// カスタムフォルダが未設定、または削除されていて保存できなかった場合はシステム標準のDownloadへ保存
				if (!isSuccess) {
					isSuccess = saveToSystemDownloads(appContext, bitmap, fileName, format);
				}
				// 結果をメインスレッド(UIスレッド)に戻して通知
				boolean finalResult = isSuccess;
				mainHandler.post(() -> {
					if (callback != null) {
						callback.onComplete(finalResult);
					}
				});
			});
		}
		// SharedPreferencesの値(ファイルパス または content:// URI)に応じてBitmapを保存する
		private static boolean saveToSavedPreferencePath(Context context, String savedPathOrUri, Bitmap bitmap, String fileName, int format) {
			if (savedPathOrUri == null || savedPathOrUri.isEmpty()) {
				return false;
			}
			String mimeType = (format == 1) ? "image/png" : "image/jpeg";
			String extension = (format == 1) ? ".png" : ".jpg";
			String fullFileName = fileName + ((format == 1) ? ".png" : ".jpg");
			Bitmap.CompressFormat compressFormat = (format == 1) ? Bitmap.CompressFormat.PNG : Bitmap.CompressFormat.JPEG;
			// "content://" で始まる場合(OpenDocumentTreeで取得したURI)
			if (savedPathOrUri.startsWith("content://")) {
				try {
					Uri treeUri = Uri.parse(savedPathOrUri);
					DocumentFile pickedDir = DocumentFile.fromTreeUri(context, treeUri);
					if (pickedDir != null && pickedDir.exists() && pickedDir.canWrite()) {
						DocumentFile newFile = pickedDir.createFile(mimeType, fullFileName);
						if (newFile != null) {
							try (OutputStream out = context.getContentResolver().openOutputStream(newFile.getUri())) {
								return out != null && bitmap.compress(compressFormat, 100, out);
							}
						}
					}
				}
				catch (Exception e) {
					e.printStackTrace();
				}
				return false;
			}
			// "/storage/..." のような通常のファイルパス文字列の場合
			File dir = new File(savedPathOrUri);
			if (!dir.exists() && !dir.mkdirs()) {
				return false;
			}
			// ここで重複チェックを行い、同名があれば "fileName (1).png" 等にリネームされたFileを取得
			File targetFile = getUniqueFile(dir, fileName, extension);
			try (OutputStream out = new FileOutputStream(targetFile)) {
				boolean result = bitmap.compress(compressFormat, 100, out);
				out.flush();
				return result;
			}
			catch (IOException | SecurityException e) {
				// Android 10 (API 29) など、直接パス書き込みがブロックされた場合はfalseを返す
				e.printStackTrace();
				return false;
			}
		}
		// 実際の保存処理(バックグラウンドスレッドから呼ばれる)
		private static boolean saveToSystemDownloads(Context context, Bitmap bitmap, String fileName, int format) {
			String extension = (format == 1) ? ".png" : ".jpg";
			Bitmap.CompressFormat compressFormat = (format == 1) ? Bitmap.CompressFormat.PNG : Bitmap.CompressFormat.JPEG;
			String fullFileName = fileName + extension;
			if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
				ContentValues values = new ContentValues();
				values.put(MediaStore.Downloads.DISPLAY_NAME, fullFileName);
				ContentResolver resolver = context.getContentResolver();
				Uri uri = resolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, values);
				if (uri == null) return false;
				try (OutputStream out = resolver.openOutputStream(uri)) {
					// png/jpegを作成
					return out != null && bitmap.compress(compressFormat, 100, out);
				}
				catch (IOException e) {
					return false;
				}
			}
			else {
				// API 28以下の直接File保存ではgetUniqueFileで重複リネームを適用
				File dir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS);
				if (!dir.exists() && !dir.mkdirs()) return false;
				File targetFile = getUniqueFile(dir, fileName, extension);
				try (OutputStream out = new FileOutputStream(targetFile)) {
					// png/jpegを作成
					return bitmap.compress(compressFormat, 100, out);
				}
				catch (IOException e) {
					return false;
				}
			}
		}
		// フォルダ内に同名ファイルが存在する場合、"(1)", "(2)" を付けて重複しないFileを返す
		private static File getUniqueFile(File dir, String baseName, String extension) {
			File file = new File(dir, baseName + extension);
			int count = 1;
			// 同名ファイルが存在する間はループして番号を増やす
			while (file.exists()) {
				String numberedName = baseName + " (" + count + ")" + extension;
				file = new File(dir, numberedName);
				count++;
			}
			return file;
		}
	}
}
