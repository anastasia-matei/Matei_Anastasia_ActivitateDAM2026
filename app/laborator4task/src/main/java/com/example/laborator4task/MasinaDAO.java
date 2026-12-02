package com.example.laborator4task;

import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;

import java.util.List;

@Dao
public interface MasinaDAO {

    @Insert
    void insertMasina(MasinaAuto masinaAuto);

    @Query("SELECT * FROM MasinaAuto")
    List<MasinaAuto> getAllMasini();

    //selectie dupa criteriul MARCA CAUTATA
    @Query("SELECT * FROM MasinaAuto WHERE marca = :marcaCautata")
    List<MasinaAuto> getMasiniDupaMarca(String marcaCautata);


    @Update
    void updateMasina(MasinaAuto masina);

    @Delete
    void deleteMasina(MasinaAuto masina);

    @Query("DELETE FROM MasinaAuto WHERE pret < :pretMinim")
    void deleteMasiniSubPret(double pretMinim);
}
