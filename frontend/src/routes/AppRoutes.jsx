import React, { Suspense } from 'react';
import { Routes, Route, Navigate } from 'react-router-dom';
import { AuthLayout } from '../layouts/AuthLayout';
import { MainLayout } from '../layouts/MainLayout';
import { ProtectedRoute } from '../layouts/ProtectedRoute';
import { LoadingSpinner } from '../components/LoadingSpinner';

// Lazy loaded routes for performance and code splitting
const Login = React.lazy(() => import('../pages/Login').then(module => ({ default: module.Login })));
const Register = React.lazy(() => import('../pages/Register').then(module => ({ default: module.Register })));
const Dashboard = React.lazy(() => import('../pages/Dashboard').then(module => ({ default: module.Dashboard })));
const Quiz = React.lazy(() => import('../pages/Quiz').then(module => ({ default: module.Quiz })));
const Profile = React.lazy(() => import('../pages/Profile').then(module => ({ default: module.Profile })));
const Results = React.lazy(() => import('../pages/Results').then(module => ({ default: module.Results })));
const V2Results = React.lazy(() => import('../pages/V2Results').then(module => ({ default: module.V2Results })));
const Feedback = React.lazy(() => import('../pages/Feedback').then(module => ({ default: module.Feedback })));
const AdminCourseProfiles = React.lazy(() => import('../pages/AdminCourseProfiles').then(module => ({ default: module.AdminCourseProfiles })));

// Loading fallback component
const PageLoader = () => (
  <div className="flex items-center justify-center min-h-[50vh]">
    <LoadingSpinner />
  </div>
);

export const AppRoutes = () => {
  return (
    <Suspense fallback={<PageLoader />}>
      <Routes>
        {/* Public Auth Routes */}
        <Route element={<AuthLayout />}>
          <Route path="/login" element={<Login />} />
          <Route path="/register" element={<Register />} />
        </Route>

        {/* Protected Main Routes */}
        <Route element={
          <ProtectedRoute>
            <MainLayout />
          </ProtectedRoute>
        }>
          <Route path="/" element={<Navigate to="/dashboard" replace />} />
          <Route path="/dashboard" element={<Dashboard />} />
          <Route path="/profile" element={<Profile />} />
          <Route path="/quiz" element={<Quiz />} />
          <Route path="/results" element={<Results />} />
          <Route path="/v2-results" element={<V2Results />} />
          <Route path="/feedback" element={<Feedback />} />
          <Route
            path="/admin/course-profiles"
            element={
              <ProtectedRoute requiredRole="ADMIN">
                <AdminCourseProfiles />
              </ProtectedRoute>
            }
          />
        </Route>

        {/* Fallback Route */}
        <Route path="*" element={<Navigate to="/login" replace />} />
      </Routes>
    </Suspense>
  );
};

