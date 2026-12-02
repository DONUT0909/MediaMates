
/*
 * MediaMates
 * ReviewStorage.java
 * Author: Taylor DeBerry
 *
 * This class will save reviews to a JSON file
 * and load them back into MediaMates.
 */

package manager;

import java.io.File;
import java.io.IOException;
import java.util.List;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;

import model.Review;

public class ReviewStorage {

    // The file where all reviews will be saved.
    private final File file = new File("reviews.json");

    // This handles converting reviews to and from JSON.
    private final ObjectMapper mapper;

    // Sets up the JSON mapper.
    public ReviewStorage() {

        mapper = new ObjectMapper();

        // Allows Jackson to work with Java dates and times.
        mapper.registerModule(new JavaTimeModule());

        // Makes the JSON easier for us to read.
        mapper.enable(SerializationFeature.INDENT_OUTPUT);
    }


    /*
     * Saves all reviews to reviews.json.
     */
    public void saveReviews(List<Review> reviews) {

        try {
            // Writes the reviews into the JSON file.
            mapper.writeValue(file, reviews);

        } catch (IOException e) {
            throw new RuntimeException("Could not save reviews.", e);
        }
    }

    /*
     * Loads reviews from reviews.json.
     * If the file doesn't exist yet, it starts with an empty list.
     */
    public List<Review> loadReviews() {

        try {
            // Checks if the JSON file exists yet.
            if (!file.exists()) {
                return new java.util.ArrayList<>();
            }

            // Reads the reviews from the JSON file.
            return mapper.readValue(
                file,
                mapper.getTypeFactory().constructCollectionType(
                    List.class, Review.class
                )
            );

        } catch (IOException e) {
            throw new RuntimeException("Could not load reviews.", e);
        }
    }

}
