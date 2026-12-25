import { Component, computed, input, output } from '@angular/core';
import { clampPage, pageCount, visiblePages } from './paging';

/**
 * Item count and page buttons below a list. Shows nothing while the list fits on one page.
 * The page around it sets the space and, with the --pagination-* variables, the look.
 */
@Component({
  selector: 'app-pagination',
  templateUrl: './pagination.html',
  styleUrl: './pagination.scss',
  host: { '[class.panel]': 'variant() === "panel"' },
})
export class Pagination {
  readonly page = input.required<number>();
  readonly totalItems = input.required<number>();
  readonly pageSize = input.required<number>();
  /** What the list holds, such as "event". */
  readonly itemName = input.required<string>();
  /** "panel" has the larger buttons of the approval side panels. */
  readonly variant = input<'page' | 'panel'>('page');
  readonly pageChange = output<number>();

  protected readonly totalPages = computed(() => pageCount(this.totalItems(), this.pageSize()));
  protected readonly currentPage = computed(() => clampPage(this.page(), this.totalItems(), this.pageSize()));
  protected readonly pages = computed(() => visiblePages(this.currentPage(), this.totalPages()));
  protected readonly shownItems = computed(() =>
    Math.min(this.pageSize(), this.totalItems() - (this.currentPage() - 1) * this.pageSize())
  );
  protected readonly hasPagesBefore = computed(() => this.pages()[0] > 1);
  protected readonly hasPagesAfter = computed(() => this.pages()[this.pages().length - 1] < this.totalPages());

  protected goTo(page: number): void {
    const target = clampPage(page, this.totalItems(), this.pageSize());
    if (target !== this.page()) {
      this.pageChange.emit(target);
    }
  }
}
