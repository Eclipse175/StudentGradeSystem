# Student Grade System

A console-based Java application for managing student records and grades. Add, view, update and delete students, calculate the class average, and save everything to a text file so your data is still there the next time you run it.

The project is also a compact demonstration of core object-oriented programming concepts: abstraction, encapsulation, inheritance, polymorphism and custom exception handling.

## Features

- **Add** students with an ID, name, marks and student type (Regular or Scholarship)
- **View** all students in a formatted table with marks, grade and type
- **Average** marks across all students
- **Update** a student's name or marks
- **Delete** a student by ID
- **Save and load** records automatically from `students.txt`
- **Input validation** for IDs, names and marks, with clear error messages
- **Graceful exit**: records are saved on Exit, and also if the input stream closes unexpectedly (e.g. Ctrl+D)

## Grading Scale

| Marks   | Regular | Scholarship |
|---------|---------|-------------|
| 90-100  | A+      | A+          |
| 80-89   | A       | A           |
| 70-79   | B       | B           |
| 60-69   | C       | C           |
| 50-59   | D       | **F**       |
| Below 50| F       | F           |

Scholarship students need at least 60 marks to pass, so the "D" band does not exist for them.

## OOP Concepts Used

| Concept | Where |
|---------|-------|
| **Abstraction** | `Student` is an abstract class with abstract methods `grade()` and `type()` |
| **Encapsulation** | Private fields in `Student`; validated, `final` setters (`setName`, `setMarks`); `id` is immutable |
| **Inheritance** | `RegularStudent` and `ScholarshipStudent` extend `Student` |
| **Polymorphism** | Students are stored as `ArrayList<Student>`, and the correct `grade()` and `type()` run for each object |
| **Custom exception** | `InvalidMarksException` is thrown for marks outside 0-100 |
| **File I/O** | `StudentFile` saves and loads records using `PrintWriter` and `Scanner` |

## Project Structure

```
.
├── Main.java        # Menu, user input handling and all classes below
│   ├── InvalidMarksException
│   ├── Student (abstract)
│   ├── RegularStudent
│   ├── ScholarshipStudent
│   ├── StudentFile      (save/load to students.txt)
│   ├── GradeCalculator  (class average)
│   └── Main             (entry point)
└── students.txt     # Created automatically when you save
```

## Getting Started

### Prerequisites

- Java Development Kit (JDK) 8 or later

### Run it

The file must be named `Main.java`, because it contains the `public class Main`.

```bash
javac Main.java
java Main
```

## Usage

When the program starts, it loads any existing records from `students.txt` and shows the menu:

```
--- Student Grade System ---
1.Add  2.View  3.Average  4.Update  5.Delete  6.Save  7.Exit
Choice:
```

### Example session

```
Choice: 1
ID: 1
Name: Ali Khan
Marks (0-100): 85
1.Regular  2.Scholarship: 1
Added. Grade: A

Choice: 2
ID     Name                 Marks    Grade  Type
1      Ali Khan             85.0     A      Regular
```

## Data File Format

Records are stored in plain text in `students.txt`, one block per student, separated by a blank line:

```
Name : Ali Khan
ID : 001
Marks : 85.0
Grade : A
Scholarship : no
```

The `Grade` line is informational. It is recalculated from the marks when the file is loaded. Invalid or corrupted records are skipped with a message instead of crashing the program.

## Validation Rules

- ID must be a positive integer and must be unique
- Name cannot be empty or contain line breaks
- Marks must be a number between 0 and 100
- Menu choices and numeric inputs are re-prompted until valid

## Possible Improvements

- Search and sort students by name, ID or marks
- Split the classes into separate files or packages
- Add unit tests (JUnit)
- Export records to CSV
- Add a GUI (JavaFX or Swing)

## Author

**Fahim**

## License

This project is open source. Add a license of your choice (for example MIT) in a `LICENSE` file.
