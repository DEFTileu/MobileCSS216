package com.excuselab.app.domain.generator

import com.excuselab.app.domain.model.Tone

// Local data, like the topic list in the Courses assignment.
object DefaultTemplates {

    // Each item contains a situation ID, a level and the excuse text.
    // Adding another excuse only requires another CoreTemplate in this list.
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
        CoreTemplate("birthday", 1, "My calendar synced wrong and moved your birthday to next week."),
        CoreTemplate("birthday", 1, "I wanted to wait until things calmed down so I could celebrate you properly."),
        CoreTemplate("birthday", 2, "I planned a surprise so subtle that even I didn't notice it happening."),
        CoreTemplate("birthday", 2, "I was saving my wishes so they'd collect interest. Happy birthday, plus eight percent."),
        CoreTemplate("birthday", 3, "I've been celebrating your birthday in a different time zone. It's still technically going on somewhere."),
        CoreTemplate("birthday", 3, "I ordered you a present, but the courier and I are now in a long-distance relationship."),
        CoreTemplate("birthday", 4, "Your cake was kidnapped by squirrels and I've spent all week negotiating its release."),
        CoreTemplate("birthday", 4, "I wrote you a card so moving that the post office kept it for emotional support."),
        CoreTemplate("birthday", 5, "I didn't forget. I travelled back in time to make sure you were born, which took most of the week."),
        CoreTemplate("birthday", 5, "Your birthday was declared a national secret and three governments swore me to silence."),
        CoreTemplate("meeting", 1, "My calendar was set to the wrong time zone and I showed up an hour late."),
        CoreTemplate("meeting", 1, "The meeting link expired and I spent the whole slot trying to get back in."),
        CoreTemplate("meeting", 2, "I gave a brilliant presentation, on mute, to an empty room."),
        CoreTemplate("meeting", 2, "I joined the right meeting at the wrong company. They were very welcoming."),
        CoreTemplate("meeting", 3, "My webcam switched on during lunch and I had to hide until the shame wore off."),
        CoreTemplate("meeting", 3, "I was stuck in a \"Your connection is unstable\" loop for exactly sixty minutes."),
        CoreTemplate("meeting", 4, "My cat accepted a competing invite on my behalf and I had to honour her commitment."),
        CoreTemplate("meeting", 4, "The smart lock on the meeting room didn't believe I work here and kept me in the lobby."),
        CoreTemplate("meeting", 5, "I attended telepathically. If you felt a sudden sense of clarity at minute 23, that was me."),
        CoreTemplate("meeting", 5, "The meeting went so well in my head that I considered it adjourned before it started."),
        CoreTemplate("message", 1, "I read it on the go, wanted to reply properly later, and later got away from me."),
        CoreTemplate("message", 1, "Your message got buried under 47 group chat notifications."),
        CoreTemplate("message", 2, "I typed a reply, my phone died, and I assumed it sent itself through sheer willpower."),
        CoreTemplate("message", 2, "I was writing the perfect response. It's still in drafts. It's very perfect."),
        CoreTemplate("message", 3, "Autocorrect turned my reply into a lasagne recipe, so I deleted it in shame."),
        CoreTemplate("message", 3, "I replied in my head so many times that my brain marked it as sent."),
        CoreTemplate("message", 4, "A seagull stole my phone mid-reply and I only got it back this morning."),
        CoreTemplate("message", 4, "My thumbs went on strike over working conditions and only returned after mediation."),
        CoreTemplate("message", 5, "I sent my reply by carrier pigeon to make it more personal. The pigeon has since started a family."),
        CoreTemplate("message", 5, "Your message was so profound I had to climb a mountain to process it."),
        CoreTemplate("task", 1, "The requirements changed halfway through and I had to redo most of it."),
        CoreTemplate("task", 1, "I was blocked waiting on someone else's input and didn't flag it early enough."),
        CoreTemplate("task", 2, "I made a to-do list for the task, then a list for the list, then lost the first list."),
        CoreTemplate("task", 2, "I worked on it so carefully that the progress is invisible to the naked eye."),
        CoreTemplate("task", 3, "I was about to finish when my computer installed 117 updates in a row."),
        CoreTemplate("task", 3, "The task and I disagreed about its scope and we are no longer speaking."),
        CoreTemplate("task", 4, "I hired my cat as an intern and she has been a terrible influence on deadlines."),
        CoreTemplate("task", 4, "A motivational poster fell on me and I'm still recovering from the inspiration."),
        CoreTemplate("task", 5, "I finished it in a parallel universe. That version of me is doing great, by the way."),
        CoreTemplate("task", 5, "A council of tiny frogs confiscated it, saying the world was not ready."),
        CoreTemplate("emergency", 1, "Something came up at home that I had to deal with immediately."),
        CoreTemplate("emergency", 1, "An unexpected family situation came up and everything else slipped."),
        CoreTemplate("emergency", 2, "My phone, my laptop and my patience all broke down on the same day."),
        CoreTemplate("emergency", 2, "A pipe burst at home, and so did my schedule."),
        CoreTemplate("emergency", 3, "A wasp got into my car and we had to set some boundaries before I could drive."),
        CoreTemplate("emergency", 3, "My neighbour trapped me in a ninety-minute conversation about fences."),
        CoreTemplate("emergency", 4, "A goat walked into my kitchen and claimed it as ancestral land."),
        CoreTemplate("emergency", 4, "My houseplants staged an intervention and I couldn't leave until we talked it through."),
        CoreTemplate("emergency", 5, "Gravity stopped working in my flat and I spent the afternoon on the ceiling."),
        CoreTemplate("emergency", 5, "Aliens abducted me and only let me go once I'd explained memes to them."),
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
