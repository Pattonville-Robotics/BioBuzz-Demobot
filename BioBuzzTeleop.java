package org.firstinspires.ftc.teamcode;

import com.qualcomm.robotcore.eventloop.opmode.Disabled;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.Gamepad;
import com.qualcomm.robotcore.hardware.Servo;
import com.qualcomm.robotcore.util.ElapsedTime;
import com.qualcomm.robotcore.util.Range;


@TeleOp(name="BioBuzz Teleop", group="Linear OpMode")

public class BioBuzzTeleop extends LinearOpMode {

    CommonMecanum mecanum = new CommonMecanum ();
    CommonBioBuzz common = new CommonBioBuzz ();
    DecodeDatalog datalog = new DecodeDatalog("datalog_01");

    // gamepad for non-driving buttons
    Gamepad gamepad = gamepad1;

    // Declare OpMode members.
    private ElapsedTime runtime = new ElapsedTime();

    @Override
    public void runOpMode() {
        telemetry.addData("Status", "Initialized");
        telemetry.update();

        mecanum.initialize (this, hardwareMap);
        common.initialize (hardwareMap, datalog);

        // Wait for the game to start (driver presses START)
        waitForStart();
        runtime.reset();

        // if gamepad 2 is connected, use it for non-driving buttons
        if (gamepad2.getGamepadId () > 0)
        {
            gamepad = gamepad2;
            telemetry.addData("Gamepad2", "Initialized");
            telemetry.update();
        }
        else
        {
            gamepad = gamepad1;
            telemetry.addData("Gamepad", "Only 1 gamepad!!");
            telemetry.update();
        }

        // run until the end of the match (driver presses STOP)
        while (opModeIsActive()) {

            checkGamepadButtons ();

            common.checkShooterState ();

            mecanumDrive ();
        }
    }


    public void checkGamepadButtons ()
    {
        if (gamepad.xWasPressed())
        {
            common.setBallReleaseUp (true);
        }
        else if (gamepad.bWasPressed())
        {
            common.setBallReleaseUp (false);
        }
        
        if (gamepad.leftBumperWasPressed())
        {
            common.shootOn (true);
        }
        else if (gamepad.left_trigger > 0.1)
        {
            common.shootOn (false);
        }

        if (gamepad.rightBumperWasPressed())
        {
            common.setIntakeOn (true);
        }
        else if (gamepad.right_trigger > 0.1)
        {
            common.setIntakeOn (false);
        }

        if (gamepad.yWasPressed())
        {
            common.setIntakeReverse (true);
        }

        if (gamepad.aWasPressed())
        {
            common.setIntakeOn (false);
            common.setShooterOn (false);
            common.shootAllBalls (false);
        }
        
        if (gamepad.dpadUpWasPressed())
        {
            common.shootAllBalls (true);
        }

        if (gamepad.dpadDownWasPressed())
        {
            common.setIntakeOn (false);
            common.setShooterOn (false);
            common.shootAllBalls (false);
        }

        if (gamepad.dpadRightWasPressed())
        {
            common.increaseShootVelocity ();
            telemetry.addData("Shoot Vel", common.getShootVelocity());
            telemetry.update();
        }

        if (gamepad.dpadLeftWasPressed())
        {
            common.decreaseShootVelocity ();
            telemetry.addData("Shoot Vel", common.getShootVelocity());
            telemetry.update();
        }
    }

    public void mecanumDrive ()
    {
        double y = -gamepad.left_stick_y; // Remember, this is reversed!
        double x = gamepad.left_stick_x * 0.9;  // 1.1 // Counteract imperfect strafing
        double rx = gamepad.right_stick_x;

        // use a fifth order equation to make it slowly ramp up
        x = x * x * x * x * x;
        y = y * y * y * y * y;
        rx = rx * rx * rx * rx * rx;

        // limit max speed so students don't break it
        x = x * 0.7;
        y = y * 0.7;
        rx = rx * 0.7;
            
        mecanum.driveViaJoystick (x, y, rx);
    }

}
