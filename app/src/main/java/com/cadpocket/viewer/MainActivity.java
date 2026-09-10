package com.cadpocket.viewer;

import android.app.Activity;
import android.content.Intent;
import android.database.Cursor;
import android.graphics.Color;
import android.graphics.pdf.PdfDocument;
import android.net.Uri;
import android.os.Bundle;
import android.provider.OpenableColumns;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import java.io.InputStream;
import java.io.OutputStream;
import java.util.Locale;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public final class MainActivity extends Activity {
    private static final int OPEN=10,SAVE=11;
    private final ExecutorService worker=Executors.newSingleThreadExecutor();
    private CadDocument document; private String fileName="图纸";
    private CadView cadView; private TextView title,meta,empty; private Button export,fit; private ProgressBar progress;

    @Override public void onCreate(Bundle state){super.onCreate(state);buildUi();Intent i=getIntent();if(Intent.ACTION_VIEW.equals(i.getAction())&&i.getData()!=null)load(i.getData());}
    private int dp(int v){return(int)(v*getResources().getDisplayMetrics().density+.5f);}
    private TextView text(String value,int size,int color){TextView v=new TextView(this);v.setText(value);v.setTextSize(size);v.setTextColor(color);return v;}
    private Button button(String value){Button b=new Button(this);b.setText(value);b.setAllCaps(false);b.setTextColor(Color.rgb(7,17,29));b.setBackgroundColor(Color.rgb(66,217,200));return b;}
    private void buildUi(){
        LinearLayout root=new LinearLayout(this);root.setOrientation(LinearLayout.VERTICAL);root.setBackgroundColor(Color.rgb(7,17,29));
        root.setOnApplyWindowInsetsListener((view,insets)->{
            view.setPadding(0,insets.getSystemWindowInsetTop(),0,insets.getSystemWindowInsetBottom());
            return insets;
        });
        LinearLayout bar=new LinearLayout(this);bar.setGravity(Gravity.CENTER_VERTICAL);bar.setPadding(dp(16),dp(10),dp(12),dp(10));
        LinearLayout labels=new LinearLayout(this);labels.setOrientation(LinearLayout.VERTICAL);title=text("掌上看图",20,Color.WHITE);title.setTypeface(null,1);meta=text("本地、安全、无广告",12,Color.rgb(142,164,181));labels.addView(title);labels.addView(meta);bar.addView(labels,new LinearLayout.LayoutParams(0,-2,1));
        Button open=button("打开 CAD");bar.addView(open,new LinearLayout.LayoutParams(dp(112),dp(48)));root.addView(bar);
        FrameLayout stage=new FrameLayout(this);cadView=new CadView(this);stage.addView(cadView,new FrameLayout.LayoutParams(-1,-1));
        LinearLayout center=new LinearLayout(this);center.setOrientation(LinearLayout.VERTICAL);center.setGravity(Gravity.CENTER);center.setPadding(dp(32),0,dp(32),0);empty=text("打开一张 DXF 图纸\n\n支持拖动、双指缩放和矢量 PDF 导出",18,Color.rgb(190,207,219));empty.setGravity(Gravity.CENTER);center.addView(empty);stage.addView(center,new FrameLayout.LayoutParams(-1,-1));
        progress=new ProgressBar(this);progress.setVisibility(View.GONE);FrameLayout.LayoutParams pp=new FrameLayout.LayoutParams(dp(48),dp(48),Gravity.CENTER);stage.addView(progress,pp);root.addView(stage,new LinearLayout.LayoutParams(-1,0,1));
        LinearLayout actions=new LinearLayout(this);actions.setPadding(dp(12),dp(8),dp(12),dp(12));actions.setGravity(Gravity.CENTER);fit=button("适配全图");export=button("导出 PDF");fit.setEnabled(false);export.setEnabled(false);actions.addView(fit,new LinearLayout.LayoutParams(0,dp(50),1));LinearLayout.LayoutParams ep=new LinearLayout.LayoutParams(0,dp(50),1);ep.leftMargin=dp(10);actions.addView(export,ep);root.addView(actions);setContentView(root);
        open.setOnClickListener(v->chooseFile());fit.setOnClickListener(v->cadView.fit());export.setOnClickListener(v->choosePdf());
    }
    private void chooseFile(){Intent i=new Intent(Intent.ACTION_OPEN_DOCUMENT);i.addCategory(Intent.CATEGORY_OPENABLE);i.setType("*/*");i.putExtra(Intent.EXTRA_MIME_TYPES,new String[]{"application/dxf","image/vnd.dxf","image/vnd.dwg","application/acad","application/x-acad","application/octet-stream"});startActivityForResult(i,OPEN);}
    private void choosePdf(){Intent i=new Intent(Intent.ACTION_CREATE_DOCUMENT);i.addCategory(Intent.CATEGORY_OPENABLE);i.setType("application/pdf");i.putExtra(Intent.EXTRA_TITLE,baseName(fileName)+".pdf");startActivityForResult(i,SAVE);}
    @Override protected void onActivityResult(int request,int result,Intent data){super.onActivityResult(request,result,data);if(result!=RESULT_OK||data==null||data.getData()==null)return;if(request==OPEN)load(data.getData());else if(request==SAVE)writePdf(data.getData());}
    private void load(Uri uri){
        String[] info=queryNameSize(uri);fileName=info[0];String lower=fileName.toLowerCase(Locale.ROOT);
        boolean isDwg=lower.endsWith(".dwg");
        progress.setVisibility(View.VISIBLE);empty.setVisibility(View.GONE);export.setEnabled(false);fit.setEnabled(false);
        worker.execute(()->{try{CadDocument parsed;if(isDwg){parsed=new DwgConverter().parse(this,uri);}else{try(InputStream in=getContentResolver().openInputStream(uri)){if(in==null)throw new Exception("无法读取文件");parsed=new DxfParser().parse(in);}}CadDocument result=parsed;runOnUiThread(()->{document=result;cadView.setDocument(result);title.setText(fileName);meta.setText((isDwg?"DWG · ":"")+info[1]+" · "+result.entities.size()+" 个图元 · "+formatBounds(result.bounds));progress.setVisibility(View.GONE);export.setEnabled(true);fit.setEnabled(true);});}catch(Exception|UnsatisfiedLinkError e){runOnUiThread(()->{progress.setVisibility(View.GONE);empty.setVisibility(View.VISIBLE);showError(e.getMessage());});}});
    }
    private void writePdf(Uri uri){
        if(document==null)return;progress.setVisibility(View.VISIBLE);worker.execute(()->{
            PdfDocument pdf=new PdfDocument();
            try {
                int w=842,h=595;PdfDocument.Page page=pdf.startPage(new PdfDocument.PageInfo.Builder(w,h,1).create());page.getCanvas().drawColor(Color.WHITE);new CadRenderer().draw(page.getCanvas(),document,new CadRenderer.Viewport(w,h,36,1,0,0),true);pdf.finishPage(page);
                try(OutputStream out=getContentResolver().openOutputStream(uri)){if(out==null)throw new Exception("无法创建 PDF");pdf.writeTo(out);}runOnUiThread(()->{progress.setVisibility(View.GONE);Toast.makeText(this,"PDF 已保存",Toast.LENGTH_LONG).show();});
            }catch(Exception e){runOnUiThread(()->{progress.setVisibility(View.GONE);showError("导出失败："+e.getMessage());});}
            finally { pdf.close(); }
        });
    }
    private String[] queryNameSize(Uri uri){String name="未命名.dxf";long size=-1;if("file".equals(uri.getScheme())&&uri.getLastPathSegment()!=null)name=uri.getLastPathSegment();try(Cursor c=getContentResolver().query(uri,null,null,null,null)){if(c!=null&&c.moveToFirst()){int ni=c.getColumnIndex(OpenableColumns.DISPLAY_NAME),si=c.getColumnIndex(OpenableColumns.SIZE);if(ni>=0&&c.getString(ni)!=null)name=c.getString(ni);if(si>=0&&!c.isNull(si))size=c.getLong(si);}}catch(Exception ignored){}return new String[]{name,size<0?"未知大小":humanSize(size)};}
    private String humanSize(long n){if(n<1024)return n+" B";if(n<1024*1024)return String.format(Locale.getDefault(),"%.1f KB",n/1024.0);return String.format(Locale.getDefault(),"%.1f MB",n/1048576.0);}
    private String formatBounds(CadDocument.Bounds b){return String.format(Locale.getDefault(),"%.1f × %.1f",b.width(),b.height());}
    private String baseName(String s){int dot=s.lastIndexOf('.');return dot>0?s.substring(0,dot):s;}
    private void showError(String message){Toast.makeText(this,message==null?"文件处理失败":message,Toast.LENGTH_LONG).show();}
    @Override protected void onDestroy(){worker.shutdownNow();super.onDestroy();}
}
