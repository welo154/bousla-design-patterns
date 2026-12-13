package bousla.model;

/** A person who can register for an event (student, parent or staff). */
public class Participant {

    private String id;
    private String name;
    private String type;   // "STUDENT", "PARENT" or "STAFF"
    private int grade;     // school grade, 0 if not a student

    public Participant(String id, String name, String type, int grade) {
        this.id = id;
        this.name = name;
        this.type = type;
        this.grade = grade;
    }

    public String getId() { return id; }
    public String getName() { return name; }
    public String getType() { return type; }
    public int getGrade() { return grade; }

    @Override
    public String toString() {
        if (type.equals("STUDENT")) {
            return name + " (" + id + ", Student, Grade " + grade + ")";
        }
        return name + " (" + id + ", " + type + ")";
    }
}
