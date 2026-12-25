package com.khata.ledger;

public interface Cb<T> {
    void on(T value);
}
