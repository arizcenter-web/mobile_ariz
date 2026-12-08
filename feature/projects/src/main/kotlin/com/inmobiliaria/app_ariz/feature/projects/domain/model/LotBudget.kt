package com.inmobiliaria.app_ariz.feature.projects.domain.model

enum class PaymentMode { CASH, FINANCED }

/** Margen sobre el presupuesto para sugerir opciones cercanas, y cuántas como máximo. */
private const val NearbyMargin = 1.1
private const val MaxNearby = 3

fun PublicPlanLot.budgetAmount(mode: PaymentMode): Double = if (mode == PaymentMode.CASH) price else monthlyPayment

data class BudgetResult(
    val matches: List<PublicPlanLot>,
    val nearby: List<PublicPlanLot>,
    val cheapest: PublicPlanLot?,
)

/** El mismo criterio del buscador del web (`lot-budget.ts`): solo disponibles; sin monto, del más barato al más caro. */
fun findBudgetLots(lots: List<PublicPlanLot>, mode: PaymentMode, budget: Double?): BudgetResult {
    val eligible = lots
        .filter { lot ->
            lot.status == LotStatus.AVAILABLE && lot.budgetAmount(mode) > 0 &&
                if (mode == PaymentMode.CASH) lot.cashAllowed else lot.financingAllowed
        }
        .sortedBy { it.budgetAmount(mode) }
    if (budget == null || budget <= 0) return BudgetResult(eligible, emptyList(), eligible.firstOrNull())
    return BudgetResult(
        matches = eligible.filter { it.budgetAmount(mode) <= budget }.sortedByDescending { it.budgetAmount(mode) },
        nearby = eligible.filter { it.budgetAmount(mode) > budget && it.budgetAmount(mode) <= budget * NearbyMargin }.take(MaxNearby),
        cheapest = eligible.firstOrNull(),
    )
}
