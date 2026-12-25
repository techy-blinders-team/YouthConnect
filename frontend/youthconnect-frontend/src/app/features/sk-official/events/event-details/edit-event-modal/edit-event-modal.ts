import { CommonModule } from '@angular/common';
import { Component, OnInit, inject, input, output } from '@angular/core';
import { FormBuilder, FormGroup, ReactiveFormsModule, Validators } from '@angular/forms';
import { EventRequest, EventResponse, EventService } from '@core/services/event.service';
import { SessionService } from '@core/services/session.service';
import { toDateTimeInput } from '@shared/utils/dates';

/** The form to change an event, with a question before saving. */
@Component({
  selector: 'app-edit-event-modal',
  imports: [CommonModule, ReactiveFormsModule],
  templateUrl: './edit-event-modal.html',
  styleUrl: './edit-event-modal.scss',
})
export class EditEventModal implements OnInit {
  private readonly eventService = inject(EventService);
  private readonly session = inject(SessionService);

  readonly event = input.required<EventResponse>();
  /** The event as it was saved. */
  readonly saved = output<EventResponse>();
  readonly closed = output<void>();

  protected readonly form: FormGroup = inject(FormBuilder).group({
    eventTitle: ['', [Validators.required, Validators.maxLength(50)]],
    description: ['', [Validators.required, Validators.maxLength(750)]],
    dateTime: ['', Validators.required],
    location: ['', [Validators.required, Validators.maxLength(50)]],
    attendeeLimit: [null, [Validators.required, Validators.min(1), Validators.max(1000)]],
  });
  private originalValues: Record<string, unknown> = {};
  protected pendingRequest: EventRequest | null = null;
  protected isSaving = false;
  protected errorMessage = '';

  ngOnInit(): void {
    const event = this.event();
    this.originalValues = {
      eventTitle: event.title,
      description: event.description,
      dateTime: toDateTimeInput(event.eventDate),
      location: event.location,
      attendeeLimit: event.attendeeLimit ?? null,
    };
    this.form.patchValue(this.originalValues);
  }

  protected get hasChanges(): boolean {
    const current = this.form.value;
    return Object.entries(this.originalValues).some(
      ([key, original]) => String(current[key] ?? '') !== String(original ?? ''),
    );
  }

  protected askToConfirm(): void {
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      this.errorMessage = 'Please fill in all required fields correctly.';
      return;
    }

    const value = this.form.value;
    this.pendingRequest = {
      title: value.eventTitle.trim(),
      description: value.description.trim(),
      eventDate: `${toDateTimeInput(value.dateTime)}:00`,
      location: value.location.trim(),
      createdByAdminId: this.session.skOfficial.adminId,
      status: this.event().status || 'Upcoming',
      attendeeLimit: value.attendeeLimit ? Number(value.attendeeLimit) : null,
    };
  }

  protected save(): void {
    if (!this.pendingRequest) {
      return;
    }

    this.isSaving = true;
    this.eventService.editEvent(this.event().eventId, this.pendingRequest).subscribe({
      next: (updated) => {
        this.saved.emit(updated);
        this.closed.emit();
      },
      error: (error) => {
        console.error('Error updating event:', error);
        this.errorMessage = error.error?.message || 'Failed to update event. Please try again.';
        this.isSaving = false;
        this.pendingRequest = null;
      },
    });
  }
}
