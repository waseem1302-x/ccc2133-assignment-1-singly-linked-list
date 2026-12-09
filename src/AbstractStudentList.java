/**
 * AbstractStudentList.java: the abstraction layer of the design.
 *
 * <p>This abstract class declares the contract that every student list
 * must fulfil: the nine operations required by the assignment. It does
 * not decide <em>how</em> the list is stored; that is left to a
 * concrete subclass ({@link LinkedList}). Client code (Main, the loader)
 * can therefore be written against this abstraction, and the underlying
 * storage could be replaced without changing the callers.</p>
 *
 * <p>It also supplies the shared helpers every implementation needs:
 * the {@code size} field and index validation, so subclasses cannot
 * forget them or implement them inconsistently.</p>
 */
public abstract class AbstractStudentList {

    /** Number of nodes currently in the list, maintained by the subclass. */
    protected int size;

    /** Creates an empty list (size 0). */
    protected AbstractStudentList() {
        this.size = 0;
    }

    /**
     * Adds a student at the head of the list. Big-O: O(1).
     *
     * @return true if the student was added
     */
    public abstract boolean addFirst(String name, String course, int credit, double grade, double cgpa);

    /**
     * Adds a student at the tail of the list. Big-O: O(1) with a tail pointer.
     *
     * @return true if the student was added
     */
    public abstract boolean addLast(String name, String course, int credit, double grade, double cgpa);

    /**
     * Inserts a student at the given index (0 = head). Big-O: O(n).
     *
     * @param index position to insert at, 0 &lt;= index &lt;= size
     * @return true if inserted, false if the index is invalid
     */
    public abstract boolean insertAt(int index, String name, String course, int credit, double grade, double cgpa);

    /**
     * Removes the first node. Big-O: O(1).
     *
     * @return true if a node was removed, false if the list was empty
     */
    public abstract boolean deleteFirst();

    /**
     * Removes the last node. Big-O: O(n) in a singly linked list.
     *
     * @return true if a node was removed, false if the list was empty
     */
    public abstract boolean deleteLast();

    /**
     * Removes the node at the given index. Big-O: O(n).
     *
     * @return true if a node was removed, false if the index is invalid
     */
    public abstract boolean deleteAt(int index);

    /**
     * Searches for a student by name (exact match). Big-O: O(n).
     *
     * @param name the name to search for
     * @return the index of the first match, or -1 if not found
     */
    public abstract int search(String name);

    /**
     * Prints every student's name and CGPA, head to tail. Big-O: O(n).
     */
    public abstract void display();

    /**
     * Returns the number of nodes in the list. Big-O: O(1) (size counter).
     *
     * @return the current size of the list
     */
    public abstract int getSize();

    /**
     * Checks whether an index is valid for insertion (0 to size inclusive).
     * Used by insertAt.
     */
    protected boolean isValidInsertIndex(int index) {
        return index >= 0 && index <= size;
    }

    /**
     * Checks whether an index refers to an existing node (0 to size-1).
     * Used by deleteAt.
     */
    protected boolean isValidIndex(int index) {
        return index >= 0 && index < size;
    }
}
