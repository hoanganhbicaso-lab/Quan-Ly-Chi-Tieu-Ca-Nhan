package com.example.doancanhan_nguyenhuuhoanganh_3465;

import android.content.Context;
import android.content.SharedPreferences;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.text.DecimalFormat;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;

public class ExpenseManager {

    private static final String PREF_NAME = "PersonalExpensePrefs";
    private static final String KEY_TRANSACTIONS = "transactions_json";
    private static final String KEY_MONTHLY_BUDGET = "monthly_budget";

    private final SharedPreferences prefs;
    private final SimpleDateFormat fullFormat = new SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault());
    private final DecimalFormat formatter = new DecimalFormat("#,###");

    public ExpenseManager(Context context) {
        this.prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
    }

    public void saveTransactions(ArrayList<Transaction> list) {
        JSONArray array = new JSONArray();
        for (Transaction item : list) {
            JSONObject obj = new JSONObject();
            try {
                obj.put("id", item.getId());
                obj.put("type", item.getType());
                obj.put("category", item.getCategory());
                obj.put("amount", item.getAmount());
                obj.put("note", item.getNote());
                obj.put("date", item.getDate());
                array.put(obj);
            } catch (JSONException e) {
                e.printStackTrace();
            }
        }
        prefs.edit().putString(KEY_TRANSACTIONS, array.toString()).apply();
    }

    public ArrayList<Transaction> loadTransactions() {
        ArrayList<Transaction> list = new ArrayList<>();
        String raw = prefs.getString(KEY_TRANSACTIONS, "");
        if (raw.isEmpty()) {
            return list;
        }
        try {
            JSONArray array = new JSONArray(raw);
            for (int i = 0; i < array.length(); i++) {
                JSONObject obj = array.getJSONObject(i);
                String id = obj.optString("id", String.valueOf(System.currentTimeMillis() + i));
                String type = obj.optString("type", "OUT");
                String category = obj.optString("category", "Khác");
                long amount = obj.optLong("amount", 0L);
                String note = obj.optString("note", category);
                String date = obj.optString("date", getCurrentDateTime());
                list.add(new Transaction(id, type, category, amount, note, date));
            }
        } catch (JSONException e) {
            e.printStackTrace();
        }
        return list;
    }

    public void setMonthlyBudget(long budget) {
        prefs.edit().putLong(KEY_MONTHLY_BUDGET, Math.max(0L, budget)).apply();
    }

    public long getMonthlyBudget() {
        return prefs.getLong(KEY_MONTHLY_BUDGET, 0L);
    }

    public long getTotalIncome(ArrayList<Transaction> list) {
        long sum = 0L;
        for (Transaction item : list) {
            if ("IN".equals(item.getType())) {
                sum += item.getAmount();
            }
        }
        return sum;
    }

    public long getTotalExpense(ArrayList<Transaction> list) {
        long sum = 0L;
        for (Transaction item : list) {
            if ("OUT".equals(item.getType())) {
                sum += item.getAmount();
            }
        }
        return sum;
    }

    public long getCurrentMonthExpense(ArrayList<Transaction> list) {
        Calendar now = Calendar.getInstance();
        int targetMonth = now.get(Calendar.MONTH);
        int targetYear = now.get(Calendar.YEAR);

        long sum = 0L;
        for (Transaction item : list) {
            if (!"OUT".equals(item.getType())) {
                continue;
            }
            if (isSameMonth(item.getDate(), targetMonth, targetYear)) {
                sum += item.getAmount();
            }
        }
        return sum;
    }

    public String getTopExpenseSummary(ArrayList<Transaction> list) {
        Map<String, Long> totals = new LinkedHashMap<>();
        for (Transaction item : list) {
            if (!"OUT".equals(item.getType())) {
                continue;
            }
            String cat = item.getCategory();
            long current = totals.containsKey(cat) ? totals.get(cat) : 0L;
            totals.put(cat, current + item.getAmount());
        }

        if (totals.isEmpty()) {
            return "Thống kê chi: Chưa có khoản chi nào";
        }

        StringBuilder sb = new StringBuilder("Chi theo danh mục: ");
        int count = 0;
        for (Map.Entry<String, Long> entry : totals.entrySet()) {
            if (count > 0) {
                sb.append(" • ");
            }
            sb.append(entry.getKey()).append(" ").append(formatter.format(entry.getValue())).append("đ");
            count++;
            if (count == 3) {
                break;
            }
        }
        return sb.toString();
    }

    public ArrayList<Transaction> filterTransactions(ArrayList<Transaction> source, String mode) {
        ArrayList<Transaction> filtered = new ArrayList<>();
        Calendar now = Calendar.getInstance();
        int targetMonth = now.get(Calendar.MONTH);
        int targetYear = now.get(Calendar.YEAR);

        for (Transaction item : source) {
            switch (mode) {
                case "IN":
                    if ("IN".equals(item.getType())) {
                        filtered.add(item);
                    }
                    break;
                case "OUT":
                    if ("OUT".equals(item.getType())) {
                        filtered.add(item);
                    }
                    break;
                case "MONTH":
                    if (isSameMonth(item.getDate(), targetMonth, targetYear)) {
                        filtered.add(item);
                    }
                    break;
                default:
                    filtered.add(item);
                    break;
            }
        }
        return filtered;
    }

    private boolean isSameMonth(String dateStr, int targetMonth, int targetYear) {
        try {
            Date parsed = fullFormat.parse(dateStr);
            if (parsed == null) {
                return false;
            }
            Calendar cal = Calendar.getInstance();
            cal.setTime(parsed);
            return cal.get(Calendar.MONTH) == targetMonth && cal.get(Calendar.YEAR) == targetYear;
        } catch (ParseException e) {
            return false;
        }
    }

    public String getCurrentDateTime() {
        return fullFormat.format(new Date());
    }
}