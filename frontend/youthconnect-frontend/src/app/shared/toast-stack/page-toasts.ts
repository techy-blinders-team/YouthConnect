import { Injectable, signal } from '@angular/core';

export interface PageToast {
  id: number;
  message: string;
  type: 'success' | 'error';
}

const VISIBLE_MS = 3000;

/**
 * Short messages for one page and the parts inside it. A page lists this service in its
 * own `providers`, so the messages go away when the user leaves the page.
 */
@Injectable()
export class PageToasts {
  private nextId = 1;
  private readonly items = signal<PageToast[]>([]);
  readonly toasts = this.items.asReadonly();

  show(message: string, type: PageToast['type'] = 'success'): void {
    const id = this.nextId++;
    this.items.update(toasts => [...toasts, { id, message, type }]);
    setTimeout(() => this.items.update(toasts => toasts.filter(toast => toast.id !== id)), VISIBLE_MS);
  }

  error(message: string): void {
    this.show(message, 'error');
  }
}
