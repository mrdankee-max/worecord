package com.worecord.coreplugins.polls.creation

import com.worecord.entities.RNMessage
import com.discord.api.message.poll.MessagePoll

@Suppress("unused")
internal class PollCreatePayload(private val poll: MessagePoll) : RNMessage()
