import { TRIPS_BASE_URL } from './constants.js';

function status(response) {
    if (response.status >= 200 && response.status < 300) {
        return Promise.resolve(response);
    } else {
        return Promise.reject(new Error(response.statusText));
    }
}

function json(response) {
    return response.json();
}

function getAuthHeaders() {
    const token = localStorage.getItem('jwtToken');
    const headers = new Headers();
    headers.append('Accept', 'application/json');
    if (token) {
        headers.append('Authorization', 'Bearer ' + token);
    }
    return headers;
}

// --- GET Trips ---
export function GetTrips() {
    console.log('Fetching trips from:', TRIPS_BASE_URL);
    const headers = getAuthHeaders();

    return fetch(TRIPS_BASE_URL, {
        method: 'GET',
        headers,
        mode: 'cors'
    })
        .then(status)
        .then(json)
        .catch(error => {
            console.error('GET failed:', error);
            return Promise.reject(error);
        });
}

// --- DELETE Trip ---
export function DeleteTrip(id) {
    const url = `${TRIPS_BASE_URL}/${id}`;
    console.log('Deleting trip ID:', id);
    const headers = getAuthHeaders();

    return fetch(url, {
        method: 'DELETE',
        headers,
        mode: 'cors'
    })
        .then(status)
        .then(response => response.text())
        .catch(error => {
            console.error('DELETE failed:', error);
            return Promise.reject(error);
        });
}

// --- POST Trip ---
export function AddTrip(trip) {
    const headers = getAuthHeaders();
    headers.append('Content-Type', 'application/json');

    console.log('Adding trip:', trip);
    return fetch(TRIPS_BASE_URL, {
        method: 'POST',
        headers,
        mode: 'cors',
        body: JSON.stringify(trip)
    })
        .then(status)
        .then(response => response.text())
        .catch(error => {
            console.error('POST failed:', error);
            return Promise.reject(error);
        });
}

// --- PUT Trip ---
export function UpdateTrip(trip) {
    const url = `${TRIPS_BASE_URL}/${trip.id}`;
    const headers = getAuthHeaders();
    headers.append('Content-Type', 'application/json');

    console.log('Updating trip:', url, trip);
    return fetch(url, {
        method: 'PUT',
        headers,
        mode: 'cors',
        body: JSON.stringify(trip)
    })
        .then(status)
        .then(response => response.text())
        .catch(error => {
            console.error('PUT failed:', error);
            return Promise.reject(error);
        });
}

// --- Login + Save JWT Token ---
export async function loginUser(username, password) {
    const response = await fetch('http://localhost:8080/auth/login', {
        method: 'POST',
        headers: {
            'Content-Type': 'application/json'
        },
        body: JSON.stringify({ username, password }),
        mode: 'cors'
    });

    if (!response.ok) {
        const errorText = await response.text();
        console.error("Login failed:", errorText);
        throw new Error("Login failed");
    }

    const data = await response.json();
    localStorage.setItem('jwtToken', data.token);
    return data.token;
}
