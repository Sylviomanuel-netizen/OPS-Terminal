package com.termux.app.tiles;

import android.annotation.SuppressLint;
import android.app.AlertDialog;
import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.LinearGradient;
import android.graphics.Shader;
import android.graphics.drawable.Drawable;
import android.graphics.Typeface;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.AttributeSet;
import android.view.MotionEvent;
import android.view.View;
import android.widget.FrameLayout;

import com.termux.R;
import com.termux.app.TermuxActivity;
import com.termux.app.TermuxService;
import com.termux.shared.shell.TermuxSession;
import com.termux.terminal.TerminalEmulator;
import com.termux.terminal.TerminalSession;
import com.termux.view.TerminalBackdrop;
import com.termux.view.TerminalRenderer;
import com.termux.view.TerminalView;

import java.util.ArrayList;
import java.util.Collections;

/** One editor owns the IME, extra keys and selection. Other panes draw their own
 * live emulator buffers. Layout changes never create or destroy shells. */
public final class OpsWorkspace extends FrameLayout {
    private static final String ORDER = "ops.tiles.order";
    private final Desks desks = new Desks();
    private Drawable wallpaper;
    private boolean arrive;
    private final Pane[] panes = new Pane[4];
    private final Paint guide = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final float density;
    private TermuxActivity host;
    private TerminalView editor;
    private SharedPreferences prefs;
    private HyprBar bar;
    private String[] layouts;
    private AlertDialog dialog;
    private boolean enabled, zoom, motion;
    private int mode, split, fx, fy, size;
    private TileStyle style, manualStyle;
    private boolean wallpaperTheme, themedKeys;
    private int[] lastWallpaperColors;
    private TilePlan plan;
    private int top, inset, caption;
    private TilePlan.Box ghost;

    public OpsWorkspace(Context context, AttributeSet attributes) {
        super(context, attributes);
        density = getResources().getDisplayMetrics().density;
        setWillNotDraw(false);
        setChildrenDrawingOrderEnabled(true);
        setMotionEventSplittingEnabled(false);
    }

    private int dp(int n) { return Math.round(n * density); }

    public void bind(TermuxActivity activity, TerminalView terminal, Bundle state) {
        host = activity;
        editor = terminal;
        prefs = host.getSharedPreferences("ops_tiles_v1", Context.MODE_PRIVATE);
        layouts = getResources().getStringArray(R.array.ops_layouts);
        enabled = prefs.getBoolean("enabled", false);
        motion = prefs.getBoolean("motion", true);
        mode = TilePlan.clamp(prefs.getInt("mode", TilePlan.DWINDLE), 0, TilePlan.CAPACITY.length - 1);
        split = TilePlan.clamp(prefs.getInt("split", 56), 25, 75);
        fx = TilePlan.clamp(prefs.getInt("fx", 90), 0, 100);
        fy = TilePlan.clamp(prefs.getInt("fy", 16), 0, 100);
        size = TilePlan.clamp(prefs.getInt("size", 65), 35, 85);
        try {
            style = TileStyle.parse(prefs.getString("style", null));
        } catch (IllegalArgumentException invalid) {
            style = TileStyle.PRESETS[TileStyle.AURORA];
        }
        manualStyle = style;
        wallpaperTheme = prefs.getBoolean("wallpaper_theme", false);
        themedKeys = prefs.getBoolean("themed_extra_keys", false);
        if (state != null) {
            for (int i=0;i<Desks.COUNT;i++) {
                ArrayList<String> saved=state.getStringArrayList(ORDER+"."+i);
                if (i==0 && saved==null) saved=state.getStringArrayList(ORDER);
                if (saved!=null) desks.groups.get(i).addAll(saved);
                desks.last[i]=state.getString("ops.desk.last."+i,null);
            }
            desks.current=TilePlan.clamp(state.getInt("ops.desk",0),0,Desks.COUNT-1);
            zoom = state.getBoolean("ops.tiles.zoom", false);
        }
        for (int i = 0; i < panes.length; i++) {
            panes[i] = new Pane(host, i);
            addView(panes[i], i);
        }
        bar = new HyprBar(host, v -> {
            int k=((HyprBar.Chip)v).kind;
            switch(k) {
                case HyprBar.STYLE: edit(); break;
                case HyprBar.LAYOUT: chooseLayout(); break;
                case HyprBar.ADD: createIn(desks.current); break;
                case HyprBar.SWAP: swap(); break;
                case HyprBar.ZOOM: toggleZoom(); break;
                default: changeDesk(k-HyprBar.FIRST,false);
            }
        }, v -> {
            int k=((HyprBar.Chip)v).kind;
            if (k==HyprBar.LAYOUT) windowActions();
            else changeDesk(k-HyprBar.FIRST,true);
            return true;
        });
        addView(bar);
        applyStyle();
    }

