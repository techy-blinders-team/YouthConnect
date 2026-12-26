import { ComponentFixture, TestBed } from '@angular/core/testing';

import { EditAdministratorDialog } from './edit-administrator-dialog';

describe('EditAdministratorDialog', () => {
  let component: EditAdministratorDialog;
  let fixture: ComponentFixture<EditAdministratorDialog>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [EditAdministratorDialog]
    })
    .compileComponents();

    fixture = TestBed.createComponent(EditAdministratorDialog);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
