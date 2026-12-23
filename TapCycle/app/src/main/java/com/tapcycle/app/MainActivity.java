package com.tapcycle.app;

import android.app.*;
import android.os.*;
import android.content.*;
import android.provider.Settings;
import android.view.*;
import android.widget.*;
import android.graphics.Color;

public class MainActivity extends Activity {
    @Override
    public void onCreate(Bundle b) {
        super.onCreate(b);
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(1);
        root.setPadding(28, 36, 28, 28);
        root.setBackgroundColor(Color.rgb(10, 20, 34));

        TextView title = new TextView(this);
        title.setText("TapCycle");
        title.setTextColor(Color.WHITE);
        title.setTextSize(30);
        title.setGravity(Gravity.CENTER);
        root.addView(title, new LinearLayout.LayoutParams(-1, 90));

        TextView info = new TextView(this);
        info.setText("چرخه خودکار دو دکمه:\n\nدکمه چپ: پیوسته نگه داشته می‌شود.\nدکمه راست: ۱۰۰ میلی‌ثانیه لمس + ۲۰۰ میلی‌ثانیه فاصله.\n\nبرای شروع، کنترل شناور را بزن. با دکمه شناور یا کلیدهای ولوم چرخه متوقف می‌شود.");
        info.setTextColor(Color.LTGRAY);
        info.setTextSize(17);
        root.addView(info);

        Button access = new Button(this);
        access.setText("فعال‌سازی سرویس دسترس‌پذیری");
        access.setOnClickListener(v -> startActivity(new Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)));
        root.addView(access);

        TextView note = new TextView(this);
        note.setText("در شروع، محل لمس چپ و راست به‌ترتیب در ۱۴٪ و ۸۶٪ عرض صفحه و در ۸۸٪ ارتفاع صفحه است.");
        note.setTextColor(0xff9bb6d0);
        note.setTextSize(13);
        note.setPadding(0, 24, 0, 0);
        root.addView(note);

        setContentView(root);
    }
}