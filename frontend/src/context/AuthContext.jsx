
import { createContext, useContext, useEffect, useState } from 'react';
import API from '../services/api';

const AuthContext = createContext();

export function AuthProvider({ children }) {
  const [user, setUser] = useState(null);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    const token = localStorage.getItem('serveease_token');

    if (!token) {
      setLoading(false);
      return;
    }

    API.get('/auth/me')
      .then(response => {
        setUser(response.data);
      })
      .catch(() => {
        localStorage.removeItem('serveease_token');
        setUser(null);
      })
      .finally(() => {
        setLoading(false);
      });
  }, []);

  const login = async (credentials) => {
    const response = await API.post('/auth/login', credentials);

    localStorage.setItem('serveease_token', response.data.token);
    setUser(response.data.user);

    return response.data;
  };

  const register = async (details) => {
    const response = await API.post('/auth/register', details);

    localStorage.setItem('serveease_token', response.data.token);
    setUser(response.data.user);

    return response.data;
  };

  const logout = () => {
    localStorage.removeItem('serveease_token');
    setUser(null);
  };

  return (
    <AuthContext.Provider
      value={{ user, loading, login, register, logout }}
    >
      {children}
    </AuthContext.Provider>
  );
}

export function useAuth() {
  return useContext(AuthContext);
}
