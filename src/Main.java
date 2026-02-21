import java.io.*;
import java.util.*;

// 1. SINGLETON LOGGER

enum LogLevel {
    INFO,
    WARNING,
    ERROR
}

class Logger {
    private static volatile Logger instance;
    private static final Object lock = new Object();

    private LogLevel currentLevel = LogLevel.INFO;
    private String logFile = "app.log";

    private Logger() {
        loadConfig("logger_config.txt");
    }

    public static Logger getInstance() {
        if (instance == null) {
            synchronized (lock) {
                if (instance == null) {
                    instance = new Logger();
                }
            }
        }
        return instance;
    }

    public synchronized void log(String message, LogLevel level) {
        if (level.ordinal() < currentLevel.ordinal()) return;

        try (FileWriter writer = new FileWriter(logFile, true)) {
            writer.write("[" + level + "] " + message + "\n");
        } catch (IOException e) {
            System.out.println("Ошибка записи в лог.");
        }
    }

    public void setLogLevel(LogLevel level) {
        this.currentLevel = level;
    }

    private void loadConfig(String file) {
        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String level = reader.readLine();
            String path = reader.readLine();

            if (level != null) currentLevel = LogLevel.valueOf(level);
            if (path != null) logFile = path;

        } catch (Exception e) {
            System.out.println("Файл конфигурации не найден, используется стандартный.");
        }
    }

    public String getLogFile() {
        return logFile;
    }
}

class LogReader {
    public static void readLogs(String file, LogLevel levelFilter) {
        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = reader.readLine()) != null) {
                if (line.contains(levelFilter.toString())) {
                    System.out.println(line);
                }
            }
        } catch (IOException e) {
            System.out.println("Ошибка чтения логов.");
        }
    }
}


// 2. BUILDER REPORT SYSTEM

class ReportStyle {
    String backgroundColor;
    String fontColor;
    int fontSize;

    public ReportStyle(String bg, String font, int size) {
        backgroundColor = bg;
        fontColor = font;
        fontSize = size;
    }
}

class Report {
    String header;
    String content;
    String footer;
    Map<String, String> sections = new LinkedHashMap<>();
    ReportStyle style;

    public void export(String type) {
        System.out.println("=== " + type + " REPORT ===");
        System.out.println("Style: BG=" + style.backgroundColor + ", Font=" + style.fontColor + ", Size=" + style.fontSize);
        System.out.println(header);
        System.out.println(content);

        for (var s : sections.entrySet()) {
            System.out.println("Section: " + s.getKey());
            System.out.println(s.getValue());
        }

        System.out.println(footer);
        System.out.println();
    }
}

interface IReportBuilder {
    void setHeader(String header);
    void setContent(String content);
    void setFooter(String footer);
    void addSection(String name, String content);
    void setStyle(ReportStyle style);
    Report getReport();
}

class TextReportBuilder implements IReportBuilder {
    private Report report = new Report();

    public void setHeader(String header) { report.header = "TEXT: " + header; }
    public void setContent(String content) { report.content = content; }
    public void setFooter(String footer) { report.footer = footer; }
    public void addSection(String name, String content) { report.sections.put(name, content); }
    public void setStyle(ReportStyle style) { report.style = style; }
    public Report getReport() { return report; }
}

class HtmlReportBuilder implements IReportBuilder {
    private Report report = new Report();

    public void setHeader(String header) { report.header = "<h1>" + header + "</h1>"; }
    public void setContent(String content) { report.content = "<p>" + content + "</p>"; }
    public void setFooter(String footer) { report.footer = "<footer>" + footer + "</footer>"; }
    public void addSection(String name, String content) { report.sections.put(name, "<div>" + content + "</div>"); }
    public void setStyle(ReportStyle style) { report.style = style; }
    public Report getReport() { return report; }
}

class PdfReportBuilder implements IReportBuilder {
    private Report report = new Report();

    public void setHeader(String header) { report.header = "PDF HEADER: " + header; }
    public void setContent(String content) { report.content = content; }
    public void setFooter(String footer) { report.footer = footer; }
    public void addSection(String name, String content) { report.sections.put(name, content); }
    public void setStyle(ReportStyle style) { report.style = style; }
    public Report getReport() { return report; }
}

