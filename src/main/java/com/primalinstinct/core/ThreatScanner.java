package com.primalinstinct.core;
import com.primalinstinct.config.InstinctConfig;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.AABB;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
public final class ThreatScanner {
    private ThreatScanner(){}
    public static List<ThreatCandidate> scan(Level level,Player player){
        double radius=effectiveRadius(player);
        AABB area=player.getBoundingBox().inflate(radius);
        List<LivingEntity> nearby=level.getEntitiesOfClass(LivingEntity.class,area,e->e!=player&&e.isAlive()&&!e.isRemoved());
        List<ThreatCandidate> threats=new ArrayList<>();
        for(LivingEntity entity:nearby){
            if(!isSurfaceEntity(level,entity))continue;
            ThreatCandidate c=ThreatClassifier.classify(entity,player);
            if(c==null||c.distance()>radius)continue;
            threats.add(c);
        }
        threats.sort(Comparator.comparingDouble(ThreatCandidate::distance));
        return List.copyOf(threats);
    }
    public static List<ThreatCandidate> refresh(Level level,Player player,List<ThreatCandidate> tracked){
        double radius=effectiveRadius(player);
        List<ThreatCandidate> refreshed=new ArrayList<>();
        for(ThreatCandidate previous:tracked){
            LivingEntity entity=previous.entity();
            if(!isSurfaceEntity(level,entity))continue;
            ThreatCandidate current=ThreatClassifier.classify(entity,player);
            if(current!=null&&current.distance()<=radius)refreshed.add(current);
        }
        refreshed.sort(Comparator.comparingDouble(ThreatCandidate::distance));
        return List.copyOf(refreshed);
    }
    public static double effectiveRadius(Player p){
        double radius=InstinctConfig.BASE_RADIUS.get();
        if(p.isCrouching())radius+=InstinctConfig.SNEAK_RADIUS_BONUS.get();
        if(p.isSprinting())radius-=InstinctConfig.SPRINT_RADIUS_PENALTY.get();
        return Math.max(8.0D,radius);
    }
    private static boolean isSurfaceEntity(Level level,LivingEntity entity){
        String id=BuiltInRegistries.ENTITY_TYPE.getKey(entity.getType()).toString();
        if(InstinctConfig.UNDERGROUND_THREAT_ENTITY_TYPES.get().contains(id)
                ||InstinctConfig.RARE_REACTION_ENTITY_TYPES.get().contains(id))return true;
        BlockPos pos=entity.blockPosition();
        int surface=level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,pos.getX(),pos.getZ());
        return entity.getBoundingBox().maxY>=surface-2;
    }
}
