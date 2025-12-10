package mini;

import java.util.ArrayList;
import java.util.List;

public class Eval {

    public Value eval(Expr expr, Env env) {
        if (expr instanceof ProgramExpr) {
            Value last = NilValue.INSTANCE;
            for (Expr e : ((ProgramExpr) expr).exprs) {
                last = eval(e, env);
            }
            return last;
        }

        if (expr instanceof NumberExpr) {
            return new NumberValue(((NumberExpr) expr).value);
        }

        if (expr instanceof StringExpr) {
            return new StringValue(((StringExpr) expr).value);
        }

        if (expr instanceof BoolExpr) {
            return new BoolValue(((BoolExpr) expr).value);
        }

        if (expr instanceof SymbolExpr) {
            String name = ((SymbolExpr) expr).name;
            return env.get(name);
        }

        if (expr instanceof ListExpr) {
            List<Value> vals = new ArrayList<>();
            for (Expr e : ((ListExpr) expr).elements) {
                vals.add(eval(e, env));
            }
            return new ListValue(vals);
        }

        if (expr instanceof DefExpr) {
            DefExpr d = (DefExpr) expr;
            Value v = eval(d.value, env);
            env.define(d.name, v);
            return v;
        }

        if (expr instanceof LetExpr) {
            LetExpr le = (LetExpr) expr;
            Env local = new Env(env);
            for (int i = 0; i < le.names.size(); i++) {
                Value v = eval(le.values.get(i), env);
                local.define(le.names.get(i), v);
            }
            return eval(le.body, local);
        }

        if (expr instanceof FnExpr) {
            FnExpr fn = (FnExpr) expr;
            FunctionValue fv = new FunctionValue(fn.params, fn.body, env);
            env.define(fn.name, fv);
            return fv;
        }

        if (expr instanceof CallExpr) {
            return call((CallExpr) expr, env);
        }

        throw new RuntimeException("Unknown expr");
    }

    private Value call(CallExpr ce, Env env) {
        if (ce.funcName.equals("do")) {
            Value last = NilValue.INSTANCE;
            for (Expr e : ce.args) {
                last = eval(e, env);
            }
            return last;
        }

        Value fn = env.get(ce.funcName);
        List<Value> args = new ArrayList<>();
        for (Expr a : ce.args) {
            args.add(eval(a, env));
        }

        if (fn instanceof NativeFn) {
            return ((NativeFn) fn).call(args);
        }

        if (fn instanceof FunctionValue) {
            FunctionValue f = (FunctionValue) fn;
            if (f.params.size() != args.size()) {
                throw new RuntimeException("Arity mismatch in call to " + ce.funcName);
            }
            Env local = new Env(f.closure);
            for (int i = 0; i < args.size(); i++) {
                local.define(f.params.get(i), args.get(i));
            }
            Value last = NilValue.INSTANCE;
            for (Expr bodyExpr : f.body) {
                last = eval(bodyExpr, local);
            }
            return last;
        }

        throw new RuntimeException("Not a function: " + ce.funcName);
    }
}
