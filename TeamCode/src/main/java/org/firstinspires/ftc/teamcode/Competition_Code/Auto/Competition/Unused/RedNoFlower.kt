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
@Autonomous(name = "RedNoFlower", group = "Auto")
class RedNoFlower: LinearOpMode() {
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
                    AutoPoints.Launch1Red.runToExact(),
                    controller.actions.WaitAction(500.0),
                    AutoPoints.GardenStartRed.runToExact(),
                    AutoPoints.GardenEndRed.runToExact(),
                    controller.actions.WaitAction(500.0),
                    AutoPoints.Transition1Red.runToFast(),
                    AutoPoints.Launch2Red.runToExact(),
                    controller.actions.WaitAction(500.0),
                    AutoPoints.EndRed.runToExact(),
                )
            )
        )
    }
}