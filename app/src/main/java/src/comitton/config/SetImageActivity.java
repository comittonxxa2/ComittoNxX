package src.comitton.config;

import src.comitton.config.seekbar.CornerTouchHLimitSeekbar;
import src.comitton.config.seekbar.ImageDialogDisplayScaleSeekbar;
import src.comitton.config.seekbar.ImageDialogStartSeekbar;
import src.comitton.helpview.HelpActivity;
import src.comitton.common.DEF;
import src.comitton.common.Logcat;
import src.comitton.config.SetCommonActivity;
import jp.dip.muracoro.comittonx.R;

import android.content.ContentResolver;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.SharedPreferences.OnSharedPreferenceChangeListener;
import android.content.res.Resources;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Environment;
import android.preference.ListPreference;
import android.preference.Preference;
import android.preference.Preference.OnPreferenceClickListener;
import android.preference.PreferenceActivity;
import android.preference.PreferenceScreen;
import android.view.View;
import android.view.WindowManager;
import android.widget.ListAdapter;

import android.preference.CheckBoxPreference;
import android.widget.Toast;

import android.preference.EditTextPreference;

import androidx.annotation.Nullable;
import androidx.preference.PreferenceManager;

import java.io.File;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;

public class SetImageActivity extends PreferenceActivity implements OnSharedPreferenceChangeListener {
	private ListPreference mViewRota;
	private ListPreference mFileSort;
	private ListPreference mIniScale;
	private ListPreference mQuality;
	private ListPreference mPageWay;
	private ListPreference mInitView;
	private ListPreference mAlgoMode;
	private ListPreference mZoomType;
	private ListPreference mScrlWay;
	private ListPreference mMgnCut;
	private ListPreference mMgnCutColor;
	private ListPreference mDisplayPosition;
	private ListPreference mEffect;
	private ListPreference mViewPt;
	private ListPreference mVolKey;
	private ListPreference mLastPage;
	private ListPreference mPageSel;
	private ListPreference mScrollMode;
	private ListPreference mImageDownloadFormat;

	private CheckBoxPreference mCornerTouchLimitEnable;
	private CornerTouchHLimitSeekbar mCornerTouchHLimit;
	private EditTextPreference mImageDownloadFilename;
	private Preference dirPreference;
	private SharedPreferences sharedPreferences;
	private String mStartpath = null;
	private ImageDialogStartSeekbar mImageDialogStart;
	private CheckBoxPreference mImageDialogDisplayScaleEnable;
	private ImageDialogDisplayScaleSeekbar mImageDialogDisplayScale;

	private OperationPreference mTapPattern;
	private PageNumberPreference mPageNumber;
	private TimeAndBatteryPreference mTimeAndBattery;

	private boolean mNotice = false;
	private boolean mImmEnable = false;
	private final int mSdkVersion = android.os.Build.VERSION.SDK_INT;
	private static final int REQUEST_OPEN_DOCUMENT_TREE = 2001;

	public static final int[] FileSortName =
		{ R.string.fsort00		// ソートなし
		, R.string.fsort01		// ファイル名-昇順
		, R.string.fsort02 };	// ファイル名-降順
	public static final int[] ViewPtName =
		{ R.string.posi00		// 右上
		, R.string.posi01		// 左上
		, R.string.posi02		// 右下
		, R.string.posi03		// 左下
		, R.string.posi04 };	// 左下
	public static final int[] ScaleName =
		{ R.string.selsize00	// 元のサイズで表示
		, R.string.selsize01	// 幅に合わせて表示
		, R.string.selsize02	// 高さに合わせて表示
		, R.string.selsize03	// 全体を表示
		, R.string.selsize04	// 画面全体で表示
		, R.string.selsize05	// 画面全体で表示(見開き対応)
		, R.string.selsize06	// 幅に合わせて表示(見開き対応)
		, R.string.selsize07 };	// 全体を表示(見開き対応)
	public static final int[] PageWayName =
		{ R.string.pgway00		// 右から左
		, R.string.pgway01 };	// 左から右
	public static final int[] ViewName =
		{ R.string.selview00	// そのまま表示
		, R.string.selview01	// 見開き表示
		, R.string.selview02	// 単ページ表示
		, R.string.selview04 };	// 単ページ／見開き
	public static final int[] RotateName =
		{ R.string.rota00		// 回転あり
		, R.string.rota01		// 縦固定
		, R.string.rota02		// 横固定
		, R.string.rota03		// 縦固定(90°回転)
		, R.string.rota04		// 回転あり(縦上下反転)
		, R.string.rota05		// 回転あり(横上下反転)
		, R.string.rota06		// 回転あり(縦横上下反転)
		, R.string.rota07		// 縦固定(上下反転)
		, R.string.rota08 };	// 横固定(上下反転)
	public static final int[] LoupeName =
		{ R.string.loupe00		// 原寸x1.0
		, R.string.loupe01		// 原寸x2.0
		, R.string.loupe02		// 原寸x3.0
		, R.string.loupe03		// 表示x1.5
		, R.string.loupe04		// 表示x2.0
		, R.string.loupe05		// 表示x2.5
		, R.string.loupe06 };	// 表示x3.0
	public static final int[] AlgoModeName =
		{ R.string.selalgo00	// 最近傍補間
		, R.string.selalgo01	// 双一次補間
		, R.string.selalgo02	// 双一次補間(2Step)
		, R.string.selalgo03	// 双三次補間
		, R.string.selalgo04	// 双三次補間(2Step)
		, R.string.selalgo05 };	// Lanczos3
	public static final int[] ImgRotaName =
		{ R.string.selrota00	// 回転無しで表示
		, R.string.selrota01	// 90°回転して表示
		, R.string.selrota02	// 180°回転して表示
		, R.string.selrota03 };	// 270°回転して表示
	public static final int[] VolKeyName =
		{ R.string.volkey00		// 使用しない
		, R.string.volkey01		// VolUp:前/Down:次
		, R.string.volkey02 };	// VolUp:次/Down:前
	public static final int[] ScrlWayName =
		{ R.string.scrlway00	// 横→縦
		, R.string.scrlway01 };	// 縦→横
	public static final int[] MgnCutName =
		{ R.string.mgncut00		// なし
		, R.string.mgncut01		// 弱
		, R.string.mgncut02		// 中
		, R.string.mgncut03		// 強
		, R.string.mgncut04		// 特上
		, R.string.mgncut05		// 最強
		, R.string.mgncut06		// 縦横比無視
		, R.string.mgncut07 };	// カスタム設定
	public static final int[] MgnCutColorName =
			{ R.string.mgncutcolor00		// 白と黒
			, R.string.mgncutcolor01 };		// 全ての色
	public static final int[] DisplayPositionName =
			{ R.string.displayposition00	//	中心
			, R.string.displayposition01	// 上
			, R.string.displayposition02	// 下
			, R.string.displayposition03	// 左
			, R.string.displayposition04	// 右
			, R.string.displayposition05	// 左上
			, R.string.displayposition06	// 右上
			, R.string.displayposition07	// 左下
			, R.string.displayposition08 };	// 右下
	public static final int[] EffectName =
		{ R.string.effect00		// なし
		, R.string.effect01		// フリップ
		, R.string.effect02		// フェードイン
		, R.string.effect03 };	// スクロール
	public static final int[] PnumFormatName =
		{ R.string.pnumformat00		// page / total
		, R.string.pnumformat01 };	// page1-2 / total
	public static final int[] PnumPosName =
		{ R.string.pnumpos00	// 左上
		, R.string.pnumpos01	// 中央上
		, R.string.pnumpos02	// 右上
		, R.string.pnumpos03	// 左下
		, R.string.pnumpos04	// 中央下
		, R.string.pnumpos05 };	// 右下
	public static final int[] PnumColorName =
			{ R.string.pnumcolor00		// 白
		, R.string.pnumcolor01 };		// 黒
	public static final int[] TimeFormatName =
		{ R.string.timeformat00		// 24:00
		, R.string.timeformat01		// 24:00 [100%]
		, R.string.timeformat02		// 24:00 [100%] [AC]
		, R.string.timeformat03		// 24:00
		, R.string.timeformat04		// 24:00 [100%]
		, R.string.timeformat05 };	// 24:00 [100%] [AC]
	public static final int[] SetProfileName =
		{ R.string.Profile1
		, R.string.Profile2
		, R.string.Profile3
		, R.string.Profile4
		, R.string.Profile5
		, R.string.Profile6
		, R.string.Profile7
		, R.string.Profile8
		, R.string.Profile9
		, R.string.Profile10 };
	public static final int[] ScrollMode =
		{ R.string.scrollmode00
		, R.string.scrollmode01 };
	private static final int[] ImageDownloadFormat =
		{ R.string.imagedownloadformat00
		, R.string.imagedownloadformat01 };

