package mediamates.model;

/** A book's creator is its author. ISBN is optional and may be empty. */
public final class Book extends Media {
    private int pageCount;
    private String isbn;

    public Book(String id, String title, String creator, String genre,
            int releaseYear, int pageCount, String isbn) {
        super(id, title, creator, genre, releaseYear);
        this.pageCount = requirePositive(pageCount, "pageCount");
        this.isbn = optionalText(isbn);
    }

    public Book(String title, String creator, String genre, int releaseYear,
            int pageCount, String isbn) {
        super(title, creator, genre, releaseYear);
        this.pageCount = requirePositive(pageCount, "pageCount");
        this.isbn = optionalText(isbn);
    }

    @Override
    public MediaType getType() {
        return MediaType.BOOK;
    }

    public int getPageCount() {
        return pageCount;
    }

    public void setPageCount(int pageCount) {
        this.pageCount = requirePositive(pageCount, "pageCount");
    }

    public String getIsbn() {
        return isbn;
    }

    public void setIsbn(String isbn) {
        this.isbn = optionalText(isbn);
    }

    @Override
    public String toString() {
        return super.toString() + " | " + pageCount + " pages"
                + (isbn.isEmpty() ? "" : " | ISBN: " + isbn);
    }
}
