<!-- Knights and Kings PR template. Rules: knk-workspace docs/ai-agents/GLOBAL_AGENT_INSTRUCTIONS.md § Shipping a change -->

Closes PandiO/knk-workspace#

## Summary

<!-- What changed and why, in a few lines. -->

## Testing

- Automated: <!-- commands run and results -->
- Live / smoke test: <!-- guide link and state: not run / passed (date) / findings -->

## Docs impact

<!-- Draft at status:in-review, correct after the developer's test. For each line: the knk-workspace file changed,
"follow-up" (goes into the Docs: <feature> documentation issue at merge) or "n/a". -->

- Spec / plan status:
- Architecture / API contract:
- Developer guide / README:
- Admin guide:
- Player guide:
- Install / production / runbook:
- Register, guides index, site/wiki:

## Admin steps for deploy (essential, before merge)

<!-- "None" if nothing. Plugin config.yml: added, renamed or removed keys and changed defaults, with the YAML to
paste (existing server configs never get new keys automatically). API settings/secrets, migrations, one-time
scripts, ports, seed changes. -->

- Plugin `config.yml`:
- API settings / secrets:
- Migrations / scripts / seed:

## Changelog

- [ ] Fragment knk-workspace `docs/changelog.d/<issue>-<slug>.md` on the feature's knk-workspace branch (player sentence first, then detail and admin steps; work finishing into `next`: entry in `docs/CHANGELOG.md`)
