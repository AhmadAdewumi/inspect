package com.inspect.executor;

import com.inspect.storage.*;

import java.util.HashMap;
import java.util.Map;

/**
 * optimize with Column Slice view later, will research about that
 */
public class ScanOperator implements Operator {
    private ColumnarStore store; //-- the warehouse containing all the data
    private int currentRow;// to keep track of the row we are currrently at

    //-- target size for each batch
    private static final int BATCH_SIZE = 1024;

    public ScanOperator(ColumnarStore store) {
        this.store = store;
        this.currentRow = 0;
    }

    @Override
    public ColumnBatch next() {
        if (currentRow >= store.getRowCount()) {
            return null;
        }

        //to avoid reading past the end of the file
        int endRow = Math.min(currentRow + BATCH_SIZE, store.getRowCount());
        int rowsInBatch = endRow - currentRow; //how many rows are in this batch

        // so for the chunks ewe copy, we need to give them a new column
        Map<String, Column> batchColumns = new HashMap<>();
        for (String columnName : store.getColumnNames()) {
            Column originalColumn = store.getColumn(columnName);
            Column batchColumn = createColumnOfType(originalColumn.type());

            for (int i = currentRow; i < endRow; i++) {
                if (originalColumn.isNull(i)) {
                    batchColumn.add(null);
                } else {
                    batchColumn.add(originalColumn.get(i));
                }
            }

            batchColumns.put(columnName, batchColumn);
        }

        currentRow = endRow;
        return new ColumnBatch(rowsInBatch, batchColumns);
    }


    private Column createColumnOfType(ColumnType type) {
        return switch (type) {
            case INT -> new IntColumn();
            case DOUBLE -> new DoubleColumn();
            case STRING -> new StringColumn();
            default -> new StringColumn();
        };
    }
}
