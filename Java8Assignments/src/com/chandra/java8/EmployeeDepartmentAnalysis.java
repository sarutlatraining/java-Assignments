package com.chandra.java8;

import java.time.LocalDate;
import java.time.Period;
import java.util.Arrays;
import java.util.Comparator;
import java.util.DoubleSummaryStatistics;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Scanner;
import java.util.Set;
import java.util.TreeMap;
import java.util.stream.Collectors;

class Employee {

    private final int id;
    private final String name;
    private final String department;
    private final String designation;
    private final String city;
    private final double salary;
    private final LocalDate joiningDate;

    Employee(int id, String name, String department, String designation, String city, double salary,
             LocalDate joiningDate) {
        this.id = id;
        this.name = name;
        this.department = department;
        this.designation = designation;
        this.city = city;
        this.salary = salary;
        this.joiningDate = joiningDate;
    }

    int getId() {
        return id;
    }

    String getName() {
        return name;
    }

    String getDepartment() {
        return department;
    }

    String getDesignation() {
        return designation;
    }

    String getCity() {
        return city;
    }

    double getSalary() {
        return salary;
    }

    LocalDate getJoiningDate() {
        return joiningDate;
    }

    int getExperienceYears() {
        return Period.between(joiningDate, LocalDate.now()).getYears();
    }

    String getExperienceLevel() {
        int years = getExperienceYears();
        if (years < 2) {
            return "Junior";
        } else if (years < 5) {
            return "Mid";
        }
        return "Senior";
    }
}

public class EmployeeDepartmentAnalysis {

    private static final Scanner SC = new Scanner(System.in);

    private static final List<Employee> EMPLOYEES = Arrays.asList(
            new Employee(101, "Chandra Vudutha", "Development", "Java Full Stack Developer", "Hyderabad", 95000, LocalDate.of(2019, 6, 10)),
            new Employee(102, "Ravi Kumar", "Development", "Backend Developer", "Bengaluru", 82000, LocalDate.of(2021, 1, 4)),
            new Employee(103, "Priya Sharma", "Development", "Frontend Developer", "Hyderabad", 76000, LocalDate.of(2023, 3, 15)),
            new Employee(104, "Anil Verma", "Development", "Tech Lead", "Chennai", 135000, LocalDate.of(2016, 8, 1)),
            new Employee(105, "Sneha Rao", "Testing", "QA Engineer", "Hyderabad", 58000, LocalDate.of(2022, 7, 20)),
            new Employee(106, "Kiran Reddy", "Testing", "Automation Tester", "Pune", 67000, LocalDate.of(2020, 11, 2)),
            new Employee(107, "Meena Iyer", "HR", "HR Manager", "Chennai", 72000, LocalDate.of(2018, 4, 9)),
            new Employee(108, "Suresh Babu", "HR", "Recruiter", "Hyderabad", 45000, LocalDate.of(2024, 9, 16)),
            new Employee(109, "Divya Nair", "Finance", "Accountant", "Bengaluru", 61000, LocalDate.of(2021, 5, 3)),
            new Employee(110, "Rahul Gupta", "Finance", "Finance Manager", "Pune", 110000, LocalDate.of(2015, 2, 23)),
            new Employee(111, "Lakshmi Devi", "Support", "Support Engineer", "Hyderabad", 42000, LocalDate.of(2025, 1, 6)),
            new Employee(112, "Vikram Singh", "Support", "Support Lead", "Bengaluru", 64000, LocalDate.of(2019, 10, 14)),
            new Employee(113, "Arjun Das", "DevOps", "DevOps Engineer", "Chennai", 98000, LocalDate.of(2020, 3, 30)),
            new Employee(114, "Kavya Menon", "Development", "Spring Boot Developer", "Pune", 88000, LocalDate.of(2022, 2, 7)));

