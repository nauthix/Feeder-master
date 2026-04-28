package com.nononsenseapps.feeder.model

/**
 * Scores a news article by its potential to move the crypto market.
 *
 * The interface is designed to be swapped with an AI-powered implementation
 * (e.g. OpenAI) in a future phase without changing call sites.
 */
interface RelevanceScorer {
    fun score(
        title: String,
        snippet: String,
    ): RelevanceScore
}

data class RelevanceScore(
    /** 0–100. Higher means more market-moving. */
    val value: Int,
    val category: RelevanceCategory,
    /** Keywords that contributed to the score, for debugging / future UI badges. */
    val matchedKeywords: List<String>,
)

enum class RelevanceCategory {
    /** 70–100: Breaking, market-moving events (hack, crash, ETF, ban, ATH). */
    HIGH,

    /** 40–69: Notable developments (fork, listing, institutional buy, regulation). */
    MEDIUM,

    /** 10–39: General crypto market news (price moves, analysis). */
    LOW,

    /** 0–9: Noise — filtered out from the main feed. */
    NOISE,
    ;

    companion object {
        fun fromScore(score: Int): RelevanceCategory =
            when {
                score >= 70 -> HIGH
                score >= 40 -> MEDIUM
                score >= 10 -> LOW
                else -> NOISE
            }
    }
}

/**
 * Keyword-based implementation.
 *
 * Scoring model:
 *  - Each keyword group defines a set of synonyms and an impact value (1–5).
 *  - The article score = sum of the highest impact per group that matched,
 *    scaled to 0–100 and capped at 100.
 *  - An article with no crypto keyword at all gets a floor of 0.
 */
class KeywordRelevanceScorer : RelevanceScorer {

    override fun score(
        title: String,
        snippet: String,
    ): RelevanceScore {
        val text = (title + " " + snippet).lowercase()
        val matched = mutableListOf<String>()
        var totalPoints = 0

        for (group in KEYWORD_GROUPS) {
            val hit = group.keywords.firstOrNull { text.contains(it) }
            if (hit != null) {
                totalPoints += group.points
                matched += hit
            }
        }

        val score = totalPoints.coerceIn(0, 100)
        return RelevanceScore(
            value = score,
            category = RelevanceCategory.fromScore(score),
            matchedKeywords = matched,
        )
    }

