import { SessionService } from './session.service';

const tokenExpiringIn = (seconds: number): string =>
  `header.${btoa(JSON.stringify({ exp: Math.floor(Date.now() / 1000) + seconds }))}.signature`;

describe('SessionService', () => {
  let session: SessionService;

  beforeEach(() => {
    localStorage.clear();
    session = new SessionService();
  });

  afterEach(() => localStorage.clear());

  it('is active only while the token is valid', () => {
    expect(session.isActive()).toBeFalse();

    session.startAdmin({ success: true, message: '', token: tokenExpiringIn(60) });
    expect(session.isActive()).toBeTrue();

    session.startAdmin({ success: true, message: '', token: tokenExpiringIn(-60) });
    expect(session.isActive()).toBeFalse();

    session.startAdmin({ success: true, message: '', token: 'not-a-token' });
    expect(session.isActive()).toBeFalse();
  });

  it('keeps the youth account', () => {
    session.startYouth({ success: true, message: '', token: 't', userId: 4, youthId: 7, roleId: 1 });

    expect(session.role).toBe('youth');
    expect(session.youth?.youthId).toBe(7);
  });

  it('keeps the SK official account', () => {
    session.startSkOfficial({
      success: true, message: '', token: 't', adminId: 3, email: 'a@b.c', firstName: 'Ana', lastName: 'Cruz'
    });

    expect(session.role).toBe('sk-official');
    expect(session.skOfficial).toEqual({ adminId: 3, name: 'Ana Cruz', email: 'a@b.c' });
  });

  it('replaces the previous account on a new login', () => {
    session.startYouth({ success: true, message: '', token: 't', youthId: 7, roleId: 1 });
    session.startAdmin({ success: true, message: '', token: 'u', email: 'admin@b.c' });

    expect(session.role).toBe('admin');
    expect(session.token).toBe('u');
    expect(session.adminEmail).toBe('admin@b.c');
    expect(session.youth).toBeNull();
  });

  it('removes everything on clear, including keys from earlier versions', () => {
    localStorage.setItem('adminId', '3');
    session.startSkOfficial({ success: true, message: '', token: 't', adminId: 3 });

    session.clear();

    expect(localStorage.length).toBe(0);
    expect(session.skOfficial).toEqual({ adminId: 0, name: 'SK Official', email: '' });
  });
});
