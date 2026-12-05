package manager;

import model.Media;
import model.MediaType;
import java.util.ArrayList;

public class BackendIntegrationTest {

        // Tests the connection between MediaManager and MediaStorage.
        public static void main(String[] args) {

                MediaManager mediaManager = new MediaManager();

                // Retrieves songs through MediaManager.
                ArrayList<Media> songs = mediaManager.getMediaByType(MediaType.SONG);

                System.out.println("Songs retrieved: " + songs.size());

                // Verifies that songs were retrieved.
                if (songs.isEmpty()) {
                        throw new IllegalStateException("Song catalog is empty.");
                }

                // Retrieves the first song.
                Media firstSong = songs.get(0);

                System.out.println("Title: " + firstSong.getTitle());
                System.out.println("ID: " + firstSong.getMediaId());
                System.out.println("Genres: " + firstSong.getGenres());

                // Tests retrieval through the shared HashMap.
                Media foundMedia = mediaManager.findMediaById(firstSong.getMediaId());

                System.out.println("ID lookup successful: "
                                + (foundMedia == firstSong));

                // Verifies that both components reference the same object.
                System.out.println("Shared storage object: "
                                + (foundMedia == MediaStorage.getMediaById(
                                                firstSong.getMediaId())));

                // Verifies that separate managers share the same catalog.
                MediaManager secondManager = new MediaManager();

                System.out.println("Shared manager catalog: "
                                + (secondManager.findMediaById(
                                                firstSong.getMediaId()) == firstSong));

                // Verifies that modifying a working list protects the master catalog.
                int originalSize = songs.size();
                songs.clear();

                System.out.println("Master catalog protected: "
                                + (mediaManager.getMediaByType(MediaType.SONG)
                                                .size() == originalSize));
        }
}