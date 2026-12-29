#!/usr/bin/env python3
"""Static invariants for Feria: API floor, Java 6 floor, budgets and language."""

import os
import re
import sys
import zipfile

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
BASE_DIR = os.path.join(ROOT, "app", "src", "base", "java")
CAP_DIR = os.path.join(ROOT, "app", "src", "capability", "java")
TEST_DIR = os.path.join(ROOT, "app", "src", "test", "java")

FORBIDDEN_ALL = [
    (r"\bandroidx\.", "AndroidX is forbidden"),
    (r"\bandroid\.support\.", "support library is forbidden"),
    (r"\bkotlin\.", "Kotlin is forbidden"),
    (r"\bjava\.nio\.", "java.nio is not in the API 4 core library"),
    (r"\bjava\.time\.", "java.time is not in the API 4 core library"),
    (r"\bjava\.util\.Objects\b", "Objects requires API 19"),
    (r"\bSystem\.gc\s*\(", "System.gc() is forbidden"),
    (r"\b(?:ghp|github_pat)_[A-Za-z0-9_]+", "possible token in source"),
    (r"BEGIN (?:RSA |EC |OPENSSH )?PRIVATE KEY", "possible private key"),
]
FORBIDDEN_JAVA6 = [
    (r"->\s*\{", "lambda requires Java 8 syntax"),
    (r"::\s*[a-zA-Z]", "method reference requires Java 8 syntax"),
    (r"\btry\s*\([^)]*\)\s*\{", "try-with-resources requires Java 7 syntax"),
    (r"\bcatch\s*\([^)]*\|[^)]*\)", "multi-catch requires Java 7 syntax"),
    (r"<\s*>\s*\(", "diamond operator requires Java 7 syntax"),
]
FORBIDDEN_BASE = [
    (r"\bimport\s+android\.app\.ActivityManager\b", "ActivityManager is post-API-4; use reflection"),
    (r"\bimport\s+android\.webkit\.CookieManager\b", "CookieManager belongs in capability"),
    (r"\bnew\s+(?:ArrayList|HashMap|HashSet|ConcurrentHashMap)\b",
     "unbounded collections are forbidden in base"),
]
FORBIDDEN_BASE_CODE = [
    (r"\bferia\.capability\.", "capability classes must be loaded by string name only"),
]


def collect_java():
    found = []
    for directory in (BASE_DIR, CAP_DIR, TEST_DIR):
        if not os.path.isdir(directory):
            continue
        for dirpath, _, filenames in os.walk(directory):
            for name in sorted(filenames):
                if name.endswith(".java"):
                    found.append(os.path.join(dirpath, name))
    return found


def check_method_length(path, lines):
    """Approximate method length by brace depth at column-0 declaration lines."""
    depth = 0
    start = 0
    for index, line in enumerate(lines, 1):
        stripped = line.strip()
        if depth == 1 and ("(" in stripped and ")" in stripped
                           and "class " not in stripped
                           and "interface " not in stripped
                           and "enum " not in stripped):
            start = index
        opens = line.count("{")
        closes = line.count("}")
        if depth == 1 and opens > closes and start and index - start > 50:
            print("FAIL %s: method starting at line %d exceeds 50 lines" % (path, start))
            return False
        depth += opens - closes
    return True


def strip_comments(text):
    text = re.sub(r"/\*.*?\*/", "", text, flags=re.S)
    return re.sub(r"//[^\n]*", "", text)


def check_sources():
    errors = 0
    for path in collect_java():
        text = open(path, encoding="utf-8").read()
        code = strip_comments(text)
        lines = text.splitlines()
        is_base = BASE_DIR in path
        patterns = list(FORBIDDEN_ALL) + list(FORBIDDEN_JAVA6)
        if is_base:
            patterns += FORBIDDEN_BASE
        for pattern, reason in patterns:
            if re.search(pattern, code):
                print("FAIL %s: %s" % (os.path.relpath(path, ROOT), reason))
                errors += 1
        if is_base:
            no_strings = re.sub(r'"(?:[^"\\]|\\.)*"', '""', code)
            for pattern, reason in FORBIDDEN_BASE_CODE:
                if re.search(pattern, no_strings):
                    print("FAIL %s: %s" % (os.path.relpath(path, ROOT), reason))
                    errors += 1
        if not check_method_length(path, lines):
            errors += 1
    return errors


def check_english():
    """Repository prose is English; CJK belongs only in localized data files."""
    errors = 0
    for dirpath, dirnames, filenames in os.walk(ROOT):
        dirnames[:] = [d for d in dirnames if d not in (".git", ".build", "dist")]
        for name in filenames:
            if not name.endswith((".md", ".java", ".xml", ".sh", ".py", ".txt")):
                continue
            path = os.path.join(dirpath, name)
            text = open(path, encoding="utf-8", errors="ignore").read()
            if re.search(r"[\u3400-\u9fff]", text):
                print("FAIL %s: non-English prose in tracked text file" % os.path.relpath(path, ROOT))
                errors += 1
    return errors


def check_apk(apk_path):
    if not apk_path or not os.path.isfile(apk_path):
        return 0
    errors = 0
    size = os.path.getsize(apk_path)
    limit = 512 * 1024
    if size > limit:
        print("FAIL APK size %d bytes > %d bytes" % (size, limit))
        errors += 1
    else:
        print("APK size: %d bytes (limit %d)" % (size, limit))
    with zipfile.ZipFile(apk_path) as archive:
        names = archive.namelist()
        dex = [n for n in names if n == "classes.dex"]
        if len(dex) != 1 or any(n.startswith("classes") and n.endswith(".dex") for n in names if n != "classes.dex"):
            print("FAIL APK must contain exactly one classes.dex")
            errors += 1
        if any(n.startswith("lib/") for n in names):
            print("FAIL APK must not contain native libraries")
            errors += 1
        if any(n.startswith("assets/") for n in names):
            print("FAIL APK must not contain bundled assets")
            errors += 1
    return errors


def main():
    errors = check_sources() + check_english()
    errors += check_apk(sys.argv[1] if len(sys.argv) > 1 else None)
    if errors:
        print("Static checks: %d failure(s)" % errors)
        return 1
    print("Static checks: PASS (base API-4 floor patterns, Java 6 floor, English-only, budgets)")
    return 0


if __name__ == "__main__":
    sys.exit(main())
