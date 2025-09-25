package groupProjectJava;

import java.util.ArrayList;
import java.util.List;

public abstract class Employee {
    private int id;
    private String name;
    private String department;
    private double baseSalary;
    private PerformanceRating rating;

    private double bonusTotal = 0.0;
    private double fineTotal = 0.0;
    private final List<String> notes = new ArrayList<>();

    public Employee(int id, String name, String department, double baseSalary, PerformanceRating rating) {
        this.id = id;
        this.name = name;
        this.department = department;
        this.baseSalary = baseSalary;
        this.rating = rating;
    }

    // Polymorphism
    public abstract double calculateSalary();
    public abstract String getRole();

    // Common helpers
    public void addBonus(double amount) { if (amount > 0) bonusTotal += amount; }
    public void applyFine(double amount) { if (amount > 0) fineTotal += amount; }
    public void addNote(String note) { if (note != null && !note.isBlank()) notes.add(note.trim()); }

    // Getters / Setters (encapsulation)
    public int getId() { return id; }
    public String getName() { return name; }
    public String getDepartment() { return department; }
    public double getBaseSalary() { return baseSalary; }
    public PerformanceRating getRating() { return rating; }
    public double getBonusTotal() { return bonusTotal; }
    public double getFineTotal() { return fineTotal; }
    public List<String> getNotes() { return notes; }

    public void setDepartment(String department) { this.department = department; }
    public void setBaseSalary(double baseSalary) { this.baseSalary = baseSalary; }
    public void setRating(PerformanceRating rating) { this.rating = rating; }

    // CSV export (role provided by subclass)
    public String toCsv() {
        String notesJoined = String.join(";", notes).replace('\n', ' ').replace(',', ' ');
        return id + "," + escape(name) + "," + getRole() + "," + escape(department) + "," + baseSalary + "," + rating
                + "," + bonusTotal + "," + fineTotal + "," + escape(notesJoined);
    }

    private static String escape(String s) { return s == null ? "" : s.replace(",", " "); }
}
