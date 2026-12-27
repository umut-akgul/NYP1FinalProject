package library;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

public class Library {
	private static final String CSV_HEADER = "title,author,pageCount,read";
	private List<Book> books;

	public Library() {
		this.books = new ArrayList<>();
	}

	public boolean addBook(Book book) {
		if (book == null) {
			return false;
		}
		books.add(book);
		return true;
	}

	public boolean removeBook(int index) {
		if (index < 0 || index >= books.size()) {
			return false;
		}
		books.remove(index);
		return true;
	}

	public boolean toggleReadStatus(int index) {
		if (index < 0 || index >= books.size()) {
			return false;
		}
		Book target = books.get(index);
		target.setRead(!target.isRead());
		return true;
	}

	public void saveToCsv(File file) throws IOException {
		if (file == null) {
			throw new IOException("Target CSV file was not selected.");
		}

		try (BufferedWriter writer = new BufferedWriter(
				new OutputStreamWriter(new FileOutputStream(file), StandardCharsets.UTF_8))) {
			writer.write(CSV_HEADER);
			writer.newLine();

			for (Book book : books) {
				String line = escapeCsv(book.getTitle()) + ","
						+ escapeCsv(book.getAuthor()) + ","
						+ book.getPageCount() + ","
						+ book.isRead();
				writer.write(line);
				writer.newLine();
			}
		}
	}

	public int loadFromCsv(File file) throws IOException {
		if (file == null || !file.exists()) {
			throw new IOException("CSV file not found.");
		}

		List<Book> loadedBooks = new ArrayList<>();
		try (BufferedReader reader = new BufferedReader(
				new InputStreamReader(new FileInputStream(file), StandardCharsets.UTF_8))) {
			String line;
			boolean firstLine = true;

			while ((line = reader.readLine()) != null) {
				if (line.trim().isEmpty()) {
					continue;
				}
				if (firstLine) {
					firstLine = false;
					if (line.trim().equalsIgnoreCase(CSV_HEADER)) {
						continue;
					}
				}

				List<String> fields = parseCsvLine(line);
				if (fields.size() < 4) {
					throw new IOException("Malformed CSV line: " + line);
				}

				String title = fields.get(0).trim();
				String author = fields.get(1).trim();
				int pageCount = Integer.parseInt(fields.get(2).trim());
				boolean read = Boolean.parseBoolean(fields.get(3).trim());
				loadedBooks.add(new Book(title, author, pageCount, read));
			}
		} catch (NumberFormatException ex) {
			throw new IOException("Invalid page count in CSV file.", ex);
		}

		this.books = loadedBooks;
		return this.books.size();
	}

	private String escapeCsv(String value) {
		if (value == null) {
			return "\"\"";
		}
		String sanitized = value.replace("\r", " ").replace("\n", " ");
		boolean needsQuotes = sanitized.contains(",") || sanitized.contains("\"");
		String escaped = sanitized.replace("\"", "\"\"");
		return needsQuotes ? "\"" + escaped + "\"" : escaped;
	}

	private List<String> parseCsvLine(String line) throws IOException {
		List<String> fields = new ArrayList<>();
		StringBuilder current = new StringBuilder();
		boolean inQuotes = false;

		for (int i = 0; i < line.length(); i++) {
			char ch = line.charAt(i);
			if (ch == '"') {
				if (inQuotes && i + 1 < line.length() && line.charAt(i + 1) == '"') {
					current.append('"');
					i++;
				} else {
					inQuotes = !inQuotes;
				}
			} else if (ch == ',' && !inQuotes) {
				fields.add(current.toString());
				current.setLength(0);
			} else {
				current.append(ch);
			}
		}

		if (inQuotes) {
			throw new IOException("Unterminated quote in CSV line: " + line);
		}
		fields.add(current.toString());
		return fields;
	}

	public int getTotalBookCount() {
		return books.size();
	}

	public int getReadBookCount() {
		int count = 0;
		for (Book book : books) {
			if (book.isRead()) {
				count++;
			}
		}
		return count;
	}

	public int getTotalPageCount() {
		int total = 0;
		for (Book book : books) {
			total += book.getPageCount();
		}
		return total;
	}

	public List<Book> getBooks() {
		return books;
	}
}
