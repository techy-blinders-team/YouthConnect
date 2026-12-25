import { AttendanceResponse } from '@core/services/event.service';
import {
  YouthProfileAccount,
  YouthUserAccount,
} from '@core/services/youth-member-management.service';
import { Attendee, attendeeMatches, countAttendees, toAttendees } from './attendee';

describe('event attendees', () => {
  it('joins attendances with accounts and profiles', () => {
    const attendances = [
      { attendanceId: 1, userId: 5, approvalStatus: 'approved', isAttended: true },
      { attendanceId: 2, userId: 6 },
    ] as AttendanceResponse[];
    const users = [{ userId: 5, youthId: 50, email: 'ana@example.com' }] as YouthUserAccount[];
    const profiles = [
      { youthId: 50, firstName: 'Ana', lastName: 'Cruz', contactNumber: '0917' },
    ] as YouthProfileAccount[];
    const [ana, unknown] = toAttendees(attendances, users, profiles);

    expect([ana.name, ana.email, ana.contactNumber, ana.youthId, ana.isAttended]).toEqual([
      'Ana Cruz',
      'ana@example.com',
      '0917',
      50,
      true,
    ]);
    expect([
      unknown.name,
      unknown.email,
      unknown.contactNumber,
      unknown.youthId,
      unknown.approvalStatus,
    ]).toEqual(['Unknown User', 'No email', 'N/A', 0, 'pending']);
  });

  it('counts only approved people as attended or absent', () => {
    const attendee = (approvalStatus: string, isAttended = false) =>
      ({ approvalStatus, isAttended }) as Attendee;
    expect(
      countAttendees([
        attendee('approved', true),
        attendee('approved'),
        attendee('approved'),
        attendee('pending', true),
        attendee('rejected'),
      ]),
    ).toEqual({ pending: 1, approved: 3, rejected: 1, attended: 1, absent: 2 });
  });

  it('searches by name, email and contact number', () => {
    const ana = { name: 'Ana Cruz', email: 'a@example.com', contactNumber: '0917' } as Attendee;
    expect(['cruz', 'EXAMPLE', '091'].every((search) => attendeeMatches(ana, search))).toBeTrue();
    expect(attendeeMatches(ana, 'ben')).toBeFalse();
  });
});
