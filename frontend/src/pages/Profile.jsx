import React, { useState, useEffect } from 'react';
import { PageHeader } from '../components/PageHeader';
import { Card, CardContent } from '../components/Card';
import { Input } from '../components/Input';
import { Button } from '../components/Button';
import { DiagnosticAlert } from '../components/DiagnosticAlert';
import { LoadingSpinner } from '../components/LoadingSpinner';
import { studentService } from '../services/studentService';

export const Profile = () => {
  const [loading, setLoading] = useState(true);
  const [saving, setSaving] = useState(false);
  const [error, setError] = useState(null);
  const [success, setSuccess] = useState(null);
  
  const [formData, setFormData] = useState({
    fullName: '',
    dateOfBirth: '',
    gender: 'PREFER_NOT_TO_SAY',
    currentClass: 10,
    board: '',
    state: '',
    city: '',
    schoolName: '',
    interests: ''
  });

  useEffect(() => {
    const fetchProfile = async () => {
      try {
        const data = await studentService.getProfile();
        setFormData({
          fullName: data.fullName || '',
          dateOfBirth: data.dateOfBirth || '',
          gender: data.gender || 'PREFER_NOT_TO_SAY',
          currentClass: data.currentClass || 10,
          board: data.board || '',
          state: data.state || '',
          city: data.city || '',
          schoolName: data.schoolName || '',
          interests: data.interests || ''
        });
      } catch {
        setError('Failed to load profile.');
      } finally {
        setLoading(false);
      }
    };
    fetchProfile();
  }, []);

  const handleChange = (e) => {
    const { name, value } = e.target;
    setFormData(prev => ({
      ...prev,
      [name]: name === 'currentClass' ? parseInt(value, 10) : value
    }));
  };

  const handleSubmit = async (e) => {
    e.preventDefault();
    setSaving(true);
    setError(null);
    setSuccess(null);
    try {
      const data = await studentService.updateProfile(formData);
      setFormData({
        fullName: data.fullName || '',
        dateOfBirth: data.dateOfBirth || '',
        gender: data.gender || 'PREFER_NOT_TO_SAY',
        currentClass: data.currentClass || 10,
        board: data.board || '',
        state: data.state || '',
        city: data.city || '',
        schoolName: data.schoolName || '',
        interests: data.interests || ''
      });
      setSuccess('Profile updated successfully!');
    } catch (err) {
      setError(err.response?.data?.message || 'Failed to update profile.');
    } finally {
      setSaving(false);
    }
  };

  if (loading) return <div className="p-8 flex justify-center"><LoadingSpinner /></div>;

  return (
    <div className="max-w-4xl mx-auto pb-12">
      <PageHeader title="Student Profile" />
      
      {error && <DiagnosticAlert type="error" title="Error" message={error} className="mb-6" />}
      {success && <DiagnosticAlert type="success" title="Success" message={success} className="mb-6" />}

      <Card>
        <CardContent>
          <form onSubmit={handleSubmit} className="space-y-6">
            
            <div className="grid grid-cols-1 md:grid-cols-2 gap-6">
              <Input
                label="Full Name"
                name="fullName"
                value={formData.fullName}
                onChange={handleChange}
                required
              />
              
              <Input
                label="Date of Birth"
                type="date"
                name="dateOfBirth"
                value={formData.dateOfBirth}
                onChange={handleChange}
              />
              
              <div className="w-full">
                <label className="block text-sm font-medium text-slate-700 mb-1">Gender</label>
                <select
                  name="gender"
                  value={formData.gender}
                  onChange={handleChange}
                  className="w-full rounded-lg border border-slate-300 px-3 py-2 text-sm focus:outline-none focus:ring-2 focus:ring-blue-500"
                >
                  <option value="MALE">Male</option>
                  <option value="FEMALE">Female</option>
                  <option value="OTHER">Other</option>
                  <option value="PREFER_NOT_TO_SAY">Prefer not to say</option>
                </select>
              </div>

              <div className="w-full">
                <label className="block text-sm font-medium text-slate-700 mb-1">Current Class</label>
                <select
                  name="currentClass"
                  value={formData.currentClass}
                  onChange={handleChange}
                  className="w-full rounded-lg border border-slate-300 px-3 py-2 text-sm focus:outline-none focus:ring-2 focus:ring-blue-500"
                >
                  {[8, 9, 10, 11, 12].map(c => (
                    <option key={c} value={c}>Class {c}</option>
                  ))}
                </select>
              </div>

              <Input
                label="Education Board (e.g., CBSE, State)"
                name="board"
                value={formData.board}
                onChange={handleChange}
                required
              />

              <Input
                label="State"
                name="state"
                value={formData.state}
                onChange={handleChange}
                required
              />

              <Input
                label="City"
                name="city"
                value={formData.city}
                onChange={handleChange}
              />

              <Input
                label="School Name"
                name="schoolName"
                value={formData.schoolName}
                onChange={handleChange}
              />
            </div>

            <div className="w-full">
              <label className="block text-sm font-medium text-slate-700 mb-1">Interests</label>
              <textarea
                name="interests"
                value={formData.interests}
                onChange={handleChange}
                rows={4}
                className="w-full rounded-lg border border-slate-300 px-3 py-2 text-sm focus:outline-none focus:ring-2 focus:ring-blue-500"
                placeholder="What are your hobbies, favorite subjects, or career aspirations?"
              />
            </div>

            <div className="flex justify-end pt-4 border-t border-slate-100">
              <Button type="submit" disabled={saving}>
                {saving ? 'Saving...' : 'Save Profile Changes'}
              </Button>
            </div>
          </form>
        </CardContent>
      </Card>
    </div>
  );
};
