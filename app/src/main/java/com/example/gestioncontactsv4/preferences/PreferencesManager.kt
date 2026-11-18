package com.example.gestioncontactsv4.preferences

import android.content.Context
import android.graphics.Color
import androidx.preference.PreferenceManager

class PreferencesManager(context: Context) {

    private val prefs =
        PreferenceManager.getDefaultSharedPreferences(context)

    fun getTaillePolice(): Float {

        return prefs.getString("taille_police", "16")!!
            .toFloat()
    }

    fun getCouleur(): Int {

        val couleur = prefs.getString(
            "couleur_preferee",
            "#000000"
        )

        return Color.parseColor(couleur)
    }

    fun getAppelActif(): Boolean {

        return prefs.getBoolean(
            "appel_depuis_liste",
            false
        )
    }
}
