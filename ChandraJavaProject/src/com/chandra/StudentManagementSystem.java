package com.chandra;

import java.io.BufferedWriter;
import java.io.ByteArrayOutputStream;
import java.io.Console;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.PrintWriter;
import java.io.Serializable;
import java.lang.reflect.Method;
import java.nio.charset.StandardCharsets;
import java.lang.reflect.Modifier;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.SQLIntegrityConstraintViolationException;
import java.sql.Statement;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.Period;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Base64;
import java.util.Collections;
import java.util.Comparator;
import java.util.Enumeration;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Hashtable;
import java.util.IdentityHashMap;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.LinkedList;
import java.util.List;
import java.util.ListIterator;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.Optional;
import java.util.PriorityQueue;
import java.util.Properties;
import java.util.Queue;
import java.util.Random;
import java.util.Scanner;
import java.util.Stack;
import java.util.TreeMap;
import java.util.TreeSet;
import java.util.Vector;
import java.util.WeakHashMap;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.function.Supplier;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

class StudentException extends Exception {

    public StudentException(String message) {
        super(message);
    }
}

class StudentNotFoundException extends StudentException {

    public StudentNotFoundException(int stdId) {
        super("Student with ID " + stdId + " not found.");
    }
}

enum Grade {
    A_PLUS("A+"), A("A"), B("B"), C("C"), F("F");

    private final String label;

    Grade(String label) {
        this.label = label;
    }

    public static Grade fromAverage(double average) {
        if (average >= 90) {
            return A_PLUS;
        } else if (average >= 75) {
            return A;
        } else if (average >= 60) {
            return B;
        } else if (average >= 35) {
            return C;
        } else {
            return F;
        }
    }

    @Override
    public String toString() {
        return label;
    }
}

@FunctionalInterface
interface MarksCalculator {

    double calculate(int m1, int m2, int m3);

    default String describe() {
        return "MarksCalculator has one abstract method (calculate), so a lambda can implement it";
    }
}

interface Reportable {

    String generateReport();
}

interface StudentDao {

    void add(Student student) throws StudentException;

    void update(Student student) throws StudentException;

    void delete(int stdId) throws StudentException;

    Student findById(int stdId) throws StudentException;

    List<Student> findAll() throws StudentException;

    String getStorageName();

    default boolean exists(int stdId) throws StudentException {
        return findById(stdId) != null;
    }

    default int count() throws StudentException {
        return findAll().size();
    }
}

abstract class Person implements Serializable {

    private static final long serialVersionUID = 1L;

    protected String name;
    protected String mobileNo;
    protected String emailId;

    protected Person() {
    }

    protected Person(String name, String mobileNo, String emailId) {
        this.name = name;
        this.mobileNo = mobileNo;
        this.emailId = emailId;
    }

    public abstract String getRole();

    public void display() {
        System.out.println("Role         : " + getRole());
        System.out.println("Name         : " + name);
        System.out.println("Mobile No    : " + mobileNo);
        System.out.println("Email ID     : " + emailId);
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getMobileNo() {
        return mobileNo;
    }

    public void setMobileNo(String mobileNo) {
        this.mobileNo = mobileNo;
    }

    public String getEmailId() {
        return emailId;
    }

    public void setEmailId(String emailId) {
        this.emailId = emailId;
    }
}

class Student extends Person implements Reportable, Cloneable, Comparable<Student> {

    private static final long serialVersionUID = 1L;

    public static final String[] SUBJECTS = {"Java", "SQL", "React"};

    private static int objectsCreated = 0;

    private int stdId;
    private String course;
    private int[] marks;
    private LocalDate joinDate;
    private transient int viewCount;

    public Student() {
        super();
        this.course = "Not assigned";
        this.marks = new int[SUBJECTS.length];
        this.joinDate = LocalDate.now();
        objectsCreated++;
    }

    public Student(int stdId, String name, String mobileNo, String emailId) {
        super(name, mobileNo, emailId);
        this.stdId = stdId;
        this.course = "Not assigned";
        this.marks = new int[SUBJECTS.length];
        this.joinDate = LocalDate.now();
        objectsCreated++;
    }

    public Student(int stdId, String name, String mobileNo, String emailId, String course, int[] marks) {
        this(stdId, name, mobileNo, emailId);
        this.course = course;
        setMarks(marks);
    }

    public Student(int stdId, String name, String mobileNo, String emailId, String course, int[] marks,
                   LocalDate joinDate) {
        this(stdId, name, mobileNo, emailId, course, marks);
        this.joinDate = joinDate;
    }

    public static int getObjectsCreated() {
        return objectsCreated;
    }

    public int getTotal() {
        int total = 0;
        for (int m : marks) {
            total += m;
        }
        return total;
    }

    public double getAverage() {
        return (double) getTotal() / marks.length;
    }

    public double getPercentage() {
        return Math.floor(getAverage() * 100) / 100;
    }

    public Grade getGrade() {
        return Grade.fromAverage(getAverage());
    }

    public String getResult() {
        for (int m : marks) {
            if (m < 35) {
                return "FAIL";
            }
        }
        if (getAverage() >= 60) {
            if (getAverage() >= 75) {
                return "PASS - DISTINCTION";
            } else {
                return "PASS - FIRST CLASS";
            }
        } else {
            return "PASS";
        }
    }

    @Override
    public String generateReport() {
        String line = "================================";
        StringBuilder sb = new StringBuilder();

        sb.append(line).append('\n');
        sb.append("        STUDENT REPORT").append('\n');
        sb.append(line).append('\n');
        sb.append(row("Name", name));
        sb.append(row("Roll No", String.valueOf(stdId)));
        sb.append(row("Course", course));
        sb.append(row("Joined", joinDate.format(DateTimeFormatter.ofPattern("dd-MM-yyyy"))));
        sb.append('\n');
        for (int i = 0; i < SUBJECTS.length; i++) {
            sb.append(row(SUBJECTS[i], String.valueOf(marks[i])));
        }
        sb.append('\n');
        sb.append(row("Total", String.valueOf(getTotal())));
        sb.append(row("Average", String.format("%.2f", getPercentage())));
        sb.append(row("Grade", getGrade().toString()));
        sb.append(row("Result", getResult()));
        sb.append(line);

        return sb.toString();
    }

    private static String row(String label, String value) {
        StringBuilder sb = new StringBuilder(label);
        while (sb.length() < 9) {
            sb.append(' ');
        }
        return sb.append(": ").append(value).append('\n').toString();
    }

    @Override
    public String getRole() {
        return "Student";
    }

    @Override
    public void display() {
        viewCount++;
        System.out.println("-----------------------------------");
        System.out.println("Student ID   : " + stdId);
        super.display();
        System.out.println("Course       : " + course);
        System.out.println("Joined On    : " + joinDate);
        System.out.println("Total Marks  : " + getTotal() + " (Grade " + getGrade() + ")");
    }

    @Override
    public int compareTo(Student other) {
        return Integer.compare(this.stdId, other.stdId);
    }

    @Override
    public String toString() {
        return "Student [stdId=" + stdId + ", name=" + name + ", mobileNo=" + mobileNo
                + ", emailId=" + emailId + ", course=" + course + ", joinDate=" + joinDate + "]";
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (!(obj instanceof Student)) {
            return false;
        }
        Student other = (Student) obj;
        return this.stdId == other.stdId;
    }

    @Override
    public int hashCode() {
        return stdId;
    }

