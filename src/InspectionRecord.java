/**
 * Holds the state and the rules of one safety inspection: whether the object is
 * closed, who is inspecting it, and the result of the last completed inspection.
 *
 * <p>A ride and a toilet are not related by inheritance, but both must record
 * inspections in exactly the same way. Copying that logic into both classes would
 * mean maintaining the same rules twice, so the logic lives here once and each
 * {@link Inspectable} class holds one of these and delegates to it (Module 3 -
 * composition instead of inheritance).</p>
 *
 * <p>The class is silent: it changes state and lets its owner print the message,
 * because the owner is the object that knows its own display name.</p>
 *
 * @author z25259683
 * @version 1.0
 */
public class InspectionRecord {

    /** Text used before any inspection has taken place. */
    public static final String NO_INSPECTION = "no inspection recorded yet";

    /** The name of the object this record belongs to, used only for messages. */
    private final String ownerLabel;

    /** {@code true} while the object is closed for inspection. */
    private boolean underInspection;

    /** Name of the staff member currently inspecting the object. */
    private String inspectorName;

    /** Outcome of the most recent completed inspection. */
    private String lastResult;

    /**
     * Creates an empty record: nothing inspected yet, object open.
     *
     * @param ownerLabel a readable name of the owning object
     */
    public InspectionRecord(String ownerLabel) {
        this.ownerLabel = ownerLabel;
        this.inspectorName = "-";
        this.lastResult = NO_INSPECTION;
    }

    /**
     * Closes the object and marks an inspection as started.
     *
     * @param inspectorName the staff member carrying out the inspection
     * @return {@code true} when the inspection was started, {@code false} when the
     *         object was already being inspected and nothing changed
     */
    public boolean start(String inspectorName) {
        if (underInspection) {
            return false;
        }
        this.underInspection = true;
        this.inspectorName = inspectorName;
        this.lastResult = "inspection in progress";
        return true;
    }

    /**
     * Records the outcome and reopens the object.
     *
     * @param result the outcome of the inspection; when blank, a default message
     *               is stored instead
     * @return {@code true} when the inspection was completed, {@code false} when
     *         no inspection was underway
     */
    public boolean complete(String result) {
        if (!underInspection) {
            return false;
        }
        this.underInspection = false;
        this.lastResult = (result == null || result.trim().isEmpty())
                ? "completed with no result recorded"
                : result.trim();
        return true;
    }

    /**
     * Reports whether the object is currently closed for inspection.
     *
     * @return {@code true} while the inspection is underway
     */
    public boolean isUnderInspection() {
        return underInspection;
    }

    /**
     * Returns the outcome of the most recent completed inspection.
     *
     * @return the last result, or {@value #NO_INSPECTION}
     */
    public String getLastResult() {
        return lastResult;
    }

    /**
     * Returns the name of the staff member involved in the current or last
     * inspection.
     *
     * @return the inspector name, or "-" when nobody has inspected the object
     */
    public String getInspectorName() {
        return inspectorName;
    }

    /**
     * Returns the label of the owning object.
     *
     * @return the label supplied when this record was created
     */
    public String getOwnerLabel() {
        return ownerLabel;
    }
}