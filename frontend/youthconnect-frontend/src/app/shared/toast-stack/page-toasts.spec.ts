import { fakeAsync, tick } from '@angular/core/testing';
import { PageToasts } from './page-toasts';

describe('PageToasts', () => {
  it('shows each message for three seconds', fakeAsync(() => {
    const toasts = new PageToasts();
    toasts.show('Saved');
    tick(1000);
    toasts.error('Failed');
    expect(toasts.toasts().map(toast => [toast.message, toast.type])).toEqual([
      ['Saved', 'success'],
      ['Failed', 'error'],
    ]);

    tick(2000);
    expect(toasts.toasts().map(toast => toast.message)).toEqual(['Failed']);

    tick(1000);
    expect(toasts.toasts()).toEqual([]);
  }));
});
