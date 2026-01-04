package com.example.dailyexpensetracker;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import com.github.mikephil.charting.data.PieEntry;

import java.util.ArrayList;
import java.util.List;

public class DBHelper extends SQLiteOpenHelper {
    private static final String DATABASE_NAME = "DailyExpenseTracker";
    private static final int DATABASE_VERSION = 3;

    // 表名常量
    private static final String TABLE_INCOME = "Income_Details";
    private static final String TABLE_EXPENSE = "Expense_Details";

    // 表创建语句
    private static final String TABLE_CATEGORIES = "CREATE TABLE Categories" +
            "(" +
            "CategoryId INTEGER PRIMARY KEY AUTOINCREMENT, " +
            "CategoryName TEXT NOT NULL " +
            ")";

    private static final String TABLE_USER_DETAILS = "CREATE TABLE User_Details" +
            "(" +
            "UserId INTEGER PRIMARY KEY AUTOINCREMENT, " +
            "UserName TEXT NOT NULL, " +
            "Email TEXT NOT NULL, " +
            "ContactNo TEXT NOT NULL, " +
            "Gender TEXT NOT NULL, " +
            "BirthDate TEXT NOT NULL, " +
            "Password TEXT NOT NULL " +
            ")";

    private static final String TABLE_INCOME_DETAILS = "CREATE TABLE " + TABLE_INCOME +
            "(" +
            "IncomeId INTEGER NOT NULL, " +
            "UserId INTEGER NOT NULL, " +
            "Amount DOUBLE NOT NULL, " +
            "CategoryName TEXT NOT NULL, " +
            "Date TEXT NOT NULL, " +
            "Notes TEXT, " +
            "PRIMARY KEY (IncomeId, UserId), " +
            "FOREIGN KEY(UserId) REFERENCES User_Details(UserId)" +
            ")";

    private static final String TABLE_EXPENSE_DETAILS = "CREATE TABLE " + TABLE_EXPENSE +
            "(" +
            "ExpenseId INTEGER NOT NULL, " +
            "UserId INTEGER NOT NULL, " +
            "Amount DOUBLE NOT NULL, " +
            "CategoryName TEXT NOT NULL, " +
            "PaymentMethod TEXT NOT NULL, " +
            "Date TEXT NOT NULL, " +
            "Notes TEXT, " +
            "PRIMARY KEY (ExpenseId, UserId), " +
            "FOREIGN KEY(UserId) REFERENCES User_Details(UserId)" +
            ")";

