package org.firstinspires.ftc.teamcode.Competition_Code.Actions;

import androidx.annotation.NonNull;

import com.acmerobotics.dashboard.telemetry.TelemetryPacket;
import com.acmerobotics.roadrunner.Action;
import com.qualcomm.robotcore.util.ElapsedTime;

import org.firstinspires.ftc.robotcore.external.Telemetry;
import org.firstinspires.ftc.teamcode.Competition_Code.Subsystems.limelight.Limelight;

public class LimelightActions {

    private final Telemetry telemetry;
    private final Limelight limelight;

    public LimelightActions(Telemetry telemetry, Limelight limelight) {
        this.telemetry = telemetry;
        this.limelight = limelight;
    }

    // basic building blocks
    public Action Idle() {

        return new Action() {
            @Override
            public boolean run(@NonNull TelemetryPacket packet) {
                // initialize timer on first run
                limelight.idle();

                // only run once
                return false;
            }
        };
    }

}
