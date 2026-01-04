package com.example.dailyexpensetracker;

import android.content.Context;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.io.FileOutputStream;
import java.io.IOException;

public class ToDoList extends AppCompatActivity {

    private EditText taskEt;
    private Button addTaskBtn;
    private String filename = "list.txt";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_to_do_list);

        // 绑定 ID (对应新 XML 中的 ID)
        taskEt = findViewById(R.id.task);
        addTaskBtn = findViewById(R.id.addTask);

        addTaskBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                String task = taskEt.getText().toString();

                // 优化逻辑：检查是否为空字符串，并去除首尾空格
                if (task.trim().isEmpty()) {
                    taskEt.requestFocus();
                    taskEt.setError("任务内容不能为空"); // 提示语改成中文
                } else {
                    try {
                        // 写入文件逻辑 (保持不变)
                        FileOutputStream fos = openFileOutput(filename, Context.MODE_APPEND);
                        String data = task + "\n";
                        fos.write(data.getBytes());
                        fos.flush();
                        fos.close();

                        Toast.makeText(getApplicationContext(), "已添加到待办清单！", Toast.LENGTH_SHORT).show();
                        taskEt.setText(""); // 清空输入框

                    } catch (IOException e) {
                        e.printStackTrace();
                        Toast.makeText(getApplicationContext(), "保存失败", Toast.LENGTH_SHORT).show();
                    }
                }
            }
        });
    }

    // --- 关键修改 ---
    // 响应 XML 中左上角返回按钮的 android:onClick="finish"
    // 如果没有这个方法，点击返回图标会导致程序崩溃
    public void finish(View view) {
        super.finish(); // 调用系统原生的关闭页面方法
    }
}