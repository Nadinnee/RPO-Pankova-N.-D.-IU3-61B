package ru.iu3.fclient;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import java.text.DecimalFormat;
import androidx.appcompat.app.AppCompatActivity;

public class PinpadActivity extends AppCompatActivity {

    private static final String TAG = "PINPAD_ACTIVITY";

    TextView tvPin;
    String pin = "";
    final int MAX_KEYS = 10;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        Log.i(TAG, "=== PinpadActivity onCreate ===");

        setContentView(R.layout.activity_pinpad);

        // Находим txtPin
        tvPin = findViewById(R.id.txtPin);
        if (tvPin == null) {
            Log.e(TAG, "ERROR: txtPin is NULL!");
        } else {
            Log.i(TAG, "txtPin found OK");
        }

        // === ОБРАБОТКА СУММЫ ===
        Log.i(TAG, "Looking for txtAmount...");
        TextView ta = findViewById(R.id.txtAmount);
        if (ta == null) {
            Log.e(TAG, "ERROR: txtAmount NOT FOUND in XML!");
        } else {
            Log.i(TAG, "txtAmount found OK");

            String amt = getIntent().getStringExtra("amount");
            Log.i(TAG, "Amount from intent: " + amt);

            if (amt != null) {
                try {
                    Long f = Long.valueOf(amt);
                    Log.i(TAG, "Amount as Long: " + f);

                    DecimalFormat df = new DecimalFormat("#,###,###,##0.00");
                    String s = df.format(f);
                    Log.i(TAG, "Formatted sum: " + s);

                    ta.setText("Сумма: " + s + " р.");
                    Log.i(TAG, "Sum displayed successfully");
                } catch (Exception e) {
                    Log.e(TAG, "Format error: " + e.getMessage());
                    e.printStackTrace();
                    ta.setText("Ошибка: " + e.getMessage());
                }
            } else {
                Log.e(TAG, "Amount is NULL!");
                ta.setText("Сумма: null");
            }
        }

        // === ОБРАБОТКА ПОПЫТОК ===
        Log.i(TAG, "Looking for txtPtc...");
        TextView tp = findViewById(R.id.txtPtc);
        if (tp == null) {
            Log.e(TAG, "ERROR: txtPtc NOT FOUND!");
        } else {
            int pts = getIntent().getIntExtra("ptc", 0);
            Log.i(TAG, "PTC from intent: " + pts);

            if (pts == 2)
                tp.setText("Осталось две попытки");
            else if (pts == 1)
                tp.setText("Осталась одна попытка");
            else
                tp.setText("Попыток: " + pts);

            Log.i(TAG, "PTC displayed");
        }

        Log.i(TAG, "Calling ShuffleKeys...");
        ShuffleKeys();

        // Обработчик OK
        findViewById(R.id.btnOK).setOnClickListener((View) -> {
            Log.i(TAG, "OK button clicked, PIN: " + pin);
            Intent it = new Intent();
            it.putExtra("pin", pin);
            setResult(RESULT_OK, it);
            finish();
            Log.i(TAG, "PinpadActivity finished");
        });

        // Обработчик Reset
        findViewById(R.id.btnReset).setOnClickListener((View) -> {
            Log.i(TAG, "Reset button clicked");
            pin = "";
            tvPin.setText("");
        });

        Log.i(TAG, "=== PinpadActivity onCreate complete ===");
    }

    public void keyClick(View v) {
        String key = ((TextView) v).getText().toString();
        Log.d(TAG, "Key clicked: " + key);

        int sz = pin.length();
        if (sz < 4) {
            pin += key;
            String stars = "****".substring(4 - pin.length());
            tvPin.setText(stars);
            Log.d(TAG, "PIN length: " + pin.length() + ", Display: " + stars);
        } else {
            Log.d(TAG, "PIN already 4 digits, ignoring");
        }
    }

    protected void ShuffleKeys() {
        Log.i(TAG, "ShuffleKeys started");

        Button keys[] = new Button[] {
                findViewById(R.id.btnKey0),
                findViewById(R.id.btnKey1),
                findViewById(R.id.btnKey2),
                findViewById(R.id.btnKey3),
                findViewById(R.id.btnKey4),
                findViewById(R.id.btnKey5),
                findViewById(R.id.btnKey6),
                findViewById(R.id.btnKey7),
                findViewById(R.id.btnKey8),
                findViewById(R.id.btnKey9),
        };

        byte[] rnd = MainActivity.randomBytes(MAX_KEYS);
        if (rnd != null) {
            Log.d(TAG, "Random bytes for shuffle: " + rnd.length);
            for (int i = 0; i < MAX_KEYS; i++) {
                int idx = (rnd[i] & 0xFF) % 10;
                CharSequence txt = keys[idx].getText();
                keys[idx].setText(keys[i].getText());
                keys[i].setText(txt);
            }
            Log.i(TAG, "ShuffleKeys complete");
        } else {
            Log.e(TAG, "ERROR: randomBytes returned null!");
        }
    }
}