    public static void main(String[] args) {
        System.out.println("=====================================================");
        System.out.println("   EMPLOYEE DEPARTMENT ANALYSIS - Collectors.groupingBy");
        System.out.println("   Developed by Chandra Vudutha");
        System.out.println("=====================================================");

        int choice;
        do {
            printMenu();
            choice = readInt("Enter your choice: ");
            switch (choice) {
                case 1:
                    showEmployees(EMPLOYEES);
                    break;
                case 2:
                    countByDepartment();
                    break;
                case 3:
                    salaryByDepartment();
                    break;
                case 4:
                    highestPaidByDepartment();
                    break;
                case 5:
                    namesByDepartment();
                    break;
                case 6:
                    statisticsByDepartment();
                    break;
                case 7:
                    nestedGrouping();
                    break;
                case 8:
                    groupByCityAndLevel();
                    break;
                case 9:
                    partitionBySalary();
                    break;
                case 10:
                    searchDepartment();
                    break;
                case 11:
                    fullReport();
                    break;
                case 0:
                    System.out.println("Goodbye.");
                    break;
                default:
                    System.out.println("Invalid choice. Please enter 0 to 11.");
            }
        } while (choice != 0);
    }

    private static void printMenu() {
        System.out.println();
        System.out.println("---------------------- MENU ----------------------");
        System.out.println(" 1. Show all employees");
        System.out.println(" 2. Employee count by department      groupingBy + counting");
        System.out.println(" 3. Total and average salary by dept   summingDouble / averagingDouble");
        System.out.println(" 4. Highest paid in each department    maxBy + collectingAndThen");
        System.out.println(" 5. Employee names by department       mapping + joining / toSet");
        System.out.println(" 6. Salary statistics by department    summarizingDouble");
        System.out.println(" 7. Department -> designation level    nested groupingBy");
        System.out.println(" 8. Employees by city and experience   groupingBy with TreeMap");
        System.out.println(" 9. Split by salary limit              partitioningBy");
        System.out.println("10. Search one department              filter + groupingBy");
        System.out.println("11. Full department report");
        System.out.println(" 0. Exit");
    }

    private static void showEmployees(List<Employee> list) {
        System.out.println();
        System.out.printf("%-4s %-16s %-12s %-26s %-10s %10s %4s %s%n", "ID", "Name", "Department", "Designation",
                "City", "Salary", "Exp", "Level");
        list.stream()
                .sorted(Comparator.comparing(Employee::getDepartment).thenComparing(Employee::getSalary, Comparator.reverseOrder()))
                .forEach(e -> System.out.printf("%-4d %-16s %-12s %-26s %-10s %,10.0f %3dy %s%n", e.getId(), e.getName(),
                        e.getDepartment(), e.getDesignation(), e.getCity(), e.getSalary(), e.getExperienceYears(),
                        e.getExperienceLevel()));
    }

    private static void countByDepartment() {
        Map<String, Long> counts = EMPLOYEES.stream()
                .collect(Collectors.groupingBy(Employee::getDepartment, TreeMap::new, Collectors.counting()));
        System.out.println();
        System.out.println("Employees per department:");
        counts.forEach((dept, count) -> System.out.printf("  %-12s %2d  %s%n", dept, count, bar(count)));
        Optional<Map.Entry<String, Long>> largest = counts.entrySet().stream().max(Map.Entry.comparingByValue());
        largest.ifPresent(e -> System.out.println("Largest department: " + e.getKey() + " (" + e.getValue() + " employees)"));
    }

    private static void salaryByDepartment() {
        Map<String, Double> totals = EMPLOYEES.stream()
                .collect(Collectors.groupingBy(Employee::getDepartment, TreeMap::new, Collectors.summingDouble(Employee::getSalary)));
        Map<String, Double> averages = EMPLOYEES.stream()
                .collect(Collectors.groupingBy(Employee::getDepartment, TreeMap::new, Collectors.averagingDouble(Employee::getSalary)));
        System.out.println();
        System.out.printf("  %-12s %14s %14s%n", "Department", "Total salary", "Avg salary");
        totals.forEach((dept, total) -> System.out.printf("  %-12s %,14.0f %,14.0f%n", dept, total, averages.get(dept)));
        double companyTotal = EMPLOYEES.stream().mapToDouble(Employee::getSalary).sum();
        System.out.printf("  %-12s %,14.0f %,14.0f%n", "COMPANY", companyTotal, companyTotal / EMPLOYEES.size());
        totals.entrySet().stream().max(Map.Entry.comparingByValue())
                .ifPresent(e -> System.out.println("Highest salary budget: " + e.getKey()));
    }

