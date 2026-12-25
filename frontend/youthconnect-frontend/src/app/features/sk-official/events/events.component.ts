import { CommonModule } from '@angular/common';
import { Component, OnDestroy, OnInit, computed, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { ActivatedRoute, Router } from '@angular/router';
import { Subscription, interval, switchMap } from 'rxjs';
import { EventResponse, EventService } from '@core/services/event.service';
import { Pagination } from '@shared/pagination/pagination';
import { pageItems } from '@shared/pagination/paging';
import { PageToasts } from '@shared/toast-stack/page-toasts';
import { ToastStack } from '@shared/toast-stack/toast-stack';
import { formatDateTime } from '@shared/utils/dates';
import { matchesSearch } from '@shared/utils/search';
import { EventFormModal } from './event-form-modal/event-form-modal';

const REFRESH_MS = 10000;

/** The list of events. `?edit=<id>` and `?delete=<id>` in the address open that dialog. */
@Component({
  selector: 'app-events',
  imports: [CommonModule, FormsModule, Pagination, ToastStack, EventFormModal],
  providers: [PageToasts],
  templateUrl: './events.component.html',
  styleUrl: './events.component.scss',
})
export class EventsComponent implements OnInit, OnDestroy {
  private readonly eventService = inject(EventService);
  private readonly toasts = inject(PageToasts);
  private readonly router = inject(Router);
  private readonly route = inject(ActivatedRoute);

  protected readonly statusFilters = [
    { value: 'ALL', label: 'All Events' },
    { value: 'Upcoming', label: 'Upcoming' },
    { value: 'Ongoing', label: 'Ongoing' },
    { value: 'Completed', label: 'Completed' },
  ];
  protected readonly pageSize = 9;
  protected readonly page = signal(1);
  protected readonly search = signal('');
  protected readonly statusFilter = signal('ALL');
  protected readonly events = signal<EventResponse[]>([]);
  protected readonly deletingEvent = signal<EventResponse | null>(null);
  /** What the form is open for: an event to change, "new", or nothing. */
  protected readonly formTarget = signal<EventResponse | 'new' | null>(null);
  protected isLoading = false;
  protected isDeleting = false;
  protected errorMessage = '';

  protected readonly shownEvents = computed(() =>
    this.events().filter(
      (event) =>
        (this.statusFilter() === 'ALL' ||
          (event.status || '').toLowerCase() === this.statusFilter().toLowerCase()) &&
        matchesSearch(this.search(), [event.title, event.description, event.location]),
    ),
  );
  protected readonly pageEvents = computed(() =>
    pageItems(this.shownEvents(), this.page(), this.pageSize),
  );

  protected readonly formatDateTime = formatDateTime;
  private refreshing: Subscription | null = null;

  ngOnInit(): void {
    // The dashboard can open this page with a filter
    this.statusFilter.set(history.state?.statusFilter || 'ALL');
    this.loadEvents();
    this.route.queryParamMap.subscribe(() => this.openRequestedDialog());
    this.refreshing = interval(REFRESH_MS)
      .pipe(switchMap(() => this.eventService.getAllEvents()))
      .subscribe({
        next: (events) => {
          // Leave the page as it is while someone works in a dialog
          if (!this.formTarget() && !this.deletingEvent()) {
            this.events.set(events);
          }
        },
        error: (error) => console.error('Error refreshing events:', error),
      });
  }

  ngOnDestroy(): void {
    this.refreshing?.unsubscribe();
  }

  protected loadEvents(): void {
    this.isLoading = true;
    this.eventService.getAllEvents().subscribe({
      next: (events) => {
        this.events.set(events);
        this.isLoading = false;
        this.openRequestedDialog();
      },
      error: (error) => {
        console.error('Error loading events:', error);
        this.errorMessage = 'Failed to load events';
        this.isLoading = false;
      },
    });
  }

  protected setSearch(search: string): void {
    this.search.set(search);
    this.page.set(1);
  }

  protected setStatusFilter(status: string): void {
    this.statusFilter.set(status);
    this.page.set(1);
  }

  protected viewEvent(event: EventResponse): void {
    this.router.navigate(['/sk-official/events', event.eventId], { state: { returnTo: 'events' } });
  }

  protected deleteEvent(event: EventResponse): void {
    this.isDeleting = true;
    this.eventService.deleteEvent(event.eventId).subscribe({
      next: () => {
        this.toasts.show('Event deleted successfully!');
        this.isDeleting = false;
        this.deletingEvent.set(null);
        this.loadEvents();
      },
      error: (error) => {
        console.error('Error deleting event:', error);
        this.errorMessage = 'Failed to delete event';
        this.isDeleting = false;
      },
    });
  }

  private openRequestedDialog(): void {
    if (this.events().length === 0) {
      return;
    }

    const find = (parameter: string) => {
      const id = Number(this.route.snapshot.queryParamMap?.get(parameter));
      return this.events().find((event) => event.eventId === id);
    };
    const toEdit = find('edit');
    const toDelete = find('delete');
    if (toEdit) {
      this.formTarget.set(toEdit);
    }
    if (toDelete) {
      this.deletingEvent.set(toDelete);
    }

    if (toEdit || toDelete) {
      this.router.navigate([], {
        relativeTo: this.route,
        queryParams: { edit: null, delete: null },
        queryParamsHandling: 'merge',
        replaceUrl: true,
      });
    }
  }
}
