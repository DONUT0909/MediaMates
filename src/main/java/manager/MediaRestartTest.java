package manager;

import java.util.List;

import model.Song;
import model.Book;
import model.Movie;

public class MediaRestartTest {

        // Verifies saved media after starting a new JVM
        public static void main(String[] args) {

                System.out.println("Media Restart Test");
                System.out.println("------------------------------");

                // Verify that an isolated storage directory was supplied
                String changesDirectory = System.getProperty("mediamates.changesDirectory");

                if (changesDirectory == null || changesDirectory.isBlank()) {

                        throw new IllegalStateException(
                                        "No persistence testing directory supplied.");
                }

                System.out.println("Changes directory: " + changesDirectory);

                // Load catalogs from persistent storage
                List<Song> songs = MediaStorage.loadSongs();
                List<Book> books = MediaStorage.loadBooks();
                List<Movie> movies = MediaStorage.loadMovies();

                // Verify recovered catalog sizes
                verify("Correct song count", songs.size() == 89742);
                verify("Correct book count", books.size() == 2);
                verify("Correct movie count", movies.size() == 2);

                // Retrieve previously modified records
                Song song = MediaStorage.getSongById(
                                "SONG_4qPNDBW1i3p13qLCt0Ki3A");

                Book book = MediaStorage.getBookById(
                                "BOOK_PERSISTENCE_TEST");

                Movie movie = MediaStorage.getMovieById(
                                "MOVIE_PERSISTENCE_TEST");

                // Verify saved song modifications
                verify("Modified song recovered", song != null);

                verify("Modified song title preserved",
                                song.getTitle().equals("Updated Saved Song"));

                verify("Original song artists preserved",
                                song.getArtists().equals(List.of("Ben Woodward")));

                verify("Original song genres preserved",
                                song.getGenres().equals(
                                                List.of("acoustic", "chill")));

                verify("Original song popularity preserved",
                                song.getPopularity().equals(List.of(55)));

                // Verify saved book modifications
                verify("Modified book recovered", book != null);

                verify("Modified book title preserved",
                                book.getTitle().equals("Updated Saved Book"));

                verify("Modified book page count preserved",
                                Integer.valueOf(400).equals(book.getPageCount()));

                verify("Modified book genres preserved",
                                book.getGenres().equals(
                                                List.of("Fantasy", "Adventure")));

                // Verify saved movie modifications
                verify("Modified movie recovered", movie != null);

                verify("Modified movie title preserved",
                                movie.getTitle().equals("Updated Saved Movie"));

                verify("Modified movie duration preserved",
                                Integer.valueOf(150).equals(
                                                movie.getDurationMinutes()));

                verify("Modified movie genres preserved",
                                movie.getGenres().equals(
                                                List.of("Action", "Adventure")));

                // Verify newly created media survived the restart
                verify("New song recovered",
                                songs.stream().anyMatch(item -> item.getTitle().equals("Permanent Test Song")));

                verify("New book recovered",
                                books.stream().anyMatch(item -> item.getTitle().equals("Permanent Test Book")));

                verify("New movie recovered",
                                movies.stream().anyMatch(item -> item.getTitle().equals("Permanent Test Movie")));

                System.out.println();
                System.out.println("All restart verification checks passed.");
        }

        // Reports a verification result and stops testing on failure
        private static void verify(String description, boolean result) {

                System.out.println(description + ": " + result);

                if (!result) {

                        throw new IllegalStateException(
                                        "Verification failed: " + description);
                }
        }
}