package com.example.gestioncontactsv4.ui
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import android.widget.ImageButton
import androidx.appcompat.widget.PopupMenu
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.floatingactionbutton.FloatingActionButton
import com.example.gestioncontactsv4.R
import com.example.gestioncontactsv4.model.Contact
import com.example.gestioncontactsv4.preferences.PreferencesManager
import com.example.gestioncontactsv4.ui.adapter.ContactAdapter
import com.example.gestioncontactsv4.viewmodel.ContactViewModel
class ListeContactsFragment : Fragment() {
    private val viewModel:ContactViewModel by activityViewModels()
    private lateinit var adapter: ContactAdapter
    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ):View{
        return inflater.inflate(R.layout.fragment_liste_contacts,
            container,
            false
        )
    }
    override fun onViewCreated(
        view:View,savedInstanceState: Bundle?
    ) {
        val recycler=view.findViewById<RecyclerView>(R.id.recyclerContacts)

        val recherche=view.findViewById<EditText>(R.id.edtRecherche)
        val ajouter=view.findViewById<FloatingActionButton>(R.id.btnAjouter)
        val btnMenu3Points=view.findViewById<ImageButton>(R.id.btnMenu3Points)
        recycler.layoutManager=LinearLayoutManager(requireContext())
        adapter=creerAdapter(emptyList())
        recycler.adapter=adapter
        ajouter.setOnClickListener {
            ouvrirDetail(0)
        }
        btnMenu3Points?.setOnClickListener { v->
            val popup=PopupMenu(requireContext(),v)
            popup.menu.add("Paramètres")
            popup.setOnMenuItemClickListener {
                parentFragmentManager.beginTransaction()
                    .replace(R.id.fragment_container,
                        ParametresFragment())
                    .addToBackStack(null)
                    .commit()
                true
            }
            popup.show()
        }

        recherche.addTextChangedListener(
            object:android.text.TextWatcher {
                override fun beforeTextChanged(
                    s:CharSequence?,
                    start:Int,
                    count:Int,
                    after:Int
                ) {}

                override fun onTextChanged(
                    s:CharSequence?,
                    start:Int,
                    before:Int,
                    count:Int
                ) {

                    viewModel.rechercher(s.toString())
                }
                override fun afterTextChanged(
                    s:android.text.Editable?
                ) {}
            }
        )
        viewModel.contacts.observe(viewLifecycleOwner) {
            adapter.updateListe(it)
        }
        viewModel.message.observe(viewLifecycleOwner) {
            if (!it.isNullOrEmpty()) {
                android.widget.Toast.makeText(requireContext(),
                    it, android.widget.Toast.LENGTH_SHORT).show()
                viewModel.message.value=""
            }
        }
        viewModel.chargerContacts()
    }
    private fun creerAdapter(
        liste: List<Contact>
    ):ContactAdapter {

        val preferences=PreferencesManager(requireContext())

        return ContactAdapter(
            liste,preferences.getTaillePolice(),
            preferences.getCouleur(),
            preferences.getAppelActif()
        ) { contact->
            ouvrirDetail(contact.id)
        }
    }
    private fun ouvrirDetail(id: Long) {
        val fragment=DetailContactFragment()
        val bundle=Bundle()
        bundle.putLong("contact_id",id)
        fragment.arguments=bundle
        parentFragmentManager.beginTransaction()
            .replace(R.id.fragment_container, fragment)
            .addToBackStack(null)
            .commit()
    }
    override fun onResume() {
        super.onResume()
        viewModel.chargerContacts()
        if (::adapter.isInitialized) {
            adapter=creerAdapter(adapterList())
            view?.findViewById<RecyclerView>(
                R.id.recyclerContacts
            )?.adapter=adapter
        }
    }
    private fun adapterList(): List<Contact> {
        return viewModel.contacts.value ?:emptyList()
    }
}
