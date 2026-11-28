package com.primalinstinct.core;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
public final class ThreatMovementTracker {
    private static final int SAMPLE_COUNT=5,REQUIRED_TOWARD_SAMPLES=3;
    private static final double MIN_TRANSLATION=0.025D,MIN_TOWARD=0.018D,MIN_ALIGNMENT=0.58D,RUSHING_SPEED=0.20D;
    private final Map<UUID,State> states=new HashMap<>();
    public void tick(Player player,List<ThreatCandidate> candidates){
        Set<UUID> current=new HashSet<>();
        Vec3 playerPos=player.position();
        for(ThreatCandidate candidate:candidates){
            current.add(candidate.id());
            AABB bounds=candidate.entity().getBoundingBox();
            State s=states.get(candidate.id());
            if(s==null){states.put(candidate.id(),new State(bounds,playerPos));continue;}
            Vec3 oldCenter=s.previousBounds.getCenter();
            Vec3 delta=bounds.getCenter().subtract(oldCenter);
            Vec3 toPlayer=s.previousPlayerPosition.subtract(oldCenter);
            double movement=delta.horizontalDistance(),distance=toPlayer.horizontalDistance(),towardSpeed=0;
            boolean toward=false;
            if(movement>=MIN_TRANSLATION&&distance>0.001D){
                towardSpeed=(delta.x*toPlayer.x+delta.z*toPlayer.z)/distance;
                toward=towardSpeed>=MIN_TOWARD&&towardSpeed/movement>=MIN_ALIGNMENT;
            }
            s.record(toward,Math.max(0,towardSpeed));
            s.previousBounds=bounds;
            s.previousPlayerPosition=playerPos;
        }
        states.keySet().retainAll(current);
    }
    public boolean isApproaching(UUID id){State s=states.get(id);return s!=null&&s.approaching();}
    public boolean isRushing(UUID id){State s=states.get(id);return s!=null&&s.approaching()&&s.maxTowardSpeed()>=RUSHING_SPEED;}
    public void clear(){states.clear();}
    private static final class State{
        private AABB previousBounds;private Vec3 previousPlayerPosition;
        private final boolean[] toward=new boolean[SAMPLE_COUNT];private final double[] speeds=new double[SAMPLE_COUNT];private int cursor;
        private State(AABB b,Vec3 p){previousBounds=b;previousPlayerPosition=p;}
        private void record(boolean t,double s){toward[cursor]=t;speeds[cursor]=s;cursor=(cursor+1)%SAMPLE_COUNT;}
        private boolean approaching(){int n=0;for(boolean v:toward)if(v)n++;return n>=REQUIRED_TOWARD_SAMPLES;}
        private double maxTowardSpeed(){double m=0;for(int i=0;i<toward.length;i++)if(toward[i])m=Math.max(m,speeds[i]);return m;}
    }
}
