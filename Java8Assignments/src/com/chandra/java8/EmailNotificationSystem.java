package com.chandra.java8;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.EnumMap;
import java.util.EnumSet;
import java.util.List;
import java.util.Map;
import java.util.Scanner;
import java.util.Set;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.BiFunction;
import java.util.function.BinaryOperator;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.function.Supplier;
import java.util.function.UnaryOperator;
import java.util.stream.Collectors;

enum Channel {
    EMAIL, SMS, PUSH
}

enum EventType {
    WELCOME("Welcome to Java Full Stack"),
    FEE_DUE("Fee payment reminder"),
    EXAM_RESULT("Your exam result is out"),
    CLASS_CANCELLED("Today's class is cancelled");

    private final String subject;

    EventType(String subject) {
        this.subject = subject;
    }

    String getSubject() {
        return subject;
    }
}

enum Status {
    SENT, FAILED, SKIPPED
}

class Recipient {

    private final String name;
    private final String email;
    private final String phone;
    private final boolean subscribed;
    private final Set<Channel> channels;

    Recipient(String name, String email, String phone, boolean subscribed, Set<Channel> channels) {
        this.name = name;
        this.email = email;
        this.phone = phone;
        this.subscribed = subscribed;
        this.channels = channels;
    }

    String getName() {
        return name;
    }

    String getEmail() {
        return email;
    }

    String getPhone() {
        return phone;
    }

    boolean isSubscribed() {
        return subscribed;
    }

    Set<Channel> getChannels() {
        return channels;
    }
}

class Notification {

    private final int id;
    private final Recipient recipient;
    private final Channel channel;
    private final EventType event;
    private final String subject;
    private final String body;
    private final LocalDateTime createdAt;
    private Status status;
    private String reason = "";

    Notification(int id, Recipient recipient, Channel channel, EventType event, String subject, String body,
                 LocalDateTime createdAt) {
        this.id = id;
        this.recipient = recipient;
        this.channel = channel;
        this.event = event;
        this.subject = subject;
        this.body = body;
        this.createdAt = createdAt;
    }

    int getId() {
        return id;
    }

    Recipient getRecipient() {
        return recipient;
    }

    Channel getChannel() {
        return channel;
    }

    EventType getEvent() {
        return event;
    }

    String getSubject() {
        return subject;
    }

    String getBody() {
        return body;
    }

    LocalDateTime getCreatedAt() {
        return createdAt;
    }

    Status getStatus() {
        return status;
    }

    String getReason() {
        return reason;
    }

    void setResult(Status status, String reason) {
        this.status = status;
        this.reason = reason;
    }
}

@FunctionalInterface
interface NotificationSender {

    String send(Notification notification);

    default NotificationSender withLogging(Consumer<String> logger) {
        return n -> {
            logger.accept("Sending #" + n.getId() + " by " + n.getChannel() + " to " + n.getRecipient().getName());
            return send(n);
        };
    }
}

@FunctionalInterface
interface MessageTemplate {

    String build(Recipient recipient, EventType event);
}

class NotificationService {

    static final Predicate<String> VALID_EMAIL = e -> e != null && e.matches("[^\\s@]+@[^\\s@]+\\.[^\\s@]+");
    static final Predicate<String> VALID_PHONE = p -> p != null && p.matches("[6-9][0-9]{9}");
    static final Predicate<Recipient> SUBSCRIBED = Recipient::isSubscribed;

    private final AtomicInteger counter = new AtomicInteger(1000);
    private final Supplier<Integer> idGenerator = counter::incrementAndGet;
    private final Supplier<LocalDateTime> clock = LocalDateTime::now;

    private final Map<EventType, MessageTemplate> templates = new EnumMap<>(EventType.class);
    private final Map<Channel, NotificationSender> senders = new EnumMap<>(Channel.class);
    private final UnaryOperator<String> signature = body -> body + "\n-- Chandra Vudutha, Java Full Stack Team";
    private final UnaryOperator<String> smsShortener = body -> body.length() > 60 ? body.substring(0, 57) + "..." : body;
    private final BiFunction<EventType, Recipient, String> subjectBuilder =
            (event, r) -> event.getSubject() + " - " + r.getName();
    private final List<Notification> outbox = new ArrayList<>();
    private final List<String> auditLog = new ArrayList<>();
    private final Consumer<String> audit = auditLog::add;

