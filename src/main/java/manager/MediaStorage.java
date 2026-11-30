package manager;

import java.io.File;
import java.io.IOException;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

public class MediaStorage {

    private final ObjectMapper mapper;
    private final File songsFile;

    public MediaStorage() {
        mapper = new ObjectMapper();
        songsFile = new File("data/songs.json");
    }

    public JsonNode loadSongs() {

        try {

            JsonNode songs = mapper.readTree(songsFile);

            if (songs == null || !songs.isArray()) {
                throw new IllegalStateException(
                        "Songs JSON must contain an array.");
            }

            return songs;

        } catch (IOException e) {

            throw new RuntimeException(
                    "Failed to load songs from JSON.", e);
        }
    }
}