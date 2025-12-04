package com.nam.mhike;

public class Observation {
    private long id;
    private long hikeId;
    private String observation;
    private String time;
    private String comment;
    private String locationData;
    private String imagePath;


    public Observation(long id, long hikeId, String observation, String time, String comment, String locationData, String imagePath) {
        this.id = id;
        this.hikeId = hikeId;
        this.observation = observation;
        this.time = time;
        this.comment = comment;
        this.locationData = locationData;
        this.imagePath = imagePath;
    }


    public long getId() {
        return id;
    }

    public long getHikeId() {
        return hikeId;
    }

    public String getObservation() {
        return observation;
    }

    public String getTime() {
        return time;
    }

    public String getComment() {
        return comment;
    }

    public String getLocationData() {
        return locationData;
    }

    public String getImagePath() {
        return imagePath;
    }


    public void setObservation(String observation) {
        this.observation = observation;
    }

    public void setTime(String time) {
        this.time = time;
    }

    public void setComment(String comment) {
        this.comment = comment;
    }

    public void setLocationData(String locationData) {
        this.locationData = locationData;
    }

    public void setImagePath(String imagePath) {
        this.imagePath = imagePath;
    }

    @Override
    public String toString() {
        return observation + " - when: " + time;
    }
}
