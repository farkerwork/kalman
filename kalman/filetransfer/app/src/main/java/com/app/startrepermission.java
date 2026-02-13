//启动权限模块
package com.app;
import android.app.Activity;

public class startrepermission
{
    public static void startup(Activity activity)
	{
		// 请求存储权限
        getpermission.requestStoragePermissions(activity,1);

        // 请求媒体权限 (Android 13+)
        getpermission.requestMediaPermissions(activity,2);

		//悬浮窗权限
        getpermission.requestOverlayPermission(activity,3);
		
		// 显示权限状态
		//getpermission.showPermissionStatus(this);
	}
    
    
}
