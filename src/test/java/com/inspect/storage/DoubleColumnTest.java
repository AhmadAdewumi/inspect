package com.inspect.storage;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.junit.jupiter.api.Assertions.*;

class DoubleColumnTest {
    private DoubleColumn column;

    @BeforeEach
    void setUp() {
        column = new DoubleColumn();
    }

    @Test
    void shouldAddAndGetSingleValue() {
        // when
        column.add(52.0);

        //then
        assertThat(column.get(0)).isEqualTo(52.0);
        assertThat(column.size()).isEqualTo(1);
        assertThat(column.isNull(0)).isFalse();
    }

    @Test
    void shouldAddMultipleValues(){
        column.add(52.0);
        column.add(42.0);
        column.add(32.0);
        column.add(22.0);

        assertThat(column.size()).isEqualTo(4);
        assertThat(column.get(0)).isEqualTo(52.0);
        assertThat(column.get(1)).isEqualTo(42.0);
        assertThat(column.get(2)).isEqualTo(32.0);
        assertThat(column.get(3)).isEqualTo(22.0);
    }

    @Test
    void shouldHandleNullValue(){
        //when
        column.add(null);

        //then
        assertThat(column.size()).isEqualTo(1);
        assertThat(column.get(0)).isNull();
        assertThat(column.isNull(0)).isTrue();
    }

    @Test
    void shouldMixNullAndNonNullValues(){
        //when
        column.add(42.0);
        column.add(null);
        column.add(22.0);

        //then
        assertThat(column.size()).isEqualTo(3);
        assertThat(column.isNull(0)).isFalse();

        assertThat(column.get(1)).isNull();
        assertThat(column.isNull(1)).isTrue();

        assertThat(column.get(2)).isEqualTo(22.0);
        assertThat(column.isNull(2)).isFalse();
    }

    @Test
    void shouldReturnCorrectSize(){
        //when
        column.add(1.0);
        column.add(2.0);
        column.add(3.0);
        column.add(4.0);
        column.add(5.0);

        assertThat(column.size()).isEqualTo(5);
    }

    @Test
    void shouldReturnCorrectType(){
        assertThat(column.type()).isEqualTo(ColumnType.DOUBLE);
    }

    @Test
    void shouldGrowBeyondInitialCapacity(){
        //initial cap =  16, go overboard by 4
        for (double i = 0; i < 20; i++) {
            column.add(i * 10.0);
        }

        //then
        assertThat(column.size()).isEqualTo(20);
        assertThat(column.get(0)).isEqualTo(0.0);
        assertThat(column.get(15)).isEqualTo(150.0);
    }

    @Test
    void shouldThrowOnNegativeIndex(){
        assertThatThrownBy(() -> column.get(-1)).isInstanceOf(IndexOutOfBoundsException.class);
    }

    @Test
    void shouldThrowOnOutOfBoundIndex(){
        assertThatThrownBy(() -> column.get(100)).isInstanceOf(IndexOutOfBoundsException.class);
    }

}