package com.primalinstinct.thought;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonParseException;
import net.minecraftforge.fml.loading.FMLPaths;

import java.io.IOException;
import java.io.InputStream;
import java.io.Reader;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.Arrays;
import java.util.List;

public final class ThoughtDatabase {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final String RESOURCE = "/data/primal_instinct/instinct/thoughts.json";
    private List<ThoughtDefinition> thoughts = List.of();

    public void load() {
        Path directory = FMLPaths.CONFIGDIR.get().resolve("primal_instinct");
        Path file = directory.resolve("thoughts.json");

        try {
            Files.createDirectories(directory);
            if (Files.notExists(file)) {
                try (InputStream defaults = ThoughtDatabase.class.getResourceAsStream(RESOURCE)) {
                    if (defaults != null) {
                        Files.copy(defaults, file, StandardCopyOption.REPLACE_EXISTING);
                    } else {
                        Files.writeString(file, "[]");
                    }
                }
            }

            try (Reader reader = Files.newBufferedReader(file)) {
                ThoughtDefinition[] parsed = GSON.fromJson(reader, ThoughtDefinition[].class);
                thoughts = parsed == null ? List.of() : Arrays.stream(parsed)
                        .filter(thought -> thought != null && thought.text != null && !thought.text.isBlank())
                        .toList();
            }
        } catch (IOException | JsonParseException exception) {
            System.err.println("[Primal Instinct] Could not load thoughts.json: " + exception.getMessage());
            thoughts = List.of();
        }
    }

    public List<ThoughtDefinition> all() {
        return thoughts;
    }

    public int size() {
        return thoughts.size();
    }
}
