package org.firstinspires.ftc.teamcode.subsystems;

import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.Gamepad;
import com.qualcomm.robotcore.hardware.HardwareMap;

/**
 * Controls a four-motor mecanum drive base.
 *
 * Left/right refers to the robot's sides, and front/back refers to the direction the robot points.
 * The mecanum wheels allow the robot to translate forward/backward, strafe left/right, and rotate
 * independently of one another.
 */
public class DriveSubsystem {
    // DcMotorEx objects represent the four drive motors from the FTC hardware configuration.
    private DcMotorEx fl;
    private DcMotorEx fr;
    private DcMotorEx bl;
    private DcMotorEx br;

    /**
     * Connects this subsystem's Java variables to the physical motors in the Robot Controller.
     *
     * The names passed to hardwareMap.get() must match the names in the Robot Configuration exactly.
     * If a name is misspelled or the motor is missing from the configuration, FTC will report an
     * initialization error.
     *
     * @param hwMap the OpMode's hardware map
     */
    public void initialize(HardwareMap hwMap) {
        // Locate each motor using the device name entered on the Robot Controller.
        fl = hwMap.get(DcMotorEx.class, "left_front_motor");
        fr = hwMap.get(DcMotorEx.class, "right_front_motor");
        bl = hwMap.get(DcMotorEx.class, "left_back_motor");
        br = hwMap.get(DcMotorEx.class, "right_back_motor");

        /*
         * BRAKE mode applies motor resistance when power is set to zero. This makes the robot stop
         * more quickly and hold position better than COAST mode.
         */
        fl.setZeroPowerBehavior(DcMotorEx.ZeroPowerBehavior.BRAKE);
        fr.setZeroPowerBehavior(DcMotorEx.ZeroPowerBehavior.BRAKE);
        bl.setZeroPowerBehavior(DcMotorEx.ZeroPowerBehavior.BRAKE);
        br.setZeroPowerBehavior(DcMotorEx.ZeroPowerBehavior.BRAKE);

        /*
         * Motor direction compensates for motors mounted facing opposite directions or for wiring
         * differences. If forward controls a backward-moving robot, reverse the affected motors
         * here rather than changing the mecanum math.
         */
        fl.setDirection(DcMotorEx.Direction.FORWARD);
        fr.setDirection(DcMotorEx.Direction.FORWARD);
        bl.setDirection(DcMotorEx.Direction.FORWARD);
        br.setDirection(DcMotorEx.Direction.FORWARD);
    }

    /**
     * Converts three driver inputs into individual mecanum-wheel powers.
     *
     * Positive y should move the robot forward. Positive x should strafe right. Positive rx should
     * rotate the robot clockwise when viewed from above. Mecanum mixing combines these inputs:
     * - translation forward/backward changes all four wheels in the same direction;
     * - strafing changes the left/right wheel pairs differently;
     * - rotation changes the left/right sides in opposite directions.
     *
     * @param y forward/backward input, from -1.0 to 1.0
     * @param x left/right strafe input, from -1.0 to 1.0
     * @param rx clockwise/counterclockwise rotation input, from -1.0 to 1.0
     */
    private void applyMotorPower(double y, double x, double rx) {
        double flPower = y + x + rx;
        double frPower = y - x - rx;
        double blPower = y - x + rx;
        double brPower = y + x - rx;

        /*
         * The four calculations can add up to more than 1.0 or less than -1.0. This value is the
         * largest motor power in the set, and scaling all four by it preserves the intended ratios
         * while keeping every FTC motor power within the valid [-1.0, 1.0] range.
         */
        double largestPower = Math.max(
                1.0,
                Math.max(
                        Math.abs(flPower),
                        Math.max(Math.abs(frPower),
                                Math.max(Math.abs(blPower), Math.abs(brPower)))));

        fl.setPower(flPower / largestPower);
        fr.setPower(frPower / largestPower);
        bl.setPower(blPower / largestPower);
        br.setPower(brPower / largestPower);
    }

    /**
     * Reads the primary controller and sends mecanum drive commands to the motors.
     *
     * This is robot-oriented control: joystick forward is relative to the robot's front, not the
     * field. A controller stick has 0 at the center and positive values toward the right/down,
     * while our drive math uses positive y for forward. Negating left_stick_y therefore converts
     * the stick's upward value into the positive y value expected by mecanum math.
     *
     * @param controller the FTC Gamepad whose left and right sticks control the robot
     */
    public void gamepadDrive(Gamepad controller) {
        // Positive left-stick x is right; positive left-stick y is down on the controller.
        double x = controller.left_stick_x;
        double y = -controller.left_stick_y;

        // The right-stick x axis controls rotation.
        double rx = controller.right_stick_x;

        applyMotorPower(y, x, rx);
    }
}
