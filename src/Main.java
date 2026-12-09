import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

/**
 * Main.java: driver program for Assignment 1.
 *
 * <p>How it runs: the program loads students.csv, shows the list,
 * and then shows a menu. Nothing else happens on its own: every
 * operation (add, insert, delete, search) runs only when the user
 * picks it from the menu and types the data. Adding ten students
 * needs no new code: pick "Add students from a CSV file" and give
 * the file name, and one loop adds all of them; or pick addFirst /
 * addLast and type each student once. When the user picks Exit (0),
 * the list is saved back to students.csv, so the file always holds
 * the latest list.</p>
 *
 * <p>The assignment test cases are still in this file and run from
 * menu option 10, on fresh lists, exactly as the report describes:</p>
 * <ol>
 *   <li>Test Case 1: normal operations on students.csv (display after
 *       every operation).</li>
 *   <li>Test Case 2: edge cases (invalid index, empty list, not found,
 *       single-node list).</li>
 *   <li>Section 6.5 required example: insert Bob Brown at index 1,
 *       then delete the first student.</li>
 *   <li>Test Case 3: performance on 1,000 students (Add / Delete /
 *       Search) plus a scaling benchmark at 100 / 250 / 500 / 1,000
 *       nodes. Every timing uses System.nanoTime(), one warmup run,
 *       and the average of 5 runs.</li>
 * </ol>
 */
public class Main {

    private static final int RUNS = 5; // timed runs averaged (after 1 warmup run)

    // In-memory copy of the 1000 generated records, used by the benchmark
    // so that file I/O is never mixed into the list-operation timings.
    private static String[] names1000;
    private static String[] courses1000;
    private static int[] credits1000;
    private static double[] grades1000;
    private static double[] cgpas1000;

    public static void main(String[] args) {
        System.out.println("============================================================");
        System.out.println("CCC2133 Data Structure and Algorithm Analysis - Assignment 1");
        System.out.println("Singly Linked List in Java (Student Records)");
        System.out.println("============================================================");

        LinkedList list = new LinkedList();
        StudentDataLoader.load("students.csv", list);
        System.out.println();
        System.out.println("Current list (size = " + list.getSize() + "):");
        list.display();

        Scanner in = new Scanner(System.in);
        interactiveMenu(in, list);
        in.close();
    }

    // ------------------------------------------------------------------
    // INTERACTIVE MENU
    // ------------------------------------------------------------------
    /**
     * Holds one student's five fields, typed by the user at the menu.
     * The menu reads the fields once here, then passes them to
     * addFirst / addLast / insertAt, so adding a student never needs
     * a new line of code per student.
     */
    private static class StudentData {
        String name;
        String course;
        int credit;
        double grade;
        double cgpa;
    }

    /** Prints the menu. The list shown above it is always current. */
    private static void printMenu() {
        System.out.println();
        System.out.println("------------------------------------------------------------");
        System.out.println("MENU - pick an operation (0-11)");
        System.out.println("------------------------------------------------------------");
        System.out.println(" 1. Add a student at the start (addFirst)");
        System.out.println(" 2. Add a student at the end (addLast)");
        System.out.println(" 3. Insert a student at an index (insertAt)");
        System.out.println(" 4. Delete the first student (deleteFirst)");
        System.out.println(" 5. Delete the last student (deleteLast)");
        System.out.println(" 6. Delete a student at an index (deleteAt)");
        System.out.println(" 7. Search a student by name");
        System.out.println(" 8. Show the list");
        System.out.println(" 9. Add students from a CSV file (any number, one loop)");
        System.out.println("10. Run the assignment test cases (Test Case 1, 2, 6.5, 3)");
        System.out.println("11. Save the list to students.csv now");
        System.out.println(" 0. Save and exit");
    }

