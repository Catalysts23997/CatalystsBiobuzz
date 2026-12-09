package org.firstinspires.ftc.teamcode.Competition_Code.Auto;

import com.acmerobotics.roadrunner.Vector2d;

import org.firstinspires.ftc.teamcode.Competition_Code.Utilities.Poses;


public enum AutoPoints {

    // LimeLight
    // TODO: put real values
    LLWatchBlue(new Vector2d(12.5, 64), Math.PI),
    LLWatchRed(new Vector2d(-12.5, -64), 0.0),

    //testing
    Start1Red(new Vector2d(-12.5, -64), 0.0),
    Start2Red(new Vector2d(-12.5, 64), Math.PI),
    Start3Red(new Vector2d(-64, 0), 0.0),

    Launch1Red(new Vector2d(-12.5,-55), 0.0),
    Flower1Red(new Vector2d(-58,-15), Math.PI/2),
    Transition1Red(new Vector2d(-45,40), Math.PI/8),
    Launch2Red(new Vector2d(-12.5,55.0), Math.PI),
    Flower2Red(new Vector2d(-15,58), Math.PI),
    GardenStartRed(new Vector2d(-62, -50), 0.0),
    GardenEndRed(new Vector2d(-63, -63), 0.0),
    EndRed(new Vector2d(-56 ,20), 0.0),
    End2Red(new Vector2d(-56 ,35), 0.0),

    MidRed(new Vector2d(-30,-40), 0.0),

    Start1Blue(new Vector2d(12.5, 64), Math.PI),
    Start2Blue(new Vector2d(12.5, -64), Math.PI),
    Start3Blue(new Vector2d(64, 0), Math.PI),

    Launch1Blue(new Vector2d(12.5,48), Math.PI),
    Flower1Blue(new Vector2d(58,15), 3*Math.PI/2),
    Transition1Blue(new Vector2d(45,-40), 9*Math.PI/8),
    Launch2Blue(new Vector2d(12.5,-55.0), 0.0),
    Flower2Blue(new Vector2d(15,-58), 0.0),
    GardenStartBlue(new Vector2d(63, 50), Math.PI),
    GardenEndBlue(new Vector2d(63, 63), Math.PI),
    EndBlue(new Vector2d(56,-20), Math.PI),
    End2Blue(new Vector2d(56,-45), Math.PI),
    MidBlue(new Vector2d(30,40), Math.PI),


    Test1(new Vector2d(0.0,0.0), 0.0),
    Test2(new Vector2d(0.0,40.0), Math.PI/2),
    Test3(new Vector2d(40.0,0.0), -3*Math.PI/4),
    Test4(new Vector2d(-40.0,0.0), Math.PI);

    public final double x,y, heading;
    public double driveSpeed = 1.0, maxTime = 11.0;

    AutoPoints(Vector2d vector, Double rotation) {
        this.x = vector.x;
        this.y = vector.y;
        this.heading = rotation;

        pose = new Poses(vector.x, vector.y, rotation);
    }
    AutoPoints(Vector2d vector, Double rotation, Double driveSpeed) {
        this.x = vector.x;
        this.y = vector.y;
        this.heading = rotation;
        this.driveSpeed = driveSpeed;

        pose = new Poses(vector.x, vector.y, rotation);
    }
    AutoPoints(Vector2d vector, Double rotation, Double driveSpeed, Double maxTime) {
        this.x = vector.x;
        this.y = vector.y;
        this.heading = rotation;
        this.driveSpeed = driveSpeed;
        this.maxTime = maxTime;

        pose = new Poses(vector.x, vector.y, rotation);
    }

    public SetDriveTarget runToExact(){
        return new SetDriveTarget(new Poses(this.x, this.y, this.heading), this.driveSpeed, this.maxTime);
    }

    public SetDriveTarget runToFast(){
        return new SetDriveTarget(new Poses(this.x, this.y, this.heading), this.driveSpeed, this.maxTime, 10.0, 15.0);
    }

    public final Poses pose;
}
