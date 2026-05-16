package src;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class Interpreter implements Stmt.Visitor<Void>, Expr.Visitor<Object> {
    private final TurtleCanvas canvas;
    private Environment environment = new Environment();
    private final Map<String, Stmt.Function> functions = new HashMap<>();

    public Interpreter(TurtleCanvas canvas) {
        this.canvas = canvas;
    }
    public void interpret(List<Stmt> statements) {
        try {
            for (Stmt statement : statements) {
                execute(statement);
            }
        } catch (Exception e) {
            System.err.println("Calisma zamani hatasi: " + e.getMessage());
        }
    }

    private void execute(Stmt stmt) { stmt.accept(this); }
    private Object evaluate(Expr expr) { return expr.accept(this); }

    @Override
    public Void visitTurtleStmt(Stmt.Turtle stmt) {
        Object arg = (stmt.argument != null) ? evaluate(stmt.argument) : null;
        double value = (arg instanceof Double) ? (Double)arg : 0.0;

        switch (stmt.command.type) {
            case FD: canvas.forward(value); break;
            case BK: canvas.backward(value); break; 
            case RT: canvas.right(value); break;
            case LT: canvas.left(value); break;
            case WAIT: canvas.waitTime((int)value); break;
            case COLOR: canvas.setColor((String)arg); break;
            case PENUP: canvas.setPenDown(false); break;
            case PENDOWN: canvas.setPenDown(true); break;
        }
        try {
        Thread.sleep(20); 
    } catch (InterruptedException e) {
        Thread.currentThread().interrupt();
    }
        return null;
    }

    @Override
    public Void visitVarStmt(Stmt.Var stmt) {
        Object value = null;
        if (stmt.initializer != null) {
            value = evaluate(stmt.initializer);
        }
        environment.define(stmt.name.lexeme, value);
        return null;
    }

    @Override
    public Void visitWhileStmt(Stmt.While stmt) {
        while (isTruthy(evaluate(stmt.condition))) {
            execute(stmt.body);
        }
        return null;
    }

    @Override
    public Void visitIfStmt(Stmt.If stmt) {
        if (isTruthy(evaluate(stmt.condition))) {
            execute(stmt.thenBranch);
        } else if (stmt.elseBranch != null) {
            execute(stmt.elseBranch);
        }
        return null;
    }

    @Override
    public Void visitBlockStmt(Stmt.Block stmt) {
        executeBlock(stmt.statements, new Environment(environment));
        return null;
    }

    @Override
    public Void visitFunctionStmt(Stmt.Function stmt) {
        functions.put(stmt.name.lexeme, stmt);
        return null;
    }

    public void executeBlock(List<Stmt> statements, Environment env) {
        Environment previous = this.environment;
        try {
            this.environment = env;
            for (Stmt statement : statements) {
                execute(statement);
            }
        } finally {
            this.environment = previous;
        }
    }

    @Override
    public Object visitBinaryExpr(Expr.Binary expr) {
        Object left = evaluate(expr.left);
        Object right = evaluate(expr.right);
        switch (expr.operator.type) {
            case PLUS: return (double)left + (double)right;
            case MINUS: return (double)left - (double)right;
            case STAR: return (double)left * (double)right;
            case SLASH: return (double)left / (double)right;
            case GREATER: return (double)left > (double)right;
            case LESS: return (double)left < (double)right;
            case EQUAL_EQUAL: return left.equals(right);
        }
        return null;
    }

    @Override
    public Object visitLiteralExpr(Expr.Literal expr) { return expr.value; }

    @Override
    public Object visitVariableExpr(Expr.Variable expr) { return environment.get(expr.name); }

    @Override
    public Object visitAssignExpr(Expr.Assign expr) {
        Object value = evaluate(expr.value);
        environment.assign(expr.name, value);
        return value;
    }

    @Override
    public Object visitCallExpr(Expr.Call expr) {
        Expr.Variable var = (Expr.Variable)expr.callee;
        Stmt.Function function = functions.get(var.name.lexeme);
        Environment env = new Environment(environment);
        for (int i = 0; i < function.params.size(); i++) {
            env.define(function.params.get(i).lexeme, evaluate(expr.arguments.get(i)));
        }
        try {
            executeBlock(function.body, env);
        } catch (ReturnException e) {
            return e.value;
        }
        return null;
    }

    @Override public Object visitGroupingExpr(Expr.Grouping expr) { return evaluate(expr.expression); }
    @Override public Object visitUnaryExpr(Expr.Unary expr) { return null; }
    @Override public Void visitExpressionStmt(Stmt.Expression stmt) { evaluate(stmt.expression); return null; }

    private boolean isTruthy(Object object) {
        if (object == null) return false;
        if (object instanceof Boolean) return (boolean)object;
        return true;
    }
}