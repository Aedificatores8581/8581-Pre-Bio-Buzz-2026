package org.firstinspires.ftc.teamcode.Subsystems;

import com.qualcomm.robotcore.hardware.DistanceSensor;
import com.qualcomm.robotcore.hardware.HardwareMap;

public class SensorsSubsystem {

    public DistanceSensor distanceSensor;

    public void init(HardwareMap hwMap) {

        distanceSensor = hwMap.get(DistanceSensor.class, "Name"); //CHANGE NAME
    }
}
