package groupProjectJava;

import java.util.*;
import java.io.IOException;

public class EmployeeManagementSystem {
    private final Scanner sc = new Scanner(System.in);
    private final List<Employee> employees = new ArrayList<>();

    public static void main(String[] args) {
        new EmployeeManagementSystem().run();
    }

    private void run() {
        while (true) {
            menu();
            int choice = readInt("Choose an option: ");
            switch (choice) {
                case 1 -> loadRecords();
                case 2 -> addEmployeeAndSave();
                case 3 -> updateEmployeeAndSave();
                case 4 -> deleteEmployeeAndSave();
                case 5 -> viewOrQuery();
                case 6 -> { System.out.println("Bye!"); return; }
                default -> System.out.println("Invalid choice. Try again.");
            }
        }
    }

    private void menu() {
        System.out.println("===== Employee Management System =====");
        System.out.println("1. Load records from file");
        System.out.println("2. Add new employee and save to a new file");
        System.out.println("3. Update Employee Information and save to a new file");
        System.out.println("4. Delete Employee and save to a new file");
        System.out.println("5. View / query employee details");
        System.out.println("6. Exit");
    }

    // Option 1
    private void loadRecords() {
        System.out.print("Enter filename to load (e.g., data/employees.csv): ");
        String file = sc.nextLine().trim();
        try {
            List<Employee> loaded = EmployeeStore.load(file);
            employees.clear();
            employees.addAll(loaded);
            System.out.println("Loaded " + loaded.size() + " employee(s).");
        } catch (IOException e) {
            System.out.println("Error: " + e.getMessage()); // try-catch for IO
        }
    }

    // Option 2
    private void addEmployeeAndSave() {
        Employee e = buildEmployee();
        employees.add(e);
        System.out.println("Added: " + e.getName());
        saveAsNewFile();
    }

    private Employee buildEmployee() {
        int id = readInt("ID: ");
        System.out.print("Name: ");
        String name = sc.nextLine();
        System.out.print("Department: ");
        String dept = sc.nextLine();
        double base = readDouble("Base salary: ");
        PerformanceRating rating = readRating();

        int role = readInt("Role (1=Manager, 2=Regular): ");
        return (role == 1)
                ? new Manager(id, name, dept, base, rating)
                : new RegularEmployee(id, name, dept, base, rating);
    }

    // Option 3
    private void updateEmployeeAndSave() {
        int id = readInt("Enter employee ID to update: ");
        Employee e = findById(id);
        if (e == null) { System.out.println("Not found."); return; }

        System.out.println("What do you want to update?");
        System.out.println("1. Department\n2. Base Salary\n3. Performance Rating\n4. Add Bonus\n5. Apply Fine\n6. Add Note");
        int c = readInt("Choose: ");
        switch (c) {
            case 1 -> { System.out.print("New department: "); e.setDepartment(sc.nextLine()); }
            case 2 -> e.setBaseSalary(readDouble("New base salary: "));
            case 3 -> e.setRating(readRating());
            case 4 -> e.addBonus(readDouble("Bonus amount: "));
            case 5 -> e.applyFine(readDouble("Fine amount: "));
            case 6 -> { System.out.print("Note: "); e.addNote(sc.nextLine()); }
            default -> System.out.println("No change.");
        }
        System.out.printf("Updated. New monthly pay (polymorphic): %.2f%n", e.calculateSalary());
        saveAsNewFile();
    }

    // Option 4
    private void deleteEmployeeAndSave() {
        int id = readInt("Enter employee ID to delete: ");
        Employee e = findById(id);
        if (e == null) { System.out.println("Not found."); return; }
        employees.remove(e);
        System.out.println("Deleted: " + e.getName());
        saveAsNewFile();
    }

    // Option 5
    private void viewOrQuery() {
        System.out.println("Query by: 1.ID  2.Name  3.Rating  4.View All");
        int c = readInt("Choose: ");
        switch (c) {
            case 1 -> {
                int id = readInt("ID: ");
                Employee e = findById(id);
                if (e != null) printEmployee(e); else System.out.println("Not found.");
            }
            case 2 -> {
                System.out.print("Name contains: ");
                String q = sc.nextLine().toLowerCase();
                employees.stream().filter(x -> x.getName().toLowerCase().contains(q)).forEach(this::printEmployee);
            }
            case 3 -> {
                PerformanceRating r = readRating();
                employees.stream().filter(x -> x.getRating() == r).forEach(this::printEmployee);
            }
            case 4 -> employees.forEach(this::printEmployee);
            default -> System.out.println("Invalid.");
        }
    }

    private void printEmployee(Employee e) {
        System.out.printf("[#%d] %s | %s | Dept: %s | Base: %.2f | Rating: %s | Pay this month: %.2f%n",
                e.getId(), e.getName(), e.getRole(), e.getDepartment(), e.getBaseSalary(), e.getRating(), e.calculateSalary());
    }

    private Employee findById(int id) {
        for (Employee e : employees) if (e.getId() == id) return e;
        return null;
    }

    private void saveAsNewFile() {
        System.out.print("Save to filename (e.g., data/employees_new.csv): ");
        String file = sc.nextLine().trim();
        try {
            EmployeeStore.save(file, employees);
            System.out.println("Saved to: " + file);
        } catch (IOException ex) {
            System.out.println("Error saving: " + ex.getMessage());
        }
    }

    // --- Input helpers ---
    private int readInt(String msg) {
        while (true) {
            try {
                System.out.print(msg);
                String s = sc.nextLine();
                return Integer.parseInt(s.trim());
            } catch (Exception e) { System.out.println("Please enter a whole number."); }
        }
    }

    private double readDouble(String msg) {
        while (true) {
            try {
                System.out.print(msg);
                String s = sc.nextLine();
                return Double.parseDouble(s.trim());
            } catch (Exception e) { System.out.println("Please enter a number (e.g., 2500.00)."); }
        }
    }

    private PerformanceRating readRating() {
        while (true) {
            System.out.print("Rating (1=POOR, 2=AVERAGE, 3=GOOD, 4=EXCELLENT): ");
            String s = sc.nextLine().trim();
            if ("1".equals(s)) return PerformanceRating.POOR;
            if ("2".equals(s)) return PerformanceRating.AVERAGE;
            if ("3".equals(s)) return PerformanceRating.GOOD;
            if ("4".equals(s)) return PerformanceRating.EXCELLENT;
            System.out.println("Please enter 1, 2, 3 or 4.");
        }
    }
}
