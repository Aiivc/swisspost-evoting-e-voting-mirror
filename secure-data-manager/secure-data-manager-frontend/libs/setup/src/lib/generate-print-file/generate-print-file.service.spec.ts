/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */
import { TestBed } from '@angular/core/testing';
import { provideHttpClientTesting, HttpTestingController } from '@angular/common/http/testing';
import { provideHttpClient } from '@angular/common/http';
import { GeneratePrintFileService } from './generate-print-file.service';
import { catchError } from 'rxjs';

describe('PrintFileGenerateService', () => {
    let service: GeneratePrintFileService;
    let httpMock: HttpTestingController;

    beforeEach(() => {
        TestBed.configureTestingModule({
            providers: [provideHttpClient(), provideHttpClientTesting(), GeneratePrintFileService],
        });
        service = TestBed.inject(GeneratePrintFileService);
        httpMock = TestBed.inject(HttpTestingController);
    });

    afterEach(() => {
        httpMock.verify();
    });

    it('should be created', () => {
        expect(service).toBeTruthy();
    });

    it('should send a POST request to generate-print-file', () => {
        service.generatePrintFile().subscribe();

        const req = httpMock.expectOne(service['url']);
        expect(req.request.method).toBe('POST');
        req.flush({});
    });

    it('should handle error for generate-print-file request', () => {
        service
            .generatePrintFile()
            .pipe(
                catchError(error => {
                    expect(error).toBeTruthy();
                    fail('Expected an error, but received a response');
                    throw error;
                }),
            )
            .subscribe();

        const req = httpMock.expectOne(service['url']);
        req.error(
            new ProgressEvent('error', {
                lengthComputable: false,
                loaded: 0,
                total: 0,
            }),
        );
    });
});
