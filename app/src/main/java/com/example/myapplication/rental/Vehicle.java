package com.example.myapplication.rental;

public abstract class Vehicle implements Comparable<Vehicle> {
    public static final int DIESEL = 1 << 0;
    public static final int PETROL = 1 << 1;
    public static final int LPG    = 1 << 2;
    public static final int CNG    = 1 << 3;

    private final int id;
    private String name;
    private static int nextId = 1;

    public Vehicle(String name) {
        this.id = nextId++;
        this.name = name;
    }

    public int getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    @Override
    public abstract String toString();

    @Override
    public int compareTo(Vehicle other) {
        boolean thisParked = (this instanceof Parkable) && ((Parkable) this).isParked();
        boolean otherParked = (other instanceof Parkable) && ((Parkable) other).isParked();

        if (thisParked != otherParked) {
            return thisParked ? -1 : 1;
        }

        int thisTypeRank = getTypeRank(this);
        int otherTypeRank = getTypeRank(other);
        if (thisTypeRank != otherTypeRank) {
            return Integer.compare(thisTypeRank, otherTypeRank);
        }

        int nameCmp = this.name.compareTo(other.name);
        if (nameCmp != 0) {
            return nameCmp;
        }

        int thisFuelType = (this instanceof CombustionVehicle) ? ((CombustionVehicle) this).getSupportedFuelMask() : 0;
        int otherFuelType = (other instanceof CombustionVehicle) ? ((CombustionVehicle) other).getSupportedFuelMask() : 0;
        if (thisFuelType != otherFuelType) {
            return Integer.compare(thisFuelType, otherFuelType);
        }

        double thisFuelAmount = (this instanceof CombustionVehicle) ? ((CombustionVehicle) this).getFuelAmount() : 0.0;
        double otherFuelAmount = (other instanceof CombustionVehicle) ? ((CombustionVehicle) other).getFuelAmount() : 0.0;
        return Double.compare(thisFuelAmount, otherFuelAmount);
    }

    private int getTypeRank(Vehicle v) {
        if (v instanceof Car) return 1;
        if (v instanceof Motorboat) return 2;
        if (v instanceof Bicycle) return 3;
        if (v instanceof Scooter) return 4;
        return 5;
    }
}
