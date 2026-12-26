package net.notaglitch.solarsim.api.script;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import static net.notaglitch.solarsim.api.script.ScriptOp.*;

/** Reads scripts and turns them into instructions. */
final class ScriptCompiler {
    // ---------------------------------------------------------------- words

    private static final int END = 0, NAME = 1, NUMBER = 2, TEXT = 3, SIGN = 4, WORD = 5;
    private static final Set<String> WORDS = Set.of("let", "fn", "on", "replace", "task", "if", "else", "while", "for", "in",
            "return", "break", "continue", "and", "or", "not", "true", "false", "null");
    private static final String[] SIGNS = {"==", "!=", "<=", ">=", "&&", "||", "+", "-", "*", "/", "%", "=", "<", ">", "!", "(", ")", "[", "]", "{", "}",
            ",", ".", ":", ";", "?"};

    private static final class Token {
        final int type, line;
        final String s;
        final Double n;
        Token(int type, int line, String s, Double n) {
            this.type = type;
            this.line = line;
            this.s = s;
            this.n = n;
        }
    }

    private static final class Source {
        final String file;
        final List<Token> tokens;
        Source(String file, List<Token> tokens) {
            this.file = file;
            this.tokens = tokens;
        }
    }

    private static boolean letter(char c) { return c >= 'a' && c <= 'z' || c >= 'A' && c <= 'Z' || c == '_'; }
    private static boolean digit(char c) { return c >= '0' && c <= '9'; }

    private static List<Token> read(String file, String s) {
        List<Token> out = new ArrayList<>();
        int line = 1, i = 0, n = s.length();
        if (n > 0 && s.charAt(0) == '\uFEFF') i++;
        while (i < n) {
            char c = s.charAt(i);
            if (c == '\n') { line++; i++; continue; }
            if (c == ' ' || c == '\t' || c == '\r') { i++; continue; }
            if (c == '/' && i + 1 < n && s.charAt(i + 1) == '/') {
                while (i < n && s.charAt(i) != '\n') i++;
                continue;
            }
            int from = i;
            if (letter(c)) {
                while (i < n && (letter(s.charAt(i)) || digit(s.charAt(i)))) i++;
                String w = s.substring(from, i);
                out.add(new Token(WORDS.contains(w) ? WORD : NAME, line, w, null));
                continue;
            }
            if (digit(c)) {
                while (i < n && (digit(s.charAt(i)) || s.charAt(i) == '.' && i + 1 < n && digit(s.charAt(i + 1))
                        || (s.charAt(i) == 'e' || s.charAt(i) == 'E')
                        || (s.charAt(i) == '-' || s.charAt(i) == '+') && (s.charAt(i - 1) == 'e' || s.charAt(i - 1) == 'E'))) i++;
                String w = s.substring(from, i);
                Double v = ScriptText.parse(w);
                if (v == null) throw new ScriptException(file, line, "\"" + w + "\" isn't a number scripts can read: at most 15 digits, and up to e22");
                out.add(new Token(NUMBER, line, w, v));
                continue;
            }
            if (c == '"') {
                StringBuilder b = new StringBuilder();
                for (i++; ; i++) {
                    if (i >= n || s.charAt(i) == '\n') throw new ScriptException(file, line, "This text has no closing \"");
                    c = s.charAt(i);
                    if (c == '"') break;
                    if (c == '\\' && i + 1 < n) {
                        c = s.charAt(++i);
                        if (c == 'n') c = '\n';
                        else if (c == 't') c = '\t';
                        else if (c != '"' && c != '\\') throw new ScriptException(file, line, "\\" + c + " means nothing in a text: use \\n, \\t, \\\" or \\\\");
                    }
                    b.append(c);
                }
                i++;
                out.add(new Token(TEXT, line, b.toString(), null));
                continue;
            }
            String sign = null;
            for (String x : SIGNS) if (s.startsWith(x, i)) { sign = x; break; }
            if (sign == null) throw new ScriptException(file, line, "'" + c + "' isn't used in scripts");
            i += sign.length();
            out.add(new Token(SIGN, line, sign.equals("&&") ? "and" : sign.equals("||") ? "or" : sign.equals("!") ? "not" : sign, null));
        }
        out.add(new Token(END, line, "the end of the file", null));
        return out;
    }

