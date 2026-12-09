/**
 * StudentNode.java: one node of the singly linked list.
 *
 * <p>Each node holds exactly two things: a {@link Student} (the data) and
 * a reference to the next node in the list (or {@code null} if this is
 * the last node). There is no reference to the previous node; that is
 * what makes the list "singly" linked, and it is the reason
 * {@code deleteLast} must traverse the list (see LinkedList).</p>
 *
 * <p>Fields are package-private with getters/setters so only classes in
 * this package (the list itself and the loader) can rewire links, while
 * outside code cannot corrupt the chain.</p>
 */
public class StudentNode {

    private Student data;
    private StudentNode next;

    /**
     * Creates a node holding the given student, initially pointing nowhere.
     *
     * @param data the student record stored in this node
     */
    public StudentNode(Student data) {
        this.data = data;
        this.next = null;
    }

    public Student getData() {
        return data;
    }

    public void setData(Student data) {
        this.data = data;
    }

    public StudentNode getNext() {
        return next;
    }

    public void setNext(StudentNode next) {
        this.next = next;
    }
}
