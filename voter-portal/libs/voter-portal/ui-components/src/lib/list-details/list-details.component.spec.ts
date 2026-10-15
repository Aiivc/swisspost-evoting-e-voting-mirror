/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */
import { ComponentFixture, TestBed } from '@angular/core/testing';
import { By } from '@angular/platform-browser';
import { NgbCollapse } from '@ng-bootstrap/ng-bootstrap';
import { MockEmptyList, MockList, mockTranslateText } from '@vp/shared-util-testing';
import { TranslateTextPipe } from 'e-voting-libraries-ui-kit';
import { MockPipe } from 'ng-mocks';
import { ListDetailsComponent } from './list-details.component';

describe('ListDetailsComponent', () => {
    let component: ListDetailsComponent;
    let fixture: ComponentFixture<ListDetailsComponent>;

    beforeEach(async () => {
        await TestBed.configureTestingModule({
            imports: [ListDetailsComponent],
        })
            .overrideComponent(ListDetailsComponent, {
                set: {
                    imports: [NgbCollapse, MockPipe(TranslateTextPipe, mockTranslateText)],
                },
            })
            .compileComponents();

        fixture = TestBed.createComponent(ListDetailsComponent);
        component = fixture.componentInstance;
    });

    function render(list: unknown, showDetails = true) {
        fixture.componentRef.setInput('list', list);
        fixture.componentRef.setInput('showDetails', showDetails);
        fixture.detectChanges();
    }

    function getLines() {
        return fixture.debugElement
            .queryAll(By.css('li'))
            .map(line => line.nativeElement.textContent.trim());
    }

    it('should create', () => {
        render(MockList());

        expect(component).toBeTruthy();
    });

    it('should render both union lines', () => {
        render(
            MockList({
                displayListLine2: 'Listenverbindung: 02a, 02b',
                displayListLine3: 'Unterlistenverbindung: 08a, 08b',
            }),
        );

        expect(getLines()).toEqual([
            'Listenverbindung: 02a, 02b',
            'Unterlistenverbindung: 08a, 08b',
        ]);
    });

    it('should skip a missing union line', () => {
        render(MockList({ displayListLine3: 'Unterlistenverbindung: 08a, 08b' }));

        expect(getLines()).toEqual(['Unterlistenverbindung: 08a, 08b']);
    });

    it('should render nothing for a list without union information', () => {
        render(MockList());

        expect(fixture.debugElement.query(By.css('ul'))).toBeNull();
    });

    it('should render nothing for an empty list', () => {
        render(MockEmptyList());

        expect(fixture.debugElement.query(By.css('ul'))).toBeNull();
    });

    it('should collapse the union lines when showDetails is false', () => {
        render(MockList({ displayListLine2: 'Listenverbindung: 02a, 02b' }), false);

        const list = fixture.debugElement.query(By.css('ul'));
        expect(list.nativeElement.classList).toContain('collapse');
        expect(list.nativeElement.classList).not.toContain('show');
    });
});
