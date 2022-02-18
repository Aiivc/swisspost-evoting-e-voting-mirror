/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
module.exports = function () {
	'use strict';

	var _ = require('lodash');

	return {
		restrict: 'E',
		templateUrl: 'app/directives/actionbar/actionbar.html',
		transclude: true,
		scope: true,
		link: function () {
			var isSticky = false;
			var scrollable = document.getElementById('scrollable');
			var embedded = document.getElementById('actionbarEmbedded');
			var sticky = document.getElementById('actionbarTop');
			var children = document.getElementById('actionbarChildren');

			var checkView = function () {
				if (
					embedded.getBoundingClientRect().top >
					sticky.getBoundingClientRect().bottom
				) {
					// move from sticky to embed:
					if (isSticky) {
						isSticky = false;
						embedded.appendChild(children);
					}
				} else {
					// move from embed to sticky
					if (!isSticky) {
						isSticky = true;
						sticky.appendChild(children);
					}
				}
			};

			// install scroll handler if needed

			if (sticky) {
				// throttled to avoid weird effects when scrolling by
				// dragging the scrollbar
				scrollable.onscroll = _.throttle(checkView, 500);
			}
		},
	};
};
