import { CommonModule } from '@angular/common';
import { Component, OnInit, inject, input, output } from '@angular/core';
import { FormBuilder, FormGroup, ReactiveFormsModule, Validators } from '@angular/forms';
import {
  UpdateYouthProfilePayload,
  YouthMemberListItem,
  YouthMemberManagementService,
} from '@core/services/youth-member-management.service';
import { ScrollShadows } from '@shared/scroll-shadows/scroll-shadows';
import { PageToasts } from '@shared/toast-stack/page-toasts';

/** The form to change a youth's profile, with a question before saving. */
@Component({
  selector: 'app-edit-profile-modal',
  imports: [CommonModule, ReactiveFormsModule, ScrollShadows],
  templateUrl: './edit-profile-modal.html',
  styleUrl: './edit-profile-modal.scss',
})
export class EditProfileModal implements OnInit {
  private readonly youthMembers = inject(YouthMemberManagementService);
  private readonly toasts = inject(PageToasts);

  readonly profile = input.required<YouthMemberListItem>();
  readonly saved = output<void>();
  readonly closed = output<void>();

  protected readonly form: FormGroup = inject(FormBuilder).group({
    firstName: ['', [Validators.required, Validators.maxLength(50)]],
    middleName: ['', [Validators.required, Validators.maxLength(50)]],
    lastName: ['', [Validators.required, Validators.maxLength(50)]],
    suffix: [''],
    gender: ['', Validators.required],
    birthday: ['', Validators.required],
    contactNumber: ['', [Validators.required, Validators.maxLength(15)]],
    civilStatus: ['', Validators.required],
    completeAddress: ['', [Validators.required, Validators.maxLength(200)]],
    youthClassification: ['', Validators.required],
    educationBackground: ['', Validators.required],
    workStatus: ['', Validators.required],
    skVoter: [false],
    nationalVoter: [false],
    pastVoter: [false],
    numberOfAttendedAssemblies: [0, Validators.required],
    reason: ['', Validators.required],
  });
  protected pendingPayload: UpdateYouthProfilePayload | null = null;
  protected isSubmitting = false;
  protected errorMessage = '';

  ngOnInit(): void {
    const profile = this.profile();
    const classification = profile.youthClassification;
    const upper = (value?: string | null) => (value || '').toUpperCase();

    this.form.patchValue({
      firstName: profile.firstName,
      middleName: profile.middleName || '',
      lastName: profile.lastName,
      suffix: upper(profile.suffix),
      gender: upper(profile.gender),
      birthday: profile.birthday ? profile.birthday.substring(0, 10) : '',
      contactNumber: profile.contactNumber,
      civilStatus: upper(profile.civilStatus),
      completeAddress: profile.completeAddress || '',
      youthClassification: upper(classification?.youthClassification),
      educationBackground: upper(classification?.educationBackground),
      workStatus: upper(classification?.workStatus),
      skVoter: classification?.skVoter ?? false,
      nationalVoter: classification?.nationalVoter ?? false,
      pastVoter: classification?.pastVoter ?? false,
      numberOfAttendedAssemblies: classification?.numAttended ?? 0,
      reason: classification?.nonAttendedReason || '',
    });
  }

  protected askToConfirm(): void {
    if (this.form.invalid) {
      return;
    }

    const value = this.form.value;
    this.pendingPayload = {
      firstName: value.firstName,
      middleName: value.middleName || null,
      lastName: value.lastName,
      suffix: value.suffix || null,
      gender: value.gender,
      birthday: value.birthday,
      contactNumber: value.contactNumber,
      completeAddress: value.completeAddress,
      civilStatus: value.civilStatus,
      youthClassification: {
        youthClassification: value.youthClassification,
        educationBackground: value.educationBackground,
        workStatus: value.workStatus,
        skVoter: value.skVoter ?? false,
        nationalVoter: value.nationalVoter ?? false,
        pastVoter: value.pastVoter ?? false,
        numAttended: Number(value.numberOfAttendedAssemblies || 0),
        nonAttendedReason: value.reason,
      },
    };
  }

  protected save(): void {
    if (!this.pendingPayload) {
      return;
    }

    const { youthId, firstName, lastName } = this.profile();
    this.isSubmitting = true;
    this.errorMessage = '';

    this.youthMembers.updateYouthProfile(youthId, this.pendingPayload).subscribe({
      next: () => {
        this.toasts.show(`Profile for ${firstName} ${lastName} has been updated successfully!`);
        this.saved.emit();
        this.closed.emit();
      },
      error: (error) => {
        console.error('Error updating profile:', error);
        this.errorMessage = 'Failed to update profile. Please try again.';
        this.isSubmitting = false;
      },
    });
  }
}
