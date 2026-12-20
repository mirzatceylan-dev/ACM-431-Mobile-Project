"""yeditepeders.com'dan seçilen bölümlerin ders ve hoca verisini çeker (görev 8, Kişi 2).

Kurallar (scripts/README.md):
- Veri yılda bir kez, site sahibinin izniyle ve yavaş isteklerle çekilir.
- Çekilen her sayfa scripts/cache/ altına kaydedilir; tekrar çalıştırınca siteye yeniden gitmez.
- Çıktı: scripts/output/yeditepe_veri.json (Firestore'a aktarma scripti, görev 9, bunu okuyacak).

Kullanım (repo kökünden):
    python scripts/yeditepe_cek.py --limit 3     # deneme: yalnızca 3 ders
    python scripts/yeditepe_cek.py               # seçilen tüm bölümler
"""
import argparse
import json
import re
import time
import unicodedata
from datetime import datetime, timezone
from pathlib import Path

import requests
from bs4 import BeautifulSoup

BASE_URL = "https://yeditepeders.com"
USER_AGENT = "7Stars-ders-projesi (Yeditepe ogrenci projesi; yilda bir kez veri cekimi)"
# robots.txt Crawl-delay: 1 istiyor; biz bunun üstünde, daha yavaş gidiyoruz.
DEFAULT_DELAY_SECONDS = 2.5

# Çekilecek bölümler (ekip kararı: sunum için 4 bölüm, ~68 ders). Başka bölüm eklemek için
# slug'ını https://yeditepeders.com/bolumler/ sayfasından bulup buraya eklemek yeterli.
DEPARTMENT_SLUGS = [
    "bilisim-sistemleri-ve-teknolojileri-lisans-programi",
    "yazilim-gelistirme-lisans-programi",
    "bilgisayar-muhendisligi-lisans-programi",
    "gorsel-iletisim-tasarimi-lisans-programi",
]

SCRIPT_DIR = Path(__file__).resolve().parent
CACHE_DIR = SCRIPT_DIR / "cache"
OUTPUT_FILE = SCRIPT_DIR / "output" / "yeditepe_veri.json"

_TURKISH_TO_ASCII = str.maketrans("ıİşŞğĞüÜöÖçÇ", "iisSgGuUoOcC")


# --- İndirme (yavaş ve önbellekli) -------------------------------------------------------------

class Fetcher:
    """Sayfaları indirir. Önbellekte varsa siteye gitmez, yoksa istekler arasında bekler."""

    def __init__(self, delay_seconds: float):
        self.delay_seconds = delay_seconds
        self.session = requests.Session()
        self.session.headers["User-Agent"] = USER_AGENT
        self._last_request_at = 0.0
        self.network_requests = 0

    def get(self, path: str) -> str:
        cache_file = CACHE_DIR / (path.strip("/").replace("/", "__") + ".html")
        if cache_file.exists():
            return cache_file.read_text(encoding="utf-8")

        wait = self.delay_seconds - (time.monotonic() - self._last_request_at)
        if wait > 0:
            time.sleep(wait)

        html = self._download(path)
        CACHE_DIR.mkdir(parents=True, exist_ok=True)
        cache_file.write_text(html, encoding="utf-8")
        return html

    def _download(self, path: str) -> str:
        last_error = None
        for attempt in range(1, 4):
            try:
                self._last_request_at = time.monotonic()
                self.network_requests += 1
                response = self.session.get(BASE_URL + path, timeout=30)
            except requests.RequestException as error:
                last_error = error
                time.sleep(5 * attempt)
                continue
            if response.status_code in (403, 429):
                # Site bizi yavaşlatmak/engellemek istiyor: ısrar etmeden dur.
                raise SystemExit(f"Site {response.status_code} döndü ({path}). Durduruldu; sonra tekrar dene.")
            if response.status_code >= 500:
                last_error = RuntimeError(f"HTTP {response.status_code}")
                time.sleep(5 * attempt)
                continue
            response.raise_for_status()
            response.encoding = "utf-8"
            return response.text
        raise SystemExit(f"{path} indirilemedi: {last_error}")


# --- Ayrıştırma ---------------------------------------------------------------------------------

def course_slugs_of_department(html: str) -> list[str]:
    """Bölüm sayfasındaki ders bağlantılarının slug'larını verir (ör. 'cse-114')."""
    soup = BeautifulSoup(html, "html.parser")
    pattern = re.compile(r"^/dersler/([a-z0-9-]+)/$")
    slugs = []
    for link in soup.find_all("a", href=pattern):
        slug = pattern.match(link["href"]).group(1)
        if slug not in slugs:
            slugs.append(slug)
    return slugs


