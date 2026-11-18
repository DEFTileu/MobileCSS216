# Simple ExcuseLab

Keep the existing offline excuse app and its seven screens. Simplify the implementation and appearance while retaining Kotlin, Compose, MVVM, StateFlow, navigation arguments and back navigation required for Week 12.

Use standard Material 3 components, system typography, a blue primary color, neutral surfaces and small category color accents. Remove promotional copy, custom press effects, shaking cards and decorative screen transitions. Keep tone selection, absurdity, favorites, history, copy/share and theme selection.

Approaches: rebuilding from scratch would discard working storage and tests; changing colors alone would leave the complicated presentation. Refactor the existing screens and preserve the tested data/domain layers. This is the implementation choice for the user's instruction to proceed.

Add no library until a concrete feature requires it. Existing Room, DataStore, Navigation and lifecycle dependencies remain because existing features use them. Preserve previous commits and contributor authorship. New commits use the configured user and actual execution time, with no artificial count target.

Handle generator save failures visibly and allow retry. Preserve cancellation. Verify JVM tests, debug build, lint and navigation on an emulator when available. Document checks that cannot run rather than claiming success.
