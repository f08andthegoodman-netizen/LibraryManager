package com.library.service;

import com.library.model.Book;
import com.library.model.LibraryItem;

import java.util.ArrayList;
import java.util.List;

public class Library {
    private final ArrayList<LibraryItem> items = new ArrayList<>();


    public void add(LibraryItem item) {
        if (item == null) {
            throw new IllegalArgumentException("Item cannot be null.");
        }
        items.add(item);
    }


    public boolean remove(int index) {
        if (index < 0 || index >= items.size()) {
            return false;
        }
        items.remove(index);
        return true;
    }


    public boolean update(int index, LibraryItem updatedItem) {
        if (index < 0 || index >= items.size() || updatedItem == null) {
            return false;
        }
        items.set(index, updatedItem);
        return true;
    }


    public LibraryItem getById(String id) {
        if (id == null) {
            return null;
        }
        for (LibraryItem item : items) {
            if (item.getId().equals(id)) {
                return item;
            }
        }
        return null;
    }


    public List<LibraryItem> getAll() {
        return new ArrayList<>(items);
    }


    public List<LibraryItem> search(String keyword) {
        if (keyword == null || keyword.trim().isEmpty()) {
            return getAll();
        }

        String query = keyword.trim().toLowerCase();
        List<LibraryItem> matches = new ArrayList<>();

        for (LibraryItem item : items) {
            boolean titleMatch = item.getTitle().toLowerCase().contains(query);
            boolean authorMatch = false;

            if (item instanceof Book) {
                Book book = (Book) item;
                authorMatch = book.getAuthor().toLowerCase().contains(query);
            }

            if (titleMatch || authorMatch) {
                matches.add(item);
            }
        }

        return matches;
    }
}