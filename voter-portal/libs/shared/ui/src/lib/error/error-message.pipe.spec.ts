/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
import {Identification} from '@swiss-post/types';
import {ErrorMessagePipe} from './error-message.pipe';
import {TestBed} from '@angular/core/testing';
import {TranslateTestingModule} from 'ngx-translate-testing';
import {ConfigurationService} from '@swiss-post/shared/configuration';


describe('ErrorMessagePipe', () => {

  const configurationServiceMock = {
    configuration: {
      identification: Identification.DATE_OF_BIRTH,
    },
  } as ConfigurationService;


  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [
        TranslateTestingModule.withTranslations({}).withDefaultLanguage('fr'),
      ],
    }).compileComponents();
  });

  it('create an instance', () => {
    const pipe = new ErrorMessagePipe(configurationServiceMock);
    expect(pipe).toBeTruthy();
  });
});
