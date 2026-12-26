import { ComponentFixture, TestBed } from '@angular/core/testing';

import { AddAdministratorDialog } from './add-administrator-dialog';

describe('AddAdministratorDialog', () => {
  let component: AddAdministratorDialog;
  let fixture: ComponentFixture<AddAdministratorDialog>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [AddAdministratorDialog]
    })
    .compileComponents();

    fixture = TestBed.createComponent(AddAdministratorDialog);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
