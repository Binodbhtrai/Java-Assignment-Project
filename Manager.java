package groupProjectJava;

public class Manager extends Employee {
    public Manager(int id, String name, String department, double baseSalary, PerformanceRating rating) {
        super(id, name, department, baseSalary, rating);
    }

    @Override
    public double calculateSalary() {
        // Managers get a simple 10% allowance
        return getBaseSalary() * 1.10 + getBonusTotal() - getFineTotal();
    }

    @Override
    public String getRole() { return "Manager"; }
}
