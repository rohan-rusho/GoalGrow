package yalovarz.onet.encanto.puzzlegame;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.EditText;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.appcompat.widget.AppCompatButton;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.Set;

public class MainActivity extends AppCompatActivity {

    private EditText inputTask;
    private TaskAdapter taskAdapter;
    private ArrayList<String> taskList = new ArrayList<>();
    private SharedPreferences prefs;
    private TextView emptyView;
    private static final String PREFS_NAME = "GoalGrowPrefs";
    private static final String KEY_YESTERDAY = "yesterday_tasks";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        inputTask = findViewById(R.id.inputTask);
        RecyclerView recyclerTasks = findViewById(R.id.recyclerTasks);
        AppCompatButton btnAddTask = findViewById(R.id.btnAddTask);
        AppCompatButton btnClearAll = findViewById(R.id.btnClearAll);
        AppCompatButton btnReuseYesterday = findViewById(R.id.btnReuseYesterday);
        AppCompatButton btnAboutApp = findViewById(R.id.btnAboutApp);
        emptyView = findViewById(R.id.emptyView);

        prefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);

        // RecyclerView setup
        taskAdapter = new TaskAdapter(taskList);
        recyclerTasks.setLayoutManager(new LinearLayoutManager(this));
        recyclerTasks.setAdapter(taskAdapter);

        updateEmptyView();

        btnAddTask.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String task = inputTask.getText().toString().trim();
                if (!TextUtils.isEmpty(task)) {
                    taskList.add(task);
                    taskAdapter.notifyItemInserted(taskList.size() - 1);
                    inputTask.setText("");
                    updateEmptyView();
                }
            }
        });

        btnClearAll.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                saveYesterdayTasks();
                taskList.clear();
                taskAdapter.notifyDataSetChanged();
                updateEmptyView();
            }
        });

        btnReuseYesterday.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Set<String> yesterday = prefs.getStringSet(KEY_YESTERDAY, null);
                if (yesterday != null) {
                    taskList.clear();
                    taskList.addAll(yesterday);
                    taskAdapter.notifyDataSetChanged();
                    updateEmptyView();
                }
            }
        });

        btnAboutApp.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(MainActivity.this, AboutActivity.class);
                startActivity(intent);
            }
        });
    }

    private void saveYesterdayTasks() {
        Set<String> set = new HashSet<>(taskList);
        prefs.edit().putStringSet(KEY_YESTERDAY, set).apply();
    }

    private void updateEmptyView() {
        if (taskList.isEmpty()) {
            emptyView.setVisibility(View.VISIBLE);
        } else {
            emptyView.setVisibility(View.GONE);
        }
    }
}