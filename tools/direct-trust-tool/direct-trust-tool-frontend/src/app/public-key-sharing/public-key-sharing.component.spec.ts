/*
 * (c) Copyright 2024 Swiss Post Ltd.
 */
import {ComponentFixture, TestBed} from '@angular/core/testing';

import {PublicKeySharingComponent} from './public-key-sharing.component';

describe('PublicKeyImportComponent', () => {
  let component: PublicKeySharingComponent;
  let fixture: ComponentFixture<PublicKeySharingComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [PublicKeySharingComponent]
    })
      .compileComponents();

    fixture = TestBed.createComponent(PublicKeySharingComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
