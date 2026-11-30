package org.firstinspires.ftc.teamcode;

import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.DigitalChannel;
import com.qualcomm.robotcore.hardware.AnalogInput;
import com.qualcomm.robotcore.hardware.DistanceSensor;

import org.firstinspires.ftc.robotcore.external.Telemetry;
import org.firstinspires.ftc.robotcore.external.navigation.CurrentUnit;
import org.firstinspires.ftc.robotcore.external.navigation.DistanceUnit;
import com.qualcomm.robotcore.util.ElapsedTime;
import com.qualcomm.robotcore.hardware.HardwareMap;
import com.qualcomm.robotcore.hardware.Servo;
import com.qualcomm.robotcore.hardware.DcMotor;


public class CommonBioBuzz {

    private HardwareMap hardwareMap = null;
    private DecodeDatalog datalog = null;
    public Telemetry telemetry = null;
    private Servo ballRelease = null;
    private DcMotorEx shooter = null;
    private DcMotorEx intake = null;
    private AnalogInput knob = null;

    enum ShooterState { Off, SpinningUp, On }
    enum ShootAllBallsState {
        Off,
        StartSpinning,
        BallReleaseUp,
        StartIntake,
        Done }

    // states
    private boolean ballReleaseIsUp = false;
    private ShooterState shooterState = ShooterState.Off;
    private ShootAllBallsState shootAllBallsState = ShootAllBallsState.Off;
    private double shootAllBallsDelay = 0.0;
    private ElapsedTime shootAllBallsTimer = new ElapsedTime();
    private ElapsedTime spinningUpTime = new ElapsedTime();

    int currentCount = 0;
    private ElapsedTime distanceSampleTimer = new ElapsedTime();

    // constants
    private double intakePower = 1.0;
    private double shootVelocity = 1400.0;
    
    private final double ballReleaseDown = 0.45;
    private final double ballReleaseUp = 0.63;

    public void initialize (HardwareMap hardwareMap, DecodeDatalog datalog)
    {
        this.hardwareMap = hardwareMap;
        this.datalog = datalog;

        ballRelease = hardwareMap.get(Servo.class, "ballrelease");
        shooter = hardwareMap.get(DcMotorEx.class, "shooter");
        intake = hardwareMap.get(DcMotorEx.class, "intake");
        knob = hardwareMap.get(AnalogInput.class, "pot");

        shooter.setDirection(DcMotor.Direction.FORWARD);
        intake.setDirection(DcMotor.Direction.REVERSE);

        // lower the ball release
        setBallReleaseUp (false);
        
    }

    public int getShooterTicks ()
    {
        return shooter.getCurrentPosition();
    }

    public double getShooterVelocity ()
    {
        return shooter.getVelocity();
    }

    public double getShooterCurrent ()
    {
        return shooter.getCurrent(CurrentUnit.AMPS);
    }

    public ShootAllBallsState getShootAllBallsState ()
    {
        return shootAllBallsState;
    }

    // knob has 9 positions, about every 30 degrees
    public int getKnobPosition ()
    {
        int position = 1;
        
        if (knob.getVoltage() < 0.41) position = 1;
        else if (knob.getVoltage() < 0.59) position = 2;
        else if (knob.getVoltage() < 0.79) position = 3;
        else if (knob.getVoltage() < 1.08) position = 4;
        else if (knob.getVoltage() < 1.33) position = 5;
        else if (knob.getVoltage() < 1.75) position = 6;
        else if (knob.getVoltage() < 2.31) position = 7;
        else if (knob.getVoltage() < 3.14) position = 8;
        else position = 9;

        return position;
    }

    public void checkShooterState ()
    {
        if (shooterState == ShooterState.SpinningUp &&
            spinningUpTime.seconds () > 0.5)
        {
            shooterState = ShooterState.On;
        }

        if (shootAllBallsTimer.seconds () > shootAllBallsDelay)
        {
            shootAllBallsTimer.reset ();

            switch (shootAllBallsState)
            {
                case Off:
                    break;

                case StartSpinning:
                    if (shooterState == ShooterState.Off) {
                        shootOn(true);
                    }

                    shootAllBallsState = ShootAllBallsState.BallReleaseUp;
                    shootAllBallsDelay = 1.0;    // time to spin up
                    break;

                case BallReleaseUp:

                    setBallReleaseUp (true);
                    
                    shootAllBallsState = ShootAllBallsState.StartIntake;
                    shootAllBallsDelay = 0.5; 
                    break;

                case StartIntake:
                    setIntakeOn (true);

                    shootAllBallsState = ShootAllBallsState.Done;
                    shootAllBallsDelay = 4.0;  // time for all balls to shoot
                    break;

                case Done:
                    shootOn (false);
                    setIntakeOn (false);

                    shootAllBallsState = ShootAllBallsState.Off;
                    shootAllBallsDelay = 0.0;
                    break;
            }
        }

        if (shootAllBallsState != ShootAllBallsState.Off && datalog != null)
        {
            datalog.opModeStatus.set(shootAllBallsState.toString());
            datalog.shooterTicks.set(getShooterCurrent());
            datalog.shooterVelocity.set(getShooterVelocity());
            datalog.writeLine ();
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

    public void setIntakeOn (boolean state)
    {
        if (state == true)
        {
            intake.setPower(intakePower);
        }
        else  // turn off motor
        {
            intake.setVelocity(0.0);
        }

    }

    public void setIntakeReverse (boolean state)
    {
        if (state == true)
        {
            intake.setPower(-intakePower);
        }
        else  // turn off motor
        {
            intake.setVelocity(0.0);
        }

    }

    public void decreaseShootVelocity ()
    {
        shootVelocity -= 50;
    }
    public void increaseShootVelocity ()
    {
        shootVelocity += 50;
    }
    public double getShootVelocity ()
    {
        return shootVelocity;
    }

    public void setShooterOn (boolean state)
    {
        if (state == true)
        {
            shooter.setVelocity(shootVelocity);

            // if it is already on, no change in state            
            if (shooterState == ShooterState.Off)
            {
                shooterState = ShooterState.SpinningUp;
                spinningUpTime.reset ();
            }
        }
        else  // turn off motor
        {
            shooter.setVelocity(0.0);
            shooterState = ShooterState.Off;
        }
    }
    
    public void shootOn (boolean state)
    {
        setShooterOn (state);
///        setIntakeOn (state);

        if (state == false)
        {
            // put down the ball release when done shooting
            setBallReleaseUp (false);
        }
    }

    public void shootAllBalls (boolean state)
    {
        if (state == true)
        {
            if (shootAllBallsState == ShootAllBallsState.Off)
            {
                shootAllBallsState = ShootAllBallsState.StartSpinning;
            }
        }
        else
        {
            // stop immediately
            shootAllBallsState = ShootAllBallsState.Done;
            shootAllBallsDelay = 0.0;
        }
    }
}
