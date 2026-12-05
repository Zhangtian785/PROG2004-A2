import java.io.BufferedWriter;
import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

/**
 * Entry point of the theme park simulation.
 *
 * <p>The system has no screen, no menus and no real staff or visitors, so the only
 * way to see it work is to build objects, make them interact and print what
 * happens. {@code main} therefore contains a short scripted simulation that stands
 * in for the real users of the park: it is split into eight parts, one for each
 * part of the brief, and each part is independent so that any one of them can be
 * read, run and understood on its own.</p>
 *
 * <p>Every method that changes something prints a message, so the console output
 * can be followed from the first visitor created to the final park-wide total.</p>
 *
 * @author z25259683
 * @version 1.0
 */
public class AssignmentTwo {

    /**
     * Runs the eight demonstrations that make up Assessment 2.
     *
     * @param args not used
     */
    public static void main(String[] args) {
        partOneModelTheParksPeople();
        partTwoModelTheParksAttractions();
        partThreeManageTheWaitingLine();
        partFourBuildTheVisitHistory();
        partFiveOperateAnAttraction();
        partSixManageThePark();
        partSevenBackUpAndRestoreThePark();
        partEightRunTheParkConcurrently();

        ParkLog.line("");
        ParkLog.line("End of the demonstration.");
    }

    // ==================================================================
    // PART 1 - Modelling the park's people
    // ==================================================================

    /**
     * Creates staff and visitors, prints every one of them in full and shows that
     * visitors can be ordered by age.
     */
    private static void partOneModelTheParksPeople() {
        ParkLog.part(1, "Modelling the park's people");

        ParkLog.step("Creating staff and visitors");
        Staff supervisor = new Staff(101, "Dana Whitfield", 34, "Ride Supervisor");
        Staff technician = new Staff("Marcus Lee", 29);
        Visitor alice = new Visitor(1001, "Alice Nguyen", 24);
        Visitor ben = new Visitor(1002, "Ben Carter", 17, "Season Pass");
        Visitor chen = new Visitor(1003, "Chen Wei", 42);
        Visitor dara = new Visitor(1004, "Dara Okafor", 31);

        ParkLog.line("  " + supervisor);
        ParkLog.line("  " + technician);
        ParkLog.line("  " + alice);
        ParkLog.line("  " + ben);
        ParkLog.line("  " + chen);
        ParkLog.line("  " + dara);

        ParkLog.step("Ordering the visitors by age");
        List<Visitor> group = new ArrayList<>(Arrays.asList(alice, ben, chen, dara));
        ParkLog.line("  In the order they were created:");
        printVisitors(group);
        Collections.sort(group);
        ParkLog.line("  After Collections.sort(group) - youngest first:");
        printVisitors(group);

        ParkLog.step("The objects protect themselves against invalid data");
        try {
            Visitor invalid = new Visitor(-7, "   ", 200);
            ParkLog.line("  this should never be printed: " + invalid);
        } catch (IllegalArgumentException exception) {
            ParkLog.line("  A visitor with id -7, a blank name and age 200 was rejected: "
                    + exception.getMessage());
        }

        ParkLog.step("The same person is recognised even in a different object");
        Visitor aliceAgain = new Visitor(1001, "Alice Nguyen", 24);
        ParkLog.line("  alice.equals(aliceAgain), a separate object with id 1001: "
                + alice.equals(aliceAgain));
        ParkLog.line("  alice.equals(ben): " + alice.equals(ben));
    }

    // ==================================================================
    // PART 2 - Modelling the park's attractions and their capabilities
    // ==================================================================

