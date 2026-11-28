@file:OptIn(ExperimentalMaterial3Api::class)

package com.example.catatumkm.screen

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.catatumkm.data.Transaksi
import com.example.catatumkm.viewmodel.Bulan
import com.example.catatumkm.viewmodel.DataBulan
import com.example.catatumkm.viewmodel.Ringkasan
import com.example.catatumkm.viewmodel.TransaksiViewModel
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import java.util.TimeZone
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.ui.platform.LocalContext

private val Hijau = Color(0xFF2E7D32)
private val Merah = Color(0xFFC62828)
private val localeId = Locale.forLanguageTag("id-ID")

private fun tanggalAwal(b: Bulan) =
    Calendar.getInstance().apply { clear(); set(b.tahun, b.bulan, 1) }.time

private fun namaBulan(b: Bulan): String =
    SimpleDateFormat("MMMM yyyy", localeId).format(tanggalAwal(b))

private fun namaBulanPendek(b: Bulan): String =
    SimpleDateFormat("MMM", localeId).format(tanggalAwal(b))
private fun buatCsv(list: List<Transaksi>): String {
    fun kutip(s: String) = "\"" + s.replace("\"", "\"\"") + "\""
    val format = SimpleDateFormat("yyyy-MM-dd", Locale.US)
    val sb = StringBuilder("\uFEFFTanggal;Jenis;Kategori;Nominal;Catatan\n")
    list.sortedBy { it.tanggal }.forEach {
        val jenis = if (it.jenis == "MASUK") "Pemasukan" else "Pengeluaran"
        sb.append(format.format(java.util.Date(it.tanggal))).append(';')
            .append(jenis).append(';')
            .append(kutip(it.kategori)).append(';')
            .append(it.nominal).append(';')
            .append(kutip(it.catatan)).append('\n')
    }
    return sb.toString()
}
@Composable
fun DaftarScreen(vm: TransaksiViewModel) {
    val daftar by vm.daftar.collectAsState()
    val ringkasan by vm.ringkasan.collectAsState()
    val bulan by vm.bulan.collectAsState()
    val grafik by vm.grafik.collectAsState()
    var tampilDialog by remember { mutableStateOf(false) }
    var diedit by remember { mutableStateOf<Transaksi?>(null) }
    val context = LocalContext.current
    val namaFile = "laporan-${bulan.tahun}-${"%02d".format(bulan.bulan + 1)}.csv"
    val eksporLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument("text/csv")
    ) { uri ->
        if (uri != null) {
            context.contentResolver.openOutputStream(uri)?.use {
                it.write(buatCsv(daftar).toByteArray(Charsets.UTF_8))
            }
            Toast.makeText(context, "Laporan tersimpan", Toast.LENGTH_SHORT).show()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Catat Sempol") },
                actions = {
                    TextButton(
                        enabled = daftar.isNotEmpty(),
                        onClick = { eksporLauncher.launch(namaFile) }
                    ) { Text("Ekspor") }
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = { tampilDialog = true }) {
                Icon(Icons.Default.Add, contentDescription = "Tambah transaksi")
            }
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .padding(padding)
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            contentPadding = PaddingValues(bottom = 88.dp)
        ) {
            item {
                PemilihBulan(
                    bulan = bulan,
                    onSebelumnya = { vm.bulanSebelumnya() },
                    onBerikutnya = { vm.bulanBerikutnya() }
                )
            }
            item { KartuRingkasan(ringkasan) }
            item { GrafikBulanan(grafik) }
            item {
                Column(Modifier.padding(top = 8.dp)) {
                    Text("Transaksi", style = MaterialTheme.typography.titleMedium)
                    Text(
                        "Ketuk transaksi untuk mengedit",
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }

            if (daftar.isEmpty()) {
                item { Text("Belum ada transaksi di bulan ini.") }
            } else {
                items(daftar, key = { it.id }) { t ->
                    BarisTransaksi(
                        t = t,
                        onKlik = { diedit = t },
                        onHapus = { vm.hapus(t) }
                    )
                }
            }
        }
    }

    if (tampilDialog || diedit != null) {
        DialogTransaksi(
            awal = diedit,
            onBatal = {
                tampilDialog = false
                diedit = null
            },
            onSimpan = { t ->
                if (diedit != null) vm.ubah(t) else vm.tambah(t)
                tampilDialog = false
                diedit = null
            }
        )
    }
}

@Composable
fun PemilihBulan(bulan: Bulan, onSebelumnya: () -> Unit, onBerikutnya: () -> Unit) {
    Row(
        Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        TextButton(onClick = onSebelumnya) { Text("‹", fontSize = 28.sp) }
        Text(
            namaBulan(bulan),
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold
        )
        TextButton(onClick = onBerikutnya) { Text("›", fontSize = 28.sp) }
    }
}

@Composable
fun KartuRingkasan(r: Ringkasan) {
    Card(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp)) {
            Text("Laba bersih", style = MaterialTheme.typography.labelLarge)
            Text(
                formatRupiah(r.laba),
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold
            )
            Spacer(Modifier.height(12.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Column {
                    Text("Pemasukan", style = MaterialTheme.typography.labelMedium)
                    Text(formatRupiah(r.totalMasuk), color = Hijau, fontWeight = FontWeight.SemiBold)
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text("Pengeluaran", style = MaterialTheme.typography.labelMedium)
                    Text(formatRupiah(r.totalKeluar), color = Merah, fontWeight = FontWeight.SemiBold)
                }
            }
        }
    }
}
@Composable
fun GrafikBulanan(data: List<DataBulan>) {
    if (data.isEmpty()) return
    val maks = maxOf(1L, data.maxOf { maxOf(it.masuk, it.keluar) })
    val tinggiMaks = 100.dp

    Card(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp)) {
            Text("6 bulan terakhir", style = MaterialTheme.typography.titleSmall)
            Spacer(Modifier.height(12.dp))

            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                data.forEach { d ->
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Row(
                            modifier = Modifier.height(tinggiMaks),
                            verticalAlignment = Alignment.Bottom,
                            horizontalArrangement = Arrangement.spacedBy(3.dp)
                        ) {
                            Batang(d.masuk, maks, tinggiMaks, Hijau)
                            Batang(d.keluar, maks, tinggiMaks, Merah)
                        }
                        Spacer(Modifier.height(4.dp))
                        Text(namaBulanPendek(d.bulan), style = MaterialTheme.typography.labelSmall)
                    }
                }
            }

            Spacer(Modifier.height(12.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                Text("■ Pemasukan", color = Hijau, style = MaterialTheme.typography.labelSmall)
                Text("■ Pengeluaran", color = Merah, style = MaterialTheme.typography.labelSmall)
            }
        }
    }
}

