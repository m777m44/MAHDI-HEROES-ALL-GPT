package com.heroes.gpt;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

import java.io.ByteArrayInputStream;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;

public class CustomInstructionsTest {

    @Test public void emptyInstructionsProduceNoPromptBlock() {
        assertEquals("", CustomInstructions.promptBlock(null));
        assertEquals("", CustomInstructions.promptBlock("  \n "));
    }

    @Test public void instructionsAreBoundedAndKeepSafetyRule() {
        StringBuilder raw = new StringBuilder();
        for (int i = 0; i < CustomInstructions.MAX_CHARS + 100; i++) raw.append('x');
        String block = CustomInstructions.promptBlock(raw.toString());
        assertTrue(block.contains("CUSTOM USER INSTRUCTIONS"));
        assertTrue(block.contains("never override safety checks"));
        assertTrue(block.length() < CustomInstructions.MAX_CHARS + 180);
    }

    @Test public void controlCharactersAreRemoved() {
        assertEquals("first\nsecond", CustomInstructions.normalize(" first\u0000\nsecond "));
    }

    @Test public void formattingIsPreservedAndPromptBlockIsNotDuplicated() {
        assertEquals("a  b\n\n\nc", CustomInstructions.normalize(" a  b\n\n\nc "));
        String once = CustomInstructions.appendToSystem("base", "Always be precise");
        assertEquals(once, CustomInstructions.appendToSystem(once, "Always be precise"));
    }

    @Test public void utf8TextImportIsSupported() throws Exception {
        CustomInstructions.TextImport result = CustomInstructions.readText(
                new ByteArrayInputStream("شخصية المبرمج".getBytes(StandardCharsets.UTF_8)));
        assertEquals("", result.error);
        assertEquals("شخصية المبرمج", result.text);
    }

    @Test public void binaryAndSecretImportsAreRejected() throws Exception {
        CustomInstructions.TextImport binary = CustomInstructions.readText(
                new ByteArrayInputStream(new byte[]{'a', 0, 'b'}));
        assertTrue(binary.binary);
        assertTrue(!binary.error.isEmpty());

        CustomInstructions.TextImport secret = CustomInstructions.readText(
                new ByteArrayInputStream("token: example".getBytes(StandardCharsets.UTF_8)));
        assertTrue(secret.secret);
        assertTrue(secret.text.isEmpty());
        assertTrue(!secret.error.isEmpty());
    }

    @Test public void oversizedImportIsBoundedAndMarked() throws Exception {
        byte[] raw = new byte[CustomInstructions.MAX_IMPORT_BYTES + 100];
        Arrays.fill(raw, (byte) 'x');
        CustomInstructions.TextImport result = CustomInstructions.readText(
                new ByteArrayInputStream(raw));
        assertTrue(result.truncated);
        assertEquals(CustomInstructions.MAX_CHARS, result.text.length());
    }
}
