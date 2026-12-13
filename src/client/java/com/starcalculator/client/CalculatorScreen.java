package com.starcalculator.client;

import com.mojang.blaze3d.platform.InputConstants;
import com.starcalculator.client.math.ExpressionParser;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.network.chat.Component;
import java.util.ArrayList;
import java.util.List;

public class CalculatorScreen extends Screen {

    private static String expression = "";
    private static String result = "";
    private static int stackMode = 64;
    private static String stackResult = "";
    private int expressionScroll = 0;
    private final ExpressionParser parser = new ExpressionParser();

    public CalculatorScreen() {
        super(Component.literal("Star's Calculator"));
    }

    public void addCharacter(char c) {
        expression += c;
    }

    private boolean isOperator(char c) {
        return c == '+' || c == '-' || c == 'x' || c == '÷';
    }

    private void appendOperator(char op) {
        if (expression.isEmpty()) {
            if (op == '-') {
                expression += op;
            }
            return;
        }

        char last = expression.charAt(expression.length() - 1);

        if (last == '(' && op != '-') {
            return;
        }

        if (isOperator(last)) {
            if (expression.length() == 1 && last == '-') {
                return;
            }
            expression = expression.substring(0, expression.length() - 1) + op;
            return;
        }

        expression += op;
    }

    @Override
    public void extractRenderState(
            GuiGraphicsExtractor graphics
    ) {
        super.extractRenderState(graphics);

        int guiWidth = 220;
        int guiHeight = 200;

        int left = (this.width - guiWidth) / 2;
        int top = (this.height - guiHeight) / 2;

        int bg = 0xFFE9D8EB;

        graphics.fill(
                left,
                top,
                left + 220,
                top + 200,
                bg
        );

        graphics.fill(
                left,
                top,
                left + 220,
                top + 24,
                0xFFC5ACD9
        );

        graphics.fill(
                left + 18,
                top + 42,
                left + 202,
                top + 74,
                0xFFFFFFFF
        );

        graphics.fill(
                left + 18,
                top + 108,
                left + 202,
                top + 140,
                0xFFEAF7EE
        );

        graphics.text(
                this.font,
                Component.literal("Star's Calculator"),
                left + 18,
                top + 13,
                0xFF444444,
                false
        );

        int expressionBoxWidth = 172;
        int textWidth = this.font.width(expression);

        expressionScroll = Math.max(
                0,
                textWidth - expressionBoxWidth
        );

        graphics.enableScissor(
                left + 24,
                top + 42,
                left + 196,
                top + 74
        );

        graphics.text(
                this.font,
                Component.literal(expression),
                left + 24 - expressionScroll,
                top + 51,
                0xFF444444,
                false
        );

        graphics.disableScissor();

        graphics.text(
                this.font,
                Component.literal("Result"),
                left + 24,
                top + 100,
                0xFF444444,
                false
        );

        graphics.text(
                this.font,
                Component.literal(result),
                left + 24,
                top + 115,
                0xFF444444,
                false
        );

        graphics.text(
                this.font,
                Component.literal(
                        stackMode == 0
                                ? "Stack Mode: Off"
                                : "Stack Mode: x" + stackMode
                ),
                left + 22,
                top + 154,
                0xFF444444,
                false
        );

        if (stackMode != 0) {
            graphics.text(
                    this.font,
                    Component.literal(stackResult),
                    left + 22,
                    top + 172,
                    0xFF444444,
                    false
            );
        }
    }

    @Override
    public boolean keyPressed(KeyEvent event) {
        InputConstants.Key key = InputConstants.getKey(event);
        String keyName = key.toString();

        String prefix = "key.keyboard.";

        if (keyName.startsWith(prefix)) {
            String keyboardKey = keyName.substring(prefix.length());

            boolean shiftHeld = (event.modifiers() & 1) != 0;

            if (shiftHeld) {
                switch (keyboardKey) {
                    case "8" -> {
                        appendOperator('x');
                        return true;
                    }
                    case "9" -> {
                        expression += "(";
                        return true;
                    }
                    case "0" -> {
                        expression += ")";
                        return true;
                    }
                    case "equal" -> {
                        appendOperator('+');
                        return true;
                    }
                }
            }

            if (keyboardKey.length() == 1
                    && Character.isDigit(keyboardKey.charAt(0))) {
                expression += keyboardKey;
                return true;
            }

            switch (keyboardKey) {
                case "x", "kp_multiply" -> appendOperator('x');
                case "kp_0", "kp_1", "kp_2", "kp_3", "kp_4", "kp_5", "kp_6", "kp_7", "kp_8", "kp_9" -> {
                    expression += keyboardKey.substring(3);
                }
                case "kp_add" -> appendOperator('+');
                case "kp_subtract" -> appendOperator('-');
                case "kp_divide" -> appendOperator('÷');
                case "minus" -> appendOperator('-');
                case "slash" -> appendOperator('÷');
                case "period", "kp_decimal" -> expression += ".";
                case "backspace" -> {
                    if (!expression.isEmpty()) {
                        expression = expression.substring(
                                0,
                                expression.length() - 1
                        );
                    }
                }
                case "delete" -> {
                    expression = "";
                    result = "";
                    stackResult = "";
                }

                case "enter", "kp_enter" -> calculate();

                case "tab" -> {
                    switch (stackMode) {
                        case 64 -> stackMode = 16;
                        case 16 -> stackMode = 0;
                        default -> stackMode = 64;
                    }

                    updateStackResult();
                }

                default -> {
                    return super.keyPressed(event);
                }
            }

            return true;
        }

        return super.keyPressed(event);
    }

    private void calculate() {
        try {
            String input = expression
                    .replace("x", "*")
                    .replace("÷", "/");
            double answer = parser.evaluate(input);

            if (!Double.isFinite(answer)) {
                result = "Error";
                stackResult = "";
                return;
            }

            if (answer == Math.floor(answer)) {
                result = String.valueOf((long) answer);
            } else {
                result = String.valueOf(answer);
            }
            updateStackResult();

        } catch (Exception e) {
            result = "Error";
            stackResult = "";
        }
    }

    private void updateStackResult() {
        if (stackMode == 0) {
            stackResult = "";
            return;
        }

        try {
            double value = Double.parseDouble(result);

            if (value < 0) {
                stackResult = "";
                return;
            }

            long totalStacks = (long) (value / stackMode);
            long shulkers = totalStacks / 27;
            long stacks = totalStacks % 27;
            double leftover = value - (totalStacks * stackMode);

            List <String> parts = new ArrayList<>();

            if (shulkers > 0) {
                parts.add(shulkers + (shulkers == 1 ? " Shulker" : " Shulkers"));
            }
            if (stacks > 0) {
                parts.add(stacks + (stacks == 1 ? " Stack" : " Stacks"));
            }
            if (leftover > 0 || parts.isEmpty()) {
                String leftoverText;
                if (leftover == Math.floor(leftover)) {
                    leftoverText = String.valueOf((long) leftover);
                } else {
                    leftoverText = String.format("%.2f", leftover)
                            .replaceAll("0+$", "")
                            .replaceAll("\\.$", "");
                }

                boolean isOne = leftover == 1.0;
                parts.add(leftoverText + (isOne ? " Item" : " Items"));
            }

                stackResult = String.join(" + ", parts);
            
        } catch (Exception e) {
            stackResult = "";
        }
    }
}