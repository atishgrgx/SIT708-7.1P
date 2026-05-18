package com.example.lostandfound;

import android.Manifest;
import android.annotation.SuppressLint;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.location.Address;
import android.location.Geocoder;
import android.location.Location;
import android.location.LocationManager;
import android.net.Uri;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;

import com.google.android.libraries.places.api.Places;
import com.google.android.libraries.places.api.model.Place;
import com.google.android.libraries.places.widget.Autocomplete;
import com.google.android.libraries.places.widget.model.AutocompleteActivityMode;

import java.io.InputStream;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;

public class CreateAdvertActivity extends AppCompatActivity {

    private RadioGroup radioGroupPostType;
    private RadioButton radioLost, radioFound;
    private EditText editName, editPhone, editDescription, editDate, editLocation, editCategory;
    private Button btnChooseImage, btnSaveAdvert, btnGetCurrentLocation;
    private TextView textImageStatus;
    private ImageView imagePreview;

    private LocationManager locationManager;
    private Database database;

    private static final int IMAGE_PICK_CODE = 100;
    private static final int LOCATION_PERMISSION_CODE = 200;
    private static final int AUTOCOMPLETE_REQUEST_CODE = 300;

    private double selectedLatitude = -37.8136;
    private double selectedLongitude = 144.9631;

