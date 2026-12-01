# API Gateway

The gateway listens on port `8080`. It routes `/auth/**` to Authentication,
`/api/visits/**` and `/api/travel-programs/**` to Visit & Travel,
`/api/submissions/**` and `/api/moderation/**` to Publishing & Moderation,
and the remaining `/api/**` endpoints to Content & Discovery.

Except for authentication endpoints, gateway health, and CORS preflight
requests, callers must send `Authorization: Bearer <JWT>`. The gateway verifies
the signature and expiry using the same `JWT_SECRET` as Authentication. Visit &
Travel verifies the token as well and uses its `userId` claim for user-specific
operations. For Publishing & Moderation, the gateway overwrites `X-User-Id`
with that verified claim.

Set the same strong `JWT_SECRET` for Authentication, the gateway, and Visit &
Travel in deployed environments. The source default is for local development
only. Set `GATEWAY_CORS_ALLOWED_ORIGINS` to a comma-separated list of allowed
frontend origins. Service base URLs can be overridden with `AUTH_SERVICE_URL`,
`DISCOVERY_SERVICE_URL`, `VISIT_TRAVEL_SERVICE_URL`, and
`PUBLISHING_MODERATION_SERVICE_URL`.

Run the four services on ports `8081`–`8084`, then send frontend requests to
`http://localhost:8080`. In deployed environments, expose port `8080` to
clients and restrict direct access to the four backend service ports to the
gateway and trusted internal callers.
