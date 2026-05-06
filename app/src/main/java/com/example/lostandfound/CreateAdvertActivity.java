package com.example.lostandfound;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.TextView;
import android.widget.Toast;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import java.io.InputStream;

import androidx.appcompat.app.AppCompatActivity;

public class CreateAdvertActivity extends AppCompatActivity {

    RadioGroup radioGroupPostType;
    RadioButton radioLost, radioFound;
    EditText editName, editPhone, editDescription, editDate, editLocation, editCategory;
    Button btnChooseImage, btnSaveAdvert;
    TextView textImageStatus;
    ImageView imagePreview;

    String imagePath = "";

    Database database;

    // Request code for image picker
    private static final int IMAGE_PICK_CODE = 100;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_create_advert);

        database = new Database(this);

        radioGroupPostType = findViewById(R.id.radioGroupPostType);
        radioLost = findViewById(R.id.radioLost);
        radioFound = findViewById(R.id.radioFound);

        editName = findViewById(R.id.editName);
        editPhone = findViewById(R.id.editPhone);
        editDescription = findViewById(R.id.editDescription);
        editDate = findViewById(R.id.editDate);
        editLocation = findViewById(R.id.editLocation);
        editCategory = findViewById(R.id.editCategory);

        btnChooseImage = findViewById(R.id.btnChooseImage);
        btnSaveAdvert = findViewById(R.id.btnSaveAdvert);
        textImageStatus = findViewById(R.id.textImageStatus);
        imagePreview = findViewById(R.id.imagePreview);

        btnChooseImage.setOnClickListener(v -> {
            openImagePicker();
        });

        btnSaveAdvert.setOnClickListener(v -> {
            saveAdvert();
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

    private void openImagePicker() {
        Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT);
        intent.setType("image/*");
        intent.addCategory(Intent.CATEGORY_OPENABLE);

        intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
        intent.addFlags(Intent.FLAG_GRANT_PERSISTABLE_URI_PERMISSION);

        startActivityForResult(intent, IMAGE_PICK_CODE);
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if (requestCode == IMAGE_PICK_CODE && resultCode == RESULT_OK && data != null) {
            Uri selectedImageUri = data.getData();

            if (selectedImageUri != null) {
                imagePath = selectedImageUri.toString();

                // Keep permission so detail page can read the image later
                final int takeFlags = data.getFlags() & Intent.FLAG_GRANT_READ_URI_PERMISSION;
                getContentResolver().takePersistableUriPermission(selectedImageUri, takeFlags);

                Bitmap bitmap = getSmallBitmap(selectedImageUri);

                if (bitmap != null) {
                    imagePreview.setImageBitmap(bitmap);
                } else {
                    Toast.makeText(this, "Could not load image", Toast.LENGTH_SHORT).show();
                }
                textImageStatus.setText("Image selected");

                Toast.makeText(this, "Image selected", Toast.LENGTH_SHORT).show();
            }
        }
    }

    private void saveAdvert() {
        String postType;

        if (radioLost.isChecked()) {
            postType = "Lost";
        } else {
            postType = "Found";
        }

        String name = editName.getText().toString().trim();
        String phone = editPhone.getText().toString().trim();
        String description = editDescription.getText().toString().trim();
        String date = editDate.getText().toString().trim();
        String location = editLocation.getText().toString().trim();
        String category = editCategory.getText().toString().trim();

        if (name.isEmpty()) {
            editName.setError("Name is required");
            return;
        }

        if (phone.isEmpty()) {
            editPhone.setError("Phone is required");
            return;
        }

        if (description.isEmpty()) {
            editDescription.setError("Description is required");
            return;
        }

        if (date.isEmpty()) {
            editDate.setError("Date is required");
            return;
        }

        if (location.isEmpty()) {
            editLocation.setError("Location is required");
            return;
        }

        if (category.isEmpty()) {
            editCategory.setError("Category is required");
            return;
        }

        if (imagePath.isEmpty()) {
            Toast.makeText(this, "Please choose an image", Toast.LENGTH_SHORT).show();
            return;
        }

        long timestamp = System.currentTimeMillis();

        boolean inserted = database.insertItem(
                postType,
                name,
                phone,
                description,
                date,
                location,
                category,
                imagePath,
                timestamp
        );

        if (inserted) {
            Toast.makeText(this, "Advert saved successfully", Toast.LENGTH_SHORT).show();
            finish();
        } else {
            Toast.makeText(this, "Failed to save advert", Toast.LENGTH_SHORT).show();
        }
    }
}