    private static void highestPaidByDepartment() {
        Map<String, Employee> topPaid = EMPLOYEES.stream()
                .collect(Collectors.groupingBy(Employee::getDepartment, TreeMap::new,
                        Collectors.collectingAndThen(Collectors.maxBy(Comparator.comparingDouble(Employee::getSalary)),
                                Optional::get)));
        Map<String, Optional<Employee>> lowestPaid = EMPLOYEES.stream()
                .collect(Collectors.groupingBy(Employee::getDepartment, TreeMap::new,
                        Collectors.minBy(Comparator.comparingDouble(Employee::getSalary))));
        System.out.println();
        topPaid.forEach((dept, e) -> System.out.printf("  %-12s highest: %-16s %,9.0f   lowest: %s%n", dept, e.getName(),
                e.getSalary(), lowestPaid.get(dept).map(Employee::getName).orElse("-")));
    }

    private static void namesByDepartment() {
        Map<String, String> names = EMPLOYEES.stream()
                .collect(Collectors.groupingBy(Employee::getDepartment, TreeMap::new,
                        Collectors.mapping(Employee::getName, Collectors.joining(", "))));
        Map<String, Set<String>> cities = EMPLOYEES.stream()
                .collect(Collectors.groupingBy(Employee::getDepartment, TreeMap::new,
                        Collectors.mapping(Employee::getCity, Collectors.toCollection(java.util.TreeSet::new))));
        System.out.println();
        names.forEach((dept, list) -> {
            System.out.println("  " + dept + ": " + list);
            System.out.println("  " + spaces(dept.length()) + "  cities " + cities.get(dept));
        });
    }

    private static void statisticsByDepartment() {
        Map<String, DoubleSummaryStatistics> stats = EMPLOYEES.stream()
                .collect(Collectors.groupingBy(Employee::getDepartment, TreeMap::new,
                        Collectors.summarizingDouble(Employee::getSalary)));
        System.out.println();
        System.out.printf("  %-12s %5s %10s %10s %10s %12s%n", "Department", "Count", "Min", "Max", "Average", "Sum");
        stats.forEach((dept, s) -> System.out.printf("  %-12s %5d %,10.0f %,10.0f %,10.0f %,12.0f%n", dept,
                s.getCount(), s.getMin(), s.getMax(), s.getAverage(), s.getSum()));
    }

    private static void nestedGrouping() {
        Map<String, Map<String, List<String>>> nested = EMPLOYEES.stream()
                .collect(Collectors.groupingBy(Employee::getDepartment, TreeMap::new,
                        Collectors.groupingBy(Employee::getExperienceLevel, TreeMap::new,
                                Collectors.mapping(Employee::getName, Collectors.toList()))));
        System.out.println();
        nested.forEach((dept, levels) -> {
            System.out.println("  " + dept);
            levels.forEach((level, people) -> System.out.println("      " + level + " -> " + people));
        });
    }

    private static void groupByCityAndLevel() {
        Map<String, Map<String, Long>> byCity = EMPLOYEES.stream()
                .collect(Collectors.groupingBy(Employee::getCity, TreeMap::new,
                        Collectors.groupingBy(Employee::getExperienceLevel, TreeMap::new, Collectors.counting())));
        Map<Integer, List<String>> byJoinYear = EMPLOYEES.stream()
                .collect(Collectors.groupingBy(e -> e.getJoiningDate().getYear(), TreeMap::new,
                        Collectors.mapping(Employee::getName, Collectors.toList())));
        System.out.println();
        System.out.println("By city -> experience level -> count:");
        byCity.forEach((city, levels) -> System.out.println("  " + city + " " + levels));
        System.out.println("By joining year:");
        byJoinYear.forEach((year, people) -> System.out.println("  " + year + " " + people));
    }

