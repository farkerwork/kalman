package com.app;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.util.AttributeSet;
import android.view.View;


import android.os.*;
import android.view.*;
import android.content.*;
import android.provider.*;
import android.view.View.*;
import android.widget.*;
import android.graphics.drawable.*;
import android.graphics.*;
import java.io.*;


public class kalman 
{
    public static float mousex;
	public static float mousey;
	private static int x1;
	private static int y1;
	
	public static void startup()
	{
		
	
		new updataball().start();
		
	};
	
	
	
	
	public static class updataball extends Thread
	{

        @Override
        public void run() 
		{
			while(true)
			{
				Timer.sleep(80);
				FloatingBallView.updatePosition((int)mousex,(int)mousey);
			}
		}  
		
	};
	
	
	
	
	
	
	
}
