package ru.iu3.fclient;

import org.apache.commons.codec.DecoderException;
import org.apache.commons.codec.binary.Hex;

import androidx.appcompat.app.AppCompatActivity;

import android.os.Bundle;
import android.view.View;
import android.util.Log;
import android.widget.Toast;

import android.app.Activity;
import android.content.Intent;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;

import ru.iu3.fclient.databinding.ActivityMainBinding;

public class MainActivity extends AppCompatActivity implements TransactionEvents {

    private static final String TAG = "MAIN_ACTIVITY";

    static {
        // ВАЖНО: имя должно совпадать с add_library(...) в CMakeLists.txt
        // Судя по твоему коду — это "fclient"
        System.loadLibrary("fclient");
        System.loadLibrary("mbedcrypto");
    }

    private ActivityMainBinding binding;
    private String pin;
    private ActivityResultLauncher<Intent> activityResultLauncher;

    // Native методы
    public native String stringFromJNI();
    public static native int initRng();
    public static native byte[] randomBytes(int no);
    public static native byte[] encrypt(byte[] key, byte[] data);
    public static native byte[] decrypt(byte[] key, byte[] data);
    public native boolean transaction(byte[] trd);

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        Log.i(TAG, "=== MainActivity onCreate ===");

        binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        // ✅ ТУТ МЫ ЯВНО ВЫЗЫВАЕМ C++ ФУНКЦИЮ, ЧТОБЫ ПОЯВИЛИСЬ ЛОГИ ИЗ stringFromJNI()
        try {
            Log.i(TAG, "Calling stringFromJNI() ...");
            String s = stringFromJNI();
            Log.i(TAG, "stringFromJNI() returned: " + s);
        } catch (Throwable t) {
            Log.e(TAG, "stringFromJNI() FAILED: " + t);
        }

        // Тесты Части 1
        Log.i(TAG, "Starting RNG test...");
        int rng = initRng();
        Log.i(TAG, "initRng result: " + rng);

        if (rng == 0) {
            byte[] rnd = randomBytes(8);
            Log.i(TAG, "Random bytes: " + bytesToHex(rnd));

            Log.i(TAG, "Starting 3DES test...");
            byte[] key = "1234567890ABCDEF".getBytes();
            byte[] plain = "HELLO!!!".getBytes();

            byte[] enc = encrypt(key, plain);
            Log.i(TAG, "Encrypted: " + bytesToHex(enc));
//Log.i("fclient_test", "HEX: " + Hex.encodeHexString(enc));
            byte[] dec = decrypt(key, enc);
            Log.i(TAG, "Decrypted: " + new String(dec));
        } else {
            Log.e(TAG, "initRng failed, skip crypto tests");
        }

        // Callback для PinpadActivity
        activityResultLauncher = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                result -> {
                    Log.i(TAG, "ActivityResult received");
                    if (result.getResultCode() == Activity.RESULT_OK) {
                        Intent data = result.getData();
                        if (data != null) {
                            pin = data.getStringExtra("pin");
                            Log.i(TAG, "PIN received: " + pin);

                            synchronized (MainActivity.this) {
                                Log.i(TAG, "Notifying waiting thread...");
                                MainActivity.this.notifyAll();
                            }
                        }
                    }
                });

        Log.i(TAG, "MainActivity onCreate complete");
    }

    // Эта функция у тебя уже была. Оставил как есть.
    public static byte[] stringToHex(String s) {
        Log.d(TAG, "stringToHex: " + s);
        byte[] hex;
        try {
            hex = Hex.decodeHex(s.toCharArray());
            Log.d(TAG, "stringToHex result: " + (hex != null ? hex.length + " bytes" : "null"));
        } catch (DecoderException ex) {
            Log.e(TAG, "Hex decode error: " + ex.getMessage());
            hex = null;
        }
        return hex;
    }

    private String bytesToHex(byte[] bytes) {
        StringBuilder sb = new StringBuilder();
        for (byte b : bytes) sb.append(String.format("%02X", b));
        return sb.toString();
    }

    @Override
    public String enterPin(int ptc, String amount) {
        Log.i(TAG, "=== enterPin called ===");
        Log.i(TAG, "PTC: " + ptc);
        Log.i(TAG, "Amount: " + amount);

        pin = "";
        Intent it = new Intent(MainActivity.this, PinpadActivity.class);
        it.putExtra("ptc", ptc);
        it.putExtra("amount", amount);

        Log.i(TAG, "Launching PinpadActivity...");
        synchronized (MainActivity.this) {
            activityResultLauncher.launch(it);
            try {
                Log.i(TAG, "Waiting for PIN input...");
                MainActivity.this.wait();
                Log.i(TAG, "Wait complete, PIN: " + pin);
            } catch (Exception ex) {
                Log.e(TAG, "Wait interrupted: " + ex.getMessage());
            }
        }
        return pin;
    }

    @Override
    public void transactionResult(boolean result) {
        Log.i(TAG, "transactionResult: " + (result ? "OK" : "FAILED"));
        runOnUiThread(() ->
                Toast.makeText(MainActivity.this, result ? "ok" : "failed", Toast.LENGTH_SHORT).show()
        );
    }

    // Это привязано к кнопке через android:onClick="onButtonClick"
    public void onButtonClick(View v) {
        Log.i(TAG, "=== Button clicked ===");

        // ✅ Тут тоже можно проверить вызов native
        try {
            Log.i(TAG, "Calling stringFromJNI() from button...");
            String s = stringFromJNI();
            Log.i(TAG, "stringFromJNI() returned: " + s);
        } catch (Throwable t) {
            Log.e(TAG, "stringFromJNI() FAILED from button: " + t);
        }

        new Thread(() -> {
            try {
                byte[] trd = stringToHex("9F0206000000000100");
                Log.i(TAG, "TRD prepared: " + (trd != null ? trd.length + " bytes" : "null"));

                Log.i(TAG, "Calling transaction...");
                boolean ok = transaction(trd);
                Log.i(TAG, "Transaction returned: " + ok);

            } catch (Exception ex) {
                Log.e(TAG, "Transaction error: " + ex.getMessage(), ex);
            }
        }).start();
    }
}