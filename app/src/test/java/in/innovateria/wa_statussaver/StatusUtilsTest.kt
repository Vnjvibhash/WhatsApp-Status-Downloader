package `in`.innovateria.wa_statussaver

import `in`.innovateria.wa_statussaver.Models.MEDIA_TYPE_IMAGE
import `in`.innovateria.wa_statussaver.Models.MEDIA_TYPE_VIDEO
import `in`.innovateria.wa_statussaver.Models.MediaModel
import `in`.innovateria.wa_statussaver.Utils.getFileExtension
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class StatusUtilsTest {

    @Test
    fun getFileExtension_extractsLowercaseOrRawExtension() {
        assertEquals("mp4", getFileExtension("VID-20261227-WA0001.mp4"))
        assertEquals("jpg", getFileExtension("IMG.status.jpg"))
        assertEquals("", getFileExtension("noextension"))
        assertEquals("", getFileExtension("trailingdot."))
    }

    @Test
    fun mediaModel_defaultsAndEqualityWork() {
        val image = MediaModel(pathUri = "content://a/1.jpg", fileName = "1.jpg")
        assertEquals(MEDIA_TYPE_IMAGE, image.type)
        assertFalse(image.isDownloaded)

        val savedVideo = MediaModel(
            pathUri = "content://a/2.mp4",
            fileName = "2.mp4",
            type = MEDIA_TYPE_VIDEO,
            isDownloaded = true
        )
        assertEquals(MEDIA_TYPE_VIDEO, savedVideo.type)
        assertTrue(savedVideo.isDownloaded)
    }
}
