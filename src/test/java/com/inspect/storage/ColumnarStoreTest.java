package com.inspect.storage;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.junit.jupiter.api.Assertions.assertThrows;

class ColumnarStoreTest {
    private ColumnarStore store;

    @BeforeEach
    void setUp() {
        store = new ColumnarStore();
    }

    @Test
    void shouldHaveZeroRowsWhenEmpty() {
        assertThat(store.getRowCount()).isEqualTo(0);
        assertThat(store.getColumnNames()).isEmpty();
    }

    @Test
    void shouldStoreAndRetrieveColumn() {
        IntColumn ageColumn = new IntColumn();
        ageColumn.add(30);
        ageColumn.add(40);
        ageColumn.add(50);

        store.addColumn("age", ageColumn);

        assertThat(store.hasColumn("age")).isTrue();
        assertThat(store.getColumn("age")).isSameAs(ageColumn);
        assertThat(store.getRowCount()).isEqualTo(3);
    }

    @Test
    void shouldStoreMultipleColumn() {
        IntColumn ageColumn = new IntColumn();
        ageColumn.add(30);
        ageColumn.add(40);
        ageColumn.add(50);

        StringColumn nameColumn = new StringColumn();
        nameColumn.add("Ade");
        nameColumn.add("Bola");
        nameColumn.add("Yemi");

        store.addColumn("age", ageColumn);
        store.addColumn("name", nameColumn);

        assertThat(store.hasColumn("age")).isTrue();
        assertThat(store.hasColumn("name")).isTrue();
        assertThat(store.getColumn("age")).isSameAs(ageColumn);
        assertThat(store.getColumn("name")).isSameAs(nameColumn);
        assertThat(store.getColumn("name").get(1)).isEqualTo("Bola");
        assertThat(store.getRowCount()).isEqualTo(3);
        assertThat(store.getColumnNames()).containsExactlyInAnyOrder("age", "name");
    }

    @Test
    void shouldThrowExceptionWhenRowIsNotUniform() {
        IntColumn ageColumn = new IntColumn();
        ageColumn.add(30);
        ageColumn.add(40);
        ageColumn.add(50);

        StringColumn nameColumn = new StringColumn();
        nameColumn.add("Ade");
        nameColumn.add("Bola");

        store.addColumn("age", ageColumn);

        assertThatThrownBy(() -> store.addColumn("name", nameColumn))
                .isInstanceOf(IllegalArgumentException.class).hasMessageContaining("Row count");
    }


    @Test
    void shouldUseFirstColumnAsRowCount(){
        IntColumn ageColumn = new IntColumn();
        ageColumn.add(30);
        ageColumn.add(40);
        ageColumn.add(50);

        store.addColumn("ageColumn", ageColumn);

        assertThat(store.getRowCount()).isEqualTo(3);
    }

    @Test
    void shouldReturnFalseForMissingColumn(){
        store.addColumn("score", new IntColumn());

        assertThat(store.hasColumn("score")).isTrue();
        assertThat(store.hasColumn("missingCol")).isFalse();
    }

    @Test
    void shouldThrowWhenColumnNotFound(){
        assertThatThrownBy(() -> store.getColumn("missing"))
                .isInstanceOf(IllegalArgumentException.class).hasMessageContaining("not found");
    }
}