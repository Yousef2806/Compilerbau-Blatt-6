package mini;

import java.util.ArrayList;
import java.util.List;

public class AstBuilder extends MiniLispBBaseVisitor<Expr> {

    @Override
    public Expr visitProgram(MiniLispBParser.ProgramContext ctx) {
        List<Expr> exprs = new ArrayList<>();
        for (var e : ctx.expr()) {
            exprs.add(visit(e));
        }
        return new ProgramExpr(exprs);
    }

    @Override
    public Expr visitLiteral(MiniLispBParser.LiteralContext ctx) {
        if (ctx.NUMBER() != null) {
            int val = Integer.parseInt(ctx.NUMBER().getText());
            return new NumberExpr(val);
        }
        if (ctx.STRING() != null) {
            String text = ctx.STRING().getText();
            String inner = text.substring(1, text.length() - 1);
            return new StringExpr(inner);
        }
        if (ctx.TRUE() != null) {
            return new BoolExpr(true);
        }
        return new BoolExpr(false);
    }

    @Override
    public Expr visitSymbol(MiniLispBParser.SymbolContext ctx) {
        return new SymbolExpr(ctx.ID().getText());
    }

    @Override
    public Expr visitList(MiniLispBParser.ListContext ctx) {
        List<Expr> elements = new ArrayList<>();
        for (var e : ctx.expr()) {
            elements.add(visit(e));
        }
        return new ListExpr(elements);
    }

    @Override
    public Expr visitDef(MiniLispBParser.DefContext ctx) {
        String name = ctx.symbol().ID().getText();
        Expr value = visit(ctx.expr());
        return new DefExpr(name, value);
    }

    @Override
    public Expr visitFn(MiniLispBParser.FnContext ctx) {
        List<MiniLispBParser.SymbolContext> syms = ctx.symbol();
        String name = syms.get(0).ID().getText();
        List<String> params = new ArrayList<>();
        for (int i = 1; i < syms.size(); i++) {
            params.add(syms.get(i).ID().getText());
        }
        List<Expr> body = new ArrayList<>();
        for (var e : ctx.expr()) {
            body.add(visit(e));
        }
        return new FnExpr(name, params, body);
    }

    @Override
    public Expr visitLet(MiniLispBParser.LetContext ctx) {
        List<String> names = new ArrayList<>();
        List<Expr> values = new ArrayList<>();
        for (var b : ctx.binding()) {
            names.add(b.symbol().ID().getText());
            values.add(visit(b.expr()));
        }
        Expr body = visit(ctx.expr());
        return new LetExpr(names, values, body);
    }

    @Override
    public Expr visitFcall(MiniLispBParser.FcallContext ctx) {
        String funcName = ctx.ID() != null ? ctx.ID().getText() : ctx.OP().getText();
        List<Expr> args = new ArrayList<>();
        for (var e : ctx.expr()) {
            args.add(visit(e));
        }
        if (isOperator(funcName) && args.size() > 2) {
            return desugarOperatorCall(funcName, args);
        }
        return new CallExpr(funcName, args);
    }

    private boolean isOperator(String n) {
        return n.equals("+") || n.equals("-") || n.equals("*") || n.equals("/")
                || n.equals("=") || n.equals("<") || n.equals(">");
    }

    private Expr desugarOperatorCall(String op, List<Expr> args) {
        Expr acc = new CallExpr(op, List.of(args.get(0), args.get(1)));
        for (int i = 2; i < args.size(); i++) {
            acc = new CallExpr(op, List.of(acc, args.get(i)));
        }
        return acc;
    }
}
