package com.scoop.app.core.media

import com.scoop.app.core.model.DownloadKind
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class DirectMediaPolicyTest {
    @Test fun acceptsDirectVideoAndAudioFiles() {
        assertEquals(DownloadKind.VIDEO, DirectMediaPolicy.kindFor("https://example.com/video.mp4?token=abc"))
        assertEquals(DownloadKind.AUDIO_ONLY, DirectMediaPolicy.kindFor("https://example.com/audio.MP3"))
        assertTrue(DirectMediaPolicy.accepts("https://example.com/video.mp4", "video/mp4; charset=binary", DownloadKind.VIDEO))
        assertTrue(DirectMediaPolicy.accepts("https://example.com/audio.mp3", "audio/mpeg", DownloadKind.AUDIO_ONLY))
    }

    @Test fun rejectsPagesPlaylistsAndMismatchedResponses() {
        assertEquals(null, DirectMediaPolicy.kindFor("https://example.com/watch?v=123"))
        assertEquals(null, DirectMediaPolicy.kindFor("https://example.com/stream.m3u8"))
        assertEquals(null, DirectMediaPolicy.kindFor("http://example.com/video.mp4"))
        assertFalse(DirectMediaPolicy.accepts("https://example.com/video.mp4", "text/html", DownloadKind.VIDEO))
        assertFalse(DirectMediaPolicy.accepts("https://example.com/audio.mp3", "audio/mpeg", DownloadKind.VIDEO))
    }
}
