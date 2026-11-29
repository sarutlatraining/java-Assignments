# Bank Management System (Threads + Collections)

A menu-driven console banking application in package `com.chandra.bank`. It needs Java 8 or newer.

## Features

- Open Savings accounts (minimum balance 1000, 4% interest) and Current accounts (overdraft up to 10000)
- Deposit, withdraw, transfer, balance enquiry, mini statement, activate or deactivate an account
- **Branch queue simulation:** customers arrive (producer thread) and 2 tellers serve them (consumer threads).
  Senior citizens are served first.
- **ATM concurrency test:** 5 threads withdraw from the same account at the same time. The balance never goes below the minimum.
- **Monthly interest:** one thread per savings account
- Statement export to a text file. All accounts are saved to `bank_data/accounts.dat` and loaded on the next start.
- A daemon thread auto-saves every minute

## Concepts used

| Topic | Where |
|---|---|
| OOP: abstraction, inheritance, polymorphism | `Bankable` interface (default method), abstract `Account`, `SavingsAccount` / `CurrentAccount` |
| Custom exceptions | `BankException`, `AccountNotFoundException`, `InsufficientBalanceException`, `InactiveAccountException`, `InvalidAmountException` |
| Threads | extends `Thread` (`CustomerArrivals`, `AtmWithdrawal`, `InterestWorker`), implements `Runnable` (`Teller`), `start`, `join`, `sleep`, names |
| Thread safety | `synchronized` methods and blocks, `volatile`; transfer locks accounts in a fixed order to avoid **deadlock** |
| Inter-thread communication | `wait()` / `notifyAll()` in `BranchQueue` |
| Daemon thread | `AutoSaveThread` (`setDaemon(true)`, `setPriority`) |
| Collections | `HashMap` (accounts), `ArrayList` (transactions), `PriorityQueue` + `Comparator` (branch queue), `TreeMap`, `LinkedHashMap`, `Vector` |
| Cursors | `Iterator`, `ListIterator` (mini statement newest first), `Enumeration` |
| Sorting | `Comparable` (account number), `Comparator` (name, balance), `Collections.sort/max/min` |
| java.io | Serialization (`ObjectOutputStream` / `ObjectInputStream`), `FileWriter` / `PrintWriter` statements |
| Java 8 | lambdas, method references, streams, `LocalDateTime` |

## Run

- **Windows:** double-click `Run.bat`
- **Eclipse:** File → Import → General → Existing Projects into Workspace → select this folder.
  Then right-click `BankManagementSystem.java` → Run As → Java Application.

Sample accounts 1001 to 1004 are created on the first run.
