package com.chandra.bank;

import java.io.BufferedWriter;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.FileWriter;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.PrintWriter;
import java.io.Serializable;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.Comparator;
import java.util.Enumeration;
import java.util.HashMap;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.ListIterator;
import java.util.Map;
import java.util.PriorityQueue;
import java.util.Queue;
import java.util.Scanner;
import java.util.TreeMap;
import java.util.Vector;
import java.util.stream.Collectors;

class BankException extends Exception {

    private static final long serialVersionUID = 1L;

    BankException(String message) {
        super(message);
    }
}

class AccountNotFoundException extends BankException {

    private static final long serialVersionUID = 1L;

    AccountNotFoundException(int accountNo) {
        super("Account " + accountNo + " does not exist.");
    }
}

class InsufficientBalanceException extends BankException {

    private static final long serialVersionUID = 1L;

    InsufficientBalanceException(String message) {
        super(message);
    }
}

class InactiveAccountException extends BankException {

    private static final long serialVersionUID = 1L;

    InactiveAccountException(int accountNo) {
        super("Account " + accountNo + " is inactive. Please activate it first.");
    }
}

class InvalidAmountException extends BankException {

    private static final long serialVersionUID = 1L;

    InvalidAmountException(String message) {
        super(message);
    }
}

enum AccountType {
    SAVINGS, CURRENT
}

enum TransactionType {
    OPENING, DEPOSIT, WITHDRAW, TRANSFER_IN, TRANSFER_OUT, INTEREST
}

class Transaction implements Serializable {

    private static final long serialVersionUID = 1L;
    static final DateTimeFormatter FORMAT = DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm:ss");

    private final TransactionType type;
    private final double amount;
    private final double balanceAfter;
    private final String remarks;
    private final LocalDateTime time;

    Transaction(TransactionType type, double amount, double balanceAfter, String remarks) {
        this.type = type;
        this.amount = amount;
        this.balanceAfter = balanceAfter;
        this.remarks = remarks;
        this.time = LocalDateTime.now();
    }

    TransactionType getType() {
        return type;
    }

    double getAmount() {
        return amount;
    }

    @Override
    public String toString() {
        return String.format("%s  %-12s %12.2f  balance %12.2f  %s", time.format(FORMAT), type, amount, balanceAfter, remarks);
    }
}

interface Bankable {

    void deposit(double amount, String remarks) throws BankException;

    void withdraw(double amount, String remarks) throws BankException;

    double getBalance();

    default boolean canWithdraw(double amount) {
        return getBalance() - amount >= minimumBalance();
    }

    double minimumBalance();
}

abstract class Account implements Bankable, Serializable, Comparable<Account> {

    private static final long serialVersionUID = 1L;

    private final int accountNo;
    private final String holderName;
    private final String mobile;
    private double balance;
    private boolean active = true;
    private final ArrayList<Transaction> transactions = new ArrayList<>();

    Account(int accountNo, String holderName, String mobile, double openingBalance) {
        this.accountNo = accountNo;
        this.holderName = holderName;
        this.mobile = mobile;
        this.balance = openingBalance;
        transactions.add(new Transaction(TransactionType.OPENING, openingBalance, balance, "Account opened"));
    }

    abstract AccountType getType();

    abstract double interestRate();

    @Override
    public synchronized void deposit(double amount, String remarks) throws BankException {
        checkActive();
        checkAmount(amount);
        balance += amount;
        transactions.add(new Transaction(TransactionType.DEPOSIT, amount, balance, remarks));
    }

    @Override
    public synchronized void withdraw(double amount, String remarks) throws BankException {
        checkActive();
        checkAmount(amount);
        if (!canWithdraw(amount)) {
            throw new InsufficientBalanceException(String.format(
                    "Insufficient balance in %d. Balance %.2f, minimum balance %.2f, requested %.2f.",
                    accountNo, balance, minimumBalance(), amount));
        }
        balance -= amount;
        transactions.add(new Transaction(TransactionType.WITHDRAW, amount, balance, remarks));
    }

    synchronized void transferOut(double amount, int toAccount) throws BankException {
        checkActive();
        checkAmount(amount);
        if (!canWithdraw(amount)) {
            throw new InsufficientBalanceException(String.format(
                    "Insufficient balance in %d for transfer of %.2f.", accountNo, amount));
        }
        balance -= amount;
        transactions.add(new Transaction(TransactionType.TRANSFER_OUT, amount, balance, "To " + toAccount));
    }

