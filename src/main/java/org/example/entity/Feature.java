package org.example.entity;

public enum Feature {
    TRAILERS("Trailers"),
    COMMENTARIES("Commentaries"),
    DELETED_SCENES("Deleted Scenes"),
    BEHIND_THE_SCENES("Behind the Scenes");

    private final String value;

    Feature(String value) {
        this.value = value;
    }

    public String getValue() {
        return value;
    }

    public static Feature fromValue(String value) {
        if (value == null || value.isEmpty()) {
            return null;
        }
        for (Feature feature : Feature.values()) {
            if (feature.getValue().equalsIgnoreCase(value)) {
                return feature;
            }
        }
        return null;
    }
}
