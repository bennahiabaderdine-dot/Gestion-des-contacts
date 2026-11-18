package com.example.gestioncontactsv4.ui.adapter

import android.content.Intent
import android.graphics.BitmapFactory
import android.net.Uri
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.recyclerview.widget.RecyclerView
import com.example.gestioncontactsv4.R
import com.example.gestioncontactsv4.model.Contact
import java.io.File

class ContactAdapter(
    private var liste: List<Contact>,
    private val taille: Float,
    private val couleur: Int,
    private val appelActif: Boolean,
    private val onClick: (Contact) -> Unit
) : RecyclerView.Adapter<ContactAdapter.ContactViewHolder>() {

    class ContactViewHolder(view: View) :
        RecyclerView.ViewHolder(view) {

        val nom: TextView =
            view.findViewById(R.id.txtNom)

        val telephone: TextView =
            view.findViewById(R.id.txtTelephone)

        val appeler: Button =
            view.findViewById(R.id.btnAppeler)

        val photo: ImageView =
            view.findViewById(R.id.imgContact)
    }

    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): ContactViewHolder {

        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_contact, parent, false)

        return ContactViewHolder(view)
    }

    override fun onBindViewHolder(
        holder: ContactViewHolder,
        position: Int
    ) {

        val contact = liste[position]

        holder.nom.text =
            "${contact.nom} ${contact.prenom}"

        holder.telephone.text =
            contact.telephone

        holder.nom.textSize = taille
        holder.telephone.textSize = taille

        holder.nom.setTextColor(couleur)

        // Afficher la photo

        if (contact.photoUri != null) {

            val fichier = File(contact.photoUri!!)

            if (fichier.exists()) {

                val bitmap = BitmapFactory.decodeFile(
                    fichier.absolutePath
                )

                holder.photo.setImageBitmap(bitmap)

            } else {

                holder.photo.setImageResource(
                    android.R.drawable.ic_menu_myplaces
                )
            }

        } else {

            holder.photo.setImageResource(
                android.R.drawable.ic_menu_myplaces
            )
        }

        // Bouton appeler

        holder.appeler.visibility =
            if (appelActif) View.VISIBLE else View.GONE

        holder.itemView.setOnClickListener {
            onClick(contact)
        }

        holder.appeler.setOnClickListener {

            if (contact.telephone.isBlank()) {

                Toast.makeText(
                    holder.itemView.context,
                    "Numéro vide",
                    Toast.LENGTH_SHORT
                ).show()

            } else {

                try {

                    val intent = Intent(
                        Intent.ACTION_DIAL,
                        Uri.parse(
                            "tel:${Uri.encode(contact.telephone)}"
                        )
                    )

                    holder.itemView.context.startActivity(intent)

                } catch (e: Exception) {

                    Toast.makeText(
                        holder.itemView.context,
                        "Application téléphone indisponible",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }
        }
    }

    override fun getItemCount(): Int {
        return liste.size
    }

    fun updateListe(nouvelleListe: List<Contact>) {

        liste = nouvelleListe

        notifyDataSetChanged()
    }
}
