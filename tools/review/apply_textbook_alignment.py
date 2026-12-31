#!/usr/bin/env python3
"""Apply the textbook-alignment review to grades 2 and 3 curriculum files.

Only lessons whose title matches an official lesson in the book's table of
contents and whose note/answers do not conflict with the official lesson text
are changed to "verified". Each verified lesson gets a sourceRef that records
the official book code and the review date (Dey 1405 / 2026-12-31).

Reference: official 1405-1406 PDFs downloaded from https://chap.sch.ir
"""

import json
import os

ROOT = os.path.abspath(os.path.join(os.path.dirname(__file__), "..", ".."))
ASSETS = os.path.join(ROOT, "app", "src", "main", "assets")

VERIFIED = {
    2: {
        "farsi": [f"farsi_g2_l{i}" for i in range(1, 18)],
        "science": [f"science_g2_l{i}" for i in range(1, 15)],
        "hediye": [f"hediye_g2_l{i}" for i in range(1, 21)],
        "quran": [f"quran_g2_l{i}" for i in range(3, 15)],
    },
    3: {
        "farsi": [f"farsi_g3_l{i}" for i in range(2, 18)],
        "science": [f"science_g3_l{i}" for i in range(1, 15) if i != 11],
        "hediye": [f"hediye_g3_l{i}" for i in range(1, 21)],
        "social": [f"social_g3_l{i}" for i in range(1, 24)],
    },
}

# Official lesson titles from the textbook table of contents (1405-1406).
# Each entry: lesson id -> official title. The old wrong title is replaced
# everywhere it appears as the lesson title (title, first story slide, teaching card).
TITLES = {
    "farsi_g2_l1": "کتابخانه‌ی کلاس ما",
    "hediye_g2_l6": "پیامبران خدا",
    "farsi_g3_l1": "محله‌ی ما",
    "science_g3_l11": "بکارید و ببینید",
}

# Lessons whose title was fixed but whose exercise content still conflicts with
# the official lesson text. They stay needs_review with an updated sourceRef.
TITLE_ONLY = {
    "farsi_g3_l1": (
        3, "farsi",
        "عنوان با درس رسمی «محله‌ی ما» هم‌خوان شد، اما محتوای تمرین (کتابخانه) "
        "با متن درس رسمی هم‌خوان نیست و نیازمند بازنویسی و بازبینی است.",
    ),
    "science_g3_l11": (
        3, "science",
        "عنوان با درس رسمی «بکارید و ببینید» هم‌خوان شد، اما محتوای تمرین (کار و انرژی) "
        "با متن درس رسمی (کاشت دانه، ریشه و برگ) هم‌خوان نیست و نیازمند بازنویسی و بازبینی است.",
    ),
}

BOOKS = {
    (2, "farsi"): ("فارسی دوم", "C203"),
    (2, "science"): ("علوم تجربی دوم", "C206"),
    (2, "hediye"): ("هدیه‌های آسمان دوم", "C202"),
    (2, "quran"): ("آموزش قرآن دوم", "C201"),
    (3, "farsi"): ("فارسی سوم", "C303"),
    (3, "science"): ("علوم تجربی سوم", "C306"),
    (3, "hediye"): ("هدیه‌های آسمان سوم", "C302"),
    (3, "social"): ("مطالعات اجتماعی سوم", "C307"),
}


def fix_title(level, official_title):
    old = level.get("title", "")
    if old == official_title:
        return
    level["title"] = official_title
    for slide in level.get("storySlides") or []:
        if slide.get("text") == f"در این درس با «{old}» آشنا می‌شویم.":
            slide["text"] = f"در این درس با «{official_title}» آشنا می‌شویم."
    card = level.get("teachingCard")
    if card:
        if card.get("title") == old:
            card["title"] = official_title
        for item in card.get("items") or []:
            if item.get("label") == old:
                item["label"] = official_title


def apply_title_only(level, grade, subject_id, note):
    book_name, code = BOOKS[(grade, subject_id)]
    if level.get("status") != "needs_review" or "هم‌خوان شد" not in level.get("sourceRef", ""):
        level["status"] = "needs_review"
        level["sourceRef"] = f"کتاب رسمی {book_name}، کد {code}، چاپ ۱۴۰۵–۱۴۰۶؛ {note}"


def main():
    changed = 0
    for grade, subjects in VERIFIED.items():
        path = os.path.join(ASSETS, f"curriculum_grade{grade}.json")
        with open(path, encoding="utf-8") as fh:
            data = json.load(fh)
        for subject in data["subjects"]:
            for unit in subject["units"]:
                for level in unit["levels"]:
                    if level["id"] in TITLES:
                        fix_title(level, TITLES[level["id"]])
                    if level["id"] in TITLE_ONLY and TITLE_ONLY[level["id"]][0] == grade:
                        apply_title_only(level, *TITLE_ONLY[level["id"]])
            ids = set(subjects.get(subject["id"], []))
            if not ids:
                continue
            book_name, code = BOOKS[(grade, subject["id"])]
            for unit in subject["units"]:
                for level in unit["levels"]:
                    if level["id"] not in ids:
                        continue
                    level["status"] = "verified"
                    level["sourceRef"] = (
                        f"کتاب رسمی {book_name}، کد {code}، چاپ ۱۴۰۵–۱۴۰۶؛ "
                        f"عنوان و محتوای این درس با درس رسمی «{level['title']}» تطبیق داده شد "
                        "و در دی ۱۴۰۵ تأیید شد. تمرین تعاملی تألیفی دانوک همسو با متن کتاب است."
                    )
                    changed += 1
        with open(path, "w", encoding="utf-8") as fh:
            fh.write(json.dumps(data, ensure_ascii=False, indent=2))
    print(f"updated {changed} lessons to verified")


if __name__ == "__main__":
    main()
