const VISIBLE_PAGES = 3;

export function pageCount(totalItems: number, pageSize: number): number {
  return Math.ceil(totalItems / pageSize);
}

/** Keeps a page number inside the pages that exist. */
export function clampPage(page: number, totalItems: number, pageSize: number): number {
  return Math.min(Math.max(page, 1), Math.max(pageCount(totalItems, pageSize), 1));
}

/** The items of one page. A page past the end gives the last page. */
export function pageItems<T>(items: T[], page: number, pageSize: number): T[] {
  const start = (clampPage(page, items.length, pageSize) - 1) * pageSize;
  return items.slice(start, start + pageSize);
}

/** The page numbers to show: the current page with a neighbor on each side. */
export function visiblePages(page: number, totalPages: number): number[] {
  const length = Math.min(VISIBLE_PAGES, Math.max(totalPages, 0));
  const first = Math.min(Math.max(page - 1, 1), Math.max(totalPages - VISIBLE_PAGES + 1, 1));
  return Array.from({ length }, (_, index) => first + index);
}
