package com.example.lostandfound;

import android.database.Cursor;
import android.net.Uri;
import android.os.Bundle;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import java.io.InputStream;

import androidx.appcompat.app.AppCompatActivity;

public class ItemDetailActivity extends AppCompatActivity {

    Database database;

    TextView textTitle, textTimeAgo, textPostType, textCategory, textPhone;
    TextView textDate, textLocation, textDescription, textImage;
    ImageView detailImage;
    Button btnRemove;

    int itemId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_item_detail);

        database = new Database(this);

        textTitle = findViewById(R.id.textTitle);
        textTimeAgo = findViewById(R.id.textTimeAgo);
        textPostType = findViewById(R.id.textPostType);
        textCategory = findViewById(R.id.textCategory);
        textPhone = findViewById(R.id.textPhone);
        textDate = findViewById(R.id.textDate);
        textLocation = findViewById(R.id.textLocation);
        textDescription = findViewById(R.id.textDescription);
        textImage = findViewById(R.id.textImage);
        detailImage = findViewById(R.id.detailImage);
        btnRemove = findViewById(R.id.btnRemove);

        itemId = getIntent().getIntExtra("itemId", -1);

        if (itemId == -1) {
            Toast.makeText(this, "Item not found", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        loadItemDetails();

        btnRemove.setOnClickListener(v -> {
            boolean deleted = database.deleteItem(itemId);

            if (deleted) {
                Toast.makeText(this, "Item removed", Toast.LENGTH_SHORT).show();
                finish();
            } else {
                Toast.makeText(this, "Failed to remove item", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private Bitmap getSmallBitmap(Uri imageUri) {
        try {
            // First read only image size, not the full image
            BitmapFactory.Options options = new BitmapFactory.Options();
            options.inJustDecodeBounds = true;

            InputStream inputStream = getContentResolver().openInputStream(imageUri);
            BitmapFactory.decodeStream(inputStream, null, options);

            if (inputStream != null) {
                inputStream.close();
            }

            // Resize image for display
            options.inSampleSize = calculateInSampleSize(options, 600, 600);
            options.inJustDecodeBounds = false;

            InputStream inputStream2 = getContentResolver().openInputStream(imageUri);
            Bitmap bitmap = BitmapFactory.decodeStream(inputStream2, null, options);

            if (inputStream2 != null) {
                inputStream2.close();
            }

            return bitmap;

        } catch (Exception e) {
            return null;
        }
    }

    private int calculateInSampleSize(BitmapFactory.Options options, int reqWidth, int reqHeight) {
        int height = options.outHeight;
        int width = options.outWidth;
        int inSampleSize = 1;

        if (height > reqHeight || width > reqWidth) {
            int halfHeight = height / 2;
            int halfWidth = width / 2;

            while ((halfHeight / inSampleSize) >= reqHeight
                    && (halfWidth / inSampleSize) >= reqWidth) {
                inSampleSize = inSampleSize * 2;
            }
        }

        return inSampleSize;
    }

    private void loadItemDetails() {
        Cursor cursor = database.getItemById(itemId);

        if (cursor.getCount() == 0) {
            Toast.makeText(this, "No item details found", Toast.LENGTH_SHORT).show();
            cursor.close();
            finish();
            return;
        }

        if (cursor.moveToFirst()) {
            String postType = cursor.getString(cursor.getColumnIndexOrThrow(Database.COL_POST_TYPE));
            String name = cursor.getString(cursor.getColumnIndexOrThrow(Database.COL_NAME));
            String phone = cursor.getString(cursor.getColumnIndexOrThrow(Database.COL_PHONE));
            String description = cursor.getString(cursor.getColumnIndexOrThrow(Database.COL_DESCRIPTION));
            String date = cursor.getString(cursor.getColumnIndexOrThrow(Database.COL_DATE));
            String location = cursor.getString(cursor.getColumnIndexOrThrow(Database.COL_LOCATION));
            String category = cursor.getString(cursor.getColumnIndexOrThrow(Database.COL_CATEGORY));
            String imagePath = cursor.getString(cursor.getColumnIndexOrThrow(Database.COL_IMAGE_PATH));
            long timestamp = cursor.getLong(cursor.getColumnIndexOrThrow(Database.COL_TIMESTAMP));

            textTitle.setText(postType + ": " + name);
            textTimeAgo.setText(getTimeAgo(timestamp));
            textPostType.setText("Post Type: " + postType);
            textCategory.setText("Category: " + category);
            textPhone.setText("Phone: " + phone);
            textDate.setText("Date: " + date);
            textLocation.setText("Location: " + location);
            textDescription.setText("Description: " + description);

            if (imagePath == null || imagePath.isEmpty()) {
                textImage.setText("Image: No image selected");
            } else {
                textImage.setText("Image:");

                try {
                    Uri imageUri = Uri.parse(imagePath);

                    Bitmap bitmap = getSmallBitmap(imageUri);

                    if (bitmap != null) {
                        detailImage.setImageBitmap(bitmap);
                    } else {
                        textImage.setText("Image: Could not load image");
                    }

                } catch (Exception e) {
                    textImage.setText("Image: Could not load image");
                }
            }
        }

        cursor.close();
    }

    private String getTimeAgo(long timestamp) {
        long currentTime = System.currentTimeMillis();
        long difference = currentTime - timestamp;

        long seconds = difference / 1000;
        long minutes = seconds / 60;
        long hours = minutes / 60;
        long days = hours / 24;

        if (days > 0) {
            return days + " days ago";
        } else if (hours > 0) {
            return hours + " hours ago";
        } else if (minutes > 0) {
            return minutes + " minutes ago";
        } else {
            return "Just now";
        }
    }
}