//启动主模块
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



public class Startmain
{
	//Gyroscope.mapToMouseMovement获取陀螺仪数据
	
    public static void startup(Activity activity)
	{
		
        
	    //初始化显示模块
        showtoast.init(activity);
		
		showtoast.show("启动主模块");
		//获取权限
        startrepermission.startup(activity);
        
	    //显示悬浮窗
		FloatWindowManager.startup(activity);
	   
	    //显示小球
	    FloatingBallView.startup(activity);
		
		// 开启热点传输功能
        filetransfer.startTransfer(activity);
		
		
        
        kalman.startup();
		
		
        

   
}}
