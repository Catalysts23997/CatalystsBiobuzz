package org.firstinspires.ftc.teamcode.Competition_Code.Subsystems;

import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorSimple;
import com.qualcomm.robotcore.hardware.HardwareMap;


public class Pulley {

    DcMotor pulley;
    public State state;

    public Pulley(HardwareMap hardwareMap){
        pulley = hardwareMap.get(DcMotor.class, "intake2");
        pulley.setDirection(DcMotorSimple.Direction.REVERSE);
        pulley.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        state= State.Off;
    }

    public void update(){
        pulley.setPower(state.power);
    }

    public enum State {
        On(.8),
        Slow(0.6),
        Reverse(-1.0),
        Off(0.0);
        public double power;
        State(double power) {
            this.power = power;
        }
    }


}
