//陀螺仪模块
package com.app;

import android.content.Context;
import android.hardware.Sensor;
import android.hardware.SensorEvent;
import android.hardware.SensorEventListener;
import android.hardware.SensorManager;
import android.os.Handler;
import android.os.Looper;
import android.view.MotionEvent;
import android.widget.TextView;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.Arrays;

public class Gyroscope implements SensorEventListener {
    
    private static final float NS2S = 1.0f / 1000000000.0f; // 纳秒到秒的转换
    private static final float EPSILON = 0.1f; // 融合阈值
    
    private Context context;
    private SensorManager sensorManager;
    private Sensor accelerometer;
    private Sensor gyroscope;
    private Sensor magnetometer;
    
    private float[] gravity = new float[3];
    private float[] geomagnetic = new float[3];
    private float[] gyroValues = new float[3];
    private float[] rotationMatrix = new float[9];
    private float[] orientation = new float[3];
    
    private long timestamp;
    private boolean isGyroEnabled = false;
    private TextView gyroDataText;
    
    // 姿态角
    private float pitch = 0; // 俯仰角
    private float roll = 0;  // 横滚角
    private float yaw = 0;   // 偏航角
    
    // 鼠标移动相关
    private float mouseX = 0;
    private float mouseY = 0;
    private static final float SENSITIVITY = 10.0f; // 鼠标移动灵敏度
    
    // 倍数控制
    private float xMultiplier = 1.0f; // X轴倍数
    private float yMultiplier = 1.0f; // Y轴倍数
    
    // 文件写入相关
    private static final String FILE_PATH = "/storage/emulated/0/Download/zb.txt";
    
