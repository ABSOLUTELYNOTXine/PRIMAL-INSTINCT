package com.primalinstinct.core;
import com.primalinstinct.config.InstinctConfig;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
public final class ThreatClassifier {
    private ThreatClassifier(){}
    public static ThreatCandidate classify(LivingEntity entity,Player player){
        if(entity==player||!entity.isAlive()||entity.isRemoved())return null;
        String id=BuiltInRegistries.ENTITY_TYPE.getKey(entity.getType()).toString();
        if(InstinctConfig.IGNORED_ENTITY_TYPES.get().contains(id))return null;
        if(entity instanceof TamableAnimal tame&&tame.isTame())return null;
        if(entity.isAlliedTo(player))return null;
        boolean targeting=entity instanceof Mob mob&&mob.getTarget()==player;
        boolean aggressive=entity instanceof Mob mob&&mob.isAggressive();
        boolean rare=InstinctConfig.RARE_REACTION_ENTITY_TYPES.get().contains(id);
        boolean explicit=InstinctConfig.ADDITIONAL_THREAT_ENTITY_TYPES.get().contains(id)
                ||InstinctConfig.UNDERGROUND_THREAT_ENTITY_TYPES.get().contains(id)||rare;
        if(!(entity instanceof Enemy)&&!targeting&&!aggressive&&!explicit)return null;
        AABB box=entity.getBoundingBox();
        double width=Math.max(0,box.getXsize()),depth=Math.max(0,box.getZsize()),height=Math.max(0,box.getYsize());
        ThreatScale scale=ThreatScale.fromBounds(width,depth,height);
        rare|=scale==ThreatScale.ABSURD;
        return new ThreatCandidate(entity,entity.getUUID(),distanceToBounds(player.position(),box),width,depth,height,scale,targeting,rare);
    }
    private static double distanceToBounds(Vec3 p,AABB b){
        double x=clamp(p.x,b.minX,b.maxX),y=clamp(p.y,b.minY,b.maxY),z=clamp(p.z,b.minZ,b.maxZ);
        return p.distanceTo(new Vec3(x,y,z));
    }
    private static double clamp(double v,double min,double max){return Math.max(min,Math.min(max,v));}
}
