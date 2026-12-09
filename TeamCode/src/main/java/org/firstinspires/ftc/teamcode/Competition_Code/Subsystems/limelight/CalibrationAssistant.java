package org.firstinspires.ftc.teamcode.Competition_Code.Subsystems.limelight;

public class CalibrationAssistant {

    // color
    public static final double[] BLUE_FILTER = new double[] { 0.0, 0.0, 0.0, 0.0 };
    public static final double[] RED_FILTER = new double[] { 0.0, 0.0, 0.0, 0.0 };
    public static final double[] YELLOW_FILTER = new double[] { 0.0, 0.0, 0.0, 0.0 };
    public static final double[] UNKNOWN_FILTER = new double[] { 999.0, 999.0, 999.0, 999.0 };

    // position
    /// How far the Limelight is from the center of the robot.
    /// Positive = forwards.
    /// Negative = backwards.
    public static final double CAMERA_FORWARD_OFFSET = -5.55;
    /// How far the Limelight is from the center of the robot.
    /// Positive = right.
    /// Negative = left.
    public static final double CAMERA_LATERAL_OFFSET = 0.0; // 3.5

}
