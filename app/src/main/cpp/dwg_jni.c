#include <jni.h>
#include <stdio.h>
#include <string.h>

#include "dwg.h"
#include "bits.h"
#include "out_dxf.h"

JNIEXPORT jint JNICALL
Java_com_cadpocket_viewer_DwgConverter_nativeConvert(
        JNIEnv *env, jclass clazz, jstring input_path, jstring output_path) {
    (void)clazz;
    const char *input = (*env)->GetStringUTFChars(env, input_path, NULL);
    const char *output = (*env)->GetStringUTFChars(env, output_path, NULL);
    if (!input || !output) {
        if (input) (*env)->ReleaseStringUTFChars(env, input_path, input);
        if (output) (*env)->ReleaseStringUTFChars(env, output_path, output);
        return -1;
    }

    Dwg_Data dwg;
    Bit_Chain chain;
    memset(&dwg, 0, sizeof(dwg));
    memset(&chain, 0, sizeof(chain));

    int result = dwg_read_file(input, &dwg);
    if (result < DWG_ERR_CRITICAL) {
        chain.fh = fopen(output, "wb");
        if (!chain.fh) {
            result = DWG_ERR_IOERROR;
        } else {
            chain.version = dwg.header.version;
            chain.from_version = dwg.header.from_version;
            result = dwg_write_dxf(&chain, &dwg);
            fclose(chain.fh);
        }
    }

    dwg_free(&dwg);
    (*env)->ReleaseStringUTFChars(env, input_path, input);
    (*env)->ReleaseStringUTFChars(env, output_path, output);
    return result >= DWG_ERR_CRITICAL ? result : 0;
}