    // ---------------------------------------------------------------- what is being made

    private final Script out = new Script();
    private final Map<Object, Integer> constants = new HashMap<>();
    private final Map<String, Integer> functions = new HashMap<>(), globals = new HashMap<>();
    private final Set<String> tasks = new HashSet<>();
    private String file;
    private List<Token> t;
    private int at, depth;

    /** the function being written */
    private Script.Code code;
    private int[] ops, lines;
    private int count, height;
    private final List<String> locals = new ArrayList<>();
    private int scope;
    /** jumps out of the loops around, and where each loop starts */
    private final List<List<Integer>> breaks = new ArrayList<>();
    private final List<Integer> starts = new ArrayList<>();

    Script compile(Map<String, String> files) {
        List<Source> all = new ArrayList<>();
        for (Map.Entry<String, String> e : files.entrySet()) all.add(new Source(e.getKey(), read(e.getKey(), e.getValue())));
        // names first, so that anything can use anything
        for (Source s : all) {
            open(s);
            int deep = 0;
            for (int i = 0; i < t.size() - 1; i++) {
                Token x = t.get(i);
                if (x.type == SIGN && (x.s.equals("{") || x.s.equals("(") || x.s.equals("["))) deep++;
                if (x.type == SIGN && (x.s.equals("}") || x.s.equals(")") || x.s.equals("]"))) deep--;
                if (deep == 0 && x.type == WORD && (x.s.equals("fn") || x.s.equals("task") || x.s.equals("let"))) {
                    Token name = t.get(i + 1);
                    if (name.type != NAME) continue;
                    if (x.s.equals("task")) {
                        if (!tasks.add(name.s)) throw new ScriptException(file, name.line, "There is already a task " + name.s);
                        continue;
                    }
                    if (functions.containsKey(name.s) || globals.containsKey(name.s)) throw new ScriptException(file, name.line, name.s + " is already used");
                    mayName(name);
                    if (x.s.equals("fn")) {
                        functions.put(name.s, out.codes.size());
                        out.codes.add(null);
                    } else {
                        globals.put(name.s, out.globals.size());
                        out.globals.add(name.s);
                    }
                }
            }
        }
        List<Script.Code> values = new ArrayList<>();
        for (Source s : all) {
            open(s);
            while (peek().type != END) item(values);
        }
        out.start = out.codes.size();
        file = all.isEmpty() ? "" : all.get(0).file;
        begin("start", 0);
        for (Script.Code v : values) { // each file's values, in order
            emit(CALL, 1, out.codes.indexOf(v), 0);
            emit(POP, -1);
        }
        finish(out.codes.size());
        return out;
    }

    private void open(Source s) {
        file = s.file;
        t = s.tokens;
        at = 0;
    }

    private Token peek() { return t.get(at); }
    private Token next() { return t.get(at == t.size() - 1 ? at : at++); }
    private boolean is(String s) { return (peek().type == SIGN || peek().type == WORD) && peek().s.equals(s); }
    private boolean skip(String s) {
        if (!is(s)) return false;
        at++;
        return true;
    }
    private ScriptException wrong(Token x, String what) { return new ScriptException(file, x.line, what); }
    private static String shown(Token x) { return x.type == END ? x.s : "\"" + x.s + "\""; }
    private void need(String s) { if (!skip(s)) throw wrong(peek(), "Expected \"" + s + "\" before " + shown(peek())); }
    private Token name(String of) {
        Token x = next();
        if (x.type != NAME) throw wrong(x, "Expected the name of " + of + ", not " + shown(x));
        return x;
    }
    /** a line may end where a statement does */
    private boolean sameLine() { return at > 0 && peek().line == t.get(at - 1).line; }

