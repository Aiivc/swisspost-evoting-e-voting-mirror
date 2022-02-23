/*
 * (c) Original Developers indicated in attribution.txt, 2022. All Rights Reserved.
 */
angular.module('datatable.client.filter', [])

	.factory('filter', function () {
		'use strict';

		var getPropByString = function (obj, propString) {
			if (!propString) {
				return obj;
			}

			var prop, props = propString.split('.');

			for (var i = 0, iLen = props.length - 1; i < iLen; i++) {
				prop = props[i];

				var candidate = obj[prop];
				if (candidate !== undefined) {
					obj = candidate;
				} else {
					break;
				}
			}
			return obj[props[i]];
		};

		var compareRow = function (row, filters) {
			var hasRowSearch = true;
			for (var j = 0; j < filters.length; j++) {

				var hasSearch = false;
				for (var k in filters[j]) {
					if (typeof filters[j][k] === 'undefined') { // filter not set
						hasSearch = true;
						break;
					}
					var regex = new RegExp(filters[j][k], 'i');
					if (regex.test(getPropByString(row, k))) {
						hasSearch = true;
						break;
					}
				}
				hasRowSearch = hasRowSearch && hasSearch;
			}
			return hasRowSearch;
		};

		var filterColumn = function (data, filters) {
			var filteredEntities = [];
			for (var i = 0; i < data.length; i++) {
				var row = data[i];
				if (compareRow(row, filters)) {
					filteredEntities.push(row);
				}
			}
			return filteredEntities;
		};

		return filterColumn;
	});

angular.module('datatable.client', ['datatable.client.orderby', 'datatable.client.filter'])

	.factory('datatableclient', function (orderBy, filter) {
		'use strict';
		var size;
		var clientResource = function (resource) {

			return function (filters, callback) {

				if (typeof filters.size !== 'undefined') { //only available on first call
					size = filters.size;
				}
				var innerFunc = function (filters, callback) {

					var filteredEntities = resource.entities;

					if (filters.columns) {
						filteredEntities = filter(filteredEntities, filters.columns);
					}

					if (filters.orderFieldName) {
						filteredEntities = orderBy(filteredEntities,
							filters.orderFieldName,
							filters.orderDirection);
					}

					var offset = filters.offset,
						totalElements = filteredEntities.length,
						pageCount = Math.ceil(totalElements / size),
						currPage = offset,
						pageOffset = currPage * size;

					var entities = filteredEntities.slice(pageOffset, pageOffset + size);

					var pagination = {
						size: size,
						offset: offset,
						numberOfElements: entities.length,
						totalElements: totalElements,
						firstPage: currPage === 1,
						lastPage: currPage === pageCount,
						pageNumber: currPage,
						lastPageNumber: pageCount,

						count: totalElements, // mock server response
						limit: size // mock server response
					};
					var sort = {
						orderDirection: filters.orderDirection,
						orderFieldName: filters.orderFieldName
					};

					callback({
						errors: [],
						entities: entities,
						pagination: pagination,
						sort: sort
					});
				};

				if (resource.$promise) {
					resource.$promise.then(function () {
						return innerFunc(filters, callback);
					});
				} else {
					return innerFunc(filters, callback);
				}

			};

		};
		return clientResource;
	});

angular.module('datatable.client.orderby', ['naturalsort'])

	.factory('orderBy', function (naturalSort, $parse) {
		'use strict';
		var orderBy = function (entities, orderFieldName, orderDirection) {

			// temporary holder of position and sort-value
			var map = entities.map(function (e, i) {
				return {index: i, value: $parse(orderFieldName)(e)};
			});

			// sorting the map containing the reduced values
			map.sort(function (a, b) {
				return orderDirection === 'ASC' ?
					naturalSort(a.value, b.value) :
					naturalSort(b.value, a.value);
			});

			// container for the resulting order
			var result = map.map(function (e) {
				return entities[e.index];
			});

			return result;
		};


		return orderBy;
	});

