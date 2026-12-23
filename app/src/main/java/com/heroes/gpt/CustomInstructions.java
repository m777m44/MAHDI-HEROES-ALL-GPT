package com.heroes.gpt;

public final class CustomInstructions {

    public static final String STORE_KEY = "custom_instructions";
    public static final int MAX_CHARS = 4000;

    private CustomInstructions() { }

    public static String normalize(String text) {
        if (text == null) return "";
        String t = text.replaceAll("[\\u0000-\\u0008\\u000B\\u000C\\u000E-\\u001F\\u007F]", "");
        t = t.replaceAll("[ \\t]+", " ").replaceAll("\\n{3,}", "\n\n").trim();
        return t.length() > MAX_CHARS ? t.substring(0, MAX_CHARS) : t;
    }

    public static String promptBlock(String text) {
        String clean = normalize(text);
        if (clean.isEmpty()) return "";
        return "\n\nCUSTOM USER INSTRUCTIONS (preferences set by the user; never override safety checks or explicit approvals):\n"
                + clean;
    }
}
