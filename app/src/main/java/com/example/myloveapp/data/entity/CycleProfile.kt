package com.example.myloveapp.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "cycle_profile")
data class CycleProfile(
    @PrimaryKey val id: Int = 1,
    val onboardingCompleted: Boolean = false,
    val onboardingSkipped: Boolean = false,
    val typicalCycleLength: Int? = null,
    val typicalPeriodLength: Int? = null,
    val regularity: String? = null,
    val datesAreApproximate: Boolean = false,
    val birthYear: Int? = null,
    val ageAtMenarche: Int? = null,
    val periodsRecentlyChanged: Boolean? = null,
    val usualFlow: String? = null,
    val spottingBetween: Boolean? = null,
    val periodsPainful: Boolean? = null,
    val significantPms: Boolean? = null,
    val pcosReported: Boolean? = null,
    val endometriosisReported: Boolean? = null,
    val thyroidReported: Boolean? = null,
    val otherCondition: String? = null,
    val hormonalContraception: String? = null,
    val otherMedication: String? = null,
    val recentPregnancy: Boolean? = null,
    val postpartumOrBreastfeeding: Boolean? = null,
    val wantPredictions: Boolean = true,
    val wantFertile: Boolean = true,
    val wantSymptoms: Boolean = true,
    val wantCheckIns: Boolean = true,
    val remindersEnabled: Boolean = true,
    val remindPeriod: Boolean = true,
    val remindDailyLog: Boolean = true,
    val remindMedication: Boolean = true,
    val remindCheckIn: Boolean = true,
    val reminderMinutes: Int = 9 * 60,
    val reminderWording: String = "Open MyLove for a private reminder."
)
