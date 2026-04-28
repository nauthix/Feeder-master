package com.nononsenseapps.feeder.archmodel

data class CryptoFeedSource(
    val title: String,
    val url: String,
    val tag: String,
)

/**
 * Curated list of crypto news RSS feeds pre-loaded on first launch.
 * Grouped by tag so they appear organized in the nav drawer.
 */
val CRYPTO_FEEDS: List<CryptoFeedSource> = listOf(
    // ── Major crypto news outlets ──────────────────────────────────────────
    CryptoFeedSource(
        title = "CoinDesk",
        url = "https://www.coindesk.com/arc/outboundfeeds/rss/",
        tag = "Crypto News",
    ),
    CryptoFeedSource(
        title = "CoinTelegraph",
        url = "https://cointelegraph.com/rss",
        tag = "Crypto News",
    ),
    CryptoFeedSource(
        title = "Decrypt",
        url = "https://decrypt.co/feed",
        tag = "Crypto News",
    ),
    CryptoFeedSource(
        title = "CryptoSlate",
        url = "https://cryptoslate.com/feed/",
        tag = "Crypto News",
    ),
    CryptoFeedSource(
        title = "NewsBTC",
        url = "https://www.newsbtc.com/feed/",
        tag = "Crypto News",
    ),
    CryptoFeedSource(
        title = "Bitcoinist",
        url = "https://bitcoinist.com/feed/",
        tag = "Crypto News",
    ),
    CryptoFeedSource(
        title = "The Block",
        url = "https://www.theblock.co/rss.xml",
        tag = "Crypto News",
    ),
    CryptoFeedSource(
        title = "BeInCrypto",
        url = "https://beincrypto.com/feed/",
        tag = "Crypto News",
    ),

    // ── Bitcoin-focused ────────────────────────────────────────────────────
    CryptoFeedSource(
        title = "Bitcoin Magazine",
        url = "https://bitcoinmagazine.com/.rss/full/",
        tag = "Bitcoin",
    ),
    CryptoFeedSource(
        title = "Bitcoin.com News",
        url = "https://news.bitcoin.com/feed/",
        tag = "Bitcoin",
    ),

    // ── Markets & on-chain data ────────────────────────────────────────────
    CryptoFeedSource(
        title = "CoinGecko Blog",
        url = "https://blog.coingecko.com/rss/",
        tag = "Markets",
    ),
    CryptoFeedSource(
        title = "Glassnode Insights",
        url = "https://insights.glassnode.com/rss/",
        tag = "Markets",
    ),

    // ── Macro finance (Fed, Trump, inflation, geopolitics) ────────────────
    CryptoFeedSource(
        title = "Reuters - Business",
        url = "https://feeds.reuters.com/reuters/businessNews",
        tag = "Macro",
    ),
    CryptoFeedSource(
        title = "Reuters - Markets",
        url = "https://feeds.reuters.com/reuters/financialsNews",
        tag = "Macro",
    ),
    CryptoFeedSource(
        title = "CNBC Finance",
        url = "https://www.cnbc.com/id/10000664/device/rss/rss.html",
        tag = "Macro",
    ),
    CryptoFeedSource(
        title = "Federal Reserve News",
        url = "https://www.federalreserve.gov/feeds/press_all.xml",
        tag = "Macro",
    ),
    CryptoFeedSource(
        title = "MarketWatch Top Stories",
        url = "https://feeds.marketwatch.com/marketwatch/topstories/",
        tag = "Macro",
    ),
)
