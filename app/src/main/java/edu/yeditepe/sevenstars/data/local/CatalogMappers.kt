package edu.yeditepe.sevenstars.data.local

import edu.yeditepe.sevenstars.domain.model.Course
import edu.yeditepe.sevenstars.domain.model.CourseCriterion
import edu.yeditepe.sevenstars.domain.model.CourseStructureTag
import edu.yeditepe.sevenstars.domain.model.Department
import edu.yeditepe.sevenstars.domain.model.Instructor
import edu.yeditepe.sevenstars.domain.model.InstructorCriterion
import edu.yeditepe.sevenstars.domain.model.Offering
import edu.yeditepe.sevenstars.domain.model.RatingSummary

/** Listelerin tek metinde birleştirildiği ayraç (kimlikler ve dönem adları bu karakteri içermez). */
internal const val LIST_SEPARATOR = "|"

/** Kriter haritasında "ADI=değer" çiftlerinin ayracı. */
internal const val PAIR_SEPARATOR = ";"

internal fun <C : Enum<C>> Map<C, Double>.encodeCriteria(): String =
    entries.joinToString(PAIR_SEPARATOR) { "${it.key.name}=${it.value}" }

/** "TEACHING=5.9;GRADING=5.3" metnini haritaya çevirir; tanınmayan ya da bozuk çiftleri atlar. */
internal inline fun <reified C : Enum<C>> String.decodeCriteria(): Map<C, Double> {
    if (isBlank()) return emptyMap()
    val values = enumValues<C>()
    return split(PAIR_SEPARATOR).mapNotNull { pair ->
        val parts = pair.split("=")
        if (parts.size != 2) return@mapNotNull null
        val key = values.firstOrNull { it.name == parts[0] } ?: return@mapNotNull null
        parts[1].toDoubleOrNull()?.let { key to it }
    }.toMap()
}

private fun String.splitList(): List<String> = if (isEmpty()) emptyList() else split(LIST_SEPARATOR)

private fun codeSearchKey(code: String, nameTr: String, nameEn: String?): String =
    normalizeForSearch("$code ${code.replace(" ", "")} $nameTr ${nameEn.orEmpty()}")

// --- Department ---

internal fun Department.toEntity() = DepartmentEntity(id = id, name = name, faculty = faculty)

internal fun DepartmentEntity.toDomain() = Department(id = id, name = name, faculty = faculty)

// --- Course ---

internal fun Course.toEntity() = CourseEntity(
    id = id,
    code = code,
    nameTr = nameTr,
    nameEn = nameEn,
    credits = credits,
    ects = ects,
    departmentId = departmentId,
    faculty = faculty,
    openThisTerm = openThisTerm,
    isElective = isElective,
    ratingOverall = rating.overall,
    ratingCount = rating.count,
    ratingCriteria = rating.criteria.encodeCriteria(),
    structureTags = structureTags.joinToString(LIST_SEPARATOR) { it.name },
    searchKey = codeSearchKey(code, nameTr, nameEn),
)

internal fun CourseEntity.toDomain() = Course(
    id = id,
    code = code,
    nameTr = nameTr,
    nameEn = nameEn,
    credits = credits,
    ects = ects,
    departmentId = departmentId,
    faculty = faculty,
    openThisTerm = openThisTerm,
    isElective = isElective,
    rating = RatingSummary(ratingOverall, ratingCount, ratingCriteria.decodeCriteria<CourseCriterion>()),
    structureTags = structureTags.splitList()
        .mapNotNull { name -> CourseStructureTag.entries.firstOrNull { it.name == name } }
        .toSet(),
)

// --- Instructor ---

internal fun Instructor.toEntity() = InstructorEntity(
    id = id,
    name = name,
    title = title,
    departmentIds = departmentIds.joinToString(LIST_SEPARATOR),
    ratingOverall = rating.overall,
    ratingCount = rating.count,
    ratingCriteria = rating.criteria.encodeCriteria(),
    searchKey = normalizeForSearch(name),
)

internal fun InstructorEntity.toDomain() = Instructor(
    id = id,
    name = name,
    title = title,
    departmentIds = departmentIds.splitList(),
    rating = RatingSummary(ratingOverall, ratingCount, ratingCriteria.decodeCriteria<InstructorCriterion>()),
)

// --- Offering ---

internal fun Offering.toEntity() = OfferingEntity(
    courseId = courseId,
    instructorId = instructorId,
    terms = terms.joinToString(LIST_SEPARATOR),
    isCurrentTerm = isCurrentTerm,
    ratingOverall = rating.overall,
    ratingCount = rating.count,
    ratingCriteria = rating.criteria.encodeCriteria(),
)

internal fun OfferingEntity.toDomain() = Offering(
    courseId = courseId,
    instructorId = instructorId,
    terms = terms.splitList(),
    isCurrentTerm = isCurrentTerm,
    rating = RatingSummary(ratingOverall, ratingCount, ratingCriteria.decodeCriteria<CourseCriterion>()),
)
