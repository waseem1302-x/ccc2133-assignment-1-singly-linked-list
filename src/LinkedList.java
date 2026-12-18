/**
 * LinkedList.java: singly linked list of students.
 *
 * <p><b>Design assumptions (used consistently in every Big-O claim in
 * this assignment):</b> the list keeps a {@code tail} pointer to the
 * last node and a {@code size} counter. Both are maintained by every
 * mutating method, including on the empty-list and single-node
 * transitions. Because of this:</p>
 * <ul>
 *   <li>addFirst is O(1), addLast is O(1) (tail pointer), getSize is O(1) (counter).</li>
 *   <li>deleteLast is still O(n): a singly linked list has no
 *   "previous" link, so the second-last node must be found by
 *   traversing from the head even though the tail is known.</li>
 *   <li>insertAt, deleteAt, search and display are O(n): they must walk
 *   the chain from the head.</li>
 * </ul>
 *
 * <p>Inheritance: this class extends {@link AbstractStudentList}, so it
 * fulfils the declared contract and inherits the size field and the
 * index-validation helpers. Encapsulation: head, tail and size are
 * private; the only way to change the list is through the nine
 * public operations.</p>
 */
public class LinkedList extends AbstractStudentList {

    /** First node of the list, or null if the list is empty. */
    private StudentNode head;

    /** Last node of the list, or null if the list is empty. */
    private StudentNode tail;

    /** Creates an empty list. */
    public LinkedList() {
        super();
        this.head = null;
        this.tail = null;
    }

    /**
     * Adds a student at the head of the list.
     * Best case O(1), worst case O(1): only the head pointer is rewired,
     * no traversal is ever needed, whatever the list size.
     *
     * @return true if the student was added
     */
    @Override
    public boolean addFirst(String name, String course, int credit, double grade, double cgpa) {
        StudentNode newNode = new StudentNode(new Student(name, course, credit, grade, cgpa));
        newNode.setNext(head);
        head = newNode;
        if (tail == null) {
            // List was empty: the new node is also the tail.
            tail = newNode;
        }
        size++;
        return true;
    }

    /**
     * Adds a student at the tail of the list.
     * Best case O(1), worst case O(1): the tail pointer gives the last
     * node directly, so no traversal is needed. (Without a tail pointer
     * this would be O(n).)
     *
     * @return true if the student was added
     */
    @Override
    public boolean addLast(String name, String course, int credit, double grade, double cgpa) {
        StudentNode newNode = new StudentNode(new Student(name, course, credit, grade, cgpa));
        if (head == null) {
            // List was empty: the new node is both head and tail.
            head = newNode;
            tail = newNode;
        } else {
            tail.setNext(newNode);
            tail = newNode;
        }
        size++;
        return true;
    }

    /**
     * Inserts a student at the given index (0 = head, size = tail).
     * Best case O(1) when index is 0 or size (delegated to addFirst /
     * addLast); worst case O(n) when the index is in the middle, because
     * the node before the insertion point must be reached by walking
     * from the head.
     *
     * @param index position to insert at, 0 &lt;= index &lt;= size
     * @return true if inserted, false if the index is invalid
     */
    @Override
    public boolean insertAt(int index, String name, String course, int credit, double grade, double cgpa) {
        if (!isValidInsertIndex(index)) {
            System.out.println("Invalid index " + index + ". Valid range for insert: 0 to " + size + ".");
            return false;
        }
        if (index == 0) {
            return addFirst(name, course, credit, grade, cgpa);
        }
        if (index == size) {
            return addLast(name, course, credit, grade, cgpa);
        }
        StudentNode newNode = new StudentNode(new Student(name, course, credit, grade, cgpa));
        StudentNode current = head;
        for (int i = 0; i < index - 1; i++) {
            current = current.getNext();
        }
        newNode.setNext(current.getNext());
        current.setNext(newNode);
        size++;
        return true;
    }

    /**
     * Removes the first node.
     * Best case O(1), worst case O(1): only the head pointer moves; no
     * traversal is needed.
     *
     * @return true if a node was removed, false if the list was empty
     */
    @Override
    public boolean deleteFirst() {
        if (head == null) {
            System.out.println("Cannot deleteFirst: the list is empty.");
            return false;
        }
        head = head.getNext();
        size--;
        if (head == null) {
            // The list is now empty: the tail must be cleared too.
            tail = null;
        }
        return true;
    }

    /**
     * Removes the last node.
     * Best case O(n), worst case O(n): even with a tail pointer, the
     * second-last node must be found by traversing from the head, because
     * a singly linked node has no link to its predecessor. Only after
     * that traversal can the tail be moved back. (A single-node list is
     * the O(1) special case, handled by deleteFirst.)
     *
     * @return true if a node was removed, false if the list was empty
     */
    @Override
    public boolean deleteLast() {
        if (head == null) {
            System.out.println("Cannot deleteLast: the list is empty.");
            return false;
        }
        if (head == tail) {
            // Single node: deleting it empties the list.
            head = null;
            tail = null;
            size--;
            return true;
        }
        StudentNode current = head;
        while (current.getNext() != tail) {
            current = current.getNext();
        }
        current.setNext(null);
        tail = current;
        size--;
        return true;
    }

