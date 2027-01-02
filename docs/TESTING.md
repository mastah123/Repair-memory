# Manual test checklist (0.5.1)

Run these checks on a physical Android device where possible. Test both light and dark system themes and at least one narrow phone display.

## Build and upgrade
- [ ] GitHub Actions completes `testReleaseUnitTest assembleRelease` successfully.
- [ ] Install the 0.5.1 APK over an existing 0.5.0 installation; existing repairs, photos, annotations, voice notes and check-offs remain available.
- [ ] Confirm app version is 0.5.1 / versionCode 7.
- [ ] Verify the new Material icon dependency resolves in CI.

## Workshop home
- [ ] Create a repair; blank names cannot be saved.
- [ ] Rename and delete a repair; confirm the delete prompt.
- [ ] Open a repair from its project card.
- [ ] Search by repair name, note and part; clear the search.
- [ ] Filter All, In progress and Completed.
- [ ] Confirm empty and no-results states are legible and their actions work.
- [ ] Open the overflow menu; export/import backup and reminder actions still work.

## Repair workspace and disassembly
- [ ] Back navigation returns to the workshop home.
- [ ] Switch between Take apart, Reassemble and Parts & tools.
- [ ] Photograph 3 steps; cancelling the camera adds nothing.
- [ ] Add a second photo to a step; photos are upright and open in the photo viewer.
- [ ] Edit note, part label and tricky-step flag; verify each appears correctly.
- [ ] Delete a step and verify its photos are removed as expected.
- [ ] Record, play, stop and remove a voice note; deny microphone permission once.
- [ ] Leave the app while recording; verify the audio is saved according to existing behavior.
- [ ] Check that action icons have useful accessible descriptions and do not overlap on narrow screens.

## Reassembly
- [ ] Reassemble presents steps in reverse order (3, 2, 1).
- [ ] Add and retake a completion photo.
- [ ] Check off steps; progress updates and check-offs survive an app restart.
- [ ] Reset progress and verify all check-offs clear.
- [ ] Verify warning, note and part label information remains visible.

## Parts and tools
- [ ] Add a part and a tool.
- [ ] Check and uncheck each item; section counts update.
- [ ] Remove an item.
- [ ] Verify empty states and long item names render cleanly.

## Photos, export and reminders
- [ ] Draw an arrow and a circle, including while zoomed; undo; marks show on the card.
- [ ] Test photo viewer zoom, pan, fit and back navigation.
- [ ] Export a backup, uninstall, reinstall and import; verify records return.
- [ ] Import a random ZIP; an error shows and no invalid records are added.
- [ ] Export a PDF with long notes, portrait photos and annotations.
- [ ] Switch the reminder on and off; deny notification permission once.
- [ ] Force the reminder job: `adb shell cmd jobscheduler run -f com.repairmemory.app 1`.

## Visual regression
- [ ] Check light and dark themes on home, repair workspace, step cards, parts/tools, dialogs and photo viewer.
- [ ] Check 360dp-wide display: tabs, step cards, action labels and the inline Add Step action remain usable.\n- [ ] Confirm portrait step photos stay within the compact preview viewport and open full-screen when tapped.\n- [ ] Confirm the Add Step action never covers a photo, note or card action.\n- [ ] Confirm the workshop search field remains single-line and compact.
- [ ] Check larger display: content remains readable and not excessively stretched.
- [ ] Confirm icons, text, contrast and touch targets are consistent throughout.

## 0.6.0
- [ ] Update over 0.5.1: steps keep their order and old marks show
- [ ] Move steps earlier and later; order survives restart and backup import
- [ ] Add highlight, text and screw marks; check them in the PDF
- [ ] Mark done, skip, reopen and reset; flagged steps ask first

## 0.7.0
- [ ] Update over 0.6.0: existing parts and tools remain
- [ ] Add several gallery pictures as a new step and to a step; cancel the picker
- [ ] Add, edit, photograph, flag and delete a part, screw and tool
- [ ] Linked parts show on their step; deleting the step keeps the part
- [ ] Copy tools twice without duplicates
- [ ] Export and import keeps item photos and step links

## 0.8.0
- [ ] Update over 0.7.0: all data remains
- [ ] Add, edit and delete a finding, measurement and action; link an action to a finding
- [ ] Add camera and gallery photos to an entry
- [ ] Search finds a component; PDF and backup include diagnostics

## 0.9.0
- [ ] Update over 0.8.0: completed repairs stay completed
- [ ] Edit device details; set every status and check each filter
- [ ] Search by model, serial and a measurement unit
- [ ] History lists newest first and opens the repair
- [ ] Export and import keeps details and status

## 0.10.0
- [ ] Add, open and remove a PDF and an image document
- [ ] Export one repair and import it; import a pre-0.10.0 backup
- [ ] A truncated or edited zip is rejected and adds nothing
- [ ] Duplicate and save as template; deleting the original keeps the copy's files

## 0.11.0
- [ ] Update over 0.10.0: documents remain
- [ ] Link an existing and a new file; the icon shows in both tabs
- [ ] One document opens directly; several show a list
- [ ] Unlinking keeps the file; removing the file removes the icon
- [ ] Links survive export, import and duplication
