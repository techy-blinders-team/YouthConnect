import { CommonModule } from '@angular/common';
import { Component, computed, inject, input, output, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { AttendanceResponse, EventService } from '@core/services/event.service';
import { Pagination } from '@shared/pagination/pagination';
import { pageItems } from '@shared/pagination/paging';
import { Attendee, attendeeMatches, countAttendees } from '../attendee';

type ApprovalStatus = Attendee['approvalStatus'];

const MESSAGE_MS = 3000;

/** Side panel to approve and reject the people who want to join an event. */
@Component({
  selector: 'app-attendee-approval-panel',
  imports: [CommonModule, FormsModule, Pagination],
  templateUrl: './attendee-approval-panel.html',
  styleUrl: './attendee-approval-panel.scss',
})
export class AttendeeApprovalPanel {
  private readonly eventService = inject(EventService);

  readonly eventId = input.required<number>();
  readonly attendees = input.required<Attendee[]>();
  /** Approvals are closed once the event has started. */
  readonly locked = input(false);
  readonly attendeeChange = output<Attendee>();
  readonly viewDetails = output<Attendee>();

  protected readonly pageSize = 15;
  protected readonly isOpen = signal(false);
  protected readonly page = signal(1);
  protected readonly filter = signal<ApprovalStatus>('pending');
  protected readonly search = signal('');
  protected readonly message = signal('');
  protected readonly error = signal('');
  protected readonly updating = signal<{ attendanceId: number; status: ApprovalStatus } | null>(
    null,
  );
  protected readonly rejectingAttendee = signal<Attendee | null>(null);
  protected readonly rejectionReason = signal('');
  protected readonly rejectionError = signal('');

  protected readonly counts = computed(() => countAttendees(this.attendees()));
  protected readonly shownAttendees = computed(() =>
    this.attendees().filter(
      (attendee) =>
        attendee.approvalStatus === this.filter() && attendeeMatches(attendee, this.search()),
    ),
  );
  protected readonly pageAttendees = computed(() =>
    pageItems(this.shownAttendees(), this.page(), this.pageSize),
  );

  open(): void {
    this.setFilter('pending');
    this.clearMessages();
    this.isOpen.set(true);
  }

  protected close(): void {
    if (this.updating() === null) {
      this.isOpen.set(false);
      this.clearMessages();
    }
  }

  protected setFilter(filter: ApprovalStatus): void {
    this.filter.set(filter);
    this.setSearch('');
  }

  protected setSearch(search: string): void {
    this.search.set(search);
    this.page.set(1);
  }

  protected isApproving(attendee: Attendee): boolean {
    const updating = this.updating();
    return updating?.attendanceId === attendee.attendanceId && updating.status === 'approved';
  }

  protected approve(attendee: Attendee): void {
    this.updateStatus(attendee, 'approved', undefined, () => {
      this.error.set('Failed to approve attendee. Please try again.');
      setTimeout(() => this.error.set(''), MESSAGE_MS);
    });
  }

  protected startRejecting(attendee: Attendee): void {
    this.rejectionReason.set('');
    this.rejectionError.set('');
    this.rejectingAttendee.set(attendee);
  }

  protected confirmRejection(attendee: Attendee): void {
    const reason = this.rejectionReason().trim();
    if (!reason) {
      return;
    }

    this.rejectionError.set('');
    this.updateStatus(attendee, 'rejected', reason, () =>
      this.rejectionError.set('Failed to reject attendee. Please try again.'),
    );
  }

  private updateStatus(
    attendee: Attendee,
    status: 'approved' | 'rejected',
    reason: string | undefined,
    onError: () => void,
  ): void {
    // One change at a time
    if (this.updating() !== null) {
      return;
    }

    this.updating.set({ attendanceId: attendee.attendanceId, status });
    this.clearMessages();

    this.eventService
      .updateAttendanceStatus(this.eventId(), attendee.attendanceId, status, reason)
      .subscribe({
        next: (updated: AttendanceResponse) => {
          this.updating.set(null);
          this.rejectingAttendee.set(null);
          this.attendeeChange.emit({ ...attendee, approvalStatus: updated.approvalStatus });
          this.message.set(`${attendee.name} has been ${status}.`);
          setTimeout(() => this.message.set(''), MESSAGE_MS);
        },
        error: (error) => {
          console.error('Error updating attendee:', error);
          this.updating.set(null);
          onError();
        },
      });
  }

  private clearMessages(): void {
    this.message.set('');
    this.error.set('');
  }
}
