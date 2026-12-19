package es.cuadrante.app;

import android.content.Context;
import android.content.SharedPreferences;

/** Guarda los datos que la web entrega al widget. */
final class WidgetStore {
    private static final String PREFS = "cuadrante_widget";
    private static final String KEY = "data";

    private WidgetStore() {}

    static void save(Context c, String json) {
        SharedPreferences p = c.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
        p.edit().putString(KEY, json).apply();
    }

    static String load(Context c) {
        return c.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getString(KEY, null);
    }
}