    private void mayName(Token x) {
        if (Script.BUILT_IN.containsKey(x.s) || Script.OBJECTS.contains(x.s)) throw wrong(x, x.s + " is the game's; choose another name");
    }

    // ---------------------------------------------------------------- the top of a file

    private void item(List<Script.Code> values) {
        Token x = next();
        String s = x.type == WORD || x.type == NAME && (x.s.equals("screen") || x.s.equals("display")) ? x.s : ""; // the last two are words only here
        switch (s) {
            case "let": {
                Token name = name("a value");
                need("=");
                begin("let " + name.s, 0);
                expression();
                emit(SET_GLOBAL, -1, globals.get(name.s));
                end();
                finish(out.codes.size());
                values.add(out.codes.get(out.codes.size() - 1));
                return;
            }
            case "fn": {
                Token name = name("a function");
                function(name.s, functions.get(name.s), 0, 16);
                return;
            }
            case "on": {
                Token name = name("an event");
                if (!ScriptEvents.NAMES.contains(name.s)) throw wrong(name, "There is no event " + name.s + near(name.s, ScriptEvents.NAMES));
                hook("on", name, "", 0, 1);
                return;
            }
            case "task": {
                hook("task", name("a task"), "", 0, 1);
                return;
            }
            case "screen": {
                Token name = name("a screen"), title = next();
                if (title.type != TEXT || title.s.trim().isEmpty()) throw wrong(title, "A screen has a title: screen " + name.s + " \"My screen\" (ui) { ... }");
                hook("screen", name, title.s, 1, 1);
                return;
            }
            case "display": {
                hook("display", name("a display"), "", 1, 1);
                return;
            }
            case "replace": {
                Token name = name("a calculation");
                if (!ScriptSystems.NAMES.contains(name.s)) throw wrong(name, "The game has no calculation " + name.s + near(name.s, ScriptSystems.NAMES));
                Token about = next();
                if (about.type != TEXT || about.s.trim().isEmpty()) throw wrong(about, "Say in a text what it changes, for the player who decides: replace " + name.s + " \"Cheaper upkeep\" (e, usual) { ... }");
                hook("replace", name, about.s, 0, 2);
                return;
            }
            default:
                throw wrong(x, "Expected let, fn, on, task, replace, screen or display, not " + shown(x));
        }
    }

    private void hook(String kind, Token name, String about, int least, int most) {
        for (Script.Hook h : out.hooks) if (h.kind.equals("replace") && kind.equals("replace") && h.name.equals(name.s)) throw wrong(name, name.s + " is already replaced");
        if (kind.equals("screen") || kind.equals("display")) {
            for (Script.Hook h : out.hooks) if (h.kind.equals(kind) && h.name.equals(name.s)) throw wrong(name, "There is already a " + kind + " " + name.s);
            if (!net.notaglitch.solarsim.api.ModId.isValid("mod:" + name.s)) throw wrong(name, "The name of a " + kind + " is in small letters, digits and _");
        }
        int slot = out.codes.size();
        out.codes.add(null);
        out.hooks.add(new Script.Hook(kind, name.s, about, slot, file, name.line));
        function(kind + " " + name.s, slot, least, most);
    }

    private void function(String name, int slot, int least, int most) {
        List<String> params = new ArrayList<>();
        Token open = peek();
        if (skip("(")) {
            while (!is(")")) {
                Token p = name("a parameter");
                mayName(p);
                if (params.contains(p.s)) throw wrong(p, p.s + " is there twice");
                params.add(p.s);
                if (!skip(",")) break;
            }
            need(")");
        }
        if (params.size() < least) throw wrong(open, name + " is given something to work with: name it, as in (ui)");
        if (params.size() > most) throw wrong(open, name + " takes at most " + most + (most == 1 ? " parameter" : " parameters"));
        begin(name, params.size());
        for (String p : params) declare(p);
        block();
        finish(slot);
    }

