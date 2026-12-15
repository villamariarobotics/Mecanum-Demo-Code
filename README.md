# Mecanum-Demo-Code overview

This repository contains a basic version of the 2026 drive code from the Villaciraptors robot. 
Start with
`opmodes/teleop/MainTeleop.java`, then follow `Robot` and `DriveSubsystem` to see how an OpMode
reaches the motors.

## FTC Panels

This project uses **FTC Panels** from Lazar's FTC Libraries for dashboard-style telemetry and
debugging in addition to the standard Driver Station telemetry. Panels can display labels and values
from the robot, so `TelemetryUtils.addData(...)` can be used to send the same data to both places.
It is especially useful for watching multiple variables while testing the robot.

Panels is optional for the robot to run, but the imports in `TelemetryUtils.java` require the Panels
library to be present. Add the library and repositories as described below before copying this
project's `TelemetryUtils` or robot code into another project.

### Installing Panels in your own project

 follow steps located at https://panels.bylazar.com/docs/com.bylazar.docs/Prerequisites/



### Keeping standard telemetry and Panels telemetry separate

`TelemetryUtils` can send normal values to both destinations:

```java
TelemetryUtils.addData("Robot heading", heading);
```

Use `debug(...)` only for values that are most useful during troubleshooting:

```java
TelemetryUtils.debug("Motor configuration loaded");
TelemetryUtils.debug("Front-left power", frontLeftPower);
```

Set `TelemetryUtils.debugMode = true` before running an OpMode to enable debug messages. If
`debugMode` remains `false`, debug messages are ignored and normal `addData(...)` values still
work.

## Package structure
This is a basic overview of the structure of the project and how the files are arranged in the project

```text
org.firstinspires.ftc.teamcode
├── opmodes
│   └── teleop
│       └── MainTeleop.java
├── subsystems
│   ├── Robot.java
│   └── DriveSubsystem.java
└── utils
    ├── TelemetryUtils.java
    └── PIDController.java
```

| Package | Purpose |
| --- | --- |
| `opmodes` | Top-level FTC programs registered on the Driver Station being devided into teleop and auto opmodes|
| `opmodes.teleop` | Iterative TeleOp programs that run during driver control |
| `subsystems` | Hardware-specific classes that initialize and control robot mechanisms |
| `utils` | Reusable helpers that are not tied to one robot subsystem |

## How the code runs

The `Robot` object is created when `MainTeleop` is constructed:

```java
private final Robot robot = new Robot();
```

FTC calls the lifecycle methods in this order:

1. `init()` runs once after the OpMode is selected.
2. `start()` runs once when the Driver Station user presses PLAY.
3. `loop()` runs repeatedly until the OpMode stops.

In this project:

```java
@Override
public void init() {
    robot.init(hardwareMap, telemetry);
}
```

`robot.init(...)` initializes telemetry, initializes `DriveSubsystem`, locates the REV/Control
Hubs, and enables manual bulk caching.

At the beginning of every loop, the code refreshes hub cache values:

```java
robot.clearCache();
```

It then reads `gamepad1` and sends the controller inputs to the motors:

```java
robot.drive.gamepadDrive(gamepad1);
TelemetryUtils.update();
```

`TelemetryUtils.update()` is called last so values added during the current loop are sent to the
Driver Station and FTC Panels together.

## Subsystems

### `Robot`

`Robot` is the top-level container for shared setup and subsystem objects. It owns the
`DriveSubsystem` and initializes all of it in one place:

```java
public final DriveSubsystem drive = new DriveSubsystem();

public void init(HardwareMap hwMap, Telemetry telemetry) {
    TelemetryUtils.init(telemetry);
    drive.initialize(hwMap);
}
```

An OpMode should normally access subsystems through `Robot`, for example:

```java
robot.drive.gamepadDrive(gamepad1);
```

Call `robot.clearCache()` once at the beginning of each `loop()` when using manual hub bulk caching.

### `DriveSubsystem`

`DriveSubsystem` creates Java references to the four motors:

- `fl`: left front
- `fr`: right front
- `bl`: left back
- `br`: right back

