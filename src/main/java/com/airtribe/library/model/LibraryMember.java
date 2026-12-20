package com.airtribe.library.model;

/** Common abstraction for people registered with the library. */
public abstract class LibraryMember {
    private final String id;
    private String name;

    protected LibraryMember(String id, String name) {
        this.id = requireText(id, "Member ID");
        this.name = requireText(name, "Member name");
    }

    public final String getId() { return id; }
    public final String getName() { return name; }

    protected final void updateName(String name) {
        this.name = requireText(name, "Member name");
    }

    public abstract String getMemberType();

    protected static String requireText(String value, String field) {
        if (value == null || value.isBlank()) throw new IllegalArgumentException(field + " cannot be blank.");
        return value.trim();
    }
}
