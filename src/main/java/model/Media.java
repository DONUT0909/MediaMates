package model;

import java.util.List;

public interface Media {

    String getMediaId();

    String getTitle();

    List<String> getGenres();

    MediaType getType();
}