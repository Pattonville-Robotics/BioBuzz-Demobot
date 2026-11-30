package org.firstinspires.ftc.teamcode;

import com.qualcomm.robotcore.eventloop.opmode.Disabled;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.util.ElapsedTime;
import com.qualcomm.robotcore.hardware.Servo;
import com.qualcomm.robotcore.util.Range;


@TeleOp(name="Spinner Test", group="Linear OpMode")

public class Spinner_Test extends LinearOpMode {

    // Declare OpMode members.
    private ElapsedTime runtime = new ElapsedTime();
    private Servo ballRelease = null;
    private DcMotorEx spinner = null;
    private DcMotorEx intake = null;
    
    private double intakePower = 1.0;
    private double retrieveVelocity = 750.0;
    private double shootVelocity = 1400.0;
    private final double ballReleaseDown = 0.45;
    private final double ballReleaseUp = 0.63;
    private int state = 0;   // 0 = off, 1 = intake, 2 = shoot, 3 manual joystick

    private boolean shooterOn = false;
    private boolean intakeOn = false;


    @Override
    public void runOpMode() {
        telemetry.addData("Status", "Initialized");
        telemetry.update();

        spinner  = hardwareMap.get(DcMotorEx.class, "shooter");
        intake = hardwareMap.get(DcMotorEx.class, "intake");
        ballRelease = hardwareMap.get(Servo.class, "ballrelease");

        // To drive forward, most robots need the motor on one side to be reversed, because the axles point in opposite directions.
        // Pushing the left stick forward MUST make robot go forward. So adjust these two lines based on your first test drive.
        // Note: The settings here assume direct drive on left and right wheels.  Gear Reduction or 90 Deg drives may require direction flips
        spinner.setDirection(DcMotor.Direction.FORWARD);
        intake.setDirection(DcMotor.Direction.REVERSE);
        setBallReleaseUp (false);

        // Wait for the game to start (driver presses START)
        waitForStart();
        runtime.reset();

        // run until the end of the match (driver presses STOP)
        while (opModeIsActive()) {

        if (-gamepad1.right_stick_y > 0.2)
        {
            setBallReleaseUp (true);
        }
        else if (-gamepad1.right_stick_y < -0.2)
        {
            setBallReleaseUp (false);
        }
        
        if (gamepad1.leftBumperWasPressed())
        {
            shooterOn = true;
        }
        else if (gamepad1.left_trigger > 0.1)
        {
            shooterOn = false;
        }

        if (gamepad1.rightBumperWasPressed())
        {
            intakeOn = true;
        }
        else if (gamepad1.right_trigger > 0.1)
        {
            intakeOn = false;
        }

        if (gamepad1.aWasPressed())
        {
            intakeOn = false;
            shooterOn = false;
        }

/***
            if (gamepad1.bWasPressed())
            {
                if (state == 1)
                {
                    intakeVelocity += 50.0;
                }
                if (state == 2)
                {
                    shootVelocity += 100.0;
                }
            }

            if (gamepad1.xWasPressed())
            {
                if (state == 1)
                {
                    intakeVelocity -= 50.0;
                }
                if (state == 2)
                {
                    shootVelocity -= 100.0;
                }
            }
***/

            if (shooterOn)
            {
                spinner.setVelocity(shootVelocity);
            }
            else
            {
                spinner.setVelocity(0.0);
            }
            
            if (intakeOn)
            {
               intake.setPower(intakePower);
            }
            else
            {
               intake.setPower(0.0);
            }

            // Show the elapsed game time and wheel power.
            telemetry.addData("Status", "Run Time: " + runtime.toString());
            telemetry.addData("Motors", "intake (%.2f)", intakePower);
            telemetry.addData("Spinner", "Power (%.2f), vel (%.2f)",
                 spinner.getPower(), spinner.getVelocity ());
            telemetry.update();
        }
    }

    public void setBallReleaseUp (boolean state)
    {
        if (state == true)
        {
            ballRelease.setPosition (ballReleaseUp);
        }
        else
        {
            ballRelease.setPosition (ballReleaseDown);
        }

    }

}
