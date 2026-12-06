package br.edu.uemg.ideariomobile.utils;

import android.content.Context;
import android.hardware.Sensor;
import android.hardware.SensorEvent;
import android.hardware.SensorEventListener;
import android.hardware.SensorManager;
import android.os.SystemClock;

public class GyroscopeHelper implements SensorEventListener {

    public interface OnGestureListener {
        void onInstantIdeaGesture();
    }

    public static final int MODE_NONE = 0;
    public static final int MODE_GYROSCOPE = 1;
    public static final int MODE_ACCELEROMETER = 2;

    public static final float GYRO_THRESHOLD = 5.5f;
    public static final float ACCEL_DELTA_THRESHOLD = 11.0f;
    public static final long COOLDOWN_MS = 3000L;

    private final SensorManager sensorManager;
    private final Sensor activeSensor;
    private final int activeMode;
    private final OnGestureListener listener;

    private long lastTriggerMs = 0L;
    private boolean running = false;

    public GyroscopeHelper(Context context, OnGestureListener listener) {
        this.listener = listener;
        this.sensorManager = (SensorManager) context.getSystemService(Context.SENSOR_SERVICE);

        Sensor gyro = sensorManager != null
                ? sensorManager.getDefaultSensor(Sensor.TYPE_GYROSCOPE) : null;
        Sensor accel = sensorManager != null
                ? sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER) : null;

        this.activeMode = selectSensorMode(gyro != null, accel != null);
        if (this.activeMode == MODE_GYROSCOPE) {
            this.activeSensor = gyro;
        } else if (this.activeMode == MODE_ACCELEROMETER) {
            this.activeSensor = accel;
        } else {
            this.activeSensor = null;
        }
    }

    /**
     * Regra pura e testável (RNF05 / CT-E8.03):
     * prefere giroscópio; faz fallback automático para acelerômetro se indisponível.
     */
    public static int selectSensorMode(boolean hasGyroscope, boolean hasAccelerometer) {
        if (hasGyroscope) {
            return MODE_GYROSCOPE;
        }
        if (hasAccelerometer) {
            return MODE_ACCELEROMETER;
        }
        return MODE_NONE;
    }

    public static boolean isGestureExceeded(int mode, float x, float y, float z) {
        double magnitude = Math.sqrt((x * x) + (y * y) + (z * z));
        if (mode == MODE_GYROSCOPE) {
            return magnitude >= GYRO_THRESHOLD;
        }
        if (mode == MODE_ACCELEROMETER) {
            return Math.abs(magnitude - SensorManager.GRAVITY_EARTH) >= ACCEL_DELTA_THRESHOLD;
        }
        return false;
    }

    public static boolean isCooldownElapsed(long nowMs, long lastTriggerMs) {
        return lastTriggerMs <= 0L || (nowMs - lastTriggerMs) >= COOLDOWN_MS;
    }

    public int getActiveMode() {
        return activeMode;
    }

    public boolean isAvailable() {
        return activeSensor != null && sensorManager != null;
    }

    public void start() {
        if (!running && isAvailable()) {
            sensorManager.registerListener(this, activeSensor, SensorManager.SENSOR_DELAY_UI);
            running = true;
        }
    }

    public void stop() {
        if (running && sensorManager != null) {
            sensorManager.unregisterListener(this);
            running = false;
        }
    }

    @Override
    public void onSensorChanged(SensorEvent event) {
        if (!running || event == null || event.values == null || event.values.length < 3) {
            return;
        }
        if (isGestureExceeded(activeMode, event.values[0], event.values[1], event.values[2])) {
            long now = SystemClock.elapsedRealtime();
            if (isCooldownElapsed(now, lastTriggerMs)) {
                lastTriggerMs = now;
                if (listener != null) {
                    listener.onInstantIdeaGesture();
                }
            }
        }
    }

    @Override
    public void onAccuracyChanged(Sensor sensor, int accuracy) {
    }
}