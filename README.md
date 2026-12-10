# VoltCheck ⚡

**Monthly electricity bill estimator for Android**

VoltCheck is my individual assignment for **ICT602 – Mobile Technology and Development** at Universiti Teknologi MARA (UiTM). The app estimates a household's monthly electricity bill from the units used (kWh) and a rebate percentage, and keeps every estimate in a local database on the phone so it can be viewed, edited or deleted later.

| | |
|---|---|
| **Name** | MUHAMMAD NOOR HAKIMI BIN ABDUL HALIM |
| **Student ID** | 2023582335 |
| **Course** | ICT602 – Mobile Technology and Development |
| **Assessment** | Individual Assignment |

---

## Features

- **Calculate a bill:** pick the month, enter the units used (1–1000 kWh) and choose a rebate (0–5%). The total charges and final cost appear on the same page.
- **Save to history:** every calculation can be saved to a local SQLite database, with an **UNDO** option right after saving.
- **History list:** a ListView showing each saved bill's month and final cost, ordered January to December.
- **Bill details:** tap any month to see the month, units, total charges, rebate and final cost.
- **Edit a bill:** change the month, units or rebate with a live preview of the new cost, then update the record.
- **Delete a bill:** remove a record after a confirmation dialog.
- **About page:** student details, course and a clickable link to this repository.
- **Input checks:** clear error messages, helper text and instructions guide the user.
- **Fully offline:** no internet connection or server needed.
- **Custom design:** its own colours, title bar, icons and app icon, in light mode only, with smooth tab transitions.

---

## How the bill is calculated

The bill uses the Malaysian domestic block tariff. Units are charged block by block:

| Block | Units (kWh) | Rate (sen/kWh) |
|---|---|---|
| 1 | First 200 (1 – 200) | 21.8 |
| 2 | Next 100 (201 – 300) | 33.4 |
| 3 | Next 300 (301 – 600) | 51.6 |
| 4 | Next 400 (601 – 1000) | 54.6 |

```
Total charges = sum of (units in each block × block rate)
Final cost    = Total charges − (Total charges × rebate% ÷ 100)
```

**Example: 551 kWh with a 2% rebate**

```
First 200 kWh × RM 0.218 =  RM  43.60
Next  100 kWh × RM 0.334 =  RM  33.40
Next  251 kWh × RM 0.516 =  RM 129.52
-------------------------------------
Total charges            =  RM 206.52
Rebate 2%                = −RM   4.13
Final cost               =  RM 202.39
```

The calculation uses `BigDecimal` so the amounts are exact, and results are rounded to 2 decimal places for display and storage.

---

## System flow

```
 ┌────────────┐  SAVE   ┌────────────┐  tap row  ┌──────────────┐  EDIT   ┌─────────────┐
 │ Calculator │ ──────▶ │  History   │ ────────▶ │ Bill details │ ──────▶ │ Edit record │
 │  (CREATE)  │         │ (READ all) │           │  (READ one)  │         │  (UPDATE)   │
 └────────────┘         └────────────┘           └──────┬───────┘         └─────────────┘
                                                        │ DELETE
                                                        ▼
                                                 Confirm dialog (DELETE)
```

The bottom navigation bar switches between **Calculate**, **History** and **About**.

---

## Database (SQLite)

All data is stored on the phone in `voltcheck.db` using Android's built-in SQLite. The table is created by the app the first time it runs, and every query is written in Java.

```sql
CREATE TABLE bill (
    id             INTEGER PRIMARY KEY AUTOINCREMENT,
    month          TEXT    NOT NULL,   -- January to December
    unit           INTEGER NOT NULL,   -- 1 to 1000 kWh
    rebate         INTEGER NOT NULL,   -- 0 to 5 %
    total_charges  REAL    NOT NULL,   -- RM, before rebate
    final_cost     REAL    NOT NULL    -- RM, after rebate
);
```

| Action | Screen | Java method (`BillDao`) | SQL |
|---|---|---|---|
| Create | Calculator → SAVE TO HISTORY | `insert(bill)` | `INSERT INTO bill (...) VALUES (?, ?, ?, ?, ?)` |
| Read all | History | `getAll()` | `SELECT id, month, final_cost FROM bill ORDER BY ...` |
| Read one | Bill details | `getById(id)` | `SELECT ... FROM bill WHERE id = ?` |
| Update | Edit record → UPDATE | `update(bill)` | `UPDATE bill SET ... WHERE id = ?` |
| Delete | Bill details → DELETE | `delete(id)` | `DELETE FROM bill WHERE id = ?` |

Values are passed through `?` placeholders rather than joined into the SQL text, so user input cannot change a query. The full SQL is also in [`voltcheck_database.sql`](voltcheck_database.sql) for reference.

---

## Project structure

```
app/src/main/java/com/example/voltcheck/
├── activity/      The five screens
│   ├── MainActivity.java          Calculator: calculate, reset, save
│   ├── HistoryActivity.java       ListView of saved bills, undo save
│   ├── BillDetailsActivity.java   One bill, with edit and delete
│   ├── EditBillActivity.java      Edit a bill with live preview
│   └── AboutActivity.java         Student details and repository link
├── data/          SQLite database
│   ├── BillContract.java          Table name, columns, CREATE TABLE SQL
│   ├── BillDatabaseHelper.java    SQLiteOpenHelper: creates and opens the database
│   └── BillDao.java               Insert, select, update and delete queries
├── logic/
│   ├── BillCalculator.java        Block tariff and rebate calculation
│   └── UnitValidator.java         Checks the kWh input (1–1000)
├── model/
│   └── Bill.java                  One saved bill
├── adapter/
│   └── BillAdapter.java           Fills the History ListView
├── ui/            Reusable parts of the screens
│   ├── BillInputForm.java         Month, kWh and rebate inputs
│   ├── ResultCard.java            Result shown on the Calculator
│   ├── EditPreview.java           Live preview on the Edit screen
│   ├── DeleteDialog.java          Delete confirmation dialog
│   ├── BottomNav.java             Bottom navigation and tab transitions
│   └── ...                        Small helpers
└── util/
    ├── Money.java                 Formats amounts as "RM 202.39"
    └── Months.java                Month short names and badge colours

app/src/main/res/
├── layout/        Screen layouts (XML)
├── drawable/      Icons and backgrounds
├── anim/          Tab transition animations
└── values/        Colours, styles and text
```

---

## Built with

- **Java** and **XML** layouts
- **Android Studio**, Gradle
- **SQLite** through `SQLiteOpenHelper`
- AndroidX AppCompat and Material Components
- Minimum Android 7.0 (API 24), target API 35

---

## How to run

1. Clone the repository:
   ```
   git clone https://github.com/heykeyme/voltcheck.git
   ```
2. Open the folder in **Android Studio** and let Gradle sync.
3. Connect an Android phone (with USB debugging on) or start an emulator.
4. Press **Run ▶**.

To run the calculation tests, right-click `app/src/test` and choose **Run Tests**.

To view the saved data while the app is running, open **View → Tool Windows → App Inspection → Database Inspector** in Android Studio.

---

## Notes

- The assignment brief lists block 4 as "next 300 kWh", but the range 601–1000 kWh is 400 kWh, so the app uses 400.
- The app works fully offline; nothing is sent to the internet.

---

© 2026 MUHAMMAD NOOR HAKIMI BIN ABDUL HALIM. All rights reserved.
