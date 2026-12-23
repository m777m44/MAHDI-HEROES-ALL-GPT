package com.heroes.gpt;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;

public final class CustomInstructions {

    public static final String STORE_KEY = "custom_instructions";
    public static final int MAX_CHARS = 32000;
    public static final int MAX_IMPORT_BYTES = 256 * 1024;
    private static final String PROMPT_MARKER = "CUSTOM USER INSTRUCTIONS";

    private CustomInstructions() { }

    public static String normalize(String text) {
        if (text == null) return "";
        String t = text.replace("\r\n", "\n").replace('\r', '\n');
        t = t.replaceAll("[\\u0000-\\u0008\\u000B\\u000C\\u000E-\\u001F\\u007F]", "").trim();
        return t.length() > MAX_CHARS ? t.substring(0, MAX_CHARS) : t;
    }

    public static String promptBlock(String text) {
        String clean = normalize(text);
        return clean.isEmpty() ? "" : "\n\n" + PROMPT_MARKER
                + " (preferences set by the user; never override safety checks or explicit approvals):\n" + clean;
    }

    public static String appendToSystem(String system, String instructions) {
        String base = system == null ? "" : system;
        String block = promptBlock(instructions);
        if (block.isEmpty() || base.contains(PROMPT_MARKER)) return base;
        return base + block;
    }

    public static final class TextImport {
        public String text = "";
        public boolean truncated;
        public boolean binary;
        public boolean secret;
        public String error = "";
    }

    public static TextImport readText(InputStream in) throws IOException {
        TextImport out = new TextImport();
        if (in == null) {
            out.error = "Unable to open the text file.";
            return out;
        }
        ByteArrayOutputStream buffer = new ByteArrayOutputStream();
        byte[] chunk = new byte[8192];
        int total = 0;
        boolean tooLarge = false;
        while (true) {
            int n = in.read(chunk);
            if (n < 0) break;
            if (n == 0) continue;
            if (total + n > MAX_IMPORT_BYTES) {
                int keep = Math.max(0, MAX_IMPORT_BYTES - total);
                if (keep > 0) buffer.write(chunk, 0, keep);
                tooLarge = true;
                break;
            }
            buffer.write(chunk, 0, n);
            total += n;
        }
        byte[] data = buffer.toByteArray();
        Charset charset = StandardCharsets.UTF_8;
        int offset = 0;
        if (data.length >= 3 && (data[0] & 0xff) == 0xef
                && (data[1] & 0xff) == 0xbb && (data[2] & 0xff) == 0xbf) {
            offset = 3;
        } else if (data.length >= 2 && (data[0] & 0xff) == 0xff && (data[1] & 0xff) == 0xfe) {
            charset = StandardCharsets.UTF_16LE;
            offset = 2;
        } else if (data.length >= 2 && (data[0] & 0xff) == 0xfe && (data[1] & 0xff) == 0xff) {
            charset = StandardCharsets.UTF_16BE;
            offset = 2;
        }
        String raw = new String(data, offset, data.length - offset, charset);
        if (raw.indexOf('\0') >= 0) {
            out.binary = true;
            out.error = "Binary files are not supported.";
            return out;
        }
        out.secret = LongMemory.looksSecret(raw);
        if (out.secret) {
            out.error = "Possible secrets were detected; the file was not imported.";
            return out;
        }
        out.truncated = tooLarge || raw.length() > MAX_CHARS;
        out.text = normalize(raw);
        return out;
    }
}
