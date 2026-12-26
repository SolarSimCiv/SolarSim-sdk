package net.notaglitch.solarsim.api.script;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import static net.notaglitch.solarsim.api.script.ScriptOp.*;

/**
 * Runs a script. It keeps its own stack, so a script can't use up a console's, and counts its steps, so it can't hang the
 * game: the same number everywhere, never a time. Numbers are always finite.
 */
final class ScriptMachine {
    /** what the functions that reach the game do */
    interface World {
        Object object(String name);
        void say(String text);
        void print(String text);
        void save(String key, Object value);
        /** {@link ScriptObject#UNKNOWN} when nothing was saved */
        Object load(String key);
        void plan(String task, double day, double every);
        boolean unplan(String task);
        double random();
        boolean supports(String capability);
        String mod();
    }

    private static final int STACK = 4096, DEPTH = 100;
    /** stands in {@link #ref} where the value is the number in {@link #num} */
    private static final Object NUMBER = new Object();

    private static final class Each {
        final Object[] items;
        int at;
        Each(Object[] items) { this.items = items; }
    }

    private final Script script;
    private final World world;
    private final Object[] globals, constants;
    private final double[] num = new double[STACK];
    private final Object[] ref = new Object[STACK];
    private final Script.Code[] callers = new Script.Code[DEPTH];
    private final int[] callerAt = new int[DEPTH], callerBase = new int[DEPTH];
    /** the next free place, the calls under way, and the steps left; kept when the game calls back in the middle */
    private int top, depth, running, left;
    /** the highest place used since the stack was last tidied */
    private int peak;

    ScriptMachine(Script script, World world) {
        this.script = script;
        this.world = world;
        this.globals = new Object[script.globals.size()];
        this.constants = script.constants.toArray();
    }

    /** works out the top-level values */
    void start(int steps) {
        run(script.start, steps);
        for (Object o : globals) fix(o);
    }

    private static void fix(Object from) {
        List<Object> left = new ArrayList<>(); // not one inside another: they may be nested deeply
        left.add(from);
        while (!left.isEmpty()) {
            Object o = left.remove(left.size() - 1);
            if (o instanceof ScriptList && !((ScriptList) o).fixed) {
                ((ScriptList) o).fixed = true;
                left.addAll(((ScriptList) o).items);
            } else if (o instanceof ScriptMap && !((ScriptMap) o).fixed) {
                ((ScriptMap) o).fixed = true;
                left.addAll(((ScriptMap) o).items.values());
            }
        }
    }

    /** @param steps that it may take; when it is called in the middle of another, what that one has left */
    Object run(int function, int steps, Object... with) {
        int wasTop = top, wasDepth = depth;
        if (running++ == 0) left = steps;
        Script.Code[] now = new Script.Code[1];
        int[] at = new int[1];
        try {
            return go(script.codes.get(function), with, now, at);
        } catch (ScriptException e) {
            if (e.file() != null || now[0] == null) throw e;
            throw new ScriptException(now[0].file, now[0].lines[Math.min(at[0], now[0].lines.length - 1)], e.getMessage());
        } catch (IllegalArgumentException | IllegalStateException | UnsupportedOperationException e) { // the game says no
            if (now[0] == null) throw e;
            throw new ScriptException(now[0].file, now[0].lines[Math.min(at[0], now[0].lines.length - 1)], e.getMessage());
        } finally {
            running--;
            Arrays.fill(ref, wasTop, Math.max(wasTop, peak), null);
            peak = wasTop;
            for (int i = wasDepth; i < DEPTH && callers[i] != null; i++) callers[i] = null;
            top = wasTop;
            depth = wasDepth;
        }
    }

    private void set(int i, Object v) {
        if (v instanceof Double) {
            double d = (Double) v;
            if (Double.isNaN(d) || Double.isInfinite(d)) throw new ScriptException("The game gave a number that isn't one");
            num[i] = d;
            ref[i] = NUMBER;
        } else ref[i] = v;
    }

