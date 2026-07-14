package com.geniusbgv.bgv.RoomDatabase;

import android.content.Context;

import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;

import com.geniusbgv.bgv.model.CIF_Option_Model;

@Database(entities = {CIF_Option_Model.class},version = 1)
abstract public class AppDatabase extends RoomDatabase {
    public abstract CIFDao CIFDao();
    public static AppDatabase INSTANCE;

    public static AppDatabase getDatabaseInstance(Context context){
        if (INSTANCE == null){
            INSTANCE = Room.databaseBuilder(context.getApplicationContext(),
                            AppDatabase.class,
                            "App_Database")
                    .allowMainThreadQueries()
                    .build();
        }
        return INSTANCE;
    }
}
