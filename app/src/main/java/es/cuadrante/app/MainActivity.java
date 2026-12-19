package es.cuadrante.app;

import android.app.Activity;
import android.appwidget.AppWidgetManager;
import android.content.ComponentName;
import android.content.Intent;
import android.graphics.Color;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.webkit.JavascriptInterface;
import android.webkit.WebChromeClient;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.TextView;

public class MainActivity extends Activity {

    private WebView web;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        String url = getString(R.string.app_url);
        if (url.contains("CAMBIA")) {
            TextView t = new TextView(this);
            t.setText("Falta poner la dirección de tu web en app/src/main/res/values/strings.xml (app_url).");
            t.setPadding(40, 80, 40, 40);
            t.setTextSize(18);
            setContentView(t);
            return;
        }

        web = new WebView(this);
        web.setBackgroundColor(Color.parseColor("#F5F6F8"));
        setContentView(web);

        WebSettings s = web.getSettings();
        s.setJavaScriptEnabled(true);
        s.setDomStorageEnabled(true);
        s.setDatabaseEnabled(true);
        s.setMediaPlaybackRequiresUserGesture(false);

        final String host = Uri.parse(url).getHost();
        web.setWebChromeClient(new WebChromeClient());
        web.setWebViewClient(new WebViewClient() {
            @Override
            public boolean shouldOverrideUrlLoading(WebView view, android.webkit.WebResourceRequest req) {
                Uri u = req.getUrl();
                String h = u.getHost();
                if (h != null && host != null && (h.equals(host) || h.endsWith(".firebaseapp.com"))) {
                    return false;
                }
                try {
                    startActivity(new Intent(Intent.ACTION_VIEW, u));
                } catch (Exception ignored) { }
                return true;
            }
        });
        web.addJavascriptInterface(new Bridge(), "CuadranteAndroid");

        if (savedInstanceState != null) {
            web.restoreState(savedInstanceState);
        } else {
            web.loadUrl(url);
        }
    }

    /** Lo que la web puede llamar desde JavaScript. */
    private class Bridge {
        @JavascriptInterface
        public void update(String json) {
            WidgetStore.save(getApplicationContext(), json);
            AppWidgetManager m = AppWidgetManager.getInstance(getApplicationContext());
            int[] ids = m.getAppWidgetIds(new ComponentName(getApplicationContext(), WeekWidgetProvider.class));
            for (int id : ids) {
                WeekWidgetProvider.render(getApplicationContext(), m, id);
            }
        }

        @JavascriptInterface
        public void exit() {
            runOnUiThread(new Runnable() {
                @Override
                public void run() {
                    finish();
                }
            });
        }
    }

    @Override
    public void onBackPressed() {
        if (web == null) {
            super.onBackPressed();
            return;
        }
        // La web muestra "¿Salir del cuadrante?"; si no está disponible, se sale directamente.
        web.evaluateJavascript(
            "(function(){if(typeof exitApp==='function'){exitApp();return 'ok'}return 'no'})()",
            value -> {
                if (value == null || !value.contains("ok")) {
                    finish();
                }
            });
    }

    @Override
    protected void onSaveInstanceState(Bundle out) {
        super.onSaveInstanceState(out);
        if (web != null) web.saveState(out);
    }

    @Override
    protected void onPause() {
        super.onPause();
        if (web != null) web.onPause();
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (web != null) web.onResume();
    }
}
