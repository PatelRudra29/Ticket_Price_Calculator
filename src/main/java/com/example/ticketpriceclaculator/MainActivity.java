package com.example.ticketpriceclaculator;

import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.textfield.TextInputEditText;

import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class MainActivity extends AppCompatActivity {

    private TextInputEditText etName, etAge;
    private Spinner spinnerTransportMode, spinnerTicketType, spinnerFrom, spinnerTo;
    private Button btnCalculate;
    private TextView tvResult;
    private RecyclerView rvHistory;
    private TicketAdapter adapter;
    private AppDatabase db;
    private final ExecutorService executorService = Executors.newSingleThreadExecutor();

    // Mock distance matrix in km between major Indian cities
    private final Map<String, Integer> distanceMap = new HashMap<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);

        View mainView = findViewById(R.id.main);
        if (mainView != null) {
            ViewCompat.setOnApplyWindowInsetsListener(mainView, (v, insets) -> {
                Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
                v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
                return insets;
            });
        }

        initializeDistances();
        initViews();
        db = AppDatabase.getInstance(this);
        setupRecyclerView();

        btnCalculate.setOnClickListener(v -> calculateAndSave());

        loadHistory();
    }

    private void initializeDistances() {
        distanceMap.put("Delhi-Mumbai", 1400);
        distanceMap.put("Delhi-Bangalore", 2100);
        distanceMap.put("Delhi-Kolkata", 1500);
        distanceMap.put("Mumbai-Bangalore", 1000);
        distanceMap.put("Mumbai-Kolkata", 1900);
        distanceMap.put("Bangalore-Kolkata", 1800);
        distanceMap.put("Chennai-Delhi", 2200);
        distanceMap.put("Hyderabad-Mumbai", 700);
    }

    private int getDistance(String from, String to) {
        if (from.equals(to)) return 0;
        String key1 = from + "-" + to;
        String key2 = to + "-" + from;
        if (distanceMap.containsKey(key1)) return distanceMap.get(key1);
        if (distanceMap.containsKey(key2)) return distanceMap.get(key2);
        return 800; // Default fallback distance
    }

    private void initViews() {
        etName = findViewById(R.id.etName);
        etAge = findViewById(R.id.etAge);
        spinnerTransportMode = findViewById(R.id.spinnerTransportMode);
        spinnerTicketType = findViewById(R.id.spinnerTicketType);
        spinnerFrom = findViewById(R.id.spinnerFrom);
        spinnerTo = findViewById(R.id.spinnerTo);
        btnCalculate = findViewById(R.id.btnCalculate);
        tvResult = findViewById(R.id.tvResult);
        rvHistory = findViewById(R.id.rvHistory);

        setupSpinner(spinnerTransportMode, R.array.transport_modes);
        setupSpinner(spinnerTicketType, R.array.ticket_types);
        setupSpinner(spinnerFrom, R.array.destinations);
        setupSpinner(spinnerTo, R.array.destinations);
    }

    private void setupSpinner(Spinner spinner, int arrayResId) {
        ArrayAdapter<CharSequence> spinnerAdapter = ArrayAdapter.createFromResource(this,
                arrayResId, android.R.layout.simple_spinner_item);
        spinnerAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinner.setAdapter(spinnerAdapter);
    }

    private void setupRecyclerView() {
        adapter = new TicketAdapter();
        rvHistory.setLayoutManager(new LinearLayoutManager(this));
        rvHistory.setAdapter(adapter);
    }

    private void calculateAndSave() {
        String name = etName.getText().toString().trim();
        String ageStr = etAge.getText().toString().trim();

        if (TextUtils.isEmpty(name) || TextUtils.isEmpty(ageStr)) {
            Toast.makeText(this, "Please fill all fields", Toast.LENGTH_SHORT).show();
            return;
        }

        int age;
        try {
            age = Integer.parseInt(ageStr);
        } catch (NumberFormatException e) {
            Toast.makeText(this, "Invalid age", Toast.LENGTH_SHORT).show();
            return;
        }

        String from = spinnerFrom.getSelectedItem().toString();
        String to = spinnerTo.getSelectedItem().toString();
        
        if (from.equals(to)) {
            Toast.makeText(this, "Source and destination cannot be same", Toast.LENGTH_SHORT).show();
            return;
        }

        String mode = spinnerTransportMode.getSelectedItem().toString();
        String type = spinnerTicketType.getSelectedItem().toString();
        
        int distance = getDistance(from, to);
        double ratePerKm;

        // Rates in ₹ per km
        switch (mode) {
            case "Flight": ratePerKm = 8.5; break;
            case "Taxi": ratePerKm = 14.0; break;
            case "Bus": ratePerKm = 2.0; break;
            default: ratePerKm = 5.0;
        }

        double basePrice = distance * ratePerKm;
        double classMultiplier = 1.0;

        if (type.contains("Business") || type.contains("Premium")) {
            classMultiplier = 2.0;
        } else if (type.contains("First Class") || type.contains("Luxury")) {
            classMultiplier = 3.5;
        }

        double finalPrice = basePrice * classMultiplier;

        // Age discounts
        if (age < 12) {
            finalPrice *= 0.5; // 50% discount for children
        } else if (age > 60) {
            finalPrice *= 0.7; // 30% discount for seniors
        }

        tvResult.setText(String.format(Locale.getDefault(), "Total Fare: ₹%.2f", finalPrice));

        TicketRecord record = new TicketRecord(name, age, mode, type, from, to, finalPrice, System.currentTimeMillis());

        executorService.execute(() -> {
            db.ticketDao().insert(record);
            runOnUiThread(this::loadHistory);
        });

        // Clear inputs
        etName.setText("");
        etAge.setText("");
    }

    private void loadHistory() {
        executorService.execute(() -> {
            List<TicketRecord> records = db.ticketDao().getAllRecords();
            runOnUiThread(() -> adapter.setRecords(records));
        });
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        executorService.shutdown();
    }
}
