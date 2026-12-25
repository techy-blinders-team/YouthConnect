import { AttendanceResponse } from '@core/services/event.service';
import {
  YouthProfileAccount,
  YouthUserAccount,
} from '@core/services/youth-member-management.service';
import { matchesSearch } from '@shared/utils/search';

export interface Attendee {
  attendanceId: number;
  userId: number;
  youthId: number;
  name: string;
  email: string;
  contactNumber: string;
  approvalStatus: AttendanceResponse['approvalStatus'];
  registeredAt: string;
  isAttended: boolean;
  attendedAt?: string;
}

/** Joins the people who joined an event with their account and profile. */
export function toAttendees(
  attendances: AttendanceResponse[],
  users: YouthUserAccount[],
  profiles: YouthProfileAccount[],
): Attendee[] {
  const userById = new Map(users.map((user) => [user.userId, user]));
  const profileByYouthId = new Map(profiles.map((profile) => [profile.youthId, profile]));

  return attendances.map((attendance) => {
    const user = userById.get(attendance.userId);
    const profile = user && profileByYouthId.get(user.youthId);

    return {
      attendanceId: attendance.attendanceId,
      userId: attendance.userId,
      youthId: user?.youthId || 0,
      name: profile
        ? `${profile.firstName || ''} ${profile.lastName || ''}`.trim()
        : 'Unknown User',
      email: user?.email || 'No email',
      contactNumber: profile?.contactNumber || 'N/A',
      approvalStatus: attendance.approvalStatus || 'pending',
      registeredAt: attendance.registeredAt,
      isAttended: attendance.isAttended ?? false,
      attendedAt: attendance.attendedAt ?? undefined,
    };
  });
}

export function attendeeMatches(attendee: Attendee, search: string): boolean {
  return matchesSearch(search, [attendee.name, attendee.email, attendee.contactNumber]);
}

export interface AttendeeCounts {
  pending: number;
  approved: number;
  rejected: number;
  /** Approved attendees who came. */
  attended: number;
  /** Approved attendees who are not marked as present. */
  absent: number;
}

export function countAttendees(attendees: Attendee[]): AttendeeCounts {
  const withStatus = (status: Attendee['approvalStatus']) =>
    attendees.filter((attendee) => attendee.approvalStatus === status);
  const approved = withStatus('approved');
  const attended = approved.filter((attendee) => attendee.isAttended).length;

  return {
    pending: withStatus('pending').length,
    approved: approved.length,
    rejected: withStatus('rejected').length,
    attended,
    absent: approved.length - attended,
  };
}
