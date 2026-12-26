import { createElement } from "../dom.js";
import { findLabel } from "../labels.js";
import { DAYS, findPeriods, toPeriod } from "../schoolDay.js";

/** Седмична таблица: дните са колони, а часовете са редове. */
export function createScheduleTable({ lessons, options, onSelect }) {
    const headers = ["Час", ...DAYS.map((day) => day.label)]
        .map((label) => createElement("th", { textContent: label }));
    const rows = findPeriods(lessons).map((period) => createPeriodRow(period, lessons, options, onSelect));
    return createElement("div", { className: "table-wrapper" }, [
        createElement("table", { className: "schedule" }, [
            createElement("thead", {}, [createElement("tr", {}, headers)]),
            createElement("tbody", {}, rows),
        ]),
    ]);
}

function createPeriodRow(period, lessons, options, onSelect) {
    const cells = DAYS.map((day) => {
        const lesson = lessons.find(({ timeSlot }) => timeSlot.day === day.value && toPeriod(timeSlot) === period);
        return createElement("td", {}, lesson ? [createLessonButton(lesson, options, onSelect)] : []);
    });
    return createElement("tr", {}, [createElement("th", { textContent: period }), ...cells]);
}

function createLessonButton(lesson, options, onSelect) {
    return createElement("button", { className: "lesson", onclick: () => onSelect(lesson) }, [
        createElement("strong", { textContent: findLabel(options.subjects, lesson.subjectId) }),
        createElement("span", { textContent: findLabel(options.teachers, lesson.teacherId) }),
        createElement("span", {
            textContent: `${findLabel(options.classes, lesson.classId)}, ${findLabel(options.rooms, lesson.roomId)}`,
        }),
    ]);
}
