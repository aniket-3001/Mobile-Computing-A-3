package com.example.wifisignalstrength;

import android.Manifest;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.pm.PackageManager;
import android.net.wifi.ScanResult;
import android.net.wifi.WifiManager;
import android.os.Bundle;
import android.os.Handler;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.RequiresPermission;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class MainActivity extends AppCompatActivity {
    private WifiManager wifiManager;
    private TextView statusText, resultText;
    private Button startButton, stopButton;
    private Spinner locationSpinner;
    private boolean isScanning = false;
    private Handler handler = new Handler();
    private Map<String, List<Integer>> locationData = new HashMap<>();
    private static final int SCAN_INTERVAL = 1000; // 1 second
    private static final int MAX_SCANS = 100;
    private static final int PERMISSION_REQUEST_CODE = 1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // Initialize views
        statusText = findViewById(R.id.statusText);
        resultText = findViewById(R.id.resultText);
        startButton = findViewById(R.id.startButton);
        stopButton = findViewById(R.id.stopButton);
        locationSpinner = findViewById(R.id.locationSpinner);

        // Setup location spinner
        String[] locations = {"Location 1", "Location 2", "Location 3"};
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, locations);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        locationSpinner.setAdapter(adapter);

        // Initialize WiFi manager
        wifiManager = (WifiManager) getApplicationContext().getSystemService(Context.WIFI_SERVICE);

        // Request permissions
        if (!checkPermissions()) {
            requestPermissions();
        }

        // Setup button listeners
        startButton.setOnClickListener(v -> startScanning());
        stopButton.setOnClickListener(v -> stopScanning());
    }

    private boolean checkPermissions() {
        return ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED &&
               ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED;
    }

    private void requestPermissions() {
        ActivityCompat.requestPermissions(this,
                new String[]{
                        Manifest.permission.ACCESS_FINE_LOCATION,
                        Manifest.permission.ACCESS_COARSE_LOCATION
                },
                PERMISSION_REQUEST_CODE);
    }

    private void startScanning() {
        if (!checkPermissions()) {
            Toast.makeText(this, "Permissions not granted", Toast.LENGTH_SHORT).show();
            return;
        }

        String selectedLocation = locationSpinner.getSelectedItem().toString();
        if (!locationData.containsKey(selectedLocation)) {
            locationData.put(selectedLocation, new ArrayList<>());
        }

        isScanning = true;
        statusText.setText("Status: Scanning at " + selectedLocation);
        startButton.setEnabled(false);
        stopButton.setEnabled(true);

        // Register WiFi scan receiver
        registerReceiver(wifiScanReceiver, new IntentFilter(WifiManager.SCAN_RESULTS_AVAILABLE_ACTION));

        // Start periodic scanning
        handler.postDelayed(scanRunnable, SCAN_INTERVAL);
    }

    private void stopScanning() {
        isScanning = false;
        statusText.setText("Status: Not Scanning");
        startButton.setEnabled(true);
        stopButton.setEnabled(false);
        try {
            unregisterReceiver(wifiScanReceiver);
        } catch (IllegalArgumentException e) {
            // Receiver not registered
        }
        handler.removeCallbacks(scanRunnable);
        displayResults();
    }

    private Runnable scanRunnable = new Runnable() {
        @Override
        public void run() {
            if (isScanning) {
                if (checkPermissions()) {
                    wifiManager.startScan();
                } else {
                    Toast.makeText(MainActivity.this, "Permissions not granted", Toast.LENGTH_SHORT).show();
                    stopScanning();
                }
                handler.postDelayed(this, SCAN_INTERVAL);
            }
        }
    };

    private BroadcastReceiver wifiScanReceiver = new BroadcastReceiver() {
        @RequiresPermission(allOf = {Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION})
        @Override
        public void onReceive(Context context, Intent intent) {
            if (intent.getAction().equals(WifiManager.SCAN_RESULTS_AVAILABLE_ACTION)) {
                if (checkPermissions()) {
                    List<ScanResult> scanResults = wifiManager.getScanResults();
                    String selectedLocation = locationSpinner.getSelectedItem().toString();
                    List<Integer> locationSignals = locationData.get(selectedLocation);

                    if (!scanResults.isEmpty()) {
                        // Get all signal strengths
                        List<Integer> currentSignals = new ArrayList<>();
                        for (ScanResult result : scanResults) {
                            currentSignals.add(result.level);
                        }
                        
                        // Calculate average signal strength for this scan
                        int sum = 0;
                        for (int signal : currentSignals) {
                            sum += signal;
                        }
                        int avgSignal = sum / currentSignals.size();
                        locationSignals.add(avgSignal);

                        if (locationSignals.size() >= MAX_SCANS) {
                            stopScanning();
                        }
                    }
                } else {
                    Toast.makeText(context, "Permissions not granted", Toast.LENGTH_SHORT).show();
                    stopScanning();
                }
            }
        }
    };

    private void displayResults() {
        StringBuilder results = new StringBuilder();
        for (Map.Entry<String, List<Integer>> entry : locationData.entrySet()) {
            results.append(entry.getKey()).append(":\n");
            List<Integer> signals = entry.getValue();
            if (!signals.isEmpty()) {
                // Sort signals to find min and max
                List<Integer> sortedSignals = new ArrayList<>(signals);
                Collections.sort(sortedSignals);
                
                int min = sortedSignals.get(0);
                int max = sortedSignals.get(sortedSignals.size() - 1);
                double sum = 0;

                for (int signal : signals) {
                    sum += signal;
                }

                double avg = sum / signals.size();
                results.append("  Samples: ").append(signals.size()).append("\n");
                results.append("  Min RSSI: ").append(min).append(" dBm\n");
                results.append("  Max RSSI: ").append(max).append(" dBm\n");
                results.append("  Avg RSSI: ").append(String.format("%.2f", avg)).append(" dBm\n\n");
            }
        }
        resultText.setText(results.toString());
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (isScanning) {
            try {
                unregisterReceiver(wifiScanReceiver);
            } catch (IllegalArgumentException e) {
                // Receiver not registered
            }
            handler.removeCallbacks(scanRunnable);
        }
    }
} 