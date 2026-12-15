package org.firstinspires.ftc.teamcode.subsystems;

import com.qualcomm.hardware.lynx.LynxModule;
import com.qualcomm.robotcore.hardware.HardwareMap;

import org.firstinspires.ftc.robotcore.external.Telemetry;
import org.firstinspires.ftc.teamcode.utils.TelemetryUtils;

import java.util.List;

/**
 * Top-level container for the robot's subsystems and shared hardware setup.
 *
 * OpModes should interact with this class instead of initializing subsystems individually.
 * This keeps hardware initialization and setup in one place and makes it easier to add future subsystems.
 */
public class Robot {
    // A public field allows MainTeleop and other OpModes to call the drive subsystem.
    // initializing drive subsytem by creating a new object and naming it drive
    public DriveSubsystem drive = new DriveSubsystem();

    // One or more LynxModule objects represent the Control Hub and any Expansion Hub.
    private List<LynxModule> allHubs;

    /**
     * Initializes shared telemetry and every subsystem on the robot.
     *
     * @param hwMap FTC's hardware map for the active OpMode
     * @param telemetry the Driver Station telemetry object
     */
    public void init(HardwareMap hwMap, Telemetry telemetry) {
        // TelemetryUtils is static, so it only needs to be configured once for the OpMode.
        TelemetryUtils.init(telemetry);

        // Pass the hardware map to each subsystem as those subsystems are added.
        drive.initialize(hwMap);

        /*
         * MANUAL bulk caching reduces repeated Control/Expansion Hub communication. When enabled,
         * clearBulkCache() must be called once at the start of each loop to obtain fresh data.
         * See gm0.org for a more detailed explanation of manual bulk reads. but normally you
         * shouldn't need to mess with this at all
         */
        allHubs = hwMap.getAll(LynxModule.class);
        for (LynxModule hub : allHubs) {
            hub.setBulkCachingMode(LynxModule.BulkCachingMode.MANUAL);
        }
    }

    /**
     * Refreshes cached values from every REV/Control Hub.
     *
     * Call this once at the beginning of each OpMode loop. Subsystems should read their sensors
     * after this method runs so that they receive new values for the current cycle.
     */
    public void clearCache() {
        for (LynxModule hub : allHubs) {
            hub.clearBulkCache();
        }
    }
}