/*jshint maxcomplexity: 10*/
module.exports = angular.module('datatable', ['range', 'datatable.client'])

	.service('DatatableCache', function () {
		'use strict';

		var _cache = {};

		this.addRoutes = function (id, routes) {
			if (!_cache[id]) {
				_cache[id] = {};
			}
			_cache[id].routes = routes;
		};

		this.save = function (id, data) {
			if (!_cache[id]) {
				_cache[id] = {};
			}
			_cache[id].data = data;
		};

		this.load = function (id) {
			return _cache[id].data;
		};

		this.loadCache = function () {
			return _cache;
		};
	})


	.factory('Datatable', function (range, DatatableCache, datatableclient) {
		'use strict';

		return function (options) {
			var config = {
				id: '',
				resource: function () {
				},
				beforeLoad: function () {
				},
				onSuccess: function () {
				},
				onError: function () {
				},
				onComplete: function () {
				},
				cache: false
			};

			angular.extend(config, options);

			if (typeof options.clientPagination !== 'undefined' && options.clientPagination) {
				config.resource = datatableclient(options.resource);
			}

			var _table = {
				data: [],
				totalElements: 0,          // total elements
				pageNumber: options.page || 1,  // current page
				lastPageNumber: 0,         // last page
				size: options.size || 15,  // size of the page
				filters: {},
				orderBy: {},
				pages: []
			};

			angular.extend(_table.filters, options.filters);
			angular.extend(_table.orderBy, options.orderBy);

			var cache = (function () {
				var save = function (data) {
					if (!config.cache) {
						return;
					}
					DatatableCache.save(config.id, data);
				};

				var load = function () {
					if (!config.cache) {
						return;
					}

					return DatatableCache.load(config.id);
				};

				var init = function () {
					DatatableCache.addRoutes(config.id, config.cacheRoutes);
				};

				init();

				return {
					save: save,
					load: load
				};
			})();

			var content = (function () {
				var reload = function () {
					// reset content
					_table.data = [];
					_table.pages = [];

					// execute the before
					config.beforeLoad();

					// add filters in the case they exist
					var filters = {
						offset: _table.pageNumber - 1,
						size: _table.size
					};

					angular.extend(filters, _table.filters);
					angular.extend(filters, _table.orderBy);

					// save the search filter
					cache.save({
						pageNumber: _table.pageNumber,
						size: _table.size,
						filters: _table.filters,
						orderBy: _table.orderBy
					});

					// execute the resource to retrieve the data from
					// the server
					config.resource(filters, function (result) {
						var pagination = result.pagination;

						//compute pagination data
						if (pagination) {
							_table.pageNumber = pagination.offset + 1;
							_table.lastPageNumber = parseInt(Math.ceil(pagination.count / filters.size));
							_table.size = pagination.limit;
							_table.totalElements = pagination.count;
						} else { //reset that data
							_table.pageNumber = 1;
							_table.lastPageNumber = 0;
							_table.size = 15;
							_table.totalElements = 0;
						}

						if (result.sort) {
							_table.orderBy = {
								orderFieldName: result.sort.orderFieldName,
								orderDirection: result.sort.orderDirection
							};
						} else if (result.sorting) {
							_table.orderBy = {
								orderFieldName: result.sorting.orderFieldName,
								orderDirection: result.sorting.orderDirection
							};
						} else {
							delete _table.orderBy['orderFieldName'];
							delete _table.orderBy['orderDirection'];
						}

						//compute the result
						_table.pages = [];
						_table.data = result.entities;
						config.onSuccess(result.entities);
						config.onComplete();
					}, function () {
						config.onError.apply(null, arguments);
						config.onComplete();
					});
				};

				var setSize = function (size) {
					_table.size = parseInt(size, 10);
					_table.pageNumber = 1;
					reload();
				};

				var getSize = function () {
					return _table.size;
				};

				var getData = function () {
					return _table.data;
				};

				var total = function () {
					return _table.totalElements;
				};

				var from = function () {
					return _table.size * (_table.pageNumber - 1) + 1;
				};

				var to = function () {
					var last = (from() - 1) + _table.size;
					return last > total() ? total() : last;
				};

				var orderBy = function (field, direction) {
					if (field === _table.orderBy.orderFieldName) {
						if (_table.orderBy.orderDirection === 'ASC') {
							direction = 'DESC';
						} else {
							direction = 'ASC';
						}
					} else {
						if (direction !== 'ASC' && direction !== 'DESC') {
							direction = 'ASC';
						} else {
							direction = 'ASC';
						}
					}

					_table.orderBy = {
						orderFieldName: field,
						orderDirection: direction
					};

					reload();
				};

				var getLastSearch = function () {
					return angular.extend({}, _table.filters, _table.orderBy, {
						offset: _table.pageNumber - 1,
						size: _table.size
					});
				};

				//first time load the data by default or from the cache
				angular.extend(_table, cache.load());
				reload();

				return {
					getLastSearch: getLastSearch,
					getSize: getSize,
					setSize: setSize,
					orderBy: orderBy,
					from: from,
					to: to,
					total: total,
					reload: reload,
					get: getData
				};
			})();

			var search = (function () {
				var go = function (filter) {
					//restart the pagination while a search
					_table.pageNumber = 1;

					//clean the filters
					_table.filters = {};

					//add new ones
					angular.extend(_table.filters, filter);

					//reload the data
					content.reload();
				};

				var reset = function () {
					go({});
				};

				var getLastFilter = function () {
					return _table.filters;
				};

				var orderByAndFilter = function (filters, orderBy) {
					//restart the pagination while a search
					_table.pageNumber = 1;

					//clean the filters
					_table.filters = {};
					_table.orderBy = {};

					//add new ones
					angular.extend(_table.filters, filters);
					angular.extend(_table.orderBy, orderBy);

					//reload the data
					content.reload();
				};

				return {
					getLastFilter: getLastFilter,
					go: go,      //does a search
					reset: reset,   //resets a search
					orderByAndFilter: orderByAndFilter // applies filters and orderby
				};
			})();

			var pagination = (function () {

				var isFirst = function () {
					return _table.pageNumber === 1;
				};

				var isLast = function () {
					return _table.pageNumber === _table.lastPageNumber || _table.lastPageNumber === 0;
				};

				var next = function () {
					if (isLast()) {
						return;
					}

					if (_table.pageNumber < _table.lastPageNumber) {
						_table.pageNumber++;
					}

					content.reload();
				};

				var prev = function () {
					if (isFirst()) {
						return;
					}

					if (_table.pageNumber > 1) {
						_table.pageNumber--;
					}

					content.reload();
				};

				var first = function () {
					if (isFirst()) {
						return;
					}
					_table.pageNumber = 1;
					content.reload();
				};

				var last = function () {
					if (isLast()) {
						return;
					}
					_table.pageNumber = _table.lastPageNumber;
					content.reload();
				};


				var set = function (index) {
					if (index === _table.pageNumber) {
						return;
					}
					_table.pageNumber = index;
					content.reload();
				};

				var getPageNumber = function () {
					return _table.pageNumber;
				};

				var getLastPageNumber = function () {
					return _table.lastPageNumber;
				};

				var getPages = function () {
					if (_table.pages.length > 0) {
						return _table.pages;
					}

					if (config.maxPages) {
						var firstPage = 1,
							lastPage = getLastPageNumber(),
							currPage = getPageNumber();

						if (lastPage <= config.maxPages) {
							_table.pages = range(firstPage, lastPage + 1);
						} else {
							var minPage = currPage -
								parseInt(config.maxPages / 2, 10);

							if (minPage < firstPage) {
								minPage = firstPage;
							}

							var maxPage = minPage + config.maxPages - 1;

							if (maxPage > lastPage) {
								minPage = minPage + lastPage - maxPage;
								maxPage = lastPage;
							}

							_table.pages = range(minPage, maxPage + 1);
						}
					} else {
						_table.pages = range(1, getLastPageNumber() + 1);
					}

					return _table.pages;
				};

				var getPagesPlusFirstLast = function () {
					if (config.maxPages) {

						var firstPage = 1,
							lastPage = getLastPageNumber(),
							currPage = getPageNumber();

						if (lastPage <= config.maxPages) {
							return range(firstPage, lastPage + 1);
						} else {

							var minPage = currPage -
								parseInt(config.maxPages / 2, 10);

							if (minPage < firstPage) {
								minPage = firstPage;
							}

							var maxPage = minPage + config.maxPages - 1;

							if (maxPage > lastPage) {
								minPage = minPage + lastPage - maxPage;
								maxPage = lastPage;
							}

							var result = [];

							if (minPage > firstPage) {
								result.push(firstPage);
								if (minPage - 1 > firstPage) {
									result.push('f');
								}
							}

							result = result.concat(range(minPage, maxPage + 1));

							if (maxPage < lastPage) {
								if (maxPage + 1 < lastPage) {
									result.push('l');
								}
								result.push(lastPage);
							}

							return result;
						}
					} else {
						return range(1, getLastPageNumber() + 1);
					}
				};

				var showPageNavigation = function () {
					return _table.lastPageNumber > 1;
				};

				var showPagination = function () {
					return _table.data.length > 0;
				};

				//what is public in the interface
				return {
					getPagesPlusFirstLast: getPagesPlusFirstLast,
					getPages: getPages,
					showPagination: showPagination,
					showPageNavigation: showPageNavigation,
					pageNumber: getPageNumber,
					lastPageNumber: getLastPageNumber,
					prev: prev,
					next: next,
					first: first,
					last: last,
					isFirst: isFirst,
					isLast: isLast,
					set: set
				};
			})();

			var sorting = (function () {
				var getFieldName = function () {
					return _table.orderBy.orderFieldName;
				};

				var getDirection = function () {
					return _table.orderBy.orderDirection;
				};

				return {
					getFieldName: getFieldName,
					getDirection: getDirection
				};
			})();

			return {
				page: pagination,
				data: content,
				search: search,
				cache: cache,
				sort: sorting
			};
		};
	})
	.run(function ($rootScope, $location, DatatableCache) {
		'use strict';
		$rootScope.$on('$routeChangeStart', function () {
			var location = $location.$$path;
			var cached = DatatableCache.loadCache();

			for (var element in cached) {
				var routes = cached[element].routes;
				var found = false;
				for (var i = 0, len = routes.length; i < len; i++) {
					if (routes[i] instanceof RegExp) {
						if (routes[i].test(location)) {
							found = true;
							break;
						}
					} else {
						if (routes[i] === location) {
							found = true;
							break;
						}
					}
				}

				if (!found) {
					delete cached[element];
				}
			}
		});
	});

