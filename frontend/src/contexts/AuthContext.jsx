import React, { createContext, useState, useEffect } from 'react';
import { authService } from '../services/authService';
import { studentService } from '../services/studentService';

/* eslint-disable */
export const AuthContext = createContext();

const extractRoleFromToken = (token) => {
  if (!token) return 'STUDENT';
  try {
    const payload = JSON.parse(atob(token.split('.')[1]));
    return payload.role || 'STUDENT';
  } catch {
    return 'STUDENT';
  }
};

export const AuthProvider = ({ children }) => {
  const [user, setUser] = useState(null);
  const [role, setRole] = useState('STUDENT');
  const [isAuthenticated, setIsAuthenticated] = useState(false);
  const [isLoading, setIsLoading] = useState(true);

  useEffect(() => {
    const token = localStorage.getItem('token');
    const savedUser = localStorage.getItem('user');

    if (token && savedUser) {
      setUser(JSON.parse(savedUser));
      setRole(extractRoleFromToken(token));
      setIsAuthenticated(true);
    }
    setIsLoading(false);
  }, []);

  const login = async (email, password) => {
    const data = await authService.login(email, password);
    const token = data.accessToken;
    
    localStorage.setItem('token', token);
    const detectedRole = extractRoleFromToken(token);
    setRole(detectedRole);
    
    // Fetch real student profile
    const studentProfile = await studentService.getProfile();
    localStorage.setItem('user', JSON.stringify(studentProfile));
    
    setUser(studentProfile);
    setIsAuthenticated(true);
    return studentProfile;
  };

  const register = async (userData) => {
    return authService.register(userData);
  };

  const logout = () => {
    localStorage.removeItem('token');
    localStorage.removeItem('user');
    setUser(null);
    setRole('STUDENT');
    setIsAuthenticated(false);
  };

  const value = {
    user,
    role,
    isAuthenticated,
    isLoading,
    login,
    register,
    logout
  };

  return (
    <AuthContext.Provider value={value}>
      {children}
    </AuthContext.Provider>
  );
};
