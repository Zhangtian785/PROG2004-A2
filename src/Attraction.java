import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.LinkedList;
import java.util.List;
import java.util.Queue;

/**
 * The shared core of every attraction in the park.
 *
 * <p>A ride and a show both have an identifier, a name, a number of visitors they
 * can serve per cycle, a waiting line, a record of who has been served, an
 * operator and a count of how many cycles they have run. All of that is the same
 * for both kinds, so it is written here once and inherited - otherwise the same
 * state and the same behaviour would have to be copied into every kind of
 * attraction (Module 3 - inheritance and abstraction).</p>
 *
 * <p>What the two kinds do <em>not</em> share is the rule for whether a cycle may
 * run, so {@link #checkCanRun()} is abstract: the subclasses must supply their own
 * rule, and {@link #runCycle()} is written once in terms of that rule (Module 3 -
 * polymorphism). The class is abstract because an attraction that is neither a
 * ride nor a show does not exist, and this stops anyone creating a "generic
 * attraction".</p>
 *
 * @author z25259683
 * @version 1.0
 */
public abstract class Attraction {

    /** Unique identifier of this attraction, used as the key by the park. */
    private final String id;

    /** Display name of this attraction. */
    private final String name;

    /** Maximum number of visitors that can be served in one cycle. */
    private final int capacityPerCycle;

    /** The staff member currently operating this attraction, or null. */
    private Staff operator;

    /** How many cycles this attraction has run today. */
    private int cyclesRun;

    /**
     * Visitors waiting for this attraction, in the order they joined. A
     * {@link LinkedList} used as a {@link Queue} is the natural fit: visitors are
     * added at the tail and served from the head (first in, first out), the line
     * has no fixed cap, and removing from the head of a linked list is cheap.
     */
    private final Queue<Visitor> waitingLine = new LinkedList<>();

    /**
     * Every visitor this attraction has served today, in the order they were
     * served. An {@link ArrayList} is used because the history must keep its
     * order, must allow the same visitor to appear more than once (one person may
     * ride three times) and has no fixed size.
     */
    private final List<Visitor> visitHistory = new ArrayList<>();

