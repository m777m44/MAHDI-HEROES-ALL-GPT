package com.heroes.gpt;

import static org.junit.Assert.assertFalse;

import org.junit.Test;

public class PdfExportTest {

    @Test public void nullInputsAreRefused() {
        assertFalse(PdfExport.print(null, "<html></html>", "x"));
        assertFalse(PdfExport.print(null, null, "x"));
        assertFalse(PdfExport.printChat(null, "t", "b"));
    }

    @Test public void availableIsSafe() {
        PdfExport.available(null);
    }
}
