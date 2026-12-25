import { CommonModule } from '@angular/common';
import { HttpErrorResponse } from '@angular/common/http';
import { Component, OnInit, inject, input, output } from '@angular/core';
import { FormBuilder, FormGroup, ReactiveFormsModule, Validators } from '@angular/forms';
import { EventRequest, EventResponse, EventService } from '@core/services/event.service';
import { SessionService } from '@core/services/session.service';
import { ScrollShadows } from '@shared/scroll-shadows/scroll-shadows';
import { PageToasts } from '@shared/toast-stack/page-toasts';
import { toDateTimeInput } from '@shared/utils/dates';

const INVALID_FORM = 'Please fill in all required fields correctly';

/** The form for a new event, or for changes to the given event with a question before saving. */
@Component({
  selector: 'app-event-form-modal',
  imports: [CommonModule, ReactiveFormsModule, ScrollShadows],
  templateUrl: './event-form-modal.html',
  styleUrl: './event-form-modal.scss',
})
export class EventFormModal implements OnInit {
  private readonly eventService = inject(EventService);
  private readonly session = inject(SessionService);
  private readonly toasts = inject(PageToasts);

  /** The event to change, or null to make a new one. */
  readonly event = input<EventResponse | null>(null);
  readonly saved = output<void>();
  readonly closed = output<void>();

  protected readonly form: FormGroup = inject(FormBuilder).group({
    eventTitle: ['', [Validators.required, Validators.maxLength(50)]],
    description: ['', [Validators.required, Validators.maxLength(750)]],
    dateTime: ['', Validators.required],
    location: ['', [Validators.required, Validators.maxLength(50)]],
    attendeeLimit: [null, [Validators.required, Validators.min(1), Validators.max(1000)]],
  });
  /** Changes waiting for the user to confirm them. */
  protected pendingRequest: EventRequest | null = null;
  protected isSaving = false;
  protected errorMessage = '';

  ngOnInit(): void {
    const event = this.event();
    if (event) {
      this.form.patchValue({
        eventTitle: event.title,
        description: event.description,
        dateTime: toDateTimeInput(event.eventDate),
        location: event.location,
        attendeeLimit: event.attendeeLimit ?? null,
      });
    }
  }

  protected submit(): void {
    const request = this.readForm();
    if (!request) {
      return;
    }

    if (this.event()) {
      this.pendingRequest = request;
    } else {
      this.save(request);
    }
  }

  protected save(request: EventRequest): void {
    const event = this.event();
    this.isSaving = true;

    const saving$ = event
      ? this.eventService.editEvent(event.eventId, request)
      : this.eventService.createEvent(request);

    saving$.subscribe({
      next: () => {
        this.toasts.show(`Event ${event ? 'updated' : 'created'} successfully!`);
        this.saved.emit();
        this.closed.emit();
      },
      error: (error: HttpErrorResponse) => {
        console.error('Error saving event:', error);
        this.errorMessage = this.describe(error);
        this.isSaving = false;
        this.pendingRequest = null;
      },
    });
  }

  private readForm(): EventRequest | null {
    const value = this.form.value;
    const isBlank = (text?: string) => !text?.trim();

    if (
      this.form.invalid ||
      isBlank(value.eventTitle) ||
      isBlank(value.description) ||
      isBlank(value.location)
    ) {
      this.form.markAllAsTouched();
      this.errorMessage = INVALID_FORM;
      return null;
    }

    const adminId = this.session.skOfficial.adminId;
    if (!adminId) {
      this.errorMessage = 'User information not found. Please log in again.';
      return null;
    }

    return {
      title: value.eventTitle.trim(),
      description: value.description.trim(),
      eventDate: `${toDateTimeInput(value.dateTime)}:00`,
      location: value.location.trim(),
      createdByAdminId: adminId,
      status: this.event()?.status || 'Upcoming',
      attendeeLimit: Number(value.attendeeLimit),
    };
  }

  private describe(error: HttpErrorResponse): string {
    const isReadable =
      typeof error.error === 'string' && error.error && !error.error.includes('Data too long');
    return isReadable
      ? error.error
      : `Failed to ${this.event() ? 'update' : 'create'} event. Please try again.`;
  }
}
