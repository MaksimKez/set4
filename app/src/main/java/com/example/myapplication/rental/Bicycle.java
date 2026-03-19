package com.example.myapplication.rental;

public class Bicycle extends Vehicle implements Parkable {
    private Garage garage;

    public Bicycle(String name) {
        super(name);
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

    @Override
    public String toString() {
        String parkedStr = isParked() ? "yes (" + garage.getNumber() + ")" : "no (-)";
        return "[" + getId() + "] Bicycle " + getName() + 
               " | Parked: " + parkedStr;
    }
}
