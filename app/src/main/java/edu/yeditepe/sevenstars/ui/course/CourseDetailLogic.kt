package edu.yeditepe.sevenstars.ui.course

import edu.yeditepe.sevenstars.domain.model.Instructor
import edu.yeditepe.sevenstars.domain.model.Offering
import edu.yeditepe.sevenstars.domain.model.Review
import edu.yeditepe.sevenstars.domain.model.Term

// Ders detay ekranının ekrandan bağımsız küçük kuralları. Saf fonksiyonlardır, birim testle denenir.

/** Dersi veren bir hoca ve bu derste aldığı puan ("Bu dersi verenler" satırı). */
data class CourseInstructor(val instructor: Instructor, val offering: Offering)

/** Bir yorum ve yazıldığı hocanın adı (yorum başlığında "2025 Güz · Ayşe YILMAZ"). */
data class CourseReview(val review: Review, val instructorName: String?)

/**
 * Dersi verenleri sıralar: bu dönem verenler önce, sonra en yeni dönemi olanlar, sonra en çok
 * değerlendirilenler, eşitlikte ada göre. Katalogda bulunamayan hocanın satırı atlanır.
 */
internal fun buildCourseInstructors(
    offerings: List<Offering>,
    instructors: List<Instructor>,
): List<CourseInstructor> {
    val byId = instructors.associateBy { it.id }
    return offerings
        .mapNotNull { offering -> byId[offering.instructorId]?.let { CourseInstructor(it, offering) } }
        .sortedWith(
            compareByDescending<CourseInstructor> { it.offering.isCurrentTerm }
                .thenByDescending { latestTerm(it.offering) }
                .thenByDescending { it.offering.rating.count }
                .thenBy { it.instructor.name },
        )
}

/** Ders detay sayfasında en çok bu kadar yorum gösterilir (toplam sayı başlıkta, tamamı "Tümü" sayfasında). */
internal const val REVIEW_PREVIEW_LIMIT = 3

/**
 * Yorumlara hoca adını ekler (hoca bulunamazsa ad null kalır). Kullanıcının kendi yorumu varsa en başa alınır,
 * diğerlerinin sırası korunur.
 */
internal fun buildCourseReviews(reviews: List<Review>, instructors: List<Instructor>): List<CourseReview> {
    val names = instructors.associate { it.id to it.name }
    val (mine, others) = reviews.partition { it.isMine }
    return (mine + others).map { CourseReview(it, names[it.instructorId]) }
}

/** Hocanın bu dersi verdiği en yeni dönem ("2026 Güz"); tanınan dönem yoksa null. */
internal fun latestTerm(offering: Offering): Term? = offering.terms.mapNotNull { Term.parse(it) }.maxOrNull()

/** Bölüm adının ders detaydaki hali: "Bilgisayar Mühendisliği Lisans Programı" -> "Bilgisayar Mühendisliği". */
internal fun departmentHeaderLabel(name: String): String = name.removeSuffix(" Lisans Programı").trim()
