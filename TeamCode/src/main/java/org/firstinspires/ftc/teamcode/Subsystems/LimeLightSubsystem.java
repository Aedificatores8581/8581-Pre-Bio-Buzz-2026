package org.firstinspires.ftc.teamcode.Subsystems;

import com.qualcomm.hardware.limelightvision.Limelight3A;
import com.qualcomm.robotcore.hardware.HardwareMap;
import com.qualcomm.robotcore.hardware.IMU;

public class LimeLightSubsystem {

    public Limelight3A limelight;
    public IMU imu;

    public void init(HardwareMap hwMap) {
        limelight = hwMap.get(Limelight3A.class, "LimeLight");
        imu = hwMap.get(IMU.class, "imu");
        limelight.pipelineSwitch(0);
    }
}
