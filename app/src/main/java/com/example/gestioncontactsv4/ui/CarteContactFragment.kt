package com.example.gestioncontactsv4.ui

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.Fragment
import com.example.gestioncontactsv4.R
import com.example.gestioncontactsv4.preferences.PreferencesManager
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.GoogleMap
import com.google.android.gms.maps.OnMapReadyCallback
import com.google.android.gms.maps.SupportMapFragment
import com.google.android.gms.maps.model.LatLng
import com.google.android.gms.maps.model.MarkerOptions
class CarteContactFragment : Fragment(), OnMapReadyCallback {
    private var latitude:Double=0.0
    private var longitude:Double=0.0
    private var nom: String=""

    override fun onCreateView(
        inflater:LayoutInflater,
        container:ViewGroup?,
        savedInstanceState:Bundle?
    ):View {

        latitude=arguments?.getDouble("latitude") ?:0.0
        longitude = arguments?.getDouble("longitude")?:0.0
        nom = arguments?.getString("nom")?:"Contact"
        return inflater.inflate(
            R.layout.fragment_carte_contact,container,false)
    }
    override fun onViewCreated(
        view: View,savedInstanceState: Bundle?) {

        val txtTitre=view.findViewById<TextView>(R.id.txtTitreCarte)
        val txtInfo=view.findViewById<TextView>(R.id.txtInfoPosition)
        val btnOuvrirMaps=view.findViewById<Button>(R.id.btnOuvrirGoogleMaps)
        val preferences=PreferencesManager(requireContext())
        val t=preferences.getTaillePolice()
        val c=preferences.getCouleur()
        txtTitre.textSize=t+4f
        txtInfo.textSize=t
        txtTitre.setTextColor(c)
        txtInfo.setTextColor(c)
        val estInvalide = latitude !in -90.0..90.0 ||
                longitude !in -180.0..180.0 || (latitude==0.0 && longitude==0.0)
        if (estInvalide) {
            txtInfo.text="$nom\nCoordonnées GPS absentes," +
                    " invalides ou hors limites (lat ∉ [-90, 90], lon ∉ [-180, 180])"
            btnOuvrirMaps.isEnabled=false
        } else {
            txtInfo.text="$nom\nLatitude : $latitude, Longitude : $longitude"
            btnOuvrirMaps.isEnabled=true
        }
        btnOuvrirMaps.setOnClickListener {
            ouvrirDansGoogleMapsApp()
        }
        val mapFragment=childFragmentManager.findFragmentById(R.id.mapFragment) as SupportMapFragment?
        mapFragment?.getMapAsync(this)
    }
    private fun ouvrirDansGoogleMapsApp() {
        if (latitude !in -90.0..90.0 || longitude !in -180.0..180.0 ||
            (latitude == 0.0 && longitude == 0.0)) {
            Toast.makeText(requireContext(),
                "Coordonnées GPS invalides ou hors limites",
                Toast.LENGTH_SHORT).show()
            return
        }
        try {
            val uri=Uri.parse("geo:$latitude,$longitude?q=$latitude,"+
                    "$longitude(${Uri.encode(nom)})")
            val intent=Intent(Intent.ACTION_VIEW,uri)
            startActivity(intent)
        } catch (e: Exception) {
            Toast.makeText(requireContext(),
                "Impossible d'ouvrir Google Maps",
                Toast.LENGTH_SHORT).show()
        }
    }
    override fun onMapReady(googleMap: GoogleMap) {

        if (
            latitude !in -90.0..90.0 ||
            longitude !in -180.0..180.0 ||
            (latitude == 0.0 && longitude == 0.0)
        ) {
            Toast.makeText(
                requireContext(),
                "Coordonnées GPS invalides ou hors limites",
                Toast.LENGTH_SHORT
            ).show()
            return
        }

        googleMap.mapType=GoogleMap.MAP_TYPE_NORMAL
        googleMap.uiSettings.isZoomControlsEnabled=true
        val position=LatLng(latitude, longitude)
        googleMap.addMarker(
            MarkerOptions()
                .position(position)
                .title(nom)
        )
        googleMap.moveCamera(
            CameraUpdateFactory.newLatLngZoom(position,15f)
        )
    }
}