    private Object value(int i) { return ref[i] == NUMBER ? (Object) num[i] : ref[i]; }

    private double number(int i, String what) {
        if (ref[i] != NUMBER) throw new ScriptException(what + " needs a number, not " + ScriptText.kind(ref[i]));
        return num[i];
    }

    private boolean yes(int i) { return ref[i] != null && ref[i] != Boolean.FALSE && !Boolean.FALSE.equals(ref[i]); }

    private static double finite(double d) {
        if (Double.isNaN(d) || Double.isInfinite(d)) throw new ScriptException("This comes to no number: too large, or a division by 0");
        return d;
    }

    private void spend(int steps) {
        left -= steps;
        if (left < 0) {
            left = 0;
            throw new ScriptException("Stopped: this takes too many steps");
        }
    }

    private boolean same(int a, int b) {
        Object x = ref[a], y = ref[b];
        if (x == NUMBER || y == NUMBER) return x == y && num[a] == num[b];
        if (x instanceof ScriptObject && y instanceof ScriptObject) return ((ScriptObject) x).same((ScriptObject) y);
        return x == y || x != null && x.equals(y);
    }

    private Object go(Script.Code c, Object[] with, Script.Code[] now, int[] where) {
        int base = top, bottom = depth, sp = base, pc = 0;
        for (int i = 0; i < c.params; i++) set(base + i, i < with.length ? with[i] : null);
        for (int i = c.params; i < c.slots; i++) ref[base + i] = null;
        sp = base + c.slots;
        now[0] = c;
        if (sp + c.room > STACK) throw new ScriptException("Too many calls inside one another");
        peak = Math.max(peak, sp + c.room);
        int[] ops = c.ops;
        while (true) {
            where[0] = pc;
            if (--left < 0) spend(0);
            switch (ops[pc++]) {
                case CONST: set(sp++, constants[ops[pc++]]); break;
                case NULL: ref[sp++] = null; break;
                case TRUE: ref[sp++] = Boolean.TRUE; break;
                case FALSE: ref[sp++] = Boolean.FALSE; break;
                case LOCAL: {
                    int i = base + ops[pc++];
                    ref[sp] = ref[i];
                    num[sp++] = num[i];
                    break;
                }
                case SET: {
                    int i = base + ops[pc++];
                    ref[i] = ref[--sp];
                    num[i] = num[sp];
                    break;
                }
                case GLOBAL: set(sp++, globals[ops[pc++]]); break;
                case SET_GLOBAL: globals[ops[pc++]] = value(--sp); break;
                case OBJECT: top = sp; ref[sp++] = world.object((String) constants[ops[pc++]]); break;
                case POP: sp--; break;
                case ADD: {
                    sp--;
                    if (ref[sp - 1] == NUMBER && ref[sp] == NUMBER) num[sp - 1] = finite(num[sp - 1] + num[sp]);
                    else if (ref[sp - 1] instanceof String || ref[sp] instanceof String) {
                        String s = ScriptText.text(value(sp - 1)) + ScriptText.text(value(sp));
                        long1(s);
                        ref[sp - 1] = s;
                    } else if (ref[sp - 1] instanceof ScriptList && ref[sp] instanceof ScriptList) { // a new list of both
                        ScriptList both = new ScriptList();
                        for (int i = 0; i < 2; i++) for (Object o : ((ScriptList) ref[sp - 1 + i]).items) both.add(o);
                        spend(both.items.size() / 8);
                        ref[sp - 1] = both;
                    } else throw new ScriptException("Can't add " + ScriptText.kind(value(sp)) + " to " + ScriptText.kind(value(sp - 1)));
                    break;
                }
                case SUB: sp--; num[sp - 1] = finite(number(sp - 1, "-") - number(sp, "-")); break;
                case MUL: sp--; num[sp - 1] = finite(number(sp - 1, "*") * number(sp, "*")); break;
                case DIV: sp--; num[sp - 1] = finite(number(sp - 1, "/") / number(sp, "/")); break;
                case REM: sp--; num[sp - 1] = finite(number(sp - 1, "%") % number(sp, "%")); break;
                case NEG: num[sp - 1] = -number(sp - 1, "-"); break;
                case NOT: ref[sp - 1] = yes(sp - 1) ? Boolean.FALSE : Boolean.TRUE; break;
                case EQ: sp--; ref[sp - 1] = same(sp - 1, sp) ? Boolean.TRUE : Boolean.FALSE; break;
                case NE: sp--; ref[sp - 1] = same(sp - 1, sp) ? Boolean.FALSE : Boolean.TRUE; break;
                case LT: sp--; ref[sp - 1] = number(sp - 1, "<") < number(sp, "<") ? Boolean.TRUE : Boolean.FALSE; break;
                case LE: sp--; ref[sp - 1] = number(sp - 1, "<=") <= number(sp, "<=") ? Boolean.TRUE : Boolean.FALSE; break;
                case GT: sp--; ref[sp - 1] = number(sp - 1, ">") > number(sp, ">") ? Boolean.TRUE : Boolean.FALSE; break;
                case GE: sp--; ref[sp - 1] = number(sp - 1, ">=") >= number(sp, ">=") ? Boolean.TRUE : Boolean.FALSE; break;
                case JUMP: pc = ops[pc]; break;
                case JUMP_IF_NOT: pc = yes(--sp) ? pc + 1 : ops[pc]; break;
                case AND: if (yes(sp - 1)) { sp--; pc++; } else pc = ops[pc]; break;
                case OR: if (yes(sp - 1)) pc = ops[pc]; else { sp--; pc++; } break;
                case GET: {
                    String name = (String) constants[ops[pc++]];
                    top = sp;
                    set(sp - 1, get(value(sp - 1), name));
                    break;
                }
                case INDEX: {
                    sp--;
                    Object of = value(sp - 1);
                    if (of instanceof ScriptList) {
                        ScriptList l = (ScriptList) of;
                        set(sp - 1, l.items.get(l.index(number(sp, "A place in a list"))));
                    } else if (of instanceof ScriptMap) set(sp - 1, ((ScriptMap) of).items.get(key(sp)));
                    else throw new ScriptException("There are no places in " + ScriptText.kind(of));
                    break;
                }
                case SET_INDEX: {
                    sp -= 3;
                    Object of = value(sp);
                    if (of instanceof ScriptList) {
                        ScriptList l = (ScriptList) of;
                        l.change();
                        l.items.set(l.index(number(sp + 1, "A place in a list")), value(sp + 2));
                    } else if (of instanceof ScriptMap) ((ScriptMap) of).put(key(sp + 1), value(sp + 2));
                    else throw new ScriptException("There are no places in " + ScriptText.kind(of));
                    break;
                }
                case CALL: {
                    Script.Code f = script.codes.get(ops[pc++]);
                    int n = ops[pc++];
                    if (n != f.params) throw new ScriptException(f.name + "() takes " + f.params + (f.params == 1 ? " value" : " values") + ", not " + n);
                    if (depth == DEPTH) throw new ScriptException("Too many calls inside one another");
                    callers[depth] = c;
                    callerAt[depth] = pc;
                    callerBase[depth++] = base;
                    base = sp - n;
                    if (base + f.slots + f.room > STACK) throw new ScriptException("Too many calls inside one another");
                    for (int i = n; i < f.slots; i++) ref[base + i] = null;
                    sp = base + f.slots;
                    peak = Math.max(peak, sp + f.room);
                    now[0] = c = f;
                    ops = c.ops;
                    pc = 0;
                    break;
                }
                case RETURN: {
                    if (depth == bottom) return value(sp - 1);
                    ref[base] = ref[sp - 1];
                    num[base] = num[sp - 1];
                    sp = base + 1;
                    now[0] = c = callers[--depth];
                    pc = callerAt[depth];
                    base = callerBase[depth];
                    ops = c.ops;
                    break;
                }
                case CALL_BUILT_IN: {
                    int f = ops[pc++], n = ops[pc++];
                    top = sp;
                    sp -= n;
                    set(sp, builtIn(f, sp, n));
                    sp++;
                    break;
                }
                case CALL_METHOD: {
                    String name = (String) constants[ops[pc++]];
                    int n = ops[pc++];
                    top = sp;
                    sp -= n;
                    Object[] args = new Object[n];
                    for (int i = 0; i < n; i++) args[i] = value(sp + i);
                    set(sp - 1, method(value(sp - 1), name, args));
                    break;
                }
                case LIST: {
                    int n = ops[pc++];
                    ScriptList l = new ScriptList();
                    sp -= n;
                    for (int i = 0; i < n; i++) l.add(value(sp + i));
                    ref[sp++] = l;
                    break;
                }
                case MAP: {
                    int n = ops[pc++];
                    ScriptMap m = new ScriptMap();
                    sp -= 2 * n;
                    for (int i = 0; i < n; i++) m.put((String) ref[sp + 2 * i], value(sp + 2 * i + 1));
                    ref[sp++] = m;
                    break;
                }
                case EACH: {
                    Object of = value(sp - 1);
                    Object[] items = of instanceof ScriptList ? ((ScriptList) of).items.toArray() : of instanceof ScriptMap ? ((ScriptMap) of).items.keySet().toArray() : null;
                    if (items == null) throw new ScriptException("Can't go through " + ScriptText.kind(of) + " with for");
                    spend(items.length / 8);
                    ref[sp - 1] = new Each(items);
                    break;
                }
                case NEXT: {
                    Each e = (Each) ref[sp - 1];
                    if (e.at < e.items.length) {
                        set(sp - 1, e.items[e.at++]);
                        pc++;
                    } else {
                        sp--;
                        pc = ops[pc];
                    }
                    break;
                }
                default: throw new IllegalStateException("Bad instruction");
            }
        }
    }

