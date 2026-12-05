/**
 * Superclass shared by every person the park keeps track of: staff members and
 * visitors.
 *
 * <p>Both kinds of person must be identifiable by a numeric id and must have a
 * name and an age, so that state is declared once here and inherited by
 * {@link Staff} and {@link Visitor}. The state is {@code private}: the only way
 * to read it is through the getters, and the only way to create a person is
 * through a constructor that validates its arguments. That means an object of
 * this family can never exist in an invalid state (Module 3 - encapsulation).</p>
 *
 * <p>The class is {@code abstract} because there is no such thing as a "person
 * in the park" that is neither a staff member nor a visitor; only the two
 * concrete subclasses can be instantiated.</p>
 *
 * @author z25259683
 * @version 1.0
 */
public abstract class Person {

    /** Smallest age the park accepts for a person. */
    private static final int MIN_AGE = 0;

    /** Largest age the park accepts for a person. */
    private static final int MAX_AGE = 120;

    /** Unique numeric identifier of this person (digits only). */
    private final int id;

    /** Full name of this person. */
    private final String name;

    /** Age of this person in years. */
    private final int age;

    /**
     * Creates a person after checking that every value is sensible.
     *
     * @param id   numeric identifier, must be greater than zero
     * @param name full name, must not be blank
     * @param age  age in years, must be between {@value #MIN_AGE} and {@value #MAX_AGE}
     * @throws IllegalArgumentException if any argument is outside its allowed range
     */
    protected Person(int id, String name, int age) {
        if (id <= 0) {
            throw new IllegalArgumentException("id must be a positive number, was " + id);
        }
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("name must not be blank");
        }
        if (age < MIN_AGE || age > MAX_AGE) {
            throw new IllegalArgumentException("age must be between " + MIN_AGE
                    + " and " + MAX_AGE + ", was " + age);
        }
        this.id = id;
        this.name = name.trim();
        this.age = age;
    }

    /**
     * Returns the numeric identifier of this person.
     *
     * @return the id, always greater than zero
     */
    public int getId() {
        return id;
    }

    /**
     * Returns the name of this person.
     *
     * @return the name, never blank
     */
    public String getName() {
        return name;
    }

    /**
     * Returns the age of this person.
     *
     * @return the age in years
     */
    public int getAge() {
        return age;
    }

    /**
     * Returns the details of this person in a readable form. Subclasses extend
     * this text with the information that is specific to them, so printing any
     * person - for example with {@code System.out.println(person)} - shows all
     * of its details.
     *
     * @return a one line description of this person
     */
    @Override
    public String toString() {
        return "id=" + id + ", name=" + name + ", age=" + age;
    }
}