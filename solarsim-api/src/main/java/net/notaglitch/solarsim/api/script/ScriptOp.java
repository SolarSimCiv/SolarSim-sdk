package net.notaglitch.solarsim.api.script;

/** The machine's instructions. Each is one number, followed by those it needs. */
final class ScriptOp {
    private ScriptOp() {}
    static final int CONST = 0, NULL = 1, TRUE = 2, FALSE = 3, LOCAL = 4, SET = 5, GLOBAL = 6, SET_GLOBAL = 7, OBJECT = 8, POP = 9,
            ADD = 10, SUB = 11, MUL = 12, DIV = 13, REM = 14, NEG = 15, NOT = 16,
            EQ = 17, NE = 18, LT = 19, LE = 20, GT = 21, GE = 22,
            JUMP = 23, JUMP_IF_NOT = 24, AND = 25, OR = 26,
            GET = 27, INDEX = 28, SET_INDEX = 29, CALL = 30, CALL_BUILT_IN = 31, CALL_METHOD = 32,
            LIST = 33, MAP = 34, EACH = 35, NEXT = 36, RETURN = 37;
}
