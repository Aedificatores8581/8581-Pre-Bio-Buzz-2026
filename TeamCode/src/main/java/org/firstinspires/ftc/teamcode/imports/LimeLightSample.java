package org.firstinspires.ftc.teamcode.imports;

import com.qualcomm.hardware.limelightvision.LLResult;
import com.qualcomm.hardware.limelightvision.Limelight3A;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import org.firstinspires.ftc.robotcore.external.navigation.Pose3D;

public class LimeLightSample extends LinearOpMode {

    private Limelight3A limelight;

    @Override
    public void runOpMode()
    {
        //hardware decleration
        limelight = hardwareMap.get(Limelight3A.class, "limelight");

        //Milli Secs between each telemetry report
        telemetry.setMsTransmissionInterval(11);

        //What pipeline to pull from
        limelight.pipelineSwitch(0);

        /*
         * Starts polling for data.
         */
        limelight.start();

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
        }
    }
}