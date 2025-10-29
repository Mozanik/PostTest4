package com.naya.posttest4

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity

data class Warga(
    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "id")
    var id: Int = 0,

    @ColumnInfo(name = "nama")
    var nama: String,

    @ColumnInfo(name = "nik")
    var nik: String,

    @ColumnInfo(name = "kabupaten")
    var kabupaten: String,

    @ColumnInfo(name = "kecamatan")
    var kecamatan: String,

    @ColumnInfo(name = "desa")
    var desa: String,

    @ColumnInfo(name = "rt")
    var rt: Int,

    @ColumnInfo(name = "rw")
    var rw: Int,

    @ColumnInfo(name = "jenis_kelamin")
    var jenisKelamin: String,

    @ColumnInfo(name = "alamat")
    var alamat: String,

    @ColumnInfo(name = "status_pernikahan")
    var statusPernikahan: String
)
