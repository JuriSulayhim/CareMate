package com.example.caremate;

/** Represents a garment stored by the user (Garment table). */
public class Garment {

    private int id;
    private String name;
    private String type;            // Abaya, Clothes, Scarf or Delicate
    private String material;
    private String embellishment;   // None, Embroidery, Beads, Sequins
    private String washMethod;
    private String temperature;
    private String specialCare;     // saved in the additional_details column
    private String imagePath;       // optional photo file

    public Garment() {
    }

    public Garment(String name, String type, String material, String embellishment,
                   String washMethod, String temperature, String specialCare, String imagePath) {
        this.name = name;
        this.type = type;
        this.material = material;
        this.embellishment = embellishment;
        this.washMethod = washMethod;
        this.temperature = temperature;
        this.specialCare = specialCare;
        this.imagePath = imagePath;
    }

    /** A garment is delicate if its type is Delicate, its fabric is delicate, or it has embellishments. */
    public boolean isDelicate() {
        String m = material.toLowerCase();
        boolean delicateFabric = m.contains("silk") || m.contains("chiffon") || m.contains("crepe")
                || m.contains("satin") || m.contains("lace");
        boolean hasEmbellishment = !embellishment.isEmpty() && !embellishment.equalsIgnoreCase("None");
        return type.equalsIgnoreCase("Delicate") || delicateFabric || hasEmbellishment;
    }

    /** Colour of the box shown when there is no photo. */
    public int getColorRes() {
        if (type.equalsIgnoreCase("Abaya")) {
            return R.color.abaya;
        } else if (type.equalsIgnoreCase("Clothes")) {
            return R.color.clothes;
        } else if (type.equalsIgnoreCase("Scarf")) {
            return R.color.scarf;
        } else {
            return R.color.delicate;
        }
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getType() { return type; }
    public void setType(String type) { this.type = type; }
    public String getMaterial() { return material; }
    public void setMaterial(String material) { this.material = material; }
    public String getEmbellishment() { return embellishment; }
    public void setEmbellishment(String embellishment) { this.embellishment = embellishment; }
    public String getWashMethod() { return washMethod; }
    public void setWashMethod(String washMethod) { this.washMethod = washMethod; }
    public String getTemperature() { return temperature; }
    public void setTemperature(String temperature) { this.temperature = temperature; }
    public String getSpecialCare() { return specialCare; }
    public void setSpecialCare(String specialCare) { this.specialCare = specialCare; }
    public String getImagePath() { return imagePath; }
    public void setImagePath(String imagePath) { this.imagePath = imagePath; }
}
