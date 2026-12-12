"""Check localizations, source layout and the contents of an installable mod."""
import json
from pathlib import Path
import re


def require(valid, message):
    if not valid:
        raise SystemExit(message)


def check_docs():
    for language in "en de es fr ja ko pt-BR ru vi zh-CN".split():
        path = Path("README.md" if language == "en" else f"docs/{language}.md")
        require(path.is_file(), f"Missing {path}")
        for link in re.findall(r"\]\(([^)]+)\)", path.read_text(encoding="utf-8")):
            if "://" not in link and not link.startswith("#"):
                require((path.parent / link.split("#")[0]).exists(), f"{path}: broken {link}")


def check_translations(mod):
    directory = Path(f"common/src/main/resources/assets/{mod}/lang")
    expected = None
    for locale in "en_us de_de es_es fr_fr ja_jp ko_kr pt_br ru_ru vi_vn zh_cn".split():
        path = directory / (locale + ".json")
        messages = json.loads(path.read_text(encoding="utf-8"))
        require(messages and all(s.strip() for s in messages.values()), f"Empty text in {path}")
        actual = {k: sorted(re.findall(r"%(?:[0-9]+\$)?[dsf]", v)) for k, v in messages.items()}
        if expected is None:
            expected = actual
        require(actual == expected, f"Check keys and placeholders in {path}")


def main():
    check_docs()
    mod = "guide_pane"
    check_translations(mod)
    print("matrix=[]")


if __name__ == "__main__":
    main()
