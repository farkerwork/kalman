//悬浮窗模块
package com.app;
import android.content.Context;
import android.graphics.Color;
import android.graphics.PixelFormat;
import android.os.Handler;
import android.os.Looper;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.WindowManager;
import android.widget.CompoundButton;
import android.widget.LinearLayout;
import android.widget.Switch;
import android.widget.TextView;
import android.app.Activity;

public class FloatWindowManager {
    
    private static Context ctx; // 应用上下文
    private static WindowManager windowManager;
    private static View floatView; // 悬浮窗根视图
    private static TextView gyroDataText; // 陀螺仪数据显示
    private static Switch gyroSwitch; // 陀螺仪开关
    private static android.widget.SeekBar xMultiplierSeekBar; // X轴倍数滑块
    private static android.widget.SeekBar yMultiplierSeekBar; // Y轴倍数滑块
    private static TextView xMultiplierText; // X轴倍数显示
    private static TextView yMultiplierText; // Y轴倍数显示
    private static Gyroscope gyroscope; // 陀螺仪实例
    private static boolean isShowing = false;
    private static boolean isCollapsed = false; // 是否收缩状态
    private static View collapsedView; // 收缩后的小球视图
    private static WindowManager.LayoutParams layoutParams; // 布局参数引用
	public static float mousex;
	public static float mousey;
	
    public static void startup(Activity activit)
	{

		//初始化悬浮窗管理器
		FloatWindowManager.init(activit);
		//显示悬浮窗
		FloatWindowManager.show();


	}
    // 初始化
    public static void init(Context context) {
        ctx = context.getApplicationContext();
    }
    
    // 显示悬浮窗
    public static void show() {
        if (isShowing || ctx == null) return;
        
        new Handler(Looper.getMainLooper()).post(new Runnable() {
            @Override
            public void run() {
                createFloatView();
                addToWindow();
                isShowing = true;
            }
        });
    }
    
