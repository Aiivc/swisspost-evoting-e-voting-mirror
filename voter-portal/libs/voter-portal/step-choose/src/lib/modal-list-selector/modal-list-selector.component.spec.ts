/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */
import { ComponentFixture, TestBed } from '@angular/core/testing';
import { FormsModule } from '@angular/forms';
import { By } from '@angular/platform-browser';
import { NgbCollapseModule } from '@ng-bootstrap/ng-bootstrap';
import { TranslatePipe } from '@ngx-translate/core';
import { MockList, mockTranslateText } from '@vp/shared-util-testing';
import { TranslateTextPipe } from 'e-voting-libraries-ui-kit';
import { MockModule, MockPipe } from 'ng-mocks';
import { ModalListSelectorComponent } from './modal-list-selector.component';

describe('ModalListSelectorComponent', () => {
	let component: ModalListSelectorComponent;
	let fixture: ComponentFixture<ModalListSelectorComponent>;

	beforeEach(async () => {
		await TestBed.configureTestingModule({
			imports: [FormsModule, MockModule(NgbCollapseModule)],
			declarations: [
				ModalListSelectorComponent,
				MockPipe(TranslatePipe, (value) => value),
				MockPipe(TranslateTextPipe, mockTranslateText),
			],
		}).compileComponents();

		fixture = TestBed.createComponent(ModalListSelectorComponent);
		component = fixture.componentInstance;

		fixture.componentRef.setInput('list', MockList());
		fixture.componentRef.setInput('candidates', []);
		fixture.componentRef.setInput('isSelected', false);
		fixture.componentRef.setInput('showDetails', false);

		fixture.detectChanges();
	});

	function getCheckbox() {
		return fixture.debugElement.query(By.css('input[type="checkbox"]'));
	}

	it('should create', () => {
		expect(component).toBeTruthy();
	});

	it('should emit selectedChange when checkbox is clicked', () => {
		const selectedChangeSpy = jest.fn();
		component.selectedChange.subscribe(selectedChangeSpy);

		fixture.componentRef.setInput('isSelected', true);
		fixture.detectChanges();

		getCheckbox().nativeElement.click();
		fixture.detectChanges();

		expect(selectedChangeSpy).toHaveBeenCalled();
	});
});
