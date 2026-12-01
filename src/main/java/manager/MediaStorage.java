package manager;

import java.io.File;
import java.io.IOException;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

public class MediaStorage {
    private static final MediaStorage instance = new MediaStorage();


    private final ObjectMapper mapper;
    private final File songsFile;
    private JsonNode songs;

    public MediaStorage() {
        mapper = new ObjectMapper();
        songsFile = new File("data/songs.json");
    }

        public static MediaStorage getInstance() {
    return instance;
}

   public JsonNode loadSongs() {

    if (songs == null) {
        songs = loadMedia(songsFile);
    }

    return songs;
}

        private JsonNode loadMedia(File file) {

    try {

        JsonNode media = mapper.readTree(file);

        if (media == null || !media.isArray()) {
            throw new IllegalStateException(
                    file.getName() + " must contain an array.");
        }

        return media;

    } catch (IOException e) {

        throw new RuntimeException(
                "Failed to load " + file.getName(), e);
    }

    }
}