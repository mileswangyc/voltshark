package org.firstinspires.ftc.teamcode;

import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorSimple;
import com.qualcomm.robotcore.hardware.Servo;
import com.qualcomm.robotcore.util.ElapsedTime;

@TeleOp(name = "cuonedriver", group = "BIOBUZZ")
public class CUONEDRIVER extends LinearOpMode {

    // Settings
    private static final double DRIVE_DEADBAND = 0.08;
    private static final double MAX_DRIVE_POWER = 0.80;
    private static final double SLOW_DRIVE_POWER = 0.40;
    private static final double FLYWHEEL_VELOCITY = 0.52;
    private static final double FEED_PULSE_SEC = 1.20;
    private static final double FEED_COOLDOWN_SEC = 1.20;

    @Override
    public void runOpMode() {
        // Hardware map
        DcMotor leftDrive = hardwareMap.get(DcMotor.class, "leftDrive");
        DcMotor rightDrive = hardwareMap.get(DcMotor.class, "rightDrive");
        DcMotor intakeMotor = hardwareMap.get(DcMotor.class, "intake");
        DcMotor flywheel = hardwareMap.get(DcMotor.class, "flywheel");
        CRServo crServo = hardwareMap.get(CRServo.class, "feeder");
        CRServo pollenpusher = hardwareMap.get(CRServo.class, "pollenpusher');

        // Drive setup (both REVERSE as tuned on your robot)
        leftDrive.setDirection(DcMotorSimple.Direction.REVERSE);
        rightDrive.setDirection(DcMotorSimple.Direction.REVERSE);
        leftDrive.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        rightDrive.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        leftDrive.setMode(DcMotor.RunMode.RUN_USING_ENCODER);
        rightDrive.setMode(DcMotor.RunMode.RUN_USING_ENCODER);

        // Intake setup
        intakeMotor.setDirection(DcMotorSimple.Direction.FORWARD);
        intakeMotor.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        intakeMotor.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);

        // Flywheel setup (with encoder)
        flywheel.setDirection(DcMotorSimple.Direction.FORWARD);
        flywheel.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.FLOAT);
        flywheel.setMode(DcMotor.RunMode.STOP_AND_RESET_ENCODER);
        flywheel.setMode(DcMotor.RunMode.RUN_USING_ENCODER);

        telemetry.addData("Status", "Ready");
        telemetry.update();

        // Pollen Pusher setup
        
        waitForStart();

        crServo.setPosition(0.0);
        pollen

        double intakePower = 0.0;
        boolean pulseActive = false;
        ElapsedTime pulseTimer = new ElapsedTime();

        int lastFlywheelTicks = flywheel.getCurrentPosition();
        ElapsedTime encoderCheckTimer = new ElapsedTime();
        String flywheelEncoderStatus = "CHECKING...";

        while (opModeIsActive()) {
            // 1. 1-Stick Drive (Gamepad 1 Right Stick + Hold LB half speed)
            double drive = -gamepad1.right_stick_y;
            double turn = gamepad1.right_stick_x;

            if (drive > -DRIVE_DEADBAND && drive < DRIVE_DEADBAND) {
                drive = 0.0;
            }
            if (turn > -DRIVE_DEADBAND && turn < DRIVE_DEADBAND) {
                turn = 0.0;
            }

            double speed = MAX_DRIVE_POWER;
            if (gamepad1.left_bumper) {
                speed = SLOW_DRIVE_POWER;
            }

            leftDrive.setPower((drive + turn) * speed);
            rightDrive.setPower((drive - turn) * speed);

            // 2. Intake (Gamepad 1 D-Pad only: Up=IN, Down=OUT, Left/Right=OFF)
            if (gamepad1.dpad_up) {
                intakePower = 1.0;
            } else if (gamepad1.dpad_down) {
                intakePower = -1.0;
            } else if (gamepad1.dpad_left || gamepad1.dpad_right) {
                intakePower = 0.0;
            }
            intakeMotor.setPower(intakePower);

            // 3. Flywheel (Always ON at 0.55 through encoder + live encoder check)
            flywheel.setPower(FLYWHEEL_VELOCITY);

            if (encoderCheckTimer.seconds() >= 0.25) {
                int currentTicks = flywheel.getCurrentPosition();
                if (currentTicks != lastFlywheelTicks) {
                    flywheelEncoderStatus = "encoderflywheel working";
                } else {
                    flywheelEncoderStatus = "encoderflywheel broken";
                }
                lastFlywheelTicks = currentTicks;
                encoderCheckTimer.reset();
            }

            // 4. Feeder Servo (Gamepad 1 RB only: 1 at a time, hold to repeat)
            if (!pulseActive && gamepad1.right_bumper) {
                pulseActive = true;
                pulseTimer.reset();
            }

            if (pulseActive) {
                if (pulseTimer.seconds() < FEED_PULSE_SEC) {
                    crServo.setPosition(1.0);
                } else if (pulseTimer.seconds() < FEED_PULSE_SEC + FEED_COOLDOWN_SEC) {
                    crServo.setPosition(0.0);
                } else {
                    pulseActive = false;
                }
            }

            // 5. Telemetry
            telemetry.addData("Flywheel Encoder", flywheelEncoderStatus);
            telemetry.addData("Intake", intakePower);
            telemetry.addData("Feeding", pulseActive);
            telemetry.update();


            // 6. Pollen Pusher

            pollerpusher.setPower(gamepad2.left_stick_y);
            
            
        }

        // Stop everything
        leftDrive.setPower(0.0);
        rightDrive.setPower(0.0);
        intakeMotor.setPower(0.0);
        flywheel.setPower(0.0);
        crServo.setPosition(0.0);
    }
}
