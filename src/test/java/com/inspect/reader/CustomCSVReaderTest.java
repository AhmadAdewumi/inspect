package com.inspect.reader;

import com.inspect.storage.ColumnType;
import com.inspect.storage.ColumnarStore;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.nio.file.Path;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.junit.jupiter.api.Assertions.*;

class CustomCSVReaderTest {
    private final CustomCSVReader reader = new CustomCSVReader();

    @Test
    void shouldReadAllColumnFromCSVFile(){
        Path filePath = Path.of("src/test/resources/test_simple.csv");

        ColumnarStore store = reader.read(filePath, List.of("name", "age", "balance"));
        assertThat(store.getRowCount()).isEqualTo(4);
        assertThat(store.getColumnNames()).containsExactlyInAnyOrder("name", "age", "balance");
        assertThat(store.getColumn("name").get(0)).isEqualTo("Gani");
        assertThat(store.getColumn("name").get(1)).isEqualTo("Yemi");
        assertThat(store.getColumn("name").get(2)).isEqualTo("Kola");
        assertThat(store.getColumn("name").get(3)).isEqualTo("Ade");
        assertThat(store.getColumn("age").get(0)).isEqualTo(20);
        assertThat(store.getColumn("age").get(1)).isEqualTo(67);
        assertThat(store.getColumn("age").get(2)).isEqualTo(56);
        assertThat(store.getColumn("age").get(3)).isEqualTo(30);
        assertThat(store.getColumn("balance").get(0)).isEqualTo(1765.0);
        assertThat(store.getColumn("balance").get(1)).isEqualTo(130.2);
        assertThat(store.getColumn("balance").get(3)).isEqualTo(1500.50);
    }

    @Test
    void shouldReadOnlySpecificColumns(){
        Path filePath = Path.of("src/test/resources/test_simple.csv");

        ColumnarStore store = reader.read(filePath, List.of("name", "age"));
        assertThat(store.getRowCount()).isEqualTo(4);
        assertThat(store.getColumnNames()).containsExactlyInAnyOrder("name", "age");
        assertThat(store.hasColumn("balance")).isFalse();
        assertThat(store.getColumn("age").get(0)).isEqualTo(20);
    }

    @Test
    void shouldHandleNullValues() {
        Path filePath = Path.of("src/test/resources/test_nulls.csv");

        ColumnarStore store = reader.read(filePath, null);

        assertThat(store.getRowCount()).isEqualTo(3);

        // Row 0: Ade, null, 1500.50
        assertThat(store.getColumn("name").get(0)).isEqualTo("Ade");
        assertThat(store.getColumn("age").isNull(0)).isTrue();
        assertThat(store.getColumn("age").get(0)).isNull();
        assertThat(store.getColumn("balance").get(0)).isEqualTo(1500.50);

        // Row 1: Bola, 25, null
        assertThat(store.getColumn("name").get(1)).isEqualTo("Bola");
        assertThat(store.getColumn("age").get(1)).isEqualTo(25);
        assertThat(store.getColumn("balance").isNull(1)).isTrue();
        assertThat(store.getColumn("balance").get(1)).isNull();

        // Row 2: null, null, null
        assertThat(store.getColumn("name").isNull(2)).isTrue();
        assertThat(store.getColumn("age").isNull(2)).isTrue();
        assertThat(store.getColumn("balance").isNull(2)).isTrue();
    }

    @Test
    void shouldInferIntegerType() {
        Path filePath = Path.of("src/test/resources/test_types.csv");

        ColumnarStore store = reader.read(filePath, null);

        assertThat(store.getColumn("id").type()).isEqualTo(ColumnType.INT);
        assertThat(store.getColumn("id").get(0)).isEqualTo(1);
        assertThat(store.getColumn("id").get(1)).isEqualTo(2);
        assertThat(store.getColumn("id").get(2)).isEqualTo(3);
    }

    @Test
    void shouldInferDoubleType() {
        Path filePath = Path.of("src/test/resources/test_types.csv");

        ColumnarStore store = reader.read(filePath, null);

        assertThat(store.getColumn("score").type()).isEqualTo(ColumnType.DOUBLE);
        assertThat(store.getColumn("score").get(0)).isEqualTo(95.5);
        assertThat(store.getColumn("score").get(1)).isEqualTo(87.0);
        assertThat(store.getColumn("score").get(2)).isEqualTo(92.3);
    }


    @Test
    void shouldInferStringType() {
        Path filePath = Path.of("src/test/resources/test_types.csv");

        ColumnarStore store = reader.read(filePath, null);

        assertThat(store.getColumn("name").type()).isEqualTo(ColumnType.STRING);
        assertThat(store.getColumn("tag").type()).isEqualTo(ColumnType.STRING);
        assertThat(store.getColumn("name").get(0)).isEqualTo("Alice");
        assertThat(store.getColumn("tag").get(2)).isEqualTo("gamma");
    }

    @Test
    void shouldReturnEmptyStoreForEmptyFile() {
        // This CSV has a header but no data rows
        Path filePath = Path.of("src/test/resources/test_empty.csv");

        ColumnarStore store = reader.read(filePath, null);

        assertThat(store.getRowCount()).isEqualTo(0);
    }

    @Test
    void shouldThrowOnFileNotFound() {
        Path filePath = Path.of("src/test/resources/does_not_exist.csv");

        assertThatThrownBy(() -> reader.read(filePath, null))
                .isInstanceOf(RuntimeException.class)
                .hasMessageContaining("Failed to read CSV file");
    }
}