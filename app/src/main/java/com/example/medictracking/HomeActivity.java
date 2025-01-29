package com.example.medictracking;

import static androidx.core.location.LocationManagerCompat.getCurrentLocation;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.location.Location;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.os.ResultReceiver;
import android.view.MenuItem;
import android.view.View;
import android.widget.Button;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.ActionBarDrawerToggle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.core.view.GravityCompat;
import androidx.drawerlayout.widget.DrawerLayout;

import com.google.android.gms.location.LocationCallback;
import com.google.android.gms.location.LocationRequest;
import com.google.android.gms.location.LocationResult;
import com.google.android.gms.location.LocationServices;
import com.google.android.material.navigation.NavigationView;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

import java.text.SimpleDateFormat;
import java.util.Date;

public class HomeActivity extends AppCompatActivity implements NavigationView.OnNavigationItemSelectedListener {

    private static final int REQUEST_CODE_LOCATION_PERMISSION = 1;
    private TextView textLatLong, textAddress, textDateTime;
    private ProgressBar progressBar;
    private AddressResultReceiver resultReceiver;
    private FirebaseAuth mAuth;
    private FirebaseUser currentUser;
    private DatabaseReference databaseReference;
    private DrawerLayout drawerLayout;



    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_home);

        // Initialize DrawerLayout
        drawerLayout = findViewById(R.id.drawer_layout);

        NavigationView navigationView = findViewById(R.id.navigation_view);
        navigationView.setNavigationItemSelectedListener(this);

        // Initialize FirebaseAuth and Realtime Database
        mAuth = FirebaseAuth.getInstance();
        currentUser = mAuth.getCurrentUser();
        databaseReference = FirebaseDatabase.getInstance().getReference("users");

        // Reference to the TextView
        TextView textUserGreeting = findViewById(R.id.textUserGreeting);