    /**
     * Runs the menu loop on the given list until the user picks 0.
     * Nothing happens on its own: every operation runs only when
     * picked here, and the list is saved to students.csv on exit.
     */
    private static void interactiveMenu(Scanner in, LinkedList list) {
        while (true) {
            printMenu();
            int choice = readInt(in, "Choose an option (0-11): ");
            switch (choice) {
                case 1: {
                    StudentData s = readStudentData(in);
                    try {
                        list.addFirst(s.name, s.course, s.credit, s.grade, s.cgpa);
                        System.out.println("Added at the start. Size = " + list.getSize() + ":");
                    } catch (IllegalArgumentException e) {
                        System.out.println("Not added: " + e.getMessage());
                    }
                    list.display();
                    break;
                }
                case 2: {
                    StudentData s = readStudentData(in);
                    try {
                        list.addLast(s.name, s.course, s.credit, s.grade, s.cgpa);
                        System.out.println("Added at the end. Size = " + list.getSize() + ":");
                    } catch (IllegalArgumentException e) {
                        System.out.println("Not added: " + e.getMessage());
                    }
                    list.display();
                    break;
                }
                case 3: {
                    int index = readInt(in, "Insert at index (0 = start, " + list.getSize() + " = end): ");
                    StudentData s = readStudentData(in);
                    try {
                        boolean ok = list.insertAt(index, s.name, s.course, s.credit, s.grade, s.cgpa);
                        if (ok) {
                            System.out.println("Inserted at index " + index + ". Size = " + list.getSize() + ":");
                        } else {
                            System.out.println("Invalid index, nothing inserted. Size = " + list.getSize() + ":");
                        }
                    } catch (IllegalArgumentException e) {
                        System.out.println("Not inserted: " + e.getMessage());
                    }
                    list.display();
                    break;
                }
                case 4: {
                    if (list.deleteFirst()) {
                        System.out.println("First student deleted. Size = " + list.getSize() + ":");
                    } else {
                        System.out.println("List is empty, nothing to delete.");
                    }
                    list.display();
                    break;
                }
                case 5: {
                    if (list.deleteLast()) {
                        System.out.println("Last student deleted. Size = " + list.getSize() + ":");
                    } else {
                        System.out.println("List is empty, nothing to delete.");
                    }
                    list.display();
                    break;
                }
                case 6: {
                    int index = readInt(in, "Delete at index: ");
                    if (list.deleteAt(index)) {
                        System.out.println("Deleted at index " + index + ". Size = " + list.getSize() + ":");
                    } else {
                        System.out.println("Invalid index, nothing deleted. Size = " + list.getSize() + ":");
                    }
                    list.display();
                    break;
                }
                case 7: {
                    String name = readText(in, "Search name: ");
                    printSearch(list, name);
                    break;
                }
                case 8: {
                    System.out.println("Current list (size = " + list.getSize() + "):");
                    list.display();
                    break;
                }
                case 9: {
                    String file = readText(in, "CSV file to add from (e.g. new_students.csv): ");
                    StudentDataLoader.load(file, list);
                    System.out.println("List now (size = " + list.getSize() + "):");
                    list.display();
                    break;
                }
                case 10: {
                    LinkedList t1 = testCase1NormalOperations();
                    System.out.println("Test Case 1 finished, final size = " + t1.getSize() + ".");
                    testCase2EdgeCases();
                    section65RequiredExample();
                    testCase3Performance();
                    break;
                }
                case 11: {
                    StudentDataLoader.save("students.csv", list);
                    break;
                }
                case 0: {
                    StudentDataLoader.save("students.csv", list);
                    System.out.println("Saved. Goodbye.");
                    return;
                }
                default: {
                    System.out.println("Invalid choice. Please choose 0-11.");
                    break;
                }
            }
        }
    }

    /** Reads one student's five fields from the keyboard. */
    private static StudentData readStudentData(Scanner in) {
        StudentData s = new StudentData();
        s.name = readText(in, "Name: ");
        s.course = readText(in, "Course (e.g. CS201): ");
        s.credit = readInt(in, "Credit hours (whole number): ");
        s.grade = readDouble(in, "Grade (e.g. 90.0): ");
        s.cgpa = readDouble(in, "CGPA (e.g. 3.75): ");
        return s;
    }

