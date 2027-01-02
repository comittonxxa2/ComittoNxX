package src.comitton.dialog;

import static src.comitton.imageview.ImageActivity.mImageView;

import java.util.EventListener;

import src.comitton.common.DEF;
import src.comitton.config.SetImageActivity;
import src.comitton.dialog.ListDialog.ListSelectListener;
import jp.dip.muracoro.comittonx.R;
import src.comitton.imageview.ImageActivity;
import src.comitton.imageview.MyImageView;

import android.annotation.SuppressLint;
import android.app.Activity;
import android.content.Context;
import android.content.DialogInterface;
import android.content.DialogInterface.OnDismissListener;
import android.content.SharedPreferences;
import android.content.res.Resources;
import android.os.Bundle;
import android.os.Handler;
import android.os.Message;
import android.util.Log;
import android.util.TypedValue;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewTreeObserver;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.LinearLayout;
import android.widget.SeekBar;
import android.widget.SeekBar.OnSeekBarChangeListener;
import android.widget.TextView;
import android.view.View.OnClickListener;

import androidx.annotation.StyleRes;
import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.FragmentActivity;
import androidx.preference.PreferenceManager;

@SuppressLint("NewApi")
public class FloatingIconDialog extends TabDialogFragment implements OnClickListener, OnDismissListener, OnSeekBarChangeListener {
	public static final int CLICK_REVERT   = 0;
	public static final int CLICK_OK       = 1;
	public static final int CLICK_APPLY    = 2;

	private final int SELLIST_VIEW_MODE  = 1;
	private final int SELLIST_WRAPVIEW_MODE  = 2;

	private FloatingIconListenerInterface mListener = null;

	private ListDialog mListDialog;

	private int mDirectionModeTemp;
	private int mDirectionMode;
	private int mWrapDirectionTemp;
	private int mWrapDirection;

	private CheckBox mChkEnable;
	private CheckBox mChkBarGrip;
	private CheckBox mChkWrap;
	private CheckBox mChkToolChip;

	private Button mBtnRevert;
	private Button mBtnApply;
	private Button mBtnOK;
	private Button mBtnEditFloatingIcon;
	private Button mBtnDirectionFloatingIcon;
	private Button mBtnCursorFloatingIcon;
	private Button mBtnWrapDirectionFloatingIcon;

	private String mDirectionModeTitle;
	private String mWrapDirectionTitle;
	private TextView mDummyText1;
	private TextView mDummyText2;

	private boolean mEnable;
	private boolean mBarGrip;
	private boolean mWrap;
	private boolean mToolChip;
	private int mSize;
	private static int mHorizontal;
	private static int mVertical;
	private int mTransparency;

	private static int mHorizontalNow;
	private static int mVerticalNow;

	private String mSizeStr;
	private String mHorizontalStr;
	private String mVerticalStr;
	private String mTransparencyStr;

	private TextView mTxtSize;
	private TextView mTxtHorizontal;
	private TextView mTxtVertical;
	private TextView mTxtTransparency;
	private SeekBar mSkbSize;
	private SeekBar mSkbHorizontal;
	private SeekBar mSkbVertical;
	private SeekBar mSkbTransparency;

	private String[] mDirectionModeItems;
	private String[] mWrapDirectionItems;

	private View mFilterView;

	private int mSelectMode;
	private AppCompatActivity mActivity;
	private Handler mHandler;

	private float mDisplayScale;
	private int mDisplayScaleInt;
	private boolean mDisplayScaleEnable;

	private static final float BASE_BODY_TEXT_SP      = 14f;
	private static final float BASE_BODY_BUTTON_SP    = 17f;
	private static final float BASE_FOOTER_CHECK_SP   = 16f;

	private static final int   BASE_OTHER_BTN_H_DP    = 48;

	private static final int[] Direction =
		{ R.string.floatingicondir00
		, R.string.floatingicondir01 };
	private static final int[] WrapHDirection =
		{ R.string.floatingiconwraphdir00
		, R.string.floatingiconwraphdir01 };
	private static final int[] WrapVDirection =
		{ R.string.floatingiconwrapvdir00
		, R.string.floatingiconwrapvdir01 };

