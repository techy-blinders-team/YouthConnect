import { TaskResponse } from '@core/models/task.model';
import { compareTasks, isKnownStatus, statusClass, statusLabel } from './task-display';

describe('task display', () => {
  it('tells known statuses from typed ones', () => {
    expect(isKnownStatus('IN_PROGRESS')).toBeTrue();
    expect(isKnownStatus('Waiting')).toBeFalse();
    expect(statusClass('done')).toBe('status-done');
    expect(statusClass('Waiting')).toBe('status-custom');
    expect(statusLabel('IN_PROGRESS')).toBe('IN PROGRESS');
  });

  it('sorts by due date with finished tasks last', () => {
    const task = (taskId: number, status: string, dueDate?: string) =>
      ({ taskId, status, dueDate }) as TaskResponse;
    const tasks = [
      task(1, 'DONE', '2026-01-01'),
      task(2, 'TODO'),
      task(3, 'TODO', '2026-03-01'),
      task(4, 'PRIO', '2026-02-01'),
      task(5, 'DONE'),
    ];
    expect(tasks.sort(compareTasks).map((item) => item.taskId)).toEqual([4, 3, 2, 1, 5]);
  });
});
