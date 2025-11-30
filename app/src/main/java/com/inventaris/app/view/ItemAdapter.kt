package com.inventaris.app.view

import android.graphics.BitmapFactory
import android.util.Base64
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.inventaris.app.R
import com.inventaris.app.model.Item

class ItemAdapter(
    private val list: List<Item>,
    private val onClick: (Item) -> Unit,
    private val onLongClick: (Item) -> Unit
) : RecyclerView.Adapter<ItemAdapter.ViewHolder>() {

    class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val imgFoto: ImageView = view.findViewById(R.id.imgItemFoto)
        val txtNama: TextView = view.findViewById(R.id.txtItemNama)
        val txtJumlah: TextView = view.findViewById(R.id.txtItemJumlah)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_barang, parent, false)
        return ViewHolder(view)
    }

    override fun getItemCount(): Int = list.size

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val item = list[position]

        holder.txtNama.text = item.nama ?: "-"
        holder.txtJumlah.text = "Jumlah: ${item.jumlah ?: 0}"

        // ================================
        //   Load FOTO dari Base64
        // ================================
        val base64 = item.fotoBase64

        if (!base64.isNullOrEmpty()) {
            try {
                val decodedBytes = Base64.decode(base64, Base64.DEFAULT)
                val bitmap = BitmapFactory.decodeByteArray(decodedBytes, 0, decodedBytes.size)
                holder.imgFoto.setImageBitmap(bitmap)
            } catch (e: Exception) {
                // Jika gagal decode → pakai icon default Android
                holder.imgFoto.setImageResource(android.R.drawable.ic_menu_gallery)
            }
        } else {
            // Jika tidak ada foto → pakai placeholder default
            holder.imgFoto.setImageResource(android.R.drawable.ic_menu_gallery)
        }

        // Klik item
        holder.itemView.setOnClickListener {
            onClick(item)
        }

        // Long click item
        holder.itemView.setOnLongClickListener {
            onLongClick(item)
            true
        }
    }
}
