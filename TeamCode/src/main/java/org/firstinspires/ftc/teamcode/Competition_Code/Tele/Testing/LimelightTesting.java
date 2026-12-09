package org.firstinspires.ftc.teamcode.Competition_Code.Tele.Testing;

import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;

import org.firstinspires.ftc.teamcode.Competition_Code.AllianceColor;
import org.firstinspires.ftc.teamcode.Competition_Code.Subsystems.limelight.BDResult;
import org.firstinspires.ftc.teamcode.Competition_Code.Subsystems.limelight.Limelight;
import org.firstinspires.ftc.teamcode.Competition_Code.CellPosition;
import org.firstinspires.ftc.teamcode.Competition_Code.Utilities.Poses;

@TeleOp(name = "LimelightTesting", group = "Linear OpMode")
public class LimelightTesting extends LinearOpMode {
    @Override
    public void runOpMode() throws InterruptedException {
        Limelight limelight = new Limelight(hardwareMap);

        waitForStart();

        limelight.startDetecting(
            Limelight.BallDetectorInput.BlueBall,
            null
        );
        //limelight.switchPipeline(Limelight.Pipeline.BallDetector);

        while (opModeIsActive()) {
            /*telemetry.addData("Is Hive Raised?", limelight.isHiveRaised(
                AllianceColor.Red, CellPosition.Audience
            ));*/

            BDResult result = limelight.getBallDetectorResults(new Poses(-8.8, 20, -0.6632251157578453));
            if (result != null) {
                // transform all detections to robot space
                /*result.transformToWorld(
                    new Poses(0, 18 + 5.5, 0)
                );*/

                // print detections
                for (BDResult.Detection detection: result.getDetections()) {
                    telemetry.addLine("Detection: " + detection.toString());
                }
            } else {
                telemetry.addLine("No results from Limelight.");
            }

            limelight.printDebugInfo(telemetry);

            telemetry.update();
        }
    }
}
