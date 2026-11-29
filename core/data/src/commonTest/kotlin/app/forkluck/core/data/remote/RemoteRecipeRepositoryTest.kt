package app.forkluck.core.data.remote

import app.forkluck.core.data.repository.RecipeSearchFailure
import app.forkluck.core.data.repository.failureOrNull
import app.forkluck.core.data.repository.variantsOrNull
import app.forkluck.core.model.RecipeRequest
import app.forkluck.core.model.VariantStrategy
import io.ktor.client.HttpClient
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.respond
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.http.ContentType
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpStatusCode
import io.ktor.http.headersOf
import io.ktor.serialization.kotlinx.json.json
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertTrue
import kotlin.test.assertNull

class RemoteRecipeRepositoryTest {

    @Test
    fun mapsTwoRowsIntoAPair() = runTest {
        val repository = repositoryReturning(payload(variant("lighter"), variant("faster", "faster")))

        val variants = assertNotNull(
            repository.twoVariants(RecipeRequest("chicken")).variantsOrNull(),
        )

        assertEquals("lighter", variants.first.id)
        assertEquals(VariantStrategy.FewerCalories, variants.first.strategy)
        assertEquals(VariantStrategy.Faster, variants.second.strategy)
        assertEquals("Chicken", variants.first.ingredients.single().name)
        assertEquals(6, variants.first.steps.single().durationMinutes)
    }

    @Test
    fun rejectsASingleRow() = runTest {
        val repository = repositoryReturning(payload(variant("only")))

        val result = repository.twoVariants(RecipeRequest("chicken"))

        assertNull(result.variantsOrNull())
        assertEquals(RecipeSearchFailure.NoVariants, result.failureOrNull())
    }

    @Test
    fun rejectsThreeRows() = runTest {
        val repository = repositoryReturning(
            payload(variant("a"), variant("b", "faster"), variant("c")),
        )

        val result = repository.twoVariants(RecipeRequest("chicken"))

        assertEquals(RecipeSearchFailure.NoVariants, result.failureOrNull())
    }

    @Test
    fun rejectsDuplicateRows() = runTest {
        val repository = repositoryReturning(payload(variant("same"), variant("same", "faster")))

        val result = repository.twoVariants(RecipeRequest("chicken"))

        assertEquals(RecipeSearchFailure.NoVariants, result.failureOrNull())
    }

    @Test
    fun rejectsUnknownStrategy() = runTest {
        val repository = repositoryReturning(payload(variant("a", "sideways"), variant("b", "faster")))

        val result = repository.twoVariants(RecipeRequest("chicken"))

        assertEquals(RecipeSearchFailure.Malformed, result.failureOrNull())
    }

    @Test
    fun mapsServerFailures() = runTest {
        val repository = repositoryReturning(payload(variant("a"), variant("b")), HttpStatusCode.InternalServerError)

        val result = repository.twoVariants(RecipeRequest("chicken"))

        assertEquals(RecipeSearchFailure.Server, result.failureOrNull())
    }

    @Test
    fun mapsMalformedPayloads() = runTest {
        val repository = repositoryReturning("{not json")

        val result = repository.twoVariants(RecipeRequest("chicken"))

        assertEquals(RecipeSearchFailure.Malformed, result.failureOrNull())
    }

    @Test
    fun lookupReturnsTheFirstRow() = runTest {
        val repository = repositoryReturning(payload(variant("solo"), variant("other", "faster")))

        val found = repository.variant("solo")

        assertEquals("solo", found?.id)
    }

    @Test
    fun forwardsExclusionsToTheBackend() = runTest {
        var requestedUrl: String? = null
        val engine = MockEngine { request ->
            requestedUrl = request.url.toString()
            respond(
                content = payload(variant("a"), variant("b", "faster")),
                status = HttpStatusCode.OK,
                headers = headersOf(HttpHeaders.ContentType, ContentType.Application.Json.toString()),
            )
        }
        val client = HttpClient(engine) {
            expectSuccess = false
            install(ContentNegotiation) {
                json(ForkluckJson)
            }
        }
        val repository = RemoteRecipeRepository(client, "https://test.supabase.co", "anon")

        repository.twoVariants(
            RecipeRequest(craving = "chicken", excludedVariantIds = setOf("one", "two")),
        )

        val url = assertNotNull(requestedUrl)
        assertTrue(url.contains("exclude="))
        assertTrue(url.contains("one"))
        assertTrue(url.contains("two"))
    }

    @Test
    fun rejectsBlankCravingWithoutCallingTheNetwork() = runTest {
        val repository = repositoryReturning(payload(variant("a"), variant("b")))

        val result = repository.twoVariants(RecipeRequest(""))

        assertEquals(RecipeSearchFailure.InvalidRequest, result.failureOrNull())
    }

    private fun repositoryReturning(
        body: String,
        status: HttpStatusCode = HttpStatusCode.OK,
    ): RemoteRecipeRepository {
        val engine = MockEngine {
            respond(
                content = body,
                status = status,
                headers = headersOf(HttpHeaders.ContentType, ContentType.Application.Json.toString()),
            )
        }
        val client = HttpClient(engine) {
            expectSuccess = false
            install(ContentNegotiation) {
                json(ForkluckJson)
            }
        }
        return RemoteRecipeRepository(
            client = client,
            baseUrl = "https://test.supabase.co",
            anonKey = "anon",
        )
    }

    private fun payload(vararg variants: String): String =
        variants.joinToString(prefix = "[", postfix = "]", separator = ",")

    private fun variant(
        id: String,
        strategy: String = "lighter",
        difficulty: String = "easy",
    ): String = """
        {
          "id": "$id",
          "recipe_id": "recipe-1",
          "recipe_name": "Lemon herb chicken",
          "servings": 2,
          "strategy": "$strategy",
          "calories": 420,
          "total_minutes": 30,
          "difficulty": "$difficulty",
          "differentiator": "grilled, no oil",
          "rationale": "Fewer calories, same dinner.",
          "ingredients": [{"name": "Chicken", "quantity": "500 g"}],
          "steps": [{"number": 1, "instruction": "Grill.", "duration_minutes": 6}]
        }
    """.trimIndent()
}
