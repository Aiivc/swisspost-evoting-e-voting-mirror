/*
 * (c) Copyright 2023 Swiss Post Ltd.
 */
import { Directive, ElementRef, HostListener, Input, OnDestroy, OnInit } from '@angular/core';
import { MaskPipe } from 'ngx-mask';
import { Subject, Subscription, withLatestFrom } from 'rxjs';
import { take } from 'rxjs/operators';

@Directive({
  selector: '.form-control[mask]',
  providers: [ MaskPipe ],
})
export class MaskDirective implements OnInit, OnDestroy {
  @Input() mask: string = '';
  private cursorIndexChanges$ = new Subject<number>();
  private deleteKeyPress$ = new Subject<void>();
  private subscription: Subscription;

  constructor(
    private readonly el: ElementRef<HTMLInputElement | HTMLTextAreaElement>,
    private readonly maskPipe: MaskPipe,
  ) {
    // fix incorrect ngx-mask behavior: when "delete" key is pressed, the cursor index should not change
    this.subscription = this.deleteKeyPress$.pipe(
      withLatestFrom(this.cursorIndexChanges$),
    ).subscribe(([ _, cursorPosition ]) => setTimeout(() => {
      this.moveCursorToIndex(cursorPosition);
    }));
  }

  private get placeholder(): string {
    return this.el.nativeElement.getAttribute('placeholder') ?? '';
  }

  private set placeholder(value: string) {
    this.el.nativeElement.setAttribute('placeholder', value);
  }

  public ngOnInit(): void {
    // generates a placeholder from the mask if none is provided
    if (!this.placeholder) {
      this.placeholder = this.mask.replace(/[\w\d]/g, '_');
    }
  }

  public ngOnDestroy(): void {
    this.subscription.unsubscribe();
  }

  @HostListener('selectionchange') onSelectionChange() {
    if (document.activeElement === this.el.nativeElement) {
      this.cursorIndexChanges$.next(this.el.nativeElement.selectionStart ?? 0);
    }
  }

  @HostListener('keydown.delete') onDeleteKeyDown() {
    this.deleteKeyPress$.next();
  }

  @HostListener('ngModelChange', [ '$event' ]) onNgModelChange(value: string) {
    this.cursorIndexChanges$
      .pipe(take(1))
      .subscribe(cursorPosition => {
        // show the real placeholder if there is no user input
        if (!value.length) {
          this.el.nativeElement.value = '';
          return;
        }

        // show the placeholder filled with the user input as the value of the form control
        const maskedValue = this.maskPipe.transform(value, this.mask);
        this.el.nativeElement.value = maskedValue + this.placeholder.substring(maskedValue.length);

        // reset the cursor position as it is sent to the end when the value is updated
        this.moveCursorToIndex(cursorPosition);
      });
  }

  private moveCursorToIndex(index: number): void {
    this.el.nativeElement.setSelectionRange(index, index);
    this.el.nativeElement.focus();
  }
}