    @Override
    public Student clone() {
        try {
            Student copy = (Student) super.clone();
            copy.marks = this.marks.clone();
            return copy;
        } catch (CloneNotSupportedException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    @SuppressWarnings({"deprecation", "removal"})
    protected void finalize() throws Throwable {
        System.out.println("[GC] memory freed for an unused Student object (ID " + stdId + ")");
        super.finalize();
    }

    public int getStdId() {
        return stdId;
    }

    public void setStdId(int stdId) {
        this.stdId = stdId;
    }

    public String getCourse() {
        return course;
    }

    public void setCourse(String course) {
        this.course = course;
    }

    public LocalDate getJoinDate() {
        return joinDate;
    }

    public int getViewCount() {
        return viewCount;
    }

    public int[] getMarks() {
        return marks.clone();
    }

    public void setMarks(int[] marks) {
        if (marks == null || marks.length != SUBJECTS.length) {
            throw new IllegalArgumentException("Marks required for " + SUBJECTS.length + " subjects");
        }
        this.marks = marks.clone();
    }
}

class Faculty extends Person {

    private static final long serialVersionUID = 1L;

    private String subject;

    public Faculty(String name, String mobileNo, String emailId, String subject) {
        super(name, mobileNo, emailId);
        this.subject = subject;
    }

    @Override
    public String getRole() {
        return "Faculty";
    }

    @Override
    public void display() {
        System.out.println("-----------------------------------");
        super.display();
        System.out.println("Subject      : " + subject);
    }
}

class StudentNameComparator implements Comparator<Student> {

    @Override
    public int compare(Student a, Student b) {
        int result = a.getName().compareToIgnoreCase(b.getName());
        return result != 0 ? result : Integer.compare(a.getStdId(), b.getStdId());
    }
}

class StudentTotalComparator implements Comparator<Student> {

    @Override
    public int compare(Student a, Student b) {
        int result = Integer.compare(b.getTotal(), a.getTotal());
        return result != 0 ? result : Integer.compare(a.getStdId(), b.getStdId());
    }
}

abstract class AbstractStudentDao implements StudentDao {

    private final String storageName;

    protected AbstractStudentDao(String storageName) {
        this.storageName = storageName;
    }

    @Override
    public String getStorageName() {
        return storageName;
    }

    protected StudentException notFound(int stdId) {
        return new StudentNotFoundException(stdId);
    }

    protected StudentException duplicate(int stdId) {
        return new StudentException("Student with ID " + stdId + " already exists.");
    }
}

class JdbcStudentDao extends AbstractStudentDao implements AutoCloseable {

    public static final String DRIVER_CLASS = "com.mysql.cj.jdbc.Driver";

    public static final String CREATE_TABLE_SQL = "CREATE TABLE IF NOT EXISTS sms_student ("
            + "stdid INT PRIMARY KEY, "
            + "stdname VARCHAR(40) NOT NULL, "
            + "stdmobileno BIGINT UNIQUE, "
            + "stdemailid VARCHAR(50) UNIQUE, "
            + "stdcourse VARCHAR(40), "
            + "stdm1marks INT CHECK (stdm1marks BETWEEN 0 AND 100), "
            + "stdm2marks INT CHECK (stdm2marks BETWEEN 0 AND 100), "
            + "stdm3marks INT CHECK (stdm3marks BETWEEN 0 AND 100), "
            + "stdtotalmarks INT, "
            + "stdpercentage DOUBLE, "
            + "stdgrade VARCHAR(2) DEFAULT 'F', "
            + "stdjoindate DATE)";

    private static final String INSERT_SQL =
            "INSERT INTO sms_student VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
    private static final String UPDATE_SQL = "UPDATE sms_student SET stdname = ?, stdmobileno = ?, "
            + "stdemailid = ?, stdcourse = ?, stdm1marks = ?, stdm2marks = ?, stdm3marks = ?, "
            + "stdtotalmarks = ?, stdpercentage = ?, stdgrade = ? WHERE stdid = ?";
    private static final String DELETE_SQL = "DELETE FROM sms_student WHERE stdid = ?";
    private static final String SELECT_ONE_SQL = "SELECT * FROM sms_student WHERE stdid = ?";
    private static final String SELECT_ALL_SQL = "SELECT * FROM sms_student ORDER BY stdid";
    private static final String COUNT_SQL = "SELECT COUNT(*) FROM sms_student";

    private Connection con;

    public JdbcStudentDao(String url, String user, String password) throws StudentException {
        super("MySQL database (JDBC) " + url + " -> table sms_student");
        Connection connection = null;
        try {
            Class.forName(DRIVER_CLASS);
            connection = DriverManager.getConnection(url, user, password);
            try (Statement st = connection.createStatement()) {
                st.execute(CREATE_TABLE_SQL);
            }
            con = connection;
        } catch (ClassNotFoundException e) {
            throw new StudentException("MySQL driver not found. Put the mysql-connector-j .jar in the lib "
                    + "folder (or add it to the Eclipse build path).");
        } catch (SQLException e) {
            closeQuietly(connection);
            throw new StudentException("Cannot connect to MySQL: " + e.getMessage());
        }
    }

    @Override
    public void add(Student s) throws StudentException {
        try (PreparedStatement ps = con.prepareStatement(INSERT_SQL)) {
            int[] marks = s.getMarks();
            ps.setInt(1, s.getStdId());
            ps.setString(2, s.getName());
            ps.setLong(3, Long.parseLong(s.getMobileNo()));
            ps.setString(4, s.getEmailId());
            ps.setString(5, s.getCourse());
            ps.setInt(6, marks[0]);
            ps.setInt(7, marks[1]);
            ps.setInt(8, marks[2]);
            ps.setInt(9, s.getTotal());
            ps.setDouble(10, s.getPercentage());
            ps.setString(11, s.getGrade().toString());
            ps.setDate(12, java.sql.Date.valueOf(s.getJoinDate()));
            ps.executeUpdate();
        } catch (SQLIntegrityConstraintViolationException e) {
            throw new StudentException("Duplicate data (ID, mobile or email already used): " + e.getMessage());
        } catch (SQLException e) {
            throw dbError(e);
        }
    }

    @Override
    public void update(Student s) throws StudentException {
        try {
            con.setAutoCommit(false);
            try (PreparedStatement ps = con.prepareStatement(UPDATE_SQL)) {
                int[] marks = s.getMarks();
                ps.setString(1, s.getName());
                ps.setLong(2, Long.parseLong(s.getMobileNo()));
                ps.setString(3, s.getEmailId());
                ps.setString(4, s.getCourse());
                ps.setInt(5, marks[0]);
                ps.setInt(6, marks[1]);
                ps.setInt(7, marks[2]);
                ps.setInt(8, s.getTotal());
                ps.setDouble(9, s.getPercentage());
                ps.setString(10, s.getGrade().toString());
                ps.setInt(11, s.getStdId());
                int rows = ps.executeUpdate();
                if (rows == 0) {
                    con.rollback();
                    throw notFound(s.getStdId());
                }
                con.commit();
            } catch (SQLException e) {
                con.rollback();
                throw e;
            } finally {
                con.setAutoCommit(true);
            }
        } catch (SQLIntegrityConstraintViolationException e) {
            throw new StudentException("Duplicate data (mobile or email already used): " + e.getMessage());
        } catch (SQLException e) {
            throw dbError(e);
        }
    }

    @Override
    public void delete(int stdId) throws StudentException {
        try (PreparedStatement ps = con.prepareStatement(DELETE_SQL)) {
            ps.setInt(1, stdId);
            if (ps.executeUpdate() == 0) {
                throw notFound(stdId);
            }
        } catch (SQLException e) {
            throw dbError(e);
        }
    }

    @Override
    public Student findById(int stdId) throws StudentException {
        try (PreparedStatement ps = con.prepareStatement(SELECT_ONE_SQL)) {
            ps.setInt(1, stdId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapRow(rs) : null;
            }
        } catch (SQLException e) {
            throw dbError(e);
        }
    }

    @Override
    public List<Student> findAll() throws StudentException {
        List<Student> students = new ArrayList<>();
        try (Statement st = con.createStatement(); ResultSet rs = st.executeQuery(SELECT_ALL_SQL)) {
            while (rs.next()) {
                students.add(mapRow(rs));
            }
        } catch (SQLException e) {
            throw dbError(e);
        }
        return students;
    }

    @Override
    public int count() throws StudentException {
        try (Statement st = con.createStatement(); ResultSet rs = st.executeQuery(COUNT_SQL)) {
            return rs.next() ? rs.getInt(1) : 0;
        } catch (SQLException e) {
            throw dbError(e);
        }
    }

    private Student mapRow(ResultSet rs) throws SQLException {
        int[] marks = {rs.getInt("stdm1marks"), rs.getInt("stdm2marks"), rs.getInt("stdm3marks")};
        java.sql.Date joined = rs.getDate("stdjoindate");
        String course = rs.getString("stdcourse");
        return new Student(rs.getInt("stdid"), rs.getString("stdname"), String.valueOf(rs.getLong("stdmobileno")),
                rs.getString("stdemailid"), course == null ? "Not assigned" : course, marks,
                joined == null ? LocalDate.now() : joined.toLocalDate());
    }

    private StudentException dbError(SQLException e) {
        return new StudentException("Database error: " + e.getMessage());
    }

    private static void closeQuietly(Connection connection) {
        if (connection != null) {
            try {
                connection.close();
            } catch (SQLException e) {
                System.out.println("Warning: " + e.getMessage());
            }
        }
    }

    @Override
    public void close() {
        closeQuietly(con);
    }
}

class StudentService {

    private static final DateTimeFormatter TIME = DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm:ss");

    private final StudentDao dao;
    private final int capacity;
    private final Stack<Student> deletedStudents = new Stack<>();
    private final Vector<String> activityLog = new Vector<>();

    public StudentService(StudentDao dao, int capacity) {
        this.dao = dao;
        this.capacity = capacity;
        log("Storage selected: " + dao.getStorageName());
    }

    public synchronized void addStudent(Student student) throws StudentException {
        if (isFull()) {
            throw new StudentException("Cannot add. Maximum " + capacity + " students allowed.");
        }
        if (dao.exists(student.getStdId())) {
            throw new StudentException("Student with ID " + student.getStdId() + " already exists.");
        }
        dao.add(student);
        log("Added " + describe(student));
    }

    public synchronized Student deleteStudent(int stdId) throws StudentException {
        Student student = findStudent(stdId);
        dao.delete(stdId);
        deletedStudents.push(student);
        log("Deleted " + describe(student));
        return student;
    }

    public synchronized Student undoLastDelete() throws StudentException {
        if (deletedStudents.isEmpty()) {
            throw new StudentException("Nothing to undo.");
        }
        Student student = deletedStudents.peek();
        addStudent(student);
        deletedStudents.pop();
        log("Undo delete -> restored " + describe(student));
        return student;
    }

    public synchronized void updateStudent(Student student) throws StudentException {
        dao.update(student);
        log("Updated " + describe(student));
    }

    public synchronized Student findStudent(int stdId) throws StudentException {
        Student student = dao.findById(stdId);
        if (student == null) {
            throw new StudentNotFoundException(stdId);
        }
        return student;
    }

    public synchronized List<Student> findStudent(String name) throws StudentException {
        String key = name.trim().toLowerCase();
        List<Student> matches = new ArrayList<>();
        for (Student s : getAllStudents()) {
            if (!s.getName().toLowerCase().contains(key)) {
                continue;
            }
            matches.add(s);
        }
        return matches;
    }

    public synchronized List<Student> getAllStudents() throws StudentException {
        List<Student> all = dao.findAll();
        Collections.sort(all);
        return all;
    }

    public synchronized List<Student> getAllStudents(Comparator<Student> order) throws StudentException {
        List<Student> all = dao.findAll();
        Collections.sort(all, order);
        return all;
    }

    public synchronized int getTotalStudents() throws StudentException {
        return dao.count();
    }

    public int getCapacity() {
        return capacity;
    }

    public boolean isEmpty() throws StudentException {
        return getTotalStudents() == 0;
    }

    public boolean isFull() throws StudentException {
        return getTotalStudents() >= capacity;
    }

    public int[][] getMarksTable(List<Student> students) {
        int[][] table = new int[students.size()][Student.SUBJECTS.length];
        for (int i = 0; i < students.size(); i++) {
            table[i] = students.get(i).getMarks();
        }
        return table;
    }

    public Student findFirstFailedStudent(List<Student> students) {
        Student failed = null;
        for (Student s : students) {
            if (s.getResult().equals("FAIL")) {
                failed = s;
                break;
            }
        }
        return failed;
    }

    public Map<Grade, Integer> countByGrade(List<Student> students) {
        Map<Grade, Integer> counts = new TreeMap<>();
        for (Student s : students) {
            Integer old = counts.get(s.getGrade());
            counts.put(s.getGrade(), old == null ? 1 : old + 1);
        }
        return counts;
    }

    public Map<String, Integer> countByCourse(List<Student> students) {
        Map<String, Integer> counts = new HashMap<>();
        for (Student s : students) {
            Integer old = counts.get(s.getCourse());
            counts.put(s.getCourse(), old == null ? 1 : old + 1);
        }
        return counts;
    }

    public List<Student> topRankers(List<Student> students, int howMany) {
        PriorityQueue<Student> queue = new PriorityQueue<>(Math.max(1, students.size()), new StudentTotalComparator());
        queue.addAll(students);
        List<Student> toppers = new ArrayList<>();
        while (!queue.isEmpty() && toppers.size() < howMany) {
            toppers.add(queue.poll());
        }
        return toppers;
    }

    public int getUndoCount() {
        return deletedStudents.size();
    }

    public Vector<String> getActivityLog() {
        return activityLog;
    }

    public StudentDao getDao() {
        return dao;
    }

    public String getStorageName() {
        return dao.getStorageName();
    }

    public synchronized void close() {
        if (dao instanceof AutoCloseable) {
            try {
                ((AutoCloseable) dao).close();
            } catch (Exception e) {
                System.out.println("Warning while closing storage: " + e.getMessage());
            }
        }
    }

    private String describe(Student s) {
        return s.getName() + " (ID " + s.getStdId() + ")";
    }

    private void log(String message) {
        activityLog.add(LocalDateTime.now().format(TIME) + "  " + message);
    }
}

final class Validator {

    public static final String EMAIL_DOMAIN = "@college.com";

    private Validator() {
    }

    public static boolean isValidName(String name) {
        if (name == null || name.trim().isEmpty()) {
            return false;
        }
        for (char ch : name.toCharArray()) {
            if (!Character.isLetter(ch) && ch != ' ' && ch != '.') {
                return false;
            }
        }
        return true;
    }

    public static boolean isValidMobile(String mobile) {
        return mobile != null && mobile.length() == 10 && isAllDigits(mobile);
    }

    public static boolean isValidEmail(String email) {
        if (email == null || email.contains(" ")) {
            return false;
        }
        int at = email.indexOf('@');
        return at > 0
                && at == email.lastIndexOf('@')
                && email.indexOf('.', at) > at + 1
                && !email.endsWith(".");
    }

    public static boolean isValidMarks(int marks) {
        return marks >= 0 && marks <= 100;
    }

    public static boolean isAllDigits(String text) {
        for (int i = 0; i < text.length(); i++) {
            if (!Character.isDigit(text.charAt(i))) {
                return false;
            }
        }
        return true;
    }

    public static String formatName(String name) {
        String[] words = name.trim().split("\\s+");
        StringBuilder sb = new StringBuilder();
        for (String word : words) {
            if (sb.length() > 0) {
                sb.append(' ');
            }
            sb.append(word.substring(0, 1).toUpperCase())
              .append(word.substring(1).toLowerCase());
        }
        return sb.toString();
    }

    public static String generateEmail(String fullName, int stdId) {
        String[] words = fullName.toLowerCase().replace(".", " ").trim().split("\\s+");
        String first = words[0];
        String last = words.length > 1 ? words[words.length - 1] : "";
        return last.isEmpty()
                ? first + stdId + EMAIL_DOMAIN
                : first + "." + last + stdId + EMAIL_DOMAIN;
    }

    public static String maskMobile(String mobile) {
        return "XXXXXX" + mobile.substring(6);
    }
}

final class OtpService {

    private static final Random RANDOM = new Random();

    private OtpService() {
    }

    public static String generateOtp() {
        return String.format("%06d", RANDOM.nextInt(1000000));
    }

    public static void verify(String generatedOtp, String enteredOtp) throws StudentException {
        if (enteredOtp.contains(" ")) {
            throw new StudentException("Invalid OTP: must not contain spaces.");
        } else if (enteredOtp.length() != 6) {
            throw new StudentException("Invalid OTP: must be exactly 6 characters.");
        } else if (!Validator.isAllDigits(enteredOtp)) {
            throw new StudentException("Invalid OTP: must contain only digits.");
        } else if (!enteredOtp.equals(generatedOtp)) {
            throw new StudentException("OTP mismatch. Verification failed.");
        }
    }
}

final class FileManager {

    public static final File DATA_FOLDER = new File("sms_data");
    public static final File EXPORT_FOLDER = new File(DATA_FOLDER, "exports");
    public static final File EXPORT_FILE = new File(EXPORT_FOLDER, "all_students.txt");
    public static final File BACKUP_FILE = new File(new File(DATA_FOLDER, "backup"), "students.ser");
    public static final File CONFIG_FILE = new File(DATA_FOLDER, "sms.properties");

    private FileManager() {
    }

    public static File exportStudents(List<Student> students) throws IOException {
        ensureParent(EXPORT_FILE);
        try (PrintWriter writer = new PrintWriter(new BufferedWriter(new FileWriter(EXPORT_FILE)))) {
            writer.println("Students exported on "
                    + LocalDateTime.now().format(DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm")));
            writer.println(String.format("%-6s %-20s %-12s %-32s %-16s %6s %6s",
                    "ID", "Name", "Mobile", "Email", "Course", "Total", "Grade"));
            for (Student s : students) {
                writer.println(String.format("%-6d %-20s %-12s %-32s %-16s %6d %6s",
                        s.getStdId(), s.getName(), s.getMobileNo(), s.getEmailId(),
                        s.getCourse(), s.getTotal(), s.getGrade()));
            }
            writer.println("Total students: " + students.size());
        }
        return EXPORT_FILE;
    }

    public static File saveReport(Student student) throws IOException {
        File file = new File(EXPORT_FOLDER, "report_" + student.getStdId() + ".txt");
        ensureParent(file);
        try (FileOutputStream out = new FileOutputStream(file)) {
            out.write(student.generateReport().getBytes());
        }
        return file;
    }

    public static String readText(File file) throws IOException {
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        try (FileInputStream in = new FileInputStream(file)) {
            byte[] buffer = new byte[1024];
            int count;
            while ((count = in.read(buffer)) != -1) {
                bytes.write(buffer, 0, count);
            }
        }
        return bytes.toString();
    }

    public static void backup(List<Student> students) throws IOException {
        ensureParent(BACKUP_FILE);
        try (ObjectOutputStream out = new ObjectOutputStream(new FileOutputStream(BACKUP_FILE))) {
            out.writeObject(new ArrayList<>(students));
        }
    }

    @SuppressWarnings("unchecked")
    public static List<Student> restore() throws IOException, ClassNotFoundException {
        try (ObjectInputStream in = new ObjectInputStream(new FileInputStream(BACKUP_FILE))) {
            return (List<Student>) in.readObject();
        }
    }

    public static Properties loadConfig() {
        Properties config = new Properties();
        if (CONFIG_FILE.exists()) {
            try (FileReader reader = new FileReader(CONFIG_FILE)) {
                config.load(reader);
            } catch (IOException e) {
                System.out.println("Warning: cannot read " + CONFIG_FILE + ": " + e.getMessage());
            }
        }
        return config;
    }

    public static void saveConfig(Properties config) throws IOException {
        ensureParent(CONFIG_FILE);
        try (FileWriter writer = new FileWriter(CONFIG_FILE)) {
            config.store(writer, "Student Management System settings");
        }
    }

    private static void ensureParent(File file) throws IOException {
        File parent = file.getParentFile();
        if (parent != null && !parent.exists() && !parent.mkdirs()) {
            throw new IOException("Cannot create folder " + parent.getAbsolutePath());
        }
    }
}

class AutoBackupThread extends Thread {

    private final StudentService service;
    private final long intervalMillis;
    private volatile boolean running = true;
    private volatile String lastStatus = "No auto-backup yet";

    public AutoBackupThread(StudentService service, long intervalMillis) {
        super("AutoBackup");
        this.service = service;
        this.intervalMillis = intervalMillis;
        setDaemon(true);
        setPriority(Thread.MIN_PRIORITY);
    }

    @Override
    public void run() {
        while (running) {
            try {
                Thread.sleep(intervalMillis);
                List<Student> all = service.getAllStudents();
                if (all.isEmpty()) {
                    continue;
                }
                FileManager.backup(all);
                lastStatus = "Last auto-backup: " + all.size() + " students at "
                        + LocalDateTime.now().format(DateTimeFormatter.ofPattern("HH:mm:ss"));
            } catch (InterruptedException e) {
                running = false;
            } catch (IOException | StudentException e) {
                lastStatus = "Auto-backup failed: " + e.getMessage();
            }
        }
    }

    public void stopBackup() {
        running = false;
        interrupt();
    }

    public String getLastStatus() {
        return lastStatus;
    }
}

class SumTask implements Runnable {

    private final int from;
    private final int to;
    private long result;

    public SumTask(int from, int to) {
        this.from = from;
        this.to = to;
    }

    @Override
    public void run() {
        long sum = 0;
        for (int i = from; i <= to; i++) {
            sum += i;
        }
        result = sum;
        Thread current = Thread.currentThread();
        System.out.println("   " + current.getName() + " (id " + current.getId() + ", priority "
                + current.getPriority() + ") summed " + from + "-" + to + " = " + sum);
    }

    public long getResult() {
        return result;
    }
}

class RaceTrack {

    private final List<String> startOrder = new ArrayList<>();
    private final List<String> checkpointOrder = new ArrayList<>();
    private final List<String> finishOrder = new ArrayList<>();

    public synchronized void started(String runner) {
        startOrder.add(runner);
    }

    public synchronized void reachedCheckpoint(String runner) {
        checkpointOrder.add(runner);
        System.out.println("   " + runner + " reached the checkpoint (50) in position " + checkpointOrder.size());
    }

    public synchronized void finished(String runner) {
        finishOrder.add(runner);
        System.out.println("   " + runner + " reached the finish line (100) in position " + finishOrder.size());
    }

    public synchronized List<String> getStartOrder() {
        return new ArrayList<>(startOrder);
    }

    public synchronized List<String> getCheckpointOrder() {
        return new ArrayList<>(checkpointOrder);
    }

    public synchronized List<String> getFinishOrder() {
        return new ArrayList<>(finishOrder);
    }
}

class Runner extends Thread {

    private static final Random RANDOM = new Random();

    private final RaceTrack track;

    public Runner(String name, RaceTrack track) {
        super(name);
        this.track = track;
    }

    @Override
    public void run() {
        track.started(getName());
        try {
            for (int step = 1; step <= 100; step++) {
                if (step % 10 == 0) {
                    Thread.sleep(RANDOM.nextInt(20));
                }
                if (step == 50) {
                    track.reachedCheckpoint(getName());
                }
            }
            track.finished(getName());
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}

class AdmissionDesk {

    private final Queue<Student> queue = new LinkedList<>();
    private final int capacity;
    private boolean closed;

    public AdmissionDesk(int capacity) {
        this.capacity = capacity;
    }

    public synchronized void submit(Student applicant) throws InterruptedException {
        while (queue.size() == capacity) {
            System.out.println("   [" + Thread.currentThread().getName() + "] queue full, waiting...");
            wait();
        }
        queue.offer(applicant);
        System.out.println("   [" + Thread.currentThread().getName() + "] submitted " + applicant.getName()
                + " (queue size " + queue.size() + ")");
        notifyAll();
    }

    public synchronized Student next() throws InterruptedException {
        while (queue.isEmpty() && !closed) {
            wait();
        }
        Student applicant = queue.poll();
        notifyAll();
        return applicant;
    }

    public synchronized void close() {
        closed = true;
        notifyAll();
    }
}

class AdmissionProducer implements Runnable {

    private final AdmissionDesk desk;
    private final Student[] applicants;

    public AdmissionProducer(AdmissionDesk desk, Student[] applicants) {
        this.desk = desk;
        this.applicants = applicants.clone();
    }

    @Override
    public void run() {
        try {
            for (Student applicant : applicants) {
                desk.submit(applicant);
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        } finally {
            desk.close();
        }
    }
}

class AdmissionClerk extends Thread {

    private final AdmissionDesk desk;
    private final StudentService service;
    private final boolean register;
    private int processed;

    public AdmissionClerk(AdmissionDesk desk, StudentService service, boolean register) {
        super("Clerk");
        this.desk = desk;
        this.service = service;
        this.register = register;
    }

    @Override
    public void run() {
        try {
            Student applicant;
            while ((applicant = desk.next()) != null) {
                processed++;
                if (!register) {
                    System.out.println("   [" + getName() + "] verified " + applicant.getName() + " (not saved)");
                    continue;
                }
                try {
                    service.addStudent(applicant);
                    System.out.println("   [" + getName() + "] registered " + applicant.getName());
                } catch (StudentException e) {
                    System.out.println("   [" + getName() + "] could not register " + applicant.getName()
                            + ": " + e.getMessage());
                }
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    public int getProcessed() {
        return processed;
    }
}

public class StudentManagementSystem {

    private static final Scanner sc = new Scanner(System.in);
    private static StudentService service;
    private static AutoBackupThread autoBackup;
    private static String[] commandLineArgs;

    public static void main(String[] args) {
        commandLineArgs = args;

        int capacity = 10;
        if (args.length > 0) {
            try {
                int value = Integer.parseInt(args[0]);
                if (value > 0) {
                    capacity = value;
                } else {
                    System.out.println("Capacity must be positive. Using default " + capacity + ".");
                }
            } catch (NumberFormatException e) {
                System.out.println("Invalid capacity '" + args[0] + "'. Using default " + capacity + ".");
            }
        }

        System.out.println("==========================================");
        System.out.println("  Welcome to Student Management System");
        System.out.println("  (maximum " + capacity + " students)");
        System.out.println("==========================================");

        int choice = -1;
        try {
            service = new StudentService(connectToDatabase(), capacity);
            System.out.println("Storage: " + service.getStorageName());

            autoBackup = new AutoBackupThread(service, 60000);
            autoBackup.start();

            do {
                showMenu();
                choice = readInt("Enter your choice: ");

                try {
                    switch (choice) {
                        case 1:
                            addStudent();
                            break;
                        case 2:
                            deleteStudent();
                            break;
                        case 3:
                            updateStudent();
                            break;
                        case 4:
                            displayAllStudents();
                            break;
                        case 5:
                            displayParticularStudent();
                            break;
                        case 6:
                            showTotals();
                            break;
                        case 7:
                            searchByName();
                            break;
                        case 8:
                            showReportCard();
                            break;
                        case 9:
                            showMarksSummary();
                            break;
                        case 10:
                            undoLastDelete();
                            break;
                        case 11:
                            filesMenu();
                            break;
                        case 12:
                            showActivityLog();
                            break;
                        case 13:
                            showClassInformation();
                            break;
                        case 14:
                            javaConceptsMenu();
                            break;
                        case 0:
                            break;
                        default:
                            System.out.println("Invalid choice. Please select 0 to 14.");
                    }
                } catch (StudentException e) {
                    System.out.println("Error: " + e.getMessage());
                }
            } while (choice != 0);
        } catch (StudentException e) {
            System.out.println(e.getMessage());
        } catch (NoSuchElementException e) {
            System.out.println();
            System.out.println("Input closed. Exiting...");
        } finally {
            if (autoBackup != null) {
                autoBackup.stopBackup();
            }
            if (service != null) {
                service.close();
            }
            sc.close();
            System.out.println("Thank you for using Student Management System!");
        }
    }

    private static StudentDao connectToDatabase() throws StudentException {
        System.out.println();
        System.out.println("Connecting to MySQL database (JDBC)");
        while (true) {
            try {
                return connectToMySql();
            } catch (StudentException e) {
                System.out.println("Error: " + e.getMessage());
                if (!readYesNo("Try again? (y/n): ")) {
                    throw new StudentException("Cannot start without a database connection.");
                }
            }
        }
    }

    private static StudentDao connectToMySql() throws StudentException {
        Properties config = FileManager.loadConfig();
        String url = readLineWithDefault("MySQL URL",
                config.getProperty("db.url", "jdbc:mysql://localhost:3306/thirdbatchdb"));
        String user = readLineWithDefault("MySQL user", config.getProperty("db.user", "root"));
        String password = readPassword("MySQL password (press Enter for 'root'): ");
        if (password.isEmpty()) {
            password = "root";
        }

        System.out.println("Connecting...");
        JdbcStudentDao dao = new JdbcStudentDao(url, user, password);

        config.setProperty("db.url", url);
        config.setProperty("db.user", user);
        try {
            FileManager.saveConfig(config);
        } catch (IOException e) {
            System.out.println("Warning: settings not saved: " + e.getMessage());
        }
        System.out.println("Connected. Table sms_student is ready.");
        return dao;
    }

    private static void showMenu() {
        System.out.println();
        System.out.println("Select from following options:");
        System.out.println(" 1. Adding Student");
        System.out.println(" 2. Deleting Student (OTP verified)");
        System.out.println(" 3. Update Student");
        System.out.println(" 4. Displaying all Students (sorted)");
        System.out.println(" 5. Displaying particular Student");
        System.out.println(" 6. Total no of Students");
        System.out.println(" 7. Search Student by name");
        System.out.println(" 8. Student report card");
        System.out.println(" 9. Class marks summary & rankings");
        System.out.println("10. Undo last delete");
        System.out.println("11. Files: export, backup, restore");
        System.out.println("12. Activity log");
        System.out.println("13. Class information (java.lang.Class)");
        System.out.println("14. Java concepts demo");
        System.out.println(" 0. Exit");
    }

    private static void addStudent() throws StudentException {
        if (service.isFull()) {
            throw new StudentException("Cannot add. Maximum " + service.getCapacity() + " students allowed.");
        }

        int id = readInt("Enter Student ID: ");
        if (id <= 0) {
            throw new StudentException("Student ID must be a positive number.");
        }
        if (service.getDao().exists(id)) {
            throw new StudentException("Student with ID " + id + " already exists.");
        }

        String name = readName("Enter Student Name: ");
        String mobile = readMobile("Enter Mobile No: ");
        String email = readEmailOrGenerate(name, id);
        String course = readText("Enter Course: ");
        int[] marks = readMarks();

        Student student = new Student(id, name, mobile, email, course, marks);
        service.addStudent(student);

        System.out.println("Student " + name + " (" + email + ") added successfully.");
    }

    private static void deleteStudent() throws StudentException {
        if (isEmpty()) {
            return;
        }
        int id = readInt("Enter Student ID to delete: ");
        Student student = service.findStudent(id);

        String generatedOtp = OtpService.generateOtp();
        System.out.println("(SMS) OTP sent to " + Validator.maskMobile(student.getMobileNo()) + " : " + generatedOtp);
        String enteredOtp = readRawLine("Enter OTP to confirm delete: ");

        System.out.println("Generated OTP : " + generatedOtp);
        System.out.println("Entered OTP   : " + enteredOtp);
        OtpService.verify(generatedOtp, enteredOtp);
        System.out.println("OTP VERIFIED SUCCESSFULLY");

        Student deleted = service.deleteStudent(id);
        System.out.println("Student " + deleted.getName() + " deleted successfully. (Option 10 can undo this.)");

        student = null;
        deleted = null;
        System.gc();
    }

    private static void updateStudent() throws StudentException {
        if (isEmpty()) {
            return;
        }
        int id = readInt("Enter Student ID to update: ");
        Student student = service.findStudent(id);

        Student before = student.clone();

        System.out.println("What do you want to update?");
        System.out.println("1. Name");
        System.out.println("2. Mobile No");
        System.out.println("3. Email ID");
        System.out.println("4. Course");
        System.out.println("5. Marks");
        System.out.println("6. All details");
        int option = readInt("Enter option: ");

        switch (option) {
            case 1:
                student.setName(readName("Enter new Name: "));
                break;
            case 2:
                student.setMobileNo(readMobile("Enter new Mobile No: "));
                break;
            case 3:
                student.setEmailId(readEmailOrGenerate(student.getName(), student.getStdId()));
                break;
            case 4:
                student.setCourse(readText("Enter new Course: "));
                break;
            case 5:
                student.setMarks(readMarks());
                break;
            case 6:
                student.setName(readName("Enter new Name: "));
                student.setMobileNo(readMobile("Enter new Mobile No: "));
                student.setEmailId(readEmailOrGenerate(student.getName(), student.getStdId()));
                student.setCourse(readText("Enter new Course: "));
                student.setMarks(readMarks());
                break;
            default:
                System.out.println("Invalid option. Nothing updated.");
                return;
        }

        service.updateStudent(student);
        System.out.println("Student updated successfully.");
        System.out.println("BEFORE (cloned copy):");
        before.display();
        System.out.println("AFTER:");
        student.display();
        System.out.println("-----------------------------------");
    }

    private static void displayAllStudents() throws StudentException {
        if (isEmpty()) {
            return;
        }
        System.out.println("Sort by: 1. ID (Comparable)  2. Name (Comparator)  3. Total marks (Comparator)");
        int option = readInt("Enter option: ");

        List<Student> all;
        if (option == 2) {
            all = service.getAllStudents(new StudentNameComparator());
        } else if (option == 3) {
            all = service.getAllStudents(new StudentTotalComparator());
        } else {
            all = service.getAllStudents();
        }

        System.out.println("All Students (" + all.size() + "):");
        for (Student s : all) {
            s.display();
        }
        System.out.println("-----------------------------------");
    }

    private static void displayParticularStudent() throws StudentException {
        if (isEmpty()) {
            return;
        }
        int id = readInt("Enter Student ID: ");
        Student student = service.findStudent(id);
        student.display();
        System.out.println("-----------------------------------");

        String name = student.getName();
        System.out.println("NAME IN UPPERCASE : " + name.toUpperCase());
        System.out.println("NAME LENGTH       : " + name.length());
        System.out.println("FIRST CHARACTER   : " + name.charAt(0));
        System.out.println("LAST CHARACTER    : " + name.charAt(name.length() - 1));
        System.out.println("NO OF WORDS       : " + name.split("\\s+").length);
        System.out.println("DAYS SINCE JOINED : " + ChronoUnit.DAYS.between(student.getJoinDate(), LocalDate.now()));
        System.out.println("VIEWS (transient) : " + student.getViewCount());
        System.out.println("toString()        : " + student);
        System.out.println("hashCode()        : " + student.hashCode());
    }

    private static void showTotals() throws StudentException {
        System.out.println("Total no of students       : " + service.getTotalStudents() + " / " + service.getCapacity());
        System.out.println("Storage                    : " + service.getStorageName());
        System.out.println("Deleted students to undo   : " + service.getUndoCount() + " (Stack)");
        System.out.println("Student objects created    : " + Student.getObjectsCreated() + " (static variable)");
    }

    private static void searchByName() throws StudentException {
        if (isEmpty()) {
            return;
        }
        String name = readText("Enter name to search: ");
        List<Student> results = service.findStudent(name);

        if (results.isEmpty()) {
            System.out.println("No students found matching \"" + name + "\".");
            return;
        }
        System.out.println("Search Result:");
        for (Student s : results) {
            s.display();
        }
        System.out.println("-----------------------------------");
        System.out.println(results.size() + (results.size() == 1 ? " student" : " students") + " found.");
    }

    private static void showReportCard() throws StudentException {
        if (isEmpty()) {
            return;
        }
        int id = readInt("Enter Student ID: ");
        Student student = service.findStudent(id);
        Reportable report = student;
        System.out.println(report.generateReport());

        if (readYesNo("Save this report to a file? (y/n): ")) {
            try {
                File file = FileManager.saveReport(student);
                System.out.println("Saved to " + file.getAbsolutePath() + " (" + file.length() + " bytes)");
            } catch (IOException e) {
                System.out.println("Could not save report: " + e.getMessage());
            }
        }
    }

    private static void showMarksSummary() throws StudentException {
        if (isEmpty()) {
            return;
        }
        List<Student> all = service.getAllStudents();
        int[][] table = service.getMarksTable(all);

        StringBuilder header = new StringBuilder(String.format("%-6s %-18s", "ID", "Name"));
        for (String subject : Student.SUBJECTS) {
            header.append(String.format("%7s", subject));
        }
        header.append(String.format("%7s %6s", "Total", "Grade"));
        System.out.println(header);

        for (int i = 0; i < table.length; i++) {
            StringBuilder row = new StringBuilder(
                    String.format("%-6d %-18s", all.get(i).getStdId(), all.get(i).getName()));
            for (int j = 0; j < table[i].length; j++) {
                row.append(String.format("%7d", table[i][j]));
            }
            row.append(String.format("%7d %6s", all.get(i).getTotal(), all.get(i).getGrade()));
            System.out.println(row);
        }

        System.out.println();
        for (int j = 0; j < Student.SUBJECTS.length; j++) {
            Integer highest = Integer.MIN_VALUE;
            int topperIndex = 0;
            int sum = 0;
            for (int i = 0; i < table.length; i++) {
                sum += table[i][j];
                if (table[i][j] > highest) {
                    highest = table[i][j];
                    topperIndex = i;
                }
            }
            Double average = (double) sum / table.length;
            System.out.println(String.format("%-6s average: %6.2f   topper: %s (%d)",
                    Student.SUBJECTS[j], average, all.get(topperIndex).getName(), highest));
        }

        System.out.println();
        System.out.println("Top rankers (PriorityQueue):");
        int rank = 1;
        for (Student s : service.topRankers(all, 3)) {
            System.out.println("  " + rank++ + ". " + s.getName() + " - " + s.getTotal());
        }

        System.out.println("Students per grade (TreeMap) : " + service.countByGrade(all));
        System.out.println("Students per course (HashMap): " + service.countByCourse(all));

        Student failed = service.findFirstFailedStudent(all);
        System.out.println();
        if (failed == null) {
            System.out.println("All students passed.");
        } else {
            System.out.println("Attention: " + failed.getName() + " (ID " + failed.getStdId()
                    + ") has failed a subject.");
        }
    }

    private static void undoLastDelete() throws StudentException {
        Student restored = service.undoLastDelete();
        System.out.println("Restored " + restored.getName() + " (ID " + restored.getStdId() + ").");
    }

    private static void filesMenu() throws StudentException {
        int option;
        do {
            System.out.println();
            System.out.println("Files (java.io):");
            System.out.println(" 1. Export all students to a text file (Writer)");
            System.out.println(" 2. Show the exported file (InputStream)");
            System.out.println(" 3. Backup all students (Serialization - ObjectOutputStream)");
            System.out.println(" 4. Restore students from backup (ObjectInputStream)");
            System.out.println(" 5. Storage & file information (File class)");
            System.out.println(" 0. Back to main menu");
            option = readInt("Enter option: ");

            try {
                switch (option) {
                    case 1: {
                        File file = FileManager.exportStudents(service.getAllStudents());
                        System.out.println("Exported to " + file.getAbsolutePath() + " (" + file.length() + " bytes)");
                        break;
                    }
                    case 2:
                        if (!FileManager.EXPORT_FILE.exists()) {
                            System.out.println("Nothing exported yet. Use option 1 first.");
                        } else {
                            System.out.println(FileManager.readText(FileManager.EXPORT_FILE));
                        }
                        break;
                    case 3: {
                        List<Student> all = service.getAllStudents();
                        FileManager.backup(all);
                        System.out.println("Backed up " + all.size() + " students to "
                                + FileManager.BACKUP_FILE.getAbsolutePath());
                        break;
                    }
                    case 4:
                        restoreFromBackup();
                        break;
                    case 5:
                        showFileInformation();
                        break;
                    case 0:
                        break;
                    default:
                        System.out.println("Invalid option.");
                }
            } catch (IOException e) {
                System.out.println("File error: " + e.getMessage());
            }
        } while (option != 0);
    }

    private static void restoreFromBackup() throws IOException, StudentException {
        if (!FileManager.BACKUP_FILE.exists()) {
            System.out.println("No backup found. Use option 3 first.");
            return;
        }
        List<Student> saved;
        try {
            saved = FileManager.restore();
        } catch (ClassNotFoundException e) {
            throw new IOException("Backup file is not compatible: " + e.getMessage());
        }

        int restored = 0;
        int skipped = 0;
        for (Student s : saved) {
            try {
                service.addStudent(s);
                restored++;
            } catch (StudentException e) {
                skipped++;
            }
        }
        System.out.println("Backup contains " + saved.size() + " students: " + restored + " restored, "
                + skipped + " skipped (already present or no space).");
    }

    private static void showFileInformation() {
        File[] files = {FileManager.DATA_FOLDER, FileManager.EXPORT_FILE,
                FileManager.BACKUP_FILE, FileManager.CONFIG_FILE};
        for (File f : files) {
            String details;
            if (!f.exists()) {
                details = "not created yet";
            } else if (f.isDirectory()) {
                String[] children = f.list();
                details = "folder, " + (children == null ? 0 : children.length) + " item(s)";
            } else {
                details = "file, " + f.length() + " bytes";
            }
            System.out.println(String.format("%-40s %s", f.getPath(), details));
        }
        System.out.println("Data folder location: " + FileManager.DATA_FOLDER.getAbsolutePath());
        System.out.println("Storage in use      : " + service.getStorageName());
        System.out.println("Auto-backup thread  : " + autoBackup.getLastStatus());
    }

    private static void showActivityLog() {
        Vector<String> log = service.getActivityLog();
        System.out.println("Activity log (Vector + Enumeration), " + log.size() + " entries:");
        Enumeration<String> entries = log.elements();
        while (entries.hasMoreElements()) {
            System.out.println("  " + entries.nextElement());
        }
    }

    private static void showClassInformation() {
        Person person = new Student();
        Class<?> c = person.getClass();

        System.out.println("Reference type        : Person");
        System.out.println("Object (runtime) class: " + c.getName());
        System.out.println("person.getRole()      : " + person.getRole() + "  <- runtime polymorphism");
        System.out.println("person instanceof Student : " + (person instanceof Student));
        System.out.println();

        System.out.println("Inheritance chain     : " + c.getSimpleName()
                + " -> " + c.getSuperclass().getSimpleName()
                + " -> " + c.getSuperclass().getSuperclass().getName());
        System.out.println("Is Person abstract?   : " + Modifier.isAbstract(Person.class.getModifiers()));
        System.out.println("Is Validator final?   : " + Modifier.isFinal(Validator.class.getModifiers()));
        System.out.println("Student implements    : " + simpleNames(c.getInterfaces())
                + " <- multiple inheritance through interfaces");
        System.out.println("Person implements     : " + simpleNames(Person.class.getInterfaces()));

        Class<?> daoClass = service.getDao().getClass();
        StringBuilder chain = new StringBuilder(daoClass.getSimpleName());
        Class<?> parent = daoClass.getSuperclass();
        while (parent != null) {
            chain.append(" -> ").append(parent.getSimpleName());
            parent = parent.getSuperclass();
        }
        System.out.println("Storage class chain   : " + chain);
        System.out.println("Grade enum values     : " + Arrays.toString(Grade.values()));
        System.out.println();

        StringBuilder sb = new StringBuilder("  ");
        int count = 0;
        for (Method m : c.getDeclaredMethods()) {
            if (m.isBridge()) {
                continue;
            }
            sb.append(m.getName()).append("  ");
            count++;
        }
        System.out.println("Methods declared in Student (" + count + "):");
        System.out.println(sb);
        System.out.println();

        System.out.println("Hierarchical inheritance: Person -> Student, Person -> Faculty");
        Person[] people = {
                new Student(1, "Chandra Vudutha", "9876543210", "chandra.vudutha1@college.com"),
                new Faculty("Ravi Kumar", "9123456780", "ravi.kumar@college.com", "Java")
        };
        for (Person p : people) {
            p.display();
        }
        System.out.println("-----------------------------------");
    }

    private static String simpleNames(Class<?>[] classes) {
        StringBuilder sb = new StringBuilder();
        for (Class<?> cls : classes) {
            if (sb.length() > 0) {
                sb.append(", ");
            }
            sb.append(cls.getSimpleName());
        }
        return sb.toString();
    }

    private static void javaConceptsMenu() throws StudentException {
        int option;
        do {
            System.out.println();
            System.out.println("Java concepts demo:");
            System.out.println(" 1. Datatypes & wrapper classes");
            System.out.println(" 2. Operators");
            System.out.println(" 3. String immutability, StringBuffer & StringBuilder");
            System.out.println(" 4. OTP: String vs String.valueOf() vs Integer.parseInt()");
            System.out.println(" 5. final vs finally vs finalize");
            System.out.println(" 6. Command line arguments");
            System.out.println(" 7. Exceptions (checked, unchecked, user defined, Error)");
            System.out.println(" 8. Multi-threading (Thread, Runnable, wait/notify, daemon)");
            System.out.println(" 9. Collection framework (List, Set, Queue, Map, cursors)");
            System.out.println("10. Scientific calculator (Math class)");
            System.out.println("11. Date & time (java.util.Date, java.sql.Date, java.time)");
            System.out.println("12. Java 8 features (lambda, functional interfaces, streams, Optional, Base64)");
            System.out.println(" 0. Back to main menu");
            option = readInt("Enter option: ");
            System.out.println();

            switch (option) {
                case 1:
                    demoDatatypesAndWrappers();
                    break;
                case 2:
                    demoOperators();
                    break;
                case 3:
                    demoStrings();
                    break;
                case 4:
                    demoOtpTypes();
                    break;
                case 5:
                    demoFinalFinallyFinalize();
                    break;
                case 6:
                    demoCommandLineArguments();
                    break;
                case 7:
                    demoExceptions();
                    break;
                case 8:
                    demoThreads();
                    break;
                case 9:
                    demoCollections();
                    break;
                case 10:
                    scientificCalculator();
                    break;
                case 11:
                    demoDateTime();
                    break;
                case 12:
                    demoJava8Features();
                    break;
                case 0:
                    break;
                default:
                    System.out.println("Invalid option.");
            }
        } while (option != 0);
    }

    private static void demoDatatypesAndWrappers() {
        System.out.println(String.format("%-8s %-6s %-22s %s", "Type", "Bits", "Minimum", "Maximum"));
        System.out.println(String.format("%-8s %-6d %-22d %d", "byte", Byte.SIZE, Byte.MIN_VALUE, Byte.MAX_VALUE));
        System.out.println(String.format("%-8s %-6d %-22d %d", "short", Short.SIZE, Short.MIN_VALUE, Short.MAX_VALUE));
        System.out.println(String.format("%-8s %-6d %-22d %d", "int", Integer.SIZE, Integer.MIN_VALUE, Integer.MAX_VALUE));
        System.out.println(String.format("%-8s %-6d %-22d %d", "long", Long.SIZE, Long.MIN_VALUE, Long.MAX_VALUE));
        System.out.println(String.format("%-8s %-6d %-22s %s", "float", Float.SIZE, -Float.MAX_VALUE, Float.MAX_VALUE));
        System.out.println(String.format("%-8s %-6d %-22s %s", "double", Double.SIZE, -Double.MAX_VALUE, Double.MAX_VALUE));
        System.out.println(String.format("%-8s %-6d %-22d %d", "char", Character.SIZE,
                (int) Character.MIN_VALUE, (int) Character.MAX_VALUE));
        System.out.println(String.format("%-8s %-6s %-22s %s", "boolean", "-", Boolean.FALSE, Boolean.TRUE));
        System.out.println();

        byte b = Byte.MAX_VALUE;
        b++;
        System.out.println("byte 127 + 1           = " + b + "  (overflow: goes past the range)");

        long big = 9876543210L;
        float f = 81.66f;
        double d = 81.666666;
        char ch = 'C';
        boolean passed = true;
        System.out.println("long / float / double = " + big + " / " + f + " / " + d);
        System.out.println("char / boolean        = " + ch + " / " + passed);
        System.out.println("char 'C' as int       = " + (int) ch);
        System.out.println();

        int marks = 85;
        Integer boxed = marks;
        int unboxed = boxed;
        System.out.println("Auto boxing   int -> Integer : " + boxed);
        System.out.println("Unboxing      Integer -> int : " + unboxed);
        System.out.println("Integer.parseInt(\"143\") + 143 = " + (Integer.parseInt("143") + 143));
        System.out.println("String.valueOf(143) + 143     = " + (String.valueOf(143) + 143));
        System.out.println("Double.parseDouble(\"81.66\")   = " + Double.parseDouble("81.66"));
        System.out.println("Character.isDigit('7')        = " + Character.isDigit('7'));
        System.out.println("Boolean.parseBoolean(\"TRUE\")  = " + Boolean.parseBoolean("TRUE"));
    }

    private static void demoOperators() {
        int a = 10;
        int b = 3;
        System.out.println("a = " + a + ", b = " + b);
        System.out.println();
        System.out.println("Arithmetic : a+b=" + (a + b) + "  a-b=" + (a - b) + "  a*b=" + (a * b)
                + "  a/b=" + (a / b) + "  a%b=" + (a % b));
        System.out.println("Relational : a>b=" + (a > b) + "  a<b=" + (a < b) + "  a>=b=" + (a >= b)
                + "  a<=b=" + (a <= b) + "  a==b=" + (a == b) + "  a!=b=" + (a != b));
        System.out.println("Logical    : (a>5 && b>5)=" + (a > 5 && b > 5) + "  (a>5 || b>5)=" + (a > 5 || b > 5)
                + "  !(a>5)=" + !(a > 5));
        System.out.println("Bitwise    : a&b=" + (a & b) + "  a|b=" + (a | b) + "  a^b=" + (a ^ b)
                + "  ~a=" + (~a) + "  a<<1=" + (a << 1) + "  a>>1=" + (a >> 1));

        int x = 5;
        System.out.print("Inc/Dec    : x=" + x);
        System.out.print("  x++=" + (x++));
        System.out.print("  now x=" + x);
        System.out.print("  ++x=" + (++x));
        System.out.println("  --x=" + (--x));

        int c = 20;
        c += 5;
        System.out.print("Compound   : c=20; c+=5 -> " + c);
        c -= 3;
        System.out.print("; c-=3 -> " + c);
        c *= 2;
        System.out.print("; c*=2 -> " + c);
        c /= 4;
        System.out.print("; c/=4 -> " + c);
        c %= 5;
        System.out.println("; c%=5 -> " + c);

        String result = (a > b) ? "a is greater" : "b is greater";
        System.out.println("Conditional: (a > b) ? ... -> " + result);
    }

    private static void demoStrings() {
        String s = "Hello";
        System.out.println(s);
        s.concat(" World");
        System.out.println(s);
        s = s.concat(" World");
        System.out.println(s);
        System.out.println();

        String str = "Java";
        String[] operations = {
                "concat(\" Programming\")", "toUpperCase()", "replace(\"Java\", \"Python\")",
                "substring(1)", "toLowerCase()"
        };
        String[] results = {
                str.concat(" Programming"), str.toUpperCase(), str.replace("Java", "Python"),
                str.substring(1), str.toLowerCase()
        };
        for (int i = 0; i < operations.length; i++) {
            System.out.println((i + 1) + ". " + operations[i]);
            System.out.println("   Returned value : " + results[i]);
            System.out.println("   Original after : " + str);
        }

        String before = str;
        str = str + " Rocks";
        System.out.println("6. str = str + \" Rocks\" -> new object? " + (before != str)
                + "  (old object still holds \"" + before + "\")");
        System.out.println("The original String object is not modified.");
        System.out.println();

        String literal1 = "Java";
        String literal2 = "Java";
        String object = new String("Java");
        System.out.println("\"Java\" == \"Java\"             : " + (literal1 == literal2) + "  (same object from String pool)");
        System.out.println("\"Java\" == new String(\"Java\") : " + (literal1 == object) + "  (different objects)");
        System.out.println("\"Java\".equals(new String())  : " + literal1.equals(object) + "  (same content)");
        System.out.println();

        StringBuffer buffer = new StringBuffer("Java");
        buffer.append(" Full Stack");
        System.out.println("StringBuffer  (mutable, thread-safe)    : " + buffer);

        StringBuilder builder = new StringBuilder("Java");
        builder.append(" Full Stack").insert(0, "Learn ");
        System.out.println("StringBuilder (mutable, not thread-safe): " + builder);
        System.out.println("StringBuilder reverse()                 : " + builder.reverse());

        String word = "rajnikanthiiiii";
        int count = 0;
        for (char letter : word.toCharArray()) {
            if (letter == 'i') {
                count++;
            }
        }
        System.out.println();
        System.out.println("Count of 'i' in \"" + word + "\" : " + count);
        System.out.println("Replace 'i' with 'k'          : " + word.replace('i', 'k'));
    }

    private static void demoOtpTypes() {
        String otpText = "012345";
        int otpNumber = Integer.parseInt(otpText);
        String backToText = String.valueOf(otpNumber);

        System.out.println("As String              : " + otpText + "  (length " + otpText.length() + ")");
        System.out.println("Integer.parseInt()     : " + otpNumber + "   (leading zero lost)");
        System.out.println("String.valueOf(int)    : " + backToText + "   (length " + backToText.length() + ")");
        System.out.println("Original equals copy?  : " + otpText.equals(backToText));

        try {
            Integer.parseInt("12a456");
        } catch (NumberFormatException e) {
            System.out.println("Integer.parseInt(\"12a456\") -> NumberFormatException");
        }
        System.out.println("Conclusion: an OTP is a code, not a number -> treat it as a String.");
    }

    private static void demoFinalFinallyFinalize() {
        final int passMarks = 35;
        System.out.println("final variable  : passMarks = " + passMarks + " (cannot be reassigned)");
        System.out.println("final class     : Validator is final -> "
                + Modifier.isFinal(Validator.class.getModifiers()) + " (cannot be extended)");
        System.out.println("final constant  : Student.SUBJECTS is static final");
        System.out.println();

        try {
            System.out.println("try block       : converting \"abc\" to int...");
            Integer.parseInt("abc");
        } catch (NumberFormatException e) {
            System.out.println("catch block     : " + e.getMessage());
        } finally {
            System.out.println("finally block   : always runs, with or without an exception");
        }
        System.out.println();

        Student temp = new Student(999, "Temp Student", "9999999999", "temp@college.com");
        System.out.println("finalize()      : created " + temp.getName() + ", setting reference to null...");
        temp = null;
        System.gc();
        sleepQuietly(300);
        System.out.println("                  System.gc() is only a request; finalize() runs if the GC collects it.");
    }

    private static void demoCommandLineArguments() {
        System.out.println("Arguments received: " + commandLineArgs.length);
        for (int i = 0; i < commandLineArgs.length; i++) {
            System.out.println("  args[" + i + "] = " + commandLineArgs[i]);
        }
        System.out.println("args[0] (if a number) sets the maximum number of students.");
        System.out.println("Example: java com.chandra.StudentManagementSystem 5");
    }

    private static void demoExceptions() {
        System.out.println("Unchecked (runtime) exceptions:");
        int zero = 0;
        try {
            System.out.println(10 / zero);
        } catch (ArithmeticException e) {
            System.out.println("  ArithmeticException            : " + e.getMessage());
        }
        try {
            String text = null;
            System.out.println(text.length());
        } catch (NullPointerException e) {
            System.out.println("  NullPointerException           : calling a method on null");
        }
        try {
            int[] numbers = new int[3];
            numbers[5] = 10;
        } catch (ArrayIndexOutOfBoundsException e) {
            System.out.println("  ArrayIndexOutOfBoundsException : " + e.getMessage());
        }
        try {
            Object value = "Java";
            Integer number = (Integer) value;
            System.out.println(number);
        } catch (ClassCastException e) {
            System.out.println("  ClassCastException             : String cannot become Integer");
        }
        try {
            Integer.parseInt("12a");
        } catch (NumberFormatException e) {
            System.out.println("  NumberFormatException          : " + e.getMessage());
        }
        System.out.println();

        System.out.println("Checked (compile time) exceptions - the compiler forces try/catch or throws:");
        try {
            riskyMethod(1);
        } catch (IOException | StudentException e) {
            System.out.println("  " + e.getClass().getSimpleName() + " : " + e.getMessage());
        }
        try {
            riskyMethod(2);
        } catch (IOException | StudentException e) {
            System.out.println("  " + e.getClass().getSimpleName() + " : " + e.getMessage());
        } finally {
            System.out.println("  finally runs every time");
        }
        System.out.println();

        System.out.println("User defined exception hierarchy:");
        System.out.println("  StudentNotFoundException -> " + StudentNotFoundException.class.getSuperclass().getSimpleName()
                + " -> " + StudentException.class.getSuperclass().getSimpleName());
        System.out.println();

        System.out.println("Error (not an Exception):");
        try {
            recurseForever(1);
        } catch (StackOverflowError e) {
            System.out.println("  StackOverflowError: a method called itself until the stack memory ran out");
        }
    }

    private static void riskyMethod(int option) throws IOException, StudentException {
        if (option == 1) {
            try (FileReader reader = new FileReader("no_such_file.txt")) {
                System.out.println(reader.read());
            }
        } else {
            throw new StudentNotFoundException(404);
        }
    }

    private static int recurseForever(int depth) {
        return recurseForever(depth + 1) + 1;
    }

    private static void demoThreads() throws StudentException {
        Thread main = Thread.currentThread();
        System.out.println("Current thread: " + main.getName() + " (id " + main.getId() + ", priority "
                + main.getPriority() + ")");
        System.out.println();

        System.out.println("1) Runnable: task 1-100 split into 4 sub-tasks");
        SumTask[] tasks = {new SumTask(1, 25), new SumTask(26, 50), new SumTask(51, 75), new SumTask(76, 100)};
        Thread[] workers = new Thread[tasks.length];
        for (int i = 0; i < tasks.length; i++) {
            workers[i] = new Thread(tasks[i], "Worker-" + (i + 1));
        }
        System.out.println("   Life cycle: before start()  -> " + workers[0].getState());
        for (Thread t : workers) {
            t.start();
        }
        long total = 0;
        for (int i = 0; i < workers.length; i++) {
            joinQuietly(workers[i]);
            total += tasks[i].getResult();
        }
        System.out.println("   Life cycle: after finishing -> " + workers[0].getState());
        System.out.println("   Total of all sub-tasks = " + total);
        System.out.println();

        System.out.println("2) Extending Thread: race game (start -> checkpoint 50 -> finish 100)");
        RaceTrack track = new RaceTrack();
        Runner[] runners = {new Runner("Chandra", track), new Runner("Ravi", track), new Runner("Anitha", track)};
        runners[0].setPriority(Thread.MAX_PRIORITY);
        runners[2].setPriority(Thread.MIN_PRIORITY);
        for (Runner r : runners) {
            r.start();
        }
        for (Runner r : runners) {
            joinQuietly(r);
        }
        System.out.println("   Started first    : " + track.getStartOrder());
        System.out.println("   Checkpoint order : " + track.getCheckpointOrder());
        System.out.println("   Finish order     : " + track.getFinishOrder());
        System.out.println("   (Priorities are only hints to the thread scheduler; results change every run.)");
        System.out.println();

        System.out.println("3) Inter-thread communication: admission desk (wait / notifyAll, Queue of size 2)");
        Student[] applicants = {
                new Student(9001, "Kiran Rao", "9000000001", "kiran.rao9001@college.com", "Java", new int[]{72, 68, 80}),
                new Student(9002, "Meena Iyer", "9000000002", "meena.iyer9002@college.com", "SQL", new int[]{91, 88, 95}),
                new Student(9003, "Suresh Babu", "9000000003", "suresh.babu9003@college.com", "React", new int[]{45, 30, 52}),
                new Student(9004, "Lakshmi Devi", "9000000004", "lakshmi.devi9004@college.com", "Java", new int[]{66, 74, 70})
        };
        boolean register = readYesNo("   Register these 4 sample applicants into the system? (y/n): ");
        AdmissionDesk desk = new AdmissionDesk(2);
        Thread producer = new Thread(new AdmissionProducer(desk, applicants), "Applicants");
        AdmissionClerk clerk = new AdmissionClerk(desk, service, register);
        clerk.start();
        producer.start();
        joinQuietly(producer);
        joinQuietly(clerk);
        System.out.println("   Clerk processed " + clerk.getProcessed() + " applicants.");
        System.out.println();

        System.out.println("4) Daemon thread (gives services to other threads, like the GC):");
        System.out.println("   " + autoBackup.getName() + " -> daemon=" + autoBackup.isDaemon() + ", state="
                + autoBackup.getState() + ", priority=" + autoBackup.getPriority());
        System.out.println("   " + autoBackup.getLastStatus());
        System.out.println();
        System.out.println("Thread safety: StudentService methods are synchronized, so the clerk thread and the");
        System.out.println("auto-backup thread never change the data at the same time.");
        System.out.println("Dead lock: two threads each holding a lock the other needs wait forever - avoided");
        System.out.println("here by using only one lock (the service object) at a time.");
    }

    private static void demoCollections() throws StudentException {
        List<Student> students = service.getAllStudents();
        if (students.isEmpty()) {
            students = sampleStudents();
            System.out.println("(No students yet - using sample students)");
            System.out.println();
        }

        List<String> names = new ArrayList<>();
        for (Student s : students) {
            names.add(s.getName());
        }
        names.add(names.get(0));
        System.out.println("LIST");
        System.out.println("  ArrayList  (duplicates, insertion order)   : " + names);

        LinkedList<String> linked = new LinkedList<>(names);
        linked.addFirst("FIRST");
        linked.removeLast();
        System.out.println("  LinkedList (addFirst / removeLast)          : " + linked);

        Vector<String> vector = new Vector<>(names);
        StringBuilder fromEnumeration = new StringBuilder();
        Enumeration<String> en = vector.elements();
        while (en.hasMoreElements()) {
            fromEnumeration.append(en.nextElement()).append(" | ");
        }
        System.out.println("  Vector + Enumeration (legacy, thread-safe)  : " + fromEnumeration);

        Stack<String> stack = new Stack<>();
        for (String n : names) {
            stack.push(n);
        }
        System.out.println("  Stack (LIFO) peek=" + stack.peek() + ", pop=" + stack.pop() + ", now " + stack);
        System.out.println();

        System.out.println("SET");
        System.out.println("  HashSet       (no duplicates, any order)    : " + new HashSet<>(names));
        System.out.println("  LinkedHashSet (no duplicates, insert order) : " + new LinkedHashSet<>(names));
        System.out.println("  TreeSet       (sorted, natural order)       : " + new TreeSet<>(names));
        TreeSet<Student> byTotal = new TreeSet<>(new StudentTotalComparator());
        byTotal.addAll(students);
        StringBuilder ranking = new StringBuilder();
        for (Student s : byTotal) {
            ranking.append(s.getName()).append("=").append(s.getTotal()).append("  ");
        }
        System.out.println("  TreeSet with Comparator (by total marks)    : " + ranking);
        System.out.println();

        System.out.println("QUEUE");
        PriorityQueue<Integer> totals = new PriorityQueue<>();
        for (Student s : students) {
            totals.offer(s.getTotal());
        }
        StringBuilder polled = new StringBuilder();
        while (!totals.isEmpty()) {
            polled.append(totals.poll()).append(' ');
        }
        System.out.println("  PriorityQueue poll() (smallest first)       : " + polled);
        Queue<String> fifo = new ArrayDeque<>(names);
        System.out.println("  ArrayDeque FIFO poll() -> " + fifo.poll() + ", remaining " + fifo);
        System.out.println();

        System.out.println("MAP (key, value)");
        Map<Integer, String> hashMap = new HashMap<>();
        Map<Integer, String> linkedHashMap = new LinkedHashMap<>();
        for (int i = students.size() - 1; i >= 0; i--) {
            hashMap.put(students.get(i).getStdId(), students.get(i).getName());
            linkedHashMap.put(students.get(i).getStdId(), students.get(i).getName());
        }
        System.out.println("  HashMap       (any order)                   : " + hashMap);
        System.out.println("  LinkedHashMap (insertion order)             : " + linkedHashMap);
        System.out.println("  TreeMap       (sorted keys)                 : " + new TreeMap<>(hashMap));

        Hashtable<String, Integer> courses = new Hashtable<>(service.countByCourse(students));
        System.out.println("  Hashtable (thread-safe) students per course : " + courses);

        Properties props = new Properties();
        props.setProperty("college", "Chandra College");
        props.setProperty("city", "Hyderabad");
        System.out.println("  Properties (String keys & values)           : " + props);

        String key1 = new String("java");
        String key2 = new String("java");
        Map<String, Integer> normal = new HashMap<>();
        Map<String, Integer> identity = new IdentityHashMap<>();
        normal.put(key1, 1);
        normal.put(key2, 2);
        identity.put(key1, 1);
        identity.put(key2, 2);
        System.out.println("  HashMap uses equals(), size = " + normal.size()
                + " | IdentityHashMap uses ==, size = " + identity.size());

        Map<Object, String> weak = new WeakHashMap<>();
        Object weakKey = new Object();
        weak.put(weakKey, "temporary");
        weakKey = null;
        System.gc();
        sleepQuietly(200);
        System.out.println("  WeakHashMap after key=null and gc(), size = " + weak.size()
                + " (0 if the GC removed it)");
        System.out.println();

        System.out.println("CURSORS");
        List<Student> copy = new ArrayList<>(students);
        Iterator<Student> it = copy.iterator();
        while (it.hasNext()) {
            if (it.next().getTotal() < 150) {
                it.remove();
            }
        }
        System.out.println("  Iterator removed students with total < 150, left " + copy.size() + " of " + students.size());
        ListIterator<String> listIt = names.listIterator(names.size());
        StringBuilder backwards = new StringBuilder();
        while (listIt.hasPrevious()) {
            String n = listIt.previous();
            backwards.append(n).append(" <- ");
            listIt.set(n.toUpperCase());
        }
        System.out.println("  ListIterator backwards: " + backwards + " then set() -> " + names);
        System.out.println();

        System.out.println("UTILITY CLASSES");
        List<String> sorted = new ArrayList<>(new LinkedHashSet<>(names));
        Collections.sort(sorted);
        System.out.println("  Collections.sort    : " + sorted);
        Collections.reverse(sorted);
        System.out.println("  Collections.reverse : " + sorted);
        System.out.println("  Collections.max/min : " + Collections.max(sorted) + " / " + Collections.min(sorted));
        System.out.println("  Collections.frequency of first name: " + Collections.frequency(names, names.get(0)));
        List<String> readOnly = Collections.unmodifiableList(sorted);
        try {
            readOnly.add("X");
        } catch (UnsupportedOperationException e) {
            System.out.println("  Collections.unmodifiableList -> add() throws UnsupportedOperationException");
        }

        int[] marksArray = new int[students.size()];
        for (int i = 0; i < students.size(); i++) {
            marksArray[i] = students.get(i).getTotal();
        }
        Arrays.sort(marksArray);
        System.out.println("  Arrays.sort         : " + Arrays.toString(marksArray));
        System.out.println("  Arrays.binarySearch for " + marksArray[0] + " -> index "
                + Arrays.binarySearch(marksArray, marksArray[0]));
        System.out.println("  Arrays.asList       : " + Arrays.asList("Java", "SQL", "React"));
    }

    private static void demoJava8Features() throws StudentException {
        List<Student> loaded = service.getAllStudents();
        if (loaded.isEmpty()) {
            loaded = sampleStudents();
            System.out.println("(No students yet - using sample students)");
            System.out.println();
        }
        final List<Student> students = loaded;

        System.out.println("1) LAMBDA EXPRESSIONS - a short way to write a method with no name");
        Comparator<Student> anonymous = new Comparator<Student>() {
            @Override
            public int compare(Student a, Student b) {
                return a.getName().compareTo(b.getName());
            }
        };
        Comparator<Student> lambda = (a, b) -> a.getName().compareTo(b.getName());
        List<Student> byAnonymous = new ArrayList<>(students);
        List<Student> byLambda = new ArrayList<>(students);
        Collections.sort(byAnonymous, anonymous);
        Collections.sort(byLambda, lambda);
        System.out.println("   Anonymous class (6 lines) and lambda (1 line) give the same order: "
                + byAnonymous.equals(byLambda));
        Runnable greet = () -> System.out.println("   Runnable written as a lambda, running in thread: "
                + Thread.currentThread().getName());
        greet.run();
        System.out.println();

        System.out.println("2) FUNCTIONAL INTERFACE - an interface with only one abstract method");
        MarksCalculator total = (m1, m2, m3) -> m1 + m2 + m3;
        MarksCalculator average = (m1, m2, m3) -> (m1 + m2 + m3) / 3.0;
        MarksCalculator best = (m1, m2, m3) -> Math.max(m1, Math.max(m2, m3));
        System.out.println("   " + total.describe());
        System.out.println("   For marks 85, 78, 82 -> total = " + total.calculate(85, 78, 82)
                + ", average = " + String.format("%.2f", average.calculate(85, 78, 82))
                + ", best = " + best.calculate(85, 78, 82));
        System.out.println();

        System.out.println("3) METHOD REFERENCES - Class::method instead of a lambda");
        System.out.println("   students.stream().map(Student::getName).forEach(System.out::println):");
        students.stream().map(Student::getName).map(name -> "     " + name).forEach(System.out::println);
        Function<String, Integer> parse = Integer::parseInt;
        Supplier<Student> blankStudent = Student::new;
        System.out.println("   Integer::parseInt applied to \"143\", plus 1 -> " + (parse.apply("143") + 1));
        System.out.println("   Student::new (constructor reference) created a student with course: "
                + blankStudent.get().getCourse());
        System.out.println();

        System.out.println("4) java.util.function - Consumer, Predicate, Function, Supplier");
        Consumer<Student> printer = s -> System.out.println("     " + s.getStdId() + "  " + s.getName()
                + "  total " + s.getTotal());
        Predicate<Student> passed = s -> !s.getResult().equals("FAIL");
        Predicate<Student> distinction = s -> s.getAverage() >= 75;
        Function<Student, String> toGradeText = s -> s.getName() + " -> Grade " + s.getGrade();
        Supplier<Integer> nextId = () -> students.stream().mapToInt(Student::getStdId).max().orElse(0) + 1;

        System.out.println("   Consumer (takes a value, returns nothing) prints each student:");
        students.forEach(printer);
        System.out.println("   Predicate (returns true/false): passed = "
                + students.stream().filter(passed).count() + ", passed AND distinction = "
                + students.stream().filter(passed.and(distinction)).count() + ", failed (negate) = "
                + students.stream().filter(passed.negate()).count());
        System.out.println("   Function (takes a value, returns a value): " + toGradeText.apply(students.get(0)));
        System.out.println("   Supplier (takes nothing, returns a value): next free student ID = " + nextId.get());
        System.out.println();

        System.out.println("5) STREAM API - process a collection step by step");
        System.out.println("   filter(total > 200)     : " + students.stream()
                .filter(s -> s.getTotal() > 200)
                .map(Student::getName)
                .collect(Collectors.toList()));
        System.out.println("   map(name to uppercase)  : " + students.stream()
                .map(s -> s.getName().toUpperCase())
                .collect(Collectors.toList()));
        System.out.println("   sorted() names          : " + students.stream()
                .map(Student::getName)
                .sorted()
                .collect(Collectors.toList()));
        System.out.println("   sorted(Comparator) total: " + students.stream()
                .sorted(Comparator.comparingInt(Student::getTotal).reversed())
                .map(s -> s.getName() + "=" + s.getTotal())
                .collect(Collectors.joining(", ")));
        System.out.println("   max() total             : " + students.stream()
                .max(Comparator.comparingInt(Student::getTotal))
                .map(s -> s.getName() + " (" + s.getTotal() + ")")
                .orElse("none"));
        System.out.println("   min() total             : " + students.stream()
                .min(Comparator.comparingInt(Student::getTotal))
                .map(s -> s.getName() + " (" + s.getTotal() + ")")
                .orElse("none"));
        System.out.println("   count() / average()     : " + students.stream().count() + " students, average total "
                + String.format("%.2f", students.stream().mapToInt(Student::getTotal).average().orElse(0)));
        System.out.println("   limit(2) top rankers    : " + students.stream()
                .sorted(new StudentTotalComparator())
                .limit(2)
                .map(Student::getName)
                .collect(Collectors.toList()));
        System.out.println("   groupingBy(grade)       : " + students.stream()
                .collect(Collectors.groupingBy(Student::getGrade, TreeMap::new, Collectors.counting())));
        System.out.println("   anyMatch(failed) / allMatch(passed): "
                + students.stream().anyMatch(passed.negate()) + " / " + students.stream().allMatch(passed));
        System.out.println("   IntStream.rangeClosed(1, 100).sum() = " + IntStream.rangeClosed(1, 100).sum());
        System.out.println();

        System.out.println("6) OPTIONAL - a box that may or may not hold a value (avoids NullPointerException)");
        int existingId = students.get(0).getStdId();
        Optional<Student> found = findWithOptional(students, existingId);
        Optional<Student> missing = findWithOptional(students, 99999);
        System.out.println("   findWithOptional(" + existingId + ").isPresent()  = " + found.isPresent());
        System.out.println("   findWithOptional(99999).isPresent() = " + missing.isPresent());
        System.out.println("   map(Student::getName).orElse(...)   = "
                + missing.map(Student::getName).orElse("No student with ID 99999"));
        found.ifPresent(s -> System.out.println("   ifPresent(...) runs only when found -> " + s.getName()));
        System.out.println("   Optional.ofNullable(null).isPresent() = " + Optional.ofNullable(null).isPresent());
        System.out.println();

        System.out.println("7) java.time - new date and time API (more in option 11)");
        LocalDate today = LocalDate.now();
        System.out.println("   Today: " + today + " (" + today.getDayOfWeek() + "), in 30 days: " + today.plusDays(30)
                + ", leap year: " + today.isLeapYear());
        System.out.println();

        System.out.println("8) BASE64 - turn bytes into plain text and back");
        String original = students.get(0).getName() + " | total " + students.get(0).getTotal();
        String encoded = Base64.getEncoder().encodeToString(original.getBytes(StandardCharsets.UTF_8));
        String decoded = new String(Base64.getDecoder().decode(encoded), StandardCharsets.UTF_8);
        System.out.println("   Original : " + original);
        System.out.println("   Encoded  : " + encoded);
        System.out.println("   Decoded  : " + decoded);
        System.out.println("   Note: Base64 is encoding, not encryption - anyone can decode it.");
        System.out.println();

        System.out.println("Also in this project: default methods in an interface (StudentDao.exists / count) - Java 8.");
    }

    private static Optional<Student> findWithOptional(List<Student> students, int stdId) {
        return students.stream().filter(s -> s.getStdId() == stdId).findFirst();
    }

    private static List<Student> sampleStudents() {
        List<Student> samples = new ArrayList<>();
        samples.add(new Student(1, "Chandra Vudutha", "9876543210", "chandra.vudutha1@college.com",
                "Java Full Stack", new int[]{85, 78, 82}));
        samples.add(new Student(2, "Ravi Kumar", "9898989898", "ravi.kumar2@college.com",
                "Java", new int[]{40, 30, 50}));
        samples.add(new Student(3, "Anitha Reddy", "9123456780", "anitha.reddy3@college.com",
                "Java Full Stack", new int[]{92, 95, 89}));
        return samples;
    }

    private static void scientificCalculator() {
        System.out.println("Scientific calculator (Math class)   PI = " + Math.PI + "   E = " + Math.E);
        int option;
        do {
            System.out.println();
            System.out.println(" 1. Square root      2. Cube root       3. Power (x^y)");
            System.out.println(" 4. Absolute value   5. Round/Ceil/Floor 6. Max & Min");
            System.out.println(" 7. Sin/Cos/Tan      8. Log/Log10/Exp    9. Hypotenuse");
            System.out.println("10. Random number    0. Back");
            option = readInt("Enter option: ");

            switch (option) {
                case 1: {
                    double x = readDouble("  x = ");
                    System.out.println(x < 0 ? "  Square root of a negative number is NaN" : "  sqrt = " + Math.sqrt(x));
                    break;
                }
                case 2:
                    System.out.println("  cbrt = " + Math.cbrt(readDouble("  x = ")));
                    break;
                case 3: {
                    double x = readDouble("  x = ");
                    double y = readDouble("  y = ");
                    System.out.println("  " + x + " ^ " + y + " = " + Math.pow(x, y));
                    break;
                }
                case 4:
                    System.out.println("  abs = " + Math.abs(readDouble("  x = ")));
                    break;
                case 5: {
                    double x = readDouble("  x = ");
                    System.out.println("  round = " + Math.round(x) + ", ceil = " + Math.ceil(x)
                            + ", floor = " + Math.floor(x));
                    break;
                }
                case 6: {
                    double x = readDouble("  x = ");
                    double y = readDouble("  y = ");
                    System.out.println("  max = " + Math.max(x, y) + ", min = " + Math.min(x, y));
                    break;
                }
                case 7: {
                    double degrees = readDouble("  angle in degrees = ");
                    double radians = Math.toRadians(degrees);
                    System.out.println(String.format("  sin = %.4f, cos = %.4f, tan = %.4f",
                            Math.sin(radians), Math.cos(radians), Math.tan(radians)));
                    break;
                }
                case 8: {
                    double x = readDouble("  x = ");
                    if (x <= 0) {
                        System.out.println("  log needs a positive number; exp = " + Math.exp(x));
                    } else {
                        System.out.println("  log = " + Math.log(x) + ", log10 = " + Math.log10(x)
                                + ", exp = " + Math.exp(x));
                    }
                    break;
                }
                case 9: {
                    double a = readDouble("  side a = ");
                    double b = readDouble("  side b = ");
                    System.out.println("  hypotenuse = " + Math.hypot(a, b));
                    break;
                }
                case 10:
                    System.out.println("  Math.random() = " + Math.random()
                            + ", dice roll = " + ((int) (Math.random() * 6) + 1));
                    break;
                case 0:
                    break;
                default:
                    System.out.println("  Invalid option.");
            }
        } while (option != 0);
    }

    private static void demoDateTime() throws StudentException {
        java.util.Date utilDate = new java.util.Date();
        java.sql.Date sqlDate = new java.sql.Date(utilDate.getTime());
        System.out.println("java.util.Date (date + time)      : " + utilDate);
        System.out.println("java.sql.Date  (database format)  : " + sqlDate);
        System.out.println();

        LocalDate today = LocalDate.now();
        LocalDateTime now = LocalDateTime.now();
        System.out.println("java.time.LocalDate.now()         : " + today);
        System.out.println("LocalDateTime formatted           : "
                + now.format(DateTimeFormatter.ofPattern("dd-MM-yyyy hh:mm a")));

        LocalDate dob = LocalDate.of(2002, 8, 15);
        Period age = Period.between(dob, today);
        System.out.println("Age for DOB " + dob + "          : " + age.getYears() + " years, "
                + age.getMonths() + " months, " + age.getDays() + " days");
        System.out.println("Course ends (today + 6 months)    : " + today.plusMonths(6));
        System.out.println();

        List<Student> students = service.getAllStudents();
        if (!students.isEmpty()) {
            System.out.println("Students and their join dates:");
            for (Student s : students) {
                System.out.println("  " + s.getName() + " joined on " + s.getJoinDate()
                        + " (" + s.getJoinDate().getDayOfWeek() + ")");
            }
        }
    }

    private static boolean isEmpty() throws StudentException {
        if (service.isEmpty()) {
            System.out.println("No students available.");
            return true;
        }
        return false;
    }

    private static void joinQuietly(Thread thread) {
        try {
            thread.join();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    private static void sleepQuietly(long millis) {
        try {
            Thread.sleep(millis);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    private static String readRawLine(String message) {
        System.out.print(message);
        return sc.nextLine();
    }

    private static String readLine(String message) {
        return readRawLine(message).trim();
    }

    private static String readLineWithDefault(String label, String defaultValue) {
        String value = readLine(label + " (press Enter for " + defaultValue + "): ");
        return value.isEmpty() ? defaultValue : value;
    }

    private static String readPassword(String message) {
        Console console = System.console();
        if (console != null) {
            char[] password = console.readPassword(message);
            return password == null ? "" : new String(password);
        }
        return readLine(message);
    }

    private static boolean readYesNo(String message) {
        while (true) {
            String answer = readLine(message).toLowerCase();
            if (answer.equals("y") || answer.equals("yes")) {
                return true;
            }
            if (answer.equals("n") || answer.equals("no")) {
                return false;
            }
            System.out.println("Please type y or n.");
        }
    }

    private static int readInt(String message) {
        while (true) {
            String input = readLine(message);
            try {
                return Integer.parseInt(input);
            } catch (NumberFormatException e) {
                System.out.println("Please enter a valid number.");
            }
        }
    }

    private static double readDouble(String message) {
        while (true) {
            String input = readLine(message);
            try {
                return Double.parseDouble(input);
            } catch (NumberFormatException e) {
                System.out.println("Please enter a valid number.");
            }
        }
    }

    private static String readText(String message) {
        String text = readLine(message);
        while (text.isEmpty()) {
            System.out.println("Value cannot be empty.");
            text = readLine(message);
        }
        return text;
    }

    private static String readName(String message) {
        String name = readLine(message);
        while (!Validator.isValidName(name)) {
            System.out.println("Name may contain only letters, spaces and dots.");
            name = readLine(message);
        }
        return Validator.formatName(name);
    }

    private static String readMobile(String message) {
        String mobile = readLine(message);
        while (!Validator.isValidMobile(mobile)) {
            System.out.println("Mobile number must be exactly 10 digits.");
            mobile = readLine(message);
        }
        return mobile;
    }

    private static String readEmailOrGenerate(String name, int stdId) {
        String suggested = Validator.generateEmail(name, stdId);
        String email = readLine("Enter Email ID (press Enter for " + suggested + "): ");
        if (email.isEmpty()) {
            return suggested;
        }
        while (!Validator.isValidEmail(email)) {
            System.out.println("Please enter a valid email (example: name@gmail.com).");
            email = readLine("Enter Email ID: ");
        }
        return email.toLowerCase();
    }

    private static int[] readMarks() {
        int[] marks = new int[Student.SUBJECTS.length];
        System.out.println("Enter marks (0-100):");
        for (int i = 0; i < marks.length; i++) {
            int m;
            do {
                m = readInt("  " + Student.SUBJECTS[i] + " : ");
                if (!Validator.isValidMarks(m)) {
                    System.out.println("  Marks must be between 0 and 100.");
                }
            } while (!Validator.isValidMarks(m));
            marks[i] = m;
        }
        return marks;
    }
}
