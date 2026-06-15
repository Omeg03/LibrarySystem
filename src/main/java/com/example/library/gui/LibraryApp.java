package com.example.library.gui;

import com.example.library.entity.Book;
import com.example.library.entity.Loan;
import com.example.library.entity.Visitor;
import com.example.library.service.LibraryService;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.text.AbstractDocument;
import javax.swing.text.AttributeSet;
import javax.swing.text.BadLocationException;
import javax.swing.text.DocumentFilter;
import java.awt.*;
import java.time.LocalDate;
import java.util.List;

public class LibraryApp extends JFrame{
    private final LibraryService libraryService;
    //for books
    private final JTextField titleField = new JTextField();
    private final JTextField authorField = new JTextField();
    private final JTextField yearField = new JTextField();
    private final JTextField amountField = new JTextField();
    private final JTextField bookSearchField = new JTextField();
    private JTable booksTable;
    private DefaultTableModel booksTableModel;

    //for visitors
    private final JTextField firstNameField = new JTextField();
    private final JTextField lastNameFielad = new JTextField();
    private final JTextField emailFielad = new JTextField();
    private final JTextField visitorSearchField = new JTextField();
    private JTable visitorsTable;
    private DefaultTableModel visitorsTableModel;

    //for loans
    private final JTextField borrowBookIdField = new JTextField();
    private final JTextField borrowVisitorIdField = new JTextField();
    private final JTextField borrowDateField = new JTextField();
    private final JTextField returnLoanIdField = new JTextField();
    private final JTextArea loanOutputArea = new JTextArea();

    //for history
    private JTable historyTable;
    private DefaultTableModel historyTableModel;

    public LibraryApp(LibraryService libraryService){
        this.libraryService = libraryService;
        setTitle("Library system");
        setSize(700, 500);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        JTabbedPane tabPane = new JTabbedPane();
        tabPane.addTab("Books", createBooksPanel());
        tabPane.addTab("Visitors", createVisitorsPanel());
        tabPane.addTab("Loans", createLoanPanel());
        tabPane.addTab("History", createHistoryPanel());
        add(tabPane);
    }

