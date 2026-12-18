import java.util.Scanner;

/**
 * Main.java: driver program for Assignment 1.
 *
 * <p>How it runs (Additional Instructions for Assignment 1): the program
 * loads the student records from students.csv, then shows a menu.
 * Every operation input is entered by the user during program
 * execution: the menu choice, the student name for search and insert,
 * and the index for insert and delete. No student records, operation
 * inputs or expected results are hard-coded. When the user picks
 * Exit, the updated list is saved back to students.csv.</p>
 *
 * <p>Menu:</p>
 * <ol>
 *   <li>Search student by name</li>
 *   <li>Insert student at index</li>
 *   <li>Delete student at index</li>
 *   <li>Display all students</li>
 *   <li>Exit</li>
 * </ol>
 *
 * <p>Indices are 0-based: index 0 is the first student, and for
 * insert, index equal to the list size adds the student at the end.</p>
 */
public class Main {

    public static void main(String[] args) {
        System.out.println("============================================================");
        System.out.println("CCC2133 Data Structure and Algorithm Analysis - Assignment 1");
        System.out.println("Singly Linked List in Java (Student Records)");
        System.out.println("============================================================");

        LinkedList list = new LinkedList();
        StudentDataLoader.load("students.csv", list);

        Scanner in = new Scanner(System.in);
        interactiveMenu(in, list);
        in.close();
    }

    /** Prints the menu exactly as required by the additional instructions. */
    private static void printMenu() {
        System.out.println();
        System.out.println("------------------------------------------------------------");
        System.out.println("MENU");
        System.out.println("------------------------------------------------------------");
        System.out.println("1. Search student by name");
        System.out.println("2. Insert student at index");
        System.out.println("3. Delete student at index");
        System.out.println("4. Display all students");
        System.out.println("5. Exit");
    }

    /**
     * Runs the menu loop until the user picks Exit (5). Every input
     * (choice, name, index) is typed by the user at runtime.
     */
    private static void interactiveMenu(Scanner in, LinkedList list) {
        while (true) {
            printMenu();
            int choice = readInt(in, "Choose an option (1-5): ");
            switch (choice) {
                case 1: {
                    String name = readText(in, "Enter student name: ");
                    Student found = list.searchByName(name);
                    if (found == null) {
                        System.out.println("Student not found.");
                    } else {
                        System.out.println("Student found:");
                        System.out.println("Name: " + found.getName()
                                + ", Course: " + found.getCourse()
                                + ", Credit: " + found.getCredit()
                                + ", Grade: " + found.getGrade()
                                + ", CGPA: " + String.format("%.2f", found.getCgpa()));
                    }
                    break;
                }
                case 2: {
                    String name = readText(in, "Enter student name: ");
                    int index = readInt(in, "Enter index: ");
                    if (index < 0 || index > list.size()) {
                        System.out.println("Invalid index.");
                        break;
                    }
                    // The record needs the remaining fields too, so the
                    // user enters them now; nothing is hard-coded.
                    String course = readText(in, "Enter course (e.g. CS201): ");
                    int credit = readInt(in, "Enter credit hours: ");
                    double grade = readDouble(in, "Enter grade (e.g. 90.0): ");
                    double cgpa = readDouble(in, "Enter CGPA (e.g. 3.75): ");
                    try {
                        boolean ok = list.insertAt(index, name, course, credit, grade, cgpa);
                        if (ok) {
                            System.out.println("Student inserted at index " + index + ".");
                            System.out.println("Updated list:");
                            list.display();
                        } else {
                            System.out.println("Invalid index.");
                        }
                    } catch (IllegalArgumentException e) {
                        System.out.println("Not inserted: " + e.getMessage());
                    }
                    break;
                }
                case 3: {
                    int index = readInt(in, "Enter index: ");
                    if (index < 0 || index >= list.size()) {
                        System.out.println("Invalid index.");
                        break;
                    }
                    boolean ok = list.deleteAt(index);
                    if (ok) {
                        System.out.println("Student deleted at index " + index + ".");
                        System.out.println("Updated list:");
                        list.display();
                    } else {
                        System.out.println("Invalid index.");
                    }
                    break;
                }
                case 4: {
                    System.out.println("All students (size = " + list.size() + "):");
                    list.display();
                    break;
                }
                case 5: {
                    StudentDataLoader.save("students.csv", list);
                    System.out.println("Saved. Goodbye.");
                    return;
                }
                default: {
                    System.out.println("Invalid choice. Please choose 1-5.");
                    break;
                }
            }
        }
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
}
