package com.aistra.hail.ui.home

/** Click callbacks for one [AppRow] (bundled to keep the row's parameter list short). */
data class AppRowCallbacks(
    val onClick: () -> Unit,
    val onLongClick: () -> Unit,
    val onTrailingClick: () -> Unit,
)
