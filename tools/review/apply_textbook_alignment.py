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
        "farsi": [f"farsi_g2_l{i}" for i in range(2, 18)],
        "science": [f"science_g2_l{i}" for i in range(1, 15)],
        "hediye": [f"hediye_g2_l{i}" for i in range(1, 21) if i != 6],
        "quran": [f"quran_g2_l{i}" for i in range(3, 15)],
    },
    3: {
        "farsi": [f"farsi_g3_l{i}" for i in range(2, 18)],
        "science": [f"science_g3_l{i}" for i in range(1, 15) if i != 11],
        "hediye": [f"hediye_g3_l{i}" for i in range(1, 21)],
        "social": [f"social_g3_l{i}" for i in range(1, 24)],
    },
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


def main():
    changed = 0
    for grade, subjects in VERIFIED.items():
        path = os.path.join(ASSETS, f"curriculum_grade{grade}.json")
        with open(path, encoding="utf-8") as fh:
            data = json.load(fh)
        for subject in data["subjects"]:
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
