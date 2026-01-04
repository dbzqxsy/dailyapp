package com.example.dailyexpensetracker;

import android.content.Intent;
import android.content.SharedPreferences;
import android.database.Cursor;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

public class Transactions extends AppCompatActivity {

    private RecyclerView recyclerView;
    private TransactionAdapter adapter;
    private List<Transaction> transactionList = new ArrayList<>();
    private int userId = -1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_transactions);

        // 1. 初始化 RecyclerView
        recyclerView = findViewById(R.id.transactionList);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        // 2. 获取用户ID
        DBHelper dbh = new DBHelper(getApplicationContext());
        SharedPreferences sp = getSharedPreferences("spLoginDetails", MODE_PRIVATE);
        String email = sp.getString("spEmail", "");
        userId = dbh.getUserId(email);

        // 3. 加载并转换数据
        loadDataFromDB(dbh);

        // 4. 设置适配器
        adapter = new TransactionAdapter(transactionList);
        recyclerView.setAdapter(adapter);
    }

    private void loadDataFromDB(DBHelper dbh) {
        transactionList.clear();

        // 获取原始的字符串列表
        List<String> rawIncome = dbh.getAllIncome(this, userId);
        List<String> rawExpense = dbh.getAllExpense(this, userId);

        // --- 数据转换核心逻辑 ---
        // 因为你的 DBHelper 返回的是字符串，我们需要手动解析它
        // 假设格式大概是: "Category \n Amount \n Date" (这是通常 ListArrayAdapter 的默认格式)
        // 如果你的格式不同，这里可能需要微调 split 的逻辑

        for (String item : rawIncome) {
            transactionList.add(parseStringToTransaction(item, false));
        }

        for (String item : rawExpense) {
            transactionList.add(parseStringToTransaction(item, true));
        }

        // 按日期排序 (最新的在前面)
        Collections.sort(transactionList, new Comparator<Transaction>() {
            @Override
            public int compare(Transaction t1, Transaction t2) {
                // 这里简单按字符串比较，最好是转成 Date 对象比较，但为了防止崩溃先这样做
                return t2.getDate().compareTo(t1.getDate());
            }
        });
    }

    // 辅助方法：把旧的字符串转成新的 Transaction 对象
    private Transaction parseStringToTransaction(String rawString, boolean isExpense) {
        // 防止空数据崩溃
        if (rawString == null) return new Transaction("未知", "0.00", "", isExpense);

        String category = "一般";
        String amount = "0.00";
        String date = "";

        try {
            // 尝试按换行符分割 (这是 ArrayAdapter 默认的 toString 行为)
            // 如果你的 DBHelper 里是自己拼的字符串，比如 "Category - Amount - Date"
            // 请把 split("\n") 改成 split("-")
            String[] parts = rawString.split("\n");

            if (parts.length >= 1) category = parts[0];
            if (parts.length >= 2) amount = parts[1];
            if (parts.length >= 3) date = parts[2];

            // 这是一个兜底处理：如果分割失败，直接把整个字符串当做分类显示，防止空白
            if (parts.length == 1) {
                category = rawString;
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return new Transaction(category, amount, date, isExpense);
    }

    // --- 顶部菜单 (保持不变) ---
    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        menu.add(0, 101, 0, "导出 CSV").setShowAsAction(MenuItem.SHOW_AS_ACTION_IF_ROOM);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == 101) {
            performExport();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    private void performExport() {
        DBHelper dbh = new DBHelper(this);
        // 注意：确保你的 DBHelper 里有 getTransactionCursor 这个方法
        // 如果没有，你需要先把 DBHelper 完善一下，或者暂时注释掉这行
        try {
            Cursor cursor = dbh.getTransactionCursor(userId);
            if (cursor != null) {
                ExportUtils.exportToCSV(this, cursor);
            } else {
                Toast.makeText(this, "没有数据可导出", Toast.LENGTH_SHORT).show();
            }
        } catch (Exception e) {
            Toast.makeText(this, "导出功能需要更新 DBHelper", Toast.LENGTH_SHORT).show();
        }
    }

    public void loadHomepage(View view) {
        Intent intent = new Intent(this, HomeScreen.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
        startActivity(intent);
    }
}