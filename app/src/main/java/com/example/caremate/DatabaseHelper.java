package com.example.caremate;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import java.util.ArrayList;

/**
 * creates and manages the SQLite database.
 * Tables: garment, laundry, care_guide (same as the project report).
 */
public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String DB_NAME = "CareMateDB";
    // Version 3: embellishment rows added to the care guide
    // Version 4: real laundries in Dammam and Khobar (onUpgrade re-creates the tables)
    private static final int DB_VERSION = 5;

    // Garment table
    public static final String TABLE_GARMENT = "garment";
    public static final String COL_GARMENT_ID = "garment_id";
    public static final String COL_NAME = "name";
    public static final String COL_TYPE = "garment_type";
    public static final String COL_MATERIAL = "material";
    public static final String COL_EMBELLISHMENT = "embellishment";
    public static final String COL_IMAGE = "image_path";
    public static final String COL_DETAILS = "additional_details";
    public static final String COL_WASH = "wash_method";
    public static final String COL_TEMPERATURE = "temperature";

    // Laundry table
    public static final String TABLE_LAUNDRY = "laundry";
    public static final String COL_LAUNDRY_ID = "laundry_id";
    public static final String COL_LAUNDRY_NAME = "name";
    public static final String COL_LAT = "latitude";
    public static final String COL_LNG = "longitude";
    public static final String COL_HAND_WASH = "hand_wash";
    public static final String COL_DRY_CLEAN = "dry_clean";
    public static final String COL_DELICATE = "delicate_cleaning";
    public static final String COL_RATING = "rating";
    public static final String COL_EMBELLISHMENT_CARE = "embellishment_care";
    public static final String COL_PHONE = "phone";
    public static final String COL_ADDRESS = "address";

    // CareGuide table
    public static final String TABLE_CARE = "care_guide";
    public static final String COL_CARE_ID = "care_id";
    public static final String COL_CARE_TYPE = "garment_type";
    public static final String COL_CARE_MATERIAL = "material";
    public static final String COL_CARE_WASH = "wash_method";
    public static final String COL_CARE_TEMP = "temperature";
    public static final String COL_CARE_SPECIAL = "special_care";
    public static final String COL_CARE_EMBELLISHMENT = "embellishment";

    public DatabaseHelper(Context context) {
        super(context, DB_NAME, null, DB_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        String sqlGarment = "CREATE TABLE " + TABLE_GARMENT + " ( " +
                COL_GARMENT_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COL_NAME + " TEXT NOT NULL, " +
                COL_TYPE + " TEXT, " +
                COL_MATERIAL + " TEXT, " +
                COL_EMBELLISHMENT + " TEXT, " +
                COL_IMAGE + " TEXT, " +
                COL_DETAILS + " TEXT, " +
                COL_WASH + " TEXT, " +
                COL_TEMPERATURE + " TEXT );";
        db.execSQL(sqlGarment);

        String sqlLaundry = "CREATE TABLE " + TABLE_LAUNDRY + " ( " +
                COL_LAUNDRY_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COL_LAUNDRY_NAME + " TEXT NOT NULL, " +
                COL_LAT + " REAL, " +
                COL_LNG + " REAL, " +
                COL_HAND_WASH + " INTEGER, " +
                COL_DRY_CLEAN + " INTEGER, " +
                COL_DELICATE + " INTEGER, " +
                COL_RATING + " REAL, " +
                COL_EMBELLISHMENT_CARE + " INTEGER, " +
                COL_PHONE + " TEXT, " +
                COL_ADDRESS + " TEXT );";
        db.execSQL(sqlLaundry);

        String sqlCare = "CREATE TABLE " + TABLE_CARE + " ( " +
                COL_CARE_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COL_CARE_TYPE + " TEXT, " +
                COL_CARE_MATERIAL + " TEXT, " +
                COL_CARE_WASH + " TEXT, " +
                COL_CARE_TEMP + " INTEGER, " +
                COL_CARE_SPECIAL + " TEXT, " +
                COL_CARE_EMBELLISHMENT + " TEXT );";
        db.execSQL(sqlCare);

        addSampleData(db);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_GARMENT);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_LAUNDRY);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_CARE);
        onCreate(db);
    }

    // ------------------------------------------------------------------ sample data

    private void addSampleData(SQLiteDatabase db) {
        // Care guide (one row per material)
        insertCare(db, "Silk blend", "Hand wash", 30, "Use a mild detergent. Do not wring. Dry flat in the shade and iron on low heat.");
        insertCare(db, "Silk", "Dry clean", 0, "Dry clean only. Keep on a padded hanger away from sunlight.");
        insertCare(db, "Chiffon", "Hand wash", 0, "Wash in cold water. Roll in a towel to dry. Iron on the lowest heat.");
        insertCare(db, "Crepe", "Hand wash", 30, "Do not soak for long. Hang to dry and iron inside out.");
        insertCare(db, "Satin", "Hand wash", 0, "Wash in cold water and dry flat away from heat.");
        insertCare(db, "Lace", "Hand wash", 0, "Wash inside a mesh bag. Dry flat.");
        insertCare(db, "Cotton", "Machine (gentle)", 40, "Wash with similar colours. Tumble dry low or hang to dry.");
        insertCare(db, "Linen", "Machine (gentle)", 30, "Iron while still a little damp.");

        // Care guide for embellishments (FR4). These rows are for any material.
        insertEmbellishmentCare(db, "Embroidery", "Hand wash", 30, "Turn inside out to protect the embroidery. Do not iron directly on it.");
        insertEmbellishmentCare(db, "Beads", "Hand wash", 0, "Hand wash only and never tumble dry, beads can come loose.");
        insertEmbellishmentCare(db, "Sequins", "Hand wash", 0, "Turn inside out. Do not iron directly on sequins.");

        // Sample clothes
        insertGarment(db, new Garment("Black Abaya", "Abaya", "Silk blend", "Embroidery", "Hand wash", "30°C",
                "Turn inside out to protect the embroidery. Use a mild detergent. Dry flat in the shade.", ""));
        insertGarment(db, new Garment("Pink Dress", "Clothes", "Cotton", "None", "Machine (gentle)", "40°C",
                "Wash with similar colours. Tumble dry low or hang to dry.", ""));
        insertGarment(db, new Garment("Silk Scarf", "Scarf", "Silk", "None", "Dry clean", "Not needed",
                "Dry clean only. Keep on a padded hanger away from sunlight.", ""));

        //Laundry List
        insertLaundry(db, "Jeeves - London's Finest Dry Cleaners", 26.3821, 50.0984, 1, 1, 1, 1, 3.5, "+966599904499",
                "Ali bin Abi Talib St, Al Shifa, Dammam 32236");
        insertLaundry(db, "Ada Eco Laundries & Restoration - مغاسل أداء ايكو", 26.3644, 50.0928, 1, 1, 1, 1, 3.4, "+966534606007",
                "EAPB5358, Ash Shulah, Dammam 34261");
        // hand wash and embellishment care not confirmed -> 0
        insertLaundry(db, "مغسلة وي كير الشعلة (We Care Laundry)", 26.3688, 50.0915, 0, 1, 1, 0, 4.4, "+966543226130",
                "Zuhair Bin Al Qais St, Ash Shulah, Dammam 34261");
        // hand wash not confirmed -> 0
        insertLaundry(db, "مغاسل النظافة الكبرى للملابس MEGA CLEAN", 26.4007, 50.0983, 0, 1, 1, 1, 4.4, "+966504438166",
                "C32X+78X, Al Jamiyin, Dammam 32254");
        // embellishment care not confirmed -> 0
        insertLaundry(db, "Lavndry", 26.3501, 50.1948, 1, 1, 1, 0, 3.8, "+966505574440",
                "952V+2WW, Al Rakah Al Janubiyah, Al Khobar 34226");

        // no phone number listed -> "" (the Call button shows "No phone number")
        // no service confirmed -> all 0 (it only appears under the "All" filter)
        insertLaundry(db, "Awal Modern Laundry", 26.3455, 50.0992, 0, 0, 0, 0, 2.2, "",
                "83WX+5MX, Dammam 34262");
    }

    private void insertCare(SQLiteDatabase db, String material, String wash, int temp, String special) {
        ContentValues values = new ContentValues();
        values.put(COL_CARE_TYPE, "Any");
        values.put(COL_CARE_MATERIAL, material);
        values.put(COL_CARE_WASH, wash);
        values.put(COL_CARE_TEMP, temp);
        values.put(COL_CARE_SPECIAL, special);
        values.put(COL_CARE_EMBELLISHMENT, "Any");
        db.insert(TABLE_CARE, null, values);
    }

    private void insertEmbellishmentCare(SQLiteDatabase db, String embellishment, String wash, int temp, String special) {
        ContentValues values = new ContentValues();
        values.put(COL_CARE_TYPE, "Any");
        values.put(COL_CARE_MATERIAL, "Any");
        values.put(COL_CARE_WASH, wash);
        values.put(COL_CARE_TEMP, temp);
        values.put(COL_CARE_SPECIAL, special);
        values.put(COL_CARE_EMBELLISHMENT, embellishment);
        db.insert(TABLE_CARE, null, values);
    }

    private void insertLaundry(SQLiteDatabase db, String name, double lat, double lng, int handWash,
                               int dryClean, int delicate, int embellishment, double rating,
                               String phone, String address) {
        ContentValues values = new ContentValues();
        values.put(COL_LAUNDRY_NAME, name);
        values.put(COL_LAT, lat);
        values.put(COL_LNG, lng);
        values.put(COL_HAND_WASH, handWash);
        values.put(COL_DRY_CLEAN, dryClean);
        values.put(COL_DELICATE, delicate);
        values.put(COL_EMBELLISHMENT_CARE, embellishment);
        values.put(COL_RATING, rating);
        values.put(COL_PHONE, phone);
        values.put(COL_ADDRESS, address);
        db.insert(TABLE_LAUNDRY, null, values);
    }

    // ------------------------------------------------------------------ garments (FR1, FR2)

    private ContentValues garmentValues(Garment garment) {
        ContentValues values = new ContentValues();
        values.put(COL_NAME, garment.getName());
        values.put(COL_TYPE, garment.getType());
        values.put(COL_MATERIAL, garment.getMaterial());
        values.put(COL_EMBELLISHMENT, garment.getEmbellishment());
        values.put(COL_WASH, garment.getWashMethod());
        values.put(COL_TEMPERATURE, garment.getTemperature());
        values.put(COL_DETAILS, garment.getSpecialCare());
        values.put(COL_IMAGE, garment.getImagePath());
        return values;
    }

    private long insertGarment(SQLiteDatabase db, Garment garment) {
        return db.insert(TABLE_GARMENT, null, garmentValues(garment));
    }

    /** Insert method: returns the id of the new row */
    public long addGarment(Garment garment) {
        SQLiteDatabase db = this.getWritableDatabase();
        return insertGarment(db, garment);
    }

    /** Update method */
    public boolean updateGarment(Garment garment) {
        SQLiteDatabase db = this.getWritableDatabase();
        return db.update(TABLE_GARMENT, garmentValues(garment),
                COL_GARMENT_ID + "=" + garment.getId(), null) > 0;
    }

    /** Delete method */
    public boolean deleteGarment(int id) {
        SQLiteDatabase db = this.getWritableDatabase();
        return db.delete(TABLE_GARMENT, COL_GARMENT_ID + "=" + id, null) > 0;
    }

    /** All garments, newest first */
    public ArrayList<Garment> getAllGarments() {
        ArrayList<Garment> list = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT * FROM " + TABLE_GARMENT +
                " ORDER BY " + COL_GARMENT_ID + " DESC", null);
        while (cursor.moveToNext()) {
            list.add(readGarment(cursor));
        }
        cursor.close();
        return list;
    }

    /** One garment by id, or null if it was deleted */
    public Garment getGarment(int id) {
        Garment garment = null;
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT * FROM " + TABLE_GARMENT +
                " WHERE " + COL_GARMENT_ID + "=" + id, null);
        if (cursor.moveToFirst()) {
            garment = readGarment(cursor);
        }
        cursor.close();
        return garment;
    }

    private Garment readGarment(Cursor cursor) {
        int idCol = cursor.getColumnIndex(COL_GARMENT_ID);
        int nameCol = cursor.getColumnIndex(COL_NAME);
        int typeCol = cursor.getColumnIndex(COL_TYPE);
        int materialCol = cursor.getColumnIndex(COL_MATERIAL);
        int embCol = cursor.getColumnIndex(COL_EMBELLISHMENT);
        int washCol = cursor.getColumnIndex(COL_WASH);
        int tempCol = cursor.getColumnIndex(COL_TEMPERATURE);
        int detailsCol = cursor.getColumnIndex(COL_DETAILS);
        int imageCol = cursor.getColumnIndex(COL_IMAGE);

        Garment garment = new Garment();
        garment.setId(cursor.getInt(idCol));
        garment.setName(cursor.getString(nameCol));
        garment.setType(cursor.getString(typeCol));
        garment.setMaterial(cursor.getString(materialCol));
        garment.setEmbellishment(cursor.getString(embCol));
        garment.setWashMethod(cursor.getString(washCol));
        garment.setTemperature(cursor.getString(tempCol));
        garment.setSpecialCare(cursor.getString(detailsCol));
        garment.setImagePath(cursor.getString(imageCol));
        return garment;
    }

    // ------------------------------------------------------------------ laundries (FR5, FR6, FR7)

    /**
     * @param serviceColumn for example COL_HAND_WASH, or null to get all laundries
     */
    public ArrayList<Laundry> getLaundries(String serviceColumn) {
        ArrayList<Laundry> list = new ArrayList<>();
        String sql = "SELECT * FROM " + TABLE_LAUNDRY;
        if (serviceColumn != null) {
            sql += " WHERE " + serviceColumn + "=1";
        }
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery(sql, null);
        while (cursor.moveToNext()) {
            list.add(readLaundry(cursor));
        }
        cursor.close();
        return list;
    }

    public Laundry getLaundry(int id) {
        Laundry laundry = null;
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT * FROM " + TABLE_LAUNDRY +
                " WHERE " + COL_LAUNDRY_ID + "=" + id, null);
        if (cursor.moveToFirst()) {
            laundry = readLaundry(cursor);
        }
        cursor.close();
        return laundry;
    }

    private Laundry readLaundry(Cursor cursor) {
        int idCol = cursor.getColumnIndex(COL_LAUNDRY_ID);
        int nameCol = cursor.getColumnIndex(COL_LAUNDRY_NAME);
        int latCol = cursor.getColumnIndex(COL_LAT);
        int lngCol = cursor.getColumnIndex(COL_LNG);
        int handCol = cursor.getColumnIndex(COL_HAND_WASH);
        int dryCol = cursor.getColumnIndex(COL_DRY_CLEAN);
        int delicateCol = cursor.getColumnIndex(COL_DELICATE);
        int embCol = cursor.getColumnIndex(COL_EMBELLISHMENT_CARE);
        int ratingCol = cursor.getColumnIndex(COL_RATING);
        int phoneCol = cursor.getColumnIndex(COL_PHONE);
        int addressCol = cursor.getColumnIndex(COL_ADDRESS);

        Laundry laundry = new Laundry();
        laundry.setId(cursor.getInt(idCol));
        laundry.setName(cursor.getString(nameCol));
        laundry.setLatitude(cursor.getDouble(latCol));
        laundry.setLongitude(cursor.getDouble(lngCol));
        laundry.setHandWash(cursor.getInt(handCol) == 1);
        laundry.setDryClean(cursor.getInt(dryCol) == 1);
        laundry.setDelicateCleaning(cursor.getInt(delicateCol) == 1);
        laundry.setEmbellishmentCare(cursor.getInt(embCol) == 1);
        laundry.setRating(cursor.getDouble(ratingCol));
        laundry.setPhone(cursor.getString(phoneCol));
        laundry.setAddress(cursor.getString(addressCol));
        return laundry;
    }

    // ------------------------------------------------------------------ care guide (FR3, FR4)

    public ArrayList<CareGuide> getAllCareGuides() {
        ArrayList<CareGuide> list = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT * FROM " + TABLE_CARE, null);
        while (cursor.moveToNext()) {
            list.add(readCare(cursor));
        }
        cursor.close();
        return list;
    }

    /** Finds the care guide for a material (not case sensitive), or null if there is none */
    public CareGuide getCareGuide(String material) {
        CareGuide care = null;
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT * FROM " + TABLE_CARE +
                " WHERE " + COL_CARE_MATERIAL + " = ? COLLATE NOCASE", new String[]{material});
        if (cursor.moveToFirst()) {
            care = readCare(cursor);
        }
        cursor.close();
        return care;
    }

    /** Finds the care guide for an embellishment such as Beads (not case sensitive), or null */
    public CareGuide getEmbellishmentCare(String embellishment) {
        CareGuide care = null;
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT * FROM " + TABLE_CARE +
                " WHERE " + COL_CARE_EMBELLISHMENT + " = ? COLLATE NOCASE", new String[]{embellishment});
        if (cursor.moveToFirst()) {
            care = readCare(cursor);
        }
        cursor.close();
        return care;
    }

    private CareGuide readCare(Cursor cursor) {
        int idCol = cursor.getColumnIndex(COL_CARE_ID);
        int typeCol = cursor.getColumnIndex(COL_CARE_TYPE);
        int materialCol = cursor.getColumnIndex(COL_CARE_MATERIAL);
        int washCol = cursor.getColumnIndex(COL_CARE_WASH);
        int tempCol = cursor.getColumnIndex(COL_CARE_TEMP);
        int specialCol = cursor.getColumnIndex(COL_CARE_SPECIAL);
        int embCol = cursor.getColumnIndex(COL_CARE_EMBELLISHMENT);

        CareGuide care = new CareGuide();
        care.setId(cursor.getInt(idCol));
        care.setGarmentType(cursor.getString(typeCol));
        care.setMaterial(cursor.getString(materialCol));
        care.setWashMethod(cursor.getString(washCol));
        care.setTemperature(cursor.getInt(tempCol));
        care.setSpecialCare(cursor.getString(specialCol));
        care.setEmbellishment(cursor.getString(embCol));
        return care;
    }
}
