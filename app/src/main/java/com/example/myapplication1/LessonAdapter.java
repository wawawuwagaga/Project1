package com.example.myapplication1;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import java.util.List;

public class LessonAdapter extends RecyclerView.Adapter<LessonAdapter.LessonViewHolder> {

    private List<Lesson> lessons;
    private OnLessonLongClickListener longClickListener;

    public interface OnLessonLongClickListener {
        void onLessonLongClick(Lesson lesson);
    }

    public LessonAdapter(List<Lesson> lessons, OnLessonLongClickListener longClickListener) {
        this.lessons = lessons;
        this.longClickListener = longClickListener;
    }

    public void updateData(List<Lesson> newLessons) {
        this.lessons = newLessons;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public LessonViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_lesson, parent, false);
        return new LessonViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull LessonViewHolder holder, int position) {
        Lesson lesson = lessons.get(position);
        holder.tvLessonNum.setText(String.valueOf(lesson.getLessonNumber()));
        holder.tvTime.setText(lesson.getTime());
        holder.tvSubject.setText(lesson.getSubjectName());
        holder.tvTeacher.setText("Преп.: " + lesson.getTeacherName());
        holder.tvRoom.setText("Ауд.: " + lesson.getRoomNumber());

        holder.itemView.setOnLongClickListener(v -> {
            if (longClickListener != null) {
                longClickListener.onLessonLongClick(lesson);
            }
            return true;
        });
    }

    @Override
    public int getItemCount() {
        return lessons.size();
    }

    static class LessonViewHolder extends RecyclerView.ViewHolder {
        TextView tvLessonNum, tvTime, tvSubject, tvTeacher, tvRoom;

        public LessonViewHolder(@NonNull View itemView) {
            super(itemView);
            tvLessonNum = itemView.findViewById(R.id.tvLessonNum);
            tvTime = itemView.findViewById(R.id.tvTime);
            tvSubject = itemView.findViewById(R.id.tvSubject);
            tvTeacher = itemView.findViewById(R.id.tvTeacher);
            tvRoom = itemView.findViewById(R.id.tvRoom);
        }
    }
}