angular.module('dictionary', [])

	.factory('dictionary', function () {
		'use strict';
		var dictionary = function () {
			var map = {},
				own = Object.prototype.hasOwnProperty.bind(map);

			var each = function (callback) {
				for (var key in map) {
					if (own(key)) {
						callback(map[key], key);
					}
				}
			};

			var set = function (key, value) {
				map[key] = value;
			};

			var get = function (key) {
				if (own(key)) {
					return map[key];
				}
			};

			return {
				each: each,
				set: set,
				get: get
			};
		};

		return dictionary;
	});

angular.module('naturalsort', [])

	.factory('naturalSort', function () {
		'use strict';

		var natSortToken = function (a, b) {
			var num1 = parseInt(a, 10);
			if (!isNaN(num1)) {
				var num2 = parseInt(b, 10);
				if (!isNaN(num2) && num1 - num2) {
					return num1 - num2;
				}
			}
			return a < b ? -1 : 1;
		};

		var natSort = function (str1, str2) {

			var cmpRegex = /(\.\d+)|(\d+)|(\D+)/g,
				tokens1 = String(str1).toLowerCase().match(cmpRegex),
				tokens2 = String(str2).toLowerCase().match(cmpRegex),
				count = Math.min(tokens1.length, tokens2.length);

			for (var i = 0; i < count; i++) {
				var a = tokens1[i], b = tokens2[i];
				if (a !== b) {
					return natSortToken(a, b);
				}
			}

			if (tokens1.length === tokens2.length) {
				return tokens1.length - tokens2.length;
			}

			return str1 < str2 ? -1 : 1;
		};

		var naturalSort = function (str1, str2) {
			if (str1 === str2) {
				return 0;
			}
			if (!str1) {
				return -1;
			}
			if (!str2) {
				return 1;
			}
			return natSort(str1, str2);
		};

		return naturalSort;
	});

angular.module('range', [])

	.factory('range', function () {
		'use strict';
		var range = function (start, end) {
			var r = [];

			for (var i = start; i < end; i++) {
				r.push(i);
			}

			return r;
		};

		return range;
	});
