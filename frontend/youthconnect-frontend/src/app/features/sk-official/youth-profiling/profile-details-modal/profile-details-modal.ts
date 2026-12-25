import { UpperCasePipe } from '@angular/common';
import { Component, input, output } from '@angular/core';
import { YouthMemberListItem } from '@core/services/youth-member-management.service';
import { ScrollShadows } from '@shared/scroll-shadows/scroll-shadows';
import { ageOf, formatLongDate } from '@shared/utils/dates';

/** Everything known about one youth. With `accountActions`, a pending account can be approved or rejected here. */
@Component({
  selector: 'app-profile-details-modal',
  imports: [ScrollShadows, UpperCasePipe],
  templateUrl: './profile-details-modal.html',
  styleUrl: './profile-details-modal.scss',
})
export class ProfileDetailsModal {
  readonly profile = input.required<YouthMemberListItem>();
  readonly accountActions = input(false);
  /** The action being saved, if any. */
  readonly busy = input<string | null>(null);
  readonly approve = output<void>();
  readonly reject = output<void>();
  readonly closed = output<void>();

  protected readonly ageOf = ageOf;
  protected readonly formatLongDate = formatLongDate;
}
