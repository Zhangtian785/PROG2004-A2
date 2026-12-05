/**
 * A person who visits the park. In addition to the name, id and age every person
 * has, a visitor holds the kind of ticket that was bought.
 *
 * <p>Two visitors are the same person when they carry the same id, so
 * {@link #equals(Object)} and {@link #hashCode()} are based on the id alone. That
 * is what allows a {@code HashSet} to recognise a visitor who has already been
 * counted, and what makes {@code List.contains(...)} work on the visit history.</p>
 *
 * <p>Visitors are comparable by age, which gives the park's collections a natural
 * order that needs no extra object ({@link Comparable}).</p>
 *
 * @author z25259683
 * @version 1.0
 */
public class Visitor extends Person implements Comparable<Visitor> {

    /** The kind of ticket this visitor holds, for example "Day Pass". */
    private final String ticketType;

    /**
     * Creates a visitor with the default ticket type of "Day Pass".
     *
     * @param id   numeric identifier, must be greater than zero
     * @param name full name, must not be blank
     * @param age  age in years
     */
    public Visitor(int id, String name, int age) {
        this(id, name, age, "Day Pass");
    }

    /**
     * Creates a visitor with an explicit ticket type.
     *
     * @param id         numeric identifier, must be greater than zero
     * @param name       full name, must not be blank
     * @param age        age in years
     * @param ticketType the kind of ticket held, must not be blank
     * @throws IllegalArgumentException if the ticket type is blank
     */
    public Visitor(int id, String name, int age, String ticketType) {
        super(id, name, age);
        if (ticketType == null || ticketType.trim().isEmpty()) {
            throw new IllegalArgumentException("ticket type must not be blank");
        }
        this.ticketType = ticketType.trim();
    }

    /**
     * Returns the ticket type held by this visitor.
     *
     * @return the ticket type, never blank
     */
    public String getTicketType() {
        return ticketType;
    }

    /**
     * Orders two visitors by age, youngest first. Sorting is done with
     * {@code Collections.sort(...)}, which is a stable sort, so visitors of the
     * same age keep the order in which they were added.
     *
     * @param other the visitor to compare against
     * @return a negative number, zero or a positive number when this visitor is
     *         younger than, the same age as, or older than the other visitor
     */
    @Override
    public int compareTo(Visitor other) {
        return Integer.compare(this.getAge(), other.getAge());
    }

    /**
     * Two visitors are equal when they are the same person, which is decided by
     * the numeric id and not by the object reference.
     *
     * @param other the object to compare with
     * @return {@code true} when the other object is a visitor with the same id
     */
    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (other == null || getClass() != other.getClass()) {
            return false;
        }
        Visitor visitor = (Visitor) other;
        return this.getId() == visitor.getId();
    }

    /**
     * Returns a hash code consistent with {@link #equals(Object)}: it is derived
     * from the id only, so equal visitors always land in the same hash bucket.
     *
     * @return the hash code of the visitor id
     */
    @Override
    public int hashCode() {
        return Integer.hashCode(getId());
    }

    /**
     * Returns the details of this visitor.
     *
     * @return a one line description including the ticket type
     */
    @Override
    public String toString() {
        return "Visitor [" + super.toString() + ", ticket=" + ticketType + "]";
    }
}