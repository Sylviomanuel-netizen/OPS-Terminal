package com.termux.app.tiles;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Typeface;
import android.view.View;
import android.widget.FrameLayout;

import com.termux.R;

/** Three floating modules. Every glyph has a separate, full-height Android touch target. */
final class HyprBar extends FrameLayout {
    static final int STYLE=0, FIRST=1, LAYOUT=4, ADD=5, SWAP=6, ZOOM=7;
    private final float u;
    private final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Typeface face = Typeface.create("sans-serif-medium", Typeface.NORMAL);
    private final Chip[] buttons = new Chip[8];
    private final int[] bounds = new int[9];
    private final String[] names;
    private TileStyle theme = TileStyle.PRESETS[TileStyle.AURORA];
    private final int[] counts = new int[Desks.COUNT];
    private int mode, active, occupied, pages, page;
    private boolean zoom;
    private boolean hasSnapshot, canSwap;
    private android.graphics.LinearGradient rim;
    private int rimWidth;
    private String sessions = "";

    HyprBar(Context context, OnClickListener listener, OnLongClickListener hold) {
        super(context, null);
        u = getResources().getDisplayMetrics().density;
        names = getResources().getStringArray(R.array.ops_layouts);
        setWillNotDraw(false);
        setLayoutDirection(LAYOUT_DIRECTION_LTR);
        for (int i=0; i<buttons.length; ++i) {
            Chip chip = buttons[i] = new Chip(context, i);
            chip.setOnClickListener(listener);
            if (i>=FIRST && i<=LAYOUT) chip.setOnLongClickListener(hold);
            chip.setFocusable(true);
            addView(chip);
        }
        label(STYLE, R.string.ops_tiles);
        label(ADD, R.string.ops_new_session);
        label(SWAP, R.string.ops_swap);
    }

    private void label(int index, int res) {
        buttons[index].setContentDescription(getResources().getString(res));
    }

    boolean update(TileStyle style, int mode, Desks desks, TilePlan plan, boolean zoom) {
        int nextOccupied = desks.mask();
        boolean nextCanSwap = plan.boxes.length > 1;
        boolean countsMatch = true;
        for (int i=0; i<Desks.COUNT; i++)
            if (counts[i] != desks.groups.get(i).size()) countsMatch = false;
        if (hasSnapshot && theme==style && this.mode==mode && active==desks.current &&
            occupied==nextOccupied && this.zoom==zoom && page==plan.page &&
            pages==plan.pages && canSwap==nextCanSwap && countsMatch) return false;
        hasSnapshot = true;
        canSwap = nextCanSwap;
        if (theme!=style) rim=null;
        theme=style;
        this.mode=mode;
        active=desks.current;
        occupied=nextOccupied;
        this.zoom=zoom;
        page=plan.page;
        pages=plan.pages;
        for (int i=0;i<Desks.COUNT;i++) {
            counts[i]=desks.groups.get(i).size();
            int key=(occupied & (1<<i))==0 ? R.string.ops_desk_empty : R.string.ops_desk_switch;
            buttons[FIRST+i].setContentDescription(getResources().getString(key,i+1)+" · "+counts[i]);
            buttons[FIRST+i].setSelected(active==i);
        }
        String next = Integer.toString(counts[active]);
        sessions = next + (counts[active]==1 ? " shell" : " shells");
        buttons[LAYOUT].setContentDescription(getResources().getString(R.string.ops_layout)+" · "+names[mode]);
        buttons[SWAP].setEnabled(canSwap);
        label(ZOOM,zoom ? R.string.ops_restore : R.string.ops_zoom);
        for (Chip button:buttons) button.invalidate();
        invalidate();
        return true;
    }

    @Override protected void onMeasure(int widthSpec, int heightSpec) {
        int w=MeasureSpec.getSize(widthSpec), h=MeasureSpec.getSize(heightSpec);
        setMeasuredDimension(w,h);
        int margin=Math.min(Math.round(8*u),w/36);
        int step=Math.max(0,Math.min(Math.round(46*u),(w-2*margin-Math.min(Math.round(86*u),w/4))/7));
        for (int i=0;i<=4;i++) bounds[i]=margin+step*i;
        for (int i=5;i<=8;i++) bounds[i]=w-margin-step*(8-i);
        for(int i=0;i<buttons.length;++i)
            buttons[i].measure(MeasureSpec.makeMeasureSpec(bounds[i+1]-bounds[i],MeasureSpec.EXACTLY),
                MeasureSpec.makeMeasureSpec(h,MeasureSpec.EXACTLY));
    }

    @Override protected void onLayout(boolean changed,int left,int top,int right,int bottom) {
        for(int i=0;i<buttons.length;++i) buttons[i].layout(bounds[i],0,bounds[i+1],bottom-top);
    }

    @Override protected void onDraw(Canvas c) {
        if (getWidth()<=0) return;
        if (rim==null || rimWidth!=getWidth()) {
            rimWidth=getWidth();
            rim=new android.graphics.LinearGradient(0,0,rimWidth,0,theme.accent,theme.edge(),
                android.graphics.Shader.TileMode.CLAMP);
        }
        float y=getHeight()/2f+2*u;
        capsule(c,bounds[0],bounds[4]-2*u,y);
        float mx=(bounds[4]+bounds[5])/2f;
        float half=Math.min(68*u,(bounds[5]-bounds[4])/2f-3*u);
        capsule(c,mx-half,mx+half,y);
        capsule(c,bounds[5]+2*u,bounds[8],y);
        p.setColor(theme.ink);
        p.setAlpha(48);
        p.setStrokeWidth(u*.7f);
        c.drawLine(bounds[1],y-7*u,bounds[1],y+7*u,p);
    }

    private void capsule(Canvas c,float left,float right,float y) {
        if (right<=left) return;
        float r=16*u;
        p.setStyle(Paint.Style.FILL);
        p.setColor(theme.surface);
        p.setAlpha(218);
        c.drawRoundRect(left,y-r,right,y+r,r,r,p);
        // A quiet top reflection adds depth while retaining the selected theme.
        p.setColor(theme.ink);
        p.setAlpha(32);
        c.drawRoundRect(left+u,y-r+u,right-u,y-1*u,r-u,r-u,p);
        p.setStyle(Paint.Style.STROKE);
        p.setStrokeWidth(.65f*u);
        p.setColor(theme.edge());
        p.setShader(rim);
        p.setAlpha(130);
        c.drawRoundRect(left,y-r,right,y+r,r,r,p);
        p.setShader(null);
        p.setStyle(Paint.Style.FILL);
    }

    final class Chip extends View {
        final int kind;
        private final String number;

        Chip(Context context, int kind) {
            super(context);
            this.kind=kind;
            number=Integer.toString(kind);
        }

        @Override protected void onDraw(Canvas c) {
            if(getWidth()<1 || getHeight()<1) return;
            int save=c.save();
            c.translate(getWidth()*.5f,getHeight()*.5f+2*u);
            float scale=Math.min(u,getWidth()/28f);
            c.scale(scale,scale);
            p.setStyle(Paint.Style.FILL);
            if(isPressed() || isFocused()) {
                p.setColor(theme.ink);
                p.setAlpha(54);
                c.drawCircle(0,0,14,p);
            }
            p.setColor(theme.ink);
            p.setTypeface(face);
            p.setTextAlign(Paint.Align.CENTER);
            p.setStrokeCap(Paint.Cap.ROUND);
            if(kind>=FIRST && kind<LAYOUT) {
                int slot=kind-FIRST;
                if(active==slot) {
                    p.setColor(theme.accent);
                    float r=Math.min(11,theme.radius+3);
                    c.drawRoundRect(-13,-11,13,11,r,r,p);
                    p.setColor(theme.surface);
                } else if ((occupied & (1<<slot))==0) p.setAlpha(126);
                p.setTextSize(12.5f);
                c.drawText(number,0,counts[slot]>0 ? 2.6f : 4.3f,p);
                if(counts[slot]>0) {
                    p.setColor(active==slot ? theme.surface : theme.accent);
                    int dots=Math.min(3,counts[slot]);
                    for(int i=0;i<dots;i++) c.drawCircle((i-(dots-1)*.5f)*4,7,1.15f,p);
                }
            } else if (kind==LAYOUT) {
                p.setTextSize(11.5f);
                String text=names[mode];
                if (getWidth()/scale>=140 && pages==1) {
                    String detail=text+" · "+sessions;
                    if (p.measureText(detail)<104) text=detail;
                }
                float width=p.measureText(text);
                boolean fits=width+32<getWidth()/scale;
                if (fits) c.drawText(text,10,4,p);
                c.translate(fits ? -width/2f-4 : 0,0);
                p.setColor(theme.accent);
                p.setStyle(Paint.Style.STROKE);
                p.setStrokeWidth(1.35f);
                c.drawRoundRect(-6.5f,-6,6.5f,6,1.6f,1.6f,p);
                if (mode==TilePlan.FLOAT) {
                    p.setStyle(Paint.Style.FILL);
                    c.drawRoundRect(-1,-3.5f,4.5f,1.5f,1,1,p);
                } else if(mode==TilePlan.STACK) line(c,-6,0,6,0);
                else {
                    line(c,0,-5.5f,0,5.5f);
                    if(mode==TilePlan.MASTER || mode==TilePlan.DWINDLE) line(c,0,0,6,0);
                    if(mode==TilePlan.DWINDLE) line(c,3,0,3,5.5f);
                }
            } else {
                p.setStyle(Paint.Style.STROKE);
                p.setStrokeWidth(1.7f);
                switch(kind) {
                    case STYLE:
                        p.setColor(theme.accent);
                        p.setStrokeWidth(2.35f);
                        line(c,-8,6,0,-8); line(c,0,-8,8,6);
                        line(c,-8,6,-3,3); line(c,8,6,3,3);
                        p.setColor(theme.edge());
                        line(c,-2,6,0,2);line(c,0,2,2,6);
                        break;
                    case ADD:
                        p.setColor(theme.accent);
                        line(c,-6,0,6,0);line(c,0,-6,0,6);
                        break;
                    case SWAP:
                        if (!isEnabled()) p.setAlpha(72);
                        line(c,-6,-3,6,-3);line(c,3,-6,6,-3);
                        line(c,6,3,-6,3);line(c,-3,6,-6,3);
                        break;
                    case ZOOM:
                        if(zoom) p.setColor(theme.accent);
                        for(int x=-1;x<=1;x+=2) for(int y=-1;y<=1;y+=2) {
                            int outer=zoom ? 3 : 6,inner=9-outer;
                            line(c,outer*x,inner*y,outer*x,outer*y);
                            line(c,inner*x,outer*y,outer*x,outer*y);
                        }
                        break;
                    default: break;
                }
            }
            p.setStyle(Paint.Style.FILL);
            if(kind==LAYOUT && pages>1) {
                for(int i=0;i<pages;i++) {
                    p.setColor(theme.ink);
                    p.setAlpha(i==page ? 255 : 90);
                    c.drawCircle((i-(pages-1)/2f)*3.6f+(fitsOffset()),10,1,p);
                }
            }
            c.restoreToCount(save);
        }

        private float fitsOffset() {
            float width=p.measureText(names[mode]);
            return width+32<getWidth()/Math.min(u,getWidth()/28f) ? width/2f+4 : 0;
        }

        private void line(Canvas c,float x,float y,float x2,float y2) {
            c.drawLine(x,y,x2,y2,p);
        }
    }
}
