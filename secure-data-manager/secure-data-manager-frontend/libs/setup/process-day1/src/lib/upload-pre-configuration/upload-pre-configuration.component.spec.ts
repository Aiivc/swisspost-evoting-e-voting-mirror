/*
 * (c) Copyright 2024 Swiss Post Ltd.
 */
import {ComponentFixture, TestBed} from '@angular/core/testing';
import {DropzoneComponent} from '@sdm/shared-ui-components';
import {TranslateModule} from '@ngx-translate/core';
import {FormsModule} from '@angular/forms';
import {MockComponent, MockModule, MockProvider} from 'ng-mocks';
import {Router} from '@angular/router';
import {By} from '@angular/platform-browser';
import {DebugElement} from '@angular/core';
import {UploadPreConfigurationComponent} from './upload-pre-configuration.component';
import {MockFile} from '@sdm/shared-util-testing';
import {HttpClient} from '@angular/common/http';
import {ToastService} from '@sdm/shared-ui-services';

describe('ConfigurationUploadComponent', () => {
	let component: UploadPreConfigurationComponent;
	let fixture: ComponentFixture<UploadPreConfigurationComponent>;

	let dropzone: DebugElement;
	let uploadButton: DebugElement;

	beforeEach(async () => {
		await TestBed.configureTestingModule({
			imports: [
				UploadPreConfigurationComponent,
				MockComponent(DropzoneComponent),
				MockModule(TranslateModule),
				MockModule(FormsModule),
			],
			providers: [
				MockProvider(Router, {
					navigate: jest.fn(),
				}),
				MockProvider(HttpClient),
				MockProvider(ToastService),
			],
		}).compileComponents();

		fixture = TestBed.createComponent(UploadPreConfigurationComponent);
		component = fixture.componentInstance;

		fixture.detectChanges();

		dropzone = fixture.debugElement.query(By.css('[data-test="dropzone"]'));
		uploadButton = fixture.debugElement.query(By.css('[data-test="upload"]'));
	});

	it('should show a dropzone', () => {
		expect(dropzone).toBeTruthy();
	});

	it('should show a upload button', () => {
		expect(uploadButton).toBeTruthy();
	});

	it('should disable the upload button if less than one file is selected', () => {
		do {
			expect(uploadButton.attributes['disabled']).toBeDefined();

			component.configurationFilesToUpload.push(new MockFile());
			fixture.detectChanges();
		} while (component.configurationFilesToUpload.length < 1);

		expect(uploadButton.attributes['disabled']).toBeUndefined();
	});
});
