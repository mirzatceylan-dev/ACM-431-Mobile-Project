package edu.yeditepe.sevenstars.data.local

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

/*
 * Room tabloları: Firestore'daki katalog verisinin yerel kopyası (internetsiz liste görüntüleme için).
 * Alanlar domain/model sınıflarıyla eşleşir; dönüştürme CatalogMappers.kt içindedir.
 * Liste ve harita alanları düz metin olarak saklanır (ayrıntı CatalogMappers.kt).
 */

@Entity(tableName = "departments")
data class DepartmentEntity(
    @PrimaryKey val id: String,
    val name: String,
    val faculty: String,
)

@Entity(
    tableName = "courses",
    indices = [Index("departmentId"), Index("faculty")],
)
data class CourseEntity(
    @PrimaryKey val id: String,
    val code: String,
    val nameTr: String,
    val nameEn: String?,
    val credits: Int?,
    val ects: Int?,
    val departmentId: String,
    val faculty: String,
    val openThisTerm: Boolean,
    val isElective: Boolean?,
    /** Genel puan (1–7); hiç değerlendirme yoksa null. Puan filtresi ve sıralama için ayrı sütun. */
    val ratingOverall: Double?,
    val ratingCount: Int,
    /** Kriter ortalamaları, ör. "TEACHING=5.9;GRADING=5.3". */
    val ratingCriteria: String,
    /** Ders yapısı etiketleri, ör. "PROJECT|FINAL". */
    val structureTags: String,
    /** Arama anahtarı: kod, kodun boşluksuz hali ve adlar, [normalizeForSearch] ile sadeleştirilmiş. */
    val searchKey: String,
)

@Entity(tableName = "instructors")
data class InstructorEntity(
    @PrimaryKey val id: String,
    val name: String,
    val title: String?,
    /** Verdiği derslerin bölümleri, ör. "bm|vcd". */
    val departmentIds: String,
    val ratingOverall: Double?,
    val ratingCount: Int,
    val ratingCriteria: String,
    val searchKey: String,
)

/** Bir hocanın bir dersi verdiği dönemler ve bu ikilinin puanı. */
@Entity(
    tableName = "offerings",
    primaryKeys = ["courseId", "instructorId"],
    indices = [Index("instructorId")],
)
data class OfferingEntity(
    val courseId: String,
    val instructorId: String,
    /** Dönemler, ör. "2025 Güz|2026 Güz". */
    val terms: String,
    val isCurrentTerm: Boolean,
    val ratingOverall: Double?,
    val ratingCount: Int,
    val ratingCriteria: String,
)
