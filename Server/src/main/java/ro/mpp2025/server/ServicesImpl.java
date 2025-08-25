package ro.mpp2025.server;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import ro.mpp2025.domain.Reservation;
import ro.mpp2025.domain.SoftUser;
import ro.mpp2025.domain.Trip;
import ro.mpp2025.persistance.repository.IReservationRepository;
import ro.mpp2025.persistance.repository.ISoftUserRepository;
import ro.mpp2025.persistance.repository.ITripRepository;
import ro.mpp2025.services.IObserver;
import ro.mpp2025.services.IService;
import ro.mpp2025.services.MyException;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

public class ServicesImpl implements IService {

    private final ISoftUserRepository softUserRepo;
    private final ITripRepository tripRepo;
    private final IReservationRepository reservationRepo;
    private final Map<Long, IObserver> loggedSoftUsers;

    private static final Logger logger = LogManager.getLogger(ServicesImpl.class);

    public ServicesImpl(ISoftUserRepository softUserRepository, ITripRepository tripRepository, IReservationRepository reservationRepo) {
        this.softUserRepo = softUserRepository;
        this.tripRepo = tripRepository;
        this.reservationRepo = reservationRepo;
        loggedSoftUsers = new ConcurrentHashMap<>();
    }

    //--------------------SOFT USER

    @Override
    public synchronized SoftUser login(SoftUser softUser, IObserver softUserObserver) throws MyException {
        SoftUser loginUser = softUserRepo.findByUsernameAndPassword(softUser.getUsername(), softUser.getPassword());

        if (loginUser != null) {
            if (loggedSoftUsers.get(loginUser.getId()) != null) {
                throw new MyException("User already logged in.");
            }
            loggedSoftUsers.put(loginUser.getId(), softUserObserver);
            logger.info("User logged in: " + loginUser.getUsername());
        } else
            throw new MyException("Authentication failed.");
        return loginUser;
    }


    @Override
    public synchronized void logout(SoftUser softUser,  IObserver softUserObserver) throws MyException {
        IObserver localUser= loggedSoftUsers.remove(softUser.getId());
        if (localUser==null)
            throw new MyException("User "+softUser.getId()+" is not logged in.");
    }

    //--------------------TRIP

    @Override
    public synchronized Iterable<Trip> getAllTrips() {
        return tripRepo.findAll();
    }


    @Override
    public synchronized Iterable<Trip> searchTripsByObjectiveAndTime(String objective, LocalDate date, int startHour, int endHour) {
        return tripRepo.findTripsByObjectiveDateAndTimeRange(objective, date, startHour, endHour);
    }

    @Override
    public synchronized Trip getTripById(Long id) {
        return tripRepo.findOne(id);
    }

    public synchronized void updateAvailableSeats(Trip trip, int newAvailableSeats) {
        trip.setAvailableSeats(newAvailableSeats);
        tripRepo.update(trip);
    }

    //-----------------------RESERVATION

    @Override
    public synchronized void makeReservation(String clientName, String clientPhone, int ticketCount, Trip trip)  throws MyException {
        if (trip.getAvailableSeats() >= ticketCount) {
            Reservation reservation = new Reservation(clientName, clientPhone, ticketCount, trip);
            reservationRepo.save(reservation);
            updateAvailableSeats(trip, trip.getAvailableSeats() - ticketCount);
            for(IObserver softUser: loggedSoftUsers.values()) {
                softUser.reservationMade(reservation);
            }
        } else {
            throw new MyException("Not enough available seats.");
        }
    }
}
