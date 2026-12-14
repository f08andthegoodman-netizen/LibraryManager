package com.library.model;

public interface Borrowable {
    void borrow(String borrowerName);
    void returnItem();
    boolean isBorrowed();
    String getBorrowerName();
}