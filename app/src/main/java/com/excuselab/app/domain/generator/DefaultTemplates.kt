package com.excuselab.app.domain.generator

import com.excuselab.app.domain.model.Tone

/**
 * Built-in excuse content. Each situation has two hand-written cores per absurdity level; tone frames
 * deliver them in a different voice. To add content, append to these lists or combine another
 * [TemplateCatalog] with `+`.
 */
object DefaultTemplates {

    private class CoreBuilder(private val categoryId: String) {
        val cores = mutableListOf<CoreTemplate>()
        fun level(absurdity: Int, vararg texts: String) {
            texts.forEach { cores += CoreTemplate(categoryId, absurdity, it) }
        }
    }

    private fun situation(categoryId: String, block: CoreBuilder.() -> Unit): List<CoreTemplate> =
        CoreBuilder(categoryId).apply(block).cores

    private val cores: List<CoreTemplate> =
        situation("late_class") {
            level(1,
                "The bus skipped my stop because it was completely full.",
                "My phone updated overnight and quietly reset every alarm I had.")
            level(2,
                "A delivery truck parked across the whole street and nobody, including the driver, knew how to undo it.",
                "I got halfway here before noticing I was wearing two different shoes, so I went back.")
            level(3,
                "A pigeon boarded the bus and the driver refused to move until someone claimed it. Nobody did. I panicked and claimed it.",
                "The elevator stopped between floors and the only other passenger insisted we wait in silence for \"the right moment\".")
            level(4,
                "A flock of geese formed a perfect blockade on the crosswalk and I did not have the authority to negotiate.",
                "My shadow left without me this morning and I spent twenty minutes chasing it around the parking lot.")
            level(5,
                "I slipped into a parallel timeline where this class starts at 10:15. I've been back for nine minutes and I'm still jet-lagged.",
                "A wizard stopped me at the gate and needed someone to hold his staff while he filed his taxes.")
        } + situation("homework") {
            level(1,
                "My laptop crashed and the autosave only kept the title page.",
                "I left it in the library printer and someone walked off with the whole stack.")
            level(2,
                "I emailed it to myself and it went straight to spam, along with my confidence.",
                "My little brother drew a battle plan on the back of it and it is now considered classified.")
            level(3,
                "My dog didn't eat it, but he looked at it so disapprovingly that I started over three times.",
                "I finished it at 3 a.m., and I'm now fairly sure that part was a dream.")
            level(4,
                "A raccoon broke into my backpack and took only the homework. Frankly, I think he needed it more.",
                "My printer became self-aware and refuses to print anything it considers below its standards.")
            level(5,
                "I did it so well that it ascended to a higher plane of existence. It's teaching its own class now.",
                "Aliens borrowed it to research human suffering. They promised to return it with a peer review.")
        } + situation("late_work") {
            level(1,
                "There was an accident on the main road and traffic didn't move for half an hour.",
                "My train sat at the platform for twenty minutes because of a signal failure.")
            level(2,
                "My car keys were in the fridge. I still don't know why, and I'm afraid to ask.",
                "I locked myself out and had to wait for the neighbour who keeps my spare key.")
            level(3,
                "A runner in a full banana costume asked me for directions and I couldn't leave him lost.",
                "The coffee machine at the station gave me a free coffee and it felt rude not to savour it.")
            level(4,
                "My GPS rerouted me through a forest, a car wash and, briefly, a stranger's wedding.",
                "A cat sat on my laptop bag and I had to wait while it made some big decisions about its life.")
            level(5,
                "I was mistakenly crowned monarch of a small island and had to abdicate before catching the bus.",
                "Time stopped for everyone except me, so technically I was early and all of you were late.")
        } + situation("birthday") {
            level(1,
                "My calendar synced wrong and moved your birthday to next week.",
                "I wanted to wait until things calmed down so I could celebrate you properly.")
            level(2,
                "I planned a surprise so subtle that even I didn't notice it happening.",
                "I was saving my wishes so they'd collect interest. Happy birthday, plus eight percent.")
            level(3,
                "I've been celebrating your birthday in a different time zone. It's still technically going on somewhere.",
                "I ordered you a present, but the courier and I are now in a long-distance relationship.")
            level(4,
                "Your cake was kidnapped by squirrels and I've spent all week negotiating its release.",
                "I wrote you a card so moving that the post office kept it for emotional support.")
            level(5,
                "I didn't forget. I travelled back in time to make sure you were born, which took most of the week.",
                "Your birthday was declared a national secret and three governments swore me to silence.")
        } + situation("meeting") {
            level(1,
                "My calendar was set to the wrong time zone and I showed up an hour late.",
                "The meeting link expired and I spent the whole slot trying to get back in.")
            level(2,
                "I gave a brilliant presentation, on mute, to an empty room.",
                "I joined the right meeting at the wrong company. They were very welcoming.")
            level(3,
                "My webcam switched on during lunch and I had to hide until the shame wore off.",
                "I was stuck in a \"Your connection is unstable\" loop for exactly sixty minutes.")
            level(4,
                "My cat accepted a competing invite on my behalf and I had to honour her commitment.",
                "The smart lock on the meeting room didn't believe I work here and kept me in the lobby.")
            level(5,
                "I attended telepathically. If you felt a sudden sense of clarity at minute 23, that was me.",
                "The meeting went so well in my head that I considered it adjourned before it started.")
        } + situation("message") {
            level(1,
                "I read it on the go, wanted to reply properly later, and later got away from me.",
                "Your message got buried under 47 group chat notifications.")
            level(2,
                "I typed a reply, my phone died, and I assumed it sent itself through sheer willpower.",
                "I was writing the perfect response. It's still in drafts. It's very perfect.")
            level(3,
                "Autocorrect turned my reply into a lasagne recipe, so I deleted it in shame.",
                "I replied in my head so many times that my brain marked it as sent.")
            level(4,
                "A seagull stole my phone mid-reply and I only got it back this morning.",
                "My thumbs went on strike over working conditions and only returned after mediation.")
            level(5,
                "I sent my reply by carrier pigeon to make it more personal. The pigeon has since started a family.",
                "Your message was so profound I had to climb a mountain to process it.")
        } + situation("task") {
            level(1,
                "The requirements changed halfway through and I had to redo most of it.",
                "I was blocked waiting on someone else's input and didn't flag it early enough.")
            level(2,
                "I made a to-do list for the task, then a list for the list, then lost the first list.",
                "I worked on it so carefully that the progress is invisible to the naked eye.")
            level(3,
                "I was about to finish when my computer installed 117 updates in a row.",
                "The task and I disagreed about its scope and we are no longer speaking.")
            level(4,
                "I hired my cat as an intern and she has been a terrible influence on deadlines.",
                "A motivational poster fell on me and I'm still recovering from the inspiration.")
            level(5,
                "I finished it in a parallel universe. That version of me is doing great, by the way.",
                "A council of tiny frogs confiscated it, saying the world was not ready.")
        } + situation("emergency") {
            level(1,
                "Something came up at home that I had to deal with immediately.",
                "An unexpected family situation came up and everything else slipped.")
            level(2,
                "My phone, my laptop and my patience all broke down on the same day.",
                "A pipe burst at home, and so did my schedule.")
            level(3,
                "A wasp got into my car and we had to set some boundaries before I could drive.",
                "My neighbour trapped me in a ninety-minute conversation about fences.")
            level(4,
                "A goat walked into my kitchen and claimed it as ancestral land.",
                "My houseplants staged an intervention and I couldn't leave until we talked it through.")
            level(5,
                "Gravity stopped working in my flat and I spent the afternoon on the ceiling.",
                "Aliens abducted me and only let me go once I'd explained memes to them.")
        }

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
