package org.firstinspires.ftc.teamcode.TeleOp;

import com.acmerobotics.dashboard.FtcDashboard;
import com.acmerobotics.dashboard.telemetry.MultipleTelemetry;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;

import org.firstinspires.ftc.teamcode.Subsystems.LimeLightSubsystem;

@TeleOp(name = "Lime Light Multiple ID Test", group = "Tests")
public class LimeLightManyIDTesting extends LinearOpMode {

    public int pipeCount = 0;

    @Override
    public void runOpMode() {
        LimeLightSubsystem limeLightSubsystem = new LimeLightSubsystem();
        limeLightSubsystem.init(hardwareMap);

        FtcDashboard dashboard = FtcDashboard.getInstance();
        telemetry = new MultipleTelemetry(telemetry, dashboard.getTelemetry());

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

            telemetry.addData("Testing : ","Place Holder");
            telemetry.update();

        //Switching to selected pipeline
        limeLightSubsystem.limelight.pipelineSwitch(pipeCount);

        waitForStart();




    }
}
