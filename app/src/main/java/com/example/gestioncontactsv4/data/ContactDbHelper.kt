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
        val cursor=db.rawQuery(
            "SELECT COUNT(*) FROM ${ContactContract.ContactEntry.TABLE_NAME}",
            null
        )
        val count=cursor.use {
            if (it.moveToFirst()) it.getInt(0) else 0
        }
        if (count>0) return
        val contacts=listOf(
            Contact(
                nom="Ben Ali",
                prenom="Ahmed",
                telephone="22111222",
                email="ahmed@gmail.com",
                latitude=36.8065,
                longitude=10.1815
            ),
            Contact(
                nom="Mansour",
                prenom="Ali",
                telephone="99111222",
                email="ali@gmail.com",
                latitude=34.7406,
                longitude=10.7603
            ),
            Contact(
                nom="Haddad",
                prenom="Amira",
                telephone="20111222",
                email="amira@gmail.com",
                latitude=36.8665,
                longitude=10.3349
            ),
            Contact(
                nom="ben ahmed",
                prenom="amine",
                telephone="54236980",
                email="amine123@gamil.com",
                latitude=35.8256,
                longitude=10.6369
            ),
            Contact(
                nom="O’Neil",
                prenom="jeaun",
                telephone="25413567",
                email="O’Neil@gmail.com",
                latitude=36.8665,
                longitude=10.3349
            )
        )
        for (contact in contacts) {
            val values=ContentValues()
            values.put("nom",contact.nom)
            values.put("prenom",contact.prenom)
            values.put("telephone",contact.telephone)
            values.put("email",contact.email)
            if (contact.latitude !=null) {
                values.put("latitude", contact.latitude)
            }
            if (contact.longitude!=null) {
                values.put("longitude",contact.longitude)
            }
            db.insert("contacts",null,values)
        }
    }
    override fun onUpgrade(
        db:SQLiteDatabase,
        oldVersion:Int,
        newVersion:Int
    ) {
    }
}
