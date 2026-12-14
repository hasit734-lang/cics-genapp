import React, { useState } from 'react';
import { api, EndowmentPolicy } from '../api';
import { StatusBanner } from '../components/StatusBanner';

const EMPTY_ENDOWMENT: EndowmentPolicy = {
  customerNumber: 8,
  issueDate: '2026-01-01',
  expiryDate: '2041-01-01',
  lastChanged: '',
  withProfits: 'Y',
  equities: 'Y',
  managedFund: 'N',
  fundName: 'LIONTMR',
  term: 15,
  sumAssured: 250000,
  lifeAssured: 'Jane Doe',
};

type Tab = 'inquire' | 'add' | 'update' | 'delete';

export const EndowmentPage: React.FC = () => {
  const [tab, setTab] = useState<Tab>('inquire');
  const [custNum, setCustNum] = useState('8');
  const [polNum, setPolNum] = useState('4');
  const [record, setRecord] = useState<EndowmentPolicy | null>(null);
  const [form, setForm] = useState<EndowmentPolicy>(EMPTY_ENDOWMENT);
  const [status, setStatus] = useState<{ rc: string | null; msg: string | null }>({ rc: null, msg: null });

  const handleInquire = async (e: React.FormEvent) => {
    e.preventDefault();
    const res = await api.inquireEndowment(Number(custNum), Number(polNum));
    setStatus({ rc: res.returnCode, msg: res.message });
    setRecord(res.data);
  };

  const handleAdd = async (e: React.FormEvent) => {
    e.preventDefault();
    const res = await api.addEndowment(form);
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
    const res = await api.updateEndowment(Number(custNum), Number(polNum), form);
    setStatus({ rc: res.returnCode, msg: res.message });
    if (res.data) {
      setRecord(res.data);
      setForm(res.data);
    }
  };

  const handleDelete = async (e: React.FormEvent) => {
    e.preventDefault();
    const res = await api.deleteEndowment(Number(custNum), Number(polNum));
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
        <h1>Endowment Policy Management</h1>
        <span className="tx-tag">Transaction SSP2 · 01IEND / 01AEND / 01UEND / 01DEND</span>
      </div>

      <div className="card card-accent endowment">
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
                <label htmlFor="end-cust">Customer Number</label>
                <input id="end-cust" type="number" value={custNum} onChange={(e) => setCustNum(e.target.value)} required />
              </div>
              <div className="field">
                <label htmlFor="end-pol">Policy Number</label>
                <input id="end-pol" type="number" value={polNum} onChange={(e) => setPolNum(e.target.value)} required />
              </div>
            </div>
            <div className="btn-row">
              <button type="submit" className={`btn ${tab === 'delete' ? 'btn-danger' : 'btn-primary'}`}>
                {tab === 'inquire' ? 'Inquire Endowment Policy' : 'Delete Endowment Policy'}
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
                <label htmlFor="end-form-cust">Customer Number</label>
                <input
                  id="end-form-cust"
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
                    <label htmlFor="end-form-pol">Policy Number</label>
                    <input id="end-form-pol" type="number" value={polNum} onChange={(e) => setPolNum(e.target.value)} required />
                  </div>
                  <div className="field">
                    <label htmlFor="end-last-changed">Last Changed</label>
                    <input id="end-last-changed" value={form.lastChanged || ''} onChange={(e) => setForm({ ...form, lastChanged: e.target.value })} required />
                  </div>
                </>
              )}
              <div className="field">
                <label htmlFor="end-issue">Issue Date</label>
                <input id="end-issue" type="date" value={form.issueDate} onChange={(e) => setForm({ ...form, issueDate: e.target.value })} required />
              </div>
              <div className="field">
                <label htmlFor="end-expiry">Expiry Date</label>
                <input id="end-expiry" type="date" value={form.expiryDate} onChange={(e) => setForm({ ...form, expiryDate: e.target.value })} required />
              </div>
              <div className="field">
                <label htmlFor="end-wp">With Profits (Y/N)</label>
                <select id="end-wp" value={form.withProfits} onChange={(e) => setForm({ ...form, withProfits: e.target.value })}>
                  <option value="Y">Y</option>
                  <option value="N">N</option>
                </select>
              </div>
              <div className="field">
                <label htmlFor="end-eq">Equities (Y/N)</label>
                <select id="end-eq" value={form.equities} onChange={(e) => setForm({ ...form, equities: e.target.value })}>
                  <option value="Y">Y</option>
                  <option value="N">N</option>
                </select>
              </div>
              <div className="field">
                <label htmlFor="end-mf">Managed Fund (Y/N)</label>
                <select id="end-mf" value={form.managedFund} onChange={(e) => setForm({ ...form, managedFund: e.target.value })}>
                  <option value="Y">Y</option>
                  <option value="N">N</option>
                </select>
              </div>
              <div className="field">
                <label htmlFor="end-fund">Fund Name (max 10)</label>
                <input id="end-fund" value={form.fundName} onChange={(e) => setForm({ ...form, fundName: e.target.value })} required />
              </div>
              <div className="field">
                <label htmlFor="end-term">Term (Years)</label>
                <input id="end-term" type="number" value={form.term} onChange={(e) => setForm({ ...form, term: Number(e.target.value) })} required />
              </div>
              <div className="field">
                <label htmlFor="end-sum">Sum Assured</label>
                <input id="end-sum" type="number" value={form.sumAssured} onChange={(e) => setForm({ ...form, sumAssured: Number(e.target.value) })} required />
              </div>
              <div className="field">
                <label htmlFor="end-life">Life Assured (max 31)</label>
                <input id="end-life" value={form.lifeAssured} onChange={(e) => setForm({ ...form, lifeAssured: e.target.value })} required />
              </div>
            </div>
            <div className="btn-row">
              <button type="submit" className="btn btn-primary">
                {tab === 'add' ? 'Create Endowment Policy' : 'Update Endowment Policy'}
              </button>
            </div>
          </form>
        )}
      </div>

      {record && (
        <div className="card" data-testid="endowment-result">
          <h2 style={{ marginTop: 0, fontSize: '1.1rem' }}>
            Endowment Policy #{record.policyNumber} (Customer #{record.customerNumber})
          </h2>
          <div className="detail-grid">
            <div className="detail-item"><div className="detail-label">Fund Name</div><div className="detail-value">{record.fundName}</div></div>
            <div className="detail-item"><div className="detail-label">Life Assured</div><div className="detail-value">{record.lifeAssured}</div></div>
            <div className="detail-item"><div className="detail-label">Term</div><div className="detail-value">{record.term} yrs</div></div>
            <div className="detail-item"><div className="detail-label">Sum Assured</div><div className="detail-value">{record.sumAssured}</div></div>
            <div className="detail-item"><div className="detail-label">Flags (WP / EQ / MF)</div><div className="detail-value">{record.withProfits} / {record.equities} / {record.managedFund}</div></div>
            <div className="detail-item"><div className="detail-label">Issue / Expiry</div><div className="detail-value">{record.issueDate} → {record.expiryDate}</div></div>
            <div className="detail-item"><div className="detail-label">Last Changed</div><div className="detail-value">{record.lastChanged}</div></div>
          </div>
        </div>
      )}
    </div>
  );
};