    /** Reads a whole number, asking again until the input is valid. */
    private static int readInt(Scanner in, String prompt) {
        while (true) {
            System.out.print(prompt);
            String line = in.nextLine().trim();
            try {
                return Integer.parseInt(line);
            } catch (NumberFormatException e) {
                System.out.println("Please enter a whole number.");
            }
        }
    }

    /** Reads a decimal number, asking again until the input is valid. */
    private static double readDouble(Scanner in, String prompt) {
        while (true) {
            System.out.print(prompt);
            String line = in.nextLine().trim();
            try {
                return Double.parseDouble(line);
            } catch (NumberFormatException e) {
                System.out.println("Please enter a number (e.g. 90.0).");
            }
        }
    }

    /** Reads a line of text, asking again if it is empty. */
    private static String readText(Scanner in, String prompt) {
        while (true) {
            System.out.print(prompt);
            String line = in.nextLine().trim();
            if (!line.isEmpty()) {
                return line;
            }
            System.out.println("Please type something.");
        }
    }

    // ------------------------------------------------------------------
    // TEST CASE 1: NORMAL OPERATIONS
    // ------------------------------------------------------------------
    private static LinkedList testCase1NormalOperations() {
        System.out.println();
        System.out.println("------------------------------------------------------------");
        System.out.println("TEST CASE 1: NORMAL OPERATIONS (students.csv)");
        System.out.println("------------------------------------------------------------");
        LinkedList list = new LinkedList();
        StudentDataLoader.load("students.csv", list);
        System.out.println("Initial list (size = " + list.getSize() + "):");
        list.display();

        System.out.println();
        System.out.println("[T1] addFirst: Aisyah Binti Rahman, CS201, 3, 90.0, 3.75");
        list.addFirst("Aisyah Binti Rahman", "CS201", 3, 90.0, 3.75);
        System.out.println("Size = " + list.getSize());
        list.display();

        System.out.println();
        System.out.println("[T2] addLast: Daniel Wong, CS211, 3, 78.0, 3.10");
        list.addLast("Daniel Wong", "CS211", 3, 78.0, 3.10);
        System.out.println("Size = " + list.getSize());
        list.display();

        System.out.println();
        System.out.println("[T3] insertAt(0): Zara Khan, CS101, 2, 88.0, 3.60 (at head)");
        list.insertAt(0, "Zara Khan", "CS101", 2, 88.0, 3.60);
        System.out.println("Size = " + list.getSize());
        list.display();

        System.out.println();
        System.out.println("[T4] insertAt(3): Farah Lee, CS213, 4, 82.5, 3.30 (middle)");
        list.insertAt(3, "Farah Lee", "CS213", 4, 82.5, 3.30);
        System.out.println("Size = " + list.getSize());
        list.display();

        System.out.println();
        System.out.println("[T5] insertAt(size): Omar Farouk, CS301, 3, 69.0, 2.80 (at tail)");
        list.insertAt(list.getSize(), "Omar Farouk", "CS301", 3, 69.0, 2.80);
        System.out.println("Size = " + list.getSize());
        list.display();

        System.out.println();
        System.out.println("[T6] search(\"Siti Nur\")");
        printSearch(list, "Siti Nur");

        System.out.println();
        System.out.println("[T7] search(\"Nobody Here\") - not in the list");
        printSearch(list, "Nobody Here");

        System.out.println();
        System.out.println("[T8] deleteFirst()");
        list.deleteFirst();
        System.out.println("Size = " + list.getSize());
        list.display();

        System.out.println();
        System.out.println("[T9] deleteLast()");
        list.deleteLast();
        System.out.println("Size = " + list.getSize());
        list.display();

        System.out.println();
        System.out.println("[T10] deleteAt(2)");
        list.deleteAt(2);
        System.out.println("Size = " + list.getSize());
        list.display();

        System.out.println();
        System.out.println("[T11] getSize() = " + list.getSize());
        return list;
    }

