import { useState } from 'react';
import { loginUser } from './utils/REST-calls.js';
import './LoginForm.css';

export default function LoginForm({ onLogin }) {
    const [username, setUsername] = useState('');
    const [password, setPassword] = useState('');

    function handleSubmit(e) {
        e.preventDefault();
        loginUser(username, password)
            .then(token => {
                localStorage.setItem("token", token);
                onLogin();
            })
            .catch(err => alert("Login failed"));
    }

    return (
        <div className="login-form-container">
            <h2 className="login-title">Trips App - Login</h2>
            <form className="login-form" onSubmit={handleSubmit}>
                <input
                    type="text"
                    value={username}
                    onChange={e => setUsername(e.target.value)}
                    placeholder="Username"
                />
                <input
                    type="password"
                    value={password}
                    onChange={e => setPassword(e.target.value)}
                    placeholder="Password"
                />
                <button type="submit">Login</button>
            </form>
        </div>
    );
}
