package groupProjectJava;

import java.io.*;
import java.nio.file.*;
import java.util.*;

public class EmployeeStore {

    public static List<Employee> load(String file) throws IOException {
        List<Employee> list = new ArrayList<>();
        Path p = Paths.get(file);
        if (!Files.exists(p)) throw new FileNotFoundException("File not found: " + file);

        try (BufferedReader br = Files.newBufferedReader(p)) {
            String line;
            boolean first = true;
            while ((line = br.readLine()) != null) {
                if (first && line.toLowerCase().startsWith("id,")) { first = false; continue; }
                first = false;
                if (line.isBlank()) continue;
                Employee e = parse(line);
                if (e != null) list.add(e);
            }
        }
        return list;
    }

    public static void save(String file, List<Employee> list) throws IOException {
        Path p = Paths.get(file);
        try (BufferedWriter bw = Files.newBufferedWriter(p)) {
            bw.write("id,name,role,department,baseSalary,rating,bonusTotal,fineTotal,notes\n");
            for (Employee e : list) {
                bw.write(e.toCsv());
                bw.write('\n');
            }
        }
    }

    private static Employee parse(String line) {
        String[] parts = line.split(",", -1);
        if (parts.length < 9) return null;
        try {
            int id = Integer.parseInt(parts[0].trim());
            String name = parts[1].trim();
            String role = parts[2].trim();
            String dept = parts[3].trim();
            double base = Double.parseDouble(parts[4].trim());
            PerformanceRating rating = PerformanceRating.valueOf(parts[5].trim().toUpperCase());
            double bonus = Double.parseDouble(parts[6].trim());
            double fine = Double.parseDouble(parts[7].trim());
            String notes = parts[8].trim();

            Employee e = role.equalsIgnoreCase("manager")
                    ? new Manager(id, name, dept, base, rating)
                    : new RegularEmployee(id, name, dept, base, rating);

            if (!notes.isBlank()) e.addNote(notes);
            if (bonus > 0) e.addBonus(bonus);
            if (fine > 0) e.applyFine(fine);
            return e;

        } catch (Exception ex) {
            System.err.println("Skipping bad line: " + line + " (" + ex.getMessage() + ")");
            return null;
        }
    }
}
