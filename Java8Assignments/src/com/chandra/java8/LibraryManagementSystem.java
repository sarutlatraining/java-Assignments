package com.chandra.java8;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.Period;
import java.time.Year;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.temporal.ChronoUnit;
import java.time.temporal.TemporalAdjusters;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Scanner;
import java.util.stream.Collectors;

class Book {

    private final String isbn;
    private final String title;
    private final String author;
    private final LocalDate publishedOn;
    private boolean available = true;

    Book(String isbn, String title, String author, LocalDate publishedOn) {
        this.isbn = isbn;
        this.title = title;
        this.author = author;
        this.publishedOn = publishedOn;
    }

    String getIsbn() {
        return isbn;
    }

    String getTitle() {
        return title;
    }

    String getAuthor() {
        return author;
    }

    LocalDate getPublishedOn() {
        return publishedOn;
    }

    boolean isAvailable() {
        return available;
    }

    void setAvailable(boolean available) {
        this.available = available;
    }

    int getAgeInYears() {
        return Period.between(publishedOn, LocalDate.now()).getYears();
    }
}

class Borrower {

    private final int id;
    private final String name;
    private final String email;
    private final LocalDate memberSince;

    Borrower(int id, String name, String email, LocalDate memberSince) {
        this.id = id;
        this.name = name;
        this.email = email;
        this.memberSince = memberSince;
    }

    int getId() {
        return id;
    }

    String getName() {
        return name;
    }

    String getEmail() {
        return email;
    }

    LocalDate getMemberSince() {
        return memberSince;
    }

    Period getMembershipPeriod() {
        return Period.between(memberSince, LocalDate.now());
    }
}

class Loan {

    static final int LOAN_DAYS = 14;
    static final int FINE_PER_DAY = 5;

    private final Book book;
    private final Borrower borrower;
    private final LocalDate issueDate;
    private final LocalDate dueDate;
    private LocalDate returnDate;

    Loan(Book book, Borrower borrower, LocalDate issueDate) {
        this.book = book;
        this.borrower = borrower;
        this.issueDate = issueDate;
        this.dueDate = calculateDueDate(issueDate);
    }

    static LocalDate calculateDueDate(LocalDate issueDate) {
        LocalDate due = issueDate.plusDays(LOAN_DAYS);
        if (due.getDayOfWeek() == DayOfWeek.SUNDAY) {
            due = due.with(TemporalAdjusters.next(DayOfWeek.MONDAY));
        }
        return due;
    }

    Book getBook() {
        return book;
    }

    Borrower getBorrower() {
        return borrower;
    }

    LocalDate getIssueDate() {
        return issueDate;
    }

    LocalDate getDueDate() {
        return dueDate;
    }

    LocalDate getReturnDate() {
        return returnDate;
    }

    boolean isReturned() {
        return returnDate != null;
    }

    void markReturned(LocalDate date) {
        this.returnDate = date;
    }

    long daysOverdue(LocalDate onDate) {
        LocalDate checkDate = isReturned() ? returnDate : onDate;
        return Math.max(0, ChronoUnit.DAYS.between(dueDate, checkDate));
    }

    long daysUntilDue(LocalDate onDate) {
        return ChronoUnit.DAYS.between(onDate, dueDate);
    }

    long fine(LocalDate onDate) {
        return daysOverdue(onDate) * FINE_PER_DAY;
    }
}

class Library {

    private final Map<String, Book> books = new LinkedHashMap<>();
    private final Map<Integer, Borrower> borrowers = new LinkedHashMap<>();
    private final List<Loan> loans = new ArrayList<>();

    void addBook(Book book) {
        books.put(book.getIsbn(), book);
    }

    void addBorrower(Borrower borrower) {
        borrowers.put(borrower.getId(), borrower);
    }

    List<Book> getBooks() {
        return new ArrayList<>(books.values());
    }

    List<Borrower> getBorrowers() {
        return new ArrayList<>(borrowers.values());
    }

    Optional<Book> findBook(String isbn) {
        return Optional.ofNullable(books.get(isbn));
    }

    Optional<Borrower> findBorrower(int id) {
        return Optional.ofNullable(borrowers.get(id));
    }

    Loan issue(String isbn, int borrowerId, LocalDate issueDate) {
        Book book = findBook(isbn).orElseThrow(() -> new IllegalArgumentException("No book with ISBN " + isbn));
        Borrower borrower = findBorrower(borrowerId)
                .orElseThrow(() -> new IllegalArgumentException("No borrower with ID " + borrowerId));
        if (!book.isAvailable()) {
            throw new IllegalStateException("\"" + book.getTitle() + "\" is already issued.");
        }
        if (issueDate.isAfter(LocalDate.now())) {
            throw new IllegalArgumentException("Issue date cannot be in the future.");
        }
        Loan loan = new Loan(book, borrower, issueDate);
        book.setAvailable(false);
        loans.add(loan);
        return loan;
    }

