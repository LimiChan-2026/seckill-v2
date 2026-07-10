# User Registration Work Log

Date: 2026-07-10

Branch: `codex/user-registration`

## Request

Add a registration feature to the Vue login page after referencing the existing `UserUtil` new-user logic.

## Reference And Design

- Reviewed `UserUtil.create`, which creates test users by inserting `id`, `nickname`, `slat`, and a double-MD5 password into `seckill_user`.
- Kept the existing authentication scheme:
  - The Vue client submits the first MD5 value using the existing fixed client salt.
  - The registration service generates a unique 8-character user salt.
  - The backend stores `MD5(midPassword + userSalt)` using `MD5Util.midPassToDBPass`.
- Did not expose the JDBC test utility through the web application. The production registration path uses `UserService` and the existing MyBatis-Plus mapper.

## Changes

- Added `RegisterVo` with validation for mobile number, nickname, and the 32-character client-side MD5 password.
- Added `POST /login/register` in `LoginController`.
- Added `UserService.register` and its service implementation.
- Added duplicate mobile protection before insert and a duplicate-key fallback for concurrent registration attempts.
- Added a Vue API client method for `/login/register` and a matching Vite development proxy rule.
- Reworked the Vue login page into compact `登录 / 注册` modes.
- The registration form includes nickname, mobile number, password, and password confirmation.
- On successful registration, the page returns to login mode with the mobile number retained; registration does not implicitly create a login session.
- Rebuilt the Vue production assets under `src/main/resources/static` and removed the previous unused hashed assets.

## Verification

- Ran `./mvnw.cmd -q -DskipTests compile`; backend compilation succeeded.
- Ran `npm run build` inside `frontend/`; the Vue production build succeeded.
- Confirmed the existing Vite development server returns HTTP 200 for `http://127.0.0.1:5173/login`.
- Ran `git diff --check`; no whitespace errors were reported.
- End-to-end registration could not be run because the configured Spring Boot integration environment requires reachable MySQL, Redis, and RabbitMQ services. Redis was previously unavailable at `192.168.30.130:6379`.

## Pending Validation

- Start the backend dependencies and Spring Boot application.
- Register a new valid phone number, then log in with that account.
- Attempt a second registration with the same phone number and verify the duplicate-account message.

## Key Commit

- `0659388 feat: add user registration`

## Merge To Main

- The user explicitly approved merging `codex/user-registration` into `main`.
- Fast-forwarded local `main` from `4a55229` to `2df892f`, which includes the Vue migration, readability refinement, and user registration commits.
- No remote push was performed. After the merge, local `main` is ahead of `origin/main` by 13 commits.
- The existing untracked `.workbuddy/` directory remained untouched and was not included in the merge.