    /** Prints a search result, including the required "not found" message. */
    private static void printSearch(LinkedList list, String name) {
        int index = list.search(name);
        if (index == -1) {
            System.out.println("Student \"" + name + "\" not found in the list.");
        } else {
            System.out.println("Student \"" + name + "\" found at index " + index + ".");
        }
    }

    // ------------------------------------------------------------------
    // TEST CASE 2: EDGE CASES
    // ------------------------------------------------------------------
    private static void testCase2EdgeCases() {
        System.out.println();
        System.out.println("------------------------------------------------------------");
        System.out.println("TEST CASE 2: EDGE CASES");
        System.out.println("------------------------------------------------------------");

        System.out.println();
        System.out.println("[E1] insertAt(-1) and insertAt(size + 5) on a 3-student list");
        LinkedList list = new LinkedList();
        StudentDataLoader.load("students.csv", list);
        System.out.println("insertAt(-1) returned: " + list.insertAt(-1, "Bad Index", "CS101", 3, 50.0, 2.00));
        System.out.println("insertAt(size + 5) returned: "
                + list.insertAt(list.getSize() + 5, "Bad Index", "CS101", 3, 50.0, 2.00));
        System.out.println("Size unchanged = " + list.getSize() + " (list intact):");
        list.display();

        System.out.println();
        System.out.println("[E2] deleteFirst / deleteLast / deleteAt(0) on an EMPTY list");
        LinkedList empty = new LinkedList();
        System.out.println("deleteFirst() on empty list returned: " + empty.deleteFirst());
        System.out.println("deleteLast() on empty list returned: " + empty.deleteLast());
        System.out.println("deleteAt(0) on empty list returned: " + empty.deleteAt(0));
        System.out.println("Size = " + empty.getSize());
        empty.display();

        System.out.println();
        System.out.println("[E3] search for a non-existent student");
        printSearch(list, "Ghost Student");

        System.out.println();
        System.out.println("[E4] Single-node list: add one student, then delete it");
        LinkedList single = new LinkedList();
        single.addLast("Solo Student", "CS101", 3, 80.0, 3.20);
        System.out.println("After addLast, size = " + single.getSize());
        single.display();
        System.out.println("deleteFirst() returned: " + single.deleteFirst());
        System.out.println("After deleteFirst, size = " + single.getSize());
        single.display();

        System.out.println();
        System.out.println("[E5] Single-node list: deleteLast on the only node");
        single.addLast("Solo Student", "CS101", 3, 80.0, 3.20);
        System.out.println("deleteLast() returned: " + single.deleteLast());
        System.out.println("After deleteLast, size = " + single.getSize());
        single.display();

        System.out.println();
        System.out.println("[E6] deleteAt with invalid index on a non-empty list");
        System.out.println("deleteAt(99) returned: " + list.deleteAt(99));
        System.out.println("Size unchanged = " + list.getSize());
    }

    // ------------------------------------------------------------------
    // SECTION 6.5: REQUIRED EXAMPLE
    // ------------------------------------------------------------------
    private static void section65RequiredExample() {
        System.out.println();
        System.out.println("------------------------------------------------------------");
        System.out.println("SECTION 6.5 REQUIRED EXAMPLE: Bob Brown, CGPA 3.5, index 1");
        System.out.println("------------------------------------------------------------");
        System.out.println("Note: the assignment gives only Bob Brown's name and CGPA");
        System.out.println("(3.5). The remaining fields are stated explicitly here:");
        System.out.println("course = CS201, credit = 3, grade = 88.0, cgpa = 3.5.");
        LinkedList list = new LinkedList();
        StudentDataLoader.load("students.csv", list);
        System.out.println();
        System.out.println("BEFORE (list from students.csv, size = " + list.getSize() + "):");
        list.display();

        System.out.println();
        System.out.println("Insert Bob Brown (CS201, 3, 88.0, 3.5) at index 1:");
        list.insertAt(1, "Bob Brown", "CS201", 3, 88.0, 3.5);
        System.out.println("AFTER INSERT (size = " + list.getSize() + "):");
        list.display();

        System.out.println();
        System.out.println("Delete the first student (deleteFirst):");
        list.deleteFirst();
        System.out.println("AFTER DELETE FIRST (size = " + list.getSize() + "):");
        list.display();
    }