    public void saveOrder(Bundle state) {
        for (int i=0;i<Desks.COUNT;i++) {
            state.putStringArrayList(ORDER+"."+i,new ArrayList<>(desks.groups.get(i)));
            state.putString("ops.desk.last."+i,desks.last[i]);
        }
        state.putInt("ops.desk",desks.current);
        state.putBoolean("ops.tiles.zoom", zoom);
    }

    public void destroy() {
        if (dialog != null) dialog.dismiss();
        animate().cancel();
    }

    private void windowActions() {
        if (dialog != null || plan == null) return;
        String[] actions = {host.getString(R.string.ops_next), host.getString(R.string.ops_swap),
            host.getString(zoom ? R.string.ops_restore : R.string.ops_zoom), host.getString(R.string.ops_tiles)};
        dialog = new AlertDialog.Builder(host).setTitle(R.string.ops_windows)
            .setItems(actions,(d,i)->{
                d.dismiss();
                bar.post(()->{
                    if (host.isFinishing() || host.isDestroyed()) return;
                    if (i==0) next(1);
                    else if(i==1) swap();
                    else if(i==2) toggleZoom();
                    else edit();
                });
            }).create();
        dialog.setOnDismissListener(d -> dialog = null);
        dialog.show();
    }

    private void createIn(int slot) {
        if (host.getTermuxService()==null) return;
        desks.adding=slot;
        boolean prior=zoom;
        TerminalSession from=editor.getCurrentSession();
        zoom=false;
        try {
            host.getTermuxTerminalSessionClient().addNewSession(false,null);
        } finally {
            desks.adding=-1;
            if (from==editor.getCurrentSession()) zoom=prior;
            requestLayout();
        }
    }

    private void changeDesk(int slot,boolean move) {
        TermuxService service=host.getTermuxService();
        TerminalSession from=editor.getCurrentSession();
        if(service==null || from==null || slot<0 || slot>=Desks.COUNT) return;
        sync();
        if(slot==desks.current) {
            if (!move) next(1);
            return;
        }
        if (move) {
            if (desks.move(from.mHandle,slot)) {
                zoom=false;
                relayout();
            }
            return;
        }
        String target=desks.remembered(slot);
        if(target==null) createIn(slot);
        else focus(service.getTerminalSessionForHandle(target));
    }

    /** Reapply colors when the toolbar is recreated without altering its keys or sessions. */
    public void applyExtraKeysTheme() {
        if (host == null || style == null) return;
        com.termux.shared.terminal.io.extrakeys.ExtraKeysView keys = host.getExtraKeysView();
        if (keys != null) keys.setThemedColors(themedKeys, ExtraKeyPalette.readableAccent(style.accent));
    }

    private void applyStyle() {
        applyExtraKeysTheme();
        editor.setWorkspaceBackdrop(enabled);
        bar.setVisibility(enabled ? VISIBLE : GONE);
        if (enabled && style.aurora()) {
            if (wallpaper==null)
                wallpaper=getResources().getDrawable(R.drawable.ops_nocturne,host.getTheme());
        } else wallpaper=null;
        editor.getTerminalBackdrop().setWorkspaceWallpaper(wallpaper);
        sync();
        TerminalSession current=editor.getCurrentSession();
        if (enabled && current!=null && desks.select(current.mHandle)) zoom=false;
        relayout();
    }

