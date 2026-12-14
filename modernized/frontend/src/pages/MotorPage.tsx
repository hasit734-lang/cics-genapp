import React, { useState } from 'react';
import { api, MotorPolicy } from '../api';
import { StatusBanner } from '../components/StatusBanner';

const EMPTY_MOTOR: MotorPolicy = {
  customerNumber: 2,
  issueDate: '2026-01-01',
  expiryDate: '2027-01-01',
  lastChanged: '',
  make: '',
  model: '',
  value: 15000,
  regNumber: '',
  colour: '',
  cc: 1600,
  yearOfManufacture: '2023-01-01',
  premium: 650,
  accidents: 0,
};

type Tab = 'inquire' | 'add' | 'update' | 'delete';

export const MotorPage: React.FC = () => {
  const [tab, setTab] = useState<Tab>('inquire');
  const [custNum, setCustNum] = useState('2');
  const [polNum, setPolNum] = useState('1');
  const [record, setRecord] = useState<MotorPolicy | null>(null);
  const [form, setForm] = useState<MotorPolicy>(EMPTY_MOTOR);
  const [status, setStatus] = useState<{ rc: string | null; msg: string | null }>({ rc: null, msg: null });

  const handleInquire = async (e: React.FormEvent) => {
    e.preventDefault();
    const res = await api.inquireMotor(Number(custNum), Number(polNum));
    setStatus({ rc: res.returnCode, msg: res.message });
    setRecord(res.data);
  };

  const handleAdd = async (e: React.FormEvent) => {
    e.preventDefault();
    const res = await api.addMotor(form);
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
    const res = await api.updateMotor(Number(custNum), Number(polNum), form);
    setStatus({ rc: res.returnCode, msg: res.message });
    if (res.data) {
      setRecord(res.data);
      setForm(res.data);
    }
  };

  const handleDelete = async (e: React.FormEvent) => {
    e.preventDefault();
    const res = await api.deleteMotor(Number(custNum), Number(polNum));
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
        <h1>Motor Policy Management</h1>
        <span className="tx-tag">Transaction SSP1 · 01IMOT / 01AMOT / 01UMOT / 01DMOT</span>
      </div>

      <div className="card card-accent motor">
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
                <label htmlFor="motor-cust">Customer Number</label>
                <input id="motor-cust" type="number" value={custNum} onChange={(e) => setCustNum(e.target.value)} required />
              </div>
              <div className="field">
                <label htmlFor="motor-pol">Policy Number</label>
                <input id="motor-pol" type="number" value={polNum} onChange={(e) => setPolNum(e.target.value)} required />
              </div>
            </div>
            <div className="btn-row">
              <button type="submit" className={`btn ${tab === 'delete' ? 'btn-danger' : 'btn-primary'}`}>
                {tab === 'inquire' ? 'Inquire Motor Policy' : 'Delete Motor Policy'}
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
                <label htmlFor="motor-form-cust">Customer Number</label>
                <input
                  id="motor-form-cust"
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
                    <label htmlFor="motor-form-pol">Policy Number</label>
                    <input id="motor-form-pol" type="number" value={polNum} onChange={(e) => setPolNum(e.target.value)} required />
                  </div>
                  <div className="field">
                    <label htmlFor="motor-last-changed">Last Changed (Concurrency Token)</label>
                    <input
                      id="motor-last-changed"
                      value={form.lastChanged || ''}
                      onChange={(e) => setForm({ ...form, lastChanged: e.target.value })}
                      required
                    />
                  </div>
                </>
              )}
              <div className="field">
                <label htmlFor="motor-issue">Issue Date</label>
                <input id="motor-issue" type="date" value={form.issueDate} onChange={(e) => setForm({ ...form, issueDate: e.target.value })} required />
              </div>
              <div className="field">
                <label htmlFor="motor-expiry">Expiry Date</label>
                <input id="motor-expiry" type="date" value={form.expiryDate} onChange={(e) => setForm({ ...form, expiryDate: e.target.value })} required />
              </div>
              <div className="field">
                <label htmlFor="motor-make">Make (max 15)</label>
                <input id="motor-make" value={form.make} onChange={(e) => setForm({ ...form, make: e.target.value })} required />
              </div>
              <div className="field">
                <label htmlFor="motor-model">Model (max 15)</label>
                <input id="motor-model" value={form.model} onChange={(e) => setForm({ ...form, model: e.target.value })} required />
              </div>
              <div className="field">
                <label htmlFor="motor-value">Value</label>
                <input id="motor-value" type="number" value={form.value} onChange={(e) => setForm({ ...form, value: Number(e.target.value) })} required />
              </div>
              <div className="field">
                <label htmlFor="motor-reg">Registration (max 7)</label>
                <input id="motor-reg" value={form.regNumber} onChange={(e) => setForm({ ...form, regNumber: e.target.value })} required />
              </div>
              <div className="field">
                <label htmlFor="motor-colour">Colour (max 8)</label>
                <input id="motor-colour" value={form.colour} onChange={(e) => setForm({ ...form, colour: e.target.value })} required />
              </div>
              <div className="field">
                <label htmlFor="motor-cc">Engine CC</label>
                <input id="motor-cc" type="number" value={form.cc} onChange={(e) => setForm({ ...form, cc: Number(e.target.value) })} required />
              </div>
              <div className="field">
                <label htmlFor="motor-yom">Year of Manufacture</label>
                <input id="motor-yom" type="date" value={form.yearOfManufacture} onChange={(e) => setForm({ ...form, yearOfManufacture: e.target.value })} required />
              </div>
              <div className="field">
                <label htmlFor="motor-premium">Premium</label>
                <input id="motor-premium" type="number" value={form.premium} onChange={(e) => setForm({ ...form, premium: Number(e.target.value) })} required />
              </div>
              <div className="field">
                <label htmlFor="motor-accidents">Accidents</label>
                <input id="motor-accidents" type="number" value={form.accidents} onChange={(e) => setForm({ ...form, accidents: Number(e.target.value) })} required />
              </div>
            </div>
            <div className="btn-row">
              <button type="submit" className="btn btn-primary">
                {tab === 'add' ? 'Create Motor Policy' : 'Update Motor Policy'}
              </button>
            </div>
          </form>
        )}
      </div>

      {record && (
        <div className="card" data-testid="motor-result">
          <h2 style={{ marginTop: 0, fontSize: '1.1rem' }}>
            Motor Policy #{record.policyNumber} (Customer #{record.customerNumber})
          </h2>
          <div className="detail-grid">
            <div className="detail-item"><div className="detail-label">Make / Model</div><div className="detail-value">{record.make} {record.model}</div></div>
            <div className="detail-item"><div className="detail-label">Registration</div><div className="detail-value">{record.regNumber}</div></div>
            <div className="detail-item"><div className="detail-label">Colour</div><div className="detail-value">{record.colour}</div></div>
            <div className="detail-item"><div className="detail-label">Value</div><div className="detail-value">{record.value}</div></div>
            <div className="detail-item"><div className="detail-label">Engine CC</div><div className="detail-value">{record.cc}</div></div>
            <div className="detail-item"><div className="detail-label">Premium</div><div className="detail-value">{record.premium}</div></div>
            <div className="detail-item"><div className="detail-label">Accidents</div><div className="detail-value">{record.accidents}</div></div>
            <div className="detail-item"><div className="detail-label">Issue / Expiry</div><div className="detail-value">{record.issueDate} → {record.expiryDate}</div></div>
            <div className="detail-item"><div className="detail-label">Last Changed</div><div className="detail-value" data-testid="motor-last-changed">{record.lastChanged}</div></div>
          </div>
        </div>
      )}
    </div>
  );
};
