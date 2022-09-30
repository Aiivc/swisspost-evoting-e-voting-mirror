/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
import {ComponentFixture, TestBed} from '@angular/core/testing';
import {RouterTestingModule} from '@angular/router/testing';
import {ReactiveFormsModule} from '@angular/forms';
import {NgbDatepickerModule} from '@ng-bootstrap/ng-bootstrap';
import {MockStore, provideMockStore} from '@ngrx/store/testing';
import {InputMaskModule} from '@ngneat/input-mask';
import {HttpClientTestingModule} from '@angular/common/http/testing';
import {SharedIconsModule} from '@swiss-post/shared/icons';
import {
  BackendErrorComponent,
  CancelState,
  ClearableInputComponent,
  FAQService,
  ProcessCancellationService,
} from '@swiss-post/shared/ui';
import {
  BackendError,
  Identification,
  IVoterPortalConfig,
} from '@swiss-post/types';
import {MockComponent, MockModule, MockProvider} from 'ng-mocks';
import {TranslateTestingModule} from 'ngx-translate-testing';

import {StartVotingComponent} from './start-voting.component';
import {ConfigurationService} from '@swiss-post/shared/configuration';
import {IdentificationComponent} from '../identification/identification.component';
import {SHARED_FEATURE_KEY} from '@swiss-post/shared/state';
import {DebugElement} from '@angular/core';
import {By} from '@angular/platform-browser';
import {RandomInitializationCode, RandomInt} from '@swiss-post/shared/testing';

class MockState {
  error: BackendError | undefined;
}

