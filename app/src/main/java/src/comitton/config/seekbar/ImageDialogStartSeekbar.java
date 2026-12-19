package src.comitton.config.seekbar;

import src.comitton.common.DEF;

import android.content.Context;
import android.util.AttributeSet;

public class ImageDialogStartSeekbar extends SeekBarPreference {

	public ImageDialogStartSeekbar(Context context, AttributeSet attrs) {
		super(context, attrs);
		mDefValue = DEF.DEFAULT_IMAGEDIALOGSTARTTIME;
		mMaxValue = DEF.MAX_IMAGEDIALOGSTARTTIME;
		super.setKey(DEF.KEY_IMAGEDIALOGSTARTTIME);
	}
}
