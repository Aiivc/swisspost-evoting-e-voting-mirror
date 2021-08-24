OV Back Office
==============

To contribute ...
---------------

*   requirements:
*   [NodeJS](http://nodejs.org/) installed

*   `npm install -g gulp karma bower`
*   cd into cloned dir and
*   `npm install`
*   `bower install`

Launch the mock back end and webapp in dev mode:
------------------------------------------------

*   `npm start`  # for build/livereload
*   point browser to http://localhost:3010

i18n management
==================

Admin portal application language config
----------------------------------------

A 'i18n.json' is read during the webapp bootstrap for
configuration. This file should be located in the root directory of
the webapp. (There is a default i18n.json file in src/ that is
copied to the release root during build).

The format of this file is:  

```json
{
    "languages": [{
        "code": "en_US",
        "name": "English"
    }, {
        "code": "fr_FR",
        "name": "Français"
    }],
    "defaultLanguage": "en_US"
}
```

Note: The value of the **name** property must exist in the translation
(PO, JSON) files. It already does for the languages supported by
default. If absent, the name will be shown literally as specified.

The default language will be automatically selected on app startup.

Also, for each listed language there should be a corresponding
_(code).json_ file in the _assets/lang/_ directory. These files are
generated as part of the build process, but can also be created using
a [PO to JSON converter](https://www.npmjs.com/package/pojson) if you
have the corresponding PO files.

Admin portal contest language config
------------------------------------

A 'contest-i18n.json' is read during the webapp bootstrap for
configuration. This file should be located in the root directory of
the webapp.

The format of this file is: 

```json
{
    "contestLanguages": [{
        "code": "fr-CH",
        "name": "Français"
    }, {
        "code": "de-CH",
        "name": "Deutsch"
    }, {
        "code": "it-CH",
        "name": "Italiano"
    }, {
        "code": "rm-CH",
        "name": "Rumantsch"
    }]
}
```

Note that the format of the code is not the PO standard 'en_US'
but the java locale one 'en-US'. This is because that is the format
that comes from the Back-End.

TODO: The Front-End should not care about the language name of each locale
that comes from the Back-End, the name should be provided too.

TODO: The contest languages should be dynamically configurable from a UI.
