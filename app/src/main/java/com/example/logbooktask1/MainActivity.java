package com.example.logbooktask1;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import java.text.DecimalFormat;

public class MainActivity extends AppCompatActivity {

    private EditText inputValue;
    private Spinner fromUnitSpinner, toUnitSpinner;
    private TextView resultTextView;
    private Button convertButton, clearButton;
    private LinearLayout resultLayout;

    private String[] units = {"Metre", "Millimetre", "Mile", "Foot"};
    private DecimalFormat decimalFormat = new DecimalFormat("#.######");

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        initializeViews();
        setupSpinners();
        setupListeners();
    }

    private void initializeViews() {
        inputValue = findViewById(R.id.inputValue);
        fromUnitSpinner = findViewById(R.id.fromUnitSpinner);
        toUnitSpinner = findViewById(R.id.toUnitSpinner);
        resultTextView = findViewById(R.id.resultTextView);
        convertButton = findViewById(R.id.convertButton);
        clearButton = findViewById(R.id.clearButton);
        resultLayout = findViewById(R.id.resultLayout);

        // Initially hide result layout
        resultLayout.setVisibility(View.GONE);
    }

    private void setupSpinners() {
        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_item,
                units
        );
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);

        fromUnitSpinner.setAdapter(adapter);
        toUnitSpinner.setAdapter(adapter);

        // Set default selections
        fromUnitSpinner.setSelection(0); // Metre
        toUnitSpinner.setSelection(1);   // Millimetre
    }

    private void setupListeners() {
        convertButton.setOnClickListener(v -> performConversion());
        clearButton.setOnClickListener(v -> clearAll());

        // Real-time validation
        inputValue.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                validateInput();
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });

        // Spinner change listeners for auto-conversion
        AdapterView.OnItemSelectedListener spinnerListener = new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                if (!inputValue.getText().toString().trim().isEmpty() && isValidInput()) {
                    performConversion();
                }
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {}
        };

        fromUnitSpinner.setOnItemSelectedListener(spinnerListener);
        toUnitSpinner.setOnItemSelectedListener(spinnerListener);
    }

    private void validateInput() {
        String input = inputValue.getText().toString().trim();

        if (input.isEmpty()) {
            convertButton.setEnabled(false);
            resultLayout.setVisibility(View.GONE);
            return;
        }

        if (isValidInput()) {
            convertButton.setEnabled(true);
            inputValue.setError(null);
        } else {
            convertButton.setEnabled(false);
            inputValue.setError("Please enter a valid positive number");
            resultLayout.setVisibility(View.GONE);
        }
    }

    private boolean isValidInput() {
        String input = inputValue.getText().toString().trim();

        if (input.isEmpty()) {
            return false;
        }

        try {
            double value = Double.parseDouble(input);
            return value >= 0; // Accept zero and positive numbers
        } catch (NumberFormatException e) {
            return false;
        }
    }

    private void performConversion() {
        if (!isValidInput()) {
            Toast.makeText(this, "Please enter a valid positive number", Toast.LENGTH_SHORT).show();
            return;
        }

        try {
            double inputVal = Double.parseDouble(inputValue.getText().toString().trim());
            String fromUnit = fromUnitSpinner.getSelectedItem().toString();
            String toUnit = toUnitSpinner.getSelectedItem().toString();

            if (fromUnit.equals(toUnit)) {
                displayResult(inputVal, toUnit);
                return;
            }

            // Convert input to metres first
            double metres = convertToMetres(inputVal, fromUnit);

            // Convert from metres to target unit
            double result = convertFromMetres(metres, toUnit);

            displayResult(result, toUnit);

        } catch (Exception e) {
            Toast.makeText(this, "Conversion error occurred", Toast.LENGTH_SHORT).show();
        }
    }

    private double convertToMetres(double value, String unit) {
        switch (unit) {
            case "Metre":
                return value;
            case "Millimetre":
                return value / 1000.0;
            case "Mile":
                return value * 1609.344; // 1 mile = 1609.344 metres
            case "Foot":
                return value * 0.3048; // 1 foot = 0.3048 metres
            default:
                return value;
        }
    }

    private double convertFromMetres(double metres, String unit) {
        switch (unit) {
            case "Metre":
                return metres;
            case "Millimetre":
                return metres * 1000.0;
            case "Mile":
                return metres / 1609.344;
            case "Foot":
                return metres / 0.3048;
            default:
                return metres;
        }
    }

    private void displayResult(double result, String unit) {
        String formattedResult = decimalFormat.format(result);
        resultTextView.setText(formattedResult + " " + unit);
        resultLayout.setVisibility(View.VISIBLE);

        // Animate the result appearance
        resultLayout.setAlpha(0f);
        resultLayout.animate()
                .alpha(1f)
                .setDuration(300)
                .start();
    }

    private void clearAll() {
        inputValue.setText("");
        fromUnitSpinner.setSelection(0);
        toUnitSpinner.setSelection(1);
        resultLayout.setVisibility(View.GONE);
        inputValue.setError(null);
        convertButton.setEnabled(false);
        inputValue.requestFocus();
    }
}