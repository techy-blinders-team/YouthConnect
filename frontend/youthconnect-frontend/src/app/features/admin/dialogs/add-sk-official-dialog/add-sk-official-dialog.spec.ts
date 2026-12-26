import { ComponentFixture, TestBed } from '@angular/core/testing';

import { AddSkOfficialDialog } from './add-sk-official-dialog';

describe('AddSkOfficialDialog', () => {
  let component: AddSkOfficialDialog;
  let fixture: ComponentFixture<AddSkOfficialDialog>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [AddSkOfficialDialog]
    })
    .compileComponents();

    fixture = TestBed.createComponent(AddSkOfficialDialog);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
