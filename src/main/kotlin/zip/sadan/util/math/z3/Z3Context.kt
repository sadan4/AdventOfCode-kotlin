package zip.sadan.util.math.z3

import com.microsoft.z3.ArithExpr
import com.microsoft.z3.BoolExpr
import com.microsoft.z3.Context;
import com.microsoft.z3.Expr
import com.microsoft.z3.IntNum
import com.microsoft.z3.Model
import com.microsoft.z3.RatNum
import com.microsoft.z3.RealExpr
import com.microsoft.z3.RealSort
import com.microsoft.z3.Solver
import com.microsoft.z3.Status

class Z3Context : AutoCloseable {
    val cx = Context();
    private val vars = HashMap<String, RealExpr>();
    val solver: Solver by lazy {
        cx.mkSolver()
    }


    operator fun Expr<RealSort>.plus(other: Int): Expr<RealSort> = this + cx.mkReal(other)
    operator fun Int.plus(other: Expr<RealSort>): Expr<RealSort> = other + this
    operator fun Expr<RealSort>.plus(other: Long): Expr<RealSort> = this + cx.mkReal(other)
    operator fun Long.plus(other: Expr<RealSort>): Expr<RealSort> = other + this
    operator fun Expr<RealSort>.plus(other: Expr<RealSort>): Expr<RealSort> = cx.mkAdd(this, other)

    operator fun Expr<RealSort>.times(other: Int): Expr<RealSort> = this * cx.mkReal(other)
    operator fun Int.times(other: Expr<RealSort>): Expr<RealSort> = other * this
    operator fun Expr<RealSort>.times(other: Expr<RealSort>): Expr<RealSort> = cx.mkMul(this, other)

    operator fun Expr<RealSort>.minus(other: Int): Expr<RealSort> = this - cx.mkReal(other)
    operator fun Int.minus(other: Expr<RealSort>): Expr<RealSort> = cx.mkReal(this) - other
    operator fun Expr<RealSort>.minus(other: Long): Expr<RealSort> = this - cx.mkReal(other)
    operator fun Long.minus(other: Expr<RealSort>): Expr<RealSort> = cx.mkReal(this) - other
    operator fun Expr<RealSort>.minus(other: Expr<RealSort>): Expr<RealSort> = cx.mkSub(this, other)

    operator fun ArithExpr<RealSort>.div(other: Int): ArithExpr<RealSort> = this / cx.mkReal(other)
    operator fun Int.div(other: ArithExpr<RealSort>): ArithExpr<RealSort> = cx.mkReal(this) / other
    operator fun ArithExpr<RealSort>.div(other: ArithExpr<RealSort>): ArithExpr<RealSort> = cx.mkDiv(this, other)

    infix fun Expr<RealSort>.eq(other: Int): BoolExpr = cx.mkEq(this, cx.mkReal(other));
    infix fun Expr<RealSort>.eq(other: Long): BoolExpr = cx.mkEq(this, cx.mkReal(other));
    infix fun Expr<RealSort>.eq(other: Expr<RealSort>): BoolExpr = cx.mkEq(this, other);

    infix fun Expr<RealSort>.ne(other: Int): BoolExpr = cx.mkNot(this eq other);
    infix fun Expr<RealSort>.ne(other: Long): BoolExpr = cx.mkNot(this eq other);
    infix fun Expr<RealSort>.ne(other: Expr<RealSort>): BoolExpr = cx.mkNot(this eq other);

    infix fun Expr<RealSort>.gt(other: Int): BoolExpr = cx.mkGt(this, cx.mkReal(other));
    infix fun Expr<RealSort>.gt(other: Long): BoolExpr = cx.mkGt(this, cx.mkReal(other));
    infix fun Expr<RealSort>.gt(other: Expr<RealSort>): BoolExpr = cx.mkGt(this, other);

    infix fun Expr<RealSort>.ge(other: Int): BoolExpr = cx.mkGe(this, cx.mkReal(other));
    infix fun Expr<RealSort>.ge(other: Long): BoolExpr = cx.mkGe(this, cx.mkReal(other));
    infix fun Expr<RealSort>.ge(other: Expr<RealSort>): BoolExpr = cx.mkGe(this, other);

    infix fun Expr<RealSort>.lt(other: Int): BoolExpr = cx.mkLt(this, cx.mkReal(other));
    infix fun Expr<RealSort>.lt(other: Long): BoolExpr = cx.mkLt(this, cx.mkReal(other));
    infix fun Expr<RealSort>.lt(other: Expr<RealSort>): BoolExpr = cx.mkLt(this, other);

    infix fun Expr<RealSort>.le(other: Int): BoolExpr = cx.mkLe(this, cx.mkReal(other));
    infix fun Expr<RealSort>.le(other: Long): BoolExpr = cx.mkLe(this, cx.mkReal(other));
    infix fun Expr<RealSort>.le(other: Expr<RealSort>): BoolExpr = cx.mkLe(this, other);

    fun mkIf(cond: BoolExpr, consequent: Expr<RealSort>, alternate: Expr<RealSort>) =
        cx.mkITE(cond, consequent, alternate)

    fun add(expr: BoolExpr) {
        solver.add(expr)
    }

    fun solve(): Model? = if (solver.check() == Status.SATISFIABLE) {
        solver.model
    } else {
        null
    }

    fun solveInt(v: String): Int? {
        var rn = (solve()?.eval(mkVar(v), true) as? RatNum) ?: return null;
        return rn.numerator.int / rn.denominator.int
    }

    fun mkVar(name: String): RealExpr = vars.getOrPut(name) {
        cx.mkRealConst(name)
    }

    override fun close() {
        cx.close()
    }
}