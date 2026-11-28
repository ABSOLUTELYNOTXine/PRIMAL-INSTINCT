package com.primalinstinct.thought;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonParseException;
import net.minecraftforge.fml.loading.FMLPaths;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
public final class ThoughtDatabase{
    private static final Gson GSON=new GsonBuilder().setPrettyPrinting().create();
    private static final String RESOURCE="/data/primal_instinct/instinct/thoughts.json";
    private static final Map<String,String> LEGACY_DEFAULT_TEXTS=Map.ofEntries(
            Map.entry("single-11", "There is movement I have not placed."),
            Map.entry("far-03", "There is movement somewhere beyond the quiet."),
            Map.entry("far-04", "I feel watched from a long way off."),
            Map.entry("far-05", "Something is lingering at the edge of the area."),
            Map.entry("far-07", "I should keep the open ground in sight."),
            Map.entry("far-08", "Something is moving where I cannot quite see it."),
            Map.entry("medium-02", "I can feel it somewhere ahead."),
            Map.entry("medium-03", "Something is moving through the area."),
            Map.entry("medium-06", "Something is keeping pace nearby."),
            Map.entry("close-10", "The distance is shrinking."),
            Map.entry("swarm-03", "Something is closing in from more than one side."),
            Map.entry("swarm-06", "They are moving together."),
            Map.entry("crowded-01", "There is movement in every direction."),
            Map.entry("massive-04", "Something huge is moving nearby."),
            Map.entry("hunting-02", "That movement is deliberate."),
            Map.entry("hunting-03", "It is following my path."),
            Map.entry("hunting-05", "I am being watched by something that wants me close."),
            Map.entry("rushing-01", "It is coming straight at me."),
            Map.entry("rushing-05", "That sound is getting closer in a hurry."),
            Map.entry("above-03", "There is movement overhead."),
            Map.entry("above-04", "Something is watching from above."),
            Map.entry("sprinting-01", "Running has not shaken it."),
            Map.entry("sprinting-02", "Something is keeping up with me."),
            Map.entry("sprinting-03", "I can feel movement matching mine."),
            Map.entry("sprinting-04", "I cannot outrun what I cannot see."),
            Map.entry("combination-10", "Something is following me between the trees."),
            Map.entry("combination-12", "Something is using the rain to get closer."),
            Map.entry("context-below-08", "I do not like what is waiting beneath this ledge."),
            Map.entry("context-open-02", "Something is exposed against the open ground."),
            Map.entry("context-snowy-01", "Something is moving across the snow."),
            Map.entry("context-swamp-03", "I cannot tell what moved through the reeds."),
            Map.entry("context-swamp-08", "Something is moving where the ground turns to water."),
            Map.entry("context-desert-01", "Something is moving beyond the heat and dust."),
            Map.entry("context-desert-03", "I can feel a presence crossing the waste."),
            Map.entry("context-desert-07", "The ground carries movement from far away."),
            Map.entry("context-day-03", "Something is moving in plain sight, somewhere."),
            Map.entry("context-isolated-08", "Something is alone out there. So am I."),
            Map.entry("context-silhouette-03", "The silhouette shifted."),
            Map.entry("context-silhouette-08", "The outline disappeared before I could place it.")
    );
    private List<ThoughtDefinition> thoughts=List.of();
    public void load(){
        List<ThoughtDefinition> defaults=readDefaultsSafely();
        Path directory=FMLPaths.CONFIGDIR.get().resolve("primal_instinct"),file=directory.resolve("thoughts.json");
        try{
            Files.createDirectories(directory);
            if(Files.notExists(file)){write(file,defaults);thoughts=List.copyOf(defaults);return;}
            List<ThoughtDefinition> configured;
            try(Reader reader=Files.newBufferedReader(file,StandardCharsets.UTF_8)){configured=readThoughts(reader);}
            Map<String,ThoughtDefinition> defaultsById=new LinkedHashMap<>();
            for(ThoughtDefinition t:defaults)if(hasId(t))defaultsById.put(t.id,t);
            Map<String,ThoughtDefinition> merged=new LinkedHashMap<>();boolean migrated=false;
            for(ThoughtDefinition t:configured){
                if(!hasId(t))continue;
                ThoughtDefinition bundled=defaultsById.get(t.id);String old=LEGACY_DEFAULT_TEXTS.get(t.id);
                if(bundled!=null&&t.revision<bundled.revision&&old!=null&&old.equals(t.text)){
                    t.text=bundled.text;t.kind=bundled.kind;t.requires=List.copyOf(bundled.requires);
                    t.prefers=List.copyOf(bundled.prefers);t.forbids=List.copyOf(bundled.forbids);
                    t.weight=bundled.weight;t.revision=bundled.revision;migrated=true;
                }
                merged.put(t.id,t);
            }
            int configuredCount=merged.size();
            for(ThoughtDefinition t:defaults)if(hasId(t))merged.putIfAbsent(t.id,t);
            thoughts=List.copyOf(merged.values());
            if(migrated||merged.size()!=configuredCount||configured.size()!=configuredCount)write(file,thoughts);
        }catch(IOException|JsonParseException ex){
            System.err.println("[Primal Instinct] Could not load thoughts.json: "+ex.getMessage());thoughts=List.copyOf(defaults);
        }
    }
    public List<ThoughtDefinition> all(){return thoughts;}
    public int size(){return thoughts.size();}
    private static List<ThoughtDefinition> readDefaultsSafely(){
        try(InputStream input=ThoughtDatabase.class.getResourceAsStream(RESOURCE)){
            if(input==null)return List.of();
            try(Reader reader=new InputStreamReader(input,StandardCharsets.UTF_8)){return readThoughts(reader);}
        }catch(IOException|JsonParseException ex){System.err.println("[Primal Instinct] Could not read bundled thought defaults: "+ex.getMessage());return List.of();}
    }
    private static List<ThoughtDefinition> readThoughts(Reader reader){
        ThoughtDefinition[] data=GSON.fromJson(reader,ThoughtDefinition[].class);
        if(data==null)return List.of();
        return Arrays.stream(data).filter(ThoughtDatabase::hasId).filter(t->t.text!=null&&!t.text.isBlank()).toList();
    }
    private static boolean hasId(ThoughtDefinition t){return t!=null&&t.id!=null&&!t.id.isBlank();}
    private static void write(Path path,List<ThoughtDefinition> data)throws IOException{Files.writeString(path,GSON.toJson(data),StandardCharsets.UTF_8);}
}