class ReportDirector {
    public void constructReport(IReportBuilder builder, ReportStyle style) {
        builder.setStyle(style);
        builder.setHeader("Daily Report");
        builder.setContent("Statistics and analytics");
        builder.addSection("Sales", "Sales increased by 20%");
        builder.addSection("Users", "New users: 150");
        builder.setFooter("End of report");
    }
}


// 3. PROTOTYPE GAME CHARACTERS

class Weapon implements Cloneable {
    String name;
    int damage;

    Weapon(String name, int damage) {
        this.name = name;
        this.damage = damage;
    }

    public Weapon clone() {
        try { return (Weapon) super.clone(); }
        catch (Exception e) { return null; }
    }
}

class Armor implements Cloneable {
    String name;
    int defense;

    Armor(String name, int defense) {
        this.name = name;
        this.defense = defense;
    }

    public Armor clone() {
        try { return (Armor) super.clone(); }
        catch (Exception e) { return null; }
    }
}

class Skill implements Cloneable {
    String name;

    Skill(String name) { this.name = name; }

    public Skill clone() {
        try { return (Skill) super.clone(); }
        catch (Exception e) { return null; }
    }
}

class Character implements Cloneable {
    int health, strength, agility, intelligence;
    Weapon weapon;
    Armor armor;
    List<Skill> skills = new ArrayList<>();

    public Character clone() {
        Character c = new Character();
        c.health = health;
        c.strength = strength;
        c.agility = agility;
        c.intelligence = intelligence;

        c.weapon = weapon.clone();
        c.armor = armor.clone();

        for (Skill s : skills) {
            c.skills.add(s.clone());
        }
        return c;
    }

    public void show() {
        System.out.println("HP: " + health + " STR: " + strength);
        System.out.println("Weapon: " + weapon.name);
        System.out.println("Armor: " + armor.name);
        System.out.println("Skills:");
        for (Skill s : skills) System.out.println("- " + s.name);
        System.out.println();
    }
}


// MAIN TEST

public class Main {
    public static void main(String[] args) throws InterruptedException {

        // MULTITHREAD LOGGER TEST
        Logger logger = Logger.getInstance();
        logger.setLogLevel(LogLevel.INFO);

        Runnable task = () -> {
            Logger log = Logger.getInstance();
            log.log("Information message", LogLevel.INFO);
            log.log("Warning message", LogLevel.WARNING);
            log.log("Error message", LogLevel.ERROR);
        };

        Thread t1 = new Thread(task);
        Thread t2 = new Thread(task);
        Thread t3 = new Thread(task);

        t1.start();
        t2.start();
        t3.start();

        t1.join();
        t2.join();
        t3.join();

        System.out.println("=== ERROR LOGS ===");
        LogReader.readLogs(logger.getLogFile(), LogLevel.ERROR);

        // BUILDER TEST
        ReportDirector director = new ReportDirector();
        ReportStyle style = new ReportStyle("White", "Black", 12);

        IReportBuilder textBuilder = new TextReportBuilder();
        director.constructReport(textBuilder, style);
        textBuilder.getReport().export("TEXT");

        IReportBuilder htmlBuilder = new HtmlReportBuilder();
        director.constructReport(htmlBuilder, style);
        htmlBuilder.getReport().export("HTML");

        IReportBuilder pdfBuilder = new PdfReportBuilder();
        director.constructReport(pdfBuilder, style);
        pdfBuilder.getReport().export("PDF");

        // PROTOTYPE TEST
        Character warrior = new Character();
        warrior.health = 100;
        warrior.strength = 20;
        warrior.agility = 10;
        warrior.intelligence = 5;

        warrior.weapon = new Weapon("Sword", 15);
        warrior.armor = new Armor("Steel Armor", 10);
        warrior.skills.add(new Skill("Slash"));
        warrior.skills.add(new Skill("Block"));

        Character cloneWarrior = warrior.clone();
        cloneWarrior.weapon.name = "Magic Sword";

        warrior.show();
        cloneWarrior.show();
    }
}
