"""Genere les PDF des rapports (RAPPORT.md + annexe code source).

Usage : python tools/build_reports.py
Dependances : markdown, xhtml2pdf
"""

from __future__ import annotations

import html
import re
from pathlib import Path

import markdown
from xhtml2pdf import pisa

ROOT = Path(__file__).resolve().parent.parent

ITERATIONS = [
    {
        "dir": "iteration-1-jsp-jdbc",
        "title": "Iteration 1 - JSP + JDBC (modele 1)",
        "patterns": [
            "src/main/java/**/*.java",
            "src/main/resources/**/*.sql",
            "src/main/webapp/**/*.jsp",
            "src/main/webapp/WEB-INF/web.xml",
        ],
    },
    {
        "dir": "iteration-2-servlet-jsp-jdbc",
        "title": "Iteration 2 - Servlet + JSP + JDBC (modele 2)",
        "patterns": [
            "src/main/java/**/*.java",
            "src/main/resources/**/*.sql",
            "src/main/webapp/**/*.jsp",
            "src/main/webapp/WEB-INF/web.xml",
        ],
    },
    {
        "dir": "iteration-3-jsf-jdbc",
        "title": "Iteration 3 - JSF + JDBC",
        "patterns": [
            "src/main/java/**/*.java",
            "src/main/resources/**/*.sql",
            "src/main/resources/messages*.properties",
            "src/main/webapp/**/*.xhtml",
            "src/main/webapp/WEB-INF/*.xml",
        ],
    },
    {
        "dir": "iteration-4-jsf-jpa",
        "title": "Iteration 4 - JSF + JPA",
        "patterns": [
            "src/main/java/**/*.java",
            "src/main/resources/META-INF/persistence.xml",
            "src/main/resources/messages*.properties",
            "src/main/webapp/**/*.xhtml",
            "src/main/webapp/WEB-INF/*.xml",
        ],
    },
    {
        "dir": "iteration-5-spring-boot",
        "title": "Iteration 5 - Spring Boot",
        "patterns": [
            "src/main/java/**/*.java",
            "src/main/resources/application.properties",
            "src/main/resources/templates/**/*.html",
        ],
    },
]

CSS = """
@page { size: A4; margin: 1.7cm 1.6cm 1.7cm 1.6cm; }
body { font-family: Helvetica, sans-serif; font-size: 9.5pt; color: #172033;
       line-height: 1.42; }
h1 { font-size: 19pt; color: #193f9f; margin: 0 0 10px 0; }
h2 { font-size: 13pt; color: #193f9f; margin: 16px 0 6px 0;
     border-bottom: 1px solid #dbe2f0; padding-bottom: 3px; }
h3 { font-size: 11pt; color: #2455d6; margin: 12px 0 4px 0; }
p { margin: 4px 0 6px 0; text-align: justify; }
ul, ol { margin: 4px 0 8px 16px; padding: 0; }
li { margin: 2px 0; }
table { width: 100%; border-collapse: collapse; margin: 8px 0 10px 0;
        font-size: 8.6pt; }
th { background: #eef2ff; color: #193f9f; font-weight: bold; }
th, td { border: 1px solid #c9d3e6; padding: 4px 5px; vertical-align: top;
         text-align: left; }
pre { font-family: Courier, monospace; font-size: 7.1pt; line-height: 1.25;
      background: #f7f9ff; border: 1px solid #dbe2f0; padding: 6px;
      white-space: pre-wrap; word-wrap: break-word; margin: 4px 0 12px 0; }
code { font-family: Courier, monospace; font-size: 8.2pt; }
blockquote { margin: 6px 0; padding: 6px 10px; background: #fff8e6;
             border-left: 3px solid #e0a800; }
.cover { text-align: center; margin-top: 6cm; }
.cover .kicker { font-size: 12pt; color: #64708a; letter-spacing: 2px; }
.cover .title { font-size: 24pt; color: #193f9f; font-weight: bold;
                margin: 18px 0 8px 0; }
.cover .subtitle { font-size: 12pt; color: #172033; }
.cover .meta { margin-top: 40px; font-size: 10pt; color: #64708a; }
.annex-intro { page-break-before: always; }
.file-title { font-size: 9.5pt; color: #2455d6; margin: 14px 0 3px 0;
              font-family: Courier, monospace; }
"""


