package com.primalinstinct.core;

public enum ThreatScale {
    ORDINARY("normal", 0),
    LARGE("large", 1),
    MASSIVE("massive", 2),
    COLOSSAL("colossal", 3),
    TITANIC("titanic", 4);

    private final String tag;
    private final int rank;

    ThreatScale(String tag, int rank) {
        this.tag = tag;
        this.rank = rank;
    }

    public String tag() {
        return tag;
    }

    public int rank() {
        return rank;
    }

    public boolean isMassiveOrLarger() {
        return rank >= MASSIVE.rank;
    }

    public static ThreatScale fromFootprint(double width, double depth) {
        double footprint = Math.max(width, depth);
        if (footprint >= 12.0D) return TITANIC;
        if (footprint >= 8.0D) return COLOSSAL;
        if (footprint >= 4.0D) return MASSIVE;
        if (footprint >= 2.5D) return LARGE;
        return ORDINARY;
    }

    public double pressureWeight() {
        return switch (this) {
            case ORDINARY -> 0.12D;
            case LARGE -> 0.28D;
            case MASSIVE -> 0.52D;
            case COLOSSAL -> 0.76D;
            case TITANIC -> 1.0D;
        };
    }
}
