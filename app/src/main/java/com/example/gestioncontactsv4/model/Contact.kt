package com.example.gestioncontactsv4.model

data class Contact(
    var id: Long = 0,
    var nom: String,
    var prenom: String,
    var telephone: String,
    var email: String? = null,
    var photoUri: String? = null,
    var latitude: Double? = null,
    var longitude: Double? = null
)
