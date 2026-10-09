import { Directive, inject, input, TemplateRef } from '@angular/core';

@Directive({
    selector: '[vpElectionCandidateGroup]',
})
export class ElectionCandidateGroupDirective<T> {
    readonly items = input.required<T[]>();
    readonly templateRef = inject(
        TemplateRef<{
            item: T;
            index: number;
        }>,
    );
}
