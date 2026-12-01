# Local demo data

Start the application services once so Hibernate creates their tables, then run
the idempotent demo seed script from the repository root in PowerShell:

```powershell
Get-Content -Raw .\database\demo-data.sql | docker exec -i turathna-postgres psql -U turathna_user -d postgres
```

The script seeds the local PostgreSQL databases with an admin, two publishers,
places and cited stories, pending publisher submissions, visit history, and a
travel program. Re-running it updates the demo account passwords and does not
duplicate the sample content.
