package com.my.debts.tracker;

import android.app.AlertDialog;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class MainActivity extends AppCompatActivity {

    private RecordStore store;
    private LinearLayout container;
    private TextView emptyView;
    private TextView totalValue;
    private TextView countValue;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        store = new RecordStore(this);
        container = findViewById(R.id.records_container);
        emptyView = findViewById(R.id.empty_view);
        totalValue = findViewById(R.id.total_value);
        countValue = findViewById(R.id.count_value);

        Button addButton = findViewById(R.id.add_button);
        addButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                showAddDialog();
            }
        });

        render();
    }

    private void render() {
        List<Record> items = store.all();
        container.removeAllViews();
        emptyView.setVisibility(items.isEmpty() ? View.VISIBLE : View.GONE);

        double total = 0;
        LayoutInflater inflater = LayoutInflater.from(this);

        for (final Record record : items) {
            total += record.value;
            View row = inflater.inflate(R.layout.item_record, container, false);
            ((TextView) row.findViewById(R.id.record_title)).setText(record.title);
            ((TextView) row.findViewById(R.id.record_date)).setText(record.date);
            ((TextView) row.findViewById(R.id.record_value)).setText(format(record.value));

            row.setOnLongClickListener(new View.OnLongClickListener() {
                @Override
                public boolean onLongClick(View view) {
                    confirmDelete(record);
                    return true;
                }
            });
            container.addView(row);
        }

        totalValue.setText(format(total));
        countValue.setText(String.valueOf(items.size()));
    }

    private String format(double value) {
        if (value == Math.rint(value)) return String.valueOf((long) value);
        return String.format(Locale.US, "%.2f", value);
    }

    private void confirmDelete(final Record record) {
        new AlertDialog.Builder(this)
                .setTitle(record.title)
                .setMessage("حذف هذا السجل؟")
                .setNegativeButton(R.string.cancel, null)
                .setPositiveButton(R.string.delete, new android.content.DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(android.content.DialogInterface dialog, int which) {
                        store.remove(record.id);
                        render();
                        Toast.makeText(MainActivity.this, "تم الحذف", Toast.LENGTH_SHORT).show();
                    }
                })
                .show();
    }

    private void showAddDialog() {
        View form = getLayoutInflater().inflate(R.layout.dialog_add, null);
        final EditText titleInput = form.findViewById(R.id.input_title);
        final EditText valueInput = form.findViewById(R.id.input_value);

        new AlertDialog.Builder(this)
                .setTitle(R.string.add)
                .setView(form)
                .setNegativeButton(R.string.cancel, null)
                .setPositiveButton(R.string.save, new android.content.DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(android.content.DialogInterface dialog, int which) {
                        String title = titleInput.getText().toString().trim();
                        if (TextUtils.isEmpty(title)) {
                            Toast.makeText(MainActivity.this, "اكتب اسم السجل", Toast.LENGTH_SHORT).show();
                            return;
                        }
                        double value = 0;
                        try {
                            String raw = valueInput.getText().toString().trim();
                            if (!raw.isEmpty()) value = Double.parseDouble(raw);
                        } catch (NumberFormatException ignored) {
                            value = 0;
                        }
                        String date = new SimpleDateFormat("yyyy/MM/dd HH:mm", Locale.US).format(new Date());
                        store.add(new Record(String.valueOf(System.currentTimeMillis()), title, value, date));
                        render();
                    }
                })
                .show();
  }
}