	Resources mResources;

	@Override
	protected void onCreate(Bundle savedInstanceState) {
		super.onCreate(savedInstanceState);

		sharedPreferences = PreferenceManager.getDefaultSharedPreferences(this);

		// ルーペの倍率の元サイズを除外したので表示サイズへ変換する
		String tempZoomType = sharedPreferences.getString(DEF.KEY_ZOOMTYPE, "4");
		if (tempZoomType.equals("1") || tempZoomType.equals("2")) {
			if (tempZoomType.equals("1")) tempZoomType = "4";
			if (tempZoomType.equals("2")) tempZoomType = "6";
			// 変換後の値を保存する
			SharedPreferences.Editor ed = sharedPreferences.edit();
			ed.putString(DEF.KEY_ZOOMTYPE, tempZoomType);
			ed.apply();
		}

		mNotice = SetCommonActivity.getForceHideStatusBar(sharedPreferences);
		if (mNotice) {
			// 通知領域非表示
			getWindow().addFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN);
		}
		mImmEnable = SetCommonActivity.getForceHideNavigationBar(sharedPreferences);
		if (mImmEnable && mSdkVersion >= 19) {
			int uiOptions = getWindow().getDecorView().getSystemUiVisibility();
				uiOptions |= View.SYSTEM_UI_FLAG_HIDE_NAVIGATION;
				uiOptions |= View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY;
				getWindow().getDecorView().setSystemUiVisibility(uiOptions);
		}
		SetCommonActivity.SetOrientationEventListener(this, sharedPreferences);

		addPreferencesFromResource(R.xml.image);
		mViewRota = (ListPreference)getPreferenceScreen().findPreference(DEF.KEY_VIEWROTA);
		mFileSort = (ListPreference)getPreferenceScreen().findPreference(DEF.KEY_FILESORT);

		mIniScale  = (ListPreference)getPreferenceScreen().findPreference(DEF.KEY_INISCALE);
		mPageWay   = (ListPreference)getPreferenceScreen().findPreference(DEF.KEY_PAGEWAY);
		mInitView  = (ListPreference)getPreferenceScreen().findPreference(DEF.KEY_INITVIEW);

		mZoomType  = (ListPreference)getPreferenceScreen().findPreference(DEF.KEY_ZOOMTYPE);

		mAlgoMode   = (ListPreference)getPreferenceScreen().findPreference(DEF.KEY_ALGOMODE);
		mScrlWay    = (ListPreference)getPreferenceScreen().findPreference(DEF.KEY_SCRLWAY);

		mMgnCut     = (ListPreference)getPreferenceScreen().findPreference(DEF.KEY_MARGINCUT);
		mMgnCutColor = (ListPreference)getPreferenceScreen().findPreference(DEF.KEY_MARGINCUTCOLOR);
		mEffect     = (ListPreference)getPreferenceScreen().findPreference(DEF.KEY_EFFECTLIST);
		mDisplayPosition = (ListPreference)getPreferenceScreen().findPreference(DEF.KEY_DISPLAYPOSITION);

		mTapPattern = (OperationPreference)getPreferenceScreen().findPreference(DEF.KEY_TAPPATTERN);
		mPageNumber = (PageNumberPreference)getPreferenceScreen().findPreference(DEF.KEY_PAGENUMBER);

		mTimeAndBattery = (TimeAndBatteryPreference) getPreferenceScreen().findPreference(DEF.KEY_TIMEANDBATTERY);

		mViewPt    = (ListPreference)getPreferenceScreen().findPreference(DEF.KEY_VIEWPT);
		mVolKey    = (ListPreference)getPreferenceScreen().findPreference(DEF.KEY_VOLKEY);

		mQuality  = (ListPreference)getPreferenceScreen().findPreference(DEF.KEY_QUALITY);

		mLastPage = (ListPreference)getPreferenceScreen().findPreference(DEF.KEY_LASTPAGE);
		mPageSel = (ListPreference)getPreferenceScreen().findPreference(DEF.KEY_PAGESELECT);
		mScrollMode = (ListPreference)getPreferenceScreen().findPreference(DEF.KEY_SCROLLMODE);
		mCornerTouchLimitEnable = (CheckBoxPreference) findPreference(DEF.KEY_CORNERTOUCHLIMITENABLE);
		mCornerTouchHLimit = (CornerTouchHLimitSeekbar)getPreferenceScreen().findPreference(DEF.KEY_CORNERTOUCHHLIMIT);

		mImageDownloadFormat = (ListPreference)getPreferenceScreen().findPreference(DEF.KEY_IMAGEDOWNLOADFORMAT);
		mImageDownloadFilename = (EditTextPreference) getPreferenceScreen().findPreference(DEF.KEY_IMAGEDOWNLOADFILENAME);
		mImageDialogStart = (ImageDialogStartSeekbar)getPreferenceScreen().findPreference(DEF.KEY_IMAGEDIALOGSTARTTIME);
		mImageDialogDisplayScaleEnable = (CheckBoxPreference) findPreference(DEF.KEY_IMAGEDIALOGDISPLAYSCALEENABLE);
		mImageDialogDisplayScale = (ImageDialogDisplayScaleSeekbar)getPreferenceScreen().findPreference(DEF.KEY_IMAGEDIALOGDISPLAYSCALE);

		if (mImageDownloadFilename != null) {
			// 画像の保存時のファイル名の設定
			mImageDownloadFilename.setOnPreferenceChangeListener(new Preference.OnPreferenceChangeListener() {
				@Override
				public boolean onPreferenceChange(Preference preference, Object newValue) {
					String Str = (String) newValue;
					if (!isValidImageDownloadFilename(Str)) {
						Toast.makeText(SetImageActivity.this, getString(R.string.ValidFilename), Toast.LENGTH_SHORT).show();
						// 不正な場合は変更を保存しない
						return false;
					}
					return true;
				}
			});
		}

