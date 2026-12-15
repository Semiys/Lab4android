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

public class MainActivity extends AppCompatActivity {
    private static final String PREFS_NAME = "accountant";
    private static final String NAME = "name";
    private static final String ORGANIZATION = "organization";
    private static final String PHONE = "phone";
    private static final String EXPERIENCE = "experience";
    private static final String SALARY = "salary";
    private static final String SALARY_TEXT = "salary_text";
    private static final String SALARY_BITS = "salary_bits";

    private EditText nameInput;
    private EditText organizationInput;
    private EditText phoneInput;
    private EditText experienceInput;
    private EditText salaryInput;
    private SharedPreferences preferences;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);

        nameInput = findViewById(R.id.nameInput);
        organizationInput = findViewById(R.id.organizationInput);
        phoneInput = findViewById(R.id.phoneInput);
        experienceInput = findViewById(R.id.experienceInput);
        salaryInput = findViewById(R.id.salaryInput);
        preferences = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);

        if (savedInstanceState == null) {
            nameInput.setText(preferences.getString(NAME, ""));
            organizationInput.setText(preferences.getString(ORGANIZATION, ""));
            phoneInput.setText(preferences.getString(PHONE, ""));
            int experience = preferences.getInt(EXPERIENCE, -1);
            if (experience >= 0) {
                experienceInput.setText(String.valueOf(experience));
            }
            String salaryText = preferences.getString(SALARY, null);
            if (salaryText == null) {
                // Поддерживаем значения, сохранённые в предыдущей версии.
                salaryText = preferences.getString(SALARY_TEXT, null);
                if (salaryText == null && preferences.contains(SALARY_BITS)) {
                    long bits = preferences.getLong(SALARY_BITS, 0L);
                    salaryText = String.valueOf(Double.longBitsToDouble(bits));
                }
            }
            salaryInput.setText(salaryText);
        }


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

        String text = salaryInput.getText().toString();
        try {
            double salary = Double.parseDouble(text.replace(',', '.'));
            outState.putDouble(SALARY, salary);
            if (!text.equals(String.valueOf(salary))) {
                outState.putString(SALARY_TEXT, text);
            }
        } catch (NumberFormatException e) {
            outState.putString(SALARY_TEXT, text);
        }
    }

    @Override
    protected void onRestoreInstanceState(Bundle savedInstanceState) {
        super.onRestoreInstanceState(savedInstanceState);

        if (savedInstanceState.containsKey(SALARY)) {
            double salary = savedInstanceState.getDouble(SALARY);
            String text = savedInstanceState.getString(SALARY_TEXT, String.valueOf(salary));
            salaryInput.setText(text);
        } else {
            salaryInput.setText(savedInstanceState.getString(SALARY_TEXT, ""));
        }
    }

    @Override
    protected void onPause() {
        super.onPause();

        SharedPreferences.Editor editor = preferences.edit();
        editor.putString(NAME, nameInput.getText().toString());
        editor.putString(ORGANIZATION, organizationInput.getText().toString());
        editor.putString(PHONE, phoneInput.getText().toString());

        String experienceText = experienceInput.getText().toString();
        if (experienceText.isEmpty()) {
            editor.remove(EXPERIENCE);
        } else {
            int experience = Integer.parseInt(experienceText);
            editor.putInt(EXPERIENCE, experience);
        }

        editor.putFloat(SALARY, (float) Double.parseDouble(salaryInput.getText().toString()));
        editor.apply();
    }
}
