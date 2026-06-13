package com.inspect.reader;

import com.inspect.storage.*;
import com.opencsv.CSVReader;
import com.opencsv.CSVReaderBuilder;

import java.io.FileNotFoundException;
import java.io.FileReader;
import java.nio.file.Path;
import java.util.*;

public class CustomCSVReader implements FormatReader {
    @Override
    public ColumnarStore read(Path filePath, List<String> columnsToRead) {
        Set<String> columnsToReadSet = (columnsToRead != null) ? new HashSet<>(columnsToRead) : null;

        try (CSVReader csvReader = new CSVReaderBuilder(new FileReader(filePath.toFile())).build()) {
            String[] header = csvReader.readNext(); // this gets the header, which is teh column name
            if (header == null) {
                return new ColumnarStore(); //  returns empty store
            }


            Map<String, Integer> selectedColumnIndices = new HashMap<>();
            for (int i = 0; i < header.length; i++) {
                String columnName = header[i]; //--  we cache the current header, don't know if this is actually needed, but i care about performance sha
                //-- we add only the cols the user specifies or all
                if (columnsToReadSet == null || columnsToReadSet.isEmpty() || columnsToReadSet.contains(header[i])) {
                    selectedColumnIndices.put(columnName, i);
                }
            }

            //to avoid reading the file twice, i,e reading while inferring types and reading to populate
            //-- we create a temporary buffer to store it
            Map<String, List<String>> tempDataBuffer = new HashMap<>();

            //-- we need to infer the column type, is it INT, LONG or DOUBLE, we are gonna start with INT first, then keeps downgrading
            Map<String, ColumnType> columnTypes = new HashMap<>();
            for (String colName : selectedColumnIndices.keySet()) {
                columnTypes.put(colName, ColumnType.INT);
                tempDataBuffer.put(colName, new ArrayList<>());
            }

            /// now we are gonna read all data rows
            String[] row;
            // while we still have data to read
            while ((row = csvReader.readNext()) != null) {
                //loop thru each column, and then see if we are gonna keep INT or downgrade
                for (String colName : selectedColumnIndices.keySet()) {
                    int idx = selectedColumnIndices.get(colName);

                    //-- in case we are parsing a csv file with uneven rows, like data row has fewer cols
                    String value = (idx < row.length) ? row[idx] : null;

                    //-- populating the buffer
                    tempDataBuffer.get(colName).add(value);

                    if (value == null || value.trim().isEmpty()) {
                        continue;
                    }


                    ColumnType currentType = columnTypes.get(colName);
                    ColumnType inferredType = currentType; //tracker in case we change it

                    if (inferredType == ColumnType.INT || inferredType == ColumnType.DOUBLE) {
                        try {
                            Integer.parseInt(value.trim()); //-- we try to parse it
                        } catch (NumberFormatException e) { //if it fails
                            try {
                                Double.parseDouble(value.trim()); // try double
                                if (inferredType ==  ColumnType.INT){
                                    inferredType = ColumnType.DOUBLE;
                                }
                            } catch (NumberFormatException ex) {
                                inferredType = ColumnType.STRING;
                            }
                        }
                    }

                    //-- we only modify the columnType map, only if we downgraded
                    if (inferredType != currentType) {
                        columnTypes.put(colName, inferredType);
                    }
                }
            }

            //-- now, we create the store and also the typed columns
            ColumnarStore store = new ColumnarStore();
            for (String colName : selectedColumnIndices.keySet()) {
                ColumnType columnType = columnTypes.get(colName);
                Column column = switch (columnType) {
                    case INT -> new IntColumn();
                    case DOUBLE -> new DoubleColumn();
                    case STRING -> new StringColumn();
                    default -> new StringColumn(); //-- fallback
                };

                store.addColumn(colName, column);

                //-- now i can get read of reading the file again, we just populate from memory buffer
                List<String> bufferValues = tempDataBuffer.get(colName);
                for (String bufferValue : bufferValues) {
                    if (bufferValue == null || bufferValue.trim().isEmpty()) {
                        column.add(null);
                    } else {
                        String cleanValue = bufferValue.trim();
                        switch (columnType) {
                            case INT -> column.add(Integer.parseInt(cleanValue));
                            case DOUBLE -> column.add(Double.parseDouble(cleanValue));
                            case STRING -> column.add(cleanValue);
                        }
                    }
                }
            }

            return store;
        } catch (Exception e) {
            throw new RuntimeException("Failed to read CSV file: " + filePath, e);
        }
    }
}
