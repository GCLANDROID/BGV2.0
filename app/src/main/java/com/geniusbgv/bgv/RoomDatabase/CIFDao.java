package com.geniusbgv.bgv.RoomDatabase;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;

import com.geniusbgv.bgv.model.CIF_Option_Model;

import java.util.List;
@Dao
public interface CIFDao {
    @Query("SELECT * FROM CIF_Option_Table")
    List<CIF_Option_Model> getAllCIFOption();

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    void insert(CIF_Option_Model optionModel);
}
