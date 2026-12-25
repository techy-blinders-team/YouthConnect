import { clampPage, pageCount, pageItems, visiblePages } from './paging';

describe('paging', () => {
  const items = Array.from({ length: 23 }, (_, index) => index + 1);

  it('counts pages', () => {
    expect(pageCount(0, 10)).toBe(0);
    expect(pageCount(10, 10)).toBe(1);
    expect(pageCount(11, 10)).toBe(2);
  });

  it('keeps the page inside the pages that exist', () => {
    expect(clampPage(0, 23, 10)).toBe(1);
    expect(clampPage(2, 23, 10)).toBe(2);
    expect(clampPage(9, 23, 10)).toBe(3);
    expect(clampPage(4, 0, 10)).toBe(1);
  });

  it('returns the items of a page', () => {
    expect(pageItems(items, 1, 10)).toEqual([1, 2, 3, 4, 5, 6, 7, 8, 9, 10]);
    expect(pageItems(items, 3, 10)).toEqual([21, 22, 23]);
    expect(pageItems([], 1, 10)).toEqual([]);
  });

  it('shows the last page when a search leaves fewer pages', () => {
    expect(pageItems([1, 2], 3, 10)).toEqual([1, 2]);
  });

  it('shows up to three page numbers around the current page', () => {
    expect(visiblePages(1, 0)).toEqual([]);
    expect(visiblePages(2, 2)).toEqual([1, 2]);
    expect(visiblePages(1, 6)).toEqual([1, 2, 3]);
    expect(visiblePages(2, 6)).toEqual([1, 2, 3]);
    expect(visiblePages(4, 6)).toEqual([3, 4, 5]);
    expect(visiblePages(5, 6)).toEqual([4, 5, 6]);
    expect(visiblePages(6, 6)).toEqual([4, 5, 6]);
  });
});
