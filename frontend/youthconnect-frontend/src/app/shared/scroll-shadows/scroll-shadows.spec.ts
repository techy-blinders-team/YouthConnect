import { Component } from '@angular/core';
import { TestBed } from '@angular/core/testing';
import { ScrollShadows } from './scroll-shadows';

@Component({
  imports: [ScrollShadows],
  template: `<div appScrollShadows style="height: 100px; overflow: auto"><div style="height: 400px"></div></div>`,
})
class Host {}

describe('ScrollShadows', () => {
  it('marks the directions that can still be scrolled', () => {
    const fixture = TestBed.createComponent(Host);
    fixture.detectChanges();
    const box: HTMLElement = fixture.nativeElement.querySelector('[appScrollShadows]');
    const scrollTo = (top: number) => {
      box.scrollTop = top;
      box.dispatchEvent(new Event('scroll'));
      return [box.classList.contains('can-scroll-up'), box.classList.contains('can-scroll-down')];
    };

    expect(scrollTo(0)).toEqual([false, true]);
    expect(scrollTo(150)).toEqual([true, true]);
    expect(scrollTo(300)).toEqual([true, false]);
  });
});
