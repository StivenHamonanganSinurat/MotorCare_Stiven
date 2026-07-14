package com.motorcare.app.data.backup

enum class ImportMode {
    APPEND,  // Add to existing data (skip duplicates by ID)
    REPLACE  // Delete all data first, then import
}