    Loan returnBook(String isbn, LocalDate returnDate) {
        Loan loan = activeLoans().stream()
                .filter(l -> l.getBook().getIsbn().equals(isbn))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Book " + isbn + " is not issued."));
        if (returnDate.isBefore(loan.getIssueDate())) {
            throw new IllegalArgumentException("Return date cannot be before the issue date "
                    + loan.getIssueDate() + ".");
        }
        loan.markReturned(returnDate);
        loan.getBook().setAvailable(true);
        return loan;
    }

    List<Loan> activeLoans() {
        return loans.stream().filter(l -> !l.isReturned()).collect(Collectors.toList());
    }

    List<Loan> returnedLoans() {
        return loans.stream().filter(Loan::isReturned).collect(Collectors.toList());
    }

    List<Loan> overdueLoans(LocalDate today) {
        return activeLoans().stream()
                .filter(l -> l.getDueDate().isBefore(today))
                .sorted(Comparator.comparing(Loan::getDueDate))
                .collect(Collectors.toList());
    }

    List<Loan> dueWithin(LocalDate today, int days) {
        LocalDate limit = today.plusDays(days);
        return activeLoans().stream()
                .filter(l -> !l.getDueDate().isBefore(today) && !l.getDueDate().isAfter(limit))
                .sorted(Comparator.comparing(Loan::getDueDate))
                .collect(Collectors.toList());
    }
}

public class LibraryManagementSystem {

    private static final DateTimeFormatter INPUT = DateTimeFormatter.ofPattern("dd-MM-yyyy");
    private static final DateTimeFormatter SHOW = DateTimeFormatter.ofPattern("dd MMM yyyy (EEE)");

    private static final Scanner SC = new Scanner(System.in);
    private static final Library LIBRARY = new Library();

    public static void main(String[] args) {
        loadSampleData();
        System.out.println("==============================================");
        System.out.println("   LIBRARY MANAGEMENT SYSTEM - Java 8 Date API");
        System.out.println("   Developed by Chandra Vudutha");
        System.out.println("==============================================");
        System.out.println("Today is " + LocalDate.now().format(SHOW));

        int choice;
        do {
            printMenu();
            choice = readInt("Enter your choice: ");
            try {
                switch (choice) {
                    case 1:
                        showBooks();
                        break;
                    case 2:
                        showBorrowers();
                        break;
                    case 3:
                        issueBook();
                        break;
                    case 4:
                        returnBook();
                        break;
                    case 5:
                        showActiveLoans();
                        break;
                    case 6:
                        showOverdue();
                        break;
                    case 7:
                        showDueSoon();
                        break;
                    case 8:
                        showHistory();
                        break;
                    case 9:
                        dateApiDemo();
                        break;
                    case 0:
                        System.out.println("Thank you for using the Library Management System.");
                        break;
                    default:
                        System.out.println("Invalid choice. Please enter 0 to 9.");
                }
            } catch (IllegalArgumentException | IllegalStateException e) {
                System.out.println("Error: " + e.getMessage());
            }
        } while (choice != 0);
    }

    private static void printMenu() {
        System.out.println();
        System.out.println("---------------- MENU ----------------");
        System.out.println("1. Show all books");
        System.out.println("2. Show all borrowers");
        System.out.println("3. Issue a book");
        System.out.println("4. Return a book (fine calculated)");
        System.out.println("5. Books currently issued (with due dates)");
        System.out.println("6. Overdue books and fines");
        System.out.println("7. Books due in the next 3 days");
        System.out.println("8. Return history");
        System.out.println("9. Date API demo");
        System.out.println("0. Exit");
    }

