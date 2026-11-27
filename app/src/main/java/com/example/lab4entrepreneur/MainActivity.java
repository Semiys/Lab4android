package com.example.lab4entrepreneur;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.EditText;
import android.widget.ScrollView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import java.math.BigDecimal;

public class MainActivity extends AppCompatActivity {
    private static final String PREFS_NAME = "entrepreneur";
    private static final String NAME = "name";
    private static final String BUSINESS = "business";
    private static final String PHONE = "phone";
    private static final String EMPLOYEES = "employees";
    private static final String TURNOVER = "turnover";
    private static final String TURNOVER_TEXT = "turnover_text";

    private EditText nameInput;
    private EditText businessInput;
    private EditText phoneInput;
    private EditText employeesInput;
    private EditText turnoverInput;
    private SharedPreferences preferences;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);

        nameInput = findViewById(R.id.nameInput);
        businessInput = findViewById(R.id.businessInput);
        phoneInput = findViewById(R.id.phoneInput);
        employeesInput = findViewById(R.id.employeesInput);
        turnoverInput = findViewById(R.id.turnoverInput);
        preferences = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);

        if (savedInstanceState == null) {
            nameInput.setText(preferences.getString(NAME, ""));
            businessInput.setText(preferences.getString(BUSINESS, ""));
            phoneInput.setText(preferences.getString(PHONE, ""));
            int employees = preferences.getInt(EMPLOYEES, -1);
            if (employees >= 0) {
                employeesInput.setText(String.valueOf(employees));
            }
            turnoverInput.setText(preferences.getString(TURNOVER, ""));
        }

        // Системные панели и клавиатура не должны перекрывать форму.
        ScrollView form = findViewById(R.id.form);
        ViewCompat.setOnApplyWindowInsetsListener(form, (view, insets) -> {
            Insets safe = insets.getInsets(WindowInsetsCompat.Type.systemBars()
                    | WindowInsetsCompat.Type.displayCutout() | WindowInsetsCompat.Type.ime());
            view.setPadding(safe.left, safe.top, safe.right, safe.bottom);
            return insets;
        });
    }

    @Override
    protected void onSaveInstanceState(Bundle outState) {
        super.onSaveInstanceState(outState);

        String text = turnoverInput.getText().toString();
        try {
            double turnover = Double.parseDouble(text.replace(',', '.'));
            outState.putDouble(TURNOVER, turnover);
            if (!text.equals(formatTurnover(turnover))) {
                outState.putString(TURNOVER_TEXT, text);
            }
        } catch (NumberFormatException e) {
            // Сохраняем и незаконченный ввод, например одну запятую.
            outState.putString(TURNOVER_TEXT, text);
        }
    }

    @Override
    protected void onRestoreInstanceState(Bundle savedInstanceState) {
        super.onRestoreInstanceState(savedInstanceState);

        if (savedInstanceState.containsKey(TURNOVER)) {
            double turnover = savedInstanceState.getDouble(TURNOVER);
            String text = savedInstanceState.getString(TURNOVER_TEXT, formatTurnover(turnover));
            turnoverInput.setText(text);
        } else {
            turnoverInput.setText(savedInstanceState.getString(TURNOVER_TEXT, ""));
        }
    }

    @Override
    protected void onPause() {
        super.onPause();

        SharedPreferences.Editor editor = preferences.edit();
        editor.putString(NAME, nameInput.getText().toString());
        editor.putString(BUSINESS, businessInput.getText().toString());
        editor.putString(PHONE, phoneInput.getText().toString());

        String employeesText = employeesInput.getText().toString();
        if (employeesText.isEmpty()) {
            editor.remove(EMPLOYEES);
        } else {
            int employees = Integer.parseInt(employeesText);
            editor.putInt(EMPLOYEES, employees);
        }

        // В SharedPreferences нет putDouble, поэтому здесь сохраняем введённый текст.
        editor.putString(TURNOVER, turnoverInput.getText().toString());
        editor.apply();
    }

    private String formatTurnover(double turnover) {
        return BigDecimal.valueOf(turnover).stripTrailingZeros().toPlainString();
    }
}
