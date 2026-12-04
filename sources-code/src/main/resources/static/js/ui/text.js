export const TEXT = {
    SETTINGS_SAVED: 'Settings saved.',
    STUDENT_UPDATED: 'Member record updated.',
    STUDENT_SAVED: 'Member registered successfully.',
    TEACHER_SAVED: 'Operator registered successfully.',
    TEACHER_UPDATED: 'Operator updated successfully.',
    SECTION_ADDED: 'Section added.',
    SECTION_RENAMED: 'Section renamed.',
    SECTION_ARCHIVED: 'Section archived.',
    BATCH_SAVED: 'Batch saved successfully.',
    ATTENDANCE_SAVED: 'Attendance saved successfully.',

    ENTER_THRESHOLD: 'Enter a number from 0 to 100.',
    INVALID_THRESHOLD: 'Enter a number from 0 to 100 for the threshold.',
    PASSWORD_MIN_LENGTH: 'Password must be at least 6 characters.',
    NO_SECTIONS_YET: 'No sections yet — add one in Units / Departments',
    UNMARKED_CHOOSE_DEPT: 'Choose a unit/department or section to view unmarked records.',
    ALERT_DURATION_RANGE: 'Alert duration must be between 3 and 15 seconds.',
    REFRESH_TIMING_MIN: 'Refresh intervals must be at least 30 seconds.',
    SESSION_TIME_ORDER: 'Session end time must be after start time.',
    TIME_FORMAT_INVALID: 'Enter time in HH:mm format (e.g. 09:00).',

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

    NOT_YET_MARKED_HEADING: (unmarked, total) =>
        `Not yet marked: ${unmarked} of ${total}`,

    LOADING: 'Loading...',
    NO_DATA: 'No data available.'
};

export default TEXT;
