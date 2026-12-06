package com.example.caremate;

/** Represents care recommendations for a fabric (CareGuide table). */
public class CareGuide {

    private int id;
    private String garmentType;
    private String material;
    private String washMethod;
    private int temperature;        // 0 means cold water
    private String specialCare;
    private String embellishment;

    public CareGuide() {
    }

    /** "30°C" or "Cold" */
    public String getTemperatureText() {
        // Dry cleaning uses no water, so temperature does not apply
        if (washMethod != null && washMethod.equalsIgnoreCase("Dry clean")) {
            return "Not needed";
        }
        if (temperature == 0) {
            return "Cold";
        }
        return temperature + "°C";
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getGarmentType() { return garmentType; }
    public void setGarmentType(String garmentType) { this.garmentType = garmentType; }
    public String getMaterial() { return material; }
    public void setMaterial(String material) { this.material = material; }
    public String getWashMethod() { return washMethod; }
    public void setWashMethod(String washMethod) { this.washMethod = washMethod; }
    public int getTemperature() { return temperature; }
    public void setTemperature(int temperature) { this.temperature = temperature; }
    public String getSpecialCare() { return specialCare; }
    public void setSpecialCare(String specialCare) { this.specialCare = specialCare; }
    public String getEmbellishment() { return embellishment; }
    public void setEmbellishment(String embellishment) { this.embellishment = embellishment; }
}
