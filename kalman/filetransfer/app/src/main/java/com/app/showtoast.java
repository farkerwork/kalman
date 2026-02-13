//全局显示模块
package com.app;

import android.Manifest;
import android.app.Activity;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Build;
import android.provider.Settings;
import android.widget.Toast;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import java.util.ArrayList;
import java.util.List;

public class showtoast 
{
    public static Activity ckActivity = null;
   
    public static void init(Activity activity)
	{
	ckActivity = activity;
	}
	
	
	public static void show(String str)
	{
		Toast.makeText(ckActivity, str, Toast.LENGTH_SHORT).show();
	};
    
	
    
    
}
