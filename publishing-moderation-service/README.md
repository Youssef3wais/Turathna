# Publishing & Moderation Service

Runs on port `8084`. It stores user submissions and citations in PostgreSQL,
checks referenced places through Content & Discovery, and exposes moderation
endpoints. Approval writes a pending outbox event in the same database
transaction; a scheduled dispatcher publishes it to RabbitMQ and retries
unpublished events.

## Endpoints

| Method | Path | Purpose |
| --- | --- | --- |
| `POST` | `/api/submissions` | Submit a post for review |
| `GET` | `/api/submissions/me` | List the caller's submissions (`page`, `size`) |
| `GET` | `/api/submissions/me/{id}` | Get one of the caller's submissions |
| `GET` | `/api/moderation/pending` | List pending submissions (`page`, `size`) |
| `GET` | `/api/moderation/submissions/{id}` | Get a submission for review |
| `PATCH` | `/api/moderation/submissions/{id}/approve` | Approve a submission |
| `PATCH` | `/api/moderation/submissions/{id}/reject` | Reject a submission |

Submission and review calls that need an identity accept an `X-User-Id` header.
This is a temporary identity mechanism only; it does not authenticate users or
enforce moderator roles.

Example request:

```http
POST /api/submissions
X-User-Id: 12
Content-Type: application/json
```

```json
{
  "title": "A historic place",
  "body": "A visitor's account...",
  "placeId": 5,
  "citations": [
    {
      "referenceText": "Official source",
      "url": "https://example.org/source"
    }
  ]
}
```

## Configuration

Defaults connect to PostgreSQL at `localhost:5433/moderation_db`, RabbitMQ at
`localhost:5672`, and Content & Discovery at `http://localhost:8082`. Override
them with `DB_URL`, `DB_USERNAME`, `DB_PASSWORD`, `RABBITMQ_HOST`,
`RABBITMQ_PORT`, `RABBITMQ_USERNAME`, `RABBITMQ_PASSWORD`, and
`CONTENT_DISCOVERY_URL`.

Approved events use the durable `turathna.posts.exchange` exchange and
`post.approved` routing key. The consumer queue is
`discovery.post-approved.queue`; undeliverable messages are routed to
`discovery.post-approved.dlq`.
