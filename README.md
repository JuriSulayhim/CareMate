# CareMate (Java + XML, Android Studio)

Before running: put your Google Maps API key in `app/src/main/AndroidManifest.xml` (replace `YOUR_API_KEY`).

| Screen | Layout | Java |
|---|---|---|
| 1 Home | activity_main.xml | MainActivity |
| 2 My Clothes | activity_my_clothes.xml, item_garment.xml | GarmentActivity |
| 3 Add / Edit Clothing | activity_add_clothing.xml | AddGarmentActivity |
| 4 Care Details | activity_care_details.xml | CareDetailsActivity |
| 5 Nearby Laundries | activity_nearby.xml, item_laundry.xml | LaundryActivity, AirplaneModeReceiver |
| 6 Laundry Details | activity_laundry_details.xml | LaundryDetailsActivity |
| Care Guide | activity_care_guide.xml | CareGuideActivity |

Shared: DatabaseHelper (SQLite), Garment, Laundry, CareGuide, AndroidManifest.xml, res/values, res/menu, res/drawable.
