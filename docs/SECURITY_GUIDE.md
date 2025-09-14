# Security Guide

This project supports both **Basic Auth (dev)** and **OAuth2 (prod)**.

## Local / Dev Usage
- Profile: `dev` (default if none set)
- Authentication: **Basic Auth** + optional OAuth2
- In-memory demo users:
  - `admin / password` → ROLE_ADMIN
  - `user / password` → ROLE_USER

This allows quick testing with Postman or curl.

## Production Usage
- Profile: `prod`
- Authentication: **OAuth2 login only**
- Basic Auth is disabled
- Configure your Identity Provider (Keycloak, Okta, Azure AD, Google, etc.)

### Example Keycloak Config (`application-prod.yml`)
```yaml
spring:
  security:
    oauth2:
      client:
        registration:
          keycloak:
            client-id: parking-lot
            client-secret: your-secret
            authorization-grant-type: authorization_code
            redirect-uri: "{baseUrl}/login/oauth2/code/keycloak"
        provider:
          keycloak:
            issuer-uri: https://idp.example.com/realms/parking
```

## Switching Profiles
- Dev (default): `mvn spring-boot:run -Dspring-boot.run.profiles=dev`
- Prod: `mvn spring-boot:run -Dspring-boot.run.profiles=prod`