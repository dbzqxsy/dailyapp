package com.example.dailyexpensetracker;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.database.Cursor;
import android.os.Bundle;
import android.view.View;
import android.widget.Toast;

import java.util.ArrayList;

public class ViewExpense extends AppCompatActivity {

    private RecyclerView recyclerView;
    private TransactionAdapter adapter;
    private ArrayList<Transaction> transactionList;
    private DBHelper dbHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_view_expense);

        // 1. 初始化 RecyclerView
        recyclerView = findViewById(R.id.recyclerView);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        dbHelper = new DBHelper(this);
        transactionList = new ArrayList<>();

        loadData();
    }

    private void loadData() {
        // 1. 调用 DBHelper 里刚刚写好的 getExpenses() 方法
        Cursor cursor = dbHelper.getExpenses();

        if (cursor != null && cursor.getCount() > 0) {
            while (cursor.moveToNext()) {
                // 2. 读取数据
                // 根据 DBHelper 里的 getExpenses SQL 语句：
                // SELECT * FROM Expense_Details
                // 列顺序通常是：0:ExpenseId, 1:UserId, 2:Amount, 3:CategoryName, 4:PaymentMethod, 5:Date, 6:Notes

                String amount = cursor.getString(2);   // 第3列：金额
                String category = cursor.getString(3); // 第4列：分类
                // String payment = cursor.getString(4); // 第5列：支付方式 (如果需要显示可以取)
                String date = cursor.getString(5);     // 第6列：日期

                // 3. 添加到列表
                // 注意最后一个参数是 true，表示这是“支出”，会显示红色
                transactionList.add(new Transaction(category, amount, date, true));
            }
        } else {
            Toast.makeText(this, "暂无支出记录", Toast.LENGTH_SHORT).show();
        }

        adapter = new TransactionAdapter(transactionList);
        recyclerView.setAdapter(adapter);
    }

    // 响应 XML 左上角的返回按钮
    public void finish(View view) {
        super.finish();
    }
}