    private String key(int i) {
        Object k = value(i);
        if (k instanceof String) return (String) k;
        if (k instanceof Double) return ScriptText.number((Double) k);
        throw new ScriptException("Names in a map are text or numbers, not " + ScriptText.kind(k));
    }

    /** a long text costs steps, and there is a longest */
    private void long1(String s) {
        if (s.length() > ScriptText.MAX) throw new ScriptException("A text has at most " + ScriptText.MAX + " letters");
        spend(s.length() / 16);
    }

    // ---------------------------------------------------------------- what things have

    private Object get(Object of, String name) {
        if (of instanceof ScriptMap) return ((ScriptMap) of).items.get(name);
        if (name.equals("size") && !(of instanceof ScriptObject)) return size(of);
        if (of instanceof ScriptObject) {
            Object v = ((ScriptObject) of).get(name);
            if (v != ScriptObject.UNKNOWN) return v;
            throw new ScriptException("A " + ((ScriptObject) of).kind() + " has no " + name);
        }
        throw new ScriptException((of == null ? "There is nothing here (null), so no " : ScriptText.kind(of) + " has no ") + name);
    }

    private static double size(Object of) {
        if (of instanceof ScriptList) return ((ScriptList) of).items.size();
        if (of instanceof ScriptMap) return ((ScriptMap) of).items.size();
        if (of instanceof String) return ((String) of).length();
        throw new ScriptException("There is no size of " + ScriptText.kind(of));
    }

