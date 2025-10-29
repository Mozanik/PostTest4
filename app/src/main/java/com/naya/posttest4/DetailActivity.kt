package com.naya.posttest4

import android.R
import android.os.Bundle
import android.widget.ArrayAdapter
import androidx.appcompat.app.AppCompatActivity
import com.naya.posttest4.databinding.ActivityDetailBinding
import com.naya.posttest4.AppExecutor


class DetailActivity : AppCompatActivity() {
    private lateinit var binding: ActivityDetailBinding
    private lateinit var appExecutors: AppExecutor

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityDetailBinding.inflate(layoutInflater)
        setContentView(binding.root)

        appExecutors = AppExecutor()

        val wargaId = intent.getIntExtra("warga_id", -1)
        if (wargaId != -1) {
            appExecutors.diskIO.execute {
                val dao = DatabaseWarga.getDatabase(this@DetailActivity).wargaDao()
                val selectedWarga = dao.getWargaById(wargaId)

                runOnUiThread {
                    binding.apply {
                        etNama.setText(selectedWarga.nama)
                        etNIK.setText(selectedWarga.nik)
                        etKabupaten.setText(selectedWarga.kabupaten)
                        etKecamatan.setText(selectedWarga.kecamatan)
                        etDesa.setText(selectedWarga.desa)
                        etRT.setText(selectedWarga.rt.toString())
                        etRW.setText(selectedWarga.rw.toString())
                        etJenisKelamin.setText(selectedWarga.jenisKelamin)
//                        etStatus.setText(selectedWarga.statusPernikahan)

                        val statusOptions = listOf("Belum Menikah", "Menikah", "Cerai")

                        val adapter = ArrayAdapter(
                            this@DetailActivity,
                            R.layout.simple_spinner_item,
                            statusOptions
                        )
                        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
                        binding.spStatus.adapter = adapter

                        val selectedIndex = statusOptions.indexOf(selectedWarga.statusPernikahan)
                        if (selectedIndex != -1) {
                            binding.spStatus.setSelection(selectedIndex)
                        }

                        btnUpdate.setOnClickListener {
                            val updatedWarga = selectedWarga.copy(
                                nama = etNama.text.toString(),
                                nik = etNIK.text.toString(),
                                kabupaten = etKabupaten.text.toString(),
                                kecamatan = etKecamatan.text.toString(),
                                desa = etDesa.text.toString(),
                                rt = etRT.text.toString().toIntOrNull() ?: 0,
                                rw = etRW.text.toString().toIntOrNull() ?: 0,
                                jenisKelamin = etJenisKelamin.text.toString(),
                            )

                            appExecutors.diskIO.execute {
                                dao.update(updatedWarga)
                                finish()
                            }
                        }

                        btnDelete.setOnClickListener {
                            appExecutors.diskIO.execute {
                                dao.delete(selectedWarga)
                                finish()
                            }
                        }
                    }
                }
            }
        }
    }
}
