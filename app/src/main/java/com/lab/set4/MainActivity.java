package com.lab.set4;

// Name: Emre ARACI
// Student ID: 56905
// Lab: SET 4 - Vehicle Rental System

import android.os.Bundle;
import android.view.inputmethod.InputMethodManager;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import java.util.ArrayList;

public class MainActivity extends AppCompatActivity {

    private Rental rental;
    private TextView output;
    private EditText input;
    private String currentMenu = "main";
    private int tempVehicleType = 0;
    private String tempVehicleName = "";
    private int tempStep = 0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        rental = new Rental(5);
        rental.loadFromXml(this);

        output = findViewById(R.id.textViewOutput);
        input = findViewById(R.id.editTextInput);

        findViewById(R.id.btnSend).setOnClickListener(v -> handleInput());
        findViewById(R.id.btn1).setOnClickListener(v -> startPark());
        findViewById(R.id.btn2).setOnClickListener(v -> startAdd());
        findViewById(R.id.btn3).setOnClickListener(v -> startRemove());
        findViewById(R.id.btn4).setOnClickListener(v -> listVehicles());
        findViewById(R.id.btn5).setOnClickListener(v -> startUnpark());

        showMainMenu();
    }

    private void showMainMenu() {
        currentMenu = "main";
        append("\n=== VEHICLE RENTAL SYSTEM ===");
        append("1. Park vehicle");
        append("2. Add vehicle");
        append("3. Remove vehicle");
        append("4. List all vehicles");
        append("5. Unpark vehicle");
        append("Use buttons or type command number.");
    }

    private void handleInput() {
        String text = input.getText().toString().trim();
        input.setText("");
        hideKeyboard();
        if (text.isEmpty()) return;

        switch (currentMenu) {
            case "main":
                switch (text) {
                    case "1": startPark(); break;
                    case "2": startAdd(); break;
                    case "3": startRemove(); break;
                    case "4": listVehicles(); break;
                    case "5": startUnpark(); break;
                    default: append("Unknown command."); break;
                }
                break;
            case "park_id": handleParkId(text); break;
            case "park_garage": handleParkGarage(text); break;
            case "add_type": handleAddType(text); break;
            case "add_name": handleAddName(text); break;
            case "add_fuel": handleAddFuel(text); break;
            case "remove_id": handleRemoveId(text); break;
            case "unpark_id": handleUnparkId(text); break;
        }
    }

    // PARK
    private void startPark() {
        currentMenu = "park_id";
        append("\n--- PARK VEHICLE ---");
        append("Enter vehicle ID:");
    }

    private int tempParkId = 0;

    private void handleParkId(String text) {
        try {
            tempParkId = Integer.parseInt(text);
            Vehicle v = rental.findById(tempParkId);
            if (v == null) { append("Vehicle not found."); currentMenu = "main"; return; }
            if (!(v instanceof Parkable)) { append("This vehicle is not parkable."); currentMenu = "main"; return; }
            append("Enter garage number (1-5):");
            currentMenu = "park_garage";
        } catch (NumberFormatException e) {
            append("Invalid ID."); currentMenu = "main";
        }
    }

    private void handleParkGarage(String text) {
        try {
            int garageNum = Integer.parseInt(text);
            Garage g = rental.findGarage(garageNum);
            if (g == null) { append("Garage not found."); currentMenu = "main"; return; }
            if (!g.isEmpty()) { append("Garage is occupied!"); currentMenu = "main"; return; }
            Vehicle v = rental.findById(tempParkId);
            if (((Parkable)v).isParked()) { append("Vehicle already parked!"); currentMenu = "main"; return; }
            boolean result = rental.parkVehicle(tempParkId, garageNum);
            append(result ? "✓ Parked successfully!" : "✗ Failed to park.");
        } catch (NumberFormatException e) {
            append("Invalid garage number.");
        }
        currentMenu = "main";
    }

    // ADD
    private void startAdd() {
        currentMenu = "add_type";
        append("\n--- ADD VEHICLE ---");
        append("Select type:");
        append("1. Car  2. Motorboat  3. Bicycle  4. Scooter");
    }

    private void handleAddType(String text) {
        try {
            tempVehicleType = Integer.parseInt(text);
            if (tempVehicleType < 1 || tempVehicleType > 4) { append("Invalid type."); currentMenu = "main"; return; }
            append("Enter vehicle name:");
            currentMenu = "add_name";
        } catch (NumberFormatException e) {
            append("Invalid input."); currentMenu = "main";
        }
    }

    private void handleAddName(String text) {
        tempVehicleName = text;
        if (tempVehicleType == 1 || tempVehicleType == 2) {
            append("Enter fuel mask (DIESEL=1, PETROL=2, LPG=4, CNG=8, combine with +):");
            currentMenu = "add_fuel";
        } else {
            addVehicle(0);
        }
    }

    private void handleAddFuel(String text) {
        try {
            int fuel = Integer.parseInt(text);
            addVehicle(fuel);
        } catch (NumberFormatException e) {
            append("Invalid fuel mask."); currentMenu = "main";
        }
    }

    private void addVehicle(int fuelMask) {
        Vehicle v;
        switch (tempVehicleType) {
            case 1: v = new Car(tempVehicleName, fuelMask); break;
            case 2: v = new Motorboat(tempVehicleName, fuelMask); break;
            case 3: v = new Bicycle(tempVehicleName); break;
            default: v = new Scooter(tempVehicleName); break;
        }
        rental.addVehicle(v);
        append("✓ Added: " + v.toString());
        currentMenu = "main";
    }

    // REMOVE
    private void startRemove() {
        currentMenu = "remove_id";
        append("\n--- REMOVE VEHICLE ---");
        append("Enter vehicle ID to remove:");
    }

    private void handleRemoveId(String text) {
        try {
            int id = Integer.parseInt(text);
            boolean result = rental.removeVehicle(id);
            append(result ? "✓ Vehicle removed." : "✗ Vehicle not found.");
        } catch (NumberFormatException e) {
            append("Invalid ID.");
        }
        currentMenu = "main";
    }

    // LIST
    private void listVehicles() {
        append("\n--- ALL VEHICLES (sorted) ---");
        ArrayList<Vehicle> sorted = rental.getSortedVehicles();
        if (sorted.isEmpty()) { append("No vehicles."); return; }
        for (Vehicle v : sorted) append(v.toString());
        append("--- GARAGES ---");
        for (Garage g : rental.getGarages()) {
            append("Garage " + g.getNumber() + ": " + (g.isEmpty() ? "Empty" : "Occupied"));
        }
    }

    // UNPARK
    private void startUnpark() {
        currentMenu = "unpark_id";
        append("\n--- UNPARK VEHICLE ---");
        append("Enter vehicle ID to unpark:");
    }

    private void handleUnparkId(String text) {
        try {
            int id = Integer.parseInt(text);
            boolean result = rental.unparkVehicle(id);
            append(result ? "✓ Vehicle unparked." : "✗ Failed to unpark.");
        } catch (NumberFormatException e) {
            append("Invalid ID.");
        }
        currentMenu = "main";
    }

    private void append(String text) {
        output.append(text + "\n");
    }

    private void hideKeyboard() {
        InputMethodManager imm = (InputMethodManager) getSystemService(INPUT_METHOD_SERVICE);
        if (imm != null) imm.hideSoftInputFromWindow(input.getWindowToken(), 0);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        rental.saveToXml(this);
    }
}