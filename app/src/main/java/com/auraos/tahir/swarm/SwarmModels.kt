package com.auraos.tahir.swarm

enum class SwarmTaskStatus {
    QUEUED,
    PLANNING,
    EXECUTING,
    COMPLETED,
    FAILED,
    CANCELLED
}

data class SwarmStepLog(
    val stepNumber: Int,
    val action: String,
    val detail: String,
    val succeeded: Boolean,
    val timestampMs: Long = System.currentTimeMillis()
)

data class SwarmTaskState(
    val taskId: String,
    val goal: String,
    val status: SwarmTaskStatus = SwarmTaskStatus.QUEUED,
    val activeSubAgent: String = "Coordinator",
    val steps: List<SwarmStepLog> = emptyList(),
    val finalSummary: String = ""
)
