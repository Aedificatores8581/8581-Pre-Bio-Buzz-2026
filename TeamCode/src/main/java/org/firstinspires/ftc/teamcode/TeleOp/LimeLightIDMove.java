package org.firstinspires.ftc.teamcode.TeleOp;

import com.acmerobotics.dashboard.FtcDashboard;
import com.acmerobotics.dashboard.config.Config;
import com.acmerobotics.dashboard.telemetry.MultipleTelemetry;
import com.qualcomm.hardware.limelightvision.LLResult;
import com.qualcomm.hardware.limelightvision.Limelight3A;
import com.qualcomm.hardware.rev.RevHubOrientationOnRobot;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.DcMotorSimple;
import com.qualcomm.robotcore.hardware.IMU;

import org.firstinspires.ftc.robotcore.external.navigation.Pose3D;
import org.firstinspires.ftc.robotcore.external.navigation.YawPitchRollAngles;
import org.firstinspires.ftc.teamcode.Subsystems.DriveTankSubsystem;
import org.firstinspires.ftc.teamcode.Subsystems.LimeLightSubsystem;

@Config
@TeleOp(name="Lime Light ID Move")
public class LimeLightIDMove extends LinearOpMode {

    public DriveTankSubsystem driveTankSubsystem = new DriveTankSubsystem();
    public LimeLightSubsystem limeLightSubsystem = new LimeLightSubsystem();

    public static double tolerance = 3;



    @Override
    public void runOpMode()
    {
        //hardware declaration

        driveTankSubsystem.init(hardwareMap);
        limeLightSubsystem.init(hardwareMap);

        FtcDashboard dashboard = FtcDashboard.getInstance();
        telemetry = new MultipleTelemetry(telemetry, dashboard.getTelemetry());

        driveTankSubsystem.frontRight.setDirection(DcMotorSimple.Direction.REVERSE);
        driveTankSubsystem.backRight.setDirection(DcMotorSimple.Direction.REVERSE);
        driveTankSubsystem.backLeft.setDirection(DcMotorSimple.Direction.REVERSE);



        //control hub orientation

        //CHANGES BETWEEN BOTS
        RevHubOrientationOnRobot revHubOrientationOnRobot = new RevHubOrientationOnRobot(RevHubOrientationOnRobot.LogoFacingDirection.UP, RevHubOrientationOnRobot.UsbFacingDirection.FORWARD);

        limeLightSubsystem.imu.initialize(new IMU.Parameters(revHubOrientationOnRobot));


        //Milli Secs between each telemetry report
        telemetry.setMsTransmissionInterval(11);

        //What pipeline to pull from
        limeLightSubsystem.limelight.pipelineSwitch(0);

        /*
         * Starts polling for data.
         */
        limeLightSubsystem.limelight.start();

        waitForStart();

        while (opModeIsActive()) {

            YawPitchRollAngles orientation = limeLightSubsystem.imu.getRobotYawPitchRollAngles();
            limeLightSubsystem.limelight.updateRobotOrientation(orientation.getYaw());


            LLResult result = limeLightSubsystem.limelight.getLatestResult();
            if (result != null) {
                if (result.isValid()) {
                    Pose3D botpose = result.getBotpose();
                    telemetry.addData("tx", result.getTx());
                    telemetry.addData("ty", result.getTy());
                    telemetry.addData("Botpose", botpose.toString());

                    //Checks for accuracy untested
                    if(result.getTx() > 0 + tolerance /* Max Right Value */) {
                        driveTankSubsystem.strafe(-0.3); //moves left to counter-act this
                    }
                    else if(result.getTx() < 0 - tolerance) {
                        driveTankSubsystem.strafe(0.3);
                    }
                    else  {
                        driveTankSubsystem.stopMove();
                    }
                }
            }



            telemetry.update();
        }
    }
}
