package src.comitton.config.seekbar;

import src.comitton.common.DEF;
import jp.dip.muracoro.comittonx.R;
import src.comitton.dialog.ImageConfigDialog;

import android.content.Context;
import android.content.SharedPreferences;
import android.content.SharedPreferences.Editor;
import android.preference.DialogPreference;
import androidx.preference.PreferenceManager;
import android.util.AttributeSet;
import android.view.View;
import android.view.ViewGroup.LayoutParams;
import android.widget.LinearLayout;
import android.widget.SeekBar;
import android.widget.TextView;

public class SeekBarPreference extends DialogPreference implements SeekBar.OnSeekBarChangeListener {
	private SeekBar mSeekBar;
	private Context mContext;
	private TextView mTextView;
	private TextView mMsgView;

	private static SharedPreferences mSP;

	private String mSummary1 = null;
	private String mSummary2 = null;

	private static final int LAYOUT_PADDING = 10;

	private String mKey;
	public int mDefValue;
	public int mMaxValue;

	public SeekBarPreference(Context context, AttributeSet attrs) {
		super(context, attrs);
		mContext = context;
		mSP = PreferenceManager.getDefaultSharedPreferences(context);
	}

	@Override
	public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
		// 選択された数をテキストに
		mTextView.setText(getSummaryString(progress));
	}

	public void onStartTrackingTouch(SeekBar seekBar) {
	}

	public void onStopTrackingTouch(SeekBar seekBar) {
	}

	@Override
	protected View onCreateDialogView() {
		LinearLayout layout = new LinearLayout(mContext);
		layout.setOrientation(LinearLayout.VERTICAL);

		layout.setPadding(LAYOUT_PADDING, LAYOUT_PADDING, LAYOUT_PADDING, LAYOUT_PADDING);
		mMsgView = new TextView(mContext);
		mMsgView.setTextSize(DEF.TEXTSIZE_MESSAGE);
		mSeekBar = new SeekBar(mContext);
		mTextView = new TextView(mContext);
		mTextView.setTextSize(DEF.TEXTSIZE_SUMMARY);
		this.getTitle();

		layout.addView(mMsgView, new LinearLayout.LayoutParams(LayoutParams.WRAP_CONTENT, LayoutParams.WRAP_CONTENT));
		layout.addView(mSeekBar, new LinearLayout.LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT));
		layout.addView(mTextView, new LinearLayout.LayoutParams(LayoutParams.WRAP_CONTENT, LayoutParams.WRAP_CONTENT));

		int progress;
		mSeekBar.setOnSeekBarChangeListener(this);
		mSeekBar.setMax(mMaxValue);
		progress = getValue();
		mSeekBar.setProgress(progress);

		String str = (String) getDialogMessage();
		mMsgView.setText(str);
		mTextView.setText(getSummaryString(progress));
		return layout;
	}

	@Override
	protected void onBindDialogView(View v) {
		super.onBindDialogView(v);
	}

	@Override
	protected void onDialogClosed(boolean positiveResult) {
		if (positiveResult) {
			setValue(mSeekBar.getProgress());
		}
	}

	public void setKey(String key) {
		mKey = key;
		if (mKey.equals(DEF.KEY_CLICKAREA) || mKey.equals(DEF.KEY_PAGERANGE) || mKey.equals(DEF.KEY_TAPRANGE) || mKey.equals(DEF.KEY_STATUSAREA) || mKey.equals(DEF.KEY_NAVIGATIONAREA)) {
			mSummary1 = mContext.getString(R.string.unitSumm1);
			mSummary2 = "";
		}
		else if (mKey.equals(DEF.KEY_MARGIN)) {
			mSummary1 = mContext.getString(R.string.rangeSumm1);
			mSummary2 = "";
		}
		else if (mKey.equals(DEF.KEY_SCROLL)) {
			mSummary1 = mContext.getString(R.string.scrlSumm1);
			mSummary2 = mContext.getString(R.string.scrlSumm2);
		}
		else if (mKey.equals(DEF.KEY_LONGTAP) || mKey.equals(DEF.KEY_MENULONGTAP) || mKey.equals(DEF.KEY_EFFECTTIME) || mKey.equals(DEF.KEY_AUTOPLAY) || mKey.equals(DEF.KEY_IMAGEDIALOGSTARTTIME)) {
			mSummary1 = mContext.getString(R.string.msecSumm1);
			mSummary2 = "";
		}
		else if (mKey.equals(DEF.KEY_MOMENTMODE)) {
			mSummary1 = mContext.getString(R.string.mmentSumm1);
			mSummary2 = mContext.getString(R.string.mmentSumm2);
		}
		else if (mKey.equals(DEF.KEY_WADJUST)) {
			mSummary1 = mContext.getString(R.string.aspcSumm1);
			mSummary2 = mContext.getString(R.string.aspcSumm2);
		}
		else if (mKey.equals(DEF.KEY_WSCALING)) {
			mSummary1 = mContext.getString(R.string.scalSumm1);
			mSummary2 = mContext.getString(R.string.scalSumm2);
		}
		else if (mKey.equals(DEF.KEY_SCALING)) {
			mSummary1 = mContext.getString(R.string.scalSumm1);
			mSummary2 = mContext.getString(R.string.scalSumm2);
		}
		else if (mKey.equals(DEF.KEY_GRADATION) || mKey.equals(DEF.KEY_IMAGEDIALOGDISPLAYSCALE)) {
			mSummary1 = "";
			mSummary2 = "";
		}
		else if (mKey.equals(DEF.KEY_CENTER)) {
			mSummary1 = mContext.getString(R.string.centSumm1);
			mSummary2 = "";
		}
		else if (mKey.equals(DEF.KEY_FONTTITLE) || mKey.equals(DEF.KEY_FONTMAIN) || mKey.equals(DEF.KEY_FONTSUB) || mKey.equals(DEF.KEY_FONTTILE) || mKey.equals(DEF.KEY_ITEMMRGN)) {
			mSummary1 = mContext.getString(R.string.unitSumm1);
			mSummary2 = "";
		}
		else if (mKey.equals(DEF.KEY_TOOLBARSEEK)) {
			mSummary1 = mContext.getString(R.string.unitSumm1);
			mSummary2 = "";
		}
		else if (mKey.equals(DEF.KEY_LISTTHUMBSEEK)) {
			mSummary1 = mContext.getString(R.string.rangeSumm1);
			mSummary2 = "";
		}
		else if (mKey.equals(DEF.KEY_MEMSIZE)) {
			mSummary1 = mContext.getString(R.string.mSizeSumm1);
			mSummary2 = mContext.getString(R.string.mSizeSumm2);
		}
		else if (mKey.equals(DEF.KEY_MEMNEXT) || mKey.equals(DEF.KEY_MEMPREV) || mKey.equals(DEF.KEY_MEMLIMIT)) {
			mSummary1 = mContext.getString(R.string.mPageSumm1);
			mSummary2 = "";
		}
		else if (mKey.equals(DEF.KEY_VOLSCRL) || mKey.equals(DEF.KEY_NOISESCRL) || mKey.equals(DEF.KEY_SCRLDIAG)) {
			mSummary1 = mContext.getString(R.string.unitSumm1);
			mSummary2 = "";
		}
		else if (mKey.equals(DEF.KEY_NOISEUNDER) || mKey.equals(DEF.KEY_NOISEOVER)) {
			mSummary1 = "";
			mSummary2 = "";
		}
		else if (mKey.equals(DEF.KEY_TX_FONTTOP) || mKey.equals(DEF.KEY_TX_FONTBODY) || mKey.equals(DEF.KEY_TX_FONTRUBI) || mKey.equals(DEF.KEY_TX_FONTINFO) || mKey.equals(DEF.KEY_EP_FONTINFO)) {
			mSummary1 = mContext.getString(R.string.unitSumm1);
			mSummary2 = "";
		}
		else if (mKey.equals(DEF.KEY_EP_FONTTEXT) || mKey.equals(DEF.KEY_EP_FONTBODY) || mKey.equals(DEF.KEY_CORNERTOUCHHLIMIT)) {
			mSummary1 = mContext.getString(R.string.srngSumm2);
			mSummary2 = "";
		}
		else if (mKey.equals(DEF.KEY_TX_SPACEW) || mKey.equals(DEF.KEY_TX_SPACEH)) {
			mSummary1 = mContext.getString(R.string.rangeSumm1);
			mSummary2 = "";
		}
		else if (mKey.equals(DEF.KEY_TX_MARGINW) || mKey.equals(DEF.KEY_TX_MARGINH) || mKey.equals(DEF.KEY_EP_MARGINW) || mKey.equals(DEF.KEY_EP_MARGINH)) {
			mSummary1 = mContext.getString(R.string.rangeSumm1);
			mSummary2 = "";
		}
		else if (mKey.equals(DEF.KEY_SCRLRNGW) || mKey.equals(DEF.KEY_SCRLRNGH) || mKey.equals(DEF.KEY_TX_SCRLRNGW) || mKey.equals(DEF.KEY_TX_SCRLRNGH)) {
			mSummary1 = mContext.getString(R.string.srngSumm1);
			mSummary2 = mContext.getString(R.string.srngSumm2);
		}
		else if (mKey.equals(DEF.KEY_MarginSpace) || mKey.equals(DEF.KEY_MarginStart) || mKey.equals(DEF.KEY_MarginRange) || mKey.equals(DEF.KEY_MarginLimit) || mKey.equals(DEF.KEY_CORNERENDIWIDTHLEVEL) || mKey.equals(DEF.KEY_CORNERENDIHEIGHTLEVEL) || mKey.equals(DEF.KEY_CORNERENDTWIDTHLEVEL) || mKey.equals(DEF.KEY_CORNERENDTHEIGHTLEVEL)) {
			mSummary1 = "";
			mSummary2 = mContext.getString(R.string.srngSumm2);
		}
		else if (mKey.equals(DEF.KEY_MarginLevel) || mKey.equals(DEF.KEY_BOOKSHELFEDGELEVEL)) {
			mSummary1 = "";
			mSummary2 = "";
		}
		else if (mKey.equals(DEF.KEY_THUMBNAILTOPSPACE) || mKey.equals(DEF.KEY_THUMBNAILBOTTOMSPACE) || mKey.equals(DEF.KEY_FILENAMEBOTTOMSPACE)) {
			mSummary1 = mContext.getString(R.string.unitSumm1);
			mSummary2 = "";
		}
		else if (mKey.equals(DEF.KEY_BOOKSHELFBRIGHTLEVEL)) {
			mSummary1 = mContext.getString(R.string.srngSumm2);
			mSummary2 = "";
		}
		else if (mKey.equals(DEF.KEY_WEBVIEWSHARPEN) || mKey.equals(DEF.KEY_WEBVIEWBRIGHT) || mKey.equals(DEF.KEY_WEBVIEWGAMMA) || mKey.equals(DEF.KEY_WEBVIEWCONTRAST) || mKey.equals(DEF.KEY_WEBVIEWHUE) || mKey.equals(DEF.KEY_WEBVIEWSATURATION) || mKey.equals(DEF.KEY_WEBVIEWKELVIN) || mKey.equals(DEF.KEY_WEBVIEWREDLEVEL) || mKey.equals(DEF.KEY_WEBVIEWGREENLEVEL) || mKey.equals(DEF.KEY_WEBVIEWBLUELEVEL) || mKey.equals(DEF.KEY_LISTTHUMBRATIO) || mKey.equals(DEF.KEY_TILETHUMBRATIO)) {
			mSummary1 = "";
			mSummary2 = "";
		}
		else if (mKey.equals(DEF.KEY_TABSEEK)) {
			mSummary1 = mContext.getString(R.string.unitSumm1);
			mSummary2 = "";
		}
		else {
			mSummary1 = mContext.getString(R.string.pixSumm1);
			mSummary2 = mContext.getString(R.string.pixSumm2);
		}

	}

	private void setValue(int value) {
		Editor ed = mSP.edit();
		ed.putInt(mKey, value);
		ed.apply();
	}

	private int getValue() {
		int val = mSP.getInt(mKey, mDefValue);
		return val;

	}

	private String getSummaryString(int num) {
		String strSummary;

		if (mKey.equals(DEF.KEY_CLICKAREA) || mKey.equals(DEF.KEY_STATUSAREA) || mKey.equals(DEF.KEY_NAVIGATIONAREA)) {
			strSummary = DEF.getClickAreaStr(num, mSummary1);
		}
		else if (mKey.equals(DEF.KEY_TAPRANGE)) {
			strSummary = DEF.getTapRangeStr(num, mSummary1);
		}
		else if (mKey.equals(DEF.KEY_PAGERANGE)) {
			strSummary = DEF.getPageRangeStr(num, mSummary1);
		}
		else if (mKey.equals(DEF.KEY_MARGIN) || mKey.equals(DEF.KEY_CORNERTOUCHHLIMIT)) {
			strSummary = DEF.getMarginStr(num, mSummary1);
		}
		else if (mKey.equals(DEF.KEY_SCROLL)) {
			strSummary = DEF.getScrollStr(num, mSummary1, mSummary2);
		}
		else if (mKey.equals(DEF.KEY_LONGTAP)) {
			strSummary = DEF.getMSecStr200(num, mSummary1);
		}
		else if (mKey.equals(DEF.KEY_MENULONGTAP) || mKey.equals(DEF.KEY_IMAGEDIALOGSTARTTIME)) {
			strSummary = DEF.getMSecStr100(num, mSummary1);
		}
		else if (mKey.equals(DEF.KEY_EFFECTTIME)) {
			strSummary = DEF.getEffectTimeStr(num, mSummary1);
		}
		else if (mKey.equals(DEF.KEY_AUTOPLAY)) {
			strSummary = DEF.getAutoPlayStr(num, mSummary1);
		}
		else if (mKey.equals(DEF.KEY_MOMENTMODE)) {
			strSummary = DEF.getMomentModeStr(num, mSummary1, mSummary2);
		}
		else if (mKey.equals(DEF.KEY_WADJUST)) {
			strSummary = DEF.getAdjustStr(num, mSummary1, mSummary2);
		}
		else if (mKey.equals(DEF.KEY_WSCALING)) {
			strSummary = DEF.getWScalingStr(num, mSummary1, mSummary2);
		}
		else if (mKey.equals(DEF.KEY_SCALING)) {
			strSummary = DEF.getScalingStr(num, mSummary1, mSummary2);
		}
		else if (mKey.equals(DEF.KEY_CENTER)) {
			strSummary = DEF.getCenterStr(num, mSummary1);
		}
		else if (mKey.equals(DEF.KEY_GRADATION)) {
			strSummary = DEF.getGradationStr(num);
		}
		else if (mKey.equals(DEF.KEY_FONTTITLE) || mKey.equals(DEF.KEY_FONTMAIN) || mKey.equals(DEF.KEY_FONTSUB) || mKey.equals(DEF.KEY_FONTTILE)) {
			strSummary = DEF.getFontSpStr(num, mSummary1);
		}
		else if (mKey.equals(DEF.KEY_ITEMMRGN)) {
			strSummary = DEF.getMarginSpStr(num, mSummary1);
		}
		else if (mKey.equals(DEF.KEY_TOOLBARSEEK)) {
			strSummary = DEF.getToolbarSeekStr(num, mSummary1);
		}
		else if (mKey.equals(DEF.KEY_LISTTHUMBSEEK)) {
			strSummary = DEF.getListThumbSeekStr(num, mSummary1);
		}
		else if (mKey.equals(DEF.KEY_TX_FONTTOP) || mKey.equals(DEF.KEY_TX_FONTBODY) || mKey.equals(DEF.KEY_TX_FONTRUBI) || mKey.equals(DEF.KEY_TX_FONTINFO) || mKey.equals(DEF.KEY_EP_FONTINFO)) {
			strSummary = DEF.getFontSpStr(num, mSummary1);
		}
		else if (mKey.equals(DEF.KEY_EP_FONTTEXT) || mKey.equals(DEF.KEY_EP_FONTBODY)) {
			strSummary = DEF.getDispMarginStr(num, mSummary1);
		}
		else if (mKey.equals(DEF.KEY_MEMSIZE)) {
			strSummary = DEF.getMemSizeStr(num, mSummary1, mSummary2);
		}
		else if (mKey.equals(DEF.KEY_MEMNEXT) || mKey.equals(DEF.KEY_MEMPREV) || mKey.equals(DEF.KEY_MEMLIMIT)) {
			strSummary = DEF.getMemPageStr(num, mSummary1);
		}
		else if (mKey.equals(DEF.KEY_VOLSCRL) || mKey.equals(DEF.KEY_NOISESCRL) || mKey.equals(DEF.KEY_SCRLDIAG)) {
			strSummary = DEF.getScrlSpeedStr(num, mSummary1);
		}
		else if (mKey.equals(DEF.KEY_NOISEUNDER) || mKey.equals(DEF.KEY_NOISEOVER)) {
			strSummary = DEF.getNoiseLevelStr(num);
		}
		else if (mKey.equals(DEF.KEY_TX_SPACEW) || mKey.equals(DEF.KEY_TX_SPACEH)) {
			strSummary = DEF.getTextSpaceStr(num, mSummary1);
		}
		else if (mKey.equals(DEF.KEY_TX_MARGINW) || mKey.equals(DEF.KEY_TX_MARGINH) || mKey.equals(DEF.KEY_EP_MARGINW) || mKey.equals(DEF.KEY_EP_MARGINH)) {
			strSummary = DEF.getDispMarginStr(num, mSummary1);
		}
		else if (mKey.equals(DEF.KEY_SCRLRNGW) || mKey.equals(DEF.KEY_SCRLRNGH) || mKey.equals(DEF.KEY_TX_SCRLRNGW) || mKey.equals(DEF.KEY_TX_SCRLRNGH)) {
			// スクロール範囲
			strSummary = DEF.getScrlRangeStr(num, mSummary1, mSummary2);
		}
		else if (mKey.equals(DEF.KEY_MarginSpace) || mKey.equals(DEF.KEY_MarginRange) || mKey.equals(DEF.KEY_MarginLimit) || mKey.equals(DEF.KEY_CORNERENDIWIDTHLEVEL) || mKey.equals(DEF.KEY_CORNERENDIHEIGHTLEVEL) || mKey.equals(DEF.KEY_CORNERENDTWIDTHLEVEL) || mKey.equals(DEF.KEY_CORNERENDTHEIGHTLEVEL)) {
			strSummary = String.valueOf(num) + mSummary2;
		}
		else if (mKey.equals(DEF.KEY_MarginStart)) {
			strSummary = String.valueOf((float)num / 10) + mSummary2;
		}
		else if (mKey.equals(DEF.KEY_MarginLevel) || mKey.equals(DEF.KEY_BOOKSHELFEDGELEVEL)) {
			strSummary = String.valueOf(num);
		}
		else if (mKey.equals(DEF.KEY_THUMBNAILTOPSPACE) || mKey.equals(DEF.KEY_THUMBNAILBOTTOMSPACE) || mKey.equals(DEF.KEY_FILENAMEBOTTOMSPACE) || mKey.equals(DEF.KEY_BOOKSHELFBRIGHTLEVEL)) {
			strSummary = String.valueOf(num) + " " + mSummary1;
		}
		else if (mKey.equals(DEF.KEY_WEBVIEWSHARPEN)) {
			strSummary = ImageConfigDialog.getSharpenStr(getContext(), num);
		}
		else if (mKey.equals(DEF.KEY_WEBVIEWBRIGHT)) {
			strSummary = ImageConfigDialog.getBrightGammaStr(getContext(), num);
		}
		else if (mKey.equals(DEF.KEY_WEBVIEWGAMMA)) {
			strSummary = ImageConfigDialog.getBrightGammaStr(getContext(), num);
		}
		else if (mKey.equals(DEF.KEY_WEBVIEWCONTRAST)) {
			strSummary = ImageConfigDialog.getContrastStr(num);
		}
		else if (mKey.equals(DEF.KEY_WEBVIEWHUE)) {
			strSummary = ImageConfigDialog.getHueStr(getContext(), num);
		}
		else if (mKey.equals(DEF.KEY_WEBVIEWSATURATION)) {
			strSummary = ImageConfigDialog.getSaturationStr(num);
		}
		else if (mKey.equals(DEF.KEY_WEBVIEWKELVIN)) {
			strSummary = ImageConfigDialog.getKelvinStr(getContext(), num);
		}
		else if (mKey.equals(DEF.KEY_WEBVIEWREDLEVEL) || mKey.equals(DEF.KEY_WEBVIEWGREENLEVEL) || mKey.equals(DEF.KEY_WEBVIEWBLUELEVEL)) {
			strSummary = ImageConfigDialog.getRgbLevelStr(num);
		}
		else if (mKey.equals(DEF.KEY_LISTTHUMBRATIO)) {
			strSummary = DEF.getListThumbRatioStr(num);
		}
		else if (mKey.equals(DEF.KEY_TILETHUMBRATIO)) {
			strSummary = DEF.getTileThumbRatioStr(num);
		}
		else if (mKey.equals(DEF.KEY_TABSEEK)) {
			strSummary = DEF.getTabSeekStr(num, mSummary1);
		}
		else if (mKey.equals(DEF.KEY_IMAGEDIALOGDISPLAYSCALE)) {
			strSummary = DEF.getImageDialogRatioStr(num);
		}
		else {
			strSummary = DEF.getSizeStr(num, mSummary1, mSummary2);
		}
		return strSummary;
	}
}
