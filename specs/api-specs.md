# API Specification

Base URL: `http://localhost:8080`

## Authentication

- JWT bearer token, stateless.
- JWT claims:
  - `sub`: user email
  - `roles`: array of roles (`ADMIN`, `CUSTOMER`)
  - `iat`, `exp`

## Roles

- `CUSTOMER`: self-service resources under `/api/me/**`
- `ADMIN`: customer administration under `/api/customers/**` and `/actuator/**`

## Auth Endpoints

### POST `/api/auth/register`
Registers user with default role `CUSTOMER`.
Optional `roles` is accepted only when caller is authenticated as `ADMIN`.

Request:
```json
{
  "email": "alice@example.com",
  "password": "Password123!",
  "roles": ["CUSTOMER"]
}
```

Response `201`:
```json
{
  "token": "<jwt>",
  "email": "alice@example.com",
  "roles": ["CUSTOMER"]
}
```

### POST `/api/auth/login`

Request:
```json
{
  "email": "alice@example.com",
  "password": "Password123!"
}
```

Response `200`: same as register response.

## Customer Self-Service Endpoints

### POST `/api/me/onboarding`
Create onboarding profile for authenticated user.

Request:
```json
{
  "firstName": "Alice",
  "lastName": "Smith",
  "dateOfBirth": "1990-05-15",
  "phone": "+31612345678",
  "nationality": "Dutch"
}
```

### GET `/api/me/onboarding`
Read own onboarding profile.

### POST `/api/me/onboarding/kyc`
Submit KYC.
- `expiryDate` must be in the future.
- profile status becomes `KYC_PENDING`.
- `ADMIN` is forbidden from using this endpoint.

Request:
```json
{
  "documentType": "PASSPORT",
  "documentNo": "NL9876543",
  "issuingCountry": "Netherlands",
  "expiryDate": "2030-12-31"
}
```

### GET `/api/me/onboarding/kyc`
Read own KYC submission.

### POST `/api/me/accounts`
Create account only when onboarding status is `COMPLETED`.

Request:
```json
{
  "accountType": "SAVINGS"
}
```

### GET `/api/me/accounts`
List own accounts.

## Admin Endpoints

### POST `/api/customers`
Create onboarding profile on behalf of an existing user.

Request:
```json
{
  "userEmail": "alice@example.com",
  "customer": {
    "firstName": "Alice",
    "lastName": "Smith",
    "dateOfBirth": "1990-05-15",
    "phone": "+31612345678",
    "nationality": "Dutch"
  }
}
```

### GET `/api/customers?status=KYC_PENDING&page=0&size=20`
Paged list with optional status filter.

### GET `/api/customers/{customerId}`
Get customer by id.

### PUT `/api/customers/{customerId}/status`
Allowed transitions:
- `STARTED -> KYC_PENDING`
- `KYC_PENDING -> COMPLETED | REJECTED`
- `ADMIN` cannot update status of their own customer profile.

Request:
```json
{
  "status": "COMPLETED",
  "reason": "KYC verified successfully"
}
```

### GET `/api/customers/{customerId}/kyc`
Get KYC by customer id.

### GET `/api/customers/{customerId}/accounts`
Get accounts by customer id.

## Actuator (ADMIN only)

- `GET /actuator/health`
- `GET /actuator/info`

## Error Format

```json
{
  "code": "CONFLICT",
  "message": "Email already exists",
  "path": "/api/auth/register",
  "timestamp": "2026-02-25T10:00:00.000+00:00"
}
```

Error codes:
- `NOT_FOUND`
- `CONFLICT`
- `VALIDATION_ERROR`
- `BUSINESS_RULE_VIOLATION`
- `FORBIDDEN`
- `UNAUTHORIZED`
- `INTERNAL_ERROR`
