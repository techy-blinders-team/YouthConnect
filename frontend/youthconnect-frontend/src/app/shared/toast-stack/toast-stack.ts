import { Component, inject } from '@angular/core';
import { PageToasts } from './page-toasts';

/** Shows the messages of the page's PageToasts in the top right corner. */
@Component({
  selector: 'app-toast-stack',
  template: `
    @for (toast of toasts(); track toast.id) {
    <div class="toast" [class.error]="toast.type === 'error'">{{ toast.message }}</div>
    }
  `,
  styleUrl: './toast-stack.scss',
})
export class ToastStack {
  protected readonly toasts = inject(PageToasts).toasts;
}
