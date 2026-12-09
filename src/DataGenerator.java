import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.Random;

/**
 * DataGenerator.java: generates students1000.csv programmatically.
 *
 * <p>Uses a FIXED random seed (42), so every run produces exactly the
 * same 1,000 records and every timing in this assignment is
 * reproducible. Names are Student001..Student1000, courses cycle
 * through CS101, CS102, CS201, CS211, CS213 and CS301, credits are 2-4,
 * grades are 55.0-98.0, and CGPAs are 2.00-4.00 rounded to 2 decimals.</p>
 *
 * <p>Run with: {@code java -cp src DataGenerator} (from the project root)
 * or {@code java DataGenerator} (from inside src/).</p>
 */
public class DataGenerator {

    private static final int COUNT = 1000;
    private static final long SEED = 42L;
    private static final String[] COURSES = {"CS101", "CS102", "CS201", "CS211", "CS213", "CS301"};

    public static void main(String[] args) {
        String outFile = "students1000.csv";
        Random random = new Random(SEED);
        try (PrintWriter writer = new PrintWriter(new FileWriter(outFile))) {
            writer.println("name,course,credit,grade,cgpa");
            for (int i = 1; i <= COUNT; i++) {
                String name = String.format("Student%03d", i);
                String course = COURSES[random.nextInt(COURSES.length)];
                int credit = 2 + random.nextInt(3); // 2, 3 or 4
                double grade = 55.0 + random.nextDouble() * 43.0; // 55.0-98.0
                double cgpa = 2.00 + random.nextDouble() * 2.00; // 2.00-4.00
                writer.printf("%s,%s,%d,%.1f,%.2f%n", name, course, credit, grade, cgpa);
            }
            System.out.println("Generated " + COUNT + " student records in " + outFile
                    + " (fixed seed " + SEED + ", reproducible).");
        } catch (IOException e) {
            System.out.println("Error writing " + outFile + ": " + e.getMessage());
        }
    }
}
