# DevConnect API - Lab 01 (Group A)

## Setup
Needs Java 17+ and PostgreSQL.

```sql
CREATE USER devconnect_a WITH PASSWORD 'your-password';
CREATE DATABASE devconnecta OWNER devconnect_a;
```
```bash
export DB_PASSWORD='your-password'     # PowerShell: $env:DB_PASSWORD='your-password'
./mvnw spring-boot:run                 # Windows: mvnw.cmd spring-boot:run
```
`DB_URL` and `DB_USERNAME` override the defaults. Server: http://localhost:8080

## Endpoints
| Method | Developers | Projects | Success |
|---|---|---|---|
| POST | /api/v1/developers | /api/v1/projects | 201 |
| GET | /api/v1/developers | /api/v1/projects | 200 |
| GET | /api/v1/developers/{id} | /api/v1/projects/{id} | 200 |
| PUT | /api/v1/developers/{id} | /api/v1/projects/{id} | 200 |
| PATCH | /api/v1/developers/{id} | /api/v1/projects/{id} | 200 |
| GET | /api/v1/developers/search?skill=Java | /api/v1/projects/search?skill=Java | 200 |
| GET | - | /api/v1/projects/developers/{developerId} | 200 |

Errors: 400 invalid input, 404 unknown ID, 409 duplicate. Searches with no match return `[]`.

## Request fields
**Developer:** name, email, phoneNumber (E.164), bio, yearsOfExperience (0-60) are required for POST and PUT.
githubUrl, linkedInUrl and skills (list of names) are optional.

**Project:** title, description, ownerId are required for POST and PUT. githubUrl and techStack (list of names) are optional.

- PUT replaces everything: an omitted optional field is cleared.
- PATCH changes only supplied fields. Omitted and explicit `null` both mean unchanged. `""` clears a URL, `[]` clears a list.
- Unknown skill names are created with category `General`.

## Response fields
**Developer:** id, name, email, bio, yearsOfExperience, githubUrl, linkedInUrl, skills, activeProjectCount (projects owned), createdAt, updatedAt.
**Project:** id, title, description, githubUrl, owner {id, name}, techStack, createdAt.

## Rules
- Developer email and phone number are unique.
- One owner cannot have two projects with the same title.
- Projects by developer includes projects owned and projects joined as a member.

## Verification
- [x] `mvnw.cmd clean test` passed (`DevConnectApplicationTests`: 1 run, 0 failures) against PostgreSQL 19 (`devconnecta` / `devconnect_a`) on Java 17
- [x] Application starts (`mvnw.cmd spring-boot:run`) on `http://localhost:8080` and `/health` returns `200`
- [x] All 19 requests in `DevConnect.postman_collection.json` and 19 additional edge-case checks (PATCH omitted/`null`/`""`/`[]`, PUT clearing optionals, 400/404/409 error codes, DTO response shape with no nested entity loops) passed (`38/38`) via PowerShell `Invoke-WebRequest` (note: `newman` CLI is not installed in this environment, so Newman itself was not run)
- [x] Data survives an app restart (verified persisted developer and project records via `GET` after stopping and restarting the server)