    // 创建悬浮窗视图
    private static void createFloatView() {
        // 创建根布局
        LinearLayout container = new LinearLayout(ctx);
        container.setOrientation(LinearLayout.VERTICAL);
        container.setBackgroundColor(Color.parseColor("#CC1E88E5")); // 半透明蓝色
        container.setPadding(dpToPx(8), dpToPx(8), dpToPx(8), dpToPx(8)); // 缩小内边距
        // 设置固定宽度为150dp
        container.setLayoutParams(new LinearLayout.LayoutParams(dpToPx(150), LinearLayout.LayoutParams.WRAP_CONTENT));
        
        // 创建标题和收缩区域的水平布局
        LinearLayout headerLayout = new LinearLayout(ctx);
        headerLayout.setOrientation(LinearLayout.HORIZONTAL);
        headerLayout.setGravity(Gravity.CENTER_VERTICAL);
        headerLayout.setMinimumHeight(dpToPx(25)); // 缩小标题栏高度
        
        // 创建左上角收缩区域（改为黄色）
        View collapseArea = new View(ctx);
        collapseArea.setBackgroundColor(Color.YELLOW); // 改为黄色
        LinearLayout.LayoutParams collapseParams = new LinearLayout.LayoutParams(dpToPx(20), dpToPx(20)); // 缩小尺寸
        collapseArea.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                collapseToBall();
            }
        });
        
        // 创建标题（进一步减小大小）
        TextView title = new TextView(ctx);
        title.setText("陀螺仪菜单");
        title.setTextSize(12); // 进一步减小到12
        title.setTextColor(Color.WHITE);
        title.setGravity(Gravity.CENTER);
        title.setPadding(dpToPx(4), 0, 0, 0); // 减小左边距
        LinearLayout.LayoutParams titleParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT,
                LinearLayout.LayoutParams.WRAP_CONTENT);
        titleParams.weight = 1;
        
        headerLayout.addView(collapseArea, collapseParams);
        headerLayout.addView(title, titleParams);
        
        container.addView(headerLayout, new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT));
        
        // 创建分割线
        View divider = new View(ctx);
        divider.setBackgroundColor(Color.parseColor("#66FFFFFF"));
        container.addView(divider, new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                dpToPx(1)));
        
        // 创建陀螺仪开关控件
        gyroSwitch = new Switch(ctx);
        gyroSwitch.setText("陀螺仪开关");
        gyroSwitch.setTextColor(Color.WHITE);
        gyroSwitch.setChecked(false);
        gyroSwitch.setPadding(0, dpToPx(8), 0, dpToPx(8));
        
        // 设置开关监听
        gyroSwitch.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                if (isChecked) {
                    startGyroscope();
					FileUtils.deleteFile("/storage/emulated/0/Download/zb.txt",0);
                } else {
                    stopGyroscope();
                }
            }
        });
        
        container.addView(gyroSwitch, new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT));
        
        // 创建陀螺仪数据显示
        gyroDataText = new TextView(ctx);
        gyroDataText.setText("陀螺仪数据: 未开启");
        gyroDataText.setTextSize(12);
        gyroDataText.setTextColor(Color.WHITE);
        gyroDataText.setPadding(0, dpToPx(8), 0, 0);
        gyroDataText.setBackgroundColor(Color.parseColor("#33444444"));
        gyroDataText.setPadding(dpToPx(8), dpToPx(8), dpToPx(8), dpToPx(8));
        container.addView(gyroDataText, new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT));
        
        // 创建倍数控制区域
        LinearLayout multiplierLayout = new LinearLayout(ctx);
        multiplierLayout.setOrientation(LinearLayout.VERTICAL);
        multiplierLayout.setPadding(0, dpToPx(8), 0, 0);
        
        // 创建X轴倍数控制
        LinearLayout xMultiplierLayout = new LinearLayout(ctx);
        xMultiplierLayout.setOrientation(LinearLayout.HORIZONTAL);
        xMultiplierLayout.setGravity(Gravity.CENTER_VERTICAL);
        
        xMultiplierText = new TextView(ctx);
        xMultiplierText.setText("X倍:1.0");
        xMultiplierText.setTextSize(10);
        xMultiplierText.setTextColor(Color.WHITE);
        xMultiplierText.setPadding(0, 0, dpToPx(4), 0);
        xMultiplierText.setLayoutParams(new LinearLayout.LayoutParams(dpToPx(30), LinearLayout.LayoutParams.WRAP_CONTENT));
        
        xMultiplierSeekBar = new android.widget.SeekBar(ctx);
        xMultiplierSeekBar.setMax(20); // 0-20
        xMultiplierSeekBar.setProgress(1); // 默认1倍
        LinearLayout.LayoutParams seekBarParams = new LinearLayout.LayoutParams(
                0, LinearLayout.LayoutParams.WRAP_CONTENT);
        seekBarParams.weight = 1;
        xMultiplierSeekBar.setLayoutParams(seekBarParams);
        
        xMultiplierSeekBar.setOnSeekBarChangeListener(new android.widget.SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(android.widget.SeekBar seekBar, int progress, boolean fromUser) {
                float multiplier = progress;
                xMultiplierText.setText("X倍:" + multiplier);
                if (gyroscope != null) {
                    gyroscope.setXMultiplier(multiplier);
                }
            }
            
            @Override
            public void onStartTrackingTouch(android.widget.SeekBar seekBar) {}
            
            @Override
            public void onStopTrackingTouch(android.widget.SeekBar seekBar) {}
        });
        
        xMultiplierLayout.addView(xMultiplierText);
        xMultiplierLayout.addView(xMultiplierSeekBar);
        
        // 创建Y轴倍数控制
        LinearLayout yMultiplierLayout = new LinearLayout(ctx);
        yMultiplierLayout.setOrientation(LinearLayout.HORIZONTAL);
        yMultiplierLayout.setGravity(Gravity.CENTER_VERTICAL);
        
        yMultiplierText = new TextView(ctx);
        yMultiplierText.setText("Y倍:1.0");
        yMultiplierText.setTextSize(10);
        yMultiplierText.setTextColor(Color.WHITE);
        yMultiplierText.setPadding(0, 0, dpToPx(4), 0);
        yMultiplierText.setLayoutParams(new LinearLayout.LayoutParams(dpToPx(30), LinearLayout.LayoutParams.WRAP_CONTENT));
        
        yMultiplierSeekBar = new android.widget.SeekBar(ctx);
        yMultiplierSeekBar.setMax(20); // 0-20
        yMultiplierSeekBar.setProgress(1); // 默认1倍
        yMultiplierSeekBar.setLayoutParams(seekBarParams);
        
        yMultiplierSeekBar.setOnSeekBarChangeListener(new android.widget.SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(android.widget.SeekBar seekBar, int progress, boolean fromUser) {
                float multiplier = progress;
                yMultiplierText.setText("Y倍:" + multiplier);
                if (gyroscope != null) {
                    gyroscope.setYMultiplier(multiplier);
                }
            }
            
            @Override
            public void onStartTrackingTouch(android.widget.SeekBar seekBar) {}
            
            @Override
            public void onStopTrackingTouch(android.widget.SeekBar seekBar) {}
        });
        
        yMultiplierLayout.addView(yMultiplierText);
        yMultiplierLayout.addView(yMultiplierSeekBar);
        
        multiplierLayout.addView(xMultiplierLayout, new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT));
        multiplierLayout.addView(yMultiplierLayout, new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT));
        
        container.addView(multiplierLayout, new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT));
        

        

        
        floatView = container;
    }
    

    
    // 添加悬浮窗到窗口管理器
    private static void addToWindow() {
        if (windowManager == null) {
            windowManager = (WindowManager) ctx.getSystemService(Context.WINDOW_SERVICE);
        }
        
        // 设置布局参数
        layoutParams = new WindowManager.LayoutParams(
                dpToPx(150), // 固定宽度150dp
                WindowManager.LayoutParams.WRAP_CONTENT,
                WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY, // API 26+
                WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,
                PixelFormat.TRANSLUCENT);
        
        layoutParams.gravity = Gravity.TOP | Gravity.START;
        layoutParams.x = dpToPx(20);
        layoutParams.y = dpToPx(100);
        
        // 设置触摸监听器（拖拽移动功能）
        floatView.setOnTouchListener(new FloatWindowTouchListener(layoutParams, windowManager));
        
        // 添加视图到窗口
        windowManager.addView(floatView, layoutParams);
    }
    
    // 隐藏悬浮窗
    public static void hide() {
        if (!isShowing || floatView == null) return;
        
        new Handler(Looper.getMainLooper()).post(new Runnable() {
            @Override
            public void run() {
                if (windowManager != null && floatView != null) {
                    windowManager.removeView(floatView);
                    isShowing = false;
                    cleanup();
                }
            }
        });
    }
    

    

    
    // 清理资源
    private static void cleanup() {
        if (gyroscope != null) {
            gyroscope.stopGyroscope();
            gyroscope = null;
        }
        // 清理小球视图
        if (isCollapsed && collapsedView != null && windowManager != null) {
            windowManager.removeView(collapsedView);
        }
        gyroSwitch = null;
        gyroDataText = null;
        xMultiplierSeekBar = null;
        yMultiplierSeekBar = null;
        xMultiplierText = null;
        yMultiplierText = null;
        floatView = null;
        collapsedView = null;
        layoutParams = null;
        isCollapsed = false;
    }
    
    // dp转px
    private static int dpToPx(int dp) {
        if (ctx == null) return dp;
        float density = ctx.getResources().getDisplayMetrics().density;
        return Math.round(dp * density);
    }
    
    // 是否正在显示
    public static boolean isShowing() {
        return isShowing;
    }
    
    // 收缩为小球
    private static void collapseToBall() {
        if (!isShowing || isCollapsed) return;
        
        // 保存当前布局参数
        if (layoutParams != null) {
            // 创建小球视图
            createCollapsedView();
            
            // 移除原视图
            if (windowManager != null && floatView != null) {
                windowManager.removeView(floatView);
            }
            
            // 添加小球视图
            WindowManager.LayoutParams ballParams = new WindowManager.LayoutParams(
                    dpToPx(30),
                    dpToPx(30),
                    WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
                    WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,
                    PixelFormat.TRANSLUCENT);
            
            ballParams.gravity = Gravity.TOP | Gravity.START;
            ballParams.x = layoutParams.x;
            ballParams.y = layoutParams.y;
            
            // 设置小球触摸监听器
            collapsedView.setOnTouchListener(new FloatWindowTouchListener(ballParams, windowManager));
            
            windowManager.addView(collapsedView, ballParams);
            isCollapsed = true;
        }
    }
    
    // 创建收缩后的小球视图
    private static void createCollapsedView() {
        // 创建圆形小球
        View ball = new View(ctx);
        ball.setBackgroundColor(Color.parseColor("#CC1E88E5")); // 半透明蓝色
        ball.setLayoutParams(new LinearLayout.LayoutParams(dpToPx(30), dpToPx(30)));
        
        // 设置圆形背景
        ball.setBackgroundDrawable(createCircleDrawable(Color.parseColor("#CC1E88E5")));
        
        // 设置点击展开监听器
        ball.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                expandFromBall();
            }
        });
        
        collapsedView = ball;
    }
    
    // 从小球展开
    private static void expandFromBall() {
        if (!isShowing || !isCollapsed) return;
        
        // 移除小球视图
        if (windowManager != null && collapsedView != null) {
            windowManager.removeView(collapsedView);
        }
        
        // 重新添加原视图
        if (layoutParams != null) {
            windowManager.addView(floatView, layoutParams);
            isCollapsed = false;
        }
    }
    
    // 创建圆形Drawable
    private static android.graphics.drawable.Drawable createCircleDrawable(int color) {
        android.graphics.drawable.GradientDrawable drawable = new android.graphics.drawable.GradientDrawable();
        drawable.setShape(android.graphics.drawable.GradientDrawable.OVAL);
        drawable.setColor(color);
        drawable.setSize(dpToPx(30), dpToPx(30));
        return drawable;
    }
    
    // 开启陀螺仪
    private static void startGyroscope() {
        if (gyroscope == null) {
            gyroscope = new Gyroscope(ctx);
            gyroscope.setGyroDataTextView(gyroDataText);
        }
        gyroscope.startGyroscope();
    }
    
    // 关闭陀螺仪
    private static void stopGyroscope() {
        if (gyroscope != null) {
            gyroscope.stopGyroscope();
        }
    }
    

}
