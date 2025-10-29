package com.naya.posttest4

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update

@Dao

interface WargaDao {

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    fun insert(warga: Warga)

    @Update
    fun update(warga: Warga)

    @Delete
    fun delete(warga: Warga)

    @Query("SELECT * FROM warga")
    fun getAll(): List<Warga>

    @Query("DELETE FROM warga")
    fun deleteAll()

    @Query("SELECT * FROM Warga WHERE id = :id")
    fun getWargaById(id: Int): Warga
}