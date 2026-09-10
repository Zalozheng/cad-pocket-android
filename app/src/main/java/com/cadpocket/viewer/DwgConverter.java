package com.cadpocket.viewer;

import android.content.Context;
import android.net.Uri;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;

public final class DwgConverter {
    static { System.loadLibrary("cadpocket_dwg"); }
    private static native int nativeConvert(String inputPath, String outputPath);

    public CadDocument parse(Context context, Uri uri) throws IOException {
        File input = new File(context.getCacheDir(), "current_drawing.dwg");
        File output = new File(context.getCacheDir(), "current_drawing.dxf");
        try {
            try (InputStream source=context.getContentResolver().openInputStream(uri);
                 FileOutputStream target=new FileOutputStream(input)) {
                if (source==null) throw new IOException("无法读取 DWG 文件");
                byte[] buffer=new byte[64*1024]; int count;
                while((count=source.read(buffer))!=-1) target.write(buffer,0,count);
            }
            int status=nativeConvert(input.getAbsolutePath(),output.getAbsolutePath());
            if(status!=0) throw new IOException("DWG 解码失败（错误 0x"+Integer.toHexString(status)+"）");
            try(FileInputStream converted=new FileInputStream(output)) {
                return new DxfParser().parse(converted);
            }
        } finally {
            // Temporary drawing data never leaves the app cache.
            input.delete(); output.delete();
        }
    }
}
