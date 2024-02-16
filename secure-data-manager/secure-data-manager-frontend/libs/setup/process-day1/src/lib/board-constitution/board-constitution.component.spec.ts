/*
 * (c) Copyright 2024 Swiss Post Ltd.
 */
import {ComponentFixture, TestBed} from '@angular/core/testing';
import {Router} from '@angular/router';
import {TranslateModule} from '@ngx-translate/core';
import {MockComponent, MockModule, MockProvider} from 'ng-mocks';
import {PasswordCreationComponent} from '@sdm/shared-feature-passwords';
import {Store} from '@ngrx/store';
import {signal} from '@angular/core';
import {MockBoardMember, RandomArray} from '@sdm/shared-util-testing';
import {BoardConstitutionComponent} from './board-constitution.component';

describe('BoardConstitutionComponent', () => {
  let component: BoardConstitutionComponent;
  let fixture: ComponentFixture<BoardConstitutionComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [
        BoardConstitutionComponent,
        MockModule(TranslateModule),
        MockComponent(PasswordCreationComponent),
      ],
      providers: [
        MockProvider(Router),
        MockProvider(Store, {
          selectSignal: () => signal(RandomArray(MockBoardMember)) as any,
        }),
      ],
    }).compileComponents();

    fixture = TestBed.createComponent(BoardConstitutionComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
