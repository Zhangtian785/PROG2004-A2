/**
 * A toilet block in the park.
 *
 * <p>A toilet is a facility, not an attraction: it has no waiting line, no
 * operator, no visitors to serve and it is not part of the attraction family.
 * What it does share with a ride is that it must be inspected from time to time,
 * which is exactly the kind of relationship an interface expresses - a toilet is
 * {@link Inspectable} without being an {@link Attraction}.</p>
 *
 * <p>The inspection state itself comes from a shared {@link InspectionRecord}, so
 * the rules about being closed and reopened are written once and behave the same
 * way as they do for a ride.</p>
 *
 * @author z25259683
 * @version 1.0
 */
public class Toilet implements Inspectable {

    /** Unique identifier of this toilet block. */
    private final String id;

    /** Where in the park this toilet block is. */
    private final String location;

    /** State of the safety and cleanliness inspection of this toilet block. */
    private final InspectionRecord inspection;

    /**
     * Creates a toilet block that has never been inspected.
     *
     * @param id       unique identifier, must not be blank
     * @param location where the block is, must not be blank
     * @throws IllegalArgumentException if the id or the location is blank
     */
    public Toilet(String id, String location) {
        if (id == null || id.trim().isEmpty()) {
            throw new IllegalArgumentException("toilet id must not be blank");
        }
        if (location == null || location.trim().isEmpty()) {
            throw new IllegalArgumentException("toilet location must not be blank");
        }
        this.id = id.trim();
        this.location = location.trim();
        // The label is built from the arguments rather than from getDisplayName(),
        // because calling an overridable method while the object is still being
        // constructed is unsafe.
        this.inspection = new InspectionRecord("Toilet " + this.id + " (" + this.location + ")");
    }

    /**
     * Returns the unique identifier of this toilet block.
     *
     * @return the identifier
     */
    public String getId() {
        return id;
    }

    /**
     * Returns where this toilet block is.
     *
     * @return the location description
     */
    public String getLocation() {
        return location;
    }

    /**
     * Returns a readable name for this toilet block, used in inspection messages.
     *
     * @return the identifier and location of this toilet block
     */
    @Override
    public String getDisplayName() {
        return "Toilet " + id + " (" + location + ")";
    }

    /**
     * Closes the toilet block and starts an inspection.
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
     * Records the outcome of the inspection and reopens the toilet block.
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
     * Reports whether the toilet block is currently closed for inspection.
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
     * Returns the details of this toilet block.
     *
     * @return a one line description including the inspection state
     */
    @Override
    public String toString() {
        return getDisplayName() + " [underInspection=" + inspection.isUnderInspection()
                + ", lastInspection=" + inspection.getLastResult() + "]";
    }
}