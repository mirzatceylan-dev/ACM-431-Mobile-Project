"""firestore_aktar.py dönüştürme mantığının testleri (Firestore'a bağlanmaz).

Çalıştırma (repo kökünden): python -m unittest discover -s scripts -p "test_*.py"
"""
import unittest

import firestore_aktar as aktar


def sample_dataset() -> dict:
    return {
        "departments": [
            {"id": "bm", "name": "Bilgisayar Mühendisliği", "faculty": "Mühendislik"},
            {"id": "vcd", "name": "Görsel İletişim", "faculty": "İletişim"},
        ],
        "courses": [
            {"id": "cse-114", "code": "CSE 114", "nameTr": "Programlama", "nameEn": "Programming",
             "credits": 5, "ects": 6, "departmentId": "bm", "faculty": "Mühendislik",
             "openThisTerm": True, "sectionCountThisTerm": 2},
            {"id": "vcd-111", "code": "VCD 111", "nameTr": "Tasarım", "nameEn": "",
             "credits": 3, "ects": 5, "departmentId": "vcd", "faculty": "İletişim",
             "openThisTerm": False, "sectionCountThisTerm": 0},
        ],
        "instructors": [
            {"id": "ali-veli", "name": "Ali VELİ"},
            {"id": "ayse-yilmaz", "name": "Ayşe YILMAZ"},
        ],
        "offerings": [
            {"courseId": "cse-114", "instructorId": "ali-veli", "term": "2026 Güz", "isCurrentTerm": True},
            {"courseId": "cse-114", "instructorId": "ali-veli", "term": "2025 Güz", "isCurrentTerm": False},
            {"courseId": "cse-114", "instructorId": "ali-veli", "term": "2025 Bahar", "isCurrentTerm": False},
            {"courseId": "vcd-111", "instructorId": "ali-veli", "term": "2024 Güz", "isCurrentTerm": False},
        ],
    }


class BuildDocumentsTest(unittest.TestCase):
    def setUp(self):
        self.docs = aktar.build_documents(sample_dataset())

    def test_offering_id_is_course_and_instructor(self):
        self.assertEqual({"cse-114__ali-veli", "vcd-111__ali-veli"}, set(self.docs["offerings"]))

    def test_terms_of_a_pair_are_merged_and_sorted_oldest_first(self):
        offering = self.docs["offerings"]["cse-114__ali-veli"]
        self.assertEqual(["2025 Bahar", "2025 Güz", "2026 Güz"], offering["terms"])

    def test_is_current_term_true_if_any_record_is_current(self):
        self.assertTrue(self.docs["offerings"]["cse-114__ali-veli"]["isCurrentTerm"])
        self.assertFalse(self.docs["offerings"]["vcd-111__ali-veli"]["isCurrentTerm"])

    def test_instructor_departments_come_from_their_courses(self):
        self.assertEqual(["bm", "vcd"], self.docs["instructors"]["ali-veli"]["departmentIds"])
        self.assertEqual([], self.docs["instructors"]["ayse-yilmaz"]["departmentIds"])

    def test_empty_english_name_is_not_written(self):
        self.assertNotIn("nameEn", self.docs["courses"]["vcd-111"])
        self.assertEqual("Programming", self.docs["courses"]["cse-114"]["nameEn"])

    def test_script_never_writes_fields_owned_by_the_app(self):
        for collection in ("courses", "instructors", "offerings"):
            for fields in self.docs[collection].values():
                for forbidden in ("rating", "tagCounts", "lastReviewId", "updatedAt"):
                    self.assertNotIn(forbidden, fields)

    def test_unknown_course_in_offering_raises(self):
        dataset = sample_dataset()
        dataset["offerings"].append(
            {"courseId": "yok-000", "instructorId": "ali-veli", "term": "2026 Güz", "isCurrentTerm": True})
        with self.assertRaises(ValueError):
            aktar.build_documents(dataset)

    def test_unknown_instructor_in_offering_raises(self):
        dataset = sample_dataset()
        dataset["offerings"].append(
            {"courseId": "cse-114", "instructorId": "yok-kisi", "term": "2026 Güz", "isCurrentTerm": True})
        with self.assertRaises(ValueError):
            aktar.build_documents(dataset)


class TermSortKeyTest(unittest.TestCase):
    def test_spring_before_summer_before_fall_within_year(self):
        labels = ["2025 Güz", "2025 Yaz", "2025 Bahar", "2024 Güz"]
        self.assertEqual(["2024 Güz", "2025 Bahar", "2025 Yaz", "2025 Güz"],
                         sorted(labels, key=aktar.term_sort_key))


if __name__ == "__main__":
    unittest.main()
