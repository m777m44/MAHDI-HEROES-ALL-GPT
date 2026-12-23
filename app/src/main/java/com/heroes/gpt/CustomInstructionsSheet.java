package com.heroes.gpt;

import android.app.Activity;
import android.content.Intent;

public final class CustomInstructionsSheet {

    private CustomInstructionsSheet() { }

    public static void show(Activity act) {
        if (act == null || act.isFinishing()) return;
        act.startActivity(new Intent(act, CustomInstructionsActivity.class));
    }
}
