package com.aistra.hail.ui.home

/** Freeze targets for [HomeOverflowSheet] shortcuts, computed from current state. */
data class OverflowTargets(
    val allPackages: List<String>,
    val visiblePackages: List<String>,
    val unpinnedPackages: List<String>,
)
