package com.example.data

import android.content.Context
import com.example.R
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

class CupomAlertaRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth
) {
    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private fun requireUserId(): String {
        return auth.currentUser?.uid
            ?: throw IllegalStateException("Usuário precisa estar autenticado com Google.")
    }

    private fun userDoc(uid: String) = db.collection("users").document(uid)

    fun observeUserProfile(userId: String): Flow<UserProfile?> = flow {
        val path = "users/$userId"
        emitAll(
            userDoc(userId)
                .snapshots()
                .map { snap ->
                    if (snap.exists()) {
                        snap.toObject(UserProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    } else null
                }
                .catch { error ->
                    logIfActiveUser(error, OperationType.GET, path, userId)
                    throw error
                }
        )
    }

    fun observeAlerts(userId: String): Flow<List<CouponAlertRule>> = flow {
        val path = "users/$userId/alerts"
        emitAll(
            userDoc(userId).collection("alerts")
                .snapshots()
                .map { snap ->
                    snap.toObjects(CouponAlertRule::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt?.seconds ?: 0L }
                }
                .catch { error ->
                    logIfActiveUser(error, OperationType.LIST, path, userId)
                    throw error
                }
        )
    }

    fun observeSavedCoupons(userId: String): Flow<List<SavedCoupon>> = flow {
        val path = "users/$userId/savedCoupons"
        emitAll(
            userDoc(userId).collection("savedCoupons")
                .snapshots()
                .map { snap ->
                    snap.toObjects(SavedCoupon::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt?.seconds ?: 0L }
                }
                .catch { error ->
                    logIfActiveUser(error, OperationType.LIST, path, userId)
                    throw error
                }
        )
    }

    fun observeNotifications(userId: String): Flow<List<AlertNotification>> = flow {
        val path = "users/$userId/notifications"
        emitAll(
            userDoc(userId).collection("notifications")
                .snapshots()
                .map { snap ->
                    snap.toObjects(AlertNotification::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt?.seconds ?: 0L }
                }
                .catch { error ->
                    logIfActiveUser(error, OperationType.LIST, path, userId)
                    throw error
                }
        )
    }

    private fun logIfActiveUser(
        error: Throwable,
        operationType: OperationType,
        path: String,
        uid: String
    ) {
        val firestoreError = generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
        if (firestoreError == null && error is CancellationException) throw error
        val exceptionToLog = firestoreError ?: (error as? Exception)
        if (exceptionToLog != null && auth.currentUser?.uid == uid) {
            handleFirestoreError(exceptionToLog, operationType, path)
        }
    }

    suspend fun ensureUserBootstrapped(
        displayName: String?,
        email: String?
    ): Result<Unit> {
        var currentPath = "users/unknown"
        return try {
            val uid = requireUserId()
            val uRef = userDoc(uid)
            currentPath = uRef.path
            val profileSnap = uRef.get().await()
            if (!profileSnap.exists()) {
                val safeName = displayName?.trim()?.take(80).takeUnless { it.isNullOrEmpty() }
                    ?: "Caçador de Cupons"
                val safeEmail = email?.trim()?.take(120).takeUnless { it.isNullOrEmpty() }
                val profilePayload = mapOf<String, Any?>(
                    "userId" to uid,
                    "displayName" to safeName,
                    "email" to safeEmail,
                    "pushEnabled" to true,
                    "urgentOnly" to false,
                    "totalCopiedCount" to 0L,
                    "estimatedSavingsBrl" to 0.0,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                ).filterValues { it != null }
                uRef.set(profilePayload).await()

                // Seed starter alert rules matching the initial CupomAlerta radar experience
                val starterAlerts = listOf(
                    "starter_meli" to mapOf(
                        "userId" to uid,
                        "title" to "Mercado Livre",
                        "store" to StoreBrand.MERCADO_LIVRE.displayName,
                        "category" to "Geral",
                        "minDiscountValue" to 30.0,
                        "discountType" to DiscountType.FIXED_BRL.name,
                        "active" to true,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    ),
                    "starter_hardware" to mapOf(
                        "userId" to uid,
                        "title" to "Notebooks & Hardware",
                        "store" to "Todas",
                        "category" to "Notebooks & Hardware",
                        "minDiscountValue" to 0.0,
                        "discountType" to DiscountType.ANY.name,
                        "active" to true,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
                for ((docId, payload) in starterAlerts) {
                    currentPath = "users/$uid/alerts/$docId"
                    uRef.collection("alerts").document(docId).set(payload).await()
                }

                // Seed initial unread live notifications matching the red dynamic badge (3)
                val starterNotifications = listOf(
                    "notif_meli50" to mapOf(
                        "userId" to uid,
                        "couponId" to "cpn_meli50",
                        "alertRuleTitle" to "Mercado Livre",
                        "store" to StoreBrand.MERCADO_LIVRE.displayName,
                        "code" to "MELI50",
                        "headline" to "URGENTE: R$ 50 OFF acima de R$ 250 em Eletrônicos & Geral",
                        "read" to false,
                        "urgent" to true,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    ),
                    "notif_shp15" to mapOf(
                        "userId" to uid,
                        "couponId" to "cpn_shp15off",
                        "alertRuleTitle" to "Shopee Brasil",
                        "store" to StoreBrand.SHOPEE.displayName,
                        "code" to "SHP15OFF",
                        "headline" to "15% OFF em todo o app sem valor mínimo",
                        "read" to false,
                        "urgent" to false,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    ),
                    "notif_amz30" to mapOf(
                        "userId" to uid,
                        "couponId" to "cpn_amz30eletro",
                        "alertRuleTitle" to "Notebooks & Hardware",
                        "store" to StoreBrand.AMAZON.displayName,
                        "code" to "AMZ30ELETRO",
                        "headline" to "R$ 30 OFF em Eletrônicos acima de R$ 199",
                        "read" to false,
                        "urgent" to false,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
                for ((docId, payload) in starterNotifications) {
                    currentPath = "users/$uid/notifications/$docId"
                    uRef.collection("notifications").document(docId).set(payload).await()
                }
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, currentPath)
            Result.failure(e)
        }
    }

    suspend fun createAlertRule(
        title: String,
        store: String,
        category: String,
        keyword: String?,
        minDiscountValue: Double,
        discountType: DiscountType
    ): Result<Unit> {
        var docPath = "users/unknown/alerts"
        return try {
            val uid = requireUserId()
            val cleanTitle = title.trim().take(80)
            require(cleanTitle.length >= 2) { "O nome do alerta precisa ter pelo menos 2 caracteres." }
            val cleanStore = store.trim().take(50).ifEmpty { "Todas" }
            val cleanCategory = category.trim().take(50).ifEmpty { "Geral" }
            val cleanKeyword = keyword?.trim()?.take(60)?.takeIf { it.isNotEmpty() }
            val safeMin = minDiscountValue.coerceIn(0.0, 50000.0)

            val docRef = userDoc(uid).collection("alerts").document()
            docPath = docRef.path
            val payload = mapOf<String, Any?>(
                "userId" to uid,
                "title" to cleanTitle,
                "store" to cleanStore,
                "category" to cleanCategory,
                "keyword" to cleanKeyword,
                "minDiscountValue" to safeMin,
                "discountType" to discountType.name,
                "active" to true,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            ).filterValues { it != null }

            docRef.set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun toggleAlertRule(alertId: String, active: Boolean): Result<Unit> {
        var docPath = "users/unknown/alerts/$alertId"
        return try {
            val uid = requireUserId()
            require(alertId.isNotBlank()) { "ID do alerta inválido." }
            val docRef = userDoc(uid).collection("alerts").document(alertId)
            docPath = docRef.path
            docRef.update(
                mapOf(
                    "active" to active,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun deleteAlertRule(alertId: String): Result<Unit> {
        var docPath = "users/unknown/alerts/$alertId"
        return try {
            val uid = requireUserId()
            require(alertId.isNotBlank()) { "ID do alerta inválido." }
            val docRef = userDoc(uid).collection("alerts").document(alertId)
            docPath = docRef.path
            docRef.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docPath)
            Result.failure(e)
        }
    }

    suspend fun toggleSaveCoupon(coupon: LiveCoupon, currentlySaved: Boolean): Result<Boolean> {
        var docPath = "users/unknown/savedCoupons/${coupon.id}"
        return try {
            val uid = requireUserId()
            val safeId = coupon.id.replace(Regex("[^a-zA-Z0-9_\\-]"), "_").take(64)
            val docRef = userDoc(uid).collection("savedCoupons").document(safeId)
            docPath = docRef.path
            if (currentlySaved) {
                docRef.delete().await()
                Result.success(false)
            } else {
                val payload = mapOf<String, Any?>(
                    "userId" to uid,
                    "couponId" to safeId,
                    "store" to coupon.store.displayName.take(50),
                    "code" to coupon.code.take(40),
                    "discountLabel" to coupon.discountHighlight.take(60),
                    "title" to coupon.heroTitle.take(120),
                    "subtitle" to coupon.conditionText.take(160),
                    "category" to coupon.category.take(50),
                    "storeUrl" to coupon.store.storeUrl.take(300),
                    "expiresLabel" to coupon.expiresLabel.take(60),
                    "successRate" to coupon.successRate.coerceIn(0, 100),
                    "createdAt" to FieldValue.serverTimestamp()
                ).filterValues { it != null }
                docRef.set(payload).await()
                Result.success(true)
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(
                e,
                if (currentlySaved) OperationType.DELETE else OperationType.CREATE,
                docPath
            )
            Result.failure(e)
        }
    }

    suspend fun removeSavedCouponById(savedDocId: String): Result<Unit> {
        var docPath = "users/unknown/savedCoupons/$savedDocId"
        return try {
            val uid = requireUserId()
            val docRef = userDoc(uid).collection("savedCoupons").document(savedDocId)
            docPath = docRef.path
            docRef.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docPath)
            Result.failure(e)
        }
    }

    suspend fun addLiveNotification(
        coupon: LiveCoupon,
        alertRuleTitle: String
    ): Result<Unit> {
        var docPath = "users/unknown/notifications"
        return try {
            val uid = requireUserId()
            val docRef = userDoc(uid).collection("notifications").document()
            docPath = docRef.path
            val payload = mapOf(
                "userId" to uid,
                "couponId" to coupon.id.take(64),
                "alertRuleTitle" to alertRuleTitle.trim().take(80).ifEmpty { coupon.store.displayName },
                "store" to coupon.store.displayName.take(50),
                "code" to coupon.code.take(40),
                "headline" to "${coupon.discountHighlight} ${coupon.headlineSuffix} • ${coupon.conditionText}".take(140),
                "read" to false,
                "urgent" to coupon.urgent,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            docRef.set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun markNotificationRead(notificationId: String): Result<Unit> {
        var docPath = "users/unknown/notifications/$notificationId"
        return try {
            val uid = requireUserId()
            val docRef = userDoc(uid).collection("notifications").document(notificationId)
            docPath = docRef.path
            docRef.update(
                mapOf(
                    "read" to true,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun markAllNotificationsRead(unreadIds: List<String>): Result<Unit> {
        var docPath = "users/unknown/notifications"
        return try {
            val uid = requireUserId()
            val batch = db.batch()
            unreadIds.take(40).forEach { id ->
                val ref = userDoc(uid).collection("notifications").document(id)
                batch.update(
                    ref,
                    mapOf(
                        "read" to true,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
            }
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun deleteNotification(notificationId: String): Result<Unit> {
        var docPath = "users/unknown/notifications/$notificationId"
        return try {
            val uid = requireUserId()
            val docRef = userDoc(uid).collection("notifications").document(notificationId)
            docPath = docRef.path
            docRef.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docPath)
            Result.failure(e)
        }
    }

    suspend fun updateNotificationPreferences(
        pushEnabled: Boolean,
        urgentOnly: Boolean
    ): Result<Unit> {
        var docPath = "users/unknown"
        return try {
            val uid = requireUserId()
            val ref = userDoc(uid)
            docPath = ref.path
            ref.update(
                mapOf(
                    "pushEnabled" to pushEnabled,
                    "urgentOnly" to urgentOnly,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun recordCouponCopied(estimatedSavingsBrl: Double): Result<Unit> {
        var docPath = "users/unknown"
        return try {
            val uid = requireUserId()
            val ref = userDoc(uid)
            docPath = ref.path
            val safeSavings = estimatedSavingsBrl.coerceIn(0.0, 5000.0)
            ref.update(
                mapOf(
                    "totalCopiedCount" to FieldValue.increment(1L),
                    "estimatedSavingsBrl" to FieldValue.increment(safeSavings),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }
}
