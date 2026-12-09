import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.FileNotFoundException;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;

/**
 * StudentDataLoader.java: reads student records from a CSV file.
 *
 * <p>All data enters the program from a file, never from the keyboard.
 * The file must sit in the same directory as the Java program and have
 * the header {@code name,course,credit,grade,cgpa}, one student per
 * line, for example:</p>
 * <pre>
 * name,course,credit,grade,cgpa
 * Ali Bin Ahmad,CS101,3,85.0,3.42
 * </pre>
 *
 * <p>Each line is split with {@code line.split(",")}. A missing file is
 * reported with a clear message instead of crashing the program, and a
 * malformed or invalid line (wrong field count, non-numeric credit /
 * grade / CGPA, or a value rejected by {@link Student} validation) is
 * skipped and counted, so one bad line can never destroy a good file.</p>
 *
 * <p>Extra feature, not part of the assignment: {@code save} writes the
 * current list back to a CSV file, so adds, inserts and deletes can be
 * stored. The assignment itself only requires reading from CSV.</p>
 */
public class StudentDataLoader {

    /**
     * Result of a load: how many records were loaded and how many
     * lines were skipped as invalid.
     */
    public static class LoadResult {
        public final int loaded;
        public final int skipped;

        public LoadResult(int loaded, int skipped) {
            this.loaded = loaded;
            this.skipped = skipped;
        }
    }

    /**
     * Loads students from a CSV file into the given list using addLast,
     * so the file order is preserved.
     *
     * @param filePath path of the CSV file (e.g. "students.csv")
     * @param list     the list to fill
     * @return a LoadResult with the loaded and skipped counts
     */
    public static LoadResult load(String filePath, LinkedList list) {
        int loaded = 0;
        int skipped = 0;
        try (BufferedReader reader = new BufferedReader(new FileReader(filePath))) {
            String line = reader.readLine(); // header line
            if (line == null) {
                System.out.println("File is empty: " + filePath);
                return new LoadResult(0, 0);
            }
            if (line.trim().startsWith("name,")) {
                // Header confirmed, so skip it and read the data lines.
            } else {
                // No header: treat the first line as data.
                if (parseAndAdd(line, list)) {
                    loaded++;
                } else {
                    skipped++;
                }
            }
            while ((line = reader.readLine()) != null) {
                if (line.trim().isEmpty()) {
                    continue; // blank line: ignore, do not count as invalid
                }
                if (parseAndAdd(line, list)) {
                    loaded++;
                } else {
                    skipped++;
                }
            }
        } catch (FileNotFoundException e) {
            System.out.println("Error: file not found: " + filePath
                    + ". Make sure the CSV file is in the same directory as the Java program.");
            return new LoadResult(0, 0);
        } catch (IOException e) {
            System.out.println("Error reading file " + filePath + ": " + e.getMessage());
            return new LoadResult(loaded, skipped);
        }
        System.out.println("Loaded " + loaded + " student(s) from " + filePath
                + (skipped > 0 ? " (" + skipped + " invalid line(s) skipped)." : "."));
        return new LoadResult(loaded, skipped);
    }

    /**
     * Saves the current list to a CSV file, header first, one student
     * per line, head to tail. Saving writes whatever the list holds
     * right now, so every add, insert and delete is reflected
     * automatically, without any extra code per operation. Main calls
     * this at the very end of the program, after every test case has
     * read the original file, so the update never changes what the
     * test cases themselves see.
     *
     * @param filePath path of the CSV file to write (e.g. "students_saved.csv")
     * @param list     the list to save
     * @return true if the file was written, false if writing failed
     */
    public static boolean save(String filePath, LinkedList list) {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(filePath))) {
            writer.write(list.toCsvText());
            writer.newLine();
        } catch (IOException e) {
            System.out.println("Error writing file " + filePath + ": " + e.getMessage());
            return false;
        }
        System.out.println("Saved " + list.getSize() + " student(s) to " + filePath + ".");
        return true;
    }

    /**
     * Parses one CSV line and, if it is valid, appends the student.
     * Returns false for a malformed or invalid line (the caller counts it).
     */
    private static boolean parseAndAdd(String line, LinkedList list) {
        String[] parts = line.split(",");
        if (parts.length != 5) {
            System.out.println("Skipped malformed line (expected 5 fields): " + line);
            return false;
        }
        try {
            String name = parts[0].trim();
            String course = parts[1].trim();
            int credit = Integer.parseInt(parts[2].trim());
            double grade = Double.parseDouble(parts[3].trim());
            double cgpa = Double.parseDouble(parts[4].trim());
            list.addLast(name, course, credit, grade, cgpa);
            return true;
        } catch (NumberFormatException e) {
            System.out.println("Skipped line with non-numeric value: " + line);
            return false;
        } catch (IllegalArgumentException e) {
            System.out.println("Skipped invalid record (" + e.getMessage() + "): " + line);
            return false;
        }
    }
}
