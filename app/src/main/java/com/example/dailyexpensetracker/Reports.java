package com.example.dailyexpensetracker;

import android.content.SharedPreferences;
import android.graphics.Color;
import android.os.Bundle;
import android.view.View;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

// 引入图表库 (MPAndroidChart)
import com.github.mikephil.charting.charts.PieChart;
import com.github.mikephil.charting.data.PieData;
import com.github.mikephil.charting.data.PieDataSet;
import com.github.mikephil.charting.data.PieEntry;
import com.github.mikephil.charting.utils.ColorTemplate;

import java.util.List;

public class Reports extends AppCompatActivity {

    private PieChart pieChart;
    private DBHelper dbHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_reports);

        // 初始化数据库工具
        dbHelper = new DBHelper(this);

        // 绑定图表控件
        pieChart = findViewById(R.id.pieChart);

        // 获取当前登录用户的 ID
        SharedPreferences sp = getSharedPreferences("spLoginDetails", MODE_PRIVATE);
        String email = sp.getString("spEmail", "");

        if (email.isEmpty()) {
            Toast.makeText(this, "请先登录", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        // 调用数据库获取ID
        int userId = dbHelper.getUserId(email);

        // 加载图表数据
        setupPieChart(userId);
    }

    private void setupPieChart(int userId) {
        // 1. 从数据库获取数据
        List<PieEntry> entries = dbHelper.getExpenseCategoryData(userId);

        // 2. 如果没有数据，显示提示
        if (entries.isEmpty()) {
            pieChart.setNoDataText("暂无支出记录，快去记一笔吧！");
            pieChart.setNoDataTextColor(Color.parseColor("#999999")); // 浅灰色提示
            pieChart.setData(null);
            pieChart.invalidate(); // 刷新
            return;
        }

        // 3. 配置数据集
        PieDataSet dataSet = new PieDataSet(entries, "");

        // 设置颜色模板 (使用多彩颜色)
        dataSet.setColors(ColorTemplate.MATERIAL_COLORS);
        dataSet.setValueTextColor(Color.WHITE); // 数据文字设为白色
        dataSet.setValueTextSize(14f);

        // 设置切片间距，让饼图看起来有一条缝隙，更现代
        dataSet.setSliceSpace(3f);
        dataSet.setSelectionShift(5f);

        PieData data = new PieData(dataSet);

        // 4. 配置图表外观
        pieChart.setData(data);
        pieChart.getDescription().setEnabled(false); // 隐藏右下角的英文描述

        // 设置圆环中间的文字
        pieChart.setCenterText("支出\n统计");
        pieChart.setCenterTextSize(16f);
        pieChart.setCenterTextColor(Color.parseColor("#333333"));

        // 设置为空心圆环样式
        pieChart.setDrawHoleEnabled(true);
        pieChart.setHoleColor(Color.WHITE); // 中间是白色的
        pieChart.setHoleRadius(50f); // 中间空心圆的大小
        pieChart.setTransparentCircleRadius(55f); // 半透明光晕的大小

        // 去掉图例 (如果分类太多，图例会很乱，建议去掉或自行调整)
        pieChart.getLegend().setEnabled(true);

        // 5. 添加动画并显示
        pieChart.animateY(1000); // Y轴动画1秒
        pieChart.invalidate(); // 刷新渲染
    }

    // ★★★ 关键：响应 XML 左上角返回按钮的 onClick="finish" ★★★
    public void finish(View view) {
        super.finish();
    }
}