/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */

import { ComponentFixture, TestBed } from '@angular/core/testing';
import {
    MockBoardMember,
    provideTestTranslate,
    RandomArray,
    RandomItem,
} from '@sdm/shared-util-testing';
import { BoardMembersComponent } from './board-members.component';
import { By } from '@angular/platform-browser';
import { ChangeDetectionStrategy, Component, DebugElement } from '@angular/core';
import { BoardMember } from '@sdm/shared-util-types';

@Component({
    standalone: true,
    // the default strategy is `OnPush` since Angular 22, but this host mutates its own state
    changeDetection: ChangeDetectionStrategy.Eager,
    template: `
        <sdm-board-members
            [boardMembers]="boardMembers"
            [activeMember]="activeMember"
            [passwords]="passwords"
        >
            <div id="mockContent"></div>
        </sdm-board-members>
    `,
    imports: [BoardMembersComponent],
})
class TestingHostComponent {
    boardMembers!: BoardMember[];
    activeMember?: BoardMember;
    passwords = new Map();
}

describe('BoardMembersComponent', () => {
    let fixture: ComponentFixture<TestingHostComponent>;
    let host: TestingHostComponent;

    let membersWithPassword: BoardMember[];
    let membersWithoutPassword: BoardMember[];

    beforeEach(async () => {
        await TestBed.configureTestingModule({
            imports: [BoardMembersComponent, TestingHostComponent],
            providers: [provideTestTranslate()],
        }).compileComponents();

        fixture = TestBed.createComponent(TestingHostComponent);
        host = fixture.componentInstance;

        membersWithPassword = RandomArray(MockBoardMember);
        membersWithoutPassword = RandomArray(MockBoardMember);

        host.boardMembers = [...membersWithPassword, ...membersWithoutPassword];
        host.activeMember = RandomItem(host.boardMembers);
        membersWithPassword.forEach(member => {
            host.passwords.set(member.id, 'Mock Password');
        });

        fixture.detectChanges();
    });

    function getDisplayedMembers(): DebugElement[] {
        return fixture.debugElement.queryAll(By.css('[data-test="boardMembers"] > div'));
    }

    function getProvidedContent(): DebugElement {
        return fixture.debugElement.query(By.css('[data-test="content"] #mockContent'));
    }

    it('should show all board members', () => {
        expect(getDisplayedMembers().length).toBe(host.boardMembers.length);
    });

    it('should show the name of every board member', () => {
        getDisplayedMembers().forEach((member, i) => {
            expect(member.nativeElement.textContent).toContain(host.boardMembers.at(i)?.name);
        });
    });

    it('should highlight the active board member', () => {
        const highlightedMembers = fixture.debugElement.queryAll(
            By.css('[data-test="boardMembers"] > div.border-black'),
        );

        expect(highlightedMembers.length).toBe(1);
        expect(highlightedMembers[0].nativeElement.textContent).toContain(host.activeMember?.name);
    });

    it('should count the members that already have a password', () => {
        const boardMembersColumn = fixture.debugElement.query(By.css('[data-test="boardMembers"]'))
            .parent as DebugElement;

        expect(boardMembersColumn.nativeElement.textContent).toContain(
            `${membersWithPassword.length}/${host.boardMembers.length}`,
        );
    });

    it('should properly show the provided content', () => {
        expect(getProvidedContent()).toBeTruthy();
    });

    it('should show the completion message once all members have a password', () => {
        host.boardMembers.forEach(member => {
            host.passwords.set(member.id, 'Mock password');
        });
        fixture.detectChanges();

        const content = fixture.debugElement.query(By.css('[data-test="content"]'));

        expect(content.nativeElement.textContent).toContain(
            'passwords.boardMembers.allPasswordsSet',
        );
    });
});