    public boolean isTiled() { return enabled; }

    /** Main thread only. Deliberately no shell launch, command text, clipboard or focus change. */
    String shellAction(String action) {
        if (host.isFinishing() || host.isDestroyed() || editor.getCurrentSession()==null) return "busy";
        if ("status".equals(action)) return HyprRequests.state(enabled,mode);
        if (dialog!=null) return "busy";
        if ("style".equals(action)) {
            edit();
            return "style";
        }
        int chosen=HyprRequests.mode(action);
        if (chosen<0 && !"on".equals(action) && !"off".equals(action)) return "busy";
        boolean next=!"off".equals(action);
        if (chosen<0) chosen=mode;
        if (enabled!=next || mode!=chosen || zoom) {
            enabled=next;
            mode=chosen;
            zoom=false;
            prefs.edit().putBoolean("enabled",enabled).putInt("mode",mode).apply();
            applyStyle();
        }
        return HyprRequests.state(enabled,mode);
    }

    /** Called on the UI thread when a still or the first motion frame changes. */
    public void onWallpaperChanged(android.graphics.Bitmap image) {
        lastWallpaperColors = null;
        if (image != null && !image.isRecycled()) {
            android.graphics.Bitmap sample = null;
            try {
                sample = android.graphics.Bitmap.createScaledBitmap(image, 32, 32, true);
                int[] colors = new int[32 * 32];
                sample.getPixels(colors, 0, 32, 0, 0, 32, 32);
                lastWallpaperColors = colors;
            } catch (IllegalArgumentException | IllegalStateException | OutOfMemoryError ignored) {
                lastWallpaperColors = null;
            } finally {
                if (sample != null && sample != image) sample.recycle();
            }
        }
        if (wallpaperTheme) {
            applyWallpaperPalette();
            applyStyle();
        }
    }

    private void applyWallpaperPalette() {
        if (lastWallpaperColors == null) {
            style = manualStyle;
            return;
        }
        int[] palette = WallpaperPalette.fromPixels(lastWallpaperColors);
        style = new TileStyle(palette[0], 0xf4f8ff, palette[1],
            manualStyle.gap, manualStyle.radius, manualStyle.activeOpacity, manualStyle.otherOpacity);
    }

    public void edit() {
        if (dialog != null || host.isFinishing() || host.isDestroyed()) return;
        dialog = TileEditor.build(host, enabled, mode, manualStyle, split, size, motion, wallpaperTheme, themedKeys,
            (on, layout, theme, ratio, scale, animate, automatic, colorKeys) -> {
                enabled = on;
                mode = layout;
                manualStyle = theme;
                wallpaperTheme = automatic;
                themedKeys = colorKeys;
                if (wallpaperTheme) applyWallpaperPalette(); else style = manualStyle;
                split = ratio;
                size = scale;
                motion = animate;
                zoom = false;
                prefs.edit().putBoolean("enabled", on).putInt("mode", mode).putInt("split", split)
                    .putInt("size", size).putBoolean("motion", motion)
                    .putBoolean("wallpaper_theme", wallpaperTheme).putBoolean("themed_extra_keys", themedKeys)
                    .putString("style", manualStyle.encode()).apply();
                applyStyle();
            });
        dialog.setOnDismissListener(d -> dialog = null);
        dialog.show();
    }

    private void chooseLayout() {
        if (dialog != null) return;
        dialog = new AlertDialog.Builder(host).setTitle(R.string.ops_layout)
            .setSingleChoiceItems(layouts, mode, (d, which) -> {
                d.dismiss();
                mode = which;
                zoom = false;
                prefs.edit().putInt("mode", mode).apply();
                applyStyle();
            }).create();
        dialog.setOnDismissListener(d -> dialog = null);
        dialog.show();
    }

    private void relayout() {
        ghost = null;
        requestLayout();
        invalidate();
        editor.invalidate();
        arrive=motion && enabled && isShown();
        if (!arrive) {
            editor.animate().cancel();
            editor.setTranslationY(0);
            for(Pane pane:panes) {
                pane.animate().cancel();
                pane.setTranslationY(0);
            }
        }
    }

