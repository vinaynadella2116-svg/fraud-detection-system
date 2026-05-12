import axios from 'axios';

const AUTH_URL = 'http://localhost:8081';
const TXN_URL = 'http://localhost:8082';
const FRAUD_URL = 'http://localhost:8083';

const authClient = axios.create({ baseURL: AUTH_URL });
const txnClient = axios.create({ baseURL: TXN_URL });
const fraudClient = axios.create({ baseURL: FRAUD_URL });

const setAuthHeader = (token: string) => {
  txnClient.defaults.headers.common['Authorization'] = `Bearer ${token}`;
  fraudClient.defaults.headers.common['Authorization'] = `Bearer ${token}`;
};

export const authApi = {
  login: (email: string, password: string) =>
    authClient.post('/api/v1/auth/login', { email, password }),
  register: (data: {
    firstName: string; lastName: string;
    email: string; password: string;
  }) => authClient.post('/api/v1/auth/register', data),
};

export const transactionApi = {
  submit: (data: any, userId: string, token: string) =>
    txnClient.post('/api/v1/transactions', data, {
      headers: {
        'Authorization': `Bearer ${token}`,
        'X-User-Id': userId
      }
    }),
  getAll: (userId: string, token: string) =>
    txnClient.get('/api/v1/transactions', {
      headers: {
        'Authorization': `Bearer ${token}`,
        'X-User-Id': userId
      }
    }),
};

export const fraudApi = {
  getAlerts: (token: string) =>
    fraudClient.get('/api/v1/fraud/alerts', {
      headers: { 'Authorization': `Bearer ${token}` }
    }),
};

export { setAuthHeader };
