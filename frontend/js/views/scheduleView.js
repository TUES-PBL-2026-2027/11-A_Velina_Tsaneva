import { create, getAll, remove, update } from "../api.js";
import { openFormDialog } from "../components/formDialog.js";
import { createScheduleTable } from "../components/scheduleTable.js";
import { createElement } from "../dom.js";
import { toOptions } from "../labels.js";
import { DAYS, PERIOD_OPTIONS, toPeriod } from "../schoolDay.js";

/** Страница със седмичното разписание на избран клас или учител. */
export async function showSchedule(page) {
    const options = await loadOptions();
    const fields = createLessonFields(options);

    const filter = createFilter(options);
    const addButton = createElement("button", { className: "primary", textContent: "+ Добави час" });
    const table = createElement("div");
    page.replaceChildren(
        createElement("h2", { textContent: "Седмично разписание" }),
        createElement("div", { className: "toolbar" }, [filter, addButton]),
        createElement("p", { className: "hint", textContent: "Натисни час, за да го промениш или изтриеш." }),
        table,
    );

    async function reload() {
        const selected = filter.value;
        const lessons = await getAll(`lessons?${selected}`);
        if (selected !== filter.value) {
            return;
        }
        table.replaceChildren(createScheduleTable({ lessons, options, onSelect: openEdit }));
    }

    async function changeSchedule() {
        try {
            await reload();
        } catch (problem) {
            const error = createElement("p", { className: "error", role: "alert", textContent: problem.message });
            table.replaceChildren(error);
        }
    }

    function openAdd() {
        openFormDialog({
            title: "Нов час",
            fields,
            values: {},
            onSave: async (values) => {
                await create("lessons", toLessonRequest(values));
                await reload();
            },
        });
    }

    function openEdit(lesson) {
        openFormDialog({
            title: "Промяна на час",
            fields,
            values: { ...lesson, day: lesson.timeSlot.day, period: toPeriod(lesson.timeSlot) },
            onSave: async (values) => {
                await update("lessons", lesson.id, toLessonRequest(values));
                await reload();
            },
            onDelete: async () => {
                await remove("lessons", lesson.id);
                await reload();
            },
        });
    }

    filter.addEventListener("change", changeSchedule);
    addButton.addEventListener("click", openAdd);
    await reload();
}

async function loadOptions() {
    const [classes, teachers, subjects, rooms] = await Promise.all(
        ["classes", "teachers", "subjects", "rooms"].map(getAll));
    return {
        classes: toOptions(classes),
        teachers: toOptions(teachers),
        subjects: toOptions(subjects),
        rooms: toOptions(rooms),
    };
}

function createLessonFields(options) {
    return [
        { name: "classId", label: "Клас", type: "select", options: options.classes },
        { name: "subjectId", label: "Предмет", type: "select", options: options.subjects },
        { name: "teacherId", label: "Учител", type: "select", options: options.teachers },
        { name: "roomId", label: "Кабинет", type: "select", options: options.rooms },
        { name: "day", label: "Ден", type: "select", options: DAYS },
        { name: "period", label: "Час", type: "select", options: PERIOD_OPTIONS },
    ];
}

function createFilter(options) {
    const filter = createElement("select", {}, [
        createFilterGroup("Класове", "classId", options.classes),
        createFilterGroup("Учители", "teacherId", options.teachers),
    ]);
    filter.setAttribute("aria-label", "Разписание на");
    return filter;
}

function createFilterGroup(label, parameter, options) {
    return createElement("optgroup", { label }, options.map((option) =>
        createElement("option", { value: `${parameter}=${option.value}`, textContent: option.label })));
}

/** Формата има едно поле "Час", а сървърът иска отделно начало и край. */
function toLessonRequest({ period, ...lesson }) {
    const [start, end] = period.split("–");
    return { ...lesson, start, end };
}
