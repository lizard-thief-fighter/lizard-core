import argparse
import json
import os
import pathlib
import re
import sys

NS = "lizardcore"
errors: list[str] = []


def err(msg: str) -> None:
    errors.append(msg)


DP = "src/main/resources/data"
STRICT_JSON = [DP]


def load_json_files(root: pathlib.Path) -> dict[pathlib.Path, object]:
    parsed = {}
    for o in STRICT_JSON:
        base = root / o
        if base.is_file():
            continue
        for p in base.rglob("*"):
            if p.suffix in (".json", ".mcmeta") and p.is_file():
                try:
                    parsed[p] = json.loads(p.read_text(encoding="utf-8-sig"))
                except (json.JSONDecodeError, UnicodeDecodeError) as e:
                    err(f"{p.relative_to(root)}: invalid JSON ({e})")
    return parsed


def defined_ids(dp_root: pathlib.Path) -> tuple[set[str], set[str], set[str]]:
    anything, tags, functions = set(), set(), set()
    for p in dp_root.glob(f"{NS}/**/*"):
        if not p.is_file():
            continue
        parts = p.relative_to(dp_root).parts[1:]
        stem = "/".join(parts).rsplit(".", 1)[0].split("/")
        for k in range(1, len(stem)):
            anything.add("/".join(stem[k:]))
        if stem[0] == "tags":
            for k in range(2, len(stem)):
                tags.add("/".join(stem[k:]))
        if stem[0] == "function":
            functions.add("/".join(stem[1:]))
    return anything, tags, functions


CODE_IDS = {"remove_drops", "feature", "tool_handle", "bread_slice", "prospecting_kit", "tuning_fork", "toolbelt", "mud_cob", "mud_brick", "firestarter", "rubber", "cinnabar"}

REF = re.compile(rf"^(#?){NS}:([a-z0-9_./-]+)$")


def walk(node, path, parent, out):
    if isinstance(node, dict):
        for k, v in node.items():
            walk(v, path + [k], node, out)
    elif isinstance(node, list):
        for v in node:
            walk(v, path, parent, out)
    elif isinstance(node, str):
        out.append((node, path, parent))


def check_references(root: pathlib.Path, parsed: dict) -> None:
    dp_root = root / DP
    anything, tags, functions = defined_ids(dp_root)
    for p, data in parsed.items():
        if dp_root not in p.parents:
            continue
        strings = []
        walk(data, [], None, strings)
        for s, path, parent in strings:
            m = REF.match(s)
            if not m:
                continue
            is_tag, rid = m.group(1) == "#", m.group(2)
            if not is_tag and rid in CODE_IDS:
                continue
            if path and path[-1] == "id" and isinstance(parent, dict) and "attribute" in parent:
                continue
            if "tags" in p.parts and p.parts[p.parts.index("tags") + 1] == "function":
                continue
            ok = rid in tags if is_tag else rid in anything
            if not ok:
                err(f"{p.relative_to(root)}: unresolved reference {s}")


FUNC_CALL = re.compile(r"\bfunction (#?)([a-z0-9_.-]+):([a-z0-9_./-]+)")


def check_functions(root: pathlib.Path, parsed: dict) -> None:
    dp_root = root / DP
    defined = set()
    for p in dp_root.glob("*/function/**/*.mcfunction"):
        parts = p.relative_to(dp_root).parts
        defined.add(f"{parts[0]}:{'/'.join(parts[2:])[:-len('.mcfunction')]}")
    checked_ns = {d.split(":")[0] for d in defined}

    def missing(fid: str) -> bool:
        return fid.split(":")[0] in checked_ns and fid not in defined

    for p, data in parsed.items():
        if dp_root not in p.parents or "tags" not in p.parts:
            continue
        if p.parts[p.parts.index("tags") + 1] != "function" or not isinstance(data, dict):
            continue
        for v in data.get("values", []):
            fid, required = (v, True) if isinstance(v, str) else (v.get("id", ""), v.get("required", True))
            if required and not fid.startswith("#") and missing(fid):
                err(f"{p.relative_to(root)}: function tag lists missing function {fid}")
    for p in dp_root.glob("*/function/**/*.mcfunction"):
        for n, line in enumerate(p.read_text().splitlines(), 1):
            for is_tag, ns, path in FUNC_CALL.findall(line):
                if not is_tag and missing(f"{ns}:{path}"):
                    err(f"{p.relative_to(root)}:{n}: calls missing function {ns}:{path}")


def main() -> int:
    ap = argparse.ArgumentParser()
    ap.add_argument("--root", default=".")
    a = ap.parse_args()
    root = pathlib.Path(a.root).resolve()
    parsed = load_json_files(root)
    check_references(root, parsed)
    check_functions(root, parsed)
    prefix = "::error::" if os.environ.get("GITHUB_ACTIONS") == "true" else "ERROR: "
    for e in errors:
        print(f"{prefix}{e}")
    print(f"{len(parsed)} JSON files parsed; {len(errors)} errors")
    return 1 if errors else 0


if __name__ == "__main__":
    sys.exit(main())
