package org.firstinspires.ftc.teamcode.Competition_Code.Auto.Competition.Used

import com.acmerobotics.roadrunner.ParallelAction
import com.acmerobotics.roadrunner.SequentialAction
import com.acmerobotics.roadrunner.ftc.runBlocking
import com.qualcomm.robotcore.eventloop.opmode.Autonomous
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode
import org.firstinspires.ftc.teamcode.Competition_Code.AllianceColor
import org.firstinspires.ftc.teamcode.Competition_Code.Auto.AutoPoints
import org.firstinspires.ftc.teamcode.Competition_Code.Auto.AutoController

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