package app.entity;

public enum Category {
    HAIR("Hair", "Hair stylist"),
    BROWS("Brows", "Brow artist"),
    NAILS("Nails", "Nail artist"),
    PEDICURE("Pedicure", "Pedicure specialist"),
    MAKEUP("Makeup", "Makeup artist");

    private final String label;
    private final String title;

    Category(String label, String title) {
        this.label = label;
        this.title = title;
    }

    public String getLabel() {
        return label;
    }

    public String getTitle() {
        return title;
    }
}
