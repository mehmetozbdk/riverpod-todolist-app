package com.ozbudak.yapilacaklar;

import android.app.Activity;
import android.appwidget.AppWidgetManager;
import android.content.ComponentName;
import android.os.Bundle;
import android.view.KeyEvent;
import android.view.View;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import java.util.List;

public class MainActivity extends Activity {
    private LinearLayout rows;
    private EditText input;

    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        setContentView(R.layout.main);
        rows = findViewById(R.id.rows);
        input = findViewById(R.id.input);
        input.setOnEditorActionListener(new TextView.OnEditorActionListener() {
            @Override public boolean onEditorAction(TextView v, int action, KeyEvent e) {
                if (e == null || e.getAction() == KeyEvent.ACTION_DOWN) add();
                return true;
            }
        });
        findViewById(R.id.save).setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) { add(); }
        });
        findViewById(R.id.undo).setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) { Store.undo(MainActivity.this); show(); }
        });
        findViewById(R.id.pin).setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) { pin(); }
        });
    }

    @Override
    protected void onResume() { super.onResume(); show(); }

    private void add() {
        if (Store.add(this, input.getText().toString())) { input.setText(""); show(); }
    }

    private void show() {
        List<Store.Item> items = Store.all(this);
        rows.removeAllViews();
        for (final Store.Item item : items) {
            View row = getLayoutInflater().inflate(R.layout.widget_row, rows, false);
            ((TextView) row.findViewById(R.id.text)).setText(item.text);
            View box = row.findViewById(R.id.box);
            box.setContentDescription(getString(R.string.done, item.text));
            box.setOnClickListener(new View.OnClickListener() {
                @Override public void onClick(View v) { Store.done(MainActivity.this, item.id); show(); }
            });
            rows.addView(row);
        }
        findViewById(R.id.empty).setVisibility(items.isEmpty() ? View.VISIBLE : View.GONE);
        findViewById(R.id.undo).setVisibility(Store.lastDone(this) != null ? View.VISIBLE : View.GONE);
    }

    private void pin() {
        AppWidgetManager m = getSystemService(AppWidgetManager.class);
        boolean asked = m.isRequestPinAppWidgetSupported() && m.requestPinAppWidget(new ComponentName(this, TodoWidget.class), null, null);
        if (!asked) Toast.makeText(this, R.string.pin_help, Toast.LENGTH_LONG).show();
    }
}
