package com.example.doancanhan_nguyenhuuhoanganh_3465;

import android.content.Intent;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.os.Bundle;
import android.text.InputType;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.ProgressBar;
import android.widget.RadioButton;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.UUID;

public class MainActivity extends AppCompatActivity {

    private TextView txtBalance;
    private TextView txtTotalIncome;
    private TextView txtTotalExpense;
    private TextView txtBudgetStatus;
    private TextView txtCategorySummary;
    private ProgressBar progressBudget;
    private EditText edtBudgetInput;
    private Button btnSaveBudget;
    private RadioButton rbExpense;
    private RadioButton rbIncome;
    private Spinner spCategory;
    private EditText edtAmount;
    private EditText edtNote;
    private Button btnQuick50k;
    private Button btnQuick100k;
    private Button btnQuick200k;
    private Button btnQuick500k;
    private Button btnAdd;
    private Button btnSetBudget;
    private Button btnOpenSecond;
    private Button btnFilterAll;
    private Button btnFilterIn;
    private Button btnFilterOut;
    private Button btnFilterMonth;
    private ListView lvTransactions;

    private final String[] categories = {
            "Ăn uống", "Di chuyển", "Mua sắm", "Hóa đơn",
            "Giải trí", "Học tập", "Lương", "Thưởng", "Khác"
    };

    private ExpenseManager expenseManager;
    private ArrayList<Transaction> allTransactions;
    private TransactionAdapter adapter;
    private String currentFilter = "ALL";
    private final DecimalFormat formatter = new DecimalFormat("#,###");

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        bindViews();

