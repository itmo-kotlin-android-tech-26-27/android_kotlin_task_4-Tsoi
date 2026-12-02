package com.example.task_3

import android.content.Context

internal fun createLegacyDatabase(context: Context, name: String) {
    context.openOrCreateDatabase(name, Context.MODE_PRIVATE, null).use { db ->
        LEGACY_SCHEMA.forEach(db::execSQL)
        db.execSQL(
            "INSERT INTO users(id,name,role) VALUES(1,'Администратор','ADMIN'),(2,'Старый тренер','COACH')"
        )
        db.execSQL("INSERT INTO sections VALUES('section','Старая секция','Старая площадка',1)")
        db.execSQL("INSERT INTO sports_groups VALUES('group','section',2,'Старая группа')")
        db.execSQL("INSERT INTO students VALUES('student','group','Старый ученик',0,NULL)")
        db.execSQL("INSERT INTO trainings VALUES('training','group',1)")
        db.execSQL("INSERT INTO attendance VALUES('training','student',1)")
        db.version = 1
    }
}

private val LEGACY_SCHEMA =
    listOf(
        "CREATE TABLE users (id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, name TEXT NOT NULL, role TEXT NOT NULL)",
        "CREATE TABLE sections (id TEXT NOT NULL PRIMARY KEY, name TEXT NOT NULL, location TEXT NOT NULL, createdAt INTEGER NOT NULL)",
        """CREATE TABLE sports_groups (id TEXT NOT NULL PRIMARY KEY, sectionId TEXT NOT NULL, coachId INTEGER NOT NULL, name TEXT NOT NULL,
        FOREIGN KEY(sectionId) REFERENCES sections(id) ON UPDATE NO ACTION ON DELETE CASCADE,
        FOREIGN KEY(coachId) REFERENCES users(id) ON UPDATE NO ACTION ON DELETE RESTRICT)""",
        "CREATE INDEX index_sports_groups_sectionId ON sports_groups(sectionId)",
        "CREATE INDEX index_sports_groups_coachId ON sports_groups(coachId)",
        """CREATE TABLE students (id TEXT NOT NULL PRIMARY KEY, groupId TEXT NOT NULL, name TEXT NOT NULL, joinedOn INTEGER NOT NULL, leftOn INTEGER,
        FOREIGN KEY(groupId) REFERENCES sports_groups(id) ON UPDATE NO ACTION ON DELETE CASCADE)""",
        "CREATE INDEX index_students_groupId ON students(groupId)",
        """CREATE TABLE trainings (id TEXT NOT NULL PRIMARY KEY, groupId TEXT NOT NULL, date INTEGER NOT NULL,
        FOREIGN KEY(groupId) REFERENCES sports_groups(id) ON UPDATE NO ACTION ON DELETE CASCADE)""",
        "CREATE UNIQUE INDEX index_trainings_groupId_date ON trainings(groupId,date)",
        """CREATE TABLE attendance (trainingId TEXT NOT NULL, studentId TEXT NOT NULL, present INTEGER NOT NULL, PRIMARY KEY(trainingId,studentId),
        FOREIGN KEY(trainingId) REFERENCES trainings(id) ON UPDATE NO ACTION ON DELETE CASCADE,
        FOREIGN KEY(studentId) REFERENCES students(id) ON UPDATE NO ACTION ON DELETE CASCADE)""",
        "CREATE INDEX index_attendance_studentId ON attendance(studentId)",
    )
