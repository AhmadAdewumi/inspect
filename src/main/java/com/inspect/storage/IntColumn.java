package com.inspect.storage;

import java.util.BitSet;

public class IntColumn implements Column {
    private int[] data;

    //-- tells the db which positions are validor not
    private BitSet nullBitmap; //-- to track the positions that are null or zero

    private int size; //-- to keep track of how many values has been inserted
    private static final int INITIAL_CAPACITY = 16;


    public IntColumn() {
        this.data = new int[INITIAL_CAPACITY];
        this.nullBitmap = new BitSet();
        this.size = 0;
    }

    @Override
    public ColumnType type() {
        return ColumnType.INT;
    }

    @Override
    public int size() {
        return size;
    }

    @Override
    public void add(Object value) {
        //-- we grow the array if full
        if (size == data.length) {
            int[] newDataArr = new int[data.length * 2];
            System.arraycopy(data, 0, newDataArr, 0, data.length);
            data = newDataArr;
        }

        if (value == null) {
            //- normal it will be zero before, this is just like a placeholder as we can't store null in an int arr
            data[size] = 0;
            nullBitmap.set(size);
        } else {
            data[size] = (Integer) value;
        }
        size++;
    }

    @Override
    public Object get(int index) {
        if (index < 0 || index >= size) {
            throw new IndexOutOfBoundsException("The index you are trying to access is out of bounds" + "Index: " + index + ", Size: " + size);
        }
        if (nullBitmap.get(index)) { //i.e if the bitmap is set to true, then it is null at that pos
            return null;
        }

        return data[index];
    }

    @Override
    public boolean isNull(int index) {
        return nullBitmap.get(index);
    }
}
