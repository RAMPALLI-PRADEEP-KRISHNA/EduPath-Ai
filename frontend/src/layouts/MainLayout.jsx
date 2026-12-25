import React, { useState } from 'react';
import { Outlet, Link, useNavigate, useLocation } from 'react-router-dom';
import { useAuth } from '../hooks/useAuth';
import { LogOut, User, Menu, X, BrainCircuit, LayoutDashboard, ClipboardList, Trophy, ShieldCheck } from 'lucide-react';

export const MainLayout = () => {
  const { user, role, logout } = useAuth();
  const navigate = useNavigate();
  const location = useLocation();
  const [isMobileMenuOpen, setIsMobileMenuOpen] = useState(false);

  const handleLogout = () => {
    logout();
    navigate('/login');
  };

  const navLinks = [
    { name: 'Dashboard', path: '/dashboard', icon: LayoutDashboard },
    { name: 'Quiz', path: '/quiz', icon: ClipboardList },
    { name: 'Results', path: '/results', icon: Trophy },
    ...(role === 'ADMIN' ? [{ name: 'Admin Profiles', path: '/admin/course-profiles', icon: ShieldCheck }] : []),
  ];

  return (
    <div className="min-h-screen bg-slate-50 flex flex-col">
      <nav className="bg-white border-b border-slate-200 sticky top-0 z-10">
        <div className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8">
          <div className="flex justify-between h-16">
            <div className="flex">
              <Link to="/dashboard" className="flex-shrink-0 flex items-center gap-2">
                <BrainCircuit className="h-8 w-8 text-blue-600" />
                <span className="text-xl font-bold text-slate-900">EduPath AI</span>
              </Link>
              <div className="hidden sm:ml-8 sm:flex sm:space-x-6">
                {navLinks.map((link) => {
                  const isActive = location.pathname === link.path || (link.path === '/results' && location.pathname === '/v2-results');
                  return (
                    <Link
                      key={link.name}
                      to={link.path}
                      className={`inline-flex items-center px-1 pt-1 text-sm font-medium border-b-2 transition-colors ${
                        isActive
                          ? 'border-blue-600 text-slate-900'
                          : 'border-transparent text-slate-500 hover:text-slate-900 hover:border-slate-300'
                      }`}
                    >
                      {link.name}
                    </Link>
                  );
                })}
              </div>
            </div>
            
            <div className="hidden sm:ml-6 sm:flex sm:items-center sm:space-x-3">
              <span className="text-sm text-slate-600 truncate max-w-[180px]">
                {user?.fullName || user?.email || 'User'}
              </span>
              <button
                onClick={() => navigate('/profile')}
                aria-label="Profile settings"
                title="Profile"
                className="p-2 text-slate-500 hover:text-slate-800 rounded-full hover:bg-slate-100 transition-colors"
              >
                <User className="h-5 w-5" />
              </button>
              <button
                onClick={handleLogout}
                aria-label="Sign out"
                title="Sign out"
                className="p-2 text-slate-500 hover:text-red-600 rounded-full hover:bg-slate-100 transition-colors"
              >
                <LogOut className="h-5 w-5" />
              </button>
            </div>
            
            <div className="-mr-2 flex items-center sm:hidden">
              <button
                onClick={() => setIsMobileMenuOpen(!isMobileMenuOpen)}
                className="inline-flex items-center justify-center p-2 rounded-md text-slate-400 hover:text-slate-500 hover:bg-slate-100 focus:outline-none focus:ring-2 focus:ring-inset focus:ring-blue-500"
              >
                <span className="sr-only">Open main menu</span>
                {isMobileMenuOpen ? (
                  <X className="block h-6 w-6" aria-hidden="true" />
                ) : (
                  <Menu className="block h-6 w-6" aria-hidden="true" />
                )}
              </button>
            </div>
          </div>
        </div>

        {/* Mobile menu */}
        {isMobileMenuOpen && (
          <div className="sm:hidden border-t border-slate-200">
            <div className="pt-2 pb-3 space-y-1">
              {navLinks.map((link) => (
                <Link
                  key={link.name}
                  to={link.path}
                  onClick={() => setIsMobileMenuOpen(false)}
                  className="block pl-3 pr-4 py-2 text-base font-medium text-slate-600 hover:text-slate-900 hover:bg-slate-50"
                >
                  <div className="flex items-center gap-2">
                    <link.icon className="h-5 w-5" />
                    {link.name}
                  </div>
                </Link>
              ))}
            </div>
            <div className="pt-4 pb-3 border-t border-slate-200">
              <div className="px-4">
                <div className="text-base font-medium text-slate-800">
                  {user?.fullName || 'User'}
                </div>
                <div className="text-sm font-medium text-slate-500">
                  {user?.email}
                </div>
              </div>
              <div className="mt-3 space-y-1">
                <Link
                  to="/profile"
                  onClick={() => setIsMobileMenuOpen(false)}
                  className="block px-4 py-2 text-base font-medium text-slate-600 hover:text-slate-900 hover:bg-slate-50"
                >
                  Profile
                </Link>
                <button
                  onClick={handleLogout}
                  className="block w-full text-left px-4 py-2 text-base font-medium text-red-600 hover:text-red-700 hover:bg-slate-50"
                >
                  Sign out
                </button>
              </div>
            </div>
          </div>
        )}
      </nav>

      <main className="flex-1 max-w-7xl w-full mx-auto px-4 sm:px-6 lg:px-8 py-8">
        <Outlet />
      </main>
    </div>
  );
};
