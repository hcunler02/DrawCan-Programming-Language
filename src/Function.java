package src;
import java.util.List;
public class Function implements Callable {
    private final Stmt.Function declaration;
    private final Environment closure;

    public Function(Stmt.Function declaration, Environment closure) {
        this.declaration = declaration;
        this.closure = closure; 
    }
    @Override
    public Object call(Interpreter interpreter, List<Object> arguments) {
        Environment environment = new Environment(closure);
        for (int i = 0; i < declaration.params.size(); i++) {
           
            environment.define(declaration.params.get(i).lexeme, arguments.get(i), false); 
        }
        try {
            interpreter.executeBlock(declaration.body, environment);
        } catch (ReturnException returnValue) {
            return returnValue.value;
        }
        return null;
    }
    @Override public int arity() { return declaration.params.size(); }
    @Override public String toString() { return "<fonksiyon " + declaration.name.lexeme + ">"; }
}