package com.heroes.gpt;

import android.content.Context;
import android.content.res.Configuration;

/** v87.0: وضع داكن/فاتح تلقائي يتبع النظام. */
final class AutoTheme {

    private AutoTheme() { }

    static boolean enabled(Context c) {
        return Prefs.bool(c, "auto_theme", true);
    }

    static void setEnabled(Context c, boolean on) {
        Prefs.set(c, "auto_theme", on);
    }

    /** هل النظام في الوضع الليلي؟ */
    static boolean systemNight(Context c) {
        try {
            int mode = c.getResources().getConfiguration().uiMode
                    & Configuration.UI_MODE_NIGHT_MASK;
            return mode == Configuration.UI_MODE_NIGHT_YES;
        } catch (Throwable t) { return true; }
    }

    /** المظهر المناسب الآن. */
    static String presetFor(Context c) {
        if (!enabled(c)) return Prefs.str(c, Prefs.K_ACCENT, "heroes_orb");
        return systemNight(c) ? "heroes_orb" : "studio_paper";
    }

    /** يطبّق الاختيار على التفضيلات — يُستدعى عند بدء التطبيق. */
    static void sync(Context c) {
        try {
            if (!enabled(c)) return;
            String want = presetFor(c);
            if (!want.equals(Prefs.str(c, Prefs.K_ACCENT, ""))) {
                Prefs.set(c, Prefs.K_ACCENT, want);
                Events.state("theme → " + want);
            }
        } catch (Throwable ignored) { }
    }

    static String label(Context c) {
        return systemNight(c) ? "داكن" : "فاتح";
    }
}
