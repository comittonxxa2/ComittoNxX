package src.comitton.config.seekbar;

import src.comitton.common.DEF;

import android.content.Context;
import android.util.AttributeSet;

public class ImageDialogDisplayScaleSeekbar extends SeekBarPreference {

	public ImageDialogDisplayScaleSeekbar(Context context, AttributeSet attrs) {
		super(context, attrs);
		mDefValue = DEF.DEFAULT_IMAGEDIALOGDISPLAYSCALE;
		mMaxValue = DEF.MAX_IMAGEDIALOGDISPLAYSCALE;
		super.setKey(DEF.KEY_IMAGEDIALOGDISPLAYSCALE);
	}
}
