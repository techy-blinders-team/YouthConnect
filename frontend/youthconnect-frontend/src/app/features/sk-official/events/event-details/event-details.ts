import { CommonModule } from '@angular/common';
import { Component, OnDestroy, OnInit, computed, inject, signal, viewChild } from '@angular/core';
import { ActivatedRoute, Router } from '@angular/router';
import { Subscription, forkJoin, interval, switchMap } from 'rxjs';
import { EventResponse, EventService } from '@core/services/event.service';
import {
  YouthMemberManagementService,
  YouthProfileAccount,
} from '@core/services/youth-member-management.service';
import { PageToasts } from '@shared/toast-stack/page-toasts';
import { ToastStack } from '@shared/toast-stack/toast-stack';
import { formatDateTime } from '@shared/utils/dates';
import { EventReportService } from '../../services/event-report.service';
import { AttendancePanel } from './attendance-panel/attendance-panel';
import { Attendee, countAttendees, toAttendees } from './attendee';
import { AttendeeApprovalPanel } from './attendee-approval-panel/attendee-approval-panel';
import { AttendeeDetailsModal } from './attendee-details-modal/attendee-details-modal';
import { EditEventModal } from './edit-event-modal/edit-event-modal';

const REFRESH_MS = 10000;
const CHART_LENGTH = 2 * Math.PI * 85;

/** One event: its details, status, chart and attendees. */
@Component({
  selector: 'app-event-details-page',
  imports: [
    CommonModule,
    ToastStack,
    AttendancePanel,
    AttendeeApprovalPanel,
    AttendeeDetailsModal,
    EditEventModal,
  ],
  providers: [PageToasts],
  templateUrl: './event-details.html',
  styleUrl: './event-details.scss',
})
export class EventDetailsPage implements OnInit, OnDestroy {
  private readonly eventService = inject(EventService);
  private readonly youthMembers = inject(YouthMemberManagementService);
  private readonly reports = inject(EventReportService);
  private readonly toasts = inject(PageToasts);
  private readonly route = inject(ActivatedRoute);
  private readonly router = inject(Router);

  protected readonly approvalPanel = viewChild.required(AttendeeApprovalPanel);
  protected readonly attendancePanel = viewChild.required(AttendancePanel);

  protected readonly event = signal<EventResponse | null>(null);
  protected readonly attendees = signal<Attendee[]>([]);
  protected readonly viewedAttendee = signal<{
    profile: YouthProfileAccount & { email: string };
    statusLabel: string;
  } | null>(null);
  protected isLoading = false;
  protected isLoadingAttendees = false;
  protected isEditing = false;
  protected isConfirmingDelete = false;
  protected isDeleting = false;
  protected nextStatus: 'Ongoing' | 'Completed' | null = null;
  protected isUpdatingStatus = false;
  protected errorMessage = '';

  protected readonly status = computed(() => (this.event()?.status || 'Upcoming').toLowerCase());
  /** The event is running or over: no more edits or approvals, only attendance. */
  protected readonly hasStarted = computed(
    () => this.status() === 'ongoing' || this.status() === 'completed',
  );
  protected readonly counts = computed(() => countAttendees(this.attendees()));
  protected readonly approvedAttendees = computed(() =>
    this.attendees().filter((attendee) => attendee.approvalStatus === 'approved'),
  );
  protected readonly joinPercentage = computed(() => {
    const limit = this.event()?.attendeeLimit || 0;
    return limit === 0 ? 0 : Math.min(100, Math.round((this.counts().approved / limit) * 100));
  });
  protected readonly remainingCount = computed(() =>
    Math.max(0, (this.event()?.attendeeLimit || 0) - this.counts().approved),
  );
  protected readonly chartDashes = computed(() => {
    const filled = (this.joinPercentage() / 100) * CHART_LENGTH;
    return `${filled} ${CHART_LENGTH - filled}`;
  });

  protected readonly formatDateTime = formatDateTime;
  protected eventId = 0;
  private returnTo = 'events';
  private refreshing: Subscription | null = null;

  ngOnInit(): void {
    // Read this before a later navigation clears it
    this.returnTo = history.state?.returnTo || 'events';
    this.route.paramMap.subscribe(() => {
      this.loadEvent();
      this.startRefreshing();
    });
  }

  ngOnDestroy(): void {
    this.refreshing?.unsubscribe();
  }

  protected goBack(): void {
    this.router.navigate([
      this.returnTo === 'dashboard' ? '/sk-official/dashboard' : '/sk-official/events',
    ]);
  }

  protected exportReport(event: EventResponse): void {
    this.reports.exportPdf(event, this.attendees()).then(
      () => this.toasts.show('PDF report exported successfully!'),
      (error) => {
        console.error('PDF export error:', error);
        this.toasts.error('Failed to export PDF. Please try again.');
      },
    );
  }

  protected onSaved(updated: EventResponse): void {
    this.event.update((event) => event && { ...event, ...updated });
    this.toasts.show('Event updated successfully!');
  }

