package com.example.gestioncontactsv4.viewmodel
import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.example.gestioncontactsv4.data.ContactDao
import com.example.gestioncontactsv4.data.ContactDbHelper
import com.example.gestioncontactsv4.model.Contact
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
class ContactViewModel(application: Application) :
    AndroidViewModel(application) {

    private val dao = ContactDao(
        ContactDbHelper.getInstance(application)
    )

    val contacts = MutableLiveData<List<Contact>>()

    val message = MutableLiveData<String>()

    fun chargerContacts() {

        viewModelScope.launch {

            val resultat = withContext(Dispatchers.IO) {
                dao.getAll()
            }

            contacts.value = resultat
        }
    }

    fun rechercher(texte: String) {

        viewModelScope.launch {

            val resultat = withContext(Dispatchers.IO) {

                if (texte.isEmpty()) {
                    dao.getAll()
                } else {
                    dao.search(texte)
                }
            }

            contacts.value = resultat
        }
    }

    fun ajouter(contact: Contact) {

        viewModelScope.launch {

            val id = withContext(Dispatchers.IO) {
                dao.insert(contact)
            }

            if (id > 0) {
                message.value = "Contact ajouté avec succès"
                chargerContacts()
            } else {
                message.value = "Erreur lors de l'ajout"
            }
        }
    }

    fun modifier(contact: Contact) {

        viewModelScope.launch {

            val resultat = withContext(Dispatchers.IO) {
                dao.update(contact)
            }

            if (resultat > 0) {
                message.value = "Contact modifié avec succès"
                chargerContacts()
            } else {
                message.value = "Erreur lors de la modification"
            }
        }
    }

    fun supprimer(id: Long) {

        viewModelScope.launch {

            val resultat = withContext(Dispatchers.IO) {
                dao.delete(id)
            }

            if (resultat > 0) {
                message.value = "Contact supprimé"
                chargerContacts()
            } else {
                message.value = "Contact introuvable"
            }
        }
    }

    suspend fun verifierTelephoneExiste(telephone: String, idContact: Long): Boolean {
        return withContext(Dispatchers.IO) {
            dao.isPhoneDuplicate(telephone, idContact)
        }
    }

    suspend fun obtenirContact(id: Long): Contact? {

        return withContext(Dispatchers.IO) {
            dao.getById(id)
        }
    }
}
