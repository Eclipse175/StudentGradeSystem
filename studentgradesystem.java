import java.io.*;
import java.util.*;

class InvalidMarksException extends Exception {
    public InvalidMarksException(String message) { super(message); }
}

abstract class Student {
    private final int id;
    private String name;
    private double marks;

    public Student(int id, String name, double marks) throws InvalidMarksException {
        if (id <= 0) throw new IllegalArgumentException("ID must be positive.");
        this.id = id;
        setName(name);
        setMarks(marks);
    }

    public int getId() { return id; }
    public String getName() { return name; }
    public double getMarks() { return marks; }

    public final void setName(String name) {
        if (name == null || name.trim().isEmpty())
            throw new IllegalArgumentException("Name is required.");
        if (name.contains("\n") || name.contains("\r"))
            throw new IllegalArgumentException("Name cannot contain line breaks.");
        this.name = name.trim();
    }

    public final void setMarks(double marks) throws InvalidMarksException {
        if (Double.isNaN(marks) || marks < 0 || marks > 100)
            throw new InvalidMarksException("Marks must be 0-100.");
        this.marks = marks;
    }

    public abstract String grade();
    public abstract String type();
}

class RegularStudent extends Student {
    public RegularStudent(int id, String name, double marks) throws InvalidMarksException {
        super(id, name, marks);
    }
    public String grade() {
        double m = getMarks();
        if (m >= 90) return "A+";
        if (m >= 80) return "A";
        if (m >= 70) return "B";
        if (m >= 60) return "C";
        if (m >= 50) return "D";
        return "F";
    }
    public String type() { return "Regular"; }
}

class ScholarshipStudent extends Student {
    public ScholarshipStudent(int id, String name, double marks) throws InvalidMarksException {
        super(id, name, marks);
    }
    // Scholarship students need a higher pass mark (example rule: D becomes F below 60)
    public String grade() {
        double m = getMarks();
        if (m >= 90) return "A+";
        if (m >= 80) return "A";
        if (m >= 70) return "B";
        if (m >= 60) return "C";
        return "F";
    }
    public String type() { return "Scholarship"; }
}

class StudentFile {
    private static final String FILE_NAME = "students.txt";

    static void save(ArrayList<Student> list) throws IOException {
        try (PrintWriter out = new PrintWriter(new FileWriter(FILE_NAME))) {
            for (Student s : list) {
                out.println("Name : " + s.getName());
                out.println("ID : " + String.format("%03d", s.getId()));
                out.println("Marks : " + s.getMarks());
                out.println("Grade : " + s.grade());
                out.println("Scholarship : " + (s instanceof ScholarshipStudent ? "yes" : "no"));
                out.println();
            }
        }
        System.out.println("Records saved to " + new File(FILE_NAME).getAbsolutePath());
    }

    static ArrayList<Student> load() throws IOException {
        ArrayList<Student> list = new ArrayList<>();
        File f = new File(FILE_NAME);
        if (!f.exists()) return list;
        Map<String, String> rec = new HashMap<>();
        try (Scanner file = new Scanner(f)) {
            while (file.hasNextLine()) {
                String line = file.nextLine();
                if (line.trim().isEmpty()) {          // blank line = end of one record
                    addRecord(list, rec);
                    rec.clear();
                    continue;
                }
                int colon = line.indexOf(':');
                if (colon > 0)
                    rec.put(line.substring(0, colon).trim().toLowerCase(), line.substring(colon + 1).trim());
            }
            addRecord(list, rec);                      // last record if no trailing blank line
        }
        return list;
    }

    private static void addRecord(ArrayList<Student> list, Map<String, String> rec) {
        if (rec.isEmpty()) return;
        try {
            int id = Integer.parseInt(rec.get("id"));
            double marks = Double.parseDouble(rec.get("marks"));
            String name = rec.get("name");
            boolean scholarship = "yes".equalsIgnoreCase(rec.get("scholarship"));
            list.add(scholarship ? new ScholarshipStudent(id, name, marks)
                                 : new RegularStudent(id, name, marks));
        } catch (Exception e) {
            System.out.println("Skipping invalid file record: " + rec);
        }
    }
}

class GradeCalculator {
    static double average(ArrayList<Student> list) {
        if (list.isEmpty()) return 0;
        double total = 0;
        for (Student s : list) total += s.getMarks();
        return total / list.size();
    }
}

