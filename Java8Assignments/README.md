# Java 8 Assignments

Three menu-driven console programs in package `com.chandra.java8`. They need Java 8 or newer.

| Program | Java 8 topic | What it does |
|---|---|---|
| `LibraryManagementSystem` | **Date API** (`java.time`) | Manages books, borrowers and loans. Calculates due dates (14 days, moved to Monday if it falls on a Sunday), overdue days, fines (Rs. 5/day), due-soon reminders and membership periods. |
| `EmailNotificationSystem` | **Functional interfaces** | Builds and sends notifications by Email/SMS/Push to subscribed recipients. Invalid emails or phone numbers fail, and failures are reported. |
| `EmployeeDepartmentAnalysis` | **`Collectors.groupingBy`** | Groups employees by department and reports counts, salary totals/averages, highest and lowest paid, statistics, nested groups and partitions. |

## Concepts used

**Date API:** `LocalDate`, `LocalDateTime`, `Period`, `ChronoUnit.DAYS.between`, `DateTimeFormatter`,
`TemporalAdjusters`, `DayOfWeek`, `Year`, `plusDays`, `minusMonths`, `isBefore`, `isAfter`, `LocalDate.parse`.

**Functional interfaces:**
- custom `@FunctionalInterface` (`NotificationSender` with a default method, `MessageTemplate`)
- `Predicate` (`and`, `negate`), `Function` (`andThen`, `compose`), `BiFunction`, `Consumer` (`andThen`)
- `Supplier`, `UnaryOperator`, `BinaryOperator`, `Runnable`
- lambdas and method references

**groupingBy:**
- `counting`, `summingDouble`, `averagingDouble`, `maxBy`, `minBy`
- `collectingAndThen`, `mapping`, `joining`, `toSet`, `summarizingDouble`
- nested `groupingBy`, `TreeMap::new` for sorted output, `partitioningBy`

## Run

- **Windows:** double-click `Run.bat` and choose 1, 2 or 3.
- **Eclipse:** File → Import → General → Existing Projects into Workspace → select this folder.
  Then right-click a program → Run As → Java Application.
