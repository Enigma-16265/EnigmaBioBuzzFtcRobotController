package org.firstinspires.ftc.teamcode.auto;

import com.pedropathing.api.Paths;
import com.pedropathing.api.PoseFactory;
import com.pedropathing.follower.Follower;
import com.pedropathing.ivy.Command;
import com.pedropathing.ivy.Scheduler;
import com.pedropathing.ivy.commands.Commands;
import com.pedropathing.math.Pose;
import com.pedropathing.paths.interpolator.Interpolator;
import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;

import static com.pedropathing.ivy.Scheduler.schedule;
import static com.pedropathing.ivy.commands.Commands.conditional;
import static com.pedropathing.ivy.commands.Commands.waitMs;
import static com.pedropathing.ivy.groups.Groups.sequential;
import static com.pedropathing.ivy.pedro.PedroCommands.follow;
import static com.pedropathing.api.Paths.*;

import com.pedropathing.paths.Path;

import org.firstinspires.ftc.teamcode.enums.Alliances;
import org.firstinspires.ftc.teamcode.giggles.FunFacts;
import org.firstinspires.ftc.teamcode.pedro.Constants;
import org.firstinspires.ftc.teamcode.subsystems.Robot;
import org.firstinspires.ftc.teamcode.teleop.OpModeStorage;

public class Bauto extends OpMode {
    private Follower follower;
    private Robot r;
    private Alliances alliance;
    private boolean hasBalls = true;

    /* * * * * * * * * * * * * * * * * * * * * * * * * * * * * * * * * */
    private final PoseFactory poseFactory = PoseFactory.degrees();

    private final Pose start = poseFactory.of(54.7086, 7.2621, 90);
    private final Pose shootPreload = poseFactory.of(22.75, 21.75, 230);
    private final Pose intakeGardenStart = poseFactory.of(22.75, 21.75, 230);
    private final Pose intakeGarden = poseFactory.of(8.75, 8.75, 270);
    private final Pose intakeGardenControl1 = poseFactory.of(16.6773, 13.8165, 0);
    private final Pose checkCellStart = poseFactory.of(8.75, 8.75, 270);
    private final Pose checkCell = poseFactory.of(22.75, 21.75, 230);
    private final Pose prepareTunnelStart = poseFactory.of(22.75, 21.75, 230);
    private final Pose prepareTunnel = poseFactory.of(57.75, 32.75, 90);
    private final Pose tunnel = poseFactory.of(57.75, 127.75, 90);
    private final Pose preparePushStart = poseFactory.of(57.75, 127.75, 90);
    private final Pose preparePush = poseFactory.of(14.75, 71.75, 270);
    private final Pose push = poseFactory.of(14.75, 115.75, -120.9638);
    private final Pose pushControl1 = poseFactory.of(5.75, 100.75, 0);

    public Path shootPreload() {
        return Paths.line(start, shootPreload).linear(start, shootPreload);
    }

    public Path intakeGarden() {
        return Paths.curve(intakeGardenStart, intakeGardenControl1, intakeGarden).linear(intakeGardenStart, intakeGarden);
    }

    public Path checkCell() {
        return Paths.line(checkCellStart, checkCell).linear(checkCellStart, checkCell);
    }

    public Path prepareTunnel() {
        return Paths.line(prepareTunnelStart, prepareTunnel).linear(prepareTunnelStart, prepareTunnel);
    }

    public Path tunnel() {
        return Paths.line(prepareTunnel, tunnel).constant(tunnel);
    }

    public Path preparePush() {
        return Paths.line(preparePushStart, preparePush).linear(preparePushStart, preparePush);
    }

    public Path push() {
        return Paths.curve(preparePush, pushControl1, push).reverseTangent();
    }

    /* * * * * * * * * * * * * * * * * * * * * * * * * * * * * * * * * */

    public Bauto(Alliances alliance) {
        if(alliance == Alliances.BLUE) {
            poseFactory.mirrorX(70.75);
        }

        this.alliance = alliance;
    }

    // Commands
    private Command setHasBalls(boolean b) {
        return Command.build()
                .setStart(() -> hasBalls = b)
                .setDone(() -> true);
    }
    private Command zilch() {
        return Command.build().setDone(() -> true);
    }

    private Command shoot() {
        return sequential(
                r.shoot(),
                setHasBalls(false)
        );
    }

    private Command autoRoutine() {
        //This is 1 - 1.5 tips
        return sequential(
                follow(follower, shootPreload()),
                shoot(),
                follow(follower, intakeGarden()),
                follow(follower, checkCell()),
                conditional(() -> r.v.canSeeUprightAllianceCell(alliance), shoot(), zilch()),
                follow(follower, prepareTunnel()),
                follow(follower, tunnel()),
                conditional(() -> hasBalls, shoot(), zilch()),
                follow(follower, preparePush()),
                follow(follower, push())
        );
    }

    @Override
    public void init() {
        Scheduler.reset();
        r = new Robot(hardwareMap, alliance);

        follower = Constants.create(hardwareMap);
        follower.setPose(start);
        follower.update();

        telemetry.addLine("Fun fact: " + FunFacts.getRandomFact());
        telemetry.update();
    }

    @Override
    public void start() {
        schedule(autoRoutine());
    }

    @Override
    public void loop() {
        follower.update();
        Scheduler.execute();

        telemetry.addData("X", follower.pose().x());
        telemetry.addData("Y", follower.pose().y());
        telemetry.addData("Heading", Math.toDegrees(follower.pose().heading()));
        telemetry.addData("Follower Mode", follower.mode());
        telemetry.update();
    }

    @Override
    public void stop() {
        OpModeStorage.autonomousEndPose = follower.pose();
    }
}