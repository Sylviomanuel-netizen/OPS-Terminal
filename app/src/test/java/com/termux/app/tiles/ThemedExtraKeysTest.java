package com.termux.app.tiles;

import android.widget.Button;
import com.termux.shared.terminal.io.extrakeys.ExtraKeysConstants;
import com.termux.shared.terminal.io.extrakeys.ExtraKeysInfo;
import com.termux.shared.terminal.io.extrakeys.ExtraKeysView;
import com.termux.shared.terminal.io.extrakeys.SpecialButton;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import static org.junit.Assert.*;

@RunWith(RobolectricTestRunner.class)
public class ThemedExtraKeysTest {
    @Test public void restyleAndReloadPreserveModifierState() throws Exception {
        ExtraKeysView view = new ExtraKeysView(RuntimeEnvironment.application, null);
        ExtraKeysInfo info = new ExtraKeysInfo("[[\"CTRL\",\"ESC\"]]", "default", ExtraKeysConstants.CONTROL_CHARS_ALIASES);
        view.reload(info);
        assertEquals(2, view.getChildCount());
        Button ctrl=(Button)view.getChildAt(0);
        ctrl.performClick();
        assertEquals(Boolean.TRUE, view.readSpecialButton(SpecialButton.CTRL, false));
        view.setThemedColors(true, 0xff50e8d0);
        assertEquals(Boolean.TRUE, view.readSpecialButton(SpecialButton.CTRL, false));
        assertEquals(0xffffffff, ctrl.getCurrentTextColor());
        assertEquals(0xff50e8d0, ((Button)view.getChildAt(1)).getCurrentTextColor());
        view.reload(info);
        assertEquals(Boolean.TRUE, view.readSpecialButton(SpecialButton.CTRL, false));
        assertEquals(0xffffffff, ((Button)view.getChildAt(0)).getCurrentTextColor());
        int cyanBackground = ((android.graphics.drawable.ColorDrawable)view.getChildAt(1).getBackground()).getColor();
        view.setThemedColors(true, 0xffff7777);
        int redBackground = ((android.graphics.drawable.ColorDrawable)view.getChildAt(1).getBackground()).getColor();
        assertNotEquals(cyanBackground, redBackground);
        assertEquals(0xffff7777, ((Button)view.getChildAt(1)).getCurrentTextColor());
        assertEquals(Boolean.TRUE, view.readSpecialButton(SpecialButton.CTRL, false));
        view.setThemedColors(false, 0);
        assertEquals(Boolean.TRUE, view.readSpecialButton(SpecialButton.CTRL, false));
        assertEquals(ExtraKeysView.DEFAULT_BUTTON_ACTIVE_TEXT_COLOR, ((Button)view.getChildAt(0)).getCurrentTextColor());
        assertEquals(ExtraKeysView.DEFAULT_BUTTON_TEXT_COLOR, ((Button)view.getChildAt(1)).getCurrentTextColor());
    }
}
