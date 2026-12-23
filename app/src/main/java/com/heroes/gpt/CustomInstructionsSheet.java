package com.heroes.gpt;

import android.app.Activity;
import android.text.InputType;
import android.view.Gravity;
import android.widget.EditText;
import android.widget.Toast;

public final class CustomInstructionsSheet {

    private CustomInstructionsSheet() { }

    public static void show(Activity act) {
        if (act == null || act.isFinishing()) return;
        EditText input = new EditText(act);
        input.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_MULTI_LINE);
        input.setMinLines(8);
        input.setMaxLines(16);
        input.setGravity(Gravity.TOP);
        input.setHint(AppLocale.t(act,
                "Write your standing instructions, preferred style, tools and project rules…",
                "اكتب التعليمات الدائمة والأسلوب والمزوّدات وقواعد المشروع…"));
        String current = Stores.setting(act, CustomInstructions.STORE_KEY);
        input.setText(current);
        input.setSelection(input.length());
        ThemeWrapper.dialog(act)
                .setTitle(AppLocale.t(act, "Custom instructions & memory", "التعليمات المخصصة والذاكرة"))
                .setMessage(AppLocale.t(act,
                        "These instructions are added to your chats. Corrections and preferences are kept in local memory; secrets are never saved.",
                        "تُضاف هذه التعليمات إلى محادثاتك. تُحفظ التصحيحات والتفضيلات في الذاكرة المحلية ولا تُحفظ الأسرار."))
                .setView(input)
                .setPositiveButton(AppLocale.t(act, "Save", "حفظ"), (d, w) -> {
                    Stores.setSetting(act, CustomInstructions.STORE_KEY, CustomInstructions.normalize(input.getText().toString()));
                    Toast.makeText(act, AppLocale.t(act, "Saved", "تم الحفظ"), Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton(AppLocale.t(act, "Clear", "مسح"), (d, w) -> {
                    Stores.setSetting(act, CustomInstructions.STORE_KEY, "");
                    Toast.makeText(act, AppLocale.t(act, "Cleared", "تم المسح"), Toast.LENGTH_SHORT).show();
                })
                .setNeutralButton(R.string.close, null)
                .show();
    }
}
