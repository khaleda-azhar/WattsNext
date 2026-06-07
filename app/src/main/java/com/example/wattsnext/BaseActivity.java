package com.example.wattsnext;

import android.app.AlertDialog;
import android.content.DialogInterface;
import android.content.SharedPreferences;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.Spinner;

import androidx.appcompat.app.ActionBar;
import androidx.appcompat.app.AppCompatActivity;

public class BaseActivity extends AppCompatActivity {

    int topBarColor;
    int backgroundColor;
    int primaryButtonColor;
    int secondaryButtonColor;
    int tertiaryButtonColor;
    int mainTextColor;
    int secondaryTextColor;
    int headingTextColor;
    int inputBackgroundColor;
    boolean isDarkMode = false;

    @Override
    protected void onResume() {
        super.onResume();
        applySavedTheme();
    }

    public void applySavedTheme() {
        SharedPreferences sharedPreferences = getSharedPreferences("ThemePrefs", MODE_PRIVATE);
        String themeName = sharedPreferences.getString("selectedTheme", "Default");

        setThemeColors(themeName);

        ActionBar actionBar = getSupportActionBar();
        if (actionBar != null) {
            actionBar.setBackgroundDrawable(new ColorDrawable(topBarColor));
        }

        getWindow().setStatusBarColor(topBarColor);
        getWindow().setNavigationBarColor(Color.parseColor("#EEEEEE"));

        View rootView = findViewById(android.R.id.content);
        applyThemeRecursively(rootView);
    }

    private void setThemeColors(String themeName) {
        isDarkMode = false;

        if (themeName.equals("Purple")) {
            topBarColor = Color.parseColor("#6A1B9A");
            backgroundColor = Color.parseColor("#F8F1FF");
            primaryButtonColor = Color.parseColor("#8E24AA");
            secondaryButtonColor = Color.parseColor("#BA68C8");
            tertiaryButtonColor = Color.parseColor("#9C27B0");
            mainTextColor = Color.parseColor("#222222");
            secondaryTextColor = Color.parseColor("#555555");
            headingTextColor = Color.parseColor("#6A1B9A");
            inputBackgroundColor = Color.parseColor("#FFFFFF");

        } else if (themeName.equals("Pink")) {
            topBarColor = Color.parseColor("#C2185B");
            backgroundColor = Color.parseColor("#FFF1F6");
            primaryButtonColor = Color.parseColor("#D81B60");
            secondaryButtonColor = Color.parseColor("#EC407A");
            tertiaryButtonColor = Color.parseColor("#AD1457");
            mainTextColor = Color.parseColor("#222222");
            secondaryTextColor = Color.parseColor("#555555");
            headingTextColor = Color.parseColor("#C2185B");
            inputBackgroundColor = Color.parseColor("#FFFFFF");

        } else if (themeName.equals("Green")) {
            topBarColor = Color.parseColor("#1B5E20");
            backgroundColor = Color.parseColor("#F1FFF4");
            primaryButtonColor = Color.parseColor("#2E7D32");
            secondaryButtonColor = Color.parseColor("#4CAF50");
            tertiaryButtonColor = Color.parseColor("#388E3C");
            mainTextColor = Color.parseColor("#222222");
            secondaryTextColor = Color.parseColor("#555555");
            headingTextColor = Color.parseColor("#1B5E20");
            inputBackgroundColor = Color.parseColor("#FFFFFF");

        } else if (themeName.equals("Orange")) {
            topBarColor = Color.parseColor("#E65100");
            backgroundColor = Color.parseColor("#FFF7EF");
            primaryButtonColor = Color.parseColor("#EF6C00");
            secondaryButtonColor = Color.parseColor("#FB8C00");
            tertiaryButtonColor = Color.parseColor("#F57C00");
            mainTextColor = Color.parseColor("#222222");
            secondaryTextColor = Color.parseColor("#555555");
            headingTextColor = Color.parseColor("#E65100");
            inputBackgroundColor = Color.parseColor("#FFFFFF");

        } else if (themeName.equals("Dark Mode")) {
            isDarkMode = true;

            topBarColor = Color.parseColor("#121212");
            backgroundColor = Color.parseColor("#1E1E1E");
            primaryButtonColor = Color.parseColor("#424242");
            secondaryButtonColor = Color.parseColor("#616161");
            tertiaryButtonColor = Color.parseColor("#757575");
            mainTextColor = Color.parseColor("#F5F5F5");
            secondaryTextColor = Color.parseColor("#D0D0D0");
            headingTextColor = Color.parseColor("#FFFFFF");
            inputBackgroundColor = Color.parseColor("#2A2A2A");

        } else {
            // Default theme
            topBarColor = Color.parseColor("#0D47A1");
            backgroundColor = Color.parseColor("#F5F9FF");
            primaryButtonColor = Color.parseColor("#1565C0");
            secondaryButtonColor = Color.parseColor("#42A5F5");
            tertiaryButtonColor = Color.parseColor("#1976D2");
            mainTextColor = Color.parseColor("#222222");
            secondaryTextColor = Color.parseColor("#555555");
            headingTextColor = Color.parseColor("#0D47A1");
            inputBackgroundColor = Color.parseColor("#FFFFFF");
        }
    }

