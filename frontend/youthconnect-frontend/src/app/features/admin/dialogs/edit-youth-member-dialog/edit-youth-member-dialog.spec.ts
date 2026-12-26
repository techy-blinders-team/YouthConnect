import { ComponentFixture, TestBed } from '@angular/core/testing';

import { EditYouthMemberDialog } from './edit-youth-member-dialog';

describe('EditYouthMemberDialog', () => {
  let component: EditYouthMemberDialog;
  let fixture: ComponentFixture<EditYouthMemberDialog>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [EditYouthMemberDialog]
    })
    .compileComponents();

    fixture = TestBed.createComponent(EditYouthMemberDialog);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
