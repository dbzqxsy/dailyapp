package com.example.dailyexpensetracker;

public class Transaction {
    private String category;
    private String amount;
    private String date;
    private boolean isExpense; // true是支出，false是收入

    public Transaction(String category, String amount, String date, boolean isExpense) {
        this.category = category;
        this.amount = amount;
        this.date = date;
        this.isExpense = isExpense;
    }

    public String getCategory() { return category; }
    public String getAmount() { return amount; }

    // 报错里提示找不到 getDate()，就是因为缺了这个方法
    public String getDate() { return date; }

    public boolean isExpense() { return isExpense; }
}