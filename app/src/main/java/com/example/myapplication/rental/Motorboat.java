package com.example.myapplication.rental;

public class Motorboat extends Vehicle implements CombustionVehicle {
    private final int supportedFuelMask;
    private double fuelAmount;

    public Motorboat(String name, int supportedFuelMask) {
        super(name);
        this.supportedFuelMask = supportedFuelMask;
        this.fuelAmount = 0.0;
    }

    public Motorboat(String name, int supportedFuelMask, double initialFuel) {
        super(name);
        this.supportedFuelMask = supportedFuelMask;
        this.fuelAmount = initialFuel;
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
    public int getSupportedFuelMask() {
        return supportedFuelMask;
    }

    @Override
    public double getFuelAmount() {
        return fuelAmount;
    }

    private String getFuelString() {
        StringBuilder sb = new StringBuilder();
        if ((supportedFuelMask & DIESEL) != 0) sb.append("DIESEL ");
        if ((supportedFuelMask & PETROL) != 0) sb.append("PETROL ");
        if ((supportedFuelMask & LPG) != 0) sb.append("LPG ");
        if ((supportedFuelMask & CNG) != 0) sb.append("CNG ");
        return sb.toString().trim();
    }

    @Override
    public String toString() {
        return "[" + getId() + "] Motorboat " + getName() + 
               " | Fuel: " + getFuelString() + ", " + String.format("%.1f", getFuelAmount()) + "L";
    }
}
