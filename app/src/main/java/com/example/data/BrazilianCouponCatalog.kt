package com.example.data

object BrazilianCouponCatalog {

    val categories = listOf(
        "Todas",
        "Eletrônicos",
        "Notebooks & Hardware",
        "Geral",
        "Casa & Cozinha",
        "Delivery & Mercado",
        "Moda & Esporte",
        "Games"
    )

    val initialCoupons: List<LiveCoupon> = listOf(
        LiveCoupon(
            id = "cpn_meli50",
            store = StoreBrand.MERCADO_LIVRE,
            code = "MELI50",
            discountHighlight = "R$ 50 OFF",
            headlineSuffix = "(acima de R$ 250)",
            heroTitle = "R$ 50 OFF (acima de R$ 250)",
            conditionText = "Compras acima de R$ 250",
            category = "Eletrônicos",
            tags = listOf("mercado livre", "eletrônicos", "geral", "smartphone", "fone", "tv"),
            expiresLabel = "Expira hoje",
            notifiedMinutesAgo = 2,
            successRate = 98,
            estimatedBrlSavings = 50.0,
            discountPercent = null,
            urgent = true,
            favoriteAlertTag = "Alerta de Loja Favorita"
        ),
        LiveCoupon(
            id = "cpn_shp15off",
            store = StoreBrand.SHOPEE,
            code = "SHP15OFF",
            discountHighlight = "15% OFF",
            headlineSuffix = "em todo o app",
            heroTitle = "15% OFF em todo o app",
            conditionText = "Sem valor mínimo",
            category = "Geral",
            tags = listOf("shopee", "app", "geral", "casa", "acessórios", "frete grátis"),
            expiresLabel = "Expira em 4h",
            notifiedMinutesAgo = 5,
            successRate = 96,
            estimatedBrlSavings = 35.0,
            discountPercent = 15
        ),
        LiveCoupon(
            id = "cpn_amz30eletro",
            store = StoreBrand.AMAZON,
            code = "AMZ30ELETRO",
            discountHighlight = "R$ 30 OFF",
            headlineSuffix = "em Eletrônicos",
            heroTitle = "R$ 30 OFF em Eletrônicos",
            conditionText = "Compras acima de R$ 199",
            category = "Eletrônicos",
            tags = listOf("amazon", "eletrônicos", "echo", "kindle", "fone", "mouse"),
            expiresLabel = "Expira hoje",
            notifiedMinutesAgo = 12,
            successRate = 94,
            estimatedBrlSavings = 30.0,
            discountPercent = null
        ),
        LiveCoupon(
            id = "cpn_ali_br40",
            store = StoreBrand.ALIEXPRESS,
            code = "BR40",
            discountHighlight = "R$ 40 OFF",
            headlineSuffix = "em Selecionados",
            heroTitle = "R$ 40 OFF em Selecionados",
            conditionText = "Compras acima de R$ 200",
            category = "Notebooks & Hardware",
            tags = listOf("aliexpress", "hardware", "ssd", "teclado", "choice", "eletrônicos"),
            expiresLabel = "Válido até domingo",
            notifiedMinutesAgo = 20,
            successRate = 92,
            estimatedBrlSavings = 40.0,
            discountPercent = null
        ),
        LiveCoupon(
            id = "cpn_ifood20",
            store = StoreBrand.IFOOD,
            code = "IFOOD20",
            discountHighlight = "R$ 20 OFF",
            headlineSuffix = "em Mercados & Delivery",
            heroTitle = "R$ 20 OFF em Mercados & Delivery",
            conditionText = "Pedidos acima de R$ 60",
            category = "Delivery & Mercado",
            tags = listOf("ifood", "comida", "mercado", "delivery", "restaurante", "pizza"),
            expiresLabel = "Expira hoje às 23h",
            notifiedMinutesAgo = 26,
            successRate = 91,
            estimatedBrlSavings = 20.0,
            discountPercent = null
        ),
        LiveCoupon(
            id = "cpn_cb10tech",
            store = StoreBrand.CASAS_BAHIA,
            code = "CB10TECH",
            discountHighlight = "10% OFF",
            headlineSuffix = "em Notebooks & Smart TVs",
            heroTitle = "10% OFF em Notebooks & Smart TVs",
            conditionText = "Produtos vendidos pela Casas Bahia",
            category = "Notebooks & Hardware",
            tags = listOf("casas bahia", "notebook", "tv", "hardware", "samsung", "lenovo"),
            expiresLabel = "Expira amanhã",
            notifiedMinutesAgo = 34,
            successRate = 89,
            estimatedBrlSavings = 120.0,
            discountPercent = 10
        ),
        LiveCoupon(
            id = "cpn_magalu45",
            store = StoreBrand.MAGALU,
            code = "MAGALU45",
            discountHighlight = "R$ 45 OFF",
            headlineSuffix = "em Eletroportáteis",
            heroTitle = "R$ 45 OFF em Eletroportáteis",
            conditionText = "Compras acima de R$ 299 no app",
            category = "Casa & Cozinha",
            tags = listOf("magalu", "air fryer", "cafeteira", "casa", "cozinha", "eletro"),
            expiresLabel = "Expira hoje",
            notifiedMinutesAgo = 41,
            successRate = 93,
            estimatedBrlSavings = 45.0,
            discountPercent = null
        ),
        LiveCoupon(
            id = "cpn_meli_note100",
            store = StoreBrand.MERCADO_LIVRE,
            code = "TECH100ML",
            discountHighlight = "R$ 100 OFF",
            headlineSuffix = "em Notebooks & Hardware",
            heroTitle = "R$ 100 OFF em Notebooks & Hardware",
            conditionText = "Compras acima de R$ 1.200",
            category = "Notebooks & Hardware",
            tags = listOf("mercado livre", "notebook", "rtx", "placa de vídeo", "monitor", "ssd"),
            expiresLabel = "Lote limitado • Expira hoje",
            notifiedMinutesAgo = 48,
            successRate = 95,
            estimatedBrlSavings = 100.0,
            discountPercent = null
        ),
        LiveCoupon(
            id = "cpn_amz_games",
            store = StoreBrand.AMAZON,
            code = "GAME25AMZ",
            discountHighlight = "R$ 25 OFF",
            headlineSuffix = "em Jogos PS5 & Nintendo",
            heroTitle = "R$ 25 OFF em Jogos PS5 & Nintendo",
            conditionText = "Compras acima de R$ 180",
            category = "Games",
            tags = listOf("amazon", "games", "ps5", "nintendo", "controle", "xbox"),
            expiresLabel = "Expira em 2 dias",
            notifiedMinutesAgo = 55,
            successRate = 90,
            estimatedBrlSavings = 25.0,
            discountPercent = null
        )
    )

