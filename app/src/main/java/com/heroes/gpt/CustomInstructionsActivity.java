package com.heroes.gpt;

import android.app.Activity;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.text.InputType;
import android.view.Gravity;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import java.io.InputStream;

public class CustomInstructionsActivity extends Activity {

    private static final int REQ_IMPORT = 7301;
    private EditText input;
    private TextView status;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        CrashCatcher.install(this);
        setTitle(AppLocale.t(this, "Custom instructions & memory", "التعليمات المخصصة والذاكرة"));

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        int pad = BuddyTheme.dp(this, 16);
        root.setPadding(pad, pad, pad, pad);
        root.setBackgroundColor(BuddyTheme.bg(this));
        setContentView(root);

        input = new EditText(this);
        input.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_MULTI_LINE
                | InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS);
        input.setMinLines(12);
        input.setGravity(Gravity.TOP);
        input.setBackgroundResource(R.drawable.bg_search_field);
        input.setTextColor(BuddyTheme.text(this));
        input.setHintTextColor(BuddyTheme.textFaint(this));
        input.setPadding(pad, pad, pad, pad);
        input.setHint(AppLocale.t(this,
                "Write your standing instructions, persona, tools and project rules…",
                "اكتب التعليمات الدائمة والشخصية والأدوات وقواعد المشروع…"));
        input.setText(Stores.setting(this, CustomInstructions.STORE_KEY));
        input.setSelection(input.length());
        root.addView(input, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));

        status = new TextView(this);
        status.setTextColor(BuddyTheme.textDim(this));
        status.setText(AppLocale.t(this,
                "Up to " + CustomInstructions.MAX_CHARS + " characters. Text files (UTF-8/UTF-16); secrets are never saved.",
                "حتى " + CustomInstructions.MAX_CHARS + " حرفًا. ملفات نصية UTF-8/UTF-16؛ لا تُحفظ الأسرار."));
        root.addView(status);

        root.addView(button(AppLocale.t(this, "Save", "حفظ"), v -> save()));
        root.addView(button(AppLocale.t(this, "Import any text file", "استيراد أي ملف نصي"), v -> importText()));
        root.addView(button(AppLocale.t(this, "Clear", "مسح"), v -> clear()));
        root.addView(button(getString(R.string.close), v -> finish()));
    }

    private Button button(String label, android.view.View.OnClickListener listener) {
        Button button = new Button(this);
        button.setText(label);
        button.setOnClickListener(listener);
        return button;
    }

    private void save() {
        String raw = input.getText().toString();
        if (LongMemory.looksSecret(raw)) {
            input.setError(AppLocale.t(this, "Possible secrets are not allowed.", "لا يُسمح بالأسرار المحتملة."));
            return;
        }
        boolean truncated = raw.length() > CustomInstructions.MAX_CHARS;
        String normalized = CustomInstructions.normalize(raw);
        Stores.setSetting(this, CustomInstructions.STORE_KEY, normalized);
        input.setText(normalized);
        input.setSelection(input.length());
        status.setText(AppLocale.t(this,
                truncated ? "Saved with truncation to " + CustomInstructions.MAX_CHARS + " characters."
                        : "Saved. Instructions apply to all agents and models.",
                truncated ? "حُفظ مع الاقتصار على " + CustomInstructions.MAX_CHARS + " حرفًا."
                        : "حُفظ. تُطبق التعليمات على جميع الوكلاء والنماذج."));
        Toast.makeText(this, AppLocale.t(this, "Saved", "تم الحفظ"), Toast.LENGTH_SHORT).show();
    }

    private void clear() {
        Stores.setSetting(this, CustomInstructions.STORE_KEY, "");
        input.setText("");
        status.setText(AppLocale.t(this, "Cleared", "تم المسح"));
    }

    private void importText() {
        try {
            Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT);
            intent.setType("*/*");
            intent.addCategory(Intent.CATEGORY_OPENABLE);
            intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION | Intent.FLAG_GRANT_PERSISTABLE_URI_PERMISSION);
            startActivityForResult(intent, REQ_IMPORT);
        } catch (Throwable error) {
            Toast.makeText(this, AppLocale.t(this, "Unable to open the file picker.", "تعذّر فتح اختيار الملف."),
                    Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode != REQ_IMPORT || resultCode != RESULT_OK || data == null || data.getData() == null) return;
        Uri uri = data.getData();
        try {
            int flags = data.getFlags() & Intent.FLAG_GRANT_READ_URI_PERMISSION;
            if ((data.getFlags() & Intent.FLAG_GRANT_PERSISTABLE_URI_PERMISSION) != 0) {
                getContentResolver().takePersistableUriPermission(uri, flags);
            }
        } catch (Throwable ignored) { }
        new Thread(() -> {
            try (InputStream in = getContentResolver().openInputStream(uri)) {
                CustomInstructions.TextImport result = CustomInstructions.readText(in);
                runOnUiThread(() -> {
                    if (!result.error.isEmpty()) {
                        status.setText(result.error);
                        Toast.makeText(this, result.error, Toast.LENGTH_LONG).show();
                        return;
                    }
                    input.setText(result.text);
                    input.setSelection(input.length());
                    status.setText(result.truncated
                            ? AppLocale.t(this, "Imported with truncation; review before saving.",
                            "تم الاستيراد مع اقتصار؛ راجع قبل الحفظ.")
                            : AppLocale.t(this, "Imported. Review and tap Save.", "تم الاستيراد. راجع ثم اضغط حفظ."));
                });
            } catch (Exception error) {
                runOnUiThread(() -> status.setText(error.getMessage() == null
                        ? AppLocale.t(this, "Unable to read the file.", "تعذّر قراءة الملف.")
                        : error.getMessage()));
            }
        }, "heroes-custom-instructions-import").start();
    }
}
