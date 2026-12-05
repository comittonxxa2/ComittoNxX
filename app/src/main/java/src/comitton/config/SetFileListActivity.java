package src.comitton.config;

import src.comitton.config.seekbar.FontMainSeekbar;
import src.comitton.config.seekbar.FontSubSeekbar;
import src.comitton.config.seekbar.FontTileSeekbar;
import src.comitton.config.seekbar.FontTitleSeekbar;
import src.comitton.config.seekbar.ItemMarginSeekbar;
import src.comitton.config.seekbar.LimitDownloadImageSeekbar;
import src.comitton.config.seekbar.ListThumbSeekbar;
import src.comitton.config.seekbar.MenuLongTapSeekbar;
import src.comitton.config.seekbar.TabSeekbar;
import src.comitton.config.seekbar.ToolbarSeekbar;
import src.comitton.config.seekbar.ListThumbRatioSeekbar;
import src.comitton.config.seekbar.TileThumbRatioSeekbar;
import src.comitton.config.SetCommonActivity;
import src.comitton.fileview.FileSelectActivity;
import src.comitton.helpview.HelpActivity;
import src.comitton.common.DEF;
import src.comitton.common.Logcat;
import jp.dip.muracoro.comittonx.R;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.SharedPreferences.Editor;
import android.content.SharedPreferences.OnSharedPreferenceChangeListener;
import android.content.res.Resources;
import android.os.Bundle;
import android.preference.ListPreference;
import android.preference.Preference;
import android.preference.Preference.OnPreferenceClickListener;
import android.preference.PreferenceActivity;
import android.preference.PreferenceScreen;
import android.view.View;
import android.view.WindowManager;

import android.preference.CheckBoxPreference;
import android.widget.ListAdapter;

import androidx.preference.PreferenceManager;

public class SetFileListActivity extends PreferenceActivity implements OnSharedPreferenceChangeListener {
	private ListPreference mListRota;
	private ListPreference mListSort;
	private ListPreference mBackMode;
	private ListPreference mStartServer;

	private ListPreference mMaxLines;
	private ListPreference mFileDelMenu;
	private ListPreference mFileRenMenu;

	private FontTitleSeekbar mFontTitle;
	private FontMainSeekbar mFontMain;
	private FontSubSeekbar mFontSub;
	private FontTileSeekbar mFontTile;
	private ItemMarginSeekbar mItemMrgn;
	private MenuLongTapSeekbar mMenuLongTap;

	private ListPreference mThumbCache;
	private ListPreference mThumbSortType;
	private ListPreference mThumbCrop;
	private ListPreference mThumbMargin;

	private ToolbarSeekbar mToolbarSeek;
	private TabSeekbar mTabSeek;
	private ListThumbSeekbar mListThumbSeek;
	private ListThumbRatioSeekbar mListThumbRatioSeek;
	private TileThumbRatioSeekbar mTileThumbRatioSeek;

	private ThumbnailPreference mThumbnail;

	private ListPreference mReadTextSetting;
	private ListPreference mReadStyleSetting;
	private ListPreference mReadProgressbarPosition;
	private ListPreference mReadProgressbarWidth;

	private ListPreference mThumbnailGridVertical;
	private ListPreference mThumbnailGridHorizontal;
	private CheckBoxPreference mThumbnailGrid;
	private CheckBoxPreference mTabEnable;
	private CheckBoxPreference mTabRestore;
	private ListPreference mTabStyle;
	private ListPreference mTabLayout;

	private LimitDownloadImageSeekbar mMemLimit;
	private CheckBoxPreference mMemLimitEnable;
	private CheckBoxPreference mSearchSettingIcon;
	private CheckBoxPreference mArchivePasswordIcon;

	private CheckBoxPreference mKeepFilelistCursor;
	private CheckBoxPreference mUpdateReadingRate;

	private boolean mNotice = false;
	private boolean mImmEnable = false;
	private final int mSdkVersion = android.os.Build.VERSION.SDK_INT;

 	public static final int[] ListSortName =
		{ R.string.lsort00		// ソートなし
		, R.string.lsort01		// ファイル名順(ディレクトリ混在)
		, R.string.lsort02		// ファイル名順(ディレクトリ分離)
		, R.string.lsort03		// 新しい順(ディレクトリ混在)
		, R.string.lsort04		// 新しい順(ディレクトリ分離)
		, R.string.lsort05		// 古い順(ディレクトリ混在)
		, R.string.lsort06		// 古い順(ディレクトリ分離)
		, R.string.lsort07		// シャッフル(ディレクトリ混在)
		, R.string.lsort08 };	// シャッフル(ディレクトリ分離)
	public static final int[] FileSortName =
		{ R.string.fsort00		// ソートなし
		, R.string.fsort01		// ファイル名-昇順
		, R.string.fsort02 };	// ファイル名-降順
	public static final int[] RotateName =
		{ R.string.rotaall00		// 回転あり
		, R.string.rotaall01		// 縦固定
		, R.string.rotaall02		// 横固定
		, R.string.rotaall03		// 回転あり(縦上下反転)
		, R.string.rotaall04		// 回転あり(横上下反転)
		, R.string.rotaall05		// 回転あり(縦横上下反転)
		, R.string.rotaall06		// 縦固定(上下反転)
		, R.string.rotaall07 };		// 横固定(上下反転)
	public static final int[] BackModeName =
		{ R.string.bkmode00		// アプリ終了
		, R.string.bkmode01		// 親ディレクトリ
		, R.string.bkmode02 };	// 遷移を戻る
	public static final int[] StartServerName =
		{ R.string.serverlist00
		, R.string.serverlist01
		, R.string.serverlist02
		, R.string.serverlist03
		, R.string.serverlist04
		, R.string.serverlist05
		, R.string.serverlist06
		, R.string.serverlist07
		, R.string.serverlist08
		, R.string.serverlist09
		, R.string.serverlist10 };
	public static final int[] ShowMenu =
		{ R.string.showmenu00		// 表示しない
		, R.string.showmenu01		// 表示する
		, R.string.showmenu02		// ローカルのみ表示
		, R.string.showmenu03 };	// サーバのみ表示
	public static final int[] ThumCacheName =
		{ R.string.thumbcache00		// 保持しない
		, R.string.thumbcache01		// 100まで
		, R.string.thumbcache02		// 500まで
		, R.string.thumbcache03		// 1000まで
		, R.string.thumbcache04 };	// 手動で削除
	public static final int[] ThumSortTypeName =
		{ R.string.thumbsorttype00		// なし
		, R.string.thumbsorttype01		// ローカル
		, R.string.thumbsorttype02		// ローカルとSMB
		, R.string.thumbsorttype03 };	// すべて
	public static final int[] ThumCropName =
			{ R.string.thumbcrop00		// 中央
			, R.string.thumbcrop01		// 左
			, R.string.thumbcrop02		// 右
			, R.string.thumbcrop03	// 幅に合わせる
			, R.string.thumbcrop04 };	// 紙の表紙カバーに合わせる
	public static final int[] ThumMarginName =
			{ R.string.mgncut00		// なし
			, R.string.mgncut01		// 弱
			, R.string.mgncut02		// 中
			, R.string.mgncut03		// 強
			, R.string.mgncut04		// 特上
			, R.string.mgncut05 };		// 最強
	public static final int[] ReadTextName =
			{ R.string.readtext00		// 通常表示
			, R.string.readtext01		// 表示なし
			, R.string.readtext02 };	// 日付サイズの後へ表示
	public static final int[] ReadStyleName =
			{ R.string.readstyle00		// ドーナツチャート
			, R.string.readstyle01 };	// 進捗バー
	public static final int[] ReadProgressPosName =
			{ R.string.readprogresspos00		// ノーマル
			, R.string.readprogresspos01		// 上側
			, R.string.readprogresspos02 };	// 下側
	public static final int[] ReadProgressbarWidth =
			{ R.string.readprogressbarwidth00		// サムネイル画像に合わせる
			, R.string.readprogressbarwidth01 };	// サムネイル表示エリアに合わせる
	public static final int[] TabStyleList =
			{ R.string.tabstyle00		// Webブラウザスタイル
			, R.string.tabstyle01 };	// ＋×ボタン配置スタイル
	public static final int[] TabLayoutList =
			{ R.string.tablayout00		// 画面上側
			, R.string.tablayout01 };	// 画面下側

