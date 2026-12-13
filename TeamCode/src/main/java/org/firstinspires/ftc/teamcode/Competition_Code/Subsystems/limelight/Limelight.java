package org.firstinspires.ftc.teamcode.Competition_Code.Subsystems.limelight;

import static org.firstinspires.ftc.teamcode.Competition_Code.Subsystems.limelight.CalibrationAssistant.BLUE_FILTER;
import static org.firstinspires.ftc.teamcode.Competition_Code.Subsystems.limelight.CalibrationAssistant.RED_FILTER;
import static org.firstinspires.ftc.teamcode.Competition_Code.Subsystems.limelight.CalibrationAssistant.UNKNOWN_FILTER;
import static org.firstinspires.ftc.teamcode.Competition_Code.Subsystems.limelight.CalibrationAssistant.YELLOW_FILTER;

import androidx.annotation.Nullable;

import com.qualcomm.hardware.limelightvision.LLResult;
import com.qualcomm.hardware.limelightvision.LLResultTypes;
import com.qualcomm.hardware.limelightvision.Limelight3A;
import com.qualcomm.robotcore.hardware.HardwareMap;
import com.qualcomm.robotcore.hardware.Servo;

import org.firstinspires.ftc.robotcore.external.Telemetry;
import org.firstinspires.ftc.teamcode.Competition_Code.AllianceColor;
import org.firstinspires.ftc.teamcode.Competition_Code.CellPosition;
import org.firstinspires.ftc.teamcode.Competition_Code.Utilities.Poses;

import java.util.Arrays;
import java.util.List;

public class Limelight {
    // constants :)

    public static final List<Integer> RED_CELL_AUDIENCE_APRILTAGS = List.of(
        34, 35, 36, 37
    );
    public static final List<Integer> RED_CELL_AWAY_APRILTAGS = List.of(
        30, 31, 32, 33
    );
    public static final List<Integer> BLUE_CELL_AUDIENCE_APRILTAGS = List.of(
        38, 39, 40, 41
    );
    public static final List<Integer> BLUE_CELL_AWAY_APRILTAGS = List.of(
        42, 43, 44, 45
    );

    Limelight3A limelight;
    Servo limeservo;
    Pipeline currentPipeline = Pipeline.None;

    public Limelight(HardwareMap hardwareMap) {
        // access limelight
        limelight = hardwareMap.get(Limelight3A.class, "limelight");
        limeservo = hardwareMap.get(Servo.class, "limeservo");

        // ensure we know what pipeline is active.
        limelight.pipelineSwitch(currentPipeline.getIndex());
    }

    public void switchPipeline(Pipeline desiredPipeline) {
        // first, stop polling data
        limelight.stop();

        // before continuing, check if we don't want a
        // pipeline active
        if (desiredPipeline == Pipeline.None) {
            return; // done!
        }

        // next, switch the pipeline
        int index = desiredPipeline.getIndex();
        limelight.pipelineSwitch(index);
        limeservo.setPosition(desiredPipeline.getServoPos());
        currentPipeline = desiredPipeline;

        // finally, start polling data
        limelight.start();
    }

    /// @return If the hive we are looking at is raised,
    /// allowing us to shoot.
    public boolean isHiveRaised(AllianceColor allianceColor, CellPosition cellPosition) {
        // first, check current pipeline
        if (currentPipeline == Pipeline.RedApriltag || currentPipeline == Pipeline.BlueApriltag) {
            LLResult result = this.getLatestResult();

            // ensure we can trust the values we receive
            if (result == null)
                return false;

            // what tags do we compare against? the
            // other side!
            List<Integer> referenceTags = getReferenceTags(allianceColor, cellPosition);

            List<LLResultTypes.FiducialResult> tags = result.getFiducialResults();

            // count the tags we see
            int tagsSeen = 0;
            for (LLResultTypes.FiducialResult tag : tags) {
                if (referenceTags.contains(tag.getFiducialId()))
                    tagsSeen++;
            }

            // say yes if we see over half of the tags
            return tagsSeen > (referenceTags.size() / 2);
        } else {
            // not supported by current pipeline. just say
            // we can't shoot :)
            return false;
        }
    }