    private Object method(Object of, String name, Object[] args) {
        ScriptArgs a = new ScriptArgs(name, world.mod(), args);
        Object out = ScriptObject.UNKNOWN;
        if (of instanceof ScriptObject) {
            spend(10);
            out = ((ScriptObject) of).call(name, a);
            if (out instanceof ScriptList) spend(((ScriptList) out).items.size());
        } else if (of instanceof ScriptList) out = list((ScriptList) of, name, a);
        else if (of instanceof ScriptMap) out = map((ScriptMap) of, name, a);
        else if (of instanceof String) out = text((String) of, name, a);
        if (out != ScriptObject.UNKNOWN) return out;
        throw new ScriptException(of == null ? "There is nothing here (null), so no " + name + "()" : (of instanceof ScriptObject ? "A " + ((ScriptObject) of).kind() : ScriptText.kind(of)) + " has no " + name + "()");
    }

    private static boolean equal(Object x, Object y) {
        if (x instanceof Double && y instanceof Double) return ((Double) x).doubleValue() == ((Double) y).doubleValue();
        if (x instanceof ScriptObject && y instanceof ScriptObject) return ((ScriptObject) x).same((ScriptObject) y);
        return x == y || x != null && x.equals(y);
    }

    private Object list(ScriptList l, String name, ScriptArgs a) {
        spend(l.items.size() / 8);
        switch (name) {
            case "add": a.count(1, 1); l.add(a.any(0)); return null;
            case "remove": {
                a.count(1, 1);
                l.change();
                return l.items.remove(l.index(a.num(0)));
            }
            case "contains": case "find": {
                a.count(1, 1);
                int at = -1;
                for (int i = 0; i < l.items.size() && at < 0; i++) if (equal(l.items.get(i), a.any(0))) at = i;
                return name.equals("find") ? (Object) (double) at : (Object) (at >= 0);
            }
            case "join": {
                a.count(1, 1);
                StringBuilder b = new StringBuilder();
                for (int i = 0; i < l.items.size(); i++) {
                    if (i > 0) b.append(a.text(0));
                    b.append(ScriptText.text(l.items.get(i)));
                    if (b.length() > ScriptText.MAX) break;
                }
                long1(b.toString());
                return b.toString();
            }
            case "sorted": { // numbers or texts, smallest first; or maps, by the number they have under a name
                a.count(0, 1);
                String by = a.count() == 1 ? a.text(0) : null;
                int n = l.items.size();
                spend(n * 8);
                Object[] keys = new Object[n];
                List<Integer> order = new ArrayList<>();
                for (int i = 0; i < n; i++) {
                    keys[i] = by == null ? l.items.get(i) : get(l.items.get(i), by);
                    if (!(keys[i] instanceof Double) && !(keys[i] instanceof String) || keys[i].getClass() != keys[0].getClass()) throw new ScriptException("Only numbers, or only texts, can be put in order");
                    order.add(i);
                }
                order.sort((x, y) -> keys[x] instanceof Double ? Double.compare((Double) keys[x], (Double) keys[y]) : ((String) keys[x]).compareTo((String) keys[y]));
                ScriptList out = new ScriptList();
                for (int i : order) out.add(l.items.get(i));
                return out;
            }
            default: return ScriptObject.UNKNOWN;
        }
    }

