# Changelog

Format: Keep a Changelog. Versioning: Semantic Versioning.

## [0.11.0] - 2027-01-02
### Added
- Link documents to steps, with an icon to open them

## [0.10.0] - 2027-01-02
### Added
- Document attachments
- Backup checksums and single-repair export
- Duplicate repairs and reusable templates
- Attached documents and repair outcome in the PDF

## [0.9.0] - 2027-01-02
### Added
- Device details, condition and repair dates
- On hold, unsuccessful and archived statuses
- Repair history and wider search
### Changed
- Reminders count only in-progress repairs
- Archived repairs are hidden from the All filter

## [0.8.0] - 2027-01-02
### Added
- Diagnose tab with findings, conclusion, measurements and repair actions
- Diagnostics in PDF, search and backup

## [0.7.0] - 2027-01-02
### Added
- Add pictures from the gallery
- Parts and screws linked to steps, with quantity, condition and photo
- Missing-part flags, tool availability and copying tool lists

## [0.6.0] - 2027-01-02
### Added
- Step reordering
- Text, highlight and screw markers on photos
- Skip steps and confirm flagged steps during reassembly
### Changed
- Guided reassembly: next step highlighted, finished steps collapsed

## [0.5.1] - 2027-01-01
### Fixed
- Layout spacing

## [0.5.0] - 2027-01-01
### Changed
- Redesigned the repair home screen with a clearer workshop dashboard, project status cards, search and filters.
- Refreshed the repair workspace header and tab navigation with consistent Material icons.
- Reworked disassembly and reassembly step cards, photo presentation, notes, warnings and action controls.
- Redesigned the parts and tools checklist with separate sections and progress counts.
- Updated light and dark color schemes, surface hierarchy and component shapes.
- Replaced text-based overflow-menu glyphs with accessible Material icons.

### Technical
- Added the Compose Material icons extended dependency.
- Bumped Android version from 0.4.1 (versionCode 5) to 0.5.0 (versionCode 6).
- Kept the existing Room entities and repair data model unchanged.

## [0.4.1] - 2027-01-01
### Fixed
- Buttons used a purple that didn't match the theme
- Crowded actions moved into menus; repairs shown as cards

## [0.4.0] - 2027-01-01
### Added
- Rebuild photos to compare with teardown photos
- PDF export of a repair
- Optional weekly reminder for unfinished repairs

## [0.3.0] - 2027-01-01
### Added
- Search and repair status filter
- Parts and tools list per repair
- Backup export and import

## [0.2.0] - 2027-01-01
### Added
- Arrows and circles on photos (originals unchanged)
- Full-screen photo viewer with pinch zoom
- One voice note per step
- Tricky-step warning flag

## [0.1.0] - 2026-12-30
### Added
- Create, rename and delete repairs
- Teardown steps with photos, notes and labels
- Reverse-order reassembly with progress and reset
- Signed release build on GitHub Actions