    private void enter(View view) {
        if (!arrive) return;
        view.animate().cancel();
        view.setTranslationY(dp(5));
        view.animate().translationY(0f).setDuration(165).start();
    }

    private void sync() {
        TermuxService service = host.getTermuxService();
        if (service == null) return;
        ArrayList<String> live = new ArrayList<>();
        for (TermuxSession wrapper : service.getTermuxSessions()) {
            TerminalSession s = wrapper.getTerminalSession();
            if (s != null) live.add(s.mHandle);
        }
        if (!live.isEmpty() || editor.getCurrentSession()!=null) desks.sync(live);
    }

    public void sessionsChanged() {
        if (!enabled) return;
        sync();
        requestLayout();
        invalidate();
    }

    /** After an active shell exits, prefer a sibling over a shell on a different desk. */
    public TerminalSession remainingInDesk() {
        if (!enabled || host.getTermuxService()==null) return null;
        sync();
        String id=desks.remembered(desks.current);
        return id==null ? null : host.getTermuxService().getTerminalSessionForHandle(id);
    }

    public void refresh(TerminalSession session) {
        if (!enabled || session == null) return;
        for (Pane p : panes) if (p.session == session && p.getVisibility() == VISIBLE)
            p.postInvalidateOnAnimation();
    }

    private TerminalSession at(int position) {
        TermuxService service = host.getTermuxService();
        return service == null || position < 0 || position >= desks.order().size() ? null :
            service.getTerminalSessionForHandle(desks.order().get(position));
    }

    public boolean select(TerminalSession session) {
        if (!enabled) return editor.attachSession(session);
        sync();
        if (session!=null && desks.select(session.mHandle)) zoom=false;
        TilePlan dest = calculate(getWidth(), getHeight(), session);
        boolean changed;
        if (dest == null) {
            changed = editor.attachSession(session);
        } else {
            TilePlan.Box b = dest.boxes[dest.active];
            changed = editor.attachSession(session, b.w - 2 * inset, b.h - caption - inset);
        }
        if (changed) relayout();
        else requestLayout();
        return changed;
    }

    private void focus(TerminalSession s) {
        if (s == null || host.getTermuxService() == null || host.getTermuxService().getIndexOfSession(s) < 0) return;
        host.getTermuxTerminalSessionClient().setCurrentSession(s);
        if (host.isTerminalViewSelected()) editor.requestFocus();
    }

    private void next(int direction) {
        if (plan == null) return;
        if (plan.pages < 2) {
            if (plan.boxes.length == 1) host.showToast(getResources().getString(R.string.ops_add_hint), false);
            else focus(at(plan.start + (plan.active + direction + plan.boxes.length) % plan.boxes.length));
        } else focus(at(plan.nextPage(direction)));
    }

    private void swap() {
        if (plan == null || plan.boxes.length < 2 || plan.start + plan.boxes.length > desks.order().size()) return;
        Collections.swap(desks.order(), plan.start + plan.active, plan.start + (plan.active == 0 ? 1 : 0));
        relayout();
    }

    private void toggleZoom() {
        zoom = !zoom;
        relayout();
    }

    private TilePlan calculate(int w, int h, TerminalSession focused) {
        if (!enabled || focused == null || w < 1 || h < 1) return null;
        int index = desks.order().indexOf(focused.mHandle);
        if (index < 0) return null;
        top = h >= dp(132) && w >= dp(184) ? dp(46) : 0;
        inset = w < dp(96) || h - top < dp(88) ? 0 : dp(8);
        caption = inset == 0 ? 0 : dp(31);
        TerminalRenderer r = editor.mRenderer;
        int minW = Math.max(dp(106), (int) Math.ceil(12 * r.getFontWidth()) + 2 * inset);
        int minH = Math.max(dp(86), caption + inset + 5 * r.getFontLineSpacing());
        return TilePlan.make(w, h - top, desks.order().size(), index, mode, zoom, dp(style.gap),
            minW, minH, split, fx, fy, size);
    }

