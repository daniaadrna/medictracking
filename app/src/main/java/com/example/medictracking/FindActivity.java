package com.example.medictracking;

import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.os.Bundle;
import android.view.MenuItem;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import com.google.android.gms.maps.CameraUpdateFactory;
import com.google.android.gms.maps.GoogleMap;

import com.google.android.gms.maps.MapView;
import com.google.android.gms.maps.OnMapReadyCallback;
import com.google.android.gms.maps.model.BitmapDescriptor;
import com.google.android.gms.maps.model.LatLng;
import com.google.android.gms.maps.model.MarkerOptions;
import com.google.android.gms.maps.model.BitmapDescriptorFactory;


public class FindActivity extends AppCompatActivity implements OnMapReadyCallback {

    private MapView mapView;
    private GoogleMap mMap;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_find);

        Toolbar toolbar = findViewById(R.id.find_toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        mapView = findViewById(R.id.mapView);
        if (mapView != null) {
            mapView.onCreate(savedInstanceState);
            mapView.getMapAsync(this);
        }
    }

    @Override
    public void onMapReady(GoogleMap googleMap) {
        if (googleMap == null) {
            Toast.makeText(this, "Google Maps not available", Toast.LENGTH_SHORT).show();
            return;
        }
        mMap = googleMap;
        mMap.getUiSettings().setZoomControlsEnabled(true); // Enable zoom buttons

        LatLng kelantan = new LatLng(5.1151, 101.8892);
        mMap.addMarker(new MarkerOptions().position(kelantan).title("Kelantan"));
        mMap.moveCamera(CameraUpdateFactory.newLatLngZoom(kelantan, 10));

        Bitmap hospitalBitmap = BitmapFactory.decodeResource(getResources(), R.drawable.hospitalicon);
        BitmapDescriptor hospitalIcon = null;
        if (hospitalBitmap != null) {
            Bitmap resizedHospitalBitmap = Bitmap.createScaledBitmap(hospitalBitmap, 80, 80, false);
            hospitalIcon = BitmapDescriptorFactory.fromBitmap(resizedHospitalBitmap);

            LatLng usmHos = new LatLng(5.4163, 102.9453);
            mMap.addMarker(new MarkerOptions().position(usmHos).title("Hospital USM").icon(hospitalIcon));
        } else {
            Toast.makeText(this, "Error loading hospital icon", Toast.LENGTH_SHORT).show();
        }


        // Marker 2: Hospital USM
        LatLng usmHos = new LatLng(5.4163, 102.9453);
        mMap.addMarker(new MarkerOptions()
                .position(usmHos)
                .title("Hospital Universiti Sains Malaysia (USM)")
                .icon(hospitalIcon));

        // Marker 3: Hospital Raja Perempuan Zainab II
        LatLng rajaHos = new LatLng(6.125469626972691, 102.24578706883655);
        mMap.addMarker(new MarkerOptions()
                .position(rajaHos)
                .title("Hospital Raja Perempuan Zainab II")
                .icon(hospitalIcon));

        // Marker 4: Hospital machang
        LatLng machang = new LatLng(5.763422737094278, 102.2259180257152);
        mMap.addMarker(new MarkerOptions()
                .position(machang)
                .title("Hospital Machang")
                .icon(hospitalIcon));

        // Marker 5: Hospital tumpat
        LatLng tumpat = new LatLng(6.189911620707243, 102.15742918338852);
        mMap.addMarker(new MarkerOptions()
                .position(tumpat)
                .title("Hospital Tumpat")
                .icon(hospitalIcon));

        // Marker 6: Hospital Kuala Krai
        LatLng hosKk = new LatLng(5.497411075872749, 102.22221010737273);
        mMap.addMarker(new MarkerOptions()
                .position(hosKk)
                .title("Sultan Ismail Petra Hospital, Kuala Krai")
                .icon(hospitalIcon));

        // Marker 7: Kota Bharu Health Clinic
        LatLng kbClinic = new LatLng(6.125589977898089, 102.24284896619612);
        mMap.addMarker(new MarkerOptions()
                .position(kbClinic)
                .title("Kota Bharu Health Clinic")
                .icon(hospitalIcon));

        // Marker 8: Pengkalan Chepa clinic
        LatLng pcClinic = new LatLng(6.1612428079315595, 102.27665178215614);
        mMap.addMarker(new MarkerOptions()
                .position(pcClinic)
                .title("Klinik Perdana Pengkalan Chepa")
                .icon(hospitalIcon));

        // Marker 9: Machang clinic
        LatLng machangClinic = new LatLng(5.765033958208699, 102.21864020548387);
        mMap.addMarker(new MarkerOptions()
                .position(machangClinic)
                .title("Machang Clinic")
                .icon(hospitalIcon));

        // Marker 10: Tumpat clinic
        LatLng tumpatC = new LatLng(6.192898851184858, 102.16865655905211);
        mMap.addMarker(new MarkerOptions()
                .position(tumpatC)
                .title("Tumpat Clinic")
                .icon(hospitalIcon));

        // Marker 11: Gua Musang clinic
        LatLng gmC = new LatLng(4.8887527377243565, 101.96779181220204);
        mMap.addMarker(new MarkerOptions()
                .position(gmC)
                .title("Gua Musang clinic")
                .icon(hospitalIcon));

        // Marker 12: Pasir Puteh clinic
        LatLng ppC = new LatLng(5.841757298749813, 102.40270688825765);
        mMap.addMarker(new MarkerOptions()
                .position(ppC)
                .title("Klinik Perdana Pasir Puteh")
                .icon(hospitalIcon));

        // Marker 14: Hospital Jeli
        LatLng jeli = new LatLng(5.701490982241762, 101.8442377508516);
        mMap.addMarker(new MarkerOptions()
                .position(jeli)
                .title("Hospital Jeli")
                .icon(hospitalIcon));

        // Marker 15: Pasir Mas clinic
        LatLng pMas = new LatLng(6.04220009388569, 102.14208341896905);
        mMap.addMarker(new MarkerOptions()
                .position(pMas)
                .title("Klinik Hayat Pasir Mas")
                .icon(hospitalIcon));

        mMap.moveCamera(CameraUpdateFactory.newLatLngZoom(kelantan, 10));
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == android.R.id.home) {
            finish();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    @Override
    protected void onStart() {
        super.onStart();
        if (mapView != null) {
            mapView.onStart();
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (mapView != null) {
            mapView.onResume();
        }
    }

    @Override
    protected void onPause() {
        if (mapView != null) {
            mapView.onPause();
        }
        super.onPause();
    }

    @Override
    protected void onStop() {
        if (mapView != null) {
            mapView.onStop();
        }
        super.onStop();
    }

    @Override
    protected void onDestroy() {
        if (mapView != null) {
            mapView.onDestroy();
        }
        super.onDestroy();
    }

    @Override
    public void onLowMemory() {
        if (mapView != null) {
            mapView.onLowMemory();
        }
        super.onLowMemory();
    }

}