// Check if user is signed in
        if (currentUser != null) {
            String userId = currentUser.getUid();

            // Retrieve user's name from Firebase Realtime Database
            databaseReference.child(userId).child("name").get().addOnCompleteListener(task -> {
                if (task.isSuccessful()) {
                    String userName = task.getResult().getValue(String.class);
                    if (userName != null) {
                        textUserGreeting.setText("Hi, " + userName + "!");
                    } else {
                        textUserGreeting.setText("Hi!");
                    }
                } else {
                    textUserGreeting.setText("Hi!");
                }
            });
        } else {
            textUserGreeting.setText("Hi!");
        }

        // Initialize custom ResultReceiver
        resultReceiver = new AddressResultReceiver(new Handler());

        textLatLong = findViewById(R.id.textLatLong);
        progressBar = findViewById(R.id.progressBar);
        textAddress = findViewById(R.id.textAddress);
        textDateTime = findViewById(R.id.textDateTime);

        // Check if user is signed in
        if (currentUser == null) {
            // If not signed in, redirect to login screen
            startActivity(new Intent(HomeActivity.this, LoginActivity.class));
            finish();
        }

        // Set button click listener
        findViewById(R.id.buttonGetCurrentLocation).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (ContextCompat.checkSelfPermission(
                        getApplicationContext(), Manifest.permission.ACCESS_FINE_LOCATION
                ) != PackageManager.PERMISSION_GRANTED) {
                    ActivityCompat.requestPermissions(
                            HomeActivity.this,
                            new String[]{Manifest.permission.ACCESS_FINE_LOCATION},
                            REQUEST_CODE_LOCATION_PERMISSION
                    );
                } else {
                    getCurrentLocation();
                }
            }
        });

        // Menu Button
        findViewById(R.id.menu_button).setOnClickListener(v -> {
            if (drawerLayout.isDrawerOpen(findViewById(R.id.navigation_view))) {
                drawerLayout.closeDrawer(findViewById(R.id.navigation_view));
            } else {
                drawerLayout.openDrawer(findViewById(R.id.navigation_view));
            }
        });

    }

    public boolean onNavigationItemSelected(@NonNull MenuItem menuItem) {

        if (menuItem.getItemId() == R.id.nav_home) {
            // Stay in MainActivity
            Toast.makeText(this, "You are already on the Home page", Toast.LENGTH_SHORT).show();
            return true;
        } else if (menuItem.getItemId() == R.id.nav_about) {
            Intent aboutIntent = new Intent(this, AboutActivity.class);
            startActivity(aboutIntent);
            return true;
        }else if (menuItem.getItemId() == R.id.nav_find) {
            Intent findIntent = new Intent(this, FindActivity.class);
            startActivity(findIntent);
            return true;
        }
        drawerLayout.closeDrawer(GravityCompat.START); //when an item is click, drawer is close
        return true;
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == REQUEST_CODE_LOCATION_PERMISSION && grantResults.length > 0) {
            if (grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                getCurrentLocation();
            } else {
                Toast.makeText(this, "Permissions Denied!", Toast.LENGTH_SHORT).show();
            }
        }
    }

    private void getCurrentLocation() {
        progressBar.setVisibility(View.VISIBLE);

        // Create a new LocationRequest with high accuracy
        LocationRequest locationRequest = new LocationRequest.Builder(
                LocationRequest.PRIORITY_HIGH_ACCURACY, 10000)
                .setMinUpdateIntervalMillis(3000)
                .build();

        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            return;
        }

        // Request location updates
        LocationServices.getFusedLocationProviderClient(HomeActivity.this)
                .requestLocationUpdates(locationRequest, new LocationCallback() {
                    @Override
                    public void onLocationResult(@NonNull LocationResult locationResult) {
                        super.onLocationResult(locationResult);
                        LocationServices.getFusedLocationProviderClient(HomeActivity.this)
                                .removeLocationUpdates(this);

                        // Retrieve the latest location
                        if (locationResult != null && locationResult.getLocations().size() > 0) {
                            int latestLocationIndex = locationResult.getLocations().size() - 1;
                            double latitude = locationResult.getLocations().get(latestLocationIndex).getLatitude();
                            double longitude = locationResult.getLocations().get(latestLocationIndex).getLongitude();
                            textLatLong.setText(
                                    String.format(
                                            "Latitude: %s\nLongitude: %s",
                                            latitude,
                                            longitude
                                    )
                            );

                            // Capture the current date and time
                            String currentDateTime = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new Date());
                            textDateTime.setText("Date & Time: " + currentDateTime);

                            // Fetch address using location
                            Location location = new Location("providerNA");
                            location.setLatitude(latitude);
                            location.setLongitude(longitude);
                            fetchAddressFromLatLong(location);

                            // Store the location and date_time in Firebase Realtime Database
                            storeLocationInDatabase(latitude, longitude, currentDateTime);
                        } else {
                            progressBar.setVisibility(View.GONE);
                            Toast.makeText(HomeActivity.this, "Unable to get location.", Toast.LENGTH_SHORT).show();
                        }
                    }
                }, Looper.getMainLooper());
    }

    private void storeLocationInDatabase(double latitude, double longitude, String dateTime) {
        if (currentUser != null) {
            String userId = currentUser.getUid();

            // Store user location and date_time in Realtime Database
            databaseReference.child(userId).child("location").setValue(new UserLocation(latitude, longitude, dateTime))
                    .addOnSuccessListener(aVoid -> {
                        Toast.makeText(HomeActivity.this, "Location saved!", Toast.LENGTH_SHORT).show();
                    })
                    .addOnFailureListener(e -> {
                        Toast.makeText(HomeActivity.this, "Failed to save location.", Toast.LENGTH_SHORT).show();
                    });
        }
    }

    private void fetchAddressFromLatLong(Location location) {
        Intent intent = new Intent(this, FetchAddressIntentService.class);
        intent.putExtra(Constant.RECEIVER, resultReceiver);
        intent.putExtra(Constant.LOCATION_DATA_EXTRA, location);
        startService(intent);
    }

    // Custom AddressResultReceiver to handle address results
    private class AddressResultReceiver extends ResultReceiver {
        AddressResultReceiver(Handler handler) {
            super(handler);
        }

        @Override
        protected void onReceiveResult(int resultCode, Bundle resultData) {
            super.onReceiveResult(resultCode, resultData);
            if (resultCode == Constant.SUCCESS_RESULT) {
                String address = resultData.getString(Constant.RESULT_DATA_KEY);
                textAddress.setText(address);

                // Store the address in Firebase Realtime Database
                if (currentUser != null) {
                    String userId = currentUser.getUid();
                    databaseReference.child(userId).child("address").setValue(address)
                            .addOnSuccessListener(aVoid -> {
                                Toast.makeText(HomeActivity.this, "Address saved!", Toast.LENGTH_SHORT).show();
                            })
                            .addOnFailureListener(e -> {
                                Toast.makeText(HomeActivity.this, "Failed to save address.", Toast.LENGTH_SHORT).show();
                            });
                }
            } else {
                Toast.makeText(HomeActivity.this, "Failed to fetch address.", Toast.LENGTH_SHORT).show();
            }
            progressBar.setVisibility(View.GONE);
        }
    }

    // Inner class to represent user location with date_time
    public static class UserLocation {
        public double latitude;
        public double longitude;
        public String dateTime;

        public UserLocation() {
        }

        public UserLocation(double latitude, double longitude, String dateTime) {
            this.latitude = latitude;
            this.longitude = longitude;
            this.dateTime = dateTime;
        }
    }
}