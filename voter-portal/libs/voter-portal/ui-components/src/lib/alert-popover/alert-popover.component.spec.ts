/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */
import { Component, viewChild } from '@angular/core';
import { ComponentFixture, TestBed, fakeAsync, tick } from '@angular/core/testing';
import { IconComponent } from '@vp/shared-ui-components';
import { MockComponent } from 'ng-mocks';
import { AlertPopoverComponent } from './alert-popover.component';

@Component({
    template: `<vp-alert-popover message="Mock message" />`,
    imports: [AlertPopoverComponent],
})
class HostComponent {
    readonly popover = viewChild.required(AlertPopoverComponent);
}

describe('AlertPopoverComponent', () => {
    let fixture: ComponentFixture<HostComponent>;
    let host: HostComponent;

    beforeEach(() => {
        TestBed.configureTestingModule({
            imports: [HostComponent, MockComponent(IconComponent)],
        });

        fixture = TestBed.createComponent(HostComponent);
        host = fixture.componentInstance;

        fixture.detectChanges();
    });

    afterEach(() => host.popover().close());

    it('should create', () => {
        expect(host.popover()).toBeTruthy();
    });

    it('should attach the projected content on showAt', () => {
        host.popover().showAt({ x: 10, y: 10 });

        expect(document.querySelector('.alert-popover')).not.toBeNull();
    });

    it('should remove the content on close', () => {
        host.popover().showAt({ x: 10, y: 10 });
        host.popover().close();

        expect(document.querySelector('.alert-popover')).toBeNull();
    });

    it('should auto-dismiss after the timeout', fakeAsync(() => {
        host.popover().showAt({ x: 10, y: 10 });
        tick(10_000);

        expect(document.querySelector('.alert-popover')).toBeNull();
    }));
});
