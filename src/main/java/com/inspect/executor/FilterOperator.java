package com.inspect.executor;

import com.inspect.storage.*;

import java.util.HashMap;
import java.util.Map;

public class FilterOperator implements Operator {
    private Operator upstream; // where we are getting the data from
    private String filterColumn; // the column we are checking
    private double threshold; // what value to compare against
    private String comparison; // e.g ">", "<", ">=", "<=", "=", "!="

     public FilterOperator(Operator upstream, String filterColumn, double threshold, String comparison) {
        this.upstream = upstream;
        this.filterColumn = filterColumn;
        this.comparison = comparison;
        this.filterColumn = filterColumn;
    }

    @Override
    public ColumnBatch next() {
        ColumnBatch inputBatch = upstream.next(); //-- we get a batch from upstream

        if (inputBatch == null) { //i.e no more data
            return null;
        }

        Map<String, Column> processColumn = new HashMap<>();
        for (String colName : inputBatch.getColumns().keySet()) {
            processColumn.put(colName, createColumnOfType(inputBatch.getColumn(colName).type()));
        }

        int inputRowCount = inputBatch.getRowCount();
        for (int i = 0; i < inputRowCount; i++) {
            Object value = processColumn.get(i); // it can be an integer or a double, but why?

            //convert to double so we can compare
            double numValue;
            if (value instanceof Integer) {
                numValue = ((Integer) value).doubleValue();
            } else if (value instanceof Double) {
                numValue = (double) value;
            } else {
                continue; //i.e not a number so we skip
            }
        }
    }

    private Column createColumnOfType(ColumnType type) {
        return switch (type) {
            case INT -> new IntColumn();
            case DOUBLE -> new DoubleColumn();
            case STRING -> new StringColumn();
            default -> new StringColumn();
        };
    }

    private Double getNumericValue(Column column, int index) {
        Object value = column.get(index);// it can be an integer or a double, but why?

        //convert to double so we can compare
        double numValue;
        if (value instanceof Integer) {
            return ((Integer) value).doubleValue();
        } else if (value instanceof Double) {
            return (double) value;
        }
        return Double.NaN;
    }

    private boolean evaluate(double value){
        return switch (comparison){
            case ">" -> value > threshold;
            case ">=" -> value >= threshold;
            case "<" -> value < threshold;
            case "<=" -> value <= threshold;
            case "=" -> value == threshold;
            case "!=" -> value != threshold;
            default -> false;
        };
    }
}

