package com.example.locationbasedservice;

import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import android.Manifest;
import android.content.Context;
import android.content.pm.PackageManager;
import android.location.Location;
import android.location.LocationListener;
import android.location.LocationManager;
import android.os.Bundle;
import android.widget.Button;
import android.widget.Toast;
import androidx.core.app.ActivityCompat;

public class MainActivity extends AppCompatActivity {
    private static final int LOCATION_REQUEST_CODE = 100;

    private LocationManager locationManager;

    // Titik absensi
    private final double ABSEN_LAT = -7.9575053665391655;
    private final double ABSEN_LON = 112.58911106653538;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        locationManager = (LocationManager) getSystemService(Context.LOCATION_SERVICE);

        Button btnCheck = findViewById(R.id.btnCheck);

        btnCheck.setOnClickListener(v -> cekLokasiUser());
    }

    private void cekLokasiUser() {

        // Cek permission
        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION)
                != PackageManager.PERMISSION_GRANTED) {

            ActivityCompat.requestPermissions(
                    this,
                    new String[]{Manifest.permission.ACCESS_FINE_LOCATION},
                    LOCATION_REQUEST_CODE
            );
            return;
        }

        // Cek apakah GPS aktif
        if (!locationManager.isProviderEnabled(LocationManager.GPS_PROVIDER)) {
            Toast.makeText(this, "Aktifkan GPS untuk mendapatkan lokasi", Toast.LENGTH_LONG).show();
            return;
        }

        // Minta update lokasi 1 kali
        locationManager.requestLocationUpdates(
                LocationManager.GPS_PROVIDER,
                0,
                0,
                new LocationListener() {
                    @Override
                    public void onLocationChanged(@NonNull Location location) {

                        double userLat = location.getLatitude();
                        double userLon = location.getLongitude();

                        // Hitung jarak user ke titik absen
                        float[] result = new float[1];
                        Location.distanceBetween(userLat, userLon, ABSEN_LAT, ABSEN_LON, result);
                        float jarak = result[0];

                        if (jarak <= 50) {
                            Toast.makeText(MainActivity.this,
                                    "Anda bisa absen",
                                    Toast.LENGTH_SHORT).show();
                        } else {
                            Toast.makeText(MainActivity.this,
                                    "Di luar jangkauan (" + (int) jarak + " m)",
                                    Toast.LENGTH_LONG).show();
                        }

                        // Stop menerima update setelah dapat 1 lokasi
                        locationManager.removeUpdates(this);
                    }
                }
        );
    }

    // Handle permission result
    @Override
    public void onRequestPermissionsResult(int requestCode,
                                           @NonNull String[] permissions,
                                           @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);

        if (requestCode == LOCATION_REQUEST_CODE) {
            if (grantResults.length > 0
                    && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                cekLokasiUser();
            } else {
                Toast.makeText(this, "Izin lokasi ditolak", Toast.LENGTH_SHORT).show();
            }
        }
    }
}