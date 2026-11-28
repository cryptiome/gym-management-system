# Student 2 - Authentication Module

This stage adds database authentication, role-based authorization, password hashing and the shared application layout.

## Demo accounts

The application creates these accounts automatically if they do not already exist:

| Role | Username | Password |
|---|---|---|
| Administrator | `admin` | `Admin@123` |
| Receptionist | `reception` | `Reception@123` |

Passwords are stored in the database as BCrypt hashes.

## Security rules

- `/login`, `/css/**`, `/js/**` and `/access-denied` are public.
- `/admin/**` and `/plans/**` require the `ADMIN` role.
- Other application pages require an authenticated user.
- Logout is handled using a POST request.

## Student 2 files

- `entity/User.java`
- `entity/Role.java`
- `repository/UserRepository.java`
- `service/UserService.java`
- `service/CustomUserDetailsService.java`
- `security/SecurityConfig.java`
- `controller/AuthController.java`
- `controller/GlobalModelAttributes.java`
- `config/DataInitializer.java`
- Login and shared Thymeleaf templates
- Shared CSS
- Authentication tests
