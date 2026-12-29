package com.example.myapplication1;

import android.app.AlertDialog;
import android.graphics.Color;
import android.os.Bundle;
import android.text.InputType;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.util.ArrayList;
import java.util.List;

public class MainActivity extends AppCompatActivity {

    private DatabaseHelper dbHelper;
    private LessonAdapter adapter;
    private RecyclerView recyclerView;
    private TextView tvEmpty;
    private Spinner spinnerGroups;
    private Button btnDictionaries;
    private Button btnAdminMode;
    private FloatingActionButton fabAddLesson;

    private Button[] dayButtons = new Button[6];
    private int selectedDay = 1; // 1 = Понедельник
    private int selectedGroupId = 1;
    private boolean isAdmin = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        dbHelper = new DatabaseHelper(this);

        recyclerView = findViewById(R.id.recyclerViewSchedule);
        tvEmpty = findViewById(R.id.tvEmpty);
        spinnerGroups = findViewById(R.id.spinnerGroups);
        btnAdminMode = findViewById(R.id.btnAdminMode);
        btnDictionaries = findViewById(R.id.btnDictionaries);
        btnDictionaries.setOnClickListener(v -> showAddDictionaryDialog());

        fabAddLesson = findViewById(R.id.fabAddLesson);


        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        adapter = new LessonAdapter(new ArrayList<>(), lesson -> {
            if (!isAdmin) {
                Toast.makeText(this, "Для удаления включите режим Админа", Toast.LENGTH_SHORT).show();
                return;
            }
            new AlertDialog.Builder(this)
                    .setTitle("Удаление занятия")
                    .setMessage("Удалить пару «" + lesson.getSubjectName() + "»?")
                    .setPositiveButton("Удалить", (dialog, which) -> {
                        dbHelper.deleteLesson(lesson.getId());
                        loadSchedule();
                        Toast.makeText(this, "Занятие удалено", Toast.LENGTH_SHORT).show();
                    })
                    .setNegativeButton("Отмена", null)
                    .show();
        });
        recyclerView.setAdapter(adapter);

        setupGroupSpinner();
        setupDayButtons();
        setupAdminMode();