    // ------------------------------------------------------------------
    // TEST CASE 3: PERFORMANCE (1,000 STUDENTS + SCALING)
    // ------------------------------------------------------------------
    private static void testCase3Performance() {
        System.out.println();
        System.out.println("------------------------------------------------------------");
        System.out.println("TEST CASE 3: PERFORMANCE EVALUATION (1,000 STUDENTS)");
        System.out.println("------------------------------------------------------------");
        loadArrays1000();

        LinkedList big = new LinkedList();
        StudentDataLoader.LoadResult r = StudentDataLoader.load("students1000.csv", big);
        System.out.println("getSize() = " + big.getSize() + " (loaded " + r.loaded + ", skipped " + r.skipped + ")");
        Student headStudent = big.getHeadStudent();
        Student tailStudent = big.getTailStudent();
        if (headStudent == null || tailStudent == null) {
            System.out.println("Head: (none - the list is empty)");
            System.out.println("Tail: (none - the list is empty)");
            System.out.println("Skipping the 1,000-student timings: students1000.csv did not load.");
            return;
        }
        System.out.println("Head: " + headStudent.getName() + ", CGPA: "
                + String.format("%.2f", headStudent.getCgpa()));
        System.out.println("Tail: " + tailStudent.getName() + ", CGPA: "
                + String.format("%.2f", tailStudent.getCgpa()));

        // --- 1000-student Add / Delete / Search table (single list, size 1000) ---
        System.out.println();
        System.out.println("1000-STUDENT OPERATION TIMINGS (average of " + RUNS
                + " runs after 1 warmup run, System.nanoTime()):");
        System.out.printf("%-28s %-14s %-14s %-14s%n", "Operation", "Size before", "Time (ns)", "Size after");
        System.out.println("------------------------------------------------------------"
                + "--------------------");

        long addLastNs = avgAddLast(1000);
        System.out.printf("%-28s %-14d %-14d %-14d%n", "addLast (1 student)", 1000, addLastNs, 1001);

        long deleteFirstNs = avgDeleteFirst(1000);
        System.out.printf("%-28s %-14d %-14d %-14d%n", "deleteFirst", 1000, deleteFirstNs, 999);

        long deleteLastNs = avgDeleteLast(1000);
        System.out.printf("%-28s %-14d %-14d %-14d%n", "deleteLast", 1000, deleteLastNs, 999);

        long searchWorstNs = avgSearch(1000, "Student1000");
        System.out.printf("%-28s %-14d %-14d %-14d%n", "search last (worst)", 1000, searchWorstNs, 1000);

        long searchBestNs = avgSearch(1000, "Student001");
        System.out.printf("%-28s %-14d %-14d %-14d%n", "search first (best)", 1000, searchBestNs, 1000);

        long searchMissingNs = avgSearch(1000, "Nobody Here");
        System.out.printf("%-28s %-14d %-14d %-14d%n", "search missing", 1000, searchMissingNs, 1000);

        long getSizeNs = avgGetSize(1000);
        System.out.printf("%-28s %-14d %-14d %-14d%n", "getSize", 1000, getSizeNs, 1000);

        // --- Scaling benchmark: 100 / 250 / 500 / 1000 ---
        System.out.println();
        System.out.println("SCALING BENCHMARK (average of " + RUNS
                + " runs after 1 warmup run, System.nanoTime()):");
        System.out.println("All times in nanoseconds (ns).");
        System.out.printf("%-26s %12s %12s %12s %12s%n", "Operation", "n=100", "n=250", "n=500", "n=1000");
        System.out.println("----------------------------------------------------------------------");

        int[] sizes = {100, 250, 500, 1000};
        long[] bulkAdd = new long[4];
        long[] searchW = new long[4];
        long[] searchB = new long[4];
        long[] searchM = new long[4];
        long[] delLast = new long[4];
        long[] delFirst = new long[4];
        long[] insertMid = new long[4];
        for (int i = 0; i < sizes.length; i++) {
            int n = sizes[i];
            bulkAdd[i] = avgBulkAddLast(n);
            searchW[i] = avgSearch(n, "Student" + String.format("%03d", n));
            searchB[i] = avgSearch(n, "Student001");
            searchM[i] = avgSearch(n, "Nobody Here");
            delLast[i] = avgDeleteLast(n);
            delFirst[i] = avgDeleteFirst(n);
            insertMid[i] = avgInsertAtMiddle(n);
        }
        System.out.printf("%-26s %12d %12d %12d %12d%n", "addLast bulk load", bulkAdd[0], bulkAdd[1], bulkAdd[2], bulkAdd[3]);
        System.out.printf("%-26s %12d %12d %12d %12d%n", "search last (worst)", searchW[0], searchW[1], searchW[2], searchW[3]);
        System.out.printf("%-26s %12d %12d %12d %12d%n", "search first (best)", searchB[0], searchB[1], searchB[2], searchB[3]);
        System.out.printf("%-26s %12d %12d %12d %12d%n", "search missing", searchM[0], searchM[1], searchM[2], searchM[3]);
        System.out.printf("%-26s %12d %12d %12d %12d%n", "deleteLast", delLast[0], delLast[1], delLast[2], delLast[3]);
        System.out.printf("%-26s %12d %12d %12d %12d%n", "deleteFirst", delFirst[0], delFirst[1], delFirst[2], delFirst[3]);
        System.out.printf("%-26s %12d %12d %12d %12d%n", "insertAt middle", insertMid[0], insertMid[1], insertMid[2], insertMid[3]);

        System.out.println();
        System.out.println("Timing note: single-operation timings are in the low");
        System.out.println("hundreds of nanoseconds, close to the resolution/noise floor");
        System.out.println("of System.nanoTime(), so small-n values can look flat or");
        System.out.println("non-monotonic. Bulk addLast and worst-case search grow with");
        System.out.println("n as Big-O theory predicts; the O(1) operations do not.");
        System.out.println();
        System.out.println("END OF PROGRAM.");
    }

