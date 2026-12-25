package com.example.game.monetization

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

data class BillingProduct(
    val sku: String,
    val titleEn: String,
    val titleTr: String,
    val formattedPrice: String,
    val isConsumable: Boolean
)

sealed interface PurchaseOutcome {
    data class Success(val sku: String) : PurchaseOutcome
    data object Cancelled : PurchaseOutcome
    data class Unavailable(val reason: String) : PurchaseOutcome
}

/**
 * Clean port for future Google Play Billing Library integration.
 * v1 uses NotConnectedBillingService so there are zero fake transactions.
 */
interface BillingService {
    val isConnected: StateFlow<Boolean>
    val catalog: StateFlow<List<BillingProduct>>

    fun initialize()
    suspend fun purchase(sku: String): PurchaseOutcome
    suspend fun restorePurchases(): Set<String>
}

class NotConnectedBillingService : BillingService {
    private val _connected = MutableStateFlow(false)
    private val _catalog = MutableStateFlow<List<BillingProduct>>(emptyList())

    override val isConnected: StateFlow<Boolean> = _connected.asStateFlow()
    override val catalog: StateFlow<List<BillingProduct>> = _catalog.asStateFlow()

    override fun initialize() = Unit

    override suspend fun purchase(sku: String): PurchaseOutcome {
        return PurchaseOutcome.Unavailable("Google Play Billing is not enabled in v1.")
    }

    override suspend fun restorePurchases(): Set<String> = emptySet()
}
