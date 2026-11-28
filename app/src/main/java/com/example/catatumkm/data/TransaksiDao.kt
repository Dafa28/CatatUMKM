package com.example.catatumkm.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface TransaksiDao {
    @Query("SELECT * FROM transaksi ORDER BY tanggal DESC")
    fun semua(): Flow<List<Transaksi>>

    @Insert
    suspend fun tambah(t: Transaksi)

    @Update
    suspend fun ubah(t: Transaksi)

    @Delete
    suspend fun hapus(t: Transaksi)
}