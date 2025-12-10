package mini;

import org.antlr.v4.runtime.CharStream;
import org.antlr.v4.runtime.CharStreams;
import org.antlr.v4.runtime.CommonTokenStream;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.List;

public class Main {

    public static void main(String[] args) throws Exception {
        Env global = createGlobalEnv();
        Eval eval = new Eval();

        if (args.length > 0) {
            String code = new String(Files.readAllBytes(Paths.get(args[0])));
            Expr program = parse(code);
            eval.eval(program, global);
        }

        BufferedReader br = new BufferedReader(new InputStreamReader(System.in));
        while (true) {
            System.out.print("> ");
            String line = br.readLine();
            if (line == null) {
                break;
            }
            line = line.trim();
            if (line.isEmpty()) {
                continue;
            }
            try {
                Expr program = parse(line);
                Value result = eval.eval(program, global);
                System.out.println(show(result));
            } catch (Exception ex) {
                System.out.println("Error: " + ex.getMessage());
            }
        }
    }

    private static Expr parse(String code) {
        CharStream input = CharStreams.fromString(code);
        MiniLispBLexer lexer = new MiniLispBLexer(input);
        CommonTokenStream tokens = new CommonTokenStream(lexer);
        MiniLispBParser parser = new MiniLispBParser(tokens);
        MiniLispBParser.ProgramContext tree = parser.program();
        AstBuilder builder = new AstBuilder();
        return builder.visitProgram(tree);
    }

    private static Env createGlobalEnv() {
        Env env = new Env(null);

        env.define("+", new NativeFn() {
            @Override
            public Value call(List<Value> args) {
                checkArity(args, 2, "+");
                int a = expectNumber(args.get(0), "+ left");
                int b = expectNumber(args.get(1), "+ right");
                return new NumberValue(a + b);
            }
        });

        env.define("-", new NativeFn() {
            @Override
            public Value call(List<Value> args) {
                checkArity(args, 2, "-");
                int a = expectNumber(args.get(0), "- left");
                int b = expectNumber(args.get(1), "- right");
                return new NumberValue(a - b);
            }
        });

        env.define("*", new NativeFn() {
            @Override
            public Value call(List<Value> args) {
                checkArity(args, 2, "*");
                int a = expectNumber(args.get(0), "* left");
                int b = expectNumber(args.get(1), "* right");
                return new NumberValue(a * b);
            }
        });

        env.define("/", new NativeFn() {
            @Override
            public Value call(List<Value> args) {
                checkArity(args, 2, "/");
                int a = expectNumber(args.get(0), "/ left");
                int b = expectNumber(args.get(1), "/ right");
                if (b == 0) {
                    throw new RuntimeException("Division by zero");
                }
                return new NumberValue(a / b);
            }
        });

        env.define("=", new NativeFn() {
            @Override
            public Value call(List<Value> args) {
                checkArity(args, 2, "=");
                Value a = args.get(0);
                Value b = args.get(1);
                return new BoolValue(equalsValue(a, b));
            }
        });

        env.define("<", new NativeFn() {
            @Override
            public Value call(List<Value> args) {
                checkArity(args, 2, "<");
                int a = expectNumber(args.get(0), "< left");
                int b = expectNumber(args.get(1), "< right");
                return new BoolValue(a < b);
            }
        });

        env.define(">", new NativeFn() {
            @Override
            public Value call(List<Value> args) {
                checkArity(args, 2, ">");
                int a = expectNumber(args.get(0), "> left");
                int b = expectNumber(args.get(1), "> right");
                return new BoolValue(a > b);
            }
        });

        env.define("print", new NativeFn() {
            @Override
            public Value call(List<Value> args) {
                for (Value v : args) {
                    System.out.println(show(v));
                }
                return NilValue.INSTANCE;
            }
        });

        env.define("str", new NativeFn() {
            @Override
            public Value call(List<Value> args) {
                StringBuilder sb = new StringBuilder();
                for (int i = 0; i < args.size(); i++) {
                    if (i > 0) {
                        sb.append(" ");
                    }
                    sb.append(show(args.get(i)));
                }
                return new StringValue(sb.toString());
            }
        });

        env.define("nth", new NativeFn() {
            @Override
            public Value call(List<Value> args) {
                checkArity(args, 2, "nth");
                int idx = expectNumber(args.get(0), "nth index");
                ListValue list = expectList(args.get(1), "nth list");
                if (idx < 0 || idx >= list.values.size()) {
                    throw new RuntimeException("Index out of range in nth");
                }
                return list.values.get(idx);
            }
        });

        env.define("head", new NativeFn() {
            @Override
            public Value call(List<Value> args) {
                checkArity(args, 1, "head");
                ListValue list = expectList(args.get(0), "head list");
                if (list.values.isEmpty()) {
                    throw new RuntimeException("Empty list in head");
                }
                return list.values.get(0);
            }
        });

        env.define("tail", new NativeFn() {
            @Override
            public Value call(List<Value> args) {
                checkArity(args, 1, "tail");
                ListValue list = expectList(args.get(0), "tail list");
                if (list.values.isEmpty()) {
                    throw new RuntimeException("Empty list in tail");
                }
                return new ListValue(list.values.subList(1, list.values.size()));
            }
        });

        return env;
    }

    private static void checkArity(List<Value> args, int n, String name) {
        if (args.size() != n) {
            throw new RuntimeException("Arity mismatch in " + name + ": expected " + n + " got " + args.size());
        }
    }

    private static int expectNumber(Value v, String ctx) {
        if (!(v instanceof NumberValue)) {
            throw new RuntimeException("Expected number in " + ctx);
        }
        return ((NumberValue) v).value;
    }

    private static ListValue expectList(Value v, String ctx) {
        if (!(v instanceof ListValue)) {
            throw new RuntimeException("Expected list in " + ctx);
        }
        return (ListValue) v;
    }

    private static boolean equalsValue(Value a, Value b) {
        if (a instanceof NumberValue && b instanceof NumberValue) {
            return ((NumberValue) a).value == ((NumberValue) b).value;
        }
        if (a instanceof StringValue && b instanceof StringValue) {
            return ((StringValue) a).value.equals(((StringValue) b).value);
        }
        if (a instanceof BoolValue && b instanceof BoolValue) {
            return ((BoolValue) a).value == ((BoolValue) b).value;
        }
        if (a instanceof NilValue && b instanceof NilValue) {
            return true;
        }
        if (a instanceof ListValue && b instanceof ListValue) {
            List<Value> la = ((ListValue) a).values;
            List<Value> lb = ((ListValue) b).values;
            if (la.size() != lb.size()) {
                return false;
            }
            for (int i = 0; i < la.size(); i++) {
                if (!equalsValue(la.get(i), lb.get(i))) {
                    return false;
                }
            }
            return true;
        }
        return a == b;
    }

    private static String show(Value v) {
        if (v instanceof NumberValue) {
            return Integer.toString(((NumberValue) v).value);
        }
        if (v instanceof StringValue) {
            return ((StringValue) v).value;
        }
        if (v instanceof BoolValue) {
            return ((BoolValue) v).value ? "true" : "false";
        }
        if (v instanceof NilValue) {
            return "nil";
        }
        if (v instanceof ListValue) {
            StringBuilder sb = new StringBuilder();
            sb.append("(list");
            for (Value e : ((ListValue) v).values) {
                sb.append(" ");
                sb.append(show(e));
            }
            sb.append(")");
            return sb.toString();
        }
        if (v instanceof FunctionValue) {
            return "<fn>";
        }
        if (v instanceof NativeFn) {
            return "<native-fn>";
        }
        return "<unknown>";
    }
}
