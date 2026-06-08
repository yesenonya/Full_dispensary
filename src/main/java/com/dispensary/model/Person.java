package com.dispensary.model;

/**
 * Abstract base for any person tracked by the system.
 *
 * <p>Demonstrates two OOP pillars used throughout the project:
 * <ul>
 *     <li><b>Abstraction</b> &mdash; {@link #describe()} is abstract; each
 *         subtype decides how it presents itself.</li>
 *     <li><b>Encapsulation</b> &mdash; fields are private and exposed only
 *         through getters/setters.</li>
 * </ul>
 * {@link Patient} and {@link Doctor} extend this class (inheritance), and
 * callers can treat them uniformly via {@link #describe()} (polymorphism).
 */
public abstract class Person {

    private int id;
    private String name;
    private String phone;

    protected Person() {
    }

    protected Person(int id, String name, String phone) {
        this.id = id;
        this.name = name;
        this.phone = phone;
    }

    /** Short, human-readable, type-specific summary. */
    public abstract String describe();

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }
}
