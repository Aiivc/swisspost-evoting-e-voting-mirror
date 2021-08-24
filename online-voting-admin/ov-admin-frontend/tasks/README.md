# The tasks explained #

In `gulpfile.js` you'll find the main gulp tasks you might want to use at one point (can be `dev`, `publish` or even only `compile`). These tasks rely on other small tasks defined in the `/tasks/` folder, tasks that are organized based on what files/category of files they are manipulating.
There's a specific file for tasks that are handling the js files (`compile-js.js`), other file for sass (`compile-sass.js`), views and index are also separately handled and finally the proxy-servers.
Now let's go through each group of tasks to see what and why we are using what we are using.

All manipulated files/folders are configured under `paths.json` file to increase flexibility of the project's structure.


### **JS Tasks** ###
* #### js-lint ####
    JavaScript, being a dynamic and loosely-typed language, is especially prone to developer error. Without the benefit of a compilation process, JavaScript code is typically executed in order to find syntax or other errors. This project uses ESLint which allows developers to discover problems with their JavaScript code without executing it.

    * **Available Flags**

        - `--force`, `-f` - Force ignoring linting errors.
        - `--skip-unit-tests` - Will skip run the unit tests.
        - `--skip-linting`, `--sl` - Skips running the linters for js and html at all. Improves compilation time.

        **!WARNING!** You'll not be able to push your changes to git if your code has linting errors or unit tests that are failing. So none of this flags will prevent you from doing a good job.

* #### build-js ####

    This project uses [Browserify](http://browserify.org/) which allows us to use node.js style modules in the browser. We define dependencies and then Browserify bundles it all up into a single neat and tidy JavaScript file. Browserify uses the term entry file(s) to describe where it will start reading a dependency graph, and its output is referred to as a bundle.

    Because we want to use ES6, browserify was configured to use [babelify](https://github.com/babel/babel) in order to transpile the ES into a supported version (aka ES5).

    Also, because we'll use AngularJs and we want to get rid of the redundant and pron to error injection annotation, [ngAnnotate](https://github.com/Kagami/gulp-ng-annotate) was added as a transformer to babelify.

    No need to do dependency injection using arrays and string literals and things like:

    ```
    angular.module("MyMod").controller("MyCtrl", ["$scope", "$timeout", function($scope, $timeout) {
    ```

    Inject your dependencies normally like:

    ```
    angular.module("MyMod").controller("MyCtrl", function($scope, $timeout) {
    ```

    ngAnnotate will take care of transforming this into the one above.


    * **Available Flags**

        - `--production`, `--prod` - minifies and uglifies the js files & views for production.
        - `--debug` - useful for debugging production code. JS bundels will still gets minified but the bundle's `.map` file will be generated to ease debugging - to be ran with `-prod`.


### **SASS Tasks** ###

* #### compile:sass ####

    Preprocess `.scss` files found under `src/sass` and copies the resulted .css files in the css dist folder.


### **Views Tasks** ###

* #### copy:assets ####

    This task is very straight forward. Copies the files found under the assets src folder into the assets dist folder.

* #### views-lint ####

    In order to make sure also the views are kept neat, some linting rules were defined under .htmlhintrc against which the views are verified.

    * **Available Flags**

        - `--skip-linting`, `--sl` - Skips run the linters for js and html at all. Improves compilation time.

* #### build-views ####

    Minifies and bundles `.html` files into an AngularJS module (named `app.views`), which pre-loads the HTML code into the $templateCache.


### **Index Tasks** ###

* #### index:copy ####

    Copies the index file found under the layout src folder into the root of the dist folder.

* #### build-index ####

    Injects all the needed app files (js and css) into the placeholders specified in index.html as follow:
    - Css files links - `inject:css` placeholder (`<head>` element).
    - App bundle link - `inject:js` (at the end of the `<body>` element).


###<a name="proxy-servers-config"></a> **Proxy Servers Tasks (Doc in progress)** ###

Inside `/tasks/proxy-servers.config.js` you can configure as many local servers as you want.

```
dev: {
  default : false,    // If true, the mock server will be opened in a browser window when *dev* task finished running
  port    : 3020,     // Port used to access the FE app. Full access url http://localhost:3020
  baseDir : './dist', // Path to FE app
  proxy: [            // The ajax requests, the FE app will make to an API, can be proxied to a local or external server
    {
      api    : '/api1',                      // API relative path
      target : 'http://localhost:8080/api1'  // Where the real API really is
    },
    {
      api    : '/api2',
      target : 'http://localhost:8080/api2'
    }
  ]
}
```

### **Release Tasks** ###

_To Be Done_
