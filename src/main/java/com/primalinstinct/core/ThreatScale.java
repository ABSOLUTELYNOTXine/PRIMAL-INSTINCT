package com.primalinstinct.core;

public enum ThreatScale {
    ORDINARY("normal", 0),
    LARGE("large", 1),
    MASSIVE("massive", 2),
    COLOSSAL("colossal", 3),
    TITANIC("titanic", 4),
    ABSURD("absurd", 5);

    private final String tag;
    private final int rank;

    ThreatScale(String tag, int rank) {
        this.tag = tag;
        this.rank = rank;
    }

    public String tag() { return tag; }
    public int rank() { return rank; }
    public boolean isMassiveOrLarger() { return rank >= MASSIVE.rank; }

    public static double effectiveDimension(double width, double depth, double height) {
        double safeWidth = Math.max(0.01D, width);
        double safeDepth = Math.max(0.01D, depth);
        double horizontalFootprint = Math.sqrt(safeWidth * safeDepth);
        double verticalContribution = Math.min(height * 0.65D, horizontalFootprint * 2.5D);
        return Math.max(horizontalFootprint, verticalContribution);
    }

    public static ThreatScale fromBounds(double width, double depth, double height) {
        double size = effectiveDimension(width, depth, height);
        if (size > 20.0D) return ABSURD;
        if (size >= 11.0D) return TITANIC;
        if (size >= 6.0D) return COLOSSAL;
        if (size >= 3.0D) return MASSIVE;
        if (size >= 1.5D) return LARGE;
        return ORDINARY;
    }

    public double pressureWeight() {
        return switch (this) {
            case ORDINARY -> 0.12D;
            case LARGE -> 0.28D;
            case MASSIVE -> 0.52D;
            case COLOSSAL -> 0.76D;
            case TITANIC, ABSURD -> 1.0D;
        };
    }
}
