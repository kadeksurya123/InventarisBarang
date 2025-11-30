package com.inventaris.app.controller

import com.google.android.gms.tasks.Task
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.CollectionReference
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query

import com.inventaris.app.model.Item

class ItemController {

    private val db = FirebaseFirestore.getInstance()

    private val uid: String
        get() = FirebaseAuth.getInstance().currentUser?.uid ?: "guest"

    // collection per user biar aman
    private fun itemsRef(): CollectionReference {
        return db.collection("users")
            .document(uid)
            .collection("items")
    }

    // ✅ REALTIME LISTENER (pakai di addSnapshotListener)
    fun getItemsRealtime(): Query {
        return itemsRef().orderBy("tanggalMasuk")
    }

    // ✅ CREATE
    fun addItem(item: Item): Task<*> {
        return itemsRef().add(item)
    }

    // ✅ UPDATE
    fun updateItem(id: String, item: Item): Task<Void> {
        return itemsRef().document(id).set(item)
    }

    // ✅ DELETE
    fun deleteItem(id: String): Task<Void> {
        return itemsRef().document(id).delete()
    }

    // ✅ GET SINGLE ITEM
    fun getItemById(id: String): Task<DocumentSnapshot> {
        return itemsRef().document(id).get()
    }
}
