package com.heroes.gpt;

import android.content.Context;
import android.database.Cursor;
import android.net.Uri;
import android.provider.OpenableColumns;
import android.webkit.MimeTypeMap;

import java.io.File;
import java.io.InputStream;

/**
 * فحص محلي للمرفقات: الاسم، الحجم، النوع، عينة نصية وبصمة قراءة.
 * تُقرأ عينة النصوص بحد 128 KB فقط، ويُفك الضغط داخل الحد المحدد، والعدّ الأقصى 300 ملفًا.
 */
public final class AttachmentInspector {

    public static class Info {
        public String name;
        public long size = -1;
        public String mime = "";
        public long bytesRead;
        public boolean binary;
        public boolean tooLarge;
        public boolean truncated;
        public boolean possibleSecret;
        public String sample = "";
        public String error = "";
    }

    private AttachmentInspector() { }

    public static Attachment describe(Context c, Uri uri) {
        Attachment a = new Attachment();
        a.uri = uri.toString();
        Cursor cursor = null;
        try {
            cursor = c.getContentResolver().query(uri, null, null, null, null);
            if (cursor != null && cursor.moveToFirst()) {
                int ni = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME);
                int si = cursor.getColumnIndex(OpenableColumns.SIZE);
                if (ni >= 0) a.name = cursor.getString(ni);
                if (si >= 0 && !cursor.isNull(si)) a.size = cursor.getLong(si);
            }
        } catch (Exception ignored) {
        } finally {
            if (cursor != null) cursor.close();
        }
        if (a.name == null || a.name.trim().isEmpty()) a.name = "attachment_" + System.currentTimeMillis();
        try {
            String type = c.getContentResolver().getType(uri);
            if (type != null) a.mime = type;
            else {
                String ext = MimeTypeMap.getFileExtensionFromUrl(a.name);
                if (ext != null) {
                    String guess = MimeTypeMap.getSingleton().getMimeTypeFromExtension(ext.toLowerCase());
                    if (guess != null) a.mime = guess;
                }
            }
        } catch (Exception ignored) { }
        return a;
    }

    public static Info inspect(Context c, Attachment attachment) {
        Info info = new Info();
        info.name = attachment.name;
        info.size = attachment.size;
        info.mime = attachment.mime;
        if (attachment.size > AppLimits.MAX_INSPECT_FILE_BYTES) {
            info.tooLarge = true;
            info.error = "الملف أكبر من 1 GB؛ الحد الأقصى للفحص هو 1 GB.";
            return info;
        }
        // v63 (pack 3.7): a ZIP goes through the deep engine — unpacked into an isolated
        // scratch directory and fully indexed (tree + catalogue + text) for the prompt.
        if (ZipEngine.isZip(attachment.name)
                && attachment.size <= ZipEngine.MAX_TOTAL_BYTES + 8L * 1024 * 1024) {
            InputStream zin = null;
            try {
                zin = c.getContentResolver().openInputStream(Uri.parse(attachment.uri));
                if (zin != null) {
                    java.io.ByteArrayOutputStream bos = new java.io.ByteArrayOutputStream();
                    byte[] buf = new byte[64 * 1024];
                    long cap = ZipEngine.MAX_TOTAL_BYTES + 8L * 1024 * 1024;
                    long total = 0;
                    int n;
                    while ((n = zin.read(buf)) > 0 && total + n <= cap) {
                        bos.write(buf, 0, n);
                        total += n;
                    }
                    byte[] raw = bos.toByteArray();
                    String safe = attachment.name.replaceAll("[^A-Za-z0-9._-]", "_");
                    File dest = new File(c.getCacheDir(), "zip_scratch/" + safe);
                    ZipEngine.Index idx = ZipEngine.open(raw, dest);
                    info.bytesRead = total;
                    if (info.size < 0) info.size = total;
                    info.binary = false;
                    info.sample = idx.summaryText()
                            + "\n[extracted to] " + dest.getAbsolutePath();
                    info.truncated = info.sample.length() > AppLimits.MAX_TEXT_SAMPLE_BYTES;
                    info.possibleSecret = LongMemory.looksSecret(info.sample);
                    return info;
                }
            } catch (Throwable t) {
                info.error = t.getMessage() == null ? "تعذّر فكّ الأرشيف." : t.getMessage();
                return info;
            } finally {
                try { if (zin != null) zin.close(); } catch (Exception ignored) { }
            }
        }
        InputStream in = null;
        try {
            in = c.getContentResolver().openInputStream(Uri.parse(attachment.uri));
            if (in == null) {
                info.error = "تعذّر فتح الملف.";
                return info;
            }
            byte[] head = new byte[AppLimits.MAX_TEXT_SAMPLE_BYTES + 1];
            int headLen = 0;
            while (headLen < head.length) {
                int n = in.read(head, headLen, head.length - headLen);
                if (n <= 0) break;
                headLen += n;
            }
            info.bytesRead = headLen;
            int sampleLen = Math.min(headLen, AppLimits.MAX_TEXT_SAMPLE_BYTES);
            boolean truncated = headLen > sampleLen
                    || (info.size >= 0 && info.size > sampleLen);
            if (info.size < 0 && !truncated) info.size = headLen;
            int zeros = 0;
            for (int i = 0; i < sampleLen; i++) if (head[i] == 0) zeros++;
            info.binary = sampleLen > 0 && zeros > sampleLen / 20;
            if (!info.binary && sampleLen > 0) {
                info.sample = new String(head, 0, sampleLen, java.nio.charset.StandardCharsets.UTF_8);
                info.truncated = truncated;
                info.possibleSecret = LongMemory.looksSecret(info.sample);
            }
        } catch (Exception e) {
            info.error = e.getMessage() == null ? "فشل فحص الملف." : e.getMessage();
        } finally {
            try { if (in != null) in.close(); } catch (Exception ignored) { }
        }
        return info;
    }
}