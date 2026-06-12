package com.inspect.storage;

import java.util.BitSet;

public class DoubleColumn implements Column {
    private double[] data;

    private BitSet nullBitmap;
    private int size;
    private static final int INITIAL_CAPACITY = 16;

    public DoubleColumn() {
        this.data = new double[INITIAL_CAPACITY];
        this.nullBitmap = new BitSet();
        this.size = 0;
    }

    @Override
    public ColumnType type() {
        return ColumnType.DOUBLE;
    }

    @Override
    public int size() {
        return size;
    }

    @Override
    public void add(Object value) {
        if (size == data.length) {
            double[] newDataArr = new double[data.length * 2];
            System.arraycopy(data, 0, newDataArr, 0, data.length);
            data = newDataArr;
        }

        if (value == null) {
            data[size] = 0;
            nullBitmap.set(size);
        } else {
            data[size] = (Double) value;
        }
        size++;
    }


    @Override
    public Object get(int index) {
        if (index < 0 || index >= size) {
            throw new IndexOutOfBoundsException("The index you are trying to access is out of bounds" + "Index: " + index + ", Size: " + size);
        }

        if (nullBitmap.get(index)) {
            return null;
        }

        return data[index];
    }

    @Override
    public boolean isNull(int index) {
        return nullBitmap.get(index);
    }
}