    private static String near(String s, List<String> names) {
        for (String n : names) if (n.startsWith(s) || s.startsWith(n) || n.contains(s)) return "; did you mean " + n + "?";
        return ". There are: " + String.join(", ", names);
    }

    // ---------------------------------------------------------------- writing instructions

    private void begin(String name, int params) {
        code = new Script.Code(file, name, params);
        ops = new int[64];
        lines = new int[64];
        count = height = scope = 0;
        locals.clear();
    }

    private void finish(int slot) {
        emit(NULL, 1);
        emit(RETURN, -1);
        code.ops = java.util.Arrays.copyOf(ops, count);
        code.lines = java.util.Arrays.copyOf(lines, count);
        if (slot == out.codes.size()) out.codes.add(code); else out.codes.set(slot, code);
    }

    private void put(int v) {
        if (count == ops.length) {
            ops = java.util.Arrays.copyOf(ops, count * 2);
            lines = java.util.Arrays.copyOf(lines, count * 2);
        }
        lines[count] = t == null || t.isEmpty() ? 0 : t.get(Math.max(0, at - 1)).line;
        ops[count++] = v;
    }

    /** @param change what it does to the number of values waiting */
    private void emit(int op, int change, int... with) {
        put(op);
        for (int w : with) put(w);
        height += change;
        code.room = Math.max(code.room, height + 1);
    }

    private int jump(int op, int change) {
        emit(op, change, 0);
        return count - 1;
    }
    private void land(int from) { ops[from] = count; }

    private int constant(Object v) {
        Integer have = constants.get(v);
        if (have == null) {
            constants.put(v, have = out.constants.size());
            out.constants.add(v);
        }
        return have;
    }

    private int declare(String name) {
        locals.add(name);
        code.slots = Math.max(code.slots, locals.size());
        if (locals.size() > 200) throw wrong(peek(), "Too many values in one function");
        return locals.size() - 1;
    }

    // ---------------------------------------------------------------- statements

    private void deeper() { if (++depth > 48) throw wrong(peek(), "Too many things inside one another here"); }

    private void block() {
        deeper();
        need("{");
        int before = scope, had = locals.size();
        scope = had;
        while (!is("}")) {
            if (peek().type == END) throw wrong(peek(), "A } is missing");
            statement();
        }
        at++;
        while (locals.size() > had) locals.remove(locals.size() - 1);
        scope = before;
        depth--;
    }

    private void end() {
        if (skip(";") || is("}") || peek().type == END || !sameLine()) return;
        throw wrong(peek(), "Expected a new line before " + shown(peek()));
    }