    private void applyThemeRecursively(View view) {
        if (view == null) {
            return;
        }

        if (view instanceof ViewGroup) {
            view.setBackgroundColor(backgroundColor);

            ViewGroup group = (ViewGroup) view;

            for (int i = 0; i < group.getChildCount(); i++) {
                applyThemeRecursively(group.getChildAt(i));
            }
        }

        if (view instanceof Button) {
            styleButton((Button) view);
        }

        if (view instanceof TextView && !(view instanceof Button)) {
            styleTextView((TextView) view);
        }

        if (view instanceof EditText) {
            styleEditText((EditText) view);
        }

        if (view instanceof Spinner) {
            styleSpinner((Spinner) view);
        }

        if (view instanceof ListView) {
            ListView listView = (ListView) view;
            listView.setBackgroundColor(backgroundColor);
        }
    }

    private void styleButton(Button button) {
        int id = button.getId();

        if (id == R.id.btnCalculate || id == R.id.btnStartCalculating) {
            button.setBackgroundTintList(ColorStateList.valueOf(primaryButtonColor));

        } else if (id == R.id.btnViewBills
                || id == R.id.btnEdit
                || id == R.id.btnUpdateBill
                || id == R.id.btnSaveBill) {
            button.setBackgroundTintList(ColorStateList.valueOf(secondaryButtonColor));

        } else if (id == R.id.btnAbout
                || id == R.id.btnBackHome
                || id == R.id.btnBackList
                || id == R.id.btnBackAbout
                || id == R.id.btnClear) {
            button.setBackgroundTintList(ColorStateList.valueOf(tertiaryButtonColor));

        } else if (id == R.id.btnDelete) {
            button.setBackgroundTintList(ColorStateList.valueOf(Color.parseColor("#D32F2F")));

        } else if (id == R.id.btnCancelEdit) {
            button.setBackgroundTintList(ColorStateList.valueOf(Color.parseColor("#757575")));

        } else {
            button.setBackgroundTintList(ColorStateList.valueOf(primaryButtonColor));
        }

        button.setTextColor(Color.WHITE);
    }

    private void styleTextView(TextView textView) {
        int id = textView.getId();

        if (id == R.id.tvGithubUrl) {
            if (isDarkMode) {
                textView.setTextColor(Color.parseColor("#90CAF9"));
            } else {
                textView.setTextColor(topBarColor);
            }

        } else if (id == R.id.tvStudentInfoTitle
                || id == R.id.tvInstructionTitle
                || id == R.id.tvWebsiteTitle
                || id == R.id.tvMainPageTitle
                || id == R.id.tvBillListPageTitle
                || id == R.id.tvBillDetailPageTitle
                || id == R.id.tvEditBillPageTitle
                || id == R.id.tvAboutPageTitle
                || id == R.id.tvAppNameTitle
                || id == R.id.tvWelcomeTitle) {
            textView.setTextColor(headingTextColor);

        } else if (id == R.id.tvInstruction
                || id == R.id.tvNotice
                || id == R.id.tvAppDescription
                || id == R.id.tvCopyright
                || id == R.id.tvWelcomeDescription) {
            textView.setTextColor(secondaryTextColor);

        } else {
            textView.setTextColor(mainTextColor);
        }
    }

    private void styleEditText(EditText editText) {
        editText.setTextColor(mainTextColor);
        editText.setHintTextColor(secondaryTextColor);
        editText.setBackgroundTintList(ColorStateList.valueOf(secondaryButtonColor));
    }

    private void styleSpinner(Spinner spinner) {
        spinner.setBackgroundColor(inputBackgroundColor);
        spinner.setBackgroundTintList(ColorStateList.valueOf(secondaryButtonColor));
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_theme, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == R.id.action_theme) {
            showThemeDialog();
            return true;
        }

        return super.onOptionsItemSelected(item);
    }

    private void showThemeDialog() {
        String[] themes = {"Default", "Purple", "Pink", "Green", "Orange", "Dark Mode"};

        SharedPreferences sharedPreferences = getSharedPreferences("ThemePrefs", MODE_PRIVATE);
        String currentTheme = sharedPreferences.getString("selectedTheme", "Default");

        int checkedItem = 0;

        for (int i = 0; i < themes.length; i++) {
            if (themes[i].equals(currentTheme)) {
                checkedItem = i;
                break;
            }
        }

        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Choose App Theme");

        builder.setSingleChoiceItems(themes, checkedItem, new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialogInterface, int which) {
                String selectedTheme = themes[which];

                SharedPreferences.Editor editor = sharedPreferences.edit();
                editor.putString("selectedTheme", selectedTheme);
                editor.apply();

                dialogInterface.dismiss();
                recreate();
            }
        });

        builder.setNegativeButton("Cancel", null);
        builder.show();
    }
}