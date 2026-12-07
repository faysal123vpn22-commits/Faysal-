package com.mahmoud.formatapp;

import android.app.Activity;
import android.app.AlertDialog;
import android.app.ProgressDialog;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.Button;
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
        setContentView(R.layout.activity_main);

        lvItems = findViewById(R.id.lvItems);
        btnFormat = findViewById(R.id.btnFormat);

        items = new ArrayList<>();
        items.add(new FormatItem("ذاكرة التخزين المؤقت للنظام", "System Cache", 450, false));
        items.add(new FormatItem("ملفات التطبيقات المؤقتة", "App Cache Files", 1200, false));
        items.add(new FormatItem("سجل المكالمات والرسائل", "Call & SMS Logs", 85, false));
        items.add(new FormatItem("ملفات التحميل المؤقتة", "Download Temp Files", 320, false));
        items.add(new FormatItem("بيانات التصفح المؤقتة", "Browser Cache", 560, false));
        items.add(new FormatItem("ملفات النظام المؤقتة", "Temp System Files", 780, false));

        adapter = new FormatAdapter(this, items);
        lvItems.setAdapter(adapter);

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
        ProgressDialog dialog = new ProgressDialog(this);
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
                mainHandler.post(() -> {
                    dialog.setProgress(progress);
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
            if (convertView == null) {
                convertView = activity.getLayoutInflater().inflate(android.R.layout.simple_list_item_multiple_choice, parent, false);
            }
            FormatItem item = getItem(position);
            TextView text = convertView.findViewById(android.R.id.text1);
            text.setText(item.arabicName + "\n" + item.englishName + " • " + item.sizeKB + " KB");
            text.setTextColor(activity.getResources().getColor(android.R.color.black));
            ((android.widget.CheckedTextView) convertView).setChecked(item.selected);
            if (item.formatted) {
                convertView.setBackgroundColor(activity.getResources().getColor(android.R.color.holo_green_light));
            } else {
                convertView.setBackgroundColor(activity.getResources().getColor(android.R.color.white));
            }
            convertView.setOnClickListener(v -> {
                item.selected = !item.selected;
                ((android.widget.CheckedTextView) convertView).setChecked(item.selected);
            });
            return convertView;
        }
    }
}