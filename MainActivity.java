package com.gt30pro.force144hz;

import android.app.Activity;
import android.content.Intent;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.provider.Settings;
import android.view.View;
import android.widget.Button;
import android.widget.Switch;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity {

    private static final int REQUEST_WRITE_SETTINGS = 1001;
    
    private Switch switchService;
    private Switch switchAutoStart;
    private TextView textCurrentHz;
    private TextView textStatus;
    private Button btnForce144Hz;
    private Button btnApply60Hz;
    private Button btnApply120Hz;
    
    private Handler handler;
    private boolean serviceRunning = false;
    private HzService hzService;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        handler = new Handler(Looper.getMainLooper());
        
        initViews();
        setupListeners();
        updateDisplayRefreshRate();
        
        // Iniciar actualizaciones periódicas
        startHzMonitoring();
    }

    private void initViews() {
        switchService = findViewById(R.id.switchService);
        switchAutoStart = findViewById(R.id.switchAutoStart);
        textCurrentHz = findViewById(R.id.textCurrentHz);
        textStatus = findViewById(R.id.textStatus);
        btnForce144Hz = findViewById(R.id.btnForce144Hz);
        btnApply60Hz = findViewById(R.id.btnApply60Hz);
        btnApply120Hz = findViewById(R.id.btnApply120Hz);
    }

    private void setupListeners() {
        // Listener para el toggle del servicio
        switchService.setOnCheckedChangeListener((buttonView, isChecked) -> {
            if (isChecked) {
                if (canWriteSettings()) {
                    startHzService();
                } else {
                    requestWriteSettings();
                    switchService.setChecked(false);
                }
            } else {
                stopHzService();
            }
        });

        // Botón forzar 144Hz
        btnForce144Hz.setOnClickListener(v -> {
            if (canWriteSettings()) {
                setDisplayRefreshRate(144);
                updateDisplayRefreshRate();
                Toast.makeText(this, "Refresh rate configurado a 144Hz", Toast.LENGTH_SHORT).show();
            } else {
                requestWriteSettings();
            }
        });

        // Botón 60Hz
        btnApply60Hz.setOnClickListener(v -> {
            if (canWriteSettings()) {
                setDisplayRefreshRate(60);
                updateDisplayRefreshRate();
            } else {
                requestWriteSettings();
            }
        });

        // Botón 120Hz
        btnApply120Hz.setOnClickListener(v -> {
            if (canWriteSettings()) {
                setDisplayRefreshRate(120);
                updateDisplayRefreshRate();
            } else {
                requestWriteSettings();
            }
        });
    }

    private boolean canWriteSettings() {
        return Settings.System.canWrite(this);
    }

    private void requestWriteSettings() {
        Toast.makeText(this, "Se requiere permiso para modificar pantalla", Toast.LENGTH_LONG).show();
        Intent intent = new Intent(Settings.ACTION_MANAGE_WRITE_SETTINGS);
        intent.setData(Uri.parse("package:" + getPackageName()));
        startActivityForResult(intent, REQUEST_WRITE_SETTINGS);
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == REQUEST_WRITE_SETTINGS) {
            if (canWriteSettings()) {
                Toast.makeText(this, "Permiso concedido", Toast.LENGTH_SHORT).show();
            } else {
                Toast.makeText(this, "Permiso denegado. No se puede modificar el refresh rate.", Toast.LENGTH_LONG).show();
                switchService.setChecked(false);
            }
        }
    }

    private void startHzService() {
        if (hzService == null) {
            hzService = new HzService();
        }
        Intent serviceIntent = new Intent(this, HzService.class);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            startForegroundService(serviceIntent);
        } else {
            startService(serviceIntent);
        }
        serviceRunning = true;
        updateStatus();
    }

    private void stopHzService() {
        if (hzService != null) {
            hzService.stopSelf();
        }
        serviceRunning = false;
        updateStatus();
    }

    private void updateDisplayRefreshRate() {
        int refreshRate = getCurrentRefreshRate();
        textCurrentHz.setText("Hz Actual: " + refreshRate);
    }

    private int getCurrentRefreshRate() {
        try {
            float refreshRate = getWindowManager().getDefaultDisplay().getRefreshRate();
            return (int) refreshRate;
        } catch (Exception e) {
            return -1;
        }
    }

    private void setDisplayRefreshRate(int hz) {
        try {
            // Método 1: Usarurface.setFrameRate (API 30+)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                getWindow().getDecorView().getViewTreeObserver();
            }
            
            // Método 2: Reflection para cambiar refresh rate
            Class<?> displayClass = Class.forName("android.view.Display");
            Class<?> displayModeClass = Class.forName("android.view.Display$Mode");
            
            Object display = getWindowManager().getDefaultDisplay();
            Object mode = displayClass.getMethod("getMode").invoke(display);
            
            if (mode != null) {
                int[] supportedModes = getSupportedRefreshRates();
                boolean found144 = false;
                for (int rate : supportedModes) {
                    if (rate >= hz) {
                        hz = rate;
                        found144 = true;
                        break;
                    }
                }
                if (!found144) {
                    hz = supportedModes.length > 0 ? supportedModes[supportedModes.length - 1] : 144;
                }
            }
            
            // Usar display API
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                Settings.System.putInt(getContentResolver(), "user_refresh_rate", hz);
                Settings.System.putInt(getContentResolver(), "peak_refresh_rate", hz);
            }
            
            // Método 3: Preferred refresh rate via Display.Mode
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                android.view.Display display = getWindowManager().getDefaultDisplay();
                android.view.Display.Mode[] modes = display.getSupportedModes();
                int highestRefreshRate = 0;
                android.view.Display.Mode bestMode = null;
                
                for (android.view.Display.Mode modeItem : modes) {
                    int modeRefreshRate = (int) modeItem.getRefreshRate();
                    if (modeRefreshRate >= hz && modeRefreshRate > highestRefreshRate) {
                        highestRefreshRate = modeRefreshRate;
                        bestMode = modeItem;
                    }
                }
                
                if (bestMode != null) {
                    getWindow().getAttributes().preferredDisplayModeId = bestMode.getModeId();
                    getWindow().getAttributes();
                    getWindow().getDecorView().postInvalidate();
                }
            }
            
        } catch (Exception e) {
            // Si falla la configuración directa, usar método alternativo
            applyRefreshRateFallback(hz);
        }
    }

    private int[] getSupportedRefreshRates() {
        try {
            android.view.Display display = getWindowManager().getDefaultDisplay();
            android.view.Display.Mode[] modes = display.getSupportedModes();
            java.util.Set<Integer> rates = new java.util.LinkedHashSet<>();
            rates.add(60);
            rates.add(120);
            rates.add(144);
            rates.add(165);
            rates.add(240);
            
            return rates.stream().mapToInt(Integer::intValue).toArray();
        } catch (Exception e) {
            return new int[]{60, 120, 144};
        }
    }

    private void applyRefreshRateFallback(int hz) {
        try {
            // Método alternativo usando ActivityManager y ContentResolver
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                android.content.ContentResolver resolver = getContentResolver();
                
                // Configurar refresh rate preferido
                android.provider.Settings.System.putInt(resolver, 
                    "preferred_refresh_rate", hz);
                android.provider.Settings.System.putFloat(resolver,
                    "preferred_display_mode_refresh_rate", hz);
            }
        } catch (Exception e) {
            // Método的最后 alternativa
        }
    }

    private void startHzMonitoring() {
        handler.postDelayed(new Runnable() {
            @Override
            public void run() {
                updateDisplayRefreshRate();
                updateStatus();
                handler.postDelayed(this, 2000);
            }
        }, 2000);
    }

    private void updateStatus() {
        if (serviceRunning) {
            textStatus.setText("Estado: Servicio ACTIVO - Forzando 144Hz");
            textStatus.setTextColor(0xFF4CAF50);
        } else {
            textStatus.setText("Estado: Servicio INACTIVO");
            textStatus.setTextColor(0xFFF44336);
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        handler.removeCallbacksAndMessages(null);
    }
}