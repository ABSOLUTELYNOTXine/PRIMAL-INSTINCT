package com.primalinstinct.core;

public record EncounterSignal(Kind kind, ThreatGroup group) {
    public enum Kind {
        OPENING,
        ESCALATION
    }
}
