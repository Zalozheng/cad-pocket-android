#include <stdio.h>
#include <string.h>

#include "dwg.h"
#include "bits.h"
#include "out_dxf.h"

int main(int argc, char **argv) {
    if (argc != 3) {
        fprintf(stderr, "usage: dwg_smoke input.dwg output.dxf\n");
        return 2;
    }

    Dwg_Data dwg;
    Bit_Chain output;
    memset(&dwg, 0, sizeof(dwg));
    memset(&output, 0, sizeof(output));

    int error = dwg_read_file(argv[1], &dwg);
    if (error >= DWG_ERR_CRITICAL) {
        fprintf(stderr, "DWG read failed: 0x%x\n", error);
        dwg_free(&dwg);
        return 3;
    }

    output.fh = fopen(argv[2], "wb");
    if (!output.fh) {
        fprintf(stderr, "Cannot create output file\n");
        dwg_free(&dwg);
        return 4;
    }
    output.version = dwg.header.version;
    output.from_version = dwg.header.from_version;
    error = dwg_write_dxf(&output, &dwg);
    fclose(output.fh);
    dwg_free(&dwg);

    if (error >= DWG_ERR_CRITICAL) {
        fprintf(stderr, "DXF write failed: 0x%x\n", error);
        return 5;
    }
    printf("Converted successfully (status 0x%x)\n", error);
    return 0;
}
