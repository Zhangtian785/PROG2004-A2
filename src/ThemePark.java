import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * The park as a whole: it holds every attraction, finds them by identifier,
 * reports on them, and is responsible for saving the park to storage and
 * restoring it afterwards.
 *
 * <p>Attractions are held in a {@link HashMap} keyed by the attraction's own
 * identifier. The park is asked for an attraction by its id many times, and a map
 * answers that in a single step instead of walking through a list comparing ids
 * one by one.</p>
 *
 * <p>The park also owns the single park-wide count of visitors served while
 * several attractions run at the same time (Part 8). The counter is an
 * {@link AtomicInteger} because several worker threads update it concurrently: a
 * plain {@code int} would allow two threads to read the same value, both add to it
 * and one of the additions to be lost, which would make the total wrong.</p>
 *
 * @author z25259683
 * @version 1.0
 */
public class ThemePark {

    /** Delimiter used in the backup file. */
    private static final String SEP = ",";

    /** Name of the park, used in messages and stored in the backup. */
    private final String name;

    /** All attractions of the park, keyed by their identifier. */
    private final Map<String, Attraction> attractions = new HashMap<>();

    /** Visitors served by concurrently running attractions (Part 8). */
    private final AtomicInteger servedConcurrently = new AtomicInteger();

    /**
     * Creates an empty park.
     *
     * @param name the name of the park, must not be blank
     * @throws IllegalArgumentException if the name is blank
     */
    public ThemePark(String name) {
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("park name must not be blank");
        }
        this.name = name.trim();
    }

    /**
     * Returns the name of the park.
     *
     * @return the park name
     */
    public String getName() {
        return name;
    }

    /**
     * Adds an attraction to the park. The park refuses a second attraction with an
     * identifier that is already in use, because lookups by id must stay
     * unambiguous.
     *
     * @param attraction the attraction to add, must not be null
     * @return {@code true} when the attraction was added
     * @throws IllegalArgumentException if the attraction is null
     */
    public boolean registerAttraction(Attraction attraction) {
        if (attraction == null) {
            throw new IllegalArgumentException("attraction must not be null");
        }
        if (attractions.containsKey(attraction.getId())) {
            ParkLog.line("  ! " + attraction.getLabel()
                    + " was not registered: the id is already in use.");
            return false;
        }
        attractions.put(attraction.getId(), attraction);
        ParkLog.line("  Registered " + attraction.getLabel()
                + " in " + name + " (capacity " + attraction.getCapacityPerCycle()
                + " per cycle).");
        return true;
    }

    /**
     * Looks an attraction up directly by its identifier.
     *
     * @param id the identifier to look for
     * @return the attraction with that id, or {@code null} when the park has none
     */
    public Attraction findAttraction(String id) {
        if (id == null) {
            return null;
        }
        Attraction found = attractions.get(id.trim());
        if (found == null) {
            ParkLog.line("  No attraction with id \"" + id + "\" is registered in " + name + ".");
        }
        return found;
    }

    /**
     * Returns every attraction in the park.
     *
     * @return an unmodifiable view of the attractions
     */
    public Collection<Attraction> getAttractions() {
        return Collections.unmodifiableCollection(attractions.values());
    }

    /**
     * Returns how many attractions the park holds.
     *
     * @return the number of registered attractions
     */
    public int getAttractionCount() {
        return attractions.size();
    }

    /**
     * Reports how many seats one attraction has served so far. A visitor who
     * attended the attraction several times counts once per visit.
     *
     * @param attractionId the identifier of the attraction
     * @return the number of seats served, or -1 when no attraction has that id
     */
    public int getSeatsServed(String attractionId) {
        Attraction attraction = attractions.get(attractionId == null ? null : attractionId.trim());
        if (attraction == null) {
            ParkLog.line("  ! No attraction with id \"" + attractionId + "\" - cannot report seats served.");
            return -1;
        }
        return attraction.getHistoryCount();
    }

    /**
     * Reports how many different visitors the park has admitted across all of its
     * attractions, counting a visitor who attended several attractions only once.
     *
     * <p>A {@link HashSet} is the right tool here: it keeps one element per equal
     * object, so uniting all of the visit histories and taking the size gives the
     * number of distinct people. It relies on {@link Visitor#equals(Object)} and
     * {@link Visitor#hashCode()}, which compare visitor ids.</p>
     *
     * @return the number of distinct visitors served anywhere in the park
     */
    public int countDistinctVisitors() {
        Set<Visitor> distinctVisitors = new HashSet<>();
        for (Attraction attraction : attractions.values()) {
            distinctVisitors.addAll(attraction.getVisitHistory());
        }
        return distinctVisitors.size();
    }

    /**
     * Reports how many seats the park has served in total, by adding up every
     * attraction's history. Used to check the concurrently maintained total.
     *
     * @return the sum of all served seats
     */
    public int countAllSeatsServed() {
        int total = 0;
        for (Attraction attraction : attractions.values()) {
            total += attraction.getHistoryCount();
        }
        return total;
    }

    /**
     * Adds to the park-wide total that the concurrent attractions keep up to date.
     * The update is atomic, so two threads adding at the same moment cannot lose
     * an addition.
     *
     * @param seats number of seats that have just been served
     */
    public void addServedConcurrently(int seats) {
        if (seats > 0) {
            servedConcurrently.addAndGet(seats);
        }
    }

    /**
     * Returns the park-wide total of seats served by concurrently running
     * attractions.
     *
     * @return the current total
     */
    public int getServedConcurrently() {
        return servedConcurrently.get();
    }

    /**
     * Sets the concurrent total back to zero, ready for a new run.
     */
    public void resetConcurrentTotal() {
        servedConcurrently.set(0);
    }

    // ------------------------------------------------------------------
    // Part 7 - writing the park to storage and reading it back
    // ------------------------------------------------------------------

    /**
     * Writes the whole park to a text file: its name, every visitor that is either
     * waiting or already served, every attraction with its operator and counters,
     * and then the waiting line and the visit history of each attraction.
     *
     * <p>The file is written one record per line and the values inside a record are
     * separated by commas, which keeps it readable and easy to parse.</p>
     *
     * <p>The {@code BufferedWriter} is opened in a try-with-resources statement, so
     * the file is closed whatever happens - whether the write succeeds or throws.
     * Any {@link IOException} is reported to the console instead of being allowed to
     * crash the program.</p>
     *
     * @param fileName path of the file to write
     * @return {@code true} when the park was saved completely
     */
    public boolean saveToFile(String fileName) {
        if (fileName == null || fileName.trim().isEmpty()) {
            ParkLog.error("A file name is required to save the park.");
            return false;
        }

        // Every visitor that has to be stored: those waiting plus those served,
        // one entry per person.
        Map<Integer, Visitor> visitorsToStore = new LinkedHashMap<>();
        for (Attraction attraction : attractions.values()) {
            for (Visitor visitor : attraction.getWaitingLine()) {
                visitorsToStore.put(visitor.getId(), visitor);
            }
            for (Visitor visitor : attraction.getVisitHistory()) {
                visitorsToStore.put(visitor.getId(), visitor);
            }
        }

        try (BufferedWriter writer = new BufferedWriter(new FileWriter(fileName))) {
            writer.write("# PROG2004 theme park backup");
            writer.newLine();
            writer.write("PARK" + SEP + clean(name));
            writer.newLine();

            for (Visitor visitor : visitorsToStore.values()) {
                writer.write("V" + SEP + visitor.getId() + SEP + clean(visitor.getName()) + SEP
                        + visitor.getAge() + SEP + clean(visitor.getTicketType()));
                writer.newLine();
            }

            for (Attraction attraction : attractions.values()) {
                Staff operator = attraction.getOperator();
                writer.write("A" + SEP + attraction.getKind() + SEP + attraction.getId() + SEP
                        + clean(attraction.getName()) + SEP + attraction.getCapacityPerCycle() + SEP
                        + attraction.getCyclesRun() + SEP
                        + (operator == null ? "-1" : String.valueOf(operator.getId())) + SEP
                        + (operator == null ? "-" : clean(operator.getName())) + SEP
                        + (operator == null ? "0" : String.valueOf(operator.getAge())) + SEP
                        + (operator == null ? "-" : clean(operator.getRole())));
                writer.newLine();
            }

            for (Attraction attraction : attractions.values()) {
                for (Visitor visitor : attraction.getWaitingLine()) {
                    writer.write("Q" + SEP + attraction.getId() + SEP + visitor.getId());
                    writer.newLine();
                }
            }

            for (Attraction attraction : attractions.values()) {
                for (Visitor visitor : attraction.getVisitHistory()) {
                    writer.write("H" + SEP + attraction.getId() + SEP + visitor.getId());
                    writer.newLine();
                }
            }

            ParkLog.line("  Saved " + name + " to \"" + fileName + "\": "
                    + attractions.size() + " attraction(s), " + visitorsToStore.size()
                    + " visitor(s), " + countAllSeatsServed() + " served seat(s).");
            return true;
        } catch (java.io.FileNotFoundException exception) {
            ParkLog.error("Could not create \"" + fileName
                    + "\": the folder does not exist or cannot be written to.");
            ParkLog.line("  Nothing was lost - the park is still in memory.");
            return false;
        } catch (IOException exception) {
            ParkLog.error("Could not save the park to \"" + fileName + "\": " + exception.getMessage());
            ParkLog.line("  Nothing was lost - the park is still in memory.");
            return false;
        }
    }

    /**
     * Reads a park back from a backup file.
     *
     * <p>Storage is not reliable: the file may be missing, unreadable, or contain a
     * line that is not in the expected format. A missing or unreadable file is
     * reported and the method returns {@code null}. A single damaged line is
     * reported with its line number and skipped, so one bad record does not cost
     * the rest of the park's data, and the remaining records are still restored.</p>
     *
     * @param fileName path of the backup file to read
     * @return the restored park, or {@code null} when the file could not be read at
     *         all
     */
    public static ThemePark loadFromFile(String fileName) {
        if (fileName == null || fileName.trim().isEmpty()) {
            ParkLog.error("A file name is required to restore the park.");
            return null;
        }

        List<String> lines = new ArrayList<>();
        try (BufferedReader reader = new BufferedReader(new FileReader(fileName))) {
            String line;
            while ((line = reader.readLine()) != null) {
                lines.add(line);
            }
        } catch (java.io.FileNotFoundException exception) {
            ParkLog.error("The backup file \"" + fileName + "\" does not exist.");
            ParkLog.line("  The park was not restored.");
            return null;
        } catch (IOException exception) {
            ParkLog.error("Could not read the backup file \"" + fileName + "\": " + exception.getMessage());
            ParkLog.line("  The park was not restored.");
            return null;
        }

        String parkName = "Restored park";
        for (String line : lines) {
            String[] fields = line.split(SEP, -1);
            if (fields.length > 1 && "PARK".equals(fields[0].trim())) {
                parkName = fields[1].trim();
                break;
            }
        }

        ThemePark park = new ThemePark(parkName);
        Map<Integer, Visitor> visitors = new LinkedHashMap<>();
        List<String[]> waitingRecords = new ArrayList<>();
        List<String[]> historyRecords = new ArrayList<>();
        int skipped = 0;
        int lineNumber = 0;

        for (String line : lines) {
            lineNumber++;
            String trimmed = line.trim();
            if (trimmed.isEmpty() || trimmed.startsWith("#")) {
                continue;
            }
            String[] fields = trimmed.split(SEP, -1);
            String recordType = fields[0].trim();
            try {
                if ("PARK".equals(recordType)) {
                    continue;
                } else if ("V".equals(recordType)) {
                    if (fields.length < 5) {
                        throw new IllegalArgumentException("a visitor record needs 5 values, found "
                                + fields.length);
                    }
                    Visitor visitor = new Visitor(Integer.parseInt(fields[1].trim()),
                            fields[2], Integer.parseInt(fields[3].trim()), fields[4]);
                    visitors.put(visitor.getId(), visitor);
                } else if ("A".equals(recordType)) {
                    if (fields.length < 10) {
                        throw new IllegalArgumentException("an attraction record needs 10 values, found "
                                + fields.length);
                    }
                    Attraction attraction = createAttraction(fields[1].trim(), fields[2], fields[3],
                            Integer.parseInt(fields[4].trim()));
                    int cycles = Integer.parseInt(fields[5].trim());
                    attraction.restoreCycleCount(cycles);
                    int operatorId = Integer.parseInt(fields[6].trim());
                    if (operatorId > 0) {
                        Staff operator = new Staff(operatorId, fields[7],
                                Integer.parseInt(fields[8].trim()), fields[9]);
                        attraction.assignOperator(operator);
                    }
                    park.registerAttraction(attraction);
                } else if ("Q".equals(recordType)) {
                    waitingRecords.add(fields);
                } else if ("H".equals(recordType)) {
                    historyRecords.add(fields);
                } else {
                    throw new IllegalArgumentException("unknown record type \"" + recordType + "\"");
                }
            } catch (RuntimeException exception) {
                skipped++;
                ParkLog.error("Line " + lineNumber + " of \"" + fileName + "\" was skipped: "
                        + exception.getMessage());
            }
        }

        // The waiting lines and histories are attached in a second pass, so the file
        // is restored correctly even if a Q or H record appears before its attraction.
        skipped += restoreRecords(park, visitors, waitingRecords, historyRecords, fileName);

        ParkLog.line("  Restored " + park.getName() + " from \"" + fileName + "\": "
                + park.getAttractionCount() + " attraction(s), " + park.countDistinctVisitors()
                + " distinct visitor(s), " + park.countAllSeatsServed() + " served seat(s), "
                + skipped + " line(s) skipped.");
        return park;
    }

    /**
     * Applies the waiting line and visit history records that were collected while
     * reading the file.
     *
     * @param park            the park being restored
     * @param visitors        every visitor found in the file, keyed by id
     * @param waitingRecords  the Q records, each holding an attraction id and a visitor id
     * @param historyRecords  the H records, each holding an attraction id and a visitor id
     * @param fileName        the file name, used in messages
     * @return the number of records that could not be applied
     */
    private static int restoreRecords(ThemePark park, Map<Integer, Visitor> visitors,
                                      List<String[]> waitingRecords, List<String[]> historyRecords,
                                      String fileName) {
        int skipped = 0;
        List<String[]> allRecords = new ArrayList<>(waitingRecords);
        allRecords.addAll(historyRecords);
        int waitingSize = waitingRecords.size();

        for (int index = 0; index < allRecords.size(); index++) {
            String[] fields = allRecords.get(index);
            boolean isWaitingRecord = index < waitingSize;
            try {
                if (fields.length < 3) {
                    throw new IllegalArgumentException("a " + fields[0]
                            + " record needs 3 values, found " + fields.length);
                }
                String attractionId = fields[1].trim();
                int visitorId = Integer.parseInt(fields[2].trim());
                Attraction attraction = park.findAttraction(attractionId);
                if (attraction == null) {
                    throw new IllegalArgumentException("no attraction with id \"" + attractionId + "\"");
                }
                Visitor visitor = visitors.get(visitorId);
                if (visitor == null) {
                    throw new IllegalArgumentException("no visitor with id " + visitorId);
                }
                if (isWaitingRecord) {
                    attraction.addVisitorToLine(visitor);
                } else {
                    attraction.recordVisit(visitor);
                }
            } catch (RuntimeException exception) {
                skipped++;
                ParkLog.error("A " + fields[0] + " record in \"" + fileName + "\" was skipped: "
                        + exception.getMessage());
            }
        }
        return skipped;
    }

    /**
     * Creates the right kind of attraction for a record read from the file.
     *
     * @param kind     the attraction kind stored in the file, "Ride" or "Show"
     * @param id       the identifier of the attraction
     * @param name     the display name of the attraction
     * @param capacity the number of visitors served per cycle
     * @return the new attraction
     * @throws IllegalArgumentException if the kind is not one the park knows
     */
    private static Attraction createAttraction(String kind, String id, String name, int capacity) {
        if ("Ride".equals(kind)) {
            return new Ride(id, name, capacity);
        }
        if ("Show".equals(kind)) {
            return new Show(id, name, capacity);
        }
        throw new IllegalArgumentException("unknown attraction kind \"" + kind + "\"");
    }

    /**
     * Removes the characters that would break the record layout of the backup
     * file, so that a name containing a comma cannot corrupt the data.
     *
     * @param value the text to clean
     * @return the text without commas, carriage returns or line feeds
     */
    private static String clean(String value) {
        if (value == null) {
            return "";
        }
        return value.replace(SEP, " ").replace("\r", " ").replace("\n", " ").trim();
    }

    /**
     * Returns a one line summary of the park.
     *
     * @return the park name and the number of attractions it holds
     */
    @Override
    public String toString() {
        return "ThemePark " + name + " [attractions=" + attractions.size()
                + ", allSeatsServed=" + countAllSeatsServed()
                + ", concurrentTotal=" + servedConcurrently.get() + "]";
    }
}