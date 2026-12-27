package ai.hyworld.gpt.data

class WorldRepository(private val api: WorldApi = ApiClient.api) {
    suspend fun create(prompt: String): WorldTask =
        api.createWorld(CreateWorldRequest(prompt = prompt))

    suspend fun refresh(taskId: String): WorldTask = api.getWorld(taskId)
}
