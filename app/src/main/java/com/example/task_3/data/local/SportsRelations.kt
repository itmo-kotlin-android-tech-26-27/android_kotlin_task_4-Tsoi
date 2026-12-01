package com.example.task_3.data.local

import androidx.room.Embedded
import androidx.room.Relation

data class TrainingWithAttendance(
    @Embedded val training: TrainingEntity,
    @Relation(parentColumn = "id", entityColumn = "trainingId")
    val attendance: List<AttendanceEntity>,
)

data class GroupWithDetails(
    @Embedded val group: GroupEntity,
    @Relation(parentColumn = "coachId", entityColumn = "id") val coach: UserEntity,
    @Relation(parentColumn = "id", entityColumn = "groupId") val students: List<StudentEntity>,
    @Relation(parentColumn = "id", entityColumn = "groupId", entity = TrainingEntity::class)
    val trainings: List<TrainingWithAttendance>,
)

data class SectionWithGroups(
    @Embedded val section: SectionEntity,
    @Relation(parentColumn = "id", entityColumn = "sectionId", entity = GroupEntity::class)
    val groups: List<GroupWithDetails>,
)
