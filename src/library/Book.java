package library;

public class Book {
	private String title;
	private String author;
	private int pageCount;
	private boolean read;

	public Book(String title, String author, int pageCount, boolean read) {
		this.title = title == null ? "" : title.trim();
		this.author = author == null ? "" : author.trim();
		setPageCount(pageCount);
		this.read = read;
	}

	public String getTitle() {
		return title;
	}

	public void setTitle(String title) {
		if (title != null && !title.trim().isEmpty()) {
			this.title = title.trim();
		}
	}

	public String getAuthor() {
		return author;
	}

	public void setAuthor(String author) {
		if (author != null && !author.trim().isEmpty()) {
			this.author = author.trim();
		}
	}

	public int getPageCount() {
		return pageCount;
	}

	public void setPageCount(int pageCount) {
		if (pageCount > 0) {
			this.pageCount = pageCount;
		} else {
			this.pageCount = 1;
		}
	}

	public boolean isRead() {
		return read;
	}

	public void setRead(boolean read) {
		this.read = read;
	}

	public String summaryLine() {
		String status = read ? "Read" : "Unread";
		return title + " - " + author + " (" + pageCount + " pp.) [" + status + "]";
	}
}
