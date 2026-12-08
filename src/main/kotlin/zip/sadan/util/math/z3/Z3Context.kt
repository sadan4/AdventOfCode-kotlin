package zip.sadan.util.math.z3

import com.microsoft.z3.ArithExpr
import com.microsoft.z3.BoolExpr
import com.microsoft.z3.Context;
import com.microsoft.z3.IntNum
import com.microsoft.z3.Model
import com.microsoft.z3.RatNum
import com.microsoft.z3.RealExpr
import com.microsoft.z3.RealSort
import com.microsoft.z3.Solver
import com.microsoft.z3.Status

class Z3Context : AutoCloseable {
    private val cx = Context();
    private val vars = HashMap<String, RealExpr>();
    val solver: Solver by lazy {
        cx.mkSolver()
    }


    operator fun ArithExpr<RealSort>.plus(other: Int): ArithExpr<RealSort> = this + cx.mkReal(other)
    operator fun Int.plus(other: ArithExpr<RealSort>): ArithExpr<RealSort> = other + this
    operator fun ArithExpr<RealSort>.plus(other: ArithExpr<RealSort>): ArithExpr<RealSort> = cx.mkAdd(this, other)

    operator fun ArithExpr<RealSort>.times(other: Int): ArithExpr<RealSort> = this * cx.mkReal(other)
    operator fun Int.times(other: ArithExpr<RealSort>): ArithExpr<RealSort> = other * this
    operator fun ArithExpr<RealSort>.times(other: ArithExpr<RealSort>): ArithExpr<RealSort> = cx.mkMul(this, other)

    operator fun ArithExpr<RealSort>.minus(other: Int): ArithExpr<RealSort> = this - cx.mkReal(other)
    operator fun Int.minus(other: ArithExpr<RealSort>): ArithExpr<RealSort> = cx.mkReal(this) - other
    operator fun ArithExpr<RealSort>.minus(other: ArithExpr<RealSort>): ArithExpr<RealSort> = cx.mkSub(this, other)

    operator fun ArithExpr<RealSort>.div(other: Int): ArithExpr<RealSort> = this / cx.mkReal(other)
    operator fun Int.div(other: ArithExpr<RealSort>): ArithExpr<RealSort> = cx.mkReal(this) / other
    operator fun ArithExpr<RealSort>.div(other: ArithExpr<RealSort>): ArithExpr<RealSort> = cx.mkDiv(this, other)

    infix fun ArithExpr<RealSort>.eq(other: Int): BoolExpr = cx.mkEq(this, cx.mkReal(other));
    infix fun ArithExpr<RealSort>.eq(other: ArithExpr<RealSort>): BoolExpr = cx.mkEq(this, other);

    infix fun ArithExpr<RealSort>.gt(other: Int): BoolExpr = cx.mkGt(this, cx.mkReal(other));
    infix fun ArithExpr<RealSort>.gt(other: ArithExpr<RealSort>): BoolExpr = cx.mkGt(this, other);

    infix fun ArithExpr<RealSort>.ge(other: Int): BoolExpr = cx.mkGe(this, cx.mkReal(other));
    infix fun ArithExpr<RealSort>.ge(other: ArithExpr<RealSort>): BoolExpr = cx.mkGe(this, other);

    infix fun ArithExpr<RealSort>.lt(other: Int): BoolExpr = cx.mkLt(this, cx.mkReal(other));
    infix fun ArithExpr<RealSort>.lt(other: ArithExpr<RealSort>): BoolExpr = cx.mkLt(this, other);

    infix fun ArithExpr<RealSort>.le(other: Int): BoolExpr = cx.mkLe(this, cx.mkReal(other));
    infix fun ArithExpr<RealSort>.le(other: ArithExpr<RealSort>): BoolExpr = cx.mkLe(this, other);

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