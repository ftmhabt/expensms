package ir.vida.kharj;

import android.app.Activity;
import android.app.NotificationManager;
import android.os.Bundle;
import android.text.InputType;
import android.view.View;
import android.widget.*;

public class AddActivity extends Activity {
    @Override
    protected void onCreate(Bundle s) {
        super.onCreate(s);
        long amount = getIntent().getLongExtra("amount", 0);
        int id = getIntent().getIntExtra("id", 0);
        setFinishOnTouchOutside(false);

        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        box.setPadding(48, 48, 48, 24);

        TextView head = new TextView(this);
        head.setText("مبلغ (ریال)");
        EditText money = new EditText(this);
        money.setInputType(InputType.TYPE_CLASS_NUMBER);
        if (amount > 0) money.setText(String.valueOf(amount));
        EditText title = new EditText(this);
        title.setHint("برای چی بود؟");
        title.setSingleLine();
        Button save = new Button(this);
        save.setText("ذخیره");
        save.setOnClickListener(v -> {
            long value;
            try { value = Long.parseLong(money.getText().toString()); }
            catch (NumberFormatException e) { money.setError("مبلغ؟"); return; }
            String name = title.getText().toString().trim();
            Store.add(this, name.isEmpty() ? "بدون عنوان" : name, value);
            getSystemService(NotificationManager.class).cancel(id);
            finish();
        });

        box.addView(head);
        box.addView(money);
        box.addView(title);
        box.addView(save);
        setContentView(box, new android.view.ViewGroup.LayoutParams(-1, -2));
        title.requestFocus();
        getWindow().setSoftInputMode(android.view.WindowManager.LayoutParams.SOFT_INPUT_STATE_VISIBLE);
    }
}
