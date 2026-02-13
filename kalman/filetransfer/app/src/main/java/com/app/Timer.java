//时钟模块
package com.app;
import com.app.*;

import android.app.*;
import android.os.*;
import android.view.*;
import android.content.*;
import android.provider.*;
import android.view.View.*;
import android.widget.*;
import android.graphics.drawable.*;
import android.graphics.*;
import java.io.*;

public class Timer 
{
	//时钟
    public static void tm1()
	{
		
		
		// 创建无限循环的CountDownTimer
		new CountDownTimer(Long.MAX_VALUE, 1) { // 间隔1秒
			int count = 0;

			@Override
			public void onTick(long millisUntilFinished)
			{

				//String ss=FileUtils.readfile();
				//FloatWindowManager.mousex
				//String x=Float.toString(FloatWindowManager.mousex);
				//getpermission.ts(x);
				
				FloatingBallView.updatePosition((int)kalman.mousex,(int)kalman.mousey);
			               


			}

			@Override
			public void onFinish() {
				// 永远不会被调用，因为是Long.MAX_VALUE
			}
		}.start();}
		
		
		
	static Object lock = new Object();
	
	//延时
	public static void sleep(int time)
	{
		synchronized (lock) {
			try {

				lock.wait(time); // 最多等待2秒
		

			} catch (InterruptedException e) {
				e.printStackTrace();
			}
		}

	};
	
	
   public static void thread1()
   {
       
	   
	   
	   new threadx().start();
	   
	   
   } ;
    
   //后台线程，不阻塞主线程
	public static class threadx extends Thread
	{

        @Override
        public void run() 
		{
			while(true)
			{ 
			    //不加延时会闪退
				Timer.sleep(80);
				
			}



		}



	}
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
   
   
}
