package org.firstinspires.ftc.teamcode;

import com.qualcomm.robotcore.hardware.HardwareMap;
import com.qualcomm.robotcore.util.ElapsedTime;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.hardware.DcMotorSimple;
import com.qualcomm.robotcore.hardware.Servo;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.DcMotor;


public class CommonMecanum {

    private HardwareMap hardwareMap = null;
    private LinearOpMode opMode = null;
    private DcMotor motorFrontLeft = null;
    private DcMotor motorBackLeft = null;
    private DcMotor motorFrontRight = null;
    private DcMotor motorBackRight = null;

    // These variable are declared here (as class members) so they can be updated in various methods,
    // but still be displayed by sendTelemetry()
    private double  targetHeading = 0;
    private double  driveSpeed    = 0;
    private double  turnSpeed     = 0;
    private double  leftSpeed     = 0;
    private double  rightSpeed    = 0;
    private int     leftTarget    = 0;
    private int     rightTarget   = 0;

ElapsedTime updateTimer = new ElapsedTime();
public double MAX_POWER = 0.5;
public double RAMP = 0.15;
public boolean rampUpPower = false;

    // Calculate the COUNTS_PER_INCH for your specific drive train.
    // Go to your motor vendor website to determine your motor's COUNTS_PER_MOTOR_REV
    // For external drive gearing, set DRIVE_GEAR_REDUCTION as needed.
    // For example, use a value of 2.0 for a 12-tooth spur gear driving a 24-tooth spur gear.
    // This is gearing DOWN for less speed and more torque.
    // For gearing UP, use a gear ratio less than 1.0. Note this will affect the direction of wheel rotation.
    static final double     COUNTS_PER_MOTOR_REV    = 28.0 ;   // eg: GoBILDA 312 RPM Yellow Jacket
    static final double     DRIVE_GEAR_REDUCTION    = 20.0 ;     // No External Gearing.
//    static final double     WHEEL_DIAMETER_INCHES   = 3.0 ;     // For figuring circumference
    static final double     WHEEL_DIAMETER_INCHES   = 3.25 ;     // For figuring circumference
    static final double     COUNTS_PER_INCH         = (COUNTS_PER_MOTOR_REV * DRIVE_GEAR_REDUCTION) /
                                                      (WHEEL_DIAMETER_INCHES * 3.1415);


    public void initialize (LinearOpMode opMode, HardwareMap hardwareMap)
    {
        this.opMode = opMode;
        this.hardwareMap = hardwareMap;

        motorFrontLeft = hardwareMap.dcMotor.get("leftFront");
        motorBackLeft = hardwareMap.dcMotor.get("leftBack");
        motorFrontRight = hardwareMap.dcMotor.get("rightFront");
        motorBackRight = hardwareMap.dcMotor.get("rightBack");

        // Reverse the right side motors
        // Reverse left motors if you are using NeveRests
        motorFrontRight.setDirection(DcMotorSimple.Direction.REVERSE);
        motorBackRight.setDirection(DcMotorSimple.Direction.REVERSE);
    }
   
    public void driveViaJoystick (double x, double y, double rx)
    {
        // y is forwards/backwards, x is strafe, rx is rotate

        // Denominator is the largest motor power (absolute value) or 1
        // This ensures all the powers maintain the same ratio, but only when
        // at least one is out of the range [-1, 1]
        double denominator = Math.max(Math.abs(y) + Math.abs(x) + Math.abs(rx), 1);
        double frontLeftPower = (y + x + rx) / denominator;
        double backLeftPower = (y - x + rx) / denominator;
        double frontRightPower = (y - x - rx) / denominator;
        double backRightPower = (y + x - rx) / denominator;

        if (rampUpPower)
        {
            if (updateTimer.seconds() > 0.1)
            {
                // increase slowly
                if (frontLeftPower > 0) frontLeftPower = Math.min(frontLeftPower, motorFrontLeft.getPower () + RAMP);
                else if (frontLeftPower < 0) frontLeftPower = Math.max(frontLeftPower, motorFrontLeft.getPower () - RAMP);
                if (backLeftPower > 0) backLeftPower = Math.min(backLeftPower, motorBackLeft.getPower () + RAMP);
                else if (backLeftPower < 0) backLeftPower = Math.max(backLeftPower, motorBackLeft.getPower () - RAMP);
                if (frontRightPower > 0) frontRightPower = Math.min(frontRightPower, motorFrontRight.getPower () + RAMP);
                else if (frontRightPower < 0) frontRightPower = Math.max(frontRightPower, motorFrontRight.getPower () - RAMP);
                if (backRightPower > 0) backRightPower = Math.min(backRightPower, motorBackRight.getPower () + RAMP);
                else if (backRightPower < 0) backRightPower = Math.max(backRightPower, motorBackRight.getPower () - RAMP);
                
                updateTimer.reset ();
            }
            else
            {
                // keep as is
                frontLeftPower = motorFrontLeft.getPower ();
                backLeftPower = motorBackLeft.getPower ();
                frontRightPower = motorFrontRight.getPower ();
                backRightPower = motorBackRight.getPower ();
            }
        }

                frontLeftPower = frontLeftPower * MAX_POWER;
                backLeftPower = backLeftPower * MAX_POWER;
                frontRightPower = frontRightPower * MAX_POWER;
                backRightPower = backRightPower * MAX_POWER;

        motorFrontLeft.setPower(frontLeftPower);
        motorBackLeft.setPower(backLeftPower);
        motorFrontRight.setPower(frontRightPower);
        motorBackRight.setPower(backRightPower);
   }

}