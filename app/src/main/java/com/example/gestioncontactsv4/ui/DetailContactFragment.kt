package com.example.gestioncontactsv4.ui
import android.Manifest
import android.app.AlertDialog
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.BitmapFactory
import android.net.Uri
import android.os.Bundle
import android.util.Patterns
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
import com.example.gestioncontactsv4.preferences.PreferencesManager
import com.example.gestioncontactsv4.viewmodel.ContactViewModel
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.google.android.gms.tasks.CancellationTokenSource
import kotlinx.coroutines.launch
import java.io.File
import java.io.FileOutputStream
class DetailContactFragment : Fragment() {
    private val viewModel:ContactViewModel by activityViewModels()
    private var contactId:Long=0
    private lateinit var nom:EditText
    private lateinit var prenom:EditText
    private lateinit var telephone:EditText
    private lateinit var email:EditText
    private lateinit var imgPhoto:ImageView
    private lateinit var txtPosition:TextView
    private lateinit var btnGPS:Button
    private lateinit var btnCarte:Button
    private var photoPath: String?=null
    private var latitude: Double?=null
    private var longitude: Double?=null
    private lateinit var photoTemp:File
    private val galerie=registerForActivityResult(
        ActivityResultContracts.GetContent()
    ) { uri->
        if (uri!=null) {
            copierPhoto(uri)
        }
    }
    private val camera=registerForActivityResult(
        ActivityResultContracts.TakePicture()
    ) { success->

        if (success) {
            val destination=File(requireContext().filesDir,
                "photo_${System.currentTimeMillis()}.jpg"
            )
            photoTemp.copyTo(destination,overwrite=true)
            photoPath=destination.absolutePath
            afficherPhoto()
        } else {
            Toast.makeText(requireContext(),"Photo non enregistrée",
                Toast.LENGTH_SHORT).show()
        }
    }
    private val permissionGPS=registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions->

