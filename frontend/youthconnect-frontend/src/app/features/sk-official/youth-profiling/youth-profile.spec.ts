import {
  YouthMemberListItem,
  YouthProfileAccount,
  YouthUserAccount,
} from '@core/services/youth-member-management.service';
import { accountState, toYouthMembers } from './youth-profile';

describe('youth profile helpers', () => {
  const member = (status: string, isActive: boolean) =>
    ({ status, isActive }) as YouthMemberListItem;

  it('tells the state of an account', () => {
    expect(accountState(member('PENDING', true))).toBe('pending');
    expect(accountState(member('rejected', false))).toBe('rejected');
    expect(accountState(member('approved', true))).toBe('approved');
    expect(accountState(member('approved', false))).toBe('deactivated');
    expect(accountState(member('', true))).toBe('pending');
  });

  it('joins profiles with their accounts', () => {
    const users = [
      { userId: 9, youthId: 1, email: 'ana@example.com', isActive: false, status: 'approved' },
    ] as YouthUserAccount[];
    const profiles = [
      { youthId: 1, firstName: 'Ana' },
      { youthId: 2, firstName: 'Ben' },
    ] as YouthProfileAccount[];
    const [ana, ben] = toYouthMembers(users, profiles);

    expect([ana.userId, ana.email, ana.isActive, ana.status]).toEqual([
      9,
      'ana@example.com',
      false,
      'approved',
    ]);
    expect([ben.userId, ben.email, ben.isActive, ben.status]).toEqual([0, '', true, 'pending']);
  });
});
