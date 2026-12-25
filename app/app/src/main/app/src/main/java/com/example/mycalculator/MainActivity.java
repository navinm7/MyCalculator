package com.example.mycalculator;

import android.app.Activity;
import android.os.Bundle;
import android.graphics.Color;
import android.view.Gravity;
import android.widget.*;
import android.view.View;
import java.math.BigDecimal;
import java.math.MathContext;

public class MainActivity extends Activity {
    TextView display;
    String current="0", operator="";
    double first=0;
    boolean fresh=false;

    int dp(int x) {
        return (int)(x*getResources().getDisplayMetrics().density);
    }

    public void onCreate(Bundle b) {
        super.onCreate(b);
        getWindow().setStatusBarColor(Color.rgb(17,19,24));
        getWindow().setNavigationBarColor(Color.rgb(17,19,24));

        LinearLayout root=new LinearLayout(this);
        root.setOrientation(1);
        root.setPadding(dp(18),dp(24),dp(18),dp(16));
        root.setBackgroundColor(Color.rgb(17,19,24));
        setContentView(root);

        TextView title=new TextView(this);
        title.setText("My Calculator");
        title.setTextSize(24);
        title.setTextColor(Color.WHITE);
        root.addView(title);

        display=new TextView(this);
        display.setTextSize(42);
        display.setTextColor(Color.WHITE);
        display.setGravity(Gravity.RIGHT|Gravity.CENTER_VERTICAL);
        display.setPadding(dp(12),dp(20),dp(12),dp(20));
        display.setBackgroundColor(Color.rgb(32,36,44));
        LinearLayout.LayoutParams screen=new LinearLayout.LayoutParams(-1,0,1);
        screen.setMargins(0,dp(22),0,dp(18));
        root.addView(display,screen);

        String[][] keys={
            {"AC","⌫","%","÷"},
            {"7","8","9","×"},
            {"4","5","6","−"},
            {"1","2","3","+"},
            {"±","0",".","="}
        };

        GridLayout grid=new GridLayout(this);
        grid.setColumnCount(4);
        grid.setRowCount(5);
        root.addView(grid,new LinearLayout.LayoutParams(-1,0,2));

        for(String[] row:keys) {
            for(String key:row) {
                Button btn=new Button(this);
                btn.setText(key);
                btn.setTextSize(21);
                btn.setTextColor(Color.WHITE);
                btn.setAllCaps(false);
                btn.setBackgroundTintList(
                    android.content.res.ColorStateList.valueOf(
                        key.equals("=")?Color.rgb(34,197,94):
                        ("AC⌫%÷×−+".contains(key)&&key.length()==1 ||
                         key.equals("AC")||key.equals("⌫"))?
                        Color.rgb(65,72,84):Color.rgb(45,50,60)
                    )
                );

                GridLayout.LayoutParams p=new GridLayout.LayoutParams();
                p.width=0;
                p.height=0;
                p.columnSpec=GridLayout.spec(GridLayout.UNDEFINED,1f);
                p.rowSpec=GridLayout.spec(GridLayout.UNDEFINED,1f);
                p.setMargins(dp(4),dp(4),dp(4),dp(4));
                grid.addView(btn,p);
                btn.setOnClickListener(v->press(key));
            }
        }
        refresh();
    }

    String format(double n) {
        if(!Double.isFinite(n)) return "Error";
        return BigDecimal.valueOf(n)
            .round(new MathContext(10))
            .stripTrailingZeros().toPlainString();
    }

    void refresh() {
        display.setText(current);
    }

    void press(String k) {
        if(k.matches("[0-9]")||k.equals(".")) {
            if(fresh||current.equals("Error")) {
                current=k.equals(".")?"0.":k;
                fresh=false;
            } else if(k.equals(".")&&current.contains(".")) return;
            else if(current.equals("0")&&!k.equals(".")) current=k;
            else if(current.length()<15) current+=k;
        }
        else if(k.equals("AC")) {
            current="0";operator="";first=0;fresh=false;
        }
        else if(k.equals("⌫")) {
            current=current.length()<=1||current.equals("Error")?
                "0":current.substring(0,current.length()-1);
        }
        else if(k.equals("±")) {
            if(!current.equals("Error"))
                current=format(-Double.parseDouble(current));
        }
        else if(k.equals("%")) {
            if(!current.equals("Error"))
                current=format(Double.parseDouble(current)/100);
        }
        else if(k.equals("=")) calculate();
        else {
            if(!current.equals("Error")) {
                if(!operator.isEmpty()&&!fresh) calculate();
                if(!current.equals("Error")) {
                    first=Double.parseDouble(current);
                    operator=k;
                    fresh=true;
                }
            }
        }
        refresh();
    }

    void calculate() {
        if(operator.isEmpty()||current.equals("Error")) return;
        double second=Double.parseDouble(current),result;
        switch(operator) {
            case "+":result=first+second;break;
            case "−":result=first-second;break;
            case "×":result=first*second;break;
            case "÷":
                if(second==0) {
                    current="Error";operator="";fresh=true;
                    return;
                }
                result=first/second;break;
            default:return;
        }
        current=format(result);
        operator="";
        fresh=true;
    }
}