    // ------------------------------------------------------------------
    // BENCHMARK HELPERS (each: 1 warmup run, then average of RUNS runs)
    // ------------------------------------------------------------------
    /** Builds a fresh list holding the first n records from the arrays. */
    private static LinkedList buildList(int n) {
        LinkedList list = new LinkedList();
        for (int i = 0; i < n; i++) {
            list.addLast(names1000[i], courses1000[i], credits1000[i], grades1000[i], cgpas1000[i]);
        }
        return list;
    }

    /** Time to add ONE student to a list of n (addLast, O(1)). */
    private static long avgAddLast(int n) {
        long total = 0;
        for (int run = -1; run < RUNS; run++) { // run -1 is the warmup
            LinkedList list = buildList(n);
            long start = System.nanoTime();
            list.addLast("Timing Probe", "CS101", 3, 80.0, 3.00);
            long elapsed = System.nanoTime() - start;
            if (run >= 0) {
                total += elapsed;
            }
        }
        return total / RUNS;
    }

    /** Time to load n students from scratch with repeated addLast (bulk). */
    private static long avgBulkAddLast(int n) {
        long total = 0;
        for (int run = -1; run < RUNS; run++) {
            long start = System.nanoTime();
            LinkedList list = buildList(n);
            long elapsed = System.nanoTime() - start;
            if (list.getSize() != n) {
                throw new IllegalStateException("Benchmark list size wrong: " + list.getSize());
            }
            if (run >= 0) {
                total += elapsed;
            }
        }
        return total / RUNS;
    }

