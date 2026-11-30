package org.firstinspires.ftc.teamcode;

import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.hardware.DcMotor;

@Autonomous
public class BasicAutonomous extends LinearOpMode {

    DcMotor motorLeftback;
    DcMotor motorRightback;
    DcMotor motorLeft;
    DcMotor motorRight;

    double power = 0.3; 
        
    @Override
    public void runOpMode() {

        motorLeft = hardwareMap.get(DcMotor.class, "leftFront");
        motorRight = hardwareMap.get(DcMotor.class, "rightFront");
        
        motorLeftback = hardwareMap.get(DcMotor.class, "leftBack");
        motorRightback = hardwareMap.get(DcMotor.class, "rightBack");

        motorRight.setDirection(DcMotor.Direction.REVERSE);
        motorRightback.setDirection(DcMotor.Direction.REVERSE);

        waitForStart();

        motorLeft.setPower(power);
        motorLeftback.setPower(power);
        
        motorRight.setPower(power);
        motorRightback.setPower(power);
        
        sleep(1000);
        
        motorLeft.setPower(0);
        motorLeftback.setPower(0);
        
        motorRight.setPower(0);
        motorRightback.setPower(0);
    }
    
}

