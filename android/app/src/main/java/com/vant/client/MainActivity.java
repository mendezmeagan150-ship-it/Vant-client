package com.vant.client;

import android.app.Activity;
import android.os.Bundle;
import android.graphics.Color;
import android.graphics.Typeface;
import android.view.Gravity;
import android.view.View;
import android.widget.*;
import android.content.SharedPreferences;

public class MainActivity extends Activity {
    private final int BG = Color.rgb(13, 15, 21);
    private final int PANEL = Color.rgb(28, 32, 43);
    private final int TEXT = Color.rgb(240, 243, 250);
    private final int MUTED = Color.rgb(155, 164, 183);
    private LinearLayout content;
    private SharedPreferences prefs;

    @Override public void onCreate(Bundle b) {
        super.onCreate(b);
        prefs = getSharedPreferences("vant_settings", MODE_PRIVATE);
        getWindow().setStatusBarColor(BG);
        getWindow().setNavigationBarColor(BG);
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(BG);
        root.setPadding(dp(18), dp(22), dp(18), dp(12));

        TextView brand = label("VANT CLIENT", 27, true, TEXT);
        root.addView(brand);
        TextView sub = label("ANDROID CLIENT CONTROL PANEL", 10, true, MUTED);
        root.addView(sub);

        HorizontalScrollView navScroll = new HorizontalScrollView(this);
        LinearLayout nav = new LinearLayout(this);
        nav.setOrientation(LinearLayout.HORIZONTAL);
        String[] pages = {"HOME","VISUALS","COMBAT","MOVEMENT","WORLD","SERVERS","SETTINGS"};
        for (String page : pages) {
            Button button = smallButton(page);
            nav.addView(button);
            button.setOnClickListener(v -> showPage(page));
        }
        navScroll.addView(nav);
        LinearLayout.LayoutParams navLp = new LinearLayout.LayoutParams(-1, -2);
        navLp.topMargin = dp(16);
        root.addView(navScroll, navLp);

        ScrollView scroller = new ScrollView(this);
        content = new LinearLayout(this);
        content.setOrientation(LinearLayout.VERTICAL);
        content.setPadding(0, dp(12), 0, dp(20));
        scroller.addView(content);
        root.addView(scroller, new LinearLayout.LayoutParams(-1, 0, 1));
        setContentView(root);
        showPage("HOME");
    }

    private void showPage(String page) {
        content.removeAllViews();
        addTitle(page);
        switch (page) {
            case "HOME":
                addCard("Welcome to VANT", "Your Minecraft client control panel. Choose a module above.");
                addCard("Integration status", "UI starter only. Minecraft integration is not connected yet.");
                addCard("Supported targets", "Designed as an Android companion first. Bedrock native integration and Java/Bedrock proxy support are separate stages.");
                break;
            case "VISUALS":
                addCard("FPS UNLOCKER", "These are saved preferences only until native Minecraft integration is implemented.");
                addChoice("FPS target", new String[]{"Device maximum","60 FPS","90 FPS","120 FPS","144 FPS"}, "fps", "Device maximum");
                addSwitch("V-Sync preference", "vsync", false);
                addSwitch("Motion blur preference", "motion_blur", false);
                addSwitch("FPS counter preference", "fps_counter", true);
                addSwitch("HUD editor preference", "hud_editor", false);
                break;
            case "COMBAT":
                addCard("Combat", "Client-side configuration panel. No automatic attacks, server exploits, or permission bypasses are implemented.");
                addSwitch("Show hit feedback", "hit_feedback", true);
                addSwitch("Combat status indicator", "combat_status", true);
                break;
            case "MOVEMENT":
                addCard("Movement", "Settings interface only. Server movement rules remain authoritative.");
                addSwitch("Show movement HUD", "movement_hud", false);
                addSwitch("Show coordinates", "coordinates", true);
                break;
            case "WORLD":
                addCard("World controls", "Only server-authorized commands can change gamemode or grant operator permissions.");
                addSwitch("Show world information", "world_info", true);
                addSwitch("Show inventory status", "inventory_status", true);
                addCard("OP status", "VANT cannot grant itself OP. Ask the server owner to assign permissions.");
                break;
            case "SERVERS":
                addCard("Server profiles", "Save the address and port you want to connect to. Direct Minecraft proxying is not implemented in this starter.");
                addEdit("Server name", "server_name", "My server");
                addEdit("Server address", "server_address", "play.example.net");
                addEdit("Server port", "server_port", "19132");
                addButton("SAVE SERVER PROFILE", () -> Toast.makeText(this, "Server profile saved in VANT.", Toast.LENGTH_SHORT).show());
                break;
            case "SETTINGS":
                addCard("App settings", "VANT client UI preferences are stored locally on this device.");
                addSwitch("Dark interface", "dark_ui", true);
                addCard("Build", "VANT Client source starter 0.2.0");
                break;
        }
    }

