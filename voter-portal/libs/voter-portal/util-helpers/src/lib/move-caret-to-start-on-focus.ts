/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */
export function moveCaretToStartOnFocus(event: FocusEvent, currentValue: string | null): void {
    const target = event.target;
    if (!(target instanceof HTMLTextAreaElement) && !(target instanceof HTMLInputElement)) {
        return;
    }

    if ((currentValue ?? '') !== '') return;

    setTimeout(() => target.setSelectionRange(0, 0));
}
