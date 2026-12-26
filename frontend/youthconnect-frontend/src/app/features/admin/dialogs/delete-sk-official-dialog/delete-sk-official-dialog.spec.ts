import { ComponentFixture, TestBed } from '@angular/core/testing';

import { DeleteSkOfficialDialog } from './delete-sk-official-dialog';

describe('DeleteSkOfficialDialog', () => {
  let component: DeleteSkOfficialDialog;
  let fixture: ComponentFixture<DeleteSkOfficialDialog>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [DeleteSkOfficialDialog]
    })
    .compileComponents();

    fixture = TestBed.createComponent(DeleteSkOfficialDialog);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
