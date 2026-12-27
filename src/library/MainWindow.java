package library;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.EventQueue;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.io.File;
import java.io.IOException;

import javax.swing.BorderFactory;
import javax.swing.DefaultListModel;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JFileChooser;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.filechooser.FileNameExtensionFilter;

public class MainWindow extends JFrame {
	private static final long serialVersionUID = 1L;
	private static final File DEFAULT_FILE = new File("library.csv");

	private final Library library;
	private final DefaultListModel<String> listModel;
	private final JList<String> bookList;

	private final JTextField titleField;
	private final JTextField authorField;
	private final JTextField pagesField;
	private final JCheckBox readCheckBox;
	private final JLabel statsLabel;

	private final JButton addButton;
	private final JButton toggleStatusButton;
	private final JButton deleteButton;
	private final JButton saveCsvButton;
	private final JButton loadCsvButton;

	public MainWindow() {
		this.library = new Library();
		this.listModel = new DefaultListModel<>();
		this.bookList = new JList<>(listModel);

		this.titleField = new JTextField();
		this.authorField = new JTextField();
		this.pagesField = new JTextField();
		this.readCheckBox = new JCheckBox("Mark as read");
		this.statsLabel = new JLabel();

		this.addButton = new JButton("Add Book");
		this.toggleStatusButton = new JButton("Toggle Read / Unread");
		this.deleteButton = new JButton("Delete Selected");
		this.saveCsvButton = new JButton("Save CSV");
		this.loadCsvButton = new JButton("Load CSV");

		configureWindow();
		placeComponents();
		bindEvents();
		loadDefaultFileQuietly();
		refreshView();
	}

	private void configureWindow() {
		setTitle("OOP1 - Personal Library and Reading Tracker");
		setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
		setMinimumSize(new Dimension(1080, 480));
		setLocationRelativeTo(null);
		setLayout(new BorderLayout(10, 10));
	}

	private void placeComponents() {
		JPanel formPanel = new JPanel(new GridLayout(4, 2, 8, 8));
		formPanel.setBorder(BorderFactory.createTitledBorder("Add New Book"));

		formPanel.add(new JLabel("Title:"));
		formPanel.add(titleField);

		formPanel.add(new JLabel("Author:"));
		formPanel.add(authorField);

		formPanel.add(new JLabel("Pages:"));
		formPanel.add(pagesField);

		formPanel.add(new JLabel("Status:"));
		formPanel.add(readCheckBox);

		JPanel addWrapper = new JPanel(new FlowLayout(FlowLayout.RIGHT));
		addWrapper.add(addButton);

		JPanel topPanel = new JPanel(new BorderLayout(5, 5));
		topPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 0, 10));
		topPanel.add(formPanel, BorderLayout.CENTER);
		topPanel.add(addWrapper, BorderLayout.SOUTH);

		bookList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
		JScrollPane scrollPane = new JScrollPane(bookList);
		scrollPane.setBorder(BorderFactory.createTitledBorder("Stored Books"));

		JPanel actionPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
		actionPanel.add(toggleStatusButton);
		actionPanel.add(deleteButton);
		actionPanel.add(saveCsvButton);
		actionPanel.add(loadCsvButton);

		JPanel bottomPanel = new JPanel(new BorderLayout(8, 4));
		bottomPanel.setBorder(BorderFactory.createEmptyBorder(0, 10, 10, 10));
		bottomPanel.add(actionPanel, BorderLayout.WEST);
		bottomPanel.add(statsLabel, BorderLayout.EAST);

		add(topPanel, BorderLayout.NORTH);
		add(scrollPane, BorderLayout.CENTER);
		add(bottomPanel, BorderLayout.SOUTH);

		getRootPane().setDefaultButton(addButton);
	}

	private void bindEvents() {
		addButton.addActionListener(new ActionListener() {
			@Override
			public void actionPerformed(ActionEvent e) {
				handleAddBook();
			}
		});

		toggleStatusButton.addActionListener(new ActionListener() {
			@Override
			public void actionPerformed(ActionEvent e) {
				handleToggleStatus();
			}
		});

		deleteButton.addActionListener(new ActionListener() {
			@Override
			public void actionPerformed(ActionEvent e) {
				handleDeleteBook();
			}
		});

		saveCsvButton.addActionListener(new ActionListener() {
			@Override
			public void actionPerformed(ActionEvent e) {
				handleSaveCsv();
			}
		});

		loadCsvButton.addActionListener(new ActionListener() {
			@Override
			public void actionPerformed(ActionEvent e) {
				handleLoadCsv();
			}
		});
	}

	private void loadDefaultFileQuietly() {
		if (DEFAULT_FILE.exists()) {
			try {
				library.loadFromCsv(DEFAULT_FILE);
			} catch (IOException ex) {
				// Ignore malformed default CSV on startup so the window still opens.
			}
		}
	}

	private void handleAddBook() {
		String title = titleField.getText().trim();
		String author = authorField.getText().trim();
		String pagesText = pagesField.getText().trim();

		if (title.isEmpty() || author.isEmpty()) {
			JOptionPane.showMessageDialog(this, "Please enter both title and author.",
					"Missing Information", JOptionPane.WARNING_MESSAGE);
			return;
		}

		int pageCount;
		try {
			pageCount = Integer.parseInt(pagesText);
			if (pageCount <= 0) {
				JOptionPane.showMessageDialog(this, "Page count must be a positive integer.",
						"Invalid Value", JOptionPane.WARNING_MESSAGE);
				return;
			}
		} catch (NumberFormatException ex) {
			JOptionPane.showMessageDialog(this, "Please enter a valid integer for page count.",
					"Invalid Input", JOptionPane.ERROR_MESSAGE);
			return;
		}

		Book newBook = new Book(title, author, pageCount, readCheckBox.isSelected());
		library.addBook(newBook);

		titleField.setText("");
		authorField.setText("");
		pagesField.setText("");
		readCheckBox.setSelected(false);
		titleField.requestFocusInWindow();

		refreshView();
	}

	private void handleToggleStatus() {
		int selectedIndex = bookList.getSelectedIndex();
		if (selectedIndex < 0) {
			JOptionPane.showMessageDialog(this, "Please select a book from the list.",
					"No Selection", JOptionPane.INFORMATION_MESSAGE);
			return;
		}

		if (library.toggleReadStatus(selectedIndex)) {
			refreshView();
			bookList.setSelectedIndex(selectedIndex);
		}
	}

	private void handleDeleteBook() {
		int selectedIndex = bookList.getSelectedIndex();
		if (selectedIndex < 0) {
			JOptionPane.showMessageDialog(this, "Please select a book to delete.",
					"No Selection", JOptionPane.INFORMATION_MESSAGE);
			return;
		}

		if (library.removeBook(selectedIndex)) {
			refreshView();
		}
	}

	private void handleSaveCsv() {
		JFileChooser chooser = new JFileChooser();
		chooser.setSelectedFile(DEFAULT_FILE);
		chooser.setFileFilter(new FileNameExtensionFilter("CSV Files (*.csv)", "csv"));

		int result = chooser.showSaveDialog(this);
		if (result != JFileChooser.APPROVE_OPTION) {
			return;
		}

		File target = chooser.getSelectedFile();
		if (!target.getName().toLowerCase().endsWith(".csv")) {
			target = new File(target.getParentFile(), target.getName() + ".csv");
		}

		try {
			library.saveToCsv(target);
			JOptionPane.showMessageDialog(this, "Library saved to CSV: " + target.getName(),
					"Save Successful", JOptionPane.INFORMATION_MESSAGE);
		} catch (IOException ex) {
			JOptionPane.showMessageDialog(this, "Failed to save CSV: " + ex.getMessage(),
					"Error", JOptionPane.ERROR_MESSAGE);
		}
	}

	private void handleLoadCsv() {
		JFileChooser chooser = new JFileChooser();
		chooser.setFileFilter(new FileNameExtensionFilter("CSV Files (*.csv)", "csv"));

		int result = chooser.showOpenDialog(this);
		if (result != JFileChooser.APPROVE_OPTION) {
			return;
		}

		File source = chooser.getSelectedFile();
		try {
			int count = library.loadFromCsv(source);
			refreshView();
			JOptionPane.showMessageDialog(this, count + " books loaded from CSV.",
					"Load Successful", JOptionPane.INFORMATION_MESSAGE);
		} catch (IOException ex) {
			JOptionPane.showMessageDialog(this, "Failed to load CSV: " + ex.getMessage(),
					"Error", JOptionPane.ERROR_MESSAGE);
		}
	}

	private void refreshView() {
		listModel.clear();
		for (Book book : library.getBooks()) {
			listModel.addElement(book.summaryLine());
		}

		statsLabel.setText(String.format(
				"Total: %d books | Read: %d | Total Pages: %d",
				library.getTotalBookCount(),
				library.getReadBookCount(),
				library.getTotalPageCount()));
	}

	public static void main(String[] args) {
		EventQueue.invokeLater(new Runnable() {
			@Override
			public void run() {
				MainWindow window = new MainWindow();
				window.setVisible(true);
			}
		});
	}
}
