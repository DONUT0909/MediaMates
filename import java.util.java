import java.util.ArrayList; 
import java.util.Collections;
import java.util.Comparator;

public void sortByTitle() {
    Collections.sort(mediaList,
            Comparator.comparing(Media::getTitle));
}

public class MediaManager {

    private ArrayList<Media> mediaList;

    public MediaManager() {
        mediaList = new ArrayList<>();
    }

    // Add media
    public void addMedia(Media media) {
        mediaList.add(media);
    }

    // Display all media
    public void displayMedia() {
        for (Media media : mediaList) {
            System.out.println(media);
        }
    }

    // Search by title
    public Media searchMedia(String title) {
        for (Media media : mediaList) {
            if (media.getTitle().equalsIgnoreCase(title)) {
                return media;
            }
        }
        return null;
    }

    // Delete media
    public boolean deleteMedia(String title) {
        Media media = searchMedia(title);

        if (media != null) {
            mediaList.remove(media);
            return true;
        }

        return false;
    }
    
}