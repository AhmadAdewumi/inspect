package com.inspect.executor;

import com.inspect.storage.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class ScanOperatorTest {
    private ColumnarStore store;

    @BeforeEach
    void setUp() {
        store = new ColumnarStore();

        IntColumn idCol = new IntColumn();
        StringColumn nameCol = new StringColumn();
        DoubleColumn balanceCol = new DoubleColumn();

        idCol.add(1);
        nameCol.add("Ade");
        balanceCol.add(100.0);

        idCol.add(2);
        nameCol.add("Bola");
        balanceCol.add(200.0);

        idCol.add(3);
        nameCol.add("Chidi");
        balanceCol.add(300.0);

        idCol.add(4);
        nameCol.add(null);
        balanceCol.add(null);

        idCol.add(5);
        nameCol.add("Emma");
        balanceCol.add(500.0);

        store.addColumn("id", idCol);
        store.addColumn("name", nameCol);
        store.addColumn("balance", balanceCol);
    }

    @Test
    void shouldReturnNullForEmptyStore() {
        ColumnarStore emptyStore = new ColumnarStore();
        ScanOperator scan = new ScanOperator(emptyStore);

        ColumnBatch batch = scan.next();
        assertThat(batch).isNull();
    }

    @Test
    void shouldReturnAllRowsInOneBatchUnderBatchSize() {
        ScanOperator scan = new ScanOperator(store);
        ColumnBatch batch = scan.next();

        assertThat(batch).isNotNull();
        assertThat(batch.getRowCount()).isEqualTo(5);
        assertThat(batch.getColumn("id").get(0)).isEqualTo(1);
        assertThat(batch.getColumn("id").get(4)).isEqualTo(5);
        assertThat(batch.getColumn("name").get(1)).isEqualTo("Bola");
        assertThat(batch.getColumn("balance").get(2)).isEqualTo(300.0);
    }

    @Test
    void shouldReturnNullAfterExhaustingData() {
        ScanOperator scan = new ScanOperator(store);
        scan.next(); // first scan, gets al 5 rows
        ColumnBatch ssecondBatch = scan.next();

        assertThat(ssecondBatch).isNull();
    }

    @Test
    void shouldPreserveNullValues() {
        ScanOperator scan = new ScanOperator(store);

        ColumnBatch batch = scan.next();

        // Row 3 (index 3): name is null, balance is null
        assertThat(batch.getColumn("name").isNull(3)).isTrue();
        assertThat(batch.getColumn("name").get(3)).isNull();
        assertThat(batch.getColumn("balance").isNull(3)).isTrue();
        assertThat(batch.getColumn("balance").get(3)).isNull();
    }

    @Test
    void shouldPreserveNonNullValues() {
        ScanOperator scan = new ScanOperator(store);

        ColumnBatch batch = scan.next();

        assertThat(batch.getColumn("id").get(0)).isEqualTo(1);
        assertThat(batch.getColumn("name").get(0)).isEqualTo("Ade");
        assertThat(batch.getColumn("balance").get(0)).isEqualTo(100.0);
    }

    @Test
    void shouldContainAllColumns(){
        ScanOperator scan = new ScanOperator(store);
        ColumnBatch batch = scan.next();

        assertThat(batch.getColumns().keySet()).containsExactlyInAnyOrder("name", "balance", "id");
    }
}