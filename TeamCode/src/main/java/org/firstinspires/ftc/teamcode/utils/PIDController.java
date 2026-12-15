package org.firstinspires.ftc.teamcode.utils;

import com.qualcomm.robotcore.util.ElapsedTime;

/**
 * Small, reusable Proportional-Integral-Derivative (PID) controller.
 *
 * PID combines:
 * - P (proportional): react to the current error;
 * - I (integral): correct persistent error that remains over time;
 * - D (derivative): oppose rapidly changing error.
 *
 * Gains depend on the robot and mechanism, so they usually require testing and tuning.
 * This class also clamps integral accumulation and final output to limit overshoot and motor stress.
 */
public class PIDController {
    // PID gains: each gain determines how strongly that PID term affects the output.
    private double Kp;
    private double Ki;
    private double Kd;

    // State remembered between calls for derivative and integral calculations.
    private double lastError = 0;
    private double integral = 0;
    private boolean angleWrap = false;

    private double integralMax = 1.0;
    private double outputMin = -1.0;
    private double outputMax = 1.0;

    // Measures the elapsed time between calls in seconds.
    private final ElapsedTime timer = new ElapsedTime();

    /** Creates a PID controller for normal, non-angle values. */
    public PIDController(double Kp, double Ki, double Kd) {
        this(Kp, Ki, Kd, false);
    }

    /**
     * Creates a PID controller and optionally enables shortest-path angle wrapping.
     *
     * @param angleWrap true when 179 degrees and -179 degrees should be treated as close
     */
    public PIDController(double Kp, double Ki, double Kd, boolean angleWrap) {
        this.Kp = Kp;
        this.Ki = Ki;
        this.Kd = Kd;
        this.angleWrap = angleWrap;
        reset();
    }

    /**
     * Calculates output from a target and a sensor measurement.
     *
     * @param reference the desired position or angle
     * @param state the measured position or angle
     * @return a clamped PID output
     */
    public double output(double reference, double state) {
        // Error is what the controller wants to fix: target minus actual measurement.
        double error = angleWrap ? wrapAngle(reference - state) : reference - state;

        // dt is the time since the previous call, used to make PID results time based.
        double dt = timer.seconds();
        timer.reset();

        if (dt <= 0) dt = 1e-6;

        // Integral accumulates error over time. Clamping limits anti-windup buildup.
        integral += error * dt;
        integral = clamp(integral, -integralMax, integralMax);

        // Derivative estimates how quickly error is changing.
        double derivative = (error - lastError) / dt;

        // Combine P, I, and D into one motor/control output.
        double output = (Kp * error) + (Ki * integral) + (Kd * derivative);
        lastError = error;

        // Do not let the output exceed the configured actuator limits.
        return clamp(output, outputMin, outputMax);
    }

    /**
     * Calculates output from an error that a sensor has already supplied.
     *
     * This is useful for sensors such as Limelight tx, which already provide an offset.
     * The error units must match the units used to tune the gains.
     */
    public double calculate(double error) {
        // Wrap sensor angles only when the controller was created with angle wrapping enabled.
        if (angleWrap) {
            error = wrapAngle(error);
        }

        double dt = timer.seconds();
        timer.reset();

        if (dt <= 0) dt = 1e-6;

        integral += error * dt;
        integral = clamp(integral, -integralMax, integralMax);
        double derivative = (error - lastError) / dt;
        double output = (Kp * error) + (Ki * integral) + (Kd * derivative);
        lastError = error;
        return clamp(output, outputMin, outputMax);
    }

    /**
     * Clears integral and derivative history.
     *
     * Call reset() before starting a new control task so past motion does not affect the new task.
     */
    public void reset() {
        integral = 0;
        lastError = 0;
        timer.reset();
    }

    /** Limits a value to an inclusive minimum/maximum range. */
    private double clamp(double value, double min, double max) {
        return Math.max(min, Math.min(max, value));
    }

    /** Converts an angle difference to the shortest equivalent range from -pi to pi radians. */
    private double wrapAngle(double radians) {
        while (radians > Math.PI) radians -= 2 * Math.PI;
        while (radians < -Math.PI) radians += 2 * Math.PI;
        return radians;
    }
    /** Updates all three gains together. Gains can require tuning after hardware changes. */
    public void setGains(double Kp, double Ki, double Kd) {
        this.Kp = Kp;
        this.Ki = Ki;
        this.Kd = Kd;
    }

    /** Configures the largest accumulated integral value used for anti-windup. */
    public void setIntegralMax(double max) {
        this.integralMax = max;
    }

    /** Configures symmetric output limits such as -0.5 and 0.5 for a 0.5 maximum. */
    public void setOutputMax(double max) {
        this.outputMax = max;
        this.outputMin = -max;
    }

    /** Configure output clamp asymmetrically */
    public void setOutputLimits(double min, double max) {
        this.outputMin = min;
        this.outputMax = max;
    }
}
