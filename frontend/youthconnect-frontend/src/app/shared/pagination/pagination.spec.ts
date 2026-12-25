import { ComponentFixture, TestBed } from '@angular/core/testing';
import { Pagination } from './pagination';

describe('Pagination', () => {
  let fixture: ComponentFixture<Pagination>;
  let emitted: number[];

  const show = (page: number, totalItems: number) => {
    fixture.componentRef.setInput('page', page);
    fixture.componentRef.setInput('totalItems', totalItems);
    fixture.detectChanges();
  };
  const text = () => fixture.nativeElement.textContent.replace(/\s+/g, ' ').trim();
  const button = (title: string): HTMLButtonElement => fixture.nativeElement.querySelector(`[title="${title}"]`);

  beforeEach(() => {
    fixture = TestBed.createComponent(Pagination);
    fixture.componentRef.setInput('pageSize', 10);
    fixture.componentRef.setInput('itemName', 'event');
    emitted = [];
    fixture.componentInstance.pageChange.subscribe(page => emitted.push(page));
  });

  it('shows nothing when everything fits on one page', () => {
    show(1, 10);
    expect(text()).toBe('');
  });

  it('shows the item count and the page numbers', () => {
    show(3, 45);
    expect(text()).toBe('Showing 10 of 45 events... 2 3 4 ...');
    show(5, 45);
    expect(text()).toBe('Showing 5 of 45 events... 3 4 5');
  });

  it('asks for the page that was clicked', () => {
    show(3, 45);
    ['First Page', 'Previous Page', 'Next Page', 'Last Page'].forEach(title => button(title).click());
    expect(emitted).toEqual([1, 2, 4, 5]);
  });

  it('turns off the buttons that lead nowhere', () => {
    show(1, 45);
    expect(button('First Page').disabled && button('Previous Page').disabled).toBeTrue();
    expect(button('Next Page').disabled || button('Last Page').disabled).toBeFalse();
  });
});
