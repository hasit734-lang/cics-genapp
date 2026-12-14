import React from 'react';
import { Link } from 'react-router-dom';

const DOMAINS = [
  {
    key: 'customer',
    title: 'Customer Management',
    tx: 'SSC1',
    to: '/customers',
    desc: 'Inquire, add, and update customer profiles with automatic postcode uppercasing and security record creation.',
    seed: 'Seeded customers: #1 (Andrew Pandy) through #10 (Susan Stranks)',
  },
  {
    key: 'motor',
    title: 'Motor Policy',
    tx: 'SSP1',
    to: '/policies/motor',
    desc: 'Full lifecycle management (Inquire, Add, Update, Delete) with optimistic concurrency control via lastChanged.',
    seed: 'Seeded: Cust #2 / Policy #1 (FORD), Cust #10 / #2, Cust #5 / #3',
  },
  {
    key: 'endowment',
    title: 'Endowment Policy',
    tx: 'SSP2',
    to: '/policies/endowment',
    desc: 'Manage life & investment endowment policies with Y/N fund flags, term, sum assured, and life assured.',
    seed: 'Seeded: Cust #8 / Policy #4 (LIONTMR), Cust #3 / Policy #5',
  },
  {
    key: 'house',
    title: 'House Policy',
    tx: 'SSP3',
    to: '/policies/house',
    desc: 'Property coverage management with property type, bedrooms, insured value, and uppercased UK postcode.',
    seed: 'Seeded: Cust #4 / Policy #6, Cust #6 / Policy #7, Cust #9 / Policy #8',
  },
  {
    key: 'commercial',
    title: 'Commercial Policy',
    tx: 'SSP4',
    to: '/policies/commercial',
    desc: 'Four-mode inquiry/search (Exact, Policy #, Customer #, Postcode), Add, and Delete. Update unsupported (RC 99).',
    seed: 'Seeded: Policy #9 (Cust #5, BB104BX), Policy #10 (Cust #1, SO212JN)',
  },
];

export const DashboardPage: React.FC = () => {
  return (
    <div>
      <section className="hero">
        <h1>GENAPP General Insurance Administration</h1>
        <p>
          Modernized Spring Boot + React administration suite preserving IBM CICS TS GenApp
          transactions (SSC1, SSP1–SSP4), Db2 data integrity, optimistic concurrency, and legacy
          return-code contracts.
        </p>
      </section>

      <section className="dashboard-grid" aria-label="Insurance Domains">
        {DOMAINS.map((d) => (
          <article key={d.key} className={`domain-card ${d.key}`} data-testid={`card-${d.key}`}>
            <div>
              <div className="domain-header">
                <h2>{d.title}</h2>
                <span className="tx-tag">{d.tx}</span>
              </div>
              <p className="domain-desc" style={{ marginTop: 8 }}>
                {d.desc}
              </p>
            </div>
            <div>
              <div className="seed-hint">{d.seed}</div>
              <div className="btn-row" style={{ marginTop: 12 }}>
                <Link to={d.to} className="btn btn-primary">
                  Open {d.title}
                </Link>
              </div>
            </div>
          </article>
        ))}
      </section>

      <section className="card">
        <h2 style={{ marginTop: 0, fontSize: '1.1rem' }}>Legacy Return-Code Reference</h2>
        <div className="rc-legend">
          <div className="rc-legend-item">
            <strong>RC 00</strong> — Operation completed successfully
          </div>
          <div className="rc-legend-item">
            <strong>RC 01</strong> — Record not found (HTTP 404)
          </div>
          <div className="rc-legend-item">
            <strong>RC 02</strong> — Optimistic concurrency conflict (HTTP 409)
          </div>
          <div className="rc-legend-item">
            <strong>RC 70</strong> — Foreign key / customer missing (HTTP 422)
          </div>
          <div className="rc-legend-item">
            <strong>RC 98</strong> — Input validation / length error (HTTP 400)
          </div>
          <div className="rc-legend-item">
            <strong>RC 99</strong> — Unsupported operation (HTTP 405)
          </div>
        </div>
      </section>
    </div>
  );
};
