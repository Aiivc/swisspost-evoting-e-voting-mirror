/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
import {DebugElement} from '@angular/core';
import {ComponentFixture, TestBed} from '@angular/core/testing';
import {By} from '@angular/platform-browser';
import {ActivatedRoute, NavigationEnd, Route, Router} from '@angular/router';
import {RouterTestingModule} from '@angular/router/testing';
import {RandomArray, RandomBetween, RandomItem} from '@swiss-post/shared/testing';
import {TranslateTestingModule} from 'ngx-translate-testing';
import {Subject} from 'rxjs';
import {routes} from '../app-routing.module';
import {StepperComponent} from './stepper.component';

// Mock app routes
jest.mock('../app-routing.module', () => {
  const RandomRoute = (routeIndex: number, noStepNameProbability = 0.2) => ({
    data: {stepName: RandomBetween(`Step ${routeIndex}`, null, noStepNameProbability)},
  });

  let routes = RandomArray(RandomRoute, 10, 1);

  // Make sure there is at least one route with a step name
  const routesWithStepName = routes.filter((route) => !!route.data?.stepName);
  if (!routesWithStepName.length) {
    routes = [...routes, RandomRoute(routes.length, 0)];
  }

  return {routes};
});

describe('stepperComponent', () => {
  let component: StepperComponent;
  let fixture: ComponentFixture<StepperComponent>;
  let stepper: DebugElement;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [
        RouterTestingModule,
        TranslateTestingModule.withTranslations({}),
      ],
      declarations: [
        StepperComponent,
      ],
    }).compileComponents();
  });

  beforeEach(() => {
    fixture = TestBed.createComponent(StepperComponent);
    component = fixture.componentInstance;
  });

  function setCurrentStep(step: object | null) {
    component.currentStep = step;
    fixture.detectChanges();
    stepper = fixture.debugElement.query(By.css('#voting-progress-stepper'));
  }

  describe('stepper not rendered', () => {
    it('should not show the stepper if there is no current step', () => {
      setCurrentStep(null);

      expect(stepper).toBeFalsy();
    });

    it('should not show the stepper if the current step has no step name', () => {
      setCurrentStep({data: {stepName: null}});

      expect(stepper).toBeFalsy();
    });
  });


  describe('stepper rendered', () => {
    let steps: DebugElement[];
    let routesWithStepName: Route[];

    beforeEach(() => {
      setCurrentStep(RandomItem(routes, (route) => !!route.data?.stepName));
      steps = stepper.queryAll(By.css('.stepper-item'));
      routesWithStepName = routes.filter((route) => !!route.data?.stepName);
    });

    it('should show the stepper if the current step has a step name', () => {
      expect(stepper).toBeTruthy();
    });

    it('should show all the steps that have a step name', () => {
      routesWithStepName.forEach((route, i) => {
        expect(steps[i].nativeElement.textContent).toContain(route.data?.stepName);
      });
    });

    it('should show add an "aria-current" attribute to the current step only', () => {
      routesWithStepName.forEach((route, i) => {
        const expectedAriaCurrent = route.data?.stepName === component.currentStep?.data?.stepName ? 'step' : null;
        expect(steps[i].nativeElement.getAttribute('aria-current')).toBe(expectedAriaCurrent);
      });
    });

    describe('router events handling', () => {
      let router: Router;
      let activatedRoute: ActivatedRoute;
      let routerEventsSource: Subject<NavigationEnd>;

      beforeEach(() => {
        router = TestBed.inject(Router);
        activatedRoute = TestBed.inject(ActivatedRoute);

        // Mock router events
        routerEventsSource = new Subject();
        Object.defineProperty(router, 'events', {
          value: routerEventsSource.asObservable(),
        });

        // Mock activated route
        Object.defineProperty(activatedRoute.snapshot, 'firstChild', {
          value: {routeConfig: component.currentStep},
        });

        component.ngOnInit();
      });

      function triggerNavigationEnd() {
        routerEventsSource.next(new NavigationEnd(1, 'url', 'urlAfterRedirects'));
      }

      it('should properly set the current progress', () => {
        const currentStepIndex = routesWithStepName.findIndex((route) => {
          return route.data?.stepName === component.currentStep?.data?.stepName;
        });

        triggerNavigationEnd();

        const expectedProgress = {nbSteps: routesWithStepName.length, currStep: currentStepIndex + 1};
        expect(component.progress).toEqual(expectedProgress);
      });

      it('should focus on the current step item', () => {
        const currentStepItem: HTMLElement = stepper.query(By.css('.stepper-item[aria-current]')).nativeElement;
        const focusSpy = jest.spyOn(currentStepItem, 'focus');

        // Mock requestAnimationFrame to execute callback instantly
        jest
          .spyOn(window, 'requestAnimationFrame')
          .mockImplementation((callback: FrameRequestCallback) => {
            callback(0);
            return 0;
          });

        triggerNavigationEnd();

        expect(focusSpy).toHaveBeenCalledTimes(1);
      });

      it('should unsubscribe from the router events on destroy', () => {
        const unsubscribeSpy = jest.spyOn(component.routerEventsSubscription, 'unsubscribe');

        component.ngOnDestroy();

        expect(unsubscribeSpy).toHaveBeenCalledTimes(1);
      });
    });
  });
});
