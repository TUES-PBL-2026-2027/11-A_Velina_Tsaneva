export const DAYS = [
    { value: "MONDAY", label: "Понеделник" },
    { value: "TUESDAY", label: "Вторник" },
    { value: "WEDNESDAY", label: "Сряда" },
    { value: "THURSDAY", label: "Четвъртък" },
    { value: "FRIDAY", label: "Петък" },
];

/** Часове по 40 минути с 10 минути междучасие. */
const PERIODS = [
    "08:00–08:40",
    "08:50–09:30",
    "09:40–10:20",
    "10:30–11:10",
    "11:20–12:00",
    "12:10–12:50",
    "13:00–13:40",
];

export const PERIOD_OPTIONS = PERIODS.map((period, index) => ({
    value: period,
    label: `${index + 1}. час (${period})`,
}));

/** Превръща 08:00:00 и 08:40:00 от сървъра в "08:00–08:40". */
export function toPeriod(timeSlot) {
    return `${withoutSeconds(timeSlot.start)}–${withoutSeconds(timeSlot.end)}`;
}

/** Добавя и часовете извън звънеца, за да не изчезне нито един от таблицата. */
export function findPeriods(lessons) {
    const lessonPeriods = lessons.map((lesson) => toPeriod(lesson.timeSlot));
    return [...new Set([...PERIODS, ...lessonPeriods])].sort();
}

function withoutSeconds(time) {
    return time.slice(0, "08:00".length);
}
