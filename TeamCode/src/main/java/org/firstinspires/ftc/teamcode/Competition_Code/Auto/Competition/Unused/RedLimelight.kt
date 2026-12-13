package org.firstinspires.ftc.teamcode.Competition_Code.Auto.Competition.Unused

import com.acmerobotics.roadrunner.ParallelAction
import com.acmerobotics.roadrunner.SequentialAction
import com.acmerobotics.roadrunner.ftc.runBlocking
import com.qualcomm.robotcore.eventloop.opmode.Autonomous
import com.qualcomm.robotcore.eventloop.opmode.Disabled
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode
import org.firstinspires.ftc.teamcode.Competition_Code.AllianceColor
import org.firstinspires.ftc.teamcode.Competition_Code.Auto.AutoController
import org.firstinspires.ftc.teamcode.Competition_Code.Auto.AutoPoints

@Disabled
@Autonomous(name = "RedLimelight", group = "Auto")
class RedLimelight: LinearOpMode() {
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
                    /*controller.actions.StartShooter,
                    AutoPoints.Launch1Red.runToExact(),
                    controller.actions.Shoot(),
                    AutoPoints.MidRed.runToExact(),
                    AutoPoints.EndRed.runToExact(),*/
                )
            )
        )

    }
}