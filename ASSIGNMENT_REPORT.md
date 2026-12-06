# Mobile Application Programming: Additional Practical Assignment Report

**Student Name:** Fateh Hasanli  
**Student ID:** 57322  
**Email:** fatehqasanov@gmail.com  
**Course:** Mobile Application Programming  
**Package Name:** `com.fhasanli.crud`  
**Database Name:** `shop.db`  

---

## 1. Objective & Overview

This assignment covers local SQLite database integration, schema management (`onCreate` and `onUpgrade`), and full CRUD (Create, Read, Update, Delete) operations in Android using `SQLiteOpenHelper`.

The application manages product inventory details (`id`, `name`, `price`, `quantity`) with real-time UI binding, form validation, statistics tracking, and parameterized SQL search.

---

## 2. Database Schema

```sql
CREATE TABLE products (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    name TEXT NOT NULL,
    price REAL NOT NULL,
    quantity INTEGER NOT NULL
);
```

---

## 3. Test Log & Results

| # | Scenario | Test Input | Expected Result | Actual Result | Status |
| :--- | :--- | :--- | :--- | :--- | :--- |
| 1 | **Database Creation** | Launch app on clean installation | `shop.db` & `products` table exist | Database created on launch | **PASS** |
| 2 | **INSERT** | Monitor ($599.99, 10), Keyboard ($129.99, 20), Mouse ($49.99, 30) | Rows inserted; auto IDs generated | IDs 1, 2, 3 generated; items inserted | **PASS** |
| 3 | **SELECT** | Click "Show Products" | Display stored rows sorted by ID | All rows displayed in UI | **PASS** |
| 4 | **UPDATE** | ID=1, Name="Monitor", Price=549.99, Qty=15 | ID 1 updated; toast message | ID 1 updated to $549.99 | **PASS** |
| 5 | **DELETE** | ID=2 (Keyboard) | ID 2 removed | ID 2 deleted from SQLite | **PASS** |
| 6 | **Invalid ID** | ID=999 | Toast "Product ID not found" | Toast "Product ID not found" | **PASS** |
| 7 | **Validation: Name** | Empty Name | Block insert; show Toast | Insertion blocked | **PASS** |
| 8 | **Validation: Price** | Price = -50.00 | Block insert; show Toast | Insertion blocked | **PASS** |
| 9 | **Search** | Query = "Mon" | Return matching products | Found 1 match ("Monitor") | **PASS** |
| 10 | **Persistence** | Restart application | Database rows persist | Records persist across app launches | **PASS** |

---

## 4. Independent Extensions

1. **Parameterized Search (`searchProductsByName`):** `SELECT * FROM products WHERE name LIKE ? ORDER BY id`
2. **Total Inventory Stock Value (`getTotalStockValue`):** `SELECT COALESCE(SUM(price * quantity), 0) FROM products`
3. **Record Count (`getProductCount`):** `SELECT COUNT(*) FROM products`
4. **Input Validation:** Enforces non-empty names, non-negative prices & quantities, and decimal comma/dot substitution.

---

## 5. File Links in Repository

- **HTML Printable Report:** [ASSIGNMENT_REPORT.html](file:///C:/Users/fateh/AndroidStudioProjects/CRUD/ASSIGNMENT_REPORT.html) (Open in browser to print/save as PDF)
- **Database Helper:** [DatabaseHelper.java](file:///C:/Users/fateh/AndroidStudioProjects/CRUD/app/src/main/java/com/fhasanli/crud/DatabaseHelper.java)
- **Main Activity:** [MainActivity.java](file:///C:/Users/fateh/AndroidStudioProjects/CRUD/app/src/main/java/com/fhasanli/crud/MainActivity.java)
- **Layout File:** [activity_main.xml](file:///C:/Users/fateh/AndroidStudioProjects/CRUD/app/src/main/res/layout/activity_main.xml)
- **Instrumentation Test:** [DatabaseHelperInstrumentedTest.java](file:///C:/Users/fateh/AndroidStudioProjects/CRUD/app/src/androidTest/java/com/fhasanli/crud/DatabaseHelperInstrumentedTest.java)
