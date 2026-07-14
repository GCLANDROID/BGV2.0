package com.geniusbgv.bgv.model;

import androidx.room.ColumnInfo;
import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "CIF_Option_Table")
public class CIF_Option_Model {
    @PrimaryKey(autoGenerate = true)
    public int id;
    @ColumnInfo(name = "option_name")
    public String optionName;

    public CIF_Option_Model(int id, String optionName) {
        this.id = id;
        this.optionName = optionName;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getOptionName() {
        return optionName;
    }

    public void setOptionName(String optionName) {
        this.optionName = optionName;
    }
}