	@SuppressWarnings("deprecation")
	@Override
	protected void onCreate(Bundle savedInstanceState) {
		super.onCreate(savedInstanceState);

		SharedPreferences sharedPreferences = PreferenceManager.getDefaultSharedPreferences(this);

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

		addPreferencesFromResource(R.xml.filelist);
		mListRota  = (ListPreference)getPreferenceScreen().findPreference(DEF.KEY_LISTROTA);
		mListSort  = (ListPreference)getPreferenceScreen().findPreference(DEF.KEY_LISTSORT);
		mBackMode  = (ListPreference)getPreferenceScreen().findPreference(DEF.KEY_BACKMODE);
		mStartServer = (ListPreference)getPreferenceScreen().findPreference(DEF.KEY_STARTSERVER);
		mMaxLines = (ListPreference)getPreferenceScreen().findPreference(DEF.KEY_MAX_LINES);
		mFileDelMenu = (ListPreference)getPreferenceScreen().findPreference(DEF.KEY_FILEDELMENU);
		mFileRenMenu = (ListPreference)getPreferenceScreen().findPreference(DEF.KEY_FILERENMENU);
		mFontTitle = (FontTitleSeekbar)getPreferenceScreen().findPreference(DEF.KEY_FONTTITLE);
		mFontMain  = (FontMainSeekbar)getPreferenceScreen().findPreference(DEF.KEY_FONTMAIN);
		mFontSub   = (FontSubSeekbar)getPreferenceScreen().findPreference(DEF.KEY_FONTSUB);
		mFontTile  = (FontTileSeekbar)getPreferenceScreen().findPreference(DEF.KEY_FONTTILE);
		mItemMrgn  = (ItemMarginSeekbar)getPreferenceScreen().findPreference(DEF.KEY_ITEMMRGN);
		mThumbnail = (ThumbnailPreference)getPreferenceScreen().findPreference(DEF.KEY_THUMBSEEK);
		mThumbCache = (ListPreference)getPreferenceScreen().findPreference(DEF.KEY_THUMBCACHE);
		mThumbSortType = (ListPreference)getPreferenceScreen().findPreference(DEF.KEY_THUMBSORTTYPE);
		mThumbCrop = (ListPreference)getPreferenceScreen().findPreference(DEF.KEY_THUMBCROP);
		mThumbMargin = (ListPreference)getPreferenceScreen().findPreference(DEF.KEY_THUMBMARGIN);
		mToolbarSeek = (ToolbarSeekbar)getPreferenceScreen().findPreference(DEF.KEY_TOOLBARSEEK);
		mListThumbSeek = (ListThumbSeekbar)getPreferenceScreen().findPreference(DEF.KEY_LISTTHUMBSEEK);
		mMenuLongTap   = (MenuLongTapSeekbar)getPreferenceScreen().findPreference(DEF.KEY_MENULONGTAP);
		mReadTextSetting = (ListPreference)getPreferenceScreen().findPreference(DEF.KEY_READTEXTSETTING);
		mReadStyleSetting = (ListPreference)getPreferenceScreen().findPreference(DEF.KEY_READSTYLESETTING);
		mReadProgressbarPosition = (ListPreference)getPreferenceScreen().findPreference(DEF.KEY_READPROGRESSBARPOSITION);
		mReadProgressbarWidth = (ListPreference)getPreferenceScreen().findPreference(DEF.KEY_READPROGRESSBARWIDTH);
		mListThumbRatioSeek = (ListThumbRatioSeekbar)getPreferenceScreen().findPreference(DEF.KEY_LISTTHUMBRATIO);
		mTileThumbRatioSeek = (TileThumbRatioSeekbar)getPreferenceScreen().findPreference(DEF.KEY_TILETHUMBRATIO);
		mThumbnailGridVertical = (ListPreference)getPreferenceScreen().findPreference(DEF.KEY_THUMBGRIDV);
		mThumbnailGridHorizontal = (ListPreference)getPreferenceScreen().findPreference(DEF.KEY_THUMBGRIDH);
		mThumbnailGrid = (CheckBoxPreference) findPreference(DEF.KEY_THUMBGRID);
		mTabSeek = (TabSeekbar)getPreferenceScreen().findPreference(DEF.KEY_TABSEEK);
		mTabEnable = (CheckBoxPreference) findPreference(DEF.KEY_TABMODE);
		mTabStyle = (ListPreference)getPreferenceScreen().findPreference(DEF.KEY_TABSTYLE);
		mTabLayout = (ListPreference)getPreferenceScreen().findPreference(DEF.KEY_TABLAYOUT);
		mTabRestore = (CheckBoxPreference) findPreference(DEF.KEY_TABRESTORE);
		mMemLimit  = (LimitDownloadImageSeekbar)getPreferenceScreen().findPreference(DEF.KEY_MEMLIMIT);
		mMemLimitEnable = (CheckBoxPreference) findPreference(DEF.KEY_MEMLIMITENABLE);
		mSearchSettingIcon = (CheckBoxPreference) findPreference(DEF.KEY_SEARCHSETTINGICON);
		mArchivePasswordIcon = (CheckBoxPreference) findPreference(DEF.KEY_ARCHIVEPASSWORDICON);
		mKeepFilelistCursor = (CheckBoxPreference) findPreference(DEF.KEY_KEEPFILELISTCURSOR);
		mUpdateReadingRate = (CheckBoxPreference) findPreference(DEF.KEY_UPDATEREADINGRATE);

		if (!getThumbnailGrid(sharedPreferences)) {
			mListThumbRatioSeek.setEnabled(false);
			mTileThumbRatioSeek.setEnabled(false);
			mThumbnailGridVertical.setEnabled(false);
			mThumbnailGridHorizontal.setEnabled(false);
		}

		if (!getTabMode(sharedPreferences)) {
			mTabSeek.setEnabled(false);
			mTabStyle.setEnabled(false);
			mTabLayout.setEnabled(false);
			mTabRestore.setEnabled(false);
		}

		if (!getMemLimitEnable(sharedPreferences)) {
			mMemLimit.setEnabled(false);
		}

		if (!getKeepFilelistCursor(sharedPreferences)) {
			mUpdateReadingRate.setEnabled(false);
		}

		mThumbnailGrid.setOnPreferenceChangeListener(new android.preference.Preference.OnPreferenceChangeListener() {
			@Override
			public boolean onPreferenceChange(android.preference.Preference preference, Object newValue) {
				// newValue には新しいチェック状態(Boolean)が入ってくる
				boolean isChecked = (Boolean) newValue;
				mListThumbRatioSeek.setEnabled(isChecked);
				mTileThumbRatioSeek.setEnabled(isChecked);
				mThumbnailGridVertical.setEnabled(isChecked);
				mThumbnailGridHorizontal.setEnabled(isChecked);
				// trueを返すと設定値が保存される
				return true;
			}
		});

		mTabEnable.setOnPreferenceChangeListener(new android.preference.Preference.OnPreferenceChangeListener() {
			@Override
			public boolean onPreferenceChange(android.preference.Preference preference, Object newValue) {
				// newValue には新しいチェック状態(Boolean)が入ってくる
				boolean isChecked = (Boolean) newValue;
				mTabSeek.setEnabled(isChecked);
				mTabStyle.setEnabled(isChecked);
				mTabLayout.setEnabled(isChecked);
				mTabRestore.setEnabled(isChecked);
				// 親のActivityを再生成させる
				FileSelectActivity.setChangeTheme();
				// trueを返すと設定値が保存される
				return true;
			}
		});

		mMemLimitEnable.setOnPreferenceChangeListener(new android.preference.Preference.OnPreferenceChangeListener() {
			@Override
			public boolean onPreferenceChange(android.preference.Preference preference, Object newValue) {
				// newValue には新しいチェック状態(Boolean)が入ってくる
				boolean isChecked = (Boolean) newValue;
				mMemLimit.setEnabled(isChecked);
				// trueを返すと設定値が保存される
				return true;
			}
		});

		// ListViewの位置を元に戻す
		ListViewScrollUtils.restorePosition(this, getListView());

		// 項目選択
		PreferenceScreen onlineHelp = (PreferenceScreen) findPreference(DEF.KEY_FILEHELP);
		onlineHelp.setOnPreferenceClickListener(new OnPreferenceClickListener() {
			@Override
			public boolean onPreferenceClick(Preference preference) {
				// Activityの遷移
				Resources res = getResources();
				String url = res.getString(R.string.url_filelist);	// 設定画面
				Intent intent;
				intent = new Intent(SetFileListActivity.this, HelpActivity.class);
				intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
				intent.putExtra("Url", url);
				startActivity(intent);
				return true;
			}
		});

		mSearchSettingIcon.setOnPreferenceChangeListener(new android.preference.Preference.OnPreferenceChangeListener() {
			@Override
			public boolean onPreferenceChange(android.preference.Preference preference, Object newValue) {
				// 親のActivityを再生成させる
				FileSelectActivity.setChangeTheme();
				// trueを返すと設定値が保存される
				return true;
			}
		});

		mArchivePasswordIcon.setOnPreferenceChangeListener(new android.preference.Preference.OnPreferenceChangeListener() {
			@Override
			public boolean onPreferenceChange(android.preference.Preference preference, Object newValue) {
				// 親のActivityを再生成させる
				FileSelectActivity.setChangeTheme();
				// trueを返すと設定値が保存される
				return true;
			}
		});

		mKeepFilelistCursor.setOnPreferenceChangeListener(new android.preference.Preference.OnPreferenceChangeListener() {
			@Override
			public boolean onPreferenceChange(android.preference.Preference preference, Object newValue) {
				// newValue には新しいチェック状態(Boolean)が入ってくる
				boolean isChecked = (Boolean) newValue;
				mUpdateReadingRate.setEnabled(isChecked);
				// trueを返すと設定値が保存される
				return true;
			}
		});

		ButtonPreferenceCategory fileselectioscreenCategory = (ButtonPreferenceCategory) findPreference("fileselectioscreen_category");
		if (fileselectioscreenCategory != null) {
			fileselectioscreenCategory.setOnButtonClickListener(() -> {
				// 初期設定に戻す
				SharedPreferences.Editor ed = sharedPreferences.edit();
				ed.putBoolean(DEF.KEY_FILELISTCACHEOFF, false);
				ed.putBoolean(DEF.KEY_FILELISTFASTREADOFF, false);
				ed.putString(DEF.KEY_LISTROTA, "0");
				ed.putString(DEF.KEY_LISTSORT, "2");
				ed.putString(DEF.KEY_BACKMODE, "0");
				ed.putString(DEF.KEY_STARTSERVER, "0");
				ed.putBoolean(DEF.KEY_RESUMEOPEN, false);
				ed.putBoolean(DEF.KEY_RESUMEOPENNOMESSAGE, false);
				ed.putBoolean(DEF.KEY_TAPEXPAND, false);
				ed.putBoolean(DEF.KEY_EP_VIEWER, false);
				ed.putBoolean(DEF.KEY_PARENTMOVE, true);
				ed.putBoolean(DEF.KEY_EXTENSION, true);
				ed.putBoolean(DEF.KEY_SPLIT_FILENAME, true);
				ed.putString(DEF.KEY_MAX_LINES, "2");
				ed.putString(DEF.KEY_FILEDELMENU, "2");
				ed.putString(DEF.KEY_FILERENMENU, "0");
				ed.putInt(DEF.KEY_FONTTITLE, DEF.DEFAULT_FONTTITLE);
				ed.putInt(DEF.KEY_FONTMAIN, DEF.DEFAULT_FONTMAIN);
				ed.putInt(DEF.KEY_FONTSUB, DEF.DEFAULT_FONTSUB);
				ed.putInt(DEF.KEY_FONTTILE, DEF.DEFAULT_FONTTILE);
				ed.putInt(DEF.KEY_ITEMMRGN, DEF.DEFAULT_ITEMMARGIN);
				ed.putBoolean(DEF.KEY_TOOLBARNAME, true);
				ed.putInt(DEF.KEY_TOOLBARSEEK, DEF.DEFAULT_TOOLBARSEEK);
				ed.putInt(DEF.KEY_THUMBSIZEW, DEF.DEFAULT_THUMBSIZEW);
				ed.putInt(DEF.KEY_THUMBSIZEH, DEF.DEFAULT_THUMBSIZEH);
				ed.putInt(DEF.KEY_LISTTHUMBSEEK, DEF.DEFAULT_LISTTHUMBSIZEH);
				ed.putBoolean(DEF.KEY_THUMBGRID, false);
				ed.putString(DEF.KEY_THUMBGRIDV, "1");
				ed.putString(DEF.KEY_THUMBGRIDH, "1");
				ed.putInt(DEF.KEY_TILETHUMBRATIO, DEF.DEFAULT_TILETHUMBRATIO);
				ed.putInt(DEF.KEY_LISTTHUMBRATIO, DEF.DEFAULT_LISTTHUMBRATIO);
				ed.putString(DEF.KEY_THUMBCACHE, "2");
				ed.putBoolean(DEF.KEY_THUMBSORT, false);
				ed.putString(DEF.KEY_THUMBSORTTYPE, "2");
				ed.putBoolean(DEF.KEY_CLEARTOP, false);
				ed.putBoolean(DEF.KEY_THUMBNAILTAP, true);
				ed.putInt(DEF.KEY_MENULONGTAP, DEF.DEFAULT_MENULONGTAP);
				ed.putString(DEF.KEY_THUMBCROP, "0");
				ed.putString(DEF.KEY_THUMBMARGIN, "0");
				ed.putBoolean(DEF.KEY_KEEPSORTSHUFFLE, false);
				ed.putBoolean(DEF.KEY_KEEPFILELISTCURSOR, false);
				ed.putBoolean(DEF.KEY_UPDATEREADINGRATE, false);
				ed.putBoolean(DEF.KEY_DISABLELISTICON, false);
				ed.putString(DEF.KEY_READTEXTSETTING, "0");
				ed.putString(DEF.KEY_READSTYLESETTING, "0");
				ed.putString(DEF.KEY_READPROGRESSBARPOSITION, "0");
				ed.putString(DEF.KEY_READPROGRESSBARWIDTH, "0");
				ed.putBoolean(DEF.KEY_PROGRESSBARMODE, false);
				ed.putBoolean(DEF.KEY_EXPANDTEXTENABLE, false);
				ed.putBoolean(DEF.KEY_MARKERFILTERON, false);
				ed.putBoolean(DEF.KEY_MARKERDIRON, false);
				ed.putBoolean(DEF.KEY_MARKERFILEONLYON, false);
				ed.putBoolean(DEF.KEY_MARKERFOLDERONLYON, false);
				ed.putBoolean(DEF.KEY_ARCHIVECHECKMANUALMODE, false);
				ed.putBoolean(DEF.KEY_SKIPGETTHUMBNAIL, false);
				ed.putBoolean(DEF.KEY_SKIPZIPLIB, false);
				ed.putBoolean(DEF.KEY_SETUNRARLIB, false);
				ed.putBoolean(DEF.KEY_AOZORAZIPFILE, false);
				ed.putBoolean(DEF.KEY_LISTEXTENSION, false);
				ed.putBoolean(DEF.KEY_PDFEXPAND, false);
				ed.putBoolean(DEF.KEY_SKIPUPDATEFILELIST, false);
				ed.putBoolean(DEF.KEY_AOZORATEXTFILE, false);
				ed.putBoolean(DEF.KEY_OPENIMAGEHTMLFILE, false);
				ed.putBoolean(DEF.KEY_OPENIMAGETEXTFILE, false);
				ed.putBoolean(DEF.KEY_BACKGROUNDDOWNLOADIMAGEFILE, false);
				ed.putBoolean(DEF.KEY_TABMODE, false);
				ed.putString(DEF.KEY_TABSTYLE, "0");
				ed.putInt(DEF.KEY_TABSEEK, DEF.DEFAULT_TABSEEK);
				ed.putString(DEF.KEY_TABLAYOUT, "0");
				ed.putBoolean(DEF.KEY_TABRESTORE, false);
				ed.putBoolean(DEF.KEY_CANCELFILELISTDIALOG, false);
				ed.putBoolean(DEF.KEY_SKIPSORTFILELIST, false);
				ed.putBoolean(DEF.KEY_EVERYTHINGBOOKMARKSYNCSET, false);
				ed.putBoolean(DEF.KEY_RESOLVEPAGEKEY, false);
				ed.putBoolean(DEF.KEY_LOADWITHFALLBACK, false);
				ed.putBoolean(DEF.KEY_MEMLIMITENABLE, false);
				ed.putInt(DEF.KEY_MEMLIMIT, DEF.DEFAULT_MEMLIMIT);
				ed.putBoolean(DEF.KEY_SEARCHSETTINGICON, false);
				ed.putBoolean(DEF.KEY_SETARCHIVEPASSWORD, false);
				ed.putBoolean(DEF.KEY_SAVEARCHIVEPASSWORD, false);
				ed.putBoolean(DEF.KEY_ARCHIVEPASSWORDICON, false);
				ed.apply();
				// アクティビティを再起動
				ListViewScrollUtils.restartActivityWithPosition(this, getListView());
			});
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

	@SuppressWarnings("deprecation")
	@Override
	protected void onResume() {
		super.onResume();
		SharedPreferences sharedPreferences = getPreferenceScreen().getSharedPreferences();
		sharedPreferences.registerOnSharedPreferenceChangeListener(this);

		mListRota.setSummary(getListRotaSummary(sharedPreferences));	// ファイル選択画面の回転制御
		mListSort.setSummary(getListSortSummary(sharedPreferences));	// ソート
		mBackMode.setSummary(getBackModeSummary(sharedPreferences));	// 戻るボタン動作
		mStartServer.setSummary(getStartServerSummary(sharedPreferences));	// 起動時のサーバーリストの番号
		mMaxLines.setSummary(getMaxLinesSummary(sharedPreferences));		// ファイル名の行数
		mFileDelMenu.setSummary(getFileDelMenuSummary(sharedPreferences));		// 削除メニュー表示
		mFileRenMenu.setSummary(getFileRenMenuSummary(sharedPreferences));		// 名前変更メニュー表示
		mFontTitle.setSummary(getFontTitleSummary(sharedPreferences));	// フォントサイズ(px)
		mFontMain.setSummary(getFontMainSummary(sharedPreferences));	// フォントサイズ(px)
		mFontSub.setSummary(getFontSubSummary(sharedPreferences));		// フォントサイズ(px)
		mFontTile.setSummary(getFontTileSummary(sharedPreferences));	// フォントサイズ(px)
		mItemMrgn.setSummary(getItemMarginSummary(sharedPreferences));	// 余白サイズ
		mThumbnail.setSummary(getThumbnailSummary(sharedPreferences));	// サムネイルサイズ
		mThumbCache.setSummary(getThumbCacheSummary(sharedPreferences));	// サムネイルキャッシュ保持数
		mThumbSortType.setSummary(getThumbSortTypeSummary(sharedPreferences));	// RARファイルの先頭ファイル名のサムネイル作成条件
		mThumbCrop.setSummary(getThumbCropSummary(sharedPreferences));	// サムネイルキャッシュ保持数
		mThumbMargin.setSummary(getThumbMarginSummary(sharedPreferences));	// サムネイルキャッシュ保持数
		mToolbarSeek.setSummary(getToolbarSeekSummary(sharedPreferences));		// ツールバー表示
		mListThumbSeek.setSummary(getListThumbSeekSummary(sharedPreferences));		// リストサムネイルサイズ表示
		mMenuLongTap.setSummary(getMenuLongTapSummary(sharedPreferences));
		mReadTextSetting.setSummary(getReadTextSettingSummary(sharedPreferences));
		mReadStyleSetting.setSummary(getReadStyleSettingSummary(sharedPreferences));
		mReadProgressbarPosition.setSummary(getReadProgressbarPositionSummary(sharedPreferences));
		mReadProgressbarWidth.setSummary(getReadProgressbarWidthSummary(sharedPreferences));
		mListThumbRatioSeek.setSummary(getListThumbRatioSeekSummary(sharedPreferences));
		mTileThumbRatioSeek.setSummary(getTileThumbRatioSeekSummary(sharedPreferences));
		mThumbnailGridVertical.setSummary(getThumbnailGridVerticalSummary(sharedPreferences));
		mThumbnailGridHorizontal.setSummary(getThumbnailGridHorizontalSummary(sharedPreferences));
		mTabSeek.setSummary(getTabSeekSummary(sharedPreferences));
		mTabStyle.setSummary(getTabStyleSummary(sharedPreferences));
		mTabLayout.setSummary(getTabLayoutSummary(sharedPreferences));
		mMemLimit.setSummary(getMemLimitSummary(sharedPreferences));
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

		boolean change = false;
		if(key.equals(DEF.KEY_LISTROTA)){
			//
			mListRota.setSummary(getListRotaSummary(sharedPreferences));
			change = true;
		}
		else if(key.equals(DEF.KEY_LISTSORT)){
			//
			mListSort.setSummary(getListSortSummary(sharedPreferences));
			change = true;
		}
		else if(key.equals(DEF.KEY_FONTTITLE)){
			// テキストのフォントサイズ
			mFontTitle.setSummary(getFontTitleSummary(sharedPreferences));
			change = true;
		}
		else if(key.equals(DEF.KEY_FONTMAIN)){
			// テキストのフォントサイズ
			mFontMain.setSummary(getFontMainSummary(sharedPreferences));
			change = true;
		}
		else if(key.equals(DEF.KEY_FONTSUB)){
			// サマリのフォントサイズ
			mFontSub.setSummary(getFontSubSummary(sharedPreferences));
			change = true;
		}
		else if(key.equals(DEF.KEY_FONTTILE)){
			// テキストのフォントサイズ
			mFontTile.setSummary(getFontTileSummary(sharedPreferences));
			change = true;
		}
		else if(key.equals(DEF.KEY_ITEMMRGN)){
			// 余白サイズ
			mItemMrgn.setSummary(getItemMarginSummary(sharedPreferences));
			change = true;
		}
		else if(key.equals(DEF.KEY_BACKMODE)){
			//
			mBackMode.setSummary(getBackModeSummary(sharedPreferences));
		}
		else if(key.equals(DEF.KEY_STARTSERVER)){
			//
			mStartServer.setSummary(getStartServerSummary(sharedPreferences));
		}
		else if(key.equals(DEF.KEY_THUMBSIZEW) || key.equals(DEF.KEY_THUMBSIZEH)){
			// サムネイルサイズ
			mThumbnail.setSummary(getThumbnailSummary(sharedPreferences));
			change = true;
		}
		else if(key.equals(DEF.KEY_THUMBCACHE)){
			//
			mThumbCache.setSummary(getThumbCacheSummary(sharedPreferences));
		}
		else if(key.equals(DEF.KEY_THUMBSORTTYPE)){
			//
			mThumbSortType.setSummary(getThumbSortTypeSummary(sharedPreferences));
		}
		else if(key.equals(DEF.KEY_THUMBCROP)){
			//
			mThumbCrop.setSummary(getThumbCropSummary(sharedPreferences));
		}
		else if(key.equals(DEF.KEY_THUMBMARGIN)){
			//
			mThumbMargin.setSummary(getThumbMarginSummary(sharedPreferences));
		}
		else if(key.equals(DEF.KEY_TOOLBARSEEK)){
			//
			mToolbarSeek.setSummary(getToolbarSeekSummary(sharedPreferences));
			change = true;
		}
		else if(key.equals(DEF.KEY_LISTTHUMBSEEK)){
			//
			mListThumbSeek.setSummary(getListThumbSeekSummary(sharedPreferences));
			change = true;
		}
		else if(key.equals(DEF.KEY_MAX_LINES)){
			//
			mMaxLines.setSummary(getMaxLinesSummary(sharedPreferences));
			change = true;
		}
		else if(key.equals(DEF.KEY_FILEDELMENU)){
			//
			mFileDelMenu.setSummary(getFileDelMenuSummary(sharedPreferences));
		}
		else if(key.equals(DEF.KEY_FILERENMENU)){
			//
			mFileRenMenu.setSummary(getFileRenMenuSummary(sharedPreferences));
		}
		else if(key.equals(DEF.KEY_MENULONGTAP)){
			// 長押し時間
			mMenuLongTap.setSummary(getMenuLongTapSummary(sharedPreferences));
		}
		else if(key.equals(DEF.KEY_READTEXTSETTING)){
			mReadTextSetting.setSummary(getReadTextSettingSummary(sharedPreferences));
			change = true;
		}
		else if(key.equals(DEF.KEY_READSTYLESETTING)){
			mReadStyleSetting.setSummary(getReadStyleSettingSummary(sharedPreferences));
			change = true;
		}
		else if(key.equals(DEF.KEY_READPROGRESSBARPOSITION)){
			mReadProgressbarPosition.setSummary(getReadProgressbarPositionSummary(sharedPreferences));
			change = true;
		}
		else if(key.equals(DEF.KEY_READPROGRESSBARWIDTH)){
			mReadProgressbarWidth.setSummary(getReadProgressbarWidthSummary(sharedPreferences));
			change = true;
		}
		else if(key.equals(DEF.KEY_LISTTHUMBRATIO)){
			mListThumbRatioSeek.setSummary(getListThumbRatioSeekSummary(sharedPreferences));
			change = true;
		}
		else if(key.equals(DEF.KEY_TILETHUMBRATIO)){
			mTileThumbRatioSeek.setSummary(getTileThumbRatioSeekSummary(sharedPreferences));
			change = true;
		}
		else if(key.equals(DEF.KEY_THUMBGRIDV)){
			mThumbnailGridVertical.setSummary(getThumbnailGridVerticalSummary(sharedPreferences));
			change = true;
		}
		else if(key.equals(DEF.KEY_THUMBGRIDH)){
			mThumbnailGridHorizontal.setSummary(getThumbnailGridHorizontalSummary(sharedPreferences));
			change = true;
		}
		else if(key.equals(DEF.KEY_TABSEEK)){
			mTabSeek.setSummary(getTabSeekSummary(sharedPreferences));
			change = true;
		}
		else if(key.equals(DEF.KEY_TABSTYLE)){
			mTabStyle.setSummary(getTabStyleSummary(sharedPreferences));
			change = true;
		}
		else if(key.equals(DEF.KEY_TABLAYOUT)){
			mTabLayout.setSummary(getTabLayoutSummary(sharedPreferences));
			change = true;
		}
		else if(key.equals(DEF.KEY_MEMLIMIT)){
			//
			mMemLimit.setSummary(getMemLimitSummary(sharedPreferences));
		}
		if (change) {
			// 親のActivityを再生成させる
			FileSelectActivity.setChangeTheme();
		}
	}

	// 設定の読込
	// フォントサイズ(px)
	public static int getListRota(SharedPreferences sharedPreferences){
		int val = DEF.getInt(sharedPreferences, DEF.KEY_LISTROTA, "0");
		if( val < 0 || val > RotateName.length ){
			val = 0;
		}
		return val;
	}

	public static int getListSort(SharedPreferences sharedPreferences){
		int val = DEF.getInt(sharedPreferences, DEF.KEY_LISTSORT, "2");
		if(val < 0 || val > ListSortName.length){
			val = 0;
		}
		return val;
	}

	public static int getMaxLines(SharedPreferences sharedPreferences){
		int val = DEF.getInt(sharedPreferences, DEF.KEY_MAX_LINES, "2");
		if(val <= 0 || val > 10){
			val = 2;
		}
		return val;
	}

	public static int getFileDelMenu(SharedPreferences sharedPreferences){
		int val = DEF.getInt(sharedPreferences, DEF.KEY_FILEDELMENU, "2");
		if(val < 0 || val >= ShowMenu.length){
			val = 2;
		}
		return val;
	}

	public static int getFileRenMenu(SharedPreferences sharedPreferences){
		int val = DEF.getInt(sharedPreferences, DEF.KEY_FILERENMENU, "0");
		if(val < 0 || val >= ShowMenu.length){
			val = 0;
		}
		return val;
	}

	public static int getFontTitle(SharedPreferences sharedPreferences){
		int num =  DEF.getInt(sharedPreferences, DEF.KEY_FONTTITLE, DEF.DEFAULT_FONTTITLE);
		return num;
	}

	public static int getFontMain(SharedPreferences sharedPreferences){
		int num =  DEF.getInt(sharedPreferences, DEF.KEY_FONTMAIN, DEF.DEFAULT_FONTMAIN);
		return num;
	}

	public static int getFontSub(SharedPreferences sharedPreferences){
		int num =  DEF.getInt(sharedPreferences, DEF.KEY_FONTSUB, DEF.DEFAULT_FONTSUB);
		return num;
	}

	public static int getFontTile(SharedPreferences sharedPreferences){
		int num =  DEF.getInt(sharedPreferences, DEF.KEY_FONTTILE, DEF.DEFAULT_FONTTILE);
		return num;
	}

	public static int getItemMargin(SharedPreferences sharedPreferences){
		int num =  DEF.getInt(sharedPreferences, DEF.KEY_ITEMMRGN, DEF.DEFAULT_ITEMMARGIN);
		return num;
	}

	public static int getThumbSizeW(SharedPreferences sharedPreferences){
		int num = DEF.getInt(sharedPreferences, DEF.KEY_THUMBSIZEW, DEF.DEFAULT_THUMBSIZEW);
		return num;
	}

	public static int getThumbSizeH(SharedPreferences sharedPreferences){
		int num = DEF.getInt(sharedPreferences, DEF.KEY_THUMBSIZEH, DEF.DEFAULT_THUMBSIZEH);
		return num;
	}

	public static int getToolbarSize(SharedPreferences sharedPreferences){
		int val = DEF.getInt(sharedPreferences, DEF.KEY_TOOLBARSEEK, DEF.DEFAULT_TOOLBARSEEK);
		return val;
	}
	public static int getListThumbSizeH(SharedPreferences sharedPreferences){
		int val = DEF.getInt(sharedPreferences, DEF.KEY_LISTTHUMBSEEK, DEF.DEFAULT_LISTTHUMBSIZEH);
		return val;
	}

	public static int getListThumbRatio(SharedPreferences sharedPreferences){
		int val = DEF.getInt(sharedPreferences, DEF.KEY_LISTTHUMBRATIO, DEF.DEFAULT_LISTTHUMBRATIO);
		return val;
	}
	public static int getTileThumbRatio(SharedPreferences sharedPreferences){
		int val = DEF.getInt(sharedPreferences, DEF.KEY_TILETHUMBRATIO, DEF.DEFAULT_TILETHUMBRATIO);
		return val;
	}

	public static int getTabSize(SharedPreferences sharedPreferences){
		int val = DEF.getInt(sharedPreferences, DEF.KEY_TABSEEK, DEF.DEFAULT_TABSEEK);
		return val;
	}

	public static int getTabStyle(SharedPreferences sharedPreferences){
		int val = DEF.getInt(sharedPreferences, DEF.KEY_TABSTYLE, "0");
		if(val < 0 || val >= TabStyleList.length){
			val = 0;
		}
		return val;
	}

	public static int getTabLayout(SharedPreferences sharedPreferences){
		int val = DEF.getInt(sharedPreferences, DEF.KEY_TABLAYOUT, "0");
		if(val < 0 || val >= TabLayoutList.length){
			val = 0;
		}
		return val;
	}

//	public static int getFontSize(SharedPreferences sharedPreferences){
//		int val = DEF.getInt(sharedPreferences, DEF.KEY_FONTSIZE, "2"));
//		if( val < 0 || val > 4 ){
//			val = 2;
//		}
//		return val;
//	}

	public static int getViewRota(SharedPreferences sharedPreferences){
		int val = DEF.getInt(sharedPreferences, DEF.KEY_VIEWROTA, "0");
		if( val < 0 || val > 3 ){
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

	public static int getViewPt(SharedPreferences sharedPreferences){
		int val = DEF.getInt(sharedPreferences, DEF.KEY_VIEWPT, "0");
		if( val < 0 || val > 4 ){
			val = 0;
		}
		return val;
	}

	public static int getIniScale(SharedPreferences sharedPreferences){
		int val = DEF.getInt(sharedPreferences, DEF.KEY_INISCALE, DEF.DEFAULT_INISCHALE);
		if( val < 0 || val > 7 ){
			val = 5;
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
		int val = DEF.getInt(sharedPreferences, DEF.KEY_INITVIEW, DEF.DEFAULT_INITVIEW);
		if( val < 0 || val > 3 ){
			val = 0;
		}
		return val;
	}

	public static int getBackMode(SharedPreferences sharedPreferences){
		int val = DEF.getInt(sharedPreferences, DEF.KEY_BACKMODE, "0");
		if (val < 0 || val > BackModeName.length){
			val = 0;
		}
		return val;
	}

	public static int getStartServer(SharedPreferences sharedPreferences){
		int val = DEF.getInt(sharedPreferences, DEF.KEY_STARTSERVER, "0");
		if (val < 0 || val > StartServerName.length){
			val = 0;
		}
		return val;
	}

	public static int getThumbCache(SharedPreferences sharedPreferences){
		int val = DEF.getInt(sharedPreferences, DEF.KEY_THUMBCACHE, "2");
		if (val < 0 || val >= ThumCacheName.length){
			val = 2;
		}
		return val;
	}

	public static int getThumbSortType(SharedPreferences sharedPreferences){
		int val = DEF.getInt(sharedPreferences, DEF.KEY_THUMBSORTTYPE, "2");
		if (val < 0 || val >= ThumSortTypeName.length){
			val = 2;
		}
		return val;
	}

	public static int getThumbCrop(SharedPreferences sharedPreferences){
		int val = DEF.getInt(sharedPreferences, DEF.KEY_THUMBCROP, "0");
		if (val < 0 || val >= ThumCropName.length){
			val = 0;
		}
		return val;
	}

	public static int getThumbMargin(SharedPreferences sharedPreferences){
		int val = DEF.getInt(sharedPreferences, DEF.KEY_THUMBMARGIN, "0");
		if (val < 0 || val >= ThumMarginName.length){
			val = 0;
		}
		return val;
	}

	public static int getThumbCacheNum(SharedPreferences sharedPreferences){
		int val = getThumbCache(sharedPreferences);
		int num = 500;
		switch (val) {
			case 0:
				num = 0;
				break;
			case 1:
				num = 100;
				break;
			case 2:
				num = 500;
				break;
			case 3:
				num = 1000;
				break;
			case 4:
				num = -1;
				break;
		}
		return num;
	}

	public static boolean getTapExpand(SharedPreferences sharedPreferences){
		boolean flag;
		flag = DEF.getBoolean(sharedPreferences, DEF.KEY_TAPEXPAND, false);
		return flag;
	}

	public static boolean getEpubViewer(SharedPreferences sharedPreferences){
		boolean flag;
		flag =  DEF.getBoolean(sharedPreferences, DEF.KEY_EP_VIEWER, false);
		return flag;
	}

	public static boolean getThumbnail(SharedPreferences sharedPreferences){
		boolean flag;
		flag =  DEF.getBoolean(sharedPreferences, DEF.KEY_THUMBNAIL, false);
		return flag;
	}

	public static boolean getCrearTop(SharedPreferences sharedPreferences){
		boolean flag;
		flag =  DEF.getBoolean(sharedPreferences, DEF.KEY_CLEARTOP, false);
		return flag;
	}

	public static boolean getExtension(SharedPreferences sharedPreferences){
		boolean flag;
		flag =  DEF.getBoolean(sharedPreferences, DEF.KEY_EXTENSION, true);
		return flag;
	}

	public static boolean getSplitFilename(SharedPreferences sharedPreferences){
		boolean flag;
		flag =  DEF.getBoolean(sharedPreferences, DEF.KEY_SPLIT_FILENAME, true);
		return flag;
	}

	public static boolean getThumbnailSort(SharedPreferences sharedPreferences){
		boolean flag;
		flag =  DEF.getBoolean(sharedPreferences, DEF.KEY_THUMBSORT, false);
		return flag;
	}

	public static boolean getParentMove(SharedPreferences sharedPreferences){
		boolean flag;
		flag =  DEF.getBoolean(sharedPreferences, DEF.KEY_PARENTMOVE, true);
		return flag;
	}

	public static boolean getShowToolbar(SharedPreferences sharedPreferences){
		boolean flag;
		flag =  DEF.getBoolean(sharedPreferences, DEF.KEY_SHOWTOOLBAR, true);
		return flag;
	}

	public static boolean getToolbarName(SharedPreferences sharedPreferences){
		boolean flag;
		flag =  DEF.getBoolean(sharedPreferences, DEF.KEY_TOOLBARNAME, true);
		return flag;
	}

	public static boolean getThumbnailTap(SharedPreferences sharedPreferences){
		boolean flag;
		flag =  DEF.getBoolean(sharedPreferences, DEF.KEY_THUMBNAILTAP, true);
		return flag;
	}

	public static int getMenuLongTap(SharedPreferences sharedPreferences){
		int num;
		num = DEF.getInt(sharedPreferences, DEF.KEY_MENULONGTAP, DEF.DEFAULT_MENULONGTAP);
		return num;
	}

	public static boolean GetFileListCacheOff(SharedPreferences sharedPreferences){
		boolean flag;
		flag =  DEF.getBoolean(sharedPreferences, DEF.KEY_FILELISTCACHEOFF, false);
		return flag;
	}

	public static boolean GetFileListFastReadOff(SharedPreferences sharedPreferences){
		boolean flag;
		flag =  DEF.getBoolean(sharedPreferences, DEF.KEY_FILELISTFASTREADOFF, false);
		return flag;
	}

	public static boolean getKeepSortShuffle(SharedPreferences sharedPreferences){
		boolean flag;
		flag =  DEF.getBoolean(sharedPreferences, DEF.KEY_KEEPSORTSHUFFLE, false);
		return flag;
	}

	public static boolean getKeepFilelistCursor(SharedPreferences sharedPreferences){
		boolean flag;
		flag =  DEF.getBoolean(sharedPreferences, DEF.KEY_KEEPFILELISTCURSOR, false);
		return flag;
	}

	public static boolean getUpdateReadingRate(SharedPreferences sharedPreferences){
		boolean flag;
		flag =  DEF.getBoolean(sharedPreferences, DEF.KEY_UPDATEREADINGRATE, false);
		return flag;
	}

	public static boolean getDisableListIcon(SharedPreferences sharedPreferences){
		boolean flag;
		flag =  DEF.getBoolean(sharedPreferences, DEF.KEY_DISABLELISTICON, false);
		return flag;
	}

	public static int getReadTextSetting(SharedPreferences sharedPreferences){
		int val = DEF.getInt(sharedPreferences, DEF.KEY_READTEXTSETTING, "0");
		if(val < 0 || val >= ReadTextName.length){
			val = 0;
		}
		return val;
	}

	public static int getReadStyleSetting(SharedPreferences sharedPreferences){
		int val = DEF.getInt(sharedPreferences, DEF.KEY_READSTYLESETTING, "0");
		if(val < 0 || val >= ReadStyleName.length){
			val = 0;
		}
		return val;
	}

	public static int getReadProgressbarPosition(SharedPreferences sharedPreferences){
		int val = DEF.getInt(sharedPreferences, DEF.KEY_READPROGRESSBARPOSITION, "0");
		if(val < 0 || val >= ReadProgressPosName.length){
			val = 0;
		}
		return val;
	}

	public static boolean getProgressBarMode(SharedPreferences sharedPreferences){
		boolean flag;
		flag =  DEF.getBoolean(sharedPreferences, DEF.KEY_PROGRESSBARMODE, false);
		return flag;
	}

	public static int getReadProgressbarWidth(SharedPreferences sharedPreferences){
		int val = DEF.getInt(sharedPreferences, DEF.KEY_READPROGRESSBARWIDTH, "0");
		if(val < 0 || val >= ReadProgressbarWidth.length){
			val = 0;
		}
		return val;
	}

	public static int getThumbnailGridHorizontal(SharedPreferences sharedPreferences){
		int val = DEF.getInt(sharedPreferences, DEF.KEY_THUMBGRIDH, "1");
		if(val < 1 || val > 16){
			val = 1;
		}
		return val;
	}

	public static int getThumbnailGridVertical(SharedPreferences sharedPreferences){
		int val = DEF.getInt(sharedPreferences, DEF.KEY_THUMBGRIDV, "1");
		if(val < 1 || val > 8){
			val = 1;
		}
		return val;
	}

	public static boolean getExpandTextEnable(SharedPreferences sharedPreferences){
		boolean flag;
		flag =  DEF.getBoolean(sharedPreferences, DEF.KEY_EXPANDTEXTENABLE, false);
		return flag;
	}

	public static boolean getMarkerFilterOn(SharedPreferences sharedPreferences){
		boolean flag;
		flag =  DEF.getBoolean(sharedPreferences, DEF.KEY_MARKERFILTERON, false);
		return flag;
	}

	public static boolean getMarkerDirOn(SharedPreferences sharedPreferences){
		boolean flag;
		flag =  DEF.getBoolean(sharedPreferences, DEF.KEY_MARKERDIRON, false);
		return flag;
	}

	public static boolean getMarkerFileOnlyOn(SharedPreferences sharedPreferences){
		boolean flag;
		flag =  DEF.getBoolean(sharedPreferences, DEF.KEY_MARKERFILEONLYON, false);
		return flag;
	}

	public static boolean getMarkerFolderOnlyOn(SharedPreferences sharedPreferences){
		boolean flag;
		flag =  DEF.getBoolean(sharedPreferences, DEF.KEY_MARKERFOLDERONLYON, false);
		return flag;
	}

	public static boolean getArchiveCheckManualMode(SharedPreferences sharedPreferences){
		boolean flag;
		flag =  DEF.getBoolean(sharedPreferences, DEF.KEY_ARCHIVECHECKMANUALMODE, false);
		return flag;
	}

	public static boolean getSkipGetThumbnail(SharedPreferences sharedPreferences){
		boolean flag;
		flag =  DEF.getBoolean(sharedPreferences, DEF.KEY_SKIPGETTHUMBNAIL, false);
		return flag;
	}

	public static boolean getSkipZiplib(SharedPreferences sharedPreferences){
		boolean flag;
		flag =  DEF.getBoolean(sharedPreferences, DEF.KEY_SKIPZIPLIB, false);
		return flag;
	}

	public static boolean getSetUnRarlib(SharedPreferences sharedPreferences){
		boolean flag;
		flag =  DEF.getBoolean(sharedPreferences, DEF.KEY_SETUNRARLIB, false);
		return flag;
	}

	public static boolean getAozoraZipFile(SharedPreferences sharedPreferences){
		boolean flag;
		flag =  DEF.getBoolean(sharedPreferences, DEF.KEY_AOZORAZIPFILE, false);
		return flag;
	}

	public static boolean getListExtension(SharedPreferences sharedPreferences){
		boolean flag;
		flag =  DEF.getBoolean(sharedPreferences, DEF.KEY_LISTEXTENSION, false);
		return flag;
	}

	public static boolean getPdfExpand(SharedPreferences sharedPreferences){
		boolean flag;
		flag =  DEF.getBoolean(sharedPreferences, DEF.KEY_PDFEXPAND, false);
		return flag;
	}

	public static boolean getThumbnailGrid(SharedPreferences sharedPreferences){
		boolean flag;
		flag =  DEF.getBoolean(sharedPreferences, DEF.KEY_THUMBGRID, false);
		return flag;
	}

	public static boolean getSkipUpdateFileList(SharedPreferences sharedPreferences){
		boolean flag;
		flag =  DEF.getBoolean(sharedPreferences, DEF.KEY_SKIPUPDATEFILELIST, false);
		return flag;
	}

	public static boolean getAozoraTextFile(SharedPreferences sharedPreferences){
		boolean flag;
		flag =  DEF.getBoolean(sharedPreferences, DEF.KEY_AOZORATEXTFILE, false);
		return flag;
	}

	public static boolean getOpenImageHtmlFile(SharedPreferences sharedPreferences){
		boolean flag;
		flag =  DEF.getBoolean(sharedPreferences, DEF.KEY_OPENIMAGEHTMLFILE, false);
		return flag;
	}

	public static boolean getBackgroundDownloadImageFile(SharedPreferences sharedPreferences){
		boolean flag;
		flag =  DEF.getBoolean(sharedPreferences, DEF.KEY_BACKGROUNDDOWNLOADIMAGEFILE, false);
		return flag;
	}

	public static boolean getOpenImageTextFile(SharedPreferences sharedPreferences){
		boolean flag;
		flag =  DEF.getBoolean(sharedPreferences, DEF.KEY_OPENIMAGETEXTFILE, false);
		return flag;
	}

	public static boolean getTabMode(SharedPreferences sharedPreferences){
		boolean flag;
		flag =  DEF.getBoolean(sharedPreferences, DEF.KEY_TABMODE, false);
		return flag;
	}

	public static boolean getTabRestore(SharedPreferences sharedPreferences){
		boolean flag;
		flag =  DEF.getBoolean(sharedPreferences, DEF.KEY_TABRESTORE, false);
		return flag;
	}

	public static boolean getCancelFileListDialog(SharedPreferences sharedPreferences){
		boolean flag;
		flag =  DEF.getBoolean(sharedPreferences, DEF.KEY_CANCELFILELISTDIALOG, false);
		return flag;
	}

	public static boolean getSkipSortFilelist(SharedPreferences sharedPreferences){
		boolean flag;
		flag =  DEF.getBoolean(sharedPreferences, DEF.KEY_SKIPSORTFILELIST, false);
		return flag;
	}

	public static boolean getResolvePageKey(SharedPreferences sharedPreferences){
		boolean flag;
		flag =  DEF.getBoolean(sharedPreferences, DEF.KEY_RESOLVEPAGEKEY, false);
		return flag;
	}

	public static boolean getLoadWithFallback(SharedPreferences sharedPreferences){
		boolean flag;
		flag =  DEF.getBoolean(sharedPreferences, DEF.KEY_LOADWITHFALLBACK, false);
		return flag;
	}

	public static boolean getMemLimitEnable(SharedPreferences sharedPreferences){
		boolean flag;
		flag =  DEF.getBoolean(sharedPreferences, DEF.KEY_MEMLIMITENABLE, false);
		return flag;
	}

	public static int getMemLimit(SharedPreferences sharedPreferences){
		int num =  DEF.getInt(sharedPreferences, DEF.KEY_MEMLIMIT, DEF.DEFAULT_MEMLIMIT);
		return num;
	}

	public static boolean getSearchSettingIcon(SharedPreferences sharedPreferences){
		boolean flag;
		flag =  DEF.getBoolean(sharedPreferences, DEF.KEY_SEARCHSETTINGICON, false);
		return flag;
	}

	public static boolean getSetArchivePassword(SharedPreferences sharedPreferences){
		boolean flag;
		flag =  DEF.getBoolean(sharedPreferences, DEF.KEY_SETARCHIVEPASSWORD, false);
		return flag;
	}

	public static boolean getSaveArchivePassword(SharedPreferences sharedPreferences){
		boolean flag;
		flag =  DEF.getBoolean(sharedPreferences, DEF.KEY_SAVEARCHIVEPASSWORD, false);
		return flag;
	}

	public static boolean getArchivePasswordIcon(SharedPreferences sharedPreferences){
		boolean flag;
		flag =  DEF.getBoolean(sharedPreferences, DEF.KEY_ARCHIVEPASSWORDICON, false);
		return flag;
	}

	// 設定を保存
	public static void setThumbnail(SharedPreferences sharedPreferences, boolean value){
		Editor ed = sharedPreferences.edit();
		ed.putBoolean(DEF.KEY_THUMBNAIL, value);
		ed.apply();
	}

	// 設定の読込(定義変更中)
	private String getListRotaSummary(SharedPreferences sharedPreferences){
		int val = getListRota(sharedPreferences);
		Resources res = getResources();
		return res.getString(RotateName[val]);
	}

	private String getListSortSummary(SharedPreferences sharedPreferences){
		int val = getListSort(sharedPreferences);
		Resources res = getResources();
		return res.getString(ListSortName[val]);
	}

	private String getMaxLinesSummary(SharedPreferences sharedPreferences){
		int val = getMaxLines(sharedPreferences);
		return String.valueOf(val);
	}

	private String getFileDelMenuSummary(SharedPreferences sharedPreferences){
		int val = getFileDelMenu(sharedPreferences);
		Resources res = getResources();
		return res.getString(ShowMenu[val]);
	}

	private String getFileRenMenuSummary(SharedPreferences sharedPreferences){
		int val = getFileRenMenu(sharedPreferences);
		Resources res = getResources();
		return res.getString(ShowMenu[val]);
	}

	private String getFontTitleSummary(SharedPreferences sharedPreferences){
		int val = getFontTitle(sharedPreferences);
		Resources res = getResources();
		String summ1 = res.getString(R.string.unitSumm1);

		return	DEF.getFontSpStr(val, summ1);
	}

	private String getFontMainSummary(SharedPreferences sharedPreferences){
		int val = getFontMain(sharedPreferences);
		Resources res = getResources();
		String summ1 = res.getString(R.string.unitSumm1);

		return	DEF.getFontSpStr(val, summ1);
	}

	private String getFontSubSummary(SharedPreferences sharedPreferences){
		int val = getFontSub(sharedPreferences);
		Resources res = getResources();
		String summ1 = res.getString(R.string.unitSumm1);

		return	DEF.getFontSpStr(val, summ1);
	}

	private String getFontTileSummary(SharedPreferences sharedPreferences){
		int val = getFontTile(sharedPreferences);
		Resources res = getResources();
		String summ1 = res.getString(R.string.unitSumm1);

		return	DEF.getFontSpStr(val, summ1);
	}

	private String getItemMarginSummary(SharedPreferences sharedPreferences){
		int val = getItemMargin(sharedPreferences);
		Resources res = getResources();
		String summ1 = res.getString(R.string.unitSumm1);

		return	DEF.getMarginSpStr(val, summ1);
	}

	private String getBackModeSummary(SharedPreferences sharedPreferences){
		int val = getBackMode(sharedPreferences);
		Resources res = getResources();
		return res.getString(BackModeName[val]);
	}

	private String getStartServerSummary(SharedPreferences sharedPreferences){
		int val = getStartServer(sharedPreferences);
		Resources res = getResources();
		return res.getString(StartServerName[val]);
	}

	private String getThumbnailSummary(SharedPreferences sharedPreferences){
		int w = getThumbSizeW(sharedPreferences);
		int h = getThumbSizeH(sharedPreferences);
		Resources res = getResources();
		String summ1 = res.getString(R.string.rangeSumm1);
		return DEF.getThumbnailStr(w, h, summ1);
	}

	private String getToolbarSeekSummary(SharedPreferences sharedPreferences){
		int size = getToolbarSize(sharedPreferences);
		Resources res = getResources();
		String summ1 = res.getString(R.string.unitSumm1);
		return DEF.getToolbarSeekStr(size, summ1);
	}

	private String getListThumbSeekSummary(SharedPreferences sharedPreferences){
		int size = getListThumbSizeH(sharedPreferences);
		Resources res = getResources();
		String summ1 = res.getString(R.string.rangeSumm1);
		return DEF.getListThumbSeekStr(size, summ1);
	}

	private String getThumbCacheSummary(SharedPreferences sharedPreferences){
		int val = getThumbCache(sharedPreferences);
		Resources res = getResources();
		return res.getString(ThumCacheName[val]);
	}

	private String getThumbSortTypeSummary(SharedPreferences sharedPreferences){
		int val = getThumbSortType(sharedPreferences);
		Resources res = getResources();
		return res.getString(ThumSortTypeName[val]);
	}

	private String getThumbCropSummary(SharedPreferences sharedPreferences){
		int val = getThumbCrop(sharedPreferences);
		Resources res = getResources();
		return res.getString(ThumCropName[val]);
	}

	private String getThumbMarginSummary(SharedPreferences sharedPreferences){
		int val = getThumbMargin(sharedPreferences);
		Resources res = getResources();
		return res.getString(ThumMarginName[val]);
	}

	private String getMenuLongTapSummary(SharedPreferences sharedPreferences){
		int val = getMenuLongTap(sharedPreferences);
		Resources res = getResources();
		String summ1 = res.getString(R.string.msecSumm1);
		return	DEF.getMSecStr100(val, summ1);
	}

	private String getReadTextSettingSummary(SharedPreferences sharedPreferences){
		int val = getReadTextSetting(sharedPreferences);
		Resources res = getResources();
		return res.getString(ReadTextName[val]);
	}

	private String getReadStyleSettingSummary(SharedPreferences sharedPreferences){
		int val = getReadStyleSetting(sharedPreferences);
		Resources res = getResources();
		return res.getString(ReadStyleName[val]);
	}

	private String getReadProgressbarPositionSummary(SharedPreferences sharedPreferences){
		int val = getReadProgressbarPosition(sharedPreferences);
		Resources res = getResources();
		return res.getString(ReadProgressPosName[val]);
	}

	private String getReadProgressbarWidthSummary(SharedPreferences sharedPreferences){
		int val = getReadProgressbarWidth(sharedPreferences);
		Resources res = getResources();
		return res.getString(ReadProgressbarWidth[val]);
	}

	private String getListThumbRatioSeekSummary(SharedPreferences sharedPreferences){
		int size = getListThumbRatio(sharedPreferences);
		return DEF.getListThumbRatioStr(size);
	}

	private String getTileThumbRatioSeekSummary(SharedPreferences sharedPreferences){
		int size = getTileThumbRatio(sharedPreferences);
		return DEF.getTileThumbRatioStr(size);
	}

	private String getThumbnailGridVerticalSummary(SharedPreferences sharedPreferences){
		int val = getThumbnailGridVertical(sharedPreferences);
		return String.valueOf(val);
	}

	private String getThumbnailGridHorizontalSummary(SharedPreferences sharedPreferences){
		int val = getThumbnailGridHorizontal(sharedPreferences);
		return String.valueOf(val);
	}

	private String getTabSeekSummary(SharedPreferences sharedPreferences){
		int size = getTabSize(sharedPreferences);
		Resources res = getResources();
		String summ1 = res.getString(R.string.unitSumm1);
		return DEF.getTabSeekStr(size, summ1);
	}

	private String getTabStyleSummary(SharedPreferences sharedPreferences){
		int val = getTabStyle(sharedPreferences);
		Resources res = getResources();
		return res.getString(TabStyleList[val]);
	}

	private String getTabLayoutSummary(SharedPreferences sharedPreferences){
		int val = getTabLayout(sharedPreferences);
		Resources res = getResources();
		return res.getString(TabLayoutList[val]);
	}

	private String getMemLimitSummary(SharedPreferences sharedPreferences){
		int size = getMemLimit(sharedPreferences);
		Resources res = getResources();
		String summ1 = res.getString(R.string.mPageSumm1);
		return	DEF.getMemPageStr(size, summ1);
	}
}
