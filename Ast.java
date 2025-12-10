package mini;

import java.util.List;

public interface Expr {}

class ProgramExpr implements Expr {
    public final List<Expr> exprs;
    public ProgramExpr(List<Expr> exprs) {
        this.exprs = exprs;
    }
}

class NumberExpr implements Expr {
    public final int value;
    public NumberExpr(int value) {
        this.value = value;
    }
}

class StringExpr implements Expr {
    public final String value;
    public StringExpr(String value) {
        this.value = value;
    }
}

class BoolExpr implements Expr {
    public final boolean value;
    public BoolExpr(boolean value) {
        this.value = value;
    }
}

class SymbolExpr implements Expr {
    public final String name;
    public SymbolExpr(String name) {
        this.name = name;
    }
}

class CallExpr implements Expr {
    public final String funcName;
    public final List<Expr> args;
    public CallExpr(String funcName, List<Expr> args) {
        this.funcName = funcName;
        this.args = args;
    }
}

class DefExpr implements Expr {
    public final String name;
    public final Expr value;
    public DefExpr(String name, Expr value) {
        this.name = name;
        this.value = value;
    }
}

class ListExpr implements Expr {
    public final List<Expr> elements;
    public ListExpr(List<Expr> elements) {
        this.elements = elements;
    }
}

class LetExpr implements Expr {
    public final List<String> names;
    public final List<Expr> values;
    public final Expr body;
    public LetExpr(List<String> names, List<Expr> values, Expr body) {
        this.names = names;
        this.values = values;
        this.body = body;
    }
}

class FnExpr implements Expr {
    public final String name;
    public final List<String> params;
    public final List<Expr> body;
    public FnExpr(String name, List<String> params, List<Expr> body) {
        this.name = name;
        this.params = params;
        this.body = body;
    }
}
