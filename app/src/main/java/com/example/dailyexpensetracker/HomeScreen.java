package com.example.dailyexpensetracker;

import android.content.DialogInterface;
import android.content.Intent;
import android.os.Build;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;

import androidx.annotation.NonNull;
import androidx.annotation.RequiresApi;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;

public class HomeScreen extends AppCompatActivity {

    // 定义 RecyclerView 相关变量
    private RecyclerView recyclerView;
    private TransactionAdapter adapter;
    private List<Transaction> transactionList;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_home_screen);

        // 初始化 RecyclerView 列表显示
        initRecyclerView();
    }

    // 专门用来处理列表初始化的方法
    private void initRecyclerView() {
        recyclerView = findViewById(R.id.dashboardRecycler);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        // 生成初始展示数据 (false=收入/绿色, true=支出/红色)
        transactionList = new ArrayList<>();
        transactionList.add(new Transaction("餐饮美食", "25.00", "2025-01-04", true));
        transactionList.add(new Transaction("工资收入", "8000.00", "2025-01-01", false));
        transactionList.add(new Transaction("超市购物", "158.50", "2025-01-03", true));
        transactionList.add(new Transaction("交通出行", "12.00", "2025-01-03", true));
        transactionList.add(new Transaction("房租水电", "2500.00", "2025-01-01", true));
        transactionList.add(new Transaction("兼职收入", "500.00", "2024-12-30", false));
        transactionList.add(new Transaction("请客吃饭", "300.00", "2024-12-28", true));
        transactionList.add(new Transaction("购买衣服", "299.00", "2024-12-25", true));

        adapter = new TransactionAdapter(transactionList);
        recyclerView.setAdapter(adapter);

        // 优化滑动体验
        recyclerView.setHasFixedSize(true);
        recyclerView.setNestedScrollingEnabled(false);
    }

    // --- 界面按钮跳转逻辑 ---

    public void loadAddIncome(View v) {
        startActivity(new Intent(this, AddIncome.class));
    }

    public void loadAddExpense(View v) {
        startActivity(new Intent(this, AddExpense.class));
    }

    public void loadTransactions(View v) {
        startActivity(new Intent(this, Transactions.class));
    }

    public void loadReports(View v) {
        startActivity(new Intent(this, Reports.class));
    }

    public void loadAccounts(View v) {
        Intent intent = new Intent(this, Accounts.class);
        // 如果有携带的数据，则传递过去
        if (getIntent().getExtras() != null) {
            intent.putExtras(getIntent().getExtras());
        }
        startActivity(intent);
    }

    public void loadAboutUs(View v) {
        startActivity(new Intent(this, AboutUs.class));
    }

    // --- 顶部菜单逻辑 ---

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.home_screen_menu, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        int id = item.getItemId();

        // 1. 查看收入
        if (id == R.id.viewIncome) {
            startActivity(new Intent(this, ViewIncome.class));
            return true;
        }
        // 2. 查看支出 (已修复：解开注释并添加跳转)
        else if (id == R.id.viewExpense) {
            startActivity(new Intent(this, ViewExpense.class));
            return true;
        }
        // 3. 添加分类
        else if (id == R.id.addCategoryMenu) {
            startActivity(new Intent(this, AddCategory.class));
            return true;
        }
        // 4. 待办列表
        else if (id == R.id.toDoList) {
            startActivity(new Intent(this, ToDoList.class));
            return true;
        }
        // 5. 设置
        else if (id == R.id.settings) {
            startActivity(new Intent(this, Settings.class));
            return true;
        }
        // 6. 退出登录
        else if (id == R.id.logout) {
            showLogoutDialog();
            return true;
        }

        return super.onOptionsItemSelected(item);
    }

    // 退出确认弹窗逻辑
    private void showLogoutDialog() {
        AlertDialog.Builder bdr = new AlertDialog.Builder(HomeScreen.this);
        bdr.setTitle("退出登录");
        bdr.setMessage("确定要退出应用吗？");
        bdr.setCancelable(false);
        bdr.setPositiveButton("是", new DialogInterface.OnClickListener() {
            @RequiresApi(api = Build.VERSION_CODES.LOLLIPOP)
            @Override
            public void onClick(DialogInterface dialogInterface, int i) {
                // 安全退出：清除任务栈并返回登录界面
                Intent intent = new Intent(HomeScreen.this, Login.class);
                intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                startActivity(intent);
                finish();
            }
        });
        bdr.setNegativeButton("否", (dialogInterface, i) -> dialogInterface.dismiss());
        bdr.create().show();
    }
}