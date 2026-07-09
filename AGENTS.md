# Agent Workflow Rules

This file defines the required workflow for Codex or any other coding agent working in this repository.

## Startup Rule

- Before handling any new requirement, read this file first.
- Treat these rules as project-level operating instructions unless the user explicitly overrides them.
- Check the current Git branch and working tree before making changes.
- Do not touch unrelated untracked files or user changes.

## Branch Workflow

- Keep `main` as the stable baseline branch.
- Do not implement UI optimizations, new features, or non-trivial fixes directly on `main` unless the user explicitly asks for it.
- Create a dedicated branch for each feature or optimization task.
- Use branch names with the `codex/` prefix by default, for example `codex/ui-polish` or `codex/feature-name`.
- Base new work on the current local `main` unless the user specifies another base.
- After the branch is stable and tested, merge it back into `main` only with user approval.

## Commit Workflow

- Commit after completing each coherent module, page, feature, or fix.
- Keep commits small enough that each one is easy to understand and revert.
- Run the relevant checks or tests before committing whenever practical.
- Commit only files that belong to the current task.
- Do not stage unrelated files, generated noise, IDE metadata, or existing untracked directories unless the user explicitly includes them.
- Use clear commit messages, such as `feat: add order detail page` or `style: polish login page`.

## Work Log Workflow

- After completing each user instruction, write or update a detailed work log.
- Store work logs under `docs/work-logs/`.
- The log must accurately describe what was done, what was added, what was modified, and what verification was performed.
- Commit messages may stay concise, but the work log must be detailed enough for the user to review the full change history.
- Include important branch names, commit hashes, affected modules, and tests that could not be run.

## Testing And Verification

- Before merging a feature branch back into `main`, verify that the new work does not break existing behavior.
- Prefer targeted tests for narrow changes and broader tests for shared code, cross-page behavior, or user-facing workflows.
- For frontend or UI work, visually verify important pages and states when possible.
- Report any tests that could not be run and explain why.

## Recovery And Rollback

- Prefer frequent small commits so the project can return to a known-good state.
- If a mistake is made on a feature branch, first identify the last good commit.
- Do not run destructive Git commands such as `git reset --hard`, `git checkout --`, or forced cleanup commands unless the user explicitly approves them.
- If work has already been shared or pushed, prefer `git revert` over history rewriting.
- When rollback is needed, explain the target commit and the expected effect before performing it.

## Current Project Notes

- The `.workbuddy/` directory is currently untracked and should be left untouched unless the user explicitly asks to include it.
- The local `main` branch may contain commits that are ahead of `origin/main`; confirm status before creating new branches or merging.