    private void statement() {
        Token x = peek();
        if (skip(";")) return;
        if (x.type == WORD) switch (x.s) {
            case "let": {
                at++;
                Token name = name("a value");
                mayName(name);
                if (globals.containsKey(name.s) || functions.containsKey(name.s)) throw wrong(name, name.s + " is already used at the top of a file");
                if (locals.lastIndexOf(name.s) >= scope) throw wrong(name, name.s + " is already there");
                need("=");
                expression();
                emit(SET, -1, declare(name.s));
                end();
                return;
            }
            case "if": {
                at++;
                expression();
                int no = jump(JUMP_IF_NOT, -1);
                block();
                if (skip("else")) {
                    int done = jump(JUMP, 0);
                    land(no);
                    if (is("if")) {
                        deeper();
                        statement();
                        depth--;
                    } else block();
                    land(done);
                } else land(no);
                return;
            }
            case "while": {
                at++;
                int start = count;
                expression();
                int no = jump(JUMP_IF_NOT, -1);
                loop(start);
                land(no);
                leave();
                return;
            }
            case "for": {
                at++;
                Token name = name("each thing");
                mayName(name);
                need("in");
                expression();
                emit(EACH, 0);
                int had = locals.size(), all = declare("in " + name.s), each = declare(name.s);
                emit(SET, -1, all);
                int start = count;
                emit(LOCAL, 1, all);
                int done = jump(NEXT, 0); // the next one in its place, or away with it and on past the loop
                emit(SET, -1, each);
                loop(start);
                land(done);
                leave();
                while (locals.size() > had) locals.remove(locals.size() - 1);
                return;
            }
            case "return": {
                at++;
                if (is("}") || is(";") || !sameLine()) emit(NULL, 1); else expression();
                emit(RETURN, -1);
                end();
                return;
            }
            case "break":
            case "continue": {
                at++;
                if (starts.isEmpty()) throw wrong(x, x.s + " belongs in a loop");
                if (x.s.equals("break")) breaks.get(breaks.size() - 1).add(jump(JUMP, 0));
                else emit(JUMP, 0, starts.get(starts.size() - 1));
                end();
                return;
            }
            default:
        }
        if (x.type == NAME && t.get(at + 1).type == SIGN && t.get(at + 1).s.equals("=")) {
            at += 2;
            int l = locals.lastIndexOf(x.s);
            if (l < 0) throw wrong(x, globals.containsKey(x.s) ? x.s + " was set at the top of a file and stays as it is; keep what changes with save()"
                    : "There is no " + x.s + "; make it with let " + x.s + " = ...");
            expression();
            emit(SET, -1, l);
            end();
            return;
        }
        expression();
        if (is("=")) {
            if (count < 1 || ops[count - 1] != INDEX || last != count - 1) throw wrong(peek(), "Only a value, or a place in a list or map, can be set this way");
            count--; // the thing and its place are still waiting
            height++;
            at++;
            expression();
            emit(SET_INDEX, -3);
        } else emit(POP, -1);
        end();
    }

    /** where the last INDEX was written */
    private int last;

    private void loop(int start) {
        breaks.add(new ArrayList<>());
        starts.add(start);
        block();
        emit(JUMP, 0, start);
        starts.remove(starts.size() - 1);
    }

    private void leave() { for (int b : breaks.remove(breaks.size() - 1)) land(b); }

    // ---------------------------------------------------------------- expressions

    private void expression() {
        deeper();
        or();
        if (is("?")) {
            at++;
            int no = jump(JUMP_IF_NOT, -1);
            expression();
            need(":");
            int done = jump(JUMP, 0);
            land(no);
            height--;
            expression();
            land(done);
            last = -1;
        }
        depth--;
    }

    private void or() {
        and();
        while (skip("or")) {
            int j = jump(OR, -1);
            and();
            land(j);
            last = -1;
        }
    }

    private void and() {
        not();
        while (skip("and")) {
            int j = jump(AND, -1);
            not();
            land(j);
            last = -1;
        }
    }

    private void not() {
        if (skip("not")) {
            deeper();
            not();
            depth--;
            emit(NOT, 0);
        } else compare();
    }

    private void compare() {
        sum();
        int op = is("==") ? EQ : is("!=") ? NE : is("<") ? LT : is("<=") ? LE : is(">") ? GT : is(">=") ? GE : -1;
        if (op < 0) return;
        at++;
        sum();
        emit(op, -1);
        if (is("==") || is("!=") || is("<") || is("<=") || is(">") || is(">=")) throw wrong(peek(), "Compare two things at a time, with and between");
    }

    private void sum() {
        product();
        while ((is("+") || is("-")) && sameLine()) {
            int op = next().s.equals("+") ? ADD : SUB;
            product();
            emit(op, -1);
        }
    }

    private void product() {
        unary();
        while (is("*") || is("/") || is("%")) {
            String s = next().s;
            unary();
            emit(s.equals("*") ? MUL : s.equals("/") ? DIV : REM, -1);
        }
    }

