# Quickstart Frontend — React + TypeScript

## Run
1. Open this folder in VS Code.
2. Keep Spring Boot running at `http://localhost:8080`.
3. Run `npm install`.
4. Copy `.env.example` to `.env`.
5. Check the endpoint paths against your Spring Boot controllers.
6. Run `npm run dev` and open `http://localhost:5173`.

## Pages
- `/` Landing page
- `/register` Student/tutor registration
- `/login` Login
- `/tutors` Tutor search with city, subject and rate filters
- `/tutors/:id` Tutor profile and enquiry form
- `/profile` Tutor profile editor

## Important backend integration
The default endpoint paths are assumptions based on the backend structure discussed:
- POST `/api/auth/register`
- POST `/api/auth/login`
- GET `/api/tutors`
- GET `/api/tutors/{id}`
- GET `/api/subjects`
- PUT `/api/tutors/me`
- POST `/api/inquiries/tutors/{id}`

Compare these with your actual `AuthController`, `TutorController`, `SubjectController`, and `InquiryController`. Adjust `.env` if paths differ. If your request/response JSON property names differ, update `src/types.ts` and the matching functions in `src/api.ts`.

If browser CORS errors appear, configure Spring Boot to allow `http://localhost:5173`. Do not disable browser security.

This is an MVP frontend. JWT is stored in localStorage for development simplicity; production authentication needs a deliberate token-storage and security design.
