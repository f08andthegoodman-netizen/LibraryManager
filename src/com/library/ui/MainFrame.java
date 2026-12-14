package com.library.ui;

import com.library.model.Book;
import com.library.model.Borrowable;
import com.library.model.LibraryItem;
import com.library.model.Magazine;
import com.library.service.Library;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.List;
import java.util.UUID;

public class MainFrame extends JFrame {
    private final Library library = new Library();
    private final DefaultTableModel tableModel;
    private final JTable table;

    private final JTextField titleField = new JTextField(15);
    private final JTextField authorField = new JTextField(15);
    private final JTextField yearField = new JTextField(8);
    private final JComboBox<String> genreComboBox = new JComboBox<>(
            new String[]{"Programming", "Fiction", "Non-Fiction", "Self-Help", "Sci-Fi", "History"}
    );

    private final JTextField searchField = new JTextField(18);
    private final JButton searchButton = new JButton("Search");
    private final JButton clearSearchButton = new JButton("Clear");

    private final JButton addButton = new JButton("Add");
    private final JButton editButton = new JButton("Edit");
    private final JButton deleteButton = new JButton("Delete");
    private final JButton borrowReturnButton = new JButton("Borrow / Return");

    private String editingBookId = null;

    public MainFrame() {
        setTitle("Personal Library Manager");
        setSize(820, 540);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));

        library.add(new Book("B1", "Clean Code", "Robert C. Martin", 2008, "Programming"));
        library.add(new Book("B2", "Atomic Habits", "James Clear", 2018, "Self-Help"));
        library.add(new Magazine("M1", "Tech Monthly", 2025, 12));

        JPanel northPanel = new JPanel(new BorderLayout(6, 6));
        northPanel.setBorder(BorderFactory.createEmptyBorder(8, 8, 0, 8));

        JPanel formPanel = new JPanel(new GridLayout(2, 4, 8, 8));
        formPanel.setBorder(BorderFactory.createTitledBorder("Book Form"));
        formPanel.add(new JLabel("Title:"));
        formPanel.add(titleField);
        formPanel.add(new JLabel("Author:"));
        formPanel.add(authorField);
        formPanel.add(new JLabel("Year:"));
        formPanel.add(yearField);
        formPanel.add(new JLabel("Genre:"));
        formPanel.add(genreComboBox);

        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        searchPanel.setBorder(BorderFactory.createTitledBorder("Search"));
        searchPanel.add(new JLabel("Keyword (Title / Author):"));
        searchPanel.add(searchField);
        searchPanel.add(searchButton);
        searchPanel.add(clearSearchButton);

        northPanel.add(formPanel, BorderLayout.CENTER);
        northPanel.add(searchPanel, BorderLayout.SOUTH);
        add(northPanel, BorderLayout.NORTH);

        String[] columns = {"ID", "Title", "Author / Info", "Year", "Genre / Type", "Status"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        table = new JTable(tableModel);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        add(new JScrollPane(table), BorderLayout.CENTER);

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 8));
        buttonPanel.add(addButton);
        buttonPanel.add(editButton);
        buttonPanel.add(deleteButton);
        buttonPanel.add(borrowReturnButton);
        add(buttonPanel, BorderLayout.SOUTH);

        addButton.addActionListener(e -> handleAddOrSaveEdit());
        editButton.addActionListener(e -> handleStartEdit());
        deleteButton.addActionListener(e -> handleDeleteBook());
        searchButton.addActionListener(e -> handleSearch());
        clearSearchButton.addActionListener(e -> handleClearSearch());
        borrowReturnButton.addActionListener(e -> handleBorrowReturn());

        table.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2) {
                    int row = table.getSelectedRow();
                    if (row != -1) {
                        String id = (String) tableModel.getValueAt(row, 0);
                        LibraryItem item = library.getById(id);
                        if (item != null) {
                            JOptionPane.showMessageDialog(
                                    MainFrame.this,
                                    item.getDetails(),
                                    "Item Details",
                                    JOptionPane.INFORMATION_MESSAGE
                            );
                        }
                    }
                }
            }
        });

        refreshTable(library.getAll());
    }

    private void handleBorrowReturn() {
        int selectedRow = table.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(
                    this,
                    "Please select an item first.",
                    "No Selection",
                    JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        String id = (String) tableModel.getValueAt(selectedRow, 0);
        LibraryItem item = library.getById(id);

        if (!(item instanceof Borrowable)) {
            JOptionPane.showMessageDialog(
                    this,
                    "This item cannot be borrowed.",
                    "Not Borrowable",
                    JOptionPane.INFORMATION_MESSAGE
            );
            return;
        }

        Borrowable borrowable = (Borrowable) item;
        if (borrowable.isBorrowed()) {
            int confirm = JOptionPane.showConfirmDialog(
                    this,
                    "Return \"" + item.getTitle() + "\"?",
                    "Return Item",
                    JOptionPane.YES_NO_OPTION
            );
            if (confirm == JOptionPane.YES_OPTION) {
                borrowable.returnItem();
                refreshTable(library.getAll());
            }
        } else {
            String borrowerName = JOptionPane.showInputDialog(
                    this,
                    "Enter borrower's name:"
            );
            if (borrowerName == null) {
                return;
            }
            try {
                borrowable.borrow(borrowerName);
                refreshTable(library.getAll());
            } catch (IllegalArgumentException ex) {
                JOptionPane.showMessageDialog(
                        this,
                        ex.getMessage(),
                        "Invalid Borrower Name",
                        JOptionPane.ERROR_MESSAGE
                );
            }
        }
    }

    private void handleSearch() {
        String keyword = searchField.getText().trim();
        List<LibraryItem> results = library.search(keyword);
        refreshTable(results);
    }

    private void handleClearSearch() {
        searchField.setText("");
        refreshTable(library.getAll());
    }

    private void handleStartEdit() {
        int selectedRow = table.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(
                    this,
                    "Please select a book row to edit.",
                    "No Selection",
                    JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        String id = (String) tableModel.getValueAt(selectedRow, 0);
        LibraryItem item = library.getById(id);

        if (!(item instanceof Book)) {
            JOptionPane.showMessageDialog(
                    this,
                    "Only books can be edited right now.",
                    "Unsupported Item",
                    JOptionPane.INFORMATION_MESSAGE
            );
            return;
        }

        Book book = (Book) item;
        editingBookId = book.getId();
        titleField.setText(book.getTitle());
        authorField.setText(book.getAuthor());
        yearField.setText(String.valueOf(book.getYear()));
        genreComboBox.setSelectedItem(book.getGenre());
        addButton.setText("Save Changes");
    }

    private void handleAddOrSaveEdit() {
        String title = titleField.getText().trim();
        String author = authorField.getText().trim();
        String yearText = yearField.getText().trim();
        String genre = (String) genreComboBox.getSelectedItem();

        if (title.isEmpty() || author.isEmpty()) {
            JOptionPane.showMessageDialog(
                    this,
                    "Title and author cannot be empty.",
                    "Validation Error",
                    JOptionPane.ERROR_MESSAGE
            );
            return;
        }

        int year;
        try {
            year = Integer.parseInt(yearText);
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(
                    this,
                    "Year must be a valid whole number (e.g., 2024).",
                    "Invalid Year",
                    JOptionPane.ERROR_MESSAGE
            );
            return;
        }

        try {
            if (editingBookId == null) {
                String id = "B-" + UUID.randomUUID().toString().substring(0, 4).toUpperCase();
                Book newBook = new Book(id, title, author, year, genre);
                library.add(newBook);
            } else {
                LibraryItem existing = library.getById(editingBookId);
                if (existing instanceof Book) {
                    Book book = (Book) existing;
                    book.setTitle(title);
                    book.setAuthor(author);
                    book.setYear(year);
                    book.setGenre(genre);
                }
                editingBookId = null;
                addButton.setText("Add");
            }

            refreshTable(library.getAll());
            clearForm();
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(
                    this,
                    ex.getMessage(),
                    "Validation Error",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }

    private void handleDeleteBook() {
        int selectedRow = table.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(
                    this,
                    "Please select a row to delete.",
                    "No Selection",
                    JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        String id = (String) tableModel.getValueAt(selectedRow, 0);
        String title = (String) tableModel.getValueAt(selectedRow, 1);

        int choice = JOptionPane.showConfirmDialog(
                this,
                "Are you sure you want to delete \"" + title + "\"?",
                "Confirm Delete",
                JOptionPane.YES_NO_OPTION
        );

        if (choice == JOptionPane.YES_OPTION) {
            for (int i = 0; i < library.getAll().size(); i++) {
                if (library.getAll().get(i).getId().equals(id)) {
                    library.remove(i);
                    break;
                }
            }
            if (id.equals(editingBookId)) {
                editingBookId = null;
                addButton.setText("Add");
                clearForm();
            }
            refreshTable(library.getAll());
        }
    }

    private void clearForm() {
        titleField.setText("");
        authorField.setText("");
        yearField.setText("");
        genreComboBox.setSelectedIndex(0);
    }

    public void refreshTable(List<LibraryItem> itemsToDisplay) {
        tableModel.setRowCount(0);
        for (LibraryItem item : itemsToDisplay) {
            if (item instanceof Book) {
                Book book = (Book) item;
                String status = book.isBorrowed()
                        ? "Borrowed (" + book.getBorrowerName() + ")"
                        : "Available";
                tableModel.addRow(new Object[]{
                        book.getId(),
                        book.getTitle(),
                        book.getAuthor(),
                        book.getYear(),
                        book.getGenre(),
                        status
                });
            } else if (item instanceof Magazine) {
                Magazine mag = (Magazine) item;
                tableModel.addRow(new Object[]{
                        mag.getId(),
                        mag.getTitle(),
                        "Issue #" + mag.getIssueNumber(),
                        mag.getYear(),
                        "Magazine",
                        "Reference Only"
                });
            }
        }
    }
}