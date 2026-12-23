package com.heroes.gpt;

/** حدود المرفقات والفحص في الإصدار 9 — 300 ملف و1 غيغابايت للملف. */
public final class AppLimits {
    public static final int MAX_RECEIVED_FILES = 300;
    public static final long MAX_INSPECT_FILE_BYTES = 1024L * 1024L * 1024L;
    public static final int MAX_TEXT_ATTACHMENT_FILES = 8;
    public static final int MAX_TEXT_ATTACHMENT_CHARS = 16000;
    public static final int MAX_TEXT_SAMPLE_BYTES = 131072;
    public static final int MAX_TEXT_CONTEXT_CHARS = 60000;

    private AppLimits() { }

    public static String humanSize(long bytes) {
        if (bytes < 0) return "حجم غير معروف";
        if (bytes < 1024) return bytes + " B";
        double kb = bytes / 1024.0;
        if (kb < 1024) return String.format(java.util.Locale.US, "%.1f KB", kb);
        double mb = kb / 1024.0;
        if (mb < 1024) return String.format(java.util.Locale.US, "%.1f MB", mb);
        return String.format(java.util.Locale.US, "%.2f GB", mb / 1024.0);
    }
}