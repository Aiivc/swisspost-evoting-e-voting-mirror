/*
 * (c) Copyright 2025 Swiss Post Ltd.
 */
import { ComponentFixture, TestBed } from '@angular/core/testing';
import { ProcessCancellationService } from '@vp/ui-services';
import { IconComponent } from '@vp/ui-components';
import { MockComponent, MockPipe, MockProvider } from 'ng-mocks';
import { FooterComponentComponent } from './footer.component';
import { By } from '@angular/platform-browser';
import { Component, DebugElement } from '@angular/core';
import { TranslatePipe } from '@ngx-translate/core';

@Component({
	standalone: false,
	template: `
		<vp-footer [hasCancelButton]="showCancelButton">
			<button type="button" id="host-button">Click me</button>
		</vp-footer>
	`,
})
class TestingHostComponent {
	showCancelButton!: boolean;
}

describe('FooterComponentComponent', () => {
	let component: TestingHostComponent;
	let fixture: ComponentFixture<TestingHostComponent>;
	let mockProcessCancellationService: jest.Mocked<ProcessCancellationService>;
	let cancelButton: DebugElement;
	let hostButton: DebugElement;

	beforeEach(async () => {
		mockProcessCancellationService = {
			leaveProcess: jest.fn(),
		} as any;

		await TestBed.configureTestingModule({
			declarations: [
				TestingHostComponent,
				FooterComponentComponent,
				MockComponent(IconComponent),
				MockPipe(TranslatePipe),
			],
			providers: [
				MockProvider(
					ProcessCancellationService,
					mockProcessCancellationService,
				),
			],
		}).compileComponents();

		fixture = TestBed.createComponent(TestingHostComponent);
		component = fixture.componentInstance;
	});

	function setShowCancelButton(showCancelButton: boolean) {
		component.showCancelButton = showCancelButton;

		fixture.detectChanges();

		cancelButton = fixture.debugElement.query(By.css('#cancel-process'));
		hostButton = fixture.debugElement.query(By.css('#host-button'));
	}

	describe('showCancelButton is true', () => {
		beforeEach(() => {
			setShowCancelButton(true);
		});

		it('should display the host content as first element', () => {
			expect(hostButton).toBeTruthy();
			expect(hostButton.nativeElement.matches(':first-child')).toBeTruthy();
		});

		it('should display the cancel button as last element', () => {
			expect(cancelButton).toBeTruthy();
			expect(cancelButton.nativeElement.matches(':last-child')).toBeTruthy();
		});

		it('should call leaveProcess on when the cancel button is clicked', () => {
			cancelButton.nativeElement.click();
			expect(mockProcessCancellationService.leaveProcess).toHaveBeenCalled();
		});
	});

	describe('showCancelButton is false', () => {
		beforeEach(() => {
			setShowCancelButton(false);
		});

		it('should only display the host content', () => {
			expect(hostButton).toBeTruthy();
			expect(hostButton.nativeElement.matches(':only-child')).toBeTruthy();
		});
	});
});
