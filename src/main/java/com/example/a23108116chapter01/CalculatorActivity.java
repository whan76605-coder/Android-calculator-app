package com.example.a23108116chapter01;

import android.annotation.SuppressLint;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class CalculatorActivity extends AppCompatActivity implements View.OnClickListener {

    private TextView tv_result;
    private String operator = ""; // 当前运算符
    private String firstNum = "";  // 第一个操作数
    private String secondNum = ""; // 第二个操作数
    private String showText = "";  // 屏幕显示的文本

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_calculator);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        tv_result = findViewById(R.id.tv_result);
        // 初始化所有按钮并设置监听
        int[] btnIds = {
                R.id.btn_cancel, R.id.btn_divide, R.id.btn_multiply, R.id.btn_clear,
                R.id.btn_seven, R.id.btn_eight, R.id.btn_nine, R.id.btn_plus,
                R.id.btn_four, R.id.btn_five, R.id.btn_six, R.id.btn_minus,
                R.id.btn_one, R.id.btn_two, R.id.btn_three,
                R.id.btn_reciprocal, R.id.btn_zero, R.id.btn_dot, R.id.btn_equal
        };

        for (int id : btnIds) {
            findViewById(id).setOnClickListener(this);
        }
        // 专门处理 ImageButton 开根号
        findViewById(R.id.ib_sqrt).setOnClickListener(this);

    }

    @Override
    public void onClick(View v) {

        int viewId = v.getId();
        String inputText;

        if (viewId == R.id.ib_sqrt) {
            inputText = "√";
        } else {
            inputText = ((Button) v).getText().toString();
        }

        if (viewId == R.id.btn_clear) {
            clearAll();
        } else if (viewId == R.id.btn_cancel) {
            if (!operator.isEmpty()) secondNum = ""; else firstNum = "";
        } else if (viewId == R.id.btn_equal) {
            calculate();
        } else if (isOperator(inputText)) {
            if (!firstNum.isEmpty()) {
                operator = inputText;
            }
        } else if (inputText.equals("√") || inputText.equals("1/X")) {
            doSpecialCalc(inputText);
        } else {
            // --- 核心优化：处理数字和小数点输入 ---
            handleInput(inputText);
        }
        refreshText();
    }

    // 函数功能实现

    // 处理数字和小数点的核心逻辑
    private void handleInput(String input) {
        if (operator.isEmpty()) {
            // 正在输入第一个数
            if (input.equals(".")) {
                if (firstNum.contains(".")) return; // 已有小数点，直接无视
                if (firstNum.isEmpty()) firstNum = "0"; // 没数先点点，补为"0."
            }
            firstNum += input;
        } else {
            // 正在输入第二个数
            if (input.equals(".")) {
                if (secondNum.contains(".")) return; // 已有小数点，直接无视
                if (secondNum.isEmpty()) secondNum = "0"; // 同上
            }
            secondNum += input;
        }
    }

    // 实现计算功能
    private void calculate() {
        if (firstNum.isEmpty() || secondNum.isEmpty() || operator.isEmpty()) return;

        try {
            double n1 = Double.parseDouble(firstNum);
            double n2 = Double.parseDouble(secondNum);
            double res = 0;

            switch (operator) {
                case "+": res = n1 + n2; break;
                case "-": res = n1 - n2; break;
                case "×": res = n1 * n2; break;
                case "÷":
                    if (n2 == 0) {
                        Toast.makeText(this, "除数不能为0", Toast.LENGTH_SHORT).show();
                        return;
                    }
                    res = n1 / n2;
                    break;
            }

            firstNum = formatResult(res);
            operator = "";
            secondNum = "";
        } catch (Exception e) {
            Toast.makeText(this, "输入错误", Toast.LENGTH_SHORT).show();
            clearAll();
        }
    }

    // 特殊值处理
    private void doSpecialCalc(String op) {
        String target = secondNum.isEmpty() ? firstNum : secondNum;
        if (target.isEmpty()) return;

        try {
            double val = Double.parseDouble(target);
            if (op.equals("√")) {
                if (val < 0) {
                    Toast.makeText(this, "负数不能开根号", Toast.LENGTH_SHORT).show();
                    return;
                }
                val = Math.sqrt(val);
            } else {
                if (val == 0) {
                    Toast.makeText(this, "0没有倒数", Toast.LENGTH_SHORT).show();
                    return;
                }
                val = 1.0 / val;
            }

            if (secondNum.isEmpty()) firstNum = formatResult(val);
            else secondNum = formatResult(val);
        } catch (Exception e) {
            clearAll();
        }
    }

    // 判断是否为运算符
    private boolean isOperator(String s) {
        return s.equals("+") || s.equals("-") || s.equals("×") || s.equals("÷");
    }

    // 清屏
    private void clearAll() {
        firstNum = "";
        secondNum = "";
        operator = "";
        showText = "";
        tv_result.setText("0");
    }

    // 刷新文本
    private void refreshText() {
        showText = firstNum + operator + secondNum;
        tv_result.setText(showText.isEmpty() ? "0" : showText);
    }

    // 格式化输
    @SuppressLint("DefaultLocale")
    private String formatResult(double d) {
        if (d == (long) d) return String.format("%d", (long) d);
        return String.valueOf(d);
    }

}
