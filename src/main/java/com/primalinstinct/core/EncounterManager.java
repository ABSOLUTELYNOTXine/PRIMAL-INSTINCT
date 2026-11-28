package com.primalinstinct.core;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
public final class EncounterManager{
    private static final int ORDINARY_COOLDOWN=1800,URGENT_COOLDOWN=100,URGENT_REARM_SCANS=4,URGENCY_MEMORY_TICKS=200;
    private final Set<UUID> recognized=new HashSet<>();
    private final Map<UUID,ThreatScale> previousScales=new HashMap<>();
    private final Map<UUID,UrgencyMemory> urgency=new HashMap<>();
    private boolean openingIssued,massiveEscalationIssued,rareReactionIssued;
    private int lastOrdinaryTick=-ORDINARY_COOLDOWN,lastUrgentTick=-URGENT_COOLDOWN;
    public EncounterSignal update(List<ThreatCandidate> candidates,List<ThreatGroup> groups,ThreatMovementTracker movement,int tick){
        if(candidates.isEmpty()){endEncounter();return null;}
        Set<UUID> current=new HashSet<>();
        Map<UUID,ThreatScale> scales=new HashMap<>();
        for(ThreatCandidate c:candidates){current.add(c.id());scales.put(c.id(),c.scale());}
        recognized.retainAll(current);
        urgency.entrySet().removeIf(e->tick-e.getValue().lastSeenTick>URGENCY_MEMORY_TICKS);
        ThreatCandidate rare=candidates.stream().filter(c->!recognized.contains(c.id()))
                .filter(c->c.specialReaction()||c.scale()==ThreatScale.ABSURD).filter(c->!rareReactionIssued).findFirst().orElse(null);
        if(rare!=null){
            rareReactionIssued=true;openingIssued=true;massiveEscalationIssued=true;lastOrdinaryTick=tick;
            markActive(candidates,movement,tick);previousScales.clear();previousScales.putAll(scales);
            return new EncounterSignal(EncounterSignal.Kind.RARE_REACTION,groupContaining(groups,rare.id()));
        }
        ThreatCandidate urgentCandidate=freshUrgency(candidates,movement,tick);
        if(urgentCandidate!=null){
            markActive(candidates,movement,tick);openingIssued=true;lastOrdinaryTick=tick;
            if(tick-lastUrgentTick>=URGENT_COOLDOWN){
                lastUrgentTick=tick;previousScales.clear();previousScales.putAll(scales);
                return new EncounterSignal(EncounterSignal.Kind.URGENT,groupContaining(groups,urgentCandidate.id()));
            }
        }
        boolean unknown=candidates.stream().anyMatch(c->!recognized.contains(c.id()));
        if(!unknown){openingIssued=false;massiveEscalationIssued=false;previousScales.clear();previousScales.putAll(scales);return null;}
        if(!openingIssued){
            openingIssued=true;previousScales.clear();previousScales.putAll(scales);
            if(tick-lastOrdinaryTick>=ORDINARY_COOLDOWN){lastOrdinaryTick=tick;return new EncounterSignal(EncounterSignal.Kind.OPENING,primary(groups));}
            return null;
        }
        boolean scaleEscalation=candidates.stream().filter(c->!recognized.contains(c.id())).anyMatch(c->{
            ThreatScale old=previousScales.get(c.id());
            return c.scale().isMassiveOrLarger()&&(old==null||c.scale().rank()>old.rank());
        });
        if(scaleEscalation&&!massiveEscalationIssued){
            massiveEscalationIssued=true;previousScales.clear();previousScales.putAll(scales);
            ThreatGroup selected=groups.stream().filter(g->g.members().stream().anyMatch(m->m.scale().isMassiveOrLarger()))
                    .max((a,b)->Integer.compare(a.largestMember().scale().rank(),b.largestMember().scale().rank()))
                    .orElse(primary(groups));
            return new EncounterSignal(EncounterSignal.Kind.ESCALATION,selected);
        }
        previousScales.clear();previousScales.putAll(scales);return null;
    }
    private ThreatCandidate freshUrgency(List<ThreatCandidate> cs,ThreatMovementTracker movement,int tick){
        ThreatCandidate first=null;
        for(ThreatCandidate c:cs){
            boolean active=c.targetingPlayer()||movement.isApproaching(c.id());
            UrgencyMemory m=urgency.computeIfAbsent(c.id(),id->new UrgencyMemory());m.lastSeenTick=tick;
            if(active){m.inactiveScans=0;if(!m.issued&&first==null)first=c;}
            else{m.inactiveScans++;if(m.inactiveScans>=URGENT_REARM_SCANS)m.issued=false;}
        }
        return first;
    }
    private void markActive(List<ThreatCandidate> cs,ThreatMovementTracker movement,int tick){
        for(ThreatCandidate c:cs)if(c.targetingPlayer()||movement.isApproaching(c.id())){
            UrgencyMemory m=urgency.computeIfAbsent(c.id(),id->new UrgencyMemory());
            m.issued=true;m.inactiveScans=0;m.lastSeenTick=tick;
        }
    }
    private static ThreatGroup groupContaining(List<ThreatGroup> gs,UUID id){
        return gs.stream().filter(g->g.members().stream().anyMatch(m->m.id().equals(id))).findFirst().orElseGet(()->primary(gs));
    }
    public void markRecognized(UUID id){recognized.add(id);}
    public boolean isRecognized(UUID id){return recognized.contains(id);}
    public void reconcileRecognition(List<ThreatCandidate> cs){
        if(!cs.isEmpty()&&cs.stream().allMatch(c->recognized.contains(c.id()))){openingIssued=false;massiveEscalationIssued=false;}
    }
    public boolean hasUnrecognizedThreats(List<ThreatCandidate> cs){return cs.stream().anyMatch(c->!recognized.contains(c.id()));}
    public void reset(){endEncounter();lastOrdinaryTick=-ORDINARY_COOLDOWN;lastUrgentTick=-URGENT_COOLDOWN;}
    private void endEncounter(){recognized.clear();previousScales.clear();urgency.clear();openingIssued=false;massiveEscalationIssued=false;rareReactionIssued=false;}
    private static ThreatGroup primary(List<ThreatGroup> gs){
        return gs.stream().max((a,b)->{
            ThreatScale x=a.largestMember().scale(),y=b.largestMember().scale();
            if(x.isMassiveOrLarger()!=y.isMassiveOrLarger())return x.isMassiveOrLarger()?1:-1;
            if(x.isMassiveOrLarger()&&x.rank()!=y.rank())return Integer.compare(x.rank(),y.rank());
            if(a.isSwarm()!=b.isSwarm())return a.isSwarm()?1:-1;
            return Double.compare(b.nearestMember().distance(),a.nearestMember().distance());
        }).orElseThrow();
    }
    private static final class UrgencyMemory{private boolean issued;private int inactiveScans,lastSeenTick;}
}
