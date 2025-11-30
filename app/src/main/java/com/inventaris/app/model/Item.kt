package com.inventaris.app.model

data class Item(
    var id: String? = null,
    var nama: String = "",
    var jumlah: Int = 0,
    var kategori: String = "",
    var tanggalMasuk: String = "",
    var fotoBase64: String? = null   // simpan foto sebagai base64
)
