# Modifications relative to Camunda Platform 7

This file satisfies section 4(b) of the Apache License, Version 2.0, which
requires that modified files carry prominent notices stating that they have
been changed.

## Upstream origin

| | |
|---|---|
| Upstream project | Camunda Platform 7 (Camunda 7 Community Edition) |
| Upstream version | 7.24.0 |
| Upstream source | https://github.com/camunda/camunda-bpm-platform |
| Upstream license | Apache License, Version 2.0 |
| Upstream copyright | Copyright 2013-2025 Camunda Services GmbH |

## Scope of modification

**All files in this repository that originate from Camunda Platform 7 must be
treated as modified relative to the upstream 7.24.0 sources.** The repository
is not a verbatim copy: only a subset of upstream modules was imported, the
directory layout was reorganized, the build was re-parented, and the imported
sources were migrated to a newer runtime baseline. Individual files retain
their original Camunda copyright and license headers as required by section
4(c) of the License.

## Changes

Relative to Camunda Platform 7.24.0, the imported sources were migrated to
Jakarta EE 11, Spring Framework 7 / Spring Boot 4 and Jackson 3; upstream
modules and components not required by this project were removed; and security
and static-analysis fixes were applied.
