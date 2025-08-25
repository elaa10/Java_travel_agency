// eslint-disable-next-line no-unused-vars
import React, { useState } from 'react';
import './TripTable.css';


// eslint-disable-next-line react/prop-types
function TripRow({ trip, deleteFunc, updateFunc }) {
    const [updatedAttraction, setUpdatedAttraction] = useState(trip.touristAttraction);
    const [updatedCompany, setUpdatedCompany] = useState(trip.transportCompany);
    const [updatedDeparture, setUpdatedDeparture] = useState(trip.departureTime);
    const [updatedPrice, setUpdatedPrice] = useState(trip.price);
    const [updatedSeats, setUpdatedSeats] = useState(trip.availableSeats);
    const [isEditing, setIsEditing] = useState(false);

    function handleDelete() {
        console.log('Delete button for ID ' + trip.id);
        deleteFunc(trip.id);
    }

    function handleUpdate() {
        const updatedTrip = {
            ...trip,
            touristAttraction: updatedAttraction,
            transportCompany: updatedCompany,
            departureTime: updatedDeparture,
            price: parseFloat(updatedPrice),
            availableSeats: parseInt(updatedSeats),
        };
        updateFunc(updatedTrip);
    }

    const handleEdit = () => setIsEditing(true);

    const handleCancel = () => {
        setIsEditing(false);
        setUpdatedAttraction(trip.touristAttraction);
        setUpdatedCompany(trip.transportCompany);
        setUpdatedDeparture(trip.departureTime);
        setUpdatedPrice(trip.price);
        setUpdatedSeats(trip.availableSeats);
    };

    const handleSubmit = (e) => {
        e.preventDefault();
        handleUpdate();
        setIsEditing(false);
    };

    return (
        <tr>
            <td>
                {isEditing ? (
                    <input
                        type="text"
                        value={updatedAttraction}
                        onChange={(e) => setUpdatedAttraction(e.target.value)}
                    />
                ) : (
                    trip.touristAttraction
                )}
            </td>
            <td>
                {isEditing ? (
                    <input
                        type="text"
                        value={updatedCompany}
                        onChange={(e) => setUpdatedCompany(e.target.value)}
                    />
                ) : (
                    trip.transportCompany
                )}
            </td>
            <td>
                {isEditing ? (
                    <input
                        type="datetime-local"
                        value={updatedDeparture}
                        onChange={(e) => setUpdatedDeparture(e.target.value)}
                    />
                ) : (
                    new Date(trip.departureTime).toLocaleString()
                )}
            </td>
            <td>
                {isEditing ? (
                    <input
                        type="number"
                        value={updatedPrice}
                        onChange={(e) => setUpdatedPrice(e.target.value)}
                    />
                ) : (
                    trip.price
                )}
            </td>
            <td>
                {isEditing ? (
                    <input
                        type="number"
                        value={updatedSeats}
                        onChange={(e) => setUpdatedSeats(e.target.value)}
                    />
                ) : (
                    trip.availableSeats
                )}
            </td>
            <td>
                {isEditing ? (
                    <>
                        <button onClick={handleSubmit}>Save</button>
                        <button onClick={handleCancel}>Cancel</button>
                    </>
                ) : (
                    <>
                        <button onClick={handleDelete}>Delete</button>
                        <button onClick={handleEdit}>Update</button>
                    </>
                )}
            </td>
        </tr>
    );
}

export default function TripTable({ trips, deleteFunc, updateFunc }) {
    console.log("In TripTable");
    return (
        <div className="TripTable">
            <table className="center">
                <thead>
                <tr>
                    <th>TouristAttraction</th>
                    <th>TransportCompany</th>
                    <th>DepartureTime</th>
                    <th>Price</th>
                    <th>AvailableSeats</th>
                    <th>Actions</th>
                </tr>
                </thead>
                <tbody>
                {trips.map((trip) => (
                    <TripRow
                        trip={trip}
                        key={trip.id}
                        deleteFunc={deleteFunc}
                        updateFunc={updateFunc}
                    />
                ))}
                </tbody>
            </table>
        </div>
    );
}
