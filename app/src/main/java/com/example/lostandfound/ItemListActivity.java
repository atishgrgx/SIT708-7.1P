package com.example.lostandfound;

import android.content.Intent;
import android.database.Cursor;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.util.ArrayList;

public class ItemListActivity extends AppCompatActivity {

    Database database;
    ListView listItems;
    EditText editSearch;
    Button btnSearch, btnShowAll;

    ArrayList<String> itemNames;
    ArrayList<Integer> itemIds;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_item_list);

        database = new Database(this);

        listItems = findViewById(R.id.listItems);
        editSearch = findViewById(R.id.editSearch);
        btnSearch = findViewById(R.id.btnSearch);
        btnShowAll = findViewById(R.id.btnShowAll);

        itemNames = new ArrayList<>();
        itemIds = new ArrayList<>();

        // Load all items when screen opens
        loadAllItems();

        btnSearch.setOnClickListener(v -> {
            String searchText = editSearch.getText().toString().trim();

            if (searchText.isEmpty()) {
                Toast.makeText(this, "Please enter search text", Toast.LENGTH_SHORT).show();
            } else {
                searchItems(searchText);
            }
        });

        btnShowAll.setOnClickListener(v -> {
            editSearch.setText("");
            loadAllItems();
        });

        listItems.setOnItemClickListener((parent, view, position, id) -> {
            int selectedItemId = itemIds.get(position);

            Intent intent = new Intent(ItemListActivity.this, ItemDetailActivity.class);
            intent.putExtra("itemId", selectedItemId);
            startActivity(intent);
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadAllItems();
    }

    private void loadAllItems() {
        Cursor cursor = database.getAllItems();
        showItems(cursor);
    }

    private void searchItems(String searchText) {
        Cursor cursor = database.searchItems(searchText);
        showItems(cursor);
    }

    private void showItems(Cursor cursor) {
        itemNames.clear();
        itemIds.clear();

        if (cursor.getCount() == 0) {
            Toast.makeText(this, "No items found", Toast.LENGTH_SHORT).show();
        } else {
            while (cursor.moveToNext()) {
                int id = cursor.getInt(cursor.getColumnIndexOrThrow(Database.COL_ID));
                String postType = cursor.getString(cursor.getColumnIndexOrThrow(Database.COL_POST_TYPE));
                String name = cursor.getString(cursor.getColumnIndexOrThrow(Database.COL_NAME));
                String category = cursor.getString(cursor.getColumnIndexOrThrow(Database.COL_CATEGORY));
                String location = cursor.getString(cursor.getColumnIndexOrThrow(Database.COL_LOCATION));

                String displayText = postType + ": " + name + " (" + category + ") - " + location;

                itemNames.add(displayText);
                itemIds.add(id);
            }
        }

        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_list_item_1,
                itemNames
        );

        listItems.setAdapter(adapter);

        cursor.close();
    }
}