    NotificationService() {
        templates.put(EventType.WELCOME, (r, e) -> "Hi " + r.getName() + ", welcome to the Java Full Stack course!");
        templates.put(EventType.FEE_DUE, (r, e) -> "Dear " + r.getName() + ", your next fee installment is due this week.");
        templates.put(EventType.EXAM_RESULT, (r, e) -> "Hello " + r.getName() + ", your Core Java exam result is now available.");
        templates.put(EventType.CLASS_CANCELLED, (r, e) -> "Hi " + r.getName() + ", today's class is cancelled. Please complete the assignments.");

        senders.put(Channel.EMAIL, this::sendEmail);
        senders.put(Channel.SMS, this::sendSms);
        senders.put(Channel.PUSH, n -> "Push notification delivered to " + n.getRecipient().getName() + "'s app");
    }

    private String sendEmail(Notification n) {
        if (!VALID_EMAIL.test(n.getRecipient().getEmail())) {
            throw new IllegalArgumentException("invalid email address '" + n.getRecipient().getEmail() + "'");
        }
        return "Email delivered to " + n.getRecipient().getEmail();
    }

    private String sendSms(Notification n) {
        if (!VALID_PHONE.test(n.getRecipient().getPhone())) {
            throw new IllegalArgumentException("invalid mobile number '" + n.getRecipient().getPhone() + "'");
        }
        return "SMS delivered to " + n.getRecipient().getPhone();
    }

    List<Notification> process(EventType event, List<Recipient> recipients, Predicate<Recipient> filter) {
        Function<Recipient, List<Notification>> toNotifications = r -> r.getChannels().stream()
                .map(channel -> create(r, channel, event))
                .collect(Collectors.toList());

        List<Notification> batch = recipients.stream()
                .filter(filter)
                .map(toNotifications)
                .flatMap(List::stream)
                .collect(Collectors.toList());

        recipients.stream()
                .filter(filter.negate())
                .forEach(r -> audit.accept("Skipped " + r.getName() + " for " + event + " (unsubscribed or filtered out)"));

        Consumer<Notification> deliver = n -> {
            NotificationSender sender = senders.get(n.getChannel()).withLogging(audit);
            try {
                n.setResult(Status.SENT, sender.send(n));
            } catch (IllegalArgumentException ex) {
                n.setResult(Status.FAILED, ex.getMessage());
            }
        };
        batch.forEach(deliver);
        outbox.addAll(batch);
        return batch;
    }

    private Notification create(Recipient r, Channel channel, EventType event) {
        String body = templates.get(event).build(r, event);
        Function<String, String> formatter = channel == Channel.SMS ? smsShortener : signature;
        return new Notification(idGenerator.get(), r, channel, event, subjectBuilder.apply(event, r),
                formatter.apply(body), clock.get());
    }

    List<Notification> getOutbox() {
        return Collections.unmodifiableList(outbox);
    }

    List<String> getAuditLog() {
        return Collections.unmodifiableList(auditLog);
    }

    Map<Status, Long> countByStatus() {
        return outbox.stream().collect(Collectors.groupingBy(Notification::getStatus, () -> new EnumMap<>(Status.class),
                Collectors.counting()));
    }

    Map<Channel, Long> countByChannel() {
        return outbox.stream().collect(Collectors.groupingBy(Notification::getChannel, () -> new EnumMap<>(Channel.class),
                Collectors.counting()));
    }
}

public class EmailNotificationSystem {

    private static final DateTimeFormatter TIME = DateTimeFormatter.ofPattern("HH:mm:ss");
    private static final Scanner SC = new Scanner(System.in);
    private static final NotificationService SERVICE = new NotificationService();
    private static final List<Recipient> RECIPIENTS = Arrays.asList(
            new Recipient("Chandra Vudutha", "chandra@gmail.com", "9876543210", true, EnumSet.of(Channel.EMAIL, Channel.SMS)),
            new Recipient("Ravi Kumar", "ravi@gmail.com", "9123456780", true, EnumSet.of(Channel.EMAIL)),
            new Recipient("Priya Sharma", "priya.sharma@yahoo.com", "8899776655", true, EnumSet.of(Channel.EMAIL, Channel.PUSH)),
            new Recipient("Kiran Reddy", "kiran.reddy-at-gmail", "1234", true, EnumSet.of(Channel.EMAIL, Channel.SMS)),
            new Recipient("Sneha Rao", "sneha@gmail.com", "9988776655", false, EnumSet.of(Channel.EMAIL)));

