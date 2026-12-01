package com.mano.rate;

import android.app.Activity;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.text.*;
import android.view.Gravity;
import android.view.View;
import android.widget.*;
import java.util.Locale;

public class Main extends Activity {
    static final int BG = Color.parseColor("#070F1A"), CARD = Color.parseColor("#102338"), CY = Color.parseColor("#67E8F9"), TXT = Color.parseColor("#E9F8FF"), SUB = Color.parseColor("#86A8BE");
    SharedPreferences sp; EditText[] f = new EditText[10]; TextView out;
    static final String[][] F = {{"net", "الدخل الصافي المطلوب شهرياً (جنيه)", "20000"}, {"exp", "مصاريف العمل الشهرية: أدوات واشتراكات وإنترنت (جنيه)", "2000"}, {"tax", "ضرائب ورسوم المنصات (٪)", "10"}, {"days", "أيام العمل في الأسبوع", "5"},
        {"hrs", "ساعات العمل المفوترة في اليوم (غير الإدارة والتواصل)", "5"}, {"vac", "أيام إجازة ومرض وفراغ في السنة", "30"}, {"profit", "هامش ربح وأمان (٪)", "15"}, {"est", "تقدير ساعات المشروع", "40"}, {"buf", "هامش مفاجآت وتعديلات (٪)", "25"}, {"fx", "سعر الدولار (جنيه) لعرض السعر بالدولار", "50"}};
    int dp(int v) { return (int) (v * getResources().getDisplayMetrics().density); }
    GradientDrawable bg(int c, int r) { GradientDrawable g = new GradientDrawable(); g.setColor(c); g.setCornerRadius(dp(r)); return g; }
    TextView tv(String s, int size, int color, boolean bold) { TextView t = new TextView(this); t.setText(s); t.setTextSize(size); t.setTextColor(color); if (bold) t.setTypeface(Typeface.DEFAULT_BOLD); return t; }
    LinearLayout.LayoutParams lp(int top) { LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(-1, -2); p.topMargin = dp(top); return p; }
    String money(double v) { return String.format(Locale.US, "%,.0f", v); }

    @Override protected void onCreate(Bundle b) {
        super.onCreate(b); sp = getSharedPreferences("d", 0);
        ScrollView sv = new ScrollView(this); sv.setBackgroundColor(BG); sv.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        LinearLayout c = new LinearLayout(this); c.setOrientation(LinearLayout.VERTICAL); c.setPadding(dp(16), dp(40), dp(16), dp(40)); sv.addView(c);
        c.addView(tv("💼 سعري", 30, CY, true)); c.addView(tv("احسب سعر ساعتك وسعر مشروعك كمستقل (فريلانسر)", 14, SUB, false));
        out = tv("", 15, TXT, true); out.setPadding(dp(16), dp(16), dp(16), dp(16)); out.setBackground(bg(Color.parseColor("#0B4A63"), 20)); c.addView(out, lp(14));
        for (int i = 0; i < F.length; i++) { if (i == 0) c.addView(tv("دخلك", 16, CY, true), lp(16)); if (i == 3) c.addView(tv("وقتك", 16, CY, true), lp(16)); if (i == 7) c.addView(tv("المشروع", 16, CY, true), lp(16));
            c.addView(tv(F[i][1], 13, SUB, true), lp(8)); final EditText e = new EditText(this); e.setInputType(InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_FLAG_DECIMAL); e.setTextColor(TXT); e.setTextSize(16); e.setSingleLine(true); e.setGravity(Gravity.START);
            e.setBackground(bg(CARD, 12)); e.setPadding(dp(12), dp(10), dp(12), dp(10)); e.setLayoutDirection(View.LAYOUT_DIRECTION_LTR); e.setText(sp.getString(F[i][0], F[i][2])); final String key = F[i][0];
            e.addTextChangedListener(new TextWatcher() { public void beforeTextChanged(CharSequence s, int a, int b, int d) {} public void onTextChanged(CharSequence s, int a, int b, int d) {} public void afterTextChanged(Editable ed) { sp.edit().putString(key, ed.toString()).apply(); calc(); } }); f[i] = e; c.addView(e, lp(4)); }
        c.addView(tv("الحساب: (الدخل + المصاريف) ÷ (١ − الضريبة) ثم × (١ + هامش الربح)، مقسوماً على ساعاتك المفوترة الفعلية في السنة. الأرقام تقدير لمساعدتك، وفاوض حسب السوق والعميل.", 12, SUB, false), lp(16));
        setContentView(sv); calc();
    }

    double v(int i) { try { return Double.parseDouble(f[i].getText().toString()); } catch (Exception e) { return 0; } }

    void calc() {
        if (out == null || f[9] == null) return; double net = v(0), exp = v(1), tax = v(2) / 100, days = v(3), hrs = v(4), vac = v(5), pr = v(6) / 100, est = v(7), buf = v(8) / 100, fx = v(9);
        if (days <= 0 || days > 7 || hrs <= 0 || tax >= 0.9) { out.setText("راجع أيام وساعات العمل والضريبة."); return; }
        double workDays = days * 52 - vac; if (workDays <= 0) { out.setText("أيام الإجازة أكبر من أيام العمل في السنة."); return; }
        double hoursYear = workDays * hrs, grossMonth = (net + exp) / (1 - tax) * (1 + pr), rate = grossMonth * 12 / hoursYear, daily = rate * hrs, quote = rate * est * (1 + buf);
        StringBuilder s = new StringBuilder();
        s.append("⏱️ سعر الساعة: ").append(money(rate)).append(" ج.م");
        if (fx > 0) s.append("  (≈ $").append(String.format(Locale.US, "%.1f", rate / fx)).append(")");
        s.append("\n📅 سعر اليوم: ").append(money(daily)).append(" ج.م\n🗓️ إيراد شهري لازم: ").append(money(grossMonth)).append(" ج.م\n🕒 ساعات مفوترة في السنة: ").append((int) hoursYear).append("\n");
        s.append("\n📦 عرض سعر المشروع (").append((int) est).append(" ساعة + ").append((int) (buf * 100)).append("٪ هامش): ").append(money(quote)).append(" ج.م");
        if (fx > 0) s.append("  (≈ $").append(String.format(Locale.US, "%,.0f", quote / fx)).append(")");
        s.append("\n⌛ مدة التنفيذ التقريبية: ").append(String.format(Locale.US, "%.1f", est * (1 + buf) / hrs)).append(" يوم عمل");
        out.setText(s.toString());
    }
}
