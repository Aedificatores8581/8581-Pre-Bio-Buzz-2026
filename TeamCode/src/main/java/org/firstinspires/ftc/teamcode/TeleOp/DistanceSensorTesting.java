package org.firstinspires.ftc.teamcode.TeleOp;

import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.DistanceSensor;

import org.firstinspires.ftc.robotcore.external.navigation.DistanceUnit;
import org.firstinspires.ftc.teamcode.Subsystems.SensorsSubsystem;

@TeleOp(name = "Distance Sensor Testing")
public class DistanceSensorTesting extends LinearOpMode {


  //  public DistanceSensor distanceSensor;
    public boolean spin = false;

    @Override
    public void runOpMode() {

        SensorsSubsystem sensorsSubsystem = new SensorsSubsystem();

        sensorsSubsystem.init(hardwareMap);

        //distanceSensor = hardwareMap.get(DistanceSensor.class, "DistanceSensor"); //Not Real Name

        waitForStart();

        while(opModeIsActive()) {

            telemetry.addData("Distance :", sensorsSubsystem.distanceSensor.getDistance(DistanceUnit.INCH));
            telemetry.addData("Spinning? :", spin);


            if(sensorsSubsystem.distanceSensor.getDistance(DistanceUnit.INCH) >= 3 /* distance when more than it moves*/)  {
                    spin = true;
            }
            else {
                spin = false;
            }

            telemetry.update();

        }


    }
}
