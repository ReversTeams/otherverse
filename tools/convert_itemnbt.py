"""Rewrite ItemStack NBT calls to ItemData helper calls.

  X.getTag()                 -> ItemData.getTag(X)
  X.getOrCreateTag()         -> ItemData.getOrCreateTag(X)
  X.hasTag()                 -> ItemData.hasTag(X)
  X.setTag(t)                -> ItemData.setTag(X, t)
  X.getTagElement(k)         -> ItemData.getTagElement(X, k)
  X.getOrCreateTagElement(k) -> ItemData.getOrCreateTagElement(X, k)
  X.removeTagKey(k)          -> ItemData.removeTagKey(X, k)

X is found by scanning backwards over a Java expression (identifiers, dots, balanced
parens/brackets, generic method calls). Usage: python3 convert_itemnbt.py src/main/java
"""
import re, sys
from pathlib import Path

METHODS = ["getOrCreateTagElement", "getTagElement", "getOrCreateTag", "getTag", "hasTag", "setTag", "removeTagKey"]
pat = re.compile(r"\.(" + "|".join(METHODS) + r")\(")

def receiver_start(s, end):
    """s[end] is the '.' before the method; return start index of the receiver expression."""
    i = end - 1
    while True:
        # skip whitespace
        while i >= 0 and s[i] in " \t\r\n":
            i -= 1
        if i < 0:
            return 0
        c = s[i]
        if c in ")]":
            open_c = "(" if c == ")" else "["
            depth = 0
            while i >= 0:
                if s[i] in ")]":
                    depth += 1
                elif s[i] in "([":
                    depth -= 1
                    if depth == 0:
                        break
                i -= 1
            i -= 1
            # method name / generic args before '('
            while i >= 0 and s[i] in " \t":
                i -= 1
            if i >= 0 and s[i] == ">":  # generic like .<T>foo( - rare, skip
                pass
            j = i
            while j >= 0 and (s[j].isalnum() or s[j] in "_$"):
                j -= 1
            i = j
        elif c.isalnum() or c in "_$":
            j = i
            while j >= 0 and (s[j].isalnum() or s[j] in "_$"):
                j -= 1
            i = j
        else:
            return i + 1
        # continue across a '.' to the previous segment
        k = i
        while k >= 0 and s[k] in " \t\r\n":
            k -= 1
        if k >= 0 and s[k] == "." and not (k > 0 and s[k - 1] == "."):
            i = k - 1
            continue
        # "new Foo(...)" or a cast prefix stops here
        word_end = k
        start = i + 1
        # include `new ` keyword if expression is new X(...)
        m = re.search(r"new\s+$", s[max(0, start - 10):start])
        if m:
            start = start - (len(m.group(0)))
        return start

def find_close(s, open_idx):
    depth = 0
    i = open_idx
    while i < len(s):
        ch = s[i]
        if ch == '"':
            i += 1
            while s[i] != '"':
                if s[i] == "\\":
                    i += 1
                i += 1
        elif ch == "(":
            depth += 1
        elif ch == ")":
            depth -= 1
            if depth == 0:
                return i
        i += 1
    raise ValueError("unbalanced")

def convert(src):
    count = 0
    while True:
        m = None
        for mm in pat.finditer(src):
            # skip our own helper calls and CompoundTag-ish receivers
            st = receiver_start(src, mm.start())
            recv = src[st:mm.start()].strip()
            if recv in ("ItemData", "super", "this", "pkt", "packet") or recv == "":
                continue
            m = (mm, st, recv)
            break
        if not m:
            return src, count
        mm, st, recv = m
        name = mm.group(1)
        open_idx = mm.end() - 1
        close = find_close(src, open_idx)
        args = src[open_idx + 1:close].strip()
        new = f"ItemData.{name}({recv}{', ' + args if args else ''})"
        src = src[:st] + new + src[close + 1:]
        count += 1

root = Path(sys.argv[1])
total = 0
for f in root.rglob("*.java"):
    if f.name == "ItemData.java":
        continue
    t = f.read_text(encoding="utf-8")
    new, n = convert(t)
    if n:
        if "import com.shermansplanet.otherverse.ItemData;" not in new and not new.startswith("package com.shermansplanet.otherverse;"):
            new = re.sub(r"(package [^;]+;\n)", r"\1import com.shermansplanet.otherverse.ItemData;\n", new, count=1)
        f.write_text(new, encoding="utf-8")
        total += n
        print(f"{n:4d}  {f.relative_to(root)}")
print("total", total)
