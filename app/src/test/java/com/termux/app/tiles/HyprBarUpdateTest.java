package com.termux.app.tiles;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import static org.junit.Assert.*;

@RunWith(RobolectricTestRunner.class)
public class HyprBarUpdateTest {
    private static TilePlan plan(int count, int focus, int mode, boolean zoom) {
        return TilePlan.make(800, 1000, count, focus, mode, zoom, 8, 100, 100, 56, 50, 16, 65);
    }

    @Test public void identicalUpdatesAreSkippedAndRealChangesAreApplied() {
        HyprBar bar=new HyprBar(RuntimeEnvironment.application, v->{}, v->false);
        Desks desks=new Desks();
        desks.order().add("one");
        TileStyle theme=TileStyle.PRESETS[TileStyle.AURORA];
        TilePlan single=plan(1,0,TilePlan.STACK,false);
        assertTrue(bar.update(theme,TilePlan.STACK,desks,single,false));
        assertFalse(bar.update(theme,TilePlan.STACK,desks,single,false));
        assertFalse(bar.getChildAt(HyprBar.SWAP).isEnabled());
        desks.order().add("two");
        TilePlan two=plan(2,0,TilePlan.STACK,false);
        assertTrue(bar.update(theme,TilePlan.STACK,desks,two,false));
        assertTrue(bar.getChildAt(HyprBar.SWAP).isEnabled());
        assertFalse(bar.update(theme,TilePlan.STACK,desks,two,false));
        assertTrue(bar.update(TileStyle.PRESETS[0],TilePlan.STACK,desks,two,false));
        TilePlan zoom=plan(2,0,TilePlan.STACK,true);
        assertTrue(bar.update(TileStyle.PRESETS[0],TilePlan.STACK,desks,zoom,true));
        assertFalse(bar.getChildAt(HyprBar.SWAP).isEnabled());
        desks.groups.get(1).add("other");
        assertTrue(bar.update(TileStyle.PRESETS[0],TilePlan.STACK,desks,zoom,true));
    }
}
