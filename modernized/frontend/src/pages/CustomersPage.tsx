import React, { useState } from 'react';
import { api, Customer } from '../api';
import { StatusBanner } from '../components/StatusBanner';

const EMPTY_CUSTOMER: Customer = {
  firstName: '',
  lastName: '',
  dateOfBirth: '1990-01-01',
  houseName: '',
  houseNumber: '',
  postcode: '',
  phoneHome: '',
  phoneMobile: '',
  emailAddress: '',
};

type Tab = 'inquire' | 'add' | 'update';

export const CustomersPage: React.FC = () => {
  const [tab, setTab] = useState<Tab>('inquire');
  const [lookupId, setLookupId] = useState('1');
  const [record, setRecord] = useState<Customer | null>(null);
  const [form, setForm] = useState<Customer>(EMPTY_CUSTOMER);
  const [updateId, setUpdateId] = useState('1');
  const [status, setStatus] = useState<{ rc: string | null; msg: string | null }>({ rc: null, msg: null });

  const handleInquire = async (e: React.FormEvent) => {
    e.preventDefault();
    const id = Number(lookupId);
    if (!id) return;
    const res = await api.inquireCustomer(id);
    setStatus({ rc: res.returnCode, msg: res.message });
    setRecord(res.data);
  };

  const handleAdd = async (e: React.FormEvent) => {
    e.preventDefault();
    const res = await api.addCustomer(form);
    setStatus({ rc: res.returnCode, msg: res.message });
    if (res.data) {
      setRecord(res.data);
      setLookupId(String(res.data.customerNumber));
    }
  };

  const handleUpdate = async (e: React.FormEvent) => {
    e.preventDefault();
    const id = Number(updateId);
    if (!id) return;
    const res = await api.updateCustomer(id, form);
    setStatus({ rc: res.returnCode, msg: res.message });
    if (res.data) {
      setRecord(res.data);
    }
  };

  const loadForUpdate = () => {
    if (!record || !record.customerNumber) return;
    setUpdateId(String(record.customerNumber));
    setForm({ ...record });
    setTab('update');
  };

  return (
    <div>
      <div className="page-header">
        <h1>Customer Management</h1>
        <span className="tx-tag">Transaction SSC1 · LGICUS01 / LGACUS01 / LGUCUS01</span>
      </div>

      <div className="card card-accent customer">
        <div className="tabs" role="tablist">
          {(['inquire', 'add', 'update'] as Tab[]).map((t) => (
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
              {t === 'inquire' ? 'Inquire' : t === 'add' ? 'Add Customer' : 'Update Customer'}
            </button>
          ))}
        </div>

        <StatusBanner returnCode={status.rc} message={status.msg} />

        {tab === 'inquire' && (
          <form onSubmit={handleInquire}>
            <div className="form-grid">
              <div className="field">
                <label htmlFor="cust-lookup-id">Customer Number</label>
                <input
                  id="cust-lookup-id"
                  type="number"
                  value={lookupId}
                  onChange={(e) => setLookupId(e.target.value)}
                  required
                />
              </div>
            </div>
            <div className="btn-row">
              <button type="submit" className="btn btn-primary">
                Inquire Customer
              </button>
              {record && (
                <button type="button" className="btn btn-secondary" onClick={loadForUpdate}>
                  Edit This Customer
                </button>
              )}
            </div>
          </form>
        )}

        {(tab === 'add' || tab === 'update') && (
          <form onSubmit={tab === 'add' ? handleAdd : handleUpdate}>
            <div className="form-grid">
              {tab === 'update' && (
                <div className="field">
                  <label htmlFor="cust-update-id">Customer Number</label>
                  <input
                    id="cust-update-id"
                    type="number"
                    value={updateId}
                    onChange={(e) => setUpdateId(e.target.value)}
                    required
                  />
                </div>
              )}
              <div className="field">
                <label htmlFor="cust-first-name">First Name (max 10)</label>
                <input
                  id="cust-first-name"
                  value={form.firstName}
                  onChange={(e) => setForm({ ...form, firstName: e.target.value })}
                  required
                />
              </div>
              <div className="field">
                <label htmlFor="cust-last-name">Last Name (max 20)</label>
                <input
                  id="cust-last-name"
                  value={form.lastName}
                  onChange={(e) => setForm({ ...form, lastName: e.target.value })}
                  required
                />
              </div>
              <div className="field">
                <label htmlFor="cust-dob">Date of Birth</label>
                <input
                  id="cust-dob"
                  type="date"
                  value={form.dateOfBirth}
                  onChange={(e) => setForm({ ...form, dateOfBirth: e.target.value })}
                  required
                />
              </div>
              <div className="field">
                <label htmlFor="cust-house-name">House Name (max 20)</label>
                <input
                  id="cust-house-name"
                  value={form.houseName}
                  onChange={(e) => setForm({ ...form, houseName: e.target.value })}
                />
              </div>
              <div className="field">
                <label htmlFor="cust-house-num">House Number (max 4)</label>
                <input
                  id="cust-house-num"
                  value={form.houseNumber}
                  onChange={(e) => setForm({ ...form, houseNumber: e.target.value })}
                />
              </div>
              <div className="field">
                <label htmlFor="cust-postcode">Postcode (max 8, auto-uppercased)</label>
                <input
                  id="cust-postcode"
                  value={form.postcode}
                  onChange={(e) => setForm({ ...form, postcode: e.target.value })}
                />
              </div>
              <div className="field">
                <label htmlFor="cust-phone-home">Home Phone (max 20)</label>
                <input
                  id="cust-phone-home"
                  value={form.phoneHome}
                  onChange={(e) => setForm({ ...form, phoneHome: e.target.value })}
                />
              </div>
              <div className="field">
                <label htmlFor="cust-phone-mobile">Mobile Phone (max 20)</label>
                <input
                  id="cust-phone-mobile"
                  value={form.phoneMobile}
                  onChange={(e) => setForm({ ...form, phoneMobile: e.target.value })}
                />
              </div>
              <div className="field">
                <label htmlFor="cust-email">Email Address (max 100)</label>
                <input
                  id="cust-email"
                  type="email"
                  value={form.emailAddress}
                  onChange={(e) => setForm({ ...form, emailAddress: e.target.value })}
                />
              </div>
            </div>
            <div className="btn-row">
              <button type="submit" className="btn btn-primary">
                {tab === 'add' ? 'Create Customer' : 'Save Customer Changes'}
              </button>
              <button
                type="button"
                className="btn btn-secondary"
                onClick={() => setForm(EMPTY_CUSTOMER)}
              >
                Reset
              </button>
            </div>
          </form>
        )}
      </div>

      {record && (
        <div className="card" data-testid="customer-result">
          <h2 style={{ marginTop: 0, fontSize: '1.1rem' }}>
            Customer #{record.customerNumber} — {record.firstName} {record.lastName}
          </h2>
          <div className="detail-grid">
            <div className="detail-item">
              <div className="detail-label">Customer Number</div>
              <div className="detail-value" data-testid="customer-number">
                {record.customerNumber}
              </div>
            </div>
            <div className="detail-item">
              <div className="detail-label">Date of Birth</div>
              <div className="detail-value">{record.dateOfBirth}</div>
            </div>
            <div className="detail-item">
              <div className="detail-label">Address</div>
              <div className="detail-value">
                {[record.houseNumber, record.houseName].filter(Boolean).join(' ') || '—'}
              </div>
            </div>
            <div className="detail-item">
              <div className="detail-label">Postcode</div>
              <div className="detail-value" data-testid="customer-postcode">
                {record.postcode || '—'}
              </div>
            </div>
            <div className="detail-item">
              <div className="detail-label">Home Phone</div>
              <div className="detail-value">{record.phoneHome || '—'}</div>
            </div>
            <div className="detail-item">
              <div className="detail-label">Mobile Phone</div>
              <div className="detail-value">{record.phoneMobile || '—'}</div>
            </div>
            <div className="detail-item">
              <div className="detail-label">Email</div>
              <div className="detail-value">{record.emailAddress || '—'}</div>
            </div>
            <div className="detail-item">
              <div className="detail-label">Active Policies</div>
              <div className="detail-value">{record.numPolicies ?? 0}</div>
            </div>
          </div>
        </div>
      )}
    </div>
  );
};