    /**
     * Creates a ride, a show and a toilet, assigns and removes an operator, and has
     * a staff member inspect a ride and a toilet - showing that the inspected object
     * is closed while the inspection is underway.
     */
    private static void partTwoModelTheParksAttractions() {
        ParkLog.part(2, "Modelling the park's attractions and their capabilities");

        Staff supervisor = new Staff(201, "Priya Raman", 41, "Ride Supervisor");
        Ride coaster = new Ride("R1", "Thunder Coaster", 3);
        Show show = new Show("S1", "Dolphin Splash", 6);
        Toilet toilet = new Toilet("T1", "beside the main gate");

        ParkLog.step("One ride, one show and one toilet");
        ParkLog.line("  " + coaster);
        ParkLog.line("  " + show);
        ParkLog.line("  " + toilet);

        ParkLog.step("Assigning and then removing an operator");
        coaster.assignOperator(supervisor);
        ParkLog.line("  operator of " + coaster.getLabel() + ": "
                + coaster.getOperator().getName() + " (" + coaster.getOperator().getRole() + ")");
        coaster.removeOperator();
        ParkLog.line("  operator after removal: "
                + (coaster.getOperator() == null ? "none" : coaster.getOperator().getName()));

        ParkLog.step("A ride cannot be used while it is being inspected");
        coaster.assignOperator(supervisor);
        coaster.addVisitorToLine(new Visitor(2001, "Chloe Adams", 22));
        coaster.addVisitorToLine(new Visitor(2002, "Diego Santos", 31));
        supervisor.startInspection(coaster);
        ParkLog.line("  under inspection: " + coaster.isUnderInspection());
        int servedWhileClosed = coaster.runCycle();
        ParkLog.line("  visitors served while the ride was closed: " + servedWhileClosed);
        supervisor.completeInspection(coaster, "Passed - brakes and restraints checked");
        ParkLog.line("  under inspection: " + coaster.isUnderInspection());
        ParkLog.line("  last inspection result: " + coaster.getLastInspectionResult());
        ParkLog.line("  the same ride can now run a cycle:");
        coaster.runCycle();

        ParkLog.step("A toilet is inspected through exactly the same contract");
        supervisor.performInspection(toilet);
        ParkLog.line("  toilet under inspection: " + toilet.isUnderInspection());
        ParkLog.line("  last inspection result: " + toilet.getLastInspectionResult());

        ParkLog.step("A show is not inspectable, and the design says so");
        ParkLog.line("  " + show.getLabel()
                + " does not implement Inspectable - there is no machinery to check,"
                + " so staff cannot be asked to inspect it.");
    }

    // ==================================================================
    // PART 3 - Managing the waiting line
    // ==================================================================

    /**
     * Adds visitors to a waiting line, displays the line, serves the visitor who has
     * waited longest and displays the line again.
     */
    private static void partThreeManageTheWaitingLine() {
        ParkLog.part(3, "Managing the waiting line");

        Ride wheel = new Ride("R2", "Sunset Ferris Wheel", 2);
        wheel.assignOperator(new Staff(301, "Owen Brooks", 26, "Attractions Assistant"));

        ParkLog.step("Four visitors join the line in the order they arrive");
        wheel.addVisitorToLine(new Visitor(3001, "Ella Novak", 19));
        wheel.addVisitorToLine(new Visitor(3002, "Farid Haddad", 35));
        wheel.addVisitorToLine(new Visitor(3003, "Grace Lim", 27));
        wheel.addVisitorToLine(new Visitor(3004, "Hugo Petit", 8));
        wheel.showWaitingLine();

        ParkLog.step("The visitor who has waited longest is served next");
        Visitor next = wheel.pollNextVisitor();
        ParkLog.line("  next to be served: " + (next == null ? "nobody" : next.getName()));
        wheel.showWaitingLine();

        ParkLog.step("Serving the rest of the line");
        while (wheel.getWaitingCount() > 0) {
            wheel.pollNextVisitor();
        }
        wheel.showWaitingLine();

        ParkLog.step("Asking for a visitor when the line is already empty");
        wheel.pollNextVisitor();
    }

    // ==================================================================
    // PART 4 - Building and ordering the visit history
    // ==================================================================

