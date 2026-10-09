/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */
import { ComponentFixture, TestBed } from '@angular/core/testing';
import { provideRouter } from '@angular/router';
import { provideTestTranslate } from '@sdm/shared-util-testing';
import { APP_NAME } from '@sdm/shared-util-types';
import { GoodbyeComponent } from './goodbye.component';

describe('GoodbyeComponent', () => {
    let component: GoodbyeComponent;
    let fixture: ComponentFixture<GoodbyeComponent>;

    beforeEach(async () => {
        await TestBed.configureTestingModule({
            imports: [GoodbyeComponent],
            providers: [
                provideRouter([]),
                provideTestTranslate(),
                {
                    provide: APP_NAME,
                    useValue: 'MOCK APPLICATION NAME',
                },
            ],
        }).compileComponents();

        fixture = TestBed.createComponent(GoodbyeComponent);
        component = fixture.componentInstance;
        fixture.detectChanges();
    });

    it('should create', () => {
        expect(component).toBeTruthy();
    });
});
