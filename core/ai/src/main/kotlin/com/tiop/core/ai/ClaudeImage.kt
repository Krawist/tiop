package com.tiop.core.ai

/**
 * An image sent to Claude.
 *
 * @property bytes Its content, as a file holds it.
 * @property mediaType Its type, such as « image/jpeg ».
 */
class ClaudeImage(val bytes: ByteArray, val mediaType: String)
