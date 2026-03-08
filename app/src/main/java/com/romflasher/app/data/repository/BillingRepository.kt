package com.romflasher.app.data.repository

import android.app.Activity
import android.content.Context
import com.android.billingclient.api.*
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.suspendCancellableCoroutine
import timber.log.Timber
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.coroutines.resume

/**
 * Manages Google Play in-app billing for premium subscriptions and one-time purchases.
 */
@Singleton
class BillingRepository @Inject constructor(
    @ApplicationContext private val context: Context
) : PurchasesUpdatedListener {

    companion object {
        const val SKU_PREMIUM_MONTHLY = "premium_monthly"
        const val SKU_PREMIUM_YEARLY = "premium_yearly"
        const val SKU_PREMIUM_LIFETIME = "premium_lifetime"
        const val SKU_ROM_PACK_SAMSUNG = "rom_pack_samsung"
        const val SKU_ROM_PACK_MOTOROLA = "rom_pack_motorola"
    }

    private val _purchases = MutableStateFlow<List<Purchase>>(emptyList())
    val purchases: StateFlow<List<Purchase>> = _purchases.asStateFlow()

    private val _isPremium = MutableStateFlow(false)
    val isPremium: StateFlow<Boolean> = _isPremium.asStateFlow()

    private val billingClient = BillingClient.newBuilder(context)
        .setListener(this)
        .enablePendingPurchases()
        .build()

    private val repositoryScope = kotlinx.coroutines.CoroutineScope(kotlinx.coroutines.SupervisorJob() + kotlinx.coroutines.Dispatchers.Main)

    private val _billingConnectionState = MutableStateFlow(BillingClient.ConnectionState.DISCONNECTED)
    val billingConnectionState: StateFlow<Int> = _billingConnectionState.map { it.ordinal }.stateIn(
        scope = repositoryScope,
        started = SharingStarted.WhileSubscribed(),
        initialValue = BillingClient.ConnectionState.DISCONNECTED.ordinal
    )

    override fun onPurchasesUpdated(
        billingResult: BillingResult,
        purchases: List<Purchase>?
    ) {
        if (billingResult.responseCode == BillingClient.BillingResponseCode.OK && purchases != null) {
            _purchases.value = purchases
            checkPremiumStatus(purchases)
        } else {
            Timber.w("Purchases update failed: ${billingResult.debugMessage}")
        }
    }

    suspend fun connectBillingClient(): Boolean = suspendCancellableCoroutine { cont ->
        billingClient.startConnection(object : BillingClientStateListener {
            override fun onBillingSetupFinished(billingResult: BillingResult) {
                val connected = billingResult.responseCode == BillingClient.BillingResponseCode.OK
                _billingConnectionState.value = if (connected)
                    BillingClient.ConnectionState.CONNECTED
                else
                    BillingClient.ConnectionState.DISCONNECTED
                if (cont.isActive) cont.resume(connected)
            }

            override fun onBillingServiceDisconnected() {
                _billingConnectionState.value = BillingClient.ConnectionState.DISCONNECTED
            }
        })
    }

    suspend fun queryProductDetails(): List<ProductDetails> {
        if (!billingClient.isReady) return emptyList()

        val productList = listOf(
            QueryProductDetailsParams.Product.newBuilder()
                .setProductId(SKU_PREMIUM_MONTHLY)
                .setProductType(BillingClient.ProductType.SUBS)
                .build(),
            QueryProductDetailsParams.Product.newBuilder()
                .setProductId(SKU_PREMIUM_YEARLY)
                .setProductType(BillingClient.ProductType.SUBS)
                .build(),
            QueryProductDetailsParams.Product.newBuilder()
                .setProductId(SKU_PREMIUM_LIFETIME)
                .setProductType(BillingClient.ProductType.INAPP)
                .build()
        )

        val params = QueryProductDetailsParams.newBuilder()
            .setProductList(productList)
            .build()

        val result = billingClient.queryProductDetails(params)
        return result.productDetailsList ?: emptyList()
    }

    fun launchBillingFlow(activity: Activity, productDetails: ProductDetails): BillingResult {
        val offerToken = productDetails.subscriptionOfferDetails?.firstOrNull()?.offerToken

        val billingFlowParams = if (offerToken != null) {
            val productDetailsParams = BillingFlowParams.ProductDetailsParams.newBuilder()
                .setProductDetails(productDetails)
                .setOfferToken(offerToken)
                .build()
            BillingFlowParams.newBuilder()
                .setProductDetailsParamsList(listOf(productDetailsParams))
                .build()
        } else {
            val productDetailsParams = BillingFlowParams.ProductDetailsParams.newBuilder()
                .setProductDetails(productDetails)
                .build()
            BillingFlowParams.newBuilder()
                .setProductDetailsParamsList(listOf(productDetailsParams))
                .build()
        }

        return billingClient.launchBillingFlow(activity, billingFlowParams)
    }

    suspend fun restorePurchases() {
        if (!billingClient.isReady) return
        val params = QueryPurchasesParams.newBuilder()
            .setProductType(BillingClient.ProductType.SUBS)
            .build()
        val result = billingClient.queryPurchasesAsync(params)
        _purchases.value = result.purchasesList
        checkPremiumStatus(result.purchasesList)
    }

    private fun checkPremiumStatus(purchases: List<Purchase>) {
        _isPremium.value = purchases.any { purchase ->
            purchase.purchaseState == Purchase.PurchaseState.PURCHASED &&
                    (purchase.products.contains(SKU_PREMIUM_MONTHLY) ||
                            purchase.products.contains(SKU_PREMIUM_YEARLY) ||
                            purchase.products.contains(SKU_PREMIUM_LIFETIME))
        }
    }
}
