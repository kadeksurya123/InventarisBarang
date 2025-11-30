package com.inventaris.app.view

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.firebase.auth.FirebaseAuth
import com.inventaris.app.R
import com.inventaris.app.controller.ItemController
import com.inventaris.app.model.Item

class ItemListActivity : AppCompatActivity() {

    private lateinit var rvItems: RecyclerView
    private lateinit var btnTambah: Button
    private lateinit var btnLogout: Button

    private val itemController = ItemController()
    private val itemList: MutableList<Item> = mutableListOf()
    private lateinit var adapter: ItemAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_item_list)

        // ✅ ini harus sama dengan id XML kamu
        rvItems = findViewById(R.id.rvItems)
        btnTambah = findViewById(R.id.btnTambahBarang)
        btnLogout = findViewById(R.id.btnLogout)

        rvItems.layoutManager = LinearLayoutManager(this)

        adapter = ItemAdapter(
            list = itemList,
            onClick = { item ->
                val i = Intent(this, EditItemActivity::class.java)
                i.putExtra("ITEM_ID", item.id)
                startActivity(i)
            },
            onLongClick = { item ->
                showDeleteDialog(item)
            }
        )

        rvItems.adapter = adapter

        btnTambah.setOnClickListener {
            startActivity(Intent(this, AddItemActivity::class.java))
        }

        btnLogout.setOnClickListener {
            FirebaseAuth.getInstance().signOut()
            startActivity(Intent(this, LoginActivity::class.java))
            finish()
        }

        loadItemsRealtime()
    }

    private fun loadItemsRealtime() {
        itemController.getItemsRealtime()
            .addSnapshotListener { snapshot, e ->
                if (e != null) {
                    Toast.makeText(this, "Gagal load: ${e.message}", Toast.LENGTH_SHORT).show()
                    return@addSnapshotListener
                }

                itemList.clear()
                snapshot?.documents?.forEach { doc ->
                    val item = doc.toObject(Item::class.java)
                    item?.id = doc.id
                    if (item != null) itemList.add(item)
                }

                adapter.notifyDataSetChanged()
            }
    }

    private fun showDeleteDialog(item: Item) {
        AlertDialog.Builder(this)
            .setTitle("Hapus Barang")
            .setMessage("Yakin hapus ${item.nama}?")
            .setPositiveButton("Hapus") { _, _ ->
                deleteItem(item)
            }
            .setNegativeButton("Batal", null)
            .show()
    }

    private fun deleteItem(item: Item) {
        val id = item.id ?: return
        itemController.deleteItem(id)
            .addOnSuccessListener {
                Toast.makeText(this, "Barang dihapus", Toast.LENGTH_SHORT).show()
            }
            .addOnFailureListener {
                Toast.makeText(this, "Gagal hapus: ${it.message}", Toast.LENGTH_SHORT).show()
            }
    }
}
