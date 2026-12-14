import React, { useState } from 'react';
import { api, HousePolicy } from '../api';
import { StatusBanner } from '../components/StatusBanner';

const EMPTY_HOUSE: HousePolicy = {
  customerNumber: 5,
  issueDate: '2026-01-01',
  expiryDate: '2027-01-01',
  lastChanged: '',
  propertyType: 'DETACHED',
  bedrooms: 4,
  value: 420000,
  houseName: 'MAPLE LODGE',
  houseNumber: '14',
  postcode: 'SO212JN',
};

type Tab = 'inquire' | 'add' | 'update' | 'delete';

export const HousePage: React.FC = () => {
  const [tab, setTab] = useState<Tab>('inquire');
  const [custNum, setCustNum] = useState('4');
  const [polNum, setPolNum] = useState('6');
  const [record, setRecord] = useState<HousePolicy | null>(null);
  const [form, setForm] = useState<HousePolicy>(EMPTY_HOUSE);
  const [status, setStatus] = useState<{ rc: string | null; msg: string | null }>({ rc: null, msg: null });

  const handleInquire = async (e: React.FormEvent) => {
    e.preventDefault();
    const res = await api.inquireHouse(Number(custNum), Number(polNum));
    setStatus({ rc: res.returnCode, msg: res.message });
    setRecord(res.data);
  };

  const handleAdd = async (e: React.FormEvent) => {
    e.preventDefault();
    const res = await api.addHouse(form);
    setStatus({ rc: res.returnCode, msg: res.message });
    if (res.data) {
      setRecord(res.data);
      setForm(res.data);
      setCustNum(String(res.data.customerNumber));
      setPolNum(String(res.data.policyNumber));
    }
  };

  const handleUpdate = async (e: React.FormEvent) => {
    e.preventDefault();
    const res = await api.updateHouse(Number(custNum), Number(polNum), form);
    setStatus({ rc: res.returnCode, msg: res.message });
    if (res.data) {
      setRecord(res.data);
      setForm(res.data);
    }
  };

  const handleDelete = async (e: React.FormEvent) => {
    e.preventDefault();
    const res = await api.deleteHouse(Number(custNum), Number(polNum));
    setStatus({ rc: res.returnCode, msg: res.message });
    if (res.returnCode === '00') setRecord(null);
  };

  const loadForUpdate = () => {
    if (!record) return;
    setCustNum(String(record.customerNumber));
    setPolNum(String(record.policyNumber));
    setForm({ ...record });
    setTab('update');
  };

  return (
    <div>
      <div className="page-header">
        <h1>House Policy Management</h1>
        <span className="tx-tag">Transaction SSP3 · 01IHOU / 01AHOU / 01UHOU / 01DHOU</span>
      </div>

      <div className="card card-accent house">
        <div className="tabs" role="tablist">
          {(['inquire', 'add', 'update', 'delete'] as Tab[]).map((t) => (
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
              {t.charAt(0).toUpperCase() + t.slice(1)}
            </button>
          ))}
        </div>

        <StatusBanner returnCode={status.rc} message={status.msg} />

        {(tab === 'inquire' || tab === 'delete') && (
          <form onSubmit={tab === 'inquire' ? handleInquire : handleDelete}>
            <div className="form-grid">
              <div className="field">
                <label htmlFor="house-cust">Customer Number</label>
                <input id="house-cust" type="number" value={custNum} onChange={(e) => setCustNum(e.target.value)} required />
              </div>
              <div className="field">
                <label htmlFor="house-pol">Policy Number</label>
                <input id="house-pol" type="number" value={polNum} onChange={(e) => setPolNum(e.target.value)} required />
              </div>
            </div>
            <div className="btn-row">
              <button type="submit" className={`btn ${tab === 'delete' ? 'btn-danger' : 'btn-primary'}`}>
                {tab === 'inquire' ? 'Inquire House Policy' : 'Delete House Policy'}
              </button>
              {tab === 'inquire' && record && (
                <button type="button" className="btn btn-secondary" onClick={loadForUpdate}>
                  Edit This Policy
                </button>
              )}
            </div>
          </form>
        )}

        {(tab === 'add' || tab === 'update') && (
          <form onSubmit={tab === 'add' ? handleAdd : handleUpdate}>
            <div className="form-grid">
              <div className="field">
                <label htmlFor="house-form-cust">Customer Number</label>
                <input
                  id="house-form-cust"
                  type="number"
                  value={tab === 'update' ? custNum : form.customerNumber}
                  onChange={(e) => {
                    if (tab === 'update') setCustNum(e.target.value);
                    setForm({ ...form, customerNumber: Number(e.target.value) });
                  }}
                  required
                />
              </div>
              {tab === 'update' && (
                <>
                  <div className="field">
                    <label htmlFor="house-form-pol">Policy Number</label>
                    <input id="house-form-pol" type="number" value={polNum} onChange={(e) => setPolNum(e.target.value)} required />
                  </div>
                  <div className="field">
                    <label htmlFor="house-last-changed">Last Changed</label>
                    <input id="house-last-changed" value={form.lastChanged || ''} onChange={(e) => setForm({ ...form, lastChanged: e.target.value })} required />
                  </div>
                </>
              )}
              <div className="field">
                <label htmlFor="house-issue">Issue Date</label>
                <input id="house-issue" type="date" value={form.issueDate} onChange={(e) => setForm({ ...form, issueDate: e.target.value })} required />
              </div>
              <div className="field">
                <label htmlFor="house-expiry">Expiry Date</label>
                <input id="house-expiry" type="date" value={form.expiryDate} onChange={(e) => setForm({ ...form, expiryDate: e.target.value })} required />
              </div>
              <div className="field">
                <label htmlFor="house-prop">Property Type (max 15)</label>
                <input id="house-prop" value={form.propertyType} onChange={(e) => setForm({ ...form, propertyType: e.target.value })} required />
              </div>
              <div className="field">
                <label htmlFor="house-beds">Bedrooms</label>
                <input id="house-beds" type="number" value={form.bedrooms} onChange={(e) => setForm({ ...form, bedrooms: Number(e.target.value) })} required />
              </div>
              <div className="field">
                <label htmlFor="house-val">Value</label>
                <input id="house-val" type="number" value={form.value} onChange={(e) => setForm({ ...form, value: Number(e.target.value) })} required />
              </div>
              <div className="field">
                <label htmlFor="house-name">House Name (max 20)</label>
                <input id="house-name" value={form.houseName} onChange={(e) => setForm({ ...form, houseName: e.target.value })} />
              </div>
              <div className="field">
                <label htmlFor="house-num">House Number (max 4)</label>
                <input id="house-num" value={form.houseNumber} onChange={(e) => setForm({ ...form, houseNumber: e.target.value })} />
              </div>
              <div className="field">
                <label htmlFor="house-postcode">Postcode (max 8)</label>
                <input id="house-postcode" value={form.postcode} onChange={(e) => setForm({ ...form, postcode: e.target.value })} required />
              </div>
            </div>
            <div className="btn-row">
              <button type="submit" className="btn btn-primary">
                {tab === 'add' ? 'Create House Policy' : 'Update House Policy'}
              </button>
            </div>
          </form>
        )}
      </div>

      {record && (
        <div className="card" data-testid="house-result">
          <h2 style={{ marginTop: 0, fontSize: '1.1rem' }}>
            House Policy #{record.policyNumber} (Customer #{record.customerNumber})
          </h2>
          <div className="detail-grid">
            <div className="detail-item"><div className="detail-label">Property Type</div><div className="detail-value">{record.propertyType}</div></div>
            <div className="detail-item"><div className="detail-label">Bedrooms</div><div className="detail-value">{record.bedrooms}</div></div>
            <div className="detail-item"><div className="detail-label">Value</div><div className="detail-value">{record.value}</div></div>
            <div className="detail-item"><div className="detail-label">Property Address</div><div className="detail-value">{[record.houseNumber, record.houseName].filter(Boolean).join(' ') || '—'}</div></div>
            <div className="detail-item"><div className="detail-label">Postcode</div><div className="detail-value">{record.postcode}</div></div>
            <div className="detail-item"><div className="detail-label">Issue / Expiry</div><div className="detail-value">{record.issueDate} → {record.expiryDate}</div></div>
            <div className="detail-item"><div className="detail-label">Last Changed</div><div className="detail-value">{record.lastChanged}</div></div>
          </div>
        </div>
      )}
    </div>
  );
};
