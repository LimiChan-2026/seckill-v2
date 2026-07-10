# Vue Frontend Migration Work Log

Date: 2026-07-10

Branch: `codex/vue-frontend-migration`

## Request

The user asked to migrate the existing Thymeleaf frontend pages to Vue, decide whether Vue 2 or Vue 3 is appropriate, keep backend interface compatibility in mind, clarify whether the project can still be opened in IDEA, and then proceed after confirmation.

The user also asked to add a persistent rule requiring detailed work logs after each instruction. Commit messages may be short, but the log must accurately describe what was added, modified, and verified.

## Initial Decisions

- Use Vue 3 with Vite instead of Vue 2 because Vue 2 is end-of-life and Vue 3 is the appropriate choice for new frontend work.
- Keep the frontend inside the same Git repository and IDEA project by adding a `frontend/` module.
- Use a development proxy from Vite to Spring Boot so cookie-based login can continue working during local development.
- Keep the Spring Boot backend as the API provider and static production host.
- Migrate incrementally so existing backend behavior can be verified step by step.

## Work Completed

- Read `AGENTS.md` before starting the task.
- Confirmed the existing project uses Thymeleaf templates under `src/main/resources/templates`.
- Confirmed several existing endpoints already return JSON, including login, user info, seckill path, and hidden seckill submit.
- Confirmed product list and product detail currently return server-rendered HTML and therefore need JSON API replacements for Vue.
- Fast-forward merged `codex/agent-workflow-rules` into local `main` with user approval.
- Created the feature branch `codex/vue-frontend-migration` from local `main`.
- Added this work log file under `docs/work-logs/`.
- Updated `AGENTS.md` with the persistent detailed work log rule.
- Added `ApiGoodsController` for Vue-facing product JSON APIs:
  - `GET /api/goods` returns the current logged-in user summary and the seckill goods list.
  - `GET /api/goods/{goodsId}` returns the current logged-in user summary, product detail, seckill status, remaining seconds, and server time.
- Added `SpaController` to forward Vue browser routes such as `/`, `/login`, `/goods`, `/goods/{goodsId}`, `/orders/{orderId}`, and `/result` to `index.html` after the frontend is built.
- Added `GET /seckill/result` to let the Vue frontend poll the asynchronous seckill result after the queueing response.
- Kept existing Thymeleaf routes and templates in place for compatibility.
- Added a Vue 3 + Vite frontend module under `frontend/`.
- Added npm scripts for `dev`, `build`, and `preview`.
- Added a Vite dev proxy for `/api`, `/login/doLogin`, `/seckill`, `/user`, `/imgs`, and `/background`, so local Vue development can call the Spring Boot backend while preserving cookies.
- Added Vue Router routes for `/login`, `/goods`, `/goods/{goodsId}`, and `/result`.
- Added a fetch-based API service that calls existing login/seckill endpoints and the new goods/result APIs.
- Migrated the login page to Vue while preserving the existing client-side MD5 salt behavior required by `/login/doLogin`.
- Migrated the goods list page to Vue using `GET /api/goods`.
- Migrated the goods detail page to Vue using `GET /api/goods/{goodsId}`, including countdown, captcha image loading, hidden seckill path request, seckill submit, and result polling.
- Added a result page that reads `goodsId` from the route query and calls `GET /seckill/result`.
- Added global responsive CSS for the Vue pages and reused existing Spring Boot static image paths.
- Updated `.gitignore` to exclude `frontend/node_modules/` and `frontend/dist/`.
- Built the Vue frontend into Spring Boot static resources:
  - `src/main/resources/static/index.html`
  - `src/main/resources/static/assets/index-DYnb3nob.css`
  - `src/main/resources/static/assets/index-CvW4OahG.js`
- Fixed the Vite development proxy so `/login` remains a Vue route and only `/login/doLogin` is proxied to Spring Boot.

## Verification So Far

- Confirmed current branch is `codex/vue-frontend-migration`.
- Confirmed `.workbuddy/` remains untracked and untouched.
- Ran `.\mvnw.cmd -q -DskipTests compile`; the backend compiled successfully after adding the JSON APIs and SPA forwarding controller.
- Ran `npm install` inside `frontend/`; dependencies installed and `package-lock.json` was generated.
- Replaced deprecated `lucide-vue-next` with `@lucide/vue` after npm reported the deprecation.
- Ran `npm run build` inside `frontend/`; the production Vue bundle was generated successfully.
- Vite reported runtime-resolution warnings for `/background/bg.png` and `/imgs/jd.jpg`; these paths are expected to resolve from the existing Spring Boot static directories at runtime.
- Started the Vite dev server and confirmed the following frontend routes return HTTP 200:
  - `http://127.0.0.1:5173/`
  - `http://127.0.0.1:5173/login`
  - `http://127.0.0.1:5173/goods`
- The first Vite route check found `/login` returning 502 because it was incorrectly proxied to the backend; this was fixed by changing the proxy key from `/login` to `/login/doLogin`.
- Re-ran `npm run build` after the proxy fix; the frontend production build succeeded.
- Ran `.\mvnw.cmd -q test`; it failed while loading the Spring context because Redis at `192.168.30.130:6379` was not reachable. This is an environment dependency failure during `SeckillController.afterPropertiesSet`, not a Java compilation failure.
- Ran `.\mvnw.cmd -q -DskipTests compile` after the final frontend build; compilation succeeded.
- Full browser visual verification against the running Spring Boot app was not completed because the backend cannot start without the configured Redis environment.

## UI Readability Refinement

The user reported that the Vue login and goods pages used oversized text and had insufficient contrast between text and the background.

- Replaced the full-page background image with a quiet solid background so page content is not visually obscured.
- Replaced viewport-scaled headings with fixed, smaller sizes:
  - Login title: 40px on desktop and 32px on mobile.
  - Goods page title: 28px on desktop and 26px on mobile.
  - Product detail title: 36px.
- Reduced the login panel width, minimum height, padding, and form spacing.
- Kept the login image, but added a dark 86% solid overlay to guarantee white brand text remains readable.
- Reduced product card image height, card padding, grid spacing, product title size, price size, and top bar spacing.
- Regenerated the production Vue bundle and removed the previous unused hashed CSS and JavaScript assets.

Verification for this refinement:

- Ran `npm run build` in `frontend/`; the Vue bundle compiled successfully.
- Confirmed the existing Vite server on port 5173 returns HTTP 200 for `/login` and `/goods`.
- The Vite server remains running, so the updated login page can be reviewed at `http://localhost:5173/login` without starting Spring Boot.

## Key Commits Created

- `740bb5e docs: add work log rule`
- `9687fe9 feat: add vue api support`
- `6a2c182 feat: add vue frontend`
- `d79e864 fix: narrow login proxy`
- `f7c2040 style: refine vue readability`

## Pending Work

- Start MySQL, Redis, and RabbitMQ locally or point the environment variables to reachable services.
- Run the Spring Boot app and verify the full login, goods list, detail, captcha, seckill, and result flow in a browser.
