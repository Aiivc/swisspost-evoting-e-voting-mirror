OV Toolbar
==========

Toolbar
========

The *Toolbar* component sits on top of the page. It has a title and
two standard buttons:
1. menu, used to open a slide-in menu
2. back button, used to navigate back

It also allows for arbitrary buttons or widgets to be included. They
will appear aligned to the right.

To add a toolbar, use the *ov-toolbar* directive and include any
desired widgets in it:

```html
<ov-toolbar title="Election Events">
    <!-- optional actions here -->
	<md-button class="md-raised md-block" ui-sref="election-event-edit({id:'new'})">
		<md-icon md-svg-src="assets/icons/ci_more.svg" alt="{{'Create'|translate}}"></md-icon> Create Election Event
	</md-button>
</ov-toolbar>
```

Options
=======

"Menu" and "Back" buttons are handled by the toolbar. "Back" button
activates the previous "state" while restoring the corresponding
parameters that the view previously had.

You may define a custom handler with the "back" attribute, like so:

```html
<ov-toolbar title="Election Events" back="myBackButtonHandler">
</ov-toolbar>
```

but note that this will bypass the default "back" handling of the
"navigation" service.