    synchronized void transferIn(double amount, int fromAccount) throws BankException {
        checkActive();
        balance += amount;
        transactions.add(new Transaction(TransactionType.TRANSFER_IN, amount, balance, "From " + fromAccount));
    }

    synchronized double addInterest() {
        double interest = Math.round(balance * interestRate() / 12) / 100.0;
        if (interest > 0 && active) {
            balance += interest;
            transactions.add(new Transaction(TransactionType.INTEREST, interest, balance,
                    "Monthly interest @ " + interestRate() + "% p.a."));
            return interest;
        }
        return 0;
    }

    private void checkActive() throws InactiveAccountException {
        if (!active) {
            throw new InactiveAccountException(accountNo);
        }
    }

    private static void checkAmount(double amount) throws InvalidAmountException {
        if (amount <= 0) {
            throw new InvalidAmountException("Amount must be greater than zero.");
        }
        if (amount > 1_000_000) {
            throw new InvalidAmountException("Amount cannot be more than 10,00,000 in one transaction.");
        }
    }

    int getAccountNo() {
        return accountNo;
    }

    String getHolderName() {
        return holderName;
    }

    String getMobile() {
        return mobile;
    }

    @Override
    public synchronized double getBalance() {
        return balance;
    }

    boolean isActive() {
        return active;
    }

    void setActive(boolean active) {
        this.active = active;
    }

    synchronized List<Transaction> getTransactions() {
        return new ArrayList<>(transactions);
    }

    @Override
    public int compareTo(Account other) {
        return Integer.compare(accountNo, other.accountNo);
    }

    @Override
    public boolean equals(Object obj) {
        return obj instanceof Account && ((Account) obj).accountNo == accountNo;
    }

    @Override
    public int hashCode() {
        return accountNo;
    }

    @Override
    public String toString() {
        return String.format("%-6d %-8s %-18s %-11s %14.2f  %s", accountNo, getType(), holderName, mobile,
                getBalance(), active ? "Active" : "INACTIVE");
    }
}

class SavingsAccount extends Account {

    private static final long serialVersionUID = 1L;

    SavingsAccount(int accountNo, String holderName, String mobile, double openingBalance) {
        super(accountNo, holderName, mobile, openingBalance);
    }

    @Override
    AccountType getType() {
        return AccountType.SAVINGS;
    }

    @Override
    public double minimumBalance() {
        return 1000;
    }

    @Override
    double interestRate() {
        return 4.0;
    }
}

class CurrentAccount extends Account {

    private static final long serialVersionUID = 1L;
    private static final double OVERDRAFT_LIMIT = 10000;

    CurrentAccount(int accountNo, String holderName, String mobile, double openingBalance) {
        super(accountNo, holderName, mobile, openingBalance);
    }

    @Override
    AccountType getType() {
        return AccountType.CURRENT;
    }

    @Override
    public double minimumBalance() {
        return -OVERDRAFT_LIMIT;
    }

    @Override
    double interestRate() {
        return 0;
    }
}

class Bank {

    static final String DATA_FOLDER = "bank_data";
    static final File DATA_FILE = new File(DATA_FOLDER, "accounts.dat");

    private final String name;
    private final Map<Integer, Account> accounts = new HashMap<>();
    private int nextAccountNo = 1001;

    Bank(String name) {
        this.name = name;
    }

    String getName() {
        return name;
    }

    synchronized Account openAccount(AccountType type, String holder, String mobile, double opening) throws BankException {
        double minimum = type == AccountType.SAVINGS ? 1000 : 0;
        if (opening < minimum) {
            throw new InvalidAmountException("Opening balance for a " + type + " account must be at least " + (int) minimum + ".");
        }
        int number = nextAccountNo++;
        Account account = type == AccountType.SAVINGS
                ? new SavingsAccount(number, holder, mobile, opening)
                : new CurrentAccount(number, holder, mobile, opening);
        accounts.put(number, account);
        return account;
    }

    synchronized Account find(int accountNo) throws AccountNotFoundException {
        Account account = accounts.get(accountNo);
        if (account == null) {
            throw new AccountNotFoundException(accountNo);
        }
        return account;
    }