    @Nullable
    public BDResult getBallDetectorResults(Poses robot) {
        // doesn't work without the BallDetector pipeline
        if (currentPipeline != Pipeline.BallDetector)
            return null;

        // process the latest results into a BDResult
        // we can't rely on LLResult being "valid"
        // because we use custom code. just check to
        // see if it is the right pipeline
        LLResult result = limelight.getLatestResult();
        if (result != null && result.getPipelineIndex() != currentPipeline.getIndex())
            return null;

        return new BDResult(result, robot);
    }

    public void setBallDetectorInputs(
        @Nullable BallDetectorInput one,
        @Nullable BallDetectorInput two
    ) {
        if (currentPipeline != Pipeline.BallDetector)
            return;

        double[] inputs = new double[8];

        if (one != null) {
            double[] inputOne = one.getRawValue();
            System.arraycopy(inputOne, 0, inputs, 0, 4);
        }

        if (two != null) {
            double[] inputTwo = two.getRawValue();
            System.arraycopy(inputTwo, 0, inputs, 4, 4);
        }

        limelight.updatePythonInputs(inputs);
    }

    public void startDetecting(
        @Nullable BallDetectorInput one,
        @Nullable BallDetectorInput two
    ) {
        switchPipeline(Pipeline.BallDetector);
        setBallDetectorInputs(one, two);
    }

    /// Stop detecting and polling events
    public void idle() {
        currentPipeline = Pipeline.None;
        limelight.pipelineSwitch(currentPipeline.getIndex());
        limelight.stop();
    }

    private static List<Integer> getReferenceTags(AllianceColor allianceColor, CellPosition cellPosition) {
        List<Integer> referenceTags = null;
        switch (cellPosition) {
            case Audience:
                if (allianceColor == AllianceColor.Red)
                    referenceTags = RED_CELL_AWAY_APRILTAGS;
                else
                    referenceTags = BLUE_CELL_AWAY_APRILTAGS;
                break;
            case Away:
                if (allianceColor == AllianceColor.Red)
                    referenceTags = RED_CELL_AUDIENCE_APRILTAGS;
                else
                    referenceTags = BLUE_CELL_AUDIENCE_APRILTAGS;
                break;
        }
        return referenceTags;
    }

    /// Get the latest result from the Limelight. Internally,
    /// it filters out bad results that aren't valid, or were
    /// from an old pipeline
    @Nullable
    private LLResult getLatestResult() {
        // thanks to
        // https://irp.cdn-website.com/3a1d1852/files/uploaded/TRC_Limelight_Guide_BIOBUZZ.pdf

        LLResult result = limelight.getLatestResult();
        // ignore the frame or two that still come from the previous pipeline
        if (result == null || !result.isValid() || result.getPipelineIndex() != currentPipeline.getIndex()) return null;
        return result;
    }

    public void printDebugInfo(Telemetry telemetry) {
        telemetry.addData("Current Pipeline: ", currentPipeline);
        telemetry.addData("Latest result okay? ", limelight.getLatestResult().isValid());
        telemetry.addData("LLPython output: ", Arrays.toString(limelight.getLatestResult().getPythonOutput()));
    }

    public enum Pipeline {
        None,
        BallDetector,
        RedApriltag,
        BlueApriltag;

        public int getIndex() {
            switch (this) {
                case None:
                    return 9; // not possible
                case BallDetector:
                    return 0;
                case RedApriltag:
                    return 1;
                case BlueApriltag:
                    return 2;
            }

            return -1;
        }

        public float getServoPos() {
            switch (this) {
                case BallDetector:
                    return 0.08f;
                case RedApriltag:
                    return 1;
                case BlueApriltag:
                    return 2;
                default:
                    return 0.8f;
            }
        }
    }

    public enum BallDetectorInput {
        BlueBall,
        RedBall,
        YellowBall;

        public double[] getRawValue() {
            switch (this) {
                case BlueBall:
                    return BLUE_FILTER;
                case RedBall:
                    return RED_FILTER;
                case YellowBall:
                    return YELLOW_FILTER;
                default:
                    // just return a default value to ensure
                    // we don't break anything
                    return UNKNOWN_FILTER;
            }
        }
    }
}
