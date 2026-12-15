package org.firstinspires.ftc.teamcode.TeleOp;
//Works for current bot

import com.acmerobotics.dashboard.FtcDashboard;
import com.acmerobotics.dashboard.config.Config;
import com.acmerobotics.dashboard.telemetry.MultipleTelemetry;
import com.qualcomm.hardware.limelightvision.LLResult;
import com.qualcomm.hardware.rev.RevHubOrientationOnRobot;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.IMU;

import org.firstinspires.ftc.robotcore.external.navigation.Pose3D;
import org.firstinspires.ftc.robotcore.external.navigation.YawPitchRollAngles;
import org.firstinspires.ftc.teamcode.Subsystems.DriveTankSubsystem;
import org.firstinspires.ftc.teamcode.Subsystems.FlyWheelSubsystem;
import org.firstinspires.ftc.teamcode.Subsystems.IntakeSubsystem;
import org.firstinspires.ftc.teamcode.Subsystems.LimeLightSubsystem;
import org.firstinspires.ftc.teamcode.Subsystems.TransferSubsystem;

@Config
@TeleOp(name="AllFunctions", group="MAIN")
public class AllFunctions extends LinearOpMode {

    public static double turningSpeed = 0.5;

    public LimeLightSubsystem limeLightSubsystem = new LimeLightSubsystem();

    public static double tolerance = 3;

    //TOGGLE FOR AUTO AIM AND MAKE IT SHUT
    //UNTESTED!!!
    public static boolean autoAim = false;

    public int pipeCount = 0;

