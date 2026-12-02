package com.example.caremate;

/** Represents a laundry service, its location, rating and services (Laundry table). */
public class Laundry {

    private int id;
    private String name;
    private double latitude;
    private double longitude;
    private boolean handWash;
    private boolean dryClean;
    private boolean delicateCleaning;
    private boolean embellishmentCare;
    private double rating;
    private String phone;
    private String address;
    private double distanceKm;   // not saved, calculated in LaundryActivity

    public Laundry() {
    }

    /** Short text like "Hand wash ✓  Delicate ✓" for the list. */
    public String getServicesText() {
        String text = "";
        if (handWash) text += "Hand wash ✓  ";
        if (dryClean) text += "Dry clean ✓  ";
        if (delicateCleaning) text += "Delicate ✓  ";
        if (embellishmentCare) text += "Embellishment ✓";
        return text.trim();
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public double getLatitude() { return latitude; }
    public void setLatitude(double latitude) { this.latitude = latitude; }
    public double getLongitude() { return longitude; }
    public void setLongitude(double longitude) { this.longitude = longitude; }
    public boolean isHandWash() { return handWash; }
    public void setHandWash(boolean handWash) { this.handWash = handWash; }
    public boolean isDryClean() { return dryClean; }
    public void setDryClean(boolean dryClean) { this.dryClean = dryClean; }
    public boolean isDelicateCleaning() { return delicateCleaning; }
    public void setDelicateCleaning(boolean delicateCleaning) { this.delicateCleaning = delicateCleaning; }
    public boolean isEmbellishmentCare() { return embellishmentCare; }
    public void setEmbellishmentCare(boolean embellishmentCare) { this.embellishmentCare = embellishmentCare; }
    public double getRating() { return rating; }
    public void setRating(double rating) { this.rating = rating; }
    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }
    public String getAddress() { return address; }
    public void setAddress(String address) { this.address = address; }
    public double getDistanceKm() { return distanceKm; }
    public void setDistanceKm(double distanceKm) { this.distanceKm = distanceKm; }
}
