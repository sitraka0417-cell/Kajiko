package mg.kajy.fraismvola;

import android.app.Activity;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.graphics.Insets;
import android.graphics.Typeface;
import android.os.Build;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.Gravity;
import android.view.View;
import android.view.WindowInsets;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

public class MainActivity extends Activity {
    private boolean haveMode = true;
    private long copyValue;
    private EditText amount;

    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        setContentView(R.layout.activity_main);
        amount = findViewById(R.id.amount);
        if (state != null) haveMode = state.getBoolean("have", true);

        findViewById(R.id.modeHave).setOnClickListener(v -> setMode(true));
        findViewById(R.id.modeSend).setOnClickListener(v -> setMode(false));
        findViewById(R.id.copy).setOnClickListener(v -> copy());

        amount.addTextChangedListener(new TextWatcher() {
            private boolean busy;
            @Override public void beforeTextChanged(CharSequence s, int a, int b, int c) {}
            @Override public void onTextChanged(CharSequence s, int a, int b, int c) {}
            @Override public void afterTextChanged(Editable e) {
                if (busy) return;
                busy = true;
                long n = value();
                String text = n > 0 ? Kajy.fmt(n) : "";
                e.replace(0, e.length(), text);
                amount.setSelection(amount.length());
                busy = false;
                render();
            }
        });

        // Ho an'ny edge-to-edge (Android 15+): aza avela ho rakotry ny barre sy clavier
        View root = findViewById(R.id.root);
        root.setOnApplyWindowInsetsListener((v, insets) -> {
            if (Build.VERSION.SDK_INT >= 30) {
                Insets i = insets.getInsets(WindowInsets.Type.systemBars()
                        | WindowInsets.Type.displayCutout() | WindowInsets.Type.ime());
                v.setPadding(i.left, i.top, i.right, i.bottom);
            }
            return insets;
        });