    private void unary() {
        if (skip("-")) {
            deeper();
            unary();
            depth--;
            emit(NEG, 0);
        } else postfix();
    }

    private int arguments() {
        int n = 0;
        need("(");
        while (!is(")")) {
            expression();
            n++;
            if (!skip(",")) break;
        }
        need(")");
        if (n > 16) throw wrong(peek(), "At most 16 values");
        return n;
    }

    private void postfix() {
        primary();
        while (true) {
            if (skip(".")) {
                Token name = next();
                if (name.type != NAME && name.type != WORD) throw wrong(name, "Expected a name after the dot, not " + shown(name));
                if (is("(") && sameLine()) {
                    int n = arguments();
                    emit(CALL_METHOD, -n, constant(name.s), n);
                } else emit(GET, 0, constant(name.s));
            } else if (is("[") && sameLine()) {
                at++;
                expression();
                need("]");
                last = count;
                emit(INDEX, -1);
            } else return;
        }
    }

    private void primary() {
        Token x = next();
        if (x.type == NUMBER) { emit(CONST, 1, constant(x.n)); return; }
        if (x.type == TEXT) { emit(CONST, 1, constant(x.s)); return; }
        if (x.type == WORD) switch (x.s) {
            case "true": emit(TRUE, 1); return;
            case "false": emit(FALSE, 1); return;
            case "null": emit(NULL, 1); return;
            default: throw wrong(x, shown(x) + " can't be used here");
        }
        if (x.type == NAME) {
            if (is("(") && sameLine()) {
                Token first = t.get(at + 1);
                int n = arguments();
                Integer f = functions.get(x.s);
                if (f != null) {
                    emit(CALL, 1 - n, f, n);
                    return;
                }
                int[] b = Script.BUILT_IN.get(x.s);
                if (b == null) throw wrong(x, "There is no function " + x.s);
                if (n < b[1] || n > b[2]) throw wrong(x, x.s + "() takes " + (b[1] == b[2] ? "" + b[1] : b[1] + " to " + b[2]) + (b[2] == 1 ? " value" : " values") + ", not " + n);
                if (x.s.equals("plan") && first.type == TEXT && !tasks.contains(first.s)) throw wrong(first, "There is no task " + first.s);
                emit(CALL_BUILT_IN, 1 - n, b[0], n);
                return;
            }
            int l = locals.lastIndexOf(x.s);
            Integer g = globals.get(x.s);
            if (l >= 0) emit(LOCAL, 1, l);
            else if (g != null) emit(GLOBAL, 1, g);
            else if (Script.OBJECTS.contains(x.s)) emit(OBJECT, 1, constant(x.s));
            else throw wrong(x, "There is no " + x.s + (functions.containsKey(x.s) || Script.BUILT_IN.containsKey(x.s) ? " without ( )" : ""));
            return;
        }
        if (x.type == SIGN) switch (x.s) {
            case "(": {
                expression();
                need(")");
                last = -1;
                return;
            }
            case "[": {
                int n = 0;
                while (!is("]")) {
                    expression();
                    if (++n > 1000) throw wrong(x, "At most 1000 things written in one list");
                    if (!skip(",")) break;
                }
                need("]");
                emit(LIST, 1 - n, n);
                return;
            }
            case "{": {
                int n = 0;
                while (!is("}")) {
                    Token k = next();
                    if (k.type != NAME && k.type != TEXT && k.type != WORD) throw wrong(k, "Expected a name, not " + shown(k));
                    emit(CONST, 1, constant(k.s));
                    need(":");
                    expression();
                    if (++n > 1000) throw wrong(x, "At most 1000 things written in one map");
                    if (!skip(",")) break;
                }
                need("}");
                emit(MAP, 1 - 2 * n, n);
                return;
            }
            default:
        }
        throw wrong(x, "Expected a value, not " + shown(x));
    }
}
