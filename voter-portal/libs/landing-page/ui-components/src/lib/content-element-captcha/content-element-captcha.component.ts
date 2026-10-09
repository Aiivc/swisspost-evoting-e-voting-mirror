/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */
import { Component, inject, input, viewChild, ChangeDetectionStrategy } from '@angular/core';
import { DownloadService } from '@vp/landing-page-data-access';
import { CaptchaContentElement } from '@vp/landing-page-utils-types';
import { IconComponent } from '@vp/shared-ui-components';
import { TranslateTextPipe } from 'e-voting-libraries-ui-kit';
import { NgHcaptchaComponent, NgHcaptchaModule } from 'ng-hcaptcha';

@Component({
    selector: 'vp-content-element-captcha',
    imports: [NgHcaptchaModule, TranslateTextPipe, IconComponent],
    changeDetection: ChangeDetectionStrategy.Eager,
    templateUrl: './content-element-captcha.component.html',
})
export class ContentElementCaptchaComponent {
    readonly element = input.required<CaptchaContentElement>();
    readonly hcaptchaComponent = viewChild.required(NgHcaptchaComponent);

    private readonly downloadService: DownloadService = inject(DownloadService);
    captchaToken: string | undefined = undefined;

    onVerify(token: string) {
        this.captchaToken = token;
    }

    onExpired(response: any) {
        console.warn('Captcha expired:', response);
        this.captchaToken = undefined;
    }

    onError(error: any) {
        console.error('Captcha error:', error);
        this.captchaToken = undefined;
    }

    download() {
        this.downloadService.download(this.captchaToken!);
        this.hcaptchaComponent().reset();
        this.captchaToken = undefined;
    }
}
