package com.primalinstinct.client;
import com.primalinstinct.PrimalInstinct;
import com.primalinstinct.config.InstinctConfig;
import com.primalinstinct.core.AwarenessTracker;
import com.primalinstinct.core.EncounterManager;
import com.primalinstinct.core.EncounterSignal;
import com.primalinstinct.core.ThreatCandidate;
import com.primalinstinct.core.ThreatGroup;
import com.primalinstinct.core.ThreatGrouper;
import com.primalinstinct.core.ThreatMovementTracker;
import com.primalinstinct.core.ThreatScanner;
import com.primalinstinct.thought.ThoughtContext;
import com.primalinstinct.thought.ThoughtDatabase;
import com.primalinstinct.thought.ThoughtDefinition;
import com.primalinstinct.thought.ThoughtSelector;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.level.Level;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.Locale;
import java.util.function.Predicate;
@Mod.EventBusSubscriber(modid=PrimalInstinct.MOD_ID,bus=Mod.EventBusSubscriber.Bus.FORGE,value=Dist.CLIENT)
public final class ClientInstinctController{
    private static final AwarenessTracker AWARENESS=new AwarenessTracker();
    private static final ThreatMovementTracker MOVEMENT=new ThreatMovementTracker();
    private static final EncounterManager ENCOUNTERS=new EncounterManager();
    private static final ThoughtDatabase DATABASE=new ThoughtDatabase();
    private static final ThoughtSelector SELECTOR=new ThoughtSelector();
    private static List<ThreatCandidate> candidates=new ArrayList<>();
    private static Level lastLevel;
    private static LocalPlayer lastPlayer;
    private static int tickCounter,lastScanTick=Integer.MIN_VALUE;
    private static boolean databaseLoaded;
    private ClientInstinctController(){}
    @SubscribeEvent public static void onClientTick(TickEvent.ClientTickEvent event){
        if(event.phase!=TickEvent.Phase.END)return;
        Minecraft mc=Minecraft.getInstance();LocalPlayer player=mc.player;Level level=mc.level;
        if(player==null||level==null){reset();return;}
        if(lastLevel!=level||lastPlayer!=player){reset();lastLevel=level;lastPlayer=player;}
        tickCounter++;
        if(!databaseLoaded){DATABASE.load();databaseLoaded=true;}
        int interval=InstinctConfig.SCAN_INTERVAL.get();
        boolean due=lastScanTick==Integer.MIN_VALUE||tickCounter-lastScanTick>=interval;
        if(due){lastScanTick=tickCounter;candidates=ThreatScanner.scan(level,player);}
        else {candidates=ThreatScanner.refresh(level,player,candidates);}
        MOVEMENT.tick(player,candidates);
        AWARENESS.tick(player,candidates,ENCOUNTERS,tickCounter);
        {
            List<ThreatGroup> groups=ThreatGrouper.group(candidates);
            EncounterSignal signal=ENCOUNTERS.update(candidates,groups,MOVEMENT,tickCounter);
            if(signal!=null&&InstinctConfig.THOUGHTS_ENABLED.get()){
                Set<String> context=ThoughtContext.build(level,player,signal.group(),MOVEMENT,signal.focusId());
                String kind=switch(signal.kind()){
                    case ESCALATION->"escalation";case URGENT->"urgent";case RARE_REACTION->"rare_reaction";default->"opening";
                };
                ThoughtDefinition thought=SELECTOR.choose(DATABASE,context,kind);
                if(thought!=null){
                    if(signal.kind()==EncounterSignal.Kind.RARE_REACTION)ThoughtHud.showRare(thought.text,tickCounter);
                    else {
                        ThoughtHud.Presentation presentation = switch (signal.kind()) {
                            case ESCALATION -> ThoughtHud.Presentation.ESCALATION;
                            case URGENT -> ThoughtHud.Presentation.URGENT;
                            default -> ThoughtHud.Presentation.NORMAL;
                        };
                        ThoughtHud.show(thought.text, presentation, tickCounter);
                    }
                }
            }
        }
        ENCOUNTERS.reconcileRecognition(candidates);
    }
    public static boolean forceThought(String requestedCategory) {
        if (Minecraft.getInstance().player == null) return false;
        if (!databaseLoaded) {
            DATABASE.load();
            databaseLoaded = true;
        }

        String category = requestedCategory.toLowerCase(Locale.ROOT);
        Predicate<ThoughtDefinition> filter = switch (category) {
            case "normal" -> t -> "opening".equals(t.kind);
            case "urgent" -> t -> "urgent".equals(t.kind);
            case "escalation" -> t -> "escalation".equals(t.kind);
            case "rare" -> t -> "rare_reaction".equals(t.kind);
            case "boss" -> t -> "rare_reaction".equals(t.kind) && t.id.startsWith("rare-boss-");
            case "absurd" -> t -> "rare_reaction".equals(t.kind) && t.id.startsWith("rare-absurd-");
            case "tall" -> t -> t.requires != null && t.requires.contains("tall");
            case "large" -> t -> t.requires != null && t.requires.contains("large");
            case "massive" -> t -> t.requires != null && t.requires.contains("massive");
            case "colossal" -> t -> t.requires != null && t.requires.contains("colossal");
            case "titanic" -> t -> t.requires != null && t.requires.contains("titanic");
            case "all" -> t -> "opening".equals(t.kind) || "urgent".equals(t.kind)
                    || "escalation".equals(t.kind) || "rare_reaction".equals(t.kind);
            default -> null;
        };
        if (filter == null) return false;

        ThoughtDefinition thought = SELECTOR.chooseAny(DATABASE, filter);
        if (thought == null) return false;
        if ("rare_reaction".equals(thought.kind)) {
            ThoughtHud.showRare(thought.text, tickCounter);
        } else {
            ThoughtHud.Presentation presentation = switch (thought.kind) {
                case "urgent" -> ThoughtHud.Presentation.URGENT;
                case "escalation" -> ThoughtHud.Presentation.ESCALATION;
                default -> ThoughtHud.Presentation.NORMAL;
            };
            ThoughtHud.show(thought.text, presentation, tickCounter);
        }
        return true;
    }

    public static boolean forceText(String forcedText) {
        if (Minecraft.getInstance().player == null || forcedText == null || forcedText.isBlank()) return false;
        ThoughtHud.show(forcedText, ThoughtHud.Presentation.NORMAL, tickCounter);
        return true;
    }

    public static int getTickCounter(){return tickCounter;}
    private static void reset(){
        candidates=new ArrayList<>();AWARENESS.clear();MOVEMENT.clear();ENCOUNTERS.reset();SELECTOR.clearHistory();
        ThoughtHud.clear();lastScanTick=Integer.MIN_VALUE;lastLevel=null;lastPlayer=null;databaseLoaded=false;tickCounter=0;
    }
}
