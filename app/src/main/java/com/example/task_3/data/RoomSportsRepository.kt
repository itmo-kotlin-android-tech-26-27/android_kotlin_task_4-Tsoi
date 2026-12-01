package com.example.task_3.data

import androidx.room.withTransaction
import com.example.task_3.data.local.AttendanceEntity
import com.example.task_3.data.local.GroupEntity
import com.example.task_3.data.local.GroupWithDetails
import com.example.task_3.data.local.SectionEntity
import com.example.task_3.data.local.SportsDao
import com.example.task_3.data.local.SportsDatabase
import com.example.task_3.data.local.StudentEntity
import com.example.task_3.data.local.TrainingEntity
import com.example.task_3.data.local.UserEntity
import com.example.task_3.domain.AttendanceEntry
import com.example.task_3.domain.Rule
import com.example.task_3.domain.RuleViolation
import com.example.task_3.domain.SportsGroup
import com.example.task_3.domain.SportsRepository
import com.example.task_3.domain.SportsSection
import com.example.task_3.domain.SportsStudent
import com.example.task_3.domain.SportsUser
import com.example.task_3.domain.TrainingSession
import com.example.task_3.domain.UserRole
import com.example.task_3.domain.validatedName
import java.time.LocalDate
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

@Singleton
class RoomSportsRepository
@Inject
constructor(
    private val database: SportsDatabase,
    private val dao: SportsDao,
) : SportsRepository {
    override suspend fun initialize() = database.withTransaction {
        if (dao.userCount() == 0) seedDemoData(dao)
    }

    override fun observeUsers(): Flow<List<SportsUser>> =
        dao.observeUsers().map { users ->
            users.map { SportsUser(it.id, it.name, it.role) }
        }

    override fun observeSections(userId: Long): Flow<List<SportsSection>> =
        dao.observeSections().map { sections ->
            val user = dao.user(userId) ?: throw RuleViolation(Rule.ACCESS_DENIED)
            sections.map { row ->
                SportsSection(
                    row.section.id,
                    row.section.name,
                    row.section.location,
                    row.groups
                        .filter { user.role == UserRole.ADMIN || it.group.coachId == userId }
                        .map { it.toDomain() }
                        .sortedBy { it.name.lowercase() },
                )
            }
        }

    override suspend fun addSection(actorId: Long, name: String, location: String) =
        database.withTransaction {
            requireAdmin(actorId)
            dao.insertSection(
                SectionEntity(
                    newId(),
                    validatedName(name),
                    validatedName(location),
                    System.currentTimeMillis(),
                )
            )
        }

    override suspend fun deleteSection(actorId: Long, sectionId: String) =
        database.withTransaction {
            requireAdmin(actorId)
            dao.deleteSection(sectionId)
        }

    override suspend fun addCoach(actorId: Long, name: String) {
        database.withTransaction {
            requireAdmin(actorId)
            dao.insertUser(UserEntity(name = validatedName(name), role = UserRole.COACH))
        }
    }

    override suspend fun addGroup(actorId: Long, sectionId: String, name: String) =
        database.withTransaction {
            val actor = dao.user(actorId)
            if (actor?.role != UserRole.COACH) throw RuleViolation(Rule.ACCESS_DENIED)
            if (dao.section(sectionId) == null) throw RuleViolation(Rule.STALE_DATA)
            dao.insertGroup(GroupEntity(newId(), sectionId, actorId, validatedName(name)))
        }

    override suspend fun deleteGroup(actorId: Long, groupId: String) = database.withTransaction {
        requireCoach(actorId, groupId)
        dao.deleteGroup(groupId)
    }

    override suspend fun addStudent(actorId: Long, groupId: String, name: String) =
        database.withTransaction {
            requireCoach(actorId, groupId)
            dao.insertStudents(
                listOf(
                    StudentEntity(
                        newId(),
                        groupId,
                        validatedName(name),
                        LocalDate.now().toEpochDay(),
                    )
                )
            )
        }

    override suspend fun removeStudent(actorId: Long, studentId: String) =
        database.withTransaction {
            val student = dao.student(studentId) ?: throw RuleViolation(Rule.STALE_DATA)
            requireCoach(actorId, student.groupId)
            dao.updateStudent(student.copy(leftOn = LocalDate.now().toEpochDay()))
        }

    override suspend fun saveAttendance(
        actorId: Long,
        groupId: String,
        date: LocalDate,
        presentIds: Set<String>,
    ) = database.withTransaction {
        requireCoach(actorId, groupId)
        if (date.isAfter(LocalDate.now())) throw RuleViolation(Rule.INVALID_DATE)
        val existing = dao.training(groupId, date.toEpochDay())
        val roster =
            if (existing != null) {
                dao.attendance(existing.id).map { it.studentId }.toSet()
            } else {
                dao.students(groupId)
                    .filter {
                        it.joinedOn <= date.toEpochDay() &&
                            (it.leftOn?.let { end -> date.toEpochDay() < end } ?: true)
                    }
                    .map { it.id }
                    .toSet()
            }
        if (roster.isEmpty()) throw RuleViolation(Rule.EMPTY_ROSTER)
        if (!roster.containsAll(presentIds)) throw RuleViolation(Rule.STALE_DATA)
        val training =
            existing
                ?: TrainingEntity(newId(), groupId, date.toEpochDay()).also {
                    dao.insertTraining(it)
                }
        dao.upsertAttendance(roster.map { AttendanceEntity(training.id, it, it in presentIds) })
    }

    override suspend fun deleteTraining(actorId: Long, trainingId: String) =
        database.withTransaction {
            val training = dao.trainingById(trainingId) ?: throw RuleViolation(Rule.STALE_DATA)
            requireCoach(actorId, training.groupId)
            dao.deleteTraining(trainingId)
        }

    private suspend fun requireAdmin(actorId: Long) {
        if (dao.user(actorId)?.role != UserRole.ADMIN) throw RuleViolation(Rule.ACCESS_DENIED)
    }

    private suspend fun requireCoach(actorId: Long, groupId: String) {
        val group = dao.group(groupId) ?: throw RuleViolation(Rule.STALE_DATA)
        if (dao.user(actorId)?.role != UserRole.COACH || group.coachId != actorId) {
            throw RuleViolation(Rule.ACCESS_DENIED)
        }
    }
}

private fun GroupWithDetails.toDomain(): SportsGroup {
    val studentNames = students.associate { it.id to it.name }
    return SportsGroup(
        group.id,
        group.name,
        coach.id,
        coach.name,
        students
            .map {
                SportsStudent(
                    it.id,
                    it.name,
                    LocalDate.ofEpochDay(it.joinedOn),
                    it.leftOn?.let(LocalDate::ofEpochDay),
                )
            }
            .sortedBy { it.name.lowercase() },
        trainings
            .map { row ->
                TrainingSession(
                    row.training.id,
                    LocalDate.ofEpochDay(row.training.date),
                    row.attendance
                        .map {
                            AttendanceEntry(
                                it.studentId,
                                studentNames.getValue(it.studentId),
                                it.present,
                            )
                        }
                        .sortedBy { it.studentName.lowercase() },
                )
            }
            .sortedByDescending { it.date },
    )
}

internal fun newId(): String = UUID.randomUUID().toString()
