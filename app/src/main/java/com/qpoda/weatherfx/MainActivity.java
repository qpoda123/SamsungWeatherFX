package com.qpoda.weatherfx;

import android.app.Activity;
import android.content.Context;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

public class MainActivity extends Activity {
    private static final String[] EFFECTS = {
            "Real weather (off)",
            "Sunny", "Mostly sunny", "Partly sunny",
            "Cloudy", "Mostly cloudy", "Fog",
            "Rain", "Heavy rain", "Shower", "Partly sunny + shower", "Mostly cloudy + shower",
            "Thunder", "Rain + thunder", "Partly sunny + thunder",
            "Snow", "Heavy snow", "Mostly cloudy + snow",
            "Flurries", "Partly sunny + flurries", "Mostly cloudy + flurries",
            "Rain + snow", "Rain + sleet", "Hail", "Ice",
            "Hot", "Cold", "Windy", "Dust", "Hurricane"};
    private static final int[] CODES = {
            -1,
            0, 24, 1,
            2, 25, 3,
            4, 21, 5, 7, 6,
            8, 20, 9,
            13, 28, 14,
            10, 12, 11,
            15, 26, 27, 16,
            17, 18, 19, 22, 23};
    private static final String[] TIMES = {"Real time (off)", "Day", "Night", "Sunrise", "Sunset"};
    private static final String[] TIME_IDS = {"", "DAY", "NIGHT", "SUNRISE", "SUNSET"};

    @Override
    @SuppressWarnings("deprecation")
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setFitsSystemWindows(true);
        int pad = (int) (20 * getResources().getDisplayMetrics().density);
        root.setPadding(pad, pad, pad, pad);
        setContentView(root);

        final SharedPreferences prefs;
        try {
            prefs = getSharedPreferences("settings", Context.MODE_WORLD_READABLE);
        } catch (SecurityException e) {
            label(root, "Enable this module in LSPosed (scope: Weather), then reopen the app.");
            return;
        }

        label(root, "Effect");
        final Spinner effect = spinner(root, EFFECTS);
        for (int i = 0; i < CODES.length; i++)
            if (CODES[i] == prefs.getInt("code", -1)) effect.setSelection(i);

        label(root, "Time of day");
        final Spinner time = spinner(root, TIMES);
        for (int i = 0; i < TIME_IDS.length; i++)
            if (TIME_IDS[i].equals(prefs.getString("time", ""))) time.setSelection(i);

        Button apply = new Button(this);
        apply.setText("Apply and restart Weather");
        root.addView(apply);
        apply.setOnClickListener(v -> {
            boolean ok = prefs.edit()
                    .putInt("code", CODES[effect.getSelectedItemPosition()])
                    .putString("time", TIME_IDS[time.getSelectedItemPosition()])
                    .commit();
            if (!ok) { toast("Could not save"); return; }
            new Thread(() -> {
                int exit = -1;
                try {
                    exit = new ProcessBuilder("su", "-c",
                            "am force-stop com.sec.android.daemonapp && "
                            + "monkey -p com.sec.android.daemonapp -c android.intent.category.LAUNCHER 1")
                            .redirectErrorStream(true)
                            .redirectOutput(new java.io.File("/dev/null"))
                            .start().waitFor();
                } catch (Exception ignored) { }
                if (exit != 0) runOnUiThread(() ->
                        toast("Saved. Force stop Weather and open it again."));
            }).start();
        });
    }

    private void label(LinearLayout root, String s) {
        TextView t = new TextView(this);
        t.setText(s);
        t.setTextSize(16);
        root.addView(t);
    }

    private Spinner spinner(LinearLayout root, String[] items) {
        Spinner s = new Spinner(this);
        ArrayAdapter<String> a = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, items);
        a.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        s.setAdapter(a);
        int h = (int) (56 * getResources().getDisplayMetrics().density);
        root.addView(s, new LinearLayout.LayoutParams(-1, h));
        return s;
    }

    private void toast(String s) {
        Toast.makeText(this, s, Toast.LENGTH_LONG).show();
    }
}