		dirPreference = findPreference("pref_dir_selector");
		if (dirPreference != null) {
			// 初期フォルダの選択
			mStartpath = getImageDownloadDirectorySummary(sharedPreferences);
			dirPreference.setSummary(mStartpath);
			dirPreference.setOnPreferenceClickListener(preference -> {
				// システムファイルピッカーを呼び出すためのパラメータの設定開始
				Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT_TREE);
				// 権限の永続化
				intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION | Intent.FLAG_GRANT_WRITE_URI_PERMISSION | Intent.FLAG_GRANT_PERSISTABLE_URI_PERMISSION | Intent.FLAG_GRANT_PREFIX_URI_PERMISSION);
				if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.O && mStartpath != null && mStartpath.startsWith("content://")) {
					// ストレージアクセスフレームワークの場合
					// 現在設定されているフォルダを初期位置として開く
					intent.putExtra(android.provider.DocumentsContract.EXTRA_INITIAL_URI, Uri.parse(mStartpath));
				}
				// システムファイルピッカーを起動
				startActivityForResult(intent, DEF.APP_STORAGE_ACCESS_REQUEST_CODE);
				return true;
			});
		}

		mResources = getResources();

		// ListViewの位置を元に戻す
		ListViewScrollUtils.restorePosition(this, getListView());

		// 項目選択
		PreferenceScreen onlineHelp = (PreferenceScreen) findPreference(DEF.KEY_IMAGEHELP);
		onlineHelp.setOnPreferenceClickListener(new OnPreferenceClickListener() {
			@Override
			public boolean onPreferenceClick(Preference preference) {
				// Activityの遷移
				Resources res = getResources();
				String url = res.getString(R.string.url_image);	// 設定画面
				Intent intent;
				intent = new Intent(SetImageActivity.this, HelpActivity.class);
				intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
				intent.putExtra("Url", url);
				startActivity(intent);
				return true;
			}
		});

		if (!getCornerTouchLimitEnable(sharedPreferences)) {
			mCornerTouchHLimit.setEnabled(false);
		}
		mCornerTouchLimitEnable.setOnPreferenceChangeListener(new android.preference.Preference.OnPreferenceChangeListener() {
			@Override
			public boolean onPreferenceChange(android.preference.Preference preference, Object newValue) {
				// newValue には新しいチェック状態(Boolean)が入ってくる
				boolean isChecked = (Boolean) newValue;
				mCornerTouchHLimit.setEnabled(isChecked);
				// trueを返すと設定値が保存される
				return true;
			}
		});
		if (!getImageDialogDisplayScaleEnable(sharedPreferences)) {
			mImageDialogDisplayScale.setEnabled(false);
		}
		mImageDialogDisplayScaleEnable.setOnPreferenceChangeListener(new android.preference.Preference.OnPreferenceChangeListener() {
			@Override
			public boolean onPreferenceChange(android.preference.Preference preference, Object newValue) {
				// newValue には新しいチェック状態(Boolean)が入ってくる
				boolean isChecked = (Boolean) newValue;
				mImageDialogDisplayScale.setEnabled(isChecked);
				// trueを返すと設定値が保存される
				return true;
			}
		});
		ButtonPreferenceCategory startupCategory = (ButtonPreferenceCategory) findPreference("startup_category");
		if (startupCategory != null) {
			startupCategory.setOnButtonClickListener(() -> {
				// 初期設定に戻す
				SharedPreferences.Editor ed = sharedPreferences.edit();
				ed.putString(DEF.KEY_INISCALE, Integer.toString(DEF.DEFAULT_INISCHALE));
				ed.putString(DEF.KEY_INITVIEW, Integer.toString(DEF.DEFAULT_INITVIEW));
				ed.putString(DEF.KEY_ALGOMODE, "2");
				ed.putString(DEF.KEY_MARGINCUT, "0");
				ed.putString(DEF.KEY_MARGINCUTCOLOR, "0");
				ed.putString(DEF.KEY_DISPLAYPOSITION, "0");
				ed.apply();
				// アクティビティを再起動
				ListViewScrollUtils.restartActivityWithPosition(this, getListView());
			});
		}
		ButtonPreferenceCategory displayrelatedCategory = (ButtonPreferenceCategory) findPreference("displayrelated_category");
		if (displayrelatedCategory != null) {
			displayrelatedCategory.setOnButtonClickListener(() -> {
				// 初期設定に戻す
				SharedPreferences.Editor ed = sharedPreferences.edit();
				ed.putBoolean(DEF.KEY_NOTICE, true);
				ed.putBoolean(DEF.KEY_NOSLEEP, false);
				ed.putString(DEF.KEY_VIEWROTA, "0");
				ed.putString(DEF.KEY_FILESORT, "1");
				ed.putBoolean(DEF.KEY_IMAGESORT, false);
				ed.putString(DEF.KEY_PAGEWAY, "0");
				ed.putBoolean(DEF.KEY_NOEXPAND, true);
				ed.putBoolean(DEF.KEY_FITDUAL, true);
				ed.putBoolean(DEF.KEY_ZOOMOFF, false);
				ed.putString(DEF.KEY_ZOOMTYPE, "4");
				ed.putBoolean(DEF.KEY_CMARGIN, true);
				ed.putBoolean(DEF.KEY_CSHADOW, false);
				ed.putString(DEF.KEY_EFFECTLIST, "1");
				ed.putString(DEF.KEY_VIEWPT , "0");
				ed.putBoolean(DEF.KEY_PREVREV, true);
				ed.putBoolean(DEF.KEY_TIMEDISP, DEF.DEFAULT_TIMEDISP);
				ed.putInt(DEF.KEY_TIMEFORMAT, DEF.DEFAULT_TIMEFORMAT);
				ed.putInt(DEF.KEY_TIMEPOS, DEF.DEFAULT_TIMEPOS);
				ed.putInt(DEF.KEY_TIMESIZE, DEF.DEFAULT_TIMESIZE);
				ed.putInt(DEF.KEY_TIMECOLOR, DEF.DEFAULT_TIMECOLOR);
				ed.putBoolean(DEF.KEY_FLOATINGICONENABLE, false);
				ed.putBoolean(DEF.KEY_ANIMATIONENABLE, false);
				ed.putBoolean(DEF.KEY_ANIMATIONSCAN, false);
				ed.putBoolean(DEF.KEY_ARCHIVEANIMATIONENABLE, false);
				ed.putBoolean(DEF.KEY_ANIMATIONFORCE, false);
				ed.putBoolean(DEF.KEY_REDUCED, false);
				ed.apply();
				// アクティビティを再起動
				ListViewScrollUtils.restartActivityWithPosition(this, getListView());
			});
		}
		ButtonPreferenceCategory operationrelatedCategory = (ButtonPreferenceCategory) findPreference("operationrelated_category");
		if (operationrelatedCategory != null) {
			operationrelatedCategory.setOnButtonClickListener(() -> {
				// 初期設定に戻す
				SharedPreferences.Editor ed = sharedPreferences.edit();
				ed.putBoolean(DEF.KEY_RETURNKLISTVIEW, true);
				ed.putBoolean(DEF.KEY_CONFIRMBACK, true);
				ed.putString(DEF.KEY_LASTPAGE, "1");
				ed.putBoolean(DEF.KEY_SAVEPAGE, DEF.DEF_SAVEPAGE);
				ed.putString(DEF.KEY_SCRLWAY, "0");
				ed.putBoolean(DEF.KEY_DELSHARE, true);
				ed.putBoolean(DEF.KEY_CHGPAGE, DEF.DEFAULT_CHGPAGE);
				ed.putBoolean(DEF.KEY_VIBFLAG, false);
				ed.putString(DEF.KEY_VOLKEY, "1");
				ed.putBoolean(DEF.KEY_TAPSCRL, false);
				ed.putBoolean(DEF.KEY_FLICKPAGE, true);
				ed.putBoolean(DEF.KEY_FLICKEDGE, true);
				ed.putBoolean(DEF.KEY_CHGFLICK, false);
				ed.putBoolean(DEF.KEY_SCRLNEXT, false);
				ed.putBoolean(DEF.KEY_VIEWNEXT, false);
				ed.putString(DEF.KEY_SCROLLMODE, "0");
				ed.putBoolean(DEF.KEY_INERTIASCROLL, false);
				ed.putBoolean(DEF.KEY_NEXTFILTER, true);
				ed.putString(DEF.KEY_PAGESELECT, "2");
				ed.putBoolean(DEF.KEY_CHGPAGEKEY, DEF.DEFAULT_CHGPAGEKEY);
				ed.putBoolean(DEF.KEY_SORTCHGPAGE, DEF.DEFAULT_SORTCHGPAGE);
				ed.putBoolean(DEF.KEY_BACKGROUNDPAUSE, false);
				ed.putBoolean(DEF.KEY_DISABLEPAGEBUTTON, false);
				ed.putBoolean(DEF.KEY_ENABLECONTENTSFILE, false);
				ed.putBoolean(DEF.KEY_CHGPAGENEXT, false);
				ed.putBoolean(DEF.KEY_MAKEZOOMSAMEASPINCH, false);
				ed.putBoolean(DEF.KEY_ADJUSTZOOMSAMEASPINCH, false);
				ed.putBoolean(DEF.KEY_CORNERTOUCHLIMITENABLE, false);
				ed.putInt(DEF.KEY_CORNERTOUCHHLIMIT, DEF.DEFAULT_CORNERTOUCHHLIMIT);
				ed.putString(DEF.KEY_IMAGEDOWNLOADFILENAME, DEF.DEFAULT_IMAGEDOWNLOADFILENAME);
				ed.putString(DEF.KEY_IMAGEDOWNLOADFORMAT, "0");
				ed.putBoolean(DEF.KEY_IMAGEDOWNLOADDATETIME, false);
				ed.putString(DEF.KEY_IMAGEDOWNLOAD_DIRECTORY, "");
				ed.putInt(DEF.KEY_IMAGEDIALOGSTARTTIME, DEF.DEFAULT_IMAGEDIALOGSTARTTIME);
				ed.putBoolean(DEF.KEY_IMAGEDIALOGDISPLAYSCALEENABLE, false);
				ed.putInt(DEF.KEY_IMAGEDIALOGDISPLAYSCALE, DEF.DEFAULT_IMAGEDIALOGDISPLAYSCALE);
				ed.apply();
				// アクティビティを再起動
				ListViewScrollUtils.restartActivityWithPosition(this, getListView());
			});
		}
		// 画面の描画準備が終わった直後に画面内の全タイトル部品を探して制限を解除する
		PreferenceHelper.enableMultilineTitles(getWindow().getDecorView());
		// ダイアログから渡された target_key を受け取る
		String targetKey = getIntent().getStringExtra("target_key");
		if (targetKey != null && !targetKey.isEmpty()) {
			// リストの描画が完了した後に該当の位置までスクロールさせる
			getListView().post(() -> {
				scrollToPreferenceInActivity(targetKey);
			});
		}
	}
	// PreferenceActivityのListViewからKeyを探してスクロールする
	private void scrollToPreferenceInActivity(String targetKey) {
		ListAdapter adapter = getListView().getAdapter();
		if (adapter != null) {
			for (int i = 0; i < adapter.getCount(); i++) {
				Object item = adapter.getItem(i);
				if (item instanceof Preference) {
					Preference pref = (Preference) item;
					if (targetKey.equals(pref.getKey())) {
						// 一致するKeyが見つかったらその位置へスクロール
						getListView().setSelection(i);
						break;
					}
				}
			}
		}
	}

	// システムファイルピッカーから戻ってきたときの処理を受け取る
	@Override
	protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
		super.onActivityResult(requestCode, resultCode, data);
		if (requestCode != DEF.APP_STORAGE_ACCESS_REQUEST_CODE || resultCode != RESULT_OK || data == null) {
			return;
		}
		Uri treeUri = data.getData();
		if (treeUri == null) {
			Toast.makeText(this, getString(R.string.fileerror), Toast.LENGTH_SHORT).show();
			return;
		}
		int takeFlags = data.getFlags() & (Intent.FLAG_GRANT_READ_URI_PERMISSION | Intent.FLAG_GRANT_WRITE_URI_PERMISSION);
		if (takeFlags == 0) {
			Toast.makeText(this, getString(R.string.fileerror), Toast.LENGTH_SHORT).show();
			return;
		}
		String selectedUriStr = treeUri.toString();
		String previousUriStr = sharedPreferences.getString(DEF.KEY_IMAGEDOWNLOAD_DIRECTORY, null);
		try {
			// 取得した URI へのアクセス権を、アプリ終了や端末再起動後も保持する
			ContentResolver resolver = getContentResolver();
			resolver.takePersistableUriPermission(treeUri, takeFlags);
			// 以前と異なるcontent:// URIに変わった場合は古い永続化権限を解放
			if (previousUriStr != null && !previousUriStr.equals(selectedUriStr) && previousUriStr.startsWith("content://")) {
				try {
					resolver.releasePersistableUriPermission(Uri.parse(previousUriStr), takeFlags);
				}
				catch (SecurityException ignored) {
					// すでに失効している場合は無視
				}
			}
			// 保存
			SharedPreferences.Editor ed = sharedPreferences.edit();
			ed.putString(DEF.KEY_IMAGEDOWNLOAD_DIRECTORY, selectedUriStr);
			ed.apply();
			mStartpath = selectedUriStr;
			if (dirPreference != null) {
				dirPreference.setSummary(selectedUriStr);
			}
			Toast.makeText(this, getString(R.string.SelectedPath) + " " + selectedUriStr, Toast.LENGTH_LONG).show();
		}
		catch (SecurityException e) {
			Logcat.e(Logcat.LOG_LEVEL_WARN, "永続化権限の取得に失敗しました. uri=" + treeUri, e);
			Toast.makeText(this, getString(R.string.fileerror) + " " + e.getMessage(), Toast.LENGTH_LONG).show();
		}
	}

	@Override
	protected void onResume() {
		super.onResume();

		SharedPreferences sharedPreferences = getPreferenceScreen().getSharedPreferences();
		sharedPreferences.registerOnSharedPreferenceChangeListener(this);

		mViewRota.setSummary(getViewRotaSummary(sharedPreferences));	// イメージ画面の回転制御
		mFileSort.setSummary(getFileSortSummary(sharedPreferences));	// 書庫内ファイルソート

		mIniScale.setSummary(getIniScaleSummary(sharedPreferences));	// 初期拡大モード
		mPageWay.setSummary(getPageWaySummary(sharedPreferences));		// ページめくり方向
		mInitView.setSummary(getInitViewSummary(sharedPreferences));	// 表示モード

		mZoomType.setSummary(getZoomTypeSummary(sharedPreferences));	// ルーペ拡大率

		mAlgoMode.setSummary(getAlgoModeSummary(sharedPreferences));	// 補間方式

		mScrlWay.setSummary(getScrlWaySummary(sharedPreferences));		// スクロール方向

		mMgnCut.setSummary(getMgnCutSummary(sharedPreferences));		// 余白削除
		mMgnCutColor.setSummary(getMgnCutColorSummary(sharedPreferences));		// 余白削除の色
		mEffect.setSummary(getEffectSummary(sharedPreferences));		// エフェクト
		mDisplayPosition.setSummary(getDisplayPositionSummary(sharedPreferences));

		mTapPattern.setSummary(SetImageText.getTapPatternSummary(mResources, sharedPreferences));	// 操作パターン
		mPageNumber.setSummary(getPageNumberSummary(sharedPreferences));	// ページ表示

		mTimeAndBattery.setSummary(getTimeSummary(sharedPreferences));	// 時刻と充電表示

		mViewPt.setSummary(SetImageText.getViewPtSummary(mResources, sharedPreferences));		// イメージ画面の回転制御
		mVolKey.setSummary(SetImageText.getVolKeySummary(mResources, sharedPreferences));		// Volキー動作

		mLastPage.setSummary(SetImageText.getLastPageSummary(mResources, sharedPreferences));	// 最終ページでの確認
		mPageSel.setSummary(SetImageText.getPageSelectSummary(mResources, sharedPreferences));		// ページ選択方法
		mScrollMode.setSummary(getScrollModeSummary(sharedPreferences));
		mCornerTouchHLimit.setSummary(getCornerTouchHLimitSummary(sharedPreferences));
		mImageDownloadFormat.setSummary(getImageDownloadFormatSummary(sharedPreferences));
		mImageDownloadFilename.setSummary(getImageDownloadFilenameSummary(sharedPreferences));
		mImageDialogStart.setSummary(getImageDialogStartSummary(sharedPreferences));
		mImageDialogDisplayScale.setSummary(getImageDialogDisplayScaleSummary(sharedPreferences));

		SetCommonActivity.SetOrientationEventListenerEnable(sharedPreferences);
	}

	@Override
	protected void onPause() {
		super.onPause();
		getPreferenceScreen().getSharedPreferences().unregisterOnSharedPreferenceChangeListener(this);
		SharedPreferences sharedPreferences = getPreferenceScreen().getSharedPreferences();
		SetCommonActivity.SetOrientationEventListenerDisable(sharedPreferences);
	}

	public void onSharedPreferenceChanged(SharedPreferences sharedPreferences, String key) {
		if(key.equals(DEF.KEY_VIEWROTA)){
			//
			mViewRota.setSummary(getViewRotaSummary(sharedPreferences));
		}
		else if(key.equals(DEF.KEY_FILESORT)){
			//
			mFileSort.setSummary(getFileSortSummary(sharedPreferences));
		}
		else if(key.equals(DEF.KEY_INISCALE)){
			//
			mIniScale.setSummary(getIniScaleSummary(sharedPreferences));
		}
		else if(key.equals(DEF.KEY_PAGEWAY)){
			//
			mPageWay.setSummary(getPageWaySummary(sharedPreferences));
		}
		else if(key.equals(DEF.KEY_INITVIEW)){
			//
			mInitView.setSummary(getInitViewSummary(sharedPreferences));
		}
		else if(key.equals(DEF.KEY_ZOOMTYPE)){
			//
			mZoomType.setSummary(getZoomTypeSummary(sharedPreferences));
		}
		else if(key.equals(DEF.KEY_ALGOMODE)){
			//
			mAlgoMode.setSummary(getAlgoModeSummary(sharedPreferences));
		}
		else if(key.equals(DEF.KEY_SCRLWAY)){
			//
			mScrlWay.setSummary(getScrlWaySummary(sharedPreferences));
		}
		else if(key.equals(DEF.KEY_MARGINCUT)){
			//
			mMgnCut.setSummary(getMgnCutSummary(sharedPreferences));
		}
		else if(key.equals(DEF.KEY_MARGINCUTCOLOR)){
			//
			mMgnCutColor.setSummary(getMgnCutColorSummary(sharedPreferences));
		}
		else if(key.equals(DEF.KEY_DISPLAYPOSITION)){
			mDisplayPosition.setSummary(getDisplayPositionSummary(sharedPreferences));
		}
		else if(key.equals(DEF.KEY_EFFECTLIST)){
			//
			mEffect.setSummary(getEffectSummary(sharedPreferences));
		}
		else if(key.equals(DEF.KEY_TAPPATTERN) || key.equals(DEF.KEY_TAPRATE)){
			//
			mTapPattern.setSummary(SetImageText.getTapPatternSummary(mResources, sharedPreferences));
		}
		else if(key.equals(DEF.KEY_PNUMDISP) || key.equals(DEF.KEY_PNUMFORMAT) || key.equals(DEF.KEY_PNUMPOS) || key.equals(DEF.KEY_PNUMSIZE) || key.equals(DEF.KEY_PNUMCOLOR)){
			//
			mPageNumber.setSummary(getPageNumberSummary(sharedPreferences));
		}
		else if(key.equals(DEF.KEY_TIMEDISP) || key.equals(DEF.KEY_TIMEFORMAT) || key.equals(DEF.KEY_TIMEPOS) || key.equals(DEF.KEY_TIMESIZE) || key.equals(DEF.KEY_TIMECOLOR)){
			//
			mTimeAndBattery.setSummary(getTimeSummary(sharedPreferences));
		}
		else if(key.equals(DEF.KEY_VIEWPT)){
			//
			mViewPt.setSummary(SetImageText.getViewPtSummary(mResources, sharedPreferences));
		}
		else if(key.equals(DEF.KEY_VOLKEY)){
			//
			mVolKey.setSummary(SetImageText.getVolKeySummary(mResources, sharedPreferences));
		}
		else if(key.equals(DEF.KEY_LASTPAGE)){
			//
			mLastPage.setSummary(SetImageText.getLastPageSummary(mResources, sharedPreferences));
		}
		else if(key.equals(DEF.KEY_PAGESELECT)){
			//
			mPageSel.setSummary(SetImageText.getPageSelectSummary(mResources, sharedPreferences));
		}
		else if(key.equals(DEF.KEY_SCROLLMODE)){
			//
			mScrollMode.setSummary(getScrollModeSummary(sharedPreferences));
		}
		else if(key.equals(DEF.KEY_CORNERTOUCHHLIMIT)){
			mCornerTouchHLimit.setSummary(getCornerTouchHLimitSummary(sharedPreferences));
		}
		else if(key.equals(DEF.KEY_IMAGEDOWNLOADFORMAT)){
			mImageDownloadFormat.setSummary(getImageDownloadFormatSummary(sharedPreferences));
		}
		else if(key.equals(DEF.KEY_IMAGEDOWNLOADFILENAME)){
			mImageDownloadFilename.setSummary(getImageDownloadFilenameSummary(sharedPreferences));
		}
		else if(key.equals(DEF.KEY_IMAGEDIALOGSTARTTIME)){
			mImageDialogStart.setSummary(getImageDialogStartSummary(sharedPreferences));
		}
		else if(key.equals(DEF.KEY_IMAGEDIALOGDISPLAYSCALE)){
			mImageDialogDisplayScale.setSummary(getImageDialogDisplayScaleSummary(sharedPreferences));
		}
	}

	// 設定の読込
	public static int getPinScale(SharedPreferences sharedPreferences){
		int val = DEF.getInt(sharedPreferences,DEF.KEY_PinchScale, "100");
		if( val < 0 || val > 250 ){
			val = 100;
		}
		return val;
	}

	public static int getViewRota(SharedPreferences sharedPreferences){
		int val = DEF.getInt(sharedPreferences, DEF.KEY_VIEWROTA, "0");
		if( val < 0 || val > RotateName.length ){
			val = 0;
		}
		return val;
	}

	public static int getFileSort(SharedPreferences sharedPreferences){
		int val = DEF.getInt(sharedPreferences, DEF.KEY_FILESORT, "1");
		if( val < 0 || val > 2 ){
			val = 0;
		}
		return val;
	}

	public static int getIniScale(SharedPreferences sharedPreferences){
		int val = DEF.getInt(sharedPreferences, DEF.KEY_INISCALE, "5");
		if( val < 0 || val >= ScaleName.length ){
			val = 0;
		}
		return val;
	}

	public static int getPageWay(SharedPreferences sharedPreferences){
		int val = DEF.getInt(sharedPreferences, DEF.KEY_PAGEWAY, "0");
		if( val < 0 || val > 2 ){
			val = 0;
		}
		return val;
	}

	public static int getInitView(SharedPreferences sharedPreferences){
		int val = DEF.getInt(sharedPreferences, DEF.KEY_INITVIEW, "1");
		if(val < 0 || val >= ViewName.length){
			val = 1;
		}
		return val;
	}

	public static int getZoomType(SharedPreferences sharedPreferences){
		int val = DEF.getInt(sharedPreferences, DEF.KEY_ZOOMTYPE, "4");
		if (val < 0 || val >= LoupeName.length){
			val = 0;
		}
		return val;
	}

	public static int getAlgoMode(SharedPreferences sharedPreferences){
		int val = DEF.getInt(sharedPreferences, DEF.KEY_ALGOMODE, "2");
		if (val < 0 || val >= AlgoModeName.length){
			val = 2;
		}
		return val;
	}

	public static int getScrlWay(SharedPreferences sharedPreferences){
		int val = DEF.getInt(sharedPreferences, DEF.KEY_SCRLWAY, "0");
		if (val < 0 || val >= ScrlWayName.length){
			val = 0;
		}
		return val;
	}

	public static int getEffect(SharedPreferences sharedPreferences){
		int val = DEF.getInt(sharedPreferences, DEF.KEY_EFFECTLIST, "1");
		if( val < 0 || val > EffectName.length){
			val = 1;
		}
		return val;
	}

	public static int getMgnCut(SharedPreferences sharedPreferences){
		int val = DEF.getInt(sharedPreferences, DEF.KEY_MARGINCUT, "0");
		if (val < 0 || val >= MgnCutName.length){
			val = 0;
		}
		return val;
	}

	public static int getMgnCutColor(SharedPreferences sharedPreferences){
		int val = DEF.getInt(sharedPreferences, DEF.KEY_MARGINCUTCOLOR, "0");
		if (val < 0 || val >= MgnCutColorName.length){
			val = 0;
		}
		return val;
	}

	public static int getDisplayPosition(SharedPreferences sharedPreferences){
		int val = DEF.getInt(sharedPreferences, DEF.KEY_DISPLAYPOSITION, "0");
		if (val < 0 || val >= DisplayPositionName.length){
			val = 0;
		}
		return val;
	}

	public static int getBright(SharedPreferences sharedPreferences){
		int val = DEF.getInt(sharedPreferences, DEF.KEY_BRIGHT, "0");
		return val;
	}

	public static int getGamma(SharedPreferences sharedPreferences){
		int val = DEF.getInt(sharedPreferences, DEF.KEY_GAMMA, "0");
		return val;
	}

	public static int getContrast(SharedPreferences sharedPreferences){
		int val = DEF.getInt(sharedPreferences, DEF.KEY_CONTRAST, "50");
		return val;
	}

	public static int getHue(SharedPreferences sharedPreferences){
		int val = DEF.getInt(sharedPreferences, DEF.KEY_HUE, "0");
		return val;
	}

	public static int getSaturation(SharedPreferences sharedPreferences){
		int val = DEF.getInt(sharedPreferences, DEF.KEY_SATURATION, "100");
		return val;
	}

	public static int getKelvin(SharedPreferences sharedPreferences){
		int val = DEF.getInt(sharedPreferences, DEF.KEY_KELVIN, "35");
		return val;
	}

	public static boolean getCheckRgbLevel(SharedPreferences sharedPreferences){
		boolean flag;
		flag =  DEF.getBoolean(sharedPreferences, DEF.KEY_CHECKRGBLEVEL, false);
		return flag;
	}

	public static int getRedLevel(SharedPreferences sharedPreferences){
		int val = DEF.getInt(sharedPreferences, DEF.KEY_REDLEVEL, "100");
		return val;
	}

	public static int getGreenLevel(SharedPreferences sharedPreferences){
		int val = DEF.getInt(sharedPreferences, DEF.KEY_GREENLEVEL, "100");
		return val;
	}

	public static int getBlueLevel(SharedPreferences sharedPreferences){
		int val = DEF.getInt(sharedPreferences, DEF.KEY_BLUELEVEL, "100");
		return val;
	}

	public static int getBkLight(SharedPreferences sharedPreferences){
		int val = DEF.getInt(sharedPreferences, DEF.KEY_BKLIGHT, "11");
		return val;
	}

	public static int getPnumFormat(SharedPreferences sharedPreferences){
		int val = DEF.getInt(sharedPreferences, DEF.KEY_PNUMFORMAT, DEF.DEFAULT_PNUMFORMAT);
		if( val < 0 || val >= PnumFormatName.length){
			val = 1;
		}
		return val;
	}

	public static int getPnumPos(SharedPreferences sharedPreferences){
		int val = DEF.getInt(sharedPreferences, DEF.KEY_PNUMPOS, DEF.DEFAULT_PNUMPOS);
		if( val < 0 || val >= PnumPosName.length){
			val = 5;
		}
		return val;
	}

	public static int getPnumSize(SharedPreferences sharedPreferences){
		int val = DEF.getInt(sharedPreferences, DEF.KEY_PNUMSIZE, DEF.DEFAULT_PNUMSIZE);
		return val;
	}

	public static boolean getPnumDisp(SharedPreferences sharedPreferences){
		boolean flag;
		flag =  DEF.getBoolean(sharedPreferences, DEF.KEY_PNUMDISP, DEF.DEFAULT_PNUMDISP);
		return flag;
	}
	
	public static int getPnumColor(SharedPreferences sharedPreferences){
		int val = DEF.getInt(sharedPreferences, DEF.KEY_PNUMCOLOR, DEF.DEFAULT_PNUMCOLOR);
		if( val < 0 || val >= PnumColorName.length){
			val = 1;
		}
		return val;
	}
	
	public static int getTimeFormat(SharedPreferences sharedPreferences){
		int val = DEF.getInt(sharedPreferences, DEF.KEY_TIMEFORMAT, DEF.DEFAULT_TIMEFORMAT);
		if( val < 0 || val >= TimeFormatName.length){
			val = 1;
		}
		return val;
	}

	public static int getTimePos(SharedPreferences sharedPreferences){
		int val = DEF.getInt(sharedPreferences, DEF.KEY_TIMEPOS, DEF.DEFAULT_TIMEPOS);
		if( val < 0 || val >= PnumPosName.length){
			val = 5;
		}
		return val;
	}

	public static int getTimeSize(SharedPreferences sharedPreferences){
		int val = DEF.getInt(sharedPreferences, DEF.KEY_TIMESIZE, DEF.DEFAULT_TIMESIZE);
		return val;
	}

	public static boolean getTimeDisp(SharedPreferences sharedPreferences){
		boolean flag;
		flag =  DEF.getBoolean(sharedPreferences, DEF.KEY_TIMEDISP, DEF.DEFAULT_TIMEDISP);
		return flag;
	}

	public static int getTimeColor(SharedPreferences sharedPreferences){
		int val = DEF.getInt(sharedPreferences, DEF.KEY_TIMECOLOR, DEF.DEFAULT_TIMECOLOR);
		if( val < 0 || val >= PnumColorName.length){
			val = 1;
		}
		return val;
	}

	public static int getSharpen(SharedPreferences sharedPreferences){
		int val = DEF.getInt(sharedPreferences, DEF.KEY_SHARPEN, "0");
		return val;
	}

	public static boolean getGray(SharedPreferences sharedPreferences){
		boolean flag;
		flag =  DEF.getBoolean(sharedPreferences, DEF.KEY_GRAY, false);
		return flag;
	}

	public static boolean getColoring(SharedPreferences sharedPreferences){
		boolean flag;
		flag =  DEF.getBoolean(sharedPreferences, DEF.KEY_COLORING, false);
		return flag;
	}

	public static boolean getInvert(SharedPreferences sharedPreferences){
		boolean flag;
		flag =  DEF.getBoolean(sharedPreferences, DEF.KEY_INVERT, false);
		return flag;
	}

	public static boolean getMoire(SharedPreferences sharedPreferences){
		boolean flag;
		flag =  DEF.getBoolean(sharedPreferences, DEF.KEY_MOIRE, false);
		return flag;
	}

	public static boolean getTopSingle(SharedPreferences sharedPreferences){
		boolean flag;
		flag =  DEF.getBoolean(sharedPreferences, DEF.KEY_TOPSINGLE, false);
		return flag;
	}

	public static boolean getNotice(SharedPreferences sharedPreferences){
		boolean flag;
		flag =  DEF.getBoolean(sharedPreferences, DEF.KEY_NOTICE, true);
		return flag;
	}

	public static boolean getNoSleep(SharedPreferences sharedPreferences){
		boolean flag;
		flag =  DEF.getBoolean(sharedPreferences, DEF.KEY_NOSLEEP, false);
		return flag;
	}

	public static boolean getFitDual(SharedPreferences sharedPreferences){
		boolean flag;
		flag =  DEF.getBoolean(sharedPreferences, DEF.KEY_FITDUAL, true);
		return flag;
	}

	public static boolean getZoomOff(SharedPreferences sharedPreferences){
		boolean flag;
		flag =  DEF.getBoolean(sharedPreferences, DEF.KEY_ZOOMOFF, false);
		return flag;
	}

	public static boolean getCenterMargin(SharedPreferences sharedPreferences){
		boolean flag;
		flag =  DEF.getBoolean(sharedPreferences, DEF.KEY_CMARGIN, true);
		return flag;
	}

	public static boolean getCenterShadow(SharedPreferences sharedPreferences){
		boolean flag;
		flag =  DEF.getBoolean(sharedPreferences, DEF.KEY_CSHADOW, false);
		return flag;
	}

	public static boolean getNoExpand(SharedPreferences sharedPreferences){
		boolean flag;
		flag =  DEF.getBoolean(sharedPreferences, DEF.KEY_NOEXPAND, true);
		return flag;
	}

	public static boolean getScrlNext(SharedPreferences sharedPreferences){
		boolean flag;
		flag =  DEF.getBoolean(sharedPreferences, DEF.KEY_SCRLNEXT, false);
		return flag;
	}

	public static boolean getViewNext(SharedPreferences sharedPreferences){
		boolean flag;
		flag =  DEF.getBoolean(sharedPreferences, DEF.KEY_VIEWNEXT, false);
		return flag;
	}

	public static boolean getNextFilter(SharedPreferences sharedPreferences){
		boolean flag;
		flag =  DEF.getBoolean(sharedPreferences, DEF.KEY_NEXTFILTER, true);
		return flag;
	}

	//	public static boolean getEffect(SharedPreferences sharedPreferences){
