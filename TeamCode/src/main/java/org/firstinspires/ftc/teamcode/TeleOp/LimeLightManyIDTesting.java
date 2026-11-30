package org.firstinspires.ftc.teamcode.TeleOp;

import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;

import org.firstinspires.ftc.teamcode.Subsystems.LimeLightSubsystem;

public class LimeLightManyIDTesting extends LinearOpMode {

    public int pipeCount = 0;

    @Override
    public void runOpMode() {
        LimeLightSubsystem limeLightSubsystem = new LimeLightSubsystem();
        limeLightSubsystem.init(hardwareMap);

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

        //Switching to selected pipeline
        limeLightSubsystem.limelight.pipelineSwitch(pipeCount);

        waitForStart();




    }
}
