import { ComponentFixture, TestBed } from '@angular/core/testing';

import { DeleteAdministratorDialog } from './delete-administrator-dialog';

describe('DeleteAdministratorDialog', () => {
  let component: DeleteAdministratorDialog;
  let fixture: ComponentFixture<DeleteAdministratorDialog>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [DeleteAdministratorDialog]
    })
    .compileComponents();

    fixture = TestBed.createComponent(DeleteAdministratorDialog);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
