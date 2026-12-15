package org.firstinspires.ftc.teamcode.utils;


import com.bylazar.telemetry.PanelsTelemetry;
import com.bylazar.configurables.annotations.Configurable;

import org.firstinspires.ftc.robotcore.external.Telemetry;
import com.bylazar.telemetry.TelemetryManager;

@Configurable
public class TelemetryUtils {
    // Set this to true to display extra values that are useful while debugging.
    public static boolean debugMode = false;

    // References to the two supported telemetry destinations.
    public static Telemetry dsTelemetry = null;
    public static TelemetryManager dashboardTelemetry = null;

    /**
     * Configures telemetry for the Driver Station and FTC Panels.
     *
     * @param opModeTelemetry the standard FTC telemetry object supplied by the OpMode
     */
    public static void init(Telemetry opModeTelemetry) {
        dsTelemetry = opModeTelemetry;
        dashboardTelemetry = PanelsTelemetry.INSTANCE.getTelemetry();
        // Limit Driver Station updates to at most once every 50 milliseconds.
        dsTelemetry.setMsTransmissionInterval(50);
    }

    /**
     * Queues a label and value for both telemetry destinations.
     *
     * A telemetry value is not sent to the screen until update() is called.
     */
    public static void addData(String key, Object value) {
        if (dsTelemetry != null) dsTelemetry.addData(key, value);
        if (dashboardTelemetry != null) dashboardTelemetry.addData(key, value);
    }

    /** Adds a debug-only line when debugMode is enabled. */
    public static void debug(String line) {
        String debugKey = "[DEBUG] " + line;
        if (debugMode) {
            if (dsTelemetry != null) dsTelemetry.addData(debugKey, "");
            if (dashboardTelemetry != null) dashboardTelemetry.debug(line);
        }
    }

    /** Adds a labeled debug-only value when debugMode is enabled. */
    public static void debug(String key, Object value) {
        String debugKey = "[DEBUG] " + key;
        if (debugMode) {
            if (dsTelemetry != null) dsTelemetry.addData(debugKey, value);
            if (dashboardTelemetry != null) dashboardTelemetry.debug(key, value);
        }
    }

    /**
     * Sends all queued telemetry values to the Driver Station and FTC Panels.
     *
     * Call this once at the end of loop() to avoid sending a partial or inconsistent snapshot.
     */
    public static void update() {
        if (dsTelemetry != null) dsTelemetry.update();
        if (dashboardTelemetry != null) dashboardTelemetry.update();
    }
}
