package com.excuselab.app.domain.generator

import com.excuselab.app.domain.model.Tone

object DefaultTemplates {

    private val cores: List<CoreTemplate> = listOf(
        CoreTemplate("late_class", 1, "The bus skipped my stop because it was completely full."),
        CoreTemplate("late_class", 1, "My phone updated overnight and quietly reset every alarm I had."),
        CoreTemplate("late_class", 2, "A delivery truck parked across the whole street and nobody, including the driver, knew how to undo it."),
        CoreTemplate("late_class", 2, "I got halfway here before noticing I was wearing two different shoes, so I went back."),
        CoreTemplate("late_class", 3, "A pigeon boarded the bus and the driver refused to move until someone claimed it. Nobody did. I panicked and claimed it."),
        CoreTemplate("late_class", 3, "The elevator stopped between floors and the only other passenger insisted we wait in silence for \"the right moment\"."),
        CoreTemplate("late_class", 4, "A flock of geese formed a perfect blockade on the crosswalk and I did not have the authority to negotiate."),
        CoreTemplate("late_class", 4, "My shadow left without me this morning and I spent twenty minutes chasing it around the parking lot."),
        CoreTemplate("late_class", 5, "I slipped into a parallel timeline where this class starts at 10:15. I've been back for nine minutes and I'm still jet-lagged."),
        CoreTemplate("late_class", 5, "A wizard stopped me at the gate and needed someone to hold his staff while he filed his taxes."),
        CoreTemplate("homework", 1, "My laptop crashed and the autosave only kept the title page."),
        CoreTemplate("homework", 1, "I left it in the library printer and someone walked off with the whole stack."),
        CoreTemplate("homework", 2, "I emailed it to myself and it went straight to spam, along with my confidence."),
        CoreTemplate("homework", 2, "My little brother drew a battle plan on the back of it and it is now considered classified."),
        CoreTemplate("homework", 3, "My dog didn't eat it, but he looked at it so disapprovingly that I started over three times."),
        CoreTemplate("homework", 3, "I finished it at 3 a.m., and I'm now fairly sure that part was a dream."),
        CoreTemplate("homework", 4, "A raccoon broke into my backpack and took only the homework. Frankly, I think he needed it more."),
        CoreTemplate("homework", 4, "My printer became self-aware and refuses to print anything it considers below its standards."),
        CoreTemplate("homework", 5, "I did it so well that it ascended to a higher plane of existence. It's teaching its own class now."),
        CoreTemplate("homework", 5, "Aliens borrowed it to research human suffering. They promised to return it with a peer review."),
        CoreTemplate("late_work", 1, "There was an accident on the main road and traffic didn't move for half an hour."),
        CoreTemplate("late_work", 1, "My train sat at the platform for twenty minutes because of a signal failure."),
        CoreTemplate("late_work", 2, "My car keys were in the fridge. I still don't know why, and I'm afraid to ask."),
        CoreTemplate("late_work", 2, "I locked myself out and had to wait for the neighbour who keeps my spare key."),
        CoreTemplate("late_work", 3, "A runner in a full banana costume asked me for directions and I couldn't leave him lost."),
        CoreTemplate("late_work", 3, "The coffee machine at the station gave me a free coffee and it felt rude not to savour it."),
        CoreTemplate("late_work", 4, "My GPS rerouted me through a forest, a car wash and, briefly, a stranger's wedding."),
        CoreTemplate("late_work", 4, "A cat sat on my laptop bag and I had to wait while it made some big decisions about its life."),
        CoreTemplate("late_work", 5, "I was mistakenly crowned monarch of a small island and had to abdicate before catching the bus."),
        CoreTemplate("late_work", 5, "Time stopped for everyone except me, so technically I was early and all of you were late."),
    )

    private val frames: List<ToneFrame> = listOf(
        ToneFrame(Tone.PROFESSIONAL, "Please accept my apologies. {core} I will make sure this does not happen again."),
        ToneFrame(Tone.PROFESSIONAL, "In the interest of transparency: {core} I take full responsibility for the delay."),
        ToneFrame(Tone.PROFESSIONAL, "Thank you for your patience. {core} I have already taken steps to prevent a recurrence."),
        ToneFrame(Tone.PROFESSIONAL, "For context: {core} I'm happy to discuss this further at your convenience."),

        ToneFrame(Tone.CASUAL, "Okay so, funny story. {core} My bad!"),
        ToneFrame(Tone.CASUAL, "Honestly? {core} Not my finest moment."),
        ToneFrame(Tone.CASUAL, "Don't be mad, but {core_lc} Anyway, how's your day?"),
        ToneFrame(Tone.CASUAL, "Long story short: {core} Classic me, right?"),

        ToneFrame(Tone.DRAMATIC, "Brace yourself. {core} I have not been the same since."),
        ToneFrame(Tone.DRAMATIC, "Nobody could have prepared me for this. {core} And so I stand before you, changed forever."),
        ToneFrame(Tone.DRAMATIC, "It was a day like any other... until it wasn't. {core} The rest is history."),
        ToneFrame(Tone.DRAMATIC, "I will tell this story only once. {core} Please respect my privacy during this difficult time."),

        ToneFrame(Tone.RIDICULOUS, "BREAKING NEWS: {core} Experts are baffled. {garnish}"),
        ToneFrame(Tone.RIDICULOUS, "You won't believe this, but you have to. {core} {garnish}"),
        ToneFrame(Tone.RIDICULOUS, "Here is the official version of events. {core} {garnish}"),
        ToneFrame(Tone.RIDICULOUS, "Real talk: {core} {garnish}"),
    )

    private val garnishes: List<String> = listOf(
        "A goose witnessed everything and is willing to testify.",
        "I have a laminated diagram if you need one.",
        "My lawyer, who is a hamster, advised me to say nothing further.",
        "The full story is available as an interpretive dance.",
        "The moon can confirm all of this.",
        "A documentary crew is already involved.",
    )

    private val escalations: List<String> = listOf(
        "And that was before the volcano.",
        "Also, I may have accidentally become the mayor.",
        "The incident has since been declared a minor public holiday.",
        "Three helicopters were involved at some point.",
        "A small cult now worships the whole situation.",
        "NASA has asked me to stop calling them about it.",
    )

    val catalog: TemplateCatalog = TemplateCatalog(cores, frames, garnishes, escalations)
}
