package groupProjectJava;

public class RegularEmployee extends Employee {
    public RegularEmployee(int id, String name, String department, double baseSalary, PerformanceRating rating) {
        super(id, name, department, baseSalary, rating);
    }

    @Override
    public double calculateSalary() {
        // Base + bonuses - fines
        return getBaseSalary() + getBonusTotal() - getFineTotal();
    }

    @Override
    public String getRole() { return "Regular"; }
}
