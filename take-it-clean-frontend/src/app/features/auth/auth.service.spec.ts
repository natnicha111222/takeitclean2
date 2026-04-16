import { TestBed } from '@angular/core/testing';
import { HttpClientTestingModule, HttpTestingController } from '@angular/common/http/testing';
import { AuthService } from './auth.service';

describe('AuthService', () => {
  let service: AuthService;
  let httpMock: HttpTestingController;

  beforeEach(() => {
    TestBed.configureTestingModule({
      imports: [HttpClientTestingModule],
      providers: [AuthService]
    });
    service = TestBed.inject(AuthService);
    httpMock = TestBed.inject(HttpTestingController);
    localStorage.clear();
  });

  afterEach(() => {
    httpMock.verify();
    localStorage.clear();
  });

  it('should be created', () => {
    expect(service).toBeTruthy();
  });

  it('should return false when not logged in', () => {
    expect(service.isLoggedIn()).toBeFalse();
  });

  it('should return true after login saves token', () => {
    localStorage.setItem('access_token', 'test-token');
    expect(service.isLoggedIn()).toBeTrue();
  });

  it('should clear token on logout', () => {
    localStorage.setItem('access_token', 'test-token');
    service.logout();
    expect(service.isLoggedIn()).toBeFalse();
  });

  it('should call login API and save token', () => {
    const mockResponse = {
      success: true, message: 'Success', code: 'SUCCESS',
      data: { accessToken: 'jwt-token', role: 'USER', username: 'somchai' },
      timestamp: new Date().toISOString()
    };

    service.login({ username: 'somchai', password: 'test1234', rememberMe: false })
      .subscribe(res => {
        expect(res.success).toBeTrue();
        expect(localStorage.getItem('access_token')).toBe('jwt-token');
        expect(localStorage.getItem('user_role')).toBe('USER');
      });

    const req = httpMock.expectOne(req => req.url.includes('/auth/login'));
    expect(req.request.method).toBe('POST');
    req.flush(mockResponse);
  });

  it('should return username from localStorage', () => {
    localStorage.setItem('username', 'somchai');
    expect(service.getUsername()).toBe('somchai');
  });

  it('should return role from localStorage', () => {
    localStorage.setItem('user_role', 'TECHNICIAN');
    expect(service.getRole()).toBe('TECHNICIAN');
  });
});
