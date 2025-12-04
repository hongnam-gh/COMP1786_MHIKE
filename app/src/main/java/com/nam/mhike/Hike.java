package com.nam.mhike;

public class Hike {

    private long id;
    private String name;
    private String location;
    private String date;
    private String parking;
    private double length;
    private String difficulty;
    private String description;
    private double cost;
    private String organizer;


    public Hike(long id, String name, String location, String date, String parking, double length, String difficulty, String description, double cost, String organizer) {
        this.id = id;
        this.name = name;
        this.location = location;
        this.date = date;
        this.parking = parking;
        this.length = length;
        this.difficulty = difficulty;
        this.description = description;
        this.cost = cost;
        this.organizer = organizer;
    }



    public long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getLocation() {
        return location;
    }

    public String getDate() {
        return date;
    }

    public String getParking() {
        return parking;
    }

    public double getLength() {
        return length;
    }

    public String getDifficulty() {
        return difficulty;
    }

    public String getDescription() {
        return description;
    }

    public double getCost() {
        return cost;
    }

    public String getOrganizer() { // <--- THÊM/SỬA HÀM NÀY
        return organizer;
    }

    public String toString() {

        return name +    "  |  "    + date +   "  |  "   + location;
    }


}