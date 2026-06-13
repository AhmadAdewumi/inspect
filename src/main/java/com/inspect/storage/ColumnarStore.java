package com.inspect.storage;

import java.util.HashMap;
import java.util.Map;
import java.util.Set;

public class ColumnarStore {
    private Map<String, Column> columns;
    private int rowCount;

    public ColumnarStore() {
        columns = new HashMap<>();
        rowCount = 0;
    }

    public void addColumn(String name, Column column) {
        if(columns.containsKey(name)){
            throw new IllegalArgumentException("Column '" + name + "' already exists");
        }

        if (columns.isEmpty()) {
            rowCount = column.size();
        }

        if(rowCount != column.size()){
            throw new IllegalArgumentException("Row count must be uniform");
        }


        columns.put(name, column);
    }

    public Column getColumn(String name){
        if (!columns.containsKey(name)){
            throw  new IllegalArgumentException("Column '" + name + "' not found");
        }
        return columns.get(name);
    }

    public boolean hasColumn(String name){
        return columns.containsKey(name);
    }

    public Set<String> getColumnNames(){
        return columns.keySet();
    }

    public int getRowCount(){
        if (columns.isEmpty()){
            return 0;
        }
        return columns.values().iterator().next().size();
    }
}
