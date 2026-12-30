package com.example.myloveapp.ai.local

data class PinnedModel(
    val repository: String,
    val revision: String,
    val fileName: String,
    val sha256: String,
    val sizeBytes: Long,
    val license: String,
    val parameterCount: String,
    val approximateRam: String
) {
    val url: String
        get() = "https://huggingface.co/$repository/resolve/$revision/$fileName"
}

object LocalModelSpec {
    val pinned = PinnedModel(
        repository = "litert-community/Qwen2.5-0.5B-Instruct",
        revision = "49bfd323c25c9dae2118906e1f3ffd16e0729b13",
        fileName = "Qwen2.5-0.5B-Instruct_multi-prefill-seq_q8_ekv1280.task",
        sha256 = "e608953f169aeb1bd7b9155fec2559825e08453fc209b84eda3a781ed0452fd2",
        sizeBytes = 546_660_344L,
        license = "Apache-2.0",
        parameterCount = "0.5B",
        approximateRam = "About 1.3 GB"
    )
}
