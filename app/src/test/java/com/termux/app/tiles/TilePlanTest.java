package com.termux.app.tiles;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Random;
import org.junit.Test;
import static org.junit.Assert.*;

public class TilePlanTest {
    @Test public void everySessionReachableAndContained() {
        Random rng = new Random(20261227L);
        for (int k = 0; k < 20000; k++) {
            int w = 1+rng.nextInt(1800), h = 1+rng.nextInt(2280);
            int n = 1+rng.nextInt(8), mode = rng.nextInt(5), focus = rng.nextInt(n);
            int gap = rng.nextInt(55), split = 25+rng.nextInt(51);
            boolean zoom = rng.nextInt(6)==0;
            TilePlan t = TilePlan.make(w,h,n,focus,mode,zoom,gap,170,140,split,
                rng.nextInt(101),rng.nextInt(101),35+rng.nextInt(51));
            assertEquals(focus,t.start+t.active);
            assertTrue(t.active>=0 && t.active<t.boxes.length);
            assertTrue(t.start+t.boxes.length<=n);
            assertTrue(t.nextPage(1)>=0 && t.nextPage(1)<n);
            assertTrue(t.nextPage(-1)>=0 && t.nextPage(-1)<n);
            if (zoom) assertEquals(1,t.boxes.length);
            for (int i=0; i<t.boxes.length; i++) {
                TilePlan.Box a = t.boxes[i];
                assertTrue(a.x>=0 && a.y>=0 && a.w>0 && a.h>0);
                assertTrue(a.right()<=w && a.bottom()<=h);
                if (t.boxes.length>1) assertTrue(a.w>=170 && a.h>=140);
                for (int j=0; j<i; j++) {
                    TilePlan.Box b=t.boxes[j];
                    if (t.floating) {
                        assertTrue(a.x>=b.x && a.y>=b.y && a.right()<=b.right() && a.bottom()<=b.bottom());
                    } else {
                        assertTrue(a.x>=b.right()+gap || b.x>=a.right()+gap ||
                            a.y>=b.bottom()+gap || b.y>=a.bottom()+gap);
                    }
                }
            }
        }
    }

    @Test public void modesAndPageWrap() {
        for (int mode=0; mode<5; mode++) {
            boolean[] visited = new boolean[8];
            int focus=0;
            for (int k=0;k<8;k++) {
                TilePlan p=TilePlan.make(1080,1900,8,focus,mode,false,10,170,140,50,90,10,60);
                if (k==0) assertEquals(TilePlan.CAPACITY[mode],p.boxes.length);
                for (int i=0;i<p.boxes.length;i++) visited[p.start+i]=true;
                focus=p.nextPage(1);
                if (focus==0) break;
            }
            assertEquals(0,focus);
            for (boolean v:visited) assertTrue(v);
        }
        TilePlan stack=TilePlan.make(360,600,2,1,0,false,0,100,80,30,0,0,60);
        assertEquals(180,stack.boxes[0].h);
        assertEquals(360,stack.boxes[0].w);
        TilePlan columns=TilePlan.make(600,360,2,1,1,false,0,100,80,30,0,0,60);
        assertEquals(180,columns.boxes[0].w);
        assertEquals(360,columns.boxes[0].h);
    }

    @Test public void stableOrderThroughExitAndAdd() {
        ArrayList<String> slots = new ArrayList<>(Arrays.asList("A","B","C"));
        Collections.swap(slots, 0, 2);
        TilePlan.sync(slots,Arrays.asList("A","C","D"));
        assertEquals(Arrays.asList("C","A","D"),slots);
        TilePlan.sync(slots,Collections.emptyList());
        assertTrue(slots.isEmpty());
    }

    @Test public void independentDesks() {
        Desks d = new Desks();
        d.sync(Arrays.asList("A","B","C"));
        d.select("B");
        assertTrue(d.move("C",2));
        assertEquals(5,d.mask());
        assertEquals("B",d.remembered(0));
        d.adding=1;
        d.sync(Arrays.asList("A","B","C","D"));
        d.adding=-1;
        assertEquals("D",d.remembered(1));
        assertTrue(d.select("D"));
        assertEquals(1,d.current);
        assertTrue(!d.move("A",2));
        assertTrue(d.move("D",2));
        assertEquals(Arrays.asList("C","D"),d.order());
        d.sync(Arrays.asList("A","C","D","E"));
        assertEquals("A",d.remembered(0));
        assertEquals(Arrays.asList("C","D","E"),d.order());
        assertTrue(!d.select("missing"));
        d.sync(Collections.emptyList());
        assertEquals(0,d.mask());
        assertTrue(d.remembered(2)==null);
    }

    @Test public void portraitDwindleAndTheme() {
        TilePlan p=TilePlan.make(689,1320,3,0,TilePlan.DWINDLE,false,18,216,220,56,80,10,60);
        assertEquals(3,p.boxes.length);
        assertTrue(p.boxes[0].w>p.boxes[1].w && p.boxes[0].bottom()<p.boxes[1].y);
        assertEquals(p.boxes[1].y,p.boxes[2].y);
        assertTrue(p.boxes[1].right()<p.boxes[2].x);
        TileStyle a=TileStyle.PRESETS[TileStyle.AURORA];
        assertTrue(a.aurora() && a.accent!=a.edge());
        assertTrue(!TileStyle.PRESETS[0].aurora());
    }

    @Test public void hyprRequestsAreBounded() {
        String[] names={"stack","columns","master","dwindle","float"};
        for (int i=0;i<names.length;i++) {
            String op=names[i];
            assertEquals(i,HyprRequests.mode(op));
            assertEquals(op,HyprRequests.state(true,i));
            assertEquals("classic",HyprRequests.state(false,i));
            assertEquals(op,HyprRequests.parse("q-"+op+"-a01b23c45D"));
        }
        for (String op:new String[]{"on","off","status","style"})
            assertEquals(op,HyprRequests.parse("q-"+op+"-a01b23c45D"));
        for (String bad:new String[]{null,"","q-on","../q-off-1234567890","q-off-12345",
                "q-run-1234567890","q-kill-1234567890","q-ON-1234567890","q-off-1234567890.sh",
                "q-status-1234567890\n","q-on-1234567890/..","q-on-1234567890;date","r-q-on-1234567890-classic"})
            assertTrue(HyprRequests.parse(bad)==null);
    }

    @Test public void themesRoundTrip() {
        assertEquals(7,TileStyle.PRESETS.length);
        for (TileStyle style:TileStyle.PRESETS)
            assertEquals(style.encode(),TileStyle.parse(style.encode()).encode());
        for (String bad: new String[]{null,"","OPS1:$(bad)","OPS1:010203:121212:123456:21:0:1:1",
          "OPS1:010203:121212:123456:0:0:101:1","OPS1:010203:121212:123456:1:1:1:1;command",
          "OPS1:010203:121212:123456:1:25:1:1","OPS1:010203:121212:123456:1:0:-1:1"}) {
            try { TileStyle.parse(bad); fail("Accepted invalid theme"); }
            catch (IllegalArgumentException expected) { /* required */ }
        }
    }
}