        val autorise=permissions[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
                    permissions[Manifest.permission.ACCESS_COARSE_LOCATION] == true
        if (autorise) {
            obtenirPosition()
        } else {
            afficherMessage("Autorisation GPS refusée")
        }
    }
    override fun onCreateView(
        inflater:LayoutInflater,
        container:ViewGroup?,
        savedInstanceState:Bundle?
    ):View {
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
        contactId=arguments?.getLong("contact_id", 0)?:0
        nom=view.findViewById(R.id.edtNom)
        prenom=view.findViewById(R.id.edtPrenom)
        telephone=view.findViewById(R.id.edtTelephone)
        email=view.findViewById(R.id.edtEmail)
        imgPhoto=view.findViewById(R.id.imgPhoto)
        txtPosition=view.findViewById(R.id.txtPosition)
        val preferences=PreferencesManager(requireContext())
        val t=preferences.getTaillePolice()
        val c=preferences.getCouleur()
        val appelActif=preferences.getAppelActif()
        nom.textSize=t
        prenom.textSize=t
        telephone.textSize=t
        email.textSize=t
        txtPosition.textSize=t
        nom.setTextColor(c)
        prenom.setTextColor(c)
        telephone.setTextColor(c)
        email.setTextColor(c)
        txtPosition.setTextColor(c)
        val btnGalerie=view.findViewById<Button>(R.id.btnGalerie)
        val btnCamera=view.findViewById<Button>(R.id.btnCamera)
        btnGPS=view.findViewById(R.id.btnGPS)
        btnCarte=view.findViewById(R.id.btnCarte)
        val btnEnregistrer=view.findViewById<Button>(R.id.btnEnregistrer)
        val btnAppeler=view.findViewById<Button>(R.id.btnAppelerDetail)

        val btnEmail=view.findViewById<Button>(R.id.btnEmail)

        val btnSupprimer=view.findViewById<Button>(R.id.btnSupprimer)

        val btnAnnuler=view.findViewById<Button>(R.id.btnAnnuler)

        if (!appelActif) {
            btnAppeler.visibility=View.GONE
        }

        if (savedInstanceState != null) {
            savedInstanceState.getString("saved_nom")?.let { nom.setText(it) }
            savedInstanceState.getString("saved_prenom")?.let { prenom.setText(it) }
            savedInstanceState.getString("saved_telephone")?.let { telephone.setText(it) }
            savedInstanceState.getString("saved_email")?.let { email.setText(it) }
            savedInstanceState.getString("saved_photoPath")?.let {
                photoPath = it
                afficherPhoto()
            }
            if (savedInstanceState.containsKey("saved_latitude")) {
                latitude = savedInstanceState.getDouble("saved_latitude")
                longitude = savedInstanceState.getDouble("saved_longitude")
                txtPosition.text = "Latitude : $latitude\nLongitude : $longitude"
            }
        } else if (contactId == 0L) {

            btnSupprimer.visibility=View.GONE
            btnAppeler.visibility=View.GONE
            btnEmail.visibility=View.GONE

        } else {

            chargerContact()
        }
        mettreAJourBoutonCarte()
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
        txtPosition.setOnClickListener {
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

    private fun copierPhoto(uri: Uri) {
        try {

            val destination=File(
                requireContext().filesDir,
                "photo_${System.currentTimeMillis()}.jpg"
            )
            val input=requireContext()
                .contentResolver
                .openInputStream(uri)
            if (input == null) {
                afficherMessage("Impossible de lire la photo")
                return
            }
            input.use { source->
                FileOutputStream(destination).use { output ->
                    source.copyTo(output)
                }
            }

            photoPath=destination.absolutePath
            afficherPhoto()
        } catch (e: Exception) {
            afficherMessage("Erreur lors de la copie de la photo")
        }
    }
    private fun ouvrirCamera() {
        try {

            photoTemp=File(requireContext().cacheDir,
                "photo_temp.jpg"
            )
            val uri=FileProvider.getUriForFile(
                requireContext(),
                "${requireContext().packageName}.provider",
                photoTemp
            )
            camera.launch(uri)

        } catch (e: Exception) {
            afficherMessage("Impossible d'ouvrir la caméra")
        }
    }
    private fun afficherPhoto() {
        val chemin = photoPath ?: return
        val fichier = File(chemin)
        if (fichier.exists()) {
            val bitmap=BitmapFactory.decodeFile(chemin)
            imgPhoto.setImageBitmap(bitmap)
        }
    }
    private fun verifierPermissionGPS() {
        val fine=ContextCompat.checkSelfPermission(
            requireContext(),
            Manifest.permission.ACCESS_FINE_LOCATION
        )
        val coarse=ContextCompat.checkSelfPermission(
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
                arrayOf(Manifest.permission.ACCESS_FINE_LOCATION,
                    Manifest.permission.ACCESS_COARSE_LOCATION
                )
            )
        }
    }
    private fun mettreAJourBoutonCarte() {
        val aGps=latitude != null && longitude != null
        if (::btnCarte.isInitialized) {
            btnCarte.isEnabled = aGps
        }
    }
    private fun obtenirPosition() {

        val client=LocationServices
            .getFusedLocationProviderClient(requireActivity())
        val fine = ContextCompat.checkSelfPermission(requireContext(),
            Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED
        val coarse = ContextCompat.checkSelfPermission(requireContext(),
            Manifest.permission.ACCESS_COARSE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED
        if (!fine && !coarse) {
            afficherMessage("Autorisation GPS nécessaire")
            return
        }
        client.getCurrentLocation(
            Priority.PRIORITY_HIGH_ACCURACY,
            CancellationTokenSource().token
        ).addOnSuccessListener { location->
            if (location != null) {
                latitude=location.latitude
                longitude=location.longitude
                txtPosition.text="Latitude : $latitude\nLongitude : $longitude"
                mettreAJourBoutonCarte()
            } else {
                client.lastLocation.addOnSuccessListener { lastLoc->
                    if (lastLoc !=null) {
                        latitude=lastLoc.latitude
                        longitude=lastLoc.longitude
                        txtPosition.text =
                            "Latitude : $latitude\nLongitude : $longitude"
                        mettreAJourBoutonCarte()
                    } else {
                        afficherMessage("Position GPS indisponible")
                    }
                }
            }
        }.addOnFailureListener {
            afficherMessage("Erreur de récupération GPS")
        }
    }
    private fun chargerContact() {
        viewLifecycleOwner.lifecycleScope.launch {
            val contact=viewModel.obtenirContact(contactId)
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
            latitude=contact.latitude
            longitude=contact.longitude

            afficherPhoto()

            if (latitude != null && longitude != null) {

                txtPosition.text =
                    "Latitude : $latitude\nLongitude : $longitude"
            } else {

                txtPosition.text="Position non définie"
            }

            mettreAJourBoutonCarte()
        }
    }
    private fun enregistrerContact() {
        val n=nom.text.toString().trim()
        val p=prenom.text.toString().trim()
        val t=telephone.text.toString().trim()
        val e=email.text.toString().trim()
        val regexLettres=Regex("^[a-zA-ZÀ-ÿ\\s'-]+$")
        val regexTelephone=Regex("^[0-9]{8}$")
        var aErreur=false
        if (n.isEmpty()) {
            nom.error="Le nom est obligatoire"
            aErreur=true
        } else if (!regexLettres.matches(n)) {
            nom.error="Le nom doit contenir uniquement des lettres"
            aErreur=true
        }
        if (p.isEmpty()) {
            prenom.error="Le prénom est obligatoire"
            aErreur=true
        } else if (!regexLettres.matches(p)) {
            prenom.error="Le prénom doit contenir uniquement des lettres"
            aErreur=true
        }
        if (t.isEmpty()) {
            telephone.error = "Le téléphone est obligatoire"
            aErreur=true
        } else if (!regexTelephone.matches(t)) {
            telephone.error="Le téléphone doit contenir exactement 8 chiffres"
            aErreur=true
        }
        if (e.isEmpty()) {
            email.error="L'adresse e-mail est obligatoire"
            aErreur = true
        } else if (!Patterns.EMAIL_ADDRESS.matcher(e).matches()) {
            email.error="Format d'e-mail incorrect (ex: exemple@gmail.com)"
            aErreur = true
        }

        if (aErreur) {
            afficherMessage("Veuillez corriger les erreurs de saisie")
            return
        }

        viewLifecycleOwner.lifecycleScope.launch {

            val existe=viewModel.verifierTelephoneExiste(t,
                contactId)

            if (existe) {
                telephone.error="Ce numéro de téléphone existe déjà"
                afficherMessage("Ce numéro de téléphone existe déjà")
                return@launch
            }

            val contact = Contact(
                id = contactId,
                nom = n,
                prenom = p,
                telephone = t,
                email = e,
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
    }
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
    private fun appelerContact() {

        val numero=telephone.text.toString()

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

    private fun envoyerEmailContact() {

        val adresse = email.text.toString()

        if (adresse.isBlank()) {
            afficherMessage("Adresse e-mail vide")
            return
        }

        val intent=Intent(
            Intent.ACTION_SENDTO,
            Uri.parse("mailto:${Uri.encode(adresse)}")
        )

        try {

            startActivity(intent)

        } catch (e: Exception) {

            afficherMessage("Application e-mail indisponible")
        }
    }

    private fun ouvrirCarte() {

        if (latitude == null || longitude == null) {

            afficherMessage("Aucune position GPS enregistrée")

            return
        }
        val fragment=CarteContactFragment()
        val bundle=Bundle()
        bundle.putDouble("latitude",latitude!!)
        bundle.putDouble("longitude",longitude!!)
        bundle.putString(
            "nom",
            "${nom.text} ${prenom.text}"
        )
        fragment.arguments=bundle
        parentFragmentManager.beginTransaction()
            .replace(
                R.id.fragment_container,
                fragment
            )
            .addToBackStack(null).commit()
    }
    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putString("saved_nom",nom.text.toString())
        outState.putString("saved_prenom",prenom.text.toString())
        outState.putString("saved_telephone",telephone.text.toString())
        outState.putString("saved_email",email.text.toString())
        outState.putString("saved_photoPath",photoPath)
        latitude?.let { outState.putDouble("saved_latitude",it) }
        longitude?.let { outState.putDouble("saved_longitude",it) }
    }
    private fun afficherMessage(message: String) {

        Toast.makeText(requireContext(),
            message,
            Toast.LENGTH_SHORT
        ).show()
    }
}
