import { CommonModule } from '@angular/common';
import { Component, computed, inject, input, output, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { EventService } from '@core/services/event.service';
import { Attendee, attendeeMatches, countAttendees } from '../attendee';

type AttendanceGroup = 'present' | 'absent' | 'approved';

const MESSAGE_MS = 3000;
const BATCH_SIZE = 15;

/** Side panel to mark which approved attendees came to the event. */
@Component({
  selector: 'app-attendance-panel',
  imports: [CommonModule, FormsModule],
  templateUrl: './attendance-panel.html',
  styleUrl: './attendance-panel.scss',
})
export class AttendancePanel {
  private readonly eventService = inject(EventService);

  readonly eventId = input.required<number>();
  readonly attendees = input.required<Attendee[]>();
  readonly attendeeChange = output<Attendee>();
  /** An attendee to show, with the word for the badge when a group is open. */
  readonly viewDetails = output<{ attendee: Attendee; statusLabel?: string }>();

  readonly isOpen = signal(false);
  /** The group shown as a short list, or null for the cards of everyone. */
  protected readonly group = signal<AttendanceGroup | null>(null);
  protected readonly search = signal('');
  protected readonly visibleCount = signal(BATCH_SIZE);
  protected readonly message = signal('');
  protected readonly error = signal('');
  protected readonly markingId = signal<number | null>(null);

  protected readonly counts = computed(() => countAttendees(this.attendees()));
  protected readonly shownAttendees = computed(() => {
    const group = this.group();
    return this.attendees().filter(
      (attendee) =>
        attendee.approvalStatus === 'approved' &&
        (group === null || group === 'approved' || attendee.isAttended === (group === 'present')) &&
        attendeeMatches(attendee, this.search()),
    );
  });
  protected readonly visibleAttendees = computed(() =>
    this.shownAttendees().slice(0, this.visibleCount()),
  );

  open(): void {
    this.setSearch('');
    this.group.set(null);
    this.clearMessages();
    this.isOpen.set(true);
  }

  protected close(): void {
    if (this.markingId() === null) {
      this.isOpen.set(false);
      this.group.set(null);
      this.clearMessages();
    }
  }

  protected toggleGroup(group: AttendanceGroup): void {
    this.group.update((current) => (current === group ? null : group));
    this.search.set('');
  }

  protected setSearch(search: string): void {
    this.search.set(search);
    this.visibleCount.set(BATCH_SIZE);
  }

  protected showMore(): void {
    this.visibleCount.update((count) => count + BATCH_SIZE);
  }

  /** Marks someone as present. This cannot be undone. */
  protected markPresent(attendee: Attendee): void {
    if (this.markingId() !== null || attendee.isAttended) {
      return;
    }

    this.markingId.set(attendee.attendanceId);
    this.clearMessages();

    this.eventService.markAttendance(this.eventId(), attendee.userId).subscribe({
      next: (updated) => {
        this.markingId.set(null);
        this.attendeeChange.emit({
          ...attendee,
          isAttended: updated.isAttended,
          attendedAt: updated.attendedAt ?? undefined,
        });
        this.message.set(`${attendee.name} marked as present.`);
        setTimeout(() => this.message.set(''), MESSAGE_MS);
      },
      error: (error) => {
        console.error('Error marking attendance:', error);
        this.markingId.set(null);
        this.error.set('Failed to mark attendance. Please try again.');
        setTimeout(() => this.error.set(''), MESSAGE_MS);
      },
    });
  }

  protected formatAttendedAt(date?: string): string {
    if (!date) {
      return '—';
    }

    return new Date(date).toLocaleDateString('en-US', {
      month: 'short',
      day: 'numeric',
      year: 'numeric',
      hour: '2-digit',
      minute: '2-digit',
    });
  }

  private clearMessages(): void {
    this.message.set('');
    this.error.set('');
  }
}
