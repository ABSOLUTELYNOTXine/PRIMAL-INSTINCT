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
import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class ThoughtDatabase {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final String RESOURCE = "/data/primal_instinct/instinct/thoughts.json";
    private List<ThoughtDefinition> thoughts = List.of();

    public void load() {
        List<ThoughtDefinition> defaults = readDefaultsSafely();
        Path directory = FMLPaths.CONFIGDIR.get().resolve("primal_instinct");
        Path file = directory.resolve("thoughts.json");

        try {
            Files.createDirectories(directory);
            if (Files.notExists(file)) {
                write(file, defaults);
                thoughts = List.copyOf(defaults);
                return;
            }

            List<ThoughtDefinition> configured;
            try (Reader reader = Files.newBufferedReader(file, StandardCharsets.UTF_8)) {
                configured = readThoughts(reader);
            }

            Map<String, ThoughtDefinition> merged = new LinkedHashMap<>();
            for (ThoughtDefinition thought : configured) {
                if (hasId(thought)) {
                    merged.put(thought.id, thought);
                }
            }

            int configuredIdCount = merged.size();
            for (ThoughtDefinition thought : defaults) {
                if (hasId(thought)) {
                    merged.putIfAbsent(thought.id, thought);
                }
            }

            thoughts = List.copyOf(merged.values());
            if (merged.size() != configuredIdCount || configured.size() != configuredIdCount) {
                write(file, thoughts);
            }
        } catch (IOException | JsonParseException exception) {
            System.err.println("[Primal Instinct] Could not load thoughts.json: " + exception.getMessage());
            thoughts = List.copyOf(defaults);
        }
    }

    public List<ThoughtDefinition> all() {
        return thoughts;
    }

    public int size() {
        return thoughts.size();
    }

    private static List<ThoughtDefinition> readDefaultsSafely() {
        try (InputStream input = ThoughtDatabase.class.getResourceAsStream(RESOURCE)) {
            if (input == null) {
                return List.of();
            }
            try (Reader reader = new InputStreamReader(input, StandardCharsets.UTF_8)) {
                return readThoughts(reader);
            }
        } catch (IOException | JsonParseException exception) {
            System.err.println("[Primal Instinct] Could not read bundled thought defaults: " + exception.getMessage());
            return List.of();
        }
    }

    private static List<ThoughtDefinition> readThoughts(Reader reader) {
        ThoughtDefinition[] parsed = GSON.fromJson(reader, ThoughtDefinition[].class);
        if (parsed == null) {
            return List.of();
        }
        return Arrays.stream(parsed)
                .filter(ThoughtDatabase::hasId)
                .filter(thought -> thought.text != null && !thought.text.isBlank())
                .toList();
    }

    private static boolean hasId(ThoughtDefinition thought) {
        return thought != null && thought.id != null && !thought.id.isBlank();
    }

    private static void write(Path file, List<ThoughtDefinition> thoughts) throws IOException {
        Files.writeString(file, GSON.toJson(thoughts), StandardCharsets.UTF_8);
    }
}