def read(path: Path) -> str:
    return path.read_text(encoding="utf-8", errors="replace")


BOX_TRANSLATION = str.maketrans({
    "┌": "+", "┐": "+", "└": "+", "┘": "+",
    "├": "+", "┤": "+", "┬": "+", "┴": "+", "┼": "+",
    "─": "-", "│": "|", "▼": "v", "▲": "^", "►": ">",
    "→": "->", "←": "<-", "↔": "<->", "…": "...",
    "↓": "v", "↑": "^", "↘": "\\", "↙": "/", "↗": "/", "↖": "\\",
    "◄": "<",
})


def md_to_html(text: str) -> str:
    # Les polices PDF standard ne couvrent pas les caracteres de cadre :
    # on les remplace par leurs equivalents ASCII.
    text = text.translate(BOX_TRANSLATION)
    # Retire le premier titre (repris dans la page de garde).
    text = re.sub(r"\A\s*#\s+.*\n", "", text, count=1)
    return markdown.markdown(text, extensions=["tables", "fenced_code", "sane_lists"])


def collect_files(project: Path, patterns: list[str]) -> list[Path]:
    files: set[Path] = set()
    for pattern in patterns:
        files.update(p for p in project.glob(pattern) if p.is_file())
    return sorted(files, key=lambda p: p.relative_to(project).as_posix().lower())


def annex_html(project: Path, patterns: list[str]) -> str:
    parts = ['<h2 class="annex-intro">Annexe - code source</h2>',
             "<p>Fichiers principaux de l'iteration (les tests et les feuilles "
             "de style sont fournis dans le projet).</p>"]
    for path in collect_files(project, patterns):
        rel = path.relative_to(project).as_posix()
        parts.append(f'<div class="file-title">{html.escape(rel)}</div>')
        parts.append(f"<pre>{html.escape(read(path))}</pre>")
    return "\n".join(parts)


def build(project: Path, title: str, patterns: list[str], md_name: str,
          pdf_name: str, cover_label: str) -> None:
    source = project / md_name
    if not source.exists():
        print(f"[skip] {source} absent")
        return

    body = md_to_html(read(source))
    annex = annex_html(project, patterns) if patterns else ""
    document = f"""<!DOCTYPE html>
<html lang="fr"><head><meta charset="utf-8"><style>{CSS}</style></head>
<body>
<div class="cover">
  <div class="kicker">PROJET FAE 2026</div>
  <div class="title">Support technique Hotline</div>
  <div class="subtitle">{html.escape(cover_label)}</div>
  <div class="meta">Application Jakarta EE - rapport d'iteration<br/>
  Date limite de depot : 15 decembre 2026</div>
</div>
<div style="page-break-before: always;"></div>
{body}
{annex}
</body></html>"""

    target = project / pdf_name
    with target.open("wb") as out:
        result = pisa.CreatePDF(src=document, dest=out, encoding="utf-8")
    if result.err:
        print(f"[erreur] {target} ({result.err} erreurs)")
    else:
        print(f"[ok] {target.relative_to(ROOT)} "
              f"({target.stat().st_size // 1024} Ko)")


def main() -> None:
    for item in ITERATIONS:
        project = ROOT / item["dir"]
        build(project, item["title"], item["patterns"], "RAPPORT.md",
              "RAPPORT.pdf", item["title"])

    build(ROOT, "Synthese", [], "RAPPORT_SYNTHESE.md",
          "RAPPORT_SYNTHESE.pdf", "Synthese comparative des cinq iterations")


if __name__ == "__main__":
    main()
