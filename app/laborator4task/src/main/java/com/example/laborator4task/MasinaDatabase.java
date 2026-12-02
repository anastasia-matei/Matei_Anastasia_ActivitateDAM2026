package com.example.laborator4task;

import android.content.Context;

import androidx.annotation.NonNull;
import androidx.room.Database;
import androidx.room.InvalidationTracker;
import androidx.room.Room;
import androidx.room.RoomDatabase;

@Database(entities = {MasinaAuto.class}, version = 1)
public abstract class MasinaDatabase extends RoomDatabase {



    public abstract MasinaDAO getMasinaDao();
    private static MasinaDatabase instance;

    public static MasinaDatabase getInstance(Context context) {
        if (instance == null) {
            instance = Room.databaseBuilder(
                    context.getApplicationContext(),
                    MasinaDatabase.class,
                    "MasinaDatabase"
            ).allowMainThreadQueries().build();
        }
        return instance;
    }



}
