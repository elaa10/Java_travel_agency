package ro.mpp2025.persistance.repository.jdbc;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import ro.mpp2025.domain.Reservation;
import ro.mpp2025.domain.Trip;
import ro.mpp2025.persistance.repository.IRepository;
import ro.mpp2025.persistance.repository.IReservationRepository;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Properties;

public class ReservationDBRepository implements IReservationRepository {
    private final JdbcUtils dbUtils;
    private static final Logger logger = LogManager.getLogger(ReservationDBRepository.class);
    private final IRepository<Long, Trip> tripRepository;

    public ReservationDBRepository(Properties props, IRepository<Long, Trip> tripRepository) {
        logger.info("Initializing ReservationDatabaseRepository with properties: {}", props);
        dbUtils = new JdbcUtils(props);
        this.tripRepository = tripRepository;
    }

    @Override
    public Reservation findOne(Long id) {
        logger.traceEntry("Finding reservation with ID {}", id);
        Connection con = dbUtils.getConnection();
        try (PreparedStatement stmt = con.prepareStatement("SELECT * FROM reservations WHERE id = ?")) {
            stmt.setLong(1, id);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                Long tripId = rs.getLong("trip");
                Trip trip = tripRepository.findOne(tripId);
                Reservation reservation = new Reservation(
                        rs.getString("clientName"),
                        rs.getString("clientPhone"),
                        rs.getInt("ticketCount"),
                        trip
                );
                reservation.setId(rs.getLong("id"));
                return reservation;
            }
        } catch (SQLException e) {
            logger.error("Error finding reservation", e);
        }
        return null;
    }

    @Override
    public Iterable<Reservation> findAll() {
        logger.traceEntry("Finding all reservations");
        Connection con = dbUtils.getConnection();
        List<Reservation> reservations = new ArrayList<>();
        try (PreparedStatement stmt = con.prepareStatement("SELECT * FROM reservations"); ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                Long tripId = rs.getLong("trip");
                Trip trip = tripRepository.findOne(tripId);
                Reservation reservation = new Reservation(
                        rs.getString("clientName"),
                        rs.getString("clientPhone"),
                        rs.getInt("ticketCount"),
                        trip
                );
                reservation.setId(rs.getLong("id"));
                reservations.add(reservation);
            }
        } catch (SQLException e) {
            logger.error("Error retrieving reservations", e);
        }
        return reservations;
    }

    @Override
    public boolean save(Reservation reservation) {
        logger.traceEntry("Saving reservation {}", reservation);
        Connection con = dbUtils.getConnection();
        try (PreparedStatement stmt = con.prepareStatement(
                "INSERT INTO reservations (clientName, clientPhone, ticketCount, trip) VALUES (?, ?, ?, ?)",
                Statement.RETURN_GENERATED_KEYS)) {

            stmt.setString(1, reservation.getClientName());
            stmt.setString(2, reservation.getClientPhone());
            stmt.setInt(3, reservation.getTicketCount());
            stmt.setLong(4, reservation.getTrip().getId());

            int rowsInserted = stmt.executeUpdate();
            if (rowsInserted > 0) {
                ResultSet generatedKeys = stmt.getGeneratedKeys();
                if (generatedKeys.next()) {
                    reservation.setId(generatedKeys.getLong(1));
                }
                return true;
            }
        } catch (SQLException e) {
            logger.error("Error saving reservation", e);
        }
        return false;
    }

    @Override
    public boolean delete(Long id) {
        logger.traceEntry("Deleting reservation with id {}", id);
        Connection con = dbUtils.getConnection();
        try (PreparedStatement stmt = con.prepareStatement("DELETE FROM reservations WHERE id = ?")) {
            stmt.setLong(1, id);
            int rowsDeleted = stmt.executeUpdate();
            return rowsDeleted > 0;
        } catch (SQLException e) {
            logger.error("Error deleting reservation", e);
        }
        return false;
    }

    @Override
    public boolean update(Reservation reservation) {
        logger.traceEntry("Updating reservation {}", reservation);
        Connection con = dbUtils.getConnection();
        try (PreparedStatement stmt = con.prepareStatement(
                "UPDATE reservations SET clientName = ?, clientPhone = ?, ticketCount = ?, trip = ? WHERE id = ?")) {

            stmt.setString(1, reservation.getClientName());
            stmt.setString(2, reservation.getClientPhone());
            stmt.setInt(3, reservation.getTicketCount());
            stmt.setLong(4, reservation.getTrip().getId());
            stmt.setLong(5, reservation.getId());

            int rowsUpdated = stmt.executeUpdate();
            return rowsUpdated > 0;
        } catch (SQLException e) {
            logger.error("Error updating reservation", e);
        }
        return false;
    }
}