    private static void loadSampleData() {
        LocalDate today = LocalDate.now();
        LIBRARY.addBook(new Book("B101", "Head First Java", "Kathy Sierra", LocalDate.of(2005, 2, 9)));
        LIBRARY.addBook(new Book("B102", "Effective Java", "Joshua Bloch", LocalDate.of(2018, 1, 6)));
        LIBRARY.addBook(new Book("B103", "Java 8 in Action", "Raoul-Gabriel Urma", LocalDate.of(2014, 8, 28)));
        LIBRARY.addBook(new Book("B104", "Clean Code", "Robert C. Martin", LocalDate.of(2008, 8, 1)));
        LIBRARY.addBook(new Book("B105", "Spring in Action", "Craig Walls", LocalDate.of(2022, 3, 1)));
        LIBRARY.addBook(new Book("B106", "Database System Concepts", "Abraham Silberschatz", LocalDate.of(2019, 2, 19)));

        LIBRARY.addBorrower(new Borrower(1, "Chandra Vudutha", "chandra@gmail.com", today.minusYears(2).minusMonths(3)));
        LIBRARY.addBorrower(new Borrower(2, "Ravi Kumar", "ravi@gmail.com", today.minusMonths(8)));
        LIBRARY.addBorrower(new Borrower(3, "Priya Sharma", "priya@gmail.com", today.minusDays(40)));

        LIBRARY.issue("B101", 1, today.minusDays(20));
        LIBRARY.issue("B102", 2, today.minusDays(12));
        LIBRARY.issue("B103", 3, today.minusDays(3));
        LIBRARY.issue("B104", 1, today.minusDays(30));
        LIBRARY.returnBook("B104", today.minusDays(10));
    }

    private static void showBooks() {
        System.out.println();
        System.out.printf("%-6s %-26s %-22s %-12s %-6s %s%n", "ISBN", "Title", "Author", "Published", "Age", "Status");
        for (Book b : LIBRARY.getBooks()) {
            System.out.printf("%-6s %-26s %-22s %-12s %-6s %s%n", b.getIsbn(), b.getTitle(), b.getAuthor(),
                    b.getPublishedOn().format(INPUT), b.getAgeInYears() + "y",
                    b.isAvailable() ? "Available" : "Issued");
        }
    }

    private static void showBorrowers() {
        System.out.println();
        System.out.printf("%-4s %-18s %-20s %-12s %s%n", "ID", "Name", "Email", "Member since", "Membership");
        for (Borrower b : LIBRARY.getBorrowers()) {
            Period p = b.getMembershipPeriod();
            System.out.printf("%-4d %-18s %-20s %-12s %d years %d months %d days%n", b.getId(), b.getName(),
                    b.getEmail(), b.getMemberSince().format(INPUT), p.getYears(), p.getMonths(), p.getDays());
        }
    }

    private static void issueBook() {
        String isbn = readText("Enter book ISBN (e.g. B105): ").toUpperCase();
        int borrowerId = readInt("Enter borrower ID: ");
        LocalDate issueDate = readDate("Issue date dd-MM-yyyy (Enter = today): ");
        Loan loan = LIBRARY.issue(isbn, borrowerId, issueDate);
        System.out.println("Issued \"" + loan.getBook().getTitle() + "\" to " + loan.getBorrower().getName());
        System.out.println("Issue date : " + loan.getIssueDate().format(SHOW));
        System.out.println("Due date   : " + loan.getDueDate().format(SHOW) + "  (" + Loan.LOAN_DAYS
                + " days; moved to Monday if it falls on a Sunday)");
    }

    private static void returnBook() {
        String isbn = readText("Enter book ISBN to return: ").toUpperCase();
        LocalDate returnDate = readDate("Return date dd-MM-yyyy (Enter = today): ");
        Loan loan = LIBRARY.returnBook(isbn, returnDate);
        System.out.println("Returned \"" + loan.getBook().getTitle() + "\" by " + loan.getBorrower().getName());
        System.out.println("Kept for   : " + ChronoUnit.DAYS.between(loan.getIssueDate(), returnDate) + " days");
        long late = loan.daysOverdue(returnDate);
        if (late > 0) {
            System.out.println("Late by    : " + late + " days");
            System.out.println("Fine       : Rs. " + loan.fine(returnDate) + " (Rs. " + Loan.FINE_PER_DAY + " per day)");
        } else {
            System.out.println("Returned on time. No fine.");
        }
    }

    private static void showActiveLoans() {
        LocalDate today = LocalDate.now();
        List<Loan> active = LIBRARY.activeLoans();
        if (active.isEmpty()) {
            System.out.println("No books are issued right now.");
            return;
        }
        System.out.println();
        System.out.printf("%-6s %-26s %-18s %-12s %-12s %s%n", "ISBN", "Title", "Borrower", "Issued", "Due", "Status");
        for (Loan l : active) {
            long left = l.daysUntilDue(today);
            String status = left < 0 ? "OVERDUE by " + (-left) + " days"
                    : left == 0 ? "Due TODAY" : left + " days left";
            System.out.printf("%-6s %-26s %-18s %-12s %-12s %s%n", l.getBook().getIsbn(), l.getBook().getTitle(),
                    l.getBorrower().getName(), l.getIssueDate().format(INPUT), l.getDueDate().format(INPUT), status);
        }
    }

