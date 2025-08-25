package ro.mpp2025.persistance.repository;

import ro.mpp2025.domain.Trip;

import java.time.LocalDate;
import java.util.List;

public interface ITripRepository extends IRepository<Long, Trip> {

    Iterable<Trip> findTripsByObjectiveDateAndTimeRange(String objective, LocalDate departureDate, int startHour, int endHour);
}
