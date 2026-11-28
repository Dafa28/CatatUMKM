package com.example.catatumkm.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.catatumkm.data.AppDatabase
import com.example.catatumkm.data.Transaksi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.Calendar

data class Ringkasan(
    val totalMasuk: Long = 0,
    val totalKeluar: Long = 0
) {
    val laba: Long get() = totalMasuk - totalKeluar
}

// bulan: 0 = Januari, 11 = Desember
data class Bulan(val tahun: Int, val bulan: Int) {
    fun sebelumnya(): Bulan =
        if (bulan == 0) Bulan(tahun - 1, 11) else Bulan(tahun, bulan - 1)

    fun berikutnya(): Bulan =
        if (bulan == 11) Bulan(tahun + 1, 0) else Bulan(tahun, bulan + 1)

    fun memuat(ms: Long): Boolean {
        val c = Calendar.getInstance().apply { timeInMillis = ms }
        return c.get(Calendar.YEAR) == tahun && c.get(Calendar.MONTH) == bulan
    }

    companion object {
        fun sekarang(): Bulan {
            val c = Calendar.getInstance()
            return Bulan(c.get(Calendar.YEAR), c.get(Calendar.MONTH))
        }
    }
}

data class DataBulan(val bulan: Bulan, val masuk: Long, val keluar: Long)

class TransaksiViewModel(app: Application) : AndroidViewModel(app) {

    private val dao = AppDatabase.get(app).transaksiDao()

    private val _bulan = MutableStateFlow(Bulan.sekarang())
    val bulan: StateFlow<Bulan> = _bulan

    val daftar: StateFlow<List<Transaksi>> = combine(dao.semua(), _bulan) { list, b ->
        list.filter { b.memuat(it.tanggal) }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val ringkasan: StateFlow<Ringkasan> = daftar
        .map { list ->
            Ringkasan(
                totalMasuk = list.filter { it.jenis == "MASUK" }.sumOf { it.nominal },
                totalKeluar = list.filter { it.jenis == "KELUAR" }.sumOf { it.nominal }
            )
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), Ringkasan())

    // 6 bulan, dari 5 bulan sebelum bulan terpilih sampai bulan terpilih
    val grafik: StateFlow<List<DataBulan>> = combine(dao.semua(), _bulan) { list, b ->
        (5 downTo 0).map { mundur ->
            var x = b
            repeat(mundur) { x = x.sebelumnya() }
            val bulanIni = list.filter { x.memuat(it.tanggal) }
            DataBulan(
                bulan = x,
                masuk = bulanIni.filter { it.jenis == "MASUK" }.sumOf { it.nominal },
                keluar = bulanIni.filter { it.jenis == "KELUAR" }.sumOf { it.nominal }
            )
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun bulanSebelumnya() { _bulan.value = _bulan.value.sebelumnya() }
    fun bulanBerikutnya() { _bulan.value = _bulan.value.berikutnya() }

    fun tambah(t: Transaksi) = viewModelScope.launch { dao.tambah(t) }
    fun ubah(t: Transaksi) = viewModelScope.launch { dao.ubah(t) }
    fun hapus(t: Transaksi) = viewModelScope.launch { dao.hapus(t) }
}