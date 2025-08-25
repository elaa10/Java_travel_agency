import { useState, useEffect } from 'react';
import './TripsApp.css';
import TripTable from './TripTable.jsx';
import TripForm from './TripForm.jsx';
import { GetTrips, AddTrip, UpdateTrip, DeleteTrip } from './utils/REST-calls.js';

export default function TripsApp() {
    const [trips, setTrips] = useState([]);

    function addFunc(trip) {
        console.log('Inside addFunc:', trip);
        AddTrip(trip)
            .then(() => GetTrips())
            .then((trips) => setTrips(trips))
            .catch((error) => console.error('Add error:', error));
    }

    function updateFunc(trip) {
        console.log('Inside updateFunc:', trip);
        UpdateTrip(trip)
            .then(() => GetTrips())
            .then((trips) => setTrips(trips))
            .catch((error) => console.error('Update error:', error));
    }

    function deleteFunc(id) {
        console.log('Inside deleteFunc, ID:', id);
        DeleteTrip(id)
            .then(() => GetTrips())
            .then((trips) => setTrips(trips))
            .catch((error) => console.error('Delete error:', error));
    }

    useEffect(() => {
        console.log('Fetching trips...');
        GetTrips().then((trips) => setTrips(trips));
    }, []);

    return (
        <div className="TripsApp">
            <h2>Trips Management App</h2>
            <h4>Add a new trip:</h4>
            <TripForm addFunc={addFunc} />
            <br />
            <TripTable trips={trips} deleteFunc={deleteFunc} updateFunc={updateFunc} />
        </div>
    );
}
