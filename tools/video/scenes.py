"""The scene catalogue of the preview videos: the one source of scene order, footage, word budgets and the
descriptions the narration is written from."""
FPS = 30
# Scene keys: `until` is the mark of the same flow where the footage of a clip scene stops (it holds its last frame
# after that, so a long narration does not replay what the next scene shows).
# (width, height, maximum duration in s)
FORMATS = {"landscape": (1920, 1080, 85.0), "vertical": (1080, 1920, 60.0)}
# The video's language: its fastlane listing directory (app name, icon) and the VideoFlowsTest `language` argument.
LOCALE, LANGUAGE_TAG = "en-US", "en"
# The recordings (VideoFlowsTest methods), in the order they are made.
FLOWS = ["home", "guess", "nextAyah", "position", "modes", "mutashabihat", "stats"]
DISCLOSURE = "Narrated with an AI voice"


def _scene(id, kind, flow, mark, narrated, on_screen, landscape, vertical, until=None):
    return {
        "until": until, "id": id, "kind": kind, "flow": flow, "mark": mark, "narrated": narrated, "on_screen": on_screen,
        "words": {"landscape": landscape, "vertical": vertical},
    }


SCENES = [
    _scene("intro", "card", None, None, True,
           "Title card: the Hafiz icon and name on the app's paper-coloured background.", 16, 14),
    _scene("home", "clip", "home", "home", True,
           "The main menu: today's streak, questions answered and accuracy, a Play button and Statistics.", 12, None),
    _scene("pick", "clip", "guess", "menu", True,
           "From the main menu the user taps Play, then the Regular game mode, the Guess the Surah style and the "
           "first level.", 12, 10, until="question"),
    _scene("guess", "clip", "guess", "question", True,
           "A Guess the Surah question: one ayah in Arabic and four surah names as options.", 14, 12, until="listen"),
    _scene("listen", "clip", "guess", "listen", False,
           "The user taps play and a reciter recites the ayah; no narration.", 0, 0),
    _scene("answer", "clip", "guess", "answer", True,
           "The user taps the right surah and it is marked correct.", 8, 8),
    _scene("nextAyah", "clip", "nextAyah", "question", True,
           "A Next Ayah question: an ayah with its surah and number, four candidate next ayahs; the user picks the "
           "right one.", 10, 10),
    _scene("position", "clip", "position", "question", True,
           "A Where's the Ayah? question: the user answers whether the ayah starts on the right or the left page of "
           "the Madinah mushaf.", 16, 12),
    _scene("modes", "clip", "modes", "modes", True,
           "The game modes screen scrolling: Regular, Survival (ends at the first mistake), Mutashabihat, and the "
           "quick games Surah order and Makki or Madani.", 18, None),
    _scene("mutashabihat", "clip", "mutashabihat", "question", True,
           "A Mutashabihat question: every wrong option resembles the right answer; the user picks the right "
           "surah.", 14, 12),
    _scene("stats", "clip", "stats", "stats", True,
           "Statistics, Surahs tab: accuracy per surah and the surahs to review; the list scrolls.", 12, 10),
    _scene("hood", "card", None, None, True,
           "Motion graphic: three chips naming what the wrong options share with the right one (under the hood: "
           "the bundled Quran text and the question generator).", 18, None),
    _scene("outro", "card", None, None, True,
           "Closing card: the app icon, its name, the tagline and github.com/suft/hafiz.", 6, 6),
]


def scenes_for(fmt):
    """The scenes of one format, in order."""
    return [s for s in SCENES if s["words"][fmt] is not None]


def budget(scene, fmt):
    """Word budget of a narrated scene."""
    return scene["words"][fmt]
