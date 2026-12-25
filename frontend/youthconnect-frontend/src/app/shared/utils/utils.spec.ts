import { ageOf, toDateTimeInput } from './dates';
import { matchesSearch } from './search';

describe('shared helpers', () => {
  it('searches without looking at upper or lower case', () => {
    expect(matchesSearch('CRUZ', ['Ana', 'dela Cruz'])).toBeTrue();
    expect(matchesSearch('  ', [])).toBeTrue();
    expect(matchesSearch('x', ['Ana', null, undefined])).toBeFalse();
  });

  it('counts the birthday itself as a full year', () => {
    const today = new Date();
    const born = (days: number) =>
      new Date(today.getFullYear() - 20, today.getMonth(), today.getDate() + days).toISOString();
    expect(ageOf(born(0))).toBe(20);
    expect(ageOf(born(2))).toBe(today.getMonth() === 11 && today.getDate() > 29 ? 20 : 19);
  });

  it('writes a date for a datetime-local field', () => {
    expect(toDateTimeInput('2026-01-05T09:03:00')).toBe('2026-01-05T09:03');
  });
});
