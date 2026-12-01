package com.example.task_3.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import androidx.room.Upsert
import kotlinx.coroutines.flow.Flow

@Dao
interface SportsDao {
    @Query("SELECT * FROM users ORDER BY role, name COLLATE NOCASE, id")
    fun observeUsers(): Flow<List<UserEntity>>

    @Transaction
    @Query("SELECT * FROM sections ORDER BY createdAt, id")
    fun observeSections(): Flow<List<SectionWithGroups>>

    @Query("SELECT COUNT(*) FROM users") suspend fun userCount(): Int

    @Query("SELECT * FROM users WHERE id = :id") suspend fun user(id: Long): UserEntity?

    @Query("SELECT * FROM sports_groups WHERE id = :id") suspend fun group(id: String): GroupEntity?

    @Query("SELECT * FROM sections WHERE id = :id") suspend fun section(id: String): SectionEntity?

    @Query("SELECT * FROM students WHERE id = :id") suspend fun student(id: String): StudentEntity?

    @Query("SELECT * FROM students WHERE groupId = :groupId")
    suspend fun students(groupId: String): List<StudentEntity>

    @Query("SELECT * FROM trainings WHERE groupId = :groupId AND date = :date")
    suspend fun training(groupId: String, date: Long): TrainingEntity?

    @Query("SELECT * FROM trainings WHERE id = :id")
    suspend fun trainingById(id: String): TrainingEntity?

    @Query("SELECT * FROM attendance WHERE trainingId = :trainingId")
    suspend fun attendance(trainingId: String): List<AttendanceEntity>

    @Insert suspend fun insertUser(user: UserEntity): Long

    @Insert suspend fun insertSection(section: SectionEntity)

    @Insert suspend fun insertGroup(group: GroupEntity)

    @Insert suspend fun insertStudents(students: List<StudentEntity>)

    @Insert suspend fun insertTraining(training: TrainingEntity)

    @Upsert suspend fun upsertAttendance(attendance: List<AttendanceEntity>)

    @Update suspend fun updateStudent(student: StudentEntity)

    @Query("DELETE FROM sections WHERE id = :id") suspend fun deleteSection(id: String)

    @Query("DELETE FROM sports_groups WHERE id = :id") suspend fun deleteGroup(id: String)

    @Query("DELETE FROM trainings WHERE id = :id") suspend fun deleteTraining(id: String)
}