        ArrayAdapter<String> spAdapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_dropdown_item,
                categories
        );
        spCategory.setAdapter(spAdapter);

        expenseManager = new ExpenseManager(this);
        allTransactions = expenseManager.loadTransactions();

        adapter = new TransactionAdapter(this, new ArrayList<>());
        lvTransactions.setAdapter(adapter);

        setupActions();
        refreshUI();
    }

    private void bindViews() {
        txtBalance = findViewById(R.id.txtBalance);
        txtTotalIncome = findViewById(R.id.txtTotalIncome);
        txtTotalExpense = findViewById(R.id.txtTotalExpense);
        txtBudgetStatus = findViewById(R.id.txtBudgetStatus);
        txtCategorySummary = findViewById(R.id.txtCategorySummary);
        progressBudget = findViewById(R.id.progressBudget);
        edtBudgetInput = findViewById(R.id.edtBudgetInput);
        btnSaveBudget = findViewById(R.id.btnSaveBudget);
        rbExpense = findViewById(R.id.rbExpense);
        rbIncome = findViewById(R.id.rbIncome);
        spCategory = findViewById(R.id.spCategory);
        edtAmount = findViewById(R.id.edtAmount);
        edtNote = findViewById(R.id.edtNote);
        btnQuick50k = findViewById(R.id.btnQuick50k);
        btnQuick100k = findViewById(R.id.btnQuick100k);
        btnQuick200k = findViewById(R.id.btnQuick200k);
        btnQuick500k = findViewById(R.id.btnQuick500k);
        btnAdd = findViewById(R.id.btnAdd);
        btnSetBudget = findViewById(R.id.btnSetBudget);
        btnOpenSecond = findViewById(R.id.btnOpenSecond);
        btnFilterAll = findViewById(R.id.btnFilterAll);
        btnFilterIn = findViewById(R.id.btnFilterIn);
        btnFilterOut = findViewById(R.id.btnFilterOut);
        btnFilterMonth = findViewById(R.id.btnFilterMonth);
        lvTransactions = findViewById(R.id.lvTransactions);
    }

    private void setupActions() {
        btnQuick50k.setOnClickListener(v -> addQuickAmount(50000L));
        btnQuick100k.setOnClickListener(v -> addQuickAmount(100000L));
        btnQuick200k.setOnClickListener(v -> addQuickAmount(200000L));
        btnQuick500k.setOnClickListener(v -> addQuickAmount(500000L));

        if (btnSaveBudget != null) {
            btnSaveBudget.setOnClickListener(v -> handleSaveDirectBudget());
        }

        btnAdd.setOnClickListener(v -> handleAddTransaction());
        btnSetBudget.setOnClickListener(v -> showBudgetDialog());
        btnOpenSecond.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, SecondActivity.class);
            startActivity(intent);
        });

        btnFilterAll.setOnClickListener(v -> {
            currentFilter = "ALL";
            updateFilterButtonColors();
            refreshUI();
        });
        btnFilterIn.setOnClickListener(v -> {
            currentFilter = "IN";
            updateFilterButtonColors();
            refreshUI();
        });
        btnFilterOut.setOnClickListener(v -> {
            currentFilter = "OUT";
            updateFilterButtonColors();
            refreshUI();
        });
        btnFilterMonth.setOnClickListener(v -> {
            currentFilter = "MONTH";
            updateFilterButtonColors();
            refreshUI();
        });

        updateFilterButtonColors();

        lvTransactions.setOnItemClickListener((parent, view, position, id) -> {
            Transaction clicked = adapter.getItem(position);
            showEditDialog(clicked);
        });

        lvTransactions.setOnItemLongClickListener((parent, view, position, id) -> {
            Transaction target = adapter.getItem(position);
            new AlertDialog.Builder(MainActivity.this)
                    .setTitle("Xóa giao dịch")
                    .setMessage("Xóa giao dịch \"" + target.getNote() + "\" (" + formatter.format(target.getAmount()) + " đ)?")
                    .setPositiveButton("Xóa", (dialog, which) -> {
                        removeTransactionById(target.getId());
                        expenseManager.saveTransactions(allTransactions);
                        refreshUI();
                        Toast.makeText(MainActivity.this, "Đã xóa giao dịch", Toast.LENGTH_SHORT).show();
                    })
                    .setNegativeButton("Hủy", null)
                    .show();
            return true;
        });
    }

    private void handleSaveDirectBudget() {
        if (edtBudgetInput == null) {
            return;
        }
        String raw = edtBudgetInput.getText().toString().trim();
        if (raw.isEmpty()) {
            Toast.makeText(this, "Vui lòng nhập hạn mức ngân sách", Toast.LENGTH_SHORT).show();
            return;
        }
        try {
            long val = Long.parseLong(raw);
            if (val < 0L) {
                Toast.makeText(this, "Ngân sách phải >= 0", Toast.LENGTH_SHORT).show();
                return;
            }
            expenseManager.setMonthlyBudget(val);
            edtBudgetInput.setText("");
            refreshUI();
            Toast.makeText(this, "Đã lưu ngân sách tháng", Toast.LENGTH_SHORT).show();
        } catch (NumberFormatException e) {
            Toast.makeText(this, "Giá trị không hợp lệ", Toast.LENGTH_SHORT).show();
        }
    }

    private void addQuickAmount(long delta) {
        long current = 0L;
        String raw = edtAmount.getText().toString().trim();
        if (!raw.isEmpty()) {
            try {
                current = Long.parseLong(raw);
            } catch (NumberFormatException ignored) {
                current = 0L;
            }
        }
        edtAmount.setText(String.valueOf(current + delta));
    }

    private void updateFilterButtonColors() {
        int activeColor = Color.parseColor("#2563EB");
        int normalColor = Color.parseColor("#334155");

        btnFilterAll.setBackgroundTintList(ColorStateList.valueOf("ALL".equals(currentFilter) ? activeColor : normalColor));
        btnFilterIn.setBackgroundTintList(ColorStateList.valueOf("IN".equals(currentFilter) ? activeColor : normalColor));
        btnFilterOut.setBackgroundTintList(ColorStateList.valueOf("OUT".equals(currentFilter) ? activeColor : normalColor));
        btnFilterMonth.setBackgroundTintList(ColorStateList.valueOf("MONTH".equals(currentFilter) ? activeColor : normalColor));
    }

    private void handleAddTransaction() {
        String amountRaw = edtAmount.getText().toString().trim();
        if (amountRaw.isEmpty()) {
            Toast.makeText(this, "Vui lòng nhập số tiền", Toast.LENGTH_SHORT).show();
            return;
        }

        long amount;
        try {
            amount = Long.parseLong(amountRaw);
        } catch (NumberFormatException e) {
            Toast.makeText(this, "Số tiền không hợp lệ", Toast.LENGTH_SHORT).show();
            return;
        }

        if (amount <= 0L) {
            Toast.makeText(this, "Số tiền phải lớn hơn 0", Toast.LENGTH_SHORT).show();
            return;
        }

        String type = rbIncome.isChecked() ? "IN" : "OUT";
        String category = spCategory.getSelectedItem().toString();
        String note = edtNote.getText().toString().trim();
        if (note.isEmpty()) {
            note = category;
        }

        Transaction created = new Transaction(
                UUID.randomUUID().toString(),
                type,
                category,
                amount,
                note,
                expenseManager.getCurrentDateTime()
        );

        allTransactions.add(0, created);
        expenseManager.saveTransactions(allTransactions);
        refreshUI();

        edtAmount.setText("");
        edtNote.setText("");
        Toast.makeText(this, "Đã lưu giao dịch", Toast.LENGTH_SHORT).show();
    }

    private void showEditDialog(Transaction target) {
        LinearLayout container = new LinearLayout(this);
        container.setOrientation(LinearLayout.VERTICAL);
        int pad = (int) (16 * getResources().getDisplayMetrics().density);
        container.setPadding(pad, pad, pad, pad);

        EditText inputAmount = new EditText(this);
        inputAmount.setInputType(InputType.TYPE_CLASS_NUMBER);
        inputAmount.setText(String.valueOf(target.getAmount()));
        inputAmount.setHint("Số tiền mới");

        EditText inputNote = new EditText(this);
        inputNote.setInputType(InputType.TYPE_CLASS_TEXT);
        inputNote.setText(target.getNote());
        inputNote.setHint("Ghi chú");

        container.addView(inputAmount);
        container.addView(inputNote);

        new AlertDialog.Builder(this)
                .setTitle("Chỉnh sửa giao dịch")
                .setView(container)
                .setPositiveButton("Lưu", (dialog, which) -> {
                    String amtStr = inputAmount.getText().toString().trim();
                    if (amtStr.isEmpty()) {
                        Toast.makeText(this, "Số tiền không được trống", Toast.LENGTH_SHORT).show();
                        return;
                    }
                    long newAmount;
                    try {
                        newAmount = Long.parseLong(amtStr);
                    } catch (NumberFormatException e) {
                        Toast.makeText(this, "Số tiền không hợp lệ", Toast.LENGTH_SHORT).show();
                        return;
                    }
                    if (newAmount <= 0L) {
                        Toast.makeText(this, "Số tiền phải lớn hơn 0", Toast.LENGTH_SHORT).show();
                        return;
                    }
                    String newNote = inputNote.getText().toString().trim();
                    if (newNote.isEmpty()) {
                        newNote = target.getCategory();
                    }

                    target.setAmount(newAmount);
                    target.setNote(newNote);
                    expenseManager.saveTransactions(allTransactions);
                    refreshUI();
                    Toast.makeText(this, "Đã cập nhật", Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton("Hủy", null)
                .show();
    }

    private void showBudgetDialog() {
        EditText inputBudget = new EditText(this);
        inputBudget.setInputType(InputType.TYPE_CLASS_NUMBER);
        inputBudget.setText(String.valueOf(expenseManager.getMonthlyBudget()));
        inputBudget.setHint("Nhập hạn mức chi tháng (VNĐ)");

        new AlertDialog.Builder(this)
                .setTitle("Ngân sách tháng")
                .setMessage("Thiết lập hạn mức chi tiêu cho tháng này:")
                .setView(inputBudget)
                .setPositiveButton("Lưu", (dialog, which) -> {
                    String raw = inputBudget.getText().toString().trim();
                    if (raw.isEmpty()) {
                        return;
                    }
                    try {
                        long val = Long.parseLong(raw);
                        if (val < 0L) {
                            Toast.makeText(this, "Ngân sách phải >= 0", Toast.LENGTH_SHORT).show();
                            return;
                        }
                        expenseManager.setMonthlyBudget(val);
                        refreshUI();
                        Toast.makeText(this, "Đã cập nhật ngân sách tháng", Toast.LENGTH_SHORT).show();
                    } catch (NumberFormatException e) {
                        Toast.makeText(this, "Giá trị không hợp lệ", Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton("Hủy", null)
                .show();
    }

    private void removeTransactionById(String id) {
        for (int i = 0; i < allTransactions.size(); i++) {
            if (allTransactions.get(i).getId().equals(id)) {
                allTransactions.remove(i);
                return;
            }
        }
    }

    private void refreshUI() {
        long totalIn = expenseManager.getTotalIncome(allTransactions);
        long totalOut = expenseManager.getTotalExpense(allTransactions);
        long balance = totalIn - totalOut;

        txtBalance.setText(formatter.format(balance) + " đ");
        txtTotalIncome.setText("Thu: " + formatter.format(totalIn) + " đ");
        txtTotalExpense.setText("Chi: " + formatter.format(totalOut) + " đ");

        if (txtCategorySummary != null) {
            txtCategorySummary.setText(expenseManager.getTopExpenseSummary(allTransactions));
        }

        long budget = expenseManager.getMonthlyBudget();
        long monthSpent = expenseManager.getCurrentMonthExpense(allTransactions);

        if (txtBudgetStatus != null) {
            if (budget <= 0L) {
                txtBudgetStatus.setText("Ngân sách tháng: Chưa đặt (Đã chi: " + formatter.format(monthSpent) + " đ)");
                txtBudgetStatus.setTextColor(Color.parseColor("#E2E8F0"));
            } else {
                long remaining = budget - monthSpent;
                txtBudgetStatus.setText(
                        "Ngân sách tháng: " + formatter.format(monthSpent) + " / " + formatter.format(budget)
                                + " đ (Còn: " + formatter.format(remaining) + " đ)"
                );
                if (remaining < 0L) {
                    txtBudgetStatus.setTextColor(Color.parseColor("#F87171"));
                } else {
                    txtBudgetStatus.setTextColor(Color.parseColor("#E2E8F0"));
                }
            }
        }

        if (progressBudget != null) {
            progressBudget.setMax(100);
            int percent = budget > 0L ? (int) Math.min(100L, (monthSpent * 100L) / budget) : 0;
            progressBudget.setProgress(percent);
        }

        ArrayList<Transaction> visibleList = expenseManager.filterTransactions(allTransactions, currentFilter);
        adapter.updateData(visibleList);
    }
}