/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */

module.exports = function () {
	return {
		createNew: function () {
			const stack = [];

			return {
				add: function (key, value) {
					stack.push({
						key: key,
						value: value,
					});
				},
				get: function (key) {
					for (const s of stack) {
						if (key === s.key) {
							return s;
						}
					}

					return null;
				},
				keys: function () {
					const keys = [];

					for (const s of stack) {
						keys.push(s.key);
					}

					return keys;
				},
				top: function () {
					return stack[stack.length - 1];
				},
				remove: function (key) {
					let idx = -1;

					for (let i = 0; i < stack.length; i++) {
						if (key === stack[i].key) {
							idx = i;
							break;
						}
					}

					return stack.splice(idx, 1)[0];
				},
				removeTop: function () {
					return stack.splice(stack.length - 1, 1)[0];
				},
				length: function () {
					return stack.length;
				},
			};
		},
	};
};
