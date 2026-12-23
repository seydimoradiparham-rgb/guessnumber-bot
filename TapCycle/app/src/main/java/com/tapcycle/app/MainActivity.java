package com.tapcycle.app;

import android.app.*;import android.os.*;import android.content.*;import android.provider.Settings;import android.view.*;import android.widget.*;import android.graphics.Color;

public class MainActivity extends Activity {
 @Override public void onCreate(Bundle b){super.onCreate(b); LinearLayout root=new LinearLayout(this);root.setOrientation(1);root.setPadding(28,36,28,28);root.setBackgroundColor(Color.rgb(10,20,34));
 TextView title=new TextView(this);title.setText("TapCycle");title.setTextColor(Color.WHITE);title.setTextSize(30);title.setGravity(17);root.addView(title,new LinearLayout.LayoutParams(-1,90));
 TextView info=new TextView(this);info.setText("چرخه لمس دکمه راست: ۱۰۰ میلی‌ثانیه فشار + ۲۰۰ میلی‌ثانیه رهاسازی\\n\\nبرای شروع، در بازی دکمه چپ را خودت نگه دار؛ سپس کنترل شناور را بزن. دکمه‌های ولوم بالا و پایین چرخه را متوقف می‌کنند.");info.setTextColor(Color.LTGRAY);info.setTextSize(17);root.addView(info);
 Button access=new Button(this);access.setText("فعال‌سازی سرویس دسترس‌پذیری");access.setOnClickListener(v->startActivity(new Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)));root.addView(access);
 Button overlay=new Button(this);overlay.setText("باز کردن کنترل شناور");overlay.setOnClickListener(v->{if(!TapAccessibilityService.isEnabled(this)){Toast.makeText(this,"اول سرویس را در تنظیمات فعال کن",Toast.LENGTH_LONG).show();startActivity(new Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS));}else{TapAccessibilityService.showOverlay=true;Toast.makeText(this,"کنترل شناور روی صفحه ظاهر می‌شود",Toast.LENGTH_SHORT).show();}});root.addView(overlay);
 TextView note=new TextView(this);note.setText("نکته: اندروید لمس هم‌زمانِ نگه‌داشته‌شده و ضربه‌های خودکار را در همه دستگاه‌ها از طریق Accessibility پشتیبانی نمی‌کند؛ به همین دلیل نگه‌داشتن چپ دستی است.");note.setTextColor(0xff9bb6d0);note.setTextSize(13);note.setPadding(0,24,0,0);root.addView(note);setContentView(root); }
}