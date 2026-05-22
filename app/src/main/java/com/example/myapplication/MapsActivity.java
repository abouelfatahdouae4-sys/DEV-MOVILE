package com.example.myapplication;

import androidx.fragment.app.FragmentActivity;

import android.os.Bundle;

import com.google.android.gms.maps.CameraUpdateFactory;
import com.google.android.gms.maps.GoogleMap;
import com.google.android.gms.maps.OnMapReadyCallback;
import com.google.android.gms.maps.SupportMapFragment;
import com.google.android.gms.maps.model.LatLng;
import com.google.android.gms.maps.model.MarkerOptions;

public class MapsActivity extends FragmentActivity implements OnMapReadyCallback {

    private GoogleMap mMap;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_maps);

        // Obtain the SupportMapFragment and get notified when the map is ready to be used.
        SupportMapFragment mapFragment = (SupportMapFragment) getSupportFragmentManager()
                .findFragmentById(R.id.map);
        if (mapFragment != null) {
            mapFragment.getMapAsync(this);
        }
    }

    @Override
    public void onMapReady(GoogleMap googleMap) {
        mMap = googleMap;

        // Exemple de coordonnées (Paris par défaut pour l'exemple)
        LatLng paris = new LatLng(48.8566, 2.3522);
        
        // Ajout de quelques médecins fictifs recommandés
        mMap.addMarker(new MarkerOptions().position(new LatLng(48.8584, 2.2945)).title("Dr. Martin - Nutritionniste (Recommandé)"));
        mMap.addMarker(new MarkerOptions().position(new LatLng(48.8606, 2.3376)).title("Dr. Bernard - Diététicien (Recommandé)"));
        mMap.addMarker(new MarkerOptions().position(new LatLng(48.8530, 2.3499)).title("Clinique de Santé SmartNutrition"));

        mMap.moveCamera(CameraUpdateFactory.newLatLngZoom(paris, 12));
    }
}
