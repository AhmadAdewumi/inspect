package com.inspect.storage;

import java.util.Map;

public class ColumnBatch {
    private int rowCount;
    // each column with its own data chunk
    private Map<String, Column> columns;

    public ColumnBatch(int rowCount, Map<String, Column> columns){
        this.rowCount = rowCount;
        this.columns = columns;
    }

    public int getRowCount(){
        return rowCount;
    }

    public Column getColumn(String name){
        return columns.get(name);
    }

    public Map<String, Column> getColumns() {
        return columns;
    }
}
