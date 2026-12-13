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
@Autonomous(name = "BlueLimelight", group = "Auto")
class BlueLimelight: LinearOpMode() {
    override fun runOpMode() {
        // create new auto controller
        val controller = AutoController(
            this,
            AutoPoints.Start1Blue.pose,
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
                    controller.actions.StartShooter,
                    AutoPoints.Launch1Blue.runToExact(),
                    controller.actions.Shoot(),
                    AutoPoints.GardenStartBlue.runToExact(),
                    controller.actions.StartIntake,
                    AutoPoints.GardenEndBlue.runToExact(),
                    controller.actions.WaitAction(1000.0),
                    AutoPoints.Transition1Blue.runToFast(),
                    AutoPoints.Launch2Blue.runToExact(),
                    controller.actions.Shoot(),
                    AutoPoints.Transition1Blue.runToFast(),
                    AutoPoints.LLWatchBlue.runToExact(),
                    //limelight stuff
                    AutoPoints.MidBlue.runToFast(),
                    AutoPoints.Transition1Blue.runToFast(),
                    AutoPoints.Launch2Blue.runToExact(),
                    controller.actions.Shoot(),
                    AutoPoints.EndBlue.runToExact(),

                    )
            )
        )

    }
}