    /**
     * Records several visits - including three visitors who share a name - checks
     * whether a visitor already appears in the history, reports the count and
     * displays the history in both supported orders.
     */
    private static void partFourBuildTheVisitHistory() {
        ParkLog.part(4, "Building and ordering the visit history");

        Ride rapids = new Ride("R3", "Canyon Rapids", 4);
        rapids.assignOperator(new Staff(401, "Ines Moreau", 33, "Ride Supervisor"));

        Visitor amelia = new Visitor(4001, "Amelia Ford", 34);
        Visitor nikhil = new Visitor(4002, "Nikhil Rao", 19);
        Visitor ameliaB = new Visitor(4003, "Amelia Ford", 27);
        Visitor sofia = new Visitor(4004, "Sofia Marino", 12);
        Visitor ameliaC = new Visitor(4005, "Amelia Ford", 41);

        ParkLog.step("Recording five visits, three of them by visitors named Amelia Ford");
        rapids.recordVisit(amelia);
        rapids.recordVisit(nikhil);
        rapids.recordVisit(ameliaB);
        rapids.recordVisit(sofia);
        rapids.recordVisit(ameliaC);

        ParkLog.step("Checking whether a visitor already appears in the history");
        ParkLog.line("  hasVisited(Amelia Ford, id 4003): " + rapids.hasVisited(ameliaB));
        ParkLog.line("  hasVisited(Amelia Ford, id 4003) passing a different object with the same id: "
                + rapids.hasVisited(new Visitor(4003, "Amelia Ford", 27)));
        ParkLog.line("  hasVisited(Tom Reyes, id 4999): "
                + rapids.hasVisited(new Visitor(4999, "Tom Reyes", 45)));

        ParkLog.step("How many visits have been recorded");
        ParkLog.line("  history size: " + rapids.getHistoryCount());

        ParkLog.step("The history ordered by age");
        rapids.showHistoryByAge();

        ParkLog.step("The history ordered by name, and by id when the names are equal");
        rapids.showHistoryByNameAndId();
    }

    // ==================================================================
    // PART 5 - Operating an attraction
    // ==================================================================

    /**
     * Runs cycles on a ride until it is empty, shows the ride refusing to run for
     * each of its three reasons, and shows a show running to an empty house.
     */
    private static void partFiveOperateAnAttraction() {
        ParkLog.part(5, "Operating an attraction");

        Staff supervisor = new Staff(501, "Jonas Weber", 38, "Ride Supervisor");
        Ride drop = new Ride("R4", "Sky Drop", 2);
        drop.assignOperator(supervisor);
        for (int number = 1; number <= 5; number++) {
            drop.addVisitorToLine(new Visitor(5000 + number, "Queued Visitor " + number, 20 + number));
        }

        ParkLog.step("A ride serving two cycles of two visitors each");
        ParkLog.line("  before: " + drop);
        drop.runCycle();
        drop.runCycle();
        ParkLog.line("  after:  " + drop);
        drop.showWaitingLine();
        drop.showHistoryByAge();

        ParkLog.step("A ride refuses to run, and says why: no operator");
        Ride unstaffed = new Ride("R5", "Twister", 2);
        unstaffed.addVisitorToLine(new Visitor(5101, "Keira Doyle", 23));
        unstaffed.runCycle();

        ParkLog.step("A ride refuses to run, and says why: nobody is waiting");
        Ride quiet = new Ride("R6", "Ghost Train", 2);
        quiet.assignOperator(supervisor);
        quiet.runCycle();

        ParkLog.step("A ride refuses to run, and says why: it is closed for inspection");
        Ride closedForCheck = new Ride("R7", "Loop Coaster", 2);
        closedForCheck.assignOperator(supervisor);
        closedForCheck.addVisitorToLine(new Visitor(5102, "Luca Bianchi", 29));
        supervisor.startInspection(closedForCheck);
        closedForCheck.runCycle();
        supervisor.completeInspection(closedForCheck, "Passed - track bolts checked");
        ParkLog.line("  once the inspection is finished the ride runs again:");
        closedForCheck.runCycle();

        ParkLog.step("A show still needs an operator, but not an audience");
        Show stunt = new Show("S2", "Stunt Spectacular", 4);
        stunt.runCycle();
        stunt.assignOperator(supervisor);
        ParkLog.line("  now that it is staffed, the show runs to an empty house:");
        stunt.runCycle();
        for (int number = 1; number <= 6; number++) {
            stunt.addVisitorToLine(new Visitor(5200 + number, "Audience Member " + number, 18 + number));
        }
        stunt.runCycle();
        stunt.runCycle();
        ParkLog.line("  after: " + stunt);
        stunt.showHistoryByAge();
    }

    // ==================================================================
    // PART 6 - Managing the park
    // ==================================================================

