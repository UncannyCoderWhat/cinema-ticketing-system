package cinematicketing;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

public class DatabaseManager {

    private static final String URL =
        "jdbc:mysql://localhost:3307/cinema_db?useSSL=false&serverTimezone=UTC";
    private static final String USER = "root";   
    private static final String PASSWORD = "";      
    public static void saveBooking(
            String bookingNo,
            String name,
            String contact,
            String movie,
            String date,
            String time,
            String cinema,
            String seats,
            String food,
            int total
    ) {
        String sql = """
            INSERT INTO bookings
            (booking_no, customer_name, contact_no, movie,
             date, time, cinema, seats, food, total)
            VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
        """;

        try (Connection conn = DriverManager.getConnection(URL, USER, PASSWORD);
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, bookingNo);
            ps.setString(2, name);
            ps.setString(3, contact);
            ps.setString(4, movie);
            ps.setString(5, date);
            ps.setString(6, time);
            ps.setString(7, cinema);
            ps.setString(8, seats);
            ps.setString(9, food);
            ps.setInt(10, total);

            ps.executeUpdate();
            System.out.println("✅ Booking saved to database.");
            
            // Display recent bookings after saving
            displayBookings();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    
    public static void displayBookings() {
        String sql = "SELECT * FROM bookings ORDER BY id DESC LIMIT 10";
        
        try (Connection conn = DriverManager.getConnection(URL, USER, PASSWORD);
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            
            System.out.println("\n" + "=".repeat(120));
            System.out.println("=== RECENT BOOKINGS ===");
            System.out.println("=".repeat(120));
            System.out.printf("%-15s %-20s %-15s %-25s %-15s %-20s %-20s %-10s%n", 
                "Booking No", "Name", "Contact", "Movie", "Date", "Seats", "Food", "Total");
            System.out.println("-".repeat(120));
            
            while (rs.next()) {
                System.out.printf("%-15s %-20s %-15s %-25s %-15s %-20s %-20s %-10d%n",
                    rs.getString("booking_no"),
                    rs.getString("customer_name"),
                    rs.getString("contact_no"),
                    rs.getString("movie"),
                    rs.getString("date"),
                    rs.getString("seats"),      
                    rs.getString("food"),       
                    rs.getInt("total")
                );
            }
            System.out.println("=".repeat(120) + "\n");
            
        } catch (Exception e) {
            System.err.println("❌ Error displaying bookings:");
            e.printStackTrace();
        }
    }
}