def extract_course_payload(html: str) -> tuple[dict, str]:
    """Ders sayfasına gömülü hazır JSON'u okur. (ders sözlüğü, güncel dönem) döner.

    Site Next.js ile yapılmış: veri, sayfadaki `self.__next_f.push([1,"..."])` script'lerinde duruyor.
    """
    soup = BeautifulSoup(html, "html.parser")
    pieces = []
    for script in soup.find_all("script"):
        match = re.match(r'self\.__next_f\.push\(\[1,(".*")\]\)\s*$', script.string or "", re.S)
        if match:
            pieces.append(json.loads(match.group(1)))
    payload = "".join(pieces)

    marker = '"course":{"slug"'
    start = payload.find(marker)
    if start == -1:
        raise ValueError("Sayfada ders verisi bulunamadı (site yapısı değişmiş olabilir).")
    course, end = json.JSONDecoder().raw_decode(payload, start + len('"course":'))
    current = re.search(r'"currentSeason":"([^"]+)"', payload[end:])
    return course, current.group(1) if current else ""


def clean_name(name: str) -> str:
    """Fazla boşlukları temizler; yazımı olduğu gibi bırakır."""
    return re.sub(r"\s+", " ", name).strip()


def instructor_id(name: str) -> str:
    """Hoca adından geçici kimlik üretir (sitede hoca kimliği yok): 'Berç DERUNİ' -> 'berc-deruni'."""
    ascii_name = unicodedata.normalize("NFKD", name.translate(_TURKISH_TO_ASCII).lower())
    ascii_name = ascii_name.encode("ascii", "ignore").decode()
    return re.sub(r"[^a-z0-9]+", "-", ascii_name).strip("-")


# --- Birleştirme --------------------------------------------------------------------------------

def build_dataset(fetcher: Fetcher, limit: int | None) -> dict:
    departments, courses, instructors, offerings = {}, {}, {}, []
    current_term = ""

    slugs = []  # (ders slug'ı) bölüm sırasıyla, tekrarsız
    for department_slug in DEPARTMENT_SLUGS:
        for slug in course_slugs_of_department(fetcher.get(f"/bolumler/{department_slug}/")):
            if slug not in slugs:
                slugs.append(slug)
    if limit:
        slugs = slugs[:limit]
    print(f"{len(slugs)} ders çekilecek.")

    for number, slug in enumerate(slugs, start=1):
        course, season = extract_course_payload(fetcher.get(f"/dersler/{slug}/"))
        current_term = current_term or season
        department = course["department"]
        departments[department["slug"]] = {
            "id": department["slug"],
            "name": clean_name(department["name"]),
            "faculty": clean_name(department["faculty"]),
        }

        open_now = bool(course["sections"])
        courses[slug] = {
            "id": slug,
            "code": course["code"],
            "nameTr": clean_name(course["name"]),
            "nameEn": clean_name(course.get("nameEn") or ""),
            "credits": course["credits"],
            "ects": course["ects"],
            "departmentId": department["slug"],
            "faculty": clean_name(department["faculty"]),
            "openThisTerm": open_now,
            "sectionCountThisTerm": len(course["sections"]),
        }

        for entry in course["history"]:
            for raw_name in entry["instructors"]:
                name = clean_name(raw_name)
                if not name:
                    continue
                instructors[instructor_id(name)] = {"id": instructor_id(name), "name": name}
                offerings.append({
                    "courseId": slug,
                    "instructorId": instructor_id(name),
                    "term": entry["seasonName"],
                    "isCurrentTerm": entry["seasonName"] == season,
                })
        if number % 10 == 0:
            print(f"  {number}/{len(slugs)}")

    return {
        "meta": {
            "source": BASE_URL,
            "fetchedAt": datetime.now(timezone.utc).isoformat(timespec="seconds"),
            "currentTerm": current_term,
            "departmentSlugs": DEPARTMENT_SLUGS,
            "counts": {
                "departments": len(departments),
                "courses": len(courses),
                "instructors": len(instructors),
                "offerings": len(offerings),
            },
        },
        "departments": sorted(departments.values(), key=lambda d: d["id"]),
        "courses": sorted(courses.values(), key=lambda c: c["id"]),
        "instructors": sorted(instructors.values(), key=lambda i: i["id"]),
        "offerings": sorted(offerings, key=lambda o: (o["courseId"], o["term"], o["instructorId"])),
    }


def main() -> None:
    parser = argparse.ArgumentParser(description="yeditepeders.com ders ve hoca verisini çeker.")
    parser.add_argument("--limit", type=int, help="Deneme için yalnızca ilk N dersi çek.")
    parser.add_argument("--delay", type=float, default=DEFAULT_DELAY_SECONDS,
                        help=f"İstekler arası bekleme (sn, varsayılan {DEFAULT_DELAY_SECONDS}).")
    args = parser.parse_args()

    fetcher = Fetcher(args.delay)
    dataset = build_dataset(fetcher, args.limit)

    OUTPUT_FILE.parent.mkdir(parents=True, exist_ok=True)
    OUTPUT_FILE.write_text(json.dumps(dataset, ensure_ascii=False, indent=2) + "\n", encoding="utf-8")
    print(f"Siteye {fetcher.network_requests} istek atıldı (kalanı önbellekten).")
    print(f"Yazıldı: {OUTPUT_FILE}  {dataset['meta']['counts']}")


if __name__ == "__main__":
    main()