    /** Time for one search by name on a list of n. */
    private static long avgSearch(int n, String name) {
        long total = 0;
        for (int run = -1; run < RUNS; run++) {
            LinkedList list = buildList(n);
            long start = System.nanoTime();
            int found = list.search(name);
            long elapsed = System.nanoTime() - start;
            if (run >= 0) {
                total += elapsed;
            }
            // Keep the result "used" so the call cannot be optimised away.
            if (found == -2) {
                System.out.println("impossible");
            }
        }
        return total / RUNS;
    }

    /** Time for one deleteLast on a list of n (O(n) traversal). */
    private static long avgDeleteLast(int n) {
        long total = 0;
        for (int run = -1; run < RUNS; run++) {
            LinkedList list = buildList(n);
            long start = System.nanoTime();
            list.deleteLast();
            long elapsed = System.nanoTime() - start;
            if (run >= 0) {
                total += elapsed;
            }
        }
        return total / RUNS;
    }

    /** Time for one deleteFirst on a list of n (O(1)). */
    private static long avgDeleteFirst(int n) {
        long total = 0;
        for (int run = -1; run < RUNS; run++) {
            LinkedList list = buildList(n);
            long start = System.nanoTime();
            list.deleteFirst();
            long elapsed = System.nanoTime() - start;
            if (run >= 0) {
                total += elapsed;
            }
        }
        return total / RUNS;
    }

    /** Time for one insertAt(n/2) on a list of n (O(n)). */
    private static long avgInsertAtMiddle(int n) {
        long total = 0;
        for (int run = -1; run < RUNS; run++) {
            LinkedList list = buildList(n);
            long start = System.nanoTime();
            list.insertAt(n / 2, "Timing Probe", "CS101", 3, 80.0, 3.00);
            long elapsed = System.nanoTime() - start;
            if (run >= 0) {
                total += elapsed;
            }
        }
        return total / RUNS;
    }

    /** Time for one getSize() call on a list of n (O(1)). */
    private static long avgGetSize(int n) {
        long total = 0;
        LinkedList list = buildList(n);
        for (int run = -1; run < RUNS; run++) {
            long start = System.nanoTime();
            int s = list.getSize();
            long elapsed = System.nanoTime() - start;
            if (run >= 0) {
                total += elapsed;
            }
            if (s == -1) {
                System.out.println("impossible");
            }
        }
        return total / RUNS;
    }

    /** Reads students1000.csv once into arrays for the benchmark. */
    private static void loadArrays1000() {
        List<String> nameList = new ArrayList<>();
        List<String> courseList = new ArrayList<>();
        List<Integer> creditList = new ArrayList<>();
        List<Double> gradeList = new ArrayList<>();
        List<Double> cgpaList = new ArrayList<>();
        try (BufferedReader reader = new BufferedReader(new FileReader("students1000.csv"))) {
            String line = reader.readLine(); // header
            while ((line = reader.readLine()) != null) {
                if (line.trim().isEmpty()) {
                    continue;
                }
                String[] parts = line.split(",");
                nameList.add(parts[0].trim());
                courseList.add(parts[1].trim());
                creditList.add(Integer.parseInt(parts[2].trim()));
                gradeList.add(Double.parseDouble(parts[3].trim()));
                cgpaList.add(Double.parseDouble(parts[4].trim()));
            }
        } catch (IOException e) {
            System.out.println("Error reading students1000.csv for benchmark: " + e.getMessage());
        }
        names1000 = nameList.toArray(new String[0]);
        courses1000 = courseList.toArray(new String[0]);
        credits1000 = new int[creditList.size()];
        grades1000 = new double[gradeList.size()];
        cgpas1000 = new double[cgpaList.size()];
        for (int i = 0; i < creditList.size(); i++) {
            credits1000[i] = creditList.get(i);
            grades1000[i] = gradeList.get(i);
            cgpas1000[i] = cgpaList.get(i);
        }
        System.out.println("Benchmark arrays loaded: " + names1000.length + " records.");
    }
}
