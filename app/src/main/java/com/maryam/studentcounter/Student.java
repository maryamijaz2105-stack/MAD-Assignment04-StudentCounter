package com.maryam.studentcounter;

/**
 * Simple model class holding one student record read from Firestore.
 */
public class Student {
    private final String documentId; // e.g. "Student-01"
    private final String name;
    private final String section;
    private final long number;       // numeric part of the ID, used for sorting

    public Student(String documentId, String name, String section, long number) {
        this.documentId = documentId;
        this.name = name;
        this.section = section;
        this.number = number;
    }

    public String getDocumentId() { return documentId; }
    public String getName() { return name; }
    public String getSection() { return section; }
    public long getNumber() { return number; }
}