    void transfer(int fromNo, int toNo, double amount) throws BankException {
        if (fromNo == toNo) {
            throw new BankException("Cannot transfer to the same account.");
        }
        Account from = find(fromNo);
        Account to = find(toNo);
        if (!to.isActive()) {
            throw new InactiveAccountException(toNo);
        }
        Account first = fromNo < toNo ? from : to;
        Account second = fromNo < toNo ? to : from;
        synchronized (first) {
            synchronized (second) {
                from.transferOut(amount, toNo);
                to.transferIn(amount, fromNo);
            }
        }
    }

    synchronized List<Account> getAllAccounts() {
        List<Account> list = new ArrayList<>(accounts.values());
        Collections.sort(list);
        return list;
    }

    synchronized int size() {
        return accounts.size();
    }

    synchronized void save() throws IOException {
        File folder = new File(DATA_FOLDER);
        if (!folder.exists() && !folder.mkdirs()) {
            throw new IOException("Cannot create folder " + folder.getAbsolutePath());
        }
        try (ObjectOutputStream out = new ObjectOutputStream(new FileOutputStream(DATA_FILE))) {
            out.writeObject(new ArrayList<>(accounts.values()));
            out.writeInt(nextAccountNo);
        }
    }

    @SuppressWarnings("unchecked")
    synchronized boolean load() throws IOException, ClassNotFoundException {
        if (!DATA_FILE.exists()) {
            return false;
        }
        try (ObjectInputStream in = new ObjectInputStream(new FileInputStream(DATA_FILE))) {
            List<Account> saved = (List<Account>) in.readObject();
            accounts.clear();
            for (Account a : saved) {
                accounts.put(a.getAccountNo(), a);
            }
            nextAccountNo = in.readInt();
        }
        return true;
    }
}

class BranchCustomer {

    private static int tokenCounter = 0;

    private final int token;
    private final String name;
    private final boolean seniorCitizen;
    private final TransactionType work;
    private final int accountNo;
    private final double amount;

    BranchCustomer(String name, boolean seniorCitizen, TransactionType work, int accountNo, double amount) {
        this.token = ++tokenCounter;
        this.name = name;
        this.seniorCitizen = seniorCitizen;
        this.work = work;
        this.accountNo = accountNo;
        this.amount = amount;
    }

    int getToken() {
        return token;
    }

    String getName() {
        return name;
    }

    boolean isSeniorCitizen() {
        return seniorCitizen;
    }

    TransactionType getWork() {
        return work;
    }

    int getAccountNo() {
        return accountNo;
    }

    double getAmount() {
        return amount;
    }

    @Override
    public String toString() {
        return "Token " + token + " " + name + (seniorCitizen ? " (senior)" : "");
    }
}

class BranchQueue {

    private final Queue<BranchCustomer> queue = new PriorityQueue<>(
            Comparator.comparing(BranchCustomer::isSeniorCitizen).reversed()
                    .thenComparingInt(BranchCustomer::getToken));
    private boolean closed;

    synchronized void arrive(BranchCustomer customer) {
        queue.offer(customer);
        System.out.println("  [Door]    " + customer + " joined the queue. Waiting: " + queue.size());
        notifyAll();
    }

    synchronized BranchCustomer next() throws InterruptedException {
        while (queue.isEmpty() && !closed) {
            wait();
        }
        return queue.poll();
    }

    synchronized void close() {
        closed = true;
        notifyAll();
    }
}

class CustomerArrivals extends Thread {

    private final BranchQueue queue;
    private final List<BranchCustomer> customers;

    CustomerArrivals(BranchQueue queue, List<BranchCustomer> customers) {
        super("Branch-Door");
        this.queue = queue;
        this.customers = customers;
    }

    @Override
    public void run() {
        try {
            for (BranchCustomer c : customers) {
                queue.arrive(c);
                Thread.sleep(80);
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        } finally {
            queue.close();
        }
    }
}

class Teller implements Runnable {

    private final Bank bank;
    private final BranchQueue queue;
    private int served;

    Teller(Bank bank, BranchQueue queue) {
        this.bank = bank;
        this.queue = queue;
    }

    int getServed() {
        return served;
    }

