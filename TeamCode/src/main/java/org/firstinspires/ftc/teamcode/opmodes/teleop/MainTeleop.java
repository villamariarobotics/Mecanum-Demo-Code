package org.firstinspires.ftc.teamcode.opmodes.teleop;

import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;

import org.firstinspires.ftc.teamcode.subsystems.Robot;
import org.firstinspires.ftc.teamcode.utils.TelemetryUtils;

/**
 * This is the main TeleOp OpMode: code that runs while the Driver Station match timer is active.
 *
 * FTC runs init() once after the OpMode is selected, then loop() repeatedly for as long as the
 * OpMode remains active. Each loop is like one short update cycle for the robot.
 */
@TeleOp(name = "Main Teleop")
public class MainTeleop extends OpMode {
    /*
     * The Robot class is a container for all robot subsystems. Creating it here gives init() and
     * loop() access to the same DriveSubsystem instance throughout the OpMode.
     */
    private final Robot robot = new Robot();

    @Override
    public void init() {
        /*
         * FTC provides hardwareMap and telemetry before init() runs. This call passes those
         * objects to the robot so all subsystems and utilities can find hardware and report data.
         */
        robot.init(hardwareMap, telemetry);
    }

    @Override
    public void start() {
        // This demo does not need any one-time setup when PLAY is pressed.
    }

    @Override
    public void loop() {
        /*
         * Manual bulk caching is enabled in Robot.init(). Clearing the cache at the beginning of
         * loop() makes fresh sensor readings available for this cycle. It is currently especially
         * useful for the cached hardware reads and keeps this OpMode ready for sensors added later.
         */
        robot.clearCache();

        /*
         * gamepad1 is the primary Driver Station controller. This call continuously reads its
         * joysticks and sends the resulting four mecanum-wheel power values to the motors.
         */
        robot.drive.gamepadDrive(gamepad1);

        // Send any telemetry data that was queued during this loop to the Driver Station and Panels.
        TelemetryUtils.update();
    }
}
