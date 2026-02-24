package Utils;
import java.io.FileWriter;
import java.io.PrintWriter;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class logs {
    // Change this line in your Utils/logs.java
    private static final String LOG_FILE = "cucumber-test.log";

    public static void info(String message) {
        try (PrintWriter out = new PrintWriter(new FileWriter(LOG_FILE, true))) {
            String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
            out.println(timestamp + " [INFO] : " + message);
        } catch (Exception e) {
            System.err.println("Could not write to log file: " + e.getMessage());
        }
    }
}
