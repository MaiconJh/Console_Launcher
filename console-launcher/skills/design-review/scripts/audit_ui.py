#!/usr/bin/env python3
"""Audit Console Launcher UI sources against the project's invariants.

Checks (see references/audit-checks.md):
  1. zero mocks      - no TODO/FIXME/mock/placeholder, no fabricated app data
  2. zero literals   - no hex outside Theme.kt, no inline fontSize, no raw clickable,
                       no Modifier.shadow
  3. performance     - remembered bitmaps, keyed lists, no I/O in composables
  4. content hygiene - no emoji in UI strings

Usage:
    python3 skills/design-review/scripts/audit_ui.py [--root PATH] [--quiet]

Exit codes:
    0  clean
    1  violations found
    2  path error
"""

from __future__ import annotations

import argparse
import re
import sys
from dataclasses import dataclass
from pathlib import Path

THEME_FILE = "ui/theme/Theme.kt"
MODIFIERS_FILE = "ui/ConsoleModifiers.kt"
REPOSITORY_MARKERS = ("Repository.kt", "/data/")
# Files allowed to touch these APIs directly.
IO_ALLOWLIST = (
    "Repository.kt",
    "SystemController.kt",
    "SoundEngine.kt",
    "MainActivity.kt",
    "ColorExtractor.kt",  # wraps Palette in withContext(Dispatchers.Default)
)

MOCK_PATTERN = re.compile(r"\b(TODO|FIXME|XXX|HACK)\b|placeholder|mock\b|Mock\b|lorem ipsum", re.I)
FAKE_APP_PATTERN = re.compile(
    r'"(GTA|FIFA|Fortnite|Call of Duty|Minecraft|Zelda|Mario Kart|Cyberpunk)"', re.I
)
HEX_PATTERN = re.compile(r"Color\(0x[0-9A-Fa-f]{8}\)")
NAMED_COLOR_PATTERN = re.compile(r"\bColor\.(Red|Blue|Green|Gray|Yellow|Magenta|Cyan|DarkGray|LightGray)\b")
FONT_SIZE_PATTERN = re.compile(r"fontSize\s*=\s*\d")
RAW_CLICKABLE_PATTERN = re.compile(r"\.clickable\s*\(")
SHADOW_PATTERN = re.compile(r"\.shadow\s*\(")
IMAGE_BITMAP_PATTERN = re.compile(r"\.asImageBitmap\(\)")
LAZY_ITEMS_PATTERN = re.compile(r"\b(items|itemsIndexed)\s*\(")
KEY_PATTERN = re.compile(r"key\s*=")
EMOJI_PATTERN = re.compile(
    "[\U0001F300-\U0001FAFF\U00002600-\U000027BF\U0001F000-\U0001F0FF\U00002190-\U000021FF]"
)
IO_PATTERN = re.compile(r"packageManager|getApplicationInfo|DataStore|\.generate\(\)")


@dataclass
class Finding:
    rule: str
    path: str
    line: int
    message: str

    def render(self) -> str:
        return f"[{self.rule}] {self.path}:{self.line} - {self.message}"