//		boolean flag;
//		flag =  DEF.getBoolean(sharedPreferences, DEF.KEY_EFFECT, true);
//		return flag;
//	}

	public static boolean getDelShare(SharedPreferences sharedPreferences){
		boolean flag;
		flag =  DEF.getBoolean(sharedPreferences, DEF.KEY_DELSHARE, true);
		return flag;
	}

	public static boolean getBackgroundPause(SharedPreferences sharedPreferences){
		boolean flag;
		flag =  DEF.getBoolean(sharedPreferences, DEF.KEY_BACKGROUNDPAUSE, false);
		return flag;
	}

	public static boolean getAnimationEnable(SharedPreferences sharedPreferences){
		boolean flag;
		flag =  DEF.getBoolean(sharedPreferences, DEF.KEY_ANIMATIONENABLE, false);
		return flag;
	}

	public static boolean getAnimationScan(SharedPreferences sharedPreferences){
		boolean flag;
		flag =  DEF.getBoolean(sharedPreferences, DEF.KEY_ANIMATIONSCAN, false);
		return flag;
	}

	public static boolean getArchiveAnimationEnable(SharedPreferences sharedPreferences){
		boolean flag;
		flag =  DEF.getBoolean(sharedPreferences, DEF.KEY_ARCHIVEANIMATIONENABLE, false);
		return flag;
	}

	public static boolean getAnimationForce(SharedPreferences sharedPreferences){
		boolean flag;
		flag =  DEF.getBoolean(sharedPreferences, DEF.KEY_ANIMATIONFORCE, false);
		return flag;
	}

	public static int getScrollMode(SharedPreferences sharedPreferences){
		int val = DEF.getInt(sharedPreferences, DEF.KEY_SCROLLMODE, "0");
		if (val < 0 || val >= ScrollMode.length){
			val = 0;
		}
		return val;
	}

	public static boolean getInertiaScroll(SharedPreferences sharedPreferences){
		boolean flag;
		flag =  DEF.getBoolean(sharedPreferences, DEF.KEY_INERTIASCROLL, false);
		return flag;
	}

	public static boolean getDisablePageButton(SharedPreferences sharedPreferences){
		boolean flag;
		flag =  DEF.getBoolean(sharedPreferences, DEF.KEY_DISABLEPAGEBUTTON, false);
		return flag;
	}

	public static boolean getReduced(SharedPreferences sharedPreferences){
		boolean flag;
		flag =  DEF.getBoolean(sharedPreferences, DEF.KEY_REDUCED, false);
		return flag;
	}

	public static boolean getEnableContentsFile(SharedPreferences sharedPreferences){
		boolean flag;
		flag =  DEF.getBoolean(sharedPreferences, DEF.KEY_ENABLECONTENTSFILE, false);
		return flag;
	}

	public static boolean getImageSort(SharedPreferences sharedPreferences){
		boolean flag;
		flag =  DEF.getBoolean(sharedPreferences, DEF.KEY_IMAGESORT, false);
		return flag;
	}

	public static boolean getChgPageNext(SharedPreferences sharedPreferences){
		boolean flag;
		flag =  DEF.getBoolean(sharedPreferences, DEF.KEY_CHGPAGENEXT, false);
		return flag;
	}

	public static boolean getMakeZoomSameAsPinch(SharedPreferences sharedPreferences){
		boolean flag;
		flag =  DEF.getBoolean(sharedPreferences, DEF.KEY_MAKEZOOMSAMEASPINCH, false);
		return flag;
	}

	public static boolean getAdjustZoomSameAsPinch(SharedPreferences sharedPreferences){
		boolean flag;
		flag =  DEF.getBoolean(sharedPreferences, DEF.KEY_ADJUSTZOOMSAMEASPINCH, false);
		return flag;
	}

	public static boolean getCornerTouchLimitEnable(SharedPreferences sharedPreferences){
		boolean flag;
		flag =  DEF.getBoolean(sharedPreferences, DEF.KEY_CORNERTOUCHLIMITENABLE, false);
		return flag;
	}

	public static int getCornerTouchHLimit(SharedPreferences sharedPreferences){
		int num =  DEF.getInt(sharedPreferences, DEF.KEY_CORNERTOUCHHLIMIT, DEF.DEFAULT_CORNERTOUCHHLIMIT);
		return num;
	}

	public static int getImageDownloadFormat(SharedPreferences sharedPreferences){
		int val = DEF.getInt(sharedPreferences, DEF.KEY_IMAGEDOWNLOADFORMAT, "0");
		if (val < 0 || val >= ImageDownloadFormat.length){
			val = 0;
		}
		return val;
	}

	public static String getImageDownloadFilename(SharedPreferences sharedPreferences){
		String val = sharedPreferences.getString(DEF.KEY_IMAGEDOWNLOADFILENAME, DEF.DEFAULT_IMAGEDOWNLOADFILENAME);
		return val;
	}

	public static String getImageDownloadDirectory(SharedPreferences sharedPreferences){
		File defaultDownloadDir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS);
		String defaultpath = "";
		try {
			defaultpath = new String(Files.readAllBytes(defaultDownloadDir.toPath()), StandardCharsets.UTF_8);
		}
		catch (Exception e) {
		}
		String val = sharedPreferences.getString(DEF.KEY_IMAGEDOWNLOAD_DIRECTORY, defaultpath);
		return val;
	}

	public static boolean getImageDownloadDateTime(SharedPreferences sharedPreferences){
		boolean flag;
		flag =  DEF.getBoolean(sharedPreferences, DEF.KEY_IMAGEDOWNLOADDATETIME, false);
		return flag;
	}

	public static int getImageDialogStart(SharedPreferences sharedPreferences){
		int num =  DEF.getInt(sharedPreferences, DEF.KEY_IMAGEDIALOGSTARTTIME, DEF.DEFAULT_IMAGEDIALOGSTARTTIME);
		return num;
	}

	public static boolean getImageDialogDisplayScaleEnable(SharedPreferences sharedPreferences){
		boolean flag;
		flag =  DEF.getBoolean(sharedPreferences, DEF.KEY_IMAGEDIALOGDISPLAYSCALEENABLE, false);
		return flag;
	}

	public static int getImageDialogDisplayScale(SharedPreferences sharedPreferences){
		int num =  DEF.getInt(sharedPreferences, DEF.KEY_IMAGEDIALOGDISPLAYSCALE, DEF.DEFAULT_IMAGEDIALOGDISPLAYSCALE);
		return num;
	}

	// 設定の読込(定義変更中)
	private String getViewRotaSummary(SharedPreferences sharedPreferences){
		int val = getViewRota(sharedPreferences);
		Resources res = getResources();
		return res.getString(RotateName[val]);
	}

	private String getFileSortSummary(SharedPreferences sharedPreferences){
		int val = getFileSort(sharedPreferences);
		Resources res = getResources();
		return res.getString(FileSortName[val]);
	}

	private String getIniScaleSummary(SharedPreferences sharedPreferences){
		int val = getIniScale(sharedPreferences);
		Resources res = getResources();
		return res.getString(ScaleName[val]);
	}

	private String getPageWaySummary(SharedPreferences sharedPreferences){
		int val = getPageWay(sharedPreferences);
		Resources res = getResources();
		return res.getString(PageWayName[val]);
	}

	private String getInitViewSummary(SharedPreferences sharedPreferences){
		int val = getInitView(sharedPreferences);
		Resources res = getResources();
		return res.getString(ViewName[val]);
	}

	private String getZoomTypeSummary(SharedPreferences sharedPreferences){
		int val = getZoomType(sharedPreferences);
		Resources res = getResources();
		return res.getString(LoupeName[val]);
	}

	private String getAlgoModeSummary(SharedPreferences sharedPreferences){
		int val = getAlgoMode(sharedPreferences);
		Resources res = getResources();
		return res.getString(AlgoModeName[val]);
	}

	private String getScrlWaySummary(SharedPreferences sharedPreferences){
		int val = getScrlWay(sharedPreferences);
		Resources res = getResources();
		return res.getString(ScrlWayName[val]);
	}

	private String getMgnCutSummary(SharedPreferences sharedPreferences){
		int val = getMgnCut(sharedPreferences);
		Resources res = getResources();
		return res.getString(MgnCutName[val]);
	}

	private String getMgnCutColorSummary(SharedPreferences sharedPreferences){
		int val = getMgnCutColor(sharedPreferences);
		Resources res = getResources();
		String ret = res.getString(MgnCutColorName[val]);
		return ret;
	}

	private String getDisplayPositionSummary(SharedPreferences sharedPreferences){
		int val = getDisplayPosition(sharedPreferences);
		Resources res = getResources();
		String ret = res.getString(DisplayPositionName[val]);
		return ret;
	}

	private String getEffectSummary(SharedPreferences sharedPreferences){
		int val = getEffect(sharedPreferences);
		Resources res = getResources();
		return res.getString(EffectName[val]);
	}

	private String getPageNumberSummary(SharedPreferences sharedPreferences){
		boolean disp = getPnumDisp(sharedPreferences);
		int format = getPnumFormat(sharedPreferences);
		int pos = getPnumPos(sharedPreferences);
		int size = getPnumSize(sharedPreferences);
		int color = getPnumColor(sharedPreferences);
		Resources res = getResources();

		String summ;
		if (disp) {
			summ = res.getString(PnumFormatName[format])
					+ ", " + res.getString(PnumPosName[pos])
					+ ", " + DEF.getPnumSizeStr(size, res.getString(R.string.unitSumm1))
					+ ", " + res.getString(PnumColorName[color]);
		}
		else {
			summ = res.getString(R.string.pnumnodisp);
		}
		return summ;
	}

	private String getTimeSummary(SharedPreferences sharedPreferences){
		boolean disp = getTimeDisp(sharedPreferences);
		int format = getTimeFormat(sharedPreferences);
		int pos = getTimePos(sharedPreferences);
		int size = getTimeSize(sharedPreferences);
		int color = getTimeColor(sharedPreferences);
		Resources res = getResources();

		String summ;
		if (disp) {
			summ = res.getString(TimeFormatName[format])
					+ ", " + res.getString(PnumPosName[pos])
					+ ", " + DEF.getPnumSizeStr(size, res.getString(R.string.unitSumm1))
					+ ", " + res.getString(PnumColorName[color]);
		}
		else {
			summ = res.getString(R.string.pnumnodisp);
		}
		return summ;
	}

	private String getScrollModeSummary(SharedPreferences sharedPreferences){
		int val = getScrollMode(sharedPreferences);
		Resources res = getResources();
		return res.getString(ScrollMode[val]);
	}

	private String getCornerTouchHLimitSummary(SharedPreferences sharedPreferences){
		int size = getCornerTouchHLimit(sharedPreferences);
		Resources res = getResources();
		String summ1 = res.getString(R.string.srngSumm2);
		return	DEF.getMarginStr(size, summ1);
	}

	private String getImageDownloadFilenameSummary(SharedPreferences sharedPreferences){
		String val = getImageDownloadFilename(sharedPreferences);
		return val;
	}
	private String getImageDownloadFormatSummary(SharedPreferences sharedPreferences){
		int val = getImageDownloadFormat(sharedPreferences);
		Resources res = getResources();
		return res.getString(ImageDownloadFormat[val]);
	}

	private String getImageDownloadDirectorySummary(SharedPreferences sharedPreferences){
		String val = getImageDownloadDirectory(sharedPreferences);
		return val;
	}

	private boolean isValidImageDownloadFilename(String Str) {
		if (Str == null || Str.isEmpty()) {
			return false;
		}
		return true;
	}

	private String getImageDialogStartSummary(SharedPreferences sharedPreferences){
		int size = getImageDialogStart(sharedPreferences);
		Resources res = getResources();
		String summ1 = res.getString(R.string.msecSumm1);
		return	DEF.getMSecStr100(size, summ1);
	}

	private String getImageDialogDisplayScaleSummary(SharedPreferences sharedPreferences){
		int size = getImageDialogDisplayScale(sharedPreferences);
		return	DEF.getImageDialogRatioStr(size);
	}
}
