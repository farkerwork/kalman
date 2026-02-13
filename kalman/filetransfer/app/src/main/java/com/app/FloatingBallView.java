//创建悬浮球供卡尔曼调试
package com.app;
import android.content.Context;
import android.graphics.Color;
import android.graphics.PixelFormat;
import android.graphics.drawable.GradientDrawable;
import android.os.Handler;
import android.os.Looper;
import android.view.Gravity;
import android.view.View;
import android.view.WindowManager;
import android.app.Activity;

public class FloatingBallView 
{

    private static Context ctx; // 应用上下文
    private static WindowManager windowManager;
    private static View floatView; // 悬浮窗根视图
    private static WindowManager.LayoutParams layoutParams;
    private static boolean isShowing = false;
	
	public static void startup(Activity activit)
	{
		
		// 初始化
		FloatingBallView.init(activit);

		//Timer.sleep(100);
		//假设获取到新的坐标
		// 先显示在屏幕中间
        int screenWidth = ctx.getResources().getDisplayMetrics().widthPixels;
        int screenHeight = ctx.getResources().getDisplayMetrics().heightPixels;
        int centerX = screenWidth / 2 - FloatingBallView.dpToPx(15);
        int centerY = screenHeight / 2 - FloatingBallView.dpToPx(15);

		
		
	    // 显示红色圆形小球
		FloatingBallView.show(centerX,centerY);
		
		
		int x1=FloatingBallView.dpToPx(100);
		int y1=FloatingBallView.dpToPx(300);
        //FloatingBallView.updatePosition(x1,y1);


        // 隐藏小球
		//FloatingBallView.hide();
		
		
	}

    // 初始化
    public static void init(Context context) {
        ctx = context.getApplicationContext();
    }

    // 显示悬浮窗
    public static void show() {
        show(dpToPx(20), dpToPx(100)); // 默认位置
    }

    // 显示悬浮窗并指定位置
    public static void show(int x, int y) 
	{
		final int finalX = x;
		final int finalY = y;
        if (isShowing || ctx == null) return;

        new Handler(Looper.getMainLooper()).post(new Runnable() {
				@Override
				public void run() {
					createFloatView();
					addToWindow(finalX, finalY);
					isShowing = true;
				}
			});
    }

    // 隐藏悬浮窗
    public static void hide() {
        if (!isShowing || windowManager == null || floatView == null) return;

        new Handler(Looper.getMainLooper()).post(new Runnable() {
				@Override
				public void run() {
					try {
						windowManager.removeView(floatView);
					} catch (Exception e) {
						e.printStackTrace();
					}
					cleanup();
					isShowing = false;
				}
			});
    }
	

    // 实时更新小球位置
    public static void updatePosition(int x, int y)
	{
		final int finalX = x;
		final int finalY = y; 

        new Handler(Looper.getMainLooper()).post(new Runnable() {
				@Override
				public void run() 
				{
				
					layoutParams.x = finalX;
					layoutParams.y = finalY;
					try {
						windowManager.updateViewLayout(floatView, layoutParams);
					} catch (Exception e) {
						e.printStackTrace();
					}
				}
			});
    }

    // 获取当前小球位置
    public static int[] getPosition() {
        if (layoutParams == null) {
            return new int[]{0, 0};
        }
        return new int[]{layoutParams.x, layoutParams.y};
    }

    // 创建悬浮窗视图 - 红色圆形小球
    private static void createFloatView() {
        // 创建一个简单的View作为红色小球
        floatView = new View(ctx);

        // 设置小球大小为30dp
        int sizeInPx = dpToPx(30);

        // 创建圆形红色背景
        GradientDrawable circleDrawable = new GradientDrawable();
        circleDrawable.setShape(GradientDrawable.OVAL);
        circleDrawable.setColor(Color.RED);
        circleDrawable.setSize(sizeInPx, sizeInPx);

        // 设置背景
        floatView.setBackground(circleDrawable);

        // 设置视图大小
        floatView.setMinimumWidth(sizeInPx);
        floatView.setMinimumHeight(sizeInPx);
    }

    // 添加悬浮窗到窗口管理器
    private static void addToWindow(int x, int y) {
        if (windowManager == null) {
            windowManager = (WindowManager) ctx.getSystemService(Context.WINDOW_SERVICE);
        }

        // 设置布局参数
        layoutParams = new WindowManager.LayoutParams(
            dpToPx(30),  // 宽度：30dp
            dpToPx(30),  // 高度：30dp
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY, // API 26+
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,
            PixelFormat.TRANSLUCENT);

        layoutParams.gravity = Gravity.TOP | Gravity.START;
        layoutParams.x = x;
        layoutParams.y = y;

        // 设置触摸监听器（拖拽移动功能）
        floatView.setOnTouchListener(new FloatWindowTouchListener(layoutParams, windowManager));

        // 添加视图到窗口
        windowManager.addView(floatView, layoutParams);
    }

    // 清理资源
    private static void cleanup() {
        layoutParams = null;
        floatView = null;
    }

    // dp转px
    public static int dpToPx(int dp) {
        if (ctx == null) return dp;
        float density = ctx.getResources().getDisplayMetrics().density;
        return Math.round(dp * density);
    }

    // 判断是否正在显示
    public static boolean isShowing() {
        return isShowing;
    }
}
