package mediamates.demo;

import java.util.List;

import mediamates.data.StarterData;
import mediamates.model.Book;
import mediamates.model.Media;
import mediamates.model.Movie;

/** Run this as a Java Application in Eclipse to try Role 1 by itself. */
public final class Role1Demo {
    private Role1Demo() {
    }

    public static void main(String[] args) {
        List<Media> media = StarterData.createMedia();
        System.out.println("MediaMates - Role 1: media models and starter data");
        System.out.println("Starter items: " + media.size());
        System.out.println();

        // Polymorphism: one list can contain books, movies, and songs.
        for (Media item : media) {
            System.out.println(item);
        }

        Book original = new Book("DEMO-BOOK-1", "Signal at Dawn", "Avery Vale",
                "Science Fiction", 2024, 280, "");
        Book possibleDuplicate = new Book("DEMO-BOOK-2", " signal  AT dawn ",
                " avery vale ", "Science Fiction", 2024, 280, "");
        Movie sameTitleMovie = new Movie("DEMO-MOVIE-1", "Signal at Dawn",
                "Avery Vale", "Science Fiction", 2025, 108, "Not Rated");

        System.out.println("\nDuplicate rule examples:");
        System.out.println("Same title/type/creator: "
                + original.hasSameTitleTypeAndCreatorAs(possibleDuplicate));
        System.out.println("Same title, different type: "
                + original.hasSameTitleTypeAndCreatorAs(sameTitleMovie));

        original.setTitle("Signal at Dawn: Revised Edition");
        System.out.println("\nAfter a valid edit: " + original);
        try {
            original.setPageCount(0);
        } catch (IllegalArgumentException exception) {
            System.out.println("Invalid edit caught: " + exception.getMessage());
        }
        System.out.println("Page count after rejected edit: " + original.getPageCount());
        System.out.println("\nThe demo uses fresh in-memory data; saving is Role 6.");
    }
}
