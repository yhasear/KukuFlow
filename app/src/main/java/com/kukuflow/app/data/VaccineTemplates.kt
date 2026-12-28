package com.kukuflow.app.data

object VaccineTemplates {
    fun defaultBroilerSchedule(batchId: Long): List<VaccineTask> = listOf(
        VaccineTask(batchId = batchId, dayOfLife = 1, title = "Anti-stress + Glucose Water", route = "Drinking water"),
        VaccineTask(batchId = batchId, dayOfLife = 2, title = "Antibiotics (Days 2–5)", route = "Drinking water"),
        VaccineTask(batchId = batchId, dayOfLife = 7, title = "Newcastle (Lasota) — 1st Dose", route = "Drinking water / Eye drop"),
        VaccineTask(batchId = batchId, dayOfLife = 10, title = "Gumboro (IBD) — 1st Dose", route = "Drinking water"),
        VaccineTask(batchId = batchId, dayOfLife = 14, title = "Multivitamins Booster", route = "Drinking water"),
        VaccineTask(batchId = batchId, dayOfLife = 18, title = "Gumboro (IBD) — 2nd Dose", route = "Drinking water"),
        VaccineTask(batchId = batchId, dayOfLife = 21, title = "Newcastle (Lasota) — 2nd Dose", route = "Drinking water"),
        VaccineTask(batchId = batchId, dayOfLife = 28, title = "Deworming + Vitamins", route = "Drinking water"),
        VaccineTask(batchId = batchId, dayOfLife = 35, title = "Final Vitamin Flush (Optional)", route = "Drinking water")
    )
}
