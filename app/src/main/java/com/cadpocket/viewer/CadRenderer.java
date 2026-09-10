package com.cadpocket.viewer;

import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;

public final class CadRenderer {
    public static final class Viewport {
        final float width,height,padding,zoom,panX,panY;
        public Viewport(float width,float height,float padding,float zoom,float panX,float panY){this.width=width;this.height=height;this.padding=padding;this.zoom=zoom;this.panX=panX;this.panY=panY;}
    }
    private final Paint paint=new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Path path=new Path();

    public void draw(Canvas canvas,CadDocument doc,Viewport vp,boolean print){
        CadDocument.Bounds viewBounds=doc.visualBounds();
        if(!viewBounds.isValid())return;
        double fit=Math.min((vp.width-2*vp.padding)/viewBounds.width(),(vp.height-2*vp.padding)/viewBounds.height());
        double scale=Math.max(0.00001,fit*vp.zoom);
        double ox=vp.width/2.0+vp.panX-viewBounds.centerX()*scale;
        double oy=vp.height/2.0+vp.panY+viewBounds.centerY()*scale;
        paint.setStyle(Paint.Style.STROKE); paint.setStrokeCap(Paint.Cap.ROUND); paint.setStrokeJoin(Paint.Join.ROUND);
        paint.setStrokeWidth(print?0.8f:Math.max(1f,1.25f/vp.zoom));
        for(CadDocument.Entity e:doc.entities){
            paint.setColor(print?Color.BLACK:aciColor(colorOf(e)));
            if(e instanceof CadDocument.Line v) canvas.drawLine(sx(v.x1,scale,ox),sy(v.y1,scale,oy),sx(v.x2,scale,ox),sy(v.y2,scale,oy),paint);
            else if(e instanceof CadDocument.Polyline v) drawPolyline(canvas,v,scale,ox,oy);
            else if(e instanceof CadDocument.Circle v) canvas.drawCircle(sx(v.cx,scale,ox),sy(v.cy,scale,oy),(float)(v.r*scale),paint);
            else if(e instanceof CadDocument.Arc v) drawArc(canvas,v,scale,ox,oy);
            else if(e instanceof CadDocument.Point v){float x=sx(v.x,scale,ox),y=sy(v.y,scale,oy),r=print?1.5f:4f;canvas.drawLine(x-r,y,x+r,y,paint);canvas.drawLine(x,y-r,x,y+r,paint);}
            else if(e instanceof CadDocument.Text v) drawText(canvas,v,scale,ox,oy,print);
            else if(e instanceof CadDocument.Solid v) drawSolid(canvas,v,scale,ox,oy);
            else if(e instanceof CadDocument.Hatch v) drawHatch(canvas,v,scale,ox,oy,print);
        }
    }
    private void drawPolyline(Canvas c,CadDocument.Polyline v,double s,double ox,double oy){path.reset();path.moveTo(sx(v.xy[0],s,ox),sy(v.xy[1],s,oy));for(int i=2;i+1<v.xy.length;i+=2)path.lineTo(sx(v.xy[i],s,ox),sy(v.xy[i+1],s,oy));if(v.closed)path.close();c.drawPath(path,paint);}
    private void drawArc(Canvas c,CadDocument.Arc v,double s,double ox,double oy){
        path.reset();double sweep=v.endDeg-v.startDeg;if(sweep<=0)sweep+=360;int steps=Math.max(8,(int)Math.ceil(sweep/6));
        for(int i=0;i<=steps;i++){double a=Math.toRadians(v.startDeg+sweep*i/steps),x=v.cx+v.r*Math.cos(a),y=v.cy+v.r*Math.sin(a);if(i==0)path.moveTo(sx(x,s,ox),sy(y,s,oy));else path.lineTo(sx(x,s,ox),sy(y,s,oy));}c.drawPath(path,paint);
    }
    private void drawText(Canvas c,CadDocument.Text v,double s,double ox,double oy,boolean print){paint.setStyle(Paint.Style.FILL);paint.setTextSize((float)Math.max(print?5:7,v.height*s));c.save();c.rotate((float)-v.rotation,sx(v.x,s,ox),sy(v.y,s,oy));c.drawText(v.value,sx(v.x,s,ox),sy(v.y,s,oy),paint);c.restore();paint.setStyle(Paint.Style.STROKE);}
    private void drawSolid(Canvas c,CadDocument.Solid v,double s,double ox,double oy){path.reset();path.moveTo(sx(v.xy[0],s,ox),sy(v.xy[1],s,oy));for(int i=2;i+1<v.xy.length;i+=2)path.lineTo(sx(v.xy[i],s,ox),sy(v.xy[i+1],s,oy));path.close();paint.setStyle(Paint.Style.FILL);c.drawPath(path,paint);paint.setStyle(Paint.Style.STROKE);}
    private void drawHatch(Canvas c,CadDocument.Hatch v,double s,double ox,double oy,boolean print){
        path.reset();path.setFillType(Path.FillType.EVEN_ODD);
        for(double[] loop:v.loops){path.moveTo(sx(loop[0],s,ox),sy(loop[1],s,oy));for(int i=2;i+1<loop.length;i+=2)path.lineTo(sx(loop[i],s,ox),sy(loop[i+1],s,oy));path.close();}
        RectF r=new RectF();path.computeBounds(r,true);if(r.isEmpty())return;c.save();c.clipPath(path);float gap=print?4f:7f;
        for(float k=-r.height();k<=r.width();k+=gap)c.drawLine(r.left+k,r.bottom,r.left+k+r.height(),r.top,paint);
        if("ANSI37".equalsIgnoreCase(v.pattern))for(float k=0;k<=r.width()+r.height();k+=gap)c.drawLine(r.left+k,r.top,r.left+k-r.height(),r.bottom,paint);
        c.restore();
    }
    private int colorOf(CadDocument.Entity e){if(e instanceof CadDocument.Line v)return v.color;if(e instanceof CadDocument.Polyline v)return v.color;if(e instanceof CadDocument.Circle v)return v.color;if(e instanceof CadDocument.Arc v)return v.color;if(e instanceof CadDocument.Point v)return v.color;if(e instanceof CadDocument.Text v)return v.color;if(e instanceof CadDocument.Solid v)return v.color;if(e instanceof CadDocument.Hatch v)return v.color;return 7;}
    private int aciColor(int i){return switch(Math.abs(i)){case 1->Color.rgb(255,90,90);case 2->Color.rgb(250,211,82);case 3->Color.rgb(77,218,138);case 4->Color.rgb(65,211,220);case 5->Color.rgb(94,137,255);case 6->Color.rgb(225,105,255);default->Color.rgb(220,231,239);};}
    private float sx(double x,double s,double o){return(float)(x*s+o);} private float sy(double y,double s,double o){return(float)(-y*s+o);}
}
