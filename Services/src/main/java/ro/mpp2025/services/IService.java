package ro.mpp2025.services;

import ro.mpp2025.domain.SoftUser;
import ro.mpp2025.domain.Trip;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;


public interface IService {

    // SoftUser
    SoftUser login(SoftUser softUser, IObserver softUserObserver) throws MyException;

    void logout(SoftUser softUser, IObserver softUserObserver) throws MyException;
    // Trip
    Iterable<Trip> getAllTrips() throws MyException;

    Iterable<Trip> searchTripsByObjectiveAndTime(String objective, LocalDate date, int startHour, int endHour) throws MyException;

    Trip getTripById(Long id) throws MyException;

    // Reservation
    void makeReservation(String clientName, String clientPhone, int ticketCount, Trip trip) throws MyException;
}
