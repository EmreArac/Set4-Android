package com.lab.set4;

public abstract class Vehicle implements Comparable<Vehicle> {

    private final int id;
    private String name;
    private static int nextId = 1;

    public Vehicle(String name) {
        this.id = nextId++;
        this.name = name;
    }

    public static void setNextId(int id) {
        nextId = id;
    }

    public static int getNextId() {
        return nextId;
    }

    public int getId() { return id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public int getTypeOrder() {
        if (this instanceof Car) return 0;
        if (this instanceof Motorboat) return 1;
        if (this instanceof Bicycle) return 2;
        if (this instanceof Scooter) return 3;
        return 4;
    }

    public boolean isParkedVehicle() { return false; }
    public int getGarageNumber() { return -1; }
    public int getFuelMask() { return 0; }
    public double getFuel() { return 0.0; }

    @Override
    public int compareTo(Vehicle other) {
        // 1. Parked first
        int p1 = this.isParkedVehicle() ? 0 : 1;
        int p2 = other.isParkedVehicle() ? 0 : 1;
        if (p1 != p2) return p1 - p2;

        if (this.getTypeOrder() != other.getTypeOrder())
            return this.getTypeOrder() - other.getTypeOrder();


        int nameComp = this.name.compareTo(other.name);
        if (nameComp != 0) return nameComp;


        if (this.getFuelMask() != other.getFuelMask())
            return this.getFuelMask() - other.getFuelMask();


        return Double.compare(this.getFuel(), other.getFuel());
    }

    @Override
    public abstract String toString();
}