/**
 * A ride, such as a roller coaster or a merry-go-round.
 *
 * <p>A ride inherits the whole visitor-serving core from {@link Attraction} and
 * adds the two things that make it a ride: its own rule for whether a cycle may
 * run, and the fact that it must be inspected for safety, which is why it also
 * implements {@link Inspectable}.</p>
 *
 * <p>A ride only runs when there is an operator, at least one visitor is waiting
 * and the ride is not closed for inspection. Doing nothing while the line is empty
 * is the whole point of a ride: there is nobody to serve.</p>
 *
 * @author z25259683
 * @version 1.0
 */
public class Ride extends Attraction implements Inspectable {

    /** State of the safety inspection of this ride. */
    private final InspectionRecord inspection;

    /**
     * Creates a ride that has never been inspected and has no operator.
     *
     * @param id               unique identifier, must not be blank
     * @param name             display name, must not be blank
     * @param capacityPerCycle visitors served per cycle, must be greater than zero
     */
    public Ride(String id, String name, int capacityPerCycle) {
        super(id, name, capacityPerCycle);
        // The label is built from the arguments rather than from getDisplayName(),
        // because calling an overridable method while the object is still being
        // constructed is unsafe.
        this.inspection = new InspectionRecord("Ride " + name.trim() + " (" + id.trim() + ")");
    }

    /**
     * Returns the kind of attraction.
     *
     * @return the text "Ride"
     */
    @Override
    public String getKind() {
        return "Ride";
    }

    /**
     * A ride may only run a cycle when it is staffed, has at least one visitor
     * waiting, and is not closed for inspection.
     *
     * @return {@code null} when a cycle may run, otherwise the reason it may not
     */
    @Override
    protected String checkCanRun() {
        if (getOperator() == null) {
            return "no staff member is operating it";
        }
        if (inspection.isUnderInspection()) {
            return "it is closed for a safety inspection";
        }
        if (getWaitingCount() == 0) {
            return "nobody is waiting in the line";
        }
        return null;
    }

    /**
     * Returns a readable name for this ride, used in inspection messages.
     *
     * @return the kind, name and identifier of this ride
     */
    @Override
    public String getDisplayName() {
        return getLabel();
    }

    /**
     * Closes the ride and starts a safety inspection. A ride that is already under
     * inspection stays as it is.
     *
     * @param inspectorName the staff member carrying out the inspection
     */
    @Override
    public void startInspection(String inspectorName) {
        if (!inspection.start(inspectorName)) {
            ParkLog.line("  ! " + getDisplayName() + " is already closed for inspection.");
        }
    }

    /**
     * Records the outcome of the inspection and reopens the ride.
     *
     * @param result a short description of the outcome
     */
    @Override
    public void completeInspection(String result) {
        if (!inspection.complete(result)) {
            ParkLog.line("  ! " + getDisplayName() + " was not under inspection.");
        }
    }

    /**
     * Reports whether the ride is currently closed for inspection.
     *
     * @return {@code true} while the inspection is underway
     */
    @Override
    public boolean isUnderInspection() {
        return inspection.isUnderInspection();
    }

    /**
     * Returns the outcome of the most recent completed inspection.
     *
     * @return the last recorded result
     */
    @Override
    public String getLastInspectionResult() {
        return inspection.getLastResult();
    }

    /**
     * Returns the details of this ride.
     *
     * @return a one line description including the inspection state
     */
    @Override
    public String toString() {
        return super.toString() + " [underInspection=" + inspection.isUnderInspection()
                + ", lastInspection=" + inspection.getLastResult() + "]";
    }
}