	public FloatingIconDialog(AppCompatActivity activity, @StyleRes int themeResId, int command_id, boolean isclose, MenuDialog.MenuSelectListener listener, Handler handler) {
		super(activity, themeResId, isclose, false, false, true, listener);

		Resources res = activity.getResources();
		mActivity = activity;
		mHandler = handler;

		int nItem;

		SharedPreferences sharedPreferences = PreferenceManager.getDefaultSharedPreferences(activity);
		mDisplayScaleEnable = SetImageActivity.getImageDialogDisplayScaleEnable(sharedPreferences);
		mDisplayScaleInt = (mDisplayScaleEnable) ? SetImageActivity.getImageDialogDisplayScale(sharedPreferences) + 50 : 100;
		mDisplayScale = (float)mDisplayScaleInt / 100;
		// 向きの設定
		mDirectionModeTitle = res.getString(R.string.directionfloatingicon);
		mWrapDirectionTitle = res.getString(R.string.wrapdirectionfloatingicon);
		nItem = Direction.length;
		mDirectionModeItems = new String[nItem];
		for (int i = 0; i < nItem; i++) {
			mDirectionModeItems[i] = res.getString(Direction[i]);
		}
		nItem = WrapHDirection.length;
		mWrapDirectionItems = new String[nItem];
		for (int i = 0; i < nItem; i++) {
			mWrapDirectionItems[i] = res.getString(WrapHDirection[i]);
		}

		LayoutInflater inflater = LayoutInflater.from(mActivity);

		addSection(res.getString(R.string.FloatingIconSettingMenu));
		if (!mDisplayScaleEnable) {
			addItem(inflater.inflate(R.layout.floatingiconconfig, null, false));
		}
		else {
			float s = Math.max(0.5f, mDisplayScale);
			mFilterView = inflater.inflate(R.layout.floatingiconconfig, null, false);
			addItem(mFilterView);
			applyTextStyle(mFilterView, BASE_BODY_TEXT_SP * s, BASE_BODY_BUTTON_SP * s);
			applyOtherViewButtonScale(mFilterView, s);
		}
	}

	public void setConfig(int directionmode, int size, int horizontal, int vertical, int transparency, boolean enable, boolean bargrip, boolean wrap, int wrapdirection, boolean toolchip) {

		mDirectionModeTemp  = mDirectionMode  = directionmode;
		mSize = size;
		mHorizontal = horizontal;
		mVertical = vertical;
		mTransparency = transparency;
		mEnable = enable;
		mBarGrip = bargrip;
		mWrap = wrap;
		mWrapDirectionTemp = mWrapDirection = wrapdirection;
		mToolChip = toolchip;

		int nItem = (directionmode == 0) ? WrapVDirection.length : WrapHDirection.length;
		Resources res = mActivity.getResources();
		for (int i = 0; i < nItem; i++) {
			mWrapDirectionItems[i] = res.getString((directionmode == 0) ? WrapVDirection[i] : WrapHDirection[i]);
		}
	}

	public static void SetFloatingIconCursor(int horizontal, int vertical) {
		mHorizontal = horizontal;
		mVertical = vertical;
	}

	public static int GetHorizontal()	{
		return mHorizontalNow;
	}

	public static int GetVertical() {
		return mVerticalNow;
	}

