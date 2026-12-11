package com.example

import com.example.data.CallDirection
import com.example.data.CallSession
import com.example.data.ChatSecurityHelper
import com.example.data.ChatThread
import com.example.data.NeonChatRepository
import com.example.data.OwnerConstants
import com.example.data.StatusUpdate
import com.example.data.UserAccount
import com.example.data.summarizeCallStats
import com.example.ui.theme.ChatFontSizeOption
import com.example.ui.theme.ChatFontStyleOption
import com.example.ui.theme.ChatReactionCatalog
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ExampleUnitTest {
    @Test
    fun addition_isCorrect() {
        assertEquals(4, 2 + 2)
    }

    @Test
    fun usernameNormalizationProducesValidHandles() {
        val first = NeonChatRepository.normalizeUsername("@User_One")
        val second = NeonChatRepository.normalizeUsername("  John_Doe_99  ")
        assertEquals("user_one", first)
        assertEquals("john_doe_99", second)
        assertTrue(NeonChatRepository.isValidUsernameFormat(first))
        assertTrue(NeonChatRepository.isValidUsernameFormat(second))
        assertFalse(NeonChatRepository.isValidUsernameFormat("ab"))
        assertFalse(NeonChatRepository.isValidUsernameFormat("user.one!"))
    }

    @Test
    fun ownerAndBanRulesAreEnforced() {
        assertTrue(OwnerConstants.isOwnerEmail("ayazbugti100@gmail.com"))
        assertTrue(OwnerConstants.isOwnerEmail(" AYAZBUGTI100@GMAIL.COM "))
        assertFalse(OwnerConstants.isOwnerEmail("other@gmail.com"))

        val bannedRegularUser = UserAccount(
            uid = "u1",
            email = "member@gmail.com",
            isBanned = true
        )
        assertTrue(bannedRegularUser.effectiveBanned)

        val ownerAccountEvenIfFlagged = UserAccount(
            uid = "owner",
            email = "ayazbugti100@gmail.com",
            isBanned = true
        )
        assertFalse(ownerAccountEvenIfFlagged.effectiveBanned)
        assertTrue(ownerAccountEvenIfFlagged.hasVerifiedBadge)
    }

    @Test
    fun storyPropertiesReflectViewsAndMediaType() {
        val videoStory = StatusUpdate(
            id = "s1",
            mediaType = "video",
            viewedBy = listOf("u1", "u2", "u3"),
            viewsCount = 2L
        )
        assertTrue(videoStory.isVideoStory)
        assertEquals(3, videoStory.effectiveViewsCount)

        val imageStory = StatusUpdate(
            id = "s2",
            mediaType = "image",
            viewedBy = listOf("u1"),
            viewsCount = 5L
        )
        assertFalse(imageStory.isVideoStory)
        assertEquals(5, imageStory.effectiveViewsCount)
    }

    @Test
    fun callHistoryStatsCountIncomingOutgoingAndMissed() {
        val me = "uid_me"
        val friend = "uid_friend"
        val calls = listOf(
            CallSession(id = "c1", callerUid = me, calleeUid = friend, status = "ended"),
            CallSession(id = "c2", callerUid = me, calleeUid = friend, status = "declined"),
            CallSession(id = "c3", callerUid = friend, calleeUid = me, status = "ended"),
            CallSession(id = "c4", callerUid = friend, calleeUid = me, status = "declined"),
            CallSession(id = "c5", callerUid = friend, calleeUid = me, status = "declined"),
        )

        assertEquals(CallDirection.OUTGOING, calls[0].directionFor(me))
        assertEquals(CallDirection.INCOMING, calls[2].directionFor(me))
        assertFalse(calls[1].isMissedFor(me))
        assertTrue(calls[3].isMissedFor(me))

        val stats = summarizeCallStats(calls, me)
        assertEquals(3, stats.incomingCount)
        assertEquals(2, stats.outgoingCount)
        assertEquals(2, stats.missedCount)
        assertEquals(5, stats.totalCount)
    }

    @Test
    fun chatReactionCatalogPlacesDefaultFirstWithoutDuplicates() {
        val ordered = ChatReactionCatalog.orderedQuickBar("🔥")
        assertEquals("🔥", ordered.first())
        assertEquals(ChatReactionCatalog.emojis.size, ordered.size)
        assertEquals(ordered.distinct().size, ordered.size)
    }

    @Test
    fun chatFontOptionsMapCleanlyWithFallbacks() {
        assertEquals(ChatFontSizeOption.SMALL, ChatFontSizeOption.fromId("small"))
        assertEquals(ChatFontSizeOption.LARGE, ChatFontSizeOption.fromId("LARGE"))
        assertEquals(ChatFontSizeOption.MEDIUM, ChatFontSizeOption.fromId("unknown"))

        assertEquals(ChatFontStyleOption.TYPEWRITER, ChatFontStyleOption.fromId("typewriter"))
        assertEquals(ChatFontStyleOption.CLASSIC, ChatFontStyleOption.fromId("classic"))
        assertEquals(ChatFontStyleOption.DEFAULT, ChatFontStyleOption.fromId(null))
    }

    @Test
    fun chatThreadArchiveCheckMatchesPerUser() {
        val thread = ChatThread(
            id = "u1_u2",
            participantUids = listOf("u1", "u2"),
            archivedBy = listOf("u1")
        )
        assertTrue(thread.isArchivedFor("u1"))
        assertFalse(thread.isArchivedFor("u2"))
    }

    @Test
    fun safetyCodeIsDeterministicAndSymmetricBetweenPeers() {
        val codeAB = ChatSecurityHelper.computeSafetyCode("alice_uid", "bob_uid")
        val codeBA = ChatSecurityHelper.computeSafetyCode("bob_uid", "alice_uid")
        assertEquals(codeAB, codeBA)
        val digitsOnly = codeAB.filter { it.isDigit() }
        assertEquals(60, digitsOnly.length)
    }

    @Test
    fun repeatReporterBanCheckTriggersAtThresholdAndProtectsOwner() {
        val first = ChatSecurityHelper.evaluateRepeatReporter(0, 0, isOwner = false)
        assertFalse(first.first)

        val secondWarning = ChatSecurityHelper.evaluateRepeatReporter(1, 1, isOwner = false)
        assertFalse(secondWarning.first)
        assertTrue(secondWarning.second.contains("warning", ignoreCase = true))

        val thirdBan = ChatSecurityHelper.evaluateRepeatReporter(2, 2, isOwner = false)
        assertTrue(thirdBan.first)

        val ownerImmune = ChatSecurityHelper.evaluateRepeatReporter(5, 10, isOwner = true)
        assertFalse(ownerImmune.first)
    }

    @Test
    fun peerBlockAndMessageVoiceCallHelpersWorkCorrectly() {
        val thread = ChatThread(
            id = "alice_bob",
            participantUids = listOf("alice", "bob"),
            blockedBy = listOf("bob")
        )
        assertTrue(thread.isBlockedByPeer("alice"))
        assertFalse(thread.isBlockedByPeer("bob"))

        val voiceMsg = com.example.data.ChatMessage(
            id = "m1",
            type = "audio",
            text = "Voice message (14s)"
        )
        assertEquals(14, voiceMsg.voiceDurationSecondsFallback())
        assertEquals("", voiceMsg.linkedCallId)

        val callMsg = com.example.data.ChatMessage(
            id = "m2",
            type = "call",
            text = "Voice call",
            mediaUrl = "call_abc_123"
        )
        assertEquals("call_abc_123", callMsg.linkedCallId)
        assertEquals(0, callMsg.voiceDurationSecondsFallback())

        assertEquals("alice__bob", ChatSecurityHelper.blockDocId(" alice ", " bob "))

        val sanitizedReason = OwnerConstants.sanitizeBanNotice("Banned by moderator (ayazbugti100@gmail.com)")
        assertEquals("Banned by moderator", sanitizedReason)
        assertFalse(sanitizedReason.contains("ayazbugti100@gmail.com", ignoreCase = true))

        val sanitizedNotice = OwnerConstants.sanitizeBanNotice("Contact ayazbugti100@gmail.com to review.")
        assertFalse(sanitizedNotice.contains("ayazbugti100@gmail.com", ignoreCase = true))
    }
}