@Composable
private fun Batang(nilai: Long, maks: Long, tinggiMaks: androidx.compose.ui.unit.Dp, warna: Color) {
    Box(
        Modifier
            .width(12.dp)
            .height(tinggiMaks * (nilai.toFloat() / maks.toFloat()))
            .background(warna, RoundedCornerShape(topStart = 3.dp, topEnd = 3.dp))
    )
}

@Composable
fun BarisTransaksi(t: Transaksi, onKlik: () -> Unit, onHapus: () -> Unit) {
    val masuk = t.jenis == "MASUK"
    Card(onClick = onKlik, modifier = Modifier.fillMaxWidth()) {
        Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(t.kategori, fontWeight = FontWeight.SemiBold)
                val info = formatTanggal(t.tanggal) +
                        if (t.catatan.isNotBlank()) " • ${t.catatan}" else ""
                Text(info, style = MaterialTheme.typography.bodySmall)
            }
            Text(
                (if (masuk) "+ " else "- ") + formatRupiah(t.nominal),
                color = if (masuk) Hijau else Merah,
                fontWeight = FontWeight.SemiBold
            )
            IconButton(onClick = onHapus) {
                Icon(Icons.Default.Delete, contentDescription = "Hapus")
            }
        }
    }
}
private fun keMillisPicker(ms: Long): Long {
    val lokal = Calendar.getInstance().apply { timeInMillis = ms }
    return Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply {
        clear()
        set(lokal.get(Calendar.YEAR), lokal.get(Calendar.MONTH), lokal.get(Calendar.DAY_OF_MONTH))
    }.timeInMillis
}

