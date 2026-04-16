export type UserRole = 'USER' | 'TECHNICIAN';

export interface AuthUser {
  userId?: number;
  username: string;
  role: UserRole;
  accessToken: string;
}
