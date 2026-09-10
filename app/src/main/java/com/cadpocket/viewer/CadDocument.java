package com.cadpocket.viewer;

import java.util.ArrayList;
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

    public final List<Entity> entities = new ArrayList<>();
    public final Bounds bounds = new Bounds();
    public void add(Entity entity){ entities.add(entity); entity.includeIn(bounds); }
}
