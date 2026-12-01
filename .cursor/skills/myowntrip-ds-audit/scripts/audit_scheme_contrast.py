#!/usr/bin/env python3
"""WCAG 2.x contrast audit for M3 Schemes in docs/design-system/variables.json."""
from __future__ import annotations

import json
import sys
from pathlib import Path

ROOT = Path(__file__).resolve().parents[4]
VARIABLES = ROOT / "docs" / "design-system" / "variables.json"


def hex_to_rgb(h: str) -> tuple[int, int, int]:
    h = h.lstrip("#")[:6]
    return tuple(int(h[i : i + 2], 16) for i in (0, 2, 4))


def rel_luminance(r: int, g: int, b: int) -> float:
    def channel(c: int) -> float:
        c = c / 255
        return c / 12.92 if c <= 0.04045 else ((c + 0.055) / 1.055) ** 2.4

    return 0.2126 * channel(r) + 0.7152 * channel(g) + 0.0722 * channel(b)


def contrast_ratio(bg: str, fg: str) -> float:
    l1, l2 = rel_luminance(*hex_to_rgb(bg)), rel_luminance(*hex_to_rgb(fg))
    lighter, darker = max(l1, l2), min(l1, l2)
    return (lighter + 0.05) / (darker + 0.05)


def load_schemes(mode_name: str) -> tuple[dict[str, str], dict[str, str]]:
    data = json.loads(VARIABLES.read_text(encoding="utf-8"))
    m3 = next(c for c in data["collections"] if c["name"] == "M3")
    mode = next(m for m in m3["modes"] if m["name"] == mode_name)
    schemes: dict[str, str] = {}
    for v in mode["variables"]:
        if v["name"].startswith("Schemes/") and not v.get("isAlias") and v.get("type") == "color":
            schemes[v["name"].replace("Schemes/", "")] = v["value"].lower()
    extended: dict[str, str] = {}
    for v in mode["variables"]:
        if v["name"].startswith("Extended Colors/") and not v.get("isAlias") and v.get("type") == "color":
            extended[v["name"].replace("Extended Colors/", "")] = v["value"].lower()
    return schemes, extended


PAIRS = [
    ("Primary", "On Primary", False),
    ("Primary Container", "On Primary Container", False),
    ("Secondary", "On Secondary", False),
    ("Secondary Container", "On Secondary Container", False),
    ("Tertiary", "On Tertiary", False),
    ("Tertiary Container", "On Tertiary Container", False),
    ("Error", "On Error", False),
    ("Error Container", "On Error Container", False),
    ("Background", "On Background", False),
    ("Surface", "On Surface", False),
    ("Surface Variant", "On Surface Variant", False),
    ("Surface Container", "On Surface", False),
    ("Inverse Surface", "Inverse On Surface", False),
    ("Outline", "Surface", True),
    ("Outline Variant", "Surface", True),
]

EXTRA = [
    ("On Surface Variant", "Surface"),
    ("Primary", "Surface"),
    ("Tertiary", "Surface"),
    ("Error", "Surface"),
    ("On Surface Variant", "Surface Container"),
]


def grade_text(r: float) -> str:
    if r >= 7.0:
        return "AAA"
    if r >= 4.5:
        return "AA"
    if r >= 3.0:
        return "AA-large/UI"
    return "FAIL"


def main() -> int:
    if not VARIABLES.is_file():
        print(f"Missing {VARIABLES}", file=sys.stderr)
        return 1

    fails: list[str] = []
    for mode in ("Light", "Dark"):
        schemes, _extended = load_schemes(mode)
        print(f"\n=== {mode} (from variables.json) ===\n")
        print(f"{'Ratio':>6}  {'Grade':<12}  Pair")
        print("-" * 60)
        for bg, fg, ui in PAIRS:
            if bg not in schemes or fg not in schemes:
                continue
            r = contrast_ratio(schemes[bg], schemes[fg])
            g = grade_text(r)
            threshold = 3.0 if ui else 4.5
            ok = r >= threshold
            flag = "" if ok else "  <<"
            print(f"{r:6.2f}  {g:<12}  {fg} on {bg}{flag}")
            if not ok:
                fails.append(f"{mode}: {fg} on {bg} = {r:.2f}:1 (need {threshold}:1)")

        print("\n--- Uso frecuente (acentos sobre Surface) ---")
        for fg, bg in EXTRA:
            if fg not in schemes or bg not in schemes:
                continue
            r = contrast_ratio(schemes[bg], schemes[fg])
            g = grade_text(r)
            flag = "" if r >= 4.5 else "  <<"
            print(f"{r:6.2f}  {g:<12}  {fg} on {bg}{flag}")
            if r < 4.5:
                fails.append(f"{mode}: {fg} on {bg} = {r:.2f}:1 (accent/text)")

    print("\n=== Resumen ===")
    if fails:
        print(f"Pares por debajo del umbral: {len(fails)}")
        for line in fails:
            print(f"  - {line}")
        print(
            "\nNota: outlineVariant suele fallar 3:1 frente a surface (M3) — "
            "esperado para divisores; revisar solo si delimita controles."
        )
    else:
        print("Todos los pares auditados cumplen umbral.")
    return 0


if __name__ == "__main__":
    raise SystemExit(main())