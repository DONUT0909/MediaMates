# MediaMates Role 1: media classes and starter data

Role 1 supplies the shared models for the group's JavaFX app and 18 original
fictional media records. These Java 8 compatible classes have no external
dependencies. The standalone Eclipse project is in the separate friends package.

## Files in this contribution

| Path | Purpose |
| --- | --- |
| `src/mediamates/model/Media.java` | Abstract base: ID, title, creator, genre, release year |
| `src/mediamates/model/Book.java` | Book page count and optional ISBN |
| `src/mediamates/model/Movie.java` | Movie length in minutes and optional content rating |
| `src/mediamates/model/Song.java` | Song length in seconds and optional album |
| `src/mediamates/model/MediaType.java` | BOOK, MOVIE, SONG |
| `src/mediamates/data/StarterData.java` | Fresh editable list of 18 media objects |
| `src/mediamates/demo/Role1Demo.java` | Optional console demonstration |
| `src/mediamates/demo/ModelSelfTest.java` | Optional dependency-free model checks |
| `data/media.json` | Matching proposed JSON starter data |
| `docs/ROLE1_MODEL_CONTRACT.md` | Shared constructor, field, ID, duplicate, and data rules |

## Add to the existing group project

The paths above assume `src` is the project's Java source folder. If it uses
`src/main/java`, place the `mediamates` folder there instead. Keep the package
declarations unchanged. If the project is inside a subfolder of the repository,
use that project folder as the destination. Keep the group's build configuration,
Eclipse settings, `MainApp`, module descriptor, and main README.

Check any existing files with the same paths before merging. Agree on the
proposed interface in [the model contract](docs/ROLE1_MODEL_CONTRACT.md), especially
if teammates have already created model classes. No existing group source was
available when these files were prepared, so integrated behavior needs testing.

## Try the models

In Eclipse, run `mediamates.demo.Role1Demo` as a Java Application. It displays
the 18 items, duplicate examples, and an invalid edit being handled. Run
`mediamates.demo.ModelSelfTest` to check the models. Expected output:

```text
All 138 checks passed.
```

The demo does not open the group's JavaFX interface. Its changes are in memory.

## Use from another role

```java
import java.util.List;
import mediamates.data.StarterData;
import mediamates.model.Media;

List<Media> media = StarterData.createMedia();
String sampleMediaId = media.get(0).getId();
```

`StarterData.createMedia()` and `data/media.json` contain the same items. Choose
one seed source for the first run; load the saved data on later runs. Role 6
implements loading/saving. JSON still needs group/instructor approval.

Every item has an immutable ID. Link reviews to that ID. The manager/storage
layer enforces globally unique IDs. The duplicate helper flags matching title,
type, and creator while ignoring case and extra whitespace; the manager/GUI
can warn and offer Cancel/Continue. Same titles across different media types
are allowed.

The other roles implement media operations, reviews, recommendations, JavaFX
screens, and persistence using these models.
