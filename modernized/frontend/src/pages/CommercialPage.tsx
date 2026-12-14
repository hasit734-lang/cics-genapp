import React, { useState } from 'react';
import { api, CommercialPolicy } from '../api';
import { StatusBanner } from '../components/StatusBanner';

const EMPTY_COMMERCIAL: CommercialPolicy = {
  customerNumber: 1,
  issueDate: '2026-01-01',
  expiryDate: '2027-01-01',
  address: '100 HIGH STREET',
  zipcode: 'SO212JN',
  latitudeN: '51.06',
  longitudeW: '1.31',
  customer: 'ACME LTD',
  propertyType: 'OFFICE',
  firePeril: 2,
  firePremium: 500,
  crimePeril: 1,
  crimePremium: 300,
  floodPeril: 1,
  floodPremium: 250,
  weatherPeril: 2,
  weatherPremium: 400,
  status: 1,
  rejectionReason: 'ACTIVE',
};

type Tab = 'search' | 'add' | 'delete';

export const CommercialPage: React.FC = () => {
  const [tab, setTab] = useState<Tab>('search');
  const [custNum, setCustNum] = useState('');
  const [polNum, setPolNum] = useState('9');
  const [postcode, setPostcode] = useState('');
  const [results, setResults] = useState<CommercialPolicy[]>([]);
  const [form, setForm] = useState<CommercialPolicy>(EMPTY_COMMERCIAL);
  const [delCust, setDelCust] = useState('5');
  const [delPol, setDelPol] = useState('9');
  const [status, setStatus] = useState<{ rc: string | null; msg: string | null }>({ rc: null, msg: null });

  const handleSearch = async (e: React.FormEvent) => {
    e.preventDefault();
    const res = await api.searchCommercial({
      customerNumber: custNum,
      policyNumber: polNum,
      postcode,
    });
    setStatus({ rc: res.returnCode, msg: res.message });
    setResults(res.data || []);
  };

  const handleAdd = async (e: React.FormEvent) => {
    e.preventDefault();
    const res = await api.addCommercial(form);
    setStatus({ rc: res.returnCode, msg: res.message });
    if (res.data) setResults([res.data]);
  };

  const handleDelete = async (e: React.FormEvent) => {
    e.preventDefault();
    const res = await api.deleteCommercial(Number(delCust), Number(delPol));
    setStatus({ rc: res.returnCode, msg: res.message });
    if (res.returnCode === '00') setResults([]);
  };

  return (
    <div>
      <div className="page-header">
        <h1>Commercial Policy Management</h1>
        <span className="tx-tag">Transaction SSP4 · 01/02/03/05ICOM · 01ACOM · 01DCOM (No Update)</span>
      </div>

      <div className="card card-accent commercial">
        <div className="tabs" role="tablist">
          {(['search', 'add', 'delete'] as Tab[]).map((t) => (
            <button
              key={t}
              type="button"
              role="tab"
              aria-selected={tab === t}
              className={`tab-btn ${tab === t ? 'active' : ''}`}
              onClick={() => {
                setTab(t);
                setStatus({ rc: null, msg: null });
              }}
            >
              {t === 'search' ? 'Inquire / Search' : t === 'add' ? 'Add Commercial' : 'Delete Commercial'}
            </button>
          ))}
        </div>

        <StatusBanner returnCode={status.rc} message={status.msg} />

        {tab === 'search' && (
          <form onSubmit={handleSearch}>
            <p className="domain-desc" style={{ marginBottom: 14 }}>
              Supports all 4 legacy inquiry modes: Customer + Policy (01ICOM), Policy only (02ICOM),
              Customer only (03ICOM), or Postcode only (05ICOM).
            </p>
            <div className="form-grid">
              <div className="field">
                <label htmlFor="com-search-cust">Customer Number</label>
                <input id="com-search-cust" type="number" value={custNum} onChange={(e) => setCustNum(e.target.value)} placeholder="e.g. 1 or 5" />
              </div>
              <div className="field">
                <label htmlFor="com-search-pol">Policy Number</label>
                <input id="com-search-pol" type="number" value={polNum} onChange={(e) => setPolNum(e.target.value)} placeholder="e.g. 9 or 10" />
              </div>
              <div className="field">
                <label htmlFor="com-search-zip">Postcode / Zipcode</label>
                <input id="com-search-zip" value={postcode} onChange={(e) => setPostcode(e.target.value)} placeholder="e.g. BB104BX" />
              </div>
            </div>
            <div className="btn-row">
              <button type="submit" className="btn btn-primary">Search Commercial Policies</button>
              <button
                type="button"
                className="btn btn-secondary"
                onClick={() => {
                  setCustNum('');
                  setPolNum('');
                  setPostcode('');
                }}
              >
                Clear Filters
              </button>
            </div>
          </form>
        )}

        {tab === 'add' && (
          <form onSubmit={handleAdd}>
            <div className="form-grid">
              <div className="field"><label htmlFor="com-cust">Customer Number</label><input id="com-cust" type="number" value={form.customerNumber} onChange={(e) => setForm({ ...form, customerNumber: Number(e.target.value) })} required /></div>
              <div className="field"><label htmlFor="com-issue">Issue Date</label><input id="com-issue" type="date" value={form.issueDate} onChange={(e) => setForm({ ...form, issueDate: e.target.value })} required /></div>
              <div className="field"><label htmlFor="com-expiry">Expiry Date</label><input id="com-expiry" type="date" value={form.expiryDate} onChange={(e) => setForm({ ...form, expiryDate: e.target.value })} required /></div>
              <div className="field"><label htmlFor="com-addr">Address</label><input id="com-addr" value={form.address} onChange={(e) => setForm({ ...form, address: e.target.value })} required /></div>
              <div className="field"><label htmlFor="com-zip">Postcode (max 8)</label><input id="com-zip" value={form.zipcode} onChange={(e) => setForm({ ...form, zipcode: e.target.value })} required /></div>
              <div className="field"><label htmlFor="com-biz">Business / Customer Name</label><input id="com-biz" value={form.customer} onChange={(e) => setForm({ ...form, customer: e.target.value })} required /></div>
              <div className="field"><label htmlFor="com-prop">Property Type</label><input id="com-prop" value={form.propertyType} onChange={(e) => setForm({ ...form, propertyType: e.target.value })} required /></div>
              <div className="field"><label htmlFor="com-fire">Fire Premium</label><input id="com-fire" type="number" value={form.firePremium} onChange={(e) => setForm({ ...form, firePremium: Number(e.target.value) })} /></div>
              <div className="field"><label htmlFor="com-crime">Crime Premium</label><input id="com-crime" type="number" value={form.crimePremium} onChange={(e) => setForm({ ...form, crimePremium: Number(e.target.value) })} /></div>
              <div className="field"><label htmlFor="com-flood">Flood Premium</label><input id="com-flood" type="number" value={form.floodPremium} onChange={(e) => setForm({ ...form, floodPremium: Number(e.target.value) })} /></div>
              <div className="field"><label htmlFor="com-weather">Weather Premium</label><input id="com-weather" type="number" value={form.weatherPremium} onChange={(e) => setForm({ ...form, weatherPremium: Number(e.target.value) })} /></div>
            </div>
            <div className="btn-row">
              <button type="submit" className="btn btn-primary">Create Commercial Policy</button>
            </div>
          </form>
        )}

        {tab === 'delete' && (
          <form onSubmit={handleDelete}>
            <div className="form-grid">
              <div className="field"><label htmlFor="com-del-cust">Customer Number</label><input id="com-del-cust" type="number" value={delCust} onChange={(e) => setDelCust(e.target.value)} required /></div>
              <div className="field"><label htmlFor="com-del-pol">Policy Number</label><input id="com-del-pol" type="number" value={delPol} onChange={(e) => setDelPol(e.target.value)} required /></div>
            </div>
            <div className="btn-row">
              <button type="submit" className="btn btn-danger">Delete Commercial Policy</button>
            </div>
          </form>
        )}
      </div>

      {results.length > 0 && (
        <div className="card" data-testid="commercial-results">
          <h2 style={{ marginTop: 0, fontSize: '1.1rem' }}>
            Commercial Policies ({results.length})
          </h2>
          <div className="table-wrap">
            <table className="data-table">
              <thead>
                <tr>
                  <th>Policy #</th>
                  <th>Cust #</th>
                  <th>Business</th>
                  <th>Address</th>
                  <th>Postcode</th>
                  <th>Property</th>
                  <th>Fire</th>
                  <th>Crime</th>
                  <th>Flood</th>
                  <th>Weather</th>
                </tr>
              </thead>
              <tbody>
                {results.map((r) => (
                  <tr key={r.policyNumber}>
                    <td>{r.policyNumber}</td>
                    <td>{r.customerNumber}</td>
                    <td>{r.customer}</td>
                    <td>{r.address}</td>
                    <td>{r.zipcode}</td>
                    <td>{r.propertyType}</td>
                    <td>{r.firePremium}</td>
                    <td>{r.crimePremium}</td>
                    <td>{r.floodPremium}</td>
                    <td>{r.weatherPremium}</td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        </div>
      )}
    </div>
  );
};