    /**
     * Registers several attractions of different kinds, looks one up by its id,
     * reports the seats each one has served and the number of distinct visitors
     * across the whole park.
     */
    private static void partSixManageThePark() {
        ParkLog.part(6, "Managing the park");

        ThemePark park = new ThemePark("Sunshine Coast Adventure Park");
        Ride coaster = new Ride("R1", "Thunder Coaster", 2);
        Show show = new Show("S1", "Dolphin Splash", 3);
        Ride wheel = new Ride("R2", "Sunset Ferris Wheel", 1);

        Staff supervisor = new Staff(601, "Mei Tanaka", 36, "Ride Supervisor");
        coaster.assignOperator(supervisor);
        show.assignOperator(supervisor);
        wheel.assignOperator(supervisor);

        // The same three people visit more than one attraction, which is exactly the
        // case where seats served and distinct visitors differ.
        Visitor liam = new Visitor(6001, "Liam Chen", 28);
        Visitor maya = new Visitor(6002, "Maya Singh", 22);
        Visitor noah = new Visitor(6003, "Noah Fischer", 14);
        coaster.addVisitorToLine(liam);
        coaster.addVisitorToLine(maya);
        show.addVisitorToLine(liam);
        show.addVisitorToLine(maya);
        show.addVisitorToLine(noah);
        wheel.addVisitorToLine(noah);

        ParkLog.step("Registering the attractions");
        park.registerAttraction(coaster);
        park.registerAttraction(show);
        park.registerAttraction(wheel);
        park.registerAttraction(new Ride("R1", "Duplicate Id Ride", 2));

        ParkLog.step("Looking an attraction up directly by its identifier");
        Attraction found = park.findAttraction("S1");
        ParkLog.line("  findAttraction(\"S1\") -> " + (found == null ? "not found" : found.getLabel()));
        park.findAttraction("R99");

        ParkLog.step("Serving the visitors");
        coaster.runCycle();
        show.runCycle();
        wheel.runCycle();

        ParkLog.step("Seats served by each attraction");
        for (Attraction attraction : sortedAttractions(park)) {
            ParkLog.line("  " + attraction.getId() + " " + attraction.getName() + " -> "
                    + park.getSeatsServed(attraction.getId()) + " seat(s) served");
        }

        ParkLog.step("Distinct visitors across the park");
        int seatsServed = park.countAllSeatsServed();
        int distinctVisitors = park.countDistinctVisitors();
        ParkLog.line("  seats served in total: " + seatsServed);
        ParkLog.line("  distinct visitors admitted: " + distinctVisitors);
        ParkLog.line("  the two numbers differ because " + (seatsServed - distinctVisitors)
                + " visit(s) were repeats of somebody already counted.");
    }

    // ==================================================================
    // PART 7 - Backing up and restoring the park
    // ==================================================================

    /**
     * Builds a park with two attractions, some visitors waiting and some already
     * served, saves it to a text file, restores it into a fresh park and compares
     * the two. It then checks the two failure cases: a file that does not exist and
     * a file that contains damaged lines.
     */
    private static void partSevenBackUpAndRestoreThePark() {
        ParkLog.part(7, "Backing up and restoring the park");

        ThemePark park = new ThemePark("Backup Demo Park");
        Ride coaster = new Ride("R1", "Thunder Coaster", 2);
        Show show = new Show("S1", "Dolphin Splash", 3);
        Staff supervisor = new Staff(701, "Olga Petrova", 44, "Ride Supervisor");
        coaster.assignOperator(supervisor);
        show.assignOperator(supervisor);

        Visitor ana = new Visitor(7001, "Ana Silva", 26);
        Visitor bilal = new Visitor(7002, "Bilal Khan", 33, "Season Pass");
        Visitor cara = new Visitor(7003, "Cara Doyle", 11);
        Visitor dev = new Visitor(7004, "Dev Patel", 47);

        coaster.addVisitorToLine(ana);
        coaster.addVisitorToLine(bilal);
        coaster.addVisitorToLine(cara);
        coaster.runCycle();
        show.addVisitorToLine(cara);
        show.addVisitorToLine(dev);
        show.runCycle();

        park.registerAttraction(coaster);
        park.registerAttraction(show);

        ParkLog.step("The park before the backup");
        printParkContents(park);

        String fileName = "park-backup.csv";
        ParkLog.step("Saving the park to \"" + fileName + "\"");
        park.saveToFile(fileName);

        ParkLog.step("Restoring the park into a new ThemePark object");
        ThemePark restored = ThemePark.loadFromFile(fileName);

        ParkLog.step("Comparing the original park with the restored one");
        if (restored == null) {
            ParkLog.error("The park could not be restored, so there is nothing to compare.");
        } else {
            printParkContents(restored);
            boolean identical = describeParkContents(park).equals(describeParkContents(restored));
            ParkLog.line("  attractions, operators, waiting lines and histories are identical: "
                    + identical);
        }

        ParkLog.step("Restoring from a file that does not exist");
        ThemePark missing = ThemePark.loadFromFile("no-such-backup.csv");
        ParkLog.line("  loadFromFile returned "
                + (missing == null ? "null, and the program carries on" : "a park"));

        ParkLog.step("Restoring from a file with damaged records");
        String damagedFileName = "damaged-backup.csv";
        writeDamagedBackup(damagedFileName);
        ThemePark partial = ThemePark.loadFromFile(damagedFileName);
        if (partial == null) {
            ParkLog.error("The damaged file could not be read at all.");
        } else {
            ParkLog.line("  the good records were restored, the damaged ones were skipped:");
            printParkContents(partial);
        }
    }

