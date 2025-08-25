package ro.mpp2025.persistance.repository.jdbc;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import ro.mpp2025.domain.Trip;
import ro.mpp2025.persistance.repository.ITripRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.sql.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Properties;


@Component
public class TripDBRepository implements ITripRepository{
    private final JdbcUtils dbUtils;
    private static final Logger logger = LogManager.getLogger(TripDBRepository.class);


    @Autowired
    public TripDBRepository(Properties props) {
        logger.info("Initializing TripDBRepository with properties: {}", props);
        dbUtils = new JdbcUtils(props);
    }

    @Override
    public Trip findOne(Long id) {
        logger.traceEntry("Finding trip with ID {}", id);
        Connection con = dbUtils.getConnection();
        try (PreparedStatement stmt = con.prepareStatement("SELECT * FROM trips WHERE id = ?")) {
            stmt.setLong(1, id);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                Trip trip = extractTripFromResultSet(rs);
                logger.traceExit(trip);
                return trip;
            }
        } catch (SQLException e) {
            logger.error("Error finding trip", e);
        }
        return null;
    }

    @Override
    public Iterable<Trip> findAll() {
        logger.traceEntry("Finding all trips");
        Connection con = dbUtils.getConnection();
        List<Trip> trips = new ArrayList<>();
        try (PreparedStatement stmt = con.prepareStatement("SELECT * FROM trips");
             ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                Trip trip = extractTripFromResultSet(rs);
                trips.add(trip);
            }
        } catch (SQLException e) {
            logger.error("Error retrieving trips", e);
        }
        return trips;
    }

    @Override
    public boolean save(Trip trip) {
        logger.traceEntry("Saving trip {}", trip);
        Connection con = dbUtils.getConnection();
        try (PreparedStatement stmt = con.prepareStatement(
                "INSERT INTO trips (touristAttraction, transportCompany, departureTime, price, availableSeats) VALUES (?, ?, ?, ?, ?)",
                Statement.RETURN_GENERATED_KEYS)) {

            stmt.setString(1, trip.getTouristAttraction());
            stmt.setString(2, trip.getTransportCompany());
            stmt.setString(3, trip.getDepartureTime().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));
            stmt.setDouble(4, trip.getPrice());
            stmt.setInt(5, trip.getAvailableSeats());

            int rowsInserted = stmt.executeUpdate();
            if (rowsInserted > 0) {
                ResultSet generatedKeys = stmt.getGeneratedKeys();
                if (generatedKeys.next()) {
                    trip.setId(generatedKeys.getLong(1));
                }
                return true;
            }
        } catch (SQLException e) {
            logger.error("Error saving trip", e);
        }
        return false;
    }

    @Override
    public boolean delete(Long id) {
        logger.traceEntry("Deleting trip with id {}", id);
        Connection con = dbUtils.getConnection();
        try (PreparedStatement stmt = con.prepareStatement("DELETE FROM trips WHERE id = ?")) {
            stmt.setLong(1, id);
            int rowsDeleted = stmt.executeUpdate();
            return rowsDeleted > 0;
        } catch (SQLException e) {
            logger.error("Error deleting trip", e);
        }
        return false;
    }

    @Override
    public boolean update(Trip trip) {
        logger.traceEntry("Updating trip {}", trip);
        Connection con = dbUtils.getConnection();
        try (PreparedStatement stmt = con.prepareStatement(
                "UPDATE trips SET touristAttraction = ?, transportCompany = ?, departureTime = ?, price = ?, availableSeats = ? WHERE id = ?")) {

            stmt.setString(1, trip.getTouristAttraction());
            stmt.setString(2, trip.getTransportCompany());
            stmt.setString(3, trip.getDepartureTime().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));
            stmt.setDouble(4, trip.getPrice());
            stmt.setInt(5, trip.getAvailableSeats());
            stmt.setLong(6, trip.getId());

            int rowsUpdated = stmt.executeUpdate();
            return rowsUpdated > 0;
        } catch (SQLException e) {
            logger.error("Error updating trip", e);
        }
        return false;
    }

    @Override
    public Iterable<Trip> findTripsByObjectiveDateAndTimeRange(String objective, LocalDate departureDate, int startHour, int endHour) {
        logger.info("Finding trips for objective '{}' on '{}' between {} and {}", objective, departureDate, startHour, endHour);

        Connection con = dbUtils.getConnection();
        List<Trip> trips = new ArrayList<>();
        String sql = "SELECT * FROM trips WHERE touristAttraction = ? " +
                "AND substr(departureTime, 1, 10) = ? " +
                "AND CAST(substr(departureTime, 12, 2) AS INTEGER) BETWEEN ? AND ?";

        try (PreparedStatement stmt = con.prepareStatement(sql)) {
            stmt.setString(1, objective);
            stmt.setString(2, departureDate.toString());
            stmt.setInt(3, startHour);
            stmt.setInt(4, endHour);

            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                Trip trip = extractTripFromResultSet(rs);
                trips.add(trip);
            }
        } catch (SQLException e) {
            logger.error("Error finding trips", e);
        }
        return trips;
    }

    private Trip extractTripFromResultSet(ResultSet rs) throws SQLException {
        LocalDateTime departureTime = LocalDateTime.parse(rs.getString("departureTime"), DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
        Trip trip = new Trip(
                rs.getString("touristAttraction"),
                rs.getString("transportCompany"),
                departureTime,
                rs.getDouble("price"),
                rs.getInt("availableSeats")
        );
        trip.setId(rs.getLong("id"));
        return trip;
    }
}
