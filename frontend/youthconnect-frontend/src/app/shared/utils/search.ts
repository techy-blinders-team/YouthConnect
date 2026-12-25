/** True when any of the values contains the search text. An empty search matches everything. */
export function matchesSearch(search: string, values: (string | null | undefined)[]): boolean {
  const text = search.toLowerCase();
  return !text.trim() || values.some((value) => value?.toLowerCase().includes(text));
}
