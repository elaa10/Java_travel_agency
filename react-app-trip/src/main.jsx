import React, { useState } from 'react';
import ReactDOM from 'react-dom/client';
import TripsApp from './TripsApp.jsx';
import LoginForm from './LoginForm.jsx';
import './index.css';

function AppWrapper() {
    const [isLoggedIn, setIsLoggedIn] = useState(!!localStorage.getItem('jwtToken'));

    function handleLogin() {
        setIsLoggedIn(true);
    }

    function handleLogout() {
        localStorage.removeItem('jwtToken');
        setIsLoggedIn(false);
    }

    return isLoggedIn ? (
        <div className="AppContainer">
            <div className="TopBar">
                <button className="action-button" onClick={handleLogout}>
                    Logout
                </button>
            </div>
            <TripsApp />
        </div>
    ) : (
        <LoginForm onLogin={handleLogin} />
    );
}

ReactDOM.createRoot(document.getElementById('root')).render(
    <React.StrictMode>
        <AppWrapper />
    </React.StrictMode>
);
