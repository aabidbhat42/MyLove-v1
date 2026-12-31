package com.example.myloveapp.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "symptom_favourites")
data class SymptomFavourite(
    @PrimaryKey val key: String
)
