
import csv
import json
from pathlib import Path

# Define the project directory.
project_dir = Path(__file__).resolve().parent.parent

# Define the input and output files.
input_file = project_dir / "scripts" / "dataset.csv"
output_file = project_dir / "data" / "songs.json"


# Converts an individual CSV record into a song dictionary.
def convert_song(row):

    return {
        "sourceIndex": int(row[""]),
        "mediaId": "SONG_" + row["track_id"],
        "trackId": row["track_id"],
        "artists": row["artists"].split(";"),
        "albumName": row["album_name"],
        "title": row["track_name"],
        "popularity": int(row["popularity"]),
        "durationMs": int(row["duration_ms"]),
        "explicit": row["explicit"].lower() == "true",
        "danceability": float(row["danceability"]),
        "energy": float(row["energy"]),
        "key": int(row["key"]),
        "loudness": float(row["loudness"]),
        "mode": int(row["mode"]),
        "speechiness": float(row["speechiness"]),
        "acousticness": float(row["acousticness"]),
        "instrumentalness": float(row["instrumentalness"]),
        "liveness": float(row["liveness"]),
        "valence": float(row["valence"]),
        "tempo": float(row["tempo"]),
        "timeSignature": int(row["time_signature"]),
        "genres": [row["track_genre"]]
    }


# Creates an empty list to store songs.
songs = []

# Opens and reads the CSV dataset.
with open(input_file, "r", encoding="utf-8", newline="") as file:

    reader = csv.DictReader(file)

    # Converts every row in the CSV.
    for row in reader:
        song = convert_song(row)
        songs.append(song)


# Displays the total number of converted records.
print("Total records converted:", len(songs))

# Displays the first converted song.
print(json.dumps(songs[0], indent=4, ensure_ascii=False))

# Identify unique Spotify track IDs.
unique_tracks = set()

for song in songs:
    unique_tracks.add(song["trackId"])

# Calculate duplicate records.
total_records = len(songs)
unique_records = len(unique_tracks)
duplicate_records = total_records - unique_records

print("\nDataset Analysis")
print("------------------------------")
print("Total records:", total_records)
print("Unique tracks:", unique_records)
print("Duplicate records:", duplicate_records)

# Group songs by their Spotify track ID.
track_groups = {}

for song in songs:
    track_id = song["trackId"]

    if track_id not in track_groups:
        track_groups[track_id] = []

    track_groups[track_id].append(song)


# Count conflicting attributes between repeated tracks.
conflicts = {}

for track_id, records in track_groups.items():

    if len(records) > 1:

        first_record = records[0]

        for attribute in first_record:

            if any(
                record[attribute] != first_record[attribute]
                for record in records
            ):
                conflicts[attribute] = conflicts.get(attribute, 0) + 1


# Display the results.
print("\nAttribute Conflict Analysis")
print("------------------------------")

for attribute, count in conflicts.items():
    print(f"{attribute}: {count}")

    # Creates a list for consolidated songs.
consolidated_songs = []

# Processes each group of matching track IDs.
for track_id, records in track_groups.items():

    # Copies the first record as our base song.
    song = records[0].copy()

    # Preserves all original source indices.
    song["sourceIndices"] = [
        record["sourceIndex"] for record in records
    ]

    # Removes the original singular index.
    del song["sourceIndex"]

    # Preserves all unique popularity scores.
    song["popularity"] = sorted({
        record["popularity"] for record in records
    })

    # Preserves all unique genres.
    song["genres"] = sorted({
        genre
        for record in records
        for genre in record["genres"]
    })

    # Preserves the original relationships between values.
    song["sourceRecords"] = [
        {
            "sourceIndex": record["sourceIndex"],
            "popularity": record["popularity"],
            "genres": record["genres"]
        }
        for record in records
    ]

    # Adds the consolidated song to our list.
    consolidated_songs.append(song)


print("\nConsolidation Results")
print("------------------------------")
print("Original records:", len(songs))
print("Consolidated songs:", len(consolidated_songs))

# Validate consolidated data.

preserved_records = sum(
    len(song["sourceRecords"])
    for song in consolidated_songs
)

unique_media_ids = {
    song["mediaId"]
    for song in consolidated_songs
}

original_genres = {
    genre
    for song in songs
    for genre in song["genres"]
}

consolidated_genres = {
    genre
    for song in consolidated_songs
    for genre in song["genres"]
}

# Validate genres and popularity for each individual track.
attribute_errors = 0

for song in consolidated_songs:

    records = track_groups[song["trackId"]]

    expected_popularity = {
        record["popularity"] for record in records
    }

    expected_genres = {
        genre
        for record in records
        for genre in record["genres"]
    }

    if (
        set(song["popularity"]) != expected_popularity
        or set(song["genres"]) != expected_genres
    ):
        attribute_errors += 1


# Identify incomplete songs.
incomplete_songs = []

for song in consolidated_songs:

    if (
        not song["title"].strip()
        or not any(artist.strip() for artist in song["artists"])
        or not song["albumName"].strip()
        or song["durationMs"] <= 0
        or not song["trackId"].strip()
    ):
        incomplete_songs.append(song)


# Display validation results.
print("\nData Validation")
print("------------------------------")
print("Original records:", len(songs))
print("Preserved records:", preserved_records)
print("Unique media IDs:", len(unique_media_ids))
print("Original genres:", len(original_genres))
print("Consolidated genres:", len(consolidated_genres))
print("Attribute errors:", attribute_errors)
print("Incomplete songs:", len(incomplete_songs))

# Display any incomplete songs.
for song in incomplete_songs:
    print(json.dumps(song, indent=4, ensure_ascii=False))

    # Identify incomplete songs by media ID.
incomplete_ids = {
    song["mediaId"]
    for song in incomplete_songs
}

# Remove incomplete songs from the consolidated dataset.
consolidated_songs = [
    song for song in consolidated_songs
    if song["mediaId"] not in incomplete_ids
]

print("\nData Cleaning")
print("------------------------------")
print("Incomplete songs removed:", len(incomplete_ids))
print("Final song count:", len(consolidated_songs))

# Write one song per line inside a JSON array.
with open(output_file, "w", encoding="utf-8") as file:

    file.write("[\n")

    for index, song in enumerate(consolidated_songs):

        if index > 0:
            file.write(",\n")

        json.dump(
            song,
            file,
            separators=(",", ":"),
            ensure_ascii=False,
            allow_nan=False
        )

    file.write("\n]\n")

# Calculate the JSON file size.
file_size_mb = output_file.stat().st_size / (1024 ** 2)

print("\nJSON Generation")
print("------------------------------")
print("File created:", output_file)
print("Songs exported:", len(consolidated_songs))
print(f"File size: {file_size_mb:.2f} MiB")

# Read the generated JSON file back into Python.
with open(output_file, "r", encoding="utf-8") as file:
    loaded_songs = json.load(file)

# Verify that the exported data matches the original data.
data_matches = loaded_songs == consolidated_songs

# Verify unique media IDs.
loaded_ids = {
    song["mediaId"] for song in loaded_songs
}

# Count preserved source records.
loaded_source_records = sum(
    len(song["sourceRecords"])
    for song in loaded_songs
)

print("\nJSON File Verification")
print("------------------------------")
print("Songs loaded:", len(loaded_songs))
print("Unique media IDs:", len(loaded_ids))
print("Preserved source records:", loaded_source_records)
print("Data matches:", data_matches)
print("Verification successful:", (
    data_matches
    and len(loaded_ids) == len(loaded_songs)
))