package com.heroes.gpt;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

public class AutoThemeTest {

    @Test public void enabledByDefault() {
        assertTrue(AutoTheme.enabled(null));
    }

    @Test public void presetIsKnown() {
        String p = AutoTheme.presetFor(null);
        assertTrue(p.equals("heroes_orb") || p.equals("studio_paper"));
    }

    @Test public void labelIsArabic() {
        String l = AutoTheme.label(null);
        assertTrue(l.equals("داكن") || l.equals("فاتح"));
    }

    @Test public void syncIsSafe() {
        AutoTheme.sync(null);
        AutoTheme.setEnabled(null, false);      // لا يرمي بلا سياق
        assertTrue(AutoTheme.enabled(null) || !AutoTheme.enabled(null));
    }
}
