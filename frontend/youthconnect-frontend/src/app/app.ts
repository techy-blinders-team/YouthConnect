import { Component, OnDestroy, OnInit, signal, inject } from '@angular/core';
import { RouterOutlet } from '@angular/router';
import { Subject, takeUntil } from 'rxjs';
import { NotificationService } from '@core/services/notification.service';
import { SessionService } from '@core/services/session.service';

@Component({
  selector: 'app-root',
  standalone: true,
  imports: [RouterOutlet],
  templateUrl: './app.html',
  styleUrl: './app.scss'
})
export class App implements OnInit, OnDestroy {
  title = signal('youthconnect-frontend');
  private session = inject(SessionService);
  private notificationService = inject(NotificationService);
  private destroy$ = new Subject<void>();

  ngOnInit(): void {
    this.session.youth$
      .pipe(takeUntil(this.destroy$))
      .subscribe(user => {
        if (user?.userId) {
          this.notificationService.startUnreadCountPolling();
        } else {
          this.notificationService.stopUnreadCountPolling();
          this.notificationService.updateUnreadCount(0);
        }
      });
  }

  ngOnDestroy(): void {
    this.destroy$.next();
    this.destroy$.complete();
  }
}