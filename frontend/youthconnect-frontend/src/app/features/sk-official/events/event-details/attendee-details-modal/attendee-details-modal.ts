import { UpperCasePipe } from '@angular/common';
import { Component, input, output } from '@angular/core';
import { YouthProfileAccount } from '@core/services/youth-member-management.service';
import { ageOf, formatLongDate } from '@shared/utils/dates';

/** Everything known about one attendee. */
@Component({
  selector: 'app-attendee-details-modal',
  imports: [UpperCasePipe],
  templateUrl: './attendee-details-modal.html',
  styleUrl: './attendee-details-modal.scss',
})
export class AttendeeDetailsModal {
  readonly profile = input.required<YouthProfileAccount & { email: string }>();
  /** The word on the badge, such as approved or present. */
  readonly statusLabel = input.required<string>();
  readonly closed = output<void>();

  protected readonly ageOf = ageOf;
  protected readonly formatLongDate = formatLongDate;
}
