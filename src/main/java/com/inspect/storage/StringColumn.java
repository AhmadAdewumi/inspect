package com.inspect.storage;

import java.util.ArrayList;
import java.util.BitSet;
import java.util.List;

public class StringColumn implements Column {
    private List<String> data;

    private BitSet nullBitmap;
//    private int size;

    public StringColumn() {
        this.data = new ArrayList<>();
        this.nullBitmap = new BitSet();
//        this.size = 0;
    }

    @Override
    public ColumnType type() {
        return ColumnType.STRING;
    }

    @Override
    public int size() {
        return data.size();
    }

    @Override
    public void add(Object value) {
        if (value == null) {
            data.add(null);
            nullBitmap.set(data.size() - 1);
        } else {
            data.add((String) value);
        }
    }

    @Override
    public Object get(int index) {
        if (index < 0 || index >= data.size()) {
            throw new IndexOutOfBoundsException("The index you are trying to access is out of bounds" + "Index: " + index + ", Size: " + data.size());
        }
        if (nullBitmap.get(index)) {
            return null;
        }

        return data.get(index);
    }

    @Override
    public boolean isNull(int index) {
        return nullBitmap.get(index);
    }
}