    private static void measureView(View v, int w, int h) {
        v.measure(MeasureSpec.makeMeasureSpec(Math.max(0, w), MeasureSpec.EXACTLY),
            MeasureSpec.makeMeasureSpec(Math.max(0, h), MeasureSpec.EXACTLY));
    }

    @Override protected void onMeasure(int widthSpec, int heightSpec) {
        if (editor == null) {
            super.onMeasure(widthSpec, heightSpec);
            return;
        }
        int w = MeasureSpec.getSize(widthSpec), h = MeasureSpec.getSize(heightSpec);
        setMeasuredDimension(w, h);
        plan = calculate(w, h, editor.getCurrentSession());
        if (plan == null) {
            for (Pane p : panes) p.unbind();
            bar.setVisibility(GONE);
            editor.mRenderer.setPaneColors(0, 0, 0);
            measureView(editor, w, h);
            return;
        }
        editor.mRenderer.setPaneColors(style.ink, style.surface, style.accent);
        bar.setVisibility(top == 0 ? GONE : VISIBLE);
        bar.update(style,mode,desks,plan,zoom);
        measureView(bar, w, top);
        for (int i = 0; i < panes.length; i++) {
            if (i >= plan.boxes.length) { panes[i].unbind(); continue; }
            TilePlan.Box b = plan.boxes[i];
            panes[i].bind(at(plan.start + i), i == plan.active);
            measureView(panes[i], b.w, b.h);
            if (i == plan.active) measureView(editor, b.w - 2 * inset, b.h - caption - inset);
        }
    }

    @Override protected void onLayout(boolean changed, int l, int t, int r, int b) {
        if (editor == null) { super.onLayout(changed, l, t, r, b); return; }
        if (plan == null) {
            editor.layout(0, 0, r-l, b-t);
            return;
        }
        bar.layout(0, 0, getWidth(), top);
        for (int i = 0; i < plan.boxes.length; i++) {
            TilePlan.Box box = plan.boxes[i];
            panes[i].layout(box.x, top + box.y, box.right(), top + box.bottom());
            enter(panes[i]);
            if (i == plan.active) {
                enter(editor);
                editor.layout(box.x + inset, top + box.y + caption, box.right() - inset, top + box.bottom() - inset);
                editor.updateSize();
            } else panes[i].resizePreview();
        }
        arrive=false;
    }

    // Children are four pane frames, the editor and the command bar. The floating
    // preview must be above the editor when the underlying shell is focused.
    @Override protected int getChildDrawingOrder(int count, int position) {
        if (count == 6 && plan != null && plan.floating && plan.active == 0) {
            if (position == 1) return 4;
            if (position == 4) return 1;
        }
        return position;
    }

