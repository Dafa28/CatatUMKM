package com.example.catatumkm.screen

import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private val localeId = Locale.forLanguageTag("id-ID")

fun formatRupiah(nilai: Long): String {
    val f = NumberFormat.getCurrencyInstance(localeId)
    f.maximumFractionDigits = 0
    return f.format(nilai)
}

fun formatTanggal(ms: Long): String =
    SimpleDateFormat("dd MMM yyyy", localeId).format(Date(ms))