        fabAddLesson.setOnClickListener(v -> showAddLessonDialog());
    }

    private void setupGroupSpinner() {
        List<String> groups = dbHelper.getAllNames("study_groups", "name");
        ArrayAdapter<String> groupAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, groups);
        groupAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerGroups.setAdapter(groupAdapter);

        spinnerGroups.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                String groupName = groups.get(position);
                selectedGroupId = dbHelper.getIdByName("study_groups", "name", groupName);
                loadSchedule();
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {}
        });
    }

    private void setupDayButtons() {
        int[] btnIds = {R.id.btnDay1, R.id.btnDay2, R.id.btnDay3, R.id.btnDay4, R.id.btnDay5, R.id.btnDay6};
        for (int i = 0; i < 6; i++) {
            final int dayIndex = i + 1;
            dayButtons[i] = findViewById(btnIds[i]);
            dayButtons[i].setOnClickListener(v -> {
                selectedDay = dayIndex;
                updateDayButtonsUI();
                loadSchedule();
            });
        }
        updateDayButtonsUI();
    }

    private void updateDayButtonsUI() {
        for (int i = 0; i < 6; i++) {
            if (i + 1 == selectedDay) {
                dayButtons[i].setBackgroundColor(Color.parseColor("#1A73E8"));
                dayButtons[i].setTextColor(Color.WHITE);
            } else {
                dayButtons[i].setBackgroundColor(Color.parseColor("#E8F0FE"));
                dayButtons[i].setTextColor(Color.parseColor("#1A73E8"));
            }
        }
    }

    private void setupAdminMode() {
        btnAdminMode.setOnClickListener(v -> {
            if (isAdmin) {
                isAdmin = false;
                btnAdminMode.setText("Админ: ВЫКЛ");
                fabAddLesson.setVisibility(View.GONE);
                btnDictionaries.setVisibility(View.GONE);
                Toast.makeText(this, "Вы вышли из режима администратора", Toast.LENGTH_SHORT).show();
            } else {
                EditText input = new EditText(this);
                input.setInputType(InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_VARIATION_PASSWORD);
                input.setHint("Введите пароль (1234)");

                new AlertDialog.Builder(this)
                        .setTitle("Вход для администратора")
                        .setView(input)
                        .setPositiveButton("Войти", (dialog, which) -> {
                            if ("1234".equals(input.getText().toString())) {
                                isAdmin = true;
                                btnAdminMode.setText("Админ: ВКЛ");
                                fabAddLesson.setVisibility(View.VISIBLE);
                                btnDictionaries.setVisibility(View.VISIBLE);
                                Toast.makeText(this, "Режим администратора активирован", Toast.LENGTH_SHORT).show();
                            } else {
                                Toast.makeText(this, "Неверный пароль!", Toast.LENGTH_SHORT).show();
                            }
                        })
                        .setNegativeButton("Отмена", null)
                        .show();
            }
        });
    }

    private void loadSchedule() {
        List<Lesson> lessons = dbHelper.getScheduleForGroup(selectedGroupId, selectedDay);
        adapter.updateData(lessons);
        if (lessons.isEmpty()) {
            tvEmpty.setVisibility(View.VISIBLE);
            recyclerView.setVisibility(View.GONE);
        } else {
            tvEmpty.setVisibility(View.GONE);
            recyclerView.setVisibility(View.VISIBLE);
        }
    }

    private void showAddLessonDialog() {
        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(50, 30, 50, 10);

        // Выбор номера пары
        Spinner spNum = new Spinner(this);
        String[] nums = {"1 пара (08:30)", "2 пара (10:15)", "3 пара (12:20)", "4 пара (14:05)", "5 пара (15:50)"};
        spNum.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, nums));

        // Выбор предмета
        Spinner spSubject = new Spinner(this);
        List<String> subjects = dbHelper.getAllNames("subjects", "name");
        spSubject.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, subjects));

        // Выбор преподавателя
        Spinner spTeacher = new Spinner(this);
        List<String> teachers = dbHelper.getAllNames("teachers", "full_name");
        spTeacher.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, teachers));

        // Выбор аудитории
        Spinner spRoom = new Spinner(this);
        List<String> rooms = dbHelper.getAllNames("rooms", "number");
        spRoom.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, rooms));

        layout.addView(createLabel("Номер пары:"));
        layout.addView(spNum);
        layout.addView(createLabel("Дисциплина:"));
        layout.addView(spSubject);
        layout.addView(createLabel("Преподаватель:"));
        layout.addView(spTeacher);
        layout.addView(createLabel("Аудитория:"));
        layout.addView(spRoom);

        new AlertDialog.Builder(this)
                .setTitle("Добавить пару")
                .setView(layout)
                .setPositiveButton("Сохранить", (dialog, which) -> {
                    int lessonNum = spNum.getSelectedItemPosition() + 1;
                    int subId = dbHelper.getIdByName("subjects", "name", subjects.get(spSubject.getSelectedItemPosition()));
                    int teachId = dbHelper.getIdByName("teachers", "full_name", teachers.get(spTeacher.getSelectedItemPosition()));
                    int roomId = dbHelper.getIdByName("rooms", "number", rooms.get(spRoom.getSelectedItemPosition()));

                    String result = dbHelper.addLesson(selectedDay, lessonNum, selectedGroupId, subId, teachId, roomId);
                    if ("OK".equals(result)) {
                        loadSchedule();
                        Toast.makeText(this, "Пара успешно добавлена!", Toast.LENGTH_SHORT).show();
                    } else {
                        Toast.makeText(this, result, Toast.LENGTH_LONG).show();
                    }
                })
                .setNegativeButton("Отмена", null)
                .show();
    }

    private TextView createLabel(String text) {
        TextView tv = new TextView(this);
        tv.setText(text);
        tv.setPadding(0, 20, 0, 5);
        tv.setTextColor(Color.DKGRAY);
        return tv;
    }

    private void showAddDictionaryDialog() {
        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(50, 30, 50, 10);

        Spinner spCategory = new Spinner(this);
        String[] categories = {"Учебная группа", "Преподаватель", "Дисциплина (предмет)", "Аудитория"};
        spCategory.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, categories));

        EditText etValue = new EditText(this);
        etValue.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_CAP_SENTENCES);
        etValue.setHint("Введите новое название (на русском)");

        Spinner spExistingItems = new Spinner(this);

        // Обновление списка существующих записей при смене категории
        spCategory.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                String[] target = getTableAndColumn(position);
                List<String> items = dbHelper.getAllNames(target[0], target[1]);
                spExistingItems.setAdapter(new ArrayAdapter<>(MainActivity.this, android.R.layout.simple_spinner_dropdown_item, items));
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {}
        });

        layout.addView(createLabel("1. Выберите раздел базы:"));
        layout.addView(spCategory);
        layout.addView(createLabel("2. Добавить новую запись:"));
        layout.addView(etValue);
        layout.addView(createLabel("3. Или выберите запись для удаления:"));
        layout.addView(spExistingItems);

        new AlertDialog.Builder(this)
                .setTitle("Управление справочниками")
                .setView(layout)
                .setPositiveButton("Добавить", (dialog, which) -> {
                    String text = etValue.getText().toString();
                    int pos = spCategory.getSelectedItemPosition();
                    String[] target = getTableAndColumn(pos);

                    if (dbHelper.addDictionaryItem(target[0], target[1], text)) {
                        Toast.makeText(this, "Успешно добавлено!", Toast.LENGTH_SHORT).show();
                        if (pos == 0) setupGroupSpinner();
                    } else {
                        Toast.makeText(this, "Ошибка: пустое поле или запись уже есть", Toast.LENGTH_SHORT).show();
                    }
                })
                .setNeutralButton("Удалить выбранное", (dialog, which) -> {
                    if (spExistingItems.getSelectedItem() == null) {
                        Toast.makeText(this, "Список пуст", Toast.LENGTH_SHORT).show();
                        return;
                    }
                    int pos = spCategory.getSelectedItemPosition();
                    if (pos == 0 && spExistingItems.getCount() <= 1) {
                        Toast.makeText(this, "Нельзя удалить последнюю группу!", Toast.LENGTH_SHORT).show();
                        return;
                    }

                    String selectedItem = spExistingItems.getSelectedItem().toString();
                    String[] target = getTableAndColumn(pos);

                    if (dbHelper.deleteDictionaryItem(target[0], target[1], selectedItem)) {
                        Toast.makeText(this, "Удалено: " + selectedItem, Toast.LENGTH_SHORT).show();
                        if (pos == 0) setupGroupSpinner();
                        loadSchedule(); // Перезагружаем расписание на случай, если удалились связанные пары
                    } else {
                        Toast.makeText(this, "Не удалось удалить запись", Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton("Отмена", null)
                .show();
    }

    // Вспомогательный метод для определения таблицы и столбца по номеру пункта
    private String[] getTableAndColumn(int categoryPos) {
        switch (categoryPos) {
            case 1: return new String[]{"teachers", "full_name"};
            case 2: return new String[]{"subjects", "name"};
            case 3: return new String[]{"rooms", "number"};
            default: return new String[]{"study_groups", "name"};
        }
    }


}
