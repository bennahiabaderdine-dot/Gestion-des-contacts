package com.example.gestioncontactsv4.data
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import android.content.ContentValues
import com.example.gestioncontactsv4.model.Contact
class ContactDbHelper private constructor(context: Context) :
    SQLiteOpenHelper(
        context,
        ContactContract.DATABASE_NAME,
        null,
        ContactContract.DATABASE_VERSION
    ) {

    companion object {

        @Volatile
        private var instance: ContactDbHelper? = null

        fun getInstance(context: Context): ContactDbHelper {

            return instance ?: synchronized(this) {

                instance ?: ContactDbHelper(
                    context.applicationContext
                ).also {
                    instance = it
                }
            }
        }
    }

    override fun onCreate(db: SQLiteDatabase) {

        val sql = """
            CREATE TABLE ${ContactContract.ContactEntry.TABLE_NAME} (
                ${ContactContract.ContactEntry.COLUMN_ID} INTEGER PRIMARY KEY AUTOINCREMENT,
                ${ContactContract.ContactEntry.COLUMN_NOM} TEXT NOT NULL,
                ${ContactContract.ContactEntry.COLUMN_PRENOM} TEXT NOT NULL,
                ${ContactContract.ContactEntry.COLUMN_TELEPHONE} TEXT NOT NULL,
                ${ContactContract.ContactEntry.COLUMN_EMAIL} TEXT,
                ${ContactContract.ContactEntry.COLUMN_PHOTO} TEXT,
                ${ContactContract.ContactEntry.COLUMN_LATITUDE} REAL,
                ${ContactContract.ContactEntry.COLUMN_LONGITUDE} REAL
            )
        """

        db.execSQL(sql)

        ajouterContactsDemo(db)
    }

    private fun ajouterContactsDemo(db: SQLiteDatabase) {

        val contacts = listOf(

            Contact(
                nom = "Ben Ali",
                prenom = "Ahmed",
                telephone = "22111222",
                email = "ahmed@gmail.com"
            ),

            Contact(
                nom = "Trabelsi",
                prenom = "Sami",
                telephone = "55111222",
                email = "sami@gmail.com"
            ),

            Contact(
                nom = "Mansour",
                prenom = "Ali",
                telephone = "99111222",
                email = "ali@gmail.com"
            ),

            Contact(
                nom = "Haddad",
                prenom = "Amira",
                telephone = "20111222"
            ),

            Contact(
                nom = "Jaziri",
                prenom = "Youssef",
                telephone = "23111222"
            )
        )

        for (contact in contacts) {

            val values = ContentValues()

            values.put("nom", contact.nom)
            values.put("prenom", contact.prenom)
            values.put("telephone", contact.telephone)
            values.put("email", contact.email)

            db.insert("contacts", null, values)
        }
    }

    override fun onUpgrade(
        db: SQLiteDatabase,
        oldVersion: Int,
        newVersion: Int
    ) {
        // Les migrations seront ajoutées ici.
    }
}
