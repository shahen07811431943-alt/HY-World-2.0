package ai.hyworld.gpt.data

import ai.hyworld.gpt.BuildConfig
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Path

data class CreateWorldRequest(
    val prompt: String,
    val output_quality: String = "preview"
)

data class WorldStage(
    val key: String,
    val title: String,
    val status: String
)

data class WorldTask(
    val task_id: String,
    val prompt: String,
    val status: String,
    val created_at: String,
    val stages: List<WorldStage>,
    val result_url: String?,
    val message: String
)

interface WorldApi {
    @POST("api/v1/worlds")
    suspend fun createWorld(@Body request: CreateWorldRequest): WorldTask

    @GET("api/v1/worlds/{taskId}")
    suspend fun getWorld(@Path("taskId") taskId: String): WorldTask
}

object ApiClient {
    val api: WorldApi by lazy {
        require(BuildConfig.API_BASE_URL.startsWith("https://") ||
            BuildConfig.API_BASE_URL.startsWith("http://10.0.2.2")) {
            "ضبط عنوان الخادم في HY_WORLD_API_BASE_URL أولاً"
        }
        Retrofit.Builder()
            .baseUrl(BuildConfig.API_BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(WorldApi::class.java)
    }
}