  protected deleteEvent(event: EventResponse): void {
    this.isDeleting = true;
    this.eventService.deleteEvent(event.eventId).subscribe({
      next: () => this.router.navigate(['/sk-official/events']),
      error: (error) => {
        console.error('Error deleting event:', error);
        this.isDeleting = false;
        this.isConfirmingDelete = false;
        this.toasts.error('Failed to delete event. Please try again.');
      },
    });
  }

  protected get statusActionLabel(): string {
    if (this.isUpdatingStatus) {
      return 'Updating...';
    }

    switch (this.status()) {
      case 'upcoming':
        return 'Set as Ongoing';
      case 'ongoing':
        return 'Set as Completed';
      default:
        return 'Completed';
    }
  }

  protected get statusActionClass(): string {
    switch (this.status()) {
      case 'upcoming':
        return 'ongoing-action';
      case 'ongoing':
        return 'completed-action';
      default:
        return 'disabled-completed';
    }
  }

  protected askToChangeStatus(): void {
    this.nextStatus = this.status() === 'upcoming' ? 'Ongoing' : 'Completed';
  }

  protected changeStatus(event: EventResponse, status: string): void {
    this.nextStatus = null;
    this.isUpdatingStatus = true;

    this.eventService
      .editEvent(event.eventId, {
        title: event.title,
        description: event.description,
        eventDate: event.eventDate,
        location: event.location,
        createdByAdminId: event.createdByAdminId,
        status,
        attendeeLimit: event.attendeeLimit ?? null,
      })
      .subscribe({
        next: () => {
          this.event.update((current) => current && { ...current, status });
          this.isUpdatingStatus = false;
          this.toasts.show(`Event status updated to ${status}`);
        },
        error: (error) => {
          console.error('Error updating event status:', error);
          this.isUpdatingStatus = false;
          this.toasts.error('Failed to update event status. Please try again.');
        },
      });
  }

  protected replaceAttendee(changed: Attendee): void {
    this.attendees.update((attendees) =>
      attendees.map((attendee) =>
        attendee.attendanceId === changed.attendanceId ? changed : attendee,
      ),
    );
  }

  protected viewAttendee(attendee: Attendee, statusLabel: string = attendee.approvalStatus): void {
    if (!attendee.youthId) {
      return;
    }

    this.youthMembers.getYouthProfiles().subscribe({
      next: (profiles) => {
        const profile = profiles.find((item) => item.youthId === attendee.youthId);
        if (profile) {
          this.viewedAttendee.set({ profile: { ...profile, email: attendee.email }, statusLabel });
        }
      },
      error: (error) => console.error('Error loading attendee profile:', error),
    });
  }

  private loadEvent(): void {
    this.eventId = Number(this.route.snapshot.paramMap.get('eventId'));
    this.event.set(null);
    this.errorMessage = '';

    if (!this.eventId) {
      this.errorMessage = 'Event not found.';
      return;
    }

    this.isLoading = true;
    this.eventService.getAllEvents().subscribe({
      next: (events) => {
        this.isLoading = false;
        this.showEvent(events);
        if (this.event()) {
          this.loadAttendees();
        } else {
          this.errorMessage = 'Event not found.';
        }
      },
      error: (error) => {
        console.error('Error loading event:', error);
        this.errorMessage = 'Failed to load event details.';
        this.isLoading = false;
      },
    });
  }

  private showEvent(events: EventResponse[]): void {
    const event = events.find((item) => item.eventId === this.eventId);
    if (event) {
      this.event.set(event);
    }
  }

  private loadAttendees(): void {
    this.isLoadingAttendees = true;
    this.attendees.set([]);

    this.fetchAttendees().subscribe({
      next: ({ attendances, users, profiles }) => {
        this.attendees.set(toAttendees(attendances, users, profiles));
        this.isLoadingAttendees = false;
      },
      error: (error) => {
        console.error('Error loading event attendees:', error);
        this.isLoadingAttendees = false;
      },
    });
  }

  private fetchAttendees() {
    return forkJoin({
      attendances: this.eventService.getEventRsvps(this.eventId),
      users: this.youthMembers.getUsers(),
      profiles: this.youthMembers.getYouthProfiles(),
    });
  }

  private startRefreshing(): void {
    this.refreshing?.unsubscribe();
    if (!this.eventId) {
      return;
    }

    this.refreshing = interval(REFRESH_MS)
      .pipe(
        switchMap(() =>
          forkJoin({ events: this.eventService.getAllEvents(), people: this.fetchAttendees() }),
        ),
      )
      .subscribe({
        next: ({ events, people }) => {
          // Leave the page as it is while someone works in a dialog
          if (this.isDialogOpen) {
            return;
          }

          this.showEvent(events);
          this.attendees.set(toAttendees(people.attendances, people.users, people.profiles));
        },
        error: (error) => console.error('Error refreshing the event:', error),
      });
  }

  private get isDialogOpen(): boolean {
    return (
      this.isEditing ||
      this.isConfirmingDelete ||
      this.nextStatus !== null ||
      this.viewedAttendee() !== null ||
      this.attendancePanel().isOpen()
    );
  }
}