    private String imagePath = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_create_advert);

        database = new Database(this);
        locationManager = (LocationManager) getSystemService(Context.LOCATION_SERVICE);

        initialiseViews();
        initialisePlaces();
        setupListeners();
    }

    private void initialiseViews() {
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
        btnGetCurrentLocation = findViewById(R.id.btnGetCurrentLocation);

        textImageStatus = findViewById(R.id.textImageStatus);
        imagePreview = findViewById(R.id.imagePreview);
    }

    private void initialisePlaces() {
        if (!Places.isInitialized()) {
            Places.initialize(getApplicationContext(), "AIzaSyCIvpOQVDxxabMChtyZcZIHkTnBKYMzqOs");
        }
    }

    private void setupListeners() {
        btnChooseImage.setOnClickListener(v -> openImagePicker());

        btnSaveAdvert.setOnClickListener(v -> saveAdvert());

        btnGetCurrentLocation.setOnClickListener(v -> getCurrentLocation());

        editLocation.setFocusable(false);
        editLocation.setOnClickListener(v -> openPlaceAutocomplete());
    }

    private void openPlaceAutocomplete() {
        List<Place.Field> fields = Arrays.asList(
                Place.Field.ID,
                Place.Field.NAME,
                Place.Field.ADDRESS,
                Place.Field.LAT_LNG
        );

        Intent intent = new Autocomplete.IntentBuilder(
                AutocompleteActivityMode.OVERLAY,
                fields
        ).build(this);

        startActivityForResult(intent, AUTOCOMPLETE_REQUEST_CODE);
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if (requestCode == IMAGE_PICK_CODE && resultCode == RESULT_OK && data != null) {
            handleSelectedImage(data);
        }

        if (requestCode == AUTOCOMPLETE_REQUEST_CODE && resultCode == RESULT_OK && data != null) {
            handleSelectedPlace(data);
        }
    }

    private void handleSelectedPlace(Intent data) {
        Place place = Autocomplete.getPlaceFromIntent(data);

        editLocation.setText(place.getAddress());

        if (place.getLatLng() != null) {
            selectedLatitude = place.getLatLng().latitude;
            selectedLongitude = place.getLatLng().longitude;
        }

        showMessage("Place selected");
    }


    private void openImagePicker() {
        Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT);
        intent.setType("image/*");
        intent.addCategory(Intent.CATEGORY_OPENABLE);

        intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
        intent.addFlags(Intent.FLAG_GRANT_PERSISTABLE_URI_PERMISSION);

        startActivityForResult(intent, IMAGE_PICK_CODE);
    }

    private void handleSelectedImage(Intent data) {
        Uri selectedImageUri = data.getData();

        if (selectedImageUri == null) {
            showMessage("Could not select image");
            return;
        }

        imagePath = selectedImageUri.toString();

        final int takeFlags = data.getFlags() & Intent.FLAG_GRANT_READ_URI_PERMISSION;
        getContentResolver().takePersistableUriPermission(selectedImageUri, takeFlags);

        Bitmap bitmap = getSmallBitmap(selectedImageUri);

        if (bitmap != null) {
            imagePreview.setImageBitmap(bitmap);
            textImageStatus.setText("Image selected");
            showMessage("Image selected");
        } else {
            showMessage("Could not load image");
        }
    }

    private Bitmap getSmallBitmap(Uri imageUri) {
        try {
            BitmapFactory.Options options = new BitmapFactory.Options();
            options.inJustDecodeBounds = true;

            InputStream inputStream = getContentResolver().openInputStream(imageUri);
            BitmapFactory.decodeStream(inputStream, null, options);

            if (inputStream != null) {
                inputStream.close();
            }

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

    private String getAddressFromLocation(double latitude, double longitude) {
        try {
            Geocoder geocoder = new Geocoder(this, Locale.getDefault());
            List<Address> addresses = geocoder.getFromLocation(latitude, longitude, 1);

            if (addresses != null && addresses.size() > 0) {
                String fullAddress = addresses.get(0).getAddressLine(0);

                if (fullAddress != null) {
                    return fullAddress;
                }
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return "Current Location";
    }

    @SuppressLint("MissingPermission")
    private void getCurrentLocation() {
        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION)
                != PackageManager.PERMISSION_GRANTED) {

            ActivityCompat.requestPermissions(
                    this,
                    new String[]{Manifest.permission.ACCESS_FINE_LOCATION},
                    LOCATION_PERMISSION_CODE
            );

            return;
        }

        Location location = locationManager.getLastKnownLocation(LocationManager.GPS_PROVIDER);

        if (location == null) {
            location = locationManager.getLastKnownLocation(LocationManager.NETWORK_PROVIDER);
        }

        if (location != null) {
            selectedLatitude = location.getLatitude();
            selectedLongitude = location.getLongitude();

            String address = getAddressFromLocation(selectedLatitude, selectedLongitude);
            editLocation.setText(address);

            showMessage("Location selected");
        } else {
            showMessage("Could not get location. Default location will be used.");
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode,
                                           @NonNull String[] permissions,
                                           @NonNull int[] grantResults) {

        super.onRequestPermissionsResult(requestCode, permissions, grantResults);

        if (requestCode == LOCATION_PERMISSION_CODE) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                getCurrentLocation();
            } else {
                showMessage("Location permission denied");
            }
        }
    }

    private void saveAdvert() {
        String postType = getPostType();

        String name = editName.getText().toString().trim();
        String phone = editPhone.getText().toString().trim();
        String description = editDescription.getText().toString().trim();
        String date = editDate.getText().toString().trim();
        String location = editLocation.getText().toString().trim();
        String category = editCategory.getText().toString().trim();

        if (!validateInputs(name, phone, description, date, location, category)) {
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
                timestamp,
                selectedLatitude,
                selectedLongitude
        );

        if (inserted) {
            showMessage("Advert saved successfully");
            finish();
        } else {
            showMessage("Failed to save advert");
        }
    }

    private String getPostType() {
        if (radioLost.isChecked()) {
            return "Lost";
        }

        return "Found";
    }

    private boolean validateInputs(String name, String phone, String description,
                                   String date, String location, String category) {

        if (name.isEmpty()) {
            editName.setError("Name is required");
            return false;
        }

        if (phone.isEmpty()) {
            editPhone.setError("Phone is required");
            return false;
        }

        if (description.isEmpty()) {
            editDescription.setError("Description is required");
            return false;
        }

        if (date.isEmpty()) {
            editDate.setError("Date is required");
            return false;
        }

        if (location.isEmpty()) {
            editLocation.setError("Location is required");
            return false;
        }

        if (category.isEmpty()) {
            editCategory.setError("Category is required");
            return false;
        }

        if (imagePath.isEmpty()) {
            showMessage("Please choose an image");
            return false;
        }

        return true;
    }

    private void showMessage(String message) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show();
    }
}