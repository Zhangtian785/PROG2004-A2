/**
 * Small helper that keeps the console output of the simulation readable.
 *
 * <p>The program has no screen or menus, so the console is the only window into
 * what the system is doing. Standardising the layout here means every part of the
 * demonstration prints its section banner and its messages in the same style,
 * which makes the output easy to follow.</p>
 *
 * <p>The class cannot be instantiated: it is only a holder for static methods.</p>
 *
 * @author z25259683
 * @version 1.0
 */
public final class ParkLog {

    /** Length of the divider lines used around section banners. */
    private static final String DIVIDER = "================================================================";

    /**
     * Private constructor: this class only provides static helpers.
     */
    private ParkLog() {
        // no instances
    }

    /**
     * Prints the banner that marks the start of one of the eight parts.
     *
     * @param part  the part number
     * @param title a short title of the part
     */
    public static void part(int part, String title) {
        System.out.println();
        System.out.println(DIVIDER);
        System.out.println("PART " + part + " - " + title);
        System.out.println(DIVIDER);
    }

    /**
     * Prints a sub heading inside a part.
     *
     * @param text the sub heading text
     */
    public static void step(String text) {
        System.out.println();
        System.out.println("-- " + text);
    }

    /**
     * Prints one line of normal output.
     *
     * @param text the text to print
     */
    public static void line(String text) {
        System.out.println(text);
    }

    /**
     * Prints one line of output marked as a problem or a failure.
     *
     * @param text the text to print
     */
    public static void error(String text) {
        System.out.println("[ERROR] " + text);
    }
}