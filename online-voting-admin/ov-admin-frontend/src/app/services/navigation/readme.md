Navigation
==========

The "navigation" service keeps track of visited views (states) and
arbitrary associated 'search' parameters for them. 'search' parameters
are reflected on the 'search' part of the URL, and thus may be used to
restore a view's state.

Usage
=====

Basic usage just implies calling *navigation.saveStateData(data)* (see
below, API) in your controller to save any part of your state
parameters whenever they change.

Also, the service is supposed to be hooked on the $rootScope
'$stateChangeSucess' event so it can keep track of state changes. This
is already done in OV Back Office, See 'app.js' for details.

Finally, to actually make use of the state data (or search
queryString) you'll have to get it from '$stateParams' in your
controller and consume it. ListView and ListViewFilter components
already do this transparently for lists and searches. 


Other (important) requirements.
===============================

At present AngularJS "ui-router" ignores any query parameters unless
they were explicitly named on the "url" config property for the state,
so *you will have to enumerate any query parameter in the url for your
views*. See 'routes.js' for details.

API
===

* navigation.saveStateData (Object)
-----------------------------------

Use this to save any data associated to your current view, at any
point. State data is merged, not replaced, meaning you don't have to
update your whole state at once, just any little bits that change.

Also, if you pass *null* or *undefined* as value for a given property,
the previous value will be retained (eg., saveStateData({}) does
nothing if the state is already known. If not, it just initializes the
new state). There is no provision for removing a parameter.

Data saved will be immediately reflected on the 'search' portion of
the URL. 


* navigation.goTo (stateName, stateData, drop)
----------------------------------------------

Navigates to the specified state with the specified data as search
parameters.

If drop is truthy, the current state will be dropped from navigation
history.


* navigation.goBack ()
----------------------

Discards any info for the current state (or view), and makes any
previous state the current, restoring the most recent search
parameters.

If there is no previous state, state will not change. Your current
state data, however, will be discarded. (TO-DO: decide what to do in
this case: no back button at all? return to a predefined initial
state?)

This method is invoked by *OV Toolbar* so there is little need to
invoke it explicitly.


* navigation.filterSearchParams (url, stateData)
------------------------------------------------

Returns a copy of stateData with all parameters defined in the url as
':parameter' removed. This avoids these parameters to pollute the
search portion of the url.

