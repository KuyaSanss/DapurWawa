package com.gavin.dapurwawa.ui.discover

/**
 * Ubah harga jadi teks Rupiah, contoh 25000 -> "Rp25.000".
 * Kalau harga belum ada (null), tampilkan "-".
 */
fun formatPrice(price: Int?): String {
    if (price == null) return "-"
    val withDots = "%,d".format(price).replace(',', '.')
    return "Rp$withDots"
}
