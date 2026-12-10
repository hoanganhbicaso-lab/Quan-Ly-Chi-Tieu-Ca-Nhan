package com.example.doancanhan_nguyenhuuhoanganh_3465;

import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import java.text.DecimalFormat;
import java.util.ArrayList;

public class SecondActivity extends AppCompatActivity {

    private TextView txtSecondBalance;
    private TextView txtSecondIncome;
    private TextView txtSecondExpense;
    private TextView txtSecondBudget;
    private TextView txtSecondCategories;
    private Button btnBackMain;

    private final DecimalFormat formatter = new DecimalFormat("#,###");

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_second);

        txtSecondBalance = findViewById(R.id.txtSecondBalance);
        txtSecondIncome = findViewById(R.id.txtSecondIncome);
        txtSecondExpense = findViewById(R.id.txtSecondExpense);
        txtSecondBudget = findViewById(R.id.txtSecondBudget);
        txtSecondCategories = findViewById(R.id.txtSecondCategories);
        btnBackMain = findViewById(R.id.btnBackMain);

        ExpenseManager manager = new ExpenseManager(this);
        ArrayList<Transaction> list = manager.loadTransactions();

        long totalIn = manager.getTotalIncome(list);
        long totalOut = manager.getTotalExpense(list);
        long balance = totalIn - totalOut;
        long budget = manager.getMonthlyBudget();
        long monthSpent = manager.getCurrentMonthExpense(list);

        txtSecondBalance.setText("Số dư: " + formatter.format(balance) + " đ");
        txtSecondIncome.setText("Tổng thu: " + formatter.format(totalIn) + " đ");
        txtSecondExpense.setText("Tổng chi: " + formatter.format(totalOut) + " đ");
        txtSecondBudget.setText("Ngân sách tháng: " + formatter.format(monthSpent) + " / " + formatter.format(budget) + " đ");
        txtSecondCategories.setText(manager.getTopExpenseSummary(list));

        btnBackMain.setOnClickListener(v -> finish());
    }
}