    public static void main(String[] args) {
        System.out.println("=====================================================");
        System.out.println("   EMAIL NOTIFICATION SYSTEM - Functional Interfaces");
        System.out.println("   Developed by Chandra Vudutha");
        System.out.println("=====================================================");

        int choice;
        do {
            printMenu();
            choice = readInt("Enter your choice: ");
            switch (choice) {
                case 1:
                    sendForEvent();
                    break;
                case 2:
                    showOutbox(n -> true, "OUTBOX (all notifications)");
                    break;
                case 3:
                    showOutbox(n -> n.getStatus() == Status.FAILED, "FAILED NOTIFICATIONS");
                    break;
                case 4:
                    showSummary();
                    break;
                case 5:
                    SERVICE.getAuditLog().forEach(line -> System.out.println("  " + line));
                    if (SERVICE.getAuditLog().isEmpty()) {
                        System.out.println("Audit log is empty. Send some notifications first (option 1).");
                    }
                    break;
                case 6:
                    functionalInterfaceDemo();
                    break;
                case 0:
                    System.out.println("Goodbye.");
                    break;
                default:
                    System.out.println("Invalid choice. Please enter 0 to 6.");
            }
        } while (choice != 0);
    }

    private static void printMenu() {
        System.out.println();
        System.out.println("---------------- MENU ----------------");
        System.out.println("1. Send notifications for an event");
        System.out.println("2. Show outbox");
        System.out.println("3. Show failed notifications");
        System.out.println("4. Summary (by status and channel)");
        System.out.println("5. Show audit log");
        System.out.println("6. Functional interfaces demo");
        System.out.println("0. Exit");
    }

    private static void sendForEvent() {
        EventType[] events = EventType.values();
        for (int i = 0; i < events.length; i++) {
            System.out.println("  " + (i + 1) + ". " + events[i] + " - " + events[i].getSubject());
        }
        int pick = readInt("Choose event (1-" + events.length + "): ");
        if (pick < 1 || pick > events.length) {
            System.out.println("Invalid event.");
            return;
        }
        EventType event = events[pick - 1];

        System.out.println("  Send to: 1. All subscribed recipients   2. Only Gmail users   3. Only EMAIL-channel users");
        int target = readInt("Choose recipients (1-3): ");
        Predicate<Recipient> filter = NotificationService.SUBSCRIBED;
        if (target == 2) {
            filter = filter.and(r -> r.getEmail().endsWith("@gmail.com"));
        } else if (target == 3) {
            filter = filter.and(r -> r.getChannels().contains(Channel.EMAIL));
        }

        List<Notification> batch = SERVICE.process(event, RECIPIENTS, filter);
        System.out.println();
        System.out.println("Processed " + batch.size() + " notifications for " + event + ":");
        batch.forEach(EmailNotificationSystem::printNotification);
    }

    private static void showOutbox(Predicate<Notification> filter, String title) {
        List<Notification> list = SERVICE.getOutbox().stream().filter(filter).collect(Collectors.toList());
        System.out.println();
        System.out.println(title + " - " + list.size() + " found");
        if (list.isEmpty()) {
            System.out.println("Nothing to show. Send some notifications first (option 1).");
            return;
        }
        list.forEach(EmailNotificationSystem::printNotification);
    }

    private static void printNotification(Notification n) {
        System.out.printf("  #%d [%s] %-6s %-16s %-16s %s%n", n.getId(), n.getCreatedAt().format(TIME), n.getStatus(),
                n.getChannel(), n.getRecipient().getName(), n.getReason());
    }

