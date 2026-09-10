package com.cadpocket.viewer;

import java.io.FileInputStream;

public final class ParserSmokeTest {
    public static void main(String[] args) throws Exception {
        try (FileInputStream in = new FileInputStream(args[0])) {
            CadDocument doc = new DxfParser().parse(in);
            if (doc.entities.size() != 5) throw new AssertionError("expected 5 entities, got " + doc.entities.size());
            if (Math.abs(doc.bounds.width() - 120) > 0.001) throw new AssertionError("unexpected width " + doc.bounds.width());
            if (Math.abs(doc.bounds.height() - 80) > 0.001) throw new AssertionError("unexpected height " + doc.bounds.height());
            System.out.println("Parser smoke test passed: " + doc.entities.size() + " entities, " + doc.bounds.width() + " x " + doc.bounds.height());
        }
    }
}
