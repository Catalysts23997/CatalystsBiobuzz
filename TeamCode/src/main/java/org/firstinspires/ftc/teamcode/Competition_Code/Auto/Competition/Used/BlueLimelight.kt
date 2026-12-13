package org.firstinspires.ftc.teamcode.Competition_Code.Auto.Competition.Used

import com.acmerobotics.roadrunner.ParallelAction
import com.acmerobotics.roadrunner.SequentialAction
import com.acmerobotics.roadrunner.ftc.runBlocking
import com.qualcomm.robotcore.eventloop.opmode.Autonomous
import com.qualcomm.robotcore.eventloop.opmode.Disabled
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode
import org.firstinspires.ftc.teamcode.Competition_Code.Actions.LimelightActions
import org.firstinspires.ftc.teamcode.Competition_Code.AllianceColor
import org.firstinspires.ftc.teamcode.Competition_Code.Auto.AutoController
import org.firstinspires.ftc.teamcode.Competition_Code.Auto.AutoPoints
import org.firstinspires.ftc.teamcode.Competition_Code.Subsystems.limelight.Limelight

@Autonomous(name = "BlueLimelight", group = "Auto")
class BlueLimelight: LinearOpMode() {
    override fun runOpMode() {
        // create new auto controller
        val controller = AutoController(
            this,
            AutoPoints.Start1Blue.pose,
            AllianceColor.Blue
        )

        val limelight = Limelight(this.hardwareMap)
        limelight.idle()
        val llActions = LimelightActions(limelight)

        // wait for the controller
        waitForStart()

        // tell the controller we are starting autonomous
        controller.startAutonomous()

        // actually run our auto
        runBlocking(
            ParallelAction(
                controller.genericDriveAction(),
                SequentialAction(
                    // reset the Limelight
                    llActions.Idle(),
                    llActions.ResetLLGlobals(),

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

                    // BEGIN LIMELIGHT
                    llActions.DefaultLimelightAuto(
                        controller,
                        Limelight.BallDetectorInput.YellowBall, // not important
                        null,
                        4,
                        AutoPoints.Launch2Blue.pose
                    ),
                    llActions.Idle(),
                    // END LIMELIGHT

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