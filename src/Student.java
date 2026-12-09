/**
 * Student.java: encapsulated data class for one student record.
 *
 * <p>Encapsulation: all fields are private and can only be read through
 * getters. Values are validated once, in the constructor, so no
 * Student object can ever exist in an invalid state (negative credit,
 * grade outside 0-100, or CGPA outside 0.0-4.0). There are no public
 * setters, so a record cannot be silently mutated after creation.</p>
 */
public class Student {

    private final String name;
    private final String course;
    private final int credit;
    private final double grade;
    private final double cgpa;

    /**
     * Creates a student record after validating every field.
     *
     * @param name   student name, must not be null or blank
     * @param course course code, must not be null or blank
     * @param credit credit hours, must be &gt;= 0
     * @param grade  grade in percent, must be 0-100
     * @param cgpa   CGPA, must be 0.0-4.0
     * @throws IllegalArgumentException if any value is out of range
     */
    public Student(String name, String course, int credit, double grade, double cgpa) {
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Student name must not be empty.");
        }
        if (course == null || course.trim().isEmpty()) {
            throw new IllegalArgumentException("Course must not be empty.");
        }
        if (credit < 0) {
            throw new IllegalArgumentException("Credit must be >= 0, got " + credit + ".");
        }
        if (grade < 0.0 || grade > 100.0) {
            throw new IllegalArgumentException("Grade must be 0-100, got " + grade + ".");
        }
        if (cgpa < 0.0 || cgpa > 4.0) {
            throw new IllegalArgumentException("CGPA must be 0.0-4.0, got " + cgpa + ".");
        }
        this.name = name.trim();
        this.course = course.trim();
        this.credit = credit;
        this.grade = grade;
        this.cgpa = cgpa;
    }

    public String getName() {
        return name;
    }

    public String getCourse() {
        return course;
    }

    public int getCredit() {
        return credit;
    }

    public double getGrade() {
        return grade;
    }

    public double getCgpa() {
        return cgpa;
    }

    /**
     * Returns this record as one CSV line in the file format:
     * name,course,credit,grade,cgpa.
     */
    public String toCsvLine() {
        return name + "," + course + "," + credit
                + "," + String.format("%.1f", grade)
                + "," + String.format("%.2f", cgpa);
    }

    @Override
    public String toString() {
        return "Name: " + name + ", Course: " + course + ", Credit: " + credit
                + ", Grade: " + String.format("%.1f", grade)
                + ", CGPA: " + String.format("%.2f", cgpa);
    }
}
