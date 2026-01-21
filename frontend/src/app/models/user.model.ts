export interface User {
  id: number;
  firstName: string;
  lastName: string;
  email: string;
  loginId: string;
  contactNumber: string;
  role?: string;
}

export interface RegisterRequest {
  firstName: string;
  lastName: string;
  email: string;
  loginId: string;
  password: string;
  confirmPassword: string;
  contactNumber: string;
}

export interface LoginRequest {
  loginId: string;
  password: string;
}
