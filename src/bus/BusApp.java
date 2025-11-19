package bus;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.Scanner;

public class BusApp {

    static class DB {
        static Connection getConnection() throws Exception {
            return DriverManager.getConnection(
                "jdbc:mysql://localhost:3306/busdb",
                "root",
                "sanjana" // change to your MySQL password
            );
        }
    }

    // -------------------- ADD BUS --------------------
    static void addBus() {
        try (Connection con = DB.getConnection()) {
            Scanner sc = new Scanner(System.in);

            System.out.print("Route: ");
            String route = sc.nextLine();

            System.out.print("Departure Time: ");
            String time = sc.nextLine();

            System.out.print("Total Seats: ");
            int total = sc.nextInt();

            System.out.print("Ticket Price: ");
            double price = sc.nextDouble();

            String sql = "INSERT INTO buses(route, departure_time, total_seats, available_seats, price) VALUES (?,?,?,?,?)";

            PreparedStatement ps = con.prepareStatement(sql);
            ps.setString(1, route);
            ps.setString(2, time);
            ps.setInt(3, total);
            ps.setInt(4, total);
            ps.setDouble(5, price);

            ps.executeUpdate();
            System.out.println("✔ Bus added successfully!");

        } catch (Exception e) {
            System.out.println(e);
        }
    }

    // -------------------- VIEW BUSES --------------------
    static void viewBuses() {
        try (Connection con = DB.getConnection()) {
            String sql = "SELECT * FROM buses";
            PreparedStatement ps = con.prepareStatement(sql);
            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                System.out.println(
                    "ID: " + rs.getInt("id") +
                    ", Route: " + rs.getString("route") +
                    ", Time: " + rs.getString("departure_time") +
                    ", Seats: " + rs.getInt("available_seats") +
                    ", Price: " + rs.getDouble("price")
                );
            }

        } catch (Exception e) {
            System.out.println(e);
        }
    }

    // -------------------- BOOK TICKET --------------------
    static void bookTicket() {
        try (Connection con = DB.getConnection()) {
            Scanner sc = new Scanner(System.in);

            System.out.print("Enter Bus ID: ");
            int busId = sc.nextInt();
            sc.nextLine();

            System.out.print("Passenger Name: ");
            String name = sc.nextLine();

            System.out.print("Seats to Book: ");
            int seats = sc.nextInt();

            // check availability
            String check = "SELECT available_seats, price FROM buses WHERE id=?";
            PreparedStatement c = con.prepareStatement(check);
            c.setInt(1, busId);
            ResultSet rs = c.executeQuery();

            if (!rs.next()) {
                System.out.println("❌ Bus not found!");
                return;
            }

            int available = rs.getInt("available_seats");
            double price = rs.getDouble("price");

            if (seats > available) {
                System.out.println("❌ Not enough seats available!");
                return;
            }

            // book ticket
            String insert = "INSERT INTO tickets(bus_id, passenger_name, seats_booked, amount) VALUES (?,?,?,?)";
            PreparedStatement ps = con.prepareStatement(insert);
            ps.setInt(1, busId);
            ps.setString(2, name);
            ps.setInt(3, seats);
            ps.setDouble(4, seats * price); // total amount
            ps.executeUpdate();

            // update available seats
            String update = "UPDATE buses SET available_seats = available_seats - ? WHERE id=?";
            PreparedStatement u = con.prepareStatement(update);
            u.setInt(1, seats);
            u.setInt(2, busId);
            u.executeUpdate();

            System.out.println("✔ Ticket booked successfully!");

        } catch (Exception e) {
            System.out.println(e);
        }
    }

    // -------------------- CANCEL TICKET --------------------
    static void cancelTicket() {
        try (Connection con = DB.getConnection()) {
            Scanner sc = new Scanner(System.in);

            System.out.print("Enter Ticket ID: ");
            int ticketId = sc.nextInt();

            // fetch ticket
            String check = "SELECT bus_id, seats_booked FROM tickets WHERE ticket_id=?";
            PreparedStatement c = con.prepareStatement(check);
            c.setInt(1, ticketId);
            ResultSet rs = c.executeQuery();

            if (!rs.next()) {
                System.out.println("❌ Ticket not found!");
                return;
            }

            int busId = rs.getInt("bus_id");
            int seats = rs.getInt("seats_booked");

            // delete ticket
            String del = "DELETE FROM tickets WHERE ticket_id=?";
            PreparedStatement d = con.prepareStatement(del);
            d.setInt(1, ticketId);
            d.executeUpdate();

            // restore seats
            String update = "UPDATE buses SET available_seats = available_seats + ? WHERE id=?";
            PreparedStatement u = con.prepareStatement(update);
            u.setInt(1, seats);
            u.setInt(2, busId);
            u.executeUpdate();

            System.out.println("✔ Ticket cancelled successfully!");

        } catch (Exception e) {
            System.out.println(e);
        }
    }

    // -------------------- AVAILABLE BUSES --------------------
    static void availableBuses() {
        try (Connection con = DB.getConnection()) {
            String sql = "SELECT * FROM buses WHERE available_seats > 0";
            PreparedStatement ps = con.prepareStatement(sql);
            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                System.out.println(
                    "ID: " + rs.getInt("id") +
                    ", Route: " + rs.getString("route") +
                    ", Time: " + rs.getString("departure_time") +
                    ", Seats Left: " + rs.getInt("available_seats")
                );
            }

        } catch (Exception e) {
            System.out.println(e);
        }
    }

    // -------------------- TOTAL REVENUE --------------------
    static void totalRevenue() {
        try (Connection con = DB.getConnection()) {
            String sql = "SELECT SUM(amount) AS total FROM tickets";
            PreparedStatement ps = con.prepareStatement(sql);
            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                System.out.println("Total Revenue: Rs " + rs.getDouble("total"));
            }

        } catch (Exception e) {
            System.out.println(e);
        }
    }

    // -------------------- MAIN MENU --------------------
    public static void main(String[] args) {

        Scanner sc = new Scanner(System.in);

        while (true) {
            System.out.println("\n=== BUS RESERVATION MENU ===");
            System.out.println("1. Add Bus");
            System.out.println("2. View Buses");
            System.out.println("3. Book Ticket");
            System.out.println("4. Cancel Ticket");
            System.out.println("5. Available Buses");
            System.out.println("6. Total Revenue");
            System.out.println("7. Exit");

            System.out.print("Enter choice: ");
            int ch = sc.nextInt();

            switch (ch) {
                case 1: addBus(); break;
                case 2: viewBuses(); break;
                case 3: bookTicket(); break;
                case 4: cancelTicket(); break;
                case 5: availableBuses(); break;
                case 6: totalRevenue(); break;
                case 7: System.exit(0);
                default: System.out.println("Invalid choice");
            }
        }
    }
}
