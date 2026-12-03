package org.firstinspires.ftc.teamcode.Competition_Code.Auto.Competition.Used

import com.acmerobotics.dashboard.FtcDashboard
import com.acmerobotics.dashboard.telemetry.TelemetryPacket
import com.acmerobotics.roadrunner.Action
import com.acmerobotics.roadrunner.ParallelAction
import com.acmerobotics.roadrunner.SequentialAction
import com.acmerobotics.roadrunner.ftc.runBlocking
import com.qualcomm.robotcore.eventloop.opmode.Autonomous
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode
import org.firstinspires.ftc.teamcode.Competition_Code.Actions.NewActions
import org.firstinspires.ftc.teamcode.Competition_Code.AllianceColor
import org.firstinspires.ftc.teamcode.Competition_Code.Auto.AutoGlobals
import org.firstinspires.ftc.teamcode.Competition_Code.Auto.AutoPoints
import org.firstinspires.ftc.teamcode.Competition_Code.Auto.RunToExactForever
import org.firstinspires.ftc.teamcode.Competition_Code.Auto.refactoring_v2.AutoController
import org.firstinspires.ftc.teamcode.Competition_Code.PinpointLocalizer.Localizer
import org.firstinspires.ftc.teamcode.Competition_Code.Subsystems.Drivetrain
import org.firstinspires.ftc.teamcode.Competition_Code.Utilities.Poses

@Autonomous(name = "MoveBlue", group = "Auto")
class MoveBlue: LinearOpMode() {
    override fun runOpMode() {
        val controller = AutoController(
            this,
            AutoPoints.Start3Blue.pose,
            AllianceColor.Blue
        )

        // wait for the controller
        waitForStart()

        // tell the controller we are starting autonomous
        controller.startAutonomous()

        // actually run our auto
        runBlocking(
            ParallelAction(
                controller.genericDriveAction(),
                SequentialAction(
                    AutoPoints.EndBlue.runToExact(),
                )
            )
        )

    }
}