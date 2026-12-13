package com.lilqupa2.duxtih.domain.model

enum class ContactKind { RISING, FALLING, DAMPER }

data class Contact(
    val tick: Int,
    val col: Int,
    val row: Int,
    val kind: ContactKind
)

data class Frame(
    val tick: Int,
    val x: Float,
    val y: Float,
    val vx: Float,
    val vy: Float,
    val resonance: Float
)

data class Trajectory(
    val frames: List<Frame>,
    val contacts: List<Contact>,
    val exitIndex: Int,
    val peakResonance: Float,
    val risingContacts: Int,
    val damperContacts: Int
)
