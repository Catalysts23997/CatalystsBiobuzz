package org.firstinspires.ftc.teamcode.Competition_Code.Actions;

import androidx.annotation.NonNull;

import com.acmerobotics.dashboard.telemetry.TelemetryPacket;
import com.acmerobotics.roadrunner.Action;
import com.acmerobotics.roadrunner.SequentialAction;

import org.firstinspires.ftc.teamcode.Competition_Code.AllianceColor;
import org.firstinspires.ftc.teamcode.Competition_Code.Auto.AutoController;
import org.firstinspires.ftc.teamcode.Competition_Code.Auto.AutoGlobals;
import org.firstinspires.ftc.teamcode.Competition_Code.Auto.AutoPoints;
import org.firstinspires.ftc.teamcode.Competition_Code.Auto.SetDriveTarget;
import org.firstinspires.ftc.teamcode.Competition_Code.Subsystems.limelight.BDResult;
import org.firstinspires.ftc.teamcode.Competition_Code.Subsystems.limelight.Limelight;
import org.firstinspires.ftc.teamcode.Competition_Code.Subsystems.limelight.PathFinder;
import org.firstinspires.ftc.teamcode.Competition_Code.Utilities.Angles;
import org.firstinspires.ftc.teamcode.Competition_Code.Utilities.Poses;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

public class LimelightActions {

    private final Limelight limelight;

    public LimelightActions(Limelight limelight) {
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

    public Action StartDetecting(
        @Nullable Limelight.BallDetectorInput one,
        @Nullable Limelight.BallDetectorInput two
    ) {
        return new Action() {
            @Override
            public boolean run(@NonNull TelemetryPacket packet) {
                limelight.startDetecting(one, two);

                // only run once
                return false;
            }
        };
    }

    public Action GetDetectorResults(
        @NonNull Poses robotPose
    ) {
        return new Action() {
            @Override
            public boolean run(@NonNull TelemetryPacket packet) {
                LLGlobals.latestBDResult = limelight.getBallDetectorResults(robotPose);

                // only run once
                return false;
            }
        };
    }

    public Action RunPathFinder(
        int maxCount,
        @NonNull Poses robotPose,
        @NonNull Poses shootingPose
    ) {
        return new Action() {
            @Override
            public boolean run(@NonNull TelemetryPacket packet) {
                if (LLGlobals.latestBDResult != null) {
                    PathFinder.findPath(
                        LLGlobals.latestBDResult,
                        maxCount,
                        robotPose,
                        shootingPose
                    );
                }

                // only run once
                return false;
            }
        };
    }

    public Action DriveToDetections(
        double driveSpeed,
        double driveMaxTime,
        @NonNull Poses robotPose
    ) {
        if (LLGlobals.pathFinderResult == null) {
            // blank if we don't have any path to drive
            return packet -> false;
        } else {
            // return sequential action
            List<Action> actions = new ArrayList<>();

            for (int index = 0; index < LLGlobals.pathFinderResult.size(); index++) {
                BDResult.Detection current = LLGlobals.pathFinderResult.get(index);

                BDResult.Detection previous = null;
                if (index != 0)
                    previous = LLGlobals.pathFinderResult.get(index - 1);

                if (previous == null) {
                    // first drive target. use the robot's current pose as the start
                    actions.add(
                        new SetDriveTarget(
                            new Poses(
                                current.getFieldX(),
                                current.getFieldY(),
                                driveAngleToPose(robotPose.getX(), robotPose.getY(), current.getFieldX(), current.getFieldY())
                            ),
                            driveSpeed,
                            driveMaxTime,
                            1.0, // we need to be close
                            5.0
                        )
                    );
                } else {
                    // every other target. use previous angle as start
                    actions.add(
                        new SetDriveTarget(
                            new Poses(
                                current.getFieldX(),
                                current.getFieldY(),
                                driveAngleToPose(previous.getFieldX(), previous.getFieldY(), current.getFieldX(), current.getFieldY())
                            ),
                            driveSpeed,
                            driveMaxTime,
                            1.0, // we need to be close
                            5.0
                        )
                    );
                }
            }

            return new SequentialAction(actions);
        }
    }

    public Action ResetLLGlobals() {
        return new Action() {
            @Override
            public boolean run(@NonNull TelemetryPacket packet) {
                LLGlobals.latestBDResult = null;
                LLGlobals.pathFinderResult = null;

                // only run once
                return false;
            }
        };
    }

    public Action DefaultLimelightAuto(
        AllianceColor allianceColor,
        AutoController controller,
        @Nullable Limelight.BallDetectorInput one,
        @Nullable Limelight.BallDetectorInput two,
        int maxBallCount
    ) {
        AutoPoints watchPoint = AutoPoints.LLWatchBlue;
        if (allianceColor == AllianceColor.Red)
            watchPoint = AutoPoints.LLWatchRed;

        // TODO: check if these are right
        AutoPoints shootPoint = AutoPoints.Launch1Blue;
        if (allianceColor == AllianceColor.Red)
            shootPoint = AutoPoints.Launch1Red;

        return new SequentialAction(
            // tell limelight to start detecting
            ResetLLGlobals(),
            StartDetecting(one, two),

            // drive to watch point
            watchPoint.runToExact(),

            // wait a bit to stabilize
            controller.actions.WaitAction(200),

            // capture all the ball it sees and path find
            GetDetectorResults(AutoGlobals.locationOfRobot),
            RunPathFinder(maxBallCount, AutoGlobals.locationOfRobot, shootPoint.pose),

            // run path
            DriveToDetections(1.0, 5.0, AutoGlobals.locationOfRobot),

            // drive to shoot position and shoot
            controller.actions.StartShooter,
            shootPoint.runToExact(),
            controller.actions.Shoot()
        );
    }

    private static double driveAngleToPose(double currentX, double currentY, double targetX, double targetY) {
        double dx = targetX - currentX;
        double dy = targetY - currentY;
        return Angles.wrap(Math.atan2(dy, dx) + Math.PI);
    }

    public static class LLGlobals {
        public static BDResult latestBDResult;
        public static List<BDResult.Detection> pathFinderResult;
    }
}