    private Object map(ScriptMap m, String name, ScriptArgs a) {
        spend(m.items.size() / 8);
        switch (name) {
            case "has": a.count(1, 1); return m.items.containsKey(a.text(0));
            case "remove": {
                a.count(1, 1);
                if (m.fixed) m.put("", null); // says why not
                return m.items.remove(a.text(0));
            }
            case "keys": a.count(0, 0); return ScriptList.of(m.items.keySet());
            case "values": a.count(0, 0); return ScriptList.of(m.items.values());
            default: return ScriptObject.UNKNOWN;
        }
    }

    private Object text(String s, String name, ScriptArgs a) {
        spend(s.length() / 16);
        switch (name) {
            case "contains": a.count(1, 1); return s.contains(a.text(0));
            case "startsWith": a.count(1, 1); return s.startsWith(a.text(0));
            case "endsWith": a.count(1, 1); return s.endsWith(a.text(0));
            case "part": { // from, and up to but not with
                a.count(1, 2);
                int from = Math.max(0, Math.min(s.length(), a.whole(0))), to = a.count() == 2 ? Math.max(from, Math.min(s.length(), a.whole(1))) : s.length();
                return s.substring(from, to);
            }
            case "split": {
                a.count(1, 1);
                String by = a.text(0);
                if (by.isEmpty()) throw new ScriptException("split() needs something to split at");
                ScriptList out = new ScriptList();
                int from = 0;
                for (int i; (i = s.indexOf(by, from)) >= 0; from = i + by.length()) out.add(s.substring(from, i));
                out.add(s.substring(from));
                return out;
            }
            default: return ScriptObject.UNKNOWN;
        }
    }

