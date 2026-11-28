package com.example.catatumkm.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "transaksi")
data class Transaksi(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val jenis: String,        // "MASUK" atau "KELUAR"
    val nominal: Long,
    val kategori: String,
    val catatan: String = "",
    val tanggal: Long         // waktu dalam milidetik
)