    //========== Books tab =============
    public JPanel createBooksPanel(){
        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        JPanel formPanel = new JPanel(new GridLayout(7, 2, 10, 10));

        setYearInputFilter(yearField);

        formPanel.add(new JLabel("Title:"));
        formPanel.add(titleField);
        formPanel.add(new JLabel("Author:"));
        formPanel.add(authorField);
        formPanel.add(new JLabel("Year:"));
        formPanel.add(yearField);
        formPanel.add(new JLabel("Amount:"));
        formPanel.add(amountField);

        JButton addButton = new JButton("Add book");
        JButton loadButton = new JButton("Load books");

        formPanel.add(addButton);
        formPanel.add(loadButton);

        formPanel.add(new JLabel("Search:"));
        formPanel.add(bookSearchField);
        bookSearchField.setToolTipText("Enter title or author");

        JButton searchButton = new JButton("Search");
        JButton clearSearchButton = new JButton("Clear search");

        formPanel.add(searchButton);
        formPanel.add(clearSearchButton);

        searchButton.addActionListener(e -> searchBooks());
        clearSearchButton.addActionListener(e -> {bookSearchField.setText(""); loadBooks();});

        booksTableModel = new DefaultTableModel(
                new Object[]{"ID", "Title", "Author", "Year", "Amount", "Avaliable"},0){
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        booksTable = new JTable(booksTableModel);

        booksTable.getColumnModel().getColumn(0).setPreferredWidth(50);   // ID
        booksTable.getColumnModel().getColumn(1).setPreferredWidth(210);  // Title
        booksTable.getColumnModel().getColumn(2).setPreferredWidth(200);  // Author
        booksTable.getColumnModel().getColumn(3).setPreferredWidth(80);   // Year
        booksTable.getColumnModel().getColumn(4).setPreferredWidth(50);   // Amount
        booksTable.getColumnModel().getColumn(5).setPreferredWidth(100);  // Available

        mainPanel.add(formPanel, BorderLayout.NORTH);
        mainPanel.add(new JScrollPane(booksTable), BorderLayout.CENTER);

        addButton.addActionListener(e -> addBook());
        loadButton.addActionListener(e -> loadBooks());

        return mainPanel;
    }

    private void addBook(){
        try{
            String title = titleField.getText();
            String author = authorField.getText();
            Integer year = null;
            if(!yearField.getText().trim().isEmpty()){
                year = Integer.parseInt(yearField.getText());
            }
            Integer amount = null;
            if(!amountField.getText().trim().isEmpty()){
                amount = Integer.parseInt(amountField.getText());
            }

            if(title.isBlank() || author.isBlank()){
                JOptionPane.showMessageDialog(this,
                        "Title and author are reqiured",
                        "Input error",
                        JOptionPane.ERROR_MESSAGE);
                return;
            }

            Book book = new Book(title, author, year, amount);
            libraryService.addBook(book);
            clearBookFields();
            loadBooks();
            JOptionPane.showMessageDialog(this,
                    "Book saved",
                    "Success",
                    JOptionPane.INFORMATION_MESSAGE);

        }catch (NumberFormatException e){
            JOptionPane.showMessageDialog(this,
                    "Year and amount must be numbers",
                    "Input error",
                    JOptionPane.ERROR_MESSAGE);
        }catch (Exception e){
            JOptionPane.showMessageDialog(this,
                    "Error: " + e.getMessage(),
                    "Error",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    private void loadBooks(){
        try{
            fillBooksTable(libraryService.getAllBooks());
        }catch (Exception e){
            JOptionPane.showMessageDialog(this,
                    "Error: " + e.getMessage(),
                    "Error",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    private void searchBooks() {
        try {
            fillBooksTable(libraryService.searchBook(bookSearchField.getText().trim()));
        } catch (Exception e) {
            JOptionPane.showMessageDialog(
                    this,
                    "Error: " + e.getMessage(),
                    "Error",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    private void fillBooksTable(List<Book> books) {
        booksTableModel.setRowCount(0);
        for (Book book : books) {
            booksTableModel.addRow(new Object[]{
                    book.getId(),
                    book.getTitle(),
                    book.getAuthor(),
                    book.getYear(),
                    book.getAmount(),
                    book.getAvailable()
            });
        }
    }

    private void clearBookFields(){
        titleField.setText("");
        authorField.setText("");
        yearField.setText("");
        amountField.setText("");
    }

    //========== Visitors tab =============
    private JPanel createVisitorsPanel(){
        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        JPanel formPanel = new JPanel(new GridLayout(6, 2, 10, 10));

        formPanel.add(new JLabel("First name:"));
        formPanel.add(firstNameField);
        formPanel.add(new JLabel("Last name:"));
        formPanel.add(lastNameFielad);
        formPanel.add(new JLabel("Email:"));
        formPanel.add(emailFielad);

        JButton addVisitor = new JButton("Add visitor");
        JButton loadVisitors = new JButton("Load visitors");
        formPanel.add(addVisitor);
        formPanel.add(loadVisitors);
        addVisitor.addActionListener(e -> addVisitor());
        loadVisitors.addActionListener(e -> loadVisitors());

        formPanel.add(new JLabel("Search:"));
        formPanel.add(visitorSearchField);

        bookSearchField.setToolTipText("Enter visitor name, surname or email");
        JButton searchButton = new JButton("Search");
        JButton clearSearchButton = new JButton("Clear search");
        formPanel.add(searchButton);
        formPanel.add(clearSearchButton);
        searchButton.addActionListener(e -> searchVisitors());
        clearSearchButton.addActionListener(e -> {visitorSearchField.setText(""); loadVisitors();});

        visitorsTableModel = new DefaultTableModel(
                new Object[]{"ID", "First name", "Last name", "Email"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        visitorsTable = new JTable(visitorsTableModel);

        visitorsTable.getColumnModel().getColumn(0).setPreferredWidth(50);
        visitorsTable.getColumnModel().getColumn(1).setPreferredWidth(150);
        visitorsTable.getColumnModel().getColumn(2).setPreferredWidth(150);
        visitorsTable.getColumnModel().getColumn(3).setPreferredWidth(250);


        mainPanel.add(formPanel, BorderLayout.NORTH);
        mainPanel.add(new JScrollPane(visitorsTable), BorderLayout.CENTER);

        return mainPanel;
    }

    private void addVisitor(){
        try{
            String firstName = firstNameField.getText();
            String lastName = lastNameFielad.getText();
            String email = emailFielad.getText();

            if(firstName.isBlank() || lastName.isBlank() || email.isBlank()){
                JOptionPane.showMessageDialog(
                        this,
                        "First name, last name and email are required.",
                        "Input error",
                        JOptionPane.WARNING_MESSAGE);
                return;
            }

            Visitor visitor = new Visitor(firstName, lastName, email);
            libraryService.addVisitor(visitor);
            clearVisitorFields();
            loadVisitors();

            JOptionPane.showMessageDialog(
                    this,
                    "Visitor saved",
                    "Success",
                    JOptionPane.INFORMATION_MESSAGE);
        } catch (Exception e) {
            JOptionPane.showMessageDialog(
                    this,
                    "Error: " + e.getMessage(),
                    "Error",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    private void loadVisitors(){
        try {
            fillVisitorsTable(libraryService.getAllVisitors());
        }catch (Exception e){
            JOptionPane.showMessageDialog(
                    this,
                    "Error: " + e.getMessage(),
                    "Error",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    private void searchVisitors() {
        try {
            fillVisitorsTable(libraryService.searchVisitors(visitorSearchField.getText()));
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(
                    this,
                    "Error: " + ex.getMessage(),
                    "Error",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    private void fillVisitorsTable(List<Visitor> visitors) {
        visitorsTableModel.setRowCount(0);
        for (Visitor visitor : visitors) {
            visitorsTableModel.addRow(new Object[]{
                    visitor.getId(),
                    visitor.getFirstName(),
                    visitor.getLastName(),
                    visitor.getEmail()
            });
        }
    }

    private void clearVisitorFields(){
        firstNameField.setText("");
        lastNameFielad.setText("");
        emailFielad.setText("");
    }

    //========== Loan tab =============
    private JPanel createLoanPanel() {
        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        JPanel formPanel = new JPanel(new GridLayout(7, 2, 10, 10));

        setDateInputFilter(borrowDateField);

        formPanel.add(new JLabel("Book ID:"));
        formPanel.add(borrowBookIdField);
        formPanel.add(new JLabel("Visitor ID:"));
        formPanel.add(borrowVisitorIdField);
        formPanel.add(new JLabel("Borrow date (yyyy-mm-dd, optional):"));
        formPanel.add(borrowDateField);

        JButton borrowButton = new JButton("Borrow Book");
        formPanel.add(borrowButton);

        formPanel.add(new JLabel(""));
        formPanel.add(new JLabel("Loan ID to return:"));
        formPanel.add(returnLoanIdField);

        JButton returnButton = new JButton("Return Book");
        formPanel.add(returnButton);

        loanOutputArea.setEditable(false);
        mainPanel.add(formPanel, BorderLayout.NORTH);
        mainPanel.add(new JScrollPane(loanOutputArea), BorderLayout.CENTER);

        borrowButton.addActionListener(e -> borrowBook());
        returnButton.addActionListener(e -> returnBook());

        return mainPanel;
    }

    private void borrowBook() {
        try {
            Long bookId = Long.parseLong(borrowBookIdField.getText().trim());
            Long visitorId = Long.parseLong(borrowVisitorIdField.getText().trim());

            LocalDate borrowDate = null;
            if (!borrowDateField.getText().trim().isEmpty()) {
                borrowDate = LocalDate.parse(borrowDateField.getText().trim());
            }

            Loan loan = libraryService.borrowBook(bookId, visitorId, borrowDate);

            loanOutputArea.setText(
                    "Book borrowed successfully!\n\n" +
                            "Loan ID: " + loan.getId() + "\n" +
                            "Book: " + loan.getBook().getTitle() + "\n" +
                            "Visitor: " + loan.getVisitor().getFirstName() + " " + loan.getVisitor().getLastName() + "\n" +
                            "Borrow date: " + loan.getBorrowDate() + "\n" +
                            "Returned: " + loan.getReturned()
            );

            clearBorrowFields();

        } catch (NumberFormatException ex) {
            loanOutputArea.setText("Book ID and Visitor ID must be numbers.");
        } catch (Exception ex) {
            loanOutputArea.setText("Error: " + ex.getMessage());
        }
    }

    private void returnBook() {
        try {
            Long loanId = Long.parseLong(returnLoanIdField.getText().trim());

            Loan loan = libraryService.returnBook(loanId);

            loanOutputArea.setText(
                    "Book returned successfully!\n\n" +
                            "Loan ID: " + loan.getId() + "\n" +
                            "Book: " + loan.getBook().getTitle() + "\n" +
                            "Visitor: " + loan.getVisitor().getFirstName() + " " + loan.getVisitor().getLastName() + "\n" +
                            "Borrow date: " + loan.getBorrowDate() + "\n" +
                            "Return date: " + loan.getReturnDate() + "\n" +
                            "Returned: " + loan.getReturned()
            );

            returnLoanIdField.setText("");

        } catch (NumberFormatException ex) {
            loanOutputArea.setText("Loan ID must be a number.");
        } catch (Exception ex) {
            loanOutputArea.setText("Error: " + ex.getMessage());
        }
    }

    private void clearBorrowFields() {
        borrowBookIdField.setText("");
        borrowVisitorIdField.setText("");
        borrowDateField.setText("");
    }

    //========== History tab =============
    private JPanel createHistoryPanel() {
        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));

        JButton loadHistoryButton = new JButton("Load History");
        JButton loadActiveButton = new JButton("Load active loans");
        buttonPanel.add(loadHistoryButton);
        buttonPanel.add(loadActiveButton);
        loadHistoryButton.addActionListener(e -> loadHistory());
        loadActiveButton.addActionListener(e -> loadActiveLoans());
        mainPanel.add(buttonPanel, BorderLayout.NORTH);

        historyTableModel = new DefaultTableModel(
                new Object[]{
                        "Loan ID",
                        "Book ID",
                        "Book title",
                        "Visitor ID",
                        "Visitor",
                        "Email",
                        "Borrow date",
                        "Return date",
                        "Returned"
                }, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        historyTable = new JTable(historyTableModel);

        historyTable.getColumnModel().getColumn(0).setPreferredWidth(70);
        historyTable.getColumnModel().getColumn(1).setPreferredWidth(70);
        historyTable.getColumnModel().getColumn(2).setPreferredWidth(180);
        historyTable.getColumnModel().getColumn(3).setPreferredWidth(80);
        historyTable.getColumnModel().getColumn(4).setPreferredWidth(180);
        historyTable.getColumnModel().getColumn(5).setPreferredWidth(220);
        historyTable.getColumnModel().getColumn(6).setPreferredWidth(110);
        historyTable.getColumnModel().getColumn(7).setPreferredWidth(110);
        historyTable.getColumnModel().getColumn(8).setPreferredWidth(80);

        mainPanel.add(new JScrollPane(historyTable), BorderLayout.CENTER);

        return mainPanel;
    }

    private void loadHistory() {
        try {
            fillHistoryTable(libraryService.getHistory());
        } catch (Exception e) {
            JOptionPane.showMessageDialog(
                    this,
                    "Error: " + e.getMessage(),
                    "Error",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    private void loadActiveLoans() {
        try {
            fillHistoryTable(libraryService.getActiveLoans());
        } catch (Exception e) {
            JOptionPane.showMessageDialog(
                    this,
                    "Error: " + e.getMessage(),
                    "Error",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    private void fillHistoryTable(List<Loan> loans) {
        historyTableModel.setRowCount(0);
        for (Loan loan : loans) {
            historyTableModel.addRow(new Object[]{
                    loan.getId(),
                    loan.getBook().getId(),
                    loan.getBook().getTitle(),
                    loan.getVisitor().getId(),
                    loan.getVisitor().getFirstName() + " " + loan.getVisitor().getLastName(),
                    loan.getVisitor().getEmail(),
                    loan.getBorrowDate(),
                    loan.getReturnDate(),
                    loan.getReturned()
            });
        }
    }

    private void setDateInputFilter(JTextField field) {
        ((AbstractDocument) field.getDocument()).setDocumentFilter(new DocumentFilter() {

            @Override
            public void insertString(FilterBypass fb, int offset, String string, AttributeSet attr)
                    throws BadLocationException {

                if (string == null) {
                    return;
                }

                String currentText = fb.getDocument().getText(0, fb.getDocument().getLength());
                String newText = currentText.substring(0, offset) + string + currentText.substring(offset);

                if (newText.matches("[0-9-]*") && newText.length() <= 10) {
                    super.insertString(fb, offset, string, attr);
                }
            }

            @Override
            public void replace(FilterBypass fb, int offset, int length, String text, AttributeSet attrs)
                    throws BadLocationException {

                if (text == null) {
                    return;
                }

                String currentText = fb.getDocument().getText(0, fb.getDocument().getLength());
                String newText = currentText.substring(0, offset) + text + currentText.substring(offset + length);

                if (newText.matches("[0-9-]*") && newText.length() <= 10) {
                    super.replace(fb, offset, length, text, attrs);
                }
            }
        });
    }

    private void setYearInputFilter(JTextField field) {
        ((AbstractDocument) field.getDocument()).setDocumentFilter(new DocumentFilter() {

            @Override
            public void insertString(FilterBypass fb, int offset, String string, AttributeSet attr)
                    throws BadLocationException {

                if (string == null) {
                    return;
                }

                String currentText = fb.getDocument().getText(0, fb.getDocument().getLength());
                String newText = currentText.substring(0, offset) + string + currentText.substring(offset);

                if (newText.matches("[0-9]*") && newText.length() <= 10) {
                    super.insertString(fb, offset, string, attr);
                }
            }

            @Override
            public void replace(FilterBypass fb, int offset, int length, String text, AttributeSet attrs)
                    throws BadLocationException {

                if (text == null) {
                    return;
                }

                String currentText = fb.getDocument().getText(0, fb.getDocument().getLength());
                String newText = currentText.substring(0, offset) + text + currentText.substring(offset + length);

                if (newText.matches("[0-9]*") && newText.length() <= 4) {
                    super.replace(fb, offset, length, text, attrs);
                }
            }
        });
    }
}

