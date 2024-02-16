/*
 * (c) Copyright 2024 Swiss Post Ltd.
 */

import {Component, DebugElement, ViewChild} from '@angular/core';
import {ComponentFixture, TestBed} from '@angular/core/testing';
import {FormsModule, NgModel} from '@angular/forms';
import {By} from '@angular/platform-browser';
import {TranslateModule} from '@ngx-translate/core';
import {ToastService} from '@sdm/shared-ui-services';
import {MockFile, RandomArray, RandomInt, RandomItem,} from '@sdm/shared-util-testing';
import {MockModule, MockProvider} from 'ng-mocks';
import {DropzoneComponent} from './dropzone.component';

@Component({
  template: ` <sdm-dropzone
    #ngModel="ngModel"
    [ngModel]="files"
    (ngModelChange)="onChange($event)"
  ></sdm-dropzone>`,
})
class HostComponent {
  @ViewChild('ngModel') ngModel!: NgModel;
  files?: File[];
  onChange = jest.fn();
}

describe('DropzoneComponent', () => {
  let host: HostComponent;
  let fixture: ComponentFixture<HostComponent>;

  let component: DropzoneComponent;
  let toastService: ToastService;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [
        HostComponent,
        DropzoneComponent,
        FormsModule,
        MockModule(TranslateModule),
      ],
      providers: [
        MockProvider(ToastService, {
          error: jest.fn(),
        }),
      ],
    }).compileComponents();

    fixture = TestBed.createComponent(HostComponent);
    host = fixture.componentInstance;
    component = fixture.debugElement.query(
      By.css('sdm-dropzone'),
    ).componentInstance;

    fixture.detectChanges();

    toastService = TestBed.inject(ToastService);
  });

  function getFileListTooLarge() {
    component.maxCount = RandomInt(9, 1);
    return RandomArray(MockFile, component.maxCount + 1);
  }

  describe('file selection', () => {
    let fileInput: DebugElement;

    beforeEach(() => {
      fileInput = fixture.debugElement.query(By.css('[data-test=fileInput]'));
    });

    function simulateSelection(selectedFiles?: File[]) {
      fileInput.triggerEventHandler('change', {
        target: {
          files: selectedFiles,
        },
      });

      fixture.detectChanges();
    }

    it('should add the selected files to the list', () => {
      const filesBeforeSelection = RandomArray(MockFile);
      const selectedFiles = RandomArray(MockFile);

      component.files = filesBeforeSelection;
      simulateSelection(selectedFiles);

      expect(component.files).toEqual([
        ...filesBeforeSelection,
        ...selectedFiles,
      ]);
    });

    it('should show an error if the number of selected files exceeds the limit', () => {
      simulateSelection(getFileListTooLarge());
      expect(toastService.error).toHaveBeenCalledTimes(1);
    });

    it('should show an error if the total number of files exceeds the limit', () => {
      const singleFile = [new MockFile()];

      component.maxCount = 1;
      component.files = singleFile;

      simulateSelection(singleFile);

      expect(toastService.error).toHaveBeenCalledTimes(1);
    });

    it('should show an error if a file has an incorrect extension', () => {
      const acceptedExtension = '.pdf';
      const correctFile = new MockFile(acceptedExtension);
      const incorrectFile = new MockFile('.png');

      component.acceptedExtensions = [acceptedExtension];

      simulateSelection([correctFile, incorrectFile]);

      expect(toastService.error).toHaveBeenCalledTimes(1);
    });

    it('should call any onChange with the selected files', () => {
      component.files = RandomArray(MockFile);
      simulateSelection(RandomArray(MockFile));
      expect(host.onChange).toHaveBeenNthCalledWith(1, component.files);
    });

    it('should mark the control as touched on blur', () => {
      expect(host.ngModel.touched).toBeFalsy();
      fileInput.triggerEventHandler('blur');
      fixture.detectChanges();
      expect(host.ngModel.touched).toBeTruthy();
    });
  });

  describe('file drop', () => {
    let dropzone: DebugElement;

    beforeEach(() => {
      dropzone = fixture.debugElement.query(By.css('[data-test=dropzone]'));
    });

    function simulateDrag(type: string) {
      const event = {
        stopPropagation: jest.fn(),
        preventDefault: jest.fn(),
      };

      dropzone.triggerEventHandler(type, event);
      fixture.detectChanges();

      return event;
    }

    function simulateDrop(droppedFile: File[]) {
      dropzone.triggerEventHandler('drop', {
        preventDefault: jest.fn(),
        stopPropagation: jest.fn(),
        dataTransfer: {
          files: droppedFile,
        },
      });

      fixture.detectChanges();
    }

    it('should prevent the default drag over event and stop its propagation', () => {
      const dragoverEvent = simulateDrag('dragover');

      expect(dragoverEvent.preventDefault).toHaveBeenCalledTimes(1);
      expect(dragoverEvent.stopPropagation).toHaveBeenCalledTimes(1);
    });

    it('should add a specific class to the dropzone when a file is dragged over it', () => {
      expect(dropzone.classes['file-over']).toBeFalsy();

      simulateDrag('dragover');
      expect(dropzone.classes['file-over']).toBeTruthy();

      simulateDrag('dragleave');
      expect(dropzone.classes['file-over']).toBeFalsy();
    });

    it('should add the dropped files to the list', () => {
      const alreadySelectedFiles = RandomArray(MockFile);
      const droppedFiles = RandomArray(MockFile);

      component.files = alreadySelectedFiles;
      simulateDrop(droppedFiles);

      expect(component.files).toEqual([
        ...alreadySelectedFiles,
        ...droppedFiles,
      ]);
    });

    it('should show an error if the number of dropped files exceeds the limit', () => {
      simulateDrop(getFileListTooLarge());
      expect(toastService.error).toHaveBeenCalledTimes(1);
    });

    it('should call any onChange with the selected files', () => {
      component.files = RandomArray(MockFile);
      simulateDrop(RandomArray(MockFile));
      expect(host.onChange).toHaveBeenNthCalledWith(1, component.files);
    });

    it('should mark the control as touched on drop', () => {
      expect(host.ngModel.touched).toBeFalsy();
      simulateDrop(RandomArray(MockFile));
      expect(host.ngModel.touched).toBeTruthy();
    });
  });

  describe('file list', () => {
    let files: DebugElement[];

    beforeEach(() => {
      component.files = RandomArray(MockFile);
      fixture.detectChanges();
      files = fixture.debugElement.queryAll(By.css('[data-test=file]'));
    });

    it('should show all the files', () => {
      expect(files.length).toEqual(component.files.length);
    });

    it('should remove the correct file when clicking delete', () => {
      const fileToDelete = RandomItem(files);
      fileToDelete.query(By.css('[data-test=delete]')).nativeElement.click();
      fixture.detectChanges();
      expect(component.files).not.toContain(fileToDelete);
    });
  });

  describe('value writing', () => {
    async function setValue(files: any) {
      host.files = files;
      fixture.detectChanges();
      await fixture.whenStable();
    }

    it('should update the files', async () => {
      component.files = RandomArray(MockFile);
      await setValue(RandomArray(MockFile));
      expect(component.files).toEqual(host.files);
    });

    it('should not update the files if the value is not an array of files', async () => {
      const selectedFiles = RandomArray(MockFile);
      component.files = selectedFiles;

      const notFileArray = [
        'not an array',
        10,
        true,
        null,
        () => RandomArray(MockFile),
        [new MockFile(), 'not a file'],
      ];

      await Promise.all(
        notFileArray.map((value) =>
          setValue(value).then(() => {
            expect(component.files).toEqual(selectedFiles);
          }),
        ),
      );
    });
  });
});
