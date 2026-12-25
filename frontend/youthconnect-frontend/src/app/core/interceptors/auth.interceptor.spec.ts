import { HttpClient, provideHttpClient, withInterceptors } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';
import { Router } from '@angular/router';
import { SessionService } from '@core/services/session.service';
import { authInterceptor } from './auth.interceptor';

describe('authInterceptor', () => {
  let http: HttpClient;
  let backend: HttpTestingController;
  let session: SessionService;
  let router: jasmine.SpyObj<Router>;

  beforeEach(() => {
    router = jasmine.createSpyObj<Router>('Router', ['navigate']);
    TestBed.configureTestingModule({
      providers: [
        provideHttpClient(withInterceptors([authInterceptor])),
        provideHttpClientTesting(),
        { provide: Router, useValue: router },
      ],
    });
    http = TestBed.inject(HttpClient);
    backend = TestBed.inject(HttpTestingController);
    session = TestBed.inject(SessionService);
    session.startSkOfficial({ success: true, message: '', token: 'first', adminId: 3 });
  });

  afterEach(() => session.clear());

  const failWith = (status: number, beforeReply = () => {}) => {
    http.get('/api/data').subscribe({ error: () => {} });
    const call = backend.expectOne('/api/data');
    expect(call.request.headers.get('Authorization')).toBe('Bearer first');
    beforeReply();
    call.flush('', { status, statusText: 'Error' });
  };

  it('goes to the login page of the role when the login is no longer accepted', () => {
    failWith(401);
    expect(session.token).toBeNull();
    expect(router.navigate).toHaveBeenCalledWith(['/sk-official/login']);
  });

  it('stays logged in when only the action is refused', () => {
    failWith(403);
    expect(session.token).toBe('first');
    expect(router.navigate).not.toHaveBeenCalled();
  });

  it('keeps a newer login when an old reply arrives late', () => {
    failWith(401, () =>
      session.startSkOfficial({ success: true, message: '', token: 'second', adminId: 3 }),
    );
    expect(session.token).toBe('second');
  });
});