    // ---------------------------------------------------------------- the functions every script has

    private Object builtIn(int f, int at, int n) {
        String name = Script.BUILT_IN_NAMES.get(f);
        switch (name) {
            case "abs": return Math.abs(number(at, "abs()"));
            case "floor": return Math.floor(number(at, "floor()"));
            case "ceil": return -Math.floor(-number(at, "ceil()"));
            case "round": return Math.floor(number(at, "round()") + 0.5);
            case "sqrt": return finite(Math.sqrt(number(at, "sqrt()")));
            case "exp": return ScriptMath.exp(number(at, "exp()"));
            case "log": return ScriptMath.log(number(at, "log()"));
            case "sin": return ScriptMath.sin(number(at, "sin()"), 0);
            case "cos": return ScriptMath.sin(number(at, "cos()"), 1);
            case "pow": return finite(ScriptMath.pow(number(at, "pow()"), number(at + 1, "pow()")));
            case "atan2": return ScriptMath.atan2(number(at, "atan2()"), number(at + 1, "atan2()"));
            case "min": case "max": {
                double best = number(at, "min() and max()");
                for (int i = 1; i < n; i++) {
                    double x = number(at + i, "min() and max()");
                    if (name.equals("min") ? x < best : x > best) best = x;
                }
                return best;
            }
            case "clamp": {
                double x = number(at, "clamp()"), low = number(at + 1, "clamp()"), high = number(at + 2, "clamp()");
                return x < low ? low : x > high ? high : x;
            }
            case "text": {
                String s = ScriptText.text(value(at));
                long1(s);
                return s;
            }
            case "number": {
                Object v = value(at);
                return v instanceof Double ? v : v instanceof String ? ScriptText.parse(((String) v).trim()) : null;
            }
            case "range": { // up to but not with the second
                double from = n == 1 ? 0 : number(at, "range()"), to = number(at + n - 1, "range()");
                ScriptList l = new ScriptList();
                if (to - from > ScriptList.MAX) throw new ScriptException("range() goes over at most " + ScriptList.MAX + " numbers");
                spend((int) Math.max(0, (to - from) / 4));
                for (double x = from; x < to; x++) l.add(x);
                return l;
            }
            case "size": return size(value(at));
            case "supports": return world.supports(string(at, "supports()"));
            case "say": spend(200); world.say(ScriptText.text(value(at))); return null;
            case "print": spend(200); world.print(ScriptText.text(value(at))); return null;
            case "save": {
                String key = string(at, "save()");
                spend(50);
                world.save(key, value(at + 1));
                return null;
            }
            case "load": {
                spend(50);
                Object v = world.load(string(at, "load()"));
                return v != ScriptObject.UNKNOWN ? v : n == 2 ? value(at + 1) : null;
            }
            case "plan": world.plan(string(at, "plan()"), number(at + 1, "plan()"), n == 3 ? number(at + 2, "plan()") : 0); return null;
            case "unplan": return world.unplan(string(at, "unplan()"));
            case "random": { // 0 to 1, or a whole number below the one given, or from the first to the second
                double r = world.random();
                if (n == 0) return r;
                double low = n == 1 ? 0 : number(at, "random()"), count = number(at + n - 1, "random()") - low + (n == 1 ? 0 : 1);
                if (count != Math.floor(count) || low != Math.floor(low) || count < 1 || count > 1e9) throw new ScriptException("random() needs whole numbers, the smaller first");
                return low + Math.min(count - 1, Math.floor(r * count));
            }
            case "chance": return world.random() < number(at, "chance()");
            default: throw new IllegalStateException(name);
        }
    }

    private String string(int i, String what) {
        if (!(ref[i] instanceof String)) throw new ScriptException(what + " needs a name as text, not " + ScriptText.kind(value(i)));
        return (String) ref[i];
    }
}
