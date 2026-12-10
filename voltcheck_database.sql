-- =====================================================================
-- VoltCheck - Local database (SQLite, stored on the phone)
-- ICT602 Individual Assignment: Monthly electricity bill estimator
--
-- You do NOT run this file by hand. The app creates this table itself
-- the first time it opens the database:
--   app/src/main/java/com/example/voltcheck/data/BillContract.java      (SQL_CREATE_TABLE)
--   app/src/main/java/com/example/voltcheck/data/BillDatabaseHelper.java (onCreate)
-- This file is a copy of that SQL for your report / documentation.
--
-- Database file on the phone: /data/data/com.example.voltcheck/databases/voltcheck.db
-- =====================================================================

CREATE TABLE bill (
    id             INTEGER PRIMARY KEY AUTOINCREMENT,
    month          TEXT    NOT NULL
                   CHECK (month IN ('January','February','March','April','May','June',
                                    'July','August','September','October','November','December')),
    unit           INTEGER NOT NULL CHECK (unit BETWEEN 1 AND 1000),   -- kWh used
    rebate         INTEGER NOT NULL CHECK (rebate BETWEEN 0 AND 5),    -- percent, 0-5
    total_charges  REAL    NOT NULL,                                   -- RM, before rebate
    final_cost     REAL    NOT NULL                                    -- RM, after rebate
);

-- Queries the app runs (all in data/BillDao.java, values bound with ?):
--   CREATE  INSERT INTO bill (month, unit, rebate, total_charges, final_cost) VALUES (?, ?, ?, ?, ?)
--   READ    SELECT id, month, final_cost FROM bill ORDER BY CASE month WHEN 'January' THEN 1 ... END, id
--   READ    SELECT id, month, unit, rebate, total_charges, final_cost FROM bill WHERE id = ?
--   UPDATE  UPDATE bill SET month = ?, unit = ?, rebate = ?, total_charges = ?, final_cost = ? WHERE id = ?
--   DELETE  DELETE FROM bill WHERE id = ?
