package com.inspect.storage;

public interface Column {
    // Returns the type of this column (INT, DOUBLE, ...)
    ColumnType type();

    // Returns how many values are in this column
    int size();

    // Adds a value to this column. value can be null.
    void add(Object value);

    // Returns the value at the given index.
    // Returns null if the value at that index is null.
    Object get(int index);

    // Returns true if the value at the given index is null.
    boolean isNull(int index);
}
