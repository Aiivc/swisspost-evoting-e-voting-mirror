/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */
import { ComponentFixture, TestBed } from '@angular/core/testing';
import { RouterTestingModule } from '@angular/router/testing';
import { provideMockStore } from '@ngrx/store/testing';
import { TranslateModule } from '@ngx-translate/core';
import { MockTranslateServiceProvider } from '@vp/shared-util-testing';
import { InitializationPageComponent } from './initialization-page.component';

describe('InitializationPageComponent', () => {
    let component: InitializationPageComponent;
    let fixture: ComponentFixture<InitializationPageComponent>;

    beforeEach(async () => {
        await TestBed.configureTestingModule({
            imports: [RouterTestingModule, TranslateModule, InitializationPageComponent],
            providers: [provideMockStore({ initialState: {} }), MockTranslateServiceProvider({})],
        }).compileComponents();

        fixture = TestBed.createComponent(InitializationPageComponent);
        component = fixture.componentInstance;
        fixture.detectChanges();
    });

    it('should create', () => {
        expect(component).toBeTruthy();
    });
});
