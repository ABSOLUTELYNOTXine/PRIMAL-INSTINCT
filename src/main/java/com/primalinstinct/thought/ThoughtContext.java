package com.primalinstinct.thought;
import com.primalinstinct.core.ThreatCandidate;
import com.primalinstinct.core.ThreatGroup;
import com.primalinstinct.core.ThreatMovementTracker;
import com.primalinstinct.core.ThreatScale;
import com.primalinstinct.core.VisualClarity;
import net.minecraft.core.BlockPos;
import net.minecraft.tags.BiomeTags;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.common.Tags;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
public final class ThoughtContext{
    private ThoughtContext(){}
    public static Set<String> build(Level level,Player player,ThreatGroup group,ThreatMovementTracker movement,java.util.UUID focusId){
        Set<String> tags=new HashSet<>();
        ThreatCandidate nearest=group.members().stream().filter(candidate->candidate.id().equals(focusId))
                .findFirst().orElseGet(group::nearestMember);
        ThreatCandidate largest=group.largestMember();
        BlockPos p=player.blockPosition();
        if(group.size()==1){tags.add("single");tags.add("isolated");}
        else if(group.size()==2)tags.add("pair");else tags.add("swarm");
        if(group.size()>=5)tags.add("crowded");
        if(group.isSwarm()&&isSurrounded(player,group.members()))tags.add("surrounded");
        ThreatScale scale=largest.scale();
        if(largest.height()>=3.0D
                && largest.height()>Math.max(largest.horizontalWidth(),largest.horizontalDepth())*1.5D)
            tags.add("tall");
        if(scale.isMassiveOrLarger())tags.add("massive");
        if(scale==ThreatScale.LARGE)tags.add("large");
        if(scale==ThreatScale.COLOSSAL)tags.add("colossal");
        if(scale==ThreatScale.TITANIC)tags.add("titanic");
        if(scale==ThreatScale.ABSURD){tags.add("titanic");tags.add("absurd_scale");}
        if(group.members().stream().anyMatch(ThreatCandidate::specialReaction))tags.add("rare_boss");
        double d=nearest.distance();
        if(d>=30)tags.add("far");else if(d>=15)tags.add("medium");else if(d>=8)tags.add("close");else{tags.add("critical");tags.add("close");}
        if(nearest.targetingPlayer())tags.add("hunting");
        if(movement.isApproaching(nearest.id())){
            tags.add("approaching");
            if(movement.isRushing(nearest.id()))tags.add("rushing");
            else if(nearest.targetingPlayer())tags.add("stalking");
        }
        AABB threat=nearest.entity().getBoundingBox(),playerBox=player.getBoundingBox();
        if(threat.minY>playerBox.maxY+2)tags.add("above");else if(threat.maxY<playerBox.minY-2)tags.add("below");
        Vec3 toward=threat.getCenter().subtract(player.position());
        Vec3 horizontal=new Vec3(toward.x,0,toward.z),look=new Vec3(player.getLookAngle().x,0,player.getLookAngle().z);
        double facing=1;
        if(horizontal.lengthSqr()>1e-6&&look.lengthSqr()>1e-6)facing=look.normalize().dot(horizontal.normalize());
        if(facing<-.15)tags.add("behind");
        VisualClarity.Result visual=VisualClarity.evaluate(player,nearest);
        double view=visual.viewDot();
        if(view>=.93)tags.add("in_view");else if(view>=.72)tags.add("peripheral");else tags.add("outside_view");
        if(level.isNight())tags.add("night");else tags.add("day");
        if(level.isRainingAt(p))tags.add("rain");
        if(level.isThundering()){tags.add("storm");tags.add("thunder");}
        var biome=level.getBiome(p);
        if(biome.is(BiomeTags.IS_FOREST))tags.add("forest");
        if(biome.is(Tags.Biomes.IS_SNOWY))tags.add("snowy");
        if(biome.is(Tags.Biomes.IS_SWAMP))tags.add("swamp");
        if(biome.is(Tags.Biomes.IS_DESERT))tags.add("desert");
        if(isOpenArea(level,player))tags.add("open");
        int light=visual.blockLight();
        boolean blind=player.hasEffect(net.minecraft.world.effect.MobEffects.BLINDNESS);
        if(player.hasEffect(net.minecraft.world.effect.MobEffects.NIGHT_VISION))light=15;
        if(blind){tags.add("blind");tags.add("uncertain");}
        else if(!visual.lineOfSight()){tags.add("occluded");tags.add("uncertain");}
        else if(light<=1){tags.add("dark");tags.add("uncertain");if(view>=.72)tags.add("silhouette");}
        else if(light<=5){tags.add("dim");tags.add("uncertain");if(view>=.72)tags.add("silhouette");}
        else if(view>=.72)tags.add("clear_view");
        if(player.getHealth()<=player.getMaxHealth()*.35F)tags.add("vulnerable");
        if(player.isSprinting())tags.add("sprinting");
        if(player.isCrouching())tags.add("sneaking");
        return Set.copyOf(tags);
    }
    private static boolean isOpenArea(Level level,Player player){
        Vec3 start=player.getEyePosition();int clear=0;
        for(int i=0;i<8;i++){
            double a=i*Math.PI/4;
            Vec3 end=start.add(Math.cos(a)*12,0,Math.sin(a)*12);
            if(level.clip(new ClipContext(start,end,ClipContext.Block.COLLIDER,ClipContext.Fluid.NONE,player)).getType()==HitResult.Type.MISS)clear++;
        }
        return clear>=6;
    }
    private static boolean isSurrounded(Player player,List<ThreatCandidate> members){
        if(members.size()<3)return false;
        List<Double> angles=new ArrayList<>();
        for(ThreatCandidate m:members){double dx=m.entity().getX()-player.getX(),dz=m.entity().getZ()-player.getZ();if(dx*dx+dz*dz>.001)angles.add(Math.atan2(dz,dx));}
        if(angles.size()<3)return false;
        Collections.sort(angles);double gap=0;
        for(int i=0;i<angles.size();i++){double a=angles.get(i),b=i==angles.size()-1?angles.get(0)+Math.PI*2:angles.get(i+1);gap=Math.max(gap,b-a);}
        return Math.PI*2-gap>=Math.toRadians(210);
    }
}
