/**
 * A member of the park's staff. Staff members operate the attractions and carry
 * out the safety inspections.
 *
 * <p>Two constructors are offered: the caller may supply the staff id, or let
 * the class generate the next free one. The second form exists because in the
 * simulation the id of a new employee is never interesting to the caller, so a
 * sensible default is better than forcing it to be supplied (Module 3 -
 * constructor overloading and default values).</p>
 *
 * @author z25259683
 * @version 1.0
 */
public class Staff extends Person {

    /** Source of the automatically generated staff ids. */
    private static int nextAutoId = 501;

    /** What this staff member is responsible for, for example "Ride Supervisor". */
    private final String role;

    /**
     * Creates a staff member with an automatically generated id and the default
     * role of "Attractions Assistant".
     *
     * @param name full name of the staff member
     * @param age  age of the staff member in years
     */
    public Staff(String name, int age) {
        this(nextAutoId++, name, age, "Attractions Assistant");
    }

    /**
     * Creates a staff member with an explicitly supplied id and role.
     *
     * @param id   numeric identifier, must be greater than zero
     * @param name full name of the staff member
     * @param age  age of the staff member in years
     * @param role the area this staff member is responsible for
     * @throws IllegalArgumentException if the role is blank
     */
    public Staff(int id, String name, int age, String role) {
        super(id, name, age);
        if (role == null || role.trim().isEmpty()) {
            throw new IllegalArgumentException("role must not be blank");
        }
        this.role = role.trim();
    }

    /**
     * Returns the role of this staff member.
     *
     * @return the role, never blank
     */
    public String getRole() {
        return role;
    }

    /**
     * Starts a safety inspection of any inspectable object, such as a ride or a
     * toilet. The object is closed while the inspection is underway, so it
     * cannot be used until the inspection is completed.
     *
     * @param item the object to inspect, must not be null
     * @throws IllegalArgumentException if the item is null
     */
    public void startInspection(Inspectable item) {
        if (item == null) {
            throw new IllegalArgumentException("cannot inspect a null item");
        }
        if (item.isUnderInspection()) {
            ParkLog.line("  ! " + item.getDisplayName() + " is already being inspected - nothing started.");
            return;
        }
        item.startInspection(getName() + " (" + getRole() + ")");
        ParkLog.line("  " + getName() + " started the inspection of " + item.getDisplayName()
                + " - the object is now closed.");
    }

    /**
     * Completes an inspection that is already underway, records the outcome and
     * reopens the object.
     *
     * @param item   the object being inspected, must not be null
     * @param result a short description of the outcome, for example "Passed"
     * @throws IllegalArgumentException if the item is null
     */
    public void completeInspection(Inspectable item, String result) {
        if (item == null) {
            throw new IllegalArgumentException("cannot inspect a null item");
        }
        if (!item.isUnderInspection()) {
            ParkLog.line("  ! " + item.getDisplayName() + " is not under inspection - nothing to complete.");
            return;
        }
        item.completeInspection(result);
        ParkLog.line("  " + getName() + " completed the inspection of " + item.getDisplayName()
                + " with result: " + item.getLastInspectionResult() + " - the object is reopened.");
    }

    /**
     * Carries out a complete inspection in one call: start it, check the object
     * while it is closed, record the outcome and reopen it. This is the one call
     * version that the rest of the park uses.
     *
     * @param item the object to inspect, must not be null
     * @return the recorded result of the inspection, or {@code null} when the
     *         item was already under inspection and nothing was done
     * @throws IllegalArgumentException if the item is null
     */
    public String performInspection(Inspectable item) {
        if (item == null) {
            throw new IllegalArgumentException("cannot inspect a null item");
        }
        if (item.isUnderInspection()) {
            ParkLog.line("  ! " + item.getDisplayName() + " is already under inspection - skipped.");
            return null;
        }
        startInspection(item);
        ParkLog.line("  [check] " + item.getDisplayName() + " reports under inspection = "
                + item.isUnderInspection());
        completeInspection(item, "Passed - no faults found");
        return item.getLastInspectionResult();
    }

    /**
     * Returns the details of this staff member.
     *
     * @return a one line description including the role
     */
    @Override
    public String toString() {
        return "Staff [" + super.toString() + ", role=" + role + "]";
    }
}