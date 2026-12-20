package org.firstinspires.ftc.teamcode.tests;

import static org.firstinspires.ftc.teamcode.pedroPathing.Constants.createFollower;
import static org.firstinspires.ftc.teamcode.subsystems.Turret.targetTicks;

import android.annotation.SuppressLint;

import com.bylazar.configurables.annotations.Configurable;
import com.bylazar.telemetry.PanelsTelemetry;
import com.bylazar.telemetry.TelemetryManager;
import com.pedropathing.drivetrain.DrivePowers;
import com.pedropathing.follower.Follower;
import com.pedropathing.math.Pose;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;

import org.firstinspires.ftc.teamcode.globals.Localization;
import org.firstinspires.ftc.teamcode.subsystems.Intake;
import org.firstinspires.ftc.teamcode.subsystems.Shooter;
import org.firstinspires.ftc.teamcode.subsystems.Turret;

@Configurable
//@Disabled
@TeleOp(name = "Turret Auto Aim Test", group = "TeleOp")
public class TurretTeleopTestV1 extends OpMode {
    private Turret turret;
    private Follower follower;
    private TelemetryManager telemetry;
    private Intake intake;
    private Shooter shooter;
    public static double engageTestPos = 1;
    public static double disengageTestPos = 0.8;
    public static double kP = 0.009;
    public static double kI = 0.08;
    public static double kD = 0.0004;
    public static double kF = 0.0001;
    public static boolean setPoint = true;
    public static int target = 100;

    @Override
    public void init() {
        turret = new Turret(hardwareMap, null);
        turret.setAutoAim(false);
        turret.resetTurretEncoder();
        follower = createFollower(hardwareMap);
        follower.setPose(new Pose(28, 0, Math.toRadians(90)));
        telemetry = PanelsTelemetry.INSTANCE.getTelemetry();
        intake = new Intake(hardwareMap, telemetry);
        shooter = new Shooter(hardwareMap, telemetry);
        turret.resetTurretEncoder();
        Localization.init(follower, telemetry);

        telemetry.addLine("Initialized. Press START to enable auto-aim.");
        telemetry.addLine("Make sure goal pose headings are radians (Math.toRadians(90)).");
        telemetry.update();
    }

    @Override
    public void start() {
        follower.manual(new DrivePowers(0, 0, 0));
    }

    @SuppressLint("DefaultLocale")
    @Override
    public void loop() {
        Turret.kP = kP;
        Turret.kI = kI;
        Turret.kD = kD;
        Turret.kF = kF;

        if (setPoint && !turret.autoAimEnabled) {
            turret.setTargetTicks(target);
        }

        shooter.setAutoShoot(true);
        shooter.periodic();

        if (gamepad1.a) {
            setPoint = false;
            turret.resetTurretEncoder();   // reset
        }
        if (gamepad1.b) {                              // manual profiled move
            turret.setAutoAim(false);
            setPoint = true;
            turret.setTargetTicks(target);             // change target from dashboard
        }
        if (gamepad1.x) {
            setPoint = false;
            turret.setAutoAim(true);                   // auto-aim + profiled tracking
        }
        if (gamepad1.y) {                              // center test
            turret.setAutoAim(false);
            setPoint = false;
            turret.straight();
        }

        turret.periodic(); // REQUIRED: runs profile + PID

        telemetry.addData("encoder", turret.getPos());
        telemetry.addData("targetTicks", targetTicks);
        telemetry.addData("autoAim", turret.autoAimEnabled);
        telemetry.addData("aimed", turret.isAimed());
        telemetry.addData("current", intake.getCurrent());
        telemetry.update();
    }

    @Override
    public void stop() {
        turret.setAutoAim(false);
    }
}
