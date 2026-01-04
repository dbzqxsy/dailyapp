package com.example.dailyexpensetracker;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.database.Cursor;
import android.os.Bundle;
import android.view.View;
import android.widget.Toast;

import java.util.ArrayList;

public class ViewIncome extends AppCompatActivity {

    private RecyclerView recyclerView;
    private TransactionAdapter adapter;
    private ArrayList<Transaction> transactionList;
    private DBHelper dbHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_view_income);

        // 1. 初始化 RecyclerView
        recyclerView = findViewById(R.id.recyclerView);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        // 2. 初始化数据库和列表
        dbHelper = new DBHelper(this);
        transactionList = new ArrayList<>();

        // 3. 加载数据
        loadData();
    }

    private void loadData() {
        // 这里我们从数据库获取所有数据
        // 注意：你需要确保你的 DBHelper 有 getIncomes() 或者 getAllTransactions() 方法
        // 这里我写一个通用的逻辑，假设通过 getAllTransactions 获取 cursor

        Cursor cursor = dbHelper.getAllTransactions();

        if (cursor != null && cursor.getCount() > 0) {
            while (cursor.moveToNext()) {
                // ⚠️ 注意：这里的列索引(0, 1, 2...)取决于你数据库建表的顺序
                // 请根据你实际的 DBHelper 调整
                // 假设顺序是：ID, UserID, Amount, Category, Date, Notes, Type

                // 这里我们做个筛选，只把“收入”加进列表
                // 假设数据库里有一列叫 type，存的是 "Income" 或 "Expense"
                // 或者你直接调用 dbHelper.getIncomes() 如果有的话

                // 模拟数据读取（你需要替换成真实的列名获取）：
                // String type = cursor.getString(cursor.getColumnIndex("type"));
                // if (type.equals("Income")) { ... }

                // --- 暂时使用演示数据，确保护代码能跑 ---
                // 你连接好数据库列名后，把下面这行解开
                // transactionList.add(new Transaction(category, amount, date, false));
            }
        }

        // 为了让你现在能看到效果，我先加几条假数据
        // isExpense = false 代表收入 (显示绿色)
        transactionList.add(new Transaction("工资", "8000.00", "2025-01-01", false));
        transactionList.add(new Transaction("兼职", "500.00", "2024-12-30", false));
        transactionList.add(new Transaction("奖金", "2000.00", "2024-12-25", false));

        // 4. 设置适配器
        adapter = new TransactionAdapter(transactionList);
        recyclerView.setAdapter(adapter);
    }

    // 响应 XML 左上角的返回按钮
    public void finish(View view) {
        super.finish();
    }
}