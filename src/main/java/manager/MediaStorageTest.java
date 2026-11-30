
package manager;

import com.fasterxml.jackson.databind.JsonNode;

public class MediaStorageTest {

    public static void main(String[] args) {

        MediaStorage storage = new MediaStorage();

        JsonNode songs = storage.loadSongs();

        System.out.println("Media Storage Test");
        System.out.println("------------------------------");
        System.out.println("Total songs loaded: " + songs.size());

        JsonNode firstSong = songs.get(0);

        System.out.println("First song:");
        System.out.println("Title: " + firstSong.get("title").asText());
        System.out.println("Artists: " + firstSong.get("artists"));
        System.out.println("Genres: " + firstSong.get("genres"));
        System.out.println("Popularity: " + firstSong.get("popularity"));
        System.out.println("Media ID: " + firstSong.get("mediaId"));
    }
}
