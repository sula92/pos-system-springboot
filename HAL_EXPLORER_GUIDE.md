# HAL Explorer Guide for `pos-system`

This guide explains how HAL Explorer is enabled in the project, where to access it, and how to use it.

## What is enabled

The application now includes:

- `spring-boot-starter-data-rest`
- `spring-data-rest-hal-explorer`
- A HAL index endpoint at `/api`
- Public access to the HAL Explorer endpoint (`/explorer`)

## Entry points

Assuming the default context path (`/pos-system`) and port (`8080`):

- API root payload: `http://localhost:8080/pos-system/`
- HAL index document: `http://localhost:8080/pos-system/api`
- HAL Explorer UI: `http://localhost:8080/pos-system/explorer/index.html`

## How to use HAL Explorer

1. Open the HAL Explorer URL in your browser.
2. Use `/pos-system/api` as the root URI if prompted.
3. Follow links from `_links` such as `customers`, `items`, `orders`, and `inventory`.
4. For secured resource endpoints, provide credentials when requested.

## Security behavior

- Public endpoints:
  - `/`
  - `/api`
  - `/explorer` and `/explorer/**`
  - `/swagger-ui.html`, `/v3/api-docs/**`
- Business APIs (for example `/customer`, `/item`, `/order`) still require authentication.

## Quick verification commands

```powershell
Invoke-WebRequest -UseBasicParsing -Uri "http://localhost:8080/pos-system/api"
Invoke-WebRequest -UseBasicParsing -Uri "http://localhost:8080/pos-system/explorer/index.html"
```

## Troubleshooting

- `404` on `/explorer`:
  - Ensure the app was restarted after dependency changes.
  - Ensure `spring-boot-starter-data-rest` and `spring-data-rest-hal-explorer` are present in `pom.xml`.
- `401` on `/explorer`:
  - Verify security config includes `/explorer` and `/explorer/**` in `permitAll()`.
- App startup fails with springdoc Data REST bean errors:
  - Keep `springdoc.enable-data-rest=false` unless Data REST repositories are explicitly configured.

## Notes

The HAL index endpoint (`/api`) is implemented in `RootController` and provides curated links that are stable for API exploration.