    @Override
    public void run() {
        String me = Thread.currentThread().getName();
        try {
            BranchCustomer c;
            while ((c = queue.next()) != null) {
                Thread.sleep(500);
                String result;
                try {
                    Account account = bank.find(c.getAccountNo());
                    if (c.getWork() == TransactionType.DEPOSIT) {
                        account.deposit(c.getAmount(), "Branch deposit by " + me);
                    } else {
                        account.withdraw(c.getAmount(), "Branch withdrawal by " + me);
                    }
                    result = String.format("%s %.2f on %d done. New balance %.2f", c.getWork(), c.getAmount(),
                            c.getAccountNo(), account.getBalance());
                } catch (BankException e) {
                    result = "FAILED - " + e.getMessage();
                }
                served++;
                System.out.println("  [" + me + "] served " + c + ": " + result);
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}

class AtmWithdrawal extends Thread {

    private final Account account;
    private final double amount;
    private volatile boolean success;

    AtmWithdrawal(String name, Account account, double amount) {
        super(name);
        this.account = account;
        this.amount = amount;
    }

    boolean isSuccess() {
        return success;
    }

    @Override
    public void run() {
        try {
            account.withdraw(amount, "ATM withdrawal at " + getName());
            success = true;
            System.out.printf("  [%s] withdrew %.2f%n", getName(), amount);
        } catch (BankException e) {
            System.out.printf("  [%s] declined: %s%n", getName(), e.getMessage());
        }
    }
}

class InterestWorker extends Thread {

    private final Account account;
    private double interest;

    InterestWorker(Account account) {
        super("Interest-" + account.getAccountNo());
        this.account = account;
    }

    double getInterest() {
        return interest;
    }

    @Override
    public void run() {
        interest = account.addInterest();
    }
}

class AutoSaveThread extends Thread {

    private final Bank bank;

    AutoSaveThread(Bank bank) {
        super("Auto-Save");
        this.bank = bank;
        setDaemon(true);
        setPriority(Thread.MIN_PRIORITY);
    }

    @Override
    public void run() {
        while (true) {
            try {
                Thread.sleep(60_000);
                bank.save();
            } catch (InterruptedException e) {
                return;
            } catch (IOException e) {
                System.err.println("Auto-save failed: " + e.getMessage());
            }
        }
    }
}

public class BankManagementSystem {

    private static final Scanner SC = new Scanner(System.in);
    private static final Bank BANK = new Bank("Chandra Bank");

    public static void main(String[] args) {
        System.out.println("=====================================================");
        System.out.println("   " + BANK.getName().toUpperCase() + " - BANK MANAGEMENT SYSTEM");
        System.out.println("   Threads + Collections | Developed by Chandra Vudutha");
        System.out.println("=====================================================");
        loadData();
        new AutoSaveThread(BANK).start();

        int choice;
        do {
            printMenu();
            choice = readInt("Enter your choice: ");
            try {
                switch (choice) {
                    case 1:
                        openAccount();
                        break;
                    case 2:
                        deposit();
                        break;
                    case 3:
                        withdraw();
                        break;
                    case 4:
                        transfer();
                        break;
                    case 5:
                        accountDetails();
                        break;
                    case 6:
                        miniStatement();
                        break;
                    case 7:
                        listAccounts();
                        break;
                    case 8:
                        toggleActive();
                        break;
                    case 9:
                        branchQueueSimulation();
                        break;
                    case 10:
                        atmConcurrencyTest();
                        break;
                    case 11:
                        addMonthlyInterest();
                        break;
                    case 12:
                        exportStatement();
                        break;
                    case 13:
                        bankReport();
                        break;
                    case 0:
                        saveData();
                        System.out.println("Thank you for banking with " + BANK.getName() + ".");
                        break;
                    default:
                        System.out.println("Invalid choice. Please enter 0 to 13.");
                }
            } catch (BankException e) {
                System.out.println("Error: " + e.getMessage());
            }
        } while (choice != 0);
    }

    private static void printMenu() {
        System.out.println();
        System.out.println("------------------- MENU -------------------");
        System.out.println(" 1. Open new account");
        System.out.println(" 2. Deposit");
        System.out.println(" 3. Withdraw");
        System.out.println(" 4. Transfer money");
        System.out.println(" 5. Account details / balance");
        System.out.println(" 6. Mini statement");
        System.out.println(" 7. List all accounts (sorted)");
        System.out.println(" 8. Activate / deactivate account");
        System.out.println(" 9. Branch queue simulation (teller threads)");
        System.out.println("10. ATM concurrency test (synchronized)");
        System.out.println("11. Add monthly interest (one thread per account)");
        System.out.println("12. Export statement to file");
        System.out.println("13. Bank report (collections)");
        System.out.println(" 0. Save and exit");
    }

    private static void loadData() {
        try {
            if (BANK.load()) {
                System.out.println("Loaded " + BANK.size() + " accounts from " + Bank.DATA_FILE.getPath());
                return;
            }
        } catch (IOException | ClassNotFoundException e) {
            System.out.println("Could not read saved data (" + e.getMessage() + "). Starting with sample accounts.");
        }
        try {
            BANK.openAccount(AccountType.SAVINGS, "Chandra Vudutha", "9876543210", 50000);
            BANK.openAccount(AccountType.SAVINGS, "Ravi Kumar", "9123456780", 25000);
            BANK.openAccount(AccountType.CURRENT, "Priya Traders", "8899776655", 120000);
            BANK.openAccount(AccountType.SAVINGS, "Sneha Rao", "9988776655", 8000);
            System.out.println("Created 4 sample accounts (1001 - 1004).");
        } catch (BankException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    private static void saveData() {
        try {
            BANK.save();
            System.out.println("Saved " + BANK.size() + " accounts to " + Bank.DATA_FILE.getPath());
        } catch (IOException e) {
            System.out.println("Error saving data: " + e.getMessage());
        }
    }

    private static void openAccount() throws BankException {
        System.out.println("Account type: 1. Savings (min balance 1000, 4% interest)  2. Current (overdraft up to 10000)");
        int t = readInt("Choose type: ");
        if (t != 1 && t != 2) {
            throw new BankException("Invalid account type.");
        }
        String name = readText("Account holder name: ");
        if (!name.matches("[A-Za-z. ]{2,40}")) {
            throw new BankException("Name can contain only letters, spaces and dots (2 to 40 characters).");
        }
        String mobile = readText("Mobile number: ");
        if (!mobile.matches("[6-9][0-9]{9}")) {
            throw new BankException("Mobile number must be 10 digits starting with 6, 7, 8 or 9.");
        }
        double opening = readDouble("Opening balance: ");
        Account account = BANK.openAccount(t == 1 ? AccountType.SAVINGS : AccountType.CURRENT, name, mobile, opening);
        System.out.println("Account opened successfully. Account number: " + account.getAccountNo());
    }

    private static void deposit() throws BankException {
        Account account = BANK.find(readInt("Account number: "));
        double amount = readDouble("Amount to deposit: ");
        account.deposit(amount, "Cash deposit");
        System.out.printf("Deposited %.2f. New balance: %.2f%n", amount, account.getBalance());
    }

    private static void withdraw() throws BankException {
        Account account = BANK.find(readInt("Account number: "));
        double amount = readDouble("Amount to withdraw: ");
        account.withdraw(amount, "Cash withdrawal");
        System.out.printf("Withdrew %.2f. New balance: %.2f%n", amount, account.getBalance());
    }

    private static void transfer() throws BankException {
        int from = readInt("From account: ");
        int to = readInt("To account: ");
        double amount = readDouble("Amount to transfer: ");
        BANK.transfer(from, to, amount);
        System.out.printf("Transferred %.2f from %d to %d.%n", amount, from, to);
        System.out.printf("Balances now: %d = %.2f, %d = %.2f%n", from, BANK.find(from).getBalance(), to,
                BANK.find(to).getBalance());
    }

    private static void accountDetails() throws BankException {
        Account a = BANK.find(readInt("Account number: "));
        System.out.println();
        System.out.println("Account number : " + a.getAccountNo());
        System.out.println("Holder name    : " + a.getHolderName());
        System.out.println("Mobile         : " + a.getMobile());
        System.out.println("Type           : " + a.getType() + " (" + a.getClass().getSimpleName() + ")");
        System.out.printf("Balance        : %.2f%n", a.getBalance());
        System.out.printf("Minimum balance: %.2f%n", a.minimumBalance());
        System.out.printf("Can withdraw up to: %.2f%n", Math.max(0, a.getBalance() - a.minimumBalance()));
        System.out.println("Status         : " + (a.isActive() ? "Active" : "Inactive"));
        System.out.println("Transactions   : " + a.getTransactions().size());
    }

    private static void miniStatement() throws BankException {
        Account a = BANK.find(readInt("Account number: "));
        List<Transaction> list = a.getTransactions();
        System.out.println();
        System.out.println("Last 5 transactions of " + a.getAccountNo() + " (" + a.getHolderName() + "), newest first:");
        ListIterator<Transaction> it = list.listIterator(list.size());
        int shown = 0;
        while (it.hasPrevious() && shown < 5) {
            System.out.println("  " + it.previous());
            shown++;
        }
        System.out.printf("Current balance: %.2f%n", a.getBalance());
    }

    private static void listAccounts() {
        System.out.println("Sort by: 1. Account number (Comparable)  2. Name  3. Balance (highest first)");
        int sort = readInt("Choose: ");
        List<Account> list = BANK.getAllAccounts();
        if (sort == 2) {
            list.sort(Comparator.comparing(Account::getHolderName, String.CASE_INSENSITIVE_ORDER));
        } else if (sort == 3) {
            list.sort(Comparator.comparingDouble(Account::getBalance).reversed());
        }
        System.out.println();
        System.out.printf("%-6s %-8s %-18s %-11s %14s  %s%n", "AccNo", "Type", "Holder", "Mobile", "Balance", "Status");
        Iterator<Account> it = list.iterator();
        while (it.hasNext()) {
            System.out.println(it.next());
        }
        System.out.println("Total accounts: " + list.size());
    }

    private static void toggleActive() throws BankException {
        Account a = BANK.find(readInt("Account number: "));
        a.setActive(!a.isActive());
        System.out.println("Account " + a.getAccountNo() + " is now " + (a.isActive() ? "ACTIVE" : "INACTIVE") + ".");
    }

    private static void branchQueueSimulation() throws BankException {
        List<Account> all = BANK.getAllAccounts();
        if (all.size() < 2) {
            throw new BankException("Need at least 2 accounts for the simulation.");
        }
        int a1 = all.get(0).getAccountNo();
        int a2 = all.get(1).getAccountNo();
        List<BranchCustomer> customers = new ArrayList<>();
        customers.add(new BranchCustomer("Ramesh", false, TransactionType.DEPOSIT, a1, 5000));
        customers.add(new BranchCustomer("Arjun", false, TransactionType.WITHDRAW, a1, 3000));
        customers.add(new BranchCustomer("Vikram", false, TransactionType.WITHDRAW, a2, 999999));
        customers.add(new BranchCustomer("Meena", false, TransactionType.DEPOSIT, a1, 750));
        customers.add(new BranchCustomer("Lakshmi", true, TransactionType.WITHDRAW, a2, 2000));
        customers.add(new BranchCustomer("Kamala", true, TransactionType.DEPOSIT, a2, 1500));

        System.out.println();
        System.out.println("Branch opens. Customers arrive at the door (producer thread) and 2 tellers serve them");
        System.out.println("(consumer threads). The queue is a PriorityQueue: senior citizens are served first.");
        System.out.println("Threads talk using synchronized + wait() + notifyAll().");
        System.out.println();

        BranchQueue queue = new BranchQueue();
        Teller t1 = new Teller(BANK, queue);
        Teller t2 = new Teller(BANK, queue);
        Thread teller1 = new Thread(t1, "Teller-1");
        Thread teller2 = new Thread(t2, "Teller-2");
        CustomerArrivals door = new CustomerArrivals(queue, customers);

        teller1.start();
        teller2.start();
        door.start();
        try {
            door.join();
            teller1.join();
            teller2.join();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        System.out.println();
        System.out.println("Branch closed. Teller-1 served " + t1.getServed() + ", Teller-2 served " + t2.getServed()
                + " customers.");
    }

    private static void atmConcurrencyTest() throws BankException {
        Account account = BANK.find(readInt("Account number to test: "));
        double balance = account.getBalance();
        double available = balance - account.minimumBalance();
        double amount = Math.max(1, Math.floor(available / 3.5));
        System.out.println();
        System.out.printf("Balance %.2f, can withdraw %.2f in total. 5 ATM threads each try to withdraw %.2f at the same time.%n",
                balance, available, amount);
        System.out.println("withdraw() is synchronized, so only one thread changes the balance at a time.");
        List<AtmWithdrawal> atms = new ArrayList<>();
        for (int i = 1; i <= 5; i++) {
            atms.add(new AtmWithdrawal("ATM-" + i, account, amount));
        }
        atms.forEach(Thread::start);
        for (AtmWithdrawal atm : atms) {
            try {
                atm.join();
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }
        long ok = atms.stream().filter(AtmWithdrawal::isSuccess).count();
        System.out.printf("%d withdrawals succeeded, %d declined. Final balance %.2f (never below minimum %.2f).%n",
                ok, 5 - ok, account.getBalance(), account.minimumBalance());
    }

    private static void addMonthlyInterest() {
        List<InterestWorker> workers = BANK.getAllAccounts().stream()
                .filter(a -> a.getType() == AccountType.SAVINGS)
                .map(InterestWorker::new)
                .collect(Collectors.toList());
        workers.forEach(Thread::start);
        double total = 0;
        for (InterestWorker w : workers) {
            try {
                w.join();
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
            System.out.printf("  [%s] interest credited: %.2f%n", w.getName(), w.getInterest());
            total += w.getInterest();
        }
        System.out.printf("Monthly interest added to %d savings accounts. Total: %.2f%n", workers.size(), total);
    }

    private static void exportStatement() throws BankException {
        Account a = BANK.find(readInt("Account number: "));
        File folder = new File(Bank.DATA_FOLDER, "statements");
        if (!folder.exists() && !folder.mkdirs()) {
            throw new BankException("Cannot create folder " + folder.getAbsolutePath());
        }
        File file = new File(folder, "statement_" + a.getAccountNo() + ".txt");
        try (PrintWriter out = new PrintWriter(new BufferedWriter(new FileWriter(file)))) {
            out.println(BANK.getName() + " - Account Statement");
            out.println("Generated on " + LocalDateTime.now().format(Transaction.FORMAT));
            out.println("Account: " + a.getAccountNo() + "  Holder: " + a.getHolderName() + "  Type: " + a.getType());
            out.println();
            for (Transaction t : a.getTransactions()) {
                out.println(t);
            }
            out.println();
            out.printf("Closing balance: %.2f%n", a.getBalance());
        } catch (IOException e) {
            throw new BankException("Could not write statement: " + e.getMessage());
        }
        System.out.println("Statement saved to " + file.getAbsolutePath());
    }

    private static void bankReport() {
        List<Account> all = BANK.getAllAccounts();
        System.out.println();
        System.out.println("========== " + BANK.getName().toUpperCase() + " REPORT ==========");

        Map<AccountType, List<Account>> byType = new TreeMap<>();
        for (Account a : all) {
            byType.computeIfAbsent(a.getType(), k -> new ArrayList<>()).add(a);
        }
        byType.forEach((type, list) -> System.out.printf("%-8s accounts: %d, total balance %.2f%n", type, list.size(),
                list.stream().mapToDouble(Account::getBalance).sum()));

        Map<String, Double> topBalances = new LinkedHashMap<>();
        all.stream().sorted(Comparator.comparingDouble(Account::getBalance).reversed()).limit(3)
                .forEach(a -> topBalances.put(a.getAccountNo() + " " + a.getHolderName(), a.getBalance()));
        System.out.println("Top 3 balances (LinkedHashMap keeps order): " + topBalances);

        Map<TransactionType, Integer> txnCount = new TreeMap<>();
        for (Account a : all) {
            for (Transaction t : a.getTransactions()) {
                txnCount.merge(t.getType(), 1, Integer::sum);
            }
        }
        System.out.println("Transactions by type (TreeMap): " + txnCount);

        Vector<String> inactive = new Vector<>();
        for (Account a : all) {
            if (!a.isActive()) {
                inactive.add(a.getAccountNo() + " " + a.getHolderName());
            }
        }
        System.out.print("Inactive accounts (Vector + Enumeration): ");
        Enumeration<String> en = inactive.elements();
        if (!en.hasMoreElements()) {
            System.out.print("none");
        }
        while (en.hasMoreElements()) {
            System.out.print(en.nextElement() + "; ");
        }
        System.out.println();

        Collection<Double> balances = all.stream().map(Account::getBalance).collect(Collectors.toList());
        if (!balances.isEmpty()) {
            System.out.printf("Highest balance %.2f, lowest %.2f (Collections.max / min)%n",
                    Collections.max(balances), Collections.min(balances));
        }
        System.out.printf("Total deposits held by the bank: %.2f%n",
                all.stream().mapToDouble(Account::getBalance).sum());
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

    private static double readDouble(String prompt) {
        while (true) {
            System.out.print(prompt);
            String line = SC.nextLine().trim();
            try {
                double value = Double.parseDouble(line);
                if (Double.isNaN(value) || Double.isInfinite(value)) {
                    throw new NumberFormatException();
                }
                return value;
            } catch (NumberFormatException e) {
                System.out.println("Please enter a valid amount.");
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
}
