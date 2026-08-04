# Database Seed Files

## Location

```
src/main/resources/db/seed/
```

## Files

| File | Purpose |
|---|---|
| `seed_all.sql` | Master runner — sources all seeds in order |
| `R__seed_questions.sql` | Question seed data (INTEREST, APTITUDE, PERSONALITY) |

## Usage

### Seed all data
```bash
mysql -u root -p edupath_ai < src/main/resources/db/seed/seed_all.sql
```

### Seed questions only
```bash
mysql -u root -p edupath_ai < src/main/resources/db/seed/R__seed_questions.sql
```

## Design

- **`INSERT IGNORE`** — Safe to re-run; skips existing rows by primary key.
- **Explicit IDs** — Ensures idempotency; answers reference `question_id` so IDs must be stable.
- **`NOW(6)`** — Uses microsecond precision to match the `DATETIME(6)` column type.
- **Not auto-executed** — Flyway only reads `db/migration/`. Seeds are manual-run.

## Adding New Questions

Copy the template at the bottom of `R__seed_questions.sql`:

```sql
(<ID>,
 '<QUESTION_TEXT>',
 <ORDER>,
 'SINGLE_CHOICE',
 '<CATEGORY>',             -- INTEREST | APTITUDE | PERSONALITY
 '[{"optionIndex":0,"optionText":"Strongly Disagree"},{"optionIndex":1,"optionText":"Disagree"},{"optionIndex":2,"optionText":"Neutral"},{"optionIndex":3,"optionText":"Agree"},{"optionIndex":4,"optionText":"Strongly Agree"}]',
 1,                        -- active
 NOW(6),
 NOW(6)),
```
