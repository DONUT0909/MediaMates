package mediamates.data;

import java.util.ArrayList;
import java.util.List;

import mediamates.model.Book;
import mediamates.model.Media;
import mediamates.model.Movie;
import mediamates.model.Song;

/**
 * Original fictional media for development before file loading is connected.
 * The entries match data/media.json. This class does not read or save files.
 */
public final class StarterData {

    private StarterData() {
        // Utility class: call StarterData.createMedia().
    }

    /**
     * Creates a fresh, editable list with fresh media objects on every call.
     * IDs stay the same so teammates can link sample reviews to known items.
     * Use this only for first-run seeding or a demo; do not append it repeatedly
     * to an existing library, because that would repeat the fixed IDs.
     *
     * @return eighteen sample media items (six books, six movies, six songs)
     */
    public static List<Media> createMedia() {
        List<Media> media = new ArrayList<Media>();

        media.add(new Book("BOOK-001", "The Lantern Beyond Mars", "Mira Calder",
                "Science Fiction", 2022, 312, ""));
        media.add(new Book("BOOK-002", "Signal at Dawn", "Owen Vale",
                "Science Fiction", 2024, 268, ""));
        media.add(new Book("BOOK-003", "The Clockmaker's Missing Key", "Lena Brooks",
                "Mystery", 2021, 244, ""));
        media.add(new Book("BOOK-004", "Footprints in the Reading Room", "Theo Mercer",
                "Mystery", 2023, 286, ""));
        media.add(new Book("BOOK-005", "Across the Copper Sea", "Nadia Finch",
                "Adventure", 2020, 334, ""));
        media.add(new Book("BOOK-006", "The Map of Seven Bridges", "Elias Hart",
                "Adventure", 2025, 298, ""));

        // A book and a movie may share a title because IDs identify media.
        media.add(new Movie("MOVIE-001", "Signal at Dawn", "Priya Stone",
                "Science Fiction", 2025, 108, "Not Rated"));
        media.add(new Movie("MOVIE-002", "Orbit of the Quiet Sun", "Jonah Wells",
                "Science Fiction", 2022, 116, "Not Rated"));
        media.add(new Movie("MOVIE-003", "The Last Seat on Platform Nine", "Clara Reed",
                "Mystery", 2023, 102, "Not Rated"));
        media.add(new Movie("MOVIE-004", "A Letter Without a Sender", "Miles Rowan",
                "Mystery", 2021, 95, "Not Rated"));
        media.add(new Movie("MOVIE-005", "Beyond Cedar Ridge", "Sofia Lane",
                "Adventure", 2024, 121, "Not Rated"));
        media.add(new Movie("MOVIE-006", "The River That Turned East", "Daniel Moss",
                "Adventure", 2020, 110, "Not Rated"));

        media.add(new Song("SONG-001", "Midnight on Willow Street", "The Paper Satellites",
                "Pop", 2024, 214, "Windows After Dark"));
        media.add(new Song("SONG-002", "Small Town Skyline", "Avery Bloom",
                "Pop", 2023, 198, "Postcards from Home"));
        media.add(new Song("SONG-003", "Static in the Stairwell", "Copper Echo",
                "Rock", 2022, 246, "Open Circuits"));
        media.add(new Song("SONG-004", "Run Toward the Rain", "The Northbound Lines",
                "Rock", 2025, 231, "Weather Ahead"));
        media.add(new Song("SONG-005", "Blue Hour at Harbor Cafe", "Elena Reed Quartet",
                "Jazz", 2021, 327, "Tables by the Window"));
        media.add(new Song("SONG-006", "Sunday on the Rooftop", "Marcus Vale Trio",
                "Jazz", 2024, 302, "City in Soft Focus"));

        return media;
    }
}
