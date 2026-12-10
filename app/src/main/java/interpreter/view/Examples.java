package interpreter.view;

import interpreter.model.stmt.*;
import interpreter.model.exp.*;
import interpreter.model.type.*;
import interpreter.model.value.*;

public final class Examples {

    private Examples() {}

    private static IExp num(int n) {
        return new ValueExp(new IntValue(n));
    }

    public static final IStmt EX1 = new CompStmt(
            new VarDeclStmt("v", new IntType()),
            new CompStmt(
                    new AssignStmt("v", num(2)),
                    new PrintStmt(new VarExp("v"))
            )
    );

    public static final IStmt EX2 = new CompStmt(
            new VarDeclStmt("a", new IntType()),
            new CompStmt(
                    new VarDeclStmt("b", new IntType()),
                    new CompStmt(
                            new AssignStmt(
                                    "a",
                                    new ArithExp(
                                            ArithOp.ADD,
                                            num(2),
                                            new ArithExp(ArithOp.MUL, num(3), num(5))
                                    )
                            ),
                            new CompStmt(
                                    new AssignStmt(
                                            "b",
                                            new ArithExp(
                                                    ArithOp.ADD,
                                                    new VarExp("a"),
                                                    num(1)
                                            )
                                    ),
                                    new PrintStmt(new VarExp("b"))
                            )
                    )
            )
    );

    public static final IStmt EX3 = new CompStmt(
            new VarDeclStmt("a", new BoolType()),
            new CompStmt(
                    new VarDeclStmt("v", new IntType()),
                    new CompStmt(
                            new AssignStmt("a", new ValueExp(new BoolValue(true))),
                            new CompStmt(
                                    new IfStmt(
                                            new VarExp("a"),
                                            new AssignStmt("v", num(2)),
                                            new AssignStmt("v", num(3))
                                    ),
                                    new PrintStmt(new VarExp("v"))
                            )
                    )
            )
    );

    public static final IStmt EX4 = fileExample("test.in");

    public static final IStmt EX5 = sequence(
            new VarDeclStmt("a", new IntType()),
            new VarDeclStmt("b", new IntType()),
            new AssignStmt("a", new ValueExp(new IntValue(5))),
            new AssignStmt("b", new ValueExp(new IntValue(7))),
            new IfStmt(new RelationalExp(RelOp.LT, new VarExp("a"), new VarExp("b")),
                    new PrintStmt(new VarExp("a")), new PrintStmt(new VarExp("b")))
    );

    public static IStmt fileExample(String fileName) {
        var file = new VarExp("varf");
        var value = new VarExp("varc");
        return sequence(
                new VarDeclStmt("varf", new StringType()),
                new AssignStmt("varf", new ValueExp(new StringValue(fileName))),
                new OpenRFileStmt(file),
                new VarDeclStmt("varc", new IntType()),
                new ReadFileStmt(file, "varc"),
                new PrintStmt(value),
                new ReadFileStmt(file, "varc"),
                new PrintStmt(value),
                new CloseRFileStmt(file)
        );
    }

    private static IStmt sequence(IStmt... statements) {
        IStmt program = statements[statements.length - 1];
        for (int i = statements.length - 2; i >= 0; i--) {
            program = new CompStmt(statements[i], program);
        }
        return program;
    }
    private static final RefType REF_INT = new RefType(new IntType());
    private static final VarExp V = new VarExp("v");
    private static final VarExp A = new VarExp("a");
    private static final IStmt NESTED = sequence(new VarDeclStmt("v", REF_INT),
            new NewStmt("v", num(20)), new VarDeclStmt("a", new RefType(REF_INT)), new NewStmt("a", V));
    private static final IExp READ_V = new ReadHeapExp(V);
    private static final IExp READ_NESTED = new ReadHeapExp(new ReadHeapExp(A));

    public static final IStmt EX6 = sequence(NESTED, new PrintStmt(V), new PrintStmt(A));
    public static final IStmt EX7 = sequence(NESTED, new PrintStmt(READ_V),
            new PrintStmt(new ArithExp(ArithOp.ADD, READ_NESTED, num(5))));
    public static final IStmt EX8 = sequence(new VarDeclStmt("v", REF_INT), new NewStmt("v", num(20)),
            new PrintStmt(READ_V), new WriteHeapStmt("v", num(30)),
            new PrintStmt(new ArithExp(ArithOp.ADD, READ_V, num(5))));
    public static final IStmt EX9 = sequence(NESTED, new NewStmt("v", num(30)), new PrintStmt(READ_NESTED));
    public static final IStmt EX10 = sequence(new VarDeclStmt("v", new IntType()), new AssignStmt("v", num(4)),
            new WhileStmt(new RelationalExp(RelOp.GT, V, num(0)), sequence(new PrintStmt(V),
                    new AssignStmt("v", new ArithExp(ArithOp.SUB, V, num(1))))), new PrintStmt(V));


    public static final IStmt EX11 = sequence(
            new VarDeclStmt("v", new IntType()),
            new VarDeclStmt("a", REF_INT),
            new AssignStmt("v", num(10)),
            new NewStmt("a", num(22)),
            new ForkStmt(sequence(
                    new WriteHeapStmt("a", num(30)),
                    new AssignStmt("v", num(32)),
                    new PrintStmt(V),
                    new PrintStmt(READ_V)
            )),
            new PrintStmt(V),
            new PrintStmt(READ_V)
    );

    public static IStmt get(int number) {
        return switch (number) {
            case 1 -> EX1;
            case 2 -> EX2;
            case 3 -> EX3;
            case 4 -> EX4;
            case 5 -> EX5;
            case 6 -> EX6;
            case 7 -> EX7;
            case 8 -> EX8;
            case 9 -> EX9;
            case 10 -> EX10;
            case 11 -> EX11;

            default -> throw new IllegalArgumentException(
                    "Alege un exemplu intre 1 si 10."
            );
        };
    }
}