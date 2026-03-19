package com.example.myapplication.rental;

public class Car extends Vehicle implements CombustionVehicle, Parkable {
    private final int supportedFuelMask;
    private double fuelAmount;
    private Garage garage;

    public Car(String name, int supportedFuelMask) {
        super(name);
        this.supportedFuelMask = supportedFuelMask;
        this.fuelAmount = 0.0;
    }

    public Car(String name, int supportedFuelMask, double initialFuel) {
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

    @Override
    public boolean park(Garage garage) {
        if (garage.isEmpty() && !isParked()) {
            this.garage = garage;
            garage.setParkedVehicle(this);
            return true;
        }
        return false;
    }

    @Override
    public boolean unpark() {
        if (isParked()) {
            this.garage.setParkedVehicle(null);
            this.garage = null;
            return true;
        }
        return false;
    }

    @Override
    public boolean isParked() {
        return garage != null;
    }

    @Override
    public Garage getGarage() {
        return garage;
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
        String parkedStr = isParked() ? "yes (" + garage.getNumber() + ")" : "no (-)";
        return "[" + getId() + "] Car " + getName() + 
               " | Fuel: " + getFuelString() + ", " + String.format("%.1f", getFuelAmount()) + "L" +
               " | Parked: " + parkedStr;
    }
}
