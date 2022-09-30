/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
import {ComponentFixture, TestBed} from '@angular/core/testing';

import {BackendErrorComponent} from './backend-error.component';
import {TranslateTestingModule} from 'ngx-translate-testing';
import {HttpClientTestingModule} from '@angular/common/http/testing';
import {NgbModule} from '@ng-bootstrap/ng-bootstrap';
import {MockPipe} from 'ng-mocks';
import '@angular/localize/init';
import {ErrorMessagePipe} from '../error-message.pipe';

describe('BackendErrorComponent', () => {
  let component: BackendErrorComponent;
  let fixture: ComponentFixture<BackendErrorComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [
        TranslateTestingModule.withTranslations({}).withDefaultLanguage('fr'),
        HttpClientTestingModule,
        NgbModule,
      ],
      declarations: [BackendErrorComponent, MockPipe(ErrorMessagePipe)],
    }).compileComponents();
  });

  beforeEach(() => {
    fixture = TestBed.createComponent(BackendErrorComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
