//文件处理模块
package com.app;
import com.app.*;
import android.widget.Toast;
import android.content.Context;
import java.io.File;
import java.io.*;

public class FileUtils {
    public static void deleteFile(String filePath,int flag)
	{
        File file = new File(filePath);


        if (file.delete()) {
            System.out.println("文件删除成功: " + filePath);
			//Toast.makeText(Content, "登录按钮被点击", Toast.LENGTH_SHORT).show();
			if(flag==1)
				{
					getpermission.ts("文件删除成功: " + filePath);
				}
			
        } else {
            System.out.println("删除失败，文件可能不存在或没有权限");
			if(flag==1)
			{
				getpermission.ts("删除失败，文件可能不存在或没有权限");
			}
			
        }
    };
	
	
	//-----------
	
		public static String readfile()
		{
			
		       String filepath="/storage/emulated/0/Download/zb.txt";
		       StringBuilder fileContent = new StringBuilder();
		
		
			
			
			
			try{
				BufferedReader in = new BufferedReader(new FileReader(filepath));
				String str;
				while ((str = in.readLine()) !=null)
					{
					  //System.out.println(str);
					  
						fileContent.append(str).append("\n");
					
					  }
			}catch(Exception e) 
			{
				//System.out.println(e);
				e.printStackTrace();
				//Toast.makeText(context, "读取文件失败：" + e.getMessage(), Toast.LENGTH_LONG).show();
				getpermission.ts( "读取文件失败：" + e.getMessage());
				
				return null;
			}
			// 显示文件内容到 Toast
			if (fileContent.length() > 0) {
				//Toast.makeText(context, fileContent.toString(), Toast.LENGTH_LONG).show();
				//getpermission.ts(fileContent.toString());
				return fileContent.toString();
			} else {
				//Toast.makeText(context, "文件为空", Toast.LENGTH_SHORT).show();
				//getpermission.ts("文件为空");
				return "";
			}
			
	
	
	};
	
	

   
}