	@Override
	public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState){
		super.onCreateView(inflater, container, savedInstanceState);

		Resources res = mActivity.getResources();

		LinearLayout footer = (LinearLayout)inflater.inflate(R.layout.floatingiconconfig_footer, mFooter, true);
		footer.setBackgroundColor(0x80000000);

		for( int i = 0; i < mViewArray.size(); ++i) {

			mChkEnable = mChkEnable != null ? mChkEnable : (CheckBox) mViewArray.get(i).findViewById(R.id.chk_enablefloatingicon);
			mChkBarGrip = mChkBarGrip != null ? mChkBarGrip : (CheckBox) mViewArray.get(i).findViewById(R.id.chk_enablebargrip);
			mChkWrap = mChkWrap != null ? mChkWrap : (CheckBox) mViewArray.get(i).findViewById(R.id.chk_enablewrap);
			mChkToolChip = mChkToolChip != null ? mChkToolChip : (CheckBox) mViewArray.get(i).findViewById(R.id.chk_toolchip);

			mDummyText1 = mDummyText1 != null ? mDummyText1 : (TextView) mViewArray.get(i).findViewById(R.id.label_editfloatingicon);
			mDummyText2 = mDummyText2 != null ? mDummyText2 : (TextView) mViewArray.get(i).findViewById(R.id.label_directionfloatingicon);

			mTxtSize = mTxtSize != null ? mTxtSize : (TextView) mViewArray.get(i).findViewById(R.id.label_sizefloatingicon);
			mTxtHorizontal = mTxtHorizontal != null ? mTxtHorizontal : (TextView) mViewArray.get(i).findViewById(R.id.label_horizontalfloatingicon);
			mTxtVertical = mTxtVertical != null ? mTxtVertical : (TextView) mViewArray.get(i).findViewById(R.id.label_verticalfloatingicon);
			mTxtTransparency = mTxtTransparency != null ? mTxtTransparency : (TextView) mViewArray.get(i).findViewById(R.id.label_transparencyfloatingicon);

			mSkbSize = mSkbSize != null ? mSkbSize : (SeekBar) mViewArray.get(i).findViewById(R.id.seek_sizefloatingicon);
			mSkbHorizontal = mSkbHorizontal != null ? mSkbHorizontal : (SeekBar) mViewArray.get(i).findViewById(R.id.seek_horizontalfloatingicon);
			mSkbVertical = mSkbVertical != null ? mSkbVertical : (SeekBar) mViewArray.get(i).findViewById(R.id.seek_verticalfloatingicon);
			mSkbTransparency = mSkbTransparency != null ? mSkbTransparency : (SeekBar) mViewArray.get(i).findViewById(R.id.seek_transparencyfloatingicon);

			mBtnEditFloatingIcon = mBtnEditFloatingIcon != null ? mBtnEditFloatingIcon : (Button) mViewArray.get(i).findViewById(R.id.btn_editfloatingicon);
			mBtnDirectionFloatingIcon = mBtnDirectionFloatingIcon != null ? mBtnDirectionFloatingIcon : (Button) mViewArray.get(i).findViewById(R.id.btn_directionfloatingicon);
			mBtnCursorFloatingIcon = mBtnCursorFloatingIcon != null ? mBtnCursorFloatingIcon : (Button) mViewArray.get(i).findViewById(R.id.btn_cursorfloatingicon);
			mBtnWrapDirectionFloatingIcon = mBtnWrapDirectionFloatingIcon != null ? mBtnWrapDirectionFloatingIcon : (Button) mViewArray.get(i).findViewById(R.id.btn_wrapdirectionfloatingicon);

		}

		if (mChkEnable != null) mChkEnable.setChecked(mEnable);
		if (mChkBarGrip != null) mChkBarGrip.setChecked(mBarGrip);
		if (mChkWrap != null) mChkWrap.setChecked(mWrap);
		if (mChkToolChip != null) mChkToolChip.setChecked(mToolChip);

		if (mTxtSize != null) mSizeStr = mTxtSize.getText().toString();
		if (mTxtSize != null) mTxtSize.setText(mSizeStr.replaceAll("%", getSizeStr(mSize)));
		if (mTxtHorizontal != null) mHorizontalStr = mTxtHorizontal.getText().toString();
		if (mTxtHorizontal != null) mTxtHorizontal.setText(mHorizontalStr.replaceAll("%", getHorizontialStr(mHorizontal)));
		if (mTxtVertical != null) mVerticalStr = mTxtVertical.getText().toString();
		if (mTxtVertical != null) mTxtVertical.setText(mVerticalStr.replaceAll("%", getVerticalStr(mVertical)));
		if (mTxtTransparency != null) mTransparencyStr = mTxtTransparency.getText().toString();
		if (mTxtTransparency != null) mTxtTransparency.setText(mTransparencyStr.replaceAll("%", getTransparencyStr(mTransparency)));

		if (mSkbSize != null) mSkbSize.setMax(48);
		if (mSkbSize != null) mSkbSize.setOnSeekBarChangeListener(this);
		if (mSkbSize != null) mSkbSize.setProgress(mSize);

		if (mSkbHorizontal != null) mSkbHorizontal.setMax(100);
		if (mSkbHorizontal != null) mSkbHorizontal.setOnSeekBarChangeListener(this);
		if (mSkbHorizontal != null) mSkbHorizontal.setProgress(mHorizontal);

		if (mSkbVertical != null) mSkbVertical.setMax(100);
		if (mSkbVertical != null) mSkbVertical.setOnSeekBarChangeListener(this);
		if (mSkbVertical != null) mSkbVertical.setProgress(mVertical);

		if (mSkbTransparency != null) mSkbTransparency.setMax(100);
		if (mSkbTransparency != null) mSkbTransparency.setOnSeekBarChangeListener(this);
		if (mSkbTransparency != null) mSkbTransparency.setProgress(mTransparency);

		if (mBtnEditFloatingIcon != null) mBtnEditFloatingIcon.setText(R.string.openfloatingiconsetting);
		if (mBtnDirectionFloatingIcon != null) mBtnDirectionFloatingIcon.setText(mDirectionModeItems[mDirectionMode]);
		if (mBtnCursorFloatingIcon != null) mBtnCursorFloatingIcon.setText(R.string.openfloatingiconcursor);
		if (mBtnWrapDirectionFloatingIcon != null) mBtnWrapDirectionFloatingIcon.setText(mWrapDirectionItems[mWrapDirection]);

		if (mBtnEditFloatingIcon != null) mBtnEditFloatingIcon.setOnClickListener(this);
		if (mBtnDirectionFloatingIcon != null) mBtnDirectionFloatingIcon.setOnClickListener(this);
		if (mBtnCursorFloatingIcon != null) mBtnCursorFloatingIcon.setOnClickListener(this);
		if (mBtnWrapDirectionFloatingIcon != null) mBtnWrapDirectionFloatingIcon.setOnClickListener(this);

		mBtnOK = (Button) mView.findViewById(R.id.btn_ok);
		mBtnApply = (Button) mView.findViewById(R.id.btn_apply);
		mBtnRevert = (Button) mView.findViewById(R.id.btn_revert);

		mBtnOK.setOnClickListener(this);
		mBtnApply.setOnClickListener(this);
		mBtnRevert.setOnClickListener(this);

		// 十字アイコン移動前のバックアップの書き戻しを通知(十字アイコン移動時のみ有効)
		Message message = new Message();
		message.what = DEF.HMSG_EVENT_FLOATINGICON_BACKUPRESTORE;
		mHandler.sendMessage(message);

		return mView;
	}

	// 設定を取得
	public static int getSize(SharedPreferences sharedPreferences) {
		int val = DEF.getInt(sharedPreferences, DEF.KEY_FLOATINGICONSIZE, DEF.DEFAULT_FLOATINGICONSIZE);
		return val;
	}
	public static int getHorizontal(SharedPreferences sharedPreferences) {
		int val = DEF.getInt(sharedPreferences, DEF.KEY_FLOATINGICONHORIZENTIAL, DEF.DEFAULT_FLOATINGICONHORIZENTIAL);
		return val;
	}
	public static int getVertical(SharedPreferences sharedPreferences) {
		int val = DEF.getInt(sharedPreferences, DEF.KEY_FLOATINGICONVIRTICAL, DEF.DEFAULT_FLOATINGICONVIRTICAL);
		return val;
	}
	public static int getTransparency(SharedPreferences sharedPreferences) {
		int val = DEF.getInt(sharedPreferences, DEF.KEY_FLOATINGICONTRANSPARENCY, DEF.DEFAULT_FLOATINGICONTRANSPARENCY);
		return val;
	}
	public static int getDirectionMode(SharedPreferences sharedPreferences) {
		int val = DEF.getInt(sharedPreferences, DEF.KEY_FLOATINGICONDIRECTIONMODE, DEF.DEFAULT_FLOATINGICONDIRECTIONMODE);
		return val;
	}
	public static boolean getEnable(SharedPreferences sharedPreferences) {
		boolean val = DEF.getBoolean(sharedPreferences, DEF.KEY_FLOATINGICONENABLE, false);
		return val;
	}
	public static boolean getBarGrip(SharedPreferences sharedPreferences) {
		boolean val = DEF.getBoolean(sharedPreferences, DEF.KEY_FLOATINGICONBARGRIP, false);
		return val;
	}
	public static boolean getWrap(SharedPreferences sharedPreferences) {
		boolean val = DEF.getBoolean(sharedPreferences, DEF.KEY_FLOATINGICONWRAP, false);
		return val;
	}
	public static int getWrapDirection(SharedPreferences sharedPreferences) {
		int val = DEF.getInt(sharedPreferences, DEF.KEY_FLOATINGICONWRAPDIRECTION, DEF.DEFAULT_FLOATINGICONWRAPDIRECTION);
		return val;
	}
	public static boolean getToolChip(SharedPreferences sharedPreferences) {
		boolean val = DEF.getBoolean(sharedPreferences, DEF.KEY_FLOATINGICONTOOLCHIP, false);
		return val;
	}

	public void setFloatingIconListner(FloatingIconListenerInterface listener) {
		mListener = listener;
	}

	public interface FloatingIconListenerInterface extends EventListener {

	    // メニュー選択された
	    public void onButtonSelect(int select, int size, int horizontal, int vertical, int transparency, int directionmode, boolean enable, boolean bargrip, boolean wrap, int wrapdirection, boolean toolchip);
	    public void onClose();
	}

	private void showSelectList(int index) {
		if (mListDialog != null) {
			return;
		}

		// 選択対象
		mSelectMode = index;

		// 選択肢を設定
		String[] items = null;

		String title;
		int selIndex;
		switch (index) {
			case SELLIST_VIEW_MODE:
				// 向き
				title = mDirectionModeTitle;
				items = mDirectionModeItems;
				selIndex = mDirectionModeTemp;
				break;
			case SELLIST_WRAPVIEW_MODE:
				title = mWrapDirectionTitle;
				items = mWrapDirectionItems;
				selIndex = mWrapDirectionTemp;
				break;
			default:
				return;
		}
		ListDialog.setDisplayScale(mDisplayScaleInt);
		mListDialog = new ListDialog(mActivity, R.style.MyDialog, title, items, selIndex, new ListSelectListener() {
			@Override
			public void onSelectItem(int index) {
				switch (mSelectMode) {
					case SELLIST_VIEW_MODE:
						// 向き
						mDirectionModeTemp = index;
						mBtnDirectionFloatingIcon.setText(mDirectionModeItems[index]);
						int nItem = (index == 0) ? WrapVDirection.length : WrapHDirection.length;
						Resources res = mActivity.getResources();
						for (int i = 0; i < nItem; i++) {
							mWrapDirectionItems[i] = res.getString((index == 0) ? WrapVDirection[i] : WrapHDirection[i]);
						}
						mBtnWrapDirectionFloatingIcon.setText(mWrapDirectionItems[mWrapDirectionTemp]);
						break;
					case SELLIST_WRAPVIEW_MODE:
						mWrapDirectionTemp = index;
						mBtnWrapDirectionFloatingIcon.setText(mWrapDirectionItems[index]);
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

	@Override
	public void onClick(View v) {
		if (mBtnEditFloatingIcon == v) {
			// 編集ダイアログ表示
            FloatingIconEditDialog dialog = new FloatingIconEditDialog(mActivity, R.style.MyDialog, mImageView.getWidth(), mImageView.getHeight(), mHandler);
			dialog.show();
			return;
		}
		if (mBtnDirectionFloatingIcon == v) {
			// 向き
			showSelectList(SELLIST_VIEW_MODE);
			return;
		}
		if (mBtnCursorFloatingIcon == v) {
			// ダイアログを閉じる
			this.dismiss();
			// 十字アイコンの設定を通知
			Message message = new Message();
			message.what = DEF.HMSG_EVENT_FLOATINGICON_CURSOR;
			mHandler.sendMessage(message);
			return;
		}
		if (mBtnWrapDirectionFloatingIcon == v) {
			// 向き
			showSelectList(SELLIST_WRAPVIEW_MODE);
			return;
		}

		int select = CLICK_REVERT;

		// ボタンクリック
		if (mBtnOK == v) {
			select = CLICK_OK;
		}
		else if (mBtnApply == v) {
			select = CLICK_APPLY;
		}

		if (select == CLICK_REVERT) {
			// 戻す場合は元の値を通知
			mListener.onButtonSelect(select, mSize, mHorizontal, mVertical, mTransparency, mDirectionMode, mEnable, mBarGrip, mWrap, mWrapDirection, mToolChip);
		}
		else {
			// OK/適用は設定された値を通知
			int size = mSkbSize.getProgress();
			int horizontal = mSkbHorizontal.getProgress();
			int vertical = mSkbVertical.getProgress();
			int transparency = mSkbTransparency.getProgress();
			boolean enable = mChkEnable.isChecked();
			boolean bargrip = mChkBarGrip.isChecked();
			boolean wrap = mChkWrap.isChecked();
			boolean toolchip = mChkToolChip.isChecked();
			mListener.onButtonSelect(select, size, horizontal, vertical, transparency, mDirectionModeTemp, enable, bargrip, wrap, mWrapDirectionTemp, toolchip);
		}

		if (select != CLICK_APPLY) {
			// 適用以外では閉じる
			this.dismiss();
		}
	}

	@Override
	public void onDismiss(DialogInterface dialog) {
		mListener.onClose();
		super.dismiss();
	}

	@Override
	public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
		// 変更通知
		if (seekBar == mSkbSize) {
			String str = getSizeStr(progress);
			mTxtSize.setText(mSizeStr.replaceAll("%", str));
		}
		else if (seekBar == mSkbHorizontal) {
			String str = getHorizontialStr(progress);
			mTxtHorizontal.setText(mHorizontalStr.replaceAll("%", str));
		}
		else if (seekBar == mSkbVertical) {
			String str = getVerticalStr(progress);
			mTxtVertical.setText(mVerticalStr.replaceAll("%", str));
		}
		else if (seekBar == mSkbTransparency) {
			String str = getTransparencyStr(progress);
			mTxtTransparency.setText(mTransparencyStr.replaceAll("%", str));
		}
	}

	private String getSizeStr(int progress) {
		Resources res = mActivity.getResources();
		String str;
		str = String.valueOf(progress + 16) + res.getString(R.string.floatingdot);
		return str;
	}
	private String getHorizontialStr(int progress) {
		String str;
		str = String.valueOf(progress) + "%";
		mHorizontalNow = progress;
		return str;
	}
	private String getVerticalStr(int progress) {
		String str;
		str = String.valueOf(progress) + "%";
		mVerticalNow = progress;
		return str;
	}
	private String getTransparencyStr(int progress) {
		String str;
		str = String.valueOf(progress) + "%";
		return str;
	}

	@Override
	public void onStartTrackingTouch(SeekBar seekBar) {
		// シークバーのトラッキング開始
		return;
	}

	@Override
	public void onStopTrackingTouch(SeekBar seekBar) {
		// シークバーのトラッキング終了
		return;
	}

	// レイアウト内の文字サイズ・余白を再帰的に変更する
	public void applyTextStyle(View root, float labelSp, float buttonSp) {
		if (root == null) return;

		if (root instanceof CheckBox) {
			// CheckBox 固有の調整
			CheckBox cb = (CheckBox) root;
			cb.setTextSize(TypedValue.COMPLEX_UNIT_SP, buttonSp);
			float s = Math.max(0.5f, mDisplayScale);
			applyCompoundButtonScale(cb, s);
		}
		else if (root instanceof Button) {
			Button btn = (Button) root;
			btn.setTextSize(TypedValue.COMPLEX_UNIT_SP, buttonSp);
		}
		else if (root instanceof TextView) {
			TextView tv = (TextView) root;
			tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, labelSp);
		}

		if (root instanceof ViewGroup) {
			ViewGroup group = (ViewGroup) root;
			for (int i = 0; i < group.getChildCount(); i++) {
				applyTextStyle(group.getChildAt(i), labelSp, buttonSp);
			}
		}
	}

	private void applyOtherViewButtonScale(View root, float s) {
		if (root == null) return;

		int fullBtnHeightPx = dpToPx(root.getContext(), Math.round(BASE_OTHER_BTN_H_DP * (s / 2 + 0.5f)));
		float fullBtnSp = BASE_BODY_BUTTON_SP * s;

		int[] fullBtnIds = {
			R.id.btn_editfloatingicon,
			R.id.btn_directionfloatingicon,
			R.id.btn_cursorfloatingicon,
			R.id.btn_wrapdirectionfloatingicon
		};

		for (int id : fullBtnIds) {
			Button btn = root.findViewById(id);
			if (btn == null) continue;
			btn.setTextSize(TypedValue.COMPLEX_UNIT_SP, fullBtnSp);
			btn.setGravity(android.view.Gravity.CENTER);
			btn.setMinimumHeight(fullBtnHeightPx);
			ViewGroup.LayoutParams lp = btn.getLayoutParams();
			if (lp != null) {
				lp.height = fullBtnHeightPx;
				btn.setLayoutParams(lp);
			}
		}
		// レイアウト確定後に再反映(テーマ/ダイアログ側の再計測対策)
		root.post(() -> {
			for (int id : fullBtnIds) {
				Button btn = root.findViewById(id);
				if (btn != null) {
					btn.setMinimumHeight(fullBtnHeightPx);
					btn.requestLayout();
				}
			}
		});
	}

	public void setItemTextSizeSp(int viewId, float sp) {
		if (mFilterView == null) return;
		View target = mFilterView.findViewById(viewId);
		if (target instanceof TextView) {
			((TextView) target).setTextSize(TypedValue.COMPLEX_UNIT_SP, sp);
		}
	}

	private final java.util.WeakHashMap<android.widget.CompoundButton, android.graphics.drawable.Drawable> mOrigButtonDrawables = new java.util.WeakHashMap<>();
	private void applyCompoundButtonScale(android.widget.CompoundButton button, float scale) {
		if (button == null) return;

		android.graphics.drawable.Drawable base = mOrigButtonDrawables.get(button);
		if (base == null) {
			base = androidx.core.widget.CompoundButtonCompat.getButtonDrawable(button);
			if (base == null) return;
			base = base.mutate();
			mOrigButtonDrawables.put(button, base);
		}

		int origW = base.getIntrinsicWidth();
		int origH = base.getIntrinsicHeight();
		if (origW <= 0 || origH <= 0) return;

		int targetW = Math.max(1, Math.round(origW * scale));
		int targetH = Math.max(1, Math.round(origH * scale));

		android.graphics.drawable.Drawable scaled = new ScaledButtonDrawable(base, targetW, targetH);
		button.setButtonDrawable(scaled);

		int extraPad = Math.max(0, targetW - origW);
		button.setPadding(
			Math.max(button.getPaddingLeft(), extraPad / 2),
			button.getPaddingTop(),
			button.getPaddingRight(),
			button.getPaddingBottom()
		);
	}

	private static final class ScaledButtonDrawable extends android.graphics.drawable.DrawableWrapper {
		private final int width;
		private final int height;

		ScaledButtonDrawable(android.graphics.drawable.Drawable dr, int width, int height) {
			super(dr);
			this.width = width;
			this.height = height;
		}

		@Override
		public int getIntrinsicWidth() {
			return width;
		}

		@Override
		public int getIntrinsicHeight() {
			return height;
		}

		@Override
		public void draw(android.graphics.Canvas canvas) {
			android.graphics.drawable.Drawable dr = getDrawable();
			if (dr == null) return;
			android.graphics.Rect bounds = getBounds();
			int save = canvas.save();
			float sx = (float) bounds.width() / Math.max(1, dr.getIntrinsicWidth());
			float sy = (float) bounds.height() / Math.max(1, dr.getIntrinsicHeight());
			canvas.scale(sx, sy, bounds.left, bounds.top);
			dr.setBounds(0, 0, dr.getIntrinsicWidth(), dr.getIntrinsicHeight());
			dr.draw(canvas);
			canvas.restoreToCount(save);
		}
	}

	private int dpToPx(Context context, int dp) {
		return Math.round(TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, dp, context.getResources().getDisplayMetrics()));
	}
}