    @Override
    public void runOpMode()  {

        //Subsystems
        FlyWheelSubsystem flyWheelSubsystem = new FlyWheelSubsystem();
        IntakeSubsystem intakeSubsystem = new IntakeSubsystem();
        DriveTankSubsystem driveTankSubsystem = new DriveTankSubsystem();
        TransferSubsystem transferSubsystem = new TransferSubsystem();



        FtcDashboard dashboard = FtcDashboard.getInstance();
        telemetry = new MultipleTelemetry(telemetry, dashboard.getTelemetry());

        //init
        flyWheelSubsystem.init(hardwareMap);
        intakeSubsystem.init(hardwareMap);
        driveTankSubsystem.init(hardwareMap);
        transferSubsystem.init(hardwareMap);
        limeLightSubsystem.init(hardwareMap);


        RevHubOrientationOnRobot revHubOrientationOnRobot = new RevHubOrientationOnRobot(RevHubOrientationOnRobot.LogoFacingDirection.UP, RevHubOrientationOnRobot.UsbFacingDirection.FORWARD);

        limeLightSubsystem.imu.initialize(new IMU.Parameters(revHubOrientationOnRobot));


        //Milli Secs between each telemetry report
        telemetry.setMsTransmissionInterval(11);

        while (!isStarted() && !isStopRequested()) {
            if(gamepad1.dpadUpWasPressed() && pipeCount <= 9) {
                pipeCount += 1;
            }
            else if(gamepad1.dpadDownWasPressed() && pipeCount >= 1) {
                pipeCount -= 1;
            }

            telemetry.addData("Selected Pipe Line", pipeCount);
            telemetry.update();
        }

        limeLightSubsystem.limelight.pipelineSwitch(pipeCount);

        //What pipeline to pull from
        //limeLightSubsystem.limelight.pipelineSwitch(0);

        /*
         * Starts polling for data.
         */

        limeLightSubsystem.limelight.start();


        waitForStart();





        while (opModeIsActive())
        {
            //set PIDF
            flyWheelSubsystem.setPIDF();

            if(gamepad1.left_trigger_pressed) {
                autoAim = true;
            }
            else if(gamepad1.right_trigger_pressed) {
                autoAim = false;
            }

            // DRIVE CODE

            // Mecanum drive is controlled with three axes: drive (front-and-back),
            // strafe (left-and-right), and twist (rotating the whole chassis).
            double drive = gamepad1.left_stick_y * -1;
            double strafe = gamepad1.left_stick_x;
            double twist = gamepad1.right_stick_x  * turningSpeed; //FLIPPING

            /*
             * If we had a gyro and wanted to do field-oriented control, here
             * is where we would implement it.
             *
             * The idea is fairly simple; we have a robot-oriented Cartesian (x,y)
             * coordinate (strafe, drive), and we just rotate it by the gyro
             * reading minus the offset that we read in the init() method.
             * Some rough pseudocode demonstrating:
             *
             * if Field Oriented Control:
             *     get gyro heading
             *     subtract initial offset from heading
             *     convert heading to radians (if necessary)
             *     new strafe = strafe * cos(heading) - drive * sin(heading)
             *     new drive  = strafe * sin(heading) + drive * cos(heading)
             *
             * If you want more understanding on where these rotation formulas come
             * from, refer to
             * https://en.wikipedia.org/wiki/Rotation_(mathematics)#Two_dimensions
             */

            // You may need to multiply some of these by -1 to invert direction of
            // the motor.  This is not an issue with the calculations themselves.
            double[] speeds = {
                    (drive + strafe + twist),
                    (drive - strafe - twist),
                    (drive - strafe + twist),
                    (drive + strafe - twist)
            };

            // Because we are adding vectors and motors only take values between
            // [-1,1] we may need to normalize them.

            // Loop through all values in the speeds[] array and find the greatest
            // *magnitude*.  Not the greatest velocity.
            double max = Math.abs(speeds[0]);
            for (int i = 0; i < speeds.length; i++) {
                if (max < Math.abs(speeds[i])) max = Math.abs(speeds[i]);
            }

            // If and only if the maximum is outside of the range we want it to be,
            // normalize all the other speeds based on the given speed value.
            if (max > 1) {
                for (int i = 0; i < speeds.length; i++) speeds[i] /= max;
            }

            if(!autoAim) {
                // apply the calculated values to the motors.
                driveTankSubsystem.frontLeft.setPower(speeds[0]);
                driveTankSubsystem.frontRight.setPower(speeds[1]);
                driveTankSubsystem.backLeft.setPower(speeds[2]);
                driveTankSubsystem.backRight.setPower(speeds[3]);
            }

            //LIME LIGHT CODE
            YawPitchRollAngles orientation = limeLightSubsystem.imu.getRobotYawPitchRollAngles();
            limeLightSubsystem.limelight.updateRobotOrientation(orientation.getYaw());


            LLResult result = limeLightSubsystem.limelight.getLatestResult();
            if (result != null) {
                if (result.isValid()) {
                    Pose3D botpose = result.getBotpose();
                    telemetry.addData("tx", result.getTx());
                    telemetry.addData("ty", result.getTy());
                    telemetry.addData("Botpose", botpose.toString());

                    if (autoAim) {

                        //Checks for accuracy untested
                        if (result.getTx() > 0 + tolerance /* Max Right Value */) {
                            driveTankSubsystem.strafe(-0.3); //moves left to counter-act this
                        } else if (result.getTx() < 0 - tolerance) {
                            driveTankSubsystem.strafe(0.3);

                            //Could be changed to turning or not for the turret
                        } else {
                            driveTankSubsystem.stopMove();
                        }
                    }
                }
            }

            //INTAKE CHECK
            if(gamepad1.dpadUpWasPressed())
            {
                intakeSubsystem.runForward(0.6);
            }
            if(gamepad1.dpadDownWasPressed())
            {
                intakeSubsystem.runBackward(0.8);
            }
            if(gamepad1.dpadLeftWasPressed())
            {
                intakeSubsystem.stop();
            }

            //FLYWHEEL

            if(gamepad1.aWasPressed())
            {
                flyWheelSubsystem.runToVelocity();
            }

            if(gamepad1.bWasPressed())
            {
                flyWheelSubsystem.runToZero();
            }

            //TRANSFER

            if(gamepad1.right_bumper)
            {
                transferSubsystem.runIn(0.5);
            }
            else if(gamepad1.left_bumper) {
                transferSubsystem.runOut(0.5);
            }
            else
            {
                transferSubsystem.stop();
            }



            //TELEMETRY

            telemetry.addData("FlyWheel Velocity: ", flyWheelSubsystem.flyWheel.getVelocity());
            telemetry.addData("Intake Power: ", intakeSubsystem.intake.getPower());
            telemetry.addData("AUTO-AIM: ", autoAim);
            telemetry.update();


        }

    }
}
