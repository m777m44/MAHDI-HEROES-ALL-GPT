package com.heroes.gpt;

import android.app.Activity;
import android.content.Context;
import android.print.PrintAttributes;
import android.print.PrintDocumentAdapter;
import android.print.PrintManager;
import android.webkit.WebView;
import android.webkit.WebViewClient;

/** v87.0: تصدير PDF عبر نظام الطباعة — بلا أي مكتبة خارجية. */
final class PdfExport {

    private PdfExport() { }

    /** يفتح حوار «حفظ كـPDF» لمحتوى HTML. */
    static boolean print(final Activity act, String html, String jobName) {
        if (act == null || html == null) return false;
        try {
            final WebView wv = new WebView(act);
            wv.setWebViewClient(new WebViewClient() {
                @Override public void onPageFinished(WebView view, String url) {
                    try {
                        PrintManager pm = (PrintManager) act.getSystemService(Context.PRINT_SERVICE);
                        if (pm == null) return;
                        String name = (jobName == null || jobName.trim().isEmpty())
                                ? "HEROES" : jobName.trim();
                        PrintDocumentAdapter adapter = view.createPrintDocumentAdapter(name);
                        pm.print(name, adapter, new PrintAttributes.Builder()
                                .setMediaSize(PrintAttributes.MediaSize.ISO_A4)
                                .setMinMargins(PrintAttributes.Margins.NO_MARGINS)
                                .build());
                        Events.state("pdf print " + name);
                    } catch (Throwable ignored) { }
                }
            });
            wv.loadDataWithBaseURL(null, html, "text/html", "UTF-8", null);
            return true;
        } catch (Throwable t) { return false; }
    }

    /** يصدّر محادثة كـPDF. */
    static boolean printChat(Activity act, String title, String body) {
        String html = Exporter.render(Exporter.HTML, title, body, System.currentTimeMillis());
        return print(act, html, Exporter.safeName(title));
    }

    static boolean available(Context c) {
        try {
            return c.getSystemService(Context.PRINT_SERVICE) != null;
        } catch (Throwable t) { return false; }
    }
}