    /**
     * Removes the node at the given index.
     * Best case O(1) when index is 0 (delegated to deleteFirst); worst
     * case O(n) when the index is near the end, because the node before
     * the target must be reached by walking from the head.
     *
     * @return true if a node was removed, false if the index is invalid
     */
    @Override
    public boolean deleteAt(int index) {
        if (!isValidIndex(index)) {
            System.out.println("Invalid index " + index + ". Valid range for delete: 0 to " + (size - 1) + ".");
            return false;
        }
        if (index == 0) {
            return deleteFirst();
        }
        if (index == size - 1) {
            return deleteLast();
        }
        StudentNode current = head;
        for (int i = 0; i < index - 1; i++) {
            current = current.getNext();
        }
        current.setNext(current.getNext().getNext());
        size--;
        return true;
    }

    /**
     * Searches for a student by name (exact match, case-sensitive).
     * Best case O(1) when the match is the head node; worst case O(n)
     * when the match is last or the name is absent, because every node
     * must be visited.
     *
     * @param name the name to search for
     * @return the index of the first match, or -1 if not found
     */
    @Override
    public int search(String name) {
        StudentNode current = head;
        int index = 0;
        while (current != null) {
            if (current.getData().getName().equals(name)) {
                return index;
            }
            current = current.getNext();
            index++;
        }
        return -1;
    }

    /**
     * Prints every student's name and CGPA, head to tail.
     * Best case O(n), worst case O(n): every node must be visited once,
     * so the cost grows linearly with the number of students.
     */
    @Override
    public void display() {
        if (head == null) {
            System.out.println("(list is empty)");
            return;
        }
        StudentNode current = head;
        while (current != null) {
            Student s = current.getData();
            System.out.println("Name: " + s.getName() + ", CGPA: " + String.format("%.2f", s.getCgpa()));
            current = current.getNext();
        }
    }

    /**
     * Returns the number of nodes in the list.
     * Best case O(1), worst case O(1): the size counter is maintained
     * by every mutating method, so the answer is read directly and does
     * not depend on the list size at all.
     *
     * @return the current size of the list
     */
    @Override
    public int getSize() {
        return size;
    }

    /**
     * Returns the head node's student, or null if the list is empty.
     * Used by Main only to print the head/tail of the 1000-student list.
     */
    public Student getHeadStudent() {
        return head == null ? null : head.getData();
    }

    /**
     * Returns the tail node's student, or null if the list is empty.
     * Used by Main only to print the head/tail of the 1000-student list.
     */
    public Student getTailStudent() {
        return tail == null ? null : tail.getData();
    }

    // ------------------------------------------------------------------
    // METHOD NAMES FROM THE ASSIGNMENT BRIEF
    // The brief lists: insertAtBeginning, insertAtEnd, insertAt,
    // deleteFirst, deleteLast, deleteAt, searchByName, display, size
    // and isEmpty. insertAt, deleteFirst, deleteLast, deleteAt and
    // display already carry those names above; the methods below give
    // the remaining brief names to the same operations.
    // ------------------------------------------------------------------

    /** Brief name for addFirst: insert a student at the beginning. O(1). */
    public boolean insertAtBeginning(String name, String course, int credit, double grade, double cgpa) {
        return addFirst(name, course, credit, grade, cgpa);
    }

    /** Brief name for addLast: insert a student at the end. O(1) with tail. */
    public boolean insertAtEnd(String name, String course, int credit, double grade, double cgpa) {
        return addLast(name, course, credit, grade, cgpa);
    }

    /**
     * Searches for a student by name and returns the matching record,
     * or null if no student has that name. Best case O(1) when the
     * match is the head node; worst case O(n) when the match is last
     * or the name is absent.
     */
    public Student searchByName(String name) {
        StudentNode current = head;
        while (current != null) {
            if (current.getData().getName().equals(name)) {
                return current.getData();
            }
            current = current.getNext();
        }
        return null;
    }

    /** Brief name for getSize: number of students in the list. O(1). */
    public int size() {
        return size;
    }

    /** True if the list holds no students. O(1). */
    public boolean isEmpty() {
        return size == 0;
    }

    /**
     * Returns the whole list as CSV text: the header line followed by
     * one line per student, head to tail. Best case O(n), worst case
     * O(n): every node is visited once. This is the export used by
     * StudentDataLoader.save, so a saved file always reflects the
     * current list, after every add, insert and delete.
     *
     * @return CSV text for the current list contents
     */
    public String toCsvText() {
        StringBuilder text = new StringBuilder("name,course,credit,grade,cgpa");
        StudentNode current = head;
        while (current != null) {
            text.append("\n").append(current.getData().toCsvLine());
            current = current.getNext();
        }
        return text.toString();
    }
}
