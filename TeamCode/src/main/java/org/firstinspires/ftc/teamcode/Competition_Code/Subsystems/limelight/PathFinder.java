package org.firstinspires.ftc.teamcode.Competition_Code.Subsystems.limelight;

import org.firstinspires.ftc.teamcode.Competition_Code.Utilities.Poses;

import java.util.ArrayList;
import java.util.List;

public class PathFinder {
    public static List<BDResult.Detection> findPath(
        BDResult ballDetections,
        int maxCount,
        Poses robotPose,
        Poses shootingPose
    ) {
        List<BDResult.Detection> path = new ArrayList<>();

        double currentX = robotPose.getX(), currentY = robotPose.getY();

        for (int index = 0; index < maxCount; index++) {
            // TODO: add a bias towards the shooting pose
            // from the beginning

            // if we are the last one, the target is the shooting pose
            if (index == maxCount - 1) {
                currentX = shootingPose.getX();
                currentY = shootingPose.getY();
            }

            // find the distance from every point to the ball
            double testX = currentX;
            double testY = currentY;
            Double[] distances = ballDetections.getDetections().stream()
                    .map(detection -> PathFinder.distanceFrom(testX, testY, detection.getFieldX(), detection.getFieldY()))
                    .toArray(Double[]::new);

            // get closest detection
            BDResult.Detection detection = findClosestDetection(distances, ballDetections);

            // add detection to path
            path.add(detection);

            // now, for the next loop, use the detection's
            // position instead
            currentX = detection.getFieldX();
            currentY = detection.getFieldY();
        }

        return path;
    }

    // helpers
    private static double distanceFrom(double x1, double y1, double x2, double y2) {
        return Math.hypot(x2 - x1, y2 - y1);
    }

    public static BDResult.Detection findClosestDetection(Double[] distances, BDResult ballDetections) {
        if (ballDetections == null || distances.length == 0) {
            return null; // nothing is close
        }

        int minIndex = 0;
        for (int index = 1; index < distances.length; index++) {
            if (distances[index] < distances[minIndex]) {
                minIndex = index;
            }
        }
        return ballDetections.getDetections().get(minIndex);
    }
}
