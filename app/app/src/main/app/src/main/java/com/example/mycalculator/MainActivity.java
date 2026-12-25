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
    String current="0", op="";
    double first=0;
    boolean fresh=false;

    int dp(int n) {
        return (int)(n*getResources().getDisplayMetrics().density+0.5f);
    }

    @Override
    public void onCreate(Bundle b) {
        super.onCreate(b);

        getWindow().setStatusBarColor(Color.rgb(17,19,24));
        getWindow().setNavigationBarColor(Color.rgb(17,19,24));

        LinearLayout root=new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(12),dp(20),dp(12),dp(12));
        root.setBackgroundColor(Color.rgb(17,19,24));
        setContentView(root);

        TextView title=new TextView(this);
        title.setText("My Calculator");
        title.setTextSize(25);
        title.setTextColor(Color.WHITE);
        title.setGravity(Gravity.CENTER);
        root.addView(title,new LinearLayout.LayoutParams(-1,dp(55)));

        display=new TextView(this);
        display.setText("0");
        display.setTextSize(40);
        display.setTextColor(Color.WHITE);
        display.setGravity(Gravity.RIGHT|Gravity.CENTER_VERTICAL);
        display.setPadding(dp(12),dp(12),dp(12),dp(12));
        display.setBackgroundColor(Color.rgb(32,36,44));

        LinearLayout.LayoutParams screen=
            new LinearLayout.LayoutParams(-1,0,1);
        screen.setMargins(0,dp(15),0,dp(15));
        root.addView(display,screen);

        String[][] keys={
            {"AC","⌫","%","÷"},
            {"7","8","9","×"},
            {"4","5","6","−"},
            {"1","2","3","+"},
            {"±","0",".","="}
        };

        for(String[] row:keys) {
            LinearLayout line=new LinearLayout(this);
            line.setOrientation(LinearLayout.HORIZONTAL);

            root.addView(line,
                new LinearLayout.LayoutParams(-1,0,1));

            for(String key:row) {
                Button btn=new Button(this);
                btn.setText(key);
                btn.setTextSize(20);
                btn.setTextColor(Color.WHITE);
                btn.setAllCaps(false);

                int color=key.equals("=")?
                    Color.rgb(34,197,94):
                    Color.rgb(55,62,75);

                btn.setBackgroundTintList(
                    android.content.res.ColorStateList.valueOf(color));

                LinearLayout.LayoutParams p=
                    new LinearLayout.LayoutParams(0,-1,1);
                p.setMargins(dp(3),dp(3),dp(3),dp(3));
                line.addView(btn,p);

                btn.setOnClickListener(v->press(key));
            }
        }
    }

    String fmt(double n) {
        if(!Double.isFinite(n)) return "Error";
        return BigDecimal.valueOf(n)
            .round(new MathContext(10))
            .stripTrailingZeros().toPlainString();
    }

    void press(String k) {
        if(k.matches("[0-9]")||k.equals(".")) {
            if(fresh||current.equals("Error")) {
                current=k.equals(".")?"0.":k;
                fresh=false;
            } else if(k.equals(".")&&current.contains(".")) {
                return;
            } else if(current.equals("0")&&!k.equals(".")) {
                current=k;
            } else if(current.length()<15) {
                current+=k;
            }
        }
        else if(k.equals("AC")) {
            current="0";op="";first=0;fresh=false;
        }
        else if(k.equals("⌫")) {
            current=current.equals("Error")||current.length()==1?
                "0":current.substring(0,current.length()-1);
            fresh=false;
        }
        else if(k.equals("±")) {
            if(!current.equals("Error"))
                current=fmt(-Double.parseDouble(current));
        }
        else if(k.equals("%")) {
            if(!current.equals("Error"))
                current=fmt(Double.parseDouble(current)/100);
        }
        else if(k.equals("=")) {
            calculate();
        }
        else {
            if(current.equals("Error")) return;
            if(!op.isEmpty()&&!fresh) calculate();
            if(!current.equals("Error")) {
                first=Double.parseDouble(current);
                op=k;
                fresh=true;
            }
        }
        display.setText(current);
    }

    void calculate() {
        if(op.isEmpty()||current.equals("Error")) return;

        double second=Double.parseDouble(current);
        double result;

        switch(op) {
            case "+": result=first+second;break;
            case "−": result=first-second;break;
            case "×": result=first*second;break;
            case "÷":
                if(second==0) {
                    current="Error";
                    op="";
                    fresh=true;
                    return;
                }
                result=first/second;
                break;
            default:return;
        }

        current=fmt(result);
        op="";
        fresh=true;
    }
}
