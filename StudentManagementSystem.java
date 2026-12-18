import java.io.*;
import java.util.*;

class InvalidStudentDataException extends Exception {
    public InvalidStudentDataException(String message) {
        super(message);
    }
}

class Student {
    private int id;
    private String name;
    private String course;
    private double cgpa;

    public Student(int id, String name, String course, double cgpa) {
        this.id = id;
        this.name = name;
        this.course = course;
        this.cgpa = cgpa;
    }

    public int getId() { return id; }
    public String getName() { return name; }
    public String getCourse() { return course; }
    public double getCgpa() { return cgpa; }

    public void setName(String name) { this.name = name; }
    public void setCourse(String course) { this.course = course; }
    public void setCgpa(double cgpa) { this.cgpa = cgpa; }

    public String toFileString() {
        return id + "," + name + "," + course + "," + cgpa;
    }

    @Override
    public String toString() {
        return String.format("ID: %d | Name: %-15s | Course: %-10s | CGPA: %.2f", id, name, course, cgpa);
    }
}

public class StudentManagementSystem {
    private static final String FILE_NAME = "students_data.txt";
    private static List<Student> studentList = new ArrayList<>();
    private static Map<Integer, Student> studentMap = new HashMap<>();
    private static Set<String> activeCourses = new HashSet<>();
    private static Scanner scanner = new Scanner(System.in);

    public static void main(String[] args) {
        loadFromFile();
        while (true) {
            System.out.println("\n=== Student Management System ===");
            System.out.println("1. Add Student");
            System.out.println("2. View All Students");
            System.out.println("3. Search Student (by ID)");
            System.out.println("4. Search Student (by Name)");
            System.out.println("5. Update Student Record");
            System.out.println("6. Delete Student Record");
            System.out.println("7. View Active Courses");
            System.out.println("8. Save & Exit");
            System.out.print("Enter your choice: ");

            try {
                int choice = Integer.parseInt(scanner.nextLine().trim());
                switch (choice) {
                    case 1: addStudent(); break;
                    case 2: viewAllStudents(); break;
                    case 3:
                        System.out.print("Enter Student ID: ");
                        searchStudent(Integer.parseInt(scanner.nextLine().trim()));
                        break;
                    case 4:
                        System.out.print("Enter Student Name: ");
                        searchStudent(scanner.nextLine().trim());
                        break;
                    case 5: updateStudent(); break;
                    case 6: deleteStudent(); break;
                    case 7:
                        System.out.println("Active Courses: " + activeCourses);
                        break;
                    case 8:
                        saveToFile();
                        System.out.println("Records saved successfully. Exiting...");
                        return;
                    default:
                        System.out.println("Invalid option. Please choose between 1 and 8.");
                }
            } catch (NumberFormatException e) {
                System.out.println("Error: Please enter a valid numeric value.");
            } catch (InvalidStudentDataException e) {
                System.out.println("Validation Error: " + e.getMessage());
            }
        }
    }

    private static void addStudent() throws InvalidStudentDataException {
        System.out.print("Enter Student ID: ");
        int id = Integer.parseInt(scanner.nextLine().trim());
        if (studentMap.containsKey(id)) {
            throw new InvalidStudentDataException("A student with ID " + id + " already exists.");
        }

        System.out.print("Enter Full Name: ");
        String name = scanner.nextLine().trim();
        if (name.isEmpty()) {
            throw new InvalidStudentDataException("Student name cannot be empty.");
        }

        System.out.print("Enter Course (e.g., B.Tech CSE): ");
        String course = scanner.nextLine().trim();

        System.out.print("Enter CGPA (0.0 - 10.0): ");
        double cgpa = Double.parseDouble(scanner.nextLine().trim());
        if (cgpa < 0.0 || cgpa > 10.0) {
            throw new InvalidStudentDataException("CGPA must be between 0.0 and 10.0.");
        }

        Student s = new Student(id, name, course, cgpa);
        studentList.add(s);
        studentMap.put(id, s);
        activeCourses.add(course);
        saveToFile();
        System.out.println("Student added successfully!");
    }

    private static void viewAllStudents() {
        if (studentList.isEmpty()) {
            System.out.println("No student records found.");
            return;
        }
        System.out.println("\n--- Enrolled Students ---");
        for (Student s : studentList) {
            System.out.println(s);
        }
    }

    // Method Overloading: Search by ID
    private static void searchStudent(int id) {
        Student s = studentMap.get(id);
        if (s != null) {
            System.out.println("Record Found -> " + s);
        } else {
            System.out.println("No student found with ID: " + id);
        }
    }

    // Method Overloading: Search by Name
    private static void searchStudent(String name) {
        boolean found = false;
        for (Student s : studentList) {
            if (s.getName().equalsIgnoreCase(name)) {
                System.out.println("Record Found -> " + s);
                found = true;
            }
        }
        if (!found) {
            System.out.println("No student found with name: " + name);
        }
    }

    private static void updateStudent() throws InvalidStudentDataException {
        System.out.print("Enter Student ID to update: ");
        int id = Integer.parseInt(scanner.nextLine().trim());
        Student s = studentMap.get(id);
        if (s == null) {
            throw new InvalidStudentDataException("Student ID " + id + " does not exist.");
        }

        System.out.print("Enter New Name (leave blank to keep '" + s.getName() + "'): ");
        String newName = scanner.nextLine().trim();
        if (!newName.isEmpty()) s.setName(newName);

        System.out.print("Enter New Course (leave blank to keep '" + s.getCourse() + "'): ");
        String newCourse = scanner.nextLine().trim();
        if (!newCourse.isEmpty()) {
            s.setCourse(newCourse);
            activeCourses.add(newCourse);
        }

        System.out.print("Enter New CGPA (-1 to keep " + s.getCgpa() + "): ");
        double newCgpa = Double.parseDouble(scanner.nextLine().trim());
        if (newCgpa != -1) {
            if (newCgpa < 0.0 || newCgpa > 10.0) {
                throw new InvalidStudentDataException("CGPA must be between 0.0 and 10.0.");
            }
            s.setCgpa(newCgpa);
        }

        saveToFile();
        System.out.println("Student record updated!");
    }

    private static void deleteStudent() {
        System.out.print("Enter Student ID to delete: ");
        int id = Integer.parseInt(scanner.nextLine().trim());
        Student removed = studentMap.remove(id);
        if (removed != null) {
            studentList.remove(removed);
            saveToFile();
            System.out.println("Deleted record for: " + removed.getName());
        } else {
            System.out.println("Student ID not found.");
        }
    }

    private static void saveToFile() {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(FILE_NAME))) {
            for (Student s : studentList) {
                writer.write(s.toFileString());
                writer.newLine();
            }
        } catch (IOException e) {
            System.out.println("Error saving records to file: " + e.getMessage());
        }
    }

    private static void loadFromFile() {
        File file = new File(FILE_NAME);
        if (!file.exists()) return;

        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = reader.readLine()) != null) {
                String[] parts = line.split(",");
                if (parts.length == 4) {
                    int id = Integer.parseInt(parts[0]);
                    String name = parts[1];
                    String course = parts[2];
                    double cgpa = Double.parseDouble(parts[3]);
                    Student s = new Student(id, name, course, cgpa);
                    studentList.add(s);
                    studentMap.put(id, s);
                    activeCourses.add(course);
                }
            }
        } catch (IOException | NumberFormatException e) {
            System.out.println("Error loading previous records: " + e.getMessage());
        }
    }
}
