package org.firstinspires.ftc.teamcode.Competition_Code.Auto.Competition.Unused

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

@Autonomous(name = "Red2Tip", group = "Auto")
class Red2Tip: LinearOpMode() {
    override fun runOpMode() {
        // create new auto controller
        val controller = AutoController(
            this,
            AutoPoints.Start1Red.pose,
            AllianceColor.Red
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
                    controller.actions.StartShooter,
                    AutoPoints.Launch1Red.runToExact(),
                    controller.actions.Shoot(),
                    AutoPoints.GardenStartRed.runToExact(),
                    controller.actions.StartIntake,
                    AutoPoints.GardenEndRed.runToExact(),
                    controller.actions.WaitAction(1000.0),
                    AutoPoints.Launch1Red.runToExact(),
                    controller.actions.Shoot(),
                    AutoPoints.MidRed.runToExact(),
                    AutoPoints.EndRed.runToExact(),
                )
            )
        )
    }
}