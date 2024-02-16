/*
 * (c) Copyright 2024 Swiss Post Ltd.
 */
import {DatePipe} from '@angular/common';
import {signal} from '@angular/core';
import {ComponentFixture, TestBed} from '@angular/core/testing';
import {FormsModule} from '@angular/forms';
import {Router, RouterLink} from '@angular/router';
import {Store} from '@ngrx/store';
import {TranslateModule, TranslateService} from '@ngx-translate/core';
import {MockElectionEventConfig, RandomArray} from '@sdm/shared-util-testing';
import {ConfigurationFile} from '@sdm/shared-util-types';
import {MockDirective, MockModule, MockPipe, MockProvider} from 'ng-mocks';
import {ElectionSelectionComponent} from './election-selection.component';

describe('ElectionSelectionComponent', () => {
  let fixture: ComponentFixture<ElectionSelectionComponent>;

  let configurationFiles: ConfigurationFile[];

  beforeEach(async () => {
    configurationFiles = RandomArray(MockElectionEventConfig, 1);

    await TestBed.configureTestingModule({
      declarations: [MockPipe(DatePipe, (value) => value as any)],
      imports: [
        ElectionSelectionComponent,
        MockModule(TranslateModule),
        MockDirective(RouterLink),
        MockModule(FormsModule),
      ],
      providers: [
        MockProvider(Router, {
          navigate: jest.fn(),
        }),
        MockProvider(TranslateService),
        MockProvider(Store, {
          selectSignal: jest.fn().mockReturnValue(signal(configurationFiles)),
        }),
      ],
    }).compileComponents();

    fixture = TestBed.createComponent(ElectionSelectionComponent);

    fixture.detectChanges();
  });

  it('should be created', () => {
    expect(fixture).toBeTruthy();
  });
});