    public DBHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL(TABLE_CATEGORIES);
        db.execSQL(TABLE_USER_DETAILS);
        db.execSQL(TABLE_INCOME_DETAILS);
        db.execSQL(TABLE_EXPENSE_DETAILS);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS Categories");
        db.execSQL("DROP TABLE IF EXISTS User_Details");
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_INCOME);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_EXPENSE);
        onCreate(db);
    }

    // ---------------- 用户相关方法 ----------------

    public void addUser(String username, String email, String contact, String gender, String birthdate, String password) {
        SQLiteDatabase db = this.getWritableDatabase();
        try {
            ContentValues cv = new ContentValues();
            cv.put("UserName", username);
            cv.put("Email", email);
            cv.put("ContactNo", contact);
            cv.put("Gender", gender);
            cv.put("BirthDate", birthdate);
            cv.put("Password", password);

            db.insert("User_Details", null, cv);
        } finally {
            db.close();
        }
    }

    public int authenticateUser(String email, String password) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor c = null;
        int result = 0;
        try {
            String query = "SELECT COUNT(*) FROM User_Details WHERE Email = ? AND Password = ?";
            c = db.rawQuery(query, new String[]{email, password});

            if (c != null && c.moveToFirst()) {
                result = c.getInt(0);
            }
        } finally {
            if (c != null) c.close();
            db.close();
        }
        return result;
    }

    public int getUserId(String email) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor c = null;
        int userId = 0;
        try {
            String query = "SELECT UserId FROM User_Details WHERE Email = ?";
            c = db.rawQuery(query, new String[]{email});

            if (c != null && c.moveToFirst()) {
                userId = c.getInt(0);
            }
        } finally {
            if (c != null) c.close();
            db.close();
        }
        return userId;
    }

    // ---------------- 分类相关方法 ----------------

    public void addCategory(String name) {
        SQLiteDatabase db = this.getWritableDatabase();
        try {
            ContentValues cv = new ContentValues();
            cv.put("CategoryName", name);
            db.insert("Categories", null, cv);
        } finally {
            db.close();
        }
    }

    public ArrayList<String> getCategory() {
        ArrayList<String> categoryList = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor c = null;
        try {
            c = db.rawQuery("SELECT CategoryName FROM Categories", null);
            while (c.moveToNext()) {
                String categoryName = c.getString(0);
                categoryList.add(categoryName);
            }
        } finally {
            if (c != null) c.close();
            db.close();
        }
        return categoryList;
    }

    // ---------------- 收入 (Income) 相关方法 ----------------

    // ★★★ 修改：返回 boolean，以便界面判断是否成功 ★★★
    public boolean addIncome(int userId, double amount, String category, String date, String notes) {
        SQLiteDatabase db = this.getWritableDatabase();
        Cursor c = null;
        long result = -1;
        try {
            String query = "SELECT MAX(IncomeId) FROM " + TABLE_INCOME;
            c = db.rawQuery(query, null);
            int lastIncomeId = 0;

            if (c != null && c.moveToFirst()) {
                lastIncomeId = c.getInt(0);
                lastIncomeId++;
            }

            ContentValues cv = new ContentValues();
            cv.put("IncomeId", lastIncomeId);
            cv.put("UserId", userId);
            cv.put("Amount", amount);
            cv.put("CategoryName", category);
            cv.put("Date", date);
            cv.put("Notes", notes);

            result = db.insert(TABLE_INCOME, null, cv);
        } finally {
            if (c != null) c.close();
            db.close();
        }
        return result != -1;
    }

    // ★★★ 新增：获取所有收入（返回 Cursor 用于 RecyclerView） ★★★
    public Cursor getIncomes() {
        SQLiteDatabase db = this.getReadableDatabase();
        // 按日期降序排列
        return db.rawQuery("SELECT * FROM " + TABLE_INCOME + " ORDER BY Date DESC", null);
    }

    // 旧方法保留，防止报错，但建议以后用上面的 getIncomes
    public List<String> getAllIncome(Context context, int userId) {
        SQLiteDatabase db = this.getReadableDatabase();
        List<String> incomeDataList = new ArrayList<>();
        Cursor c = null;
        try {
            String query = "SELECT * FROM " + TABLE_INCOME + " WHERE UserId = ?";
            c = db.rawQuery(query, new String[]{String.valueOf(userId)});

            if (c != null && c.moveToFirst()) {
                do {
                    int incomeId = c.getInt(0);
                    double amount = c.getDouble(2);
                    String categoryName = c.getString(3);
                    String date = c.getString(4);
                    String notes = c.getString(5);

                    String incomeEntry = "IncomeId: " + incomeId +
                            "\nAmount: " + amount +
                            "\nCategory: " + categoryName +
                            "\nDate: " + date +
                            "\nNotes: " + notes;

                    incomeDataList.add(incomeEntry);
                } while (c.moveToNext());
            }
        } finally {
            if (c != null) c.close();
            db.close();
        }
        return incomeDataList;
    }

    // ---------------- 支出 (Expense) 相关方法 ----------------

    // ★★★ 修改：返回 boolean ★★★
    public boolean addExpense(int userId, double amount, String category, String payment, String date, String notes) {
        SQLiteDatabase db = this.getWritableDatabase();
        Cursor c = null;
        long result = -1;
        try {
            String query = "SELECT MAX(ExpenseId) FROM " + TABLE_EXPENSE;
            c = db.rawQuery(query, null);
            int lastExpenseId = 0;

            if (c != null && c.moveToFirst()) {
                lastExpenseId = c.getInt(0);
                lastExpenseId++;
            }

            ContentValues cv = new ContentValues();
            cv.put("ExpenseId", lastExpenseId);
            cv.put("UserId", userId);
            cv.put("Amount", amount);
            cv.put("CategoryName", category);
            cv.put("PaymentMethod", payment);
            cv.put("Date", date);
            cv.put("Notes", notes);

            result = db.insert(TABLE_EXPENSE, null, cv);
        } finally {
            if (c != null) c.close();
            db.close();
        }
        return result != -1;
    }

    // ★★★ 新增：获取所有支出（返回 Cursor 用于 RecyclerView） ★★★
    public Cursor getExpenses() {
        SQLiteDatabase db = this.getReadableDatabase();
        return db.rawQuery("SELECT * FROM " + TABLE_EXPENSE + " ORDER BY Date DESC", null);
    }

    // 旧方法保留
    public List<String> getAllExpense(Context context, int userId) {
        SQLiteDatabase db = this.getReadableDatabase();
        List<String> expenseDataList = new ArrayList<>();
        Cursor c = null;
        try {
            String query = "SELECT * FROM " + TABLE_EXPENSE + " WHERE UserId = ?";
            c = db.rawQuery(query, new String[]{String.valueOf(userId)});

            if (c != null && c.moveToFirst()) {
                do {
                    int expenseId = c.getInt(0);
                    double amount = c.getDouble(2);
                    String categoryName = c.getString(3);
                    String paymentMethod = c.getString(4);
                    String date = c.getString(5);
                    String notes = c.getString(6);

                    String expenseEntry = "Expense Id: " + expenseId +
                            "\nAmount: " + amount +
                            "\nCategory: " + categoryName +
                            "\nPayment: " + paymentMethod +
                            "\nDate: " + date +
                            "\nNotes: " + notes;

                    expenseDataList.add(expenseEntry);
                } while (c.moveToNext());
            }
        } finally {
            if (c != null) c.close();
            db.close();
        }
        return expenseDataList;
    }

    // ---------------- 统计与辅助功能 ----------------

    // ★★★ 新增：获取所有交易（收入+支出），用于主页或明细页混合显示 ★★★
    public Cursor getAllTransactions() {
        SQLiteDatabase db = this.getReadableDatabase();
        // 联合查询 Income 和 Expense
        // 注意：这里为了方便显示，我们需要统一列名。
        // 假设我们只关心：Amount, CategoryName, Date, Notes, Type(用来区分颜色)
        String query =
                "SELECT IncomeId as _id, Amount, CategoryName, Date, Notes, 'Income' as Type FROM " + TABLE_INCOME +
                        " UNION ALL " +
                        "SELECT ExpenseId as _id, Amount, CategoryName, Date, Notes, 'Expense' as Type FROM " + TABLE_EXPENSE +
                        " ORDER BY Date DESC";

        return db.rawQuery(query, null);
    }

    // 联合查询，用于导出或查看流水 (保留你原来的方法名)
    public Cursor getTransactionCursor(int userId) {
        SQLiteDatabase db = this.getReadableDatabase();
        String query = "SELECT IncomeId AS id, '收入' AS type, CategoryName AS category, Amount AS amount, Date AS date, Notes AS note FROM " + TABLE_INCOME + " WHERE UserId = ?" +
                " UNION " +
                "SELECT ExpenseId AS id, '支出' AS type, CategoryName AS category, Amount AS amount, Date AS date, Notes AS note FROM " + TABLE_EXPENSE + " WHERE UserId = ?";

        return db.rawQuery(query, new String[]{String.valueOf(userId), String.valueOf(userId)});
    }

    // 获取支出分类数据（用于饼图）
    public List<PieEntry> getExpenseCategoryData(int userId) {
        List<PieEntry> entries = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = null;
        try {
            String query = "SELECT CategoryName, SUM(Amount) FROM " + TABLE_EXPENSE + " WHERE UserId = ? GROUP BY CategoryName";
            cursor = db.rawQuery(query, new String[]{String.valueOf(userId)});

            if (cursor != null && cursor.moveToFirst()) {
                do {
                    String category = cursor.getString(0);
                    float amount = cursor.getFloat(1);
                    if (amount > 0) {
                        entries.add(new PieEntry(amount, category));
                    }
                } while (cursor.moveToNext());
            }
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            if (cursor != null) cursor.close();
            db.close();
        }
        return entries;
    }
}