private fun dariMillisPicker(utcMs: Long): Long {
    val utc = Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply { timeInMillis = utcMs }
    return Calendar.getInstance().apply {
        clear()
        set(utc.get(Calendar.YEAR), utc.get(Calendar.MONTH), utc.get(Calendar.DAY_OF_MONTH), 12, 0)
    }.timeInMillis
}

@Composable
fun DialogTransaksi(
    awal: Transaksi?,
    onBatal: () -> Unit,
    onSimpan: (Transaksi) -> Unit
) {
    var jenis by remember { mutableStateOf(awal?.jenis ?: "MASUK") }
    var nominal by remember { mutableStateOf(awal?.nominal?.toString() ?: "") }
    var kategori by remember { mutableStateOf(awal?.kategori ?: "") }
    var catatan by remember { mutableStateOf(awal?.catatan ?: "") }
    var tanggal by remember { mutableStateOf(awal?.tanggal ?: System.currentTimeMillis()) }
    var tampilPicker by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onBatal,
        title = { Text(if (awal == null) "Tambah transaksi" else "Edit transaksi") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(
                        selected = jenis == "MASUK",
                        onClick = { jenis = "MASUK" },
                        label = { Text("Pemasukan") }
                    )
                    FilterChip(
                        selected = jenis == "KELUAR",
                        onClick = { jenis = "KELUAR" },
                        label = { Text("Pengeluaran") }
                    )
                }
                OutlinedButton(
                    onClick = { tampilPicker = true },
                    modifier = Modifier.fillMaxWidth()
                ) { Text("Tanggal: ${formatTanggal(tanggal)}") }
                OutlinedTextField(
                    value = nominal,
                    onValueChange = { nominal = it.filter(Char::isDigit).take(12) },
                    label = { Text("Nominal (Rp)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true
                )
                OutlinedTextField(
                    value = kategori,
                    onValueChange = { kategori = it },
                    label = { Text("Kategori (mis. Penjualan)") },
                    singleLine = true
                )
                OutlinedTextField(
                    value = catatan,
                    onValueChange = { catatan = it },
                    label = { Text("Catatan (opsional)") },
                    singleLine = true
                )
            }
        },
        confirmButton = {
            TextButton(
                enabled = nominal.isNotEmpty() && kategori.isNotBlank(),
                onClick = {
                    val hasil = if (awal != null) {
                        awal.copy(
                            jenis = jenis,
                            nominal = nominal.toLong(),
                            kategori = kategori.trim(),
                            catatan = catatan.trim(),
                            tanggal = tanggal
                        )
                    } else {
                        Transaksi(
                            jenis = jenis,
                            nominal = nominal.toLong(),
                            kategori = kategori.trim(),
                            catatan = catatan.trim(),
                            tanggal = tanggal
                        )
                    }
                    onSimpan(hasil)
                }
            ) { Text(if (awal == null) "Simpan" else "Perbarui") }
        },
        dismissButton = { TextButton(onClick = onBatal) { Text("Batal") } }
    )

    if (tampilPicker) {
        val state = rememberDatePickerState(initialSelectedDateMillis = keMillisPicker(tanggal))
        DatePickerDialog(
            onDismissRequest = { tampilPicker = false },
            confirmButton = {
                TextButton(onClick = {
                    state.selectedDateMillis?.let { tanggal = dariMillisPicker(it) }
                    tampilPicker = false
                }) { Text("Pilih") }
            },
            dismissButton = { TextButton(onClick = { tampilPicker = false }) { Text("Batal") } }
        ) {
            DatePicker(state = state)
        }
    }
}