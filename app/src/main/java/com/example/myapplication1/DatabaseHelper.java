package com.example.myapplication1;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import java.util.ArrayList;
import java.util.List;

public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "college_schedule.db";
    private static final int DATABASE_VERSION = 1;

    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE study_groups (id INTEGER PRIMARY KEY AUTOINCREMENT, name TEXT UNIQUE)");
        db.execSQL("CREATE TABLE teachers (id INTEGER PRIMARY KEY AUTOINCREMENT, full_name TEXT)");
        db.execSQL("CREATE TABLE subjects (id INTEGER PRIMARY KEY AUTOINCREMENT, name TEXT)");
        db.execSQL("CREATE TABLE rooms (id INTEGER PRIMARY KEY AUTOINCREMENT, number TEXT)");
        db.execSQL("CREATE TABLE schedule (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "day_of_week INTEGER, " +
                "lesson_num INTEGER, " +
                "group_id INTEGER, " +
                "subject_id INTEGER, " +
                "teacher_id INTEGER, " +
                "room_id INTEGER)");

        seedTestData(db);
    }

    private void seedTestData(SQLiteDatabase db) {
        db.execSQL("INSERT INTO study_groups (name) VALUES ('ИС-21'), ('ПКС-32')");
        db.execSQL("INSERT INTO teachers (full_name) VALUES ('Иванов И.И.'), ('Петрова А.С.'), ('Сидоров В.В.')");
        db.execSQL("INSERT INTO subjects (name) VALUES ('Разработка мобильных приложений'), ('Базы данных'), ('Операционные системы'), ('Физкультура')");
        db.execSQL("INSERT INTO rooms (number) VALUES ('304'), ('215'), ('401'), ('Спортзал')");

        // Пары для группы ИС-21 (id = 1) на Понедельник (day_of_week = 1)
        db.execSQL("INSERT INTO schedule (day_of_week, lesson_num, group_id, subject_id, teacher_id, room_id) VALUES (1, 1, 1, 1, 1, 1)");
        db.execSQL("INSERT INTO schedule (day_of_week, lesson_num, group_id, subject_id, teacher_id, room_id) VALUES (1, 2, 1, 2, 2, 2)");
        db.execSQL("INSERT INTO schedule (day_of_week, lesson_num, group_id, subject_id, teacher_id, room_id) VALUES (1, 3, 1, 4, 3, 4)");

        // Пары для группы ИС-21 (id = 1) на Вторник (day_of_week = 2)
        db.execSQL("INSERT INTO schedule (day_of_week, lesson_num, group_id, subject_id, teacher_id, room_id) VALUES (2, 1, 1, 3, 1, 3)");
        db.execSQL("INSERT INTO schedule (day_of_week, lesson_num, group_id, subject_id, teacher_id, room_id) VALUES (2, 2, 1, 1, 1, 1)");
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS schedule");
        db.execSQL("DROP TABLE IF EXISTS study_groups");
        db.execSQL("DROP TABLE IF EXISTS teachers");
        db.execSQL("DROP TABLE IF EXISTS subjects");
        db.execSQL("DROP TABLE IF EXISTS rooms");
        onCreate(db);
    }

    public static String getBellTime(int lessonNum) {
        switch (lessonNum) {
            case 1: return "08:30 – 10:05";
            case 2: return "10:15 – 11:50";
            case 3: return "12:20 – 13:55";
            case 4: return "14:05 – 15:40";
            case 5: return "15:50 – 17:25";
            default: return "Время не указано";
        }
    }

    public List<Lesson> getScheduleForGroup(int groupId, int dayOfWeek) {
        List<Lesson> lessons = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();

        String query = "SELECT s.id, s.lesson_num, sub.name, t.full_name, r.number " +
                "FROM schedule s " +
                "JOIN subjects sub ON s.subject_id = sub.id " +
                "JOIN teachers t ON s.teacher_id = t.id " +
                "JOIN rooms r ON s.room_id = r.id " +
                "WHERE s.group_id = ? AND s.day_of_week = ? " +
                "ORDER BY s.lesson_num ASC";

        Cursor cursor = db.rawQuery(query, new String[]{String.valueOf(groupId), String.valueOf(dayOfWeek)});

        if (cursor.moveToFirst()) {
            do {
                int id = cursor.getInt(0);
                int lessonNum = cursor.getInt(1);
                String subject = cursor.getString(2);
                String teacher = cursor.getString(3);
                String room = cursor.getString(4);

                lessons.add(new Lesson(id, lessonNum, getBellTime(lessonNum), subject, teacher, room));
            } while (cursor.moveToNext());
        }
        cursor.close();
        return lessons;
    }

    public String addLesson(int day, int lessonNum, int groupId, int subjectId, int teacherId, int roomId) {
        SQLiteDatabase db = this.getWritableDatabase();

        Cursor cGroup = db.rawQuery("SELECT id FROM schedule WHERE day_of_week=? AND lesson_num=? AND group_id=?",
                new String[]{String.valueOf(day), String.valueOf(lessonNum), String.valueOf(groupId)});
        if (cGroup.getCount() > 0) {
            cGroup.close();
            return "Ошибка: у этой группы уже есть пара в это время!";
        }
        cGroup.close();

        Cursor cRoom = db.rawQuery("SELECT id FROM schedule WHERE day_of_week=? AND lesson_num=? AND room_id=?",
                new String[]{String.valueOf(day), String.valueOf(lessonNum), String.valueOf(roomId)});
        if (cRoom.getCount() > 0) {
            cRoom.close();
            return "Ошибка: аудитория уже занята!";
        }
        cRoom.close();

        Cursor cTeacher = db.rawQuery("SELECT id FROM schedule WHERE day_of_week=? AND lesson_num=? AND teacher_id=?",
                new String[]{String.valueOf(day), String.valueOf(lessonNum), String.valueOf(teacherId)});
        if (cTeacher.getCount() > 0) {
            cTeacher.close();
            return "Ошибка: преподаватель ведет другую пару!";
        }
        cTeacher.close();

        ContentValues values = new ContentValues();
        values.put("day_of_week", day);
        values.put("lesson_num", lessonNum);
        values.put("group_id", groupId);
        values.put("subject_id", subjectId);
        values.put("teacher_id", teacherId);
        values.put("room_id", roomId);

        db.insert("schedule", null, values);
        return "OK";
    }

    public void deleteLesson(int scheduleId) {
        SQLiteDatabase db = this.getWritableDatabase();
        db.delete("schedule", "id=?", new String[]{String.valueOf(scheduleId)});
    }

    // Получение списка строк из любой таблицы (для выпадающих списков)
    public List<String> getAllNames(String tableName, String columnName) {
        List<String> list = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT " + columnName + " FROM " + tableName + " ORDER BY id ASC", null);
        if (cursor.moveToFirst()) {
            do {
                list.add(cursor.getString(0));
            } while (cursor.moveToNext());
        }
        cursor.close();
        return list;
    }

    // Получение ID записи по её названию
    public int getIdByName(String tableName, String columnName, String value) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT id FROM " + tableName + " WHERE " + columnName + "=?", new String[]{value});
        int id = 1;
        if (cursor.moveToFirst()) {
            id = cursor.getInt(0);
        }
        cursor.close();
        return id;
    }

    // Универсальное добавление записи в справочник (группы, преподаватели, предметы, аудитории)
    public boolean addDictionaryItem(String tableName, String columnName, String value) {
        if (value == null || value.trim().isEmpty()) return false;
        String cleanValue = value.trim();

        SQLiteDatabase db = this.getWritableDatabase();
        Cursor cursor = db.rawQuery("SELECT id FROM " + tableName + " WHERE " + columnName + "=? COLLATE NOCASE", new String[]{cleanValue});
        if (cursor.getCount() > 0) {
            cursor.close();
            return false;
        }
        cursor.close();

        ContentValues values = new ContentValues();
        values.put(columnName, cleanValue);
        long result = db.insert(tableName, null, values);
        return result != -1;
    }


    // Удаление записи из справочника (группы, преподавателя, предмета или аудитории)
    public boolean deleteDictionaryItem(String tableName, String columnName, String value) {
        if (value == null || value.trim().isEmpty()) return false;
        SQLiteDatabase db = this.getWritableDatabase();

        int id = getIdByName(tableName, columnName, value);

        String scheduleForeignKey = null;
        if ("study_groups".equals(tableName)) scheduleForeignKey = "group_id";
        else if ("teachers".equals(tableName)) scheduleForeignKey = "teacher_id";
        else if ("subjects".equals(tableName)) scheduleForeignKey = "subject_id";
        else if ("rooms".equals(tableName)) scheduleForeignKey = "room_id";

        if (scheduleForeignKey != null) {
            db.delete("schedule", scheduleForeignKey + "=?", new String[]{String.valueOf(id)});
        }

        int rowsDeleted = db.delete(tableName, "id=?", new String[]{String.valueOf(id)});
        return rowsDeleted > 0;
    }

}
