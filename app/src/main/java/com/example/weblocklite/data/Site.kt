package com.example.weblocklite.data

// One blocked website (dummy data only in Assignment 2)
data class Site(
    val id: Int,
    val domain: String,
    val category: String,
    val note: String,
    val dateAdded: String,
    val attempts: Int,
    val lastBlocked: String,
    val active: Boolean
)
