package com.inspect.storage;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.junit.jupiter.api.Assertions.*;

class StringColumnTest {
    private StringColumn column;

    @BeforeEach
    void setUp() {
        column = new StringColumn();
    }

    @Test
    void shouldAddAndGetSingleValue() {
        // when
        column.add("Ade");

        //then
        assertThat(column.get(0)).isEqualTo("Ade");
        assertThat(column.size()).isEqualTo(1);
        assertThat(column.isNull(0)).isFalse();
    }

    @Test
    void shouldAddMultipleValues(){
        column.add("Ade");
        column.add("Bola");
        column.add("Sade");
        column.add("Ayo");

        assertThat(column.size()).isEqualTo(4);
        assertThat(column.get(0)).isEqualTo("Ade");
        assertThat(column.get(1)).isEqualTo("Bola");
        assertThat(column.get(2)).isEqualTo("Sade");
        assertThat(column.get(3)).isEqualTo("Ayo");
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
        column.add("Bad Boy");
        column.add(null);
        column.add("YoYo");

        //then
        assertThat(column.size()).isEqualTo(3);
        assertThat(column.isNull(0)).isFalse();

        assertThat(column.get(1)).isNull();
        assertThat(column.isNull(1)).isTrue();

        assertThat(column.get(2)).isEqualTo("YoYo");
        assertThat(column.isNull(2)).isFalse();
    }

    @Test
    void shouldReturnCorrectSize(){
        //when
        column.add("Ade");
        column.add("Bola");
        column.add("Sade");
        column.add("Ayo");

        assertThat(column.size()).isEqualTo(4);
    }

    @Test
    void shouldReturnCorrectType(){
        assertThat(column.type()).isEqualTo(ColumnType.STRING);
    }

    @Test
    void shouldGrowBeyondInitialCapacity(){
        //initial cap =  16, go overboard by 4
        for (int i = 0; i < 20; i++) {
            column.add("A "+ i);
        }

        //then
        assertThat(column.size()).isEqualTo(20);
        assertThat(column.get(0)).isEqualTo("A 0");
        assertThat(column.get(15)).isEqualTo("A 15");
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