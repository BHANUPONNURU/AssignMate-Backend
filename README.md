# AssignMate Spring Boot Backend

## Stack
- Spring Boot
- Spring Data JPA
- MySQL
- Session-based authentication with `HttpSession`
- PDF upload for assignment questions and student answers

## Open In Spring Tool Suite
1. Open Spring Tool Suite.
2. Choose `File -> Import -> Existing Maven Projects`.
3. Select the folder:
   `C:\Users\prabh\Downloads\AssignMate (1)\AssignMateBackend`
4. Let Maven download dependencies.
5. Create the database with the SQL from `sql/assignmate_db.sql`.
6. Confirm MySQL username and password in `src/main/resources/application.properties`.
7. Run `AssignMateBackendApplication.java`.

## Default MySQL Config
- Database: `assignmate_db`
- Username: `root`
- Password: `root`

## API Routes
- `POST /api/auth/register`
- `POST /api/auth/login`
- `GET /api/auth/me`
- `POST /api/auth/logout`
- `GET /api/assignments`
- `GET /api/assignments/mine`
- `POST /api/assignments`
- `PUT /api/assignments/{id}`
- `DELETE /api/assignments/{id}`
- `GET /api/submissions/student`
- `GET /api/submissions/teacher`
- `POST /api/submissions/upload`
- `PUT /api/submissions/{id}/grade`

## Upload Folders
The backend creates these folders automatically on first upload:
- `uploads/assignments`
- `uploads/submissions`
