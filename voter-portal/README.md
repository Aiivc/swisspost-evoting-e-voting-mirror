# Voter Portal

The voter-portal provides a front-end for the voter and covers the entire voting process:

- confirming the legal conditions,
- entering the start voting key,
- selecting voting options,
- confirming the selection of voting options,
- displaying the Choice Return Codes for every selected voting option,
- entering the Ballot Casting Key,
- displaying the Vote Cast Return Code,
- providing a help menu to the voter.

Moreover, the voter-portal supports four languages (German, French, Italian, Rumantsch) and
authentication factors in addition to the Start Voting Key (date of birth, year of birth, eGovernment token).

The voter-portal supports multiple electoral models:

- Referendums / Initiatives (allowing the voter to answer yes, no, or empty for specific questions)
- Elections with lists and candidates, with the possibility of accumulating candidates, list combinations,
  and candidates appearing on multiple lists
- Elections without lists

The voter-portal builds upon the voting-client, which implements the voting client's
cryptographic algorithms.

## Usage

The voter portal is packaged as an Angular application.

In our productive infrastructure, we deploy the voter portal behind a reverse proxy, which makes sure that the
following [HTTP Response Headers](https://owasp.org/www-project-secure-headers) are set:

| HTTP Response Header         | Value                                                                                                                                                                                                                                                   |
| ---------------------------- | ------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- |
| Cache-Control                | no-cache; no-store; must-revalidate;max-age=0                                                                                                                                                                                                           |
| Content-Disposition          | Inline                                                                                                                                                                                                                                                  |
| Content-Security-Policy      | default-src 'none'; script-src 'self' 'wasm-unsafe-eval'; style-src 'self' 'unsafe-inline'; img-src 'self' data:; connect-src 'self'; worker-src 'self'; frame-src 'none'; font-src 'self'; base-uri 'self'; frame-ancestors 'none'; form-action 'none' |
| Content-Type                 | Always add charset=utf-8 for HTML, JSON, Javascript and CSS resources                                                                                                                                                                                   |
| Cross-Origin-Embedder-Policy | require-corp                                                                                                                                                                                                                                            |
| Cross-Origin-Opener-Policy   | same-origin                                                                                                                                                                                                                                             |
| Cross-Origin-Resource-Policy | same-origin                                                                                                                                                                                                                                             |
| Permission-policy            | vibrate=(), microphone=(), geolocation=(), camera=(), display-capture=()                                                                                                                                                                                |
| Pragma                       | no-cache                                                                                                                                                                                                                                                |
| Referrer-Policy              | no-referrer                                                                                                                                                                                                                                             |
| Strict-Transport-Security    | max-age=63072000; includeSubDomains; preload                                                                                                                                                                                                            |
| X-Content-Type-Options       | nosniff                                                                                                                                                                                                                                                 |
| X-Frame-Options              | DENY                                                                                                                                                                                                                                                    |

Our content security policy (CSP) differs from a more strict policy in the following parameters: we allow wasm-unsafe-eval and unsafe-inline for
style-src.
While CSP is designed to disable certain features, we need to integrate a customizable voter portal and load WebAssembly
code, which depend on these features.
It's important to note that for the Swiss Post Voting System, the CSP headers serve as a defense-in-depth mechanism.
However, verifiability and privacy are not reliant on them.

Moreover, our productive infrastructure enforces best practices in server configuration such
as [DNSSEC](https://www.nic.ch/security/dnssec/)
, [OCSP](https://www.ietf.org/rfc/rfc2560.txt), and [CAA records](https://support.dnsimple.com/articles/caa-record/).

## Development

Check the build instructions in the readme of the repository 'e-voting' for compiling the voter-portal.

The file `package.json` contains the script section for building and test the Voter Portal.
