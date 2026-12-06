package recommendation;

// Java utility imports
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Random;
import java.util.List;

// Manager imports
import manager.MediaManager;
import manager.ReviewManager;

// Model imports
import model.Media;
import model.MediaType;
import model.Review;

public class RecommendationEngine {

    // Favorite Genre - Determines the most frequently reviewed eligible genre
    public String favoriteGenre(MediaManager mediaManager, ReviewManager reviewManager,
            String currentUser, MediaType mediaType) {

        List<Review> allReviews = reviewManager.getAllReviews(); // Retrieves the existing reviews

        // Identifies genres containing at least one reviewed media item

        ArrayList<String> reviewedGenres = new ArrayList<>();

        for (Review review : allReviews) {

            Media media = mediaManager.findMediaById(
                    review.getMediaId()); // Finds the media object associated with the review

            if (media != null && media.getType() == mediaType) {

                // Examines each genre associated with the reviewed media
                for (String mediaGenre : media.getGenres()) {

                    String genre = mediaGenre.trim().toLowerCase();

                    if (!reviewedGenres.contains(genre)) {
                        reviewedGenres.add(genre);
                    }
                }
            }
        }

        // Identifies genres containing media the current user has not reviewed

        ArrayList<String> eligibleGenres = new ArrayList<>();

        ArrayList<Media> allMedia = mediaManager.getMediaByType(mediaType);

        for (Media media : allMedia) {

            // Examines each genre associated with the media
            for (String mediaGenre : media.getGenres()) {

                String genre = mediaGenre.trim().toLowerCase();

                if (reviewedGenres.contains(genre)
                        && !eligibleGenres.contains(genre)) {

                    boolean alreadyReviewed = false;

                    for (Review review : allReviews) {

                        if (review.getUsername().equals(currentUser)
                                && review.getMediaId().equals(media.getMediaId())) {

                            alreadyReviewed = true;
                            break;
                        }
                    }

                    if (!alreadyReviewed) {
                        eligibleGenres.add(genre);
                    }
                }
            }
        }

        // Counts the genres associated with the current user's reviews
        HashMap<String, Integer> genreCounts = new HashMap<>();

        for (Review review : allReviews) {

            if (review.getUsername().equals(currentUser)) {

                Media media = mediaManager.findMediaById(review.getMediaId());

                if (media != null && media.getType() == mediaType) {

                    // Counts each genre associated with the reviewed media
                    for (String mediaGenre : media.getGenres()) {

                        String genre = mediaGenre.trim().toLowerCase();

                        int count = genreCounts.getOrDefault(genre, 0);

                        genreCounts.put(genre, count + 1);
                    }
                }
            }
        }

        String favoriteGenre = null; // Initializes a variable to store the favorite genre

        // Initializes favoriteGenre to a random eligible genre

        if (!eligibleGenres.isEmpty()) {

            Random random = new Random();

            favoriteGenre = eligibleGenres.get(
                    random.nextInt(eligibleGenres.size()));
        }

        int highestCount = 0; // Initializes a variable to track the highest count of reviews for a genre

        for (String genre : genreCounts.keySet()) { // Iterates through the genres in the HashMap

            int count = genreCounts.get(genre); // Retrieves the count for the current genre

            // UPDATED - Only considers genres that still contain eligible media items

            if (count > highestCount && eligibleGenres.contains(genre)) {

                highestCount = count; // Updates the highest count

                favoriteGenre = genre; // Updates the favorite genre
            }
        }

        return favoriteGenre; // Returns the selected genre

    }// end favoriteGenre method

    // Recommend Media - Identifies highly rated media items in the selected genre
    // that the user has not yet reviewed
    public ArrayList<Media> recommendMedia(MediaManager mediaManager,
            ReviewManager reviewManager, String currentUser, MediaType mediaType) {

        ArrayList<Media> recommendedMedia = new ArrayList<>(); // Creates an empty list to store recommended media items

        String favoriteGenre = favoriteGenre(mediaManager, reviewManager, currentUser, mediaType); // Retrieves the
                                                                                                   // selected genre

        if (favoriteGenre == null) { // Checks whether no eligible genre is available

            return recommendedMedia; // Returns an empty list if no eligible genre is found
        }

        ArrayList<Media> allMedia = mediaManager.getMediaByType(mediaType); // Retrieves the existing media items of a
                                                                            // specified type

        List<Review> allReviews = reviewManager.getAllReviews(); // Retrieves the existing reviews once

        for (Media media : allMedia) { // Iterates through the collection of media items

            if (media.getGenres().stream()
                    .anyMatch(genre -> genre.trim().toLowerCase().equals(favoriteGenre))) { // Checks if the media's
                                                                                            // genre matches the
                                                                                            // selected genre

                boolean alreadyReviewed = false; // Tracks whether the current user has reviewed this media

                for (Review review : allReviews) { // Iterates through the collection of reviews

                    if (review.getUsername().equals(currentUser)
                            && review.getMediaId().equals(media.getMediaId())) { // Checks if the review belongs to the
                                                                                 // current user and is for the current
                                                                                 // media

                        alreadyReviewed = true; // Marks the media as already reviewed
                        break; // No need to examine more reviews for this media
                    }
                }

                if (!alreadyReviewed) { // Only considers media items that the current user has not reviewed

                    if (recommendedMedia.size() < 3) { // Checks if we haven't reached the maximum number of recommended
                                                       // media items

                        recommendedMedia.add(media); // Adds the media item to the list of recommended media items

                    } else {

                        int lowestRatingIndex = 0; // Assumes the first recommended media item has the lowest rating

                        for (int i = 1; i < recommendedMedia.size(); i++) { // Searches for the lowest-rated
                                                                            // recommendation

                            if (reviewManager.getAverageRating(recommendedMedia.get(i).getMediaId()) < reviewManager
                                    .getAverageRating(recommendedMedia.get(lowestRatingIndex).getMediaId())) { // Compares
                                                                                                               // the
                                                                                                               // average
                                                                                                               // ratings

                                lowestRatingIndex = i; // Updates the index of the lowest-rated media item
                            }
                        }

                        if (reviewManager.getAverageRating(media.getMediaId()) > reviewManager
                                .getAverageRating(recommendedMedia.get(lowestRatingIndex).getMediaId())) { // Checks if
                                                                                                           // the new
                                                                                                           // media item
                                                                                                           // is better

                            recommendedMedia.set(lowestRatingIndex, media); // Replaces the lowest-rated recommendation
                        }
                    }
                }
            }
        }

        return recommendedMedia; // Returns up to three highest-rated eligible media items

    }// end recommendMedia method
}