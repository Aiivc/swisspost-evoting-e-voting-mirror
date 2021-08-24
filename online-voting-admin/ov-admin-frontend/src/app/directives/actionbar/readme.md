OV Actionbar and ActionbarTop widgets
=====================================

![screenshot](https://scm.scytl.net/stash/projects/PROJ/repos/20120073-ov-backoffice-frontend/browse/doc/actionbar-sticky.png?raw)

Actionbar
=========

An action bar to be placed anywhere on the page.

ActionbarTop
============

An action bar that sticks beneath a toolbar.


Actionbar and ActionbarTop together
===================================

When used together, you get an action bar that stays where you placed
it on the page, unless it is scrolled out of view, in which case it
moves to the sticky bar.


How to use
==========

Place ActionbarTop on the top.

```html
<ov-actionbar-top></ov-actionbar-top>
```

Place Actionbar anywhere on the page, and fill it with desired actions.

```html
<ov-actionbar ng-if="!listView.noResults">
	<div class="layout-row layout-align-start-center layout-grid">
		<div>
			<md-button ng-click="delete($event)" class="md-block md-flat">
				<md-icon md-svg-src="assets/icons/custom/ci_delete.svg" alt="{{'Delete'|translate}}"></md-icon> Delete
			</md-button>
		</div>
		<div>
			<md-button class="md-block md-flat">
				<md-icon md-svg-src="assets/icons/custom/ci_archive.svg" alt="{{'Archive'|translate}}"></md-icon> Archive
			</md-button>
		</div>
	</div>
</ov-actionbar>
```

Done.

Notes:

It is assumed you have a scrollable container in the page which is
identified with *id="scrollable"*.