    private static void showSummary() {
        if (SERVICE.getOutbox().isEmpty()) {
            System.out.println("No notifications yet. Send some first (option 1).");
            return;
        }
        System.out.println();
        System.out.println("By status  : " + SERVICE.countByStatus());
        System.out.println("By channel : " + SERVICE.countByChannel());
        Map<String, List<String>> perRecipient = SERVICE.getOutbox().stream()
                .collect(Collectors.groupingBy(n -> n.getRecipient().getName(),
                        Collectors.mapping(n -> n.getChannel() + ":" + n.getStatus(), Collectors.toList())));
        System.out.println("By recipient:");
        perRecipient.forEach((name, results) -> System.out.println("  " + name + " -> " + results));
        long sent = SERVICE.getOutbox().stream().filter(n -> n.getStatus() == Status.SENT).count();
        System.out.printf("Success rate: %.1f%%%n", sent * 100.0 / SERVICE.getOutbox().size());
    }

    private static void functionalInterfaceDemo() {
        System.out.println();
        System.out.println("1) Custom @FunctionalInterface NotificationSender (one abstract method -> lambda)");
        NotificationSender console = n -> "Printed: " + n.getSubject();
        Notification sample = new Notification(1, RECIPIENTS.get(0), Channel.EMAIL, EventType.WELCOME,
                "Hello from a lambda", "Body", LocalDateTime.now());
        System.out.println("   " + console.send(sample));
        System.out.println("   default method withLogging(...) wraps it:");
        System.out.println("   " + console.withLogging(msg -> System.out.println("   [LOG] " + msg)).send(sample));

        System.out.println("2) Custom @FunctionalInterface MessageTemplate");
        MessageTemplate birthday = (r, e) -> "Happy birthday, " + r.getName() + "!";
        System.out.println("   " + birthday.build(RECIPIENTS.get(1), EventType.WELCOME));

        System.out.println("3) Predicate<T> - test(), and(), or(), negate()");
        Predicate<String> gmail = e -> e.endsWith("@gmail.com");
        RECIPIENTS.forEach(r -> System.out.printf("   %-24s valid=%-5s gmail=%-5s valid AND NOT gmail=%s%n", r.getEmail(),
                NotificationService.VALID_EMAIL.test(r.getEmail()), gmail.test(r.getEmail()),
                NotificationService.VALID_EMAIL.and(gmail.negate()).test(r.getEmail())));

        System.out.println("4) Function<T,R> - apply(), andThen(), compose()");
        Function<String, String> trim = String::trim;
        Function<String, String> upper = String::toUpperCase;
        Function<String, Integer> length = String::length;
        System.out.println("   trim.andThen(upper).apply(\"  fee due  \") = " + trim.andThen(upper).apply("  fee due  "));
        System.out.println("   length.compose(trim).apply(\"  fee due  \") = " + length.compose(trim).apply("  fee due  "));

        System.out.println("5) BiFunction<T,U,R> - two inputs, one result");
        BiFunction<String, Integer, String> repeat = (text, times) -> String.join(" ", Collections.nCopies(times, text));
        System.out.println("   repeat.apply(\"Reminder!\", 3) = " + repeat.apply("Reminder!", 3));

        System.out.println("6) Consumer<T> - accept(), andThen()");
        Consumer<String> print = s -> System.out.println("   Consumer 1: " + s);
        Consumer<String> printLength = s -> System.out.println("   Consumer 2: length " + s.length());
        print.andThen(printLength).accept("Notification queued");

        System.out.println("7) Supplier<T> - get() gives a value, takes nothing");
        Supplier<String> timestamp = () -> LocalDateTime.now().format(TIME);
        Supplier<List<String>> emptyInbox = ArrayList::new;
        System.out.println("   timestamp.get() = " + timestamp.get() + ", emptyInbox.get() = " + emptyInbox.get());

        System.out.println("8) UnaryOperator<T> and BinaryOperator<T>");
        UnaryOperator<String> addSignature = s -> s + " -- Chandra";
        BinaryOperator<String> merge = (a, b) -> a + " | " + b;
        System.out.println("   addSignature.apply(\"See you\") = " + addSignature.apply("See you"));
        System.out.println("   merge.apply(\"Email\", \"SMS\") = " + merge.apply("Email", "SMS"));
        System.out.println("   reduce with BinaryOperator: "
                + Arrays.stream(Channel.values()).map(Channel::name).reduce(merge).orElse(""));

        System.out.println("9) Runnable is also a functional interface");
        Runnable job = () -> System.out.println("   Scheduled job ran in thread " + Thread.currentThread().getName());
        Thread t = new Thread(job, "notifier-thread");
        t.start();
        try {
            t.join();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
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
}
