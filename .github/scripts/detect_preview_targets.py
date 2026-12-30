#!/usr/bin/env python3
"""Map changed files to build targets for the PR preview workflow.

Outputs GitHub Actions step outputs describing which Gradle tasks to run and
which artifacts to build. Shared library and build configuration changes affect
all targets; version adapter changes affect only their loader/version targets.
"""

import json
import sys
from pathlib import Path

ROOT = Path(__file__).resolve().parents[2]
TARGETS_FILE = ROOT / "gradle" / "targets.json"

GLOBAL_FILES = {
    "build.gradle.kts",
    "settings.gradle.kts",
    "gradle.properties",
    "gradlew",
    "gradlew.bat",
}

IGNORED_FILES = {
    "README.md",
    "CHANGELOG.md",
    "LICENSE",
    "LICENSE.e4mc",
    ".gitignore",
    ".gitattributes",
    ".editorconfig",
}

IGNORED_PREFIXES = (
    ".github/FUNDING.yml",
    ".github/gallery/",
    "broker/",
    "retrolime/",
)

IGNORED_SUFFIXES = (
    ".md",
)

GLOBAL_PREFIXES = (
    "gradle/",
    ".github/scripts/",
    ".github/workflows/",
    "libs/",
)


def load_targets():
    with TARGETS_FILE.open(encoding="utf-8") as handle:
        return [(entry["minecraft"], entry["loader"]) for entry in json.load(handle)]


def select_targets(paths, all_targets):
    selected = set()
    all_set = set(all_targets)

    def add_all():
        selected.update(all_targets)

    def add_version(minecraft):
        selected.update(target for target in all_targets if target[0] == minecraft)

    for raw_path in paths:
        path = raw_path.strip().replace("\\", "/")
        if not path:
            continue

        if path == "__all__":
            add_all()
            continue

        if path in IGNORED_FILES or path.endswith(IGNORED_SUFFIXES):
            continue
        if any(path.startswith(prefix) for prefix in IGNORED_PREFIXES):
            continue

        if path in GLOBAL_FILES or any(path.startswith(prefix) for prefix in GLOBAL_PREFIXES):
            add_all()
            continue

        if path.startswith("versions/"):
            parts = path.split("/")
            if len(parts) < 2:
                continue
            minecraft = parts[1]
            if not any(target[0] == minecraft for target in all_targets):
                continue
            if len(parts) >= 3 and parts[2] == "shared":
                add_version(minecraft)
            elif len(parts) >= 3 and (minecraft, parts[2]) in all_set:
                selected.add((minecraft, parts[2]))
            else:
                # Unknown adapter file under a known version still affects all
                # loaders of that version.
                add_version(minecraft)
            continue

        # Unknown root-level files (for example README images) do not affect
        # build targets.

    return [target for target in all_targets if target in selected]


def mod_version():
    props = ROOT / "gradle.properties"
    if not props.exists():
        return ""
    for line in props.read_text(encoding="utf-8").splitlines():
        key, separator, value = line.partition("=")
        if separator and key.strip() == "mod_version":
            return value.strip()
    return ""


def main():
    paths = []
    if len(sys.argv) > 1:
        source = Path(sys.argv[1])
        if source.exists():
            paths = source.read_text(encoding="utf-8").splitlines()
    elif not sys.stdin.isatty():
        paths = sys.stdin.read().splitlines()

    all_targets = load_targets()
    selected = select_targets(paths, all_targets)

    target_list = ",".join(f"{minecraft}/{loader}" for minecraft, loader in selected)
    matrix = [{"minecraft": minecraft, "loader": loader} for minecraft, loader in selected]
    if not matrix:
        # Keep the Actions matrix non-empty when the job is skipped.
        matrix = [{"minecraft": "", "loader": ""}]

    has_targets = "true" if selected else "false"
    print(f"has_targets={has_targets}")
    print(f"target_list={target_list}")
    print(f"matrix_json={json.dumps(matrix, separators=(',', ':'))}")
    print(f"version={mod_version()}")


if __name__ == "__main__":
    main()
