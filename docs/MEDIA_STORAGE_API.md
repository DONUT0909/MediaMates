# Media Mates – Backend API Reference

## Initialization

```java
MediaManager mediaManager = new MediaManager();
ReviewManager reviewManager = new ReviewManager();
ReviewController reviewController = new ReviewController(reviewManager);
RecommendationEngine recommendationEngine = new RecommendationEngine();
UserManager userManager = UserManager.getInstance();
```

Use the same manager instances throughout the application.

## 1. Media Management

| Method | Description |
|---|---|
| `mediaManager.getMediaList()` | Returns all media in the saved display order. |
| `mediaManager.getMediaByType(type)` | Returns media of the selected type. |
| `mediaManager.findMediaById(mediaId)` | Returns matching media or null. |
| `mediaManager.addMedia(media)` | Adds and saves media. |
| `mediaManager.updateMedia(media)` | Updates and saves media. |
| `mediaManager.removeMedia(mediaId)` | Removes media; returns boolean. |
| `mediaManager.saveMediaOrder(mediaList)` | Persists a complete ordering of the current media list. |

Media types: `MediaType.SONG`, `MediaType.BOOK`, `MediaType.MOVIE`.

## 2. Media Creation

```java
MediaStorage.createSong(title, artists, genres);

MediaStorage.createBook(title, authors, genres,
    releaseYear, pageCount, isbn);

MediaStorage.createMovie(title, directors, genres,
    releaseYear, durationMinutes, contentRating);
```

These return media objects. Use `mediaManager.addMedia(media)` to save them.

Artists, authors, directors, and genres are `List<String>`.

## 3. Sorting

| Method | Description |
|---|---|
| `mediaManager.sortByTitle()` | Alphabetical title order. |
| `mediaManager.sortByType()` | Media type, then title. |
| `mediaManager.sortByRating(reviewManager)` | Highest average rating first, then title. |

All three return `ArrayList<Media>` without modifying the original catalog.
To persist a selected sort order, pass the sorted list to
`mediaManager.saveMediaOrder(mediaList)`. The saved order is applied by
`getMediaList()` after the application restarts; newly added items not yet in
that order appear at the end.

## 4. Reviews

| Method | Description |
|---|---|
| `reviewController.addReview(mediaId, username, rating, comment)` | Creates and saves a review. |
| `reviewController.editReview(reviewId, rating, comment)` | Edits a review; returns boolean. |
| `reviewController.deleteReview(reviewId)` | Deletes a review; returns boolean. |
| `reviewController.getReviewById(reviewId)` | Returns matching review or null. |
| `reviewController.getReviewsForMedia(mediaId)` | Returns reviews for selected media. |
| `reviewController.getAllReviews()` | Returns all reviews. |
| `reviewController.getAverageRating(mediaId)` | Returns average rating as double. |
| `reviewController.deleteReviewsForMedia(mediaId)` | Removes all reviews associated with media. |

Ratings must be between 1 and 5.

## 5. Recommendations

```java
recommendationEngine.recommendMedia(
    mediaManager, reviewManager, username, mediaType);
```

Returns up to three recommended media objects.

```java
recommendationEngine.favoriteGenre(
    mediaManager, reviewManager, username, mediaType);
```

Returns the user's preferred eligible genre.

## 6. User Profiles

| Method | Description |
|---|---|
| `userManager.getOrCreateUser(username)` | Loads or creates a persistent user profile. |

Use the username entered through the GUI. No password is required.
When the user continues from the welcome screen, the GUI calls
`getOrCreateUser(username)`, saving a new profile to `data/users.json` or
loading the existing profile.

## 7. Favorites

| Method | Description |
|---|---|
| `userManager.addFavorite(username, mediaId)` | Adds media to favorites. |
| `userManager.removeFavorite(username, mediaId)` | Removes media from favorites. |
| `userManager.getFavorites(username)` | Returns `ArrayList<Media>`. |

Add and remove operations return boolean.

## 8. Personal Collections

| Method | Description |
|---|---|
| `userManager.createCollection(username, name)` | Creates a named collection. |
| `userManager.deleteCollection(username, name)` | Deletes a collection. |
| `userManager.renameCollection(username, name, newName)` | Renames a collection. |
| `userManager.getCollections(username)` | Returns `ArrayList<MediaCollection>`. |
| `userManager.addToCollection(username, name, mediaId)` | Adds media to a collection. |
| `userManager.removeFromCollection(username, name, mediaId)` | Removes media from a collection. |
| `userManager.getCollectionMedia(username, name)` | Returns `ArrayList<Media>`. |

Collection objects provide `getName()` and `getMediaIds()`.

All collection modification methods return boolean.

## Important Notes

- Boolean modification results indicate whether an operation succeeded or changed data.
- Duplicate media and invalid inputs may throw `IllegalArgumentException`.
- Storage failures may throw `IllegalStateException`.
- Backend modifications are automatically saved to JSON.
- The cross-category media display order is saved separately in
  `data/changes/media_order.json`.
- Deleted media references are excluded from resolved favorites and collection results.
- When deleting media, also call `reviewController.deleteReviewsForMedia(mediaId)` after successful removal.
- Do not directly modify JSON files or returned lists to save changes.
