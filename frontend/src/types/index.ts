export interface Transaction {
  id: string;
  userId: string;
  maskedCardNumber: string;
  amount: number;
  currency: string;
  merchantId: string;
  status: string;
  riskScore: number | null;
  isFraudulent: boolean;
  timestamp: string;
}

export interface FraudAlert {
  id: string;
  transactionId: string;
  ruleScore: number;
  mlScore: number;
  finalRiskScore: number;
  isFraudulent: boolean;
  status: string;
  ruleViolations: string;
  createdAt: string;
}

export interface User {
  userId: string;
  email: string;
  firstName: string;
  lastName: string;
  role: string;
  accessToken: string;
}
