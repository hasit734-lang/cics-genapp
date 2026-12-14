import React, { useEffect, useState } from 'react';
import { Link, NavLink, Route, Routes } from 'react-router-dom';
import { api } from './api';
import { DashboardPage } from './pages/DashboardPage';
import { CustomersPage } from './pages/CustomersPage';
import { MotorPage } from './pages/MotorPage';
import { EndowmentPage } from './pages/EndowmentPage';
import { HousePage } from './pages/HousePage';
import { CommercialPage } from './pages/CommercialPage';

export default function App() {
  const [apiUp, setApiUp] = useState<boolean | null>(null);

  useEffect(() => {
    api
      .health()
      .then((h) => setApiUp(h.status === 'UP'))
      .catch(() => setApiUp(false));
  }, []);

  return (
    <div>
      <header className="topbar">
        <Link to="/" className="brand">
          <span className="brand-badge">GENAPP</span>
          <span>General Insurance Administration</span>
        </Link>
        <nav className="nav-links" aria-label="Main navigation">
          <NavLink to="/" end className={({ isActive }) => `nav-link ${isActive ? 'active' : ''}`}>
            Home
          </NavLink>
          <NavLink to="/customers" className={({ isActive }) => `nav-link ${isActive ? 'active' : ''}`}>
            Customers
          </NavLink>
          <NavLink to="/policies/motor" className={({ isActive }) => `nav-link ${isActive ? 'active' : ''}`}>
            Motor
          </NavLink>
          <NavLink to="/policies/endowment" className={({ isActive }) => `nav-link ${isActive ? 'active' : ''}`}>
            Endowment
          </NavLink>
          <NavLink to="/policies/house" className={({ isActive }) => `nav-link ${isActive ? 'active' : ''}`}>
            House
          </NavLink>
          <NavLink to="/policies/commercial" className={({ isActive }) => `nav-link ${isActive ? 'active' : ''}`}>
            Commercial
          </NavLink>
        </nav>
        <div className={`health-pill ${apiUp === false ? 'down' : ''}`} data-testid="api-health-pill">
          {apiUp === null ? 'API ...' : apiUp ? 'API UP · RC 00' : 'API DOWN'}
        </div>
      </header>

      <main className="container">
        <Routes>
          <Route path="/" element={<DashboardPage />} />
          <Route path="/customers" element={<CustomersPage />} />
          <Route path="/policies/motor" element={<MotorPage />} />
          <Route path="/policies/endowment" element={<EndowmentPage />} />
          <Route path="/policies/house" element={<HousePage />} />
          <Route path="/policies/commercial" element={<CommercialPage />} />
        </Routes>
      </main>
    </div>
  );
}
