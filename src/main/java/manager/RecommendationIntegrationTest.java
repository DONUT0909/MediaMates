package manager;

import java.nio.file.Files;
import java.nio.file.Path;
import java.io.File;
import java.util.List;
import model.Song;
import model.Book;
import model.Movie;
import model.MediaType;
import model.Review;
import recommendation.RecommendationEngine;
import model.Media;
import java.util.ArrayList;
import java.util.Set;
import java.util.Comparator;
import java.util.stream.Stream;

public class RecommendationIntegrationTest {

    // Creates an isolated environment for recommendation testing.
    public static void main(String[] args) throws Exception {

        // Executes the test inside the isolated child process.
        if (args.length > 0 && args[0].equals("child")) {

            // Prevents test execution outside the isolated temporary directory.
            if (args.length != 2) {
                throw new IllegalStateException(
                        "Missing isolated test directory.");
            }

            Path expectedDirectory = Path.of(args[1]).toRealPath();

            Path actualDirectory = Path.of(
                    System.getProperty("user.dir")).toRealPath();

            Path temporaryRoot = Path.of(
                    System.getProperty("java.io.tmpdir")).toRealPath();

            if (!actualDirectory.equals(expectedDirectory)
                    || !temporaryRoot.equals(actualDirectory.getParent())
                    || !actualDirectory.getFileName().toString()
                            .startsWith("mediamates-recommendation-")) {

                throw new IllegalStateException(
                        "Unsafe test directory. Test execution aborted.");
            }

            System.out.println("Test isolation verified: true");
            System.out.println("Child working directory: "
                    + System.getProperty("user.dir"));

            System.out.println("Test songs file available: "
                    + Files.exists(Path.of("data/songs.json")));

            System.out.println("Test reviews file available: "
                    + Files.exists(Path.of("reviews.json")));

            // Creates controlled media for recommendation testing.
            Song songA = MediaStorage.createSong(
                    "Song A", List.of("Artist A"), List.of("Rock", "Metal"));

            Song songB = MediaStorage.createSong(
                    "Song B", List.of("Artist B"), List.of("Rock"));

            Song songF = MediaStorage.createSong(
                    "Song F", List.of("Artist F"), List.of("Rock"));

            Song songE = MediaStorage.createSong(
                    "Song E", List.of("Artist E"), List.of("Rock"));

            Song songD = MediaStorage.createSong(
                    "Song D", List.of("Artist D"), List.of("Rock"));

            Song songC = MediaStorage.createSong(
                    "Song C", List.of("Artist C"), List.of("Pop", "Rock"));

            Song songG = MediaStorage.createSong(
                    "Song G", List.of("Artist G"), List.of("Jazz"));

            // Verifies that MediaManager can retrieve the test catalog.
            MediaManager mediaManager = new MediaManager();

            System.out.println("Test songs created: "
                    + mediaManager.getMediaByType(MediaType.SONG).size());

            System.out.println("Multiple genres preserved: "
                    + songA.getGenres());

            System.out.println("Test media ID lookup: "
                    + (mediaManager.findMediaById(songA.getMediaId()) == songA));

            // Creates reviews using the existing review management system.
            ReviewManager reviewManager = new ReviewManager();

            // Tests recommendations when no reviews exist.
            RecommendationEngine emptyEngine = new RecommendationEngine();

            String emptyFavoriteGenre = emptyEngine.favoriteGenre(
                    mediaManager, reviewManager, "TestUser", MediaType.SONG);

            ArrayList<Media> emptyRecommendations = emptyEngine.recommendMedia(
                    mediaManager, reviewManager,
                    "TestUser", MediaType.SONG);

            System.out.println("Empty history favorite genre: "
                    + emptyFavoriteGenre);

            System.out.println("Empty history recommendations: "
                    + emptyRecommendations.size());

            reviewManager.addReview(new Review(
                    songA.getMediaId(), "TestUser", 5, "Great song"));

            reviewManager.addReview(new Review(
                    songB.getMediaId(), "TestUser", 4, "Good song"));

            reviewManager.addReview(new Review(
                    songC.getMediaId(), "OtherUser", 5, "Excellent song"));

            reviewManager.addReview(new Review(
                    songD.getMediaId(), "OtherUser", 4, "Good song"));

            reviewManager.addReview(new Review(
                    songE.getMediaId(), "OtherUser", 3, "Average song"));

            reviewManager.addReview(new Review(
                    songF.getMediaId(), "OtherUser", 2, "Below average"));

            reviewManager.addReview(new Review(
                    songG.getMediaId(), "OtherUser", 5, "Excellent jazz song"));

            // Verifies review creation and media ID associations.
            System.out.println("Test reviews created: "
                    + reviewManager.getAllReviews().size());

            System.out.println("Song A average rating: "
                    + reviewManager.getAverageRating(songA.getMediaId()));

            System.out.println("Song F average rating: "
                    + reviewManager.getAverageRating(songF.getMediaId()));

            System.out.println("Review media association: "
                    + (mediaManager.findMediaById(
                            reviewManager.getAllReviews().get(0).getMediaId()) == songA));

            // Verifies that reviews can be loaded from persistent storage.
            ReviewManager reloadedReviews = new ReviewManager();

            System.out.println("Saved reviews recovered: "
                    + reloadedReviews.getAllReviews().size());

            // Creates media from other categories with the same genre.
            Book testBook = MediaStorage.createBook(
                    "Test Rock Book",
                    List.of("Test Author"),
                    List.of("Rock"),
                    2026, 200, null);

            Movie testMovie = MediaStorage.createMovie(
                    "Test Rock Movie",
                    List.of("Test Director"),
                    List.of("Rock"),
                    2026, 120, "PG-13");

            // Assigns high ratings to media from other categories.
            reviewManager.addReview(new Review(
                    testBook.getMediaId(), "OtherUser", 5, "Great book"));

            reviewManager.addReview(new Review(
                    testMovie.getMediaId(), "OtherUser", 5, "Great movie"));

            // Creates the recommendation engine.
            RecommendationEngine recommendationEngine = new RecommendationEngine();

            // Determines the current user's preferred genre.
            String favoriteGenre = recommendationEngine.favoriteGenre(
                    mediaManager, reviewManager, "TestUser", MediaType.SONG);

            System.out.println("Favorite genre: " + favoriteGenre);

            // Retrieves recommendations for the current user.
            ArrayList<Media> recommendations = recommendationEngine.recommendMedia(
                    mediaManager, reviewManager,
                    "TestUser", MediaType.SONG);

            System.out.println("Recommendations returned: "
                    + recommendations.size());

            // Displays each recommendation and its average rating.
            for (Media media : recommendations) {
                System.out.println(
                        media.getTitle()
                                + " | Genres: " + media.getGenres()
                                + " | Rating: "
                                + reviewManager.getAverageRating(media.getMediaId()));
            }

            // Verifies that every recommendation belongs to the requested category.
            boolean categoryIsolation = recommendations.stream()
                    .allMatch(media -> media.getType() == MediaType.SONG);

            System.out.println("Category isolation: " + categoryIsolation);

            // Tests recommendations for a user without personal reviews.
            String newUserGenre = recommendationEngine.favoriteGenre(
                    mediaManager, reviewManager, "NewUser", MediaType.SONG);

            ArrayList<Media> newUserRecommendations = recommendationEngine.recommendMedia(
                    mediaManager, reviewManager,
                    "NewUser", MediaType.SONG);

            System.out.println("New user fallback genre: " + newUserGenre);

            System.out.println("New user recommendations: "
                    + newUserRecommendations.size());

            for (Media media : newUserRecommendations) {
                System.out.println("New user recommendation: "
                        + media.getTitle());
            }

            // Automatically verifies media and review integration.
            verify("Song catalog count",
                    mediaManager.getMediaByType(MediaType.SONG).size() == 7);

            verify("Multiple genres preserved",
                    songA.getGenres().equals(List.of("Rock", "Metal")));

            verify("Media ID lookup",
                    mediaManager.findMediaById(songA.getMediaId()) == songA);

            verify("Review persistence",
                    reloadedReviews.getAllReviews().size() == 7);

            verify("Song A average rating",
                    reviewManager.getAverageRating(songA.getMediaId()) == 5.0);

            verify("Song F average rating",
                    reviewManager.getAverageRating(songF.getMediaId()) == 2.0);

            // Automatically verifies recommendation behavior.
            verify("Favorite genre",
                    "rock".equals(favoriteGenre));

            verify("Recommendation count",
                    recommendations.size() == 3);

            verify("Correct recommended media",
                    Set.copyOf(recommendations.stream()
                            .map(Media::getMediaId)
                            .toList())
                            .equals(Set.of(
                                    songC.getMediaId(),
                                    songD.getMediaId(),
                                    songE.getMediaId())));

            verify("Category isolation", categoryIsolation);

            // Automatically verifies empty-history behavior.
            verify("Empty history favorite genre",
                    emptyFavoriteGenre == null);

            verify("Empty history recommendations",
                    emptyRecommendations.isEmpty());

            verify("New user fallback genre",
                    newUserGenre != null
                            && Set.of("rock", "metal", "pop", "jazz")
                                    .contains(newUserGenre));

            verify("New user recommendation count",
                    !newUserRecommendations.isEmpty()
                            && newUserRecommendations.size() <= 3);

            System.out.println("All 14 automated checks passed.");

            return;
        }

        Path testDirectory = Files.createTempDirectory("mediamates-recommendation-");

        try {
            Path dataDirectory = Files.createDirectories(testDirectory.resolve("data"));

            Files.writeString(dataDirectory.resolve("songs.json"), "[]");
            Files.writeString(dataDirectory.resolve("books.json"), "[]");
            Files.writeString(dataDirectory.resolve("movies.json"), "[]");
            Files.writeString(testDirectory.resolve("reviews.json"), "[]");

            System.out.println("Test environment created:");
            System.out.println(testDirectory);

            System.out.println("Songs file: "
                    + Files.exists(dataDirectory.resolve("songs.json")));

            System.out.println("Books file: "
                    + Files.exists(dataDirectory.resolve("books.json")));

            System.out.println("Movies file: "
                    + Files.exists(dataDirectory.resolve("movies.json")));

            System.out.println("Reviews file: "
                    + Files.exists(testDirectory.resolve("reviews.json")));

            // Locates the Java executable.
            String javaExecutable = Path.of(
                    System.getProperty("java.home"),
                    "bin", "java.exe").toString();

            // Converts classpath entries to absolute paths.
            String[] classpathEntries = System.getProperty("java.class.path")
                    .split(File.pathSeparator);

            for (int i = 0; i < classpathEntries.length; i++) {
                classpathEntries[i] = Path.of(classpathEntries[i])
                        .toAbsolutePath().toString();
            }

            String classpath = String.join(
                    File.pathSeparator, classpathEntries);

            // Launches the test from the isolated working directory.
            ProcessBuilder processBuilder = new ProcessBuilder(
                    javaExecutable,
                    "-cp",
                    classpath,
                    "manager.RecommendationIntegrationTest",
                    "child",
                    testDirectory.toAbsolutePath().toString());

            processBuilder.directory(testDirectory.toFile());
            processBuilder.inheritIO();

            Process process = processBuilder.start();
            int exitCode = process.waitFor();

            System.out.println("Child process exit code: " + exitCode);

            if (exitCode != 0) {
                throw new IllegalStateException("Child process failed.");
            }

        } finally {
            // Removes temporary test files and directories.
            try (Stream<Path> paths = Files.walk(testDirectory)) {
                for (Path path : paths.sorted(Comparator.reverseOrder()).toList()) {
                    Files.deleteIfExists(path);
                }
            }

            System.out.println("Temporary directory removed: "
                    + Files.notExists(testDirectory));
        }
    }

    // Verifies a test condition and stops execution if it fails.
    private static void verify(String testName, boolean condition) {
        if (!condition) {
            throw new IllegalStateException(
                    "FAILED: " + testName);
        }

        System.out.println("PASS: " + testName);
    }
}