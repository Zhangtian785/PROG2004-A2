/**
 * A show, such as a live performance or a dolphin display.
 *
 * <p>A show reuses the whole visitor-serving core inherited from
 * {@link Attraction} - the same waiting line, the same visit history and the same
 * {@code runCycle()} skeleton - but it answers the "may a cycle run?" question
 * differently: unlike a ride, a performance goes ahead even when nobody is
 * waiting, because the performers are on stage anyway and the show must go on. An
 * empty performance still counts as a cycle.</p>
 *
 * <p>A show does not implement {@link Inspectable}: there is no technical
 * machinery to check, so a show is not something a staff member inspects.</p>
 *
 * @author z25259683
 * @version 1.0
 */
public class Show extends Attraction {

    /**
     * Creates a show that has no operator yet.
     *
     * @param id               unique identifier, must not be blank
     * @param name             display name, must not be blank
     * @param capacityPerCycle visitors admitted per cycle, must be greater than zero
     */
    public Show(String id, String name, int capacityPerCycle) {
        super(id, name, capacityPerCycle);
    }

    /**
     * Returns the kind of attraction.
     *
     * @return the text "Show"
     */
    @Override
    public String getKind() {
        return "Show";
    }

    /**
     * A show may run a cycle whenever it has an operator, even when the waiting
     * line is empty.
     *
     * @return {@code null} when a cycle may run, otherwise the reason it may not
     */
    @Override
    protected String checkCanRun() {
        if (getOperator() == null) {
            return "no staff member is operating it";
        }
        return null;
    }

    /**
     * Returns the details of this show.
     *
     * @return a one line description of this show
     */
    @Override
    public String toString() {
        return super.toString();
    }
}