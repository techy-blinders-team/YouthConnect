import { ComponentFixture, TestBed } from '@angular/core/testing';

import { DeleteYouthMemberDialog } from './delete-youth-member-dialog';

describe('DeleteYouthMemberDialog', () => {
  let component: DeleteYouthMemberDialog;
  let fixture: ComponentFixture<DeleteYouthMemberDialog>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [DeleteYouthMemberDialog]
    })
    .compileComponents();

    fixture = TestBed.createComponent(DeleteYouthMemberDialog);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
