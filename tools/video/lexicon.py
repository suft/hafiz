"""Pronunciation of the Arabic and Islamic terms of the narration (pronunciation.toml) and a detector for transliterated
Arabic words that have no entry there."""
import re
import tomllib
from pathlib import Path

ROOT = Path(__file__).resolve().parents[2]
TERMS = tomllib.loads((Path(__file__).with_name("pronunciation.toml")).read_text())

_KEYS = sorted(TERMS, key=len, reverse=True)
_TERM = re.compile(r"\b(" + "|".join(re.escape(k) for k in _KEYS) + r")(['’]s)?\b", re.I)
_LOOKUP = {k.lower(): v for k, v in TERMS.items()}


def render(text, mode):
    """`text` with every term spoken as `mode` says: "say" (respelling), "arabic" (Arabic script) or "ipa" (IPA
    wrapped as "/…/", for Eleven v4)."""
    def one(m):
        term, possessive = _LOOKUP[m.group(1).lower()], m.group(2)
        if mode == "say":
            return term["say"] + (possessive or "")
        if mode == "arabic":
            return term["ar"]
        if mode == "ipa":
            return '"/' + term["ipa"] + '/"' + (possessive or "")
        raise ValueError(f"unknown pronunciation mode {mode!r}")

    return _TERM.sub(one, text)


def _surah_names():
    src = (ROOT / "app/src/main/java/suft/android/hafiz/domain/SurahNames.kt").read_text()
    block = re.search(r"val transliterated: List<String> = listOf\((.*?)\n    \)", src, re.S)
    return re.findall(r'"([^"]+)"', block.group(1))


def _reciter_names():
    src = (ROOT / "app/src/main/java/suft/android/hafiz/audio/Reciters.kt").read_text()
    return [m.group(1) for m in re.finditer(r'Reciter\("[^"]*",\s*"([^"]*)"', src)]


_NAMES = re.compile(r"(?<!\w)(" + "|".join(re.escape(n) for n in sorted(_surah_names() + _reciter_names(), key=len,
                                                                       reverse=True)) + r")(?!\w)", re.I)
_ARTICLE = re.compile(r"\b(?:Al|An|Ar|As|At|Ad|Adh|Ash|Az)-[A-Z]\w*")
_INNER = re.compile(r"\b\w+['’]\w+\b")
_ENGLISH_SUFFIX = re.compile(r"['’](?:s|t|re|ve|ll|d|m)$", re.I)
_LEADING = re.compile(r"(?<!\w)['’][A-Z]\w*")


def arabic_words(text):
    """Transliterated Arabic in `text` that is not one of TERMS: surah and reciter names, Al-/An-... names, words with
    an apostrophe inside or in front."""
    found = [m.group(0) for m in _NAMES.finditer(text)]
    found += _ARTICLE.findall(text)
    found += [w for w in _INNER.findall(text) if not _ENGLISH_SUFFIX.search(w)]
    found += _LEADING.findall(text)
    return list(dict.fromkeys(found))
