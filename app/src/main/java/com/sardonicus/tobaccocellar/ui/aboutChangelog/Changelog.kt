package com.sardonicus.tobaccocellar.ui.aboutChangelog

import kotlinx.serialization.Serializable

val changelogEntries = listOf(
    ChangelogEntryData(
        versionCode = 0,
        versionNumber = "",
        buildDate = "",
        changes = listOf(),
        improvements = listOf(),
        bugFixes = listOf(),
        releaseNotes = listOf()
    ),

    ChangelogEntryData(
        versionCode = 73,
        versionNumber = "6.0.5",
        buildDate = "25 Dec, 2026",
        improvements = listOf(
            "Settings Multi-Device Sync: dialog now shows the associated e-mail when logged-in.",
            "Various minor UI and performance improvements."
        ),
        bugFixes = listOf(
            "Add/Edit Entry, Bulk Edit Screens: fixed the broken tab/page scrolling (again) when " +
                    "attempting to change pages by flicking when that flick lands on a text field.",
            "Filter Bottom Sheet, somewhat fixed a bug where pages would bounce when flicking pages."
        )
    ),

    ChangelogEntryData(
        versionCode = 72,
        versionNumber = "6.0.4",
        buildDate = "23 Dec, 2026",
        changes = listOf(
            "New Feature, Bulk Add: on Cellar screen, long-press the \"Add\" button and select " +
                    "\"Bulk Add\". This will take you to a special version of the Add Entry " +
                    "screen that keeps most fields pre-filled with whatever was previously entered. " +
                    "The blend, rating, notes, and tins list will clear between each save. Saving " +
                    "here does not automatically navigate back to the Cellar screen. A header has " +
                    "two buttons, one to track what you've saved so far and one to clear the entry " +
                    "form."
        ),
        improvements = listOf(
            "Text entry fields with a clear button: button appears when any length of text is " +
                    "entered (rather than four characters).",
            "Various minor UI and performance improvements."
        ),
        bugFixes = listOf(
            "Add/Edit screen: potentially fixed a crash related to using sync tin quantity on " +
                    "\"Details\" tab.",
            "Stats Screen: fixed a bug where when extra data is collated into an \"Other\" " +
                    "category and the slice for it is thin, the \"(Other)\" in the side-list was " +
                    "incorrectly positioned."
        ),
        releaseNotes = listOf(
            "New Feature Bulk Add: on Cellar screen, long-press the \"Add\" button and select " +
                    "\"Bulk Add\". This will take you to a special version of the Add Entry " +
                    "screen that that allows for adding multiple entries much faster. More " +
                    "details can be found in the full changelog or the \"Help/FAQ\" section."
        )
    ),

    ChangelogEntryData(
        versionCode = 71,
        versionNumber = "6.0.3",
        buildDate = "11 Dec, 2026",
        improvements = listOf(
            "Stats Screen: pie chart labels are now outlined for contrast rather than having a " +
                    "rectangular background.",
            "Various reliability and performance improvements."
        ),
        bugFixes = listOf("CSV Import: fix minor bug with tin mapping regarding grams/kilograms.")
    ),

    ChangelogEntryData(
        versionCode = 70,
        versionNumber = "6.0.2",
        buildDate = "29 Nov, 2026",
        improvements = listOf(
            "Rating filter improvements: when entering a range, if nothing would be returned by " +
                    "the range, the last entered value is bumped to the next closest rating to the " +
                    "one that was entered (low bumps down or high bumps up, depending on which was " +
                    "entered last).",
            "Further improved some elements UI adaptability: filter chip rows in Filtering sheet/" +
                    "pane \"Match\" setting options are enforced single line and the match label " +
                    "removed to allow more space.",
            "RTL Text: more texts get isolated parts in right-to-left layouts to render in the " +
                    "correct RTL order when the text is LTR (like English language words/phrases).",
            "Add/Edit Screen Notes entry: now possible to add the same word on a consecutive " +
                    "line that the previous ended with (with no punctuation). A fix was in place " +
                    "for some device keyboards duplicating the last word of a line when entering a " +
                    "new line (if no punctuation) which automatically deleted the duplicated word, " +
                    "but meant an immediate new line couldn't start with the same word that the " +
                    "previous ended with. Now they can (not that anyone probably was trying to do this anyway).",
            "Various other UI/UX tweaks/fixes and performance/stability improvements."
        ),
        bugFixes = listOf(
            "Stats Screen: fixed some loading issues in the \"Quick Stats\" section as well as a " +
                    "calculation bug that did not return the correct estimated weight when tins " +
                    "used grams units."
        )
    ),

    ChangelogEntryData(
        versionCode = 69,
        versionNumber = "6.0.1",
        buildDate = "17 Nov, 2026",
        improvements = listOf(
            "Reduced app size (created specific list localization and plurals functions instead " +
                    "of using a big localization package for those two minor/specific cases)."
        ),
        bugFixes = listOf(
            "Language selection: fixed app string downloads incorrectly showing a failure message " +
                    "when downloaded and added a longer delay for downloaded languages to apply " +
                    "before releasing loading state.",
            "Fixed some strings not line-breaking like they're supposed to and other special " +
                    "characters getting messed up (potentially).",
            "Settings screen, maybe fixed broken \"current setting\" display for tin conversion rates.",
            "Fixed Hebrew, Yiddish and Indonesian failing to recognize as installed."
        )
    ),

    ChangelogEntryData(
        versionCode = 68,
        versionNumber = "6.0.0",
        buildDate = "16 Nov, 2026",
        changes = listOf(
            "Localization (Translation): the app is being migrated for automatic language " +
                    "translation. If you are a native speaker and find errors in translation, " +
                    "please do not hesitate to e-mail me with corrections (email link on \"About\" " +
                    "screen). In particular, abbreviations (though rare) are going to be most " +
                    "prone to being wrong. Likewise there may be text that ends up cut-off due to " +
                    "varying word-lengths or otherwise has a weird layout. With this also bear in " +
                    "mind, when entering items with the app in your native language, use your " +
                    "natural comma separator when entering components, though it will recognize " +
                    "the Latin comma (,) regardless.",
            "New Language Settings: included with these translations is also now an option on the " +
                    "settings screen (under \"App & Database\") to choose a display language for " +
                    "the app (separate from your device settings). Choosing a different language " +
                    "downloads the language pack from Google. Additional language packs will only " +
                    "be a few kilobytes each. For convenience, any previously downloaded language " +
                    "packs as well as languages in device settings are placed at the top of the " +
                    "list, above a divider. \"System\" tries to follow the device's default " +
                    "language (if translation available, fallback to English if not)."
        ),
        improvements = listOf(
            "Sorting Improvements: anything sorted alphabetically now uses an improved sort that " +
                    "only considers the primary base letter, treating accents as secondary " +
                    "characteristics. This includes sorting in Cellar, Plaintext and even " +
                    "Autocomplete suggestions.",
            "Batch Edit: saving edits no longer automatically deselects previous selected entries.",
            "All Entry screens (Batch, Add/Edit), text input fields improved keyboard actions, " +
                    "detects if there's a \"next\" field to next into and if not, displays the " +
                    "\"done\" action.",
            "Cellar table view: widened the Brand, Blend, Type and Subgenre columns.",
            "Cellar entry quick edit menu, depending on space availability, the options in the " +
                    "middle were horizontally scrollable, dragging on the options now prevents " +
                    "table view underneath from scrolling. There are also now visual indications " +
                    "when this row is scrollable (faded border edges).",
            "On App Exit: clear any selected filtering when exiting via double-tap.",
            "Blend Details screen, added a slight hanging-indent styling to details section if " +
                    "any part runs to two or more lines.",
            "Metric weights, added support for kilograms to be displayed for large metric amounts " +
                    "(Stats, Add/Edit entry, etc).",
            "Various UI adaptive spacing and text size and other minor UI improvements.",
            "Stats screen \"Quick Stats\" section, fixed the first section of broad stats to not " +
                    "display certain stats if they're irrelevant (unused in database).",
            "Other minor reliability improvements.",
        ),
        bugFixes = listOf(
            "Add/Edit Entry Screen: fixed when flicking to change tabs, tab indicator wasn't moving " +
                    "to active tab.",
            "Backup/Restore: fixed a bug where some restore settings were failing.",
            "Fixed a layout bug on the Plaintext screen for older devices where the text fields " +
                    "were running to the edge of the screen.",
            "Fixed potential localization bugs regarding decimal numbers.",
            "Other minor bug fixes."
        ),
        releaseNotes = listOf(
            "Localization (Translation) started. These translations are automatic, machine " +
                    "translations (though they won't affect changelog or release notes). If you " +
                    "are a native-speaker of a language other than English and you notice " +
                    "translation or layout issues, please contact me with corrections:\n" +
                    "sardonicus.notadev@gmail.com\nSee the full changelog for more details."
        )
    ),

    ChangelogEntryData(
        versionCode = 64,
        versionNumber = "5.4.0",
        buildDate = "25 Sep, 2026",
        changes = listOf(
            "New Notification and setting for ready tins under \"App & Database\" on the Settings " +
                    "screen, \"Tin Ready Notifications\". Off by default, turn on and set the time " +
                    "of day for Tobacco Cellar to check for tins ready to open. Any tins you want " +
                    "to track aging, set a future date in the \"Open\" date field for the day you " +
                    "want to open. The time you set in the notification is when the app will wake-" +
                    "up in the background and check if any tins are ready to open that day (or any " +
                    "day since the previous notification). Tap the notification to see list of all " +
                    "tins that are ready. Works offline (it's a quick daily background check). " +
                    "Notification might lag a minute or two behind the set time (especially if " +
                    "the device is in power-saving mode).",
            "New Background Sync unintrusive status bar notification. Notification in status bar/" +
                    "shade to indicate when Multi-Device Sync is actively working, automatically " +
                    "dismisses when finished. Enable or disable in Device Settings > Apps > " +
                    "Tobacco Cellar > App info (additionally, long-press the app icon and tap \"" +
                    "App info\" on most devices/launchers to get to the same screen). Notification " +
                    "should be off by default for existing users running Android 12+."
        ),
        improvements = listOf(
            "Multi-device sync: more robust error handling.",
            "Minor UI tweaks and improvements.",
            "More reliability and efficiency improvements."
        ),
        bugFixes = listOf(
            "Filter Selection Validation, fixed a few bugs where the logic sometimes breaks and " +
                    "fails to deselect invalid filters or deselects still valid filters.",
            "Backup/Restore, fixed a bug where the signed-in email could be accidentally blanked-" +
                    "out on a restore, resulting in hanging sync attempts a need to sign-out and " +
                    "back in.",
            "Other minor bug fixes."
        ),
        releaseNotes = listOf(
            "New notifications feature. Notifications now available (off by default for existing " +
                    "users) for tins ready to be opened (aging) and for indicating when the Multi-" +
                    "Device Sync is active. See the full changelog for more details and instructions."
        )
    ),

    ChangelogEntryData(
        versionCode = 63,
        versionNumber = "5.3.3",
        buildDate = "16 Sep, 2026",
        bugFixes = listOf(
            "Cellar Screen, fixed a small bug where sometimes table columns get temporarily " +
                    "disabled and removed at app start."
        )
    ),

    ChangelogEntryData(
        versionCode = 62,
        versionNumber = "5.3.2",
        buildDate = "15 Sep, 2026",
        improvements = listOf(
            "Cross-device sync, further improvements to Network Monitor efficiency and reliability.",
            "Full Screen system status bars now hidden automatically (swipe to view) regardless " +
                    "of screen orientation, as long as there's no display cutout area.",
            "Dual Pane Layouts, if the second pane is collapsed, it remains so on navigation " +
                    "and only automatically re-expands if its content actually changes.",
            "Large Corner Radius devices, top bar and other UI elements now get extra padding to " +
                    "not be too close to the corners (if device reports corner radius and is " +
                    "running Android 12+).",
            "Startup and memory/resource management and efficiency improvements.",
            "Add/Edit entry screen, only collapse the top app bar if there's not enough height, " +
                    "regardless of device orientation.",
            "Other minor UI jank adjustments.",
            "Other performance and stability improvements."
        ),
        bugFixes = listOf(
            "Fixed a bug where settings screen could stop working when swapping between " +
                    "Dual/Single Pane instances without leaving the screen."
        )
    ),

    ChangelogEntryData(
        versionCode = 61,
        versionNumber = "5.3.1",
        buildDate = "9 Sep, 2026",
        improvements = listOf(
            "Plaintext Screen, the formatting guide list of placeholders is now more flexible to " +
                    "screen sizes (spreads the list into additional columns).",
            "Other minor UI/UX fixes/tweaks (mostly spacing and color corrections).",
            "General performance and reliability improvements."
        ),
        bugFixes = listOf(
            "Fixed Multi-Device sync bug related to network monitor that could result in random " +
                    "forced-closures of the app and issues with sync.",
            "Other minor bug fixes."
        )
    ),

    ChangelogEntryData(
        versionCode = 60,
        versionNumber = "5.3.0",
        buildDate = "4 Sep, 2026",
        changes = listOf(
            "Plaintext Export major changes: added a new option in the formatting tab to display " +
                    "the text as a list of Entries or as Tins. Listing as Tins will explode all " +
                    "tins for an entry into individual entries (and items with no tins will be a " +
                    "single entry). Sorting/sub-sorting options have been expanded, and all " +
                    "options are now generated by whether it's possible given the current filters " +
                    "rather than being based on format string (though tin sorting is only " +
                    "available when listing as tins)."
        ),
        improvements = listOf(
            "Dual Pane Layouts and Foldable Devices: the \"landscape only\" option now considers " +
                    "landscape orientation to be when the hinge is vertical (regardless of actual " +
                    "height/width ratio).",
            "Add/Edit Entry screen, small devices, collapse the top app bar when the keyboard " +
                    "is open in landscape.",
            "System back handling improved in dual pane layouts.",
            "Text selections now preserved on device rotation.",
            "Filtering: selected brands box now dynamically fills with as many chips as it can " +
                    "hold in the available space, rather than only holding up to 5.",
            "Focus clearing improvements: on any screen, most tab or navigation taps while a " +
                    "text field or copyable text is selected will instead clear focus (a second " +
                    "tap takes the normal action).",
            "Cross-Device Sync, the 12-hour check now updates with changes to your \"Allow Mobile" +
                    "\" preferences (previously was set permanently as whatever your mobile data " +
                    "setting was at the time it was first set up).",
            "Backup/Restore: device sync login state now saved/restored in manual backup process.",
            "Various other minor UI/UX fixes and refinements (e.g. in landscape with status bars " +
                    "hidden, prevent opening filter sheet from showing them).",
            "Efficiency and stability improvements."
        ),
        bugFixes = listOf(
            "Large Screen Add/Edit Entry screen: fixed bug if two column view is restricted to " +
                    "landscape only, tab position is lost when rotating device.",
            "Devices using single-pane layouts: fixed bug where rotation to landscape on About " +
                    "Screen navigated to Settings Screen in some cases.",
            "Plaintext Export bugs fixed: sorting menu positioning wrong on some devices, possible " +
                    "out-of-memory crash when entering format string in certain ways, format " +
                    "string not returning exactly as typed if it was detecting placeholders, " +
                    "some placeholders not working unless surrounded by spaces."
        ),
        releaseNotes = listOf(
            "Several performance enhancements and UI/UX improvements (especially more adaptive " +
                    "layouts for various screen sizes and types). I tried to thoroughly test " +
                    "everything, but if a bug has been introduced, do not hesitate to e-mail me. " +
                    "See full changelog for details."
        )
    ),

    ChangelogEntryData(
        versionCode = 59,
        versionNumber = "5.2.16",
        buildDate = "14 Aug, 2026",
        improvements = listOf(
            "Quick Edit: undoing changes in ratings, quantity and notes no longer automatically " +
                    "closes the dialog box.",
            "Large Screens: filter sheet when not in Dual Pane views is no longer paginated when " +
                    "screen is tall enough.",
            "Minor performance improvements."
        ),
        bugFixes = listOf(
            "Another fix to snackbar \"swipe to dismiss\" not working on some devices. Should " +
                    "now finally be fixed across the board."
        )
    ),

    ChangelogEntryData(
        versionCode = 58,
        versionNumber = "5.2.15",
        buildDate = "10 Aug, 2026",
        improvements = listOf(
            "Globally removed the confusing and useless \"Autofill\" button when long-pressing " +
                    "on text-fields (like for cut/copy/paste)."
        ),
        bugFixes = listOf(
            "Snackbar \"swipe to dismiss\" fix."
        )
    ),

    ChangelogEntryData(
        versionCode = 57,
        versionNumber = "5.2.14",
        buildDate = "9 Aug, 2026",
        bugFixes = listOf(
            "Fixed Cellar screen scrolling, list/table returning to top on device rotation and " +
                    "table view specifically losing scroll position when navigating away."
        )
    ),

    ChangelogEntryData(
        versionCode = 56,
        versionNumber = "5.2.13",
        buildDate = "2 Aug, 2026",
        improvements = listOf(
            "General UI/UX improvements: snackbar messages now show above open dialog scrims. " +
                    "Additionally, snackbars can now be swiped to dismiss.",
            "Settings Screen UI/UX: loading states and dialogs improved, loading states now show " +
                    "directly in the dialogs, except backup/restore which now show loading state " +
                    "on whole screen in Dual Pane layouts (both panes rather than just settings).",
            "Other general performance improvements."
        )
    ),

    ChangelogEntryData(
        versionCode = 55,
        versionNumber = "5.2.12",
        buildDate = "29 Jul, 2026",
        improvements = listOf(
            "Snackbar messages now centered in all layouts."
        ),
        bugFixes = listOf(
            "Multi-Device Sync fixed a bug where sync manager could get stuck on reporting a " +
                    "sync in progress."
        )
    ),

    ChangelogEntryData(
        versionCode = 54,
        versionNumber = "5.2.11",
        buildDate = "16 Jul, 2026",
        improvements = listOf(
            "UI and minor performance improvements."
        ),
        bugFixes = listOf(
            "Large Screen Table View in dual pane layouts, fixed the menu overlay for entries " +
                    "being too wide."
        )
    ),

    ChangelogEntryData(
        versionCode = 53,
        versionNumber = "5.2.10",
        buildDate = "28 Jun, 2026",
        improvements = listOf(
            "Fixed displays of \"last modified\" to ensure the automatic \"Epoch\" date isn't " +
                    "used when there's no valid last modified date.",
            "Dual pane layouts: navigation animation improvements.",
            "Other minor UI/UX tweaks, performance improvements (e.g. text labels next to " +
                    "checkboxes now also activate the boxes).",
        ),
        bugFixes = listOf(
            "Stats Screen: charts for BlendTypes, Subgenres, and Cuts were missing the labels for " +
                    "\"Unassigned\" slices (though the slice and percentage were shown)."
        )
    ),

    ChangelogEntryData(
        versionCode = 52,
        versionNumber = "5.2.9",
        buildDate = "19 Jun, 2026",
        bugFixes = listOf(
            "Large screen devices, for sure fixed the bug where the dual pane layout breaks " +
                    "and leaves stuck on the filter pane."
        )
    ),

    ChangelogEntryData(
        versionCode = 51,
        versionNumber = "5.2.8",
        buildDate = "19 Jun, 2026",
        improvements = listOf(
            "Minor UI polishing and improvements (e.g. clickable indication rounding)."
        ),
        bugFixes = listOf(
            "Fixed component and flavoring enablement states with regard to the Any/All/Only " +
                    "options.",
            "About screen: fix navigation bug causing a crash when navigating back using the " +
                    "top bar back button.",
            "Settings screen Backup/Restore: fixed a bug where the UI could black-out/hang when " +
                    "selecting both \"database\" and \"settings\" options in the restore process.",
            "Large Screen Devices: potentially fixed a bug where some devices end up stuck on " +
                    "the filter pane layout as a single pane."
        )
    ),

    ChangelogEntryData(
        versionCode = 50,
        versionNumber = "5.2.7",
        buildDate = "15 Jun, 2026",
        changes = listOf(
            "List/Table sorting: added sort by \"Last Modified\", as well as a last modified " +
                    "column in table view. Tip: if a last modified date looks wrong, like a " +
                    "weird year, edit the item and change one thing and save, then change it " +
                    "back and save again (last modified only updates if the item actually changes " +
                    "when saving an update; this can be done either from Edit Entry screen or " +
                    "from a Quick Edit menu action).",
            "Blend Details: added \"last modified\" date to details box (bottom-right corner)."
        ),
        improvements = listOf(
            "More performance, stability and memory overhead improvements.",
            "Auto-complete refinement: suggestions pop up less aggressively when no words start " +
                    "with the entered input (suggestion list based on input found within words).",
            "Plaintext Screen: improved loading speed, added padding on format tab when keyboard " +
                    "is open so the format guide can be scrolled into view without dismissing " +
                    "keyboard.",
            "CSV Import: improved performance and memory of importing CSV files.",
            "More performance improvements related to filtering."
        ),
        bugFixes = listOf(
            "Fixed a layout issue with the CSV Import Help screen.",
            "Fixed some potential navigation crashes.",
            "Other minor bugs fixed."
        ),
        releaseNotes = listOf(
            "New Sorting option: \"Last Modified\".",
            "Last modified (date) also added to Blend Details screen.",
            "More performance and stability improvements.",
            "Other minor bugs and some UI jank fixed."
        )
    ),

    ChangelogEntryData(
        versionCode = 49,
        versionNumber = "5.2.6",
        buildDate = "30 May, 2026",
        improvements = listOf(
            "Continuing performance and stability improvements, mainly with regards to the Multi-" +
                    "Device Sync feature, as well as several more memory overhead improvements."
        )
    ),

    ChangelogEntryData(
        versionCode = 48,
        versionNumber = "5.2.5",
        buildDate = "21 May, 2026",
        improvements = listOf(
            "Multiple background work and memory management improvements.",
            "Big performance and stability improvements (particularly related to startup time " +
                    "filtering, Stats screen, and memory overhead).",
            "Minor UI tweaks."
        ),
        bugFixes = listOf(
            "Potentially fixed some out-of-memory errors for some devices.",
            "Fixed a bug that causes a crash when signing-out of Multi-Device Sync."
        ),
        releaseNotes = listOf(
            "Big memory overhead and performance improvements, may also fix bugs related to out " +
                    "of memory issues.",
            "Fixed a bug that caused a crash during the Multi-Device Sync sign-out process."
        )
    ),

    ChangelogEntryData(
        versionCode = 47,
        versionNumber = "5.2.4",
        buildDate = "7 May, 2026",
        bugFixes = listOf(
            "Filter Button, fixed a small bug where the bottom bar filter button did not change " +
                    "appearance when it was disabled (example, during a search).",
            "Filtering, potentially fixed an uncommon crash from the chip-based filtering " +
                    "sections (like \"Subgenre\")."
        )
    ),

    ChangelogEntryData(
        versionCode = 46,
        versionNumber = "5.2.3",
        buildDate = "1 May, 2026",
        improvements = listOf(
            "Tabbed screens with text input: when dragging an unfocused text field to scroll to " +
                    "end of text, tabs won't swipe change if the field is internally scrollable " +
                    "unless it is already scrolled to the maximum in that direction.",
            "Large Screen Dual Pane Improvements: prevent showing the \"collapse\" button when " +
                    "tapping elements or tapping to clear focus (you still tap inside the pane to " +
                    "show the button, this just prevents showing the button unnecessarily when " +
                    "the intention is to do something else).",
            "Large Screen Dual Pane Improvements: added a new setting to optionally restrict the " +
                    "dual pane adaptive layout to landscape orientation only.",
            "Large Screen Dual Pane Improvements: combined the About and Settings screens into " +
                    "a single screen dual pane layout. Full changelog also opens in the second " +
                    "pane (when navigated to from the About screen).",
            "Filter Sheet: tapping inside the sheet itself in single pane layouts now clears " +
                    "focus within the sheet (like when the brand search box is selected).",
            "Various minor UI tweaks and fixes.",
            "Minor performance and stability improvements."
        ),
        bugFixes = listOf(
            "Auto-Complete text input suggestions: under some circumstances, some irrelevant " +
                    "suggestions were being populated for flavoring and component fields."
        )
    ),

    ChangelogEntryData(
        versionCode = 45,
        versionNumber = "5.2.2",
        buildDate = "15 Apr, 2026",
        changes = listOf(
            "New: About Screen (moved from Settings screen). The app and database version numbers " +
                    "are now located here as well as the full in-app changelog and some other " +
                    "things (play store listing, website, privacy and data policies).",
            "Settings Screen redesigned (moved \"About\" section to a new screen)."
        ),
        improvements = listOf(
            "Multi-Device Sync: added an option to sign-in with a Google Account that isn't " +
                    "already on the device, and added an intermediate state for the switch " +
                    "during the sign-in process."
        ),
        bugFixes = listOf(
            "Fixed a bug when exporting CSV, would export nothing when using the filtered option."
        ),
        releaseNotes = listOf(
            "New About Screen (access from top right menu on Cellar screen). Find the app/" +
                "database versions, changelog, contact (e-mail), and other useful links (like " +
                "privacy and data policies) here.",
            "Multi-Device Sync: added an option to sign-in with a Google Account that isn't " +
                    "already on the device.",
            "Bug fix: exporting CSV, would export nothing when using the filtered option.",
            "Other minor performance and stability improvements."
        )
    ),

    ChangelogEntryData(
        versionCode = 44,
        versionNumber = "5.2.1",
        buildDate = "7 Apr, 2026",
        improvements = listOf(
            "Plaintext Screen: the action icon row on the List tab is now collapsable, with the " +
                    "default state collapsed (tap the arrow button at the top right).",
            "Settings Screen: the current setting options are now displayed to the right of the " +
                    "setting button.",
            "Batch Edit: on filtering changes, deselects anything that was previously selected if " +
                    "it has been filtered out.",
            "Add/Edit Entry Screen: adjusted tooltip behavior for Sync? option, stays visible a " +
                    "maximum 30 seconds, disappears after 5 if not held, or half a second after " +
                    "being released if held. Also put a border on it nd prevent scrolling/tab " +
                    "changes while it's open.",
            "Release Notes: the introductory period for release notes to be set up required that " +
                    "new installs would see release notes. It's now complete and only updating " +
                    "users who will see release notes.",
            "Help/FAQ: updated some out-dated sections, added help for Multi-Sync, and set auto " +
                    "scrolling to expanded sections.",
            "Various minor UI tweaks (colors, positioning, sizing) and minor performance " +
                    "improvements.",
        ),
        bugFixes = listOf(
            "Tabbed Layouts: minor bug fix, if a field was selected and tab changes were made by " +
                    "tapping on the tab, the field wasn't properly being deselected."
        )
    ),

    ChangelogEntryData(
        versionCode = 43,
        versionNumber = "5.2.0",
        buildDate = "30 Mar, 2026",
        changes = listOf(
            "Cellar Screen new feature Quick Edits, the long-press entry menu now has a second " +
                    "option called \"Quick Edits\" which allows to you update an entry's star " +
                    "rating, favorite or dislike status, notes, or \"No. of Tins\" (if entry does " +
                    "not use sync tins option) without having to go to the full Edit Entry screen.",
            "New \"Release Notes\" dialog when first opening the app after an update. I realise " +
                    "most users never read changelogs or release notes, and many probably don't " +
                    "even realise when an app updates if they have automatic updates on. The " +
                    "new release notes dialog will only show when there are significant changes."
        ),
        improvements = listOf(
            "Cellar Screen entry menu behavior improved, a bunch of minor things like, long press " +
                    "on an entry with an already open menu no longer triggers haptic feedback.",
            "Tabbed Layouts on phones: device back navigation will now switch to the first tab " +
                    "before performing a back navigation. Back actions order: clear selection, " +
                    "switch to first tab, navigate to previous screen.",
            "Stats Screen: minor adjustment to when the outside listed slice labels get moved to " +
                    "align to the bottom (some cases there was overlap of these labels with the " +
                    "percentage labels).",
            "Add/Edit Entry screen: added a tooltip to the \"Sync?\" option to explain what it " +
                    "does."
        ),
        bugFixes = listOf(
            "Cellar Screen: fixed a minor bug where an entry menu was being incorrectly dismissed " +
                    "on device rotation. Actually several screens had this bug and they're all " +
                    "now fixed.",
            "Stats Screen: fixed a bug where the \"Data Total\" wasn't updating on filtering " +
                    "until scrolled away and returned to.",
            "Add/Edit Entry: fixed a minor bug where I forgot to include Notes text box and any " +
                    "Tins text boxes being focused to prevent swipe scrolling between tabs."
        ),
        releaseNotes = listOf(
            "New feature Quick Edit option in entry long-press menu.",
            "Release notes added as a dialog on update (this dialog).",
            "Minor bug fixes and improvements. See full changelog for details."
        )
    ),

    ChangelogEntryData(
        versionCode = 42,
        versionNumber = "5.1.3",
        buildDate = "16 Mar, 2026",
        improvements = listOf(
            "Cellar large screen dual pane layouts, if the second pane is collapsed on a Blend " +
                    "Details screen and the same entry is tapped again, the second pane will " +
                    "re-expand."
        ),
        bugFixes = listOf(
            "Adaptive Layout bug, accidentally forgot to reset the size points for large screens " +
                    "screens, resulting in nearly all phones doing adaptive large screen layouts."
        )
    ),

    ChangelogEntryData(
        versionCode = 41,
        versionNumber = "5.1.2",
        buildDate = "15 Mar, 2026",
        changes = listOf(
            "Dual Pane Layouts (large screens): the secondary pane can now be temporarily " +
                    "collapsed/expanded. Tap anywhere on the secondary pane to show a button in " +
                    "the top right corner to collapse. Tap the now large button to re-expand. " +
                    "Pane automatically re-expands on navigation actions.",
            "Settings, Large Screen layouts: new options in settings to enable/disable the dual " +
                    "pane layouts (Cellar, Dates, Stats screens) and two column tabbed layouts " +
                    "(Add/Edit, Batch Edit, and Plaintext screens)",
            "Plaintext Screen: now adapts to large screen as well by splitting the list view " +
                    "and formatting view into two columns. Standard phone layout also redesigned " +
                    "with tabbed layout."
        ),
        improvements = listOf(
            "Tabbed Layouts: prevent swipe to change tabs when a text input field is selected or " +
                    "when text is selected (copy/paste)—prevents accidentally swipe changing tabs " +
                    "while trying to select text or scroll inside a text field.",
            "Screens with text entry: device back navigation now clears text field focus before " +
                    "allowing back navigation.",
            "Edit Entry screens: fixed an issue where landscape view would cut-off the delete " +
                    "button. Also adapts better height to large devices.",
            "Fixed a few random bits of minor UI jank.",
            "General stability and performance improvements."
        ),
        bugFixes = listOf(
            "Two Pane layouts, fixed minor navigational bug: clicking the same entry a second " +
                    "time would lead to two copies on the navigation stack."
        )
    ),

    ChangelogEntryData(
        versionCode = 40,
        versionNumber = "5.1.1",
        buildDate = "6 Mar, 2026",
        bugFixes = listOf(
            "Filtering Bug fixed, previous update inadvertently caused all filter options to be " +
                    "disabled if tins and/or favorites/dislikes fields were unused by any items.",
            "Edit Entry, fixed a bug introduced by the last update that would cause a crash when " +
                    "trying to delete a tin."
        )
    ),

    ChangelogEntryData(
        versionCode = 39,
        versionNumber = "5.1.0",
        buildDate = "5 Mar, 2026",
        changes = listOf(
            "Continued large screen support: Add/Edit Entry screens now adapt to large screens " +
                    "with a left column containing the Details and Notes tabs and a right column " +
                    "for the Tins tab. The Batch Edit screen now also now adapts into a two column " +
                    "layout for large screens.",
            "Stats screen: new chart for seeing [up-to] the top ten brands by average blend rating " +
                    "(weighted by total number of rated entries)."
        ),
        improvements = listOf(
            "Screens with Tab Layouts (Add/Edit, Batch Edit): tabs can now be switched with a " +
                    "flick/drag gesture on the body of the tab. Tab changes are also now " +
                    "animated (slide).",
            "Blend Details and Edit Entry Tins lists: ensure that they always appear in the same " +
                    "order (the order in which they were added).",
            "Refined Auto-Complete text fields: eliminated some UI jank and made expansion of " +
                    "suggestions more consistent.",
            "Plaintext Screen: in the Save/Load Preset dialogs, the currently loaded preset is " +
                    "now indicated by a border highlight.",
            "General stability and performance improvements."
        ),
        bugFixes = listOf(
            "Filter Sheet crash: fixed a crash that could happen when re-opening the filter sheet " +
                    "after deleting a subgenre, cut, component, flavoring or tin container (if it " +
                    "were the last one of it's field).",
            "Filter Sheet Overflow Dialogs: fixed \"Clear All\" button not appearing in various " +
                    "overflow dialogs under certain height conditions, as well as some dialogs " +
                    "being dismissed on screen rotation.",
            "CSV Import Help: fixed incorrect page title.",
            "Edit Entry: fixed a bug that could lead to a crash when updating an item if tin " +
                    "labels were swapped between different tins when saving.",
            "Other minor bug fixes (UI related)."
        ),
        releaseNotes = listOf(
            "Continued adapting more app sections for large screen devices.",
            "Tabbed layout screens improved, see full changelog for details.",
            "Multiple quality of life improvements and bug fixes."
        )
    ),

    ChangelogEntryData(
        versionCode = 38,
        versionNumber = "5.0.0",
        buildDate = "8 Feb, 2026",
        changes = listOf(
            "Multi-device sync option (enable on settings screen). This option allows multiple " +
                    "devices that are all signed-in to the same Google account to update " +
                    "automatically when changes are made on one or the other to entries.",
            "Blend Details screen, URLs in notes text are now converted to clickable links. Any " +
                    "link must start with \"http://\", \"https://\" or \"www.\". Whatever you " +
                    "enter is assumed to be a valid URL (there is no validation). Feature is " +
                    "optional and on by default (change in settings).",
            "Adaptive Layout for large screen devices (tablets) now takes advantage of larger " +
                    "area on some screens. Cellar, Stats and Dates now split into two panes with " +
                    "the main content on the left and filtering or Blend Details on the right. " +
                    "More app sections to be made adaptive in the future (it's a lot of work). " +
                    "These layouts are a work in progress."
        ),
        improvements = listOf(
            "Filter sheet performance improvements (UI responsiveness), as well as some other " +
                    "screen loading performance.",
            "Filtering improvements: Component and Flavoring match options \"All\" and \"Only\" " +
                    "now become disabled if choosing that strictness with the given filters would " +
                    "result in no entries returned.",
            "Filtering improvements: filter selection history kept for rolling back selected " +
                    "filters if an edit to an entry would result in no returns (rolls back most " +
                    "recent selected filter until at least 1 entry returned).",
            "Settings Screen: made UI and settings dialogs more consistent.",
            "Selectable text (any screen that has it), clearing text selection cleaner/smoother " +
                    "and more stable.",
            "Cellar and Dates loading speed, performance and stability improved.",
            "Cellar List/Table Sorting: sorting by rating (or quantity) now shows rated or (in-" +
                    "stock) entries first and unrated (or out-of-stock) entries last, regardless " +
                    "of ascending/descending order. This change also applies to the Plaintext " +
                    "output screen.",
            "General stability and performance improvements."
        ),
        bugFixes = listOf(
            "Android AutoBackup might not have been setup properly, now tested, device automatic " +
                    "backup is confirmed to work correctly.",
            "Filtering bug: when selecting both Favorites and Dislikes together, other filtering " +
                    "options that still should have been selectable were being disabled. Also " +
                    "fixed another minor bug related to dislikes filtering.",
            "Restore Database: fixed sometimes when restoring the database, data was correctly " +
                    "imported, but the app wasn't displaying the actual data correctly unless " +
                    "something forced it to refresh (cold restart app, add new item, etc).",
            "Cellar screen, fixed sorting indicator direction for list and table views being " +
                    "backwards for the Rating and Quantity options.",
            "Fixed a minor rounding issue where rounded numbers only rounded toward even numbers.",
            "Fixed minor Light theme bug where opening filter sheet caused text and navigation to " +
                    "\"disappear\".",
            "Fixed a minor bug in Plaintext Export where conditional statements were not " +
                    "evaluated separately when tins as a sublist was present in the format string.",
            "Other minor UI tweaks and bug fixes."
        ),
        releaseNotes = listOf(
            "New feature multi-device sync, see changelog for full details.",
            "Large screen support started.",
            "Blend Details screen, URLs in notes text are now clickable.",
            "Filtering improvements.",
            "Multiple bug fixes and other improvements."
        )
    ),

    ChangelogEntryData(
        versionCode = 37,
        versionNumber = "4.1.0",
        buildDate = "4 Dec, 2025",
        changes = listOf(
            "New App Setting, set \"Sync Tins?\" to be selected by default when adding new " +
                    "entries from the Add Entry screen.",
            "Batch Edit screen now allows filtering the selectable items list. A new button opens " +
                    "the filter sheet (similar to Plaintext screen).",
            "Auto Complete on comma separated fields now gives suggestions when typing in-between " +
                    "existing comma-separated values and inserts suggestion at that point, " +
                    "rather than only after the last value.",
            "Cellar screen table view, Brand and Blend columns have been removed from the list " +
                    "of hideable columns. Columns are also now automatically hidden for fields " +
                    "that are unused in the database (overall, not affected by filtering).",
            "Sync Tins option no longer counts tins marked as finished for synchronizing \"No. of " +
                    "Tins\" with tin quantities. If you have entries with synced tins, there is a " +
                    "new setting added on the Settings screen to automatically update all entries " +
                    "with synchronized tins to this new calculation (top of \"App & Database " +
                    "Settings\"). This also runs automatically when changing conversion rates or " +
                    "marking a tin as finished, the function is provided here for existing synced " +
                    "tins or other potential future changes."
        ),
        improvements = listOf(
            "Improved loading speed of all screens, particularly Edit Entry and Stats screens.",
            "Filtering, in/out of stock filtering is now based on the display quantity (was " +
                    "previously was based on \"No. of Tins\", which could be out of sync with " +
                    "individual tin quantities).",
            "Components and flavorings are now sorted alphabetically on Blend Details and Edit " +
                    "Entry screens.",
            "Settings screen, Type/Subgenre display option now disables selectable options based " +
                    "on whether or not Type or Subgenre (or both) are even used in the database, " +
                    "and e-mail address is now selectable (for copying).",
            "Stats screen, adjusted pie chart labeling: listed labels now align to bottom of " +
                    "chart only when it would clash with percentage labels. Ultra thin slices at " +
                    "the top of the chart now have percentages listed horizontally across the top. " +
                    "Percentages are also now in localized format (decimal separator).",
            "Plaintext screen, added an indicator dot to the \"Filtering\" button to indicate " +
                    "when filtering is applied.",
            "Stability and performance improvements, minor UI improvements."
        ),
        bugFixes = listOf(
            "Potentially fixed a rare focus-related bug that could cause a crash."
        )
    ),

    ChangelogEntryData(
        versionCode = 36,
        versionNumber = "4.0.1",
        buildDate = "6 Nov, 2025",
        improvements = listOf(
            "Plaintext Output, made rating rounding optional. Not adding rounding will return the " +
                    "existing rating with up to 2 decimal places.",
            "Stability and performance improvements."
        ),
        bugFixes = listOf(
            "Minor UI corrections: ratings popup incorrectly stated 1 decimal place when 2 are " +
                    "allowed; overlay when star ratings or favorite/dislike unused incorrectly " +
                    "had border applied.",
            "Fixed minor blank list flash when switching between include/exclude states of some " +
                    "filters."
        )
    ),

    ChangelogEntryData(
        versionCode = 35,
        versionNumber = "4.0.0",
        buildDate = "4 Nov, 2025",
        changes = listOf(
            "Star Ratings added. Can be added via Add/Edit, CSV Import and Batch Edit. Is also a " +
                    "sortable (if displayed) and filterable field. Can always ben seen on Blend " +
                    "Details screens. Also exports to CSV (set scaling and rounding options at " +
                    "the moment of exporting).",
            "New Display Settings for the Cellar screen: Ratings Visibility and Type/Genre List " +
                    "Display. These options will also affect available sorting options.",
            "Ratings column (sortable) added to Table View.",
            "Table View, it's now possible to hide or show different columns. The control for " +
                    "this is next to the search bar, the same place as for list sorting.",
            "Export CSV changes: export to CSV now allows for exporting all entries, or only the " +
                    "currently filtered/sorted items. A popup now appears when clicking export to " +
                    "select this option (as well as ratings export scaling/rounding options).",
            "Plaintext Export, new placeholder for ratings, which includes scaling and rounding " +
                    "(set the max value and rounding option in the placeholder call).",
            "Filtering, \"Favorites\" and \"Dislikes\" no longer mutually exclusive, set both " +
                    "boxes to checked to show everything that is either favorite or disliked (" +
                    "same for exclusionary states)."
        ),
        improvements = listOf(
            "Minor UI tweaks: more consistent shaping for dialog popups, improved Cellar screen " +
                    "\"Quick Jump\" button color for light theme (inverted colors used in " +
                    "dark mode).",
            "Cellar Screen and Quick Jump button performance improved, quick jump now has more " +
                    "consistent and efficient behavior.",
            "Filter sheet, \"Favorites\" and \"Dislikes\" check boxes now skip over states that " +
                    "aren't available when clicking.",
            "Backup/Restore minor improvement, selecting both restore options of database and " +
                    "settings will now allow you to restore one or the other if the backup file " +
                    "only contains one or the other (previously would fail if the file was a db " +
                    "or settings only file). It will restore the part that is there.",
            "Stability and performance improvements."
        ),
        bugFixes = listOf(
            "\"Jump to\" quick scroll button, if the button was tapped while the list wasn't " +
                    "actively scrolling, it wasn't immediately disappearing once the top/bottom " +
                    "was reached.",
            "Filtering, fixed a bug related to the tri-state of \"Favorites\" and \"Dislikes\" " +
                    "checkboxes could end up disabled in some circumstances when clicked while " +
                    "other filters applied.",
            "App Theme, fixed a bug where the app theme might briefly show the wrong one in some " +
                    "instances, especially on slower devices, when the chosen app theme differs " +
                    "from the device system theme (e.g.: setting the app to Dark theme while the " +
                    "device system is in light mode).",
            "Stats Screen, corrected minor miscalculation in Quick Stats filtered tin containers.",
            "Cellar Screen Table View, ensured column headers don't sort columns if item menu is " +
                    "open or search field focused (clears focus or menu instead, if they're open).",
            "Plaintext Output, minor bug where the delimiter wasn't being removed from the last " +
                    "line if it was just blank spaces/lines."
        )
    ),

    ChangelogEntryData(
        versionCode = 34,
        versionNumber = "3.3.2",
        buildDate = "1 Oct, 2025",
        improvements = listOf(
            "Plaintext screen presets, included the saved delimiter in the save/load preset " +
                    "boxes and added a long-press to delete a preset. Also, tapping on the " +
                    "selected preset a second time or tapping the dialog box now deselects the " +
                    "preset.",
            "Plaintext screen print settings also added to manual backup (initial introduction " +
                    "of Plaintext already saved format string presets in manual backups).",
            "Minor UI fixes: filter sheet overflow chips were using wrong border color, and " +
                    "plaintext screen submenu when sorting by tin parameters wasn't displaying to " +
                    "the right of the main menu when there was room.",
            "Stability and performance improvements."
        ),
        bugFixes = listOf(
            "Plaintext screen, tapping to load a preset when one is not selected would cause a " +
                    "crash, the button is now disabled unless a preset is selected."
        )
    ),

    ChangelogEntryData(
        versionCode = 33,
        versionNumber = "3.3.1",
        buildDate = "23 Sept, 2025",
        improvements = listOf(
            "Corrected some of the instructions on the Plaintext Output screen, tweaked some of " +
                    "the UI (print dialog mainly), corrected some other minor UI errors.",
        )
    ),

    ChangelogEntryData(
        versionCode = 32,
        versionNumber = "3.3.0",
        buildDate = "22 Sept, 2025",
        changes = listOf(
            "New Plaintext option in the top bar menu on the cellar screen. This will present " +
                    "the currently filtered list/table (not search) as a plain text with your " +
                    "chosen output formatting where you can select/copy the list or print it out. " +
                    "Format string presets also get saved in manual backups."
        ),
        improvements = listOf(
            "List view, added switchable ascending/descending to sorting (default is ascending, " +
                    "tap the selected option again to switch to descending). Tapping an option " +
                    "doesn't automatically close the menu anymore, just tap the sort menu icon " +
                    "again or elsewhere on screen to dismiss.",
            "Table view added subgenre column to (column is also sortable).",
            "Manual backup minor improvement, should it fail, the process no longer creates an " +
                    "empty/blank backup file.",
            "Reliability and performance enhancements."
        ),
        bugFixes = listOf(
            "Cellar screen quick jump button intermittent bug, was sometimes not recognizing " +
                    "being at the bottom of the list and clearing like it should, and would " +
                    "re-appear if attempting to scroll down when already at the bottom.",
        )
    ),

    ChangelogEntryData(
        versionCode = 31,
        versionNumber = "3.2.1",
        buildDate = "28 Aug, 2025",
        improvements = listOf(
            "Filter sheet, types and ratings sections now display a text if these fields are unused.",
            "Cellar Screen quick search, search icon dropdown arrow hidden and clickability is " +
                    "disabled when neither tins nor notes are used, selectable search options " +
                    "now only show available options based on database data.",
            "Other minor UI tweaks and improvements."
        ),
        bugFixes = listOf(
            "Filter sheet, fixed a bug where the redundant/duplicate overlay was applied to \"Tin " +
                    "Containers\" filter section when containers weren't used.",
            "Fixed a list/table scroll return bug introduced in the last update where the return " +
                    "position wasn't working right (scroll to new item on add, return to position " +
                    "on return, etc)."
        )
    ),

    ChangelogEntryData(
        versionCode = 30,
        versionNumber = "3.2.0",
        buildDate = "22 Aug, 2025",
        changes = listOf(
            "Major behind-the-scenes changes to how filtering and items are returned (single " +
                    "source as opposed to per-screen) lead to performance gains, stability, and " +
                    "other new enhancements, though the user-side won't notice any direct change " +
                    "in behavior (beyond some improvements in responsiveness).",
            "Filter options now become disabled as others are applied if a given filter option " +
                    "is not found in the currently filtered items (one of the new enhancements " +
                    "afforded by the aforementioned \"behind-the-scenes\" change). Also, for chip" +
                    "-based filters, the overflow chip's count is the total of enabled chips in " +
                    "the overflow. Tapping this even when it says +0 will still open the overflow " +
                    "dialog and show all possible chips (though disabled).",
            "Filter options (selectable brands, and chip based fields other than types) re-order " +
                    "dynamically to be enabled first, then disabled.",
            "Quantity display has changed for Ounces/Pounds and Grams (\"Cellar Quantity Display\" " +
                    "option in settings). Previously, if an entry had no tins, it showed the " +
                    "default \"No. of Tins\" value. Now, the \"No. of Tins\" field is converted " +
                    "(using the conversion rates set in Settings) to display an estimated " +
                    "quantity (denoted by an asterisk). Estimations are also made when all of the " +
                    "unfinished tins for an item don't have a quantity.",
            "Filtering Component and Flavor matching options corrected/updated. \"(None Assigned)" +
                    "\" is now selectable regardless of match option and no longer mutually-" +
                    "exclusive in match option \"Any\".",
            "Tins filtering: opened status and finished status are no longer mutually-exclusive " +
                    "to one another. The tin filter checkboxes are still mutually-exclusive to " +
                    "each one's opposite (eg: has tins vs no tins), but now all three sets can be " +
                    "combined. Item (and tin sub-list) filtering based on tins filters has also " +
                    "been brought more in-line with the rest of filtering.",
            "Dates screen, tins filtering no longer disabled (could result in no returned info)." +
                    "The only exception is the aging tracker, which is always based on all entries " +
                    "regardless of the chosen filters.",
            "Cellar Screen sorting: table view now supports sorting by type column, while both " +
                    "list and table views now support sorting by quantity. Note, the sort order " +
                    "may differ between quantity display option \"No. of Tins\" and either grams " +
                    "or ounces/pounds due to calculations if you don't consistently use the " +
                    "quantity field on tins or sync the the \"No. of Tins\" with tins.",
        ),
        improvements = listOf(
            "Cellar screen quick jump-to-top/bottom button now shows when there's at least 75 " +
                    "items (previously only showed when there was at least 99).",
            "Filter sheet, page indicator area now swipe/flick-able to switch pages. The page dots " +
                    "can also still be tapped to jump pages, and you can still swipe/flick on the " +
                    "filter area itself.",
            "Filter sheet, Type filtering now dynamically shows only types that are actually used " +
                    "(similar to other chip-based filter fields).",
            "Filter button is reactivated on Stats and Dates screens when navigated to while " +
                    "a search is still active on the Cellar screen.",
            "Filter chip sections with overflows now have \"Clear All\" buttons in the overflow.",
            "Stats screen, Quick Stats more accurate total weight estimate.",
            "CSV Export: exporting as Tins now also exports the \"No. of Tins\" field and columns " +
                    "rearranged slightly to match the normal export column order.",
            "Stability and performance improvements.",
            "Minor UI tweaks/improvements, including stats screen, if there are too many thin " +
                    "slices at the top of chart (more than 4), percentages are now vertically " +
                    "stacked instead of alternating (helps for smaller phones).",
        ),
        bugFixes = listOf(
            "Fixed a potential bug with regard to focus states on some devices.",
            "Fixed bug in filter sheet where current filter page was lost when closing. Now, when " +
                    "the sheet is dismissed and re-opened, it will reopen to the last page it " +
                    "was on.",
            "Fixed search bugs: possibility of performing a blank search, switching the search to " +
                    "the \"Tin Label\" option was showing tins before searching (should only show " +
                    "after).",
            "Blend Details Screen, tins marked as \"Finished\" were being counted in the total " +
                    "tins quantity.",
            "CSV Import, there was a bug that would cause a temporary/partial error on import " +
                    "when a CSV contained duplicate brand/blend records.",
            "Fixed some other minor UI bugs."
        )
    ),

    ChangelogEntryData(
        versionCode = 29,
        versionNumber = "3.1.10",
        buildDate = "30 July, 2025",
        changes = listOf(
            "Table view blend details and edit navigation now behaves like list view (tap entry " +
                    "anywhere on row to go to details, long-press for menu to edit)."
        ),
        improvements = listOf(
            "Dates screen, much more accurate average time calculations in Quick Date Stats, as " +
                    "well as improving the layout of the Quick Date Stats text layout.",
            "Cellar screen Table view mode, table is now centered on screens that are wider than " +
                    "the table.",
            "Add/Edit Entry screens date selection, added a \"clear\" button to the date-picker " +
                    "to clear selected date on the calendar picker, eliminating the need to " +
                    "switch to input mode to erase a date. After tapping clear, tap confirm to " +
                    "clear a previously selected date.",
            "Add/Edit Entry screens, the down arrow for \"No. of Tins\" now sets the value to 0 " +
                    "if the field is blank.",
            "Drop-down selection menus (Add/Edit, CSV Import, Batch Edit), added a label to the " +
                    "\"blank/clear\" option for more clarity (\"(Blank)\").",
            "CSV Import screen, added a header to the mapping columns for clarity.",
            "Updated the Help/FAQ due to various changes over time and made it more concise.",
            "Other minor UI, performance and stability improvements."
        ),
        bugFixes = listOf(
            "Fixed Edit Entry screen, when switching to the notes tab without having yet changed " +
                    "any details or viewing tins tab, Details tab would falsely indicate an error.",
            "Details screen, tins marked as \"Finished\" were being counted in the quantity."
        )
    ),

    ChangelogEntryData(
        versionCode = 28,
        versionNumber = "3.1.9",
        buildDate = "22 July, 2025",
        improvements = listOf(
            "Performance and stability improvements, another tweak to Auto Complete suggestions " +
                    "for smoother closing of the list when selecting a suggestion."
        ),
        bugFixes = listOf(
            "Fixed another bug in the Dates screen that resulted in a crash."
        )
    ),

    ChangelogEntryData(
        versionCode = 27,
        versionNumber = "3.1.8",
        buildDate = "22 July, 2025",
        improvements = listOf(
            "Swapped the order of tin filtering check boxes and tin containers in the filter sheet.",
            "Performance and stability improvements.",
        ),
        bugFixes = listOf(
            "Yet another attempt to fix autocomplete suggestions on some devices not properly " +
                    "dismissing. Hopefully this time it's FINALLY fixed and consistent."
        )
    ),

    ChangelogEntryData(
        versionCode = 26,
        versionNumber = "3.1.7",
        buildDate = "19 July, 2025",
        improvements = listOf(
            "Added a notification dot to the Dates navigation button if any tins are ready today " +
                    "through the next 7 days based on tin \"open date\"s having been " +
                    "previously set to a future date. The dot will disappear upon viewing the " +
                    "Dates screen and will only reappear when a new tin is ready.",
            "Refined the autocomplete suggestion fields once more for better control over when " +
                    "suggestions appear/dismiss and their offset above/below the input field. " +
                    "Pressing the device back button now dismisses the keyboard, then the " +
                    "suggestions, then navigates back. Suggestions are now also properly removed " +
                    "when matching entered text.",
            "Revert some entry fields to being sentence capitalization by default as this seems " +
                    "more commonly how such fields are used in other apps/sites. Affected fields " +
                    "are brand, blend, subgenre and tin label.",
            "More stability and performance improvements."
        )
    ),

    ChangelogEntryData(
        versionCode = 25,
        versionNumber = "3.1.6",
        buildDate = "14 July, 2025",
        improvements = listOf(
            "Slight tweak to Dates screen, moved the date to the same line as the tin for \"Other " +
                    "tins ready this month\".",
            "Added a disabled state to the \"Dates\" navigation button in the bottom app bar if " +
                    "dates are unused (reacts without regard to selected filters).",
            "Autocomplete Suggestion fields improved.",
            "Changed Cellar screen display message when no entries are returned based on chosen " +
                    "filters or search input.",
            "Further stability and performance improvements."
        ),
        bugFixes = listOf(
            "Fixed bug in Filter Sheet randomly causing a crash in some circumstances."
        )
    ),

    ChangelogEntryData(
        versionCode = 24,
        versionNumber = "3.1.5",
        buildDate = "8 July, 2025",
        improvements = listOf(
            "Added a check to disable the \"Unassigned\" chip in the type section of the filter " +
                    "sheet if no entries are unassigned to a blend type.",
            "Minor reliability and performance improvements."
        ),
        bugFixes = listOf(
            "Fixed another bug with the Dates screen causing a crash in some cases."
        )
    ),

    ChangelogEntryData(
        versionCode = 23,
        versionNumber = "3.1.4",
        buildDate = "2 June, 2025",
        improvements = listOf(
            "Add/Edit entry, eliminated the need to enter a leading \"0\" for fractional amounts " +
                    "on tins. It's now possible to simply enter \".75\" instead of \"0.75\".",
            "CSV Import, a slight refinement to parsing tin quantity to handle potential cases of " +
                    "tin quantities being in varied presentations (mixed separators, lacking unit " +
                    "qualifiers, having only a unit qualifier and no amount, etc).",
            "Added themed icon support for Android 12/13+.",
            "Slight adjustment to date calculations for better accuracy.",
        )
    ),

    ChangelogEntryData(
        versionCode = 22,
        versionNumber = "3.1.3",
        buildDate = "28 May, 2025",
        improvements = listOf(
            "Filter sheet minor UI improvement to tins section check boxes, the text now resizes " +
                    "(some smaller phones the text would get cut off or pushed to a new line).",
            "Home screen, conditionally disable tin label and notes search options from even " +
                    "being selected if no entries contain tins or notes.",
            "Settings screen, added missing \"cancel\" buttons to some dialogs.",
            "Stats screen, minor UI improvement in the expand/collapse of Quick Stats section, " +
                    "it's now a divider with an arrow (looks better than just a text that says " +
                    "expand/collapse, still functions the same way).",
            "Locale-specific number formatting where applicable based on device locale settings. " +
                    "Includes all numerical entry fields, any displays related to quantities, and " +
                    "CSV import/export. However for entry fields, grouping separators are " +
                    "disallowed (only decimal separators and digits allowed, and leading 0 is " +
                    "required for sub 1 numbers, eg. 0.5).",
            "Further number formatting improvements in quantities include dropping trailing " +
                    "decimal 0's in all places where this previously was missed.",
            "CSV Import, more robust number/quantity safety when parsing the quantity/unit in tin " +
                    "mapping to ensure parsed quantities remain viable (rounds off decimals " +
                    "beyond 2 places).",
            "Handled various potential errors more gracefully (do not allow app to crash, log " +
                    "error and pass message to user of the error).",
            "Updated the CSV import help dialog with information I forgot to add back when I " +
                    "updated the mapping options to allow importing \"No of Tins\" separately or " +
                    "syncing it with tin quantities (optional).",
        ),
        bugFixes = listOf(
            "Dates screen, fixed a bug that would intermittently cause a crash when navigating to " +
                    "the dates screen."
        )
    ),

    ChangelogEntryData(
        versionCode = 21,
        versionNumber = "3.1.2",
        buildDate = "22 May, 2025",
        improvements = listOf(
            "Stats screen Quick Stats sub-sections, if the name of what's being counted is too " +
                    "long, now resizes to fit. Also, the number of opened tins in the first " +
                    "section of Quick Stats now has visibility conditional on the use of tin " +
                    "open dates (previously always showed and showed 0 even when tins or dates " +
                    "weren't used).",
            "Stats screen also added subtle headers to each subsection for clarity. Also set to " +
                    "scroll back to the top of the screen when collapsing quick stats.",
            "Minor detail, but further shortened the suggested file names for backup files. They " +
                    "now take the pattern \"TC_[db/settings/complete]_[Short-Date-Format]\". The " +
                    "date format is based on your locale (day, month, year order). For example, " +
                    "a database backup will suggest \"TC_db_5-22-25.tcbu\"."
        ),
        bugFixes = listOf(
            "Fixed bug on Stats screen where components and flavorings weren't being counted " +
                    "and mapped correctly in the Quick Stats.",
            "Fixed bug on Stats screen where the number of opened tins in the first section was " +
                    "not being printed on a new line."
        )
    ),

    ChangelogEntryData(
        versionCode = 20,
        versionNumber = "3.1.1",
        buildDate = "19 May, 2025",
        bugFixes = listOf(
            "Fixed a crash on app startup related to new Google/Android messing up the Datastore " +
                    "api (no longer works with the code shrinking)."
        )
    ),

    ChangelogEntryData(
        versionCode = 19,
        versionNumber = "3.1.0",
        buildDate = "19 May, 2025",
        changes = listOf(
            "Cellar screen, added list view sorting option to the header.",
            "List view mode now expands a basic filtered list of tins for an item if a tin filter " +
                    "is chosen (listed tins for an item also fit the tin filtering).",
            "Filtering, added a \"(None Assigned)\" option for components and flavorings, as well " +
                    "as adding more tins filters: opened/unopened, finished/unfinished, and " +
                    "containers. Please see the Help/FAQ for more details.",
            "Changed the \"Container\" search option to \"Tin Label\" as searching containers is " +
                    "now redundant/irrelevant with the new filters, and searching by \"Tin Label\" " +
                    "is likely more useful.",
            "Stats screen, added two more sub-sections to Quick Stats, one for components and one " +
                    "for flavorings."
        ),
        improvements = listOf(
            "Set up the status bar to hide automatically in landscape orientation to provide a " +
                    "little more usable reading space. In landscape, you can swipe down to see " +
                    "the status bar temporarily.",
            "Stats screen Quick Stats section now sorts the various sub-sections in descending " +
                    "order (by the \"Raw Stats\" values) and keeps the filtered stat in-line with " +
                    "the raw stat. Text can now be selected (highlight and copy) and dividers " +
                    "added between sub-sections.",
            "Stats screen pie charts where \"... by Tins\" has been re-labelled to \"... by \"No. " +
                    "of Tins\"\" for clarity of the data source.",
            "Minor UI polishing (filter applied indicator, padding on various elements, etc).",
            "Made \"Quick Date Stats\" on the Dates screen selectable (highlight and copy text).",
            "Disabled the Filter button and set disabled colors when on a search result (as " +
                    "filters don't apply to the search).",
        ),
        bugFixes = listOf(
            "Dates screen fixed a minor bug where if no date data was present, it wasn't showing " +
                    "the correct layout (instead, just showing all sections empty).",
            "Cellar Table view fixed a minor bug where list position could be lost when changing " +
                    "sorting while in a search result.",
        )
    ),

    ChangelogEntryData(
        versionCode = 18,
        versionNumber = "3.0.2",
        buildDate = "7 May, 2025",
        improvements = listOf(
            "Batch Edit screen, moved the \"Save\" button to outside the scroll column of the " +
                    "fields (might appear hidden if user doesn't realize column scrolls).",
            "Changed some input fields keyboard action to \"Next\" (batch edit screen and " +
                    "components field in add/edit screens).",
        ),
        bugFixes = listOf(
            "Fixed another bug with CSV import for Components and Flavoring not correctly " +
                    "importing in some cases. This should now be completely fixed for all cases.",
            "Fixed another bug with CSV import not handling \"Production Status\" field correctly " +
                    "resulting in a crash when using the update option.",
            "Fixed bug Edit Entry when changing components or flavoring, was failing to add or " +
                    "remove values correctly if no other fields were also being changed."
        )
    ),

    ChangelogEntryData(
        versionCode = 17,
        versionNumber = "3.0.1",
        buildDate = "4 May, 2025",
        improvements = listOf(
            "Blend Details and Dates screens: whenever a time period is shown, if the date is " +
                    "equal to today, it now says \"today\" instead of \"less than a day\".",
            "Improved loading speed of Edit Entry screen."
        ),
        bugFixes = listOf(
            "Fixed CSV import where Components and Flavoring weren't importing correctly.",
            "Fixed Dates screen: quick date stats weren't showing if there was only an average " +
                    "wait time stat (and no others).",
            "Fixed Dates screen, all tins within range of Aging Tracker where being counted, when " +
                    "it should only have been those in range that aren't marked \"finished\".",
            "Fixed Blend Details screen, when editing an item from here, upon returning, the old " +
                    "data was still being shown rather than updating.",
            "Fixed Stats screen: tin stats in the Quick Stats would always show \"0 opened\" when " +
                    "tins or dating feature wasn't used rather than just not being shown.",
            "Fixed a crash when deleting an item from the Edit Entry screen.",
        )
    ),

    ChangelogEntryData(
        versionCode = 16,
        versionNumber = "3.0.0",
        buildDate = "1 May, 2025",
        changes = listOf(
            "New feature Dates tracking screen to see details about dates, such as blends that " +
                    "are up-coming, in cellar for a certain length of time, date stats and more. " +
                    "Please see the Help/FAQ for more details.",
            "Filtering: added \"Only\" component matching option. \"Any\" and \"All\" remain the " +
                    "same as they were while the new option \"Only\" is more strict, returning " +
                    "only exact matches to the selected components. Also added a filter option to " +
                    "return only those items that have tins and filtering options for production " +
                    "status.",
            "Tins now have an additional option to mark as being finished, which has also been " +
                    "added to Add/Edit screens and CSV import field.",
            "Flavoring field now added to items and to CSV Import, Add/Edit/Batch Edit screens, " +
                    "and filtering sheet.",
            "Stats screen, added an estimated weight statistic (based on \"No. of Tins\" field), " +
                    "and number of open tins (based on tins with an open date and not marked as " +
                    "finished) in quick stats.",
            "Batch Edit, added the ability to batch add/remove components (does not otherwise " +
                    "affect existing components other than adding/removing the listed component" +
                    "(s) if they aren't/are present, depending on add or remove).",
            "CSV Import: syncing tins now optional when collating tins, now you can still map a " +
                    "column to \"No. of Tins\" when collating tins without syncing. Please only " +
                    "map whole numbers to the No. of Tins field, no exact quantities (like " +
                    "\"5.7 oz\"... you can try, but it will just return 1).",
            "Updated the Help/FAQ section for new the new and changed functionalities."
        ),
        improvements = listOf(
            "Filtering button now shows an indicator when filters are present.",
            "Stats screen, altered pie chart labelling again for light theme (background color).",
            "Add/Edit screen tins tab, slight adjustment to showing the error state for Unit field " +
                    "(now does not display error state if unit field is focused). Updated label " +
                    "placeholder text to show the error color when label is blank and unfocused.",
            "Add/Edit screen tin dates, improved date picker dialog where if the date selection " +
                    "is restricted by the existence of other dates and the current field is blank, " +
                    "the initially displayed month will be at the start/end of the selectable " +
                    "range, rather than always on the current month.",
            "Changed input fields for brand, blend, subgenre and tin label to capitalize every " +
                    "word rather than just the first word.",
            "Blend Details screen, moved the favorite/dislike icon to the header and added an " +
                    "icon to navigate to the edit entry screen. Also added the new flavoring " +
                    "field and conditionally show the open time based on whether or not a tin is " +
                    "finished.",
            "Backup Restore: Improved error messaging (more specific reasons for failures), as " +
                    "well as restore database being able to handle migrations from backups with " +
                    "an older database schema to the current database schema (does not include " +
                    "backups from the first iteration of backup/restore prior to app v. 2.7.0).",
            "Adjusted some of the light-theme colors (Filter Sheet box-colorings and other " +
                    "oddities that didn't translate well), other minor UI improvements (loading " +
                    "indicator background and/or scrim colors on different screens, background " +
                    "color of labels on Stats screen in light theme).",
            "Improved the auto-adjusting text labels in various places (CSV Import, Batch edit, " +
                    "Add/Edit entry). They now resize very efficiently and instantly (no longer " +
                    "see them manually shrinking).",
            "Batch Edit screen, on the edit tab, labels and text fields now have relative widths " +
                    "(more sensible for landscape orientation). Other minor UI improvements."
        ),
        bugFixes = listOf(
            "Home Screen after restoring a backup would show all the items, but briefly the " +
                    "quantities would be out of sync and display \"--\" until recalculated. Now, " +
                    "if the quantities haven't been formatted, the loading indicator is " +
                    "displayed, but formatting is much faster now.",
            "Edge-to-edge enforcement issues: fixed the status and navigation bars on pre-Android " +
                    "15 phones. The status and notification bars should now be consistently black " +
                    "and everything should now be visible regardless of the device system " +
                    "light/dark mode."
        )
    ),

    ChangelogEntryData(
        versionCode = 15,
        versionNumber = "2.7.0",
        buildDate = "27 Mar, 2025",
        changes = listOf(
            "Backup/Restore database function, did not work exactly correct, which could result " +
                    "in corruption on RESTORE. The backup and restore operations now work " +
                    "correctly. The backups are also much smaller (lossless compression). You " +
                    "will need to create a new backup if you wish to use the backup function, " +
                    "from this version on, backups created in previous versions will not work! " +
                    "If you have previously RESTORED from a database backup (and only restored), I " +
                    "highly suggest you export as a CSV (Normal Export if you haven't saved any " +
                    "tins, Export as Tins if you have), import the CSV you just exported (use " +
                    "\"collate as tins\" option if you exported as tins). This will ensure the " +
                    "database is clean and integrity is intact. Now you can create a new backup " +
                    "file with confidence that there will be no data loss or corruption.",
            "Cellar Screen quick Blend Search now can be switched to a \"Notes\" or \"Container\" " +
                    "search by tapping the search icon on the left to open a dropdown menu. The " +
                    "The default option is \"Blend\".",
            "Add/Edit screens, tin entry date pickers now restrict selectable dates to be in " +
                    "range of the other date fields. If all fields are blank, any date could " +
                    "be entered, but if any field is filled: manufacture date must be on/before " +
                    "cellar/opened date, cellar date must be on/after manufactured " +
                    "date and on/before opened date, and opened date must be on/after cellared/ " +
                    "manufactured date. Error colors added when dates do not fit this " +
                    "schema and validation updated to prevent saving with invalid dates.",
            "Add/Edit screen date picker has also been changed such that the default view when " +
                    "launched is the calendar picker mode rather than the input mode.",
            "Add/Edit screens, added error state highlights to the unit field in tins entry if a " +
                    "quantity is entered (though quantity is optional, unit is required with it).",
            "Add/Edit screens now also display an indicator on the tabs if that tab contains the " +
                    "source of the validation error that prevents saving/updating.",
            "Stats screen, added Quick Stats for containers.",
            "Updated the Help/FAQ, fixing some typos and outdated information.",
            "Code shrinking to reduce app size and improve performance. Please email me if any " +
                    "bugs or issues result from this."
        ),
        improvements = listOf(
            "CSV Import results count, when using the Overwrite option, now the existing entry " +
                    "components are checked and compared to the inserted components for counting " +
                    "whether or not an entry was updated (more accurate count).",
            "Cellar screen, added haptic feedback when long-pressing an entry in table view to " +
                    "navigate to edit entry.",
            "Blend Details, code changes to improve stability and performance.",
            "On Add/Edit entry screens, the individual tins are now expanded by default.",
            "Edit entry screen now has a loading indicator while it collects item data."
        ),
        bugFixes = listOf(
            "Minor bug for the navigation from Blend Details screen back to cellar screen showing " +
                    "the wrong transition.",
            "Bug fixed, ensure list position is not saved when viewing entry details " +
                    "or navigating to edit entry after a blend search while in table view mode.",
            "Bug fixed, when leaving optional quantity field blank on a tin entry, editing the " +
                    "entry resulted in the field initializing a 0.0 amount rather than blank.",
            "Bug fixed for Blend Details screen when a tin date was set to a future date, the " +
                    "display showed \"less than one day\", it now shows \"(date) until...\" " +
                    "with a proper calculation for the future date.",
            "Blend Details screen typo: when the length of time since X date for tins with dates " +
                    "was \"less than one day...\", there was an erroneous \".\" included.",
        )
    ),

    ChangelogEntryData(
        versionCode = 14,
        versionNumber = "2.6.1",
        buildDate = "16 Mar, 2025",
        changes = listOf(),
        improvements = listOf(
            "Clicking a sub-menu option in the overflow menu (top bar) now also resets the menu " +
                    "to its original state.",
            "Re-organized some of the previous changelog entries. Some entries had listed under " +
                    "\"Improvements\" some things that are more fitting to be listed under the " +
                    "\"Changes\" sections (use-behavior, new functionality, non-minor changes)."
        ),
        bugFixes = listOf(
            "Minor error on new \"jump to top/bottom\" button where on a cold start, trying to " +
                    "scroll up when already at the top of the list showed the button.",
            "Minor error on blend search device back navigation, if the blend search is re-focused " +
                    "after a search, the first back press should only clear the search field " +
                    "focus, then a second press to clear the blend search.",
            "Further fixing of list/table position being lost when using quick blend search. " +
                    "Potentially this is finally solved.",
            "Fixed the possibility of launching multiple Blend Details screens due to spastic " +
                    "tapping. Put up some guardrails even though this never resulted in a crash " +
                    "or not responding event.",
            "Potentially fixed some odd, rare navigation-related crash, possibly related to the " +
                    "Blend Details screen."
        )
    ),

    ChangelogEntryData(
        versionCode = 13,
        versionNumber = "2.6.0",
        buildDate = "13 Mar, 2025",
        changes = listOf(
            "Added a \"jump to top/bottom\" button for list and table views on Cellar screen " +
                    "(appears center-right while scrolling when lists are 100+ items long).",
            "Conditionally remove charts when irrelevant based on filter options or lack of use " +
                    "of optional fields.",
            "Added an expand/contract ability for \"Quick Stats\" (conditionally if there is " +
                    "anything to expand)."
        ),
        improvements = listOf(
            "Filtering response speed and efficiency improved, faster/smoother list response.",
            "Settings screen, added animation to the changelog entry/exit, as well as improved " +
                    "flow and efficiency of code for settings screen UI. Changelog can also now " +
                    "be swiped away (to the right) to dismiss.",
            "CSV Import \"Help\" show/hide transition improved.",
            "Additional adjustments to pie chart label positions in stats screen (list position " +
                    "and top of chart thin slice percentage offsets).",
            "Code reduction and efficiency (various edge glow, fade and shadow effects)."
        ),
        bugFixes = listOf(
            "Fixed: list position on blend search was being lost when editing an entry."
        )
    ),

    ChangelogEntryData(
        versionCode = 12,
        versionNumber = "2.5.0",
        buildDate = "7 Mar, 2025",
        changes = listOf(
            "Added two more charts for Subgenres and Cuts \"... by No. of Tins\".",
            "Clicking the device back button after having done a blend search will now clear the " +
                    "search.",
            "Added a conditional check to exclude quantities of 0 from charts \"... by Tins\".",
            "Added a total quantity to the Blend Details screen tins section (if there are any " +
                    "tins with quantities). The displayed total is based on your chosen \"Cellar " +
                    "Quantity Display\" option, though if you have chosen No. of Tins, it will " +
                    "display metric units if your locale is anywhere other than the United States."
        ),
        improvements = listOf(
            "Added further save/update validation to prevent saving if any added tins have a " +
                    "quantity entered without selecting a unit.",
            "Moved \"(Unassigned)\" type filtering in the new filter sections to be the last option.",
            "Conditionally enable subgenre, cut and component filter sections if there are any " +
                    "blends that use these fields.",
            "Adjusted list position for charts on the stats screen depending on where the thin " +
                    "slices occur, as well as improve outside thin slice percentage placement at " +
                    "top of charts.",
            "Refined the \"Quick Stats\" implementation such that each block is laid out in-line " +
                    "between the Raw and Filtered stats."
        ),
        bugFixes = listOf(
            "Fixed a bug where the list wasn't returning to the previous position when clearing " +
                    "blend search.",
            "Fixed a minor issue in filtering by certain fields that generate selection options " +
                    "based on existing data where editing/deleting the last entry with that " +
                    "value, that filter value would still be applied and unable to be de-selected.",
            "Fixed a bug where the changelog became unscrollable after the last update."
        )
    ),

    ChangelogEntryData(
        versionCode = 11,
        versionNumber = "2.4.0",
        buildDate = "3 Mar, 2025",
        changes = listOf(
            "Added a \"Clean & Optimize\" option in the settings screen to clean up orphaned " +
                    "data in the database and run SQL VACUUM.",
            "Added options in the settings screen to backup/restore the database and/or settings.",
            "Updated Help/FAQ for new settings, as well as creating a new Help/FAQ section " +
                    "specifically for information about settings options.",
            "Added stats and charts for cuts and subgenres."
        ),
        improvements = listOf(
            "Efficiency improvements for Stats data (raw stats), and various other lists " +
                    "generated from database data (filter selections, autocomplete fields).",
            "Minor UI improvements. Blend Details and settings screens text size, colors, " +
                    "spacing. Filter sheet, both pages now same height, other minor spacing tweaks.",
            "Efficiency improvements for filter sheet.",
            "Added a loading state for the stats screen while data is collected (in case it was needed).",
            "Further attempt to refine autocomplete suggestion fields popup behavior and " +
                    "efficiency."
        )
    ),

    ChangelogEntryData(
        versionCode = 10,
        versionNumber = "2.3.0",
        buildDate = "18 Feb, 2025",
        changes = listOf(
            "Added a second page to the filter sheet with additional filtering options for new fields.",
            "Made text on Blend Details selectable (highlight and copy text).",
            "Removed the mutual exclusion of \"Unassigned\" vs other types in type filtering."
        ),
        improvements = listOf(
            "Updated Help/FAQ with more details about the new quantity display option and new " +
                    "filtering options.",
            "Fixed a small typo on the \"Stats\" screen.",
            "Quantity display options for oz/lbs and grams now rounds to two decimal places " +
                    "instead of one.",
            "Attempt to make autocomplete suggestions more efficient (suggestion box hanging when " +
                    "a suggestion is selected on some devices).",
        ),
        bugFixes = listOf(
            "Fixed a bug when selecting a suggestion on the components field, the cursor would " +
                    "not be at the end if it was the first component listed (after the \", \").",
            "Fixed a bug where clearing or removing filters sometimes didn't return the list to " +
                    "the top.",
            "Fixed a minor bug where highlighting of Filter icon in bottom bar was not working.",
            "Fixed a bug on Blend Details screen where individual tin spacing was ignored if " +
                    "tin didn't have opened date field.",
            "Fixed a bug where the quantity was still red (out of stock) when selecting a " +
                    "quantity option other than No. of Tins and this field was 0 despite tins " +
                    "having quantities."
        )
    ),

    ChangelogEntryData(
        versionCode = 9,
        versionNumber = "2.2.0",
        buildDate = "11 Feb, 2025",
        changes = listOf(
            "Removed \"Tin Converter\" from add/edit entry screens and moved the \"Cut\" and \"" +
                    "Components\" fields to the first tab.",
            "Added an option in the settings to change the quantity displayed on the Cellar screen.",
            "Added \"tin sync\" to batch edit options.",
        ),
        improvements = listOf(
            "Expanded Help/FAQ with a new section on editing entries.",
            "Added loading indicator to batch edit screen as well as buttons to \"Select All\" " +
                    "and \"Clear Selections\".",
            "Settings screen UI improvements."
        ),
        bugFixes = listOf(
            "Components field autocomplete wasn't automatically putting a comma + space when " +
                    "selecting a suggestion when the field was empty.",
            "Fixed a bug when adding tins in the add/edit screens where if a tin were added when " +
                    "there were none, the first tin entry should have started in expanded state."
        )
    ),

    ChangelogEntryData(
        versionCode = 8,
        versionNumber = "2.1.0",
        buildDate = "8 Feb, 2025",
        changes = listOf(
            "Added a batch edit option for mass editing some fields."
        ),
        improvements = listOf(
            "Hide empty fields in Blend Details screen."
        ),
        bugFixes = listOf(
            "Fixed CSV Import date mapping wasn't working at all. Date's might still not import, " +
                    "but now they should now at least attempt to import.",
            "Fixed CSV Import bug where new records would have the \"Sync Tins?\" option set even " +
                    "when not selecting to collate tins.",
            "Fixed incorrect counting of number of updates in CSV import when tins or components " +
                    "were added.",
            "Fixed \"Add\" button highlight in bottom bar sometimes getting stuck.",
            "Fixed error in Blend Details where type label was the blend type instead of \"Type: \"."
        )
    ),

    ChangelogEntryData(
        versionCode = 7,
        versionNumber = "2.0.1",
        buildDate = "4 Feb, 2025",
        changes = listOf(),
        improvements = listOf(),
        bugFixes = listOf(
            "Fixed app startup crash introduced in version 2.0.0."
        )
    ),

    ChangelogEntryData(
        versionCode = 6,
        versionNumber = "2.0.0",
        buildDate = "4 Feb, 2025",
        changes = listOf(
            "Expanded database to include new fields: subgenre (user-defined), cut (user-" +
                    "defined), ingredients (user-defined), and production status (in or out).",
            "Added database support for tracking individual tins. Fields include: label, " +
                    "container type, quantity and unit of measure, manufacturing date, cellar " +
                    "date, and opened date (all per each container).",
            "Added an option to synchronize the \"No. of Tins\" field with the summed total of " +
                    "the tins added to the entry. This synchronized state is saved per each entry.",
            "Updated Add/Edit Entry screens to account for the expanded database fields.",
            "Updated CSV Import Wizard and CSV Help file for new database fields. Please see the " +
                    "\"Help\" section on the CSV Import screen for more details.",
            "Added additional CSV export option that exports the data as individual tins (" +
                    "duplicates entries per each tin with entry and individual tin data as " +
                    "individual records).",
            "Added Blend Details screen for viewing all of the values of a specific entry. Access " +
                    "by tapping an item rather than long-pressing, navigation will trigger if " +
                    "the menu overlay is not open on any item or blend search is not focused.",
            "In table view, now tapping or long-pressing the \"Brand\" cell will also trigger " +
                    "navigation to Blend Details or edit entry (respectively).",
        ),
        improvements = listOf(
            "Stats chart label list for thin slices aligned to top of chart (rather than center) " +
            "and adjusted pie slice colors (greater differentiation between the two yellows).",
            "Cellar screen List and Table views' scroll positions further refined. When returning " +
                    "to the Cellar screen: updating an item returns to the previous position. " +
                    "Saving an item returns to the new item at the top with a slight offset " +
                    "Most any other navigation away should return to the same position the list " +
                    "was in when left (including performing a quick blend search).",
            "CSV Import Wizard mapping dropdown menus now extend their width in landscape " +
                    "orientation.",
            "Made the Help/FAQ section more concise.",
            "Other minor UI improvements."
        ),
        bugFixes = listOf(
            "Potentially fixed a bug where the app would intermittently crash due to table view sorting.",
            "Fixed a bug on the Add/Edit screen where rotating the screen caused the input form " +
                    "to switch back to the first tab.",
            "Fixed a bug where multiple blank lines in the notes field would cause it to stop " +
                    "working.",
            "Fixed the \"flash\" when transitioning to CSV import results.",
        )
    ),

    ChangelogEntryData(
        versionCode = 5,
        versionNumber = "1.4.0",
        buildDate = "2 Jan, 2025",
        changes = listOf(
            "Stats pie charts that were previously limited to the top 10 results now return data " +
                    "for everything that fits the (filtered) criteria. If there are more than " +
                    "10 points of comparison, the top 9 are returned and the rest are combined " +
                    "into an \"(Other)\" category.",
            "Added a hint text above the buttons on the \"Tin Converter\" to show the calculated " +
                    "values before confirming."
        ),
        improvements = listOf(
            "Pie chart labelling changed, now if a slice is too thin to show the label on it, " +
                    "the label is listed to the left and takes the same color as the slice it " +
                    "represents and the percentage/value is listed at the edge of the slice.",
            "Pie chart labeling placement more accurately centered on slices.",
            "Fixed some UI issues of some components (such as extra side-padding on Filter Sheet " +
                    "when in landscape) related to Android 15 forced edge-to-edge."
        )
    ),

    ChangelogEntryData(
        versionCode = 4,
        versionNumber = "1.3.1",
        buildDate = "25 Dec, 2024",
        changes = listOf(
            "Added an \"Add\" button to the \"Tin Converter\" in the Edit Entry screen. " +
                    "\"Change\" will overwrite the existing amount with the converted amount, " +
                    "\"Add To\" will add the converted amount to the existing value.",
        ),
        improvements = listOf(
            "Keyboard action set on some dialogs' text fields that were missed (\"Tin " +
                    "Converter\" and \"Change Tin Conversion Rates\").",
            "UI tweaks: \"Blend Search\" icon now has dynamic opacity based on whether or not " +
                    "the search field is blank. Made the color of headings on some screens more " +
                    "contrasting."
        ),
        bugFixes = listOf(
            "Fixed top bar \"Back\" button not working on the Help/FAQ screen.",
            "\"Tin Converter\" not working on Edit Entry screen."
        )
    ),

    ChangelogEntryData(
        versionCode = 3,
        versionNumber = "1.3.0",
        buildDate = "23 Dec, 2024",
        changes = listOf(
            "Renamed \"Quantity\" to \"Tins\". Tins is now the baseline quantity unit.",
            "Added a converter in add/edit screens for setting the quantity of tins by " +
                    "ounces, pounds, or grams.",
            "Added a setting to the Settings screen for changing the tin conversion rate for " +
                    "ounces and grams (separate conversion rates).",
            "Added a Help/FAQ that is accessible from the Cellar screen top menu."
        ),
        improvements = listOf(
            "List and Table positions are now saved when performing a blend search, clearing the " +
            "search results now returns to the previous position."
        )
    ),

    ChangelogEntryData(
        versionCode = 2,
        versionNumber = "1.2.0",
        buildDate = "11 Dec, 2024",
        changes = listOf(
            "CSV import screen UI overhaul.",
            "Added CSV import help documentation.",
            "Expanded CSV import options (existing records: skip, update, overwrite).",
            "Added Changelog to settings screen."
        ),
        improvements = listOf(
            "List and Table views auto scroll to top on filter and sort changes, scroll to " +
                    "new item on insert.",
            "Other minor UI improvements."
        ),
        bugFixes = listOf(
            "Fixed minor bug where newly added brands weren't available for filtering until app " +
                    "restart.",
            "Fixed bug where app would crash when trying to save an edit with a non-unique " +
                    "combination of Brand and Blend."
        )
    ),

    ChangelogEntryData(
        versionCode = 1,
        versionNumber = "1.0.0",
        buildDate = "20 Nov, 2024",
        changes = listOf(
            "Initial Release"
        )
    )
)

@Serializable
data class ChangelogEntryData(
    val versionCode: Int,
    val versionNumber: String,
    val buildDate: String,
    val changes: List<String> = emptyList(),
    val improvements: List<String> = emptyList(),
    val bugFixes: List<String> = emptyList(),
    val releaseNotes: List<String> = emptyList(),
)