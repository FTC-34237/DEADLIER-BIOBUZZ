package org.firstinspires.ftc.teamcode.commands;

import com.pedropathing.follower.Follower;
import com.seattlesolvers.solverslib.command.CommandBase;

public class stationary extends CommandBase {

    @SuppressWarnings({"PMD.UnusedPrivateField", "PMD.SingularField"})
    private final Follower follower;


    public stationary(Follower subsystem) {
        follower = subsystem;
        // Use addRequirements() here to declare subsystem dependencies.
        addRequirements();
    }

    @Override
    public boolean isFinished() {
        return Math.hypot(follower.velocity().vx, follower.velocity().vy) < 0.2;
    }
}
