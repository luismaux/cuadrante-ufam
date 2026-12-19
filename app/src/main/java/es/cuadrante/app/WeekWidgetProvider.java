package es.cuadrante.app;

import android.app.PendingIntent;
import android.appwidget.AppWidgetManager;
import android.appwidget.AppWidgetProvider;
import android.content.Context;
import android.content.Intent;
import android.graphics.Color;
import android.widget.RemoteViews;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.Calendar;
import java.util.Locale;

public class WeekWidgetProvider extends AppWidgetProvider {

    private static final String[] WD = {"DOM", "LUN", "MAR", "MIE", "JUE", "VIE", "SAB"};

    private static final int[] WD_IDS = {R.id.wd0, R.id.wd1, R.id.wd2, R.id.wd3, R.id.wd4, R.id.wd5, R.id.wd6};
    private static final int[] CELL_IDS = {R.id.cell0, R.id.cell1, R.id.cell2, R.id.cell3, R.id.cell4, R.id.cell5, R.id.cell6};
    private static final int[] NUM_IDS = {R.id.num0, R.id.num1, R.id.num2, R.id.num3, R.id.num4, R.id.num5, R.id.num6};
    private static final int[] CODE_IDS = {R.id.code0, R.id.code1, R.id.code2, R.id.code3, R.id.code4, R.id.code5, R.id.code6};
    private static final int[] NOTE_IDS = {R.id.note0, R.id.note1, R.id.note2, R.id.note3, R.id.note4, R.id.note5, R.id.note6};

    @Override
    public void onUpdate(Context ctx, AppWidgetManager mgr, int[] ids) {
        for (int id : ids) {
            render(ctx, mgr, id);
        }
    }

    static void render(Context ctx, AppWidgetManager mgr, int widgetId) {
        RemoteViews rv = new RemoteViews(ctx.getPackageName(), R.layout.widget_week);

        // Al tocar el widget se abre la app.
        Intent open = new Intent(ctx, MainActivity.class);
        PendingIntent pi = PendingIntent.getActivity(ctx, 0, open,
            PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
        rv.setOnClickPendingIntent(R.id.root, pi);

        JSONArray days = null;
        try {
            String raw = WidgetStore.load(ctx);
            if (raw != null) days = new JSONObject(raw).getJSONArray("days");
        } catch (Exception ignored) { }

        // Fecha de hoy en el mismo formato que usa la web (AAAA-MM-DD).
        Calendar c = Calendar.getInstance();
        String today = String.format(Locale.US, "%04d-%02d-%02d",
            c.get(Calendar.YEAR), c.get(Calendar.MONTH) + 1, c.get(Calendar.DAY_OF_MONTH));

        // Primer día guardado que sea hoy o posterior.
        int start = -1;
        if (days != null) {
            for (int i = 0; i < days.length(); i++) {
                JSONObject d = days.optJSONObject(i);
                if (d != null && d.optString("ds", "").compareTo(today) >= 0) {
                    start = i;
                    break;
                }
            }
        }

        for (int k = 0; k < 7; k++) {
            JSONObject d = (start >= 0 && start + k < days.length()) ? days.optJSONObject(start + k) : null;

            if (d == null) {
                rv.setTextViewText(WD_IDS[k], "");
                rv.setTextViewText(NUM_IDS[k], "");
                rv.setTextViewText(CODE_IDS[k], k == 0 ? "Abre la app" : "");
                rv.setTextViewText(NOTE_IDS[k], "");
                rv.setInt(WD_IDS[k], "setBackgroundColor", Color.TRANSPARENT);
                rv.setInt(CELL_IDS[k], "setBackgroundColor", Color.TRANSPARENT);
                continue;
            }

            boolean isToday = d.optString("ds", "").equals(today);
            boolean off = d.optBoolean("off", false);
            String code = d.optString("code", "");
            String note = d.optString("note", "");
            String color = d.optString("color", "");

            rv.setTextViewText(WD_IDS[k], isToday ? "HOY" : WD[d.optInt("wd", 0) % 7]);
            rv.setTextColor(WD_IDS[k], isToday ? Color.parseColor("#C8102E") : Color.parseColor("#1F2A44"));
            rv.setInt(WD_IDS[k], "setBackgroundColor",
                isToday ? Color.parseColor("#FFE4E6") : Color.parseColor("#E1E8F0"));

            rv.setTextViewText(NUM_IDS[k], String.valueOf(d.optInt("d", 0)));
            rv.setTextColor(NUM_IDS[k], off ? Color.parseColor("#E00000") : Color.parseColor("#14213D"));

            rv.setTextViewText(CODE_IDS[k], code);

            String noteText = note.isEmpty() ? "" : ("\u2709 " + note);
            rv.setTextViewText(NOTE_IDS[k], noteText);

            int bg;
            try {
                if (!color.isEmpty()) bg = Color.parseColor(color);
                else bg = off ? Color.parseColor("#E6E9ED") : Color.parseColor("#F3F4F6");
            } catch (Exception e) {
                bg = Color.parseColor("#F3F4F6");
            }
            rv.setInt(CELL_IDS[k], "setBackgroundColor", bg);
        }

        mgr.updateAppWidget(widgetId, rv);
    }
}
