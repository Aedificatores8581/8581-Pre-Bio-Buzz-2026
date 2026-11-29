package org.firstinspires.ftc.teamcode.imports;

import com.qualcomm.hardware.limelightvision.LLResult;
import com.qualcomm.hardware.limelightvision.Limelight3A;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;

import org.firstinspires.ftc.robotcore.external.navigation.Pose3D;

@TeleOp(name="LimeLightSample")
public class LimeLightSample extends LinearOpMode {

    //THIS DO NOT USE THE LIMELIGHT SUBSYSTEM

    private Limelight3A limelight;

    @Override
    public void runOpMode()
    {
        //hardware declaration
        limelight = hardwareMap.get(Limelight3A.class, "LimeLight");

        //Milli Secs between each telemetry report
        telemetry.setMsTransmissionInterval(11);

        //What pipeline to pull from
        limelight.pipelineSwitch(0);

        /*
         * Starts polling for data.
         */
        limelight.start();

        waitForStart();

        while (opModeIsActive()) {
            LLResult result = limelight.getLatestResult();
            if (result != null) {
                if (result.isValid()) {
                    Pose3D botpose = result.getBotpose();
                    telemetry.addData("tx", result.getTx());
                    telemetry.addData("ty", result.getTy());
                    telemetry.addData("Botpose", botpose.toString());
                }
            }

            telemetry.update();
        }
    }
}