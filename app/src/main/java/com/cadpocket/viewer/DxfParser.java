package com.cadpocket.viewer;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public final class DxfParser {
    private static final class Pair {
        final int code; final String value;
        Pair(int code, String value) { this.code=code; this.value=value; }
    }

    public CadDocument parse(InputStream input) throws IOException {
        List<Pair> pairs = readPairs(input);
        CadDocument doc = new CadDocument();
        Map<String,CadDocument> blocks=new HashMap<>();
        String section="",blockName=null; CadDocument block=null;
        for (int i=0; i<pairs.size();) {
            Pair p = pairs.get(i);
            if (p.code == 0 && "SECTION".equals(p.value) && i+1<pairs.size() && pairs.get(i+1).code==2) {
                section=pairs.get(i+1).value; i += 2; continue;
            }
            if (p.code == 0 && "ENDSEC".equals(p.value)) { section="";blockName=null;block=null;i++;continue; }
            if (p.code != 0) { i++; continue; }
            String type=p.value; int end=i+1;
            while(end<pairs.size() && pairs.get(end).code!=0) end++;
            List<Pair> body=pairs.subList(i+1,end);
            if("BLOCKS".equals(section)){
                if("BLOCK".equals(type)){blockName=str(body,2,"");block=new CadDocument();if(!blockName.isEmpty())blocks.put(blockName,block);}
                else if("ENDBLK".equals(type)){blockName=null;block=null;}
                else if(block!=null)parseEntity(type,body,block);
            }else if("ENTITIES".equals(section)){
                if("DIMENSION".equals(type)){
                    CadDocument dimensionBlock=blocks.get(str(body,2,""));
                    if(dimensionBlock!=null)for(CadDocument.Entity entity:dimensionBlock.entities)doc.add(entity);
                }else parseEntity(type,body,doc);
            }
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
            case "POINT" -> {if(!"Defpoints".equalsIgnoreCase(str(p,8,"")))d.add(new CadDocument.Point(x,y,c));}
            case "TEXT", "MTEXT" -> {
                double rotation=has(p,50)?dbl(p,50,0):Math.toDegrees(Math.atan2(dbl(p,21,0),dbl(p,11,1)));
                d.add(new CadDocument.Text(x,y,dbl(p,40,2.5),rotation,cleanText(textValue(p)),c));
            }
            case "SOLID", "TRACE" -> d.add(new CadDocument.Solid(new double[]{x,y,dbl(p,11,x),dbl(p,21,y),dbl(p,13,x),dbl(p,23,y),dbl(p,12,x),dbl(p,22,y)},c));
            case "HATCH" -> parseHatch(p,d,c);
            case "LWPOLYLINE" -> {
                List<Double> coords=new ArrayList<>(); Double lastX=null;
                for(Pair q:p){if(q.code==10)lastX=parse(q.value,0);else if(q.code==20&&lastX!=null){coords.add(lastX);coords.add(parse(q.value,0));lastX=null;}}
                if(coords.size()>=4){double[] a=new double[coords.size()];for(int i=0;i<a.length;i++)a[i]=coords.get(i);d.add(new CadDocument.Polyline(a,(((int)dbl(p,70,0))&1)!=0,c));}
            }
        }
    }
    private void parseHatch(List<Pair> p,CadDocument d,int color){
        List<double[]> loops=new ArrayList<>();List<Double> coords=null;Double lastX=null;int remaining=0;
        for(Pair q:p){
            if(q.code==92){coords=null;lastX=null;remaining=0;}
            else if(q.code==93){remaining=(int)parse(q.value,0);coords=new ArrayList<>(Math.max(0,remaining*2));}
            else if(coords!=null&&remaining>0&&q.code==10)lastX=parse(q.value,0);
            else if(coords!=null&&remaining>0&&q.code==20&&lastX!=null){coords.add(lastX);coords.add(parse(q.value,0));lastX=null;remaining--;if(remaining==0&&coords.size()>=6){double[] loop=new double[coords.size()];for(int i=0;i<loop.length;i++)loop[i]=coords.get(i);loops.add(loop);}}
        }
        if(!loops.isEmpty())d.add(new CadDocument.Hatch(loops,str(p,2,"ANSI31"),dbl(p,53,45),color));
    }
    private String cleanText(String s){return s.replace("\\P"," ").replaceAll("\\\\[A-Za-z][^;]*;","");}
    private int color(List<Pair> p){return (int)dbl(p,62,7);}
    private double dbl(List<Pair> p,int code,double fallback){for(Pair q:p)if(q.code==code)return parse(q.value,fallback);return fallback;}
    private boolean has(List<Pair> p,int code){for(Pair q:p)if(q.code==code)return true;return false;}
    private String str(List<Pair> p,int code,String fallback){for(Pair q:p)if(q.code==code)return q.value;return fallback;}
    private String textValue(List<Pair> p){StringBuilder b=new StringBuilder();for(Pair q:p)if(q.code==1||q.code==3)b.append(q.value);return b.toString();}
    private double parse(String value,double fallback){try{return Double.parseDouble(value);}catch(Exception e){return fallback;}}
}
