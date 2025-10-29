package com.naya.posttest4

import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.naya.posttest4.databinding.ActivityMainBinding
import com.naya.posttest4.AppExecutor

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var database: DatabaseWarga
    private lateinit var wargaDao: WargaDao
    private lateinit var appExecutor: AppExecutor

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        database = DatabaseWarga.getDatabase(this)
        appExecutor = AppExecutor()
        wargaDao = database.wargaDao()

        val statusOptions = arrayOf("Belum Menikah", "Menikah", "Cerai")
        val adapter = ArrayAdapter(
            this,
            android.R.layout.simple_spinner_item,
            statusOptions
        )
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        binding.spStatus.adapter = adapter

        binding.btnUpdate.setOnClickListener {
            val nama = binding.etNama.text.toString().trim()
            val nik = binding.etNIK.text.toString().trim()
            val kabupaten = binding.etKabupaten.text.toString().trim()
            val kecamatan = binding.etKecamatan.text.toString().trim()
            val desa = binding.etDesa.text.toString().trim()
            val rt = binding.etRT.text.toString().trim()
            val rw = binding.etRW.text.toString().trim()

            if (nama.isEmpty() || nik.isEmpty() || kabupaten.isEmpty() ||
                kecamatan.isEmpty() || desa.isEmpty() ||
                rt.isEmpty() || rw.isEmpty()
            ) {
                Toast.makeText(this, "Kolom belum semua terisi ya!", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            if (!nik.matches(Regex("^[0-9]{1,16}$"))) {
                Toast.makeText(this, "NIK cuman boleh angka dan max 16 digit!", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            // Validasi RT RW
            val rtNum = rt.toIntOrNull()
            val rwNum = rw.toIntOrNull()
            if (rtNum == null || rwNum == null) {
                Toast.makeText(this, "RT dan RW harus angka ya!", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            // Validasi gender
            val selectedGenderId = binding.rgJenisKelamin.checkedRadioButtonId
            val gender = when (selectedGenderId) {
                binding.rbLaki.id -> "Laki-Laki"
                binding.rbPerempuan.id -> "Perempuan"
                else -> ""
            }

            if (gender.isEmpty()) {
                Toast.makeText(this, "Pilih jenis kelamin dulu!", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val status = binding.spStatus.selectedItem.toString()
            val alamatLengkap = "RT $rt/RW $rw, $desa, $kecamatan, $kabupaten"

            val warga = Warga(
                nama = nama,
                nik = nik,
                kabupaten = kabupaten,
                kecamatan = kecamatan,
                desa = desa,
                rt = rtNum,
                rw = rwNum,
                jenisKelamin = gender,
                alamat = alamatLengkap,
                statusPernikahan = status
            )

            appExecutor.diskIO.execute {
                wargaDao.insert(warga)
                tampilkanData()
            }

            clearForm()
            Toast.makeText(this, "Data berhasil disimpan!!", Toast.LENGTH_SHORT).show()
        }

        // Tombol Reset
        binding.btnDelete.setOnClickListener {
            appExecutor.diskIO.execute {
                wargaDao.deleteAll()
                runOnUiThread {
                    binding.tvDaftar.text = ""
                    clearForm()
                    Toast.makeText(this, "Semua data dihapus!!", Toast.LENGTH_SHORT).show()
                }
            }
        }

        tampilkanData()
    }

    private fun tampilkanData() {
        appExecutor.diskIO.execute {
            val daftarWarga = wargaDao.getAll()
            val builder = StringBuilder()
            for ((index, warga) in daftarWarga.withIndex()) {
                builder.append("${index + 1}. ${warga.nama} (${warga.jenisKelamin} - ${warga.statusPernikahan})\n")
                builder.append("NIK: ${warga.nik}\n")
                builder.append("Alamat: ${warga.alamat}\n\n")
            }
            runOnUiThread {
                binding.tvDaftar.text =
                    if (builder.isEmpty()) "Belum ada data warga." else builder.toString()
            }
        }
    }

    private fun clearForm() {
        binding.etNama.text.clear()
        binding.etNIK.text.clear()
        binding.etKabupaten.text.clear()
        binding.etKecamatan.text.clear()
        binding.etDesa.text.clear()
        binding.etRT.text.clear()
        binding.etRW.text.clear()
        binding.rgJenisKelamin.clearCheck()
        binding.spStatus.setSelection(0)
    }
}
