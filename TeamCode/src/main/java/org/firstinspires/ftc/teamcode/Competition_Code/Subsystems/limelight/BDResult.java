package org.firstinspires.ftc.teamcode.Competition_Code.Subsystems.limelight;

import androidx.annotation.NonNull;

import com.qualcomm.hardware.limelightvision.LLResult;

import org.firstinspires.ftc.teamcode.Competition_Code.Utilities.Poses;

import java.util.ArrayList;
import java.util.List;

public class BDResult {

    private final List<Detection> detections;

    /// This function should only be used internally. Improper
    /// use can cause crashes or errors. This function requires
    /// a valid [LLResult].
    protected BDResult(LLResult llResult, Poses robot) {
        // note: until we fix this valid issue. we can't
        // use this code
        //if (!llResult.isValid())
        //    throw new IllegalArgumentException("Invalid LLResult provided.");

        // get detections from the limelight
        detections = new ArrayList<>();

        double[] pythonOutput = llResult.getPythonOutput();
        if (pythonOutput != null) {
            for (int index = 0; index < 8; index++) {
                double raw = pythonOutput[index];

                // unpack the coordinates
                int signDigit = (int) (raw / 10000000);
                int forward = (int) (raw / 10000);
                int lateral = (int) (raw % 10000);

                if (forward == 999 && lateral == 999) {
                    // no detection present
                    continue;
                }

                // apply sign
                if (signDigit == 1) {
                    lateral = -lateral;
                }

                detections.add(new Detection(
                    forward, lateral, robot
                ));
            }
        }
    }

    /*public void transformToWorld(Poses robot) {
        for (Detection detection : this.detections) {
            detection.toWorldSpace(robot);
        }
    }*/

    public List<Detection> getDetections() {
        return detections;
    }

    public static class Detection {
        private final double llForward;
        private final double llLateral;
        private final double fieldX;
        private final double fieldY;

        protected Detection(int llForward, int llLateral, Poses robot) {
            // save raw limelight values
            this.llForward = llForward;
            this.llLateral = llLateral;

            // convert to field pos

            // step 1 - account for mounting location
            double rbForward = CalibrationAssistant.CAMERA_FORWARD_OFFSET - llForward;
            double rbLateral = CalibrationAssistant.CAMERA_LATERAL_OFFSET + llLateral;

            // step 2 - get robot's rotation
            double heading = robot.getHeading() + (Math.PI / 2); // Test
            double cosH = Math.cos(heading);
            double sinH = Math.sin(heading);

            // step 3 - apply rotation matrix and translate to global field coordinates
            this.fieldX = robot.getX() + (rbForward * cosH + rbLateral * sinH);
            this.fieldY = robot.getY() + (rbForward * sinH - rbLateral * cosH);
        }

        public double getLimelightForward() {
            return llForward;
        }

        public double getLimelightLateral() {
            return llLateral;
        }

        public double getFieldX() {
            return fieldX;
        }

        public double getFieldY() {
            return fieldY;
        }

        @NonNull
        @Override
        public String toString() {
            return this.getFieldX() + ", " + this.getFieldY() + " (" + this.getLimelightForward() + ", " + this.getLimelightLateral() + ")";
        }
    }
}
