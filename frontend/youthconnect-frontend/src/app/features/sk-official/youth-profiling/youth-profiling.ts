import { CommonModule } from '@angular/common';
import { Component, OnInit, computed, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { forkJoin } from 'rxjs';
import {
  YouthMemberListItem,
  YouthMemberManagementService,
} from '@core/services/youth-member-management.service';
import { Pagination } from '@shared/pagination/pagination';
import { pageItems } from '@shared/pagination/paging';
import { PageToasts } from '@shared/toast-stack/page-toasts';
import { ToastStack } from '@shared/toast-stack/toast-stack';
import { YouthProfileExportService } from '../services/youth-profile-export.service';
import { ApprovalPanel } from './approval-panel/approval-panel';
import { EditProfileModal } from './edit-profile-modal/edit-profile-modal';
import { ProfileDetailsModal } from './profile-details-modal/profile-details-modal';
import { ageOf, formatLongDate } from '@shared/utils/dates';
import { matchesSearch } from '@shared/utils/search';
import { accountState, toYouthMembers } from './youth-profile';

/** The list of approved youth, with the panel where new registrations are approved. */
@Component({
  selector: 'app-youth-profiling',
  imports: [
    CommonModule,
    FormsModule,
    Pagination,
    ToastStack,
    ApprovalPanel,
    EditProfileModal,
    ProfileDetailsModal,
  ],
  providers: [PageToasts],
  templateUrl: './youth-profiling.html',
  styleUrl: './youth-profiling.scss',
})
export class YouthProfiling implements OnInit {
  private readonly youthMembers = inject(YouthMemberManagementService);
  private readonly exporter = inject(YouthProfileExportService);
  private readonly toasts = inject(PageToasts);

  protected readonly pageSize = 25;
  protected readonly page = signal(1);
  protected readonly search = signal('');
  protected readonly profiles = signal<YouthMemberListItem[]>([]);
  protected readonly isApprovalPanelOpen = signal(false);
  protected readonly viewedProfile = signal<YouthMemberListItem | null>(null);
  protected readonly editedProfile = signal<YouthMemberListItem | null>(null);
  protected readonly deactivatingProfile = signal<YouthMemberListItem | null>(null);
  protected isLoading = false;
  protected isDeactivating = false;
  protected errorMessage = '';

  protected readonly shownProfiles = computed(() =>
    this.profiles().filter(
      (profile) =>
        accountState(profile) === 'approved' &&
        matchesSearch(this.search(), [
          profile.firstName,
          profile.middleName,
          profile.lastName,
          profile.contactNumber,
          profile.completeAddress,
          profile.civilStatus,
        ]),
    ),
  );
  protected readonly pageProfiles = computed(() =>
    pageItems(this.shownProfiles(), this.page(), this.pageSize),
  );
  protected readonly pendingCount = computed(
    () => this.profiles().filter((profile) => accountState(profile) === 'pending').length,
  );

  protected readonly ageOf = ageOf;
  protected readonly formatLongDate = formatLongDate;

  ngOnInit(): void {
    this.loadProfiles();
  }

  protected loadProfiles(): void {
    // Keep the table in place while it refreshes
    this.isLoading = this.profiles().length === 0;
    this.errorMessage = '';

    forkJoin({
      users: this.youthMembers.getUsers(),
      profiles: this.youthMembers.getYouthProfiles(),
    }).subscribe({
      next: ({ users, profiles }) => {
        this.profiles.set(toYouthMembers(users, profiles));
        this.isLoading = false;
      },
      error: (error) => {
        console.error('Error loading youth profiles:', error);
        this.errorMessage = 'Failed to load youth profiles. Please try again.';
        this.isLoading = false;
      },
    });
  }

  protected setSearch(search: string): void {
    this.search.set(search);
    this.page.set(1);
  }

  protected replaceProfile(changed: YouthMemberListItem): void {
    this.profiles.update((profiles) =>
      profiles.map((profile) => (profile.youthId === changed.youthId ? changed : profile)),
    );
  }

  protected deactivate(profile: YouthMemberListItem): void {
    this.isDeactivating = true;
    this.errorMessage = '';

    this.youthMembers.deactivateYouthProfile(profile.youthId).subscribe({
      next: () => {
        this.toasts.show(
          `Profile for ${profile.firstName} ${profile.lastName} has been deactivated successfully!`,
        );
        this.isDeactivating = false;
        this.deactivatingProfile.set(null);
        this.loadProfiles();
      },
      error: (error) => {
        console.error('Error deactivating profile:', error);
        this.errorMessage = 'Failed to deactivate profile. Please try again.';
        this.isDeactivating = false;
      },
    });
  }

  protected exportPdf(): void {
    if (this.hasDataToExport()) {
      this.exporter.exportPdf(this.shownProfiles());
      this.toasts.show('PDF exported successfully!');
    }
  }

  protected async exportExcel(): Promise<void> {
    if (this.hasDataToExport()) {
      await this.exporter.exportExcel(this.shownProfiles());
      this.toasts.show('Excel exported successfully!');
    }
  }

  private hasDataToExport(): boolean {
    if (this.shownProfiles().length === 0) {
      alert('No data to export');
      return false;
    }

    return true;
  }
}
