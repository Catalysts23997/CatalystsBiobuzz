package org.firstinspires.ftc.teamcode.Competition_Code.Subsystems.limelight;

import androidx.annotation.NonNull;

import com.qualcomm.hardware.limelightvision.LLResult;

import org.firstinspires.ftc.teamcode.Competition_Code.AllianceColor;
import org.firstinspires.ftc.teamcode.Competition_Code.Utilities.Poses;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public class BDResult {

    private List<Detection> detections;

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
                int forward = (int) ((raw / 10000) % 1000);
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

    public void filterForAlliance(AllianceColor allianceColor) {
        this.detections = this.detections.stream()
                .filter(detection -> {
                    // discard invalid points
                    if (!detection.isPositionValid()) {
                        return false;
                    }

                    // filter by alliance
                    switch (allianceColor) {
                        case Blue:
                            return detection.fieldX > 0;
                        case Red:
                            return detection.fieldX < 0;
                        default:
                            return true;
                    }
                })
                .collect(Collectors.toList());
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

            // 1 - define some variables!
            // robot position
            double robotFieldX = robot.getX();
            double robotFieldY = robot.getY();

            // heading in radians (0 = +Y, positive = clockwise)
            double heading = robot.getHeading();
            double cosH = Math.cos(heading);
            double sinH = Math.sin(heading);

            // 2 - account for limelight mounting offset in robot-local frame and its global field position
            double camForwardOffset = CalibrationAssistant.CAMERA_FORWARD_OFFSET;
            double camRightOffset = CalibrationAssistant.CAMERA_LATERAL_OFFSET; // + = robot right

            double limelightFieldX = robotFieldX + (camForwardOffset * sinH + camRightOffset * cosH);
            double limelightFieldY = robotFieldY + (camForwardOffset * cosH - camRightOffset * sinH);

            // 3 - detection offset from the limelight rotated into global field coordinates
            // camera looks opposite to robot forward (-llForward along robot forward axis)
            double llLocalForward = -llForward;
            double llLocalRight = -llLateral; // + = robot right

            double dxFromLimelight = llLocalForward * sinH + llLocalRight * cosH;
            double dyFromLimelight = llLocalForward * cosH - llLocalRight * sinH;

            // 4 - final detection position in global field coordinates
            this.fieldX = limelightFieldX + dxFromLimelight;
            this.fieldY = limelightFieldY + dyFromLimelight;
        }

        public boolean isPositionValid() {
            // first, if it is outside the field, it is not valid
            boolean outsideField =
                this.fieldX > 63 || this.fieldX < -63 ||
                this.fieldY > 63 || this.fieldY < -63;

            if (outsideField) {
                return false;
            }

            // second, if it is too close to the hives, don't
            // consider it valid
            boolean insideHiveZone =
                this.fieldX > -35 && this.fieldX < 35 &&
                this.fieldY > -30 && this.fieldY < 30;

            if (insideHiveZone) {
                return false;
            }

            // if every other check passes, it is valid
            return true;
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
