# GitHub App Installation Token Java Example

This repository provides an example Java implementation for issuing GitHub App installation access tokens.

It uses the [GitHub API for Java](https://hub4j.github.io/github-api/) library.

## Usage

Convert the GitHub App private key to PKCS#8 format:
```shell
openssl pkcs8 -topk8 -inform PEM -outform PEM -in gh-app-key.pem -out gh-app-key-pkcs8.pem -nocrypt
```

Generate a token:
```shell
export APP_ID=<GH APP ID>
export PRIVATE_KEY_PATH=<PATH TO GH APP PRIVATE KEY>
export INSTALLATION_ID=<GH APP INSTALLATION ID>

gradle run
```