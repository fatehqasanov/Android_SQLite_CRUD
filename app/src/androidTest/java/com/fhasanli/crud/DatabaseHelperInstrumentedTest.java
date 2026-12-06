package com.fhasanli.crud;

import android.content.Context;
import android.database.Cursor;
import androidx.test.core.app.ApplicationProvider;
import androidx.test.ext.junit.runners.AndroidJUnit4;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

@RunWith(AndroidJUnit4.class)
public class DatabaseHelperInstrumentedTest {

    private DatabaseHelper databaseHelper;

    @Before
    public void setUp() {
        Context context = ApplicationProvider.getApplicationContext();
        context.deleteDatabase("shop.db");
        databaseHelper = new DatabaseHelper(context);
    }

    @After
    public void tearDown() {
        if (databaseHelper != null) {
            databaseHelper.close();
        }
    }

    @Test
    public void testDatabaseCreationAndInsert() {
        long id1 = databaseHelper.insertProduct("Monitor", 599.99, 10);
        long id2 = databaseHelper.insertProduct("Keyboard", 129.99, 20);
        long id3 = databaseHelper.insertProduct("Mouse", 49.99, 30);

        assertTrue(id1 > 0);
        assertTrue(id2 > 0);
        assertTrue(id3 > 0);
        assertEquals(3, databaseHelper.getProductCount());
    }

    @Test
    public void testSelectAllProducts() {
        databaseHelper.insertProduct("Monitor", 599.99, 10);
        databaseHelper.insertProduct("Keyboard", 129.99, 20);

        try (Cursor cursor = databaseHelper.getAllProducts()) {
            assertEquals(2, cursor.getCount());
            assertTrue(cursor.moveToFirst());
            assertEquals("Monitor", cursor.getString(1));
            assertEquals(599.99, cursor.getDouble(2), 0.001);
            assertEquals(10, cursor.getInt(3));
        }
    }

    @Test
    public void testUpdateProduct() {
        long id = databaseHelper.insertProduct("Monitor", 599.99, 10);
        int rows = databaseHelper.updateProduct((int) id, "Monitor", 549.99, 15);

        assertEquals(1, rows);

        try (Cursor cursor = databaseHelper.getAllProducts()) {
            assertTrue(cursor.moveToFirst());
            assertEquals(549.99, cursor.getDouble(2), 0.001);
            assertEquals(15, cursor.getInt(3));
        }
    }

    @Test
    public void testDeleteProduct() {
        databaseHelper.insertProduct("Monitor", 599.99, 10);
        long id2 = databaseHelper.insertProduct("Keyboard", 129.99, 20);

        int deleted = databaseHelper.deleteProduct((int) id2);
        assertEquals(1, deleted);
        assertEquals(1, databaseHelper.getProductCount());
    }

    @Test
    public void testSearchByName() {
        databaseHelper.insertProduct("Gaming Laptop", 1200.00, 5);
        databaseHelper.insertProduct("Laptop Stand", 45.00, 15);
        databaseHelper.insertProduct("USB Cable", 10.00, 50);

        try (Cursor cursor = databaseHelper.searchProductsByName("Laptop")) {
            assertEquals(2, cursor.getCount());
        }
    }

    @Test
    public void testTotalStockValue() {
        databaseHelper.insertProduct("Monitor", 500.00, 2); // 1000.00
        databaseHelper.insertProduct("Keyboard", 100.00, 5); // 500.00

        double expectedTotal = 1500.00;
        assertEquals(expectedTotal, databaseHelper.getTotalStockValue(), 0.001);
    }
}