    private static void showOverdue() {
        LocalDate today = LocalDate.now();
        List<Loan> overdue = LIBRARY.overdueLoans(today);
        if (overdue.isEmpty()) {
            System.out.println("No overdue books.");
            return;
        }
        System.out.println();
        System.out.println("OVERDUE BOOKS as of " + today.format(SHOW));
        long totalFine = 0;
        for (Loan l : overdue) {
            long fine = l.fine(today);
            totalFine += fine;
            System.out.printf("%-26s %-18s due %s  late %d days  fine Rs. %d%n", l.getBook().getTitle(),
                    l.getBorrower().getName(), l.getDueDate().format(INPUT), l.daysOverdue(today), fine);
        }
        System.out.println("Total pending fine: Rs. " + totalFine);
    }

    private static void showDueSoon() {
        LocalDate today = LocalDate.now();
        List<Loan> soon = LIBRARY.dueWithin(today, 3);
        if (soon.isEmpty()) {
            System.out.println("No books are due in the next 3 days.");
            return;
        }
        System.out.println();
        for (Loan l : soon) {
            System.out.println("Reminder for " + l.getBorrower().getName() + " <" + l.getBorrower().getEmail() + ">: \""
                    + l.getBook().getTitle() + "\" is due on " + l.getDueDate().format(SHOW)
                    + " (" + l.daysUntilDue(today) + " days left)");
        }
    }

    private static void showHistory() {
        List<Loan> returned = LIBRARY.returnedLoans();
        if (returned.isEmpty()) {
            System.out.println("No books have been returned yet.");
            return;
        }
        System.out.println();
        for (Loan l : returned) {
            System.out.printf("%-26s %-18s issued %s  due %s  returned %s  fine Rs. %d%n", l.getBook().getTitle(),
                    l.getBorrower().getName(), l.getIssueDate().format(INPUT), l.getDueDate().format(INPUT),
                    l.getReturnDate().format(INPUT), l.fine(l.getReturnDate()));
        }
    }

    private static void dateApiDemo() {
        LocalDate today = LocalDate.now();
        LocalDateTime now = LocalDateTime.now();
        System.out.println();
        System.out.println("LocalDate.now()                 : " + today);
        System.out.println("LocalDateTime.now()             : " + now.format(DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm:ss")));
        System.out.println("LocalDate.of(2014, 3, 18)       : " + LocalDate.of(2014, 3, 18) + " (Java 8 release date)");
        System.out.println("today.plusDays(14)              : " + today.plusDays(14));
        System.out.println("today.minusMonths(1)            : " + today.minusMonths(1));
        System.out.println("today.getDayOfWeek()            : " + today.getDayOfWeek());
        System.out.println("today.isLeapYear()              : " + today.isLeapYear());
        System.out.println("Year.now().length()             : " + Year.now().length() + " days");
        System.out.println("lastDayOfMonth (TemporalAdjusters): " + today.with(TemporalAdjusters.lastDayOfMonth()));
        System.out.println("next Monday (TemporalAdjusters) : " + today.with(TemporalAdjusters.next(DayOfWeek.MONDAY)));
        LocalDate java8 = LocalDate.of(2014, 3, 18);
        Period p = Period.between(java8, today);
        System.out.println("Period since Java 8 release     : " + p.getYears() + " years, " + p.getMonths()
                + " months, " + p.getDays() + " days");
        System.out.println("ChronoUnit.DAYS.between         : " + ChronoUnit.DAYS.between(java8, today) + " days");
        System.out.println("isBefore / isAfter / isEqual    : " + java8.isBefore(today) + " / "
                + java8.isAfter(today) + " / " + today.isEqual(LocalDate.now()));
        System.out.println("LocalDate.parse(\"25-12-2026\")   : " + LocalDate.parse("25-12-2026", INPUT).format(SHOW));
    }

    private static int readInt(String prompt) {
        while (true) {
            System.out.print(prompt);
            String line = SC.nextLine().trim();
            try {
                return Integer.parseInt(line);
            } catch (NumberFormatException e) {
                System.out.println("Please enter a whole number.");
            }
        }
    }

    private static String readText(String prompt) {
        while (true) {
            System.out.print(prompt);
            String line = SC.nextLine().trim();
            if (!line.isEmpty()) {
                return line;
            }
            System.out.println("This field cannot be empty.");
        }
    }

    private static LocalDate readDate(String prompt) {
        while (true) {
            System.out.print(prompt);
            String line = SC.nextLine().trim();
            if (line.isEmpty()) {
                return LocalDate.now();
            }
            try {
                return LocalDate.parse(line, INPUT);
            } catch (DateTimeParseException e) {
                System.out.println("Invalid date. Use the format dd-MM-yyyy, for example 05-11-2026.");
            }
        }
    }
}
