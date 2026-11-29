# Truecaller-style blueprint implementation status

This document tracks the independent CallGuard implementation described in the
29 November 2026 product blueprint. It is not affiliated with or derived from
Truecaller's private source code, datasets, algorithms, or infrastructure.

## Implemented in this change

- Deterministic, on-device allow-first screening remains the source of truth.
- Explicit personal VIP/allow rules take priority over personal block rules.
- Unknown, invalid, hidden, or unsupported caller identity remains allowed.
- Screening decisions now carry a machine-readable source and confidence band:
  user allow, user block, regulatory series guard, or no match.
- India designated 140, 1600, and 1601 prefixes are recognized only for the
  India region. The series itself is not a spam verdict and cannot cause an
  automatic block or warning. A user's own exact device-local rule remains
  distinct from a shared or automatic classification.
- No community UCC report UI, bulk phonebook upload, private-person reverse
  lookup, or third-party spam-label scraping is introduced.

## Not implemented yet

### Identity layer
- Opt-in business enrollment and number-control verification.
- Verified business identity records with source, verification date, expiry,
  correction, dispute, and takedown states.
- Licensed public directory ingestion and provenance.

### Reputation layer
- Compliant UCC reporting through telecom-provider DLT submission and receipt.
- Human moderation, independent-evidence thresholds, anti-brigading controls,
  appeals, expiry, and regional eligibility.
- Signed, versioned regional snapshots with validation and rollback.

### User-facing workflows
- A dedicated caller detail card with source/confidence/last-verified labels.
- Manual reverse lookup limited to local contacts and verified business records.
- Correction and dispute flows.
- A clear local-only mode and a role-health onboarding status.

### Optional assistant
- Not part of the free local core. Any answering feature requires a carrier-
  supported forwarding route, a hosted telephony endpoint, caller disclosure,
  provider compatibility checks, retention controls, and a real usage budget.
- A normal Android app cannot assume access to both sides of ordinary cellular
  call audio. Do not advertise AI answering until a separately funded and
  validated telephony pilot exists.

## India and Android safety gates

- Do not label, filter, or automatically block designated 140/1600/1601 or
  other government-designated series as spam. A user-specific device choice
  remains separate and must be checked against current legal advice.
- Do not expose UCC reporting in India until reports are submitted through the
  access providers' DLT platform and acknowledgements are recorded.
- The screening callback must remain local and bounded. Never wait for a cloud
  lookup, model, database download, or remote reputation API before responding.
  On timeout, exception, missing data, or stale bundle, allow the call.
- Do not export users' contacts or incoming-call history into a shared identity
  database. A hash of a phone number is not anonymization.
- Do not claim Truecaller-equivalent identity coverage or a universal spam
  accuracy percentage without a lawful, representative, independently measured
  dataset.

## Release acceptance gates

1. JVM tests pass for rule precedence, designated-series guard, unknown caller
   fallback, number normalization, and storage failure behavior.
2. Physical-device testing covers at least two Android versions/OEMs, multiple
   carriers, dual SIM/eSIM where available, offline mode, process death, and
   permission revocation.
3. India telecom counsel reviews the designated-series and DLT reporting policy
   before any shared UCC reporting feature is enabled.
4. Business enrollment and reputation data have documented lawful sources,
   consent, correction, expiry, moderation, and deletion processes.
5. Production APK is signed with the existing app-signing key and verified
   against the previously distributed package certificate. Never rotate the
   key merely to get a build green.
6. Website APK and GitHub Release are published only from the verified signed
   release artifact. A CI debug APK is not a production update.

## Rollout order

A. Local caller identity and user-owned rules.
B. Opt-in verified business identity.
C. Compliant, reviewed shared reputation.
D. Separately funded carrier-forwarded assistant pilot.
E. Regional scale, licensing, audits, and operational funding.
