import React, { useState } from 'react';
import { Link, useNavigate } from 'react-router-dom';
import { useAuth } from '../hooks/useAuth';
import { Button } from '../components/Button';
import { Input } from '../components/Input';
import { ErrorMessage } from '../components/ErrorMessage';
import { BrainCircuit } from 'lucide-react';

export const Register = () => {
  const [formData, setFormData] = useState({
    fullName: '',
    email: '',
    password: '',
    confirmPassword: ''
  });
  const [error, setError] = useState('');
  const [fieldErrors, setFieldErrors] = useState({});
  const [success, setSuccess] = useState(false);
  const [isLoading, setIsLoading] = useState(false);
  const { register } = useAuth();
  const navigate = useNavigate();

  const handleChange = (e) => {
    const { id, value } = e.target;
    setFormData((prev) => ({ ...prev, [id]: value }));
    if (fieldErrors[id]) {
      setFieldErrors((prev) => ({ ...prev, [id]: '' }));
    }
  };

  const handleSubmit = async (e) => {
    e.preventDefault();
    setError('');
    const nextErrors = {};

    if (!formData.fullName.trim()) {
      nextErrors.fullName = 'Full name is required.';
    } else if (formData.fullName.trim().length > 150) {
      nextErrors.fullName = 'Full name must not exceed 150 characters.';
    }

    if (!formData.email.trim()) {
      nextErrors.email = 'Email is required.';
    }

    if (!formData.password) {
      nextErrors.password = 'Password is required.';
    } else if (formData.password.length < 8 || formData.password.length > 100) {
      nextErrors.password = 'Password must be between 8 and 100 characters.';
    }

    if (!formData.confirmPassword) {
      nextErrors.confirmPassword = 'Please confirm your password.';
    } else if (formData.password !== formData.confirmPassword) {
      nextErrors.confirmPassword = 'Passwords do not match.';
    }

    if (Object.keys(nextErrors).length > 0) {
      setFieldErrors(nextErrors);
      setError(Object.values(nextErrors)[0]);
      return;
    }

    setFieldErrors({});
    setIsLoading(true);
    try {
      await register({
        fullName: formData.fullName.trim(),
        email: formData.email.trim(),
        password: formData.password,
        currentClass: 10,
        board: "CBSE",
        state: "Default"
      });
      setSuccess(true);
      setTimeout(() => navigate('/login'), 2000);
    } catch (err) {
      const data = err.response?.data;
      const details = Array.isArray(data?.details) ? data.details : [];
      if (details.length > 0) {
        const mapped = {};
        for (const d of details) {
          if (d?.field && d?.message && !mapped[d.field]) {
            mapped[d.field] = d.message;
          }
        }
        setFieldErrors(mapped);
        setError(details.map((d) => d.message).filter(Boolean).join(' ') || data?.message || 'Validation failed.');
      } else {
        setError(data?.message || 'Failed to register account.');
      }
    } finally {
      setIsLoading(false);
    }
  };

  if (success) {
    return (
      <div className="text-center py-4">
        <div className="mx-auto flex h-12 w-12 items-center justify-center rounded-full bg-green-100 mb-4">
          <svg className="h-6 w-6 text-green-600" fill="none" viewBox="0 0 24 24" strokeWidth="1.5" stroke="currentColor">
            <path strokeLinecap="round" strokeLinejoin="round" d="M4.5 12.75l6 6 9-13.5" />
          </svg>
        </div>
        <h3 className="text-lg font-medium text-slate-900">Registration Successful</h3>
        <p className="mt-2 text-sm text-slate-500">Redirecting you to login...</p>
      </div>
    );
  }

  return (
    <div>
      <div className="mb-6 flex justify-center">
        <div className="rounded-full bg-blue-50 p-3">
          <BrainCircuit className="h-8 w-8 text-blue-600" />
        </div>
      </div>
      <h3 className="mb-6 text-center text-xl font-semibold text-slate-800">Create an account</h3>
      
      <form onSubmit={handleSubmit} className="space-y-4">
        {error && <ErrorMessage message={error} />}
        
        <Input
          id="fullName"
          type="text"
          label="Full Name"
          value={formData.fullName}
          onChange={handleChange}
          placeholder="John Doe"
          error={fieldErrors.fullName}
        />

        <Input
          id="email"
          type="email"
          label="Email address"
          value={formData.email}
          onChange={handleChange}
          placeholder="student@example.com"
          error={fieldErrors.email}
        />
        
        <div>
          <Input
            id="password"
            type="password"
            label="Password"
            value={formData.password}
            onChange={handleChange}
            error={fieldErrors.password}
          />
          <p className="mt-1 text-xs text-slate-500">
            Must be at least 8 characters (up to 100 characters).
          </p>
        </div>

        <Input
          id="confirmPassword"
          type="password"
          label="Confirm Password"
          value={formData.confirmPassword}
          onChange={handleChange}
          error={fieldErrors.confirmPassword}
        />
        
        <Button
          type="submit"
          className="w-full mt-2"
          isLoading={isLoading}
        >
          Register
        </Button>
      </form>
      
      <div className="mt-6 text-center text-sm text-slate-600">
        Already have an account?{' '}
        <Link to="/login" className="font-medium text-blue-600 hover:text-blue-500">
          Sign in
        </Link>
      </div>
    </div>
  );
};
