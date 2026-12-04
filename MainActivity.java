package com.visiondz.gamebooster;

import android.app.Activity;
import android.os.Bundle;
import android.os.Debug;
import android.app.ActivityManager;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.os.BatteryManager;
import android.provider.Settings;
import android.graphics.Color;
import android.graphics.Typeface;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import java.util.Locale;

public class MainActivity extends Activity {
    private TextView ramValue, tempValue, statusValue;
    private int bg = Color.rgb(8, 13, 24), panel = Color.rgb(19, 29, 46), cyan = Color.rgb(53, 201, 255);

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        getWindow().setStatusBarColor(bg);
        getWindow().setNavigationBarColor(bg);
        buildUi();
        refreshStats();
    }

    private void buildUi() {
        ScrollView scroll = new ScrollView(this);
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(20), dp(28), dp(20), dp(24));
        root.setBackgroundColor(bg);
        scroll.addView(root);

        TextView brand = new TextView(this);
        brand.setText("VISION\nGAME BOOSTER");
        brand.setTextColor(cyan); brand.setTextSize(27); brand.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        brand.setGravity(Gravity.CENTER); brand.setLetterSpacing(0.08f);
        root.addView(brand, matchWrap());

        TextView subtitle = new TextView(this);
        subtitle.setText("مساعد مراقبة أداء الألعاب"); subtitle.setTextColor(Color.LTGRAY);
        subtitle.setTextSize(15); subtitle.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams sp = matchWrap(); sp.bottomMargin = dp(24); root.addView(subtitle, sp);

        ramValue = addMetric(root, "استهلاك الذاكرة RAM", "جارٍ القياس...");
        tempValue = addMetric(root, "حرارة البطارية", "جارٍ القياس...");
        statusValue = addMetric(root, "حالة التطبيق", "جاهز لمراقبة الأداء");

        Button refresh = makeButton("تحديث القياسات");
        refresh.setOnClickListener(v -> refreshStats()); root.addView(refresh, buttonParams());

        Button battery = makeButton("فتح إعدادات البطارية");
        battery.setOnClickListener(v -> {
            try { startActivity(new Intent(Settings.ACTION_BATTERY_SAVER_SETTINGS)); }
            catch (Exception e) { startActivity(new Intent(Settings.ACTION_SETTINGS)); }
        }); root.addView(battery, buttonParams());

        TextView note = new TextView(this);
        note.setText("ملاحظة: أندرويد لا يسمح لهذا التطبيق بزيادة قوة المعالج أو إغلاق تطبيقات أخرى قسراً. التطبيق يعرض القياسات ويوجهك إلى إعدادات النظام؛ ولا يضمن زيادة FPS.");
        note.setTextColor(Color.rgb(180, 193, 211)); note.setTextSize(12); note.setGravity(Gravity.CENTER);
        note.setPadding(dp(8), dp(20), dp(8), dp(4)); root.addView(note, matchWrap());
        setContentView(scroll);
    }

    private TextView addMetric(LinearLayout root, String title, String value) {
        LinearLayout card = new LinearLayout(this); card.setOrientation(LinearLayout.VERTICAL);
        card.setPadding(dp(16), dp(14), dp(16), dp(14)); card.setBackgroundColor(panel);
        LinearLayout.LayoutParams cp = matchWrap(); cp.bottomMargin = dp(12); root.addView(card, cp);
        TextView t = new TextView(this); t.setText(title); t.setTextColor(Color.LTGRAY); t.setTextSize(14); card.addView(t);
        TextView v = new TextView(this); v.setText(value); v.setTextColor(Color.WHITE); v.setTextSize(21); v.setTypeface(null, Typeface.BOLD);
        LinearLayout.LayoutParams vp = matchWrap(); vp.topMargin = dp(7); card.addView(v, vp);
        if (title.contains("RAM")) ramValue = v;
        if (title.contains("حرارة")) tempValue = v;
        if (title.contains("حالة")) statusValue = v;
        return v;
    }

    private void refreshStats() {
        ActivityManager.MemoryInfo mi = new ActivityManager.MemoryInfo();
        ((ActivityManager)getSystemService(Context.ACTIVITY_SERVICE)).getMemoryInfo(mi);
        double total = mi.totalMem / 1073741824.0;
        double used = (mi.totalMem - mi.availMem) / 1073741824.0;
        ramValue.setText(String.format(Locale.getDefault(), "%.1f / %.1f GB مستخدمة", used, total));
        Intent battery = registerReceiver(null, new IntentFilter(Intent.ACTION_BATTERY_CHANGED));
        if (battery != null) {
            int tenths = battery.getIntExtra(BatteryManager.EXTRA_TEMPERATURE, -1);
            tempValue.setText(tenths >= 0 ? String.format(Locale.getDefault(), "%.1f °C", tenths / 10.0) : "غير متاحة");
        } else tempValue.setText("غير متاحة");
        statusValue.setText(mi.lowMemory ? "الذاكرة منخفضة" : "الذاكرة متاحة بشكل طبيعي");
    }

    private Button makeButton(String text) {
        Button b = new Button(this); b.setText(text); b.setTextColor(Color.WHITE); b.setAllCaps(false);
        b.setBackgroundTintList(android.content.res.ColorStateList.valueOf(Color.rgb(20, 112, 160)));
        return b;
    }
    private LinearLayout.LayoutParams matchWrap() { return new LinearLayout.LayoutParams(-1, -2); }
    private LinearLayout.LayoutParams buttonParams() { LinearLayout.LayoutParams p = matchWrap(); p.topMargin = dp(8); return p; }
    private int dp(int n) { return (int)(n * getResources().getDisplayMetrics().density + 0.5f); }
}
