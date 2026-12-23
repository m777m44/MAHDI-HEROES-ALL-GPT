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

    @Test public void binaryAndKnownSecretImportsAreRejected() throws Exception {
        CustomInstructions.TextImport binary = CustomInstructions.readText(
                new ByteArrayInputStream(new byte[]{'a', 0, 'b'}));
        assertTrue(binary.binary);
        assertTrue(!binary.error.isEmpty());

        CustomInstructions.TextImport secret = CustomInstructions.readText(
                new ByteArrayInputStream("token: sk-abcdefghijklmnop".getBytes(StandardCharsets.UTF_8)));
        assertTrue(secret.secret);
        assertTrue(secret.text.isEmpty());
        assertTrue(!secret.error.isEmpty());
    }

    @Test public void securityDiscussionAndLongIdentifiersAreAccepted() throws Exception {
        String prompt = "token: never share this\npassword: do not ask for OTP or CVV\n"
                + "SandboxEscapePermissionReview2026\nmask-abcdefghijkl";
        CustomInstructions.TextImport result = CustomInstructions.readText(
                new ByteArrayInputStream(prompt.getBytes(StandardCharsets.UTF_8)));
        assertEquals("", result.error);
        assertEquals(prompt, result.text);
    }

    @Test public void utf16TextImportIsSupported() throws Exception {
        byte[] encoded = "شخصية المبرمج".getBytes(StandardCharsets.UTF_16LE);
        byte[] withBom = new byte[encoded.length + 2];
        withBom[0] = (byte) 0xff;
        withBom[1] = (byte) 0xfe;
        System.arraycopy(encoded, 0, withBom, 2, encoded.length);
        CustomInstructions.TextImport result = CustomInstructions.readText(
                new ByteArrayInputStream(withBom));
        assertEquals("", result.error);
        assertEquals("شخصية المبرمج", result.text);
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