describe('StartVotingComponent', () => {
  let component: StartVotingComponent;
  let fixture: ComponentFixture<StartVotingComponent>;
  let store: MockStore;
  let processCancellationService: ProcessCancellationService;
  let faqService: FAQService;

  const initialState: MockState = Object.freeze(new MockState());

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [
        ReactiveFormsModule,
        InputMaskModule,
        MockModule(SharedIconsModule),
        MockModule(NgbDatepickerModule),
        HttpClientTestingModule,
        RouterTestingModule,
        TranslateTestingModule.withTranslations({}),
      ],
      providers: [
        provideMockStore({
          initialState: {[SHARED_FEATURE_KEY]: initialState},
        }),
        MockProvider(ProcessCancellationService, {
          cancelState: CancelState.NO_CANCEL_VOTE_OR_LEAVE_PROCESS,
        }),
        MockProvider(FAQService),
        MockProvider(ConfigurationService, {
          configuration: {
            identification: Identification.DATE_OF_BIRTH,
          } as IVoterPortalConfig,
        }),
      ],
      declarations: [
        StartVotingComponent,
        MockComponent(ClearableInputComponent),
        MockComponent(IdentificationComponent),
        MockComponent(BackendErrorComponent),
      ],
    }).compileComponents();
  });

  beforeEach(() => {
    store = TestBed.inject(MockStore);
    processCancellationService = TestBed.inject(ProcessCancellationService);
    faqService = TestBed.inject(FAQService);
    fixture = TestBed.createComponent(StartVotingComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });

  it('should render title', () => {
    const fixture = TestBed.createComponent(StartVotingComponent);
    fixture.detectChanges();
    const compiled = fixture.nativeElement as HTMLElement;
    expect(compiled.querySelector('h1')?.textContent).toContain(
      'startvoting.title'
    );
  });

  describe('backend-error messages', () => {
    let errorComponent: DebugElement;
    let divInvalidKey: DebugElement;

    const setError = (error: BackendError | undefined) => {
      store.setState({[SHARED_FEATURE_KEY]: {...initialState, error}});
      fixture.detectChanges();
      errorComponent = fixture.debugElement.query(By.css('swp-backenderror'));
      divInvalidKey = fixture.debugElement.query(
        By.css('#initializationCode-invalid')
      );
    };

    it('should not show any backend-error by default', () => {
      setError(undefined);
      expect(errorComponent).toBeFalsy();
      expect(divInvalidKey).toBeFalsy();
    });

    it('should show backend-error in top area', () => {
      setError({
        badKey: false,
      } as BackendError);
      expect(errorComponent).toBeTruthy();
      expect(divInvalidKey).toBeFalsy();
    });

    it('should show backend-error below by the ballot casting key', () => {
      setError({
        badKey: true,
      } as BackendError);
      expect(errorComponent).toBeFalsy();
      expect(divInvalidKey).toBeTruthy();
    });
  });

  describe('form validation, initialization code', () => {
    describe('initialState', () => {
      it('should not show validation error without clicking submit button', () => {
        const validationError = fixture.debugElement.query(
          By.css('#initializationCode-required')
        );
        expect(validationError).toBeFalsy();
      });
    });

    describe('validators', () => {
      const setInputValue = (value: string) => {
        const initializationCodeInputElement = fixture.debugElement.query(
          By.css('#initializationCode')
        ).nativeElement;
        initializationCodeInputElement.value = value;
        initializationCodeInputElement.dispatchEvent(new Event('input'));
        fixture.detectChanges();
      };

      it('should not validate with partial input', () => {
        const completeCode = RandomInitializationCode();
        const partialCode = completeCode.substring(0, RandomInt(completeCode.length - 1));

        setInputValue(partialCode);

        expect(
          fixture.debugElement.componentInstance.initializationCode.invalid
        ).toBeTruthy();
      });

      it('should validate with valid input', () => {
        setInputValue(RandomInitializationCode());
        expect(
          fixture.debugElement.componentInstance.initializationCode.invalid
        ).toBeFalsy();
      });
    });

    describe('validation error messages', () => {
      let validationErrorDiv: DebugElement;

      const setupInputValueAndClickSubmitButton = (bckValue: string) => {
        fixture.debugElement.componentInstance.initializationCode.setValue(
          bckValue
        );
        fixture.detectChanges();

        const confirmButtonElement = fixture.debugElement.query(
          By.css('#btn_start_voting')
        ).nativeElement;

        confirmButtonElement.click();
        fixture.detectChanges();

        validationErrorDiv = fixture.debugElement.query(
          By.css('#initializationCode-required')
        );
      };

      it('should show validation error without input after submit button is clicked', () => {
        setupInputValueAndClickSubmitButton('');
        expect(validationErrorDiv).toBeTruthy();
      });

      it('should not show validation error with correct input after submit button is clicked', () => {
        setupInputValueAndClickSubmitButton('1111 2222 3333 4444 5555 6666');
        expect(validationErrorDiv).toBeFalsy();
      });
    });

    describe('information messages', () => {
      const setConfig = (
        newCancelState: CancelState,
        newIdentification: Identification
      ) => {
        component.identification = newIdentification;
        processCancellationService.cancelState = newCancelState;
        fixture.detectChanges();
      };

      it('should show leaveMessage_dob', () => {
        setConfig(CancelState.LEAVE_PROCESS, Identification.DATE_OF_BIRTH);
        const messageDiv = fixture.debugElement.query(
          By.css('#leaveMessage_dob')
        );
        expect(messageDiv).toBeTruthy();
        expect(messageDiv.nativeElement.textContent).toContain(
          'startvoting.leave.dob'
        );
      });

      it('should not show leaveMessage_dob', () => {
        setConfig(CancelState.CANCEL_VOTE, Identification.DATE_OF_BIRTH);
        const messageDiv = fixture.debugElement.query(
          By.css('#leaveMessage_dob')
        );
        expect(messageDiv).toBeFalsy();
      });

      it('should show leaveMessage_yob', () => {
        setConfig(CancelState.LEAVE_PROCESS, Identification.YEAR_OF_BIRTH);
        const messageDiv = fixture.debugElement.query(
          By.css('#leaveMessage_yob')
        );
        expect(messageDiv).toBeTruthy();
        expect(messageDiv.nativeElement.textContent).toContain(
          'startvoting.leave.yob'
        );
      });

      it('should not show leaveMessage_yob', () => {
        setConfig(CancelState.LEAVE_PROCESS, Identification.DATE_OF_BIRTH);
        const messageDiv = fixture.debugElement.query(
          By.css('#leaveMessage_yob')
        );
        expect(messageDiv).toBeFalsy();
      });

      it('should show quitMessage', () => {
        setConfig(CancelState.QUIT, Identification.DATE_OF_BIRTH);
        const messageDiv = fixture.debugElement.query(By.css('#quitMessage'));
        expect(messageDiv).toBeTruthy();
        expect(messageDiv.nativeElement.textContent).toContain(
          'startvoting.quittedsuccessfully'
        );
      });

      it('should not show quitMessage', () => {
        setConfig(CancelState.LEAVE_PROCESS, Identification.DATE_OF_BIRTH);
        const messageDiv = fixture.debugElement.query(By.css('#quitMessage'));
        expect(messageDiv).toBeFalsy();
      });

      it('should show enterIdentificationCodeMessage for dob', () => {
        setConfig(
          CancelState.NO_CANCEL_VOTE_OR_LEAVE_PROCESS,
          Identification.DATE_OF_BIRTH
        );
        const messageDiv = fixture.debugElement.query(
          By.css('#enterIdentificationCodeMessage')
        );
        expect(messageDiv).toBeTruthy();
        expect(messageDiv.nativeElement.textContent).toContain(
          'startvoting.enterinitializationcode.dob'
        );
      });

      it('should show enterIdentificationCodeMessage for yob', () => {
        setConfig(
          CancelState.NO_CANCEL_VOTE_OR_LEAVE_PROCESS,
          Identification.YEAR_OF_BIRTH
        );
        const messageDiv = fixture.debugElement.query(
          By.css('#enterIdentificationCodeMessage')
        );
        expect(messageDiv).toBeTruthy();
        expect(messageDiv.nativeElement.textContent).toContain(
          'startvoting.enterinitializationcode.yob'
        );
      });
    });

    describe('help buttons', () => {
      const clickHelpButton = (helpButtonId: string) => {
        jest.spyOn(faqService, 'showFAQ');
        const faqButton = fixture.debugElement.query(
          By.css(`#${helpButtonId}`)
        );
        faqButton.nativeElement.click();
      };

      it('should call showFAQ on click on show-faq-link', () => {
        clickHelpButton('show-faq-link');
        expect(faqService.showFAQ).toBeCalled();
      });
    });
  });
});
