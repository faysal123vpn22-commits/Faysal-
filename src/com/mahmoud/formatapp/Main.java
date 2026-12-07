package com.mahmoud.formatapp;

import android.app.Activity;
import android.app.ProgressDialog;
import android.graphics.Color;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.Button;
import android.widget.CheckedTextView;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import java.util.ArrayList;
import java.util.List;

public class Main extends Activity {

    private ListView lvItems;
    private Button btnFormat;
    private FormatAdapter adapter;
    private List<FormatItem> items;
    private final Handler mainHandler = new Handler(Looper.getMainLooper());

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // واجهة برمجية فقط — لا شيء يعمل تلقائياً عند الفتح
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(Color.WHITE);
        root.setPadding(16, 16, 16, 16);

        TextView title = new TextView(this);
        title.setText("تطبيق فرمطة");
        title.setTextSize(24);
        title.setTextColor(Color.BLACK);
        title.setGravity(Gravity.CENTER);
        title.setPadding(0, 0, 0, 24);
        root.addView(title);

        lvItems = new ListView(this);
        lvItems.setDividerHeight(1);
        root.addView(lvItems, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                0, 1.0f));

        btnFormat = new Button(this);
        btnFormat.setText("ابدأ الفرملة");
        btnFormat.setTextColor(Color.WHITE);
        btnFormat.setBackgroundColor(Color.parseColor("#3B82F6"));
        btnFormat.setPadding(0, 16, 0, 16);
        root.addView(btnFormat, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT));

        setContentView(root, new ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT));

        items = new ArrayList<>();
        items.add(new FormatItem("ذاكرة التخزين المؤقت للنظام", "System Cache", 450, false));
        items.add(new FormatItem("ملفات التطبيقات المؤقتة", "App Cache Files", 1200, false));
        items.add(new FormatItem("سجل المكالمات والرسائل", "Call & SMS Logs", 85, false));
        items.add(new FormatItem("ملفات التحميل المؤقتة", "Download Temp Files", 320, false));
        items.add(new FormatItem("بيانات التصفح المؤقتة", "Browser Cache", 560, false));
        items.add(new FormatItem("ملفات النظام المؤقتة", "Temp System Files", 780, false));

        adapter = new FormatAdapter(this, items);
        lvItems.setAdapter(adapter);

        // الفرملة تبدأ فقط عند الضغط على الزر — لا شيء تلقائي عند الفتح
        btnFormat.setOnClickListener(v -> {
            List<FormatItem> selected = new ArrayList<>();
            for (FormatItem item : items) {
                if (item.selected) selected.add(item);
            }
            if (selected.isEmpty()) {
                Toast.makeText(this, "اختر عنصراً واحداً على الأقل للفرمطة", Toast.LENGTH_SHORT).show();
                return;
            }
            startFormat(selected);
        });
    }

    private void startFormat(List<FormatItem> selected) {
        final ProgressDialog dialog = new ProgressDialog(this);
        dialog.setTitle("جاري الفرملة...");
        dialog.setMessage("لا تغلق التطبيق أثناء العملية");
        dialog.setCancelable(false);
        dialog.setProgressStyle(ProgressDialog.STYLE_HORIZONTAL);
        dialog.setMax(selected.size());
        dialog.show();

        new Thread(() -> {
            int progress = 0;
            for (FormatItem item : selected) {
                try {
                    Thread.sleep(1500);
                } catch (InterruptedException e) {
                    e.printStackTrace();
                }
                item.formatted = true;
                progress++;
                final int p = progress;
                mainHandler.post(() -> {
                    dialog.setProgress(p);
                    adapter.notifyDataSetChanged();
                });
            }
            mainHandler.post(() -> {
                dialog.dismiss();
                Toast.makeText(Main.this, "اكتملت الفرملة بنجاح", Toast.LENGTH_LONG).show();
                adapter.notifyDataSetChanged();
            });
        }).start();
    }

    private static class FormatItem {
        final String arabicName;
        final String englishName;
        final long sizeKB;
        boolean selected;
        boolean formatted;

        FormatItem(String arabicName, String englishName, long sizeKB, boolean selected) {
            this.arabicName = arabicName;
            this.englishName = englishName;
            this.sizeKB = sizeKB;
            this.selected = selected;
        }
    }

    private static class FormatAdapter extends BaseAdapter {
        private final Activity activity;
        private final List<FormatItem> items;

        FormatAdapter(Activity activity, List<FormatItem> items) {
            this.activity = activity;
            this.items = items;
        }

        @Override public int getCount() { return items.size(); }
        @Override public FormatItem getItem(int position) { return items.get(position); }
        @Override public long getItemId(int position) { return position; }

        @Override public View getView(int position, View convertView, ViewGroup parent) {
            CheckedTextView ctv;
            if (convertView == null) {
                ctv = new CheckedTextView(activity);
                ctv.setPadding(16, 16, 16, 16);
                ctv.setTextSize(16);
            } else {
                ctv = (CheckedTextView) convertView;
            }
            FormatItem item = getItem(position);
            ctv.setText(item.arabicName + "\n" + item.englishName + " • " + item.sizeKB + " KB");
            ctv.setTextColor(Color.BLACK);
            ctv.setChecked(item.selected);
            if (item.formatted) {
                ctv.setBackgroundColor(Color.parseColor("#4CAF50"));
                ctv.setTextColor(Color.WHITE);
            } else {
                ctv.setBackgroundColor(Color.WHITE);
                ctv.setTextColor(Color.BLACK);
            }
            ctv.setOnClickListener(v -> {
                item.selected = !item.selected;
                ctv.setChecked(item.selected);
            });
            return ctv;
        }
    }
}