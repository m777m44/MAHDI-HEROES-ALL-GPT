package com.heroes.gpt;

import android.content.Context;

/** v87.0: حفظ موضع الفقاعة ووجهها — يعود كما تركه المستخدم. */
final class BubbleState {

    private BubbleState() { }

    static void save(Context c, int x, int y, int face) {
        try {
            Prefs.set(c, "bubble_x", x);
            Prefs.set(c, "bubble_y", y);
            Prefs.set(c, "bubble_face", face);
        } catch (Throwable ignored) { }
    }

    static void saveFace(Context c, int face) {
        try { Prefs.set(c, "bubble_face", face); } catch (Throwable ignored) { }
    }

    static int x(Context c) { return Prefs.num(c, "bubble_x", -1); }
    static int y(Context c) { return Prefs.num(c, "bubble_y", -1); }
    static int face(Context c) { return Prefs.num(c, "bubble_face", 0); }

    static boolean has(Context c) { return x(c) >= 0 && y(c) >= 0; }

    static void clear(Context c) {
        try {
            Prefs.set(c, "bubble_x", -1);
            Prefs.set(c, "bubble_y", -1);
            Prefs.set(c, "bubble_face", 0);
        } catch (Throwable ignored) { }
    }
}
