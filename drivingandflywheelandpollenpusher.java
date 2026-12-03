package org.firstinspires.ftc.teamcode;

import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.DcMotorSimple;
import com.qualcomm.robotcore.hardware.Servo;

@TeleOp(name = "TeleOp: Split Controller (1 Drive, 2 Mechanisms)")
public class SplitControllerTeleOp extends LinearOpMode {

    // Pollen pusher servo positions (tune these on your robot)
    static final double PUSHER_RETRACTED = 0.0;
    static final double PUSHER_EXTENDED  = 0.6;

    @Override
    public void runOpMode() {

        // Initialize Drivetrain Motors
        DcMotor leftDrive  = hardwareMap.get(DcMotor.class, "leftDrive");
        DcMotor rightDrive = hardwareMap.get(DcMotor.class, "rightDrive");
        
        // Set zero power behavior so the robot stops crisply when sticks are released
        leftDrive.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        rightDrive.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        
        // Direction settings (adjust if your robot drives backwards)
        leftDrive.setDirection(DcMotorSimple.Direction.REVERSE);
        rightDrive.setDirection(DcMotorSimple.Direction.FORWARD);

        // Initialize Flywheel
        DcMotorEx flywheel = hardwareMap.get(DcMotorEx.class, "flywheel");
        flywheel.setMode(DcMotor.RunMode.RUN_USING_ENCODER);
        flywheel.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.FLOAT);

        // Initialize Pollen Pusher Servo
        Servo pollenPusher = hardwareMap.get(Servo.class, "pollenPusher");
        pollenPusher.setPosition(PUSHER_RETRACTED);

        double targetVelocity = 2240;

        telemetry.addData("Status", "Initialized");
        telemetry.update();

        waitForStart();

        while (opModeIsActive()) {

            // ---------- GAMEPAD 1: DRIVING (Driver 1 ONLY) ----------
            double leftPower  = -gamepad1.left_stick_y;
            double rightPower = -gamepad1.right_stick_y;
            
            leftDrive.setPower(leftPower);
            rightDrive.setPower(rightPower);

            // ---------- GAMEPAD 2: MECHANISMS (Driver 2 ONLY) ----------
            // Flywheel: Hold A on Gamepad 2 to spin
            if (gamepad2.a) {
                flywheel.setVelocity(targetVelocity);
            } else {
                flywheel.setVelocity(0);
            }

            // Pollen pusher: X = push, B = retract on Gamepad 2
            if (gamepad2.x) {
                pollenPusher.setPosition(PUSHER_EXTENDED);
            } else if (gamepad2.b) {
                pollenPusher.setPosition(PUSHER_RETRACTED);
            }

            // Telemetry feedback
            telemetry.addData("Driver 1 Left Stick", leftPower);
            telemetry.addData("Driver 1 Right Stick", rightPower);
            telemetry.addData("Target Velocity", targetVelocity);
            telemetry.addData("Actual Velocity", "%.1f", flywheel.getVelocity());
            telemetry.addData("Pusher Position", "%.2f", pollenPusher.getPosition());
            telemetry.update();
        }
    }
}
