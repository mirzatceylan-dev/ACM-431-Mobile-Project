"""yeditepe_veri.json dosyasını Firestore'a aktarır (görev 9, Kişi 2).

Katalog koleksiyonlarını (departments, courses, instructors, offerings) yalnızca bu script yazar;
uygulama bunlara istemciden yazamaz (firestore.rules). Şema: docs/ARCHITECTURE.md.

Kurallar:
- Belge kimlikleri sabittir (ders slug'ı, hoca adından üretilen kimlik, `{courseId}__{instructorId}`).
  Script tekrar çalışınca kopya oluşmaz, aynı belgeler güncellenir.
- `merge=True` ile yazılır: öğrenci değerlendirmeleriyle oluşan `rating`, `tagCounts`, `lastReviewId`
  alanlarına dokunulmaz. Script bu alanları hiç yazmaz.
- Script hiçbir belge silmez.
- Varsayılan çalışma "deneme"dir: hiçbir yere bağlanmaz, yalnızca ne yazacağını gösterir.

Kullanım (repo kökünden):
    python scripts/firestore_aktar.py                    # deneme (yazmaz)
    python scripts/firestore_aktar.py --emulator         # Firebase Emulator'e yazar
    python scripts/firestore_aktar.py --production --key /yol/serviceAccountKey.json
"""
import argparse
import json
import os
from collections import defaultdict
from pathlib import Path

SCRIPT_DIR = Path(__file__).resolve().parent
DEFAULT_INPUT = SCRIPT_DIR / "output" / "yeditepe_veri.json"

EMULATOR_PROJECT = "demo-7stars"
DEFAULT_EMULATOR_HOST = "127.0.0.1:8080"
BATCH_LIMIT = 400  # Firestore bir batch'te en çok 500 yazma kabul eder

# Dönem sıralaması (domain/model/Term.kt ile aynı): aynı yıl içinde Bahar < Yaz < Güz.
_SEASON_ORDER = {"bahar": 0, "yaz": 1, "güz": 2}


# --- Dönüştürme (saf fonksiyonlar, Firestore'a bağlanmaz) ---------------------------------------

def term_sort_key(label: str) -> tuple:
    """'2025 Güz' -> (2025, 2). Tanınmayan biçimler en başa konur."""
    parts = label.split()
    if len(parts) == 2 and parts[0].isdigit() and parts[1].casefold() in _SEASON_ORDER:
        return (int(parts[0]), _SEASON_ORDER[parts[1].casefold()], label)
    return (0, -1, label)


def build_documents(dataset: dict) -> dict[str, dict[str, dict]]:
    """JSON verisini {koleksiyon: {belge_kimliği: alanlar}} biçimine çevirir (docs/ARCHITECTURE.md şeması)."""
    departments = {
        d["id"]: {"name": d["name"], "faculty": d["faculty"]} for d in dataset["departments"]
    }

    courses = {}
    for course in dataset["courses"]:
        if course["departmentId"] not in departments:
            raise ValueError(f"{course['id']}: bilinmeyen bölüm {course['departmentId']}")
        fields = {
            "code": course["code"],
            "nameTr": course["nameTr"],
            "credits": course["credits"],
            "ects": course["ects"],
            "departmentId": course["departmentId"],
            "faculty": course["faculty"],
            "openThisTerm": course["openThisTerm"],
        }
        if course.get("nameEn"):
            fields["nameEn"] = course["nameEn"]
        courses[course["id"]] = fields

    instructor_names = {i["id"]: i["name"] for i in dataset["instructors"]}

    # Dönem başına ayrı gelen kayıtlar, ders–hoca ikilisi başına tek belgede birleşir.
    terms_of_pair = defaultdict(set)
    current_pairs = set()
    for record in dataset["offerings"]:
        pair = (record["courseId"], record["instructorId"])
        if pair[0] not in courses:
            raise ValueError(f"offering: bilinmeyen ders {pair[0]}")
        if pair[1] not in instructor_names:
            raise ValueError(f"offering: bilinmeyen hoca {pair[1]}")
        terms_of_pair[pair].add(record["term"])
        if record["isCurrentTerm"]:
            current_pairs.add(pair)

    offerings = {}
    departments_of_instructor = defaultdict(set)
    for pair, terms in sorted(terms_of_pair.items()):
        course_id, instructor_id = pair
        offerings[f"{course_id}__{instructor_id}"] = {
            "courseId": course_id,
            "instructorId": instructor_id,
            "terms": sorted(terms, key=term_sort_key),
            "isCurrentTerm": pair in current_pairs,
        }
        departments_of_instructor[instructor_id].add(courses[course_id]["departmentId"])

    instructors = {
        instructor_id: {
            "name": name,
            "departmentIds": sorted(departments_of_instructor.get(instructor_id, [])),
        }
        for instructor_id, name in instructor_names.items()
    }

    return {
        "departments": departments,
        "courses": courses,
        "instructors": instructors,
        "offerings": offerings,
    }


