# Skills

Portable, model-agnostic instructions for working in this repository. Each skill
is a folder with a `SKILL.md`; agents reach them through `AGENTS.md`. No
tool-specific paths or config are required.

## Format

- One folder per skill: `skills/<name>/SKILL.md`.
- `SKILL.md` starts with YAML frontmatter:

  ```yaml
  ---
  name: <kebab-case-name>
  description: <when to use this skill>
  ---
  ```

- The body lists steps with completion criteria, then any reference the steps
  need. Supporting files live beside `SKILL.md` when a skill needs them.
- Keep skills in English and free of tool-specific paths.

## Loading

[AGENTS.md](../AGENTS.md) points agents here. Load:

- [implement-task](implement-task/SKILL.md) to implement a linked issue.
- [review-pr](review-pr/SKILL.md) to review a pull request.

## External skills and plugins

The skills are informed by [AI Hero](https://github.com/mattpocock/skills) and
[Ponytail](https://github.com/DietrichGebert/ponytail). They are optional
developer tooling, not dependencies:

- The repo skills are canonical for this project.
- Do not vendor third-party skill text or commit tool-specific config.
- Install host plugins only if you want them; see `CONTRIBUTING.md` (added in
  #131).
- External tools are never required for CI.

## Maintenance

Update a skill when the workflow changes. Keep them in English and run
[scripts/check-md-links.py](../scripts/check-md-links.py) after edits.