public class Main {
    static Scanner sc = new Scanner(System.in);
    static ArrayList<Student> students = new ArrayList<>();

    public static void main(String[] args) {
        try { students = StudentFile.load(); }
        catch (IOException e) { System.out.println("File load error: " + e.getMessage()); }

        int choice = 0;
        try {
            do {
                System.out.println("\n--- Student Grade System ---");
                System.out.println("1.Add  2.View  3.Average  4.Update  5.Delete  6.Save  7.Exit");
                choice = readInt("Choice: ");
                switch (choice) {
                    case 1: add(); break;
                    case 2: view(); break;
                    case 3: System.out.printf("Average: %.2f%n", GradeCalculator.average(students)); break;
                    case 4: update(); break;
                    case 5: delete(); break;
                    case 6: save(); break;
                    case 7: save(); System.out.println("Goodbye!"); break;
                    default: System.out.println("Invalid choice.");
                }
            } while (choice != 7);
        } catch (NoSuchElementException e) {
            // Input stream closed (Ctrl+D / piped input ended): save and quit cleanly
            System.out.println("\nInput ended. Saving and exiting.");
            save();
        }
    }

    static void add() {
        try {
            int id = readInt("ID: ");
            for (Student s : students)
                if (s.getId() == id) { System.out.println("ID already exists."); return; }
            System.out.print("Name: ");
            String name = sc.nextLine();
            double marks = readDouble("Marks (0-100): ");
            int t = readInt("1.Regular  2.Scholarship: ");
            Student s = (t == 2) ? new ScholarshipStudent(id, name, marks)
                                 : new RegularStudent(id, name, marks);
            students.add(s);
            System.out.println("Added. Grade: " + s.grade());
        } catch (InvalidMarksException | IllegalArgumentException e) {
            System.out.println(e.getMessage());
        }
    }

    static void view() {
        if (students.isEmpty()) { System.out.println("No students."); return; }
        System.out.printf("%-6s %-20s %-8s %-6s %s%n", "ID", "Name", "Marks", "Grade", "Type");
        for (Student s : students) // parent reference = polymorphism
            System.out.printf("%-6d %-20s %-8.1f %-6s %s%n",
                    s.getId(), s.getName(), s.getMarks(), s.grade(), s.type());
    }

    static void update() {
        int id = readInt("ID to update: ");
        Student target = null;
        for (Student s : students)
            if (s.getId() == id) { target = s; break; }
        if (target == null) { System.out.println("Student not found."); return; }

        System.out.println("Current: " + target.getName() + ", marks " + target.getMarks()
                + ", grade " + target.grade() + ", " + target.type());
        int what = readInt("Update 1.Name  2.Marks  3.Cancel: ");
        try {
            if (what == 1) {
                System.out.print("New name: ");
                target.setName(sc.nextLine());           // setter validates the input
                System.out.println("Name updated.");
            } else if (what == 2) {
                target.setMarks(readDouble("New marks (0-100): "));   // throws if invalid
                System.out.println("Marks updated. New grade: " + target.grade());
            } else {
                System.out.println("Cancelled.");
            }
        } catch (InvalidMarksException | IllegalArgumentException e) {
            System.out.println(e.getMessage() + " Nothing was changed.");
        }
    }

    static void delete() {
        int id = readInt("ID to delete: ");
        Iterator<Student> it = students.iterator();
        while (it.hasNext()) {
            if (it.next().getId() == id) {
                it.remove();
                System.out.println("Deleted.");
                return;
            }
        }
        System.out.println("Student not found.");
    }

    static void save() {
        try { StudentFile.save(students); }
        catch (IOException e) { System.out.println("Save error: " + e.getMessage()); }
    }

    static int readInt(String msg) {
        while (true) {
            try { System.out.print(msg); return Integer.parseInt(sc.nextLine().trim()); }
            catch (NumberFormatException e) { System.out.println("Enter a valid integer."); }
        }
    }

    static double readDouble(String msg) {
        while (true) {
            try { System.out.print(msg); return Double.parseDouble(sc.nextLine().trim()); }
            catch (NumberFormatException e) { System.out.println("Enter a valid number."); }
        }
    }
}
