package ro.mpp2025.services;

import ro.mpp2025.domain.Reservation;

public interface IObserver {
    void reservationMade(Reservation reservation) throws MyException;
}