class Auditor:
    def __init__(self, root: Path) -> None:
        self.root = root
        self.sources = root / "app" / "src" / "main" / "java"
        self.findings: list[Finding] = []

    # ---------------------------------------------------------------- helpers

    def kotlin_files(self) -> list[Path]:
        if not self.sources.is_dir():
            return []
        return sorted(self.sources.rglob("*.kt"))

    def relative(self, path: Path) -> str:
        try:
            return str(path.relative_to(self.sources))
        except ValueError:
            return path.name

    def add(self, rule: str, path: Path, line: int, message: str) -> None:
        self.findings.append(Finding(rule, self.relative(path), line, message))

    # ------------------------------------------------------------------ rules

    def check_mocks(self, path: Path, lines: list[str]) -> None:
        for index, text in enumerate(lines, start=1):
            if MOCK_PATTERN.search(text):
                self.add("mock", path, index, "placeholder or mock marker in source")
            if FAKE_APP_PATTERN.search(text):
                self.add("mock", path, index, "fabricated application name")

    def check_literals(self, path: Path, lines: list[str]) -> None:
        rel = self.relative(path)
        is_theme = rel.endswith(THEME_FILE)
        is_modifiers = rel.endswith(MODIFIERS_FILE)

        for index, text in enumerate(lines, start=1):
            if not is_theme and HEX_PATTERN.search(text):
                self.add("literal", path, index, f"hex color outside {THEME_FILE}")
            if NAMED_COLOR_PATTERN.search(text) and "copy(alpha" not in text:
                self.add("literal", path, index, "named Color without alpha overlay")
            if not is_theme and FONT_SIZE_PATTERN.search(text):
                self.add("literal", path, index, f"inline fontSize outside {THEME_FILE}")
            if not is_modifiers and RAW_CLICKABLE_PATTERN.search(text):
                self.add("interaction", path, index,
                         "raw clickable - gamepad A is not handled; use consoleClickable")
            if SHADOW_PATTERN.search(text):
                self.add("literal", path, index, "Modifier.shadow is banned")

    def check_performance(self, path: Path, lines: list[str], text: str) -> None:
        for index, line_text in enumerate(lines, start=1):
            if IMAGE_BITMAP_PATTERN.search(line_text) and "remember" not in line_text:
                self.add("perf", path, index,
                         "asImageBitmap() not wrapped in remember()")
            if LAZY_ITEMS_PATTERN.search(line_text) and not KEY_PATTERN.search(line_text):
                # A multi-line items(...) block may carry key= on a following line.
                window = "\n".join(lines[index - 1:index + 3])
                if not KEY_PATTERN.search(window):
                    self.add("perf", path, index, "lazy list items without a stable key")

        rel = self.relative(path)
        if any(marker in rel for marker in IO_ALLOWLIST):
            return
        for index, line_text in enumerate(lines, start=1):
            stripped = line_text.strip()
            if stripped.startswith("//") or stripped.startswith("*"):
                continue
            if IO_PATTERN.search(line_text) and "LaunchedEffect" not in line_text:
                self.add("perf", path, index,
                         "I/O API referenced outside a repository / LaunchedEffect")

    def check_content(self, path: Path, lines: list[str]) -> None:
        for index, text in enumerate(lines, start=1):
            stripped = text.strip()
            if stripped.startswith("//") or stripped.startswith("*"):
                continue
            if "\"" in text and EMOJI_PATTERN.search(text):
                self.add("content", path, index, "emoji in a UI string")

    # ------------------------------------------------------------------- run

    def run(self) -> list[Finding]:
        files = self.kotlin_files()
        for path in files:
            text = path.read_text(encoding="utf-8", errors="replace")
            lines = text.splitlines()
            self.check_mocks(path, lines)
            self.check_literals(path, lines)
            self.check_performance(path, lines, text)
            self.check_content(path, lines)
        return self.findings


def main() -> int:
    parser = argparse.ArgumentParser(description="Audit Console Launcher UI sources.")
    parser.add_argument("--root", default=None, help="project root (default: auto-detect)")
    parser.add_argument("--quiet", action="store_true", help="only print the summary")
    args = parser.parse_args()

    if args.root:
        root = Path(args.root).resolve()
    else:
        root = Path(__file__).resolve().parents[3]

    if not (root / "app" / "src" / "main").is_dir():
        print(f"error: no Android sources under {root}", file=sys.stderr)
        return 2

    auditor = Auditor(root)
    files = auditor.kotlin_files()
    findings = auditor.run()

    grouped: dict[str, list[Finding]] = {}
    for finding in findings:
        grouped.setdefault(finding.rule, []).append(finding)

    if not args.quiet:
        if findings:
            for rule in sorted(grouped):
                print(f"\n{rule.upper()} ({len(grouped[rule])})")
                for finding in grouped[rule]:
                    print(f"  {finding.render()}")
        else:
            print("No violations found.")

    print()
    print(f"Scanned {len(files)} Kotlin files under {root}")
    if findings:
        summary = ", ".join(f"{rule}: {len(items)}" for rule, items in sorted(grouped.items()))
        print(f"RESULT: FAIL ({len(findings)} findings) - {summary}")
        return 1

    print("RESULT: PASS")
    return 0


if __name__ == "__main__":
    sys.exit(main())