        setMode(haveMode);
    }

    @Override
    protected void onRestoreInstanceState(Bundle state) {
        super.onRestoreInstanceState(state);
        render();
    }

    @Override
    protected void onSaveInstanceState(Bundle out) {
        super.onSaveInstanceState(out);
        out.putBoolean("have", haveMode);
    }

    private long value() {
        String d = amount.getText().toString().replaceAll("[^0-9]", "");
        if (d.length() > 9) d = d.substring(0, 9);
        return d.isEmpty() ? 0 : Long.parseLong(d);
    }

    private void setMode(boolean have) {
        haveMode = have;
        findViewById(R.id.modeHave).setSelected(have);
        findViewById(R.id.modeSend).setSelected(!have);
        setText(R.id.label, getString(have ? R.string.mode_have : R.string.mode_send));
        render();
    }

    private void render() {
        long v = value();
        if (v == 0) {
            message("Soraty ambony ny vola mba hahitana ny valiny.", false);
            return;
        }
        if (haveMode) {
            if (v < Kajy.MIN_TOTAL) {
                message("Tsy ampy. Ny transfert kely indrindra dia " + ar(Kajy.MIN) + " + "
                        + ar(Kajy.T[0][2]) + " frais = " + ar(Kajy.MIN_TOTAL) + ".", true);
                return;
            }
            long[] best = Kajy.maxSend(v);
            long a = best[0];
            int t = (int) best[1];
            long fee = Kajy.T[t][2];
            long left = v - a - fee;
            String note = null;
            if (a == Kajy.MAX && left > 0) {
                note = "Ny " + ar(Kajy.MAX) + " no fetra isaky ny transfert. Mbola misy "
                        + ar(left) + " sisa ao amin'ny compte.";
            } else if (left > 0) {
                note = "Mijanona " + ar(left) + " satria raha mihoatra ny " + ar(a)
                        + " ny alefa dia miakatra ny frais.";
            }
            result("Montant hosoratanao", a, "Vola ao amin'ny compte", v, fee,
                    "Sisa ao amin'ny compte", left, note, "Adikao ny montant", t);
        } else {
            if (v < Kajy.MIN) {
                message("Ny montant kely indrindra azo alefa dia " + ar(Kajy.MIN) + ".", true);
                return;
            }
            if (v > Kajy.MAX) {
                message("Tsy mihoatra ny " + ar(Kajy.MAX)
                        + " ny transfert iray. Zarao amin'ny transfert maromaro.", true);
                return;
            }
            int t = Kajy.tranche(v);
            long fee = Kajy.T[t][2];
            String note = null;
            if (t > 0 && v - Kajy.T[t - 1][1] <= 1000) {
                long[] p = Kajy.T[t - 1];
                note = "Raha " + ar(p[1]) + " no alefa (" + ar(v - p[1]) + " latsaka), "
                        + ar(p[2]) + " ny frais: tsitsy " + ar(fee - p[2]) + ".";
            }
            result("Vola ilaina ao amin'ny compte", v + fee, "Montant halefa", v, fee,
                    "Total", v + fee, note, "Adikao ny total", t);
        }
    }

    private void message(String text, boolean bad) {
        findViewById(R.id.details).setVisibility(View.GONE);
        TextView m = findViewById(R.id.message);
        m.setVisibility(View.VISIBLE);
        m.setText(text);
        m.setTextColor(getColor(bad ? R.color.bad : R.color.muted));
        drawLadder(-1);
    }

    private void result(String kicker, long hero, String firstLabel, long first, long fee,
                        String totalLabel, long total, String note, String button, int t) {
        findViewById(R.id.message).setVisibility(View.GONE);
        findViewById(R.id.details).setVisibility(View.VISIBLE);
        copyValue = hero;
        setText(R.id.kicker, kicker);
        setText(R.id.hero, ar(hero));
        setText(R.id.firstLabel, firstLabel);
        setText(R.id.firstValue, ar(first));
        setText(R.id.feeValue, ar(fee));
        setText(R.id.totalLabel, totalLabel);
        setText(R.id.totalValue, ar(total));
        TextView n = findViewById(R.id.note);
        n.setVisibility(note == null ? View.GONE : View.VISIBLE);
        n.setText(note);
        ((Button) findViewById(R.id.copy)).setText(button);
        drawLadder(t);
    }

    private void drawLadder(int active) {
        LinearLayout ladder = findViewById(R.id.ladder);
        ladder.removeAllViews();
        float dp = getResources().getDisplayMetrics().density;
        for (int i = 0; i < Kajy.T.length; i++) {
            boolean on = i == active;
            LinearLayout row = new LinearLayout(this);
            row.setBackgroundResource(on ? R.drawable.row_on : R.drawable.field);
            int p = (int) (12 * dp);
            row.setPadding(p, p, p, p);

            TextView range = cell(Kajy.fmt(Kajy.T[i][0]) + " – " + ar(Kajy.T[i][1]), on);
            row.addView(range, new LinearLayout.LayoutParams(0, -2, 1));
            TextView fee = cell(ar(Kajy.T[i][2]), on);
            fee.setGravity(Gravity.END);
            row.addView(fee);

            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1, -2);
            lp.topMargin = (int) (6 * dp);
            ladder.addView(row, lp);
        }
    }

    private TextView cell(String text, boolean on) {
        TextView v = new TextView(this);
        v.setText(text);
        v.setTextSize(14);
        v.setTextColor(getColor(on ? R.color.fg : R.color.muted));
        if (on) v.setTypeface(Typeface.DEFAULT_BOLD);
        return v;
    }

    private void copy() {
        ClipboardManager c = (ClipboardManager) getSystemService(CLIPBOARD_SERVICE);
        c.setPrimaryClip(ClipData.newPlainText("montant", Long.toString(copyValue)));
        // Android 13+ efa mampiseho hafatra avy hatrany
        if (Build.VERSION.SDK_INT < 33) {
            Toast.makeText(this, "Voadika", Toast.LENGTH_SHORT).show();
        }
    }

    private void setText(int id, String text) {
        ((TextView) findViewById(id)).setText(text);
    }

    private static String ar(long n) {
        return Kajy.fmt(n) + " Ar";
    }
}
