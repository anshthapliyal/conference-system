# API reference

All endpoints except `POST /auth/login` need an `Authorization: Bearer <token>` header. Request and response
schemas are in **Swagger UI** at `/swagger-ui.html` when the application is running.

Access is checked in two layers: the caller must have the **role**, and also one of the listed **authorities**
(fine-grained permissions such as `ADD_CANDIDATE`). Where two authorities are listed, either one is enough: the
`ALL_*_ACCESS` authority covers every action of that role.

## Authentication (`/auth`)

| Method | Path | Role | Authorities |
|---|---|---|---|
| `POST` | `/auth/login` | Public | — |

## Super Admin (`/superadmin`)

| Method | Path | Role | Authorities |
|---|---|---|---|
| `POST` | `/superadmin/admin` | Super Admin | `ALL_SUPER_ADMIN_ACCESS`, `ADD_ADMIN` |
| `GET` | `/superadmin/admin` | Super Admin | `ALL_SUPER_ADMIN_ACCESS`, `VIEW_ADMIN` |
| `GET` | `/superadmin/admin/{username}` | Super Admin | `ALL_SUPER_ADMIN_ACCESS`, `VIEW_ADMIN` |
| `DELETE` | `/superadmin/admin/{username}` | Super Admin | `ALL_SUPER_ADMIN_ACCESS`, `DELETE_ADMIN` |
| `PATCH` | `/superadmin/admin/{username}` | Super Admin | `ALL_SUPER_ADMIN_ACCESS`, `UPDATE_ADMIN` |

## Admin (`/admin`)

| Method | Path | Role | Authorities |
|---|---|---|---|
| `POST` | `/admin/candidates` | Admin | `ALL_ADMIN_ACCESS`, `ADD_CANDIDATE` |
| `GET` | `/admin/candidates` | Admin | `ALL_ADMIN_ACCESS`, `VIEW_CANDIDATE` |
| `GET` | `/admin/candidates/{id}` | Admin | `ALL_ADMIN_ACCESS`, `VIEW_CANDIDATE` |
| `PUT` | `/admin/candidates/{id}` | Admin | `ALL_ADMIN_ACCESS`, `UPDATE_CANDIDATE` |
| `DELETE` | `/admin/candidates/{id}` | Admin | `ALL_ADMIN_ACCESS`, `DELETE_CANDIDATE` |
| `POST` | `/admin/candidates/approve` | Admin | `ALL_ADMIN_ACCESS`, `APPROVE_CANDIDATE` |
| `GET` | `/admin/candidates/approvals` | Admin | `ALL_ADMIN_ACCESS`, `APPROVE_CANDIDATE` |
| `POST` | `/admin/conferences` | Admin | `ALL_ADMIN_ACCESS`, `ADD_CONFERENCE` |
| `GET` | `/admin/conferences` | Admin | `ALL_ADMIN_ACCESS`, `VIEW_CONFERENCE` |
| `POST` | `/admin/clientadmin` | Admin | `ALL_ADMIN_ACCESS`, `ADD_CLIENT_ADMIN` |
| `PUT` | `/admin/clientadmin/{id}` | Admin | `ALL_ADMIN_ACCESS`, `UPDATE_CLIENT_ADMIN` |
| `GET` | `/admin/clientadmin/{id}` | Admin | `ALL_ADMIN_ACCESS`, `VIEW_CLIENT_ADMIN` |
| `GET` | `/admin/clientadmin` | Admin | `ALL_ADMIN_ACCESS`, `VIEW_CLIENT_ADMIN` |
| `DELETE` | `/admin/clientadmin/{id}` | Admin | `ALL_ADMIN_ACCESS`, `DELETE_CLIENT_ADMIN` |

## Client Admin (`/clientadmin`)

| Method | Path | Role | Authorities |
|---|---|---|---|
| `GET` | `/clientadmin/conferences` | Client Admin | — |

## Candidate (`/candidate`)

| Method | Path | Role | Authorities |
|---|---|---|---|
| `GET` | `/candidate/conferences` | Candidate | `VIEW_CONFERENCE` |
| `POST` | `/candidate/register/{conferenceId}` | Candidate | `REQUEST_CONFERENCE` |
| `GET` | `/candidate/details` | Candidate | — |
| `PUT` | `/candidate/update` | Candidate | — |
