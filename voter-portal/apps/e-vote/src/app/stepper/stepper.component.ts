import { Component, OnDestroy, OnInit } from '@angular/core';
import { ActivatedRoute, NavigationEnd, Route, Router } from '@angular/router';
import { Nullable } from "@swiss-post/types";
import { Subscription } from 'rxjs';
import { filter } from 'rxjs/operators';
/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
import { routes } from '../app-routing.module';

@Component({
  selector: 'swp-stepper',
  templateUrl: './stepper.component.html',
  styleUrls: ['./stepper.component.scss']
})
export class StepperComponent implements OnInit, OnDestroy {
  steps!: Route[];
  currentStep: Nullable<Route>;
  progress!: { nbSteps: number, currStep: number };
  routerEventsSubscription!: Subscription;

  constructor(
    private readonly router: Router,
    private readonly activatedRoute: ActivatedRoute,
  ) {
    this.steps = routes.filter(this.getStepName);
  }

  ngOnInit() {
    this.routerEventsSubscription = this.router.events
      .pipe(filter(routerEvent => routerEvent instanceof NavigationEnd))
      .subscribe(() => {
        this.currentStep = this.activatedRoute.snapshot.firstChild?.routeConfig;
        this.progress = {nbSteps: this.steps.length, currStep: this.steps.findIndex(this.isCurrentStep) + 1};

        window.requestAnimationFrame(() => {
          const stepper = document.querySelector<HTMLElement>('#voting-progress-stepper [aria-current="step"]');
          if (stepper) {
            stepper.focus();
          }
        })
      });
  }

  ngOnDestroy() {
    this.routerEventsSubscription.unsubscribe();
  }

  getStepName(route: Nullable<Route>): string | undefined {
    return route?.data?.stepName;
  }

  private readonly isCurrentStep = (route: Nullable<Route>): boolean => {
    return this.getStepName(route) === this.getStepName(this.currentStep);
  }
}
