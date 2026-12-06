#!/usr/bin/env python3
"""Check that relative Markdown links point to existing files.

Usage:
    python3 scripts/check-md-links.py [paths...]
    python3 scripts/check-md-links.py --self-test

External URLs, anchors, inline code, and fenced code are ignored. The command
exits non-zero when a relative link points to a missing path.

Limitations: file existence only. Fragments are not resolved, and HTML links
are not checked; only Markdown inline links, images, and reference definitions.
"""

import os
import re
import subprocess
import sys
import tempfile
import urllib.parse

REPO_ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
SKIP_DIRS = {".git", "target", "build", "node_modules", "out"}

INLINE_LINK = re.compile(r"!?\[[^\]]*\]\(\s*<?([^)\s>]+)>?(?:\s+[^)]*)?\)")
REFERENCE_DEF = re.compile(r"^\s*\[[^\]]+\]:\s*<?([^\s>]+)>?(?:\s+.*)?$")
INLINE_CODE = re.compile(r"`+[^`]*`+")
SCHEME = re.compile(r"^[a-zA-Z][a-zA-Z0-9+.-]*:")


def markdown_files(args):
    if args:
        files = []
        for arg in args:
            if os.path.isdir(arg):
                files.extend(_walk(arg))
            else:
                files.append(arg)
        return files
    try:
        output = subprocess.check_output(
            [
                "git",
                "-C",
                REPO_ROOT,
                "ls-files",
                "--cached",
                "--others",
                "--exclude-standard",
                "--",
                "*.md",
            ],
            stderr=subprocess.DEVNULL,
        )
        paths = [line for line in output.decode().splitlines() if line.strip()]
        if paths:
            return [os.path.join(REPO_ROOT, path) for path in paths]
    except (OSError, subprocess.CalledProcessError):
        pass
    return _walk(REPO_ROOT)


def _walk(root):
    found = []
    for dirpath, dirnames, filenames in os.walk(root):
        dirnames[:] = [name for name in dirnames if name not in SKIP_DIRS]
        for name in filenames:
            if name.endswith(".md"):
                found.append(os.path.join(dirpath, name))
    return sorted(found)


def strip_code(lines):
    cleaned = []
    fence = None
    for line in lines:
        stripped = line.lstrip()
        marker = stripped[:3]
        if fence is None and marker in ("```", "~~~"):
            fence = marker
            cleaned.append("")
            continue
        if fence is not None:
            if stripped.startswith(fence):
                fence = None
            cleaned.append("")
            continue
        cleaned.append(INLINE_CODE.sub("", line))
    return cleaned


def extract_targets(text):
    for match in INLINE_LINK.finditer(text):
        yield match.group(1)
    for match in REFERENCE_DEF.finditer(text):
        yield match.group(1)


def is_external(target):
    return bool(SCHEME.match(target)) or target.startswith("//")


def resolve(md_path, target):
    target = target.split("#", 1)[0].split("?", 1)[0]
    if not target:
        return None
    target = urllib.parse.unquote(target)
    if target.startswith("/"):
        return os.path.normpath(os.path.join(REPO_ROOT, target.lstrip("/")))
    return os.path.normpath(os.path.join(os.path.dirname(md_path), target))


def check_file(md_path):
    try:
        with open(md_path, "r", encoding="utf-8") as handle:
            lines = handle.readlines()
    except OSError as error:
        return ["%s: cannot read: %s" % (md_path, error)]
    problems = []
    for number, line in enumerate(strip_code(lines), start=1):
        for target in extract_targets(line):
            if is_external(target) or target.startswith("#"):
                continue
            path = resolve(md_path, target)
            if path is None:
                continue
            if not os.path.exists(path):
                problems.append(
                    "%s:%d: broken link -> %s"
                    % (os.path.relpath(md_path, REPO_ROOT), number, target)
                )
    return problems


def run(files):
    problems = []
    for md_path in files:
        problems.extend(check_file(md_path))
    for problem in problems:
        print(problem)
    if problems:
        print("\n%d broken link(s)" % len(problems))
        return 1
    print("All Markdown links resolve (%d file(s))" % len(files))
    return 0


def self_test():
    with tempfile.TemporaryDirectory() as tmp:

        def write(name, text):
            path = os.path.join(tmp, name)
            with open(path, "w", encoding="utf-8") as handle:
                handle.write(text)
            return path

        write("exists.md", "ok\n")
        good = write(
            "good.md",
            "[a](exists.md)\n[ext](https://example.com)\n[anchor](#top)\n",
        )
        bad = write("bad.md", "[a](missing.md)\n")
        reference = write("ref.md", "[a]: missing.md\n")
        fenced = write("fenced.md", "```\n[a](missing.md)\n```\n")
        inline = write("inline.md", "Use `[a](missing.md)` here.\n")

        assert check_file(good) == [], check_file(good)
        assert len(check_file(bad)) == 1, check_file(bad)
        assert len(check_file(reference)) == 1, check_file(reference)
        assert check_file(fenced) == [], check_file(fenced)
        assert check_file(inline) == [], check_file(inline)
    print("Self-test passed")
    return 0


def main(argv):
    args = argv[1:]
    if "--self-test" in args:
        return self_test()
    files = markdown_files([arg for arg in args if arg != "--self-test"])
    return run(files)


if __name__ == "__main__":
    sys.exit(main(sys.argv))
