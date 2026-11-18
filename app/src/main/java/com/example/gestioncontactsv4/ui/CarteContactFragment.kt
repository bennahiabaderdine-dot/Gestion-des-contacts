package com.example.gestioncontactsv4.ui

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import com.example.gestioncontactsv4.R
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.GoogleMap
import com.google.android.gms.maps.OnMapReadyCallback
import com.google.android.gms.maps.SupportMapFragment
import com.google.android.gms.maps.model.LatLng
import com.google.android.gms.maps.model.MarkerOptions

class CarteContactFragment : Fragment(), OnMapReadyCallback {

    private var latitude: Double = 0.0
    private var longitude: Double = 0.0
    private var nom: String = ""

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {

        latitude = arguments?.getDouble("latitude") ?: 0.0
        longitude = arguments?.getDouble("longitude") ?: 0.0
        nom = arguments?.getString("nom") ?: "Contact"

        return inflater.inflate(
            R.layout.fragment_carte_contact,
            container,
            false
        )
    }

    override fun onViewCreated(
        view: View,
        savedInstanceState: Bundle?
    ) {

        val mapFragment =
            childFragmentManager.findFragmentById(
                R.id.mapFragment
            ) as SupportMapFragment

        mapFragment.getMapAsync(this)
    }

    override fun onMapReady(googleMap: GoogleMap) {

        if (
            latitude !in -90.0..90.0 ||
            longitude !in -180.0..180.0
        ) {

            Toast.makeText(
                requireContext(),
                "Coordonnées GPS invalides",
                Toast.LENGTH_SHORT
            ).show()

            return
        }

        val position = LatLng(latitude, longitude)

        googleMap.addMarker(
            MarkerOptions()
                .position(position)
                .title(nom)
        )

        googleMap.moveCamera(
            CameraUpdateFactory.newLatLngZoom(
                position,
                15f
            )
        )
    }
}