    public Gyroscope(Context context) {
        this.context = context;
        sensorManager = (SensorManager) context.getSystemService(Context.SENSOR_SERVICE);
        accelerometer = sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER);
        gyroscope = sensorManager.getDefaultSensor(Sensor.TYPE_GYROSCOPE);
        magnetometer = sensorManager.getDefaultSensor(Sensor.TYPE_MAGNETIC_FIELD);
    }
    
    public void setGyroDataTextView(TextView textView) {
        this.gyroDataText = textView;
    }
    
    public void startGyroscope() {
        if (sensorManager != null) {
            sensorManager.registerListener(this, accelerometer, SensorManager.SENSOR_DELAY_GAME);
            sensorManager.registerListener(this, gyroscope, SensorManager.SENSOR_DELAY_GAME);
            sensorManager.registerListener(this, magnetometer, SensorManager.SENSOR_DELAY_GAME);
            isGyroEnabled = true;
            updateGyroDataDisplay("陀螺仪已开启");
        }
    }
    
    public void stopGyroscope() {
        if (sensorManager != null) {
            sensorManager.unregisterListener(this);
            isGyroEnabled = false;
            updateGyroDataDisplay("陀螺仪已关闭");
            // 重置姿态角
            pitch = 0;
            roll = 0;
            yaw = 0;
        }
    }
    
    public boolean isGyroEnabled() {
        return isGyroEnabled;
    }
    
    @Override
    public void onSensorChanged(SensorEvent event) {
        switch (event.sensor.getType()) {
            case Sensor.TYPE_ACCELEROMETER:
                gravity = event.values.clone();
                break;
            case Sensor.TYPE_GYROSCOPE:
                gyroValues = event.values.clone();
                break;
            case Sensor.TYPE_MAGNETIC_FIELD:
                geomagnetic = event.values.clone();
                break;
        }
        
        // 融合传感器数据计算姿态角
        if (gravity != null && geomagnetic != null) {
            if (SensorManager.getRotationMatrix(rotationMatrix, null, gravity, geomagnetic)) {
                SensorManager.getOrientation(rotationMatrix, orientation);
                
                // 获取姿态角（弧度）
                yaw = orientation[0];   // 方位角，绕Z轴
                pitch = orientation[1]; // 俯仰角，绕X轴  
                roll = orientation[2];  // 横滚角，绕Y轴
                
                // 转换为角度
                float pitchDeg = (float) Math.toDegrees(pitch);
                float rollDeg = (float) Math.toDegrees(roll);
                float yawDeg = (float) Math.toDegrees(yaw);
                
                // 映射为鼠标移动
                mapToMouseMovement(pitchDeg, rollDeg, yawDeg);
            }
        }
    }
    
    private void mapToMouseMovement(float pitch, float roll, float yaw) {
        // 计算原始数据（用于显示）
        float rawMouseY = -pitch * SENSITIVITY;
        float rawMouseX = (roll + yaw * 0.5f) * SENSITIVITY;
        
        // 计算应用倍数后的数据（用于写入文件）
        mouseY = rawMouseY * yMultiplier;
        mouseX = rawMouseX * xMultiplier;
		
		FloatWindowManager.mousex=mouseX;
		FloatWindowManager.mousey=mouseY;
		kalman.mousex=mouseX;
        kalman.mousey=mouseY;
        // 移除数值范围限制，允许更大的数值
        // mouseX = Math.max(-1000, Math.min(1000, mouseX));
        // mouseY = Math.max(-1000, Math.min(1000, mouseY));
        
        // 写入文件
        writeDataToFile();
        
        // 更新显示使用原始数据
        updateGyroDataDisplay(String.format(
            "Pitch: %.1f°\nRoll: %.1f°\nYaw: %.1f°\nMouse: X=%.1f, Y=%.1f\nMultiplier: X=%.1f, Y=%.1f", 
            pitch, roll, yaw, rawMouseX, rawMouseY, xMultiplier, yMultiplier
        ));
        
        // 这里可以添加实际的鼠标移动逻辑
        // 由于Android权限限制，实际鼠标移动需要系统级权限
        // 这里只计算位置，实际实现需要根据具体需求调整
    }
    
    // 写入数据到文件
    private void writeDataToFile() {
        try {
            File file = new File(FILE_PATH);
            FileOutputStream fos = new FileOutputStream(file);
            int state = isGyroEnabled ? 1 : 0;
            String data = String.format("%.1f,%.1f,%d\n", mouseX, mouseY, state);
            fos.write(data.getBytes());
            fos.close();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
    
    private void updateGyroDataDisplay(final String text) {
        if (gyroDataText != null) {
            new Handler(Looper.getMainLooper()).post(new Runnable() {
                @Override
                public void run() {
                    gyroDataText.setText(text);
                }
            });
        }
    }
    
    @Override
    public void onAccuracyChanged(Sensor sensor, int accuracy) {
        // 传感器精度变化处理
    }
    
    // 获取当前姿态角
    public float getPitch() { return pitch; }
    public float getRoll() { return roll; }
    public float getYaw() { return yaw; }
    
    // 获取当前鼠标位置
    public float getMouseX() { return mouseX; }
    public float getMouseY() { return mouseY; }
    
    // 获取陀螺仪数据字符串用于显示
    public String getGyroDataString() {
        return String.format("Pitch: %.1f°\nRoll: %.1f°\nYaw: %.1f°\nMouse: X=%.1f, Y=%.1f\nMultiplier: X=%.1f, Y=%.1f", 
                           Math.toDegrees(pitch), Math.toDegrees(roll), Math.toDegrees(yaw),
                           mouseX, mouseY, xMultiplier, yMultiplier);
    }
    
    // 设置X轴倍数
    public void setXMultiplier(float multiplier) {
        this.xMultiplier = multiplier;
    }
    
    // 设置Y轴倍数
    public void setYMultiplier(float multiplier) {
        this.yMultiplier = multiplier;
    }
    
    // 获取当前倍数
    public float getXMultiplier() { return xMultiplier; }
    public float getYMultiplier() { return yMultiplier; }
}
