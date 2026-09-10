package com.cadpocket.viewer;

import java.io.FileInputStream;
import java.util.LinkedHashMap;
import java.util.Map;

public final class DxfInspect {
    public static void main(String[] args) throws Exception {
        try (FileInputStream in = new FileInputStream(args[0])) {
            CadDocument doc = new DxfParser().parse(in);
            Map<String, Integer> types = new LinkedHashMap<>();
            for (CadDocument.Entity entity : doc.entities) {
                types.merge(entity.getClass().getSimpleName(), 1, Integer::sum);
            }
            System.out.println("entities=" + doc.entities.size());
            System.out.println("types=" + types);
            System.out.printf("bounds=%.3f,%.3f -> %.3f,%.3f%n",
                    doc.bounds.minX, doc.bounds.minY, doc.bounds.maxX, doc.bounds.maxY);
            for (int i = 0; i < Math.min(12, doc.entities.size()); i++) {
                CadDocument.Entity e = doc.entities.get(i);
                if (e instanceof CadDocument.Line v) {
                    System.out.printf("LINE %.3f,%.3f -> %.3f,%.3f color=%d%n", v.x1, v.y1, v.x2, v.y2, v.color);
                } else if (e instanceof CadDocument.Polyline v) {
                    System.out.printf("POLYLINE points=%d first=%.3f,%.3f color=%d%n", v.xy.length / 2, v.xy[0], v.xy[1], v.color);
                } else if (e instanceof CadDocument.Circle v) {
                    System.out.printf("CIRCLE %.3f,%.3f r=%.3f color=%d%n", v.cx, v.cy, v.r, v.color);
                } else if (e instanceof CadDocument.Arc v) {
                    System.out.printf("ARC %.3f,%.3f r=%.3f color=%d%n", v.cx, v.cy, v.r, v.color);
                } else if (e instanceof CadDocument.Text v) {
                    System.out.printf("TEXT %.3f,%.3f h=%.3f value=%s color=%d%n", v.x, v.y, v.height, v.value, v.color);
                }
            }
            System.out.println("entities touching overall extremes:");
            for (CadDocument.Entity entity : doc.entities) {
                CadDocument.Bounds b = new CadDocument.Bounds();
                entity.includeIn(b);
                if (b.isValid() && (b.minX <= doc.bounds.minX || b.maxX >= doc.bounds.maxX
                        || b.minY <= doc.bounds.minY || b.maxY >= doc.bounds.maxY)) {
                    System.out.printf("%s %.3f,%.3f -> %.3f,%.3f%n",
                            entity.getClass().getSimpleName(), b.minX, b.minY, b.maxX, b.maxY);
                }
            }
        }
    }
}
