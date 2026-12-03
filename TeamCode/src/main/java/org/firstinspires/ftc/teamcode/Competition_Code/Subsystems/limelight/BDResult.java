package org.firstinspires.ftc.teamcode.Competition_Code.Subsystems.limelight;

import com.qualcomm.hardware.limelightvision.LLResult;

import org.firstinspires.ftc.teamcode.Competition_Code.Utilities.Poses;

import java.util.ArrayList;
import java.util.List;

public class BDResult {

    private final List<Detection> detections;

    /// This function should only be used internally. Improper
    /// use can cause crashes or errors. This function requires
    /// a valid [LLResult].
    protected BDResult(LLResult llResult) {
        if (!llResult.isValid())
            throw new IllegalArgumentException("Invalid LLResult provided.");

        // get detections from the limelight
        detections = new ArrayList<>();

        double[] pythonOutput = llResult.getPythonOutput();
        if (pythonOutput != null) {
            for (double raw : pythonOutput) {
                // unpack the coordinates
                int x = (int) (raw / 10000);
                int y = (int) (raw % 10000);

                detections.add(new Detection(x, y, true));
            }
        }
    }

    public void transformToWorld(Poses robot) {
        for (Detection detection : this.detections) {
            detection.toWorldSpace(robot);
        }
    }

    public List<Detection> getDetections() {
        return detections;
    }

    public static class Detection {
        private int x;
        private int y;
        private boolean isRelative;

        protected Detection(int x, int y, boolean isRelative) {
            this.x = x;
            this.y = y;
            this.isRelative = isRelative;
        }

        public void toWorldSpace(Poses robot) {
            // if we are already in world space, do nothing!
            if (!isRelative)
                return;

            // TODO: do some fancy maths to translate these coordinates

            this.isRelative = false;
        }

        public int getX() {
            return x;
        }

        public int getY() {
            return y;
        }

        public boolean isRelative() {
            return isRelative;
        }
    }
}
