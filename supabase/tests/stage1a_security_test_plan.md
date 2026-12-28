# HiPhae Stage 1A security test plan
Run in a disposable Supabase project with two synthetic users A and B:
- Anonymous role cannot read or write profiles, families, memberships, family_persons or audit_logs.
- A reads only A's profile; B cannot read A's profile.
- A calls create_family and receives one active owner membership.
- A reads the created family; B cannot read it or its people.
- Authenticated clients cannot directly insert/update/delete family_memberships.
- A creates a dependent family_person; B cannot read or modify it.
- create_family rejects anonymous calls and invalid names.
- Audit rows are append-only for client roles.
This is a verification plan, not evidence that tests have run. Add pgTAP assertions before production.
