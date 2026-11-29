package com.primalinstinct.core;

import java.util.UUID;

public record EncounterSignal(Kind kind, ThreatGroup group, UUID focusId) {
    public enum Kind {
        OPENING,
        ESCALATION,
        URGENT,
        RARE_REACTION
    }
}