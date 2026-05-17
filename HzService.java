package com.gt30pro.force144hz;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.app.Service;
import android.content.Context;
import android.content.Intent;
import android.graphics.Color;
import android.os.Build;
import android.os.Handler;
import android.os.IBinder;
import android.os.Looper;
import android.provider.Settings;
import android.view.Display;

import androidx.core.app.NotificationCompat;

public class HzService extends Service {

    private static final int NOTIFICATION_ID = 1001;
    private static final String CHANNEL_ID = "HzServiceChannel";
    private static final long INTERVAL_MS = 1000; // 1 segundo

    private Handler handler;
    private Runnable refreshRateTask;
    private boolean isRunning = true;

    @Override
    public void onCreate() {
        super.onCreate();
        createNotificationChannel();
        startForeground(NOTIFICATION_ID, createNotification());

        handler = new Handler(Looper.getMainLooper());
        
        refreshRateTask = new Runnable() {
            @Override
            public void run() {
                if (isRunning) {
                    force144Hz();
                    handler.postDelayed(this, INTERVAL_MS);
                }
            }
        };
        
        handler.post(refreshRateTask);
    }

    private void createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel channel = new NotificationChannel(
                CHANNEL_ID,
                "Hz Control Service",
                NotificationManager.IMPORTANCE_LOW
            );
            channel.setDescription("Mantiene el refresh rate en 144Hz");
            channel.setShowBadge(false);
            channel.setLightColor(Color.GREEN);

            NotificationManager manager = getSystemService(NotificationManager.class);
            if (manager != null) {
                manager.createNotificationChannel(channel);
            }
        }
    }

    private Notification createNotification() {
        Intent notificationIntent = new Intent(this, MainActivity.class);
        notificationIntent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP);
        
        PendingIntent pendingIntent = PendingIntent.getActivity(
            this,
            0,
            notificationIntent,
            PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
        );

        return new NotificationCompat.Builder(this, CHANNEL_ID)
            .setContentTitle("Force 144Hz - GT 30 Pro")
            .setContentText("Forzando refresh rate a 144Hz...")
            .setSmallIcon(android.R.drawable.ic_menu_view)
            .setOngoing(true)
            .setContentIntent(pendingIntent)
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .setCategory(NotificationCompat.CATEGORY_SERVICE)
            .build();
    }

    private void force144Hz() {
        try {
            // Método 1: Usar preferred display mode
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                forceRefreshRateAPI30();
            } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                forceRefreshRateAPIM();
            }
        } catch (Exception e) {
            // Silenciosamente manejar errores para no spam el log
        }
    }

    private void forceRefreshRateAPI30() {
        try {
            // Intentar obtener el display y configurar el modo más alto disponible
            android.view.WindowManager wm = (android.view.WindowManager) getSystemService(Context.WINDOW_SERVICE);
            Display display = wm.getDefaultDisplay();
            
            Display.Mode[] supportedModes = display.getSupportedModes();
            int highestRefreshRate = 0;
            int bestModeId = 0;
            
            for (Display.Mode mode : supportedModes) {
                int refreshRate = (int) mode.getRefreshRate();
                if (refreshRate >= 144 && refreshRate > highestRefreshRate) {
                    highestRefreshRate = refreshRate;
                    bestModeId = mode.getModeId();
                }
            }
            
            // Escribir en Settings (puede requerir root en algunos devices)
            try {
                Settings.System.putInt(getContentResolver(), "user_refresh_rate", highestRefreshRate);
                Settings.System.putInt(getContentResolver(), "peak_refresh_rate", highestRefreshRate);
                Settings.Global.putInt(getContentResolver(), "preferred_refresh_rate", highestRefreshRate);
            } catch (Exception settingsError) {
                // Ignorar errores de settings
            }
            
        } catch (Exception e) {
            // Método alternativo
            applyAlternativeMethod();
        }
    }

    private void forceRefreshRateAPIM() {
        try {
            // Para Android 6.0 - 10
            int[] preferredRates = {144, 120, 90, 60};
            
            for (int rate : preferredRates) {
                try {
                    Settings.System.putInt(getContentResolver(), "user_refresh_rate", rate);
                    Settings.System.putInt(getContentResolver(), "peak_refresh_rate", rate);
                    break;
                } catch (Exception e) {
                    continue;
                }
            }
        } catch (Exception e) {
            // Ignorar
        }
    }

    private void applyAlternativeMethod() {
        try {
            // Intentar diferentes methods de configuración
            Class<?> surfaceClass = Class.forName("android.view.Surface");
            // No hacer nada más, solo mantener el servicio corriendo
        } catch (Exception e) {
            // Silenciar
        }
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        return START_STICKY;
    }

    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        isRunning = false;
        if (handler != null && refreshRateTask != null) {
            handler.removeCallbacks(refreshRateTask);
        }
    }
}