package com.cadpocket.viewer;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

public final class DxfParser {
    private static final class Pair {
        final int code; final String value;
        Pair(int code, String value) { this.code=code; this.value=value; }
    }

    public CadDocument parse(InputStream input) throws IOException {
        List<Pair> pairs = readPairs(input);
        CadDocument doc = new CadDocument();
        boolean inEntities = false;
        for (int i=0; i<pairs.size();) {
            Pair p = pairs.get(i);
            if (p.code == 0 && "SECTION".equals(p.value) && i+1<pairs.size() && pairs.get(i+1).code==2) {
                inEntities = "ENTITIES".equals(pairs.get(i+1).value); i += 2; continue;
            }
            if (p.code == 0 && "ENDSEC".equals(p.value)) { inEntities=false; i++; continue; }
            if (!inEntities || p.code != 0) { i++; continue; }
            String type=p.value; int end=i+1;
            while(end<pairs.size() && pairs.get(end).code!=0) end++;
            parseEntity(type, pairs.subList(i+1,end), doc);
            i=end;
        }
        if (doc.entities.isEmpty()) throw new IOException("没有找到受支持的二维图元。请确认文件是 ASCII DXF。 ");
        return doc;
    }

    private List<Pair> readPairs(InputStream input) throws IOException {
        List<Pair> out=new ArrayList<>();
        try(BufferedReader r=new BufferedReader(new InputStreamReader(input, StandardCharsets.UTF_8),64*1024)) {
            String code,value; int line=0;
            while((code=r.readLine())!=null){ line++; value=r.readLine(); if(value==null)break; line++;
                try { out.add(new Pair(Integer.parseInt(code.trim()), value.trim())); }
                catch(NumberFormatException e){ throw new IOException("DXF 第 "+(line-1)+" 行组码无效"); }
            }
        }
        return out;
    }

    private void parseEntity(String type,List<Pair> p,CadDocument d){
        int c=color(p); double x=dbl(p,10,0), y=dbl(p,20,0);
        switch(type){
            case "LINE" -> d.add(new CadDocument.Line(x,y,dbl(p,11,0),dbl(p,21,0),c));
            case "CIRCLE" -> d.add(new CadDocument.Circle(x,y,dbl(p,40,0),c));
            case "ARC" -> d.add(new CadDocument.Arc(x,y,dbl(p,40,0),dbl(p,50,0),dbl(p,51,0),c));
            case "POINT" -> d.add(new CadDocument.Point(x,y,c));
            case "TEXT", "MTEXT" -> d.add(new CadDocument.Text(x,y,dbl(p,40,2.5),dbl(p,50,0),cleanText(str(p,type.equals("MTEXT")?1:1,"")),c));
            case "LWPOLYLINE" -> {
                List<Double> coords=new ArrayList<>(); Double lastX=null;
                for(Pair q:p){if(q.code==10)lastX=parse(q.value,0);else if(q.code==20&&lastX!=null){coords.add(lastX);coords.add(parse(q.value,0));lastX=null;}}
                if(coords.size()>=4){double[] a=new double[coords.size()];for(int i=0;i<a.length;i++)a[i]=coords.get(i);d.add(new CadDocument.Polyline(a,(((int)dbl(p,70,0))&1)!=0,c));}
            }
        }
    }
    private String cleanText(String s){return s.replace("\\P"," ").replaceAll("\\\\[A-Za-z][^;]*;","");}
    private int color(List<Pair> p){return (int)dbl(p,62,7);}
    private double dbl(List<Pair> p,int code,double fallback){for(Pair q:p)if(q.code==code)return parse(q.value,fallback);return fallback;}
    private String str(List<Pair> p,int code,String fallback){StringBuilder b=new StringBuilder();for(Pair q:p)if(q.code==code||q.code==3)b.append(q.value);return b.length()==0?fallback:b.toString();}
    private double parse(String value,double fallback){try{return Double.parseDouble(value);}catch(Exception e){return fallback;}}
}
