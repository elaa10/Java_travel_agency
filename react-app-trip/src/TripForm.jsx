// eslint-disable-next-line no-unused-vars
import React from 'react';
import { useState } from 'react';
import './TripForm.css';


export default function TripForm({ addFunc }) {
    const [touristAttraction, setTouristAttraction] = useState('');
    const [transportCompany, setTransportCompany] = useState('');
    const [departureTime, setDepartureTime] = useState('');
    const [price, setPrice] = useState('');
    const [availableSeats, setAvailableSeats] = useState('');

    function handleSubmit(event) {
        event.preventDefault();

        const newTrip = {
            touristAttraction,
            transportCompany,
            departureTime,
            price: parseFloat(price),
            availableSeats: parseInt(availableSeats),
        };

        console.log('A trip was submitted:', newTrip);
        addFunc(newTrip);

        // Reset form
        setTouristAttraction('');
        setTransportCompany('');
        setDepartureTime('');
        setPrice('');
        setAvailableSeats('');
    }

    return (
        <form onSubmit={handleSubmit}>
            <label>
                Tourist Attraction:
                <input
                    type="text"
                    value={touristAttraction}
                    onChange={(e) => setTouristAttraction(e.target.value)}
                />
            </label>
            <br />
            <label>
                Transport Company:
                <input
                    type="text"
                    value={transportCompany}
                    onChange={(e) => setTransportCompany(e.target.value)}
                />
            </label>
            <br />
            <label>
                Departure Time:
                <input
                    type="datetime-local"
                    value={departureTime}
                    onChange={(e) => setDepartureTime(e.target.value)}
                />
            </label>
            <br />
            <label>
                Price:
                <input
                    type="number"
                    value={price}
                    onChange={(e) => setPrice(e.target.value)}
                />
            </label>
            <br />
            <label>
                Available Seats:
                <input
                    type="number"
                    value={availableSeats}
                    onChange={(e) => setAvailableSeats(e.target.value)}
                />
            </label>
            <br />
            <input type="submit" value="Add Trip" />
        </form>
    );
}
