import { Component, OnDestroy, OnInit } from '@angular/core';
import { Router } from '@angular/router';
import { NavigationBar } from "@shared/navigation-bar/navigation-bar";
import { Carousel } from "../carousel/carousel";
import { LeadersLandingPage } from "../leaders-landing-page/leaders-landing-page";
import { ScrollIndicatorComponent } from "../scroll-indicator/app-scroll-indicator";

@Component({
  selector: 'app-landing-page',
  imports: [NavigationBar, Carousel, LeadersLandingPage, ScrollIndicatorComponent],
  templateUrl: './landing-page.html',
  styleUrl: './landing-page.scss',
})
export class LandingPage {

  constructor(private router: Router) { }

  navigateTo(route: string): void {
    this.router.navigate([route]);
  }
}
