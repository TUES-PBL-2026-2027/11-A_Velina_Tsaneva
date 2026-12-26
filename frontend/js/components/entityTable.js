import { createElement } from "../dom.js";
import { findLabel } from "../labels.js";

export function createEntityTable({ fields, items, onEdit, onDelete }) {
    if (items.length === 0) {
        return createElement("p", { className: "hint", textContent: "Няма намерени записи." });
    }
    const headers = [...fields.map((field) => field.label), "Действия"]
        .map((label) => createElement("th", { textContent: label }));
    const rows = items.map((item) => createRow(fields, item, onEdit, onDelete));
    return createElement("div", { className: "table-wrapper" }, [
        createElement("table", {}, [
            createElement("thead", {}, [createElement("tr", {}, headers)]),
            createElement("tbody", {}, rows),
        ]),
    ]);
}

/** Показва имена вместо номера, например "11А" вместо 1. */
export function toText(field, item) {
    const value = item[field.name];
    if (field.type === "select") {
        return findLabel(field.options, value);
    }
    if (field.type === "checkboxes") {
        return value.map((id) => findLabel(field.options, id)).join(", ");
    }
    return value;
}

function createRow(fields, item, onEdit, onDelete) {
    const cells = fields.map((field) => createElement("td", { textContent: toText(field, item) }));
    const editButton = createElement("button", { textContent: "Промени", onclick: () => onEdit(item) });
    const deleteButton = createElement("button", {
        className: "danger",
        textContent: "Изтрий",
        onclick: () => onDelete(item),
    });
    const actions = createElement("td", { className: "row-actions" }, [editButton, deleteButton]);
    return createElement("tr", {}, [...cells, actions]);
}
