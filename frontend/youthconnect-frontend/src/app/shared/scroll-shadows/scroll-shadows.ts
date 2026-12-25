import { AfterViewInit, Directive, ElementRef, OnDestroy, inject } from '@angular/core';

const MARGIN = 10;

/**
 * Put on a scrolling element: adds the classes `can-scroll-up` and `can-scroll-down` while
 * there is more to see in that direction, so its stylesheet can show a shadow there.
 */
@Directive({
  selector: '[appScrollShadows]',
  host: { '(scroll)': 'update()' },
})
export class ScrollShadows implements AfterViewInit, OnDestroy {
  private readonly element = inject<ElementRef<HTMLElement>>(ElementRef).nativeElement;
  private readonly resizeObserver = new ResizeObserver(() => this.update());

  ngAfterViewInit(): void {
    this.resizeObserver.observe(this.element);
  }

  ngOnDestroy(): void {
    this.resizeObserver.disconnect();
  }

  protected update(): void {
    const { scrollTop, scrollHeight, clientHeight, classList } = this.element;
    classList.toggle('can-scroll-up', scrollTop > MARGIN);
    classList.toggle('can-scroll-down', scrollTop < scrollHeight - clientHeight - MARGIN);
  }
}
