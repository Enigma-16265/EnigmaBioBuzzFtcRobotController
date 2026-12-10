package org.firstinspires.ftc.teamcode.teleop;

import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;

@TeleOp(name = "# PreFlightChecklist")
public class PreFlightChecklist extends OpMode {

    private final String[] questions = {
            "Is the battery at a satisfactory voltage?",
            "Is the control hub, expansion hub, and pinpoint green?",
            "Is limelight connected?",
            "Is the flywheel grip tape good?",
            "Is the flywheel sufficiently on the axle?",
            "q6"
    };

    private final String[] instructions = {
            "Swap the battery.",
            "Investigate issue for respective component.",
            "Check the limelight wire.",
            "Apply more/adjust the tape",
            "Adjust the flywheel",
            "i6"
    };

    private int questionIndex = 0;

    private boolean showingInstructions = false;

    @Override
    public void init() {
        telemetry.addLine("This is a 'preflight' checklist before operating the robot in competition.");
        telemetry.addLine("After starting, you will be prompted with a series of YES or NO questions.");
        telemetry.addLine("If you answer YES, the program will move on to the next question");
        telemetry.addLine("If you answer NO, the program will tell you what steps to take");
        telemetry.update();
    }

    @Override
    public void start() {
        questionIndex = 0;
        showingInstructions = false;
    }

    @Override
    public void loop() {

        if (questionIndex >= questions.length) {
            telemetry.addLine("'PREFLIGHT' CHECKLIST COMPLETE!");
            telemetry.addLine("All questions have been answered YES.");
            telemetry.update();
        }

        if (showingInstructions) {

            telemetry.addLine("ACTION REQUIRED:");
            telemetry.addLine(instructions[questionIndex]);
            telemetry.addLine("");
            telemetry.addLine("Press Y or X to continue to the next question.");

        }
        else {
            telemetry.addLine("PREFLIGHT CHECKLIST");
            telemetry.addLine("");
            telemetry.addData("Question", "%d / %d", questionIndex + 1, questions.length);
            telemetry.addLine(questions[questionIndex]);
            telemetry.addLine("");
            telemetry.addLine("Y = YES");
            telemetry.addLine("X = NO");
        }

        telemetry.update();

        boolean yPressed = gamepad1.yWasPressed();
        boolean xPressed = gamepad1.xWasPressed();

        boolean currentButtonPressed = yPressed || xPressed;

        if (currentButtonPressed) {

            if (showingInstructions) {
                showingInstructions = false;
                questionIndex++;

            }
            else {

                if (yPressed) {
                    questionIndex++;

                } else if (xPressed) {
                    showingInstructions = true;

                }
            }
        }
    }
}
