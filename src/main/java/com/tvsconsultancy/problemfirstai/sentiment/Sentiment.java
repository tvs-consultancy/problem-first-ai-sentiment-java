package com.tvsconsultancy.problemfirstai.sentiment;

public enum Sentiment {
    HAPPY("happy"),
    SAD("sad");

    private final String label;

    Sentiment(String label) {
        this.label = label;
    }

    public String label() {
        return label;
    }

    public static Sentiment fromLabel(String value) {
        String normalised = value == null ? "" : value.strip().toLowerCase();
        for (Sentiment s : values()) {
            if (s.label.equals(normalised)) {
                return s;
            }
        }
        throw new IllegalArgumentException("Unknown sentiment: '" + value + "'");
    }
}