The motor names in `initialize()` must match the names in the Robot Controller configuration:

```java
fl = hwMap.get(DcMotorEx.class, "left_front_motor");
fr = hwMap.get(DcMotorEx.class, "right_front_motor");
bl = hwMap.get(DcMotorEx.class, "left_back_motor");
br = hwMap.get(DcMotorEx.class, "right_back_motor");
```

The basic drive call combines three inputs:

```java
robot.drive.gamepadDrive(gamepad1);
```

| Gamepad input | Drive meaning |
| --- | --- |
| `left_stick_y` | Forward/backward |
| `left_stick_x` | Left/right strafing |
| `right_stick_x` | Clockwise/counterclockwise rotation |

The subsystem uses robot-oriented control. The robot's front, rather than a fixed side of the
field, determines which way "forward" points.

The private `applyMotorPower(y, x, rx)` method mixes the three values into four wheel powers:

```text
left front  = y + x + rx
right front = y - x - rx
left back   = y - x + rx
right back  = y + x - rx
```

The mix is automatically scaled so no motor power exceeds `1.0` or falls below `-1.0`.

## Utility functions

### `TelemetryUtils`

`TelemetryUtils` sends the same labeled values to the Driver Station and FTC Panels. It is static,
so call it from any class without creating a new object.

Initialize it once during robot setup:

```java
TelemetryUtils.init(telemetry);
```

Add a normal data value wherever it is useful:

```java
TelemetryUtils.addData("Gamepad X", gamepad1.left_stick_x);
TelemetryUtils.addData("Gamepad Y", -gamepad1.left_stick_y);
```

Add debug-only values:

```java
TelemetryUtils.debugMode = true;
TelemetryUtils.debug("Loop active");
TelemetryUtils.debug("Front-left power", frontLeftPower);
```

Debug lines are only sent when `debugMode` is `true`. The one-argument `debug(...)` method creates
a `[DEBUG]` line on the Driver Station, and the key/value form adds a labeled debug value.

Send queued telemetry at the end of `loop()`:

```java
TelemetryUtils.update();
```

### `PIDController`

`PIDController` calculates a proportional-integral-derivative output for mechanisms or controls
that need to reach a target. It is useful for future code such as heading hold or mechanism
position control.

Create a controller for a normal target and measurement:

```java
private final PIDController headingController =
        new PIDController(0.02, 0.0, 0.001);
```

Use `output(reference, state)` when the target and measured value are known:

```java
double targetHeading = 90.0;
double currentHeading = 88.0;
double rotationPower = headingController.output(targetHeading, currentHeading);
```

Use `calculate(error)` when a sensor already gives the error:

```java
double headingError = targetHeading - currentHeading;
double rotationPower = headingController.calculate(headingError);
```

Use `reset()` before a new control task so old integral and derivative history does not carry over:

```java
headingController.reset();
```

Other tuning and safety helpers are available:

```java
headingController.setGains(0.02, 0.0, 0.001);
headingController.setIntegralMax(0.5);
headingController.setOutputMax(0.75);
headingController.setOutputLimits(-0.50, 0.75);
```

- `setGains(...)` updates `Kp`, `Ki`, and `Kd`.
- `setIntegralMax(...)` limits accumulated integral anti-windup.
- `setOutputMax(...)` creates symmetric limits.
- `setOutputLimits(...)` creates asymmetric minimum and maximum limits.

For an angle controller, enable angle wrapping so errors such as `179 degrees to -179 degrees`
use the shortest path:

```java
PIDController headingController =
        new PIDController(0.02, 0.0, 0.001, true);
```

## Adding a new subsystem

1. Create a class under `subsystems`, such as `ArmSubsystem.java`.
2. Add a public object in `Robot`:

   ```java
   public final ArmSubsystem arm = new ArmSubsystem();
   ```

3. Initialize the subsystem with the OpMode `HardwareMap`:

   ```java
   arm.initialize(hwMap);
   ```

4. Add one clear public method for OpModes to call, such as `arm.setPower(gamepad2.left_stick_y)`.
5. Keep hardware setup in the subsystem and repeated OpMode behavior in `loop()`.