    private void addTitle(String s) {
        TextView t = label(s, 20, true, Color.rgb(116, 158, 240));
        t.setPadding(0, dp(8), 0, dp(10));
        content.addView(t);
    }

    private void addCard(String title, String desc) {
        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setPadding(dp(14), dp(12), dp(14), dp(12));
        box.setBackgroundColor(PANEL);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1, -2);
        lp.bottomMargin = dp(9);
        content.addView(box, lp);
        box.addView(label(title, 15, true, TEXT));
        TextView d = label(desc, 12, false, MUTED);
        d.setPadding(0, dp(5), 0, 0);
        box.addView(d);
    }

    private void addSwitch(String title, String key, boolean defaultValue) {
        LinearLayout row = new LinearLayout(this);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(dp(12), dp(7), dp(10), dp(7));
        row.setBackgroundColor(PANEL);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1, -2);
        lp.bottomMargin = dp(6);
        content.addView(row, lp);
        TextView name = label(title, 13, true, TEXT);
        row.addView(name, new LinearLayout.LayoutParams(0, -2, 1));
        Switch sw = new Switch(this);
        sw.setChecked(prefs.getBoolean(key, defaultValue));
        sw.setOnCheckedChangeListener((v, checked) -> prefs.edit().putBoolean(key, checked).apply());
        row.addView(sw);
    }

    private void addChoice(String title, String[] choices, String key, String def) {
        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setPadding(dp(12), dp(10), dp(12), dp(10));
        box.setBackgroundColor(PANEL);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1, -2);
        lp.bottomMargin = dp(8);
        content.addView(box, lp);
        box.addView(label(title, 13, true, TEXT));
        Spinner spinner = new Spinner(this);
        spinner.setAdapter(new ArrayAdapter<String>(this, android.R.layout.simple_spinner_dropdown_item, choices));
        String current = prefs.getString(key, def);
        for (int i=0;i<choices.length;i++) if (choices[i].equals(current)) spinner.setSelection(i);
        spinner.setOnItemSelectedListener(new android.widget.AdapterView.OnItemSelectedListener() {
            public void onNothingSelected(android.widget.AdapterView<?> p) {}
            public void onItemSelected(android.widget.AdapterView<?> p, View v, int pos, long id) {
                prefs.edit().putString(key, choices[pos]).apply();
            }
        });
        box.addView(spinner);
    }

    private void addEdit(String title, String key, String hint) {
        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setPadding(dp(12), dp(8), dp(12), dp(8));
        box.setBackgroundColor(PANEL);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1, -2);
        lp.bottomMargin = dp(6);
        content.addView(box, lp);
        box.addView(label(title, 12, true, TEXT));
        EditText e = new EditText(this);
        e.setSingleLine(true);
        e.setHint(hint);
        e.setText(prefs.getString(key, ""));
        e.setTextColor(TEXT);
        e.setHintTextColor(MUTED);
        box.addView(e);
        e.setOnFocusChangeListener((v, focused) -> {
            if (!focused) prefs.edit().putString(key, e.getText().toString().trim()).apply();
        });
    }

    private void addButton(String title, Runnable action) {
        Button b = smallButton(title);
        content.addView(b);
        b.setOnClickListener(v -> action.run());
    }

    private Button smallButton(String s) {
        Button b = new Button(this);
        b.setText(s);
        b.setTextSize(10);
        return b;
    }

    private TextView label(String s, int size, boolean bold, int color) {
        TextView t = new TextView(this);
        t.setText(s);
        t.setTextSize(size);
        t.setTextColor(color);
        if (bold) t.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        return t;
    }

    private int dp(int n) { return (int)(n * getResources().getDisplayMetrics().density); }
}
        