    /**
     * Creates an attraction after checking that its core values are sensible.
     *
     * @param id              unique identifier, must not be blank
     * @param name            display name, must not be blank
     * @param capacityPerCycle visitors served per cycle, must be greater than zero
     * @throws IllegalArgumentException if any argument is invalid
     */
    protected Attraction(String id, String name, int capacityPerCycle) {
        if (id == null || id.trim().isEmpty()) {
            throw new IllegalArgumentException("attraction id must not be blank");
        }
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("attraction name must not be blank");
        }
        if (capacityPerCycle <= 0) {
            throw new IllegalArgumentException("capacity per cycle must be greater than zero, was "
                    + capacityPerCycle);
        }
        this.id = id.trim();
        this.name = name.trim();
        this.capacityPerCycle = capacityPerCycle;
    }

    /**
     * Returns the kind of attraction, for example "Ride". Subclasses supply it.
     *
     * @return the kind of this attraction
     */
    public abstract String getKind();

    /**
     * Works out whether a cycle may run right now.
     *
     * @return {@code null} when a cycle may run, otherwise a short explanation of
     *         the reason it may not
     */
    protected abstract String checkCanRun();

    /**
     * Returns the unique identifier of this attraction.
     *
     * @return the identifier
     */
    public final String getId() {
        return id;
    }

    /**
     * Returns the display name of this attraction.
     *
     * @return the name
     */
    public final String getName() {
        return name;
    }

    /**
     * Returns how many visitors one cycle can serve.
     *
     * @return the capacity per cycle
     */
    public int getCapacityPerCycle() {
        return capacityPerCycle;
    }

    /**
     * Returns how many cycles have been run today.
     *
     * @return the number of completed cycles
     */
    public int getCyclesRun() {
        return cyclesRun;
    }

    /**
     * Returns the staff member operating this attraction.
     *
     * @return the operator, or {@code null} when nobody is operating it
     */
    public Staff getOperator() {
        return operator;
    }

    /**
     * Assigns a staff member to operate this attraction.
     *
     * @param staff the staff member taking over, must not be null
     * @throws IllegalArgumentException if the staff member is null
     */
    public void assignOperator(Staff staff) {
        if (staff == null) {
            throw new IllegalArgumentException("operator must not be null");
        }
        this.operator = staff;
        ParkLog.line("  " + staff.getName() + " is now operating " + getLabel() + ".");
    }

    /**
     * Removes the current operator, leaving the attraction unstaffed.
     */
    public void removeOperator() {
        if (operator == null) {
            ParkLog.line("  " + getLabel() + " has no operator to remove.");
            return;
        }
        ParkLog.line("  " + operator.getName() + " stopped operating " + getLabel() + ".");
        this.operator = null;
    }

    /**
     * Returns a readable label for this attraction, used in log messages.
     *
     * @return the kind, name and identifier of this attraction
     */
    public String getLabel() {
        return getKind() + " " + name + " (" + id + ")";
    }

    /**
     * Adds a visitor to the end of the waiting line. Visitors are served strictly
     * in the order they arrive, so a new visitor always joins the tail.
     *
     * @param visitor the visitor joining the line, must not be null
     * @throws IllegalArgumentException if the visitor is null
     */
    public void addVisitorToLine(Visitor visitor) {
        if (visitor == null) {
            throw new IllegalArgumentException("visitor must not be null");
        }
        waitingLine.offer(visitor);
        ParkLog.line("  " + visitor.getName() + " (" + visitor.getId() + ") joined the line of "
                + getLabel() + "; " + waitingLine.size() + " waiting.");
    }

    /**
     * Removes and returns the visitor who has waited longest, which is the visitor
     * at the head of the line.
     *
     * @return the next visitor to be served, or {@code null} when the line is empty
     */
    public Visitor pollNextVisitor() {
        Visitor next = waitingLine.poll();
        if (next == null) {
            ParkLog.line("  ! The line of " + getLabel() + " is empty - nobody to serve.");
        } else {
            ParkLog.line("  " + next.getName() + " (" + next.getId()
                    + ") left the line of " + getLabel() + " to be served.");
        }
        return next;
    }

    /**
     * Returns how many visitors are currently waiting.
     *
     * @return the size of the waiting line
     */
    public int getWaitingCount() {
        return waitingLine.size();
    }

    /**
     * Returns an unmodifiable view of the waiting line, in the order the visitors
     * joined it. The park uses it to write the queue to storage without being able
     * to change it.
     *
     * @return the visitors currently waiting
     */
    public List<Visitor> getWaitingLine() {
        return Collections.unmodifiableList(new ArrayList<>(waitingLine));
    }

    /**
     * Sets the cycle counter to the value stored in a backup. It is only used while
     * restoring the park, which is why it is not part of the public interface of the
     * class: the counter normally grows by one every time {@link #runCycle()} runs.
     *
     * @param cycles the number of cycles run before the backup was taken
     */
    void restoreCycleCount(int cycles) {
        if (cycles >= 0) {
            this.cyclesRun = cycles;
        }
    }

    /**
     * Prints the waiting line in the order the visitors joined it.
     */
    public void showWaitingLine() {
        if (waitingLine.isEmpty()) {
            ParkLog.line("  Waiting line of " + getLabel() + ": empty.");
            return;
        }
        ParkLog.line("  Waiting line of " + getLabel() + " (" + waitingLine.size() + " visitor(s)):");
        int position = 1;
        // An enhanced for loop over the queue walks it head first, which is exactly
        // the order in which the visitors will be served.
        for (Visitor visitor : waitingLine) {
            ParkLog.line("    " + position + ". " + visitor.getName()
                    + " (id " + visitor.getId() + ", age " + visitor.getAge() + ")");
            position++;
        }
    }

    /**
     * Adds a visitor to the served history. Normally this is done by
     * {@link #runCycle()}, which is why the history grows by itself as the park
     * runs; management may also record a visit by hand.
     *
     * @param visitor the visitor who has been served, must not be null
     * @throws IllegalArgumentException if the visitor is null
     */
    public void recordVisit(Visitor visitor) {
        if (visitor == null) {
            throw new IllegalArgumentException("visitor must not be null");
        }
        visitHistory.add(visitor);
        ParkLog.line("  " + visitor.getName() + " (" + visitor.getId()
                + ") was added to the visit history of " + getLabel()
                + "; history size " + visitHistory.size() + ".");
    }

    /**
     * Reports whether a visitor already appears in the served history. The search
     * uses {@link Visitor#equals(Object)}, so it matches the same person even when
     * a different object with the same id is passed in.
     *
     * @param visitor the visitor to look for
     * @return {@code true} when that visitor has been served at least once
     */
    public boolean hasVisited(Visitor visitor) {
        return visitor != null && visitHistory.contains(visitor);
    }

    /**
     * Returns how many visitors this attraction has served so far. The same
     * visitor served in several cycles counts once per cycle.
     *
     * @return the number of entries in the visit history
     */
    public int getHistoryCount() {
        return visitHistory.size();
    }

    /**
     * Returns an unmodifiable view of the served history, used by the park to
     * count distinct visitors without being able to change the history.
     *
     * @return the visitors served, in service order
     */
    public List<Visitor> getVisitHistory() {
        return Collections.unmodifiableList(visitHistory);
    }

    /**
     * Prints the served history ordered by visitor age, youngest first. The order
     * comes from {@code Visitor.compareTo}, so
     * {@code Collections.sort(...)} can be used as it is.
     */
    public void showHistoryByAge() {
        ParkLog.line("  Visit history of " + getLabel() + " ordered by age:");
        // A copy is sorted so that the history itself keeps its service order.
        List<Visitor> byAge = new ArrayList<>(visitHistory);
        Collections.sort(byAge);
        printHistory(byAge);
    }

    /**
     * Prints the served history ordered by visitor name, and by id when two
     * visitors share a name. This second order cannot come from
     * {@code Comparable}, because a class can only offer one natural order;
     * instead it is supplied as a separate {@link Comparator}, which leaves the
     * natural order by age untouched (Module 4).
     */
    public void showHistoryByNameAndId() {
        ParkLog.line("  Visit history of " + getLabel() + " ordered by name, then by id:");
        List<Visitor> byName = new ArrayList<>(visitHistory);
        Collections.sort(byName, new Comparator<Visitor>() {
            @Override
            public int compare(Visitor first, Visitor second) {
                int byNameResult = first.getName().compareTo(second.getName());
                if (byNameResult != 0) {
                    return byNameResult;
                }
                return Integer.compare(first.getId(), second.getId());
            }
        });
        printHistory(byName);
    }

    /**
     * Prints a list of visitors as a numbered list, showing all of their details.
     *
     * @param visitors the visitors to print
     */
    private void printHistory(List<Visitor> visitors) {
        if (visitors.isEmpty()) {
            ParkLog.line("    (history is empty)");
            return;
        }
        int position = 1;
        for (Visitor visitor : visitors) {
            ParkLog.line("    " + position + ". " + visitor);
            position++;
        }
    }

    /**
     * Reports whether a cycle could run at this moment, without running one.
     *
     * @return {@code true} when {@link #runCycle()} would serve visitors
     */
    public boolean canRunCycle() {
        return checkCanRun() == null;
    }

    /**
     * Runs one cycle if the subclass rule allows it: visitors are taken from the
     * head of the waiting line, moved into the visit history, the cycle counter is
     * increased and the result is printed. When the rule does not allow a cycle,
     * nothing changes and the reason is printed instead.
     *
     * @return the number of visitors served by this cycle, zero when it was refused
     */
    public int runCycle() {
        String refusal = checkCanRun();
        if (refusal != null) {
            ParkLog.line("  [REFUSED] " + getLabel() + " did not run a cycle: " + refusal + ".");
            return 0;
        }

        List<Visitor> servedThisCycle = new ArrayList<>();
        while (servedThisCycle.size() < capacityPerCycle && !waitingLine.isEmpty()) {
            Visitor visitor = waitingLine.poll();
            visitHistory.add(visitor);
            servedThisCycle.add(visitor);
        }
        cyclesRun++;

        if (servedThisCycle.isEmpty()) {
            ParkLog.line("  [CYCLE] " + getLabel() + " ran cycle " + cyclesRun
                    + " to an empty house - 0 visitors served.");
        } else {
            StringBuilder names = new StringBuilder();
            for (Visitor visitor : servedThisCycle) {
                if (names.length() > 0) {
                    names.append(", ");
                }
                names.append(visitor.getName()).append(" (").append(visitor.getId()).append(")");
            }
            ParkLog.line("  [CYCLE] " + getLabel() + " ran cycle " + cyclesRun + " and served "
                    + servedThisCycle.size() + " visitor(s): " + names
                    + "; " + waitingLine.size() + " still waiting.");
        }
        return servedThisCycle.size();
    }

    /**
     * Returns the details of this attraction.
     *
     * @return a one line description including capacity, operator and counters
     */
    @Override
    public String toString() {
        return getLabel() + " [capacityPerCycle=" + capacityPerCycle
                + ", operator=" + (operator == null ? "none" : operator.getName())
                + ", waiting=" + waitingLine.size()
                + ", served=" + visitHistory.size()
                + ", cyclesRun=" + cyclesRun + "]";
    }
}
