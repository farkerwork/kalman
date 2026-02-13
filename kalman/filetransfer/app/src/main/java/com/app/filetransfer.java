//手机端与电脑端数据热点传输
package com.app;
import android.content.Context;
import android.os.AsyncTask;
import android.os.Handler;
import android.util.Log;
import android.widget.Toast;
import java.io.*;
import java.net.ServerSocket;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import android.app.Activity;
import java.util.concurrent.Delayed;

//热点传送
public class filetransfer {
    private static final String TAG = "FileTransfer";
    private static final String FILE_PATH = "/storage/emulated/0/Download/zb.txt";
    private static final int SERVER_PORT = 8888;
    private static ServerSocket serverSocket;
    private static boolean isRunning = false;
    private static Handler handler;
    public static Context context;
    
	
	
	
	
	
	
	
	
	
	
	
    public static void startTransfer(Context ctx) {
        context = ctx;
        handler = new Handler();
        isRunning = true;
		
		
		//Activity activity = (Activity)ctx;  // Fragment 获取宿主 Activity

		
        // 请求存储权限
        //getpermission.requestStoragePermissions(getpermission.ckActivity,1);
		
		
		
        // 显示启动提示
        //showToast("热点传输功能已启动");
		
        

       
        
        // 启动热点服务器
        new HotspotServerTask().execute();
    }
    
    public static void stopTransfer() {
        isRunning = false;
        try {
            if (serverSocket != null && !serverSocket.isClosed()) {
                serverSocket.close();
            }
        } catch (IOException e) {
            Log.e(TAG, "Error closing server socket: " + e.getMessage());
        }
    }
    
    
   
    
    private static void showToast(final String message) {
        if (context != null && handler != null) {
            handler.post(new Runnable() {
                @Override
                public void run() {
                    Toast.makeText(context, message, Toast.LENGTH_SHORT).show();
                }
            });
        }
    }
    
    private static class HotspotServerTask extends AsyncTask<Void, Void, Void> {
        @Override
        protected Void doInBackground(Void... params) {
            try {
                serverSocket = new ServerSocket(SERVER_PORT);
                Log.i(TAG, "Hotspot server started on port " + SERVER_PORT);
                showToast("✅ 热点服务器已启动，端口: " + SERVER_PORT);
                showToast("✅ 数据已传送至电脑端，可实时接收。");
                while (isRunning) {
                    try {
                        Socket clientSocket = serverSocket.accept();
                        Log.i(TAG, "Client connected: " + clientSocket.getInetAddress());
                        showToast("✅ 客户端已连接: " + clientSocket.getInetAddress().getHostAddress());
                        Log.d(TAG, "客户端端口: " + clientSocket.getPort());
                        
                        // 处理客户端连接
                        new ClientHandler(clientSocket).start();
                        Log.d(TAG, "客户端处理器已启动");
                    } catch (IOException e) {
                        if (isRunning) {
                            Log.e(TAG, "Error accepting client: " + e.getMessage());
                        }
                    }
                }
            } catch (IOException e) {
                Log.e(TAG, "Error starting server: " + e.getMessage());
            }
            return null;
        }
    }
    
    public static class ClientHandler extends Thread {
        private Socket clientSocket;
        public static PrintWriter out;
        private static List<ClientHandler> connectedClients = new ArrayList<>();
        
        public ClientHandler(Socket socket) {
            this.clientSocket = socket;
            synchronized (ClientHandler.class) {
                connectedClients.add(this);
            }
        }
        
        
        
        @Override
        public void run() {
            try {
                Log.d(TAG, "客户端处理器开始运行");
                BufferedReader in = new BufferedReader(
                    new InputStreamReader(clientSocket.getInputStream(), StandardCharsets.UTF_8));
                out = new PrintWriter(
                    new OutputStreamWriter(clientSocket.getOutputStream(), StandardCharsets.UTF_8), true);
                Log.d(TAG, "输入输出流初始化完成");
                
                // 立即发送欢迎消息
                out.println("WELCOME: Connected to hotspot server");
				
			
                
				while (true)
					{
						Timer.sleep(50);
						
						String x=Float.toString(FloatWindowManager.mousex);
						String y=Float.toString(FloatWindowManager.mousey);
						out.print(x+","+y+"\n");
						out.flush();

						
						


                    }
				
				
				
				
				
            } catch (IOException e) {
                Log.e(TAG, "Error handling client: " + e.getMessage());
            } finally {
                synchronized (ClientHandler.class) {
                    connectedClients.remove(this);
                }
            }
        }
    }
}
