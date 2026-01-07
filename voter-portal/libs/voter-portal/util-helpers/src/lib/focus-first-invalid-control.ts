/*
 * (c) Copyright 2025 Swiss Post Ltd.
 */
export function focusFirstInvalidControl() {
	setTimeout(() => {
		const firstInvalid = document.querySelector<HTMLInputElement>(
			':where(input, textarea).is-invalid',
		);

		if (!firstInvalid) return;

		if (firstInvalid.hasAttribute('mask')) {
			firstInvalid.click();
		} else {
			firstInvalid?.focus();
		}
	});
}