/**
 * The job of running one attraction for a number of cycles on a worker thread.
 *
 * <p>Each task holds the attraction it works on, how many cycles it should run and
 * the park whose park-wide total has to be updated. Because every task adds to the
 * same {@link ThemePark} counter, that update has to be atomic - which is why the
 * park exposes {@code addServedConcurrently(int)} rather than a plain field.</p>
 *
 * <p>Implementing {@link Runnable} lets the same job be handed to an
 * {@code ExecutorService}, so the program does not have to create and start a
 * thread by hand for every attraction.</p>
 *
 * @author z25259683
 * @version 1.0
 */
public class AttractionTask implements Runnable {

    /** The park whose total is updated as visitors are served. */
    private final ThemePark park;

    /** The attraction this task runs. */
    private final Attraction attraction;

    /** How many cycles this task should attempt. */
    private final int cyclesToRun;

    /**
     * Creates a task that runs one attraction several times.
     *
     * @param park        the park that owns the shared total, must not be null
     * @param attraction  the attraction to run, must not be null
     * @param cyclesToRun how many cycles to attempt, must be greater than zero
     * @throws IllegalArgumentException if an argument is null or the cycle count is
     *                                  not positive
     */
    public AttractionTask(ThemePark park, Attraction attraction, int cyclesToRun) {
        if (park == null) {
            throw new IllegalArgumentException("park must not be null");
        }
        if (attraction == null) {
            throw new IllegalArgumentException("attraction must not be null");
        }
        if (cyclesToRun <= 0) {
            throw new IllegalArgumentException("cycles to run must be greater than zero");
        }
        this.park = park;
        this.attraction = attraction;
        this.cyclesToRun = cyclesToRun;
    }

    /**
     * Runs the attraction the requested number of times and adds every seat served
     * to the park-wide total.
     *
     * <p>This method runs on a worker thread, so it must not assume that it is the
     * only one changing the total. The addition goes through the park's atomic
     * counter, and every console line is a single call to {@code println}, so the
     * output of the two workers can be read even when it interleaves.</p>
     */
    @Override
    public void run() {
        String worker = Thread.currentThread().getName();
        ParkLog.line("  [" + worker + "] starting " + attraction.getLabel()
                + " for " + cyclesToRun + " cycle(s).");

        for (int cycle = 1; cycle <= cyclesToRun; cycle++) {
            int served = attraction.runCycle();
            if (served > 0) {
                // Atomic increment: two workers adding at the same moment cannot
                // overwrite each other's contribution.
                park.addServedConcurrently(served);
            }
            try {
                // A short pause makes the two workers overlap, so the interleaved
                // output shows that the attractions really do run at the same time.
                Thread.sleep(40);
            } catch (InterruptedException exception) {
                Thread.currentThread().interrupt();
                ParkLog.line("  [" + worker + "] was interrupted and stops early.");
                return;
            }
        }

        ParkLog.line("  [" + worker + "] finished " + attraction.getLabel() + ".");
    }

    /**
     * Returns the attraction this task runs.
     *
     * @return the attraction
     */
    public Attraction getAttraction() {
        return attraction;
    }

    /**
     * Returns how many cycles this task attempts.
     *
     * @return the requested number of cycles
     */
    public int getCyclesToRun() {
        return cyclesToRun;
    }
}