    // Extra verified flash deals surfaced during real-time radar refreshes
    val liveDiscoveryPool: List<LiveCoupon> = listOf(
        LiveCoupon(
            id = "cpn_meli_flash80",
            store = StoreBrand.MERCADO_LIVRE,
            code = "RELAMPAGO80",
            discountHighlight = "R$ 80 OFF",
            headlineSuffix = "em Smartphones & Áudio",
            heroTitle = "R$ 80 OFF em Smartphones & Áudio",
            conditionText = "Compras acima de R$ 499 • Relâmpago",
            category = "Eletrônicos",
            tags = listOf("mercado livre", "iphone", "galaxy", "fone", "jbl", "eletrônicos"),
            expiresLabel = "Relâmpago • 1h restante",
            notifiedMinutesAgo = 1,
            successRate = 97,
            estimatedBrlSavings = 80.0,
            discountPercent = null,
            urgent = true,
            favoriteAlertTag = "Alerta de Loja Favorita"
        ),
        LiveCoupon(
            id = "cpn_amz_note150",
            store = StoreBrand.AMAZON,
            code = "NOTEAMZ150",
            discountHighlight = "R$ 150 OFF",
            headlineSuffix = "em Notebooks Gamer & Ultrabooks",
            heroTitle = "R$ 150 OFF em Notebooks Gamer",
            conditionText = "Compras acima de R$ 2.499",
            category = "Notebooks & Hardware",
            tags = listOf("amazon", "notebook", "hardware", "gamer", "dell", "asus"),
            expiresLabel = "Expira hoje",
            notifiedMinutesAgo = 1,
            successRate = 95,
            estimatedBrlSavings = 150.0,
            discountPercent = null,
            urgent = true,
            favoriteAlertTag = "Alerta de Categoria"
        ),
        LiveCoupon(
            id = "cpn_shp_20app",
            store = StoreBrand.SHOPEE,
            code = "SHOPEE20HOJE",
            discountHighlight = "20% OFF",
            headlineSuffix = "em Moda & Casa (máx R$ 40)",
            heroTitle = "20% OFF em Moda & Casa",
            conditionText = "Compras acima de R$ 89 no app",
            category = "Casa & Cozinha",
            tags = listOf("shopee", "casa", "moda", "decoração", "cozinha"),
            expiresLabel = "Expira em 3h",
            notifiedMinutesAgo = 1,
            successRate = 94,
            estimatedBrlSavings = 40.0,
            discountPercent = 20
        ),
        LiveCoupon(
            id = "cpn_ifood_18",
            store = StoreBrand.IFOOD,
            code = "JANTAR18",
            discountHighlight = "R$ 18 OFF",
            headlineSuffix = "em Restaurantes Selecionados",
            heroTitle = "R$ 18 OFF em Restaurantes",
            conditionText = "Pedidos acima de R$ 45",
            category = "Delivery & Mercado",
            tags = listOf("ifood", "jantar", "delivery", "hambúrguer", "sushi"),
            expiresLabel = "Válido hoje à noite",
            notifiedMinutesAgo = 1,
            successRate = 92,
            estimatedBrlSavings = 18.0,
            discountPercent = null
        )
    )

    fun matchesAlertRule(coupon: LiveCoupon, rule: CouponAlertRule): Boolean {
        if (!rule.active) return false
        val storeMatches = rule.store.equals("Todas", ignoreCase = true) ||
            coupon.store.displayName.equals(rule.store, ignoreCase = true)
        val categoryMatches = rule.category.equals("Todas", ignoreCase = true) ||
            rule.category.equals("Geral", ignoreCase = true) ||
            coupon.category.equals(rule.category, ignoreCase = true)
        val keywordClean = rule.keyword?.trim().orEmpty()
        val keywordMatches = keywordClean.isEmpty() ||
            coupon.fullTitle.contains(keywordClean, ignoreCase = true) ||
            coupon.category.contains(keywordClean, ignoreCase = true) ||
            coupon.store.displayName.contains(keywordClean, ignoreCase = true) ||
            coupon.tags.any { it.contains(keywordClean, ignoreCase = true) }

        val type = DiscountType.fromRaw(rule.discountType)
        val discountMatches = when (type) {
            DiscountType.ANY -> true
            DiscountType.FIXED_BRL -> coupon.estimatedBrlSavings >= rule.minDiscountValue
            DiscountType.PERCENT -> (coupon.discountPercent ?: 0) >= rule.minDiscountValue.toInt()
        }
        return storeMatches && categoryMatches && keywordMatches && discountMatches
    }
}
