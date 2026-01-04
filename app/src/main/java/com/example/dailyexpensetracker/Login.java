package com.example.dailyexpensetracker;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class Login extends AppCompatActivity {

    private EditText emailEt, passEt;
    private int attempt = 0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        // 1. 绑定控件 (在 onCreate 里做一次即可)
        emailEt = findViewById(R.id.email);
        passEt = findViewById(R.id.pass);

        // 2. 从 SharedPreferences 读取上次保存的账号密码 (自动填充)
        SharedPreferences sp = getSharedPreferences("spLoginDetails", MODE_PRIVATE);
        String spEmail = sp.getString("spEmail", "");
        String spPass = sp.getString("spPassword", "");

        if (!spEmail.isEmpty()) {
            emailEt.setText(spEmail);
            passEt.setText(spPass);
        }
    }

    // 响应去注册页面的点击
    public void loadRegistrationPage(View view) {
        Intent i = new Intent(Login.this, Registration.class);
        startActivity(i);
    }

    // 响应登录按钮点击
    public void login(View view) {
        String email = emailEt.getText().toString().trim();
        String pass = passEt.getText().toString().trim();

        // 1. 先验证格式
        if (!validate(email, pass)) {
            return; // 如果验证不通过，直接结束，不查数据库
        }

        // 2. 检查尝试次数
        if (attempt >= 3) {
            Toast.makeText(getApplicationContext(), "错误次数过多，请稍后再试", Toast.LENGTH_SHORT).show();
            return;
        }

        // 3. 数据库验证
        DBHelper dbh = new DBHelper(getApplicationContext());
        int result = dbh.authenticateUser(email, pass);

        if (result == 1) { // 登录成功
            Toast.makeText(getApplicationContext(), "登录成功!", Toast.LENGTH_SHORT).show();

            // 4. 保存账号密码到 SharedPreferences
            SharedPreferences sp = getSharedPreferences("spLoginDetails", MODE_PRIVATE);
            SharedPreferences.Editor edit = sp.edit();
            edit.putString("spEmail", email);
            edit.putString("spPassword", pass);
            edit.apply(); // 推荐使用 apply()，它是后台异步提交

            // 5. 跳转主页
            Intent intent = new Intent(getApplicationContext(), HomeScreen.class);
            // 清空任务栈，防止用户在主页按返回键回到登录页
            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK | Intent.FLAG_ACTIVITY_NEW_TASK);
            startActivity(intent);
            finish(); // 关闭当前登录页面

        } else { // 登录失败
            Toast.makeText(getApplicationContext(), "邮箱或密码错误!", Toast.LENGTH_SHORT).show();
            attempt++;
        }
    }

    // 验证逻辑：返回 true 表示验证通过，false 表示失败
    private boolean validate(String email, String pass) {
        if (email.length() == 0) {
            emailEt.requestFocus();
            emailEt.setError("邮箱不能为空");
            return false;
        }
        // 你的自定义邮箱正则规则
        else if (!email.matches("^[a-z][a-z0-9_]+@(gmail|outlook|hotmail|yahoo|icloud)\\.com$")) {
            emailEt.requestFocus();
            emailEt.setError("邮箱格式不支持 (仅支持 gmail, outlook 等)");
            return false;
        }

        if (pass.length() == 0) {
            passEt.requestFocus();
            passEt.setError("密码不能为空");
            return false;
        }
        // 你的自定义密码正则规则
        else if (!pass.matches("[A-Za-z0-9@#_]{8,10}")) {
            passEt.requestFocus();
            passEt.setError("密码长度必须为 8-10 位");
            return false;
        } else if (!pass.contains("@") && !pass.contains("#") && !pass.contains("_")) {
            passEt.requestFocus();
            passEt.setError("必须包含特殊字符 (@, #, _)");
            return false;
        }

        return true;
    }
}