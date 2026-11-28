package com.example.gestioncontactsv4.data
import android.content.ContentValues
import android.database.Cursor
import com.example.gestioncontactsv4.model.Contact
class ContactDao(private val helper: ContactDbHelper) {
    private val table=ContactContract.ContactEntry.TABLE_NAME
    fun isPhoneDuplicate(telephone: String,currentId: Long):Boolean{
        val db=helper.readableDatabase
        val cursor=db.query(table, arrayOf("_id"),
            "telephone = ? AND _id != ?",
            arrayOf(telephone, currentId.toString()),
            null,
            null,
            null
        )
        cursor.use {
            return it.moveToFirst()
        }
    }
    fun insert(contact: Contact): Long {
        val db = helper.writableDatabase
        val values = ContentValues()
        values.put("nom",contact.nom)
        values.put("prenom",contact.prenom)
        values.put("telephone",contact.telephone)
        values.put("email",contact.email)
        values.put("photo_uri",contact.photoUri)
        if (contact.latitude == null) {
            values.putNull("latitude")
        } else {
            values.put("latitude",contact.latitude)
        }
        if (contact.longitude == null) {
            values.putNull("longitude")
        } else {
            values.put("longitude",contact.longitude)
        }
        return db.insert(table,null,values)
    }
    fun update(contact: Contact): Int {
        val db=helper.writableDatabase
        val values=ContentValues()
        values.put("nom",contact.nom)
        values.put("prenom",contact.prenom)
        values.put("telephone",contact.telephone)
        values.put("email",contact.email)
        values.put("photo_uri",contact.photoUri)
        if (contact.latitude == null) {
            values.putNull("latitude")
        } else {
            values.put("latitude",contact.latitude)
        }
        if (contact.longitude == null) {
            values.putNull("longitude")
        } else {
            values.put("longitude",contact.longitude)
        }
        return db.update(table,values,"_id = ?",
            arrayOf(contact.id.toString())
        )
    }
    fun delete(id: Long): Int {
        val db=helper.writableDatabase
        return db.delete(table,"_id = ?", arrayOf(id.toString()))
    }
    fun getAll(): List<Contact> {
        val db=helper.readableDatabase

        val cursor=db.query(table,null,null,
            null,
            null,
            null,
            "nom COLLATE NOCASE ASC, prenom COLLATE NOCASE ASC"
        )
        return cursorToList(cursor)
    }
    fun getById(id: Long): Contact? {
        val db=helper.readableDatabase
        val cursor=db.query(table,null,"_id = ?",
            arrayOf(id.toString()),
            null,
            null,
            null
        )
        cursor.use {
            if (it.moveToFirst()) {
                return cursorToContact(it)
            }
        }

        return null
    }
    fun search(texte: String): List<Contact> {
        val db = helper.readableDatabase
        val cursor=db.query(table,null,
            "nom LIKE ? OR prenom LIKE ? OR telephone LIKE ?",
            arrayOf("%$texte%", "%$texte%", "%$texte%"),
            null,
            null,
            "nom COLLATE NOCASE ASC, prenom COLLATE NOCASE ASC"
        )
        return cursorToList(cursor)
    }
    private fun cursorToList(cursor: Cursor): List<Contact> {
        val contacts=mutableListOf<Contact>()
        cursor.use {
            while (it.moveToNext()) {
                contacts.add(cursorToContact(it))
            }
        }

        return contacts
    }
    private fun cursorToContact(cursor: Cursor): Contact {
        val id = cursor.getColumnIndexOrThrow("_id")
        val nom = cursor.getColumnIndexOrThrow("nom")
        val prenom = cursor.getColumnIndexOrThrow("prenom")
        val telephone = cursor.getColumnIndexOrThrow("telephone")
        val email = cursor.getColumnIndexOrThrow("email")
        val photo = cursor.getColumnIndexOrThrow("photo_uri")
        val latitude = cursor.getColumnIndexOrThrow("latitude")
        val longitude = cursor.getColumnIndexOrThrow("longitude")
        return Contact(
            id=cursor.getLong(id),

            nom=cursor.getString(nom),

            prenom=cursor.getString(prenom),

            telephone=cursor.getString(telephone),

            email=cursor.getString(email),

            photoUri=cursor.getString(photo),

            latitude=if (cursor.isNull(latitude))
                null
            else
                cursor.getDouble(latitude),

            longitude=if (cursor.isNull(longitude))
                null
            else
                cursor.getDouble(longitude)
        )
    }
}