    @Override protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        if (editor == null || !enabled) return;
        TerminalBackdrop backdrop = editor.getTerminalBackdrop();
        if (backdrop.getCallback() == null) {
            backdrop.setBounds(0, 0, getWidth(), getHeight());
            backdrop.draw(canvas);
        }
    }

    @Override protected void dispatchDraw(Canvas canvas) {
        super.dispatchDraw(canvas);
        if (ghost != null) {
            guide.setStyle(Paint.Style.STROKE);
            guide.setStrokeWidth(dp(2));
            guide.setColor(style.accent);
            canvas.drawRoundRect(ghost.x, top + ghost.y, ghost.right(), top + ghost.bottom(),
                dp(style.radius), dp(style.radius), guide);
        }
    }

    /** Header gestures commit once on release to limit terminal reflow while dragging. */
    @SuppressLint("ClickableViewAccessibility")
    private final class Pane extends View {
        final int slot;
        final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        TerminalSession session;
        boolean active;
        String label, number;
        LinearGradient edge;
        int edgeW,edgeH,edgeColor;
        float downX, downY;
        int newX, newY, newSize, newSplit;
        boolean moving, sizing, sliding, resizing, header;

        Pane(Context c, int slot) {
            super(c);
            this.slot = slot;
            setVisibility(INVISIBLE);
            paint.setTextSize(11.5f*density);
            paint.setTypeface(Typeface.MONOSPACE);
            setOnClickListener(v -> { if (active) toggleZoom(); else focus(session); });
        }

        void unbind() {
            session = null;
            setVisibility(INVISIBLE);
        }

        void bind(TerminalSession s, boolean active) {
            this.session = s;
            this.active = active;
            setVisibility(VISIBLE);
            String name = s == null ? "" : s.mSessionName;
            int index = s == null ? 0 : host.getTermuxService().getIndexOfSession(s)+1;
            number = (index<10 ? "0" : "")+index;
            label = TextUtils.isEmpty(name) ? getResources().getString(R.string.ops_shell) :
                name.replace('\n',' ').replace('\r',' ');
            setContentDescription(number+" "+label);
            setSelected(active);
            invalidate();
        }

        void resizePreview() {
            if (session == null || session == editor.getCurrentSession() || !session.isRunning()) return;
            TerminalEmulator em = session.getEmulator();
            // Never start an uninitialized plugin command as a side effect of layout.
            if (em == null) return;
            TerminalRenderer renderer = editor.mRenderer;
            int cols = renderer.columnsForWidth(getWidth() - 2 * inset);
            int rows = renderer.rowsForHeight(getHeight() - caption - inset);
            if (em.mColumns != cols || em.mRows != rows) {
                session.updateSize(cols, rows, (int)renderer.getFontWidth(), renderer.getFontLineSpacing());
                invalidate();
            }
        }

        @Override protected void onDraw(Canvas c) {
            if (plan == null || slot >= plan.boxes.length) return;
            int w = getWidth(), h = getHeight(), radius = dp(style.radius);
            paint.setStyle(Paint.Style.FILL);
            paint.setColor(style.surface);
            if (!plan.floating || slot==0)
                paint.setAlpha((active ? style.activeOpacity : style.otherOpacity)*255/100);
            c.drawRoundRect(0,0,w,h,radius,radius,paint);
            if (w>=dp(10) && h>=dp(10)) drawFrame(c,w,h,radius);
            if (caption>0) drawTitle(c,w);
            if (active || session == null || session == editor.getCurrentSession() || session.getEmulator() == null) return;
            int saved = c.save();
            c.clipRect(inset, caption, w-inset, h-inset);
            c.translate(inset, caption);
            editor.mRenderer.renderPreview(session.getEmulator(), c);
            c.restoreToCount(saved);
        }

        private void drawFrame(Canvas c,int w,int h,int radius) {
            paint.setStyle(Paint.Style.STROKE);
            float border=density*(active ? .95f : .55f);
            if (active) {
                if (edge==null || w!=edgeW || h!=edgeH || edgeColor!=style.accent) {
                    edgeW=w; edgeH=h; edgeColor=style.accent;
                    edge=new LinearGradient(0f,0f,w,h,style.accent,style.edge(),Shader.TileMode.CLAMP);
                }
                paint.setColor(style.accent);
                paint.setShader(edge);
                paint.setAlpha(42);
                paint.setStrokeWidth(4.5f*density);
                c.drawRoundRect(border,border,w-border,h-border,radius,radius,paint);
                paint.setAlpha(255);
            } else {
                paint.setColor(style.ink);
                paint.setAlpha(68);
            }
            paint.setStrokeWidth(2*border);
            c.drawRoundRect(border,border,w-border,h-border,radius,radius,paint);
            paint.setShader(null);
            paint.setStyle(Paint.Style.FILL);
        }

        private void drawTitle(Canvas c,int w) {
            float y=caption*.5f+1*density,x=dp(11);
            paint.setColor(active ? style.accent : style.ink);
            paint.setAlpha(active ? 255 : 170);
            paint.setStrokeWidth(1.45f*density);
            paint.setStrokeCap(Paint.Cap.ROUND);
            c.drawLine(x,y-3.5f*density,x+3.5f*density,y,paint);
            c.drawLine(x,y+3.5f*density,x+3.5f*density,y,paint);
            c.drawLine(x+6*density,y+3.5f*density,x+10*density,y+3.5f*density,paint);
            boolean grip=plan.floating ? slot==1 : slot==0 && plan.boxes.length>1;
            int right=grip ? dp(47) : dp(29);
            int len=paint.breakText(label,true,Math.max(0,w-dp(31)-right),null);
            c.drawText(label,0,len,dp(29),y+4*density,paint);
            paint.setAlpha(active ? 213 : 140);
            c.drawText(number,w-right,y+4*density,paint);
            if (grip) {
                float cx=w-dp(16);
                for (int i=-1;i<=1;i++) c.drawCircle(cx+i*3.5f*density,y,1.05f*density,paint);
            }
        }

        @Override public boolean onTouchEvent(MotionEvent e) {
            if (plan == null || slot >= plan.boxes.length) return false;
            int dx = Math.round(e.getRawX() - downX), dy = Math.round(e.getRawY() - downY);
            switch (e.getActionMasked()) {
                case MotionEvent.ACTION_DOWN:
                    downX = e.getRawX();
                    downY = e.getRawY();
                    header = e.getY() <= caption;
                    moving = header && plan.floating && slot == 1;
                    sizing = moving && e.getX() > getWidth() - dp(40);
                    resizing = header && !plan.floating && slot == 0 && plan.boxes.length > 1 && e.getX() > getWidth() - dp(40);
                    sliding = false;
                    return true;
                case MotionEvent.ACTION_MOVE:
                    if (!sliding && Math.max(Math.abs(dx),Math.abs(dy)) < dp(6)) return true;
                    sliding = true;
                    if (moving || resizing) {
                        getParent().requestDisallowInterceptTouchEvent(true);
                        preview(dx,dy);
                    }
                    return true;
                case MotionEvent.ACTION_UP:
                    if (!sliding) performClick();
                    else if (ghost != null && (moving || resizing)) {
                        fx = newX; fy = newY; size = newSize; split = newSplit;
                        prefs.edit().putInt("fx",fx).putInt("fy",fy).putInt("size",size).putInt("split",split).apply();
                        relayout();
                    } else if (header && !moving && !resizing && Math.abs(dx) > dp(42) && Math.abs(dx) > Math.abs(dy))
                        next(dx < 0 ? 1 : -1);
                    clearGuide();
                    return true;
                case MotionEvent.ACTION_CANCEL:
                    clearGuide();
                    return true;
                default: return true;
            }
        }

        private void clearGuide() {
            ghost = null;
            OpsWorkspace.this.invalidate();
        }

        private void preview(int dx, int dy) {
            TilePlan.Box b = plan.boxes[slot], area = plan.boxes[0];
            newX = fx; newY = fy; newSize = size; newSplit = split;
            if (moving && sizing) {
                int change = Math.abs(dx) >= Math.abs(dy) ? dx * 100 / area.w : dy * 100 / area.h;
                newSize = TilePlan.clamp(size + change,35,85);
            } else if (moving) {
                int a = Math.max(1,area.w-b.w), d = Math.max(1,area.h-b.h);
                newX = TilePlan.clamp(fx + 100*dx/a,0,100);
                newY = TilePlan.clamp(fy + 100*dy/d,0,100);
            } else {
                int length = plan.columns ? OpsWorkspace.this.getWidth() : OpsWorkspace.this.getHeight()-top;
                newSplit = TilePlan.clamp(split+100*(plan.columns ? dx : dy)/Math.max(1,length),25,75);
            }
            TerminalRenderer r = editor.mRenderer;
            TilePlan next = TilePlan.make(OpsWorkspace.this.getWidth(), OpsWorkspace.this.getHeight()-top,
                plan.boxes.length, 0, mode, false, dp(style.gap),
                Math.max(dp(106), (int)Math.ceil(12*r.getFontWidth())+2*inset),
                Math.max(dp(86), caption+inset+5*r.getFontLineSpacing()), newSplit,newX,newY,newSize);
            if (slot < next.boxes.length) ghost = next.boxes[slot];
            OpsWorkspace.this.invalidate();
        }
    }
}
