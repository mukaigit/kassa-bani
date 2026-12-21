package kg.bani.kassa;

import android.app.PendingIntent;
import android.appwidget.AppWidgetManager;
import android.appwidget.AppWidgetProvider;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.widget.RemoteViews;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class KassaWidgetProvider extends AppWidgetProvider {
    private static final String PREF = "kassa_data";
    private static final String ACTION_ADD = "kg.bani.kassa.ADD";

    @Override public void onReceive(Context context, Intent intent) {
        super.onReceive(context, intent);
        if (ACTION_ADD.equals(intent.getAction())) {
            int people = intent.getIntExtra("people", 1);
            SharedPreferences p = context.getSharedPreferences(PREF, Context.MODE_PRIVATE);
            String today = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(new Date());
            String savedDay = p.getString("day", "");
            long todaySum = savedDay.equals(today) ? p.getLong("today", 0) : 0;
            long amount = people * 150L;
            String time = new SimpleDateFormat("HH:mm", Locale.getDefault()).format(new Date());
            p.edit().putString("day", today).putLong("today", todaySum + amount)
                .putLong("total", p.getLong("total", 0) + amount)
                .putString("recent", time + " — " + people + " чел. — " + amount + " сом").apply();
            updateAll(context);
        }
    }

    @Override public void onUpdate(Context context, AppWidgetManager manager, int[] ids) {
        for (int id : ids) updateOne(context, manager, id);
    }

    private static void updateAll(Context c) {
        AppWidgetManager m = AppWidgetManager.getInstance(c);
        int[] ids = m.getAppWidgetIds(new ComponentName(c, KassaWidgetProvider.class));
        for (int id : ids) updateOne(c, m, id);
    }

    private static void updateOne(Context c, AppWidgetManager m, int id) {
        SharedPreferences p = c.getSharedPreferences(PREF, Context.MODE_PRIVATE);
        String today = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(new Date());
        long daySum = p.getString("day", "").equals(today) ? p.getLong("today", 0) : 0;
        RemoteViews v = new RemoteViews(c.getPackageName(), R.layout.kassa_widget);
        v.setTextViewText(R.id.today, "Сегодня: " + daySum + " сом");
        v.setTextViewText(R.id.alltime, "Всего: " + p.getLong("total", 0) + " сом");
        v.setTextViewText(R.id.recent, "Последнее: " + p.getString("recent", "—"));
        int[] buttons = {R.id.b1, R.id.b2, R.id.b3, R.id.b4, R.id.b5, R.id.b6};
        for (int i = 0; i < buttons.length; i++) {
            Intent intent = new Intent(c, KassaWidgetProvider.class).setAction(ACTION_ADD).putExtra("people", i + 1);
            PendingIntent pi = PendingIntent.getBroadcast(c, id * 10 + i + 1, intent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
            v.setOnClickPendingIntent(buttons[i], pi);
        }
        m.updateAppWidget(id, v);
    }
}
