package com.inventaris.app.view


import android.app.DatePickerDialog
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.os.Bundle
import android.util.Base64
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import com.inventaris.app.R
import com.inventaris.app.controller.ItemController
import com.inventaris.app.model.Item
import java.io.ByteArrayOutputStream
import java.util.Calendar

class AddItemActivity : AppCompatActivity() {

    private val itemController = ItemController()

    private var selectedBitmap: Bitmap? = null
    private var fotoBase64: String? = null

    private lateinit var edtNama: EditText
    private lateinit var edtJumlah: EditText
    private lateinit var edtKategori: EditText
    private lateinit var edtTanggal: EditText
    private lateinit var imgPreview: ImageView
    private lateinit var btnPilihFoto: Button
    private lateinit var btnSimpan: Button

    private val PICK_IMAGE_REQUEST = 1001

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_add_item)

        edtNama = findViewById(R.id.edtNama)
        edtJumlah = findViewById(R.id.edtJumlah)
        edtKategori = findViewById(R.id.edtKategori)
        edtTanggal = findViewById(R.id.edtTanggal)
        imgPreview = findViewById(R.id.imgPreview)
        btnPilihFoto = findViewById(R.id.btnPilihFoto)
        btnSimpan = findViewById(R.id.btnSimpanItem)

        edtTanggal.setOnClickListener { showDatePicker() }

        btnPilihFoto.setOnClickListener {
            val intent = Intent(Intent.ACTION_GET_CONTENT)
            intent.type = "image/*"
            startActivityForResult(Intent.createChooser(intent, "Pilih Gambar"), PICK_IMAGE_REQUEST)
        }

        btnSimpan.setOnClickListener {
            saveItem()
        }
    }

    private fun showDatePicker() {
        val c = Calendar.getInstance()
        val year = c.get(Calendar.YEAR)
        val month = c.get(Calendar.MONTH)
        val day = c.get(Calendar.DAY_OF_MONTH)

        val dialog = DatePickerDialog(this, { _, y, m, d ->
            val tanggal = "$d/${m + 1}/$y"
            edtTanggal.setText(tanggal)
        }, year, month, day)
        dialog.show()
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)

        if (requestCode == PICK_IMAGE_REQUEST && resultCode == RESULT_OK && data?.data != null) {
            val uri = data.data!!

            val inputStream = contentResolver.openInputStream(uri)
            selectedBitmap = BitmapFactory.decodeStream(inputStream)
            inputStream?.close()

            imgPreview.setImageBitmap(selectedBitmap)

            fotoBase64 = bitmapToBase64(selectedBitmap!!)
        }
    }

    private fun saveItem() {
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
            nama = nama,
            jumlah = jumlah,
            kategori = kategori,
            tanggalMasuk = tanggal,
            fotoBase64 = fotoBase64
        )

        itemController.addItem(item)
            .addOnSuccessListener {
                Toast.makeText(this, "Data tersimpan", Toast.LENGTH_SHORT).show()
                finish()
            }
            .addOnFailureListener {
                Toast.makeText(this, "Gagal: ${it.message}", Toast.LENGTH_SHORT).show()
            }
    }

    private fun bitmapToBase64(bitmap: Bitmap): String {
        val baos = ByteArrayOutputStream()
        bitmap.compress(Bitmap.CompressFormat.JPEG, 60, baos)
        val bytes = baos.toByteArray()
        return Base64.encodeToString(bytes, Base64.DEFAULT)
    }
}
