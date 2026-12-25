import { CommonModule } from '@angular/common';
import { Component, computed, inject, input, model, output, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { SessionService } from '@core/services/session.service';
import {
  YouthMemberListItem,
  YouthMemberManagementService,
  YouthUserAccount,
} from '@core/services/youth-member-management.service';
import { Pagination } from '@shared/pagination/pagination';
import { pageItems } from '@shared/pagination/paging';
import { PageToasts } from '@shared/toast-stack/page-toasts';
import { ProfileDetailsModal } from '../profile-details-modal/profile-details-modal';
import { matchesSearch } from '@shared/utils/search';
import { AccountState, accountState, toApprovalStatus } from '../youth-profile';

type ApprovalAction = 'approve' | 'reject' | 'reactivate';

const MESSAGE_MS = 3000;

/** Side panel to approve, reject and reactivate youth accounts. */
@Component({
  selector: 'app-approval-panel',
  imports: [CommonModule, FormsModule, Pagination, ProfileDetailsModal],
  templateUrl: './approval-panel.html',
  styleUrl: './approval-panel.scss',
})
export class ApprovalPanel {
  private readonly youthMembers = inject(YouthMemberManagementService);
  private readonly session = inject(SessionService);
  private readonly toasts = inject(PageToasts);

  readonly open = model(false);
  readonly profiles = input.required<YouthMemberListItem[]>();
  /** A profile with its new account status. */
  readonly profileChange = output<YouthMemberListItem>();
  /** Asks the page to load the profiles again. */
  readonly reload = output<void>();

  protected readonly pageSize = 15;
  protected readonly page = signal(1);
  protected readonly filter = signal<AccountState>('pending');
  protected readonly search = signal('');
  protected readonly message = signal('');
  protected readonly error = signal('');
  protected readonly updating = signal<{ userId: number; action: ApprovalAction } | null>(null);
  protected readonly detailsProfile = signal<YouthMemberListItem | null>(null);
  protected readonly rejectingProfile = signal<YouthMemberListItem | null>(null);
  protected readonly rejectionReason = signal('');

  protected readonly shownProfiles = computed(() =>
    this.profiles().filter(
      (profile) =>
        accountState(profile) === this.filter() &&
        matchesSearch(this.search(), [
          profile.firstName,
          profile.middleName,
          profile.lastName,
          profile.email,
          profile.contactNumber,
        ]),
    ),
  );
  protected readonly pageProfiles = computed(() =>
    pageItems(this.shownProfiles(), this.page(), this.pageSize),
  );

  protected readonly accountState = accountState;

  protected countOf(state: AccountState): number {
    return this.profiles().filter((profile) => accountState(profile) === state).length;
  }

  protected isUpdating(profile: YouthMemberListItem, action: ApprovalAction): boolean {
    const updating = this.updating();
    return updating?.userId === profile.userId && updating.action === action;
  }

  protected close(): void {
    if (this.updating() !== null) {
      return;
    }

    this.open.set(false);
    this.clearMessages();
  }

  protected setFilter(filter: AccountState): void {
    this.filter.set(filter);
    this.setSearch('');
  }

  protected setSearch(search: string): void {
    this.search.set(search);
    this.page.set(1);
  }

  protected approve(profile: YouthMemberListItem): void {
    if (!this.start(profile, 'approve')) {
      return;
    }

    this.youthMembers.approveUser(profile.userId, this.session.skOfficial.adminId).subscribe({
      next: (user) => {
        this.finish(profile, user, 'approved');
        this.detailsProfile.set(null);
      },
      error: (error) =>
        this.fail('Failed to update registration approval status. Please try again.', error),
    });
  }

  protected startRejecting(profile: YouthMemberListItem): void {
    this.rejectionReason.set('');
    this.rejectingProfile.set(profile);
  }

  protected rejectFromDetails(profile: YouthMemberListItem): void {
    this.detailsProfile.set(null);
    this.startRejecting(profile);
  }

  protected confirmRejection(profile: YouthMemberListItem): void {
    if (!this.rejectionReason().trim() || !this.start(profile, 'reject')) {
      return;
    }

    this.youthMembers.rejectUser(profile.userId, this.rejectionReason()).subscribe({
      next: (user) => {
        this.finish(profile, user, 'rejected');
        this.rejectingProfile.set(null);
      },
      error: (error) => this.fail('Failed to reject registration. Please try again.', error),
    });
  }

  protected reactivate(profile: YouthMemberListItem): void {
    if (!this.start(profile, 'reactivate')) {
      return;
    }

    this.youthMembers.reactivateUser(profile.userId).subscribe({
      next: () => {
        this.updating.set(null);
        this.showMessage(
          `Account for ${profile.firstName} ${profile.lastName} has been reactivated successfully!`,
        );
        this.reload.emit();
      },
      error: (error) => this.fail('Failed to reactivate account. Please try again.', error),
    });
  }

  private start(profile: YouthMemberListItem, action: ApprovalAction): boolean {
    this.clearMessages();

    // A profile without a login account has nothing to approve
    if (!profile.userId) {
      this.showError('Unable to update this account because its account data is incomplete.');
      return false;
    }

    this.updating.set({ userId: profile.userId, action });
    return true;
  }

  private finish(
    profile: YouthMemberListItem,
    user: YouthUserAccount,
    result: 'approved' | 'rejected',
  ): void {
    const fullName = `${profile.firstName} ${profile.lastName}`.trim();
    this.updating.set(null);
    this.profileChange.emit({
      ...profile,
      email: user.email,
      status: toApprovalStatus(user.status),
      isActive: user.isActive ?? result === 'approved',
    });
    this.showMessage(`${fullName} has been ${result}.`);
    this.toasts.show(`${fullName} has been ${result} successfully!`);
  }

  private fail(message: string, error: unknown): void {
    console.error(message, error);
    this.updating.set(null);
    this.showError(message);
  }

  private clearMessages(): void {
    this.message.set('');
    this.error.set('');
  }

  private showMessage(text: string): void {
    this.message.set(text);
    setTimeout(() => this.message.set(''), MESSAGE_MS);
  }

  private showError(text: string): void {
    this.error.set(text);
    setTimeout(() => this.error.set(''), MESSAGE_MS);
  }
}
