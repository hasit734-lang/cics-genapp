export interface ApiResponse<T> {
  returnCode: string;
  message: string;
  data: T | null;
}

export interface Customer {
  customerNumber?: number;
  firstName: string;
  lastName: string;
  dateOfBirth: string;
  houseName: string;
  houseNumber: string;
  postcode: string;
  phoneHome: string;
  phoneMobile: string;
  emailAddress: string;
  numPolicies?: number;
}

export interface MotorPolicy {
  policyNumber?: number;
  customerNumber: number;
  issueDate: string;
  expiryDate: string;
  lastChanged?: string;
  brokerId?: number;
  brokersReference?: string;
  payment?: number;
  make: string;
  model: string;
  value: number;
  regNumber: string;
  colour: string;
  cc: number;
  yearOfManufacture: string;
  premium: number;
  accidents: number;
}

export interface EndowmentPolicy {
  policyNumber?: number;
  customerNumber: number;
  issueDate: string;
  expiryDate: string;
  lastChanged?: string;
  brokerId?: number;
  brokersReference?: string;
  payment?: number;
  withProfits: string;
  equities: string;
  managedFund: string;
  fundName: string;
  term: number;
  sumAssured: number;
  lifeAssured: string;
  paddingData?: string;
}

export interface HousePolicy {
  policyNumber?: number;
  customerNumber: number;
  issueDate: string;
  expiryDate: string;
  lastChanged?: string;
  brokerId?: number;
  brokersReference?: string;
  payment?: number;
  propertyType: string;
  bedrooms: number;
  value: number;
  houseName: string;
  houseNumber: string;
  postcode: string;
}

export interface CommercialPolicy {
  policyNumber?: number;
  customerNumber: number;
  issueDate: string;
  expiryDate: string;
  lastChanged?: string;
  requestDate?: string;
  startDate?: string;
  renewalDate?: string;
  address: string;
  zipcode: string;
  latitudeN: string;
  longitudeW: string;
  customer: string;
  propertyType: string;
  firePeril: number;
  firePremium: number;
  crimePeril: number;
  crimePremium: number;
  floodPeril: number;
  floodPremium: number;
  weatherPeril: number;
  weatherPremium: number;
  status: number;
  rejectionReason: string;
}

const API_BASE = '/api/v1';

async function request<T>(path: string, options?: RequestInit): Promise<ApiResponse<T>> {
  const res = await fetch(`${API_BASE}${path}`, {
    headers: { 'Content-Type': 'application/json', ...(options?.headers || {}) },
    ...options,
  });
  let body: ApiResponse<T>;
  try {
    body = await res.json();
  } catch {
    body = {
      returnCode: '90',
      message: `Unexpected HTTP ${res.status} response`,
      data: null,
    };
  }
  return body;
}

export const api = {
  health: async () => {
    const res = await fetch(`${API_BASE}/health`);
    return res.json() as Promise<{ status: string; service: string; returnCode: string }>;
  },

  inquireCustomer: (customerNumber: number) =>
    request<Customer>(`/customers/${customerNumber}`),
  addCustomer: (payload: Customer) =>
    request<Customer>('/customers', { method: 'POST', body: JSON.stringify(payload) }),
  updateCustomer: (customerNumber: number, payload: Customer) =>
    request<Customer>(`/customers/${customerNumber}`, { method: 'PUT', body: JSON.stringify(payload) }),

  inquireMotor: (customerNumber: number, policyNumber: number) =>
    request<MotorPolicy>(`/policies/motor/${customerNumber}/${policyNumber}`),
  addMotor: (payload: MotorPolicy) =>
    request<MotorPolicy>('/policies/motor', { method: 'POST', body: JSON.stringify(payload) }),
  updateMotor: (customerNumber: number, policyNumber: number, payload: MotorPolicy) =>
    request<MotorPolicy>(`/policies/motor/${customerNumber}/${policyNumber}`, {
      method: 'PUT',
      body: JSON.stringify(payload),
    }),
  deleteMotor: (customerNumber: number, policyNumber: number) =>
    request<null>(`/policies/motor/${customerNumber}/${policyNumber}`, { method: 'DELETE' }),

  inquireEndowment: (customerNumber: number, policyNumber: number) =>
    request<EndowmentPolicy>(`/policies/endowment/${customerNumber}/${policyNumber}`),
  addEndowment: (payload: EndowmentPolicy) =>
    request<EndowmentPolicy>('/policies/endowment', { method: 'POST', body: JSON.stringify(payload) }),
  updateEndowment: (customerNumber: number, policyNumber: number, payload: EndowmentPolicy) =>
    request<EndowmentPolicy>(`/policies/endowment/${customerNumber}/${policyNumber}`, {
      method: 'PUT',
      body: JSON.stringify(payload),
    }),
  deleteEndowment: (customerNumber: number, policyNumber: number) =>
    request<null>(`/policies/endowment/${customerNumber}/${policyNumber}`, { method: 'DELETE' }),

  inquireHouse: (customerNumber: number, policyNumber: number) =>
    request<HousePolicy>(`/policies/house/${customerNumber}/${policyNumber}`),
  addHouse: (payload: HousePolicy) =>
    request<HousePolicy>('/policies/house', { method: 'POST', body: JSON.stringify(payload) }),
  updateHouse: (customerNumber: number, policyNumber: number, payload: HousePolicy) =>
    request<HousePolicy>(`/policies/house/${customerNumber}/${policyNumber}`, {
      method: 'PUT',
      body: JSON.stringify(payload),
    }),
  deleteHouse: (customerNumber: number, policyNumber: number) =>
    request<null>(`/policies/house/${customerNumber}/${policyNumber}`, { method: 'DELETE' }),

  searchCommercial: (params: { customerNumber?: string; policyNumber?: string; postcode?: string }) => {
    const qs = new URLSearchParams();
    if (params.customerNumber?.trim()) qs.set('customerNumber', params.customerNumber.trim());
    if (params.policyNumber?.trim()) qs.set('policyNumber', params.policyNumber.trim());
    if (params.postcode?.trim()) qs.set('postcode', params.postcode.trim());
    return request<CommercialPolicy[]>(`/policies/commercial?${qs.toString()}`);
  },
  addCommercial: (payload: CommercialPolicy) =>
    request<CommercialPolicy>('/policies/commercial', { method: 'POST', body: JSON.stringify(payload) }),
  deleteCommercial: (customerNumber: number, policyNumber: number) =>
    request<null>(`/policies/commercial/${customerNumber}/${policyNumber}`, { method: 'DELETE' }),
};
