package org.firstinspires.ftc.teamcode.Competition_Code.Auto.Competition.Unused

import com.acmerobotics.roadrunner.ParallelAction
import com.acmerobotics.roadrunner.SequentialAction
import com.acmerobotics.roadrunner.ftc.runBlocking
import com.qualcomm.robotcore.eventloop.opmode.Autonomous
import com.qualcomm.robotcore.eventloop.opmode.Disabled
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode
import org.firstinspires.ftc.teamcode.Competition_Code.AllianceColor
import org.firstinspires.ftc.teamcode.Competition_Code.Auto.AutoPoints
import org.firstinspires.ftc.teamcode.Competition_Code.Auto.AutoController

@Disabled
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