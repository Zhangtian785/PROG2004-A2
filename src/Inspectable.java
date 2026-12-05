/**
 * The contract shared by everything in the park that a staff member may need to
 * inspect for safety: rides today, and in the future toilets, car parks or first
 * aid stations.
 *
 * <p>These types have no common ancestor and nothing else in common - a toilet is
 * not an attraction - so inheritance cannot express "can be inspected". An
 * interface can, and it keeps the contract deliberately narrow: it says only what
 * any inspectable thing must be able to do. Anything specific to running an
 * attraction (waiting lines, operators, cycles) is deliberately left out, because
 * a toilet must be able to honour exactly the same contract as a ride.</p>
 *
 * @author z25259683
 * @version 1.0
 */
public interface Inspectable {

    /**
     * Returns a readable name for this object, used in log messages.
     *
     * @return a description of the object, for example "Ride Thunder Coaster (R1)"
     */
    String getDisplayName();

    /**
     * Closes this object and marks the start of an inspection. While the
     * inspection is underway the object cannot be used.
     *
     * @param inspectorName the name of the staff member carrying out the inspection
     */
    void startInspection(String inspectorName);

    /**
     * Records the outcome of the inspection and reopens the object.
     *
     * @param result a short description of the outcome, for example "Passed"
     */
    void completeInspection(String result);

    /**
     * Reports whether an inspection is currently underway.
     *
     * @return {@code true} while the object is closed for inspection
     */
    boolean isUnderInspection();

    /**
     * Returns the outcome of the most recent completed inspection.
     *
     * @return the last recorded result, or a message saying that no inspection
     *         has been recorded yet
     */
    String getLastInspectionResult();
}