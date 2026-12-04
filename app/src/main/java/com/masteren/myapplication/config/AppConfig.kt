package com.masteren.myapplication.config

object AppConfig {
    const val BASE_URL = "https://fridge.masteren.cloud/"
    const val GCLI_BASE_URL = "https://gcli.ggchan.dev/"
    // Demo only: do not hardcode secrets in production.
    const val GCLI_API_KEY = ""
    const val GCLI_MODEL = "gemini-3-pro-preview"
    val GCLI_FALLBACK_MODELS = listOf(
        GCLI_MODEL,
        "gemini-3-pro-preview-low",
        "gemini-3-pro-preview-search",
        "gemini-2.5-pro",
        "gemini-2.5-flash"
    )

    // Stable demo images: fixed list first, so demo never depends on HTML parsing.
    val DEMO_SAMPLE_PATHS = listOf(
        "/static/fridege/冷蔵庫サンプル_001.jpg",
        "/static/fridege/冷蔵庫サンプル_010.jpg",
        "/static/cart/買い物サンプル_001.jpg",
        "/static/cart/買い物サンプル_010.jpg",
        "/static/table/テーブルサンプル_001.jpg",
        "/static/table/テーブルサンプル_010.jpg"
    )

    // How many images to display in demo grid after merge/dedup.
    const val SAMPLE_DISPLAY_LIMIT = 24
}
