package org.firstinspires.ftc.teamcode.auto;

import com.pedropathing.api.Paths;

import com.pedropathing.api.PoseFactory;
import com.pedropathing.follower.Follower;
import com.pedropathing.math.Pose;
import com.pedropathing.paths.Path;
import com.pedropathing.ivy.Command;
import com.pedropathing.ivy.Scheduler;
import static com.pedropathing.ivy.Scheduler.schedule;
import static com.pedropathing.ivy.commands.Commands.*;
import static com.pedropathing.ivy.groups.Groups.parallel;
import static com.pedropathing.ivy.groups.Groups.sequential;
import static com.pedropathing.ivy.pedro.PedroCommands.follow;
import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;

import org.firstinspires.ftc.teamcode.pedro.Constants;
import org.firstinspires.ftc.teamcode.subsystems.Intake;
import org.firstinspires.ftc.teamcode.subsystems.Shooter;
import org.firstinspires.ftc.teamcode.subsystems.Transfer;

@Autonomous(name = "ShootPreload", group = "Autonomous")
public class ShootPreload extends LinearOpMode {

    private Transfer transfer;

    private Shooter shooter;

    private Intake intake;

    private int setpoint;
    private Follower follower;

    private final PoseFactory poseFactory = PoseFactory.degrees();

    private final Pose shootPreload = poseFactory.of(58, 8, 270);
    private final Pose point1 = poseFactory.of(58, 13, 270);
    private final Pose point2 = poseFactory.of(11, 9, 230);
    private final Pose point3 = poseFactory.of(10, 8, 270);
    private final Pose point4 = poseFactory.of(58, 8, 270);

    // Autonomous routine
    public Command autoRoutine() {
        return parallel(
                infinite(() -> {
                    shooter.setTargetVelocity(setpoint);
                    shooter.update();
                }),
                sequential(
                    waitMs(2000),
                    instant(() -> transfer.in()),
                    waitMs(900),
                    instant(() -> transfer.off()),
                    waitMs(2000),
                    instant(() -> transfer.in()),
                    waitMs(700),
                    instant(() -> transfer.off()),
                    waitMs(2000),
                    instant(() -> transfer.in()),
                    waitMs(900),
                    instant(() -> transfer.off()),
                    waitMs(2000),
                    instant(() -> transfer.in()),
                    waitMs(700),
                    instant(() -> transfer.off()),
                    instant(() -> intake.in()),
                    follow(follower, path1()),
                    follow(follower, path2()),
                    waitMs(3000),
                    follow(follower, path3()),
                    waitMs(3000),
                    instant(() -> intake.off()),
                    follow(follower, path4()),
                    instant(() -> transfer.in()),
                    waitMs(900),
                    instant(() -> transfer.off()),
                    waitMs(2000),
                    instant(() -> transfer.in()),
                    waitMs(700),
                    instant(() -> transfer.off()),
                    waitMs(2000),
                    instant(() -> transfer.in()),
                    waitMs(900),
                    instant(() -> transfer.off()),
                    waitMs(2000),
                    instant(() -> transfer.in()),
                    waitMs(700),
                    instant(() -> transfer.off())

        ));
    }

    @Override
    public void runOpMode() {

        setpoint = 1500;
        transfer = new Transfer(hardwareMap);
        shooter = new Shooter(hardwareMap);
        intake = new Intake(hardwareMap);

        Scheduler.reset();
        follower = Constants.create(hardwareMap);
        follower.setPose(shootPreload);
        follower.update();

        Scheduler.reset();
        follower = Constants.create(hardwareMap);
        follower.setPose(shootPreload);
        follower.update();

        waitForStart();
        schedule(autoRoutine());

        while (opModeIsActive()) {
            follower.update();
            Scheduler.execute();

            telemetry.addData("x", follower.pose().x());
            telemetry.addData("y", follower.pose().y());
            telemetry.addData("heading", follower.pose().heading());

            if (follower.currentPath() != null) {
                telemetry.addData("Current path distance remaining", follower.distanceToEndpoint());
                telemetry.addData("Path number", follower.pathIndex());
            }

            telemetry.update();
        }
    }

    public Path path1() {
        return Paths.line(shootPreload, point1).constant(point1);
    }
    public Path path2() {
        return Paths.line(point1, point2).constant(point2);
    }

    public Path path3() {
        return Paths.line(point2, point3).constant(point3);
    }

    public Path path4() {
        return Paths.line(point3, point4).constant(point4);
    }
}
