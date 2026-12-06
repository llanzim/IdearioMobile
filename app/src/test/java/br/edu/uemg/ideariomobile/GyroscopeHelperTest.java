package br.edu.uemg.ideariomobile;

import org.junit.Test;

import br.edu.uemg.ideariomobile.utils.GyroscopeHelper;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class GyroscopeHelperTest {

    @Test
    public void prefereGiroscopioQuandoDisponivel() {
        int mode = GyroscopeHelper.selectSensorMode(true, true);
        assertEquals(GyroscopeHelper.MODE_GYROSCOPE, mode);
    }

    @Test
    public void fazFallbackAutomaticoParaAcelerometroQuandoSemGiroscopio() {
        int mode = GyroscopeHelper.selectSensorMode(false, true);
        assertEquals(GyroscopeHelper.MODE_ACCELEROMETER, mode);
    }

    @Test
    public void retornaNoneQuandoNenhumSensorDisponivel() {
        int mode = GyroscopeHelper.selectSensorMode(false, false);
        assertEquals(GyroscopeHelper.MODE_NONE, mode);
    }

    @Test
    public void respeitaCooldownDeTresSegundos() {
        assertTrue(GyroscopeHelper.isCooldownElapsed(5000L, 0L));
        assertFalse(GyroscopeHelper.isCooldownElapsed(6500L, 5000L));
        assertTrue(GyroscopeHelper.isCooldownElapsed(8000L, 5000L));
    }

    @Test
    public void detectaMovimentoForteNoGiroscopio() {
        assertFalse(GyroscopeHelper.isGestureExceeded(GyroscopeHelper.MODE_GYROSCOPE, 0.5f, 0.2f, 0.1f));
        assertTrue(GyroscopeHelper.isGestureExceeded(GyroscopeHelper.MODE_GYROSCOPE, 6.0f, 1.0f, 0.5f));
    }
}