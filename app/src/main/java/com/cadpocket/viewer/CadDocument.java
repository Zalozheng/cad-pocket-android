package com.cadpocket.viewer;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public final class CadDocument {
    public interface Entity { void includeIn(Bounds bounds); }

    public static final class Bounds {
        public double minX = Double.POSITIVE_INFINITY, minY = Double.POSITIVE_INFINITY;
        public double maxX = Double.NEGATIVE_INFINITY, maxY = Double.NEGATIVE_INFINITY;
        public void include(double x, double y) {
            if (!Double.isFinite(x) || !Double.isFinite(y)) return;
            minX = Math.min(minX, x); minY = Math.min(minY, y);
            maxX = Math.max(maxX, x); maxY = Math.max(maxY, y);
        }
        public boolean isValid() { return minX <= maxX && minY <= maxY; }
        public double width() { return Math.max(0.001, maxX - minX); }
        public double height() { return Math.max(0.001, maxY - minY); }
        public double centerX() { return (minX + maxX) / 2.0; }
        public double centerY() { return (minY + maxY) / 2.0; }
    }

    public static final class Line implements Entity {
        public final double x1, y1, x2, y2; public final int color;
        public Line(double x1, double y1, double x2, double y2, int color) { this.x1=x1;this.y1=y1;this.x2=x2;this.y2=y2;this.color=color; }
        public void includeIn(Bounds b) { b.include(x1,y1);b.include(x2,y2); }
    }
    public static final class Polyline implements Entity {
        public final double[] xy; public final boolean closed; public final int color;
        public Polyline(double[] xy, boolean closed, int color) { this.xy=xy;this.closed=closed;this.color=color; }
        public void includeIn(Bounds b) { for(int i=0;i+1<xy.length;i+=2)b.include(xy[i],xy[i+1]); }
    }
    public static final class Circle implements Entity {
        public final double cx,cy,r; public final int color;
        public Circle(double cx,double cy,double r,int color){this.cx=cx;this.cy=cy;this.r=Math.abs(r);this.color=color;}
        public void includeIn(Bounds b){b.include(cx-r,cy-r);b.include(cx+r,cy+r);}
    }
    public static final class Arc implements Entity {
        public final double cx,cy,r,startDeg,endDeg; public final int color;
        public Arc(double cx,double cy,double r,double startDeg,double endDeg,int color){this.cx=cx;this.cy=cy;this.r=Math.abs(r);this.startDeg=startDeg;this.endDeg=endDeg;this.color=color;}
        public void includeIn(Bounds b){
            includeAngle(b,startDeg); includeAngle(b,endDeg);
            for(int a=0;a<360;a+=90) if(containsAngle(a)) includeAngle(b,a);
        }
        private boolean containsAngle(double a){ double s=norm(startDeg), e=norm(endDeg), n=norm(a); if(e<s)e+=360;if(n<s)n+=360;return n>=s&&n<=e; }
        private double norm(double a){a%=360;return a<0?a+360:a;}
        private void includeAngle(Bounds b,double a){double rads=Math.toRadians(a);b.include(cx+r*Math.cos(rads),cy+r*Math.sin(rads));}
    }
    public static final class Point implements Entity {
        public final double x,y; public final int color;
        public Point(double x,double y,int color){this.x=x;this.y=y;this.color=color;}
        public void includeIn(Bounds b){b.include(x,y);}
    }
    public static final class Text implements Entity {
        public final double x,y,height,rotation; public final String value; public final int color;
        public Text(double x,double y,double height,double rotation,String value,int color){this.x=x;this.y=y;this.height=Math.max(0.1,height);this.rotation=rotation;this.value=value;this.color=color;}
        public void includeIn(Bounds b){b.include(x,y);b.include(x+height*Math.max(1,value.length())*.65,y+height);}
    }
    public static final class Solid implements Entity {
        public final double[] xy; public final int color;
        public Solid(double[] xy,int color){this.xy=xy;this.color=color;}
        public void includeIn(Bounds b){for(int i=0;i+1<xy.length;i+=2)b.include(xy[i],xy[i+1]);}
    }
    public static final class Hatch implements Entity {
        public final List<double[]> loops; public final String pattern; public final double angle; public final int color;
        public Hatch(List<double[]> loops,String pattern,double angle,int color){this.loops=loops;this.pattern=pattern;this.angle=angle;this.color=color;}
        public void includeIn(Bounds b){for(double[] loop:loops)for(int i=0;i+1<loop.length;i+=2)b.include(loop[i],loop[i+1]);}
    }

    public final List<Entity> entities = new ArrayList<>();
    public final Bounds bounds = new Bounds();
    private Bounds visualBounds;

    public void add(Entity entity){
        entities.add(entity);
        entity.includeIn(bounds);
        visualBounds=null;
    }

    /**
     * Returns a display-oriented extent.  Real-world drawings sometimes contain
     * a couple of tiny construction objects thousands of units away from the
     * useful geometry.  Including those objects in Zoom Extents makes the actual
     * drawing look blank, so reject only statistically isolated entity centres.
     * The entities are not deleted and remain available when the user pans/zooms.
     */
    public Bounds visualBounds(){
        if(visualBounds!=null)return visualBounds;
        if(entities.size()<8)return visualBounds=bounds;

        List<Double> xs=new ArrayList<>(entities.size());
        List<Double> ys=new ArrayList<>(entities.size());
        List<Bounds> entityBounds=new ArrayList<>(entities.size());
        Bounds hatchBounds=new Bounds();int hatchCount=0;
        for(Entity entity:entities){
            Bounds b=new Bounds();
            entity.includeIn(b);
            if(!b.isValid())continue;
            entityBounds.add(b);
            xs.add(b.centerX());
            ys.add(b.centerY());
            if(entity instanceof Hatch){
                hatchBounds.include(b.minX,b.minY);hatchBounds.include(b.maxX,b.maxY);hatchCount++;
            }
        }
        if(entityBounds.size()<8)return visualBounds=bounds;

        // Section hatches are an excellent signal for the useful mechanical
        // views.  Focus on their neighbourhood so a paper border or unrelated
        // model parked elsewhere does not shrink the annotated views.
        if(hatchCount>=2&&hatchBounds.isValid()){
            double px=Math.max(12,hatchBounds.width()*.28);
            double py=Math.max(12,hatchBounds.height()*.28);
            double left=hatchBounds.minX-px,right=hatchBounds.maxX+px;
            double bottom=hatchBounds.minY-py,top=hatchBounds.maxY+py;
            Bounds focused=new Bounds();int kept=0;
            for(Bounds b:entityBounds){
                if(b.maxX>=left&&b.minX<=right&&b.maxY>=bottom&&b.minY<=top){
                    focused.include(b.minX,b.minY);focused.include(b.maxX,b.maxY);kept++;
                }
            }
            if(focused.isValid()&&kept>=hatchCount)return visualBounds=focused;
        }

        Collections.sort(xs);Collections.sort(ys);
        double x1=percentile(xs,.25),x3=percentile(xs,.75);
        double y1=percentile(ys,.25),y3=percentile(ys,.75);
        double xi=Math.max(.001,x3-x1),yi=Math.max(.001,y3-y1);
        double minX=x1-4*xi,maxX=x3+4*xi,minY=y1-4*yi,maxY=y3+4*yi;

        Bounds candidate=new Bounds();int kept=0;
        for(Bounds b:entityBounds){
            double x=b.centerX(),y=b.centerY();
            if(x>=minX&&x<=maxX&&y>=minY&&y<=maxY){
                candidate.include(b.minX,b.minY);candidate.include(b.maxX,b.maxY);kept++;
            }
        }
        // A conservative fallback prevents unusual, deliberately sparse drawings
        // from being cropped by the heuristic.
        visualBounds=candidate.isValid()&&kept>=entityBounds.size()*.75?candidate:bounds;
        return visualBounds;
    }

    private static double percentile(List<Double> values,double p){
        double pos=(values.size()-1)*p;int lo=(int)Math.floor(pos),hi=(int)Math.ceil(pos);
        if(lo==hi)return values.get(lo);
        double f=pos-lo;return values.get(lo)*(1-f)+values.get(hi)*f;
    }
}
