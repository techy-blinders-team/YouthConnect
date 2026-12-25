import {
  UserApprovalStatus,
  YouthMemberListItem,
  YouthProfileAccount,
  YouthUserAccount,
} from '@core/services/youth-member-management.service';

/** Where a youth stands: a deactivated account is an approved one that was turned off. */
export type AccountState = 'pending' | 'approved' | 'rejected' | 'deactivated';

export function toApprovalStatus(status?: string | null): UserApprovalStatus {
  const normalized = (status ?? '').trim().toLowerCase();
  return normalized === 'approved' || normalized === 'rejected' ? normalized : 'pending';
}

export function accountState(profile: YouthMemberListItem): AccountState {
  const status = toApprovalStatus(profile.status);
  return status === 'approved' && !profile.isActive ? 'deactivated' : status;
}

/** Joins every youth profile with its login account. */
export function toYouthMembers(
  users: YouthUserAccount[],
  profiles: YouthProfileAccount[],
): YouthMemberListItem[] {
  const userByYouthId = new Map(users.map((user) => [user.youthId, user]));

  return profiles.map((profile) => {
    const user = userByYouthId.get(profile.youthId);
    const classification = profile.youthClassification;

    return {
      userId: user?.userId || 0,
      youthId: profile.youthId,
      firstName: profile.firstName,
      middleName: profile.middleName || null,
      lastName: profile.lastName,
      suffix: profile.suffix || null,
      email: user?.email || '',
      gender: profile.gender,
      birthday: profile.birthday,
      contactNumber: profile.contactNumber,
      completeAddress: profile.completeAddress,
      civilStatus: profile.civilStatus,
      isActive: user?.isActive ?? true,
      status: toApprovalStatus(user?.status),
      createdAt: user?.createdAt || profile.createdAt,
      youthClassification: classification && {
        ...classification,
        skVoter: classification.skVoter || false,
        nationalVoter: classification.nationalVoter || false,
        pastVoter: classification.pastVoter || false,
        numAttended: classification.numAttended || 0,
      },
    };
  });
}