    companion object {
        /**
         * Each group represents a thematic cluster. Only the first matched keyword
         * per group counts, but all groups are evaluated independently.
         * points: 25=critical, 20=high, 15=notable, 10=medium, 5=low, 3=context
         */
        private val KEYWORD_GROUPS = listOf(
            // ── Critical (25 pts each) ────────────────────────────────────────────
            KeyGroup(
                25,
                listOf("hack", "hacked", "exploit", "exploited", "stolen", "theft", "breach", "drained"),
            ),
            KeyGroup(
                25,
                listOf("crash", "collapse", "bankrupt", "insolvent", "insolvency", "default", "rug pull", "rugpull", "exit scam"),
            ),
            KeyGroup(
                25,
                listOf("ban", "banned", "illegal", "crackdown", "prohibit", "prohibited", "shut down", "shutting down"),
            ),
            KeyGroup(
                25,
                listOf("etf approved", "etf rejected", "etf denied", "etf launched"),
            ),
            KeyGroup(
                25,
                listOf("sec charges", "sec lawsuit", "sec action", "doj charges", "arrested", "indicted", "fraud charges"),
            ),
            // ── Macro-critical: geopolitical & war ───────────────────────────────
            KeyGroup(
                25,
                listOf("nuclear", "world war", "nato attack", "missile strike", "military conflict", "war declared", "declaration of war"),
            ),
            KeyGroup(
                25,
                listOf("sanctions", "sanctioned", "asset freeze", "frozen assets", "financial sanctions"),
            ),

            // ── High (20 pts each) ────────────────────────────────────────────────
            KeyGroup(
                20,
                listOf("all-time high", "all time high", "ath", "record high", "new high", "historic high"),
            ),
            KeyGroup(
                20,
                listOf("all-time low", "all time low", "atl", "record low", "historic low"),
            ),
            KeyGroup(
                20,
                listOf("halving", "halvening", "bitcoin halving"),
            ),
            KeyGroup(
                20,
                listOf("flash crash", "flash dump", "liquidation cascade", "mass liquidation"),
            ),
            KeyGroup(
                20,
                listOf("emergency", "breaking:", "breaking news", "urgent"),
            ),
            KeyGroup(
                20,
                listOf("sec", "cftc", "doj", "fbi", "dea", "regulator"),
            ),
            KeyGroup(
                20,
                listOf("delisted", "delisting", "suspended trading", "trading halted"),
            ),
            // ── Macro-high: Fed, Trump, Powell, key figures ───────────────────────
            KeyGroup(
                20,
                listOf(
                    "federal reserve", "fed rate", "rate hike", "rate cut",
                    "interest rate decision", "fomc", "fomc meeting",
                    "powell", "jerome powell",
                ),
            ),
            KeyGroup(
                20,
                listOf(
                    "trump", "donald trump", "white house crypto",
                    "executive order crypto", "trump bitcoin", "trump crypto",
                    "strategic reserve", "bitcoin reserve",
                ),
            ),
            KeyGroup(
                20,
                listOf(
                    "inflation data", "cpi report", "cpi data", "core cpi",
                    "pce data", "jobs report", "nonfarm payroll", "gdp report",
                ),
            ),
            KeyGroup(
                20,
                listOf(
                    "recession", "market crash", "stock market crash",
                    "dow crashes", "s&p crashes", "black monday", "black tuesday",
                ),
            ),
            KeyGroup(
                20,
                listOf(
                    "imf", "world bank", "g7 crypto", "g20 crypto",
                    "central bank digital", "cbdc", "digital dollar", "digital euro",
                ),
            ),

            // ── Notable (15 pts each) ──────────────────────────────────────────────
            KeyGroup(
                15,
                listOf("etf", "spot bitcoin", "spot eth", "futures etf"),
            ),
            KeyGroup(
                15,
                listOf("liquidat"),  // matches liquidation, liquidated, etc.
            ),
            KeyGroup(
                15,
                listOf("hard fork", "network upgrade", "consensus upgrade"),
            ),
            KeyGroup(
                15,
                listOf("institutional buy", "institutional purchase", "corporate treasury", "adds bitcoin", "buys bitcoin", "buys crypto"),
            ),
            KeyGroup(
                15,
                listOf("central bank", "federal reserve", "interest rate", "inflation"),
            ),

            // ── Medium (10 pts each) ───────────────────────────────────────────────
            KeyGroup(
                10,
                listOf("regulation", "regulatory", "bill passed", "legislation", "legal framework"),
            ),
            KeyGroup(
                10,
                listOf("partnership", "acquisition", "merger", "acquires", "acquired"),
            ),
            KeyGroup(
                10,
                listOf("listed on", "listing on", "new listing", "exchange listing"),
            ),
            KeyGroup(
                10,
                listOf("mainnet", "mainnet launch", "testnet", "protocol launch"),
            ),
            KeyGroup(
                10,
                listOf("whale", "large transfer", "large transaction", "billion moved", "million moved"),
            ),
            KeyGroup(
                10,
                listOf("soft fork", "upgrade", "network update"),
            ),
            KeyGroup(
                10,
                listOf("tvl", "total value locked", "defi protocol"),
            ),
            KeyGroup(
                10,
                listOf("stablecoin", "depeg", "depegged", "peg lost"),
            ),

            // ── Context boosters (5 pts each) ─────────────────────────────────────
            KeyGroup(
                5,
                listOf(
                    "bitcoin", "btc", "ethereum", "eth", "bnb", "solana", "sol",
                    "ripple", "xrp", "cardano", "ada", "avalanche", "avax",
                    "polkadot", "dot", "dogecoin", "doge", "shiba", "usdt",
                    "usdc", "tether", "binance", "coinbase", "kraken", "okx",
                    "crypto", "blockchain", "defi", "nft", "web3", "altcoin",
                ),
            ),
            KeyGroup(
                3,
                listOf("price", "market", "trading", "volume", "rally", "dip", "surge", "plunge", "drops", "rises"),
            ),
        )
    }
}

private data class KeyGroup(
    val points: Int,
    val keywords: List<String>,
)