    // ==================================================================
    // PART 8 - Running the park concurrently
    // ==================================================================

    /**
     * Runs a ride and a show at the same time on a pool of worker threads, waits for
     * both to finish and then reports the park-wide total of visitors served.
     */
    private static void partEightRunTheParkConcurrently() {
        ParkLog.part(8, "Running the park concurrently");

        ThemePark park = new ThemePark("Concurrent Demo Park");
        Staff supervisor = new Staff(801, "Rosa Alvarez", 39, "Ride Supervisor");
        Ride coaster = new Ride("R1", "Thunder Coaster", 2);
        Show show = new Show("S1", "Laser Show", 3);
        coaster.assignOperator(supervisor);
        show.assignOperator(supervisor);

        for (int number = 1; number <= 8; number++) {
            coaster.addVisitorToLine(new Visitor(8000 + number, "Coaster Visitor " + number, 18 + number));
        }
        for (int number = 1; number <= 9; number++) {
            show.addVisitorToLine(new Visitor(8100 + number, "Show Visitor " + number, 20 + number));
        }
        park.registerAttraction(coaster);
        park.registerAttraction(show);
        park.resetConcurrentTotal();

        ParkLog.step("Two attractions run at the same time on a pool of two worker threads");
        ExecutorService pool = Executors.newFixedThreadPool(2);
        try {
            pool.execute(new AttractionTask(park, coaster, 3));
            pool.execute(new AttractionTask(park, show, 3));
        } finally {
            pool.shutdown();
        }

        try {
            boolean finished = pool.awaitTermination(20, TimeUnit.SECONDS);
            ParkLog.line("  all workers finished: " + finished);
        } catch (InterruptedException exception) {
            Thread.currentThread().interrupt();
            ParkLog.error("The main thread was interrupted while waiting for the workers.");
        }

        ParkLog.step("The park-wide total");
        ParkLog.line("  total kept by the atomic counter: " + park.getServedConcurrently());
        ParkLog.line("  total recounted from the visit histories: " + park.countAllSeatsServed());
        ParkLog.line("  the two totals agree: "
                + (park.getServedConcurrently() == park.countAllSeatsServed()));

        ParkLog.step("What each attraction did while the other was running");
        for (Attraction attraction : sortedAttractions(park)) {
            ParkLog.line("  " + attraction);
        }
    }

    // ==================================================================
    // Shared helpers used by the demonstrations
    // ==================================================================

    /**
     * Prints a list of visitors, one per line.
     *
     * @param visitors the visitors to print
     */
    private static void printVisitors(List<Visitor> visitors) {
        for (Visitor visitor : visitors) {
            ParkLog.line("    " + visitor);
        }
    }

