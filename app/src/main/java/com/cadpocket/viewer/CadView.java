package com.cadpocket.viewer;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.view.GestureDetector;
import android.view.MotionEvent;
import android.view.ScaleGestureDetector;
import android.view.View;

public final class CadView extends View {
    private CadDocument document; private float zoom=1,panX=0,panY=0;
    private boolean fitWhenSized;
    private final CadRenderer renderer=new CadRenderer();
    private final ScaleGestureDetector scaler; private final GestureDetector gestures;
    private final Paint grid=new Paint();
    public CadView(Context context){super(context);setBackgroundColor(Color.rgb(7,17,29));
        scaler=new ScaleGestureDetector(context,new ScaleGestureDetector.SimpleOnScaleGestureListener(){@Override public boolean onScale(ScaleGestureDetector d){zoom=Math.max(.2f,Math.min(30f,zoom*d.getScaleFactor()));invalidate();return true;}});
        gestures=new GestureDetector(context,new GestureDetector.SimpleOnGestureListener(){@Override public boolean onDown(MotionEvent e){return true;}@Override public boolean onScroll(MotionEvent e1,MotionEvent e2,float dx,float dy){panX-=dx;panY-=dy;invalidate();return true;}@Override public boolean onDoubleTap(MotionEvent e){fit();return true;}});
    }
    public void setDocument(CadDocument d){document=d;fitWhenSized=true;post(this::fit);}
    public void fit(){zoom=1;panX=panY=0;fitWhenSized=false;invalidate();}
    @Override protected void onSizeChanged(int w,int h,int oldw,int oldh){super.onSizeChanged(w,h,oldw,oldh);if(document!=null&&(fitWhenSized||w!=oldw||h!=oldh))fit();}
    @Override protected void onDraw(Canvas c){super.onDraw(c);drawGrid(c);if(document!=null)renderer.draw(c,document,new CadRenderer.Viewport(getWidth(),getHeight(),32,zoom,panX,panY),false);}
    private void drawGrid(Canvas c){grid.setColor(Color.rgb(15,35,51));grid.setStrokeWidth(1);int gap=48;for(int x=0;x<getWidth();x+=gap)c.drawLine(x,0,x,getHeight(),grid);for(int y=0;y<getHeight();y+=gap)c.drawLine(0,y,getWidth(),y,grid);}
    @Override public boolean onTouchEvent(MotionEvent e){scaler.onTouchEvent(e);gestures.onTouchEvent(e);return true;}
}
