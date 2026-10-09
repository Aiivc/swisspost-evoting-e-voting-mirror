/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */
import { Directive, forwardRef, HostListener, inject, Injector } from '@angular/core';
import { FormControl, NG_VALIDATORS, NG_VALUE_ACCESSOR, NgControl } from '@angular/forms';
import { NgxMaskDirective, NgxMaskService } from 'ngx-mask';

@Directive({
    selector: 'input[mask], textarea[mask]',
    providers: [
        {
            provide: NG_VALUE_ACCESSOR,
            useExisting: forwardRef(() => VpMaskDirective),
            multi: true,
        },
        {
            provide: NG_VALIDATORS,
            useExisting: forwardRef(() => VpMaskDirective),
            multi: true,
        },
        NgxMaskService,
    ],
})
export class VpMaskDirective extends NgxMaskDirective {
    private readonly injector = inject(Injector);

    @HostListener('keydown.backspace', ['$event'])
    onBackspace(event: Event): void {
        const { control } =
            this.injector.get(NgControl, null, { self: true, optional: true }) ?? {};
        if (!control) return;

        const textarea = event.target as HTMLTextAreaElement;
        const { selectionStart, selectionEnd, value } = textarea;

        // Detects if the character about to be erased is a masked space between the groups
        if (
            selectionStart === null ||
            selectionEnd === null ||
            selectionEnd !== selectionStart + 1 ||
            value[selectionStart] !== ' '
        ) {
            return;
        }

        event.preventDefault();

        // The character to delete is the one just before the space
        const maskedDeleteIndex = selectionStart - 1;
        if (maskedDeleteIndex < 0) {
            return;
        }

        // Count spaces before the target character, each one shifts the position relative to the model
        const spacesBeforeDeleteIndex = value
            .slice(0, maskedDeleteIndex)
            .split('')
            .filter(c => c === ' ').length;
        // Actual index in the unmasked FormControl value
        const unmaskedDeleteIndex = maskedDeleteIndex - spacesBeforeDeleteIndex;

        const unmaskedValue: string = (control as FormControl).value ?? '';
        if (unmaskedDeleteIndex >= 0 && unmaskedDeleteIndex < unmaskedValue.length) {
            const newValue =
                unmaskedValue.slice(0, unmaskedDeleteIndex) +
                unmaskedValue.slice(unmaskedDeleteIndex + 1);
            // Updating the FormControl triggers ngx-mask's writeValue, which reformats the display
            (control as FormControl).setValue(newValue);
            // Restore cursor after ngx-mask re-renders
            setTimeout(() => textarea.setSelectionRange(maskedDeleteIndex, maskedDeleteIndex));
        }
    }
}
