import { ComponentFixture, TestBed } from '@angular/core/testing';

import { EditSkOfficialDialog } from './edit-sk-official-dialog';

describe('EditSkOfficialDialog', () => {
  let component: EditSkOfficialDialog;
  let fixture: ComponentFixture<EditSkOfficialDialog>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [EditSkOfficialDialog]
    })
    .compileComponents();

    fixture = TestBed.createComponent(EditSkOfficialDialog);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
