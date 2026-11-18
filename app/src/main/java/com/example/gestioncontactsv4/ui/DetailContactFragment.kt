package com.example.gestioncontactsv4.ui

import android.Manifest
import android.app.AlertDialog
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.BitmapFactory
import android.net.Uri
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.EditText
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.lifecycle.lifecycleScope
import com.example.gestioncontactsv4.R
import com.example.gestioncontactsv4.model.Contact
import com.example.gestioncontactsv4.viewmodel.ContactViewModel
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.google.android.gms.tasks.CancellationTokenSource
import kotlinx.coroutines.launch
import java.io.File
import java.io.FileOutputStream

class DetailContactFragment : Fragment() {

    private val viewModel: ContactViewModel by activityViewModels()

    private var contactId: Long = 0

    private lateinit var nom: EditText
    private lateinit var prenom: EditText
    private lateinit var telephone: EditText
    private lateinit var email: EditText

    private lateinit var imgPhoto: ImageView
    private lateinit var txtPosition: TextView

    private var photoPath: String? = null

    private var latitude: Double? = null
    private var longitude: Double? = null

    private lateinit var photoTemp: File

    // Galerie
    private val galerie = registerForActivityResult(
        ActivityResultContracts.GetContent()
    ) { uri ->

        if (uri != null) {
            copierPhoto(uri)
        }
    }

    // Caméra
    private val camera = registerForActivityResult(
        ActivityResultContracts.TakePicture()
    ) { success ->

        if (success) {

            val destination = File(
                requireContext().filesDir,
                "photo_${System.currentTimeMillis()}.jpg"
            )

            photoTemp.copyTo(destination, overwrite = true)

            photoPath = destination.absolutePath

            afficherPhoto()

        } else {

            Toast.makeText(
                requireContext(),
                "Photo non enregistrée",
                Toast.LENGTH_SHORT
            ).show()
        }
    }

    // Autorisation GPS
    private val permissionGPS = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->

