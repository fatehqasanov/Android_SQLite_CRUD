package com.fhasanli.crud;

import android.database.Cursor;
import android.os.Bundle;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import java.util.Locale;

public class MainActivity extends AppCompatActivity {
    private DatabaseHelper database;
    private EditText editId, editName, editPrice, editQuantity, editSearch;
    private TextView textResults, textStatsCount, textStatsValue;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        database = new DatabaseHelper(this);

        editId = findViewById(R.id.editId);
        editName = findViewById(R.id.editName);
        editPrice = findViewById(R.id.editPrice);
        editQuantity = findViewById(R.id.editQuantity);
        editSearch = findViewById(R.id.editSearch);

        textResults = findViewById(R.id.textResults);
        textStatsCount = findViewById(R.id.textStatsCount);
        textStatsValue = findViewById(R.id.textStatsValue);

        findViewById(R.id.buttonInsert).setOnClickListener(v -> insert());
        findViewById(R.id.buttonSelect).setOnClickListener(v -> showProducts());
        findViewById(R.id.buttonUpdate).setOnClickListener(v -> update());
        findViewById(R.id.buttonDelete).setOnClickListener(v -> delete());
        findViewById(R.id.buttonSearch).setOnClickListener(v -> search());

        showProducts();
    }

    private double readPrice() {
        String input = editPrice.getText().toString().trim().replace(',', '.');
        if (input.isEmpty()) {
            throw new NumberFormatException("Price is required");
        }
        double price = Double.parseDouble(input);
        if (price < 0) {
            throw new IllegalArgumentException("Price cannot be negative");
        }
        return price;
    }

    private int readQuantity() {
        String input = editQuantity.getText().toString().trim();
        if (input.isEmpty()) {
            throw new NumberFormatException("Quantity is required");
        }
        int quantity = Integer.parseInt(input);
        if (quantity < 0) {
            throw new IllegalArgumentException("Quantity cannot be negative");
        }
        return quantity;
    }

    private void insert() {
        try {
            String name = editName.getText().toString().trim();
            if (name.isEmpty()) {
                message("Product name cannot be empty");
                return;
            }
            double price = readPrice();
            int quantity = readQuantity();

            long result = database.insertProduct(name, price, quantity);
            message(result != -1 ? "Product added successfully" : "Insert failed");
            clearFields();
            showProducts();
        } catch (NumberFormatException e) {
            message("Enter valid numeric data for price and quantity");
        } catch (IllegalArgumentException e) {
            message(e.getMessage());
        }
    }

    private void update() {
        try {
            String idStr = editId.getText().toString().trim();
            if (idStr.isEmpty()) {
                message("Enter product ID to update");
                return;
            }
            int id = Integer.parseInt(idStr);

            String name = editName.getText().toString().trim();
            if (name.isEmpty()) {
                message("Product name cannot be empty");
                return;
            }
            double price = readPrice();
            int quantity = readQuantity();

            int result = database.updateProduct(id, name, price, quantity);
            message(result > 0 ? "Product updated successfully" : "Product ID not found");
            clearFields();
            showProducts();
        } catch (NumberFormatException e) {
            message("Enter valid numeric product data and ID");
        } catch (IllegalArgumentException e) {
            message(e.getMessage());
        }
    }

    private void delete() {
        try {
            String idStr = editId.getText().toString().trim();
            if (idStr.isEmpty()) {
                message("Enter a valid product ID to delete");
                return;
            }
            int id = Integer.parseInt(idStr);

            int result = database.deleteProduct(id);
            message(result > 0 ? "Product deleted successfully" : "Product ID not found");
            clearFields();
            showProducts();
        } catch (NumberFormatException e) {
            message("Enter a valid product ID");
        }
    }

    private void search() {
        String query = editSearch.getText().toString().trim();
        if (query.isEmpty()) {
            query = editName.getText().toString().trim();
        }
        if (query.isEmpty()) {
            message("Enter a search term in product name or search box");
            showProducts();
            return;
        }

        StringBuilder result = new StringBuilder();
        int matchCount = 0;

        try (Cursor cursor = database.searchProductsByName(query)) {
            while (cursor.moveToNext()) {
                int id = cursor.getInt(0);
                String name = cursor.getString(1);
                double price = cursor.getDouble(2);
                int quantity = cursor.getInt(3);

                matchCount++;

                result.append("ID: ").append(id)
                      .append("\nName: ").append(name)
                      .append("\nPrice: $").append(String.format(Locale.US, "%.2f", price))
                      .append("\nQuantity: ").append(quantity)
                      .append(" units\nSubtotal: $").append(String.format(Locale.US, "%.2f", price * quantity))
                      .append("\n----------------------------------------\n");
            }
        }

        if (matchCount > 0) {
            textResults.setText(result.toString());
            message("Found " + matchCount + " matching product(s)");
        } else {
            textResults.setText("No products found matching: \"" + query + "\"");
            message("No matching products");
        }

        updateStatistics();
    }

    private void showProducts() {
        StringBuilder result = new StringBuilder();
        try (Cursor cursor = database.getAllProducts()) {
            while (cursor.moveToNext()) {
                int id = cursor.getInt(0);
                String name = cursor.getString(1);
                double price = cursor.getDouble(2);
                int quantity = cursor.getInt(3);

                result.append("ID: ").append(id)
                      .append("\nName: ").append(name)
                      .append("\nPrice: $").append(String.format(Locale.US, "%.2f", price))
                      .append("\nQuantity: ").append(quantity)
                      .append(" units\n\n");
            }
        }
        textResults.setText(result.length() > 0 ? result.toString() : "No products available in database");
        updateStatistics();
    }

    private void updateStatistics() {
        int count = database.getProductCount();
        double totalValue = database.getTotalStockValue();

        textStatsCount.setText("Total Items: " + count);
        textStatsValue.setText(String.format(Locale.US, "Stock Value: $%.2f", totalValue));
    }

    private void clearFields() {
        editId.setText("");
        editName.setText("");
        editPrice.setText("");
        editQuantity.setText("");
        editSearch.setText("");
    }

    private void message(String text) {
        Toast.makeText(this, text, Toast.LENGTH_SHORT).show();
    }

    @Override
    protected void onDestroy() {
        if (database != null) {
            database.close();
        }
        super.onDestroy();
    }
}
