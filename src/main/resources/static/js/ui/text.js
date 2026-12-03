// ============================================================================
// JJCET Attendance ERP — User-facing Text Centralization (Section 11.5)
// All user-facing strings live here so wording can change without touching logic.
// ============================================================================

export const TEXT = {
    // Alerts & Notifications
    SETTINGS_SAVED: 'Settings saved.',
    STUDENT_UPDATED: 'Student updated.',
    STUDENT_SAVED: 'Student saved successfully.',
    TEACHER_SAVED: 'Teacher registered successfully.',
    TEACHER_UPDATED: 'Teacher updated successfully.',
    SECTION_ADDED: 'Section added.',
    SECTION_RENAMED: 'Section renamed.',
    SECTION_ARCHIVED: 'Section archived.',
    BATCH_SAVED: 'Batch saved successfully.',
    ATTENDANCE_SAVED: 'Attendance saved successfully.',
    
    // Validation Messages
    ENTER_THRESHOLD: 'Enter a number from 0 to 100.',
    INVALID_THRESHOLD: 'Enter a number from 0 to 100 for the threshold.',
    PASSWORD_MIN_LENGTH: 'Password must be at least 6 characters.',
    NO_SECTIONS_YET: 'No sections yet — add one in Departments',
    UNMARKED_CHOOSE_DEPT: 'Choose a department or section to see unmarked students.',
    ALERT_DURATION_RANGE: 'Alert duration must be between 3 and 15 seconds.',
    REFRESH_TIMING_MIN: 'Refresh intervals must be at least 30 seconds.',
    SESSION_TIME_ORDER: 'Session end time must be after start time.',
    TIME_FORMAT_INVALID: 'Enter time in HH:mm format (e.g. 09:00).',
    
    // Confirmation Prompts
    SAVE_ATTENDANCE_CONFIRM: (section, session, date) =>
        `Save attendance for ${section || 'All Sections'} — ${session} on ${date}?`,
    ARCHIVE_CONFIRM: (entityName) =>
        `Archive ${entityName}? It can be restored later.`,
    RESTORE_CONFIRM: (entityName) =>
        `Restore ${entityName}?`,
    RESET_DEFAULTS_CONFIRM: (cardName) =>
        `Reset ${cardName || 'settings'} to default values?`,
    PERMANENT_DELETE_CONFIRM: (entityName) =>
        `Type DELETE to permanently delete ${entityName}:`,
    
    // Not Yet Marked
    NOT_YET_MARKED_HEADING: (unmarked, total) =>
        `Not yet marked: ${unmarked} of ${total}`,
        
    // Empty & Loader States
    LOADING: 'Loading...',
    NO_DATA: 'No data available.'
};

export default TEXT;
