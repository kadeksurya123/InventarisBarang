package com.inventaris.app.view

import android.app.DatePickerDialog
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.util.Base64
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import com.inventaris.app.R
import com.inventaris.app.controller.ItemController
import com.inventaris.app.model.Item
import java.io.InputStream
import java.util.Calendar

class EditItemActivity : AppCompatActivity() {

    private val itemController = ItemController()
    private var selectedImageUri: Uri? = null
    private var itemId: String? = null

    private lateinit var edtNama: EditText
    private lateinit var edtJumlah: EditText
    private lateinit var edtKategori: EditText
    private lateinit var edtTanggal: EditText
    private lateinit var imgPreview: ImageView
    private lateinit var btnPilihFoto: Button
    private lateinit var btnUpdate: Button

    private val PICK_IMAGE_REQUEST = 2001

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_edit_item)

        edtNama = findViewById(R.id.edtNamaEdit)
        edtJumlah = findViewById(R.id.edtJumlahEdit)
        edtKategori = findViewById(R.id.edtKategoriEdit)
        edtTanggal = findViewById(R.id.edtTanggalEdit)
        imgPreview = findViewById(R.id.imgPreviewEdit)
        btnPilihFoto = findViewById(R.id.btnPilihFotoEdit)
        btnUpdate = findViewById(R.id.btnUpdateItem)

        itemId = intent.getStringExtra("ITEM_ID")

        edtTanggal.setOnClickListener { showDatePicker() }

        btnPilihFoto.setOnClickListener {
            val intent = Intent(Intent.ACTION_GET_CONTENT)
            intent.type = "image/*"
            startActivityForResult(Intent.createChooser(intent, "Pilih Gambar"), PICK_IMAGE_REQUEST)
        }

        loadItem()

        btnUpdate.setOnClickListener {
            updateItem()
        }
    }

    private fun loadItem() {
        val id = itemId ?: return

        itemController.getItemById(id)
            .addOnSuccessListener { doc ->
                val item = doc.toObject(Item::class.java)
                if (item != null) {
                    edtNama.setText(item.nama)
                    edtJumlah.setText(item.jumlah.toString())
                    edtKategori.setText(item.kategori)
                    edtTanggal.setText(item.tanggalMasuk)

                    // tampilkan foto base64 jika ada
                    if (!item.fotoBase64.isNullOrEmpty()) {
                        val bytes = Base64.decode(item.fotoBase64, Base64.DEFAULT)
                        imgPreview.setImageBitmap(
                            android.graphics.BitmapFactory.decodeByteArray(bytes, 0, bytes.size)
                        )
                    }
                }
            }
            .addOnFailureListener {
                Toast.makeText(this, "Gagal load data: ${it.message}", Toast.LENGTH_SHORT).show()
            }
    }

    private fun showDatePicker() {
        val c = Calendar.getInstance()
        val dialog = DatePickerDialog(this, { _, y, m, d ->
            edtTanggal.setText("$d/${m + 1}/$y")
        }, c.get(Calendar.YEAR), c.get(Calendar.MONTH), c.get(Calendar.DAY_OF_MONTH))
        dialog.show()
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == PICK_IMAGE_REQUEST && resultCode == RESULT_OK) {
            selectedImageUri = data?.data
            imgPreview.setImageURI(selectedImageUri)
        }
    }

    private fun updateItem() {
        val nama = edtNama.text.toString().trim()
        val jumlahStr = edtJumlah.text.toString().trim()
        val kategori = edtKategori.text.toString().trim()
        val tanggal = edtTanggal.text.toString().trim()

        if (nama.isEmpty() || jumlahStr.isEmpty() || kategori.isEmpty() || tanggal.isEmpty()) {
            Toast.makeText(this, "Semua field wajib diisi", Toast.LENGTH_SHORT).show()
            return
        }

        val jumlah = jumlahStr.toIntOrNull() ?: 0

        val item = Item(
            id = itemId,
            nama = nama,
            jumlah = jumlah,
            kategori = kategori,
            tanggalMasuk = tanggal
        )

        // kalau user pilih foto baru → convert base64
        if (selectedImageUri != null) {
            val base64 = uriToBase64(selectedImageUri!!)
            item.fotoBase64 = base64
        }

        val id = itemId ?: return
        itemController.updateItem(id, item)
            .addOnSuccessListener {
                Toast.makeText(this, "Data berhasil diupdate", Toast.LENGTH_SHORT).show()
                finish()
            }
            .addOnFailureListener {
                Toast.makeText(this, "Gagal update: ${it.message}", Toast.LENGTH_SHORT).show()
            }
    }

    private fun uriToBase64(uri: Uri): String {
        val inputStream: InputStream? = contentResolver.openInputStream(uri)
        val bytes = inputStream?.readBytes() ?: byteArrayOf()
        return Base64.encodeToString(bytes, Base64.DEFAULT)
    }
}
