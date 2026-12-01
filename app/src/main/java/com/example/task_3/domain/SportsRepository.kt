package com.example.task_3.domain

import java.time.LocalDate
import kotlinx.coroutines.flow.Flow

interface SportsRepository {
    suspend fun initialize()

    fun observeUsers(): Flow<List<SportsUser>>

    fun observeSections(userId: Long): Flow<List<SportsSection>>

    suspend fun addSection(actorId: Long, name: String, location: String)

    suspend fun deleteSection(actorId: Long, sectionId: String)

    suspend fun addCoach(actorId: Long, name: String)

    suspend fun addGroup(actorId: Long, sectionId: String, name: String)

    suspend fun deleteGroup(actorId: Long, groupId: String)

    suspend fun addStudent(actorId: Long, groupId: String, name: String)

    suspend fun removeStudent(actorId: Long, studentId: String)

    suspend fun saveAttendance(
        actorId: Long,
        groupId: String,
        date: LocalDate,
        presentIds: Set<String>,
    )

    suspend fun deleteTraining(actorId: Long, trainingId: String)
}
