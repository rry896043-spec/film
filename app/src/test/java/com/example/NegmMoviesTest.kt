package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.data.firebase.SafeFirebaseManager
import com.example.data.local.CuratedCatalog
import com.example.data.model.ArabicSearchNormalizer
import com.example.data.model.MediaType
import com.example.data.model.StreamingServer
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class NegmMoviesTest {

    @Test
    fun `app name matches brand`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        assertEquals("NEGM MOVIES", context.getString(R.string.app_name))
    }

    @Test
    fun `firebase manager handles missing google services gracefully`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        // Without google-services.json, Firebase must safely report unavailable without crashing.
        val available = SafeFirebaseManager.isFirebaseAvailable(context)
        val auth = SafeFirebaseManager.getAuth(context)
        val db = SafeFirebaseManager.getFirestore(context)
        val webClientId = SafeFirebaseManager.getWebClientId(context)
        if (!available) {
            assertEquals(null, auth)
            assertEquals(null, db)
        }
        val resId = context.resources.getIdentifier("default_web_client_id", "string", context.packageName)
        if (resId == 0) {
            assertEquals(null, webClientId)
        } else {
            assertTrue(!webClientId.isNullOrBlank())
        }
    }

    @Test
    fun `streaming servers preserve exact original urls`() {
        assertEquals(
            "https://vidsrc.me/embed/movie?tmdb=693134",
            StreamingServer.VIDSRC.buildEmbedUrl(693134, MediaType.MOVIE)
        )
        assertEquals(
            "https://vidsrc.me/embed/tv?tmdb=1396&season=2&episode=5",
            StreamingServer.VIDSRC.buildEmbedUrl(1396, MediaType.TV, 2, 5)
        )
        assertEquals(
            "https://vidsrc.to/embed/movie/872585",
            StreamingServer.VIDSRC_TO.buildEmbedUrl(872585, MediaType.MOVIE)
        )
        assertEquals(
            "https://multiembed.mov/?video_id=1396&tmdb=1&s=1&e=3",
            StreamingServer.SUPEREMBED.buildEmbedUrl(1396, MediaType.TV, 1, 3)
        )
    }

    @Test
    fun `arabic and english search normalizer matches natural queries`() {
        val dune = CuratedCatalog.items.first { it.id == 693134 }
        val kira = CuratedCatalog.items.first { it.id == 700848 }

        assertTrue(ArabicSearchNormalizer.matches(dune, "Dune"))
        assertTrue(ArabicSearchNormalizer.matches(dune, "فيلم كثيب على موقع NEGM"))
        assertTrue(ArabicSearchNormalizer.matches(kira, "كيره والجن"))
        assertFalse(ArabicSearchNormalizer.matches(dune, "xyznonexistenttitle999"))
    }

    @Test
    fun `slug url contains movie name and id`() {
        val dune = CuratedCatalog.items.first { it.id == 693134 }
        assertTrue(dune.slug.startsWith("693134-"))
        assertTrue(dune.slug.contains("dune"))
        assertEquals("movie/${dune.slug}", dune.sharePath())
    }
}
