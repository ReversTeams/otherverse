"""Convert Forge TickEvent / LivingTickEvent handlers to NeoForge 21.1 tick events."""
import re, sys
from pathlib import Path

CLS = {
    "ClientTickEvent": ("ClientTickEvent", "net.neoforged.neoforge.client.event.ClientTickEvent"),
    "PlayerTickEvent": ("PlayerTickEvent", "net.neoforged.neoforge.event.tick.PlayerTickEvent"),
    "ServerTickEvent": ("ServerTickEvent", "net.neoforged.neoforge.event.tick.ServerTickEvent"),
    "LevelTickEvent": ("LevelTickEvent", "net.neoforged.neoforge.event.tick.LevelTickEvent"),
    "RenderTickEvent": ("RenderFrameEvent", "net.neoforged.neoforge.client.event.RenderFrameEvent"),
}
SIG = re.compile(r"(public\s+static\s+void\s+\w+\(\s*)(?:TickEvent\.)?(ClientTickEvent|PlayerTickEvent|ServerTickEvent|LevelTickEvent|RenderTickEvent)(\s+(\w+)\s*\)\s*\{)")
LIVING = re.compile(r"(public\s+static\s+void\s+\w+\(\s*)(?:LivingEvent\.)?LivingTickEvent(\s+(\w+)\s*\)\s*\{)")

def body_end(s, open_brace):
    d = 0
    for i in range(open_brace, len(s)):
        if s[i] == "{": d += 1
        elif s[i] == "}":
            d -= 1
            if d == 0: return i
    raise ValueError

def phase_of(body, var):
    """Return (phase, new_body). phase in {'Pre','Post',None}."""
    ph = rf"{var}\.phase"
    END = r"(?:TickEvent\.)?Phase\.END"
    START = r"(?:TickEvent\.)?Phase\.START"
    pats = [
        (rf"{ph}\s*==\s*{END}", "Pre"), (rf"{ph}\s*!=\s*{START}", "Pre"),
        (rf"{ph}\s*!=\s*{END}", "Post"), (rf"{ph}\s*==\s*{START}", "Post"),
    ]
    for p, phase in pats:
        # whole statement: if (<cond>) return;
        m = re.search(rf"\n[ \t]*if\s*\(\s*{p}\s*\)\s*return\s*;[ \t]*", body)
        if m:
            return phase, body[:m.start()] + body[m.end():]
        # combined: if (<cond> || rest) return;
        m = re.search(rf"if\s*\(\s*{p}\s*\|\|\s*", body)
        if m:
            return phase, body[:m.start()] + "if (" + body[m.end():]
    return None, body

def convert(s):
    imports = set()
    out, pos = [], 0
    for m in SIG.finditer(s):
        pass
    i = 0
    while True:
        m = SIG.search(s, i)
        if not m: break
        kind = m.group(2); var = m.group(4)
        ob = m.end() - 1
        be = body_end(s, ob)
        body = s[ob:be + 1]
        phase, body = phase_of(body, var)
        if phase is None:
            phase = "Post"  # handler ran on both phases in Forge; Post keeps it once per tick
            body = body.replace("{", "{\n        // NOTE(port): ran on both tick phases in 1.20.1; now once (Post)", 1)
        name, imp = CLS[kind]
        imports.add(imp)
        body = re.sub(rf"\b{var}\.player\b", f"{var}.getEntity()", body)
        body = re.sub(rf"\b{var}\.level\b", f"{var}.getLevel()", body)
        body = re.sub(rf"\b{var}\.side\.isServer\(\)", "true", body)
        newsig = f"{m.group(1)}{name}.{phase}{m.group(3)}"
        s = s[:m.start()] + newsig[:-1] + body + s[be + 1:]
        i = m.start() + len(newsig)
    while True:
        m = LIVING.search(s, 0)
        if not m: break
        var = m.group(3)
        ob = m.end() - 1
        be = body_end(s, ob)
        body = s[ob:be + 1]
        body = re.sub(rf"\b{var}\.getEntity\(\)", f"((LivingEntity) {var}.getEntity())", body)
        body = body.replace("{", "{\n        if (!(" + var + ".getEntity() instanceof LivingEntity)) return;", 1)
        s = s[:m.start()] + f"{m.group(1)}EntityTickEvent.Pre{m.group(2)[:-1]}" + body + s[be + 1:]
        imports.add("net.neoforged.neoforge.event.tick.EntityTickEvent")
        imports.add("net.minecraft.world.entity.LivingEntity")
    if imports:
        s = re.sub(r"import net\.neoforged\.neoforge\.event\.TickEvent(\.\w+)*;\n", "", s)
        s = re.sub(r"import net\.neoforged\.neoforge\.event\.TickEvent\.\*;\n", "", s)
        s = s.replace("import static net.neoforged.neoforge.event.TickEvent.*;\n", "")
        for imp in sorted(imports):
            if f"import {imp};" not in s:
                s = re.sub(r"(package [^;]+;\n)", rf"\1import {imp};\n", s, count=1)
    return s

for f in Path(sys.argv[1]).rglob("*.java"):
    t = f.read_text(encoding="utf-8")
    n = convert(t)
    if n != t:
        f.write_text(n, encoding="utf-8")
        print("converted", f.name)
