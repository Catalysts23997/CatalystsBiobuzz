package org.firstinspires.ftc.teamcode.Competition_Code.Utilities

import org.firstinspires.ftc.teamcode.Competition_Code.AllianceColor
import kotlin.math.pow
import kotlin.math.sqrt



fun launcherSpeed(currentX: Double, currentY: Double, alliance: AllianceColor): Double {
    val basketX = if(alliance == AllianceColor.Blue) 12.5
    else -12.5
    val basketY = if(currentY>0) 18 else -18


    val distance = sqrt((basketX-currentX).pow(2)+(basketY-currentY).pow(2))

    val rpm = 30*distance+3300

    return rpm
}