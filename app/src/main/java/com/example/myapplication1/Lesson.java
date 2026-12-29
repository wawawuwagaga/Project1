package com.example.myapplication1;

public class Lesson {
    private int id;
    private int lessonNumber;
    private String time;
    private String subjectName;
    private String teacherName;
    private String roomNumber;

    public Lesson(int id, int lessonNumber, String time, String subjectName, String teacherName, String roomNumber) {
        this.id = id;
        this.lessonNumber = lessonNumber;
        this.time = time;
        this.subjectName = subjectName;
        this.teacherName = teacherName;
        this.roomNumber = roomNumber;
    }

    public int getId() { return id; }
    public int getLessonNumber() { return lessonNumber; }
    public String getTime() { return time; }
    public String getSubjectName() { return subjectName; }
    public String getTeacherName() { return teacherName; }
    public String getRoomNumber() { return roomNumber; }
}
