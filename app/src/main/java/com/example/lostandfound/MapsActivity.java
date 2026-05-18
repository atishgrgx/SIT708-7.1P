package com.example.lostandfound;

import androidx.annotation.NonNull;
import androidx.core.app.ActivityCompat;
import androidx.fragment.app.FragmentActivity;

import android.Manifest;
import android.annotation.SuppressLint;
import android.content.Context;
import android.content.pm.PackageManager;
import android.database.Cursor;
import android.location.Location;
import android.location.LocationManager;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import com.example.lostandfound.databinding.ActivityMapsBinding;
import com.google.android.gms.maps.CameraUpdateFactory;
import com.google.android.gms.maps.GoogleMap;
import com.google.android.gms.maps.OnMapReadyCallback;
import com.google.android.gms.maps.SupportMapFragment;
import com.google.android.gms.maps.model.LatLng;
import com.google.android.gms.maps.model.MarkerOptions;

public class MapsActivity extends FragmentActivity implements OnMapReadyCallback {

    private GoogleMap mMap;
    private ActivityMapsBinding binding;

    Database database;

    EditText editRadius;
    Button btnShowNearby;

    LocationManager locationManager;

    private static final int LOCATION_PERMISSION_CODE = 500;

    double userLatitude = -37.8136;
    double userLongitude = 144.9631;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        binding = ActivityMapsBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        database = new Database(this);

        editRadius = findViewById(R.id.editRadius);
        btnShowNearby = findViewById(R.id.btnShowNearby);

        locationManager = (LocationManager) getSystemService(Context.LOCATION_SERVICE);

        SupportMapFragment mapFragment = (SupportMapFragment) getSupportFragmentManager()
                .findFragmentById(R.id.map);

        mapFragment.getMapAsync(this);

        btnShowNearby.setOnClickListener(v -> {
            getUserLocationAndFilter();
        });
    }

    /**
     * Manipulates the map once available.
     * This callback is triggered when the map is ready to be used.
     * This is where we can add markers or lines, add listeners or move the camera. In this case,
     * we just add a marker near Sydney, Australia.
     * If Google Play services is not installed on the device, the user will be prompted to install
     * it inside the SupportMapFragment. This method will only be triggered once the user has
     * installed Google Play services and returned to the app.
     */

    @Override
    public void onMapReady(GoogleMap googleMap) {
        mMap = googleMap;

        // First show all items
        showAllItemsOnMap();
    }

    private void showAllItemsOnMap() {
        mMap.clear();

        Cursor cursor = database.getAllItems();

        LatLng melbourne = new LatLng(-37.8136, 144.9631);
        mMap.moveCamera(CameraUpdateFactory.newLatLngZoom(melbourne, 12));

        while (cursor.moveToNext()) {
            String postType = cursor.getString(cursor.getColumnIndexOrThrow(Database.COL_POST_TYPE));
            String name = cursor.getString(cursor.getColumnIndexOrThrow(Database.COL_NAME));
            String locationText = cursor.getString(cursor.getColumnIndexOrThrow(Database.COL_LOCATION));

            double latitude = cursor.getDouble(cursor.getColumnIndexOrThrow(Database.COL_LATITUDE));
            double longitude = cursor.getDouble(cursor.getColumnIndexOrThrow(Database.COL_LONGITUDE));

            LatLng itemPosition = new LatLng(latitude, longitude);

            mMap.addMarker(new MarkerOptions()
                    .position(itemPosition)
                    .title(postType + ": " + name)
                    .snippet(locationText));
        }

        cursor.close();
    }

    @SuppressLint("MissingPermission")
    private void getUserLocationAndFilter() {
        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION)
                != PackageManager.PERMISSION_GRANTED &&
                ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_COARSE_LOCATION)
                        != PackageManager.PERMISSION_GRANTED) {

            ActivityCompat.requestPermissions(
                    this,
                    new String[]{
                            Manifest.permission.ACCESS_FINE_LOCATION,
                            Manifest.permission.ACCESS_COARSE_LOCATION
                    },
                    LOCATION_PERMISSION_CODE
            );

            return;
        }

        Location location = locationManager.getLastKnownLocation(LocationManager.GPS_PROVIDER);

        if (location == null) {
            location = locationManager.getLastKnownLocation(LocationManager.NETWORK_PROVIDER);
        }

        if (location != null) {
            userLatitude = location.getLatitude();
            userLongitude = location.getLongitude();

            filterItemsByRadius();
        } else {
            Toast.makeText(this, "Could not get current location", Toast.LENGTH_SHORT).show();
        }
    }

    private void filterItemsByRadius() {
        String radiusText = editRadius.getText().toString().trim();

        if (radiusText.isEmpty()) {
            Toast.makeText(this, "Enter radius in km", Toast.LENGTH_SHORT).show();
            return;
        }

        double radiusKm = Double.parseDouble(radiusText);

        mMap.clear();

        LatLng userPosition = new LatLng(userLatitude, userLongitude);

        mMap.addMarker(new MarkerOptions()
                .position(userPosition)
                .title("Your Location"));

        mMap.moveCamera(CameraUpdateFactory.newLatLngZoom(userPosition, 13));

        Cursor cursor = database.getAllItems();

        int count = 0;

        while (cursor.moveToNext()) {
            String postType = cursor.getString(cursor.getColumnIndexOrThrow(Database.COL_POST_TYPE));
            String name = cursor.getString(cursor.getColumnIndexOrThrow(Database.COL_NAME));
            String locationText = cursor.getString(cursor.getColumnIndexOrThrow(Database.COL_LOCATION));

            double itemLatitude = cursor.getDouble(cursor.getColumnIndexOrThrow(Database.COL_LATITUDE));
            double itemLongitude = cursor.getDouble(cursor.getColumnIndexOrThrow(Database.COL_LONGITUDE));

            double distance = calculateDistanceKm(
                    userLatitude,
                    userLongitude,
                    itemLatitude,
                    itemLongitude
            );

            if (distance <= radiusKm) {
                LatLng itemPosition = new LatLng(itemLatitude, itemLongitude);

                mMap.addMarker(new MarkerOptions()
                        .position(itemPosition)
                        .title(postType + ": " + name)
                        .snippet(locationText + " | " + String.format("%.2f", distance) + " km away"));

                count++;
            }
        }

        cursor.close();

        Toast.makeText(this, count + " item(s) found within " + radiusKm + " km", Toast.LENGTH_SHORT).show();
    }

    private double calculateDistanceKm(double lat1, double lon1, double lat2, double lon2) {
        float[] results = new float[1];

        Location.distanceBetween(
                lat1,
                lon1,
                lat2,
                lon2,
                results
        );

        return results[0] / 1000.0;
    }

    @Override
    public void onRequestPermissionsResult(int requestCode,
                                           @NonNull String[] permissions,
                                           @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);

        if (requestCode == LOCATION_PERMISSION_CODE) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                getUserLocationAndFilter();
            } else {
                Toast.makeText(this, "Location permission denied", Toast.LENGTH_SHORT).show();
            }
        }
    }
}