import java.io.*;
import java.util.*;

public class LibraryBookTracker {

    public static void main(String[] args) {
        try {
            // Check arguments count
            if (args.length < 2) {
                throw new InsufficientArgumentsException("Error: Insufficient arguments.");
            }

            String fileName = args[0];
            String operation = args[1];

            // Validate file extension
            if (!fileName.toLowerCase().endsWith(".txt")) {
                throw new InvalidFileNameException("Error: First argument must end with .txt");
            }

            // Prepare file and directories automatically
            File file = new File(fileName);
            if (file.getParentFile() != null)
                file.getParentFile().mkdirs();
            if (!file.exists())
                file.createNewFile();

            // Load catalog from file
            List<Book> catalog = new ArrayList<>();
            try (Scanner fileScanner = new Scanner(file)) {
                while (fileScanner.hasNextLine()) {
                    String line = fileScanner.nextLine();
                    if (line.trim().isEmpty())
                        continue;
                    try {
                        catalog.add(parseLine(line));
                    } catch (MalformedBookEntryException e) {
                        logError(fileName, e.getMessage());
                    }
                }
            }

            // Decide which operation to run
            if (operation.contains(":")) {
                // Add new book if it matches the record format
                addNewBook(fileName, catalog, operation);
            } else if (operation.length() == 13 && operation.matches("\\d+")) {
                // Search by ISBN if exactly 13 digits
                searchByIsbn(catalog, operation);
            } else { // Otherwise, treat it as a title keyword search
                searchByTitle(catalog, operation);
            }

        } catch (BookCatalogException e) {
            System.out.println(e.getMessage());
        } catch (Exception e) {
            System.err.println("An unexpected error occurred: " + e.getMessage());
        }
    }

    // Keyword search function
    private static void searchByTitle(List<Book> catalog, String keyword) {
        System.out.printf("%-30s | %-20s | %-13s | %-5s%n", "Title", "Author", "ISBN", "Copies");
        System.out.println("-------------------------------------------------------------------------------");
        for (Book b : catalog) {
            if (b.getTitle().toLowerCase().contains(keyword.toLowerCase())) {
                String[] p = b.toString().split(":");
                System.out.printf("%-30s | %-20s | %-13s | %-5s%n", p[0], p[1], p[2], p[3]);
            }
        }
    }

    // ISBN search function
    private static void searchByIsbn(List<Book> catalog, String isbn) throws DuplicateISBNException {
        List<Book> results = new ArrayList<>();
        for (Book b : catalog) {
            if (b.getIsbn().equals(isbn))
                results.add(b);
        }
        if (results.size() > 1) {
            throw new DuplicateISBNException("Error: Multiple books found with ISBN " + isbn);
        } else if (results.size() == 1) {
            System.out.println(results.get(0));
        } else {
            System.out.println("No book found with ISBN: " + isbn);
        }
    }

    // Function to add a book and keep the file sorted
    private static void addNewBook(String fileName, List<Book> catalog, String record)
            throws MalformedBookEntryException, IOException {
        Book newBook = parseLine(record);
        catalog.add(newBook);
        Collections.sort(catalog); // Sort alphabetically by title
        try (PrintWriter out = new PrintWriter(new FileWriter(fileName))) {
            for (Book b : catalog) {
                out.println(b);
            }
        }
        System.out.println("Added: " + newBook);
    }

    // Parsing and data validation function
    private static Book parseLine(String line) throws MalformedBookEntryException {
        String[] parts = line.split(":");
        if (parts.length != 4) {
            throw new MalformedBookEntryException("Invalid format: " + line);
        }
        String title = parts[0].trim();
        String author = parts[1].trim();
        String isbn = parts[2].trim();
        String copiesStr = parts[3].trim();

        // Validate basic fields constraints
        if (title.isEmpty() || author.isEmpty() || isbn.length() != 13 || !isbn.matches("\\d+")) {
            throw new MalformedBookEntryException("Validation failed for: " + line);
        }
        try {
            int copies = Integer.parseInt(copiesStr);
            if (copies <= 0)
                throw new Exception();
            return new Book(title, author, isbn, copies);
        } catch (Exception e) {
            throw new MalformedBookEntryException("Invalid copies number: " + copiesStr);
        }
    }

    // Error logging function
    private static void logError(String fileName, String message) {
        File catalogFile = new File(fileName);
        String logPath = catalogFile.getParent() != null ? catalogFile.getParent() + "/errors.log" : "errors.log";
        try (PrintWriter out = new PrintWriter(new FileWriter(logPath, true))) {
            out.println(new Date() + " - Error: " + message);
        } catch (IOException e) {
            System.err.println("Critical: Could not write to log file.");
        }
    }
}
