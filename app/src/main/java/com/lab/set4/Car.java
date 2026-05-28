package com.lab.set4;

public class Car extends Vehicle implements CombustionVehicle, Parkable {

    private int supportedFuelMask;
    private double fuelAmount;
    private Garage garage;

    public Car(String name, int supportedFuelMask) {
        super(name);
        this.supportedFuelMask = supportedFuelMask;
    }

    @Override
    public boolean refuel(int fuelMask, double liters) {
        if (liters <= 0) return false;
        if ((supportedFuelMask & fuelMask) != 0) {
            fuelAmount += liters;
            return true;
        }
        return false;
    }

    @Override
    public int getSupportedFuelMask() { return supportedFuelMask; }

    @Override
    public double getFuelAmount() { return fuelAmount; }

    @Override
    public boolean park(Garage g) {
        if (!g.isEmpty() || garage != null) return false;
        garage = g;
        g.setParkedVehicle(this);
        return true;
    }

    @Override
    public boolean unpark() {
        if (garage == null) return false;
        garage.setParkedVehicle(null);
        garage = null;
        return true;
    }

    @Override
    public boolean isParked() { return garage != null; }

    @Override
    public Garage getGarage() { return garage; }

    @Override
    public boolean isParkedVehicle() { return isParked(); }

    @Override
    public int getGarageNumber() { return garage != null ? garage.getNumber() : -1; }

    @Override
    public int getFuelMask() { return supportedFuelMask; }

    @Override
    public double getFuel() { return fuelAmount; }

    @Override
    public String toString() {
        return "[" + getId() + "] Car: " + getName()
                + " | Fuel mask: " + supportedFuelMask
                + " | Fuel: " + fuelAmount + "L"
                + " | Parked: " + (isParked() ? "Yes (Garage " + garage.getNumber() + ")" : "No");
    }
}