# --- Firestore ----------------------------------------------------------------------------------

def create_client(args):
    """(istemci, hedefin açıklaması) döner. Firestore kütüphanesi yalnızca burada yüklenir."""
    from google.cloud import firestore

    if args.emulator is not None:
        os.environ["FIRESTORE_EMULATOR_HOST"] = args.emulator
        return firestore.Client(project=EMULATOR_PROJECT), f"Emulator ({args.emulator})"

    if os.environ.get("FIRESTORE_EMULATOR_HOST"):
        raise SystemExit("FIRESTORE_EMULATOR_HOST tanımlı; gerçek veritabanına yazmadan önce kaldır.")
    key_path = Path(args.key).expanduser() if args.key else None
    if not key_path or not key_path.is_file():
        raise SystemExit("--production için geçerli bir --key dosyası (serviceAccountKey.json) gerekir.")
    client = firestore.Client.from_service_account_json(str(key_path))
    answer = input(f"GERÇEK veritabanına yazılacak: '{client.project}'. Devam için proje kimliğini yazın: ")
    if answer.strip() != client.project:
        raise SystemExit("Proje kimliği eşleşmedi, durduruldu.")
    return client, f"GERÇEK proje ({client.project})"


def write_documents(client, documents: dict[str, dict[str, dict]]) -> None:
    batch = client.batch()
    pending = 0
    for collection, docs in documents.items():
        for doc_id, fields in docs.items():
            batch.set(client.collection(collection).document(doc_id), fields, merge=True)
            pending += 1
            if pending == BATCH_LIMIT:
                batch.commit()
                batch = client.batch()
                pending = 0
    if pending:
        batch.commit()


def verify(client, documents: dict[str, dict[str, dict]]) -> bool:
    """Yazılanları geri okuyup karşılaştırır: eksik belge ve alan farkı var mı?"""
    all_ok = True
    for collection, docs in documents.items():
        actual = {snapshot.id: snapshot.to_dict() for snapshot in client.collection(collection).stream()}
        missing = [doc_id for doc_id in docs if doc_id not in actual]
        different = [
            doc_id for doc_id, fields in docs.items()
            if doc_id in actual and any(actual[doc_id].get(k) != v for k, v in fields.items())
        ]
        extra = [doc_id for doc_id in actual if doc_id not in docs]
        ok = not missing and not different
        all_ok = all_ok and ok
        print(f"  {collection:<12} beklenen {len(docs):>4} | veritabanında {len(actual):>4} | "
              f"eksik {len(missing)} | farklı {len(different)} | scriptte olmayan {len(extra)}  "
              f"{'OK' if ok else 'HATA'}")
    return all_ok


# --- Giriş noktası ------------------------------------------------------------------------------

def main() -> None:
    parser = argparse.ArgumentParser(description="Katalog verisini Firestore'a aktarır.")
    parser.add_argument("--input", type=Path, default=DEFAULT_INPUT, help="yeditepe_cek.py çıktısı.")
    target = parser.add_mutually_exclusive_group()
    target.add_argument("--emulator", nargs="?", const=DEFAULT_EMULATOR_HOST, metavar="HOST:PORT",
                        help=f"Firebase Emulator'e yaz (varsayılan {DEFAULT_EMULATOR_HOST}).")
    target.add_argument("--production", action="store_true", help="Gerçek veritabanına yaz (--key gerekir).")
    parser.add_argument("--key", help="Servis hesabı anahtarı (repoya girmez, yolu burada verilir).")
    args = parser.parse_args()

    dataset = json.loads(args.input.read_text(encoding="utf-8"))
    documents = build_documents(dataset)
    total = sum(len(docs) for docs in documents.values())
    print(f"Yazılacak: {', '.join(f'{name} {len(docs)}' for name, docs in documents.items())} (toplam {total})")

    if args.emulator is None and not args.production:
        print("Deneme modu: hiçbir yere bağlanılmadı. Örnek belge:")
        course_id, fields = next(iter(documents["courses"].items()))
        print(f"  courses/{course_id}: {json.dumps(fields, ensure_ascii=False)}")
        offering_id, fields = next(iter(documents["offerings"].items()))
        print(f"  offerings/{offering_id}: {json.dumps(fields, ensure_ascii=False)}")
        return

    client, target_name = create_client(args)
    print(f"Hedef: {target_name}")
    write_documents(client, documents)
    print("Yazıldı. Doğrulama:")
    if not verify(client, documents):
        raise SystemExit("Doğrulama başarısız.")


if __name__ == "__main__":
    main()
