OV ListView and ListViewFilter widgets
======================================

![screenshot](https://scm.scytl.net/stash/projects/PROJ/repos/20120073-ov-backoffice-frontend/browse/doc/listview.png?raw)

ListView
========

The *ListView* component renders a list of items with sortable columns
and standard pagination controls. It uses the *datatable*
implementation and expects server-side pagination.

It also works together with the "navigation" service to keep track of
search/display criteria. When loading a view, relevant parameters are
parsed and applied from the queryString (the 'search' part of
$location). When parameters change, "navigation" service is notified,
which updates the queryString and stores it, so you can eventually
come back to the view with the exact same search/display settings.

To render a list, just use a *ov-list-view* directive and give it a
_ng-model_:

```html
<ov-list-view ng-model="listView"></ov-list-view>
```

next, define the model in your controller, specifying the data
resource and any desired columns and headings:

```javascript
$scope.listView = {
    resource: ElectionEvent.get,
    columns: [{
        name: 'title',
        header: 'Title',
        template: '<a ui-sref="election-event-dashboard({ electionEventId: item.resourceId })">{{item.title}}</a>'
    }, {
        name: 'alias',
        header: 'Alias'
    }, {
        name: 'status',
        header: 'Status'
    }, {
        name: 'description',
        header: 'Details'
    }]
};

```

That's it!

Other fancy stuff you can do for now:

* Custom rendering

    Include a *template* property with a template string for any
    column needing custom rendering or formatting.


ListViewFilter
==============

The *ListViewFilter* is a companion component for *ListView* that
allows for search criteria to be entered, plus a collapsable filter
widget where you can include arbitrary filters.

To use a *ListViewFilter* use a *ov-list-view-filter* directive and
give it the same _ng-model_ from the corresponding *ListView*, and a
"filter" attribute containing a comma-separated list of the names of
all filter columns you plan to use.

Next include the corresponding filter widgets you need inside the
directive, and give each of them a ng-model attached to the shared
*listView.filters* model, named accordingly.


```html
<ov-list-view-filter ng-model="listView" filters="status">

	<div flex="33">
		<md-select ng-model="listView.filters.status" placeholder="Status" w="100">
			<md-option value="new">New</md-option>
			<md-option value="locked">Locked</md-option>
		</md-select>
	</div>

</ov-list-view-filter>
```

Persistence of search/display criteria
======================================

You also need the "navigation" service. This is used to track changes
in criteria for searching and sorting, as well as pagination. See
"navigation" service for more info.


Customizing
===========

Both components use "Online Voting" themes and styles, but you can
fully customize them editing the _listview.html_ and
_listviewfilter.html_ templates.