    private static void partitionBySalary() {
        double limit = readDouble("Enter salary limit (e.g. 75000): ");
        Map<Boolean, List<Employee>> parts = EMPLOYEES.stream()
                .collect(Collectors.partitioningBy(e -> e.getSalary() >= limit));
        Map<Boolean, Map<String, Long>> partsByDept = EMPLOYEES.stream()
                .collect(Collectors.partitioningBy(e -> e.getSalary() >= limit,
                        Collectors.groupingBy(Employee::getDepartment, TreeMap::new, Collectors.counting())));
        System.out.println();
        System.out.printf("Salary >= %,.0f : %d employees  %s%n", limit, parts.get(true).size(), partsByDept.get(true));
        parts.get(true).forEach(e -> System.out.printf("    %-16s %-12s %,.0f%n", e.getName(), e.getDepartment(), e.getSalary()));
        System.out.printf("Salary <  %,.0f : %d employees  %s%n", limit, parts.get(false).size(), partsByDept.get(false));
        parts.get(false).forEach(e -> System.out.printf("    %-16s %-12s %,.0f%n", e.getName(), e.getDepartment(), e.getSalary()));
    }

    private static void searchDepartment() {
        Set<String> departments = EMPLOYEES.stream().map(Employee::getDepartment)
                .collect(Collectors.toCollection(java.util.TreeSet::new));
        System.out.println("Departments: " + departments);
        System.out.print("Enter department name: ");
        String wanted = SC.nextLine().trim();
        List<Employee> found = EMPLOYEES.stream()
                .filter(e -> e.getDepartment().equalsIgnoreCase(wanted))
                .collect(Collectors.toList());
        if (found.isEmpty()) {
            System.out.println("No department named '" + wanted + "'.");
            return;
        }
        showEmployees(found);
        Map<String, Long> byDesignation = found.stream()
                .collect(Collectors.groupingBy(Employee::getDesignation, TreeMap::new, Collectors.counting()));
        System.out.println("Designations: " + byDesignation);
        System.out.printf("Average salary: %,.0f   Average experience: %.1f years%n",
                found.stream().mapToDouble(Employee::getSalary).average().orElse(0),
                found.stream().mapToInt(Employee::getExperienceYears).average().orElse(0));
    }

    private static void fullReport() {
        Map<String, List<Employee>> byDept = EMPLOYEES.stream()
                .collect(Collectors.groupingBy(Employee::getDepartment, TreeMap::new, Collectors.toList()));
        System.out.println();
        System.out.println("================ DEPARTMENT REPORT ================");
        byDept.forEach((dept, list) -> {
            DoubleSummaryStatistics s = list.stream().collect(Collectors.summarizingDouble(Employee::getSalary));
            System.out.println();
            System.out.printf("%s  (%d employees, total %,.0f, average %,.0f)%n", dept.toUpperCase(), s.getCount(),
                    s.getSum(), s.getAverage());
            list.stream()
                    .sorted(Comparator.comparingDouble(Employee::getSalary).reversed())
                    .forEach(e -> System.out.printf("   %-16s %-26s %,9.0f  %dy%n", e.getName(), e.getDesignation(),
                            e.getSalary(), e.getExperienceYears()));
        });
        System.out.println();
        System.out.printf("Company: %d employees in %d departments, payroll %,.0f%n", EMPLOYEES.size(), byDept.size(),
                EMPLOYEES.stream().mapToDouble(Employee::getSalary).sum());
    }

    private static String bar(long count) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < count; i++) {
            sb.append('#');
        }
        return sb.toString();
    }

    private static String spaces(int n) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < n; i++) {
            sb.append(' ');
        }
        return sb.toString();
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
                return Double.parseDouble(line);
            } catch (NumberFormatException e) {
                System.out.println("Please enter a number.");
            }
        }
    }
}