        val autorise =
            permissions[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
                    permissions[Manifest.permission.ACCESS_COARSE_LOCATION] == true

        if (autorise) {
            obtenirPosition()
        } else {
            afficherMessage("Autorisation GPS refusée")
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {

        return inflater.inflate(
            R.layout.fragment_detail_contact,
            container,
            false
        )
    }

    override fun onViewCreated(
        view: View,
        savedInstanceState: Bundle?
    ) {

        contactId = arguments?.getLong("contact_id", 0) ?: 0

        nom = view.findViewById(R.id.edtNom)
        prenom = view.findViewById(R.id.edtPrenom)
        telephone = view.findViewById(R.id.edtTelephone)
        email = view.findViewById(R.id.edtEmail)

        imgPhoto = view.findViewById(R.id.imgPhoto)
        txtPosition = view.findViewById(R.id.txtPosition)

        val btnGalerie =
            view.findViewById<Button>(R.id.btnGalerie)

        val btnCamera =
            view.findViewById<Button>(R.id.btnCamera)

        val btnGPS =
            view.findViewById<Button>(R.id.btnGPS)

        val btnCarte =
            view.findViewById<Button>(R.id.btnCarte)

        val btnEnregistrer =
            view.findViewById<Button>(R.id.btnEnregistrer)

        val btnAppeler =
            view.findViewById<Button>(R.id.btnAppelerDetail)

        val btnEmail =
            view.findViewById<Button>(R.id.btnEmail)

        val btnSupprimer =
            view.findViewById<Button>(R.id.btnSupprimer)

        val btnAnnuler =
            view.findViewById<Button>(R.id.btnAnnuler)

        if (contactId == 0L) {

            btnSupprimer.visibility = View.GONE
            btnAppeler.visibility = View.GONE
            btnEmail.visibility = View.GONE
            btnCarte.visibility = View.GONE

        } else {

            chargerContact()
        }

        btnGalerie.setOnClickListener {
            galerie.launch("image/*")
        }

        btnCamera.setOnClickListener {
            ouvrirCamera()
        }

        btnGPS.setOnClickListener {
            verifierPermissionGPS()
        }

        btnCarte.setOnClickListener {
            ouvrirCarte()
        }

        btnEnregistrer.setOnClickListener {
            enregistrerContact()
        }

        btnAppeler.setOnClickListener {
            appelerContact()
        }

        btnEmail.setOnClickListener {
            envoyerEmailContact()
        }

        btnSupprimer.setOnClickListener {
            confirmerSuppression()
        }

        btnAnnuler.setOnClickListener {
            parentFragmentManager.popBackStack()
        }
    }

    // Copier la photo de la galerie dans filesDir

    private fun copierPhoto(uri: Uri) {

        try {

            val destination = File(
                requireContext().filesDir,
                "photo_${System.currentTimeMillis()}.jpg"
            )

            val input = requireContext()
                .contentResolver
                .openInputStream(uri)

            if (input == null) {
                afficherMessage("Impossible de lire la photo")
                return
            }

            input.use { source ->

                FileOutputStream(destination).use { output ->

                    source.copyTo(output)
                }
            }

            photoPath = destination.absolutePath

            afficherPhoto()

        } catch (e: Exception) {

            afficherMessage("Erreur lors de la copie de la photo")
        }
    }

    // Ouvrir la caméra

    private fun ouvrirCamera() {

        try {

            photoTemp = File(
                requireContext().cacheDir,
                "photo_temp.jpg"
            )

            val uri = FileProvider.getUriForFile(
                requireContext(),
                "${requireContext().packageName}.provider",
                photoTemp
            )

            camera.launch(uri)

        } catch (e: Exception) {

            afficherMessage("Impossible d'ouvrir la caméra")
        }
    }

    // Afficher la photo

    private fun afficherPhoto() {

        val chemin = photoPath ?: return

        val fichier = File(chemin)

        if (fichier.exists()) {

            val bitmap = BitmapFactory.decodeFile(chemin)

            imgPhoto.setImageBitmap(bitmap)
        }
    }

    // Vérifier les autorisations GPS

    private fun verifierPermissionGPS() {

        val fine = ContextCompat.checkSelfPermission(
            requireContext(),
            Manifest.permission.ACCESS_FINE_LOCATION
        )

        val coarse = ContextCompat.checkSelfPermission(
            requireContext(),
            Manifest.permission.ACCESS_COARSE_LOCATION
        )

        if (
            fine == PackageManager.PERMISSION_GRANTED ||
            coarse == PackageManager.PERMISSION_GRANTED
        ) {

            obtenirPosition()

        } else {

            permissionGPS.launch(
                arrayOf(
                    Manifest.permission.ACCESS_FINE_LOCATION,
                    Manifest.permission.ACCESS_COARSE_LOCATION
                )
            )
        }
    }

    // Récupérer la position GPS

    private fun obtenirPosition() {

        val client = LocationServices
            .getFusedLocationProviderClient(requireActivity())

        val fine = ContextCompat.checkSelfPermission(
            requireContext(),
            Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED

        val coarse = ContextCompat.checkSelfPermission(
            requireContext(),
            Manifest.permission.ACCESS_COARSE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED

        if (!fine && !coarse) {
            afficherMessage("Autorisation GPS nécessaire")
            return
        }

        client.getCurrentLocation(
            Priority.PRIORITY_HIGH_ACCURACY,
            CancellationTokenSource().token
        ).addOnSuccessListener { location ->

            if (location != null) {

                latitude = location.latitude
                longitude = location.longitude

                txtPosition.text =
                    "Latitude : $latitude\nLongitude : $longitude"

            } else {

                afficherMessage("Position GPS indisponible")
            }

        }.addOnFailureListener {

            afficherMessage("Erreur de récupération GPS")
        }
    }

    // Charger un contact depuis SQLite

    private fun chargerContact() {

        viewLifecycleOwner.lifecycleScope.launch {

            val contact = viewModel.obtenirContact(contactId)

            if (contact == null) {

                afficherMessage("Contact introuvable")

                parentFragmentManager.popBackStack()

                return@launch
            }

            nom.setText(contact.nom)
            prenom.setText(contact.prenom)
            telephone.setText(contact.telephone)
            email.setText(contact.email ?: "")

            photoPath = contact.photoUri

            latitude = contact.latitude
            longitude = contact.longitude

            afficherPhoto()

            if (latitude != null && longitude != null) {

                txtPosition.text =
                    "Latitude : $latitude\nLongitude : $longitude"
            }
        }
    }

    // Ajouter ou modifier un contact

    private fun enregistrerContact() {

        val n = nom.text.toString().trim()
        val p = prenom.text.toString().trim()
        val t = telephone.text.toString().trim()
        val e = email.text.toString().trim()

        if (n.isEmpty() || p.isEmpty() || t.isEmpty()) {

            afficherMessage(
                "Nom, prénom et téléphone obligatoires"
            )

            return
        }

        val contact = Contact(
            id = contactId,
            nom = n,
            prenom = p,
            telephone = t,
            email = if (e.isEmpty()) null else e,
            photoUri = photoPath,
            latitude = latitude,
            longitude = longitude
        )

        if (contactId == 0L) {

            viewModel.ajouter(contact)

        } else {

            viewModel.modifier(contact)
        }

        parentFragmentManager.popBackStack()
    }

    // Supprimer un contact

    private fun confirmerSuppression() {

        AlertDialog.Builder(requireContext())
            .setTitle("Supprimer le contact")
            .setMessage("Voulez-vous vraiment supprimer ce contact ?")
            .setPositiveButton("Oui") { _, _ ->

                viewModel.supprimer(contactId)

                parentFragmentManager.popBackStack()
            }
            .setNegativeButton("Non", null)
            .show()
    }

    // Appeler

    private fun appelerContact() {

        val numero = telephone.text.toString()

        if (numero.isBlank()) {
            afficherMessage("Numéro vide")
            return
        }

        val intent = Intent(
            Intent.ACTION_DIAL,
            Uri.parse("tel:${Uri.encode(numero)}")
        )

        try {

            startActivity(intent)

        } catch (e: Exception) {

            afficherMessage("Application téléphone indisponible")
        }
    }

    // Envoyer un e-mail

    private fun envoyerEmailContact() {

        val adresse = email.text.toString()

        if (adresse.isBlank()) {
            afficherMessage("Adresse e-mail vide")
            return
        }

        val intent = Intent(
            Intent.ACTION_SENDTO,
            Uri.parse("mailto:${Uri.encode(adresse)}")
        )

        try {

            startActivity(intent)

        } catch (e: Exception) {

            afficherMessage("Application e-mail indisponible")
        }
    }

    // Ouvrir Google Maps

    private fun ouvrirCarte() {

        if (latitude == null || longitude == null) {

            afficherMessage("Aucune position GPS enregistrée")

            return
        }

        val fragment = CarteContactFragment()

        val bundle = Bundle()

        bundle.putDouble("latitude", latitude!!)
        bundle.putDouble("longitude", longitude!!)
        bundle.putString(
            "nom",
            "${nom.text} ${prenom.text}"
        )

        fragment.arguments = bundle

        parentFragmentManager.beginTransaction()
            .replace(
                R.id.fragment_container,
                fragment
            )
            .addToBackStack(null)
            .commit()
    }

    private fun afficherMessage(message: String) {

        Toast.makeText(
            requireContext(),
            message,
            Toast.LENGTH_SHORT
        ).show()
    }
}