    /**
     * Returns the attractions of a park ordered by identifier, so that the printed
     * output is the same every time even though the park itself is unordered.
     *
     * @param park the park to read
     * @return the attractions, sorted by id
     */
    private static List<Attraction> sortedAttractions(ThemePark park) {
        List<Attraction> sorted = new ArrayList<>(park.getAttractions());
        Collections.sort(sorted, new Comparator<Attraction>() {
            @Override
            public int compare(Attraction first, Attraction second) {
                return first.getId().compareTo(second.getId());
            }
        });
        return sorted;
    }

    /**
     * Describes the whole contents of a park in a fixed layout, so that two parks
     * can be compared by comparing their descriptions.
     *
     * @param park the park to describe
     * @return a multi line description of every attraction, operator, waiting
     *         visitor and served visitor
     */
    private static String describeParkContents(ThemePark park) {
        StringBuilder text = new StringBuilder();
        text.append(park.getName())
                .append(" | attractions=").append(park.getAttractionCount())
                .append(" | seatsServed=").append(park.countAllSeatsServed())
                .append(" | distinctVisitors=").append(park.countDistinctVisitors())
                .append(System.lineSeparator());
        for (Attraction attraction : sortedAttractions(park)) {
            text.append("  ").append(attraction.getLabel())
                    .append(" | operator=").append(operatorText(attraction))
                    .append(" | capacity=").append(attraction.getCapacityPerCycle())
                    .append(" | cycles=").append(attraction.getCyclesRun())
                    .append(System.lineSeparator());
            text.append("    waiting: ").append(visitorText(attraction.getWaitingLine()))
                    .append(System.lineSeparator());
            text.append("    history: ").append(visitorText(attraction.getVisitHistory()))
                    .append(System.lineSeparator());
        }
        return text.toString();
    }

    /**
     * Prints the description produced by {@link #describeParkContents(ThemePark)}.
     *
     * @param park the park to print
     */
    private static void printParkContents(ThemePark park) {
        String description = describeParkContents(park);
        String[] lines = description.split("\\R");
        for (String line : lines) {
            ParkLog.line(line);
        }
    }

    /**
     * Returns a readable description of the operator of an attraction.
     *
     * @param attraction the attraction to inspect
     * @return the operator's name and id, or "none"
     */
    private static String operatorText(Attraction attraction) {
        Staff operator = attraction.getOperator();
        if (operator == null) {
            return "none";
        }
        return operator.getName() + " (id " + operator.getId() + ")";
    }

    /**
     * Returns a readable description of a collection of visitors.
     *
     * @param visitors the visitors to describe
     * @return the visitors as "name (id)" pairs separated by commas, or "(empty)"
     */
    private static String visitorText(List<Visitor> visitors) {
        if (visitors.isEmpty()) {
            return "(empty)";
        }
        StringBuilder text = new StringBuilder();
        for (Visitor visitor : visitors) {
            if (text.length() > 0) {
                text.append(", ");
            }
            text.append(visitor.getName()).append(" (id ").append(visitor.getId()).append(")");
        }
        return text.toString();
    }

    /**
     * Writes a backup file that deliberately contains damaged records, used to show
     * that one bad line does not cost the rest of the park's data.
     *
     * @param fileName the file to write
     */
    private static void writeDamagedBackup(String fileName) {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(fileName))) {
            writer.write("# a hand edited backup with damaged and unknown records");
            writer.newLine();
            writer.write("PARK,Damaged Park");
            writer.newLine();
            writer.write("V,7101,Noah Price,30,Day Pass");
            writer.newLine();
            writer.write("V,7102,A Visitor Record With Too Few Values");
            writer.newLine();
            writer.write("A,Ride,R9,Broken Capacity Ride,not-a-number,0,-1,-,0,-");
            writer.newLine();
            writer.write("A,Ride,R10,Survivor Ride,2,1,7201,Surviving Operator,50,Ride Supervisor");
            writer.newLine();
            writer.write("A,Show,S9,Survivor Show,2,0,-1,-,0,-");
            writer.newLine();
            writer.write("X,this,record,type,is,unknown");
            writer.newLine();
            writer.write("Q,R10,7101");
            writer.newLine();
            writer.write("H,R10,7101");
            writer.newLine();
            ParkLog.line("  Wrote \"" + fileName + "\" containing good, damaged and unknown records.");
        } catch (IOException exception) {
            ParkLog.error("Could not write \"" + fileName + "\": " + exception